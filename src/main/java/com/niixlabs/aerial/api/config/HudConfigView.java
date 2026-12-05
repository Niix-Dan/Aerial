package com.niixlabs.aerial.api.config;

import java.util.List;

public interface HudConfigView {
    boolean enabled();

    boolean hideDuringDive();

    HudAnchor anchor();

    int offsetX();

    int offsetY();

    int panelWidth();

    float scale();

    boolean showBackground();

    boolean showBorder();

    int backgroundColorArgb();

    int borderColorArgb();

    int barBackgroundColorArgb();

    int barFillColorArgb();

    int primaryTextColorArgb();

    int secondaryTextColorArgb();

    int accentTextColorArgb();

    String customHeader();

    boolean showPhaseLabel();

    boolean showProgressBar();

    boolean showPercentage();

    boolean showChunkCounts();

    boolean showChunkRate();

    boolean showElapsedTime();

    boolean showEta();

    boolean showMemoryUsage();

    boolean showFps();

    boolean showDimension();

    boolean showCoordinates();

    boolean showGenerationStages();

    boolean showCompletedStages();

    boolean showStageStructureStarts();

    boolean showStageStructureReferences();

    boolean showStageBiomes();

    boolean showStageNoise();

    boolean showStageSurface();

    boolean showStageCarvers();

    boolean showStageFeatures();

    boolean showStageInitializeLight();

    boolean showStageLight();

    boolean showStageSpawn();

    boolean showStageFull();

    boolean showTips();

    int tipIntervalSeconds();

    List<String> tips();
}