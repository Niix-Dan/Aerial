package com.topdownloading;

import com.topdownloading.bootstrap.ClientBootstrap;
import com.topdownloading.bootstrap.ModWiring;
import com.topdownloading.bootstrap.ServerBootstrap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(TopDownLoadingMod.MOD_ID)
public final class TopDownLoadingMod {
    public static final String MOD_ID = "topdownloading";

    public TopDownLoadingMod(IEventBus modEventBus, ModContainer modContainer) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modContainer.registerConfig(ModConfig.Type.CLIENT, ModWiring.clientConfigSpec());
            ServerBootstrap.register();
            ClientBootstrap.register(modContainer);
        }
    }
}