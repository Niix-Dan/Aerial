package com.niixlabs.aerial.api.chunk;

import net.minecraft.client.multiplayer.ClientLevel;

public interface ClientLoadedChunkScanner {
    void captureLoadedChunks(ClientLevel level, SessionAnchor anchor);
}