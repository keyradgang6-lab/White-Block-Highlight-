package com.novautils.module.impl.player;

import com.novautils.module.Category;
import com.novautils.module.Module;
import com.novautils.module.setting.IntSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class HealthAlertModule extends Module {

    private final IntSetting threshold = new IntSetting("healthalert", "threshold", "setting.threshold", 6, 1, 19);

    public HealthAlertModule() {
        super("healthalert", "module.healthalert.name", "module.healthalert.desc", Category.PLAYER);
        registerSetting(threshold);
    }

    /** Called from the HudRenderCallback while enabled. */
    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (client.player.getHealth() > threshold.get()) return;

        float pulse = (float) (0.4 + 0.4 * Math.abs(Math.sin(System.currentTimeMillis() / 220.0)));
        int alpha = (int) (pulse * 170) << 24;

        int w = client.getWindow().getScaledWidth();
        int h = client.getWindow().getScaledHeight();
        context.fill(0, 0, w, 4, alpha | 0xFF4D4D);
    }
}
