package com.topdownloading.client.hud;

import com.topdownloading.api.config.HudAnchor;
import com.topdownloading.api.config.HudConfigView;
import com.topdownloading.api.hud.LoadingHudRenderer;
import com.topdownloading.api.hud.LoadingMetricsSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

public final class ConfigurableLoadingHudRenderer implements LoadingHudRenderer {
    private static final int EDGE_MARGIN = 16;
    private static final int PADDING_X = 12;
    private static final int PADDING_Y = 9;
    private static final int LINE_STEP = 11;
    private static final int BAR_HEIGHT = 7;

    private final HudConfigView config;
    private float smoothedBarFraction;

    public ConfigurableLoadingHudRenderer(HudConfigView config) {
        this.config = config;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int screenWidth, int screenHeight, LoadingMetricsSnapshot metrics) {
        if (!config.enabled()) {
            return;
        }
        if (metrics.diving() && config.hideDuringDive()) {
            return;
        }

        Font font = Minecraft.getInstance().font;
        int panelWidth = config.panelWidth();
        int contentWidth = Math.max(80, panelWidth - (PADDING_X * 2));

        String header = resolveHeader(metrics);
        boolean hasHeader = !header.isEmpty();
        boolean hasBar = config.showProgressBar();
        List<InfoRow> rows = buildInfoRows(metrics);
        List<FormattedCharSequence> tipLines = buildTipLines(font, metrics, contentWidth);

        int panelHeight = PADDING_Y * 2;
        if (hasHeader) {
            panelHeight += LINE_STEP + 2;
        }
        if (hasBar) {
            panelHeight += BAR_HEIGHT + 6;
        }
        if (!rows.isEmpty()) {
            panelHeight += (rows.size() * LINE_STEP) + 2;
        }
        if (!tipLines.isEmpty()) {
            panelHeight += 5 + (tipLines.size() * (font.lineHeight + 1));
        }

        float scale = config.scale();
        float scaledW = panelWidth * scale;
        float scaledH = panelHeight * scale;
        HudAnchor anchor = config.anchor();

        float posX = resolveAxis(screenWidth, scaledW, anchor.alignX()) + config.offsetX();
        float posY = resolveAxis(screenHeight, scaledH, anchor.alignY()) + config.offsetY();

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(posX, posY, 0.0f);
        guiGraphics.pose().scale(scale, scale, 1.0f);

        if (config.showBackground()) {
            guiGraphics.fill(0, 0, panelWidth, panelHeight, config.backgroundColorArgb());
        }
        if (config.showBorder()) {
            drawBorder(guiGraphics, panelWidth, panelHeight, config.borderColorArgb());
        }

        int cursorY = PADDING_Y;

        if (hasHeader) {
            guiGraphics.drawString(font, header, PADDING_X, cursorY, config.primaryTextColorArgb(), true);
            if (config.showPercentage() && metrics.progressPercent() >= 0) {
                String pct = Mth.clamp(metrics.progressPercent(), 0, 100) + "%";
                int pctW = font.width(pct);
                guiGraphics.drawString(font, pct, panelWidth - PADDING_X - pctW, cursorY, config.accentTextColorArgb(), true);
            }
            cursorY += LINE_STEP + 2;
        }

        if (hasBar) {
            drawProgressBar(guiGraphics, PADDING_X, cursorY, contentWidth, metrics);
            cursorY += BAR_HEIGHT + 6;
        }

        for (InfoRow row : rows) {
            guiGraphics.drawString(font, row.left(), PADDING_X, cursorY, config.secondaryTextColorArgb(), false);
            if (!row.right().isEmpty()) {
                int rightW = font.width(row.right());
                guiGraphics.drawString(
                        font,
                        row.right(),
                        panelWidth - PADDING_X - rightW,
                        cursorY,
                        config.primaryTextColorArgb(),
                        false
                );
            }
            cursorY += LINE_STEP;
        }

        if (!tipLines.isEmpty()) {
            cursorY += 2;
            guiGraphics.fill(PADDING_X, cursorY, panelWidth - PADDING_X, cursorY + 1, config.borderColorArgb());
            cursorY += 4;
            for (FormattedCharSequence line : tipLines) {
                guiGraphics.drawString(font, line, PADDING_X, cursorY, config.accentTextColorArgb(), false);
                cursorY += font.lineHeight + 1;
            }
        }

        guiGraphics.pose().popPose();
    }

    private String resolveHeader(LoadingMetricsSnapshot metrics) {
        String custom = config.customHeader().trim();
        if (!custom.isEmpty()) {
            if (config.showPhaseLabel() && !metrics.phaseLabel().isEmpty()) {
                return custom + " - " + metrics.phaseLabel();
            }
            return custom;
        }
        if (config.showPhaseLabel()) {
            return metrics.phaseLabel();
        }
        return "";
    }

