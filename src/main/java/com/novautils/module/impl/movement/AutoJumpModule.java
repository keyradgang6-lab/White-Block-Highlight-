package com.novautils.module.impl.movement;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.minecraft.client.MinecraftClient;

/**
 * Simple heuristic auto-jump: if you're walking forward into something you
 * are horizontally colliding with while on the ground, hop automatically.
 * This is a convenience approximation, not a byte-perfect reimplementation
 * of vanilla's own "Auto-Jump" video setting.
 */
public class AutoJumpModule extends Module {

    public AutoJumpModule() {
        super("autojump", "module.autojump.name", "module.autojump.desc", Category.MOVEMENT);
    }

    /** Called every client tick from ClientEvents while the module is enabled. */
    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        boolean movingForward = client.options.forwardKey.isPressed();
        if (movingForward
                && client.player.horizontalCollision
                && client.player.isOnGround()
                && !client.player.isSneaking()) {
            client.player.jump();
        }
    }
}
