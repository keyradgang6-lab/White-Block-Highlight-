package com.novautils.module.impl.render;

import com.novautils.module.Category;
import com.novautils.module.Module;
import com.novautils.module.setting.BooleanSetting;
import com.novautils.module.setting.IntSetting;
import com.novautils.render.EspRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Draws a thin line from your crosshair to nearby mobs/animals - handy for
 * spotting livestock or incoming hostiles without an entire ESP box.
 */
public class EntityTracersModule extends Module {

    private final BooleanSetting showHostile = new BooleanSetting("tracers", "hostile", "setting.hostile", true);
    private final BooleanSetting showPassive = new BooleanSetting("tracers", "passive", "setting.passive", true);
    private final IntSetting radius = new IntSetting("tracers", "radius", "setting.radius", 32, 8, 64);

    public EntityTracersModule() {
        super("tracers", "module.tracers.name", "module.tracers.desc", Category.RENDER);
        registerSetting(showHostile);
        registerSetting(showPassive);
        registerSetting(radius);
    }

    /** Called from WorldRenderEvents while enabled. */
    public void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        Vec3d eyePos = client.player.getCameraPosVec(context.tickDelta());
        int r = radius.get();
        Box area = client.player.getBoundingBox().expand(r);

        for (Entity entity : client.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || entity == client.player) continue;
            if (!area.contains(entity.getX(), entity.getY(), entity.getZ())) continue;

            boolean hostile = entity instanceof HostileEntity;
            if (hostile && !showHostile.get()) continue;
            if (!hostile && !showPassive.get()) continue;

            float cr = hostile ? 1.0f : 0.4f;
            float cg = hostile ? 0.25f : 1.0f;
            float cb = hostile ? 0.25f : 0.4f;

            Vec3d target = living.getLerpedPos(context.tickDelta()).add(0, living.getHeight() / 2.0, 0);
            EspRenderer.drawTracerLine(context, eyePos, target, cr, cg, cb, 0.85f);
        }
    }
}
