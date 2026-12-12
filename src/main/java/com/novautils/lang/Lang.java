package com.novautils.lang;

/**
 * The two interface languages NovaUtils supports. This is completely
 * independent from Minecraft's own language setting - toggling it only
 * changes text drawn by NovaUtils's own GUI/HUD (ClickGUI, AI panel,
 * notifications), via the small flag button in the top-right corner
 * of the ClickGUI header (or the "/novautils lang" command).
 */
public enum Lang {
    ENGLISH("en", "EN"),
    PERSIAN("fa", "FA");

    public final String code;
    public final String shortLabel;

    Lang(String code, String shortLabel) {
        this.code = code;
        this.shortLabel = shortLabel;
    }

    public Lang next() {
        return this == ENGLISH ? PERSIAN : ENGLISH;
    }

    public boolean isRtl() {
        return this == PERSIAN;
    }
}
