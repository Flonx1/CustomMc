package wtf.flonxi.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import wtf.flonxi.CustomMinecraft;
import wtf.flonxi.config.ModConfig;
import wtf.flonxi.util.FileChooserHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private EditBox windowTitleField;
    private EditBox loadingTextField;
    private EditBox watermarkTextField;
    private EditBox watermarkXField;
    private EditBox watermarkYField;
    private EditBox backgroundPathField;
    private int scrollOffset = 0;
    private int maxScroll = 0;
    private static final int SECTION_SPACING = 8;
    private static final int ITEM_HEIGHT = 24;
    private static final int SECTION_HEADER = 16;
    private static final int CONTENT_TOP = 28;
    private static final int CONTENT_BOTTOM_MARGIN = 40;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Custom Minecraft Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        int centerX = this.width / 2;
        int contentWidth = 240;
        int leftX = centerX - contentWidth / 2;
        int y = CONTENT_TOP - scrollOffset;

        y += SECTION_HEADER + 4;

        this.windowTitleField = new EditBox(this.font, leftX, y, contentWidth, 20, Component.literal(""));
        this.windowTitleField.setValue(CustomMinecraft.CONFIG.windowTitle);
        this.windowTitleField.setMaxLength(100);
        this.addRenderableWidget(this.windowTitleField);
        y += ITEM_HEIGHT;

        this.loadingTextField = new EditBox(this.font, leftX, y, contentWidth, 20, Component.literal(""));
        this.loadingTextField.setValue(CustomMinecraft.CONFIG.loadingText);
        this.loadingTextField.setMaxLength(100);
        this.addRenderableWidget(this.loadingTextField);
        y += ITEM_HEIGHT;

        this.addRenderableWidget(Button.builder(
                Component.literal(toggleLabel("Custom Loading", CustomMinecraft.CONFIG.customLoadingScreen)),
                button -> {
                    CustomMinecraft.CONFIG.customLoadingScreen = !CustomMinecraft.CONFIG.customLoadingScreen;
                    button.setMessage(Component.literal(toggleLabel("Custom Loading", CustomMinecraft.CONFIG.customLoadingScreen)));
                }
        ).bounds(leftX, y, contentWidth, 20).build());
        y += ITEM_HEIGHT + SECTION_SPACING;

        y += SECTION_HEADER + 4;

        this.addRenderableWidget(Button.builder(
                Component.literal(toggleLabel("Custom Menu", CustomMinecraft.CONFIG.mainMenu.enabled)),
                button -> {
                    CustomMinecraft.CONFIG.mainMenu.enabled = !CustomMinecraft.CONFIG.mainMenu.enabled;
                    button.setMessage(Component.literal(toggleLabel("Custom Menu", CustomMinecraft.CONFIG.mainMenu.enabled)));
                }
        ).bounds(leftX, y, contentWidth, 20).build());
        y += ITEM_HEIGHT;

        this.addRenderableWidget(Button.builder(
                Component.literal("Edit Menu Buttons"),
                button -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new MenuEditorScreen(this));
                    }
                }
        ).bounds(leftX, y, contentWidth, 20).build());
        y += ITEM_HEIGHT + SECTION_SPACING;

        y += SECTION_HEADER + 4;

        this.addRenderableWidget(Button.builder(
                Component.literal(toggleLabel("Custom Background", CustomMinecraft.CONFIG.mainMenu.useCustomBackground)),
                button -> {
                    CustomMinecraft.CONFIG.mainMenu.useCustomBackground = !CustomMinecraft.CONFIG.mainMenu.useCustomBackground;
                    button.setMessage(Component.literal(toggleLabel("Custom Background", CustomMinecraft.CONFIG.mainMenu.useCustomBackground)));
                }
        ).bounds(leftX, y, contentWidth, 20).build());
        y += ITEM_HEIGHT;

        this.backgroundPathField = new EditBox(this.font, leftX, y, contentWidth - 55, 20, Component.literal(""));
        this.backgroundPathField.setValue(CustomMinecraft.CONFIG.mainMenu.customBackgroundPath);
        this.backgroundPathField.setMaxLength(500);
        this.backgroundPathField.setEditable(false);
        this.addRenderableWidget(this.backgroundPathField);

        this.addRenderableWidget(Button.builder(
                Component.literal("Browse"),
                button -> {
                    button.active = false;
                    FileChooserHelper.openFileChooser().thenAccept(path -> {
                        if (this.minecraft != null) {
                            this.minecraft.execute(() -> {
                                if (path != null) {
                                    String normalizedPath = normalizeBackgroundPath(path);
                                    if (isAllowedBackgroundImage(normalizedPath)) {
                                        this.backgroundPathField.setValue(normalizedPath);
                                        CustomMinecraft.CONFIG.mainMenu.customBackgroundPath = normalizedPath;
                                    } else {
                                        CustomMinecraft.LOGGER.warn("Rejected background image with unsupported extension: {}", path);
                                    }
                                }
                                button.active = true;
                            });
                        }
                    });
                }
        ).bounds(leftX + contentWidth - 50, y, 50, 20).build());
        y += ITEM_HEIGHT + SECTION_SPACING;

        y += SECTION_HEADER + 4;

        this.watermarkTextField = new EditBox(this.font, leftX, y, contentWidth, 20, Component.literal(""));
        this.watermarkTextField.setValue(CustomMinecraft.CONFIG.watermark.text);
        this.watermarkTextField.setMaxLength(100);
        this.addRenderableWidget(this.watermarkTextField);
        y += ITEM_HEIGHT;

        this.addRenderableWidget(Button.builder(
                Component.literal(toggleLabel("Watermark", CustomMinecraft.CONFIG.watermark.enabled)),
                button -> {
                    CustomMinecraft.CONFIG.watermark.enabled = !CustomMinecraft.CONFIG.watermark.enabled;
                    button.setMessage(Component.literal(toggleLabel("Watermark", CustomMinecraft.CONFIG.watermark.enabled)));
                }
        ).bounds(leftX, y, contentWidth, 20).build());
        y += ITEM_HEIGHT;

        this.watermarkXField = new EditBox(this.font, leftX, y, contentWidth / 2 - 2, 20, Component.literal(""));
        this.watermarkXField.setValue(String.valueOf(CustomMinecraft.CONFIG.watermark.x));
        this.watermarkXField.setMaxLength(5);
        this.addRenderableWidget(this.watermarkXField);

        this.watermarkYField = new EditBox(this.font, leftX + contentWidth / 2 + 2, y, contentWidth / 2 - 2, 20, Component.literal(""));
        this.watermarkYField.setValue(String.valueOf(CustomMinecraft.CONFIG.watermark.y));
        this.watermarkYField.setMaxLength(5);
        this.addRenderableWidget(this.watermarkYField);
        y += ITEM_HEIGHT;

        this.addRenderableWidget(Button.builder(
                Component.literal("Position: " + formatPositionName(CustomMinecraft.CONFIG.watermark.position)),
                button -> {
                    ModConfig.Position[] positions = ModConfig.Position.values();
                    int currentIndex = CustomMinecraft.CONFIG.watermark.position.ordinal();
                    int nextIndex = (currentIndex + 1) % positions.length;
                    CustomMinecraft.CONFIG.watermark.position = positions[nextIndex];
                    button.setMessage(Component.literal("Position: " + formatPositionName(CustomMinecraft.CONFIG.watermark.position)));
                }
        ).bounds(leftX, y, contentWidth, 20).build());
        y += ITEM_HEIGHT;

        this.addRenderableWidget(Button.builder(
                Component.literal("Drag Editor"),
                button -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new WatermarkEditorScreen(this));
                    }
                }
        ).bounds(leftX, y, contentWidth, 20).build());
        y += ITEM_HEIGHT;

        this.maxScroll = Math.max(0, (y + scrollOffset) - (this.height - CONTENT_BOTTOM_MARGIN - CONTENT_TOP));

        int bottomY = this.height - 30;

        this.addRenderableWidget(Button.builder(
                Component.literal("Save"),
                button -> {
                    this.saveConfig();
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(this.parent);
                    }
                }
        ).bounds(centerX - contentWidth / 2, bottomY, contentWidth / 2 - 2, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Cancel"),
                button -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(this.parent);
                    }
                }
        ).bounds(centerX + 2, bottomY, contentWidth / 2 - 2, 20).build());
    }

    private void saveConfig() {
        CustomMinecraft.CONFIG.windowTitle = nonBlankOrFallback(this.windowTitleField.getValue(), "Custom Minecraft");
        CustomMinecraft.CONFIG.loadingText = nonBlankOrFallback(this.loadingTextField.getValue(), "Loading Custom Game...");
        CustomMinecraft.CONFIG.watermark.text = nonBlankOrFallback(this.watermarkTextField.getValue(), "Custom Minecraft");
        String normalizedPath = normalizeBackgroundPath(this.backgroundPathField.getValue());
        if (!isAllowedBackgroundImage(normalizedPath)) {
            String previous = normalizeBackgroundPath(CustomMinecraft.CONFIG.mainMenu.customBackgroundPath);
            if (isAllowedBackgroundImage(previous)) {
                normalizedPath = previous;
            }
        }
        this.backgroundPathField.setValue(normalizedPath);
        CustomMinecraft.CONFIG.mainMenu.customBackgroundPath = normalizedPath;

        try {
            CustomMinecraft.CONFIG.watermark.x = Integer.parseInt(this.watermarkXField.getValue());
        } catch (NumberFormatException ignored) {}

        try {
            CustomMinecraft.CONFIG.watermark.y = Integer.parseInt(this.watermarkYField.getValue());
        } catch (NumberFormatException ignored) {}

        CustomMinecraft.CONFIG.save();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        this.scrollOffset = Mth.clamp(this.scrollOffset - (int)(verticalAmount * 10), 0, this.maxScroll);
        this.init();
        return true;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(guiGraphics, mouseX, mouseY, delta);

        int centerX = this.width / 2;
        int contentWidth = 240;
        int leftX = centerX - contentWidth / 2;
        int panelLeft = leftX - 10;
        int panelRight = leftX + contentWidth + 10;

        guiGraphics.fill(panelLeft, 0, panelRight, this.height, 0x80000000);

        guiGraphics.fill(panelLeft, 0, panelRight, 24, 0xA0000000);
        guiGraphics.drawCenteredString(this.font, this.title, centerX, 8, 0xFFFFFF);

        guiGraphics.fill(panelLeft, 24, panelRight, 25, 0xFF3399FF);

        int y = CONTENT_TOP - scrollOffset;

        drawSectionHeader(guiGraphics, "General", leftX, y, contentWidth);
        y += SECTION_HEADER + 4;

        drawFieldLabel(guiGraphics, "Window Title", leftX + 2, y - 1);
        y += ITEM_HEIGHT;
        drawFieldLabel(guiGraphics, "Loading Text", leftX + 2, y - 1);
        y += ITEM_HEIGHT;
        y += ITEM_HEIGHT + SECTION_SPACING;

        drawSectionHeader(guiGraphics, "Main Menu", leftX, y, contentWidth);
        y += SECTION_HEADER + 4;
        y += ITEM_HEIGHT;
        y += ITEM_HEIGHT + SECTION_SPACING;

        drawSectionHeader(guiGraphics, "Background", leftX, y, contentWidth);
        y += SECTION_HEADER + 4;
        y += ITEM_HEIGHT;
        drawFieldLabel(guiGraphics, "Image Path", leftX + 2, y - 1);
        y += ITEM_HEIGHT + SECTION_SPACING;

        drawSectionHeader(guiGraphics, "Watermark", leftX, y, contentWidth);
        y += SECTION_HEADER + 4;
        drawFieldLabel(guiGraphics, "Watermark Text", leftX + 2, y - 1);
        y += ITEM_HEIGHT;
        y += ITEM_HEIGHT;
        drawFieldLabel(guiGraphics, "X", leftX + 2, y - 1);
        drawFieldLabel(guiGraphics, "Y", leftX + contentWidth / 2 + 4, y - 1);

        guiGraphics.fill(panelLeft, this.height - 38, panelRight, this.height - 37, 0xFF3399FF);

        super.render(guiGraphics, mouseX, mouseY, delta);

        if (this.maxScroll > 0) {
            int scrollBarHeight = this.height - CONTENT_TOP - CONTENT_BOTTOM_MARGIN;
            int thumbHeight = Math.max(20, scrollBarHeight * scrollBarHeight / (scrollBarHeight + this.maxScroll));
            int thumbY = CONTENT_TOP + (scrollBarHeight - thumbHeight) * this.scrollOffset / this.maxScroll;
            guiGraphics.fill(panelRight - 3, CONTENT_TOP, panelRight, CONTENT_TOP + scrollBarHeight, 0x40FFFFFF);
            guiGraphics.fill(panelRight - 3, thumbY, panelRight, thumbY + thumbHeight, 0xA03399FF);
        }
    }

    private void drawSectionHeader(GuiGraphics guiGraphics, String text, int x, int y, int width) {
        guiGraphics.fill(x, y, x + width, y + SECTION_HEADER, 0x60000000);
        guiGraphics.fill(x, y + SECTION_HEADER - 1, x + width, y + SECTION_HEADER, 0xFF3399FF);
        guiGraphics.drawString(this.font, text, x + 4, y + 4, 0xFFFFFF);
    }

    private void drawFieldLabel(GuiGraphics guiGraphics, String text, int x, int y) {
        guiGraphics.drawString(this.font, text, x, y, 0xAAAAAA);
    }

    private static String toggleLabel(String name, boolean enabled) {
        return name + ": " + (enabled ? "ON" : "OFF");
    }

    private static String nonBlankOrFallback(String value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    private static String formatPositionName(ModConfig.Position position) {
        if (position == null) {
            return "TOP LEFT";
        }
        return position.name().replace('_', ' ');
    }

    private static boolean isAllowedBackgroundImage(String path) {
        if (path == null) {
            return false;
        }
        String normalized = path.trim().toLowerCase(Locale.ROOT);
        return normalized.endsWith(".png")
                || normalized.endsWith(".jpg")
                || normalized.endsWith(".jpeg")
                || normalized.endsWith(".gif");
    }

    private static String normalizeBackgroundPath(String path) {
        if (path == null) {
            return "";
        }

        String trimmed = stripWrappingQuotes(path.trim());
        if (trimmed.isEmpty()) {
            return "";
        }
        if (isAllowedBackgroundImage(trimmed)) {
            return trimmed;
        }

        Path basePath = Paths.get(trimmed);
        String fileName = basePath.getFileName() == null ? "" : basePath.getFileName().toString();
        if (fileName.contains(".")) {
            return trimmed;
        }

        String[] suffixes = {".png", ".jpg", ".jpeg", ".gif"};
        for (String suffix : suffixes) {
            Path candidate = Paths.get(trimmed + suffix);
            if (Files.exists(candidate) && Files.isRegularFile(candidate)) {
                return candidate.toString();
            }
        }

        Path parent = basePath.getParent();
        if (parent != null && Files.isDirectory(parent)) {
            String lowerPrefix = fileName.toLowerCase(Locale.ROOT);
            List<Path> prefixMatches = new ArrayList<>();
            try (var stream = Files.list(parent)) {
                stream.forEach(candidate -> {
                    String candidateName = candidate.getFileName() == null ? "" : candidate.getFileName().toString();
                    String lowerName = candidateName.toLowerCase(Locale.ROOT);
                    if (Files.isRegularFile(candidate)
                            && lowerName.startsWith(lowerPrefix)
                            && (lowerName.endsWith(".png") || lowerName.endsWith(".jpg")
                            || lowerName.endsWith(".jpeg") || lowerName.endsWith(".gif"))) {
                        prefixMatches.add(candidate);
                    }
                });
            } catch (Exception ignored) {
            }

            if (!prefixMatches.isEmpty()) {
                prefixMatches.sort(Comparator.comparingInt(p -> p.getFileName().toString().length()));
                return prefixMatches.get(0).toString();
            }
        }

        return trimmed;
    }

    private static String stripWrappingQuotes(String value) {
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1).trim();
        }
        return value;
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
