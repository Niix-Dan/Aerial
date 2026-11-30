package com.topdownloading.api.rendering;

import com.topdownloading.api.chunk.ChunkVolumeSnapshot;
import com.topdownloading.api.chunk.LocalBlockNeighborhood;

public interface ChunkVisibilitySolver {
    ChunkVisibilityMask solve(ChunkVolumeSnapshot center, LocalBlockNeighborhood neighborhood);
}