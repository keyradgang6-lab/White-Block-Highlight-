package com.novautils.module.impl.movement;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

/**
 * Detaches the render camera from the player entity so you can fly around
 * and look at your build/base without actually moving your body.
 * <p>
 * Design notes:
 * - Rotation is NOT decoupled - the camera still uses the real player's
 *   yaw/pitch (vanilla mouse-look keeps working exactly as normal), we only
 *   override the camera's *position* (see {@code CameraMixin}).
 * - The player entity itself is frozen in place while active (see
 *   {@code FreecamFreezeMixin}) so no movement packets are sent to the
 *   server and nothing about the real player changes.
 * - Movement of the free-floating camera is driven by raw key polling here
 *   (not through the normal player Input object) specifically so it never
 *   interferes with - or is confused with - the real player's movement.
 */
public class FreecamModule extends Module {

    private static final double BASE_SPEED = 0.5; // blocks per tick
    private static final double FAST_MULTIPLIER = 3.0;

    private Vec3d pos = Vec3d.ZERO;

    public FreecamModule() {
        super("freecam", "module.freecam.name", "module.freecam.desc", Category.MOVEMENT);
    }

    @Override
    protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            pos = client.player.getCameraPosVec(1.0f);
        }
    }

    public Vec3d getPos() {
        return pos;
    }

    /** Called every client tick from ClientEvents while the module is enabled. */
    public void tickMovement() {
        if (!isEnabled()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getWindow() == null) return;

        long handle = client.getWindow().getHandle();

        float yaw = client.player.getYaw();
        float pitch = client.player.getPitch();

        boolean forward = isDown(handle, GLFW.GLFW_KEY_W);
        boolean back = isDown(handle, GLFW.GLFW_KEY_S);
        boolean left = isDown(handle, GLFW.GLFW_KEY_A);
        boolean right = isDown(handle, GLFW.GLFW_KEY_D);
        boolean up = isDown(handle, GLFW.GLFW_KEY_SPACE);
        boolean down = isDown(handle, GLFW.GLFW_KEY_LEFT_SHIFT);
        boolean fast = isDown(handle, GLFW.GLFW_KEY_LEFT_CONTROL);

        double speed = BASE_SPEED * (fast ? FAST_MULTIPLIER : 1.0);

        Vec3d forwardVec = Vec3d.fromPolar(pitch, yaw);
        Vec3d strafeVec = Vec3d.fromPolar(0, yaw - 90);

        Vec3d motion = Vec3d.ZERO;
        if (forward) motion = motion.add(forwardVec);
        if (back) motion = motion.subtract(forwardVec);
        if (right) motion = motion.add(strafeVec);
        if (left) motion = motion.subtract(strafeVec);

        if (motion.lengthSquared() > 0) {
            motion = motion.normalize().multiply(speed);
        }

        double dy = (up ? speed : 0) - (down ? speed : 0);
        pos = pos.add(motion.x, motion.y + dy, motion.z);
    }

    private static boolean isDown(long handle, int key) {
        return GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS;
    }
}
