package com.niixlabs.aerial.api.rendering;

import com.niixlabs.aerial.api.chunk.ChunkVolumeSnapshot;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSource;

public interface ChunkGeometryCompiler {
    CompiledChunkGeometry compile(ChunkVolumeSnapshot snapshot, ChunkVolumeSource volumeSource);
}