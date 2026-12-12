package com.novautils.module.impl.render;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.minecraft.client.MinecraftClient;

/**
 * Maxes out gamma so dark caves/areas are easy to see. Purely a client
 * render setting - identical in spirit to turning the in-game Brightness
 * slider all the way up, just automated.
 */
public class FullbrightModule extends Module {

    private double originalGamma = 1.0;
    private boolean savedOriginal = false;

    public FullbrightModule() {
        super("fullbright", "module.fullbright.name", "module.fullbright.desc", Category.RENDER);
    }

    @Override
    protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!savedOriginal) {
            originalGamma = client.options.getGamma().getValue();
            savedOriginal = true;
        }
        client.options.getGamma().setValue(1000.0);
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (savedOriginal) {
            client.options.getGamma().setValue(originalGamma);
        }
    }
}
