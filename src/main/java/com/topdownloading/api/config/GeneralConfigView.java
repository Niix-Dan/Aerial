package com.topdownloading.api.config;

public interface GeneralConfigView {
    boolean enableSingleplayer();

    boolean enableMultiplayer();

    boolean enableDiveAnimation();

    boolean enableCeilingCutaway();

    int ceilingCutawayOffset();

    int captureRadiusChunks();

    int multiplayerMinShowcaseMillis();

    int multiplayerTargetChunks();
}