package com.novautils.module;

import com.novautils.config.ConfigManager;
import com.novautils.lang.I18n;
import com.novautils.module.setting.Setting;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for every toggleable feature. Subclasses override onEnable/
 * onDisable for setup/teardown, and are free to hook into ClientEvents'
 * per-tick / per-render callbacks by checking isEnabled() themselves.
 */
public abstract class Module {

    private final String id;
    private final String nameKey;
    private final String descKey;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();

    private boolean enabled = false;

    protected Module(String id, String nameKey, String descKey, Category category) {
        this.id = id;
        this.nameKey = nameKey;
        this.descKey = descKey;
        this.category = category;
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return I18n.t(nameKey);
    }

    public final String getDescription() {
        return I18n.t(descKey);
    }

    public final Category getCategory() {
        return category;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final void setEnabled(boolean value) {
        if (this.enabled == value) return;
        this.enabled = value;
        if (value) {
            onEnable();
        } else {
            onDisable();
        }
        ConfigManager.get().enabledModules.put(id, enabled);
        ConfigManager.save();
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    protected void onEnable() {}

    protected void onDisable() {}

    protected final void registerSetting(Setting<?> setting) {
        settings.add(setting);
    }

    public final List<Setting<?>> getSettings() {
        return settings;
    }
}
