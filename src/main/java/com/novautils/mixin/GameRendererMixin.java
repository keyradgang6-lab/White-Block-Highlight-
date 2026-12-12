package com.novautils.mixin;

import com.novautils.NovaUtilsClient;
import com.novautils.module.impl.movement.ZoomModule;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Narrows the field of view while the Zoom module's key is held.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void novautils$applyZoom(Camera camera, float tickDelta, boolean changingFov,
                                      CallbackInfoReturnable<Double> cir) {
        ZoomModule zoom = NovaUtilsClient.getInstance() == null ? null
                : NovaUtilsClient.getInstance().getModuleManager().getByClass(ZoomModule.class);
        if (zoom != null && zoom.isZooming()) {
            cir.setReturnValue(cir.getReturnValueD() / 4.0);
        }
    }
}
