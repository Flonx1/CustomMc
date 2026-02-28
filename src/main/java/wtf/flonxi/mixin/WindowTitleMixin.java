package wtf.flonxi.mixin;

import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wtf.flonxi.CustomMinecraft;

@Mixin(Window.class)
public class WindowTitleMixin {
    @Inject(method = "setTitle", at = @At("HEAD"), cancellable = true)
    private void onSetTitle(String title, CallbackInfo ci) {
        if (CustomMinecraft.CONFIG != null && CustomMinecraft.CONFIG.windowTitle != null) {
            ci.cancel();
            org.lwjgl.glfw.GLFW.glfwSetWindowTitle(((WindowAccessor) this).getWindow(), CustomMinecraft.CONFIG.windowTitle);
        }
    }
}
