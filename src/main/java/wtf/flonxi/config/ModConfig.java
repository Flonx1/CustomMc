package wtf.flonxi.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import wtf.flonxi.CustomMinecraft;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File("config/customminecraft.json");
    private static final int MAX_TEXT_LENGTH = 100;

    public String windowTitle = "Custom Minecraft";
    public String loadingText = "Loading Custom Game...";
    public boolean customLoadingScreen = true;

    public MainMenuConfig mainMenu = new MainMenuConfig();
    public WatermarkConfig watermark = new WatermarkConfig();

    public static class MainMenuConfig {
        public boolean enabled = true;
        public String backgroundImage = "customminecraft:textures/gui/background.png";
        public boolean useCustomBackground = false;
        public String customBackgroundPath = "";

        public boolean showLogo = true;
        public boolean showEdition = true;
        public boolean showSplash = true;

        public ButtonConfig singleplayerButton = defaultsSingleplayer();
        public ButtonConfig multiplayerButton = defaultsMultiplayer();
        public ButtonConfig realmsButton = defaultsRealms();
        public ButtonConfig optionsButton = defaultsOptions();
        public ButtonConfig quitButton = defaultsQuit();
        public ButtonConfig configButton = defaultsConfig();
    }

    public static class ButtonConfig {
        public int x;
        public int y;
        public int width;
        public int height;
        public String label;
        public boolean visible;

        public ButtonConfig() {
            this(0, 0, 200, 20, "", true);
        }

        public ButtonConfig(int x, int y, int width, int height, String label, boolean visible) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.label = label;
            this.visible = visible;
        }
    }

    public static class WatermarkConfig {
        public boolean enabled = true;
        public String text = "Custom Minecraft";
        public int x = 2;
        public int y = 2;
        public int color = 0xFFFFFF;
        public boolean shadow = true;
        public Position position = Position.TOP_LEFT;
    }

    public enum Position {
        TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, CENTER, CUSTOM
    }

    public static ButtonConfig defaultsSingleplayer() {
        return new ButtonConfig(-100, 72, 200, 20, "Singleplayer", true);
    }

    public static ButtonConfig defaultsMultiplayer() {
        return new ButtonConfig(-100, 96, 200, 20, "Multiplayer", true);
    }

    public static ButtonConfig defaultsRealms() {
        return new ButtonConfig(-100, 120, 200, 20, "Minecraft Realms", true);
    }

    public static ButtonConfig defaultsOptions() {
        return new ButtonConfig(-100, 156, 98, 20, "Options...", true);
    }

    public static ButtonConfig defaultsQuit() {
        return new ButtonConfig(2, 156, 98, 20, "Quit Game", true);
    }

    public static ButtonConfig defaultsConfig() {
        return new ButtonConfig(-100, 180, 200, 20, "CustomMC Config", true);
    }

    public static ButtonConfig copyButton(ButtonConfig source) {
        if (source == null) {
            return new ButtonConfig();
        }
        return new ButtonConfig(source.x, source.y, source.width, source.height, source.label, source.visible);
    }

    public static void copyButtonValues(ButtonConfig target, ButtonConfig source) {
        if (target == null || source == null) {
            return;
        }
        target.x = source.x;
        target.y = source.y;
        target.width = source.width;
        target.height = source.height;
        target.label = source.label;
        target.visible = source.visible;
    }

    public static ModConfig load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                ModConfig config = GSON.fromJson(reader, ModConfig.class);
                if (config != null) {
                    config.ensureDefaults();
                    return config;
                }
            } catch (IOException e) {
                CustomMinecraft.LOGGER.error("Failed to load config", e);
            }
        }
        ModConfig config = new ModConfig();
        config.save();
        return config;
    }

    private void ensureDefaults() {
        windowTitle = sanitizeText(windowTitle, "Custom Minecraft");
        loadingText = sanitizeText(loadingText, "Loading Custom Game...");

        if (mainMenu == null) {
            mainMenu = new MainMenuConfig();
        }
        if (mainMenu.customBackgroundPath == null) {
            mainMenu.customBackgroundPath = "";
        }

        mainMenu.singleplayerButton = ensureButton(mainMenu.singleplayerButton, defaultsSingleplayer());
        mainMenu.multiplayerButton = ensureButton(mainMenu.multiplayerButton, defaultsMultiplayer());
        mainMenu.realmsButton = ensureButton(mainMenu.realmsButton, defaultsRealms());
        mainMenu.optionsButton = ensureButton(mainMenu.optionsButton, defaultsOptions());
        mainMenu.quitButton = ensureButton(mainMenu.quitButton, defaultsQuit());
        mainMenu.configButton = ensureButton(mainMenu.configButton, defaultsConfig());

        if (watermark == null) {
            watermark = new WatermarkConfig();
        }
        watermark.text = sanitizeText(watermark.text, "Custom Minecraft");
        if (watermark.position == null) {
            watermark.position = Position.TOP_LEFT;
        }
    }

    private static String sanitizeText(String value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return fallback;
        }
        if (trimmed.length() > MAX_TEXT_LENGTH) {
            return trimmed.substring(0, MAX_TEXT_LENGTH);
        }
        return trimmed;
    }

    private static ButtonConfig ensureButton(ButtonConfig button, ButtonConfig defaults) {
        if (button == null) {
            return copyButton(defaults);
        }
        if (button.width <= 0) {
            button.width = defaults.width;
        }
        if (button.height <= 0) {
            button.height = defaults.height;
        }
        if (button.label == null || button.label.trim().isEmpty()) {
            button.label = defaults.label;
        } else if (button.label.length() > MAX_TEXT_LENGTH) {
            button.label = button.label.substring(0, MAX_TEXT_LENGTH);
        }
        return button;
    }

    public void save() {
        try {
            CONFIG_FILE.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            CustomMinecraft.LOGGER.error("Failed to save config", e);
        }
    }
}
