package com.novautils.module.impl.movement;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;

/**
 * Keeps you sprinting automatically whenever you're moving forward, have
 * enough hunger to sprint, and aren't sneaking - purely a convenience so
 * you don't have to hold the sprint key. Identical in effect to a player
 * who just holds Ctrl/double-taps W the whole time.
 */
public class AutoSprintModule extends Module {

    public AutoSprintModule() {
        super("autosprint", "module.autosprint.name", "module.autosprint.desc", Category.MOVEMENT);
    }

    /** Called every client tick from ClientEvents while the module is enabled. */
    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        GameOptions options = client.options;
        boolean movingForward = options.forwardKey.isPressed();
        boolean sneaking = client.player.isSneaking();
        boolean hungry = client.player.getHungerManager().getFoodLevel() <= 6 && !client.player.getAbilities().creativeMode;

        if (movingForward && !sneaking && !hungry && !client.player.isSprinting()) {
            client.player.setSprinting(true);
        }
    }
}
