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

    boolean showTips();

    int tipIntervalSeconds();

    List<String> tips();
}