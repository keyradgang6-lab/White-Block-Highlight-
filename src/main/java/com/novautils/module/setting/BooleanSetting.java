package com.novautils.module.setting;

import com.novautils.config.ConfigManager;

import java.util.HashMap;

public class BooleanSetting extends Setting<Boolean> {

    public BooleanSetting(String moduleId, String key, String displayNameKey, boolean defaultValue) {
        super(moduleId, key, displayNameKey, defaultValue);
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
            value = Boolean.parseBoolean(map.get(key));
        }
    }

    public void toggle() {
        set(!value);
    }
}
