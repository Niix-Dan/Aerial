package com.topdownloading.api.hud;

import com.topdownloading.api.chunk.SessionAnchor;

public interface LoadingTelemetryTracker {
    void reset();

    LoadingMetricsSnapshot sample(
            int progressPercent,
            int renderedChunks,
            int capturedChunks,
            SessionAnchor anchor,
            String phaseLabel,
            boolean multiplayer,
            boolean diving
    );
}