package com.novautils.ai.finder;

import com.novautils.lang.I18n;
import com.novautils.render.EspRenderer;
import com.novautils.render.NotificationManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Backing engine for the AI panel's "Block / Ore Finder" tab. Works the
 * same (honest-scope) way as Ore ESP: only ever looks at blocks already
 * loaded client-side within the configured radius.
 */
public final class BlockFinderEngine {

    private static final BlockFinderEngine INSTANCE = new BlockFinderEngine();

    public static BlockFinderEngine getInstance() {
        return INSTANCE;
    }

    private boolean active = false;
    private String targetId = "";
    private int radius = 32;
    private int tickCounter = 0;
    private static final int SCAN_INTERVAL_TICKS = 30;

    private volatile List<BlockPos> matches = new ArrayList<>();
    private final Set<BlockPos> notified = new HashSet<>();
    private BlockPos nearest = null;

    private BlockFinderEngine() {}

    public void start(String blockId, int radius) {
        this.targetId = blockId.trim();
        this.radius = Math.max(4, Math.min(48, radius));
        this.active = !this.targetId.isEmpty();
        this.matches = new ArrayList<>();
        this.notified.clear();
        this.nearest = null;
        this.tickCounter = 0;
    }

    public void stop() {
        active = false;
        matches = new ArrayList<>();
        notified.clear();
        nearest = null;
    }

    public boolean isActive() {
        return active;
    }

    public BlockPos getNearest() {
        return nearest;
    }

    public int getMatchCount() {
        return matches.size();
    }

    /** Called every client tick from ClientEvents. */
    public void tick() {
        if (!active) return;
        tickCounter++;
        if (tickCounter % SCAN_INTERVAL_TICKS != 0) return;
        scan();
    }

    private void scan() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        Identifier parsedId = Identifier.tryParse(targetId.contains(":") ? targetId : "minecraft:" + targetId);
        if (parsedId == null) return;

        BlockPos center = client.player.getBlockPos();
        List<BlockPos> found = new ArrayList<>();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    mutable.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!client.world.isChunkLoaded(mutable)) continue;
                    BlockState state = client.world.getBlockState(mutable);
                    if (state.isAir()) continue;
                    if (!Registries.BLOCK.getId(state.getBlock()).equals(parsedId)) continue;

                    BlockPos immutable = mutable.toImmutable();
                    found.add(immutable);
                    if (notified.add(immutable)) {
                        NotificationManager.push(I18n.t("notif.finder_found") + " (" + parsedId + ")");
                    }
                }
            }
        }

        matches = found;
        nearest = found.stream()
                .min((a, b) -> Double.compare(a.getSquaredDistance(center), b.getSquaredDistance(center)))
                .orElse(null);
    }

    /** Called from WorldRenderEvents while active. */
    public void render(WorldRenderContext context) {
        if (!active) return;
        for (BlockPos pos : matches) {
            Box box = new Box(pos).expand(0.03);
            EspRenderer.drawBoxOutline(context, box, 1.0f, 0.1f, 0.1f, 1.0f);
        }
    }
}
