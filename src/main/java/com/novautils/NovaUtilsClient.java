package com.novautils;

import com.novautils.command.NovaUtilsCommand;
import com.novautils.config.ConfigManager;
import com.novautils.event.ClientEvents;
import com.novautils.keybind.KeybindHandler;
import com.novautils.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main client entry point for NovaUtils.
 * <p>
 * This mod is CLIENT-ONLY (see fabric.mod.json "environment": "client").
 * It never runs on a dedicated server and never touches server-authoritative
 * game state in a way that bypasses the rules the server itself enforces -
 * see the module-level javadoc in {@link com.novautils.module.impl} for the
 * specific design notes on NoFall, Freecam and the ESP modules.
 */
public final class NovaUtilsClient implements ClientModInitializer {

    public static final String MOD_ID = "novautils";
    public static final String MOD_NAME = "NovaUtils";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private static NovaUtilsClient instance;

    private ModuleManager moduleManager;

    @Override
    public void onInitializeClient() {
        instance = this;

        LOGGER.info("[NovaUtils] Initializing...");

        // 1. Load persisted config (module states, AI endpoint, language, etc.)
        ConfigManager.load();

        // 2. Build the module registry (this also applies saved enabled/disabled state).
        this.moduleManager = new ModuleManager();
        this.moduleManager.registerAll();

        // 3. Register key bindings (Right Shift -> ClickGUI, Minus -> AI panel, per-module keys).
        KeybindHandler.register();

        // 4. Register all Fabric API client callbacks (tick, render, HUD, connect/disconnect).
        ClientEvents.registerAll();

        // 5. Register the /novautils text-command fallback (waypoints, lang, gui, ai).
        NovaUtilsCommand.register();

        LOGGER.info("[NovaUtils] Loaded {} modules.", moduleManager.getModules().size());
    }

    public static NovaUtilsClient getInstance() {
        return instance;
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }
}
