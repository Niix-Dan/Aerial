package com.topdownloading.mixin;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ReceivingLevelScreen.class)
public interface ReceivingLevelScreenAccessor {
    @Accessor("levelReceived")
    BooleanSupplier topdownloading$getLevelReceived();

    @Accessor("reason")
    ReceivingLevelScreen.Reason topdownloading$getReason();
}