package com.niixlabs.aerial.api.chunk;

import java.util.List;

public interface ChunkVolumeSource {
    SessionAnchor getAnchor();

    List<ChunkVolumeSnapshot> pollDirtyChunks(int maxBatch);

    ChunkVolumeSnapshot findSnapshot(int chunkX, int chunkZ);

    int getCapturedChunkCount();

    void clear();
}