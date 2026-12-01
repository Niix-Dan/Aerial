package com.niixlabs.aerial.core.chunk;

import com.niixlabs.aerial.api.chunk.ChunkVolumeExtractor;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSink;
import com.niixlabs.aerial.api.chunk.SessionAnchor;
import com.niixlabs.aerial.api.config.GeneralConfigView;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.neoforged.neoforge.event.level.ChunkEvent;

public final class ServerChunkLoadBridge {
    private final ChunkVolumeExtractor extractor;
    private final ChunkVolumeSink sink;
    private final GeneralConfigView generalConfig;

    public ServerChunkLoadBridge(
            ChunkVolumeExtractor extractor,
            ChunkVolumeSink sink,
            GeneralConfigView generalConfig
    ) {
        this.extractor = extractor;
        this.sink = sink;
        this.generalConfig = generalConfig;
    }

    public void onChunkLoad(ChunkEvent.Load event) {
        if (!generalConfig.enableSingleplayer() || !sink.isActive()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        SessionAnchor anchor = sink.getAnchor();
        if (!anchor.dimension().equals(level.dimension())) {
            return;
        }
        if (event.getChunk().getPos().getChessboardDistance(anchor.chunkPos()) > generalConfig.captureRadiusChunks()) {
            return;
        }
        extractor.extract(event.getChunk(), ChunkStatus.FULL, anchor.ceilingCutoffY()).ifPresent(sink::publish);
    }
}