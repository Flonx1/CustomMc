package wtf.flonxi.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wtf.flonxi.CustomMinecraft;
import wtf.flonxi.config.ModConfig;

@Mixin(Gui.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("RETURN"))
    private void onRender(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }

        if (CustomMinecraft.CONFIG == null || !CustomMinecraft.CONFIG.watermark.enabled) {
            return;
        }

        ModConfig.WatermarkConfig wm = CustomMinecraft.CONFIG.watermark;
        String text = wm.text == null ? "" : wm.text;
        int textWidth = mc.font.width(text);
        int textHeight = mc.font.lineHeight;
        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();

        int x;
        int y;
        switch (wm.position) {
            case TOP_RIGHT -> {
                x = screenWidth - textWidth - wm.x;
                y = wm.y;
            }
            case BOTTOM_LEFT -> {
                x = wm.x;
                y = screenHeight - textHeight - wm.y;
            }
            case BOTTOM_RIGHT -> {
                x = screenWidth - textWidth - wm.x;
                y = screenHeight - textHeight - wm.y;
            }
            case CENTER -> {
                x = (screenWidth - textWidth) / 2 + wm.x;
                y = (screenHeight - textHeight) / 2 + wm.y;
            }
            case CUSTOM -> {
                x = wm.x;
                y = wm.y;
            }
            case TOP_LEFT -> {
                x = wm.x;
                y = wm.y;
            }
            default -> {
                x = wm.x;
                y = wm.y;
            }
        }

        x = Math.max(0, Math.min(x, Math.max(0, screenWidth - textWidth)));
        y = Math.max(0, Math.min(y, Math.max(0, screenHeight - textHeight)));

        if (wm.shadow) {
            guiGraphics.drawString(mc.font, text, x, y, wm.color);
        } else {
            guiGraphics.drawString(mc.font, text, x, y, wm.color, false);
        }
    }
}
