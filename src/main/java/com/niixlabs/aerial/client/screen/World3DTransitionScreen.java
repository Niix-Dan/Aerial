package com.niixlabs.aerial.client.screen;

import com.niixlabs.aerial.api.transition.WorldTransitionController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

public final class World3DTransitionScreen extends Screen {
    private static final long MAX_WAIT_MILLIS = 20_000L;

    private final BooleanSupplier levelReceived;
    private final WorldTransitionController transitionController;
    private final long openedAtMillis;

    public World3DTransitionScreen(
            BooleanSupplier levelReceived,
            WorldTransitionController transitionController
    ) {
        super(Component.empty());
        this.levelReceived = levelReceived;
        this.transitionController = transitionController;
        this.openedAtMillis = System.currentTimeMillis();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (transitionController.isTransitionComplete()) {
            transitionController.finishAndCleanup();
            mc.setScreen(null);
            return;
        }
        if (!transitionController.isDiving()) {
            long elapsed = System.currentTimeMillis() - openedAtMillis;
            boolean ready = levelReceived == null || levelReceived.getAsBoolean();
            boolean hasPlayer = mc.player != null && mc.level != null;

            if (ready && hasPlayer && transitionController.isShowcaseSatisfied(elapsed)) {
                transitionController.startDiveToPlayer(mc.player);
                if (transitionController.isTransitionComplete()) {
                    transitionController.finishAndCleanup();
                    mc.setScreen(null);
                }
            } else if (elapsed > MAX_WAIT_MILLIS) {
                transitionController.finishAndCleanup();
                mc.setScreen(null);
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.flush();
        int progress = transitionController.isMultiplayerReceiving() ? -1 : 100;
        transitionController.tickAndRender(guiGraphics, this.width, this.height, progress);
        if (transitionController.isTransitionComplete()) {
            transitionController.finishAndCleanup();
            Minecraft.getInstance().setScreen(null);
        }
    }
}