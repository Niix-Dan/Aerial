package com.topdownloading.client.config;

import com.topdownloading.api.config.MutableConfigStore;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

public final class TipsEditorScreen extends Screen {
    private static final int HEADER_HEIGHT = 58;
    private static final int FOOTER_HEIGHT = 44;
    private static final int ITEM_HEIGHT = 26;
    private static final int MAX_TIP_LENGTH = 256;

    private final Screen parent;
    private final MutableConfigStore config;
    private final List<String> workingTips;

    private TipsList tipsList;
    private Component statusMessage = Component.empty();
    private int statusColor = 0xFF4ADE80;

    public TipsEditorScreen(Screen parent, MutableConfigStore config) {
        super(Component.translatable("gui.topdownloading.tips.title"));
        this.parent = parent;
        this.config = config;
        this.workingTips = new ArrayList<>(config.hud().tips());
    }

    @Override
    protected void init() {
        buildToolbarButtons();

        int listHeight = Math.max(60, this.height - HEADER_HEIGHT - FOOTER_HEIGHT);
        tipsList = new TipsList(this.minecraft, this.width, listHeight, HEADER_HEIGHT, ITEM_HEIGHT);
        rebuildTipEntries();
        addRenderableWidget(tipsList);

        buildFooterButtons();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFFFF);

