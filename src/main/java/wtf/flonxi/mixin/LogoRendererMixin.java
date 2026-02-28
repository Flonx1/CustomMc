package wtf.flonxi.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wtf.flonxi.CustomMinecraft;

@Mixin(LogoRenderer.class)
public class LogoRendererMixin {

    @Inject(method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IF)V", at = @At("HEAD"), cancellable = true)
    private void customMinecraft$hideLogo(GuiGraphics guiGraphics, int screenWidth, float partialTick, CallbackInfo ci) {
        if (CustomMinecraft.CONFIG != null && CustomMinecraft.CONFIG.mainMenu.enabled && !CustomMinecraft.CONFIG.mainMenu.showLogo) {
            ci.cancel();
        }
    }
}