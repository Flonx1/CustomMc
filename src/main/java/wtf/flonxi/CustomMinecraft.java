package wtf.flonxi;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import wtf.flonxi.config.ModConfig;

public class CustomMinecraft implements ModInitializer {
    public static final String MOD_ID = "customminecraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static ModConfig CONFIG;

    @Override
    public void onInitialize() {
        CONFIG = ModConfig.load();
        LOGGER.info("CustomMinecraft initialized!");
    }
}
