package com.niixlabs.aerial.api.chunk;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;

import java.util.Optional;

public interface ChunkVolumeExtractor {
    Optional<ChunkVolumeSnapshot> extract(ChunkAccess chunk, ChunkStatus status, int maxExtractY);
}