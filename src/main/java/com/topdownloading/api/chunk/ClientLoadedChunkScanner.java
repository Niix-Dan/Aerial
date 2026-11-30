package com.topdownloading.api.chunk;

import net.minecraft.client.multiplayer.ClientLevel;

public interface ClientLoadedChunkScanner {
    void captureLoadedChunks(ClientLevel level, SessionAnchor anchor);
}