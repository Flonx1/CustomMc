package wtf.flonxi.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wtf.flonxi.CustomMinecraft;

@Mixin(LoadingOverlay.class)
public class LoadingOverlayMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void onRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (CustomMinecraft.CONFIG != null && CustomMinecraft.CONFIG.customLoadingScreen) {
            int width = guiGraphics.guiWidth();
            int height = guiGraphics.guiHeight();
            guiGraphics.drawCenteredString(
                net.minecraft.client.Minecraft.getInstance().font,
                CustomMinecraft.CONFIG.loadingText,
                width / 2,
                height / 2 + 50,
                0xFFFFFF
            );
        }
    }
}
