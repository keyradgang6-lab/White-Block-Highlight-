package com.novautils.module.setting;

import com.novautils.config.ConfigManager;

import java.util.HashMap;

public class StringSetting extends Setting<String> {

    public StringSetting(String moduleId, String key, String displayNameKey, String defaultValue) {
        super(moduleId, key, displayNameKey, defaultValue);
    }

    @Override
    protected void persist() {
        ConfigManager.get().moduleSettings
                .computeIfAbsent(moduleId, k -> new HashMap<>())
                .put(key, value);
        ConfigManager.save();
    }

    @Override
    protected void load() {
        var map = ConfigManager.get().moduleSettings.get(moduleId);
        if (map != null && map.containsKey(key)) {
            value = map.get(key);
        }
    }
}
