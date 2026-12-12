package com.novautils.render;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Small shared helper so every ESP-style module (Ore ESP, Storage ESP,
 * Entity Tracers, Chunk Borders, Finder highlighting...) draws its boxes
 * and lines the same way instead of duplicating render-matrix math.
 * <p>
 * Only ever draws blocks/entities whose data the client already has
 * loaded locally - it never requests, caches or reveals anything the
 * server hasn't already sent to this client as part of normal play.
 */
public final class EspRenderer {

    private EspRenderer() {}

    /** Draws a wireframe box outline around the given world-space AABB. */
    public static void drawBoxOutline(WorldRenderContext context, Box box, float r, float g, float b, float a) {
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;
        Vec3d camPos = context.camera().getPos();

        matrices.push();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        VertexConsumerProvider.Immediate immediate = (VertexConsumerProvider.Immediate) context.consumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());

        WorldRenderer.drawBox(matrices, buffer,
                box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
                r, g, b, a);

        matrices.pop();
        immediate.draw();
    }

    /** Draws a single line from the player's eye position to a world-space target point. */
    public static void drawTracerLine(WorldRenderContext context, Vec3d from, Vec3d to, float r, float g, float b, float a) {
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;
        Vec3d camPos = context.camera().getPos();

        matrices.push();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        VertexConsumerProvider.Immediate immediate = (VertexConsumerProvider.Immediate) context.consumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());

        var entry = matrices.peek();
        buffer.vertex(entry.getPositionMatrix(), (float) from.x, (float) from.y, (float) from.z)
                .color(r, g, b, a)
                .normal(entry, 0, 1, 0)
                .next();
        buffer.vertex(entry.getPositionMatrix(), (float) to.x, (float) to.y, (float) to.z)
                .color(r, g, b, a)
                .normal(entry, 0, 1, 0)
                .next();

        matrices.pop();
        immediate.draw();
    }
}
