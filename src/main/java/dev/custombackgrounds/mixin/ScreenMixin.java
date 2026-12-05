package dev.custombackgrounds.mixin;

import dev.custombackgrounds.BackgroundRenderer;
import dev.custombackgrounds.BgConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Screen.renderBackground draws the panorama (no world) or the dark gradient (in a world).
 * We replace it with our image: menus when there is no world, inventories/chests when in a world.
 * require = 0: if a game update moves this, the mod just does nothing instead of crashing.
 */
@Mixin(Screen.class)
public class ScreenMixin {
    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void custombackgrounds$bg(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        Minecraft mc = Minecraft.getInstance();
        BgConfig cfg = BgConfig.INSTANCE;
        if (mc.level == null) {
            if (cfg.menu.enabled && BackgroundRenderer.draw(g, cfg.menu, self.width, self.height)) ci.cancel();
        } else if (self instanceof AbstractContainerScreen<?> && cfg.inventory.enabled) {
            if (BackgroundRenderer.draw(g, cfg.inventory, self.width, self.height)) ci.cancel();
        }
    }
}
