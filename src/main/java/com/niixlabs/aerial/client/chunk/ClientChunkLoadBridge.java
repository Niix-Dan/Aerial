package com.niixlabs.aerial.client.chunk;

import com.niixlabs.aerial.api.chunk.ChunkVolumeExtractor;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSink;
import com.niixlabs.aerial.api.chunk.SessionAnchor;
import com.niixlabs.aerial.api.config.GeneralConfigView;
import com.niixlabs.aerial.api.transition.WorldTransitionController;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.neoforged.neoforge.event.level.ChunkEvent;

public final class ClientChunkLoadBridge {
    private final WorldTransitionController transitionController;
    private final ChunkVolumeExtractor extractor;
    private final ChunkVolumeSink sink;
    private final GeneralConfigView generalConfig;

    public ClientChunkLoadBridge(
            WorldTransitionController transitionController,
            ChunkVolumeExtractor extractor,
            ChunkVolumeSink sink,
            GeneralConfigView generalConfig
    ) {
        this.transitionController = transitionController;
        this.extractor = extractor;
        this.sink = sink;
        this.generalConfig = generalConfig;
    }

    public void onClientChunkLoad(ChunkEvent.Load event) {
        if (!transitionController.isMultiplayerReceiving() || !sink.isActive()) {
            return;
        }
        if (!(event.getLevel() instanceof ClientLevel level)) {
            return;
        }
        SessionAnchor anchor = sink.getAnchor();
        if (!anchor.dimension().equals(level.dimension())) {
            return;
        }
        ChunkAccess chunk = event.getChunk();
        if (chunk instanceof EmptyLevelChunk) {
            return;
        }
        if (chunk.getPos().getChessboardDistance(anchor.chunkPos()) > generalConfig.captureRadiusChunks()) {
            return;
        }
        extractor.extract(chunk, ChunkStatus.FULL, anchor.ceilingCutoffY()).ifPresent(sink::publish);
    }
}