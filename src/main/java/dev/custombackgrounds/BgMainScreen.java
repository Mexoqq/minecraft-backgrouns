package dev.custombackgrounds;

import net.minecraft.util.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BgMainScreen extends Screen {
    private final Screen parent;
    public BgMainScreen(Screen parent) { super(Component.literal("Custom Backgrounds")); this.parent = parent; }

    @Override
    protected void init() {
        int cx = this.width / 2, y = this.height / 2 - 55;
        addRenderableWidget(Button.builder(Component.literal("Menu background  >"),
            b -> this.minecraft.setScreen(new BgModuleScreen(this, "Menu background", BgConfig.INSTANCE.menu))).bounds(cx - 120, y, 240, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Inventory background  >"),
            b -> this.minecraft.setScreen(new BgModuleScreen(this, "Inventory background", BgConfig.INSTANCE.inventory))).bounds(cx - 120, y + 26, 240, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Open my images folder"), b -> {
            try { java.nio.file.Files.createDirectories(BgConfig.DIR); Util.getPlatform().openPath(BgConfig.DIR); } catch (Exception ignored) {}
        }).bounds(cx - 120, y + 62, 240, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(cx - 120, y + 88, 240, 20).build());
    }

    @Override
    public void onClose() { BgConfig.save(); this.minecraft.setScreen(parent); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int cx = this.width / 2, y = this.height / 2 - 55;
        g.drawCenteredString(this.font, this.title, cx, y - 26, 0xFFFFFFFF);
        g.drawCenteredString(this.font, "Drop pictures (png/jpg) into the images folder, then pick them here", cx, y + 118, 0xFFA0A0A0);
    }
}
