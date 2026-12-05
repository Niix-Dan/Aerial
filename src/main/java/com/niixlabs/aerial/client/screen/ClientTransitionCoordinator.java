package com.niixlabs.aerial.client.screen;

import com.niixlabs.aerial.api.camera.CameraPose;
import com.niixlabs.aerial.api.camera.WorldCamera3D;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSink;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSource;
import com.niixlabs.aerial.api.chunk.ClientLoadedChunkScanner;
import com.niixlabs.aerial.api.chunk.SessionAnchor;
import com.niixlabs.aerial.api.config.CameraConfigView;
import com.niixlabs.aerial.api.config.GeneralConfigView;
import com.niixlabs.aerial.api.config.RenderingConfigView;
import com.niixlabs.aerial.client.hud.ChunkGenerationProgressTracker;
import com.niixlabs.aerial.api.hud.LoadingHudRenderer;
import com.niixlabs.aerial.api.hud.LoadingMetricsSnapshot;
import com.niixlabs.aerial.api.hud.LoadingTelemetryTracker;
import com.niixlabs.aerial.api.rendering.AsyncMeshPipeline;
import com.niixlabs.aerial.api.rendering.CompiledChunkGeometry;
import com.niixlabs.aerial.api.rendering.WorldViewportRenderer;
import com.niixlabs.aerial.api.transition.WorldTransitionController;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class ClientTransitionCoordinator implements WorldTransitionController {
    private static final double MAX_DIRECT_DIVE_DIST_SQ = 96.0 * 96.0;

    private enum Phase {
        INACTIVE,
        GENERATING,
        JOINING,
        MULTIPLAYER_RECEIVING,
        DIVING,
        COMPLETED
    }

    private final ChunkVolumeSink volumeSink;
    private final ChunkVolumeSource volumeSource;
    private final ClientLoadedChunkScanner clientChunkScanner;
    private final AsyncMeshPipeline meshPipeline;
    private final WorldCamera3D camera;
    private final Supplier<WorldViewportRenderer> viewportFactory;
    private final LoadingTelemetryTracker telemetryTracker;
    private final LoadingHudRenderer hudRenderer;
    private final GeneralConfigView generalConfig;
    private final CameraConfigView cameraConfig;
    private final RenderingConfigView renderingConfig;

    private WorldViewportRenderer viewportRenderer;
    private Phase phase = Phase.INACTIVE;
    private SessionAnchor trackedCameraAnchor;
    private long lastFrameNanos;
    private boolean multiplayerAnchorSynced;

    public ClientTransitionCoordinator(
            ChunkVolumeSink volumeSink,
            ChunkVolumeSource volumeSource,
            ClientLoadedChunkScanner clientChunkScanner,
            AsyncMeshPipeline meshPipeline,
            WorldCamera3D camera,
            Supplier<WorldViewportRenderer> viewportFactory,
            LoadingTelemetryTracker telemetryTracker,
            LoadingHudRenderer hudRenderer,
            GeneralConfigView generalConfig,
            CameraConfigView cameraConfig,
            RenderingConfigView renderingConfig
    ) {
        this.volumeSink = volumeSink;
        this.volumeSource = volumeSource;
        this.clientChunkScanner = clientChunkScanner;
        this.meshPipeline = meshPipeline;
        this.camera = camera;
        this.viewportFactory = viewportFactory;
        this.telemetryTracker = telemetryTracker;
        this.hudRenderer = hudRenderer;
        this.generalConfig = generalConfig;
        this.cameraConfig = cameraConfig;
        this.renderingConfig = renderingConfig;
    }

    @Override
    public void beginGenerationSession() {
        releaseRenderer();
        meshPipeline.reset();
        telemetryTracker.reset();
        hudRenderer.reset();
        ChunkGenerationProgressTracker.clear();
        volumeSource.clear();
        SessionAnchor currentAnchor = volumeSource.getAnchor();
        trackedCameraAnchor = currentAnchor;
        camera.reset(currentAnchor);
        viewportRenderer = viewportFactory.get();
        phase = Phase.GENERATING;
        lastFrameNanos = 0L;
        multiplayerAnchorSynced = false;
    }

    @Override
    public void beginMultiplayerSession(ClientLevel level, LocalPlayer player) {
        releaseRenderer();
        meshPipeline.reset();
        telemetryTracker.reset();
        hudRenderer.reset();
        ChunkGenerationProgressTracker.clear();
        volumeSource.clear();

        boolean hasRealCoords = player.position().lengthSqr() > 0.01;
        SessionAnchor anchor = SessionAnchor.of(
                level.dimension(),
                player.getX(),
                hasRealCoords ? player.getY() : 72.0,
                player.getZ(),
                level.dimensionType().hasCeiling(),
                generalConfig.enableCeilingCutaway(),
                generalConfig.ceilingCutawayOffset()
        );
        volumeSink.begin(anchor);
        trackedCameraAnchor = anchor;
        camera.reset(anchor);
        multiplayerAnchorSynced = hasRealCoords;
        viewportRenderer = viewportFactory.get();
        phase = Phase.MULTIPLAYER_RECEIVING;
        lastFrameNanos = 0L;

        clientChunkScanner.captureLoadedChunks(level, anchor);
    }

    @Override
    public void enterJoiningPhase() {
        if (phase == Phase.GENERATING) {
            phase = Phase.JOINING;
        }
    }

    @Override
    public void startDiveToPlayer(LocalPlayer player) {
        if (phase == Phase.INACTIVE || phase == Phase.DIVING || phase == Phase.COMPLETED) {
            return;
        }
        if (!generalConfig.enableDiveAnimation()) {
            phase = Phase.COMPLETED;
            return;
        }

        SessionAnchor anchor = volumeSource.getAnchor();
        boolean dimensionMismatch = !player.level().dimension().equals(anchor.dimension());
        double dx = player.getX() - anchor.x();
        double dz = player.getZ() - anchor.z();
        boolean tooFarFromAnchor = ((dx * dx) + (dz * dz)) > MAX_DIRECT_DIVE_DIST_SQ;

        if ((dimensionMismatch || tooFarFromAnchor) && player.level() instanceof ClientLevel clientLevel) {
            beginMultiplayerSession(clientLevel, player);
            return;
        }

        float targetX = (float) dx;
        float targetY = (float) player.getEyeY();
        float targetZ = (float) dz;
        float targetFov = Minecraft.getInstance().options.fov().get().floatValue();

        camera.startDive(targetX, targetY, targetZ, player.getYRot(), player.getXRot(), targetFov);
        phase = Phase.DIVING;
    }

    @Override
    public void tickAndRender(GuiGraphics guiGraphics, int guiWidth, int guiHeight, int progressPercent) {
        if (phase == Phase.INACTIVE || phase == Phase.COMPLETED || viewportRenderer == null) {
            return;
        }

        long now = System.nanoTime();
        float deltaSeconds = lastFrameNanos == 0L
                ? 0.016f
                : Math.min(0.05f, (now - lastFrameNanos) / 1_000_000_000.0f);
        lastFrameNanos = now;

        if (phase == Phase.GENERATING || phase == Phase.JOINING) {
            syncSingleplayerAnchor();
        } else if (phase == Phase.MULTIPLAYER_RECEIVING) {
            syncMultiplayerAnchor();
        }

        meshPipeline.pumpDirtyChunks(volumeSource, renderingConfig.maxDispatchPerFrame());
        for (CompiledChunkGeometry geometry : meshPipeline.pollCompleted(renderingConfig.maxUploadsPerFrame())) {
            viewportRenderer.uploadGeometry(geometry);
        }

        if (phase == Phase.DIVING) {
            syncLivePlayerTarget();
        }
        camera.tick(deltaSeconds);

        SessionAnchor anchor = volumeSource.getAnchor();
        float alpha = computeOverlayAlpha();
        viewportRenderer.renderWithAlpha(guiGraphics, guiWidth, guiHeight, anchor, camera, alpha);

        LoadingMetricsSnapshot metrics = telemetryTracker.sample(
                progressPercent,
                viewportRenderer.getMeshCount(),
                volumeSource.getCapturedChunkCount(),
                anchor,
                resolvePhaseLabel(),
                phase == Phase.MULTIPLAYER_RECEIVING,
                phase == Phase.DIVING
        );
        hudRenderer.render(guiGraphics, guiWidth, guiHeight, metrics);
    }

    @Override
    public boolean isSessionActive() {
        return phase != Phase.INACTIVE;
    }

    @Override
    public boolean isMultiplayerReceiving() {
        return phase == Phase.MULTIPLAYER_RECEIVING;
    }

    @Override
    public boolean isShowcaseSatisfied(long elapsedMillis) {
        if (phase != Phase.MULTIPLAYER_RECEIVING) {
            return true;
        }
        int rendered = viewportRenderer != null ? viewportRenderer.getMeshCount() : 0;
        return elapsedMillis >= generalConfig.multiplayerMinShowcaseMillis()
                || rendered >= generalConfig.multiplayerTargetChunks();
    }

    @Override
    public boolean isDiving() {
        return phase == Phase.DIVING;
    }

    @Override
    public boolean isTransitionComplete() {
        return phase == Phase.COMPLETED || (phase == Phase.DIVING && camera.diveProgress() >= 1.0f);
    }

    @Override
    public Optional<CameraPose> activeWorldCameraOverride() {
        if (phase != Phase.DIVING || camera.diveProgress() < cameraConfig.handoffFadeStart()) {
            return Optional.empty();
        }
        return Optional.of(camera.currentWorldPose(volumeSource.getAnchor()));
    }

    @Override
    public Optional<Double> activeFovOverride() {
        if (phase != Phase.DIVING || camera.diveProgress() < cameraConfig.handoffFadeStart()) {
            return Optional.empty();
        }
        return Optional.of((double) camera.fovDegrees());
    }

    @Override
    public void finishAndCleanup() {
        phase = Phase.INACTIVE;
        lastFrameNanos = 0L;
        trackedCameraAnchor = null;
        multiplayerAnchorSynced = false;
        meshPipeline.reset();
        telemetryTracker.reset();
        hudRenderer.reset();
        ChunkGenerationProgressTracker.clear();
        releaseRenderer();
        volumeSource.clear();
    }

    @Override
    public void abort() {
        finishAndCleanup();
    }

    private String resolvePhaseLabel() {
        return switch (phase) {
            case GENERATING -> "hud.aerial.phase.generating";
            case JOINING -> "hud.aerial.phase.joining";
            case MULTIPLAYER_RECEIVING -> "hud.aerial.phase.multiplayer";
            case DIVING -> "hud.aerial.phase.diving";
            default -> "";
        };
    }

    private void syncSingleplayerAnchor() {
        SessionAnchor currentAnchor = volumeSource.getAnchor();
        if (!currentAnchor.equals(trackedCameraAnchor)) {
            trackedCameraAnchor = currentAnchor;
            camera.reset(currentAnchor);
        }
    }

    private void syncMultiplayerAnchor() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        SessionAnchor tracked = volumeSource.getAnchor();
        boolean dimensionChanged = !mc.level.dimension().equals(tracked.dimension());
        double dx = mc.player.getX() - tracked.x();
        double dz = mc.player.getZ() - tracked.z();
        boolean moved = ((dx * dx) + (dz * dz)) > 1.0;
        boolean newlySynced = !multiplayerAnchorSynced && mc.player.position().lengthSqr() > 0.01;

        if (dimensionChanged || moved || newlySynced) {
            SessionAnchor updated = SessionAnchor.of(
                    mc.level.dimension(),
                    mc.player.getX(),
                    mc.player.getY(),
                    mc.player.getZ(),
                    mc.level.dimensionType().hasCeiling(),
                    generalConfig.enableCeilingCutaway(),
                    generalConfig.ceilingCutawayOffset()
            );
            boolean resetMeshes = dimensionChanged
                    || tracked.chunkPos().getChessboardDistance(updated.chunkPos()) > 16
                    || tracked.ceilingCutaway() != updated.ceilingCutaway();

            volumeSink.updateAnchor(updated);
            if (resetMeshes) {
                meshPipeline.reset();
                releaseRenderer();
                viewportRenderer = viewportFactory.get();
            }
            if (dimensionChanged || newlySynced || resetMeshes) {
                camera.reset(updated);
            }
            trackedCameraAnchor = updated;
            multiplayerAnchorSynced = true;
            clientChunkScanner.captureLoadedChunks(mc.level, updated);
        }
    }

    private void syncLivePlayerTarget() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        SessionAnchor anchor = volumeSource.getAnchor();
        float targetX = (float) (player.getX() - anchor.x());
        float targetY = (float) player.getEyeY();
        float targetZ = (float) (player.getZ() - anchor.z());
        float targetFov = Minecraft.getInstance().options.fov().get().floatValue();
        camera.updateDiveTarget(targetX, targetY, targetZ, player.getYRot(), player.getXRot(), targetFov);
    }

    private float computeOverlayAlpha() {
        if (phase != Phase.DIVING) {
            return 1.0f;
        }
        float fadeStart = cameraConfig.handoffFadeStart();
        float progress = camera.diveProgress();
        if (progress <= fadeStart) {
            return 1.0f;
        }
        float fadeT = Mth.clamp((progress - fadeStart) / Math.max(0.01f, 1.0f - fadeStart), 0.0f, 1.0f);
        float smooth = fadeT * fadeT * (3.0f - (2.0f * fadeT));
        return 1.0f - smooth;
    }

    private void releaseRenderer() {
        if (viewportRenderer != null) {
            viewportRenderer.close();
            viewportRenderer = null;
        }
    }
}