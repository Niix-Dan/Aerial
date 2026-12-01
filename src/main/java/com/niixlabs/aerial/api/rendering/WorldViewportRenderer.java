package com.niixlabs.aerial.api.rendering;

import com.niixlabs.aerial.api.camera.WorldCamera3D;
import com.niixlabs.aerial.api.chunk.SessionAnchor;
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