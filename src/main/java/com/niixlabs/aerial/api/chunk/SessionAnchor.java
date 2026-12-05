package com.niixlabs.aerial.api.chunk;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public record SessionAnchor(
        ResourceKey<Level> dimension,
        double x,
        double y,
        double z,
        boolean ceilingCutaway,
        int ceilingCutoffY
) {
    public static SessionAnchor of(
            ResourceKey<Level> dimension,
            double x,
            double y,
            double z,
            boolean hasCeiling
    ) {
        return of(dimension, x, y, z, hasCeiling, true, 14);
    }

    public static SessionAnchor of(
            ResourceKey<Level> dimension,
            double x,
            double y,
            double z,
            boolean hasCeiling,
            boolean allowCutaway,
            int cutawayOffset
    ) {
        boolean cutaway = allowCutaway && hasCeiling && y < 124.0;
        int cutoffY = cutaway ? Math.min(122, (int) Math.floor(y) + cutawayOffset) : Integer.MAX_VALUE;
        return new SessionAnchor(dimension, x, y, z, cutaway, cutoffY);
    }

    public ChunkPos chunkPos() {
        return new ChunkPos((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4);
    }
}