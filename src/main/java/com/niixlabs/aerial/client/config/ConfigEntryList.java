package com.niixlabs.aerial.client.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

public final class ConfigEntryList extends ContainerObjectSelectionList<ConfigEntryList.Entry> {
    private static final int ROW_WIDTH = 340;
    private static final int CONTROL_WIDTH = 148;
    private static final int CONTROL_HEIGHT = 20;

    public ConfigEntryList(Minecraft minecraft, int width, int height, int y, int itemHeight) {
        super(minecraft, width, height, y, itemHeight);
    }

    private static double round(double value, int decimals) {
        double scale = Math.pow(10.0, decimals);
        return Math.round(value * scale) / scale;
    }

    @Override
    public int getRowWidth() {
        return ROW_WIDTH;
    }

    public void clearAllEntries() {
        clearEntries();
    }

    public void addSection(String title) {
        addEntry(new SectionHeaderEntry(title));
    }

    public void addToggle(String label, boolean initialValue, Consumer<Boolean> onChange) {
        CycleButton<Boolean> button = CycleButton.onOffBuilder(initialValue)
                .displayOnlyValue()
                .create(0, 0, CONTROL_WIDTH, CONTROL_HEIGHT, Component.empty(), (btn, val) -> onChange.accept(val));
        addEntry(new LabeledWidgetEntry(label, button));
    }

    public void addButton(String label, String buttonText, Runnable onClick) {
        Button button = Button.builder(Component.literal(buttonText), btn -> onClick.run())
                .bounds(0, 0, CONTROL_WIDTH, CONTROL_HEIGHT)
                .build();
        addEntry(new LabeledWidgetEntry(label, button));
    }

    public <E extends Enum<E>> void addEnum(
            String label,
            E[] values,
            E initialValue,
            Function<E, String> labelProvider,
            Consumer<E> onChange
    ) {
        CycleButton<E> button = CycleButton.<E>builder(val -> Component.literal(labelProvider.apply(val)))
                .withValues(values)
                .withInitialValue(initialValue)
                .displayOnlyValue()
                .create(0, 0, CONTROL_WIDTH, CONTROL_HEIGHT, Component.empty(), (btn, val) -> onChange.accept(val));
        addEntry(new LabeledWidgetEntry(label, button));
    }

    public void addIntSlider(
            String label,
            int initialValue,
            int min,
            int max,
            String suffix,
            Consumer<Integer> onChange
    ) {
        double normalized = (double) (initialValue - min) / Math.max(1, max - min);
        AbstractSliderButton slider = new AbstractSliderButton(
                0,
                0,
                CONTROL_WIDTH,
                CONTROL_HEIGHT,
                Component.literal(initialValue + suffix),
                Mth.clamp(normalized, 0.0, 1.0)
        ) {
            @Override
            protected void updateMessage() {
                int current = (int) Math.round(min + (this.value * (max - min)));
                setMessage(Component.literal(current + suffix));
            }

            @Override
            protected void applyValue() {
                int current = (int) Math.round(min + (this.value * (max - min)));
                onChange.accept(current);
            }
        };
        addEntry(new LabeledWidgetEntry(label, slider));
    }

    public void addDoubleSlider(
            String label,
            double initialValue,
            double min,
            double max,
            int decimals,
            String suffix,
            Consumer<Double> onChange
    ) {
        double normalized = (initialValue - min) / Math.max(1.0e-6, max - min);
        String pattern = "%." + decimals + "f";
        AbstractSliderButton slider = new AbstractSliderButton(
                0,
                0,
                CONTROL_WIDTH,
                CONTROL_HEIGHT,
                Component.literal(String.format(Locale.ROOT, pattern, initialValue) + suffix),
                Mth.clamp(normalized, 0.0, 1.0)
        ) {
            @Override
            protected void updateMessage() {
                double current = round(min + (this.value * (max - min)), decimals);
                setMessage(Component.literal(String.format(Locale.ROOT, pattern, current) + suffix));
            }

            @Override
            protected void applyValue() {
                double current = round(min + (this.value * (max - min)), decimals);
                onChange.accept(current);
            }
        };
        addEntry(new LabeledWidgetEntry(label, slider));
    }

    public void addText(String label, String initialValue, int maxLength, Consumer<String> onChange) {
        EditBox box = new EditBox(Minecraft.getInstance().font, 0, 0, CONTROL_WIDTH, CONTROL_HEIGHT, Component.literal(label));
        box.setMaxLength(maxLength);
        box.setValue(initialValue != null ? initialValue : "");
        box.setResponder(onChange);
        addEntry(new LabeledWidgetEntry(label, box));
    }

