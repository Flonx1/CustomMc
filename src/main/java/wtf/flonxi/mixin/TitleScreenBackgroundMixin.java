package wtf.flonxi.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wtf.flonxi.CustomMinecraft;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import javax.imageio.ImageReader;
import javax.imageio.ImageIO;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

@Mixin(TitleScreen.class)
public class TitleScreenBackgroundMixin {
    @Unique
    private static final int DEFAULT_GIF_FRAME_DELAY_MS = 100;
    @Unique
    private static final int GIF_DISPOSAL_NONE = 0;
    @Unique
    private static final int GIF_DISPOSAL_BACKGROUND = 1;
    @Unique
    private static final int GIF_DISPOSAL_PREVIOUS = 2;

    @Unique
    private static ResourceLocation customMinecraft$bgTexture = null;

    @Unique
    private static String customMinecraft$loadedPath = null;

    @Unique
    private static NativeImage[] customMinecraft$frames = new NativeImage[0];

    @Unique
    private static int[] customMinecraft$frameDelaysMs = new int[0];

    @Unique
    private static int customMinecraft$currentFrame = 0;

    @Unique
    private static long customMinecraft$nextFrameAtMs = 0L;

    @Unique
    private static boolean customMinecraft$animatedGif = false;

    @Inject(method = "renderPanorama", at = @At("HEAD"), cancellable = true)
    private void customMinecraft$replacePanorama(GuiGraphics graphics, float delta, CallbackInfo ci) {
        try {
            if (CustomMinecraft.CONFIG == null) {
                return;
            }

            if (!CustomMinecraft.CONFIG.mainMenu.useCustomBackground) {
                customMinecraft$clearBackgroundState(true);
                return;
            }

            String path = CustomMinecraft.CONFIG.mainMenu.customBackgroundPath;
            path = path == null ? "" : path.trim();
            path = customMinecraft$normalizeBackgroundPath(path);

            if (path.isEmpty()) {
                customMinecraft$clearBackgroundState(true);
                return;
            }

            if (!customMinecraft$isAllowedBackgroundImage(path)) {
                if (!path.equals(customMinecraft$loadedPath)) {
                    CustomMinecraft.LOGGER.warn("Unsupported custom background extension: {}", path);
                }
                customMinecraft$clearBackgroundState(false);
                customMinecraft$loadedPath = path;
                return;
            }

            if (!path.equals(customMinecraft$loadedPath)) {
                customMinecraft$loadBackgroundForPath(path);
            }

            if (customMinecraft$animatedGif && customMinecraft$frames.length > 1) {
                customMinecraft$updateGifFrame();
            }

            if (customMinecraft$bgTexture != null) {
                ci.cancel();

                int w = Minecraft.getInstance().getWindow().getGuiScaledWidth();
                int h = Minecraft.getInstance().getWindow().getGuiScaledHeight();

                graphics.blit(customMinecraft$bgTexture, 0, 0, 0, 0, w, h, w, h);
            }

        } catch (Exception e) {
            CustomMinecraft.LOGGER.error("Failed to render custom title background", e);
        }
    }

    @Unique
    private static void customMinecraft$loadBackgroundForPath(String path) {
        customMinecraft$clearBackgroundState(false);
        customMinecraft$loadedPath = path;

        Path filePath = Paths.get(path);
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            return;
        }

        File file = filePath.toFile();
        String lowerPath = path.toLowerCase(Locale.ROOT);

        if (lowerPath.endsWith(".gif")) {
            if (!customMinecraft$loadGifFrames(file)) {
                CustomMinecraft.LOGGER.warn("Could not load animated GIF from path: {}", path);
                return;
            }
            customMinecraft$animatedGif = customMinecraft$frames.length > 1;
        } else {
            NativeImage img = customMinecraft$loadImage(file);
            if (img == null) {
                CustomMinecraft.LOGGER.warn("Could not load custom background image from path: {}", path);
                return;
            }
            customMinecraft$frames = new NativeImage[]{img};
            customMinecraft$frameDelaysMs = new int[]{DEFAULT_GIF_FRAME_DELAY_MS};
            customMinecraft$animatedGif = false;
        }

