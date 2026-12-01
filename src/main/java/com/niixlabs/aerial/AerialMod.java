package com.niixlabs.aerial;

import com.niixlabs.aerial.bootstrap.ClientBootstrap;
import com.niixlabs.aerial.bootstrap.ModWiring;
import com.niixlabs.aerial.bootstrap.ServerBootstrap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(AerialMod.MOD_ID)
public final class AerialMod {
    public static final String MOD_ID = "aerial";

    public AerialMod(IEventBus modEventBus, ModContainer modContainer) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modContainer.registerConfig(ModConfig.Type.CLIENT, ModWiring.clientConfigSpec());
            ServerBootstrap.register();
            ClientBootstrap.register(modContainer);
        }
    }
}