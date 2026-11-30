package com.topdownloading.mixin;

import com.topdownloading.api.chunk.SessionAnchor;
import com.topdownloading.bootstrap.ModWiring;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkStep.class)
public abstract class ChunkStepMixin {
    @Inject(method = "apply", at = @At("RETURN"), cancellable = true)
    private void topdownloading$onStepApplied(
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
        if (chunk.getPos().getChessboardDistance(anchor.chunkPos()) > ModWiring.generalConfig().captureRadiusChunks()) {
            return;
        }
        ChunkStep self = (ChunkStep) (Object) this;
        CompletableFuture<ChunkAccess> original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        int cutoffY = anchor.ceilingCutoffY();
        cir.setReturnValue(original.thenApply(result -> {
            if (result != null && ModWiring.volumeSink().isActive()) {
                ModWiring.volumeExtractor()
                        .extract(result, self.targetStatus(), cutoffY)
                        .ifPresent(ModWiring.volumeSink()::publish);
            }
            return result;
        }));
    }
}