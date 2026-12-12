package com.novautils.ai;

import com.novautils.NovaUtilsClient;
import com.novautils.ai.agent.AgentController;
import com.novautils.ai.chat.ChatClient;
import com.novautils.ai.finder.BlockFinderEngine;
import com.novautils.gui.theme.Theme;
import com.novautils.lang.I18n;
import com.novautils.module.impl.ai.AiAgentGateModule;
import com.novautils.module.impl.ai.AiChatGateModule;
import com.novautils.module.impl.ai.AiFinderGateModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

/**
 * The Minus-key AI panel: a 3-mode switcher (Chat AI / Block-Ore Finder /
 * Simple Agent). Each tab only appears if its matching gate module
 * (toggleable from the ClickGUI, under the "AI" category) is enabled.
 */
public class AiScreen extends Screen {

    private static final int PANEL_WIDTH = 460;
    private static final int PANEL_HEIGHT = 300;
    private static final int TAB_HEIGHT = 26;

    private int panelX, panelY;
    private AiMode mode = AiMode.CHAT;

    private TextFieldWidget inputField;

    private final List<String> chatLines = new ArrayList<>();
    private boolean waitingForResponse = false;

    private String lastAgentMessage = "";

    public AiScreen() {
        super(Text.literal(I18n.t("ai.title")));
    }

    @Override
    protected void init() {
        panelX = (this.width - PANEL_WIDTH) / 2;
        panelY = (this.height - PANEL_HEIGHT) / 2;

        if (!isTabEnabled(mode)) {
            mode = firstEnabledTab();
        }

        inputField = new TextFieldWidget(this.textRenderer,
                panelX + 12, panelY + PANEL_HEIGHT - 28, PANEL_WIDTH - 24 - 60, 18, Text.literal(""));
        inputField.setMaxLength(256);
        applyPlaceholder();
        this.addDrawableChild(inputField);
        this.setInitialFocus(inputField);
    }

    private AiMode firstEnabledTab() {
        if (isTabEnabled(AiMode.CHAT)) return AiMode.CHAT;
        if (isTabEnabled(AiMode.FINDER)) return AiMode.FINDER;
        if (isTabEnabled(AiMode.AGENT)) return AiMode.AGENT;
        return AiMode.CHAT;
    }

    private boolean isTabEnabled(AiMode m) {
        var manager = NovaUtilsClient.getInstance().getModuleManager();
        return switch (m) {
            case CHAT -> manager.getByClass(AiChatGateModule.class).isEnabled();
            case FINDER -> manager.getByClass(AiFinderGateModule.class).isEnabled();
            case AGENT -> manager.getByClass(AiAgentGateModule.class).isEnabled();
        };
    }

