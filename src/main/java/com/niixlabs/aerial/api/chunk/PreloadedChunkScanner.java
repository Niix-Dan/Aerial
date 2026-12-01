package com.niixlabs.aerial.api.chunk;

import net.minecraft.server.level.ServerLevel;

public interface PreloadedChunkScanner {
    void capturePreloadedChunks(ServerLevel level, SessionAnchor anchor);
}