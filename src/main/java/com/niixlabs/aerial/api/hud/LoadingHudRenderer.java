package com.niixlabs.aerial.api.hud;

import net.minecraft.client.gui.GuiGraphics;

public interface LoadingHudRenderer {
    default void reset() {
    }

    void render(GuiGraphics guiGraphics, int screenWidth, int screenHeight, LoadingMetricsSnapshot metrics);
}