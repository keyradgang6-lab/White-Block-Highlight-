package com.novautils.module.impl.misc;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Press the toggle-sneak key once to start/stop sneaking, instead of
 * having to hold Shift the whole time.
 */
public class ToggleSneakModule extends Module {

    private final KeyBinding keyBinding;
    private boolean toggledOn = false;

    public ToggleSneakModule() {
        super("togglesneak", "module.togglesneak.name", "module.togglesneak.desc", Category.MISC);

        this.keyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.novautils.togglesneak",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                "key.categories.novautils"
        ));
    }

    @Override
    protected void onDisable() {
        toggledOn = false;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) client.player.setSneaking(false);
    }

    /** Called every client tick while enabled. */
    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        while (keyBinding.wasPressed()) {
            toggledOn = !toggledOn;
        }
        client.player.setSneaking(toggledOn);
    }
}
