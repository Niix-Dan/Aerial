package com.niixlabs.aerial.api.chunk;

import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class ChunkVolumeSnapshot {
    private static final int CHUNK_SIZE = 16;
    private static final int BIOME_GRID = 4;

    private final int chunkX;
    private final int chunkZ;
    private final int statusIndex;
    private final int minY;
    private final int maxY;
    private final int[] columnTops;
    private final BlockState[] blocks;
    private final Biome[] biomes;

    public ChunkVolumeSnapshot(
            int chunkX,
            int chunkZ,
            int statusIndex,
            int minY,
            int maxY,
            int[] columnTops,
            BlockState[] blocks,
            Biome[] biomes
    ) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.statusIndex = statusIndex;
        this.minY = minY;
        this.maxY = maxY;
        this.columnTops = columnTops;
        this.blocks = blocks;
        this.biomes = biomes;
    }

    public static int chunkSize() {
        return CHUNK_SIZE;
    }

    public int chunkX() {
        return chunkX;
    }

    public int chunkZ() {
        return chunkZ;
    }

    public int statusIndex() {
        return statusIndex;
    }

    public int minY() {
        return minY;
    }

    public int maxY() {
        return maxY;
    }

    public int columnTop(int localX, int localZ) {
        return columnTops[(localZ << 4) | localX];
    }

    public BlockState getBlockState(int localX, int worldY, int localZ) {
        int colIdx = (localZ << 4) | localX;
        if (worldY > columnTops[colIdx] || worldY > maxY) {
            return Blocks.AIR.defaultBlockState();
        }
        if (worldY < minY) {
            return Blocks.STONE.defaultBlockState();
        }
        BlockState state = blocks[((worldY - minY) << 8) | colIdx];
        return state != null ? state : Blocks.AIR.defaultBlockState();
    }

    public Biome getBiome(int localX, int localZ) {
        int qx = (localX >> 2) & (BIOME_GRID - 1);
        int qz = (localZ >> 2) & (BIOME_GRID - 1);
        return biomes[(qz << 2) | qx];
    }
}