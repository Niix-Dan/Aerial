package com.topdownloading.client.chunk;

import com.topdownloading.api.chunk.ChunkVolumeExtractor;
import com.topdownloading.api.chunk.ChunkVolumeSink;
import com.topdownloading.api.chunk.ClientLoadedChunkScanner;
import com.topdownloading.api.chunk.SessionAnchor;
import com.topdownloading.api.config.GeneralConfigView;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class ClientChunkScanner implements ClientLoadedChunkScanner {
    private final ChunkVolumeExtractor extractor;
    private final ChunkVolumeSink sink;
    private final GeneralConfigView generalConfig;

    public ClientChunkScanner(
            ChunkVolumeExtractor extractor,
            ChunkVolumeSink sink,
            GeneralConfigView generalConfig
    ) {
        this.extractor = extractor;
        this.sink = sink;
        this.generalConfig = generalConfig;
    }

    @Override
    public void captureLoadedChunks(ClientLevel level, SessionAnchor anchor) {
        if (!anchor.dimension().equals(level.dimension())) {
            return;
        }
        int radius = generalConfig.captureRadiusChunks();
        ChunkPos center = anchor.chunkPos();
        ClientChunkCache chunkSource = level.getChunkSource();
        for (int dz = -radius; dz <= radius; dz++) {
            for (int dx = -radius; dx <= radius; dx++) {
                LevelChunk chunk = chunkSource.getChunkNow(center.x + dx, center.z + dz);
                if (chunk != null && !(chunk instanceof EmptyLevelChunk) && !chunk.isEmpty()) {
                    extractor.extract(chunk, ChunkStatus.FULL, anchor.ceilingCutoffY()).ifPresent(sink::publish);
                }
            }
        }
    }
}