    private void applyPlaceholder() {
        String key = switch (mode) {
            case CHAT -> "ai.chat.placeholder";
            case FINDER -> "ai.finder.placeholder";
            case AGENT -> "ai.agent.task_placeholder";
        };
        inputField.setPlaceholder(Text.literal(I18n.t(key)).formatted(net.minecraft.util.Formatting.DARK_GRAY));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, Theme.BG_OVERLAY);
        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT, Theme.PANEL_BG);
        context.drawBorder(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, Theme.BORDER);

        context.drawText(this.textRenderer, I18n.t("ai.title"), panelX + 10, panelY + 8, Theme.ACCENT, false);

        renderTabs(context, mouseX, mouseY);
        renderBody(context);

        context.drawText(this.textRenderer, I18n.t("ai.close_hint"),
                panelX + 10, panelY + PANEL_HEIGHT - 12, Theme.TEXT_DISABLED, false);

        super.render(context, mouseX, mouseY, delta);

        int sendX = panelX + PANEL_WIDTH - 54;
        int sendY = panelY + PANEL_HEIGHT - 28;
        boolean hoveredSend = mouseX >= sendX && mouseX < sendX + 44 && mouseY >= sendY && mouseY < sendY + 18;
        context.fill(sendX, sendY, sendX + 44, sendY + 18, hoveredSend ? Theme.ROW_BG_HOVER : Theme.PANEL_BG_LIGHT);
        context.drawBorder(sendX, sendY, 44, 18, Theme.BORDER);
        String sendLabel = switch (mode) {
            case CHAT -> I18n.t("ai.chat.send");
            case FINDER -> I18n.t("ai.finder.start");
            case AGENT -> I18n.t("ai.agent.start");
        };
        context.drawText(this.textRenderer, sendLabel, sendX + 6, sendY + 5, Theme.ACCENT, false);
    }

    private void renderTabs(DrawContext context, int mouseX, int mouseY) {
        int x = panelX;
        int y = panelY + 24;
        int tabWidth = PANEL_WIDTH / 3;

        AiMode[] modes = {AiMode.CHAT, AiMode.FINDER, AiMode.AGENT};
        String[] keys = {"ai.mode.chat", "ai.mode.finder", "ai.mode.agent"};

        for (int i = 0; i < modes.length; i++) {
            if (!isTabEnabled(modes[i])) continue;
            int tx = x + i * tabWidth;
            boolean selected = mode == modes[i];
            boolean hovered = mouseX >= tx && mouseX < tx + tabWidth && mouseY >= y && mouseY < y + TAB_HEIGHT;
            context.fill(tx, y, tx + tabWidth, y + TAB_HEIGHT, selected ? Theme.ROW_BG_ACTIVE : (hovered ? Theme.ROW_BG_HOVER : Theme.PANEL_BG_LIGHT));
            context.drawText(this.textRenderer, I18n.t(keys[i]), tx + 8, y + 9,
                    selected ? Theme.TEXT_PRIMARY : Theme.TEXT_SECONDARY, false);
        }
    }

    private void renderBody(DrawContext context) {
        int x = panelX + 12;
        int y = panelY + 24 + TAB_HEIGHT + 10;
        int maxWidth = PANEL_WIDTH - 24;

        switch (mode) {
            case CHAT -> {
                if (!ChatClient.getInstance().isConfigured()) {
                    drawWrapped(context, I18n.t("ai.chat.no_endpoint"), x, y, maxWidth, Theme.TEXT_SECONDARY);
                    return;
                }
                int lineY = y;
                int maxLines = (PANEL_HEIGHT - 24 - TAB_HEIGHT - 10 - 40) / 11;
                int start = Math.max(0, chatLines.size() - maxLines);
                for (int i = start; i < chatLines.size(); i++) {
                    context.drawText(this.textRenderer, chatLines.get(i), x, lineY, Theme.TEXT_PRIMARY, false);
                    lineY += 11;
                }
                if (waitingForResponse) {
                    context.drawText(this.textRenderer, I18n.t("ai.chat.thinking"), x, lineY, Theme.TEXT_SECONDARY, false);
                }
            }
            case FINDER -> {
                var engine = BlockFinderEngine.getInstance();
                if (!engine.isActive()) {
                    drawWrapped(context, I18n.t("ai.finder.none_yet"), x, y, maxWidth, Theme.TEXT_SECONDARY);
                } else {
                    context.drawText(this.textRenderer,
                            I18n.t("ai.finder.found") + ": " + engine.getMatchCount(), x, y, Theme.TEXT_PRIMARY, false);
                    BlockPos nearest = engine.getNearest();
                    if (nearest != null && this.client != null && this.client.player != null) {
                        double dist = Math.sqrt(nearest.getSquaredDistance(this.client.player.getBlockPos()));
                        String guidance = I18n.t("ai.finder.guidance_prefix") + " ~" + (int) dist + " "
                                + I18n.t("ai.finder.blocks_away");
                        context.drawText(this.textRenderer, guidance, x, y + 12, Theme.ACCENT, false);
                    }
                    String stopLabel = "[" + I18n.t("ai.finder.stop") + "]";
                    context.drawText(this.textRenderer, stopLabel, x, y + 28, Theme.TEXT_SECONDARY, false);
                }
            }
            case AGENT -> {
                drawWrapped(context, lastAgentMessage.isEmpty() ? I18n.t("ai.agent.singleplayer_only") : lastAgentMessage,
                        x, y, maxWidth, Theme.TEXT_SECONDARY);
                if (AgentController.getInstance().isActive()) {
                    context.drawText(this.textRenderer, "[" + I18n.t("ai.agent.stop") + "]", x, y + 24, Theme.ACCENT, false);
                }
            }
        }
    }

    private void drawWrapped(DrawContext context, String text, int x, int y, int maxWidth, int color) {
        List<net.minecraft.text.OrderedText> lines = this.textRenderer.wrapLines(Text.literal(text), maxWidth);
        int lineY = y;
        for (var line : lines) {
            context.drawText(this.textRenderer, line, x, lineY, color, false);
            lineY += 11;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;

        int y = panelY + 24;
        int tabWidth = PANEL_WIDTH / 3;
        AiMode[] modes = {AiMode.CHAT, AiMode.FINDER, AiMode.AGENT};
        for (int i = 0; i < modes.length; i++) {
            if (!isTabEnabled(modes[i])) continue;
            int tx = panelX + i * tabWidth;
            if (mouseX >= tx && mouseX < tx + tabWidth && mouseY >= y && mouseY < y + TAB_HEIGHT) {
                mode = modes[i];
                applyPlaceholder();
                return true;
            }
        }

        int sendX = panelX + PANEL_WIDTH - 54;
        int sendY = panelY + PANEL_HEIGHT - 28;
        if (mouseX >= sendX && mouseX < sendX + 44 && mouseY >= sendY && mouseY < sendY + 18) {
            submit();
            return true;
        }

        // Finder/Agent "stop" text click zones
        int x = panelX + 12;
        int bodyY = panelY + 24 + TAB_HEIGHT + 10;
        if (mode == AiMode.FINDER && BlockFinderEngine.getInstance().isActive()) {
            if (mouseY >= bodyY + 28 && mouseY < bodyY + 40 && mouseX >= x && mouseX < x + 60) {
                BlockFinderEngine.getInstance().stop();
                return true;
            }
        }
        if (mode == AiMode.AGENT && AgentController.getInstance().isActive()) {
            if (mouseY >= bodyY + 24 && mouseY < bodyY + 36 && mouseX >= x && mouseX < x + 60) {
                AgentController.getInstance().stop();
                lastAgentMessage = I18n.t("ai.agent.stopped");
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER) {
            submit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void submit() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;
        inputField.setText("");

        switch (mode) {
            case CHAT -> {
                if (!ChatClient.getInstance().isConfigured()) return;
                chatLines.add("> " + text);
                waitingForResponse = true;
                ChatClient.getInstance().send(text,
                        result -> {
                            waitingForResponse = false;
                            chatLines.add(result);
                        },
                        error -> {
                            waitingForResponse = false;
                            chatLines.add(I18n.t("ai.chat.error") + " (" + error + ")");
                        });
            }
            case FINDER -> BlockFinderEngine.getInstance().start(text, 32);
            case AGENT -> lastAgentMessage = AgentController.getInstance().handleCommand(text);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
