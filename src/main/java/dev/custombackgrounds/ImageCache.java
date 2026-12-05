package dev.custombackgrounds;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

/** Loads preset / user images and registers them as GPU textures (cached). */
public final class ImageCache {
    public record Loaded(Identifier id, int w, int h) {}

    public static final String[] PRESETS = {
        "cherry_snow", "snowy_rails", "spruce_snow", "kelp_underwater", "lamp_post", "lantern_forest", "moon_night", "purple_void", "cherry_dark", "sunset_peaks"
    };
    private static final Map<String, Loaded> CACHE = new HashMap<>();
    private static final Set<String> FAILED = new HashSet<>();

    /** all choosable keys: none, presets, then files in config/custombackgrounds */
    public static List<String> options() {
        List<String> out = new ArrayList<>();
        out.add("none");
        for (String p : PRESETS) out.add("preset:" + p);
        try (Stream<Path> s = Files.list(BgConfig.DIR)) {
            s.filter(Files::isRegularFile).map(p -> p.getFileName().toString()).sorted()
             .filter(n -> { String l = n.toLowerCase(Locale.ROOT); return l.endsWith(".png") || l.endsWith(".jpg") || l.endsWith(".jpeg") || l.endsWith(".bmp") || l.endsWith(".gif"); })
             .forEach(n -> out.add("file:" + n));
        } catch (Exception ignored) {}
        return out;
    }

    public static String label(String key) {
        if (key == null || key.equals("none")) return "None (solid colour)";
        if (key.startsWith("preset:")) return "Preset: " + key.substring(7).replace('_', ' ');
        if (key.startsWith("file:")) return "File: " + key.substring(5);
        return key;
    }

    public static void forget() { CACHE.clear(); FAILED.clear(); }

    public static Loaded get(String key) {
        if (key == null || key.equals("none") || FAILED.contains(key)) return null;
        Loaded l = CACHE.get(key);
        if (l != null) return l;
        try {
            BufferedImage img = read(key);
            if (img == null) { FAILED.add(key); return null; }
            img = limit(img, 1920);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(img, "png", bos);
            NativeImage ni = NativeImage.read(new ByteArrayInputStream(bos.toByteArray()));
            Identifier id = Identifier.fromNamespaceAndPath("custombackgrounds", "bg/" + Integer.toHexString(key.hashCode()) + "_" + System.nanoTime());
            DynamicTexture tex = new DynamicTexture(() -> "custombackgrounds " + key, ni);
            Minecraft.getInstance().getTextureManager().register(id, tex);
            l = new Loaded(id, img.getWidth(), img.getHeight());
            CACHE.put(key, l);
            return l;
        } catch (Throwable t) {
            t.printStackTrace();
            FAILED.add(key);
            return null;
        }
    }

    private static BufferedImage read(String key) throws Exception {
        if (key.startsWith("preset:")) {
            try (InputStream in = ImageCache.class.getResourceAsStream("/assets/custombackgrounds/presets/" + key.substring(7) + ".jpg")) {
                return in == null ? null : ImageIO.read(in);
            }
        }
        if (key.startsWith("file:")) {
            Path p = BgConfig.DIR.resolve(key.substring(5)).normalize();
            if (!p.startsWith(BgConfig.DIR) || !Files.isRegularFile(p)) return null;
            return ImageIO.read(p.toFile());
        }
        return null;
    }

    private static BufferedImage limit(BufferedImage src, int maxW) {
        BufferedImage rgb = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g0 = rgb.createGraphics(); g0.drawImage(src, 0, 0, null); g0.dispose();
        if (rgb.getWidth() <= maxW) return rgb;
        int h = Math.max(1, rgb.getHeight() * maxW / rgb.getWidth());
        BufferedImage out = new BufferedImage(maxW, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(rgb, 0, 0, maxW, h, null); g.dispose();
        return out;
    }
}
