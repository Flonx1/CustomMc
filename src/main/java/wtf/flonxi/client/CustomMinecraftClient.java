package wtf.flonxi.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import wtf.flonxi.CustomMinecraft;

public class CustomMinecraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            if (client.getWindow() != null && CustomMinecraft.CONFIG != null) {
                String title = CustomMinecraft.CONFIG.windowTitle;
                if (title != null && !title.isEmpty()) {
                    client.getWindow().setTitle(title);
                }
            }
        });
    }
}
