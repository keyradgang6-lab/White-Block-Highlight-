package com.novautils.module.impl.world;

import com.novautils.module.Category;
import com.novautils.module.Module;
import com.novautils.render.EspRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;

/**
 * Draws the vertical edges of the chunk you're currently standing in -
 * handy for base-building and farm layouts. Purely a visual aid, same
 * idea as vanilla's own F3+G debug chunk grid.
 */
public class ChunkBordersModule extends Module {

    private static final int WORLD_BOTTOM = -64;
    private static final int WORLD_TOP = 320;

    public ChunkBordersModule() {
        super("chunkborders", "module.chunkborders.name", "module.chunkborders.desc", Category.WORLD);
    }

    /** Called from WorldRenderEvents while enabled. */
    public void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        ChunkPos cp = client.player.getChunkPos();
        int minX = cp.getStartX();
        int minZ = cp.getStartZ();
        int maxX = cp.getEndX() + 1;
        int maxZ = cp.getEndZ() + 1;

        Box box = new Box(minX, WORLD_BOTTOM, minZ, maxX, WORLD_TOP, maxZ);
        EspRenderer.drawBoxOutline(context, box, 1.0f, 1.0f, 0.3f, 0.5f);
    }
}
