package com.niixlabs.aerial.bootstrap;

import com.niixlabs.aerial.api.transition.WorldTransitionController;
import com.niixlabs.aerial.client.camera.CinematicDiveCamera;
import com.niixlabs.aerial.client.chunk.ClientChunkScanner;
import com.niixlabs.aerial.client.hud.ConfigurableLoadingHudRenderer;
import com.niixlabs.aerial.client.hud.SessionTelemetryTracker;
import com.niixlabs.aerial.client.rendering.ExteriorVisibilitySolver;
import com.niixlabs.aerial.client.rendering.MinecraftChunkGeometryCompiler;
import com.niixlabs.aerial.client.rendering.MinecraftWorldViewportRenderer;
import com.niixlabs.aerial.client.rendering.ThreadedChunkMeshPipeline;
import com.niixlabs.aerial.client.screen.ClientTransitionCoordinator;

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