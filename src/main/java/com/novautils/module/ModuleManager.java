package com.novautils.module;

import com.novautils.config.ConfigManager;
import com.novautils.module.impl.ai.AiAgentGateModule;
import com.novautils.module.impl.ai.AiChatGateModule;
import com.novautils.module.impl.ai.AiFinderGateModule;
import com.novautils.module.impl.misc.AutoToolModule;
import com.novautils.module.impl.misc.ToggleSneakModule;
import com.novautils.module.impl.movement.AutoJumpModule;
import com.novautils.module.impl.movement.AutoSprintModule;
import com.novautils.module.impl.movement.FreecamModule;
import com.novautils.module.impl.movement.NoFallModule;
import com.novautils.module.impl.movement.ZoomModule;
import com.novautils.module.impl.player.AutoRespawnModule;
import com.novautils.module.impl.player.ChatTimestampModule;
import com.novautils.module.impl.player.HealthAlertModule;
import com.novautils.module.impl.player.HungerAlertModule;
import com.novautils.module.impl.player.NameProtectModule;
import com.novautils.module.impl.render.ArmorHudModule;
import com.novautils.module.impl.render.CoordinatesHudModule;
import com.novautils.module.impl.render.EntityTracersModule;
import com.novautils.module.impl.render.FpsDisplayModule;
import com.novautils.module.impl.render.FullbrightModule;
import com.novautils.module.impl.render.OreEspModule;
import com.novautils.module.impl.render.PotionHudModule;
import com.novautils.module.impl.render.StorageEspModule;
import com.novautils.module.impl.render.WatermarkModule;
import com.novautils.module.impl.render.WaypointsModule;
import com.novautils.module.impl.world.ChunkBordersModule;
import com.novautils.module.impl.world.ClientWeatherModule;

import java.util.ArrayList;
import java.util.List;

/**
 * Central registry of every Module instance. ClickGUI and ClientEvents both
 * read from here - this is the single source of truth for "what modules
 * exist and are they on".
 */
public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();

    public void registerAll() {
        // Movement
        register(new FreecamModule());
        register(new NoFallModule());
        register(new AutoSprintModule());
        register(new ZoomModule());
        register(new AutoJumpModule());

        // Render
        register(new FullbrightModule());
        register(new CoordinatesHudModule());
        register(new FpsDisplayModule());
        register(new OreEspModule());
        register(new WaypointsModule());
        register(new EntityTracersModule());
        register(new StorageEspModule());
        register(new WatermarkModule());
        register(new ArmorHudModule());
        register(new PotionHudModule());

        // Player
        register(new HungerAlertModule());
        register(new HealthAlertModule());
        register(new AutoRespawnModule());
        register(new ChatTimestampModule());
        register(new NameProtectModule());

        // World
        register(new ChunkBordersModule());
        register(new ClientWeatherModule());

        // Misc
        register(new ToggleSneakModule());
        register(new AutoToolModule());

        // AI gates (the real AI UI lives behind the Minus key / AiScreen)
        register(new AiChatGateModule());
        register(new AiFinderGateModule());
        register(new AiAgentGateModule());

        // Re-apply persisted enabled state now that everything is registered.
        // (Some modules - like the AI gates - default to enabled=true in their
        // own constructor; an explicit saved value always wins over that default.)
        for (Module m : modules) {
            Boolean saved = ConfigManager.get().enabledModules.get(m.getId());
            if (saved != null) {
                m.setEnabled(saved);
            }
        }
    }

    private void register(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getModulesByCategory(Category category) {
        return modules.stream().filter(m -> m.getCategory() == category).toList();
    }

    public Module getById(String id) {
        return modules.stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getByClass(Class<T> clazz) {
        for (Module m : modules) {
            if (clazz.isInstance(m)) return (T) m;
        }
        return null;
    }
}
