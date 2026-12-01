package com.niixlabs.aerial.api.config;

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