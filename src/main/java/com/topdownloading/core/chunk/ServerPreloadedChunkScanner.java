package com.topdownloading.core.chunk;

import com.topdownloading.api.chunk.ChunkVolumeExtractor;
import com.topdownloading.api.chunk.ChunkVolumeSink;
import com.topdownloading.api.chunk.PreloadedChunkScanner;
import com.topdownloading.api.chunk.SessionAnchor;
import com.topdownloading.api.config.GeneralConfigView;
import java.util.Comparator;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class ServerPreloadedChunkScanner implements PreloadedChunkScanner {
    private static final int PREVIEW_TICKET_RADIUS = 5;
    private static final int OVERWORLD_SPAWN_THRESHOLD = 4;
    private static final TicketType<ChunkPos> PREVIEW_TICKET = TicketType.create(
            "topdownloading_preview",
            Comparator.comparingLong(ChunkPos::toLong),
            100
    );

    private final ChunkVolumeExtractor extractor;
    private final ChunkVolumeSink sink;
    private final GeneralConfigView generalConfig;

    public ServerPreloadedChunkScanner(
            ChunkVolumeExtractor extractor,
            ChunkVolumeSink sink,
            GeneralConfigView generalConfig
    ) {
        this.extractor = extractor;
        this.sink = sink;
        this.generalConfig = generalConfig;
    }

    @Override
    public void capturePreloadedChunks(ServerLevel level, SessionAnchor anchor) {
        ServerChunkCache chunkSource = level.getChunkSource();
        ChunkPos center = anchor.chunkPos();
        boolean needsExplicitTicket = !Level.OVERWORLD.equals(anchor.dimension())
                || center.getChessboardDistance(new ChunkPos(level.getSharedSpawnPos())) > OVERWORLD_SPAWN_THRESHOLD;

        if (needsExplicitTicket) {
            chunkSource.addRegionTicket(PREVIEW_TICKET, center, PREVIEW_TICKET_RADIUS, center);
            ChunkAccess centerChunk = chunkSource.getChunk(center.x, center.z, ChunkStatus.FULL, true);
            if (centerChunk != null) {
                extractor.extract(centerChunk, ChunkStatus.FULL, anchor.ceilingCutoffY()).ifPresent(sink::publish);
            }
        }

        int radius = generalConfig.captureRadiusChunks();
        for (int dz = -radius; dz <= radius; dz++) {
            for (int dx = -radius; dx <= radius; dx++) {
                LevelChunk chunk = chunkSource.getChunkNow(center.x + dx, center.z + dz);
                if (chunk != null) {
                    extractor.extract(chunk, ChunkStatus.FULL, anchor.ceilingCutoffY()).ifPresent(sink::publish);
                }
            }
        }
    }
}