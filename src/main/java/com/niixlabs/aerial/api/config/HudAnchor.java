package com.niixlabs.aerial.api.config;

public enum HudAnchor {
    TOP_LEFT("Top Left", 0.0f, 0.0f),
    TOP_CENTER("Top Center", 0.5f, 0.0f),
    TOP_RIGHT("Top Right", 1.0f, 0.0f),
    CENTER_LEFT("Center Left", 0.0f, 0.5f),
    CENTER("Center", 0.5f, 0.5f),
    CENTER_RIGHT("Center Right", 1.0f, 0.5f),
    BOTTOM_LEFT("Bottom Left", 0.0f, 1.0f),
    BOTTOM_CENTER("Bottom Center", 0.5f, 1.0f),
    BOTTOM_RIGHT("Bottom Right", 1.0f, 1.0f);

    private final String label;
    private final float alignX;
    private final float alignY;

    HudAnchor(String label, float alignX, float alignY) {
        this.label = label;
        this.alignX = alignX;
        this.alignY = alignY;
    }

    public String label() {
        return label;
    }

    public float alignX() {
        return alignX;
    }

    public float alignY() {
        return alignY;
    }
}