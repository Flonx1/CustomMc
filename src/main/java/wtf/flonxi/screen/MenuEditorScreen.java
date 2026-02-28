package wtf.flonxi.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import wtf.flonxi.CustomMinecraft;
import wtf.flonxi.config.ModConfig;

import java.util.LinkedHashMap;
import java.util.Map;

public class MenuEditorScreen extends Screen {
    private static final String SINGLEPLAYER = "singleplayer";
    private static final String MULTIPLAYER = "multiplayer";
    private static final String REALMS = "realms";
    private static final String OPTIONS = "options";
    private static final String QUIT = "quit";
    private static final String CONFIG = "config";
    private static final String[] BUTTON_ORDER = {SINGLEPLAYER, MULTIPLAYER, REALMS, OPTIONS, QUIT, CONFIG};

    private final Screen parent;
    private final Map<String, ModConfig.ButtonConfig> buttonConfigs = new LinkedHashMap<>();

    private String selectedButton = SINGLEPLAYER;
    private boolean dragging = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    private boolean showLogo;
    private boolean showSplash;

    private EditBox labelField;

    public MenuEditorScreen(Screen parent) {
        super(Component.literal("Menu Editor"));
        this.parent = parent;
        this.buttonConfigs.put(SINGLEPLAYER, ModConfig.copyButton(CustomMinecraft.CONFIG.mainMenu.singleplayerButton));
        this.buttonConfigs.put(MULTIPLAYER, ModConfig.copyButton(CustomMinecraft.CONFIG.mainMenu.multiplayerButton));
        this.buttonConfigs.put(REALMS, ModConfig.copyButton(CustomMinecraft.CONFIG.mainMenu.realmsButton));
        this.buttonConfigs.put(OPTIONS, ModConfig.copyButton(CustomMinecraft.CONFIG.mainMenu.optionsButton));
        this.buttonConfigs.put(QUIT, ModConfig.copyButton(CustomMinecraft.CONFIG.mainMenu.quitButton));
        this.buttonConfigs.put(CONFIG, ModConfig.copyButton(CustomMinecraft.CONFIG.mainMenu.configButton));
        this.showLogo = CustomMinecraft.CONFIG.mainMenu.showLogo;
        this.showSplash = CustomMinecraft.CONFIG.mainMenu.showSplash;
    }

    private ModConfig.ButtonConfig getButtonByName(String name) {
        return buttonConfigs.get(name);
    }

