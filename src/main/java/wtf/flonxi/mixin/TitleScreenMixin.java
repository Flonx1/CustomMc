package wtf.flonxi.mixin;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wtf.flonxi.CustomMinecraft;
import wtf.flonxi.config.ModConfig;
import wtf.flonxi.screen.ConfigScreen;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    private static final int BASE_BUTTON_Y = 72;

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void customMinecraft$onInit(CallbackInfo ci) {
        if (CustomMinecraft.CONFIG == null) {
            return;
        }

        if (!CustomMinecraft.CONFIG.mainMenu.showSplash) {
            ((TitleScreenAccessor)(Object)this).setSplash(null);
        }

        if (!CustomMinecraft.CONFIG.mainMenu.enabled) {
            int centerX = this.width / 2;
            int y = this.height / 4 + 48 + 72 + 12;

            this.addRenderableWidget(Button.builder(
                    Component.literal("CustomMC Config"),
                    button -> this.minecraft.setScreen(new ConfigScreen(this))
            ).bounds(centerX - 100, y, 200, 20).build());
            return;
        }

        this.clearWidgets();

        int centerX = this.width / 2;
        int y = this.height / 4 + 48;
        ModConfig.MainMenuConfig menu = CustomMinecraft.CONFIG.mainMenu;

        ModConfig.ButtonConfig sp = menu.singleplayerButton;
        if (sp.visible) {
            this.addRenderableWidget(Button.builder(
                    Component.literal(resolveLabel(sp, "Singleplayer")),
                    button -> this.minecraft.setScreen(new SelectWorldScreen(this))
            ).bounds(centerX + sp.x, y + sp.y - BASE_BUTTON_Y, sp.width, sp.height).build());
        }

        ModConfig.ButtonConfig mp = menu.multiplayerButton;
        if (mp.visible) {
            this.addRenderableWidget(Button.builder(
                    Component.literal(resolveLabel(mp, "Multiplayer")),
                    button -> this.minecraft.setScreen(new JoinMultiplayerScreen(this))
            ).bounds(centerX + mp.x, y + mp.y - BASE_BUTTON_Y, mp.width, mp.height).build());
        }

        ModConfig.ButtonConfig rm = menu.realmsButton;
        if (rm.visible) {
            this.addRenderableWidget(Button.builder(
                    Component.literal(resolveLabel(rm, "Minecraft Realms")),
                    button -> openRealms()
            ).bounds(centerX + rm.x, y + rm.y - BASE_BUTTON_Y, rm.width, rm.height).build());
        }

        ModConfig.ButtonConfig opt = menu.optionsButton;
        if (opt.visible) {
            this.addRenderableWidget(Button.builder(
                    Component.literal(resolveLabel(opt, "Options...")),
                    button -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options))
            ).bounds(centerX + opt.x, y + opt.y - BASE_BUTTON_Y, opt.width, opt.height).build());
        }

        ModConfig.ButtonConfig qt = menu.quitButton;
        if (qt.visible) {
            this.addRenderableWidget(Button.builder(
                    Component.literal(resolveLabel(qt, "Quit Game")),
                    button -> this.minecraft.stop()
            ).bounds(centerX + qt.x, y + qt.y - BASE_BUTTON_Y, qt.width, qt.height).build());
        }

        ModConfig.ButtonConfig cfg = menu.configButton;
        if (cfg.visible) {
            this.addRenderableWidget(Button.builder(
                    Component.literal(resolveLabel(cfg, "CustomMC Config")),
                    button -> this.minecraft.setScreen(new ConfigScreen(this))
            ).bounds(centerX + cfg.x, y + cfg.y - BASE_BUTTON_Y, cfg.width, cfg.height).build());
        }
    }

    private void openRealms() {
        if (this.minecraft == null) {
            return;
        }
        try {
            this.minecraft.setScreen(new com.mojang.realmsclient.RealmsMainScreen(this));
        } catch (Exception e) {
            CustomMinecraft.LOGGER.error("Failed to open Realms screen", e);
        }
    }

    private static String resolveLabel(ModConfig.ButtonConfig button, String fallback) {
        if (button.label == null || button.label.trim().isEmpty()) {
            return fallback;
        }
        return button.label;
    }
}
