package com.novautils.config;

import com.novautils.lang.Lang;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Plain-data config object, serialized to config/novautils.json via Gson.
 * Keep this a dumb data holder - all logic lives in ConfigManager / modules.
 */
public class ModConfig {

    public Lang language = Lang.ENGLISH;

    /** moduleId -> enabled */
    public Map<String, Boolean> enabledModules = new LinkedHashMap<>();

    /** moduleId -> (settingKey -> raw value as string) */
    public Map<String, Map<String, String>> moduleSettings = new LinkedHashMap<>();

    public AiConfig ai = new AiConfig();

    public static class AiConfig {
        /** Any OpenAI-compatible "/chat/completions" style endpoint. Leave blank to disable Chat AI mode. */
        public String endpointUrl = "";
        public String apiKey = "";
        public String model = "gpt-4o-mini";
        /** Safety cap so a misbehaving loop can't hammer the endpoint. */
        public int maxRequestsPerMinute = 10;
    }

    public static class WaypointEntry {
        public String name;
        public double x, y, z;
        public String dimension;

        public WaypointEntry() {}

        public WaypointEntry(String name, double x, double y, double z, String dimension) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
            this.dimension = dimension;
        }
    }

    public java.util.List<WaypointEntry> waypoints = new java.util.ArrayList<>();
}
