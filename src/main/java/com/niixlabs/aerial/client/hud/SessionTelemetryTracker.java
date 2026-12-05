package com.niixlabs.aerial.client.hud;

import com.niixlabs.aerial.api.chunk.SessionAnchor;
import com.niixlabs.aerial.api.hud.LoadingMetricsSnapshot;
import com.niixlabs.aerial.api.hud.LoadingTelemetryTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class SessionTelemetryTracker implements LoadingTelemetryTracker {
    private static final long BYTES_PER_MB = 1024L * 1024L;

    private long startNanos;
    private long lastRateSampleNanos;
    private int lastCapturedChunks;
    private float smoothedChunksPerSec;

    @Override
    public void reset() {
        long now = System.nanoTime();
        this.startNanos = now;
        this.lastRateSampleNanos = now;
        this.lastCapturedChunks = 0;
        this.smoothedChunksPerSec = 0.0f;
    }

    @Override
    public LoadingMetricsSnapshot sample(
            int progressPercent,
            int renderedChunks,
            int capturedChunks,
            SessionAnchor anchor,
            String phaseLabel,
            boolean multiplayer,
            boolean diving
    ) {
        long now = System.nanoTime();
        if (startNanos == 0L) {
            startNanos = now;
            lastRateSampleNanos = now;
        }

        float elapsedSeconds = Math.max(0.0f, (now - startNanos) / 1_000_000_000.0f);
        float sampleDelta = (now - lastRateSampleNanos) / 1_000_000_000.0f;
        if (sampleDelta >= 0.25f) {
            int deltaChunks = Math.max(0, capturedChunks - lastCapturedChunks);
            float instantRate = deltaChunks / sampleDelta;
            smoothedChunksPerSec = smoothedChunksPerSec == 0.0f
                    ? instantRate
                    : (smoothedChunksPerSec * 0.7f) + (instantRate * 0.3f);
            lastCapturedChunks = capturedChunks;
            lastRateSampleNanos = now;
        }

        float etaSeconds = -1.0f;
        if (progressPercent > 3 && progressPercent < 100 && elapsedSeconds > 0.4f) {
            float fraction = progressPercent / 100.0f;
            etaSeconds = Math.max(0.0f, (elapsedSeconds / fraction) - elapsedSeconds);
        }

        Runtime runtime = Runtime.getRuntime();
        long maxMb = Math.max(1L, runtime.maxMemory() / BYTES_PER_MB);
        long usedMb = Math.max(0L, (runtime.totalMemory() - runtime.freeMemory()) / BYTES_PER_MB);
        int fps = Minecraft.getInstance().getFps();

        return new LoadingMetricsSnapshot(
                progressPercent,
                renderedChunks,
                capturedChunks,
                smoothedChunksPerSec,
                elapsedSeconds,
                etaSeconds,
                usedMb,
                maxMb,
                fps,
                formatDimension(anchor.dimension()),
                (int) Math.floor(anchor.x()),
                (int) Math.floor(anchor.y()),
                (int) Math.floor(anchor.z()),
                phaseLabel,
                multiplayer,
                diving,
                ChunkGenerationProgressTracker.snapshot()
        );
    }

    private String formatDimension(ResourceKey<Level> dimension) {
        if (Level.OVERWORLD.equals(dimension)) {
            return "hud.aerial.dimension.overworld";
        }
        if (Level.NETHER.equals(dimension)) {
            return "hud.aerial.dimension.nether";
        }
        if (Level.END.equals(dimension)) {
            return "hud.aerial.dimension.end";
        }
        String path = dimension.location().getPath().replace('_', ' ');
        if (path.isEmpty()) {
            return dimension.location().toString();
        }
        return Character.toUpperCase(path.charAt(0)) + path.substring(1);
    }
}