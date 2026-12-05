package com.niixlabs.aerial.mixin;

import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.BooleanSupplier;

@Mixin(ReceivingLevelScreen.class)
public interface ReceivingLevelScreenAccessor {
    @Accessor("levelReceived")
    BooleanSupplier aerial$getLevelReceived();

    @Accessor("reason")
    ReceivingLevelScreen.Reason aerial$getReason();
}