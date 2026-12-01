package com.niixlabs.aerial.api.hud;

import net.minecraft.client.gui.GuiGraphics;

public interface LoadingHudRenderer {
    void render(GuiGraphics guiGraphics, int screenWidth, int screenHeight, LoadingMetricsSnapshot metrics);
}