        if (!statusMessage.getString().isEmpty()) {
            guiGraphics.drawCenteredString(this.font, statusMessage, this.width / 2, this.height - 40, statusColor);
        }
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }

    private void buildToolbarButtons() {
        int buttonWidth = 100;
        int gap = 6;
        int totalWidth = (buttonWidth * 3) + (gap * 2);
        int startX = (this.width - totalWidth) / 2;
        int y = 28;

        addRenderableWidget(Button.builder(Component.translatable("gui.topdownloading.tips.add"), btn -> addNewTip())
                .bounds(startX, y, buttonWidth, 20)
                .build());

        addRenderableWidget(Button.builder(Component.translatable("gui.topdownloading.tips.import"), btn -> importFromTxt())
                .bounds(startX + buttonWidth + gap, y, buttonWidth, 20)
                .build());

        addRenderableWidget(Button.builder(Component.translatable("gui.topdownloading.tips.export"), btn -> exportToTxt())
                .bounds(startX + ((buttonWidth + gap) * 2), y, buttonWidth, 20)
                .build());
    }

    private void buildFooterButtons() {
        int buttonWidth = 104;
        int gap = 8;
        int totalWidth = (buttonWidth * 2) + gap;
        int startX = (this.width - totalWidth) / 2;
        int y = this.height - 26;

        addRenderableWidget(Button.builder(Component.translatable("gui.topdownloading.tips.cancel"), btn -> onClose())
                .bounds(startX, y, buttonWidth, 20)
                .build());

        addRenderableWidget(Button.builder(Component.translatable("gui.topdownloading.tips.save"), btn -> saveAndClose())
                .bounds(startX + buttonWidth + gap, y, buttonWidth, 20)
                .build());
    }

    private void rebuildTipEntries() {
        double scroll = tipsList.getScrollAmount();
        tipsList.clearAll();
        for (int i = 0; i < workingTips.size(); i++) {
            tipsList.addTipRow(i, workingTips.get(i));
        }
        tipsList.setScrollAmount(scroll);
    }

    private void addNewTip() {
        workingTips.add("");
        rebuildTipEntries();
        tipsList.setScrollAmount(tipsList.getMaxScroll());
        setStatus(Component.empty(), 0xFF4ADE80);
    }

    private void removeTip(int index) {
        if (index >= 0 && index < workingTips.size()) {
            workingTips.remove(index);
            rebuildTipEntries();
        }
    }

    private void saveAndClose() {
        config.setTips(workingTips);
        config.save();
        onClose();
    }

    private void importFromTxt() {
        String defaultPath = Minecraft.getInstance().gameDirectory.toPath()
                .resolve("topdownloading_tips.txt")
                .toAbsolutePath()
                .toString();

        String selected = openTxtDialog(defaultPath);
        if (selected == null || selected.isBlank()) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(Path.of(selected), StandardCharsets.UTF_8);
            List<String> imported = new ArrayList<>();
            for (String line : lines) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    imported.add(trimmed.length() > MAX_TIP_LENGTH ? trimmed.substring(0, MAX_TIP_LENGTH) : trimmed);
                }
            }
            workingTips.clear();
            workingTips.addAll(imported);
            rebuildTipEntries();
            setStatus(Component.translatable("gui.topdownloading.tips.imported", imported.size()), 0xFF4ADE80);
        } catch (IOException e) {
            setStatus(Component.translatable("gui.topdownloading.tips.io_error"), 0xFFF87171);
        }
    }

    private void exportToTxt() {
        String defaultPath = Minecraft.getInstance().gameDirectory.toPath()
                .resolve("topdownloading_tips.txt")
                .toAbsolutePath()
                .toString();

        String selected = saveTxtDialog(defaultPath);
        if (selected == null || selected.isBlank()) {
            return;
        }

        if (!selected.toLowerCase().endsWith(".txt")) {
            selected = selected + ".txt";
        }

        List<String> nonBlank = new ArrayList<>();
        for (String tip : workingTips) {
            if (tip != null && !tip.isBlank()) {
                nonBlank.add(tip.trim());
            }
        }

        try {
            Files.write(Path.of(selected), nonBlank, StandardCharsets.UTF_8);
            setStatus(Component.translatable("gui.topdownloading.tips.exported", nonBlank.size()), 0xFF4ADE80);
        } catch (IOException e) {
            setStatus(Component.translatable("gui.topdownloading.tips.io_error"), 0xFFF87171);
        }
    }

    private String openTxtDialog(String defaultPath) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer filters = stack.mallocPointer(1);
            filters.put(stack.UTF8("*.txt"));
            filters.flip();
            return TinyFileDialogs.tinyfd_openFileDialog(
                    Component.translatable("gui.topdownloading.tips.import").getString(),
                    defaultPath,
                    filters,
                    "Text files (*.txt)",
                    false
            );
        }
    }

    private String saveTxtDialog(String defaultPath) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer filters = stack.mallocPointer(1);
            filters.put(stack.UTF8("*.txt"));
            filters.flip();
            return TinyFileDialogs.tinyfd_saveFileDialog(
                    Component.translatable("gui.topdownloading.tips.export").getString(),
                    defaultPath,
                    filters,
                    "Text files (*.txt)"
            );
        }
    }

    private void setStatus(Component message, int color) {
        this.statusMessage = message;
        this.statusColor = color;
    }

    private final class TipsList extends ContainerObjectSelectionList<TipsList.TipEntry> {
        private static final int ROW_WIDTH = 340;

        private TipsList(Minecraft minecraft, int width, int height, int y, int itemHeight) {
            super(minecraft, width, height, y, itemHeight);
        }

        @Override
        public int getRowWidth() {
            return ROW_WIDTH;
        }

        private void clearAll() {
            clearEntries();
        }

        private void addTipRow(int index, String value) {
            addEntry(new TipEntry(index, value));
        }

        private final class TipEntry extends ContainerObjectSelectionList.Entry<TipEntry> {
            private final EditBox editBox;
            private final Button removeButton;

            private TipEntry(int index, String initialValue) {
                this.editBox = new EditBox(
                        Minecraft.getInstance().font,
                        0,
                        0,
                        ROW_WIDTH - 26,
                        20,
                        Component.literal("Tip " + (index + 1))
                );
                this.editBox.setMaxLength(MAX_TIP_LENGTH);
                this.editBox.setValue(initialValue != null ? initialValue : "");
                this.editBox.setResponder(text -> {
                    if (index >= 0 && index < workingTips.size()) {
                        workingTips.set(index, text);
                    }
                });

                this.removeButton = Button.builder(Component.literal("X"), btn -> removeTip(index))
                        .bounds(0, 0, 20, 20)
                        .build();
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
                int y = top + ((height - 20) / 2);
                editBox.setX(left);
                editBox.setY(y);
                editBox.render(guiGraphics, mouseX, mouseY, partialTick);

                removeButton.setX(left + width - 20);
                removeButton.setY(y);
                removeButton.render(guiGraphics, mouseX, mouseY, partialTick);
            }

            @Override
            public List<? extends GuiEventListener> children() {
                return List.of(editBox, removeButton);
            }

            @Override
            public List<? extends NarratableEntry> narratables() {
                return List.of(editBox, removeButton);
            }
        }
    }
}