    @Override
    protected void init() {
        int leftX = 10;
        int startY = 30;
        int spacing = 22;
        String[] displayNames = {"Singleplayer", "Multiplayer", "Realms", "Options", "Quit", "Config"};

        for (int i = 0; i < BUTTON_ORDER.length; i++) {
            String key = BUTTON_ORDER[i];
            String label = key.equals(selectedButton) ? "> " + displayNames[i] : displayNames[i];
            this.addRenderableWidget(Button.builder(
                    Component.literal(label),
                    button -> selectButton(key)
            ).bounds(leftX, startY + spacing * i, 100, 20).build());
        }

        int rightX = this.width - 130;

        this.addRenderableWidget(Button.builder(
                Component.literal(showLogo ? "Logo: ON" : "Logo: OFF"),
                button -> {
                    showLogo = !showLogo;
                    button.setMessage(Component.literal(showLogo ? "Logo: ON" : "Logo: OFF"));
                }
        ).bounds(rightX, startY, 120, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal(showSplash ? "Splash: ON" : "Splash: OFF"),
                button -> {
                    showSplash = !showSplash;
                    button.setMessage(Component.literal(showSplash ? "Splash: ON" : "Splash: OFF"));
                }
        ).bounds(rightX, startY + spacing, 120, 20).build());

        ModConfig.ButtonConfig selected = getButtonByName(selectedButton);

        this.addRenderableWidget(Button.builder(
                Component.literal(selected.visible ? "Visible: ON" : "Visible: OFF"),
                button -> {
                    ModConfig.ButtonConfig sel = getButtonByName(selectedButton);
                    if (sel != null) {
                        sel.visible = !sel.visible;
                        button.setMessage(Component.literal(sel.visible ? "Visible: ON" : "Visible: OFF"));
                    }
                }
        ).bounds(rightX, startY + spacing * 3, 120, 20).build());

        this.labelField = new EditBox(this.font, rightX, startY + spacing * 4 + 12, 120, 20, Component.literal("Label"));
        this.labelField.setValue(selected.label != null ? selected.label : "");
        this.labelField.setMaxLength(50);
        this.addRenderableWidget(this.labelField);

        this.addRenderableWidget(Button.builder(
                Component.literal("Apply Label"),
                button -> {
                    ModConfig.ButtonConfig sel = getButtonByName(selectedButton);
                    if (sel != null && labelField != null) {
                        sel.label = labelField.getValue();
                    }
                }
        ).bounds(rightX, startY + spacing * 6, 120, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Reset All"),
                button -> resetPositions()
        ).bounds(rightX, startY + spacing * 7 + 10, 120, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Save & Exit"),
                button -> saveAndExit()
        ).bounds(this.width / 2 - 102, this.height - 30, 100, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Cancel"),
                button -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(this.parent);
                    }
                }
        ).bounds(this.width / 2 + 2, this.height - 30, 100, 20).build());
    }

    private void saveAndExit() {
        ModConfig.ButtonConfig sel = getButtonByName(selectedButton);
        if (sel != null && labelField != null) {
            sel.label = labelField.getValue();
        }

        ModConfig.copyButtonValues(CustomMinecraft.CONFIG.mainMenu.singleplayerButton, buttonConfigs.get(SINGLEPLAYER));
        ModConfig.copyButtonValues(CustomMinecraft.CONFIG.mainMenu.multiplayerButton, buttonConfigs.get(MULTIPLAYER));
        ModConfig.copyButtonValues(CustomMinecraft.CONFIG.mainMenu.realmsButton, buttonConfigs.get(REALMS));
        ModConfig.copyButtonValues(CustomMinecraft.CONFIG.mainMenu.optionsButton, buttonConfigs.get(OPTIONS));
        ModConfig.copyButtonValues(CustomMinecraft.CONFIG.mainMenu.quitButton, buttonConfigs.get(QUIT));
        ModConfig.copyButtonValues(CustomMinecraft.CONFIG.mainMenu.configButton, buttonConfigs.get(CONFIG));

        CustomMinecraft.CONFIG.mainMenu.showLogo = showLogo;
        CustomMinecraft.CONFIG.mainMenu.showSplash = showSplash;

        CustomMinecraft.CONFIG.save();

        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private void resetPositions() {
        buttonConfigs.put(SINGLEPLAYER, ModConfig.defaultsSingleplayer());
        buttonConfigs.put(MULTIPLAYER, ModConfig.defaultsMultiplayer());
        buttonConfigs.put(REALMS, ModConfig.defaultsRealms());
        buttonConfigs.put(OPTIONS, ModConfig.defaultsOptions());
        buttonConfigs.put(QUIT, ModConfig.defaultsQuit());
        buttonConfigs.put(CONFIG, ModConfig.defaultsConfig());
        this.rebuildWidgets();
    }

    private void selectButton(String name) {
        ModConfig.ButtonConfig currentSel = getButtonByName(selectedButton);
        if (currentSel != null && labelField != null) {
            currentSel.label = labelField.getValue();
        }
        this.selectedButton = name;
        this.rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(guiGraphics, mouseX, mouseY, delta);

        int leftPanelX = 6;
        int leftPanelW = 108;
        int rightPanelW = 128;
        int rightPanelX = this.width - rightPanelW - 6;
        int top = 24;
        int bottom = this.height - 40;

        // Side panels for control groups.
        guiGraphics.fill(leftPanelX, top, leftPanelX + leftPanelW, bottom, 0x7A101820);
        guiGraphics.fill(rightPanelX, top, rightPanelX + rightPanelW, bottom, 0x7A101820);

        guiGraphics.fill(leftPanelX, top, leftPanelX + leftPanelW, top + 1, 0xFF3DB4D9);
        guiGraphics.fill(rightPanelX, top, rightPanelX + rightPanelW, top + 1, 0xFF3DB4D9);

        int centerX = this.width / 2;
        int baseY = 60;
        int previewY = baseY + 40;
        int previewLeft = centerX - 130;
        int previewRight = centerX + 130;
        int previewTop = baseY - 8;
        int previewBottom = previewY + 122;

        guiGraphics.fill(previewLeft, previewTop, previewRight, previewBottom, 0x55101820);
        guiGraphics.fill(previewLeft, previewTop, previewRight, previewTop + 1, 0xA03DB4D9);
        guiGraphics.fill(previewLeft, previewBottom - 1, previewRight, previewBottom, 0x703DB4D9);

        // Light grid to make button positioning easier.
        for (int x = previewLeft + 10; x < previewRight; x += 20) {
            guiGraphics.fill(x, previewTop + 8, x + 1, previewBottom - 6, 0x14FFFFFF);
        }
        for (int y = previewTop + 8; y < previewBottom; y += 20) {
            guiGraphics.fill(previewLeft + 8, y, previewRight - 8, y + 1, 0x14FFFFFF);
        }

        super.render(guiGraphics, mouseX, mouseY, delta);

        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xEAFBFF);

        int rightX = this.width - 130;
        guiGraphics.drawString(this.font, "Buttons", 14, 28, 0xC9F5FF);
        guiGraphics.drawString(this.font, "Display", rightX, 28, 0xC9F5FF);
        guiGraphics.drawString(this.font, "Button Settings", rightX, 30 + 22 * 2 + 5, 0xC9F5FF);
        guiGraphics.drawString(this.font, "Label:", rightX, 30 + 22 * 4, 0xB0C7CF);

        guiGraphics.drawCenteredString(this.font, "Drag buttons to move | Click Apply Label", this.width / 2, this.height - 50, 0xA7BDC5);

        if (showLogo) {
            guiGraphics.fill(centerX - 60, baseY, centerX + 60, baseY + 30, 0x40FFFFFF);
            guiGraphics.drawCenteredString(this.font, "[LOGO]", centerX, baseY + 11, 0xEAFBFF);
        }

        if (showSplash) {
            guiGraphics.drawString(this.font, "Splash!", centerX + 65, baseY + 20, 0xFFE788);
        }

        for (String key : BUTTON_ORDER) {
            renderButtonPreview(guiGraphics, centerX, previewY, getButtonByName(key), key);
        }
    }

    private void renderButtonPreview(GuiGraphics guiGraphics, int centerX, int baseY, ModConfig.ButtonConfig btn, String name) {
        if (!btn.visible) return;

        int x = centerX + btn.x;
        int y = baseY + btn.y - 72;

        boolean selected = selectedButton.equals(name);
        int pulse = (int) (System.currentTimeMillis() / 8L) & 0x1F;
        int selectedBoost = selected ? Mth.clamp(0x30 + pulse, 0, 0x5F) : 0;
        int bgColor = selected ? (0xA0000000 | ((0x60 + selectedBoost) << 16) | ((0x50 + selectedBoost / 2) << 8)) : 0xA0384147;
        int borderColor = selected ? 0xFFFFD25A : 0xFF7A8C96;

        guiGraphics.fill(x - 1, y - 1, x + btn.width + 1, y + btn.height + 1, borderColor);
        guiGraphics.fill(x, y, x + btn.width, y + btn.height, bgColor);

        String label = btn.label != null ? btn.label : "";
        guiGraphics.drawCenteredString(this.font, label, x + btn.width / 2, y + 6, 0xF2FAFF);

        if (selected) {
            guiGraphics.drawString(this.font, "X:" + btn.x + " Y:" + btn.y, x, y - 10, 0xFFD67A);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int centerX = this.width / 2;
            int baseY = 60 + 40;
            for (String key : BUTTON_ORDER) {
                ModConfig.ButtonConfig btn = getButtonByName(key);
                if (!btn.visible) continue;

                int x = centerX + btn.x;
                int y = baseY + btn.y - 72;

                if (mouseX >= x && mouseX <= x + btn.width && mouseY >= y && mouseY <= y + btn.height) {
                    ModConfig.ButtonConfig currentSel = getButtonByName(selectedButton);
                    if (currentSel != null && labelField != null) {
                        currentSel.label = labelField.getValue();
                    }

                    selectedButton = key;
                    dragging = true;
                    dragOffsetX = (int) (mouseX - x);
                    dragOffsetY = (int) (mouseY - y);
                    this.rebuildWidgets();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            dragging = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging) {
            int centerX = this.width / 2;
            int baseY = 60 + 40;

            ModConfig.ButtonConfig btn = getButtonByName(selectedButton);
            if (btn != null) {
                int newX = (int) (mouseX - dragOffsetX - centerX);
                int newY = (int) (mouseY - dragOffsetY - baseY + 72);

                if (!wouldOverlapAnotherButton(selectedButton, newX, newY, btn.width, btn.height)) {
                    btn.x = newX;
                    btn.y = newY;
                }
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    private boolean wouldOverlapAnotherButton(String movingName, int candidateX, int candidateY, int width, int height) {
        int left = candidateX;
        int top = candidateY - 72;
        int right = left + width;
        int bottom = top + height;

        for (String key : BUTTON_ORDER) {
            if (key.equals(movingName)) {
                continue;
            }

            ModConfig.ButtonConfig other = getButtonByName(key);
            if (other == null || !other.visible) {
                continue;
            }

            int otherLeft = other.x;
            int otherTop = other.y - 72;
            int otherRight = otherLeft + other.width;
            int otherBottom = otherTop + other.height;

            if (left < otherRight && right > otherLeft && top < otherBottom && bottom > otherTop) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
