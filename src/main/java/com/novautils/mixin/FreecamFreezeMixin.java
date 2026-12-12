package com.novautils.mixin;

import com.novautils.NovaUtilsClient;
import com.novautils.module.impl.movement.FreecamModule;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Freezes the real player entity in place while Freecam is active, so no
 * movement actually happens and nothing is sent to the server - only the
 * detached camera (see CameraMixin) moves around.
 */
@Mixin(ClientPlayerEntity.class)
public abstract class FreecamFreezeMixin {

    @Inject(method = "tickMovement", at = @At("HEAD"), cancellable = true)
    private void novautils$freezeWhileFreecam(CallbackInfo ci) {
        FreecamModule freecam = NovaUtilsClient.getInstance() == null ? null
                : NovaUtilsClient.getInstance().getModuleManager().getByClass(FreecamModule.class);
        if (freecam != null && freecam.isEnabled()) {
            ci.cancel();
        }
    }
}
