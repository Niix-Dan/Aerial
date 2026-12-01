package com.niixlabs.aerial.api.hud;

import com.niixlabs.aerial.api.chunk.SessionAnchor;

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