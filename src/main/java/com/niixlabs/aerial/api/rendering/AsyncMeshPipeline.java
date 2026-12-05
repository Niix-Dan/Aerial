package com.niixlabs.aerial.api.rendering;

import com.niixlabs.aerial.api.chunk.ChunkVolumeSource;

import java.util.List;

public interface AsyncMeshPipeline extends AutoCloseable {
    void pumpDirtyChunks(ChunkVolumeSource source, int maxDispatch);

    List<CompiledChunkGeometry> pollCompleted(int maxBatch);

    void reset();

    @Override
    void close();
}