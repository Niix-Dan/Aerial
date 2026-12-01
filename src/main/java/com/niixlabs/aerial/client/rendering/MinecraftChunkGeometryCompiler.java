package com.niixlabs.aerial.client.rendering;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSnapshot;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSource;
import com.niixlabs.aerial.api.chunk.LocalBlockNeighborhood;
import com.niixlabs.aerial.api.rendering.ChunkGeometryCompiler;
import com.niixlabs.aerial.api.rendering.ChunkVisibilityMask;
import com.niixlabs.aerial.api.rendering.ChunkVisibilitySolver;
import com.niixlabs.aerial.api.rendering.CompiledChunkGeometry;
import com.niixlabs.aerial.client.chunk.ChunkLocalBlockView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class MinecraftChunkGeometryCompiler implements ChunkGeometryCompiler {
    private static final int OPAQUE_BUFFER_BYTES = 131072;
    private static final int TRANSLUCENT_BUFFER_BYTES = 32768;

    private final ChunkVisibilitySolver visibilitySolver;

    public MinecraftChunkGeometryCompiler(ChunkVisibilitySolver visibilitySolver) {
        this.visibilitySolver = visibilitySolver;
    }

    @Override
    public CompiledChunkGeometry compile(ChunkVolumeSnapshot snapshot, ChunkVolumeSource volumeSource) {
        LocalBlockNeighborhood blockView = new ChunkLocalBlockView(snapshot, volumeSource);
        ChunkVisibilityMask visibility = visibilitySolver.solve(snapshot, blockView);

        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        ModelBlockRenderer modelRenderer = dispatcher.getModelRenderer();
        PoseStack poseStack = new PoseStack();
        RandomSource random = RandomSource.create();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos scratch = new BlockPos.MutableBlockPos();

        int minBlockX = snapshot.chunkX() << 4;
        int minBlockZ = snapshot.chunkZ() << 4;
        int minY = snapshot.minY();
        int size = ChunkVolumeSnapshot.chunkSize();

        ByteBufferBuilder opaqueAllocator = new ByteBufferBuilder(OPAQUE_BUFFER_BYTES);
        ByteBufferBuilder translucentAllocator = new ByteBufferBuilder(TRANSLUCENT_BUFFER_BYTES);
        boolean transferredOwnership = false;

        ModelBlockRenderer.enableCaching();
        try {
            BufferBuilder opaqueBuilder = new BufferBuilder(opaqueAllocator, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
            BufferBuilder translucentBuilder = new BufferBuilder(translucentAllocator, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
            OffsetVertexConsumer opaqueFluidConsumer = new OffsetVertexConsumer(opaqueBuilder);
            OffsetVertexConsumer translucentFluidConsumer = new OffsetVertexConsumer(translucentBuilder);

            for (int z = 0; z < size; z++) {
                int worldZ = minBlockZ + z;
                for (int x = 0; x < size; x++) {
                    int worldX = minBlockX + x;
                    int topY = snapshot.columnTop(x, z);

                    for (int y = minY; y <= topY; y++) {
                        BlockState state = snapshot.getBlockState(x, y, z);
                        if (state.isAir()) {
                            continue;
                        }
                        cursor.set(worldX, y, worldZ);

                        FluidState fluidState = state.getFluidState();
                        boolean hasFluid = !fluidState.isEmpty();
                        boolean isOpaqueCube = !hasFluid && state.canOcclude() && state.isSolidRender(blockView, cursor);

                        if (isOpaqueCube) {
                            if (!visibility.hasExposedNeighbor(x, y, z)) {
                                continue;
                            }
                        } else if (!visibility.isCellExposed(x, y, z)) {
                            continue;
                        }

                        if (hasFluid && (!fluidState.isSource() || !isFluidFullyEnclosed(blockView, fluidState.getType(), x, y, z, scratch))) {
                            RenderType fluidLayer = ItemBlockRenderTypes.getRenderLayer(fluidState);
                            OffsetVertexConsumer consumer = fluidLayer == RenderType.translucent()
                                    ? translucentFluidConsumer
                                    : opaqueFluidConsumer;
                            consumer.setOffsetY(y & ~15);
                            dispatcher.renderLiquid(cursor, blockView, consumer, state, fluidState);
                        }

                        if (state.getRenderShape() == RenderShape.MODEL) {
                            BakedModel model = dispatcher.getBlockModel(state);
                            long seed = state.getSeed(cursor);
                            random.setSeed(seed);
                            ChunkRenderTypeSet renderTypes = model.getRenderTypes(state, random, ModelData.EMPTY);
                            for (RenderType renderType : renderTypes) {
                                BufferBuilder target = renderType == RenderType.translucent()
                                        ? translucentBuilder
                                        : opaqueBuilder;
                                poseStack.pushPose();
                                poseStack.translate(x, y, z);
                                modelRenderer.tesselateWithoutAO(
                                        blockView,
                                        model,
                                        state,
                                        cursor,
                                        poseStack,
                                        target,
                                        true,
                                        random,
                                        seed,
                                        OverlayTexture.NO_OVERLAY,
                                        ModelData.EMPTY,
                                        renderType
                                );
                                poseStack.popPose();
                            }
                        }
                    }
                }
            }

            MeshData opaqueData = opaqueBuilder.build();
            if (opaqueData == null) {
                opaqueAllocator.close();
                opaqueAllocator = null;
            }
            MeshData translucentData = translucentBuilder.build();
            if (translucentData == null) {
                translucentAllocator.close();
                translucentAllocator = null;
            }

            transferredOwnership = true;
            return new CompiledChunkGeometry(
                    snapshot.chunkX(),
                    snapshot.chunkZ(),
                    snapshot.minY(),
                    snapshot.maxY(),
                    opaqueData,
                    opaqueAllocator,
                    translucentData,
                    translucentAllocator
            );
        } finally {
            ModelBlockRenderer.clearCache();
            if (!transferredOwnership) {
                if (opaqueAllocator != null) {
                    opaqueAllocator.close();
                }
                if (translucentAllocator != null) {
                    translucentAllocator.close();
                }
            }
        }
    }

    private boolean isFluidFullyEnclosed(
            LocalBlockNeighborhood blockView,
            Fluid fluidType,
            int x,
            int y,
            int z,
            BlockPos.MutableBlockPos scratch
    ) {
        return isFluidNeighborCovered(blockView, fluidType, x, y + 1, z, scratch)
                && isFluidNeighborCovered(blockView, fluidType, x, y - 1, z, scratch)
                && isFluidNeighborCovered(blockView, fluidType, x + 1, y, z, scratch)
                && isFluidNeighborCovered(blockView, fluidType, x - 1, y, z, scratch)
                && isFluidNeighborCovered(blockView, fluidType, x, y, z + 1, scratch)
                && isFluidNeighborCovered(blockView, fluidType, x, y, z - 1, scratch);
    }

    private boolean isFluidNeighborCovered(
            LocalBlockNeighborhood blockView,
            Fluid fluidType,
            int x,
            int y,
            int z,
            BlockPos.MutableBlockPos scratch
    ) {
        BlockState neighbor = blockView.getBlockStateLocal(x, y, z);
        FluidState neighborFluid = neighbor.getFluidState();
        if (!neighborFluid.isEmpty() && neighborFluid.getType().isSame(fluidType)) {
            return true;
        }
        return blockView.isOpaqueFullCubeLocal(x, y, z, scratch);
    }
}