    private List<InfoRow> buildInfoRows(LoadingMetricsSnapshot metrics) {
        List<InfoRow> rows = new ArrayList<>();

        if (config.showChunkCounts() || config.showChunkRate()) {
            String left = config.showChunkCounts()
                    ? t("hud.topdownloading.chunks_3d", metrics.renderedChunks(), metrics.capturedChunks())
                    : "";
            String right = config.showChunkRate()
                    ? t("hud.topdownloading.chunk_rate", String.format(Locale.ROOT, "%.1f", metrics.chunksPerSecond()))
                    : "";
            rows.add(normalizeRow(left, right));
        }

        if (config.showElapsedTime() || config.showEta()) {
            String left = config.showElapsedTime()
                    ? t("hud.topdownloading.elapsed", formatDuration(metrics.elapsedSeconds()))
                    : "";
            String right = "";
            if (config.showEta()) {
                right = metrics.etaSeconds() >= 0.0f
                        ? t("hud.topdownloading.eta", formatDuration(metrics.etaSeconds()))
                        : t("hud.topdownloading.eta_unknown");
            }
            rows.add(normalizeRow(left, right));
        }

        if (config.showMemoryUsage() || config.showFps()) {
            String left = "";
            if (config.showMemoryUsage()) {
                int ramPct = (int) Math.min(100L, (metrics.usedMemoryMb() * 100L) / Math.max(1L, metrics.maxMemoryMb()));
                left = t("hud.topdownloading.memory", metrics.usedMemoryMb(), metrics.maxMemoryMb(), ramPct);
            }
            String right = config.showFps() ? t("hud.topdownloading.fps", metrics.fps()) : "";
            rows.add(normalizeRow(left, right));
        }

        if (config.showDimension() || config.showCoordinates()) {
            String left = config.showDimension()
                    ? t("hud.topdownloading.dimension", metrics.dimensionLabel())
                    : "";
            String right = config.showCoordinates()
                    ? t("hud.topdownloading.coords", metrics.anchorX(), metrics.anchorY(), metrics.anchorZ())
                    : "";
            rows.add(normalizeRow(left, right));
        }

        return rows;
    }

    private InfoRow normalizeRow(String left, String right) {
        if (left.isEmpty()) {
            return new InfoRow(right, "");
        }
        return new InfoRow(left, right);
    }

    private List<FormattedCharSequence> buildTipLines(Font font, LoadingMetricsSnapshot metrics, int contentWidth) {
        if (!config.showTips()) {
            return List.of();
        }
        List<String> tips = config.tips();
        if (tips.isEmpty()) {
            return List.of();
        }
        int interval = Math.max(1, config.tipIntervalSeconds());
        int index = ((int) (metrics.elapsedSeconds() / interval)) % tips.size();
        return font.split(Component.literal(tips.get(index)), contentWidth);
    }

    private void drawProgressBar(
            GuiGraphics guiGraphics,
            int x,
            int y,
            int width,
            LoadingMetricsSnapshot metrics
    ) {
        guiGraphics.fill(x, y, x + width, y + BAR_HEIGHT, config.barBackgroundColorArgb());
        if (metrics.progressPercent() >= 0) {
            float target = Mth.clamp(metrics.progressPercent() / 100.0f, 0.0f, 1.0f);
            smoothedBarFraction = target < smoothedBarFraction
                    ? target
                    : Mth.lerp(0.25f, smoothedBarFraction, target);
            int fillW = Math.round(width * smoothedBarFraction);
            if (fillW > 0) {
                guiGraphics.fill(x, y, x + fillW, y + BAR_HEIGHT, config.barFillColorArgb());
            }
        } else {
            int pulseW = Math.max(24, width / 3);
            float phase = (metrics.elapsedSeconds() * 0.85f) % 1.0f;
            int offset = Math.round(phase * (width - pulseW));
            guiGraphics.fill(x + offset, y, x + offset + pulseW, y + BAR_HEIGHT, config.barFillColorArgb());
        }
    }

    private void drawBorder(GuiGraphics guiGraphics, int width, int height, int color) {
        guiGraphics.fill(0, 0, width, 1, color);
        guiGraphics.fill(0, height - 1, width, height, color);
        guiGraphics.fill(0, 1, 1, height - 1, color);
        guiGraphics.fill(width - 1, 1, width, height - 1, color);
    }

    private float resolveAxis(int screenSize, float elementSize, float align) {
        if (align <= 0.01f) {
            return EDGE_MARGIN;
        }
        if (align >= 0.99f) {
            return screenSize - elementSize - EDGE_MARGIN;
        }
        return (screenSize - elementSize) * 0.5f;
    }

    private String formatDuration(float seconds) {
        int total = Math.max(0, Math.round(seconds));
        int mins = total / 60;
        int secs = total % 60;
        return String.format(Locale.ROOT, "%02d:%02d", mins, secs);
    }

    private static String t(String key, Object... args) {
        return Component.translatable(key, args).getString();
    }

    private record InfoRow(String left, String right) {
    }
}