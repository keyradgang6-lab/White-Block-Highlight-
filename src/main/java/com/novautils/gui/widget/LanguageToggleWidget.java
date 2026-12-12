package com.novautils.gui.widget;

import com.novautils.config.ConfigManager;
import com.novautils.gui.theme.Theme;
import com.novautils.lang.I18n;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/**
 * The small "EN / FA" flag-style button in the top-right corner of the
 * ClickGUI header. One click flips the whole UI's language instantly.
 */
public final class LanguageToggleWidget {

    public int x, y, width, height;

    public void setBounds(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public void click() {
        ConfigManager.get().language = ConfigManager.get().language.next();
        ConfigManager.save();
    }

    public void render(DrawContext context, TextRenderer textRenderer, boolean hovered) {
        int bg = hovered ? Theme.ROW_BG_HOVER : Theme.PANEL_BG_LIGHT;
        context.fill(x, y, x + width, y + height, bg);
        context.drawBorder(x, y, width, height, Theme.BORDER);

        String label = ConfigManager.get().language.shortLabel;
        int textWidth = textRenderer.getWidth(label);
        context.drawText(textRenderer, label, x + (width - textWidth) / 2, y + (height - 8) / 2,
                Theme.ACCENT, false);
    }
}
