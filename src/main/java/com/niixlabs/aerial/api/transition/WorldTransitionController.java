package com.niixlabs.aerial.api.transition;

import com.niixlabs.aerial.api.camera.CameraPose;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;

import java.util.Optional;

public interface WorldTransitionController {
    void beginGenerationSession();

    void beginMultiplayerSession(ClientLevel level, LocalPlayer player);

    void enterJoiningPhase();

    void startDiveToPlayer(LocalPlayer player);

    void tickAndRender(GuiGraphics guiGraphics, int guiWidth, int guiHeight, int progressPercent);

    boolean isSessionActive();

    boolean isMultiplayerReceiving();

    boolean isShowcaseSatisfied(long elapsedMillis);

    boolean isDiving();

    boolean isTransitionComplete();

    Optional<CameraPose> activeWorldCameraOverride();

    Optional<Double> activeFovOverride();

    void finishAndCleanup();

    void abort();
}