        customMinecraft$currentFrame = 0;
        customMinecraft$nextFrameAtMs = System.currentTimeMillis() + customMinecraft$frameDelaysMs[0];
        customMinecraft$uploadFrame(customMinecraft$currentFrame);
    }

    @Unique
    private static void customMinecraft$updateGifFrame() {
        long now = System.currentTimeMillis();
        if (now < customMinecraft$nextFrameAtMs || customMinecraft$frames.length <= 1) {
            return;
        }

        customMinecraft$currentFrame = (customMinecraft$currentFrame + 1) % customMinecraft$frames.length;
        customMinecraft$uploadFrame(customMinecraft$currentFrame);
        customMinecraft$nextFrameAtMs = now + customMinecraft$frameDelaysMs[customMinecraft$currentFrame];
    }

    @Unique
    private static void customMinecraft$uploadFrame(int frameIndex) {
        if (frameIndex < 0 || frameIndex >= customMinecraft$frames.length) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }

        if (customMinecraft$bgTexture != null) {
            minecraft.getTextureManager().release(customMinecraft$bgTexture);
            customMinecraft$bgTexture = null;
        }

        NativeImage source = customMinecraft$frames[frameIndex];
        NativeImage copy = customMinecraft$copyNativeImage(source);
        if (copy == null) {
            return;
        }

        DynamicTexture texture = new DynamicTexture(copy);
        customMinecraft$bgTexture = minecraft.getTextureManager().register("custombg" + System.currentTimeMillis(), texture);
    }

    @Unique
    private static void customMinecraft$clearBackgroundState(boolean resetLoadedPath) {
        Minecraft minecraft = Minecraft.getInstance();
        if (customMinecraft$bgTexture != null && minecraft != null) {
            minecraft.getTextureManager().release(customMinecraft$bgTexture);
        }
        customMinecraft$bgTexture = null;

        for (NativeImage frame : customMinecraft$frames) {
            if (frame != null) {
                frame.close();
            }
        }

        customMinecraft$frames = new NativeImage[0];
        customMinecraft$frameDelaysMs = new int[0];
        customMinecraft$currentFrame = 0;
        customMinecraft$nextFrameAtMs = 0L;
        customMinecraft$animatedGif = false;

        if (resetLoadedPath) {
            customMinecraft$loadedPath = null;
        }
    }

    @Unique
    private static boolean customMinecraft$loadGifFrames(File file) {
        List<NativeImage> frameList = new ArrayList<>();
        List<Integer> delayList = new ArrayList<>();

        try (ImageInputStream stream = ImageIO.createImageInputStream(file)) {
            if (stream == null) {
                return false;
            }

            Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("gif");
            if (!readers.hasNext()) {
                return false;
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(stream, false, false);
                int frameCount = reader.getNumImages(true);
                if (frameCount <= 0) {
                    return false;
                }

                int canvasWidth = reader.getWidth(0);
                int canvasHeight = reader.getHeight(0);

                BufferedImage canvas = new BufferedImage(canvasWidth, canvasHeight, BufferedImage.TYPE_INT_ARGB);
                int[] previousFrameData = null;
                BufferedImage previousRestoreCanvas = null;

                for (int i = 0; i < frameCount; i++) {
                    if (previousFrameData != null) {
                        customMinecraft$applyDisposal(canvas, previousFrameData, previousRestoreCanvas);
                    }

                    BufferedImage restoreSnapshot = customMinecraft$copyBufferedImage(canvas);
                    BufferedImage buffered = reader.read(i);
                    int[] frameData = customMinecraft$readGifFrameData(
                            reader.getImageMetadata(i),
                            buffered.getWidth(),
                            buffered.getHeight()
                    );

                    Graphics2D drawCanvas = canvas.createGraphics();
                    try {
                        drawCanvas.setComposite(AlphaComposite.SrcOver);
                        drawCanvas.drawImage(buffered, frameData[0], frameData[1], null);
                    } finally {
                        drawCanvas.dispose();
                    }

                    NativeImage frame = customMinecraft$fromBufferedImage(canvas);
                    if (frame == null) {
                        continue;
                    }

                    frameList.add(frame);
                    delayList.add(frameData[4]);

                    previousFrameData = frameData;
                    previousRestoreCanvas = restoreSnapshot;
                }
            } finally {
                reader.dispose();
            }
        } catch (Exception e) {
            CustomMinecraft.LOGGER.error("Failed to decode GIF file {}", file.getAbsolutePath(), e);
            return false;
        }

        if (frameList.isEmpty()) {
            return false;
        }

        customMinecraft$frames = frameList.toArray(new NativeImage[0]);
        customMinecraft$frameDelaysMs = new int[delayList.size()];
        for (int i = 0; i < delayList.size(); i++) {
            customMinecraft$frameDelaysMs[i] = delayList.get(i);
        }

        return true;
    }

    @Unique
    private static void customMinecraft$applyDisposal(BufferedImage canvas, int[] frameData, BufferedImage restoreCanvas) {
        if (frameData[5] == GIF_DISPOSAL_BACKGROUND) {
            Graphics2D graphics = canvas.createGraphics();
            try {
                graphics.setComposite(AlphaComposite.Clear);
                graphics.fillRect(frameData[0], frameData[1], frameData[2], frameData[3]);
            } finally {
                graphics.dispose();
            }
        } else if (frameData[5] == GIF_DISPOSAL_PREVIOUS && restoreCanvas != null) {
            Graphics2D graphics = canvas.createGraphics();
            try {
                graphics.setComposite(AlphaComposite.Src);
                graphics.drawImage(restoreCanvas, 0, 0, null);
            } finally {
                graphics.dispose();
            }
        }
    }

    @Unique
    private static NativeImage customMinecraft$loadImage(File file) {
        try {
            BufferedImage buffered = ImageIO.read(file);
            return customMinecraft$fromBufferedImage(buffered);
        } catch (Exception e) {
            CustomMinecraft.LOGGER.error("Failed to read image file {}", file.getAbsolutePath(), e);
            return null;
        }
    }

    @Unique
    private static NativeImage customMinecraft$fromBufferedImage(BufferedImage buffered) {
        if (buffered == null) {
            return null;
        }

        int width = buffered.getWidth();
        int height = buffered.getHeight();

        NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, width, height, false);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = buffered.getRGB(x, y);

                int a = (argb >> 24) & 0xFF;
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;

                if (a == 0) {
                    a = 255;
                }

                int abgr = (a << 24) | (b << 16) | (g << 8) | r;

                nativeImage.setPixelRGBA(x, y, abgr);
            }
        }

        return nativeImage;
    }

    @Unique
    private static NativeImage customMinecraft$copyNativeImage(NativeImage source) {
        if (source == null) {
            return null;
        }

        int width = source.getWidth();
        int height = source.getHeight();
        NativeImage copy = new NativeImage(NativeImage.Format.RGBA, width, height, false);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                copy.setPixelRGBA(x, y, source.getPixelRGBA(x, y));
            }
        }

        return copy;
    }

    @Unique
    private static BufferedImage customMinecraft$copyBufferedImage(BufferedImage source) {
        BufferedImage copy = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = copy.createGraphics();
        try {
            graphics.setComposite(AlphaComposite.Src);
            graphics.drawImage(source, 0, 0, null);
        } finally {
            graphics.dispose();
        }
        return copy;
    }

    @Unique
    private static int[] customMinecraft$readGifFrameData(IIOMetadata metadata, int fallbackWidth, int fallbackHeight) {
        int left = 0;
        int top = 0;
        int width = fallbackWidth;
        int height = fallbackHeight;
        int delayMs = DEFAULT_GIF_FRAME_DELAY_MS;
        int disposal = GIF_DISPOSAL_NONE;

        try {
            if (metadata == null) {
                return new int[]{left, top, width, height, delayMs, disposal};
            }

            String format = metadata.getNativeMetadataFormatName();
            if (format == null) {
                return new int[]{left, top, width, height, delayMs, disposal};
            }

            Node root = metadata.getAsTree(format);
            Node gce = customMinecraft$findMetadataNode(root, "GraphicControlExtension");
            if (gce != null) {
                NamedNodeMap attributes = gce.getAttributes();
                if (attributes != null) {
                    Node delayTime = attributes.getNamedItem("delayTime");
                    if (delayTime != null) {
                        int centiseconds = Integer.parseInt(delayTime.getNodeValue());
                        int ms = centiseconds * 10;
                        delayMs = Math.max(20, ms);
                    }

                    Node disposalMethod = attributes.getNamedItem("disposalMethod");
                    if (disposalMethod != null) {
                        String value = disposalMethod.getNodeValue();
                        if ("restoreToBackgroundColor".equals(value)) {
                            disposal = GIF_DISPOSAL_BACKGROUND;
                        } else if ("restoreToPrevious".equals(value)) {
                            disposal = GIF_DISPOSAL_PREVIOUS;
                        }
                    }
                }
            }

            Node descriptor = customMinecraft$findMetadataNode(root, "ImageDescriptor");
            if (descriptor != null) {
                NamedNodeMap attributes = descriptor.getAttributes();
                if (attributes != null) {
                    left = customMinecraft$readIntAttribute(attributes, "imageLeftPosition", left);
                    top = customMinecraft$readIntAttribute(attributes, "imageTopPosition", top);
                    width = customMinecraft$readIntAttribute(attributes, "imageWidth", width);
                    height = customMinecraft$readIntAttribute(attributes, "imageHeight", height);
                }
            }
        } catch (Exception ignored) {
            return new int[]{0, 0, fallbackWidth, fallbackHeight, DEFAULT_GIF_FRAME_DELAY_MS, GIF_DISPOSAL_NONE};
        }

        if (width <= 0) {
            width = fallbackWidth;
        }
        if (height <= 0) {
            height = fallbackHeight;
        }

        return new int[]{left, top, width, height, delayMs, disposal};
    }

    @Unique
    private static int customMinecraft$readIntAttribute(NamedNodeMap attributes, String name, int fallback) {
        Node attr = attributes.getNamedItem(name);
        if (attr == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(attr.getNodeValue());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    @Unique
    private static Node customMinecraft$findMetadataNode(Node node, String nodeName) {
        if (node == null) {
            return null;
        }
        if (nodeName.equals(node.getNodeName())) {
            return node;
        }

        Node child = node.getFirstChild();
        while (child != null) {
            Node found = customMinecraft$findMetadataNode(child, nodeName);
            if (found != null) {
                return found;
            }
            child = child.getNextSibling();
        }

        return null;
    }

    @Unique
    private static boolean customMinecraft$isAllowedBackgroundImage(String path) {
        String normalized = path.toLowerCase(Locale.ROOT);
        return normalized.endsWith(".png")
                || normalized.endsWith(".jpg")
                || normalized.endsWith(".jpeg")
                || normalized.endsWith(".gif");
    }

    @Unique
    private static String customMinecraft$normalizeBackgroundPath(String path) {
        if (path == null) {
            return "";
        }

        String trimmed = customMinecraft$stripWrappingQuotes(path.trim());
        if (trimmed.isEmpty() || customMinecraft$isAllowedBackgroundImage(trimmed)) {
            return trimmed;
        }

        Path basePath = Paths.get(trimmed);
        String fileName = basePath.getFileName() == null ? "" : basePath.getFileName().toString();
        if (fileName.contains(".")) {
            return trimmed;
        }

        String[] suffixes = {".png", ".jpg", ".jpeg", ".gif"};
        for (String suffix : suffixes) {
            Path candidate = Paths.get(trimmed + suffix);
            if (Files.exists(candidate) && Files.isRegularFile(candidate)) {
                return candidate.toString();
            }
        }

        Path parent = basePath.getParent();
        if (parent != null && Files.isDirectory(parent)) {
            String lowerPrefix = fileName.toLowerCase(Locale.ROOT);
            List<Path> prefixMatches = new ArrayList<>();
            try (var stream = Files.list(parent)) {
                stream.forEach(candidate -> {
                    String candidateName = candidate.getFileName() == null ? "" : candidate.getFileName().toString();
                    String lowerName = candidateName.toLowerCase(Locale.ROOT);
                    if (Files.isRegularFile(candidate)
                            && lowerName.startsWith(lowerPrefix)
                            && (lowerName.endsWith(".png") || lowerName.endsWith(".jpg")
                            || lowerName.endsWith(".jpeg") || lowerName.endsWith(".gif"))) {
                        prefixMatches.add(candidate);
                    }
                });
            } catch (Exception ignored) {
            }

            if (!prefixMatches.isEmpty()) {
                prefixMatches.sort(Comparator.comparingInt(p -> p.getFileName().toString().length()));
                return prefixMatches.get(0).toString();
            }
        }

        return trimmed;
    }

    @Unique
    private static String customMinecraft$stripWrappingQuotes(String value) {
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1).trim();
        }
        return value;
    }
}
