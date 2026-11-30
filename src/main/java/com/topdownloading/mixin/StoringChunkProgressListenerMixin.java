package com.topdownloading.mixin;

import com.topdownloading.api.chunk.SessionAnchor;
import com.topdownloading.bootstrap.ModWiring;
import net.minecraft.server.level.progress.StoringChunkProgressListener;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StoringChunkProgressListener.class)
public abstract class StoringChunkProgressListenerMixin {
    @Inject(method = "updateSpawnPos", at = @At("HEAD"))
    private void topdownloading$onUpdateSpawnPos(ChunkPos center, CallbackInfo ci) {
        if (!ModWiring.generalConfig().enableSingleplayer()) {
            return;
        }
        SessionAnchor fallback = SessionAnchor.of(
                Level.OVERWORLD,
                center.getMiddleBlockX() + 0.5,
                72.0,
                center.getMiddleBlockZ() + 0.5,
                false
        );
        ModWiring.volumeSink().beginIfInactive(fallback);
    }

    @Inject(method = "stop", at = @At("HEAD"))
    private void topdownloading$onStop(CallbackInfo ci) {
        ModWiring.volumeSink().end();
    }
}