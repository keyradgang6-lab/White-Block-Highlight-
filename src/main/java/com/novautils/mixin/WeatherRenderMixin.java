package com.novautils.mixin;

import com.novautils.NovaUtilsClient;
import com.novautils.module.impl.world.ClientWeatherModule;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips vanilla's rain/snow particle rendering while ClientWeatherModule
 * is enabled. Purely visual - does not touch world/weather state.
 * <p>
 * NOTE: if Loom reports a "method not found" error for this mixin
 * specifically, open WorldRenderer in your decompiled sources
 * (generateSources via `gradle genSources`) and adjust the method
 * name/signature below to match - this is the single most
 * version-sensitive mixin in the project.
 */
@Mixin(WorldRenderer.class)
public abstract class WeatherRenderMixin {

    @Inject(method = "renderWeather", at = @At("HEAD"), cancellable = true)
    private void novautils$skipWeather(LightmapTextureManager lightmapTextureManager, float tickDelta,
                                        double cameraX, double cameraY, double cameraZ, CallbackInfo ci) {
        ClientWeatherModule module = NovaUtilsClient.getInstance() == null ? null
                : NovaUtilsClient.getInstance().getModuleManager().getByClass(ClientWeatherModule.class);
        if (module != null && module.isEnabled()) {
            ci.cancel();
        }
    }
}
