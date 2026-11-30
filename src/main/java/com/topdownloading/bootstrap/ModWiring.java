package com.topdownloading.bootstrap;

import com.topdownloading.api.chunk.ChunkVolumeExtractor;
import com.topdownloading.api.chunk.ChunkVolumeSink;
import com.topdownloading.api.chunk.ChunkVolumeSource;
import com.topdownloading.api.chunk.PlayerAnchorResolver;
import com.topdownloading.api.chunk.PreloadedChunkScanner;
import com.topdownloading.api.config.CameraConfigView;
import com.topdownloading.api.config.GeneralConfigView;
import com.topdownloading.api.config.HudConfigView;
import com.topdownloading.api.config.MutableConfigStore;
import com.topdownloading.api.config.RenderingConfigView;
import com.topdownloading.client.config.NeoForgeClientConfig;
import com.topdownloading.core.chunk.ChunkVolumeSession;
import com.topdownloading.core.chunk.SavedPlayerAnchorResolver;
import com.topdownloading.core.chunk.ServerPreloadedChunkScanner;
import com.topdownloading.core.chunk.SurfaceChunkVolumeExtractor;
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