package com.niixlabs.aerial.api.rendering;

import com.niixlabs.aerial.api.chunk.ChunkVolumeSnapshot;
import com.niixlabs.aerial.api.chunk.LocalBlockNeighborhood;

public interface ChunkVisibilitySolver {
    ChunkVisibilityMask solve(ChunkVolumeSnapshot center, LocalBlockNeighborhood neighborhood);
}