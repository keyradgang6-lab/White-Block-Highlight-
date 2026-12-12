package com.novautils.module.impl.render;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class FpsDisplayModule extends Module {

    public FpsDisplayModule() {
        super("fps", "module.fps.name", "module.fps.desc", Category.RENDER);
    }

    /** Called from the HudRenderCallback while enabled. */
    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        String text = client.getCurrentFps() + " FPS";

        int screenWidth = client.getWindow().getScaledWidth();
        int width = client.textRenderer.getWidth(text);
        int x = screenWidth - width - 8;
        int y = 6;

        context.fill(x - 4, y - 2, x + width + 4, y + 11, 0x80101014);
        context.drawText(client.textRenderer, text, x, y, 0xFF6CFF9A, false);
    }
}
