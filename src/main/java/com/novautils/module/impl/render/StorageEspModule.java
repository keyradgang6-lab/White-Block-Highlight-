package com.novautils.module.impl.render;

import com.novautils.module.Category;
import com.novautils.module.Module;
import com.novautils.module.setting.IntSetting;
import com.novautils.render.EspRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.List;

/**
 * Outlines chests/furnaces/barrels/shulkers/ender chests near you, using
 * the already-loaded WorldChunk block-entity map (cheap - no per-block
 * scanning needed, unlike Ore ESP).
 */
public class StorageEspModule extends Module {

    private final IntSetting radiusChunks = new IntSetting("storageesp", "radiusChunks", "setting.radius_chunks", 4, 1, 8);

    private volatile List<BlockPos> cached = new ArrayList<>();
    private int tickCounter = 0;
    private static final int SCAN_INTERVAL_TICKS = 20;

    public StorageEspModule() {
        super("storageesp", "module.storageesp.name", "module.storageesp.desc", Category.RENDER);
        registerSetting(radiusChunks);
    }

    @Override
    protected void onDisable() {
        cached = new ArrayList<>();
    }

    /** Called every client tick while enabled. */
    public void tick() {
        tickCounter++;
        if (tickCounter % SCAN_INTERVAL_TICKS != 0) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        ChunkPos centerChunk = client.player.getChunkPos();
        int r = radiusChunks.get();
        List<BlockPos> found = new ArrayList<>();

        for (int cx = -r; cx <= r; cx++) {
            for (int cz = -r; cz <= r; cz++) {
                if (!client.world.isChunkLoaded(centerChunk.x + cx, centerChunk.z + cz)) continue;
                WorldChunk chunk = client.world.getChunk(centerChunk.x + cx, centerChunk.z + cz);
                for (var entry : chunk.getBlockEntities().entrySet()) {
                    BlockEntity be = entry.getValue();
                    if (be instanceof ChestBlockEntity || be instanceof EnderChestBlockEntity
                            || be instanceof FurnaceBlockEntity || be instanceof BarrelBlockEntity
                            || be instanceof ShulkerBoxBlockEntity) {
                        found.add(entry.getKey());
                    }
                }
            }
        }
        cached = found;
    }

    /** Called from WorldRenderEvents while enabled. */
    public void render(WorldRenderContext context) {
        for (BlockPos pos : cached) {
            Box box = new Box(pos).expand(0.03);
            EspRenderer.drawBoxOutline(context, box, 1.0f, 0.82f, 0.2f, 0.95f);
        }
    }
}
