package com.novautils.keybind;

import com.novautils.ai.AiScreen;
import com.novautils.gui.ClickGuiScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Owns the two fixed, always-available keys that open NovaUtils's two
 * screens. Both are registered as real (rebindable in Controls -> Key
 * Binds -> NovaUtils) KeyBindings rather than raw GLFW polling, so they
 * play nicely with anything else that also wants Right Shift/Minus.
 */
public final class KeybindHandler {

    private static KeyBinding openClickGui;
    private static KeyBinding openAiScreen;

    private KeybindHandler() {}

    public static void register() {
        openClickGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.novautils.open_clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.categories.novautils"
        ));

        openAiScreen = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.novautils.open_ai",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_MINUS,
                "key.categories.novautils"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(KeybindHandler::tick);
    }

    private static void tick(MinecraftClient client) {
        while (openClickGui.wasPressed()) {
            toggleScreen(client, ClickGuiScreen.class, ClickGuiScreen::new);
        }
        while (openAiScreen.wasPressed()) {
            toggleScreen(client, AiScreen.class, AiScreen::new);
        }
    }

    private static <T extends net.minecraft.client.gui.screen.Screen> void toggleScreen(
            MinecraftClient client, Class<T> screenClass, java.util.function.Supplier<T> factory) {
        if (screenClass.isInstance(client.currentScreen)) {
            client.setScreen(null);
        } else if (client.currentScreen == null) {
            client.setScreen(factory.get());
        }
    }
}
