package com.niixlabs.aerial.client.config;

import com.niixlabs.aerial.api.config.CameraConfigView;
import com.niixlabs.aerial.api.config.HudConfigView;
import com.niixlabs.aerial.api.config.RenderingConfigView;
import com.niixlabs.aerial.api.hud.GenerationStageProgress;
import com.niixlabs.aerial.api.hud.LoadingMetricsSnapshot;
import com.niixlabs.aerial.api.rendering.CompiledChunkGeometry;
import com.niixlabs.aerial.client.camera.CinematicDiveCamera;
import com.niixlabs.aerial.client.hud.ConfigurableLoadingHudRenderer;
import com.niixlabs.aerial.client.rendering.ExteriorVisibilitySolver;
import com.niixlabs.aerial.client.rendering.MinecraftChunkGeometryCompiler;
import com.niixlabs.aerial.client.rendering.MinecraftWorldViewportRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class HudPreviewScreen extends Screen {
    private static final int FRAME_MARGIN = 16;
    private static final int HEADER_HEIGHT = 56;
    private static final int FOOTER_HEIGHT = 42;
    private static final int MAX_SCENE_WIDTH = 900;
    private static final int MAX_SCENE_HEIGHT = 500;
    private static final int SAMPLE_CHUNK_TOTAL = 49;
    private static final float CINEMATIC_TARGET_Y = 66.0f;
    private static final LoadingMetricsSnapshot SAMPLE_METRICS = createSampleMetrics(false);

    private final Screen parent;
    private final HudConfigView hudConfig;
    private final ConfigurableLoadingHudRenderer hudRenderer;
    private final CinematicDiveCamera camera;
    private final MockFlatWorld mockWorld;
    private final MinecraftWorldViewportRenderer viewportRenderer;
    private int sceneX;
    private int sceneY;
    private int sceneWidth;
    private int sceneHeight;
    private long lastFrameNanos;
    private boolean draggingCamera;
    private boolean cameraInitialized;
    private boolean mockWorldCompiled;
    private boolean previewCinematicActive;

    public HudPreviewScreen(
            Screen parent,
            HudConfigView hudConfig,
            CameraConfigView cameraConfig,
            RenderingConfigView renderingConfig
    ) {
        super(Component.translatable("gui.aerial.preview.title"));
        this.parent = parent;
        this.hudConfig = hudConfig;
        this.hudRenderer = new ConfigurableLoadingHudRenderer(hudConfig);
        this.camera = new CinematicDiveCamera(cameraConfig);
        this.mockWorld = new MockFlatWorld();
        this.viewportRenderer = new MinecraftWorldViewportRenderer(renderingConfig);
    }

    private static LoadingMetricsSnapshot createSampleMetrics(boolean diving) {
        return new LoadingMetricsSnapshot(
                68,
                92,
                128,
                24.7f,
                18.4f,
                8.6f,
                1760,
                4096,
                60,
                "hud.aerial.dimension.overworld",
                128,
                72,
                -64,
                diving ? "hud.aerial.phase.diving" : "hud.aerial.phase.generating",
                false,
                diving,
                List.of(
                        stage("hud.aerial.stage.structure_starts", SAMPLE_CHUNK_TOTAL),
                        stage("hud.aerial.stage.structure_references", SAMPLE_CHUNK_TOTAL),
                        stage("hud.aerial.stage.biomes", SAMPLE_CHUNK_TOTAL),
                        stage("hud.aerial.stage.noise", 42),
                        stage("hud.aerial.stage.surface", 31),
                        stage("hud.aerial.stage.carvers", 24),
                        stage("hud.aerial.stage.features", 18),
                        stage("hud.aerial.stage.initialize_light", 12),
                        stage("hud.aerial.stage.light", 7),
                        stage("hud.aerial.stage.spawn", 3),
                        stage("hud.aerial.stage.full", 0)
                )
        );
    }

    private static GenerationStageProgress stage(String labelKey, int completed) {
        return new GenerationStageProgress(labelKey, completed, SAMPLE_CHUNK_TOTAL);
    }

    @Override
    protected void init() {
        sceneWidth = Math.min(MAX_SCENE_WIDTH, Math.max(1, width - (FRAME_MARGIN * 2)));
        sceneHeight = Math.min(
                MAX_SCENE_HEIGHT,
                Math.max(80, height - HEADER_HEIGHT - FOOTER_HEIGHT - FRAME_MARGIN)
        );
        sceneX = (width - sceneWidth) / 2;
        sceneY = HEADER_HEIGHT;

        int controlWidth = 122;
        int controlGap = 6;
        int controlStartX = (width - ((controlWidth * 2) + controlGap)) / 2;
        addRenderableWidget(Button.builder(
                        Component.translatable("gui.aerial.preview.play_cinematic"),
                        button -> playCinematic()
                )
                .bounds(controlStartX, 29, controlWidth, 20)
                .build());
        addRenderableWidget(Button.builder(
                        Component.translatable("gui.aerial.preview.reset_camera"),
                        button -> resetCamera()
                )
                .bounds(controlStartX + controlWidth + controlGap, 29, controlWidth, 20)
                .build());

        int backButtonWidth = Math.min(150, Math.max(112, width - (FRAME_MARGIN * 2)));
        addRenderableWidget(Button.builder(
                        Component.translatable("gui.aerial.preview.back"),
                        button -> returnToConfig()
                )
                .bounds((width - backButtonWidth) / 2, height - 28, backButtonWidth, 20)
                .build());

        if (!cameraInitialized) {
            resetCamera();
            cameraInitialized = true;
        }
        if (!mockWorldCompiled) {
            compileMockWorld();
            mockWorldCompiled = true;
        }
    }

    @Override
    public void tick() {
        long now = System.nanoTime();
        float deltaSeconds = lastFrameNanos == 0L
                ? 0.05f
                : Math.min(0.05f, (now - lastFrameNanos) / 1_000_000_000.0f);
        lastFrameNanos = now;
        camera.tick(deltaSeconds);
        if (previewCinematicActive && camera.diveProgress() >= 1.0f) {
            previewCinematicActive = false;
        }
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, width, height, 0xFF111923);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        drawSceneHeader(guiGraphics);
        drawPreviewHint(guiGraphics);

        viewportRenderer.renderPreviewRegion(
                guiGraphics,
                sceneX,
                sceneY,
                sceneWidth,
                sceneHeight,
                mockWorld.getAnchor(),
                camera,
                1.0f
        );

        guiGraphics.enableScissor(sceneX + 1, sceneY + 1, sceneX + sceneWidth - 1, sceneY + sceneHeight - 1);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(sceneX, sceneY, 0.0f);
        float previewScale = getPreviewScale();
        guiGraphics.pose().scale(previewScale, previewScale, 1.0f);
        hudRenderer.render(
                guiGraphics,
                Math.round(sceneWidth / previewScale),
                Math.round(sceneHeight / previewScale),
                createSampleMetrics(previewCinematicActive)
        );
        guiGraphics.pose().popPose();
        guiGraphics.disableScissor();
        drawFrame(guiGraphics);
    }

    @Override
    public void removed() {
        viewportRenderer.close();
        mockWorld.clear();
    }

    @Override
    public void onClose() {
        returnToConfig();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isInsideScene(mouseX, mouseY)) {
            draggingCamera = true;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            draggingCamera = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingCamera && button == 0 && !camera.isDiving()) {
            camera.rotateOrbit((float) (-dragX * 0.0125));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    private void compileMockWorld() {
        MinecraftChunkGeometryCompiler compiler = new MinecraftChunkGeometryCompiler(new ExteriorVisibilitySolver());
        for (var snapshot : mockWorld.snapshots()) {
            CompiledChunkGeometry geometry = compiler.compile(snapshot, mockWorld);
            viewportRenderer.uploadGeometry(geometry);
        }
    }

    private void playCinematic() {
        resetCamera();
        previewCinematicActive = true;
        camera.startDive(0.0f, CINEMATIC_TARGET_Y, 0.0f, 0.0f, 0.0f, 70.0f);
    }

    private void resetCamera() {
        lastFrameNanos = 0L;
        previewCinematicActive = false;
        camera.reset(mockWorld.getAnchor());
    }

    private void returnToConfig() {
        Minecraft.getInstance().setScreen(parent);
    }

    private boolean isInsideScene(double mouseX, double mouseY) {
        return mouseX >= sceneX
                && mouseX < sceneX + sceneWidth
                && mouseY >= sceneY
                && mouseY < sceneY + sceneHeight;
    }

    private float getPreviewScale() {
        float configuredWidth = hudConfig.panelWidth() * hudConfig.scale();
        float requiredWidth = configuredWidth + (FRAME_MARGIN * 2);
        float availableWidth = Math.max(1, sceneWidth);
        return Math.min(1.0f, availableWidth / requiredWidth);
    }

    private void drawSceneHeader(GuiGraphics guiGraphics) {
        guiGraphics.drawCenteredString(
                font,
                Component.translatable("gui.aerial.preview.title"),
                width / 2,
                9,
                0xFFF2F5F8
        );
    }

    private void drawPreviewHint(GuiGraphics guiGraphics) {
        guiGraphics.drawCenteredString(
                font,
                Component.translatable("gui.aerial.preview.world_hint"),
                width / 2,
                sceneY + sceneHeight + 8,
                0xFF9BA8B5
        );
    }

    private void drawFrame(GuiGraphics guiGraphics) {
        guiGraphics.fill(sceneX - 1, sceneY - 1, sceneX + sceneWidth + 1, sceneY, 0xFF536273);
        guiGraphics.fill(sceneX - 1, sceneY, sceneX, sceneY + sceneHeight, 0xFF536273);
        guiGraphics.fill(sceneX + sceneWidth, sceneY, sceneX + sceneWidth + 1, sceneY + sceneHeight, 0xFF536273);
        guiGraphics.fill(sceneX - 1, sceneY + sceneHeight, sceneX + sceneWidth + 1, sceneY + sceneHeight + 1, 0xFF536273);
        guiGraphics.fill(sceneX, sceneY, sceneX + sceneWidth, sceneY + 1, 0xFF8FABC2);
        guiGraphics.fill(sceneX, sceneY + sceneHeight - 1, sceneX + sceneWidth, sceneY + sceneHeight, 0xFF344354);
    }
}
