package com.topdownloading.mixin;

import com.topdownloading.api.chunk.SessionAnchor;
import com.topdownloading.bootstrap.ModWiring;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Shadow
    public abstract ServerLevel overworld();

    @Shadow
    public abstract ServerLevel getLevel(ResourceKey<Level> dimension);

    @Inject(method = "prepareLevels", at = @At("HEAD"))
    private void topdownloading$onPrepareLevels(ChunkProgressListener listener, CallbackInfo ci) {
        if (!ModWiring.generalConfig().enableSingleplayer()) {
            return;
        }
        ServerLevel overworld = this.overworld();
        if (overworld == null) {
            return;
        }
        MinecraftServer self = (MinecraftServer) (Object) this;
        SessionAnchor anchor = ModWiring.playerAnchorResolver().resolve(self);
        ModWiring.volumeSink().begin(anchor);

        ServerLevel targetLevel = this.getLevel(anchor.dimension());
        if (targetLevel != null) {
            ModWiring.preloadedChunkScanner().capturePreloadedChunks(targetLevel, anchor);
        }
    }
}