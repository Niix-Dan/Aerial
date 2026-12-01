package com.niixlabs.aerial.api.chunk;

public interface ChunkVolumeSink {
    boolean isActive();

    SessionAnchor getAnchor();

    void begin(SessionAnchor anchor);

    void beginIfInactive(SessionAnchor anchor);

    void updateAnchor(SessionAnchor anchor);

    void publish(ChunkVolumeSnapshot snapshot);

    void end();
}