package com.niixlabs.aerial.api.config;

public interface CameraConfigView {
    float minOpenCameraY();

    float openClearanceAboveAnchor();

    float cutawayClearanceAboveAnchor();

    float openOrbitRadius();

    float cutawayOrbitRadius();

    float orbitSpeedRadPerSec();

    float orbitFov();

    float diveDurationSeconds();

    float handoffFadeStart();
}