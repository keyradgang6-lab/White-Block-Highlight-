package com.novautils.module.impl.render;

import com.novautils.config.ConfigManager;
import com.novautils.config.ModConfig;
import com.novautils.module.Category;
import com.novautils.module.Module;
import com.novautils.render.EspRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;

/**
 * Saves and displays simple personal location markers (a coloured pillar
 * at the saved spot). Manage them with /novautils waypoint add|remove|list.
 */
public class WaypointsModule extends Module {

    public WaypointsModule() {
        super("waypoints", "module.waypoints.name", "module.waypoints.desc", Category.RENDER);
    }

    public static void add(String name, net.minecraft.util.math.Vec3d pos, String dimension) {
        ModConfig.WaypointEntry entry = new ModConfig.WaypointEntry(name, pos.x, pos.y, pos.z, dimension);
        ConfigManager.get().waypoints.add(entry);
        ConfigManager.save();
    }

    public static boolean remove(String name) {
        boolean removed = ConfigManager.get().waypoints.removeIf(w -> w.name.equalsIgnoreCase(name));
        if (removed) ConfigManager.save();
        return removed;
    }

    /** Called from WorldRenderEvents while enabled. */
    public void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;

        String currentDim = client.world.getRegistryKey().getValue().toString();

        for (ModConfig.WaypointEntry w : ConfigManager.get().waypoints) {
            if (w.dimension != null && !w.dimension.equals(currentDim)) continue;

            Box pillar = new Box(w.x - 0.15, w.y - 2, w.z - 0.15, w.x + 0.15, w.y + 300, w.z + 0.15);
            EspRenderer.drawBoxOutline(context, pillar, 0.35f, 1.0f, 0.45f, 0.9f);

            Box marker = new Box(w.x - 0.5, w.y - 0.1, w.z - 0.5, w.x + 0.5, w.y + 1.9, w.z + 0.5);
            EspRenderer.drawBoxOutline(context, marker, 0.35f, 1.0f, 0.45f, 0.9f);
        }
    }
}
