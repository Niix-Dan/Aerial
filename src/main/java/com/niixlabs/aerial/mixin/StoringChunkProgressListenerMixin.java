package com.niixlabs.aerial.mixin;

import com.niixlabs.aerial.api.chunk.SessionAnchor;
import com.niixlabs.aerial.bootstrap.ModWiring;
import com.niixlabs.aerial.client.hud.ChunkGenerationProgressTracker;
import net.minecraft.server.level.progress.StoringChunkProgressListener;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StoringChunkProgressListener.class)
public abstract class StoringChunkProgressListenerMixin {
    @Inject(method = "updateSpawnPos", at = @At("HEAD"))
    private void aerial$onUpdateSpawnPos(ChunkPos center, CallbackInfo ci) {
        if (!ModWiring.generalConfig().enableSingleplayer()) {
            return;
        }
        StoringChunkProgressListener listener = (StoringChunkProgressListener) (Object) this;
        ChunkGenerationProgressTracker.begin(this, listener.getFullDiameter());
        SessionAnchor fallback = SessionAnchor.of(
                Level.OVERWORLD,
                center.getMiddleBlockX() + 0.5,
                72.0,
                center.getMiddleBlockZ() + 0.5,
                false
        );
        ModWiring.volumeSink().beginIfInactive(fallback);
    }

    @Inject(method = "onStatusChange", at = @At("HEAD"))
    private void aerial$onStatusChange(ChunkPos pos, ChunkStatus status, CallbackInfo ci) {
        if (ModWiring.generalConfig().enableSingleplayer()) {
            StoringChunkProgressListener listener = (StoringChunkProgressListener) (Object) this;
            ChunkGenerationProgressTracker.update(this, pos, status, listener.getFullDiameter());
        }
    }

    @Inject(method = "stop", at = @At("HEAD"))
    private void aerial$onStop(CallbackInfo ci) {
        if (ChunkGenerationProgressTracker.end(this)) {
            ModWiring.volumeSink().end();
        }
    }
}