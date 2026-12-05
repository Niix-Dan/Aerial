package com.niixlabs.aerial.client.config;

import com.niixlabs.aerial.api.config.CameraConfigView;
import com.niixlabs.aerial.api.config.GeneralConfigView;
import com.niixlabs.aerial.api.config.HudAnchor;
import com.niixlabs.aerial.api.config.HudConfigView;
import com.niixlabs.aerial.api.config.MutableConfigStore;
import com.niixlabs.aerial.api.config.RenderingConfigView;
import java.util.ArrayList;
import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class NeoForgeClientConfig implements
        GeneralConfigView,
        CameraConfigView,
        RenderingConfigView,
        HudConfigView,
        MutableConfigStore {

    private static final boolean DEFAULT_ENABLE_SP = true;
    private static final boolean DEFAULT_ENABLE_MP = true;
    private static final boolean DEFAULT_ENABLE_DIVE = true;
    private static final boolean DEFAULT_ENABLE_CUTAWAY = true;
    private static final int DEFAULT_CUTAWAY_OFFSET = 14;
    private static final int DEFAULT_CAPTURE_RADIUS = 12;
    private static final int DEFAULT_MP_SHOWCASE_MS = 850;
    private static final int DEFAULT_MP_TARGET_CHUNKS = 36;

    private static final double DEFAULT_MIN_OPEN_CAMERA_Y = 195.0;
    private static final double DEFAULT_OPEN_CLEARANCE = 125.0;
    private static final double DEFAULT_CUTAWAY_CLEARANCE = 52.0;
    private static final double DEFAULT_OPEN_ORBIT_RADIUS = 76.0;
    private static final double DEFAULT_CUTAWAY_ORBIT_RADIUS = 34.0;
    private static final double DEFAULT_ORBIT_SPEED = 0.14;
    private static final double DEFAULT_ORBIT_FOV = 52.0;
    private static final double DEFAULT_DIVE_DURATION = 1.75;
    private static final double DEFAULT_HANDOFF_FADE_START = 0.68;

    private static final int DEFAULT_MAX_DISPATCH = 16;
    private static final int DEFAULT_MAX_UPLOADS = 12;
    private static final int DEFAULT_UNDERGROUND_MARGIN = 48;
    private static final double DEFAULT_FAR_PLANE = 900.0;
    private static final double DEFAULT_FOG_START = 240.0;
    private static final double DEFAULT_FOG_END = 560.0;
    private static final boolean DEFAULT_USE_CUSTOM_SKY = false;
    private static final String DEFAULT_CUSTOM_SKY_HEX = "#8FBDF5";

    private static final boolean DEFAULT_HUD_ENABLED = true;
    private static final boolean DEFAULT_HIDE_DURING_DIVE = true;
    private static final HudAnchor DEFAULT_HUD_ANCHOR = HudAnchor.BOTTOM_CENTER;
    private static final int DEFAULT_HUD_OFFSET_X = 0;
    private static final int DEFAULT_HUD_OFFSET_Y = -18;
    private static final int DEFAULT_HUD_WIDTH = 360;
    private static final double DEFAULT_HUD_SCALE = 1.0;
    private static final boolean DEFAULT_HUD_BG = true;
    private static final boolean DEFAULT_HUD_BORDER = true;
    private static final String DEFAULT_BG_HEX = "#D0101418";
    private static final String DEFAULT_BORDER_HEX = "#FF3C3C3C";
    private static final String DEFAULT_BAR_BG_HEX = "#FF202020";
    private static final String DEFAULT_BAR_FILL_HEX = "#FF55AA55";
    private static final String DEFAULT_PRIMARY_TEXT_HEX = "#FFFFFFFF";
    private static final String DEFAULT_SECONDARY_TEXT_HEX = "#FFB0B0B0";
    private static final String DEFAULT_ACCENT_TEXT_HEX = "#FF80D080";

    private static final String DEFAULT_CUSTOM_HEADER = "";
    private static final boolean DEFAULT_SHOW_PHASE = true;
    private static final boolean DEFAULT_SHOW_BAR = true;
    private static final boolean DEFAULT_SHOW_PERCENT = true;
    private static final boolean DEFAULT_SHOW_CHUNKS = true;
    private static final boolean DEFAULT_SHOW_RATE = true;
    private static final boolean DEFAULT_SHOW_ELAPSED = true;
    private static final boolean DEFAULT_SHOW_ETA = true;
    private static final boolean DEFAULT_SHOW_MEMORY = true;
    private static final boolean DEFAULT_SHOW_FPS = true;
    private static final boolean DEFAULT_SHOW_DIMENSION = true;
    private static final boolean DEFAULT_SHOW_COORDS = true;
    private static final boolean DEFAULT_SHOW_GENERATION_STAGES = true;
    private static final boolean DEFAULT_SHOW_COMPLETED_STAGES = true;
    private static final boolean DEFAULT_SHOW_STAGE_STRUCTURE_STARTS = true;
    private static final boolean DEFAULT_SHOW_STAGE_STRUCTURE_REFERENCES = true;
    private static final boolean DEFAULT_SHOW_STAGE_BIOMES = true;
    private static final boolean DEFAULT_SHOW_STAGE_NOISE = true;
    private static final boolean DEFAULT_SHOW_STAGE_SURFACE = true;
    private static final boolean DEFAULT_SHOW_STAGE_CARVERS = true;
    private static final boolean DEFAULT_SHOW_STAGE_FEATURES = true;
    private static final boolean DEFAULT_SHOW_STAGE_INITIALIZE_LIGHT = true;
    private static final boolean DEFAULT_SHOW_STAGE_LIGHT = true;
    private static final boolean DEFAULT_SHOW_STAGE_SPAWN = true;
    private static final boolean DEFAULT_SHOW_STAGE_FULL = true;
    private static final boolean DEFAULT_SHOW_TIPS = true;
    private static final int DEFAULT_TIP_INTERVAL = 5;
    private static final List<String> DEFAULT_TIPS = List.of(
            "TIP: Never dig straight down or straight up.",
            "TIP: Sprint jumping on ice is faster than just sprint jumping.",
            "TIP: A Lava Bucket will smelt 100 blocks "
    ); // TODO: TIPS!

    private final ModConfigSpec spec;

    private final ModConfigSpec.BooleanValue enableSingleplayer;
    private final ModConfigSpec.BooleanValue enableMultiplayer;
    private final ModConfigSpec.BooleanValue enableDiveAnimation;
    private final ModConfigSpec.BooleanValue enableCeilingCutaway;
    private final ModConfigSpec.IntValue ceilingCutawayOffset;
    private final ModConfigSpec.IntValue captureRadiusChunks;
    private final ModConfigSpec.IntValue multiplayerMinShowcaseMillis;
    private final ModConfigSpec.IntValue multiplayerTargetChunks;

    private final ModConfigSpec.DoubleValue minOpenCameraY;
    private final ModConfigSpec.DoubleValue openClearanceAboveAnchor;
    private final ModConfigSpec.DoubleValue cutawayClearanceAboveAnchor;
    private final ModConfigSpec.DoubleValue openOrbitRadius;
    private final ModConfigSpec.DoubleValue cutawayOrbitRadius;
    private final ModConfigSpec.DoubleValue orbitSpeedRadPerSec;
    private final ModConfigSpec.DoubleValue orbitFov;
    private final ModConfigSpec.DoubleValue diveDurationSeconds;
    private final ModConfigSpec.DoubleValue handoffFadeStart;

    private final ModConfigSpec.IntValue maxDispatchPerFrame;
    private final ModConfigSpec.IntValue maxUploadsPerFrame;
    private final ModConfigSpec.IntValue undergroundDepthMargin;
    private final ModConfigSpec.DoubleValue farPlane;
    private final ModConfigSpec.DoubleValue fogStart;
    private final ModConfigSpec.DoubleValue fogEnd;
    private final ModConfigSpec.BooleanValue useCustomSkyColor;
    private final ModConfigSpec.ConfigValue<String> customSkyColorHex;

    private final ModConfigSpec.BooleanValue hudEnabled;
    private final ModConfigSpec.BooleanValue hideHudDuringDive;
    private final ModConfigSpec.EnumValue<HudAnchor> hudAnchor;
    private final ModConfigSpec.IntValue hudOffsetX;
    private final ModConfigSpec.IntValue hudOffsetY;
    private final ModConfigSpec.IntValue hudPanelWidth;
    private final ModConfigSpec.DoubleValue hudScale;
    private final ModConfigSpec.BooleanValue hudShowBackground;
    private final ModConfigSpec.BooleanValue hudShowBorder;
    private final ModConfigSpec.ConfigValue<String> backgroundColorHex;
    private final ModConfigSpec.ConfigValue<String> borderColorHex;
    private final ModConfigSpec.ConfigValue<String> barBackgroundColorHex;
    private final ModConfigSpec.ConfigValue<String> barFillColorHex;
    private final ModConfigSpec.ConfigValue<String> primaryTextColorHex;
    private final ModConfigSpec.ConfigValue<String> secondaryTextColorHex;
    private final ModConfigSpec.ConfigValue<String> accentTextColorHex;

    private final ModConfigSpec.ConfigValue<String> customHeader;
    private final ModConfigSpec.BooleanValue showPhaseLabel;
    private final ModConfigSpec.BooleanValue showProgressBar;
    private final ModConfigSpec.BooleanValue showPercentage;
    private final ModConfigSpec.BooleanValue showChunkCounts;
    private final ModConfigSpec.BooleanValue showChunkRate;
    private final ModConfigSpec.BooleanValue showElapsedTime;
    private final ModConfigSpec.BooleanValue showEta;
    private final ModConfigSpec.BooleanValue showMemoryUsage;
    private final ModConfigSpec.BooleanValue showFps;
    private final ModConfigSpec.BooleanValue showDimension;
    private final ModConfigSpec.BooleanValue showCoordinates;
    private final ModConfigSpec.BooleanValue showGenerationStages;
    private final ModConfigSpec.BooleanValue showCompletedStages;
    private final ModConfigSpec.BooleanValue showStageStructureStarts;
    private final ModConfigSpec.BooleanValue showStageStructureReferences;
    private final ModConfigSpec.BooleanValue showStageBiomes;
    private final ModConfigSpec.BooleanValue showStageNoise;
    private final ModConfigSpec.BooleanValue showStageSurface;
    private final ModConfigSpec.BooleanValue showStageCarvers;
    private final ModConfigSpec.BooleanValue showStageFeatures;
    private final ModConfigSpec.BooleanValue showStageInitializeLight;
    private final ModConfigSpec.BooleanValue showStageLight;
    private final ModConfigSpec.BooleanValue showStageSpawn;
    private final ModConfigSpec.BooleanValue showStageFull;
    private final ModConfigSpec.BooleanValue showTips;
    private final ModConfigSpec.IntValue tipIntervalSeconds;
    private final ModConfigSpec.ConfigValue<List<? extends String>> tips;

    public NeoForgeClientConfig() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("general");
        this.enableSingleplayer = builder.define("enableSingleplayer", DEFAULT_ENABLE_SP);
        this.enableMultiplayer = builder.define("enableMultiplayer", DEFAULT_ENABLE_MP);
        this.enableDiveAnimation = builder.define("enableDiveAnimation", DEFAULT_ENABLE_DIVE);
        this.enableCeilingCutaway = builder.define("enableCeilingCutaway", DEFAULT_ENABLE_CUTAWAY);
        this.ceilingCutawayOffset = builder.defineInRange("ceilingCutawayOffset", DEFAULT_CUTAWAY_OFFSET, 4, 48);
        this.captureRadiusChunks = builder.defineInRange("captureRadiusChunks", DEFAULT_CAPTURE_RADIUS, 4, 24);
        this.multiplayerMinShowcaseMillis = builder.defineInRange("multiplayerMinShowcaseMillis", DEFAULT_MP_SHOWCASE_MS, 0, 5000);
        this.multiplayerTargetChunks = builder.defineInRange("multiplayerTargetChunks", DEFAULT_MP_TARGET_CHUNKS, 4, 144);
        builder.pop();

        builder.push("camera");
        this.minOpenCameraY = builder.defineInRange("minOpenCameraY", DEFAULT_MIN_OPEN_CAMERA_Y, 64.0, 420.0);
        this.openClearanceAboveAnchor = builder.defineInRange("openClearanceAboveAnchor", DEFAULT_OPEN_CLEARANCE, 24.0, 260.0);
        this.cutawayClearanceAboveAnchor = builder.defineInRange("cutawayClearanceAboveAnchor", DEFAULT_CUTAWAY_CLEARANCE, 12.0, 120.0);
        this.openOrbitRadius = builder.defineInRange("openOrbitRadius", DEFAULT_OPEN_ORBIT_RADIUS, 0.0, 200.0);
        this.cutawayOrbitRadius = builder.defineInRange("cutawayOrbitRadius", DEFAULT_CUTAWAY_ORBIT_RADIUS, 0.0, 120.0);
        this.orbitSpeedRadPerSec = builder.defineInRange("orbitSpeedRadPerSec", DEFAULT_ORBIT_SPEED, -2.0, 2.0);
        this.orbitFov = builder.defineInRange("orbitFov", DEFAULT_ORBIT_FOV, 25.0, 110.0);
        this.diveDurationSeconds = builder.defineInRange("diveDurationSeconds", DEFAULT_DIVE_DURATION, 0.2, 6.0);
        this.handoffFadeStart = builder.defineInRange("handoffFadeStart", DEFAULT_HANDOFF_FADE_START, 0.1, 0.95);
        builder.pop();

        builder.push("rendering");
        this.maxDispatchPerFrame = builder.defineInRange("maxDispatchPerFrame", DEFAULT_MAX_DISPATCH, 1, 64);
        this.maxUploadsPerFrame = builder.defineInRange("maxUploadsPerFrame", DEFAULT_MAX_UPLOADS, 1, 64);
        this.undergroundDepthMargin = builder.defineInRange("undergroundDepthMargin", DEFAULT_UNDERGROUND_MARGIN, 8, 128);
        this.farPlane = builder.defineInRange("farPlane", DEFAULT_FAR_PLANE, 180.0, 2048.0);
        this.fogStart = builder.defineInRange("fogStart", DEFAULT_FOG_START, 32.0, 1500.0);
        this.fogEnd = builder.defineInRange("fogEnd", DEFAULT_FOG_END, 64.0, 2048.0);
        this.useCustomSkyColor = builder.define("useCustomSkyColor", DEFAULT_USE_CUSTOM_SKY);
        this.customSkyColorHex = builder.define("customSkyColorHex", DEFAULT_CUSTOM_SKY_HEX);
        builder.pop();

        builder.push("hud");
        this.hudEnabled = builder.define("enabled", DEFAULT_HUD_ENABLED);
        this.hideHudDuringDive = builder.define("hideDuringDive", DEFAULT_HIDE_DURING_DIVE);
        this.hudAnchor = builder.defineEnum("anchor", DEFAULT_HUD_ANCHOR);
        this.hudOffsetX = builder.defineInRange("offsetX", DEFAULT_HUD_OFFSET_X, -2000, 2000);
        this.hudOffsetY = builder.defineInRange("offsetY", DEFAULT_HUD_OFFSET_Y, -2000, 2000);
        this.hudPanelWidth = builder.defineInRange("panelWidth", DEFAULT_HUD_WIDTH, 160, 640);
        this.hudScale = builder.defineInRange("scale", DEFAULT_HUD_SCALE, 0.5, 2.5);
        this.hudShowBackground = builder.define("showBackground", DEFAULT_HUD_BG);
        this.hudShowBorder = builder.define("showBorder", DEFAULT_HUD_BORDER);
        this.backgroundColorHex = builder.define("backgroundColorHex", DEFAULT_BG_HEX);
        this.borderColorHex = builder.define("borderColorHex", DEFAULT_BORDER_HEX);
        this.barBackgroundColorHex = builder.define("barBackgroundColorHex", DEFAULT_BAR_BG_HEX);
        this.barFillColorHex = builder.define("barFillColorHex", DEFAULT_BAR_FILL_HEX);
        this.primaryTextColorHex = builder.define("primaryTextColorHex", DEFAULT_PRIMARY_TEXT_HEX);
        this.secondaryTextColorHex = builder.define("secondaryTextColorHex", DEFAULT_SECONDARY_TEXT_HEX);
        this.accentTextColorHex = builder.define("accentTextColorHex", DEFAULT_ACCENT_TEXT_HEX);
        builder.pop();

        builder.push("telemetry");
        this.customHeader = builder.define("customHeader", DEFAULT_CUSTOM_HEADER);
        this.showPhaseLabel = builder.define("showPhaseLabel", DEFAULT_SHOW_PHASE);
        this.showProgressBar = builder.define("showProgressBar", DEFAULT_SHOW_BAR);
        this.showPercentage = builder.define("showPercentage", DEFAULT_SHOW_PERCENT);
        this.showChunkCounts = builder.define("showChunkCounts", DEFAULT_SHOW_CHUNKS);
        this.showChunkRate = builder.define("showChunkRate", DEFAULT_SHOW_RATE);
        this.showElapsedTime = builder.define("showElapsedTime", DEFAULT_SHOW_ELAPSED);
        this.showEta = builder.define("showEta", DEFAULT_SHOW_ETA);
        this.showMemoryUsage = builder.define("showMemoryUsage", DEFAULT_SHOW_MEMORY);
        this.showFps = builder.define("showFps", DEFAULT_SHOW_FPS);
        this.showDimension = builder.define("showDimension", DEFAULT_SHOW_DIMENSION);
        this.showCoordinates = builder.define("showCoordinates", DEFAULT_SHOW_COORDS);
        this.showGenerationStages = builder.define("showGenerationStages", DEFAULT_SHOW_GENERATION_STAGES);
        this.showCompletedStages = builder.define("showStageCounts", DEFAULT_SHOW_COMPLETED_STAGES);
        this.showStageStructureStarts = builder.define("showStageStructureStarts", DEFAULT_SHOW_STAGE_STRUCTURE_STARTS);
        this.showStageStructureReferences = builder.define("showStageStructureReferences", DEFAULT_SHOW_STAGE_STRUCTURE_REFERENCES);
        this.showStageBiomes = builder.define("showStageBiomes", DEFAULT_SHOW_STAGE_BIOMES);
        this.showStageNoise = builder.define("showStageNoise", DEFAULT_SHOW_STAGE_NOISE);
        this.showStageSurface = builder.define("showStageSurface", DEFAULT_SHOW_STAGE_SURFACE);
        this.showStageCarvers = builder.define("showStageCarvers", DEFAULT_SHOW_STAGE_CARVERS);
        this.showStageFeatures = builder.define("showStageFeatures", DEFAULT_SHOW_STAGE_FEATURES);
        this.showStageInitializeLight = builder.define("showStageInitializeLight", DEFAULT_SHOW_STAGE_INITIALIZE_LIGHT);
        this.showStageLight = builder.define("showStageLight", DEFAULT_SHOW_STAGE_LIGHT);
        this.showStageSpawn = builder.define("showStageSpawn", DEFAULT_SHOW_STAGE_SPAWN);
        this.showStageFull = builder.define("showStageFull", DEFAULT_SHOW_STAGE_FULL);
        this.showTips = builder.define("showTips", DEFAULT_SHOW_TIPS);
        this.tipIntervalSeconds = builder.defineInRange("tipIntervalSeconds", DEFAULT_TIP_INTERVAL, 1, 60);
        this.tips = builder.defineListAllowEmpty("tips", DEFAULT_TIPS, () -> "", entry -> entry instanceof String);
        builder.pop();

        this.spec = builder.build();
    }

    public ModConfigSpec spec() {
        return spec;
    }

    @Override
    public GeneralConfigView general() {
        return this;
    }

    @Override
    public CameraConfigView camera() {
        return this;
    }

    @Override
    public RenderingConfigView rendering() {
        return this;
    }

    @Override
    public HudConfigView hud() {
        return this;
    }

    @Override
    public boolean enableSingleplayer() {
        return read(enableSingleplayer, DEFAULT_ENABLE_SP);
    }

    @Override
    public boolean enableMultiplayer() {
        return read(enableMultiplayer, DEFAULT_ENABLE_MP);
    }

    @Override
    public boolean enableDiveAnimation() {
        return read(enableDiveAnimation, DEFAULT_ENABLE_DIVE);
    }

    @Override
    public boolean enableCeilingCutaway() {
        return read(enableCeilingCutaway, DEFAULT_ENABLE_CUTAWAY);
    }

    @Override
    public int ceilingCutawayOffset() {
        return read(ceilingCutawayOffset, DEFAULT_CUTAWAY_OFFSET);
    }

    @Override
    public int captureRadiusChunks() {
        return read(captureRadiusChunks, DEFAULT_CAPTURE_RADIUS);
    }

    @Override
    public int multiplayerMinShowcaseMillis() {
        return read(multiplayerMinShowcaseMillis, DEFAULT_MP_SHOWCASE_MS);
    }

    @Override
    public int multiplayerTargetChunks() {
        return read(multiplayerTargetChunks, DEFAULT_MP_TARGET_CHUNKS);
    }

    @Override
    public float minOpenCameraY() {
        return read(minOpenCameraY, DEFAULT_MIN_OPEN_CAMERA_Y).floatValue();
    }

    @Override
    public float openClearanceAboveAnchor() {
        return read(openClearanceAboveAnchor, DEFAULT_OPEN_CLEARANCE).floatValue();
    }

    @Override
    public float cutawayClearanceAboveAnchor() {
        return read(cutawayClearanceAboveAnchor, DEFAULT_CUTAWAY_CLEARANCE).floatValue();
    }

    @Override
    public float openOrbitRadius() {
        return read(openOrbitRadius, DEFAULT_OPEN_ORBIT_RADIUS).floatValue();
    }

    @Override
    public float cutawayOrbitRadius() {
        return read(cutawayOrbitRadius, DEFAULT_CUTAWAY_ORBIT_RADIUS).floatValue();
    }

    @Override
    public float orbitSpeedRadPerSec() {
        return read(orbitSpeedRadPerSec, DEFAULT_ORBIT_SPEED).floatValue();
    }

    @Override
    public float orbitFov() {
        return read(orbitFov, DEFAULT_ORBIT_FOV).floatValue();
    }

    @Override
    public float diveDurationSeconds() {
        return read(diveDurationSeconds, DEFAULT_DIVE_DURATION).floatValue();
    }

    @Override
    public float handoffFadeStart() {
        return read(handoffFadeStart, DEFAULT_HANDOFF_FADE_START).floatValue();
    }

    @Override
    public int maxDispatchPerFrame() {
        return read(maxDispatchPerFrame, DEFAULT_MAX_DISPATCH);
    }

    @Override
    public int maxUploadsPerFrame() {
        return read(maxUploadsPerFrame, DEFAULT_MAX_UPLOADS);
    }

    @Override
    public int undergroundDepthMargin() {
        return read(undergroundDepthMargin, DEFAULT_UNDERGROUND_MARGIN);
    }

    @Override
    public float farPlane() {
        return read(farPlane, DEFAULT_FAR_PLANE).floatValue();
    }

    @Override
    public float fogStart() {
        return read(fogStart, DEFAULT_FOG_START).floatValue();
    }

    @Override
    public float fogEnd() {
        return read(fogEnd, DEFAULT_FOG_END).floatValue();
    }

    @Override
    public boolean useCustomSkyColor() {
        return read(useCustomSkyColor, DEFAULT_USE_CUSTOM_SKY);
    }

    @Override
    public int customSkyColorRgb() {
        return parseColor(read(customSkyColorHex, DEFAULT_CUSTOM_SKY_HEX), 0x8FBDF5) & 0xFFFFFF;
    }

    @Override
    public boolean enabled() {
        return read(hudEnabled, DEFAULT_HUD_ENABLED);
    }

    @Override
    public boolean hideDuringDive() {
        return read(hideHudDuringDive, DEFAULT_HIDE_DURING_DIVE);
    }

    @Override
    public HudAnchor anchor() {
        return read(hudAnchor, DEFAULT_HUD_ANCHOR);
    }

    @Override
    public int offsetX() {
        return read(hudOffsetX, DEFAULT_HUD_OFFSET_X);
    }

    @Override
    public int offsetY() {
        return read(hudOffsetY, DEFAULT_HUD_OFFSET_Y);
    }

    @Override
    public int panelWidth() {
        return read(hudPanelWidth, DEFAULT_HUD_WIDTH);
    }

    @Override
    public float scale() {
        return read(hudScale, DEFAULT_HUD_SCALE).floatValue();
    }

    @Override
    public boolean showBackground() {
        return read(hudShowBackground, DEFAULT_HUD_BG);
    }

    @Override
    public boolean showBorder() {
        return read(hudShowBorder, DEFAULT_HUD_BORDER);
    }

    @Override
    public int backgroundColorArgb() {
        return parseColor(read(backgroundColorHex, DEFAULT_BG_HEX), 0xD0101418);
    }

    @Override
    public int borderColorArgb() {
        return parseColor(read(borderColorHex, DEFAULT_BORDER_HEX), 0xFF3C3C3C);
    }

    @Override
    public int barBackgroundColorArgb() {
        return parseColor(read(barBackgroundColorHex, DEFAULT_BAR_BG_HEX), 0xFF202020);
    }

    @Override
    public int barFillColorArgb() {
        return parseColor(read(barFillColorHex, DEFAULT_BAR_FILL_HEX), 0xFF55AA55);
    }

    @Override
    public int primaryTextColorArgb() {
        return parseColor(read(primaryTextColorHex, DEFAULT_PRIMARY_TEXT_HEX), 0xFFFFFFFF);
    }

    @Override
    public int secondaryTextColorArgb() {
        return parseColor(read(secondaryTextColorHex, DEFAULT_SECONDARY_TEXT_HEX), 0xFFB0B0B0);
    }

    @Override
    public int accentTextColorArgb() {
        return parseColor(read(accentTextColorHex, DEFAULT_ACCENT_TEXT_HEX), 0xFF80D080);
    }

    @Override
    public String customHeader() {
        return read(customHeader, DEFAULT_CUSTOM_HEADER);
    }

    @Override
    public boolean showPhaseLabel() {
        return read(showPhaseLabel, DEFAULT_SHOW_PHASE);
    }

    @Override
    public boolean showProgressBar() {
        return read(showProgressBar, DEFAULT_SHOW_BAR);
    }

    @Override
    public boolean showPercentage() {
        return read(showPercentage, DEFAULT_SHOW_PERCENT);
    }

    @Override
    public boolean showChunkCounts() {
        return read(showChunkCounts, DEFAULT_SHOW_CHUNKS);
    }

    @Override
    public boolean showChunkRate() {
        return read(showChunkRate, DEFAULT_SHOW_RATE);
    }

    @Override
    public boolean showElapsedTime() {
        return read(showElapsedTime, DEFAULT_SHOW_ELAPSED);
    }

    @Override
    public boolean showEta() {
        return read(showEta, DEFAULT_SHOW_ETA);
    }

    @Override
    public boolean showMemoryUsage() {
        return read(showMemoryUsage, DEFAULT_SHOW_MEMORY);
    }

    @Override
    public boolean showFps() {
        return read(showFps, DEFAULT_SHOW_FPS);
    }

    @Override
    public boolean showDimension() {
        return read(showDimension, DEFAULT_SHOW_DIMENSION);
    }

    @Override
    public boolean showCoordinates() {
        return read(showCoordinates, DEFAULT_SHOW_COORDS);
    }

    @Override
    public boolean showGenerationStages() {
        return read(showGenerationStages, DEFAULT_SHOW_GENERATION_STAGES);
    }

    @Override
    public boolean showCompletedStages() {
        return read(showCompletedStages, DEFAULT_SHOW_COMPLETED_STAGES);
    }

    @Override
    public boolean showStageStructureStarts() {
        return read(showStageStructureStarts, DEFAULT_SHOW_STAGE_STRUCTURE_STARTS);
    }

    @Override
    public boolean showStageStructureReferences() {
        return read(showStageStructureReferences, DEFAULT_SHOW_STAGE_STRUCTURE_REFERENCES);
    }

    @Override
    public boolean showStageBiomes() {
        return read(showStageBiomes, DEFAULT_SHOW_STAGE_BIOMES);
    }

    @Override
    public boolean showStageNoise() {
        return read(showStageNoise, DEFAULT_SHOW_STAGE_NOISE);
    }

    @Override
    public boolean showStageSurface() {
        return read(showStageSurface, DEFAULT_SHOW_STAGE_SURFACE);
    }

    @Override
    public boolean showStageCarvers() {
        return read(showStageCarvers, DEFAULT_SHOW_STAGE_CARVERS);
    }

    @Override
    public boolean showStageFeatures() {
        return read(showStageFeatures, DEFAULT_SHOW_STAGE_FEATURES);
    }

    @Override
    public boolean showStageInitializeLight() {
        return read(showStageInitializeLight, DEFAULT_SHOW_STAGE_INITIALIZE_LIGHT);
    }

    @Override
    public boolean showStageLight() {
        return read(showStageLight, DEFAULT_SHOW_STAGE_LIGHT);
    }

    @Override
    public boolean showStageSpawn() {
        return read(showStageSpawn, DEFAULT_SHOW_STAGE_SPAWN);
    }

    @Override
    public boolean showStageFull() {
        return read(showStageFull, DEFAULT_SHOW_STAGE_FULL);
    }

    @Override
    public boolean showTips() {
        return read(showTips, DEFAULT_SHOW_TIPS);
    }

    @Override
    public int tipIntervalSeconds() {
        return read(tipIntervalSeconds, DEFAULT_TIP_INTERVAL);
    }

    @Override
    public List<String> tips() {
        if (!spec.isLoaded()) {
            return DEFAULT_TIPS;
        }
        List<? extends String> raw = tips.get();
        List<String> result = new ArrayList<>(raw.size());
        for (String item : raw) {
            if (item != null && !item.isBlank()) {
                result.add(item);
            }
        }
        return result;
    }

    @Override
    public void setEnableSingleplayer(boolean value) {
        write(enableSingleplayer, value);
    }

    @Override
    public void setEnableMultiplayer(boolean value) {
        write(enableMultiplayer, value);
    }

    @Override
    public void setEnableDiveAnimation(boolean value) {
        write(enableDiveAnimation, value);
    }

    @Override
    public void setEnableCeilingCutaway(boolean value) {
        write(enableCeilingCutaway, value);
    }

    @Override
    public void setCeilingCutawayOffset(int value) {
        write(ceilingCutawayOffset, clamp(value, 4, 48));
    }

    @Override
    public void setCaptureRadiusChunks(int value) {
        write(captureRadiusChunks, clamp(value, 4, 24));
    }

    @Override
    public void setMultiplayerMinShowcaseMillis(int value) {
        write(multiplayerMinShowcaseMillis, clamp(value, 0, 5000));
    }

    @Override
    public void setMultiplayerTargetChunks(int value) {
        write(multiplayerTargetChunks, clamp(value, 4, 144));
    }

    @Override
    public void setMinOpenCameraY(double value) {
        write(minOpenCameraY, clamp(value, 64.0, 420.0));
    }

    @Override
    public void setOpenClearanceAboveAnchor(double value) {
        write(openClearanceAboveAnchor, clamp(value, 24.0, 260.0));
    }

    @Override
    public void setCutawayClearanceAboveAnchor(double value) {
        write(cutawayClearanceAboveAnchor, clamp(value, 12.0, 120.0));
    }

    @Override
    public void setOpenOrbitRadius(double value) {
        write(openOrbitRadius, clamp(value, 0.0, 200.0));
    }

    @Override
    public void setCutawayOrbitRadius(double value) {
        write(cutawayOrbitRadius, clamp(value, 0.0, 120.0));
    }

    @Override
    public void setOrbitSpeedRadPerSec(double value) {
        write(orbitSpeedRadPerSec, clamp(value, -2.0, 2.0));
    }

    @Override
    public void setOrbitFov(double value) {
        write(orbitFov, clamp(value, 25.0, 110.0));
    }

    @Override
    public void setDiveDurationSeconds(double value) {
        write(diveDurationSeconds, clamp(value, 0.2, 6.0));
    }

    @Override
    public void setHandoffFadeStart(double value) {
        write(handoffFadeStart, clamp(value, 0.1, 0.95));
    }

    @Override
    public void setMaxDispatchPerFrame(int value) {
        write(maxDispatchPerFrame, clamp(value, 1, 64));
    }

    @Override
    public void setMaxUploadsPerFrame(int value) {
        write(maxUploadsPerFrame, clamp(value, 1, 64));
    }

    @Override
    public void setUndergroundDepthMargin(int value) {
        write(undergroundDepthMargin, clamp(value, 8, 128));
    }

    @Override
    public void setFarPlane(double value) {
        write(farPlane, clamp(value, 180.0, 2048.0));
    }

    @Override
    public void setFogStart(double value) {
        write(fogStart, clamp(value, 32.0, 1500.0));
    }

    @Override
    public void setFogEnd(double value) {
        write(fogEnd, clamp(value, 64.0, 2048.0));
    }

    @Override
    public void setUseCustomSkyColor(boolean value) {
        write(useCustomSkyColor, value);
    }

    @Override
    public void setCustomSkyColorHex(String hex) {
        write(customSkyColorHex, normalizeHex(hex, DEFAULT_CUSTOM_SKY_HEX));
    }

    @Override
    public String getCustomSkyColorHex() {
        return read(customSkyColorHex, DEFAULT_CUSTOM_SKY_HEX);
    }

    @Override
    public void setHudEnabled(boolean value) {
        write(hudEnabled, value);
    }

    @Override
    public void setHideHudDuringDive(boolean value) {
        write(hideHudDuringDive, value);
    }

    @Override
    public void setHudAnchor(HudAnchor value) {
        write(hudAnchor, value);
    }

    @Override
    public void setHudOffsetX(int value) {
        write(hudOffsetX, clamp(value, -2000, 2000));
    }

    @Override
    public void setHudOffsetY(int value) {
        write(hudOffsetY, clamp(value, -2000, 2000));
    }

    @Override
    public void setHudPanelWidth(int value) {
        write(hudPanelWidth, clamp(value, 160, 640));
    }

    @Override
    public void setHudScale(double value) {
        write(hudScale, clamp(value, 0.5, 2.5));
    }

    @Override
    public void setHudShowBackground(boolean value) {
        write(hudShowBackground, value);
    }

    @Override
    public void setHudShowBorder(boolean value) {
        write(hudShowBorder, value);
    }

    @Override
    public void setBackgroundColorHex(String hex) {
        write(backgroundColorHex, normalizeHex(hex, DEFAULT_BG_HEX));
    }

    @Override
    public String getBackgroundColorHex() {
        return read(backgroundColorHex, DEFAULT_BG_HEX);
    }

    @Override
    public void setBorderColorHex(String hex) {
        write(borderColorHex, normalizeHex(hex, DEFAULT_BORDER_HEX));
    }

    @Override
    public String getBorderColorHex() {
        return read(borderColorHex, DEFAULT_BORDER_HEX);
    }

    @Override
    public void setBarBackgroundColorHex(String hex) {
        write(barBackgroundColorHex, normalizeHex(hex, DEFAULT_BAR_BG_HEX));
    }

    @Override
    public String getBarBackgroundColorHex() {
        return read(barBackgroundColorHex, DEFAULT_BAR_BG_HEX);
    }

    @Override
    public void setBarFillColorHex(String hex) {
        write(barFillColorHex, normalizeHex(hex, DEFAULT_BAR_FILL_HEX));
    }

    @Override
    public String getBarFillColorHex() {
        return read(barFillColorHex, DEFAULT_BAR_FILL_HEX);
    }

    @Override
    public void setPrimaryTextColorHex(String hex) {
        write(primaryTextColorHex, normalizeHex(hex, DEFAULT_PRIMARY_TEXT_HEX));
    }

    @Override
    public String getPrimaryTextColorHex() {
        return read(primaryTextColorHex, DEFAULT_PRIMARY_TEXT_HEX);
    }

    @Override
    public void setSecondaryTextColorHex(String hex) {
        write(secondaryTextColorHex, normalizeHex(hex, DEFAULT_SECONDARY_TEXT_HEX));
    }

    @Override
    public String getSecondaryTextColorHex() {
        return read(secondaryTextColorHex, DEFAULT_SECONDARY_TEXT_HEX);
    }

    @Override
    public void setAccentTextColorHex(String hex) {
        write(accentTextColorHex, normalizeHex(hex, DEFAULT_ACCENT_TEXT_HEX));
    }

    @Override
    public String getAccentTextColorHex() {
        return read(accentTextColorHex, DEFAULT_ACCENT_TEXT_HEX);
    }

    @Override
    public void setCustomHeader(String value) {
        write(customHeader, value != null ? value : "");
    }

    @Override
    public void setShowPhaseLabel(boolean value) {
        write(showPhaseLabel, value);
    }

    @Override
    public void setShowProgressBar(boolean value) {
        write(showProgressBar, value);
    }

    @Override
    public void setShowPercentage(boolean value) {
        write(showPercentage, value);
    }

    @Override
    public void setShowChunkCounts(boolean value) {
        write(showChunkCounts, value);
    }

    @Override
    public void setShowChunkRate(boolean value) {
        write(showChunkRate, value);
    }

    @Override
    public void setShowElapsedTime(boolean value) {
        write(showElapsedTime, value);
    }

    @Override
    public void setShowEta(boolean value) {
        write(showEta, value);
    }

    @Override
    public void setShowMemoryUsage(boolean value) {
        write(showMemoryUsage, value);
    }

    @Override
    public void setShowFps(boolean value) {
        write(showFps, value);
    }

    @Override
    public void setShowDimension(boolean value) {
        write(showDimension, value);
    }

    @Override
    public void setShowCoordinates(boolean value) {
        write(showCoordinates, value);
    }

    @Override
    public void setShowGenerationStages(boolean value) {
        write(showGenerationStages, value);
    }

    @Override
    public void setShowCompletedStages(boolean value) {
        write(showCompletedStages, value);
    }

    @Override
    public void setShowStageStructureStarts(boolean value) {
        write(showStageStructureStarts, value);
    }

    @Override
    public void setShowStageStructureReferences(boolean value) {
        write(showStageStructureReferences, value);
    }

    @Override
    public void setShowStageBiomes(boolean value) {
        write(showStageBiomes, value);
    }

    @Override
    public void setShowStageNoise(boolean value) {
        write(showStageNoise, value);
    }

    @Override
    public void setShowStageSurface(boolean value) {
        write(showStageSurface, value);
    }

    @Override
    public void setShowStageCarvers(boolean value) {
        write(showStageCarvers, value);
    }

    @Override
    public void setShowStageFeatures(boolean value) {
        write(showStageFeatures, value);
    }

    @Override
    public void setShowStageInitializeLight(boolean value) {
        write(showStageInitializeLight, value);
    }

    @Override
    public void setShowStageLight(boolean value) {
        write(showStageLight, value);
    }

    @Override
    public void setShowStageSpawn(boolean value) {
        write(showStageSpawn, value);
    }

    @Override
    public void setShowStageFull(boolean value) {
        write(showStageFull, value);
    }

    @Override
    public void setShowTips(boolean value) {
        write(showTips, value);
    }

    @Override
    public void setTipIntervalSeconds(int value) {
        write(tipIntervalSeconds, clamp(value, 1, 60));
    }

    @Override
    public void setTips(List<String> newTips) {
        List<String> sanitized = new ArrayList<>();
        if (newTips != null) {
            for (String tip : newTips) {
                if (tip != null && !tip.isBlank()) {
                    sanitized.add(tip.trim());
                }
            }
        }
        write(tips, sanitized);
    }

    @Override
    public void resetGeneralDefaults() {
        setEnableSingleplayer(DEFAULT_ENABLE_SP);
        setEnableMultiplayer(DEFAULT_ENABLE_MP);
        setEnableDiveAnimation(DEFAULT_ENABLE_DIVE);
        setEnableCeilingCutaway(DEFAULT_ENABLE_CUTAWAY);
        setCeilingCutawayOffset(DEFAULT_CUTAWAY_OFFSET);
        setCaptureRadiusChunks(DEFAULT_CAPTURE_RADIUS);
        setMultiplayerMinShowcaseMillis(DEFAULT_MP_SHOWCASE_MS);
        setMultiplayerTargetChunks(DEFAULT_MP_TARGET_CHUNKS);
    }

    @Override
    public void resetCameraDefaults() {
        setMinOpenCameraY(DEFAULT_MIN_OPEN_CAMERA_Y);
        setOpenClearanceAboveAnchor(DEFAULT_OPEN_CLEARANCE);
        setCutawayClearanceAboveAnchor(DEFAULT_CUTAWAY_CLEARANCE);
        setOpenOrbitRadius(DEFAULT_OPEN_ORBIT_RADIUS);
        setCutawayOrbitRadius(DEFAULT_CUTAWAY_ORBIT_RADIUS);
        setOrbitSpeedRadPerSec(DEFAULT_ORBIT_SPEED);
        setOrbitFov(DEFAULT_ORBIT_FOV);
        setDiveDurationSeconds(DEFAULT_DIVE_DURATION);
        setHandoffFadeStart(DEFAULT_HANDOFF_FADE_START);
    }

    @Override
    public void resetRenderingDefaults() {
        setMaxDispatchPerFrame(DEFAULT_MAX_DISPATCH);
        setMaxUploadsPerFrame(DEFAULT_MAX_UPLOADS);
        setUndergroundDepthMargin(DEFAULT_UNDERGROUND_MARGIN);
        setFarPlane(DEFAULT_FAR_PLANE);
        setFogStart(DEFAULT_FOG_START);
        setFogEnd(DEFAULT_FOG_END);
        setUseCustomSkyColor(DEFAULT_USE_CUSTOM_SKY);
        setCustomSkyColorHex(DEFAULT_CUSTOM_SKY_HEX);
    }

    @Override
    public void resetHudDefaults() {
        setHudEnabled(DEFAULT_HUD_ENABLED);
        setHideHudDuringDive(DEFAULT_HIDE_DURING_DIVE);
        setHudAnchor(DEFAULT_HUD_ANCHOR);
        setHudOffsetX(DEFAULT_HUD_OFFSET_X);
        setHudOffsetY(DEFAULT_HUD_OFFSET_Y);
        setHudPanelWidth(DEFAULT_HUD_WIDTH);
        setHudScale(DEFAULT_HUD_SCALE);
        setHudShowBackground(DEFAULT_HUD_BG);
        setHudShowBorder(DEFAULT_HUD_BORDER);
        setBackgroundColorHex(DEFAULT_BG_HEX);
        setBorderColorHex(DEFAULT_BORDER_HEX);
        setBarBackgroundColorHex(DEFAULT_BAR_BG_HEX);
        setBarFillColorHex(DEFAULT_BAR_FILL_HEX);
        setPrimaryTextColorHex(DEFAULT_PRIMARY_TEXT_HEX);
        setSecondaryTextColorHex(DEFAULT_SECONDARY_TEXT_HEX);
        setAccentTextColorHex(DEFAULT_ACCENT_TEXT_HEX);
    }

    @Override
    public void resetTelemetryDefaults() {
        setCustomHeader(DEFAULT_CUSTOM_HEADER);
        setShowPhaseLabel(DEFAULT_SHOW_PHASE);
        setShowProgressBar(DEFAULT_SHOW_BAR);
        setShowPercentage(DEFAULT_SHOW_PERCENT);
        setShowChunkCounts(DEFAULT_SHOW_CHUNKS);
        setShowChunkRate(DEFAULT_SHOW_RATE);
        setShowElapsedTime(DEFAULT_SHOW_ELAPSED);
        setShowEta(DEFAULT_SHOW_ETA);
        setShowMemoryUsage(DEFAULT_SHOW_MEMORY);
        setShowFps(DEFAULT_SHOW_FPS);
        setShowDimension(DEFAULT_SHOW_DIMENSION);
        setShowCoordinates(DEFAULT_SHOW_COORDS);
        setShowGenerationStages(DEFAULT_SHOW_GENERATION_STAGES);
        setShowCompletedStages(DEFAULT_SHOW_COMPLETED_STAGES);
        setShowStageStructureStarts(DEFAULT_SHOW_STAGE_STRUCTURE_STARTS);
        setShowStageStructureReferences(DEFAULT_SHOW_STAGE_STRUCTURE_REFERENCES);
        setShowStageBiomes(DEFAULT_SHOW_STAGE_BIOMES);
        setShowStageNoise(DEFAULT_SHOW_STAGE_NOISE);
        setShowStageSurface(DEFAULT_SHOW_STAGE_SURFACE);
        setShowStageCarvers(DEFAULT_SHOW_STAGE_CARVERS);
        setShowStageFeatures(DEFAULT_SHOW_STAGE_FEATURES);
        setShowStageInitializeLight(DEFAULT_SHOW_STAGE_INITIALIZE_LIGHT);
        setShowStageLight(DEFAULT_SHOW_STAGE_LIGHT);
        setShowStageSpawn(DEFAULT_SHOW_STAGE_SPAWN);
        setShowStageFull(DEFAULT_SHOW_STAGE_FULL);
        setShowTips(DEFAULT_SHOW_TIPS);
        setTipIntervalSeconds(DEFAULT_TIP_INTERVAL);
        setTips(DEFAULT_TIPS);
    }

    @Override
    public void save() {
        if (spec.isLoaded()) {
            spec.save();
        }
    }

    public static int parseColor(String hex, int fallback) {
        if (hex == null) {
            return fallback;
        }
        String clean = hex.trim();
        if (clean.startsWith("#")) {
            clean = clean.substring(1);
        } else if (clean.startsWith("0x") || clean.startsWith("0X")) {
            clean = clean.substring(2);
        }
        try {
            if (clean.length() == 6) {
                return 0xFF000000 | Integer.parseUnsignedInt(clean, 16);
            }
            if (clean.length() == 8) {
                return Integer.parseUnsignedInt(clean, 16);
            }
        } catch (NumberFormatException ignored) {
        }
        return fallback;
    }

    private String normalizeHex(String raw, String fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        String clean = raw.trim();
        if (!clean.startsWith("#")) {
            clean = "#" + clean;
        }
        return clean.toUpperCase();
    }

    private <T> T read(ModConfigSpec.ConfigValue<T> value, T fallback) {
        return spec.isLoaded() ? value.get() : fallback;
    }

    private <T> void write(ModConfigSpec.ConfigValue<T> target, T value) {
        if (spec.isLoaded()) {
            target.set(value);
        }
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}