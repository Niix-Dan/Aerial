package com.niixlabs.aerial.bootstrap;

import com.niixlabs.aerial.api.chunk.ChunkVolumeExtractor;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSink;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSource;
import com.niixlabs.aerial.api.chunk.PlayerAnchorResolver;
import com.niixlabs.aerial.api.chunk.PreloadedChunkScanner;
import com.niixlabs.aerial.api.config.CameraConfigView;
import com.niixlabs.aerial.api.config.GeneralConfigView;
import com.niixlabs.aerial.api.config.HudConfigView;
import com.niixlabs.aerial.api.config.MutableConfigStore;
import com.niixlabs.aerial.api.config.RenderingConfigView;
import com.niixlabs.aerial.client.config.NeoForgeClientConfig;
import com.niixlabs.aerial.core.chunk.ChunkVolumeSession;
import com.niixlabs.aerial.core.chunk.SavedPlayerAnchorResolver;
import com.niixlabs.aerial.core.chunk.ServerPreloadedChunkScanner;
import com.niixlabs.aerial.core.chunk.SurfaceChunkVolumeExtractor;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ModWiring {
    private static final NeoForgeClientConfig CLIENT_CONFIG = new NeoForgeClientConfig();
    private static final ChunkVolumeSession VOLUME_SESSION = new ChunkVolumeSession();
    private static final ChunkVolumeExtractor VOLUME_EXTRACTOR =
            new SurfaceChunkVolumeExtractor(CLIENT_CONFIG);
    private static final PreloadedChunkScanner PRELOADED_SCANNER =
            new ServerPreloadedChunkScanner(VOLUME_EXTRACTOR, VOLUME_SESSION, CLIENT_CONFIG);
    private static final PlayerAnchorResolver PLAYER_ANCHOR_RESOLVER =
            new SavedPlayerAnchorResolver(CLIENT_CONFIG);

    private ModWiring() {
    }

    public static ModConfigSpec clientConfigSpec() {
        return CLIENT_CONFIG.spec();
    }

    public static MutableConfigStore configStore() {
        return CLIENT_CONFIG;
    }

    public static GeneralConfigView generalConfig() {
        return CLIENT_CONFIG;
    }

    public static CameraConfigView cameraConfig() {
        return CLIENT_CONFIG;
    }

    public static RenderingConfigView renderingConfig() {
        return CLIENT_CONFIG;
    }

    public static HudConfigView hudConfig() {
        return CLIENT_CONFIG;
    }

    public static ChunkVolumeSink volumeSink() {
        return VOLUME_SESSION;
    }

    public static ChunkVolumeSource volumeSource() {
        return VOLUME_SESSION;
    }

    public static ChunkVolumeExtractor volumeExtractor() {
        return VOLUME_EXTRACTOR;
    }

    public static PreloadedChunkScanner preloadedChunkScanner() {
        return PRELOADED_SCANNER;
    }

    public static PlayerAnchorResolver playerAnchorResolver() {
        return PLAYER_ANCHOR_RESOLVER;
    }
}