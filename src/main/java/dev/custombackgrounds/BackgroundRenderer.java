package dev.custombackgrounds;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;

public final class BackgroundRenderer {
    /** Draws the image "cover"-fitted (centre-cropped) into the rectangle. */
    public static void cover(GuiGraphics g, ImageCache.Loaded img, int x, int y, int w, int h) {
        float scale = Math.max((float) w / img.w(), (float) h / img.h());
        int rw = Math.min(img.w(), Math.round(w / scale)), rh = Math.min(img.h(), Math.round(h / scale));
        int u = (img.w() - rw) / 2, v = (img.h() - rh) / 2;
        g.blit(RenderPipelines.GUI_TEXTURED, img.id(), x, y, (float) u, (float) v, w, h, rw, rh, img.w(), img.h());
    }

    public static int rgb(String hex) {
        try { return Integer.parseInt(hex.replace("#", "").trim(), 16) & 0xFFFFFF; } catch (Exception e) { return 0; }
    }

    /** Full-screen background for a module. Returns false if nothing could be drawn (so vanilla can take over). */
    public static boolean draw(GuiGraphics g, BgConfig.Module m, int sw, int sh) {
        ImageCache.Loaded img = ImageCache.get(m.image);
        if (img != null) {
            cover(g, img, 0, 0, sw, sh);
        } else if ("none".equals(m.image) || m.image == null) {
            int a = Math.round(255f * m.colorOpacity / 100f);
            g.fill(0, 0, sw, sh, (a << 24) | rgb(m.color));
        } else {
            return false;
        }
        if (m.dim > 0) g.fill(0, 0, sw, sh, Math.round(255f * m.dim / 100f) << 24);
        return true;
    }
}
