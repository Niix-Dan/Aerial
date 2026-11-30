package com.topdownloading.api.rendering;

import com.topdownloading.api.chunk.ChunkVolumeSnapshot;
import com.topdownloading.api.chunk.ChunkVolumeSource;
public interface ChunkGeometryCompiler {
    CompiledChunkGeometry compile(ChunkVolumeSnapshot snapshot, ChunkVolumeSource volumeSource);
}