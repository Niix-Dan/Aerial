package com.topdownloading.bootstrap;

import com.topdownloading.api.transition.WorldTransitionController;
import com.topdownloading.client.chunk.ClientChunkLoadBridge;
import com.topdownloading.client.config.TopDownConfigScreen;
import com.topdownloading.client.screen.LoadingScreenInterceptor;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;

public final class ClientBootstrap {
    private ClientBootstrap() {
    }

    public static void register(ModContainer modContainer) {
        modContainer.registerExtensionPoint(
                IConfigScreenFactory.class,
                (container, parent) -> new TopDownConfigScreen(parent, ModWiring.configStore())
        );

        WorldTransitionController controller = ClientWiring.transitionController();
        LoadingScreenInterceptor interceptor = new LoadingScreenInterceptor(
                controller,
                ModWiring.generalConfig()
        );
        ClientChunkLoadBridge clientChunkBridge = new ClientChunkLoadBridge(
                controller,
                ModWiring.volumeExtractor(),
                ModWiring.volumeSink(),
                ModWiring.generalConfig()
        );

        NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, interceptor::onScreenOpening);
        NeoForge.EVENT_BUS.addListener(ChunkEvent.Load.class, clientChunkBridge::onClientChunkLoad);
        NeoForge.EVENT_BUS.addListener(ViewportEvent.ComputeFov.class, event ->
                controller.activeFovOverride().ifPresent(event::setFOV)
        );
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event ->
                controller.abort()
        );
    }
}