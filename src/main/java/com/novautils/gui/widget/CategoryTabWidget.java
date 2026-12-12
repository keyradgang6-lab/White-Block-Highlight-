package com.novautils.gui.widget;

import com.novautils.gui.theme.Theme;
import com.novautils.module.Category;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;

/**
 * A single clickable row in the ClickGUI's left-hand category sidebar.
 * Stateless render/hit-test helper - the screen itself owns which
 * category is currently selected.
 */
public final class CategoryTabWidget {

    public final Category category;
    public int x, y, width, height;

    public CategoryTabWidget(Category category) {
        this.category = category;
    }

    public void setBounds(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public void render(DrawContext context, TextRenderer textRenderer, boolean selected, boolean hovered) {
        if (selected) {
            context.fill(x, y, x + width, y + height, Theme.ROW_BG_ACTIVE);
            context.fill(x, y, x + 3, y + height, Theme.ACCENT);
        } else if (hovered) {
            context.fill(x, y, x + width, y + height, Theme.ROW_BG_HOVER);
        }
        int textColor = selected ? Theme.TEXT_PRIMARY : Theme.TEXT_SECONDARY;
        context.drawText(textRenderer, category.displayName(), x + 10, y + (height - 8) / 2, textColor, false);
    }
}
