package kbmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class KbClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        bind("Toggle KB Displacement", GLFW.GLFW_KEY_K, "kbd");
        bind("KB direction: left", GLFW.GLFW_KEY_LEFT, "kbd left");
        bind("KB direction: right", GLFW.GLFW_KEY_RIGHT, "kbd right");
        bind("KB direction: pull", GLFW.GLFW_KEY_DOWN, "kbd pull");
        bind("KB direction: normal", GLFW.GLFW_KEY_UP, "kbd normal");
    }

    private static void bind(String name, int keyCode, String command) {
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            name, InputConstants.Type.KEYSYM, keyCode, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                if (client.player != null) client.player.connection.sendCommand(command);
            }
        });
    }
}
