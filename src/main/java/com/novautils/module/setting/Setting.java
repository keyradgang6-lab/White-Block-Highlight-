package com.novautils.module.setting;

/**
 * Base type for a module's configurable value. Concrete settings persist
 * themselves through ConfigManager so the ClickGUI widgets can just bind
 * to get()/set() without worrying about storage.
 */
public abstract class Setting<T> {

    protected final String moduleId;
    protected final String key;
    protected final String displayNameKey;
    protected T value;

    protected Setting(String moduleId, String key, String displayNameKey, T defaultValue) {
        this.moduleId = moduleId;
        this.key = key;
        this.displayNameKey = displayNameKey;
        this.value = defaultValue;
        load();
    }

    public String getKey() {
        return key;
    }

    public String getDisplayNameKey() {
        return displayNameKey;
    }

    public T get() {
        return value;
    }

    public void set(T newValue) {
        this.value = newValue;
        persist();
    }

    protected abstract void persist();

    protected abstract void load();
}
