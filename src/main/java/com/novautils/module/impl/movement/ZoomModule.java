package com.novautils.module.impl.movement;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

/**
 * Hold the zoom key to temporarily narrow the FOV (classic "spyglass"
 * style zoom, like OptiFine/Spyglass mods). See GameRendererMixin for the
 * actual FOV override.
 */
public class ZoomModule extends Module {

    private final KeyBinding keyBinding;

    public ZoomModule() {
        super("zoom", "module.zoom.name", "module.zoom.desc", Category.MOVEMENT);

        this.keyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.novautils.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "key.categories.novautils"
        ));
    }

    public boolean isZooming() {
        return isEnabled() && keyBinding.isPressed();
    }
}
