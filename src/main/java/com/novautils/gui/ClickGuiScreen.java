package com.novautils.gui;

import com.novautils.NovaUtilsClient;
import com.novautils.gui.theme.Theme;
import com.novautils.gui.widget.CategoryTabWidget;
import com.novautils.gui.widget.LanguageToggleWidget;
import com.novautils.gui.widget.ModuleButtonWidget;
import com.novautils.gui.widget.SearchBarWidget;
import com.novautils.lang.I18n;
import com.novautils.module.Category;
import com.novautils.module.Module;
import com.novautils.module.ModuleManager;
import com.novautils.module.setting.BooleanSetting;
import com.novautils.module.setting.IntSetting;
import com.novautils.module.setting.Setting;
import com.novautils.module.setting.StringSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * The main Right-Shift ClickGUI: a left sidebar of categories and a main
 * panel listing that category's modules, each with a toggle and an
 * expandable settings area. A search box filters modules by name across
 * every category. The small EN/FA button in the header flips the whole
 * mod's interface language live.
 * <p>
 * Scope note: unlike some cheat-client ClickGUIs, this screen behaves
 * like a normal Minecraft menu (the cursor is freed, camera-look pauses
 * while it's open) rather than keeping mouse-look active underneath -
 * a deliberate simplicity/robustness trade-off.
 */
public class ClickGuiScreen extends Screen {

    private static final int PANEL_WIDTH = 520;
    private static final int PANEL_HEIGHT = 360;
    private static final int SIDEBAR_WIDTH = 130;
    private static final int HEADER_HEIGHT = 34;
    private static final int ROW_HEIGHT = 30;
    private static final int SETTING_ROW_HEIGHT = 18;

    private int panelX, panelY;

    private final List<CategoryTabWidget> tabs = new ArrayList<>();
    private Category selectedCategory = Category.MOVEMENT;

    private final List<ModuleButtonWidget> rows = new ArrayList<>();
    private SearchBarWidget searchBar;
    private final LanguageToggleWidget languageToggle = new LanguageToggleWidget();

    private int scrollOffset = 0;

    public ClickGuiScreen() {
        super(Text.literal(I18n.t("gui.title")));
    }

    @Override
    protected void init() {
        panelX = (this.width - PANEL_WIDTH) / 2;
        panelY = (this.height - PANEL_HEIGHT) / 2;

        tabs.clear();
        for (Category category : Category.values()) {
            if (category == Category.AI) continue; // AI lives behind the Minus-key screen, not here
            tabs.add(new CategoryTabWidget(category));
        }
        layoutTabs();

        searchBar = new SearchBarWidget(this.textRenderer,
                panelX + SIDEBAR_WIDTH + 14, panelY + 8, PANEL_WIDTH - SIDEBAR_WIDTH - 60 - 14, 16,
                I18n.t("gui.search"));
        this.addDrawableChild(searchBar.asVanillaWidget());

        languageToggle.setBounds(panelX + PANEL_WIDTH - 44, panelY + 8, 32, 16);

        rebuildRows();
    }

    private void layoutTabs() {
        int y = panelY + HEADER_HEIGHT;
        for (CategoryTabWidget tab : tabs) {
            tab.setBounds(panelX, y, SIDEBAR_WIDTH, 26);
            y += 26;
        }
    }

    private void rebuildRows() {
        rows.clear();
        ModuleManager manager = NovaUtilsClient.getInstance().getModuleManager();
        String query = searchBar == null ? "" : searchBar.getText().toLowerCase();

        List<Module> source = query.isEmpty()
                ? manager.getModulesByCategory(selectedCategory)
                : manager.getModules().stream()
                    .filter(m -> m.getCategory() != Category.AI)
                    .filter(m -> m.getName().toLowerCase().contains(query))
                    .toList();

        int x = panelX + SIDEBAR_WIDTH;
        int y = panelY + HEADER_HEIGHT;
        int width = PANEL_WIDTH - SIDEBAR_WIDTH;

        for (Module module : source) {
            ModuleButtonWidget row = new ModuleButtonWidget(module);
            row.setBounds(x, y, width, ROW_HEIGHT);
            rows.add(row);
            y += ROW_HEIGHT + (row.expanded ? settingsHeight(module) : 0);
        }
    }

    private int settingsHeight(Module module) {
        return module.getSettings().size() * SETTING_ROW_HEIGHT + 6;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, Theme.BG_OVERLAY);

        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT, Theme.PANEL_BG);
        context.drawBorder(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, Theme.BORDER);

        // Header
        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + HEADER_HEIGHT, Theme.PANEL_BG_LIGHT);
        context.drawText(this.textRenderer, I18n.t("gui.title"), panelX + 10, panelY + 12, Theme.ACCENT, false);
        languageToggle.render(context, this.textRenderer, languageToggle.isHovered(mouseX, mouseY));

        // Sidebar
        context.fill(panelX, panelY + HEADER_HEIGHT, panelX + SIDEBAR_WIDTH, panelY + PANEL_HEIGHT, Theme.PANEL_BG_LIGHT);
        for (CategoryTabWidget tab : tabs) {
            tab.render(context, this.textRenderer, tab.category == selectedCategory, tab.isHovered(mouseX, mouseY));
        }

        // Module rows (clip to panel area manually by just not drawing past the bottom)
        int contentBottom = panelY + PANEL_HEIGHT - 4;
        int y = panelY + HEADER_HEIGHT - scrollOffset;
        for (ModuleButtonWidget row : rows) {
            row.setBounds(row.x, y, row.width, ROW_HEIGHT);
            if (y + ROW_HEIGHT > panelY + HEADER_HEIGHT && y < contentBottom) {
                row.render(context, this.textRenderer, row.isHovered(mouseX, mouseY));
                if (row.expanded) {
                    renderSettings(context, row, y + ROW_HEIGHT);
                }
            }
            y += ROW_HEIGHT + (row.expanded ? settingsHeight(row.module) : 0);
        }

        if (rows.isEmpty()) {
            context.drawText(this.textRenderer, I18n.t("gui.no_results"),
                    panelX + SIDEBAR_WIDTH + 14, panelY + HEADER_HEIGHT + 10, Theme.TEXT_SECONDARY, false);
        }

        context.drawText(this.textRenderer, I18n.t("gui.close_hint"),
                panelX + 10, panelY + PANEL_HEIGHT - 12, Theme.TEXT_DISABLED, false);

        searchBar.render(context, searchBar.asVanillaWidget().getX(), searchBar.asVanillaWidget().getY(),
                searchBar.asVanillaWidget().getWidth(), searchBar.asVanillaWidget().getHeight());

        super.render(context, mouseX, mouseY, delta);
    }

    private void renderSettings(DrawContext context, ModuleButtonWidget row, int startY) {
        int x = row.x + 20;
        int y = startY + 3;
        context.fill(row.x, startY, row.x + row.width, startY + settingsHeight(row.module) - 6, 0x20000000);

        for (Setting<?> setting : row.module.getSettings()) {
            String label = I18n.t(setting.getDisplayNameKey());
            if (setting instanceof BooleanSetting bs) {
                boolean on = bs.get();
                context.drawText(this.textRenderer, label, x, y, Theme.TEXT_SECONDARY, false);
                String valueText = on ? "ON" : "OFF";
                context.drawText(this.textRenderer, "[" + valueText + "]",
                        row.x + row.width - 50, y, on ? Theme.TOGGLE_ON : Theme.TOGGLE_OFF, false);
            } else if (setting instanceof IntSetting is) {
                context.drawText(this.textRenderer, label + ": " + is.get(), x, y, Theme.TEXT_SECONDARY, false);
                context.drawText(this.textRenderer, "[-]", row.x + row.width - 60, y, Theme.ACCENT, false);
                context.drawText(this.textRenderer, "[+]", row.x + row.width - 30, y, Theme.ACCENT, false);
            } else if (setting instanceof StringSetting ss) {
                context.drawText(this.textRenderer, label + ": " + ss.get(), x, y, Theme.TEXT_SECONDARY, false);
            }
            y += SETTING_ROW_HEIGHT;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            rebuildRows();
            return true;
        }

        if (languageToggle.isHovered(mouseX, mouseY)) {
            languageToggle.click();
            this.clearAndInit();
            return true;
        }

        for (CategoryTabWidget tab : tabs) {
            if (tab.isHovered(mouseX, mouseY)) {
                selectedCategory = tab.category;
                scrollOffset = 0;
                rebuildRows();
                return true;
            }
        }

        for (ModuleButtonWidget row : rows) {
            if (!row.isHovered(mouseX, mouseY)) continue;

            if (row.isToggleHovered(mouseX, mouseY)) {
                row.module.toggle();
                return true;
            }

            if (handleSettingsClick(row, mouseX, mouseY)) {
                return true;
            }

            if (!row.module.getSettings().isEmpty()) {
                row.expanded = !row.expanded;
            }
            return true;
        }

        return false;
    }

    private boolean handleSettingsClick(ModuleButtonWidget row, double mouseX, double mouseY) {
        if (!row.expanded) return false;
        int y = row.y + ROW_HEIGHT + 3;

        for (Setting<?> setting : row.module.getSettings()) {
            boolean inRow = mouseY >= y && mouseY < y + SETTING_ROW_HEIGHT;
            if (inRow) {
                if (setting instanceof BooleanSetting bs) {
                    int bx = row.x + row.width - 50;
                    if (mouseX >= bx - 4 && mouseX < row.x + row.width - 4) {
                        bs.toggle();
                        return true;
                    }
                } else if (setting instanceof IntSetting is) {
                    int minusX = row.x + row.width - 60;
                    int plusX = row.x + row.width - 30;
                    if (mouseX >= minusX && mouseX < minusX + 16) {
                        is.set(is.get() - 1);
                        return true;
                    }
                    if (mouseX >= plusX && mouseX < plusX + 16) {
                        is.set(is.get() + 1);
                        return true;
                    }
                }
            }
            y += SETTING_ROW_HEIGHT;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollOffset = Math.max(0, scrollOffset - (int) (verticalAmount * 14));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchBar != null && searchBar.asVanillaWidget().isFocused()) {
            boolean handled = super.keyPressed(keyCode, scanCode, modifiers);
            rebuildRows();
            return handled;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        boolean handled = super.charTyped(chr, modifiers);
        rebuildRows();
        return handled;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
