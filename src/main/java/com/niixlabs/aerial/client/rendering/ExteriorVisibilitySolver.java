package com.niixlabs.aerial.client.rendering;

import com.niixlabs.aerial.api.chunk.ChunkVolumeSnapshot;
import com.niixlabs.aerial.api.chunk.LocalBlockNeighborhood;
import com.niixlabs.aerial.api.rendering.ChunkVisibilityMask;
import com.niixlabs.aerial.api.rendering.ChunkVisibilitySolver;
import java.util.Arrays;
import net.minecraft.core.BlockPos;

public final class ExteriorVisibilitySolver implements ChunkVisibilitySolver {
    private static final int MARGIN = 8;
    private static final int GRID_SIZE = 32;
    private static final int GRID_SHIFT = 5;
    private static final int LAYER_SIZE = GRID_SIZE * GRID_SIZE;
    private static final int LAYER_SHIFT = 10;
    private static final int MAX_PROPAGATION_DEPTH = 40;
    private static final int INITIAL_QUEUE_CAPACITY = 4096;

    @Override
    public ChunkVisibilityMask solve(ChunkVolumeSnapshot center, LocalBlockNeighborhood neighborhood) {
        int minY = center.minY();
        int maxY = center.maxY();
        int height = Math.max(2, (maxY - minY) + 2);
        int maxSolidGy = height - 2;

        byte[] depth = new byte[height << LAYER_SHIFT];
        int[] columnTops = new int[LAYER_SIZE];

        for (int gz = 0; gz < GRID_SIZE; gz++) {
            int lz = gz - MARGIN;
            int row = gz << GRID_SHIFT;
            for (int gx = 0; gx < GRID_SIZE; gx++) {
                int lx = gx - MARGIN;
                int col = row | gx;
                int top = neighborhood.hasChunkAtLocal(lx, lz)
                        ? neighborhood.getColumnTopLocal(lx, lz)
                        : minY - 1;
                columnTops[col] = top;

                int skyStartGy = Math.max(0, (top + 1) - minY);
                for (int gy = skyStartGy; gy < height; gy++) {
                    depth[(gy << LAYER_SHIFT) | col] = 1;
                }
            }
        }

        int[] queue = new int[INITIAL_QUEUE_CAPACITY];
        int head = 0;
        int tail = 0;
        BlockPos.MutableBlockPos scratch = new BlockPos.MutableBlockPos();

        for (int gz = 0; gz < GRID_SIZE; gz++) {
            int lz = gz - MARGIN;
            int row = gz << GRID_SHIFT;
            for (int gx = 0; gx < GRID_SIZE; gx++) {
                int col = row | gx;
                int top = columnTops[col];
                if (top < minY) {
                    continue;
                }
                int clampedTop = Math.min(maxY, top);
                int lowestNeighborTop = clampedTop;
                if (gx > 0) {
                    lowestNeighborTop = Math.min(lowestNeighborTop, columnTops[col - 1]);
                }
                if (gx < GRID_SIZE - 1) {
                    lowestNeighborTop = Math.min(lowestNeighborTop, columnTops[col + 1]);
                }
                if (gz > 0) {
                    lowestNeighborTop = Math.min(lowestNeighborTop, columnTops[col - GRID_SIZE]);
                }
                if (gz < GRID_SIZE - 1) {
                    lowestNeighborTop = Math.min(lowestNeighborTop, columnTops[col + GRID_SIZE]);
                }

                int lx = gx - MARGIN;
                int startY = Math.max(minY, lowestNeighborTop + 1);
                for (int y = startY; y <= clampedTop; y++) {
                    int cellIdx = ((y - minY) << LAYER_SHIFT) | col;
                    if (depth[cellIdx] == 0 && !neighborhood.isOpaqueFullCubeLocal(lx, y, lz, scratch)) {
                        depth[cellIdx] = 2;
                        if (tail == queue.length) {
                            queue = Arrays.copyOf(queue, queue.length << 1);
                        }
                        queue[tail++] = cellIdx;
                    }
                }

                if (top <= maxY) {
                    int topIdx = ((top - minY) << LAYER_SHIFT) | col;
                    if (depth[topIdx] == 0 && !neighborhood.isOpaqueFullCubeLocal(lx, top, lz, scratch)) {
                        depth[topIdx] = 2;
                        if (tail == queue.length) {
                            queue = Arrays.copyOf(queue, queue.length << 1);
                        }
                        queue[tail++] = topIdx;
                    }
                }
            }
        }

        int maxStoredDepth = MAX_PROPAGATION_DEPTH + 1;
        while (head < tail) {
            int cellIdx = queue[head++];
            int nextDepth = depth[cellIdx] + 1;
            if (nextDepth > maxStoredDepth) {
                continue;
            }

            int gy = cellIdx >>> LAYER_SHIFT;
            int rem = cellIdx & (LAYER_SIZE - 1);
            int gz = rem >>> GRID_SHIFT;
            int gx = rem & (GRID_SIZE - 1);
            int lx = gx - MARGIN;
            int lz = gz - MARGIN;
            int worldY = minY + gy;

            if (gx > 0) {
                int nIdx = cellIdx - 1;
                if (depth[nIdx] == 0 && !neighborhood.isOpaqueFullCubeLocal(lx - 1, worldY, lz, scratch)) {
                    depth[nIdx] = (byte) nextDepth;
                    if (tail == queue.length) {
                        queue = Arrays.copyOf(queue, queue.length << 1);
                    }
                    queue[tail++] = nIdx;
                }
            }
            if (gx < GRID_SIZE - 1) {
                int nIdx = cellIdx + 1;
                if (depth[nIdx] == 0 && !neighborhood.isOpaqueFullCubeLocal(lx + 1, worldY, lz, scratch)) {
                    depth[nIdx] = (byte) nextDepth;
                    if (tail == queue.length) {
                        queue = Arrays.copyOf(queue, queue.length << 1);
                    }
                    queue[tail++] = nIdx;
                }
            }
            if (gz > 0) {
                int nIdx = cellIdx - GRID_SIZE;
                if (depth[nIdx] == 0 && !neighborhood.isOpaqueFullCubeLocal(lx, worldY, lz - 1, scratch)) {
                    depth[nIdx] = (byte) nextDepth;
                    if (tail == queue.length) {
                        queue = Arrays.copyOf(queue, queue.length << 1);
                    }
                    queue[tail++] = nIdx;
                }
            }
            if (gz < GRID_SIZE - 1) {
                int nIdx = cellIdx + GRID_SIZE;
                if (depth[nIdx] == 0 && !neighborhood.isOpaqueFullCubeLocal(lx, worldY, lz + 1, scratch)) {
                    depth[nIdx] = (byte) nextDepth;
                    if (tail == queue.length) {
                        queue = Arrays.copyOf(queue, queue.length << 1);
                    }
                    queue[tail++] = nIdx;
                }
            }
            if (gy > 0) {
                int nIdx = cellIdx - LAYER_SIZE;
                if (depth[nIdx] == 0 && !neighborhood.isOpaqueFullCubeLocal(lx, worldY - 1, lz, scratch)) {
                    depth[nIdx] = (byte) nextDepth;
                    if (tail == queue.length) {
                        queue = Arrays.copyOf(queue, queue.length << 1);
                    }
                    queue[tail++] = nIdx;
                }
            }
            if (gy < maxSolidGy) {
                int nIdx = cellIdx + LAYER_SIZE;
                if (depth[nIdx] == 0 && !neighborhood.isOpaqueFullCubeLocal(lx, worldY + 1, lz, scratch)) {
                    depth[nIdx] = (byte) nextDepth;
                    if (tail == queue.length) {
                        queue = Arrays.copyOf(queue, queue.length << 1);
                    }
                    queue[tail++] = nIdx;
                }
            }
        }

        return new GridVisibilityMask(minY, depth);
    }

    private static final class GridVisibilityMask implements ChunkVisibilityMask {
        private final int minY;
        private final byte[] depth;

        private GridVisibilityMask(int minY, byte[] depth) {
            this.minY = minY;
            this.depth = depth;
        }

        @Override
        public boolean isCellExposed(int localX, int worldY, int localZ) {
            int gy = worldY - minY;
            int idx = (gy << LAYER_SHIFT) | ((localZ + MARGIN) << GRID_SHIFT) | (localX + MARGIN);
            return depth[idx] != 0;
        }

        @Override
        public boolean hasExposedNeighbor(int localX, int worldY, int localZ) {
            int gy = worldY - minY;
            int idx = (gy << LAYER_SHIFT) | ((localZ + MARGIN) << GRID_SHIFT) | (localX + MARGIN);
            return depth[idx + LAYER_SIZE] != 0
                    || (gy > 0 && depth[idx - LAYER_SIZE] != 0)
                    || depth[idx + 1] != 0
                    || depth[idx - 1] != 0
                    || depth[idx + GRID_SIZE] != 0
                    || depth[idx - GRID_SIZE] != 0;
        }
    }
}