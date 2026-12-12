package com.novautils.module.impl.player;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;

public class AutoRespawnModule extends Module {

    private boolean requested = false;

    public AutoRespawnModule() {
        super("autorespawn", "module.autorespawn.name", "module.autorespawn.desc", Category.PLAYER);
    }

    /** Called every client tick while enabled. */
    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen instanceof DeathScreen) {
            if (!requested && client.player != null) {
                client.player.requestRespawn();
                requested = true;
            }
        } else {
            requested = false;
        }
    }
}
