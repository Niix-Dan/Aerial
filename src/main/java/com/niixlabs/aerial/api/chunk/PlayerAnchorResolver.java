package com.niixlabs.aerial.api.chunk;

import net.minecraft.server.MinecraftServer;

public interface PlayerAnchorResolver {
    SessionAnchor resolve(MinecraftServer server);
}