package com.topdownloading.api.rendering;

import com.topdownloading.api.camera.WorldCamera3D;
import com.topdownloading.api.chunk.SessionAnchor;
import net.minecraft.client.gui.GuiGraphics;

public interface WorldViewportRenderer extends AutoCloseable {
    void uploadGeometry(CompiledChunkGeometry geometry);

    void render(SessionAnchor anchor, WorldCamera3D camera);

    void renderWithAlpha(
            GuiGraphics guiGraphics,
            int guiWidth,
            int guiHeight,
            SessionAnchor anchor,
            WorldCamera3D camera,
            float alpha
    );

    int getMeshCount();

    @Override
    void close();
}