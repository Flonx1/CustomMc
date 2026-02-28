package wtf.flonxi.util;

import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.util.concurrent.CompletableFuture;

public class FileChooserHelper {
    public static CompletableFuture<String> openFileChooser() {
        CompletableFuture<String> future = new CompletableFuture<>();

        Thread thread = new Thread(() -> {
            try {
                String result = TinyFileDialogs.tinyfd_openFileDialog(
                        "Select Background Image",
                        "",
                        null,
                        null,
                        false
                );
                future.complete(result);
            } catch (Exception e) {
                future.complete(null);
            }
        }, "FileChooser-Thread");

        thread.setDaemon(true);
        thread.start();

        return future;
    }
}