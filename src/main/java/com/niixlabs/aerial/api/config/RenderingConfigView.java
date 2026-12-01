package com.niixlabs.aerial.api.config;

public interface RenderingConfigView {
    int maxDispatchPerFrame();

    int maxUploadsPerFrame();

    int undergroundDepthMargin();

    float farPlane();

    float fogStart();

    float fogEnd();

    boolean useCustomSkyColor();

    int customSkyColorRgb();
}