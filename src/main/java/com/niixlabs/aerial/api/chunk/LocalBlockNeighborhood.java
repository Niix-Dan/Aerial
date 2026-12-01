package com.niixlabs.aerial.api.chunk;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public interface LocalBlockNeighborhood extends BlockAndTintGetter {
    boolean hasChunkAtLocal(int localX, int localZ);

    int getColumnTopLocal(int localX, int localZ);

    BlockState getBlockStateLocal(int localX, int worldY, int localZ);

    boolean isOpaqueFullCubeLocal(int localX, int worldY, int localZ, BlockPos.MutableBlockPos scratchPos);
}