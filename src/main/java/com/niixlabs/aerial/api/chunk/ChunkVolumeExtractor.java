package com.niixlabs.aerial.api.chunk;

import java.util.Optional;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkVolumeExtractor {
    Optional<ChunkVolumeSnapshot> extract(ChunkAccess chunk, ChunkStatus status, int maxExtractY);
}