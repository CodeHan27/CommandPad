package com.example.commandpad;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CommandPadClient implements ClientModInitializer {
    public static final String MOD_ID = "commandpad";
    private static KeyMapping openKey;
    private static KeyMapping cancelKey;

    @Override
    public void onInitializeClient() {
        CommandStore.load();

        KeyMapping.Category category =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        openKey = new KeyMapping("key.commandpad.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category);
        KeyMappingHelper.registerKeyMapping(openKey);

        cancelKey = new KeyMapping("key.commandpad.cancel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, category);
        KeyMappingHelper.registerKeyMapping(cancelKey);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // 依序推進所有進行中的任務
            CommandStore.tick(client);

            while (cancelKey.consumeClick()) {
                CommandStore.cancelAll();
            }

            while (openKey.consumeClick()) {
                if (client.gui.screen() == null && client.player != null) {
                    client.gui.setScreen(new RunScreen(null));
                }
            }
        });
    }
}
