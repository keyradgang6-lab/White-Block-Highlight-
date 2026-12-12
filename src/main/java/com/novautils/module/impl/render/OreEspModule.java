package com.novautils.module.impl.render;

import com.novautils.lang.I18n;
import com.novautils.module.Category;
import com.novautils.module.Module;
import com.novautils.module.setting.IntSetting;
import com.novautils.module.setting.StringSetting;
import com.novautils.render.EspRenderer;
import com.novautils.render.NotificationManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Outlines valuable ores (configurable) within a bounded radius of the
 * player, in bright red boxes.
 * <p>
 * IMPORTANT / HONEST SCOPE NOTE: this only ever looks at blocks your own
 * client has already had sent to it and rendered as part of normal chunk
 * loading - exactly the same information vanilla uses to draw the blocks
 * on your screen already. It does not request extra data from the server,
 * does not reach into unloaded chunks, and has no special behaviour aimed
 * at any particular anti-cheat/anti-xray plugin. On a server that strips
 * ore data server-side before sending chunks to the client (a real
 * anti-xray technique), this module will simply have nothing to find,
 * because the data was never sent to your client in the first place.
 */
public class OreEspModule extends Module {

    private final IntSetting radius = new IntSetting("oreesp", "radius", "setting.radius", 24, 8, 32);
    private final StringSetting targets = new StringSetting("oreesp", "targets", "setting.targets",
            "minecraft:diamond_ore,minecraft:deepslate_diamond_ore,minecraft:ancient_debris," +
                    "minecraft:emerald_ore,minecraft:deepslate_emerald_ore,minecraft:nether_quartz_ore," +
                    "minecraft:gold_ore,minecraft:deepslate_gold_ore");

    private volatile java.util.List<BlockPos> cachedMatches = new java.util.ArrayList<>();
    private final Set<BlockPos> alreadyNotified = new HashSet<>();
    private int tickCounter = 0;
    private static final int SCAN_INTERVAL_TICKS = 40; // ~2 seconds

    public OreEspModule() {
        super("oreesp", "module.oreesp.name", "module.oreesp.desc", Category.RENDER);
        registerSetting(radius);
        registerSetting(targets);
    }

    @Override
    protected void onDisable() {
        cachedMatches = new java.util.ArrayList<>();
        alreadyNotified.clear();
    }

    public IntSetting getRadiusSetting() {
        return radius;
    }

    /** Called every client tick while enabled. */
    public void tick() {
        tickCounter++;
        if (tickCounter % SCAN_INTERVAL_TICKS != 0) return;
        scan();
    }

    private void scan() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        Set<String> targetIds = new HashSet<>();
        for (String s : targets.get().split(",")) {
            String trimmed = s.trim();
            if (!trimmed.isEmpty()) targetIds.add(trimmed);
        }
        if (targetIds.isEmpty()) return;

        BlockPos center = client.player.getBlockPos();
        int r = radius.get();
        java.util.List<BlockPos> found = new java.util.ArrayList<>();

        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    mutable.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!client.world.isChunkLoaded(mutable)) continue;
                    BlockState state = client.world.getBlockState(mutable);
                    if (state.isAir()) continue;
                    String id = Registries.BLOCK.getId(state.getBlock()).toString();
                    if (targetIds.contains(id)) {
                        BlockPos immutable = mutable.toImmutable();
                        found.add(immutable);
                        if (alreadyNotified.add(immutable)) {
                            NotificationManager.push(I18n.t("notif.ore_found") + " (" + id + ")");
                        }
                    }
                }
            }
        }
        cachedMatches = found;
    }

    /** Called from WorldRenderEvents while enabled. */
    public void render(WorldRenderContext context) {
        for (BlockPos pos : cachedMatches) {
            Box box = new Box(pos).expand(0.02);
            EspRenderer.drawBoxOutline(context, box, 1.0f, 0.15f, 0.15f, 1.0f);
        }
    }
}
