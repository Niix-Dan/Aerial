package com.niixlabs.aerial.api.config;

import java.util.List;

public interface MutableConfigStore {
    GeneralConfigView general();

    CameraConfigView camera();

    RenderingConfigView rendering();

    HudConfigView hud();

    void setEnableSingleplayer(boolean value);

    void setEnableMultiplayer(boolean value);

    void setEnableDiveAnimation(boolean value);

    void setEnableCeilingCutaway(boolean value);

    void setCeilingCutawayOffset(int value);

    void setCaptureRadiusChunks(int value);

    void setMultiplayerMinShowcaseMillis(int value);

    void setMultiplayerTargetChunks(int value);

    void setMinOpenCameraY(double value);

    void setOpenClearanceAboveAnchor(double value);

    void setCutawayClearanceAboveAnchor(double value);

    void setOpenOrbitRadius(double value);

    void setCutawayOrbitRadius(double value);

    void setOrbitSpeedRadPerSec(double value);

    void setOrbitFov(double value);

    void setDiveDurationSeconds(double value);

    void setHandoffFadeStart(double value);

    void setMaxDispatchPerFrame(int value);

    void setMaxUploadsPerFrame(int value);

    void setUndergroundDepthMargin(int value);

    void setFarPlane(double value);

    void setFogStart(double value);

    void setFogEnd(double value);

    void setUseCustomSkyColor(boolean value);

    String getCustomSkyColorHex();

    void setCustomSkyColorHex(String hex);

    void setHudEnabled(boolean value);

    void setHideHudDuringDive(boolean value);

    void setHudAnchor(HudAnchor value);

    void setHudOffsetX(int value);

    void setHudOffsetY(int value);

    void setHudPanelWidth(int value);

    void setHudScale(double value);

    void setHudShowBackground(boolean value);

    void setHudShowBorder(boolean value);

    String getBackgroundColorHex();

    void setBackgroundColorHex(String hex);

    String getBorderColorHex();

    void setBorderColorHex(String hex);

    String getBarBackgroundColorHex();

    void setBarBackgroundColorHex(String hex);

    String getBarFillColorHex();

    void setBarFillColorHex(String hex);

    String getPrimaryTextColorHex();

    void setPrimaryTextColorHex(String hex);

    String getSecondaryTextColorHex();

    void setSecondaryTextColorHex(String hex);

    String getAccentTextColorHex();

    void setAccentTextColorHex(String hex);

    void setCustomHeader(String value);

    void setShowPhaseLabel(boolean value);

    void setShowProgressBar(boolean value);

    void setShowPercentage(boolean value);

    void setShowChunkCounts(boolean value);

    void setShowChunkRate(boolean value);

    void setShowElapsedTime(boolean value);

    void setShowEta(boolean value);

    void setShowMemoryUsage(boolean value);

    void setShowFps(boolean value);

    void setShowDimension(boolean value);

    void setShowCoordinates(boolean value);

    void setShowGenerationStages(boolean value);

    void setShowCompletedStages(boolean value);

    void setShowStageStructureStarts(boolean value);

    void setShowStageStructureReferences(boolean value);

    void setShowStageBiomes(boolean value);

    void setShowStageNoise(boolean value);

    void setShowStageSurface(boolean value);

    void setShowStageCarvers(boolean value);

    void setShowStageFeatures(boolean value);

    void setShowStageInitializeLight(boolean value);

    void setShowStageLight(boolean value);

    void setShowStageSpawn(boolean value);

    void setShowStageFull(boolean value);

    void setShowTips(boolean value);

    void setTipIntervalSeconds(int value);

    void setTips(List<String> tips);

    void resetGeneralDefaults();

    void resetCameraDefaults();

    void resetRenderingDefaults();

    void resetHudDefaults();

    void resetTelemetryDefaults();

    void save();
}