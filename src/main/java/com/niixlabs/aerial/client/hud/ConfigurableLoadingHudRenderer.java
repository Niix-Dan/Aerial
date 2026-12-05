package com.niixlabs.aerial.client.hud;

import com.niixlabs.aerial.api.config.HudAnchor;
import com.niixlabs.aerial.api.config.HudConfigView;
import com.niixlabs.aerial.api.hud.GenerationStageProgress;
import com.niixlabs.aerial.api.hud.LoadingHudRenderer;
import com.niixlabs.aerial.api.hud.LoadingMetricsSnapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ConfigurableLoadingHudRenderer implements LoadingHudRenderer {
    private static final int EDGE_MARGIN = 16;
    private static final int PADDING_X = 12;
    private static final int PADDING_Y = 10;
    private static final int BAR_HEIGHT = 5;
    private static final int SECTION_GAP = 6;
    private static final int LINE_GAP = 3;

    private final HudConfigView config;
    private float smoothedBarFraction;

    public ConfigurableLoadingHudRenderer(HudConfigView config) {
        this.config = config;
    }

    @Override
    public void reset() {
        smoothedBarFraction = 0.0f;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int screenWidth, int screenHeight, LoadingMetricsSnapshot metrics) {
        if (!config.enabled() || (metrics.diving() && config.hideDuringDive())) {
            return;
        }

        Font font = Minecraft.getInstance().font;
        int panelWidth = config.panelWidth();
        int contentWidth = Math.max(80, panelWidth - (PADDING_X * 2));
        Component header = resolveHeader(metrics);
        Component percentage = resolvePercentage(metrics);
        int headerWidth = contentWidth - (percentage == null ? 0 : font.width(percentage) + LINE_GAP);
        List<FormattedCharSequence> headerLines = header == null
                ? List.of()
                : font.split(header, Math.max(1, headerWidth));
        boolean hasTopLine = !headerLines.isEmpty() || percentage != null;
        FormattedCharSequence stageSummary = buildCompletedStageSummary(font, metrics, contentWidth);
        List<DisplayInfoRow> infoRows = layoutInfoRows(font, buildInfoRows(metrics), contentWidth);
        List<FormattedCharSequence> tipLines = buildTipLines(font, metrics, contentWidth);
        boolean hasBar = config.showProgressBar();
        boolean hasInfo = !infoRows.isEmpty();
        boolean hasTips = !tipLines.isEmpty();
        if (!hasTopLine && !hasBar && stageSummary == null && !hasInfo && !hasTips) {
            return;
        }
        int panelHeight = measurePanelHeight(
                font,
                headerLines.size(),
                percentage != null,
                hasBar,
                stageSummary != null,
                infoRows.size(),
                tipLines.size()
        );

        float scale = config.scale();
        float scaledWidth = panelWidth * scale;
        float scaledHeight = panelHeight * scale;
        HudAnchor anchor = config.anchor();
        float posX = resolveAxis(screenWidth, scaledWidth, anchor.alignX()) + config.offsetX();
        float posY = resolveAxis(screenHeight, scaledHeight, anchor.alignY()) + config.offsetY();

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(posX, posY, 0.0f);
        guiGraphics.pose().scale(scale, scale, 1.0f);

        if (config.showBackground()) {
            guiGraphics.fill(0, 0, panelWidth, panelHeight, config.backgroundColorArgb());
        }
        if (config.showBorder()) {
            drawBorder(guiGraphics, panelWidth, panelHeight, config.borderColorArgb());
            guiGraphics.fill(1, 1, panelWidth - 1, 3, config.accentTextColorArgb());
        }

        int cursorY = PADDING_Y;
        if (hasTopLine) {
            drawTopLine(guiGraphics, font, headerLines, percentage, panelWidth, cursorY);
            cursorY += Math.max(1, headerLines.size()) * font.lineHeight;
        }

        if (hasBar) {
            if (hasTopLine) {
                cursorY += SECTION_GAP;
            }
            drawProgressBar(guiGraphics, PADDING_X, cursorY, contentWidth, metrics);
            cursorY += BAR_HEIGHT;
        }

        if (stageSummary != null) {
            if (hasTopLine || hasBar) {
                cursorY += SECTION_GAP;
            }
            guiGraphics.drawString(font, stageSummary, PADDING_X, cursorY, config.secondaryTextColorArgb(), false);
            cursorY += font.lineHeight;
        }

        if (hasInfo) {
            if (stageSummary != null) {
                cursorY = drawDivider(guiGraphics, panelWidth, cursorY);
            } else if (hasTopLine || hasBar) {
                cursorY += SECTION_GAP;
            }
            cursorY = drawInfoRows(guiGraphics, font, infoRows, panelWidth, cursorY);
        }

        if (hasTips) {
            if (hasInfo || stageSummary != null) {
                cursorY = drawDivider(guiGraphics, panelWidth, cursorY);
            } else if (hasTopLine || hasBar) {
                cursorY += SECTION_GAP;
            }
            for (FormattedCharSequence line : tipLines) {
                guiGraphics.drawString(font, line, PADDING_X, cursorY, config.secondaryTextColorArgb(), false);
                cursorY += font.lineHeight + 1;
            }
        }

        guiGraphics.pose().popPose();
    }

    private int measurePanelHeight(
            Font font,
            int headerLineCount,
            boolean hasPercentage,
            boolean hasBar,
            boolean hasStageSummary,
            int infoRowCount,
            int tipLineCount
    ) {
        int height = PADDING_Y;
        boolean hasTopLine = headerLineCount > 0 || hasPercentage;
        if (hasTopLine) {
            height += Math.max(1, headerLineCount) * font.lineHeight;
        }
        if (hasBar) {
            if (hasTopLine) {
                height += SECTION_GAP;
            }
            height += BAR_HEIGHT;
        }
        if (hasStageSummary) {
            if (hasTopLine || hasBar) {
                height += SECTION_GAP;
            }
            height += font.lineHeight;
        }
        if (infoRowCount > 0) {
            if (hasStageSummary) {
                height += SECTION_GAP + 1 + SECTION_GAP;
            } else if (hasTopLine || hasBar) {
                height += SECTION_GAP;
            }
            height += infoRowCount * (font.lineHeight + LINE_GAP);
        }
        if (tipLineCount > 0) {
            if (infoRowCount > 0 || hasStageSummary) {
                height += SECTION_GAP + 1 + SECTION_GAP;
            } else if (hasTopLine || hasBar) {
                height += SECTION_GAP;
            }
            height += tipLineCount * (font.lineHeight + 1);
        }
        return height + PADDING_Y;
    }

    private Component resolveHeader(LoadingMetricsSnapshot metrics) {
        String customHeader = config.customHeader().trim();
        boolean hasPhase = config.showPhaseLabel() && !metrics.phaseLabel().isEmpty();
        if (!customHeader.isEmpty() && hasPhase) {
            return Component.translatable("hud.aerial.header.custom_phase", customHeader,
                    Component.translatable(metrics.phaseLabel()));
        }
        if (!customHeader.isEmpty()) {
            return Component.literal(customHeader);
        }
        return hasPhase ? Component.translatable(metrics.phaseLabel()) : null;
    }

    private Component resolvePercentage(LoadingMetricsSnapshot metrics) {
        if (!config.showPercentage() || metrics.progressPercent() < 0) {
            return null;
        }
        return Component.translatable("hud.aerial.percentage", Mth.clamp(metrics.progressPercent(), 0, 100));
    }

    private Component resolveDimension(String dimensionLabel) {
        return dimensionLabel.startsWith("hud.aerial.dimension.")
                ? Component.translatable(dimensionLabel)
                : Component.literal(dimensionLabel);
    }

    private void drawTopLine(
            GuiGraphics guiGraphics,
            Font font,
            List<FormattedCharSequence> headerLines,
            Component percentage,
            int panelWidth,
            int y
    ) {
        int topY = y;
        for (FormattedCharSequence line : headerLines) {
            guiGraphics.drawString(font, line, PADDING_X, y, config.primaryTextColorArgb(), true);
            y += font.lineHeight;
        }
        if (percentage != null) {
            guiGraphics.drawString(
                    font,
                    percentage,
                    panelWidth - PADDING_X - font.width(percentage),
                    topY,
                    config.accentTextColorArgb(),
                    true
            );
        }
    }

    private int drawInfoRows(GuiGraphics guiGraphics, Font font, List<DisplayInfoRow> rows, int panelWidth, int y) {
        for (DisplayInfoRow row : rows) {
            if (row.left() != null) {
                guiGraphics.drawString(font, row.left(), PADDING_X, y, config.secondaryTextColorArgb(), false);
            }
            if (row.right() != null) {
                guiGraphics.drawString(
                        font,
                        row.right(),
                        panelWidth - PADDING_X - font.width(row.right()),
                        y,
                        config.primaryTextColorArgb(),
                        false
                );
            }
            y += font.lineHeight + LINE_GAP;
        }
        return y;
    }

    private int drawDivider(GuiGraphics guiGraphics, int panelWidth, int y) {
        y += SECTION_GAP;
        if (config.showBorder()) {
            guiGraphics.fill(PADDING_X, y, panelWidth - PADDING_X, y + 1, config.borderColorArgb());
        }
        return y + 1 + SECTION_GAP;
    }

    private List<InfoRow> buildInfoRows(LoadingMetricsSnapshot metrics) {
        List<Component> leftItems = new ArrayList<>();
        List<Component> rightItems = new ArrayList<>();

        if (config.showChunkCounts()) {
            leftItems.add(Component.translatable("hud.aerial.chunks_3d", metrics.renderedChunks(), metrics.capturedChunks()));
        }
        if (config.showChunkRate()) {
            rightItems.add(Component.translatable(
                    "hud.aerial.chunk_rate",
                    String.format(Locale.ROOT, "%.1f", metrics.chunksPerSecond())
            ));
        }
        if (config.showElapsedTime()) {
            leftItems.add(Component.translatable("hud.aerial.elapsed", formatDuration(metrics.elapsedSeconds())));
        }
        if (config.showEta()) {
            rightItems.add(metrics.etaSeconds() >= 0.0f
                    ? Component.translatable("hud.aerial.eta", formatDuration(metrics.etaSeconds()))
                    : Component.translatable("hud.aerial.eta_unknown"));
        }
        if (config.showMemoryUsage()) {
            int ramPercent = (int) Math.min(
                    100L,
                    (metrics.usedMemoryMb() * 100L) / Math.max(1L, metrics.maxMemoryMb())
            );
            leftItems.add(Component.translatable(
                    "hud.aerial.memory",
                    metrics.usedMemoryMb(),
                    metrics.maxMemoryMb(),
                    ramPercent
            ));
        }
        if (config.showFps()) {
            rightItems.add(Component.translatable("hud.aerial.fps", metrics.fps()));
        }
        if (config.showDimension()) {
            leftItems.add(Component.translatable("hud.aerial.dimension", resolveDimension(metrics.dimensionLabel())));
        }
        if (config.showCoordinates()) {
            rightItems.add(Component.translatable(
                    "hud.aerial.coords",
                    metrics.anchorX(),
                    metrics.anchorY(),
                    metrics.anchorZ()
            ));
        }

        List<InfoRow> rows = new ArrayList<>(Math.max(leftItems.size(), rightItems.size()));
        int rowCount = Math.max(leftItems.size(), rightItems.size());
        for (int i = 0; i < rowCount; i++) {
            rows.add(new InfoRow(
                    i < leftItems.size() ? leftItems.get(i) : null,
                    i < rightItems.size() ? rightItems.get(i) : null
            ));
        }
        return rows;
    }

    private List<DisplayInfoRow> layoutInfoRows(Font font, List<InfoRow> rows, int contentWidth) {
        List<DisplayInfoRow> result = new ArrayList<>();
        for (InfoRow row : rows) {
            int combinedWidth = (row.left() == null ? 0 : font.width(row.left()))
                    + (row.right() == null ? 0 : font.width(row.right()))
                    + (row.left() != null && row.right() != null ? LINE_GAP : 0);
            if (row.left() != null && row.right() != null && combinedWidth <= contentWidth) {
                result.add(new DisplayInfoRow(row.left().getVisualOrderText(), row.right().getVisualOrderText()));
            } else {
                appendWrapped(result, font, row.left(), false, contentWidth);
                appendWrapped(result, font, row.right(), true, contentWidth);
            }
        }
        return result;
    }

    private void appendWrapped(
            List<DisplayInfoRow> rows,
            Font font,
            Component text,
            boolean rightAligned,
            int width
    ) {
        if (text == null) {
            return;
        }
        for (FormattedCharSequence line : font.split(text, width)) {
            rows.add(rightAligned ? new DisplayInfoRow(null, line) : new DisplayInfoRow(line, null));
        }
    }

    private FormattedCharSequence buildCompletedStageSummary(
            Font font,
            LoadingMetricsSnapshot metrics,
            int contentWidth
    ) {
        if (!config.showGenerationStages() || !config.showCompletedStages()) {
            return null;
        }

        List<String> completedStages = new ArrayList<>();
        for (GenerationStageProgress stage : metrics.generationStages()) {
            if (isStageEnabled(stage.labelKey())
                    && stage.totalChunks() > 0
                    && stage.completedChunks() >= stage.totalChunks()) {
                completedStages.add(stage.labelKey());
            }
        }
        if (completedStages.isEmpty()) {
            return null;
        }

        int visibleStages = 0;
        for (int candidateCount = 1; candidateCount <= completedStages.size(); candidateCount++) {
            Component candidate = createStageSummary(completedStages, candidateCount);
            if (font.width(candidate) > contentWidth) {
                break;
            }
            visibleStages = candidateCount;
        }
        Component summary = createStageSummary(completedStages, visibleStages);
        return font.width(summary) <= contentWidth ? summary.getVisualOrderText() : null;
    }

    private Component createStageSummary(List<String> completedStages, int visibleStages) {
        var stageNames = Component.empty();
        for (int i = 0; i < visibleStages; i++) {
            if (i > 0) {
                stageNames.append(Component.literal(" | "));
            }
            stageNames.append(Component.translatable(completedStages.get(i)));
        }
        int remaining = completedStages.size() - visibleStages;
        if (remaining > 0) {
            if (visibleStages > 0) {
                stageNames.append(Component.literal(" | "));
            }
            stageNames.append(Component.translatable("hud.aerial.generation.more", remaining));
        }
        return Component.translatable("hud.aerial.generation.completed", stageNames);
    }

    private boolean isStageEnabled(String labelKey) {
        return switch (labelKey) {
            case "hud.aerial.stage.structure_starts" -> config.showStageStructureStarts();
            case "hud.aerial.stage.structure_references" -> config.showStageStructureReferences();
            case "hud.aerial.stage.biomes" -> config.showStageBiomes();
            case "hud.aerial.stage.noise" -> config.showStageNoise();
            case "hud.aerial.stage.surface" -> config.showStageSurface();
            case "hud.aerial.stage.carvers" -> config.showStageCarvers();
            case "hud.aerial.stage.features" -> config.showStageFeatures();
            case "hud.aerial.stage.initialize_light" -> config.showStageInitializeLight();
            case "hud.aerial.stage.light" -> config.showStageLight();
            case "hud.aerial.stage.spawn" -> config.showStageSpawn();
            case "hud.aerial.stage.full" -> config.showStageFull();
            default -> false;
        };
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
        String tip = tips.get(index);
        String ellipsis = "...";
        if (font.width(tip) > contentWidth) {
            tip = font.plainSubstrByWidth(tip, Math.max(0, contentWidth - font.width(ellipsis))).stripTrailing()
                    + ellipsis;
        }
        return List.of(Component.literal(tip).getVisualOrderText());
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
            int fillWidth = Math.round(width * smoothedBarFraction);
            if (fillWidth > 0) {
                guiGraphics.fill(x, y, x + fillWidth, y + BAR_HEIGHT, config.barFillColorArgb());
                guiGraphics.fill(x, y, x + fillWidth, y + 1, config.primaryTextColorArgb());
            }
        } else {
            int pulseWidth = Math.max(24, width / 3);
            float phase = (metrics.elapsedSeconds() * 0.85f) % 1.0f;
            int offset = Math.round(phase * (width - pulseWidth));
            guiGraphics.fill(x + offset, y, x + offset + pulseWidth, y + BAR_HEIGHT, config.barFillColorArgb());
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
        return String.format(Locale.ROOT, "%02d:%02d", total / 60, total % 60);
    }

    private record InfoRow(Component left, Component right) {
    }

    private record DisplayInfoRow(FormattedCharSequence left, FormattedCharSequence right) {
    }

}
