package dev.custombackgrounds;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class CustomBackgroundsClient implements ClientModInitializer {
    private static boolean open = false;

    @Override
    public void onInitializeClient() {
        BgConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (open) { open = false; mc.setScreen(new BgMainScreen(null)); }
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("backgrounds").executes(c -> { open = true; return 1; })));
    }
}
