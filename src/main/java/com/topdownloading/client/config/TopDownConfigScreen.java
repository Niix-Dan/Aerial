package com.topdownloading.client.config;

import com.topdownloading.api.config.HudAnchor;
import com.topdownloading.api.config.MutableConfigStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class TopDownConfigScreen extends Screen {
    private static final int HEADER_HEIGHT = 54;
    private static final int FOOTER_HEIGHT = 36;
    private static final int ITEM_HEIGHT = 26;

    private final Screen parent;
    private final MutableConfigStore config;
    private ConfigCategoryTab activeTab = ConfigCategoryTab.GENERAL;
    private ConfigEntryList entryList;

    public TopDownConfigScreen(Screen parent, MutableConfigStore config) {
        super(Component.translatable("gui.topdownloading.config.title"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    protected void init() {
        buildTabButtons();

        int listHeight = Math.max(60, this.height - HEADER_HEIGHT - FOOTER_HEIGHT);
        entryList = new ConfigEntryList(this.minecraft, this.width, listHeight, HEADER_HEIGHT, ITEM_HEIGHT);
        populateEntries();
        addRenderableWidget(entryList);

        buildFooterButtons();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        config.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }

    private void buildTabButtons() {
        ConfigCategoryTab[] tabs = ConfigCategoryTab.values();
        int gap = 4;
        int tabWidth = 66;
        int totalWidth = (tabs.length * tabWidth) + ((tabs.length - 1) * gap);
        int startX = (this.width - totalWidth) / 2;

        for (int i = 0; i < tabs.length; i++) {
            ConfigCategoryTab tab = tabs[i];
            int x = startX + (i * (tabWidth + gap));
            Button button = Button.builder(tabLabel(tab), btn -> selectTab(tab))
                    .bounds(x, 26, tabWidth, 20)
                    .build();
            button.active = tab != activeTab;
            addRenderableWidget(button);
        }
    }

    private void buildFooterButtons() {
        int y = this.height - 28;
        int buttonWidth = 104;
        int gap = 8;
        int totalWidth = (buttonWidth * 2) + gap;
        int startX = (this.width - totalWidth) / 2;

        addRenderableWidget(Button.builder(Component.translatable("gui.topdownloading.config.reset_tab"), btn -> resetCurrentTab())
                .bounds(startX, y, buttonWidth, 20)
                .build());

        addRenderableWidget(Button.builder(Component.translatable("gui.topdownloading.config.save_exit"), btn -> onClose())
                .bounds(startX + buttonWidth + gap, y, buttonWidth, 20)
                .build());
    }

    private void selectTab(ConfigCategoryTab tab) {
        this.activeTab = tab;
        rebuildWidgets();
    }

    private void resetCurrentTab() {
        switch (activeTab) {
            case GENERAL -> config.resetGeneralDefaults();
            case CAMERA -> config.resetCameraDefaults();
            case RENDERING -> config.resetRenderingDefaults();
            case HUD -> config.resetHudDefaults();
            case TELEMETRY -> config.resetTelemetryDefaults();
        }
        config.save();
        rebuildWidgets();
    }

    private void populateEntries() {
        entryList.clearAllEntries();
        switch (activeTab) {
            case GENERAL -> populateGeneral();
            case CAMERA -> populateCamera();
            case RENDERING -> populateRendering();
            case HUD -> populateHud();
            case TELEMETRY -> populateTelemetry();
        }
    }

    private void populateGeneral() {
        var general = config.general();
        entryList.addSection(t("gui.topdownloading.section.modes"));
        entryList.addToggle(t("gui.topdownloading.option.enable_sp"), general.enableSingleplayer(), config::setEnableSingleplayer);
        entryList.addToggle(t("gui.topdownloading.option.enable_mp"), general.enableMultiplayer(), config::setEnableMultiplayer);
        entryList.addToggle(t("gui.topdownloading.option.enable_dive"), general.enableDiveAnimation(), config::setEnableDiveAnimation);

        entryList.addSection(t("gui.topdownloading.section.capture"));
        entryList.addIntSlider(t("gui.topdownloading.option.capture_radius"), general.captureRadiusChunks(), 4, 24, " ch", config::setCaptureRadiusChunks);
        entryList.addToggle(t("gui.topdownloading.option.enable_cutaway"), general.enableCeilingCutaway(), config::setEnableCeilingCutaway);
        entryList.addIntSlider(t("gui.topdownloading.option.cutaway_offset"), general.ceilingCutawayOffset(), 4, 48, " bl", config::setCeilingCutawayOffset);

        entryList.addSection(t("gui.topdownloading.section.multiplayer"));
        entryList.addIntSlider(t("gui.topdownloading.option.mp_min_showcase"), general.multiplayerMinShowcaseMillis(), 0, 5000, " ms", config::setMultiplayerMinShowcaseMillis);
        entryList.addIntSlider(t("gui.topdownloading.option.mp_target_chunks"), general.multiplayerTargetChunks(), 4, 144, " ch", config::setMultiplayerTargetChunks);
    }

    private void populateCamera() {
        var camera = config.camera();
        entryList.addSection(t("gui.topdownloading.section.orbit"));
        entryList.addDoubleSlider(t("gui.topdownloading.option.orbit_speed"), camera.orbitSpeedRadPerSec(), -2.0, 2.0, 2, " rad/s", config::setOrbitSpeedRadPerSec);
        entryList.addDoubleSlider(t("gui.topdownloading.option.open_orbit_radius"), camera.openOrbitRadius(), 0.0, 200.0, 0, " bl", config::setOpenOrbitRadius);
        entryList.addDoubleSlider(t("gui.topdownloading.option.cutaway_orbit_radius"), camera.cutawayOrbitRadius(), 0.0, 120.0, 0, " bl", config::setCutawayOrbitRadius);
        entryList.addDoubleSlider(t("gui.topdownloading.option.min_open_y"), camera.minOpenCameraY(), 64.0, 420.0, 0, " Y", config::setMinOpenCameraY);
        entryList.addDoubleSlider(t("gui.topdownloading.option.open_clearance"), camera.openClearanceAboveAnchor(), 24.0, 260.0, 0, " bl", config::setOpenClearanceAboveAnchor);
        entryList.addDoubleSlider(t("gui.topdownloading.option.cutaway_clearance"), camera.cutawayClearanceAboveAnchor(), 12.0, 120.0, 0, " bl", config::setCutawayClearanceAboveAnchor);
        entryList.addDoubleSlider(t("gui.topdownloading.option.orbit_fov"), camera.orbitFov(), 25.0, 110.0, 0, " deg", config::setOrbitFov);

        entryList.addSection(t("gui.topdownloading.section.dive"));
        entryList.addDoubleSlider(t("gui.topdownloading.option.dive_duration"), camera.diveDurationSeconds(), 0.2, 6.0, 2, " s", config::setDiveDurationSeconds);
        entryList.addDoubleSlider(t("gui.topdownloading.option.handoff_fade"), camera.handoffFadeStart(), 0.1, 0.95, 2, "", config::setHandoffFadeStart);
    }

    private void populateRendering() {
        var rendering = config.rendering();
        entryList.addSection(t("gui.topdownloading.section.meshing"));
        entryList.addIntSlider(t("gui.topdownloading.option.max_dispatch"), rendering.maxDispatchPerFrame(), 1, 64, "", config::setMaxDispatchPerFrame);
        entryList.addIntSlider(t("gui.topdownloading.option.max_uploads"), rendering.maxUploadsPerFrame(), 1, 64, "", config::setMaxUploadsPerFrame);
        entryList.addIntSlider(t("gui.topdownloading.option.underground_margin"), rendering.undergroundDepthMargin(), 8, 128, " bl", config::setUndergroundDepthMargin);

        entryList.addSection(t("gui.topdownloading.section.fog_sky"));
        entryList.addDoubleSlider(t("gui.topdownloading.option.far_plane"), rendering.farPlane(), 180.0, 2048.0, 0, " bl", config::setFarPlane);
        entryList.addDoubleSlider(t("gui.topdownloading.option.fog_start"), rendering.fogStart(), 32.0, 1500.0, 0, " bl", config::setFogStart);
        entryList.addDoubleSlider(t("gui.topdownloading.option.fog_end"), rendering.fogEnd(), 64.0, 2048.0, 0, " bl", config::setFogEnd);
        entryList.addToggle(t("gui.topdownloading.option.use_custom_sky"), rendering.useCustomSkyColor(), config::setUseCustomSkyColor);
        entryList.addColorHex(t("gui.topdownloading.option.custom_sky_hex"), config.getCustomSkyColorHex(), 0xFF8FBDF5, config::setCustomSkyColorHex);
    }

    private void populateHud() {
        var hud = config.hud();
        entryList.addSection(t("gui.topdownloading.section.hud_layout"));
        entryList.addToggle(t("gui.topdownloading.option.hud_enabled"), hud.enabled(), config::setHudEnabled);
        entryList.addToggle(t("gui.topdownloading.option.hide_during_dive"), hud.hideDuringDive(), config::setHideHudDuringDive);
        entryList.addEnum(t("gui.topdownloading.option.hud_anchor"), HudAnchor.values(), hud.anchor(), TopDownConfigScreen::anchorLabel, config::setHudAnchor);
        entryList.addIntField(t("gui.topdownloading.option.hud_offset_x"), hud.offsetX(), -2000, 2000, config::setHudOffsetX);
        entryList.addIntField(t("gui.topdownloading.option.hud_offset_y"), hud.offsetY(), -2000, 2000, config::setHudOffsetY);
        entryList.addIntSlider(t("gui.topdownloading.option.hud_panel_width"), hud.panelWidth(), 160, 640, " px", config::setHudPanelWidth);
        entryList.addDoubleSlider(t("gui.topdownloading.option.hud_scale"), hud.scale(), 0.5, 2.5, 2, "x", config::setHudScale);

        entryList.addSection(t("gui.topdownloading.section.hud_colors"));
        entryList.addToggle(t("gui.topdownloading.option.hud_show_bg"), hud.showBackground(), config::setHudShowBackground);
        entryList.addToggle(t("gui.topdownloading.option.hud_show_border"), hud.showBorder(), config::setHudShowBorder);
        entryList.addColorHex(t("gui.topdownloading.option.hud_bg_hex"), config.getBackgroundColorHex(), 0xC40F172A, config::setBackgroundColorHex);
        entryList.addColorHex(t("gui.topdownloading.option.hud_border_hex"), config.getBorderColorHex(), 0xFF334155, config::setBorderColorHex);
        entryList.addColorHex(t("gui.topdownloading.option.hud_bar_bg_hex"), config.getBarBackgroundColorHex(), 0xFF1E293B, config::setBarBackgroundColorHex);
        entryList.addColorHex(t("gui.topdownloading.option.hud_bar_fill_hex"), config.getBarFillColorHex(), 0xFF4ADE80, config::setBarFillColorHex);
        entryList.addColorHex(t("gui.topdownloading.option.hud_primary_hex"), config.getPrimaryTextColorHex(), 0xFFFFFFFF, config::setPrimaryTextColorHex);
        entryList.addColorHex(t("gui.topdownloading.option.hud_secondary_hex"), config.getSecondaryTextColorHex(), 0xFF94A3B8, config::setSecondaryTextColorHex);
        entryList.addColorHex(t("gui.topdownloading.option.hud_accent_hex"), config.getAccentTextColorHex(), 0xFF38BDF8, config::setAccentTextColorHex);
    }

    private void populateTelemetry() {
        var hud = config.hud();
        entryList.addSection(t("gui.topdownloading.section.hud_header"));
        entryList.addText(t("gui.topdownloading.option.custom_header"), hud.customHeader(), 64, config::setCustomHeader);
        entryList.addToggle(t("gui.topdownloading.option.show_phase"), hud.showPhaseLabel(), config::setShowPhaseLabel);
        entryList.addToggle(t("gui.topdownloading.option.show_bar"), hud.showProgressBar(), config::setShowProgressBar);
        entryList.addToggle(t("gui.topdownloading.option.show_percent"), hud.showPercentage(), config::setShowPercentage);

        entryList.addSection(t("gui.topdownloading.section.hud_chunks"));
        entryList.addToggle(t("gui.topdownloading.option.show_chunk_counts"), hud.showChunkCounts(), config::setShowChunkCounts);
        entryList.addToggle(t("gui.topdownloading.option.show_chunk_rate"), hud.showChunkRate(), config::setShowChunkRate);
        entryList.addToggle(t("gui.topdownloading.option.show_elapsed"), hud.showElapsedTime(), config::setShowElapsedTime);
        entryList.addToggle(t("gui.topdownloading.option.show_eta"), hud.showEta(), config::setShowEta);

        entryList.addSection(t("gui.topdownloading.section.hud_world"));
        entryList.addToggle(t("gui.topdownloading.option.show_dimension"), hud.showDimension(), config::setShowDimension);
        entryList.addToggle(t("gui.topdownloading.option.show_coords"), hud.showCoordinates(), config::setShowCoordinates);

        entryList.addSection(t("gui.topdownloading.section.hud_system"));
        entryList.addToggle(t("gui.topdownloading.option.show_memory"), hud.showMemoryUsage(), config::setShowMemoryUsage);
        entryList.addToggle(t("gui.topdownloading.option.show_fps"), hud.showFps(), config::setShowFps);

        entryList.addSection(t("gui.topdownloading.section.hud_tips"));
        entryList.addToggle(t("gui.topdownloading.option.show_tips"), hud.showTips(), config::setShowTips);
        entryList.addIntSlider(t("gui.topdownloading.option.tip_interval"), hud.tipIntervalSeconds(), 1, 60, " s", config::setTipIntervalSeconds);
        entryList.addButton(
                t("gui.topdownloading.option.tips_list"),
                Component.translatable("gui.topdownloading.option.edit_tips", hud.tips().size()).getString(),
                () -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new TipsEditorScreen(this, config));
                    }
                }
        );
    }

    private static Component tabLabel(ConfigCategoryTab tab) {
        return Component.translatable("gui.topdownloading.tab." + tab.name().toLowerCase(Locale.ROOT));
    }

    private static String anchorLabel(HudAnchor anchor) {
        return t("gui.topdownloading.anchor." + anchor.name().toLowerCase(Locale.ROOT));
    }

    private static String t(String key) {
        return Component.translatable(key).getString();
    }
}