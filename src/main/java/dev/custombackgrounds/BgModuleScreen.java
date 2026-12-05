package dev.custombackgrounds;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.IntConsumer;

/** Settings for one module (menu or inventory): on/off, picture, darkness, and a solid colour fallback. */
public class BgModuleScreen extends Screen {
    private final Screen parent; private final String name; private final BgConfig.Module m;
    private List<String> options;
    private Button imageButton, enableButton;

    public BgModuleScreen(Screen parent, String name, BgConfig.Module m) {
        super(Component.literal(name)); this.parent = parent; this.name = name; this.m = m;
    }

    private static class PctSlider extends AbstractSliderButton {
        private final String label; private final IntConsumer setter;
        PctSlider(int x, int y, int w, int h, String label, int current, IntConsumer setter) {
            super(x, y, w, h, Component.empty(), current / 100.0); this.label = label; this.setter = setter; updateMessage();
        }
        @Override protected void updateMessage() { setMessage(Component.literal(label + ": " + Math.round(this.value * 100) + "%")); }
        @Override protected void applyValue() { setter.accept((int) Math.round(this.value * 100)); }
    }

    private int index() { int i = options.indexOf(m.image); return i < 0 ? 0 : i; }
    private void step(int d) {
        options = ImageCache.options();
        int i = (index() + d + options.size()) % options.size();
        m.image = options.get(i);
        refresh();
    }
    private void refresh() {
        imageButton.setMessage(Component.literal(ImageCache.label(m.image)));
        enableButton.setMessage(Component.literal("Enabled: " + (m.enabled ? "ON" : "OFF")));
    }

    @Override
    protected void init() {
        options = ImageCache.options();
        int cx = this.width / 2, w = 300, y = Math.max(8, this.height / 2 - 105);
        enableButton = addRenderableWidget(Button.builder(Component.literal(""), b -> { m.enabled = !m.enabled; refresh(); })
            .bounds(cx - w / 2, y, w, 20).build());
        y += 26;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> step(-1)).bounds(cx - w / 2, y, 24, 20).build());
        imageButton = addRenderableWidget(Button.builder(Component.literal(""), b -> step(1)).bounds(cx - w / 2 + 26, y, w - 52, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> step(1)).bounds(cx + w / 2 - 24, y, 24, 20).build());
        y += 26;
        addRenderableWidget(new PctSlider(cx - w / 2, y, w, 20, "Darkness over image", m.dim, v -> m.dim = v));
        y += 26;
        addRenderableWidget(new PctSlider(cx - w / 2, y, w, 20, "Colour opacity (no image)", m.colorOpacity, v -> m.colorOpacity = v));
        y += 26;
        EditBox hex = new EditBox(this.font, cx - w / 2 + 100, y, 100, 20, Component.literal("Colour"));
        hex.setMaxLength(7); hex.setValue(m.color); hex.setResponder(v -> m.color = v);
        addRenderableWidget(hex);
        y += 26;
        addRenderableWidget(Button.builder(Component.literal("Reload images"), b -> { ImageCache.forget(); options = ImageCache.options(); refresh(); })
            .bounds(cx - w / 2, y, w / 2 - 3, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(cx + 3, y, w / 2 - 3, 20).build());
        refresh();
    }

    @Override
    public void onClose() { BgConfig.save(); this.minecraft.setScreen(parent); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int cx = this.width / 2, w = 300, y0 = Math.max(8, this.height / 2 - 105);
        g.drawString(this.font, "Colour (hex):", cx - w / 2, y0 + 26 * 4 + 6, 0xFFE0E0E0);
        // small preview on the right
        int pw = 128, ph = 72, px = cx + w / 2 + 10, py = y0;
        if (px + pw <= this.width) {
            ImageCache.Loaded img = ImageCache.get(m.image);
            if (img != null) BackgroundRenderer.cover(g, img, px, py, pw, ph);
            else g.fill(px, py, px + pw, py + ph, (Math.round(255f * m.colorOpacity / 100f) << 24) | BackgroundRenderer.rgb(m.color));
            if (m.dim > 0) g.fill(px, py, px + pw, py + ph, Math.round(255f * m.dim / 100f) << 24);
            g.drawString(this.font, "Preview", px, py + ph + 4, 0xFFA0A0A0);
        }
    }
}
