package com.novautils.gui.theme;

/**
 * Centralized colour palette for the whole NovaUtils UI (ClickGUI + AI
 * screen), so every screen/widget looks consistent. All colours are ARGB
 * ints ready for DrawContext#fill / #drawText.
 */
public final class Theme {

    private Theme() {}

    // Backgrounds
    public static final int BG_OVERLAY = 0x90000000;      // dims the game behind the GUI
    public static final int PANEL_BG = 0xF0141419;        // main panel
    public static final int PANEL_BG_LIGHT = 0xF01C1C24;  // sidebar / headers
    public static final int ROW_BG = 0x00000000;
    public static final int ROW_BG_HOVER = 0x30FFFFFF;
    public static final int ROW_BG_ACTIVE = 0x225A8CFF;

    // Accent
    public static final int ACCENT = 0xFF5A8CFF;
    public static final int ACCENT_DIM = 0x805A8CFF;
    public static final int TOGGLE_ON = 0xFF5AD66C;
    public static final int TOGGLE_OFF = 0xFF55555C;

    // Text
    public static final int TEXT_PRIMARY = 0xFFEAEAF2;
    public static final int TEXT_SECONDARY = 0xFF9A9AAE;
    public static final int TEXT_DISABLED = 0xFF55555F;

    // Borders
    public static final int BORDER = 0x40FFFFFF;

    public static int withAlpha(int argb, int alpha) {
        return (alpha << 24) | (argb & 0x00FFFFFF);
    }
}
