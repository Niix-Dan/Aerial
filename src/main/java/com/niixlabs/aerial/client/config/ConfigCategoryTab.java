package com.niixlabs.aerial.client.config;

public enum ConfigCategoryTab {
    GENERAL("General"),
    CAMERA("Camera"),
    RENDERING("Render"),
    HUD("HUD"),
    TELEMETRY("Info");

    private final String title;

    ConfigCategoryTab(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }
}