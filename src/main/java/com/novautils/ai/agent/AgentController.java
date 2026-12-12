package com.novautils.ai.agent;

import com.novautils.lang.I18n;
import com.novautils.render.NotificationManager;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * A deliberately SIMPLE, singleplayer-only task runner - the opposite of
 * a general autonomous bot. It understands exactly one task
 * ("chop nearby wood") driven by a couple of keywords, so there is no
 * illusion of a general-purpose always-on multiplayer automation agent.
 * <p>
 * Movement is done by nudging the player's own velocity each tick (so
 * normal gravity/collision/stepping still apply) rather than teleporting,
 * and turning is rate-limited so the camera doesn't snap instantly.
 * <p>
 * NOTE: the two interaction-manager calls used for breaking blocks
 * (attackBlock / updateBlockBreakingProgress) are the single most
 * version-sensitive part of this whole project - if Loom reports an
 * error here, check net.minecraft.client.network.ClientPlayerInteractionManager
 * in your decompiled sources (`gradle genSources`) for the exact current
 * method names and adjust.
 */
public final class AgentController {

    private static final AgentController INSTANCE = new AgentController();

    public static AgentController getInstance() {
        return INSTANCE;
    }

    private enum Task { NONE, CHOP_WOOD }

    private Task task = Task.NONE;
    private BlockPos currentTarget = null;
    private boolean startedBreaking = false;

    private static final int SEARCH_RADIUS = 24;
    private static final double REACH_DISTANCE = 3.3;
    private static final float MAX_TURN_PER_TICK = 8.0f;
    private static final double WALK_SPEED = 0.16;
    private static final int MIN_DURABILITY = 20;

    private AgentController() {}

    public boolean isActive() {
        return task != Task.NONE;
    }

    /** Parses a free-text command the way the AI Agent tab receives it. */
    public String handleCommand(String rawText) {
        String text = rawText.trim().toLowerCase();

        boolean wantsStop = text.contains("stop") || text.contains("وایسا") || text.contains("توقف") || text.contains("stay");
        if (wantsStop) {
            boolean was = isActive();
            stop();
            return was ? I18n.t("ai.agent.stopped") : I18n.t("ai.agent.stopped");
        }

        boolean wantsWood = text.contains("wood") || text.contains("chop") || text.contains("tree")
                || text.contains("چوب") || text.contains("درخت") || text.contains("هیزم");
        if (wantsWood) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!client.isInSingleplayer()) {
                return I18n.t("ai.agent.singleplayer_only");
            }
            task = Task.CHOP_WOOD;
            currentTarget = null;
            startedBreaking = false;
            return I18n.t("ai.agent.started_wood");
        }

        return I18n.t("ai.agent.unknown");
    }

    public void stop() {
        task = Task.NONE;
        currentTarget = null;
        startedBreaking = false;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.setVelocity(0, client.player.getVelocity().y, 0);
        }
    }

    /** Called every client tick from ClientEvents. No-ops instantly if no task is running. */
    public void tick() {
        if (task == Task.NONE) return;

        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || !client.isInSingleplayer()) {
            stop();
            return;
        }

        switch (task) {
            case CHOP_WOOD -> tickChopWood(client, player);
            default -> {}
        }
    }

    private void tickChopWood(MinecraftClient client, ClientPlayerEntity player) {
        if (currentTarget == null || client.world.getBlockState(currentTarget).isAir()) {
            currentTarget = findNearestLog(client, player.getBlockPos());
            startedBreaking = false;
            if (currentTarget == null) {
                NotificationManager.push(I18n.t("ai.agent.no_target"));
                return;
            }
        }

        Vec3d targetCenter = Vec3d.ofCenter(currentTarget);
        Vec3d toTarget = targetCenter.subtract(player.getPos());
        double horizDist = Math.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z);

        if (horizDist > REACH_DISTANCE) {
            walkToward(player, toTarget);
            return;
        }

        // Close enough: make sure we're holding a decent axe before we touch it.
        if (!ensureGoodAxe(player)) {
            NotificationManager.push(I18n.t("ai.agent.no_target"));
            currentTarget = null; // give up on this one, look for another spot next tick
            return;
        }

        lookAt(player, targetCenter);
        mine(client, player);
    }

    private void walkToward(ClientPlayerEntity player, Vec3d toTarget) {
        Vec3d dir = new Vec3d(toTarget.x, 0, toTarget.z).normalize();
        Vec3d vel = player.getVelocity();
        player.setVelocity(dir.x * WALK_SPEED, vel.y, dir.z * WALK_SPEED);

        float targetYaw = (float) (MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(-toTarget.x, toTarget.z))));
        player.setYaw(rotateTowards(player.getYaw(), targetYaw, MAX_TURN_PER_TICK));

        if (player.horizontalCollision && player.isOnGround()) {
            player.jump();
        }
    }

    private void lookAt(ClientPlayerEntity player, Vec3d point) {
        Vec3d eye = player.getCameraPosVec(1.0f);
        Vec3d diff = point.subtract(eye);
        double distXZ = Math.sqrt(diff.x * diff.x + diff.z * diff.z);
        float yaw = (float) (MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(-diff.x, diff.z))));
        float pitch = (float) (MathHelper.wrapDegrees(-Math.toDegrees(Math.atan2(diff.y, distXZ))));
        player.setYaw(rotateTowards(player.getYaw(), yaw, MAX_TURN_PER_TICK));
        player.setPitch(MathHelper.clamp(rotateTowards(player.getPitch(), pitch, MAX_TURN_PER_TICK), -90f, 90f));
    }

    private float rotateTowards(float current, float target, float maxStep) {
        float delta = MathHelper.wrapDegrees(target - current);
        delta = MathHelper.clamp(delta, -maxStep, maxStep);
        return current + delta;
    }

    private void mine(MinecraftClient client, ClientPlayerEntity player) {
        if (client.interactionManager == null) return;

        if (!startedBreaking) {
            client.interactionManager.attackBlock(currentTarget, Direction.UP);
            startedBreaking = true;
        }
        boolean broken = client.interactionManager.updateBlockBreakingProgress(currentTarget, Direction.UP);
        if (broken || client.world.getBlockState(currentTarget).isAir()) {
            currentTarget = null;
            startedBreaking = false;
        }
    }

    /** Returns false if no usable axe is left anywhere in the hotbar. */
    private boolean ensureGoodAxe(ClientPlayerEntity player) {
        ItemStack current = player.getMainHandStack();
        if (isUsableAxe(current)) return true;

        var inv = player.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inv.getStack(slot);
            if (isUsableAxe(stack)) {
                inv.selectedSlot = slot;
                return true;
            }
        }
        return false;
    }

    private boolean isUsableAxe(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (!stack.getItem().getTranslationKey().contains("axe")) return false;
        if (stack.getMaxDamage() <= 0) return true; // unbreakable/no durability
        return (stack.getMaxDamage() - stack.getDamage()) > MIN_DURABILITY;
    }

    private BlockPos findNearestLog(MinecraftClient client, BlockPos center) {
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx++) {
            for (int dy = -8; dy <= 12; dy++) {
                for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz++) {
                    mutable.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!client.world.isChunkLoaded(mutable)) continue;
                    BlockState state = client.world.getBlockState(mutable);
                    if (!state.isIn(BlockTags.LOGS)) continue;
                    double distSq = mutable.getSquaredDistance(center);
                    if (distSq < bestDistSq) {
                        bestDistSq = distSq;
                        best = mutable.toImmutable();
                    }
                }
            }
        }
        return best;
    }
}
