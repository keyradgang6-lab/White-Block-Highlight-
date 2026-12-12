package com.novautils.mixin;

import com.novautils.NovaUtilsClient;
import com.novautils.module.impl.movement.FreecamModule;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * After the vanilla camera update runs (which positions the camera at the
 * player's eyes as usual), override just the POSITION when Freecam is
 * active. Rotation is left completely alone, so normal mouse-look keeps
 * working without any extra code.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    protected abstract void setPos(net.minecraft.util.math.Vec3d pos);

    @Inject(method = "update", at = @At("TAIL"))
    private void novautils$applyFreecam(BlockView area, Entity focusedEntity, boolean thirdPerson,
                                         boolean inverseView, float tickDelta, CallbackInfo ci) {
        FreecamModule freecam = NovaUtilsClient.getInstance() == null ? null
                : NovaUtilsClient.getInstance().getModuleManager().getByClass(FreecamModule.class);
        if (freecam != null && freecam.isEnabled()) {
            this.setPos(freecam.getPos());
        }
    }
}
