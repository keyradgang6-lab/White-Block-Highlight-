package com.novautils.module.setting;

import com.novautils.config.ConfigManager;

import java.util.HashMap;

public class IntSetting extends Setting<Integer> {

    private final int min;
    private final int max;

    public IntSetting(String moduleId, String key, String displayNameKey, int defaultValue, int min, int max) {
        super(moduleId, key, displayNameKey, defaultValue);
        this.min = min;
        this.max = max;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    @Override
    public void set(Integer newValue) {
        super.set(Math.max(min, Math.min(max, newValue)));
    }

    @Override
    protected void persist() {
        ConfigManager.get().moduleSettings
                .computeIfAbsent(moduleId, k -> new HashMap<>())
                .put(key, String.valueOf(value));
        ConfigManager.save();
    }

    @Override
    protected void load() {
        var map = ConfigManager.get().moduleSettings.get(moduleId);
        if (map != null && map.containsKey(key)) {
            try {
                value = Integer.parseInt(map.get(key));
            } catch (NumberFormatException ignored) {
            }
        }
    }
}
