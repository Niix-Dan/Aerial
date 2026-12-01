package com.niixlabs.aerial.client.screen;

import com.niixlabs.aerial.api.transition.WorldTransitionController;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.progress.StoringChunkProgressListener;
import net.minecraft.util.Mth;

public final class World3DLoadingScreen extends Screen {
    private final StoringChunkProgressListener progressListener;
    private final WorldTransitionController transitionController;

    public World3DLoadingScreen(
            StoringChunkProgressListener progressListener,
            WorldTransitionController transitionController
    ) {
        super(Component.literal("Generating World"));
        this.progressListener = progressListener;
        this.transitionController = transitionController;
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
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.flush();
        int progress = Mth.clamp(progressListener.getProgress(), 0, 100);
        transitionController.tickAndRender(guiGraphics, this.width, this.height, progress);
    }
}