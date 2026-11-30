package com.topdownloading.bootstrap;

import com.topdownloading.api.transition.WorldTransitionController;
import com.topdownloading.client.camera.CinematicDiveCamera;
import com.topdownloading.client.chunk.ClientChunkScanner;
import com.topdownloading.client.hud.ConfigurableLoadingHudRenderer;
import com.topdownloading.client.hud.SessionTelemetryTracker;
import com.topdownloading.client.rendering.ExteriorVisibilitySolver;
import com.topdownloading.client.rendering.MinecraftChunkGeometryCompiler;
import com.topdownloading.client.rendering.MinecraftWorldViewportRenderer;
import com.topdownloading.client.rendering.ThreadedChunkMeshPipeline;
import com.topdownloading.client.screen.ClientTransitionCoordinator;

public final class ClientWiring {
    private static final WorldTransitionController TRANSITION_CONTROLLER = new ClientTransitionCoordinator(
            ModWiring.volumeSink(),
            ModWiring.volumeSource(),
            new ClientChunkScanner(
                    ModWiring.volumeExtractor(),
                    ModWiring.volumeSink(),
                    ModWiring.generalConfig()
            ),
            new ThreadedChunkMeshPipeline(new MinecraftChunkGeometryCompiler(new ExteriorVisibilitySolver())),
            new CinematicDiveCamera(ModWiring.cameraConfig()),
            () -> new MinecraftWorldViewportRenderer(ModWiring.renderingConfig()),
            new SessionTelemetryTracker(),
            new ConfigurableLoadingHudRenderer(ModWiring.hudConfig()),
            ModWiring.generalConfig(),
            ModWiring.cameraConfig(),
            ModWiring.renderingConfig()
    );

    private ClientWiring() {
    }

    public static WorldTransitionController transitionController() {
        return TRANSITION_CONTROLLER;
    }
}