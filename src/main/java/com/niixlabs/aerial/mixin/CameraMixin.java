package com.niixlabs.aerial.mixin;

import com.niixlabs.aerial.api.camera.CameraPose;
import com.niixlabs.aerial.bootstrap.ClientWiring;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    private boolean detached;

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "setup", at = @At("TAIL"))
    private void aerial$onCameraSetup(
            BlockGetter level,
            Entity entity,
            boolean detachedView,
            boolean thirdPersonReverse,
            float partialTick,
            CallbackInfo ci
    ) {
        Optional<CameraPose> override = ClientWiring.transitionController().activeWorldCameraOverride();
        if (override.isPresent()) {
            CameraPose pose = override.get();
            this.detached = true;
            this.setPosition(pose.x(), pose.y(), pose.z());
            this.setRotation(pose.yaw(), pose.pitch());
        }
    }
}