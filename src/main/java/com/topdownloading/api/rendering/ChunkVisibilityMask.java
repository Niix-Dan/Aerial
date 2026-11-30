package com.topdownloading.api.rendering;

public interface ChunkVisibilityMask {
    boolean isCellExposed(int localX, int worldY, int localZ);

    boolean hasExposedNeighbor(int localX, int worldY, int localZ);
}