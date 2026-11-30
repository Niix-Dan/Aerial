package com.topdownloading.bootstrap;

import com.topdownloading.core.chunk.ServerChunkLoadBridge;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;

public final class ServerBootstrap {
    private ServerBootstrap() {
    }

    public static void register() {
        ServerChunkLoadBridge bridge = new ServerChunkLoadBridge(
                ModWiring.volumeExtractor(),
                ModWiring.volumeSink(),
                ModWiring.generalConfig()
        );
        NeoForge.EVENT_BUS.addListener(ChunkEvent.Load.class, bridge::onChunkLoad);
    }
}