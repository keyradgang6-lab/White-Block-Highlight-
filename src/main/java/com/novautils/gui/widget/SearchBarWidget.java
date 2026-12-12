package com.novautils.gui.widget;

import com.novautils.gui.theme.Theme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;

/**
 * Thin themed wrapper around vanilla's TextFieldWidget, used for the
 * module search box at the top of the ClickGUI's main panel.
 */
public final class SearchBarWidget {

    private final TextFieldWidget field;

    public SearchBarWidget(TextRenderer textRenderer, int x, int y, int width, int height, String placeholder) {
        this.field = new TextFieldWidget(textRenderer, x, y, width, height, net.minecraft.text.Text.literal(""));
        this.field.setMaxLength(64);
        this.field.setPlaceholder(net.minecraft.text.Text.literal(placeholder).formatted(net.minecraft.util.Formatting.DARK_GRAY));
        this.field.setDrawsBackground(false);
    }

    public TextFieldWidget asVanillaWidget() {
        return field;
    }

    public String getText() {
        return field.getText();
    }

    public void render(DrawContext context, int x, int y, int width, int height) {
        context.fill(x, y, x + width, y + height, Theme.PANEL_BG_LIGHT);
        context.drawBorder(x, y, width, height, Theme.BORDER);
        field.render(context, 0, 0, 0f);
    }
}
