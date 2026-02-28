package wtf.flonxi.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import wtf.flonxi.CustomMinecraft;
import wtf.flonxi.config.ModConfig;

public class WatermarkEditorScreen extends Screen {
    private final Screen parent;
    private int watermarkX;
    private int watermarkY;
    private boolean dragging = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public WatermarkEditorScreen(Screen parent) {
        super(Component.literal("Watermark Position Editor"));
        this.parent = parent;
        this.watermarkX = CustomMinecraft.CONFIG.watermark.x;
        this.watermarkY = CustomMinecraft.CONFIG.watermark.y;
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.literal("Save"), button -> {
            CustomMinecraft.CONFIG.watermark.x = this.watermarkX;
            CustomMinecraft.CONFIG.watermark.y = this.watermarkY;
            CustomMinecraft.CONFIG.watermark.position = ModConfig.Position.CUSTOM;
            CustomMinecraft.CONFIG.save();
            if (this.minecraft != null) {
                this.minecraft.setScreen(this.parent);
            }
        }).bounds(this.width / 2 - 102, this.height - 30, 100, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> {
            if (this.minecraft != null) {
                this.minecraft.setScreen(this.parent);
            }
        }).bounds(this.width / 2 + 2, this.height - 30, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(guiGraphics, mouseX, mouseY, delta);
        super.render(guiGraphics, mouseX, mouseY, delta);

        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFF);
        guiGraphics.drawCenteredString(this.font, "Drag the watermark to position it", this.width / 2, 25, 0xAAAAAA);
        guiGraphics.drawCenteredString(this.font, "Position: X=" + watermarkX + " Y=" + watermarkY, this.width / 2, 40, 0xAAAAAA);

        String watermarkText = CustomMinecraft.CONFIG.watermark.text;
        int textWidth = this.font.width(watermarkText);
        int textHeight = 9;

        int renderX = watermarkX;
        int renderY = watermarkY;

        guiGraphics.fill(renderX - 2, renderY - 2, renderX + textWidth + 2, renderY + textHeight + 2, 0x80FF0000);

        if (CustomMinecraft.CONFIG.watermark.shadow) {
            guiGraphics.drawString(this.font, watermarkText, renderX, renderY, CustomMinecraft.CONFIG.watermark.color);
        } else {
            guiGraphics.drawString(this.font, watermarkText, renderX, renderY, CustomMinecraft.CONFIG.watermark.color, false);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            String watermarkText = CustomMinecraft.CONFIG.watermark.text;
            int textWidth = this.font.width(watermarkText);
            int textHeight = 9;

            if (mouseX >= watermarkX - 2 && mouseX <= watermarkX + textWidth + 2 &&
                mouseY >= watermarkY - 2 && mouseY <= watermarkY + textHeight + 2) {
                dragging = true;
                dragOffsetX = (int) (mouseX - watermarkX);
                dragOffsetY = (int) (mouseY - watermarkY);
                return true;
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
            watermarkX = (int) (mouseX - dragOffsetX);
            watermarkY = (int) (mouseY - dragOffsetY);

            watermarkX = Math.max(0, Math.min(watermarkX, this.width - this.font.width(CustomMinecraft.CONFIG.watermark.text)));
            watermarkY = Math.max(0, Math.min(watermarkY, this.height - 9));

            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
