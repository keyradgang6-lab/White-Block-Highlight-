package com.novautils.mixin;

import com.novautils.NovaUtilsClient;
import com.novautils.module.impl.movement.NoFallModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cancels fall damage for the local player, but ONLY when the world is
 * one this client is itself hosting (singleplayer, optionally open to
 * LAN) - see NoFallModule's javadoc for the reasoning. On a remote
 * dedicated server this mixin's condition is simply never true, because
 * MinecraftClient#isInSingleplayer() reports false there and nothing
 * about this mod runs on that remote server's own process anyway.
 */
@Mixin(LivingEntity.class)
public abstract class FallDamageMixin {

    @Inject(method = "handleFallDamage", at = @At("HEAD"), cancellable = true)
    private void novautils$cancelFall(float fallDistance, float damageMultiplier, DamageSource damageSource,
                                       CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof PlayerEntity player)) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !client.isInSingleplayer()) return;
        if (!player.getUuid().equals(client.player.getUuid())) return;

        NoFallModule module = NovaUtilsClient.getInstance() == null ? null
                : NovaUtilsClient.getInstance().getModuleManager().getByClass(NoFallModule.class);
        boolean creative = player.getAbilities().creativeMode || player.getAbilities().allowFlying;

        if ((module != null && module.isEnabled()) || creative) {
            cir.setReturnValue(false);
        }
    }
}
