package com.niixlabs.aerial.client.config;

import com.niixlabs.aerial.api.chunk.ChunkVolumeSnapshot;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSource;
import com.niixlabs.aerial.api.chunk.SessionAnchor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class MockFlatWorld implements ChunkVolumeSource {
    private static final int CHUNK_RADIUS = 8;
    private static final int MIN_Y = 60;
    private static final int MAX_Y = 72;
    private static final int SURFACE_Y = 63;

    private static final List<Tree> TREES = List.of(
            new Tree(-28, -18),
            new Tree(24, -23),
            new Tree(-18, 30),
            new Tree(35, 22)
    );

    private final SessionAnchor anchor = SessionAnchor.of(Level.OVERWORLD, 0.0, 64.0, 0.0, false);
    private final Map<Long, ChunkVolumeSnapshot> snapshots = new HashMap<>();

    MockFlatWorld() {
        for (int chunkZ = -CHUNK_RADIUS; chunkZ <= CHUNK_RADIUS; chunkZ++) {
            for (int chunkX = -CHUNK_RADIUS; chunkX <= CHUNK_RADIUS; chunkX++) {
                ChunkVolumeSnapshot snapshot = createChunk(chunkX, chunkZ);
                snapshots.put(ChunkPos.asLong(chunkX, chunkZ), snapshot);
            }
        }
    }

    List<ChunkVolumeSnapshot> snapshots() {
        return List.copyOf(snapshots.values());
    }

    @Override
    public SessionAnchor getAnchor() {
        return anchor;
    }

    @Override
    public List<ChunkVolumeSnapshot> pollDirtyChunks(int maxBatch) {
        return List.of();
    }

    @Override
    public ChunkVolumeSnapshot findSnapshot(int chunkX, int chunkZ) {
        return snapshots.get(ChunkPos.asLong(chunkX, chunkZ));
    }

    @Override
    public int getCapturedChunkCount() {
        return snapshots.size();
    }

    @Override
    public void clear() {
        snapshots.clear();
    }

    private ChunkVolumeSnapshot createChunk(int chunkX, int chunkZ) {
        int[] columnTops = new int[256];
        BlockState[] blocks = new BlockState[(MAX_Y - MIN_Y + 1) << 8];
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();

        for (int localZ = 0; localZ < 16; localZ++) {
            for (int localX = 0; localX < 16; localX++) {
                int worldX = (chunkX << 4) + localX;
                int worldZ = (chunkZ << 4) + localZ;
                int column = (localZ << 4) | localX;
                columnTops[column] = SURFACE_Y;
                setBlock(blocks, localX, 60, localZ, stone);
                setBlock(blocks, localX, 61, localZ, dirt);
                setBlock(blocks, localX, 62, localZ, dirt);
                setBlock(blocks, localX, SURFACE_Y, localZ, grass);
                addTreeBlocks(blocks, columnTops, localX, localZ, worldX, worldZ);
            }
        }

        return new ChunkVolumeSnapshot(
                chunkX,
                chunkZ,
                11,
                MIN_Y,
                MAX_Y,
                columnTops,
                blocks,
                new net.minecraft.world.level.biome.Biome[16]
        );
    }

    private void addTreeBlocks(
            BlockState[] blocks,
            int[] columnTops,
            int localX,
            int localZ,
            int worldX,
            int worldZ
    ) {
        for (Tree tree : TREES) {
            int dx = worldX - tree.x();
            int dz = worldZ - tree.z();
            if (dx == 0 && dz == 0) {
                BlockState log = Blocks.OAK_LOG.defaultBlockState();
                for (int y = SURFACE_Y + 1; y <= SURFACE_Y + 5; y++) {
                    setBlock(blocks, localX, y, localZ, log);
                }
                columnTops[(localZ << 4) | localX] = SURFACE_Y + 8;
            }
            if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2 && Math.abs(dx) + Math.abs(dz) <= 3) {
                BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState();
                for (int y = SURFACE_Y + 4; y <= SURFACE_Y + 7; y++) {
                    if (dx == 0 && dz == 0 && y <= SURFACE_Y + 5) {
                        continue;
                    }
                    setBlock(blocks, localX, y, localZ, leaves);
                }
                columnTops[(localZ << 4) | localX] = Math.max(
                        columnTops[(localZ << 4) | localX],
                        SURFACE_Y + 7
                );
            }
        }
    }

    private void setBlock(BlockState[] blocks, int localX, int worldY, int localZ, BlockState state) {
        int index = ((worldY - MIN_Y) << 8) | (localZ << 4) | localX;
        blocks[index] = state;
    }

    private record Tree(int x, int z) {
    }
}
