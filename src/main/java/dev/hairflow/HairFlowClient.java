package dev.hairflow;

import com.mojang.blaze3d.platform.InputConstants;
import dev.hairflow.ui.HairEditorScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class HairFlowClient implements ClientModInitializer {
    public static final String ID = "hairflow";
    private static KeyMapping openEditor;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        openEditor = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("hairflow.key.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openEditor.consumeClick()) {
                if (client.player != null && client.screen == null) {
                    client.setScreen(new HairEditorScreen());
                }
            }
        });
    }
}
