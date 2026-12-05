package com.niixlabs.aerial.mixin;

import com.niixlabs.aerial.api.chunk.SessionAnchor;
import com.niixlabs.aerial.bootstrap.ModWiring;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkStep.class)
public abstract class ChunkStepMixin {
    @Inject(method = "apply", at = @At("RETURN"), cancellable = true)
    private void aerial$onStepApplied(
            WorldGenContext worldGenContext,
            StaticCache2D<GenerationChunkHolder> cache,
            ChunkAccess chunk,
            CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir
    ) {
        if (!ModWiring.generalConfig().enableSingleplayer() || !ModWiring.volumeSink().isActive()) {
            return;
        }
        SessionAnchor anchor = ModWiring.volumeSink().getAnchor();
        if (!anchor.dimension().equals(worldGenContext.level().dimension())) {
            return;
        }
        ChunkStep self = (ChunkStep) (Object) this;
        int captureRadius = ModWiring.generalConfig().captureRadiusChunks();
        int chunkDistance = chunk.getPos().getChessboardDistance(anchor.chunkPos());
        int maxCaptureDistance = captureRadius
                + (self.targetStatus() == ChunkStatus.FEATURES ? 1 : 0);
        if (chunkDistance > maxCaptureDistance) {
            return;
        }
        CompletableFuture<ChunkAccess> original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        int cutoffY = anchor.ceilingCutoffY();
        cir.setReturnValue(original.thenApply(result -> {
            if (result == null || !ModWiring.volumeSink().isActive()) {
                return result;
            }

            if (result.getPos().getChessboardDistance(anchor.chunkPos()) <= captureRadius) {
                ModWiring.volumeExtractor()
                        .extract(result, self.targetStatus(), cutoffY)
                        .ifPresent(ModWiring.volumeSink()::publish);
            }

            if (self.targetStatus() == ChunkStatus.FEATURES) {
                cache.forEach(holder -> {
                    if (holder == null || holder.getPos().getChessboardDistance(result.getPos()) > 1
                            || holder.getPos().getChessboardDistance(anchor.chunkPos()) > captureRadius) {
                        return;
                    }
                    ChunkStatus status = holder.getLatestStatus();
                    if (status == null || status.getIndex() < ChunkStatus.FEATURES.getIndex()) {
                        return;
                    }
                    ChunkAccess affectedChunk = holder.getChunkIfPresent(status);
                    if (affectedChunk != null
                            && !affectedChunk.getPos().equals(result.getPos())
                            && ModWiring.volumeSource().findSnapshot(
                                    affectedChunk.getPos().x,
                                    affectedChunk.getPos().z
                            ) != null) {
                        ChunkStatus snapshotStatus = status == ChunkStatus.FULL
                                ? ChunkStatus.FULL
                                : ChunkStatus.FEATURES;
                        ModWiring.volumeExtractor()
                                .extract(affectedChunk, snapshotStatus, cutoffY)
                                .ifPresent(ModWiring.volumeSink()::publish);
                    }
                });
            }
            return result;
        }));
    }
}