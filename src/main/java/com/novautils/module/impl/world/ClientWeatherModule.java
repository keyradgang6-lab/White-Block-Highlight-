package com.novautils.module.impl.world;

import com.novautils.module.Category;
import com.novautils.module.Module;

/**
 * Hides local rendering of rain/snow (see WeatherRenderMixin). Purely a
 * client-side visual preference - the server's actual weather state is
 * completely unaffected, same as vanilla's "Fog" or "Particles" video
 * settings don't change what's actually happening in the world.
 */
public class ClientWeatherModule extends Module {

    public ClientWeatherModule() {
        super("clientweather", "module.clientweather.name", "module.clientweather.desc", Category.WORLD);
    }
}
