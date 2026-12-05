package com.niixlabs.aerial.core.chunk;

import com.niixlabs.aerial.api.chunk.ChunkVolumeExtractor;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSnapshot;
import com.niixlabs.aerial.api.config.RenderingConfigView;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Optional;
import java.util.Set;

public final class SurfaceChunkVolumeExtractor implements ChunkVolumeExtractor {
    private static final int CHUNK_SIZE = 16;
    private static final int BASE_DEPTH_CUTOFF = 0;
    private static final Set<ChunkStatus> OBSERVED_STATUSES = Set.of(
            ChunkStatus.NOISE,
            ChunkStatus.SURFACE,
            ChunkStatus.FEATURES,
            ChunkStatus.FULL
    );

    private final RenderingConfigView renderingConfig;

    public SurfaceChunkVolumeExtractor(RenderingConfigView renderingConfig) {
        this.renderingConfig = renderingConfig;
    }

    @Override
    public Optional<ChunkVolumeSnapshot> extract(ChunkAccess chunk, ChunkStatus status, int maxExtractY) {
        if (!OBSERVED_STATUSES.contains(status)) {
            return Optional.empty();
        }
        int highestSection = chunk.getHighestFilledSectionIndex();
        if (highestSection < 0) {
            return Optional.empty();
        }

        LevelChunkSection[] sections = chunk.getSections();
        ChunkPos pos = chunk.getPos();
        int minBuildY = chunk.getMinBuildHeight();
        int maxBuildY = chunk.getMaxBuildHeight() - 1;
        int effectiveMaxY = clamp(maxExtractY, minBuildY, maxBuildY);
        boolean cutaway = effectiveMaxY < maxBuildY;

        int maxScanSection = Math.min(highestSection, chunk.getSectionIndex(effectiveMaxY));
        if (maxScanSection < 0) {
            return Optional.empty();
        }

        Heightmap.Types surfaceType = cutaway ? null : resolveSurfaceHeightmap(chunk, status);
        int[] columnTops = new int[CHUNK_SIZE * CHUNK_SIZE];
        int minSurfaceY = effectiveMaxY;
        int globalMaxY = minBuildY;
        long surfaceSum = 0L;

        for (int z = 0; z < CHUNK_SIZE; z++) {
            for (int x = 0; x < CHUNK_SIZE; x++) {
                int idx = (z << 4) | x;
                int rawTopY = surfaceType != null
                        ? chunk.getHeight(surfaceType, x, z)
                        : scanTopNonAirY(chunk, sections, maxScanSection, effectiveMaxY, x, z, minBuildY);
                int topY = clamp(rawTopY, minBuildY, effectiveMaxY);
                columnTops[idx] = topY;
                if (topY < minSurfaceY) {
                    minSurfaceY = topY;
                }
                if (topY > globalMaxY) {
                    globalMaxY = topY;
                }
                surfaceSum += topY;
            }
        }

        int undergroundMargin = renderingConfig.undergroundDepthMargin();
        int baseCutoff = cutaway ? Math.max(minBuildY, effectiveMaxY - undergroundMargin) : BASE_DEPTH_CUTOFF;
        int desiredMinY = Math.min(minSurfaceY - undergroundMargin, baseCutoff);
        int globalMinY = clamp(desiredMinY, minBuildY, globalMaxY);
        int height = Math.max(1, (globalMaxY - globalMinY) + 1);
        BlockState[] blocks = new BlockState[height << 8];

        int minSectionIndex = chunk.getSectionIndex(globalMinY);
        int maxSectionIndex = chunk.getSectionIndex(globalMaxY);

        for (int secIdx = minSectionIndex; secIdx <= maxSectionIndex; secIdx++) {
            LevelChunkSection section = sections[secIdx];
            if (section == null || section.hasOnlyAir()) {
                continue;
            }
            int sectionBaseY = chunk.getSectionYFromSectionIndex(secIdx) << 4;
            int startLy = Math.max(0, globalMinY - sectionBaseY);
            int endLy = Math.min(15, globalMaxY - sectionBaseY);

            for (int ly = startLy; ly <= endLy; ly++) {
                int worldY = sectionBaseY + ly;
                int yOffset = (worldY - globalMinY) << 8;
                for (int z = 0; z < CHUNK_SIZE; z++) {
                    int colRow = z << 4;
                    int blockRow = yOffset | colRow;
                    for (int x = 0; x < CHUNK_SIZE; x++) {
                        if (worldY <= columnTops[colRow | x]) {
                            blocks[blockRow | x] = section.getBlockState(x, ly, z);
                        }
                    }
                }
            }
        }

        int averageSurfaceY = (int) (surfaceSum / (CHUNK_SIZE * CHUNK_SIZE));
        Biome[] biomes = sampleBiomes(chunk, averageSurfaceY);

        return Optional.of(new ChunkVolumeSnapshot(
                pos.x,
                pos.z,
                status.getIndex(),
                globalMinY,
                globalMaxY,
                columnTops,
                blocks,
                biomes
        ));
    }

    private int scanTopNonAirY(
            ChunkAccess chunk,
            LevelChunkSection[] sections,
            int startSection,
            int effectiveMaxY,
            int localX,
            int localZ,
            int minBuildY
    ) {
        for (int secIdx = startSection; secIdx >= 0; secIdx--) {
            LevelChunkSection section = sections[secIdx];
            if (section == null || section.hasOnlyAir()) {
                continue;
            }
            int sectionBaseY = chunk.getSectionYFromSectionIndex(secIdx) << 4;
            int startLy = Math.min(15, effectiveMaxY - sectionBaseY);
            for (int ly = startLy; ly >= 0; ly--) {
                if (!section.getBlockState(localX, ly, localZ).isAir()) {
                    return sectionBaseY + ly;
                }
            }
        }
        return minBuildY;
    }

    private Heightmap.Types resolveSurfaceHeightmap(ChunkAccess chunk, ChunkStatus status) {
        if (status == ChunkStatus.FULL && chunk.hasPrimedHeightmap(Heightmap.Types.WORLD_SURFACE)) {
            return Heightmap.Types.WORLD_SURFACE;
        }
        if (chunk.hasPrimedHeightmap(Heightmap.Types.WORLD_SURFACE_WG)) {
            return Heightmap.Types.WORLD_SURFACE_WG;
        }
        return null;
    }

    private Biome[] sampleBiomes(ChunkAccess chunk, int sampleY) {
        Biome[] biomes = new Biome[16];
        int quartY = QuartPos.fromBlock(sampleY);
        for (int qz = 0; qz < 4; qz++) {
            for (int qx = 0; qx < 4; qx++) {
                Holder<Biome> holder = chunk.getNoiseBiome(qx, quartY, qz);
                if (holder != null && holder.isBound()) {
                    biomes[(qz << 2) | qx] = holder.value();
                }
            }
        }
        return biomes;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}