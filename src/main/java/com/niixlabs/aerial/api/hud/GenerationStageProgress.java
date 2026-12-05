package com.niixlabs.aerial.api.hud;

public record GenerationStageProgress(
        String labelKey,
        int completedChunks,
        int totalChunks
) {
}
