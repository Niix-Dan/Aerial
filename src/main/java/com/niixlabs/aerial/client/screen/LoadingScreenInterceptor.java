package com.niixlabs.aerial.client.screen;

import com.niixlabs.aerial.api.config.GeneralConfigView;
import com.niixlabs.aerial.api.transition.WorldTransitionController;
import com.niixlabs.aerial.mixin.LevelLoadingScreenAccessor;
import com.niixlabs.aerial.mixin.ReceivingLevelScreenAccessor;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.server.level.progress.StoringChunkProgressListener;
import net.neoforged.neoforge.client.event.ScreenEvent;

public final class LoadingScreenInterceptor {
    private final WorldTransitionController transitionController;
    private final GeneralConfigView generalConfig;

    public LoadingScreenInterceptor(
            WorldTransitionController transitionController,
            GeneralConfigView generalConfig
    ) {
        this.transitionController = transitionController;
        this.generalConfig = generalConfig;
    }

    public void onScreenOpening(ScreenEvent.Opening event) {
        Screen next = event.getNewScreen();

        if (next instanceof LevelLoadingScreen loadingScreen) {
            if (!generalConfig.enableSingleplayer()) {
                return;
            }
            StoringChunkProgressListener listener =
                    ((LevelLoadingScreenAccessor) loadingScreen).aerial$getProgressListener();
            transitionController.beginGenerationSession();
            event.setNewScreen(new World3DLoadingScreen(listener, transitionController));
            return;
        }

        if (next instanceof ReceivingLevelScreen receivingScreen) {
            ReceivingLevelScreenAccessor accessor = (ReceivingLevelScreenAccessor) receivingScreen;
            BooleanSupplier levelReceived = accessor.aerial$getLevelReceived();

            if (transitionController.isSessionActive()) {
                transitionController.enterJoiningPhase();
                event.setNewScreen(new World3DTransitionScreen(levelReceived, transitionController));
                return;
            }

            if (canStartMultiplayerTransition(accessor.aerial$getReason())) {
                Minecraft mc = Minecraft.getInstance();
                transitionController.beginMultiplayerSession(mc.level, mc.player);
                event.setNewScreen(new World3DTransitionScreen(levelReceived, transitionController));
            }
            return;
        }

        if (!transitionController.isSessionActive()) {
            return;
        }

        if (next instanceof GenericMessageScreen || next instanceof ProgressScreen) {
            transitionController.enterJoiningPhase();
            event.setNewScreen(new World3DTransitionScreen(null, transitionController));
            return;
        }

        if (next instanceof TitleScreen || next instanceof SelectWorldScreen || next instanceof DisconnectedScreen) {
            transitionController.abort();
        }
    }

    private boolean canStartMultiplayerTransition(ReceivingLevelScreen.Reason reason) {
        if (!generalConfig.enableMultiplayer() || reason != ReceivingLevelScreen.Reason.OTHER) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.player != null;
    }
}