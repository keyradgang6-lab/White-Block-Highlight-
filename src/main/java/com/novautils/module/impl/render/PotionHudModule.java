package com.novautils.module.impl.render;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;

public class PotionHudModule extends Module {

    public PotionHudModule() {
        super("potionhud", "module.potionhud.name", "module.potionhud.desc", Category.RENDER);
    }

    /** Called from the HudRenderCallback while enabled. */
    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        int screenWidth = client.getWindow().getScaledWidth();
        int y = 32;

        for (StatusEffectInstance effect : client.player.getStatusEffects()) {
            String name = effect.getEffectType().value().getName().getString();
            int seconds = effect.getDuration() / 20;
            String text = name + " " + (effect.getAmplifier() + 1) + " (" + seconds + "s)";
            int width = client.textRenderer.getWidth(text);
            context.drawText(client.textRenderer, text, screenWidth - width - 6, y, 0xFFBFD7FF, false);
            y += 10;
        }
    }
}
