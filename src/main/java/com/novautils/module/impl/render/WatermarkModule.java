package com.novautils.module.impl.render;

import com.novautils.NovaUtilsClient;
import com.novautils.module.Category;
import com.novautils.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class WatermarkModule extends Module {

    public WatermarkModule() {
        super("watermark", "module.watermark.name", "module.watermark.desc", Category.RENDER);
    }

    /** Called from the HudRenderCallback while enabled. */
    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        String text = NovaUtilsClient.MOD_NAME + " v1.0.0";
        context.drawText(client.textRenderer, text, 6, client.getWindow().getScaledHeight() - 16,
                0x90FFFFFF, true);
    }
}