    public void addIntField(String label, int initialValue, int min, int max, Consumer<Integer> onChange) {
        EditBox box = new EditBox(Minecraft.getInstance().font, 0, 0, CONTROL_WIDTH, CONTROL_HEIGHT, Component.literal(label));
        box.setMaxLength(8);
        box.setValue(Integer.toString(initialValue));
        box.setResponder(text -> {
            try {
                int parsed = Integer.parseInt(text.trim());
                onChange.accept(Mth.clamp(parsed, min, max));
            } catch (NumberFormatException ignored) {
            }
        });
        addEntry(new LabeledWidgetEntry(label, box));
    }

    public void addColorHex(String label, String initialHex, int fallbackArgb, Consumer<String> onChange) {
        EditBox box = new EditBox(Minecraft.getInstance().font, 0, 0, CONTROL_WIDTH - 24, CONTROL_HEIGHT, Component.literal(label));
        box.setMaxLength(10);
        box.setValue(initialHex != null ? initialHex : "#FFFFFFFF");
        box.setResponder(onChange);
        addEntry(new ColorHexEntry(label, box, fallbackArgb));
    }

    public abstract static class Entry extends ContainerObjectSelectionList.Entry<Entry> {
    }

    private static final class SectionHeaderEntry extends Entry {
        private final String title;

        private SectionHeaderEntry(String title) {
            this.title = title;
        }

        @Override
        public void render(
                GuiGraphics guiGraphics,
                int index,
                int top,
                int left,
                int width,
                int height,
                int mouseX,
                int mouseY,
                boolean hovering,
                float partialTick
        ) {
            Font font = Minecraft.getInstance().font;
            guiGraphics.drawString(font, title, left + 2, top + 8, 0xFF38BDF8, true);
            guiGraphics.fill(left, top + height - 2, left + width, top + height - 1, 0x6638BDF8);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of();
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }
    }

    private static final class LabeledWidgetEntry extends Entry {
        private final String label;
        private final AbstractWidget widget;

        private LabeledWidgetEntry(String label, AbstractWidget widget) {
            this.label = label;
            this.widget = widget;
        }

        @Override
        public void render(
                GuiGraphics guiGraphics,
                int index,
                int top,
                int left,
                int width,
                int height,
                int mouseX,
                int mouseY,
                boolean hovering,
                float partialTick
        ) {
            Font font = Minecraft.getInstance().font;
            int textY = top + ((height - font.lineHeight) / 2);
            guiGraphics.drawString(font, label, left + 2, textY, 0xFFE2E8F0, false);

            widget.setX(left + width - widget.getWidth());
            widget.setY(top + ((height - widget.getHeight()) / 2));
            widget.render(guiGraphics, mouseX, mouseY, partialTick);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of(widget);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of(widget);
        }
    }

    private static final class ColorHexEntry extends Entry {
        private final String label;
        private final EditBox editBox;
        private final int fallbackArgb;

        private ColorHexEntry(String label, EditBox editBox, int fallbackArgb) {
            this.label = label;
            this.editBox = editBox;
            this.fallbackArgb = fallbackArgb;
        }

        @Override
        public void render(
                GuiGraphics guiGraphics,
                int index,
                int top,
                int left,
                int width,
                int height,
                int mouseX,
                int mouseY,
                boolean hovering,
                float partialTick
        ) {
            Font font = Minecraft.getInstance().font;
            int textY = top + ((height - font.lineHeight) / 2);
            guiGraphics.drawString(font, label, left + 2, textY, 0xFFE2E8F0, false);

            int widgetY = top + ((height - editBox.getHeight()) / 2);
            int swatchX = left + width - 20;
            editBox.setX(swatchX - 4 - editBox.getWidth());
            editBox.setY(widgetY);
            editBox.render(guiGraphics, mouseX, mouseY, partialTick);

            int parsed = NeoForgeClientConfig.parseColor(editBox.getValue(), fallbackArgb);
            guiGraphics.fill(swatchX - 1, widgetY - 1, swatchX + 21, widgetY + 21, 0xFFFFFFFF);
            guiGraphics.fill(swatchX, widgetY, swatchX + 20, widgetY + 20, 0xFF1E293B);
            guiGraphics.fill(swatchX, widgetY, swatchX + 20, widgetY + 20, parsed);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of(editBox);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of(editBox);
        }
    }
}