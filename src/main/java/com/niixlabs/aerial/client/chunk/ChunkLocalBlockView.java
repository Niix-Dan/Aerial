package com.niixlabs.aerial.client.chunk;

import com.niixlabs.aerial.api.chunk.ChunkVolumeSnapshot;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSource;
import com.niixlabs.aerial.api.chunk.LocalBlockNeighborhood;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

public final class ChunkLocalBlockView implements LocalBlockNeighborhood {
    private static final int DEFAULT_MIN_Y = -64;
    private static final int DEFAULT_HEIGHT = 384;
    private static final int FALLBACK_TINT = 0x79C05A;

    private final int centerChunkX;
    private final int centerChunkZ;
    private final ChunkVolumeSnapshot[] grid;

    public ChunkLocalBlockView(ChunkVolumeSnapshot center, ChunkVolumeSource source) {
        this.centerChunkX = center.chunkX();
        this.centerChunkZ = center.chunkZ();
        this.grid = new ChunkVolumeSnapshot[9];
        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                int index = ((dz + 1) * 3) + (dx + 1);
                this.grid[index] = (dx == 0 && dz == 0)
                        ? center
                        : source.findSnapshot(centerChunkX + dx, centerChunkZ + dz);
            }
        }
    }

    @Override
    public boolean hasChunkAtLocal(int localX, int localZ) {
        return snapshotForLocal(localX, localZ) != null;
    }

    @Override
    public int getColumnTopLocal(int localX, int localZ) {
        ChunkVolumeSnapshot snapshot = snapshotForLocal(localX, localZ);
        if (snapshot == null) {
            return DEFAULT_MIN_Y - 1;
        }
        return snapshot.columnTop(localX & 15, localZ & 15);
    }

    @Override
    public BlockState getBlockStateLocal(int localX, int worldY, int localZ) {
        ChunkVolumeSnapshot snapshot = snapshotForLocal(localX, localZ);
        if (snapshot == null) {
            return Blocks.AIR.defaultBlockState();
        }
        return snapshot.getBlockState(localX & 15, worldY, localZ & 15);
    }

    @Override
    public boolean isOpaqueFullCubeLocal(int localX, int worldY, int localZ, BlockPos.MutableBlockPos scratchPos) {
        BlockState state = getBlockStateLocal(localX, worldY, localZ);
        if (!state.canOcclude() || !state.getFluidState().isEmpty()) {
            return false;
        }
        scratchPos.set((centerChunkX << 4) + localX, worldY, (centerChunkZ << 4) + localZ);
        return state.isSolidRender(this, scratchPos);
    }

    @Override
    public float getShade(Direction direction, boolean shade) {
        if (!shade) {
            return 1.0f;
        }
        return switch (direction) {
            case DOWN -> 0.5f;
            case UP -> 1.0f;
            case NORTH, SOUTH -> 0.8f;
            case WEST, EAST -> 0.6f;
        };
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return null;
    }

    @Override
    public int getBrightness(LightLayer lightType, BlockPos pos) {
        return lightType == LightLayer.SKY ? 15 : 0;
    }

    @Override
    public int getRawBrightness(BlockPos pos, int amount) {
        return Math.max(0, 15 - amount);
    }

    @Override
    public boolean canSeeSky(BlockPos pos) {
        return true;
    }

    @Override
    public int getBlockTint(BlockPos pos, ColorResolver colorResolver) {
        ChunkVolumeSnapshot snapshot = snapshotForWorld(pos.getX(), pos.getZ());
        if (snapshot == null) {
            return FALLBACK_TINT;
        }
        Biome biome = snapshot.getBiome(pos.getX() & 15, pos.getZ() & 15);
        if (biome == null) {
            return FALLBACK_TINT;
        }
        return colorResolver.getColor(biome, pos.getX(), pos.getZ());
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        ChunkVolumeSnapshot snapshot = snapshotForWorld(pos.getX(), pos.getZ());
        if (snapshot == null) {
            return Blocks.AIR.defaultBlockState();
        }
        return snapshot.getBlockState(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    @Override
    public int getHeight() {
        return DEFAULT_HEIGHT;
    }

    @Override
    public int getMinBuildHeight() {
        return DEFAULT_MIN_Y;
    }

    private ChunkVolumeSnapshot snapshotForLocal(int localX, int localZ) {
        int relCx = (localX >> 4) + 1;
        int relCz = (localZ >> 4) + 1;
        if (relCx < 0 || relCx > 2 || relCz < 0 || relCz > 2) {
            return null;
        }
        return grid[(relCz * 3) + relCx];
    }

    private ChunkVolumeSnapshot snapshotForWorld(int worldX, int worldZ) {
        int relCx = (worldX >> 4) - centerChunkX + 1;
        int relCz = (worldZ >> 4) - centerChunkZ + 1;
        if (relCx < 0 || relCx > 2 || relCz < 0 || relCz > 2) {
            return null;
        }
        return grid[(relCz * 3) + relCx];
    }
}