package com.novautils.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads/saves config/novautils.json. All reads/writes are funneled through
 * here so modules never touch the filesystem directly.
 */
public final class ConfigManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("novautils.json");

    private static ModConfig config = new ModConfig();

    private ConfigManager() {}

    public static ModConfig get() {
        return config;
    }

    public static void load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                    ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                    if (loaded != null) {
                        config = loaded;
                    }
                }
            } else {
                save(); // write defaults so the user has something to edit
            }
        } catch (IOException e) {
            com.novautils.NovaUtilsClient.LOGGER.error("[NovaUtils] Failed to load config, using defaults.", e);
            config = new ModConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            com.novautils.NovaUtilsClient.LOGGER.error("[NovaUtils] Failed to save config.", e);
        }
    }
}
