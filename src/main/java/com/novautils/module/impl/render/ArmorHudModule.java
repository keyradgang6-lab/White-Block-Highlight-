package com.novautils.module.impl.render;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class ArmorHudModule extends Module {

    public ArmorHudModule() {
        super("armorhud", "module.armorhud.name", "module.armorhud.desc", Category.RENDER);
    }

    /** Called from the HudRenderCallback while enabled. */
    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        int screenHeight = client.getWindow().getScaledHeight();
        int y = screenHeight - 70;

        for (ItemStack stack : client.player.getArmorItems()) {
            if (stack.isEmpty()) continue;
            int max = stack.getMaxDamage();
            int cur = max - stack.getDamage();
            String name = stack.getName().getString();
            String text = name + ": " + cur + "/" + max;
            int color = cur < max * 0.2 ? 0xFFFF5555 : 0xFFDDDDDD;
            context.drawText(client.textRenderer, text, 6, y, color, false);
            y += 10;
        }
    }
}
