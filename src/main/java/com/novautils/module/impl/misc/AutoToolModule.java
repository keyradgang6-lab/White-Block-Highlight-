package com.novautils.module.impl.misc;

import com.novautils.module.Category;
import com.novautils.module.Module;
import com.novautils.module.setting.BooleanSetting;
import com.novautils.module.setting.IntSetting;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

/**
 * Pure inventory-management convenience: while YOU are manually holding
 * down the mine key on a block, this picks the best already-owned tool
 * for that block into your hand, and swaps away from it (to the next
 * best option in your hotbar/inventory) once its durability gets
 * critically low - all before it would break. It never moves your
 * character, never looks at anything for you and never breaks a block
 * on your behalf; you are always the one aiming and clicking.
 */
public class AutoToolModule extends Module {

    private final IntSetting durabilityReserve = new IntSetting(
            "autotool", "durabilityReserve", "setting.durability_reserve", 15, 1, 100);
    private final BooleanSetting pullFromInventory = new BooleanSetting(
            "autotool", "pullFromInventory", "setting.pull_from_inventory", true);

    public AutoToolModule() {
        super("autotool", "module.autotool.name", "module.autotool.desc", Category.MISC);
        registerSetting(durabilityReserve);
        registerSetting(pullFromInventory);
    }

    /** Called every client tick while enabled, only while the player is actively mining. */
    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) return;

        KeyBinding attackKey = client.options.attackKey;
        if (!attackKey.isPressed()) return;

        HitResult hit = client.crosshairTarget;
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) return;

        BlockPos pos = blockHit.getBlockPos();
        BlockState state = client.world.getBlockState(pos);
        if (state.isAir()) return;

        PlayerInventory inv = player.getInventory();
        ItemStack current = player.getMainHandStack();

        boolean currentIsGoodTool = !current.isEmpty()
                && current.isSuitableFor(state)
                && current.getItem() != Items.AIR;
        boolean currentLowDurability = isLowDurability(current);

        if (currentIsGoodTool && !currentLowDurability) {
            return; // already holding a fine tool for this block
        }

        int bestSlot = -1;
        int bestScore = Integer.MIN_VALUE;

        int searchLimit = pullFromInventory.get() ? inv.size() : 9;
        for (int slot = 0; slot < searchLimit; slot++) {
            ItemStack stack = inv.getStack(slot);
            if (stack.isEmpty() || !stack.isSuitableFor(state)) continue;
            if (isLowDurability(stack)) continue;

            int remaining = stack.getMaxDamage() > 0 ? (stack.getMaxDamage() - stack.getDamage()) : Integer.MAX_VALUE;
            int score = remaining; // prefer the healthiest matching tool
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }

        if (bestSlot == -1) return; // nothing better available, keep current tool

        if (bestSlot < 9) {
            player.getInventory().selectedSlot = bestSlot;
        } else {
            // Move the found tool into the current hotbar slot, pushing the old item back into the inventory slot.
            inv.swapSlotWithHotbar(bestSlot);
        }
    }

    private boolean isLowDurability(ItemStack stack) {
        if (stack.isEmpty() || stack.getMaxDamage() <= 0) return false;
        int remaining = stack.getMaxDamage() - stack.getDamage();
        return remaining <= durabilityReserve.get();
    }
}
