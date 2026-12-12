package com.novautils.module.impl.render;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;

public class CoordinatesHudModule extends Module {

    private static final String[] DIRS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    public CoordinatesHudModule() {
        super("coordhud", "module.coordhud.name", "module.coordhud.desc", Category.RENDER);
    }

    /** Called from the HudRenderCallback while enabled. */
    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        BlockPos pos = client.player.getBlockPos();
        String direction = DIRS[MathHelper.floor(client.player.getYaw() / 45.0 + 0.5) & 7];

        String biomeName = "?";
        try {
            RegistryEntry<Biome> biome = client.world.getBiome(pos);
            biomeName = biome.getKey()
                    .map(k -> k.getValue().getPath())
                    .orElse("?");
        } catch (Exception ignored) {
        }

        String line1 = String.format("XYZ: %d / %d / %d", pos.getX(), pos.getY(), pos.getZ());
        String line2 = "Facing: " + direction + "   Biome: " + biomeName;

        int x = 6;
        int y = 6;
        context.fill(x - 3, y - 2, x + Math.max(
                client.textRenderer.getWidth(line1), client.textRenderer.getWidth(line2)) + 3, y + 22, 0x80101014);
        context.drawText(client.textRenderer, line1, x, y, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, line2, x, y + 11, 0xFF9AB4FF, false);
    }
}
