package com.novautils.gui.widget;

import com.novautils.gui.theme.Theme;
import com.novautils.module.Module;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/**
 * A single module row inside the ClickGUI's main panel: name, short
 * description, and a toggle switch on the right. Clicking the row
 * body (not the switch) expands/collapses its settings beneath it.
 */
public final class ModuleButtonWidget {

    public final Module module;
    public int x, y, width, height;
    public boolean expanded = false;

    public ModuleButtonWidget(Module module) {
        this.module = module;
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

    /** Bounds of just the toggle switch, for click separation from the expand-row click. */
    public boolean isToggleHovered(double mouseX, double mouseY) {
        int toggleW = 28;
        int tx = x + width - toggleW - 8;
        int ty = y + (height - 14) / 2;
        return mouseX >= tx && mouseX < tx + toggleW && mouseY >= ty && mouseY < ty + 14;
    }

    public void render(DrawContext context, TextRenderer textRenderer, boolean hovered) {
        if (hovered) {
            context.fill(x, y, x + width, y + height, Theme.ROW_BG_HOVER);
        }

        context.drawText(textRenderer, module.getName(), x + 10, y + 5, Theme.TEXT_PRIMARY, false);
        context.drawText(textRenderer,
                truncate(textRenderer, module.getDescription(), width - 70),
                x + 10, y + 16, Theme.TEXT_SECONDARY, false);

        renderToggle(context);
    }

    private void renderToggle(DrawContext context) {
        int toggleW = 28;
        int toggleH = 14;
        int tx = x + width - toggleW - 8;
        int ty = y + (height - toggleH) / 2;

        boolean on = module.isEnabled();
        context.fill(tx, ty, tx + toggleW, ty + toggleH, on ? Theme.TOGGLE_ON : Theme.TOGGLE_OFF);
        int knobSize = toggleH - 4;
        int knobX = on ? (tx + toggleW - knobSize - 2) : (tx + 2);
        context.fill(knobX, ty + 2, knobX + knobSize, ty + 2 + knobSize, 0xFFFFFFFF);
    }

    private static String truncate(TextRenderer textRenderer, String text, int maxWidth) {
        if (textRenderer.getWidth(text) <= maxWidth) return text;
        String trimmed = text;
        while (trimmed.length() > 1 && textRenderer.getWidth(trimmed + "...") > maxWidth) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed + "...";
    }
}
