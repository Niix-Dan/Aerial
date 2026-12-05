package com.niixlabs.aerial.api.hud;

import java.util.List;

public record LoadingMetricsSnapshot(
        int progressPercent,
        int renderedChunks,
        int capturedChunks,
        float chunksPerSecond,
        float elapsedSeconds,
        float etaSeconds,
        long usedMemoryMb,
        long maxMemoryMb,
        int fps,
        String dimensionLabel,
        int anchorX,
        int anchorY,
        int anchorZ,
        String phaseLabel,
        boolean multiplayer,
        boolean diving,
        List<GenerationStageProgress> generationStages
) {
}