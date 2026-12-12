package com.novautils.event;

import com.novautils.NovaUtilsClient;
import com.novautils.ai.agent.AgentController;
import com.novautils.ai.finder.BlockFinderEngine;
import com.novautils.module.ModuleManager;
import com.novautils.module.impl.misc.AutoToolModule;
import com.novautils.module.impl.misc.ToggleSneakModule;
import com.novautils.module.impl.movement.AutoJumpModule;
import com.novautils.module.impl.movement.AutoSprintModule;
import com.novautils.module.impl.movement.FreecamModule;
import com.novautils.module.impl.player.AutoRespawnModule;
import com.novautils.module.impl.render.ArmorHudModule;
import com.novautils.module.impl.render.CoordinatesHudModule;
import com.novautils.module.impl.render.EntityTracersModule;
import com.novautils.module.impl.render.FpsDisplayModule;
import com.novautils.module.impl.render.OreEspModule;
import com.novautils.module.impl.render.PotionHudModule;
import com.novautils.module.impl.render.StorageEspModule;
import com.novautils.module.impl.render.WatermarkModule;
import com.novautils.module.impl.render.WaypointsModule;
import com.novautils.module.impl.world.ChunkBordersModule;
import com.novautils.module.impl.player.HealthAlertModule;
import com.novautils.module.impl.player.HungerAlertModule;
import com.novautils.render.NotificationManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

/**
 * Single place where every Fabric API callback is registered. Each
 * callback resolves the module instances it needs ONCE here (cheap field
 * lookups via ModuleManager), then just checks isEnabled() every
 * tick/frame - no per-frame HashMap lookups.
 */
public final class ClientEvents {

    private ClientEvents() {}

    public static void registerAll() {
        ModuleManager mm = NovaUtilsClient.getInstance().getModuleManager();

        FreecamModule freecam = mm.getByClass(FreecamModule.class);
        AutoSprintModule autoSprint = mm.getByClass(AutoSprintModule.class);
        AutoJumpModule autoJump = mm.getByClass(AutoJumpModule.class);
        ToggleSneakModule toggleSneak = mm.getByClass(ToggleSneakModule.class);
        AutoToolModule autoTool = mm.getByClass(AutoToolModule.class);
        AutoRespawnModule autoRespawn = mm.getByClass(AutoRespawnModule.class);
        OreEspModule oreEsp = mm.getByClass(OreEspModule.class);
        StorageEspModule storageEsp = mm.getByClass(StorageEspModule.class);

        CoordinatesHudModule coordHud = mm.getByClass(CoordinatesHudModule.class);
        FpsDisplayModule fps = mm.getByClass(FpsDisplayModule.class);
        WatermarkModule watermark = mm.getByClass(WatermarkModule.class);
        ArmorHudModule armorHud = mm.getByClass(ArmorHudModule.class);
        PotionHudModule potionHud = mm.getByClass(PotionHudModule.class);
        HungerAlertModule hungerAlert = mm.getByClass(HungerAlertModule.class);
        HealthAlertModule healthAlert = mm.getByClass(HealthAlertModule.class);

        WaypointsModule waypoints = mm.getByClass(WaypointsModule.class);
        EntityTracersModule tracers = mm.getByClass(EntityTracersModule.class);
        ChunkBordersModule chunkBorders = mm.getByClass(ChunkBordersModule.class);

        // --- Per-tick logic ---
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            if (freecam.isEnabled()) freecam.tickMovement();
            if (autoSprint.isEnabled()) autoSprint.tick();
            if (autoJump.isEnabled()) autoJump.tick();
            if (toggleSneak.isEnabled()) toggleSneak.tick();
            if (autoTool.isEnabled()) autoTool.tick();
            if (autoRespawn.isEnabled()) autoRespawn.tick();
            if (oreEsp.isEnabled()) oreEsp.tick();
            if (storageEsp.isEnabled()) storageEsp.tick();

            BlockFinderEngine.getInstance().tick();
            AgentController.getInstance().tick();
        });

        // --- 2D HUD overlay ---
        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            if (coordHud.isEnabled()) coordHud.render(context);
            if (fps.isEnabled()) fps.render(context);
            if (watermark.isEnabled()) watermark.render(context);
            if (armorHud.isEnabled()) armorHud.render(context);
            if (potionHud.isEnabled()) potionHud.render(context);
            if (hungerAlert.isEnabled()) hungerAlert.render(context);
            if (healthAlert.isEnabled()) healthAlert.render(context);
            NotificationManager.render(context);
        });

        // --- 3D world-space ESP/overlays ---
        WorldRenderEvents.LAST.register(context -> {
            if (oreEsp.isEnabled()) oreEsp.render(context);
            if (storageEsp.isEnabled()) storageEsp.render(context);
            if (waypoints.isEnabled()) waypoints.render(context);
            if (tracers.isEnabled()) tracers.render(context);
            if (chunkBorders.isEnabled()) chunkBorders.render(context);
            BlockFinderEngine.getInstance().render(context);
        });

        // --- Safety: never leave the simple agent running into a fresh world/server ---
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            AgentController.getInstance().stop();
            BlockFinderEngine.getInstance().stop();
        });
    }
}
