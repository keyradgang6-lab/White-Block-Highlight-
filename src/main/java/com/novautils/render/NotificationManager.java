package com.novautils.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

/**
 * Small toast-notification queue rendered in the top-right corner of the
 * screen (used by Ore ESP / the AI Finder when something matching the
 * current search is spotted).
 */
public final class NotificationManager {

    private static final int VISIBLE_MS = 3500;
    private static final int MAX_VISIBLE = 5;

    private record Toast(String text, long createdAt) {}

    private static final Deque<Toast> ACTIVE = new ArrayDeque<>();

    private NotificationManager() {}

    public static void push(String text) {
        // Avoid spamming the exact same message back-to-back.
        if (!ACTIVE.isEmpty() && ACTIVE.peekLast().text.equals(text)) return;
        ACTIVE.addLast(new Toast(text, System.currentTimeMillis()));
        while (ACTIVE.size() > MAX_VISIBLE) {
            ACTIVE.pollFirst();
        }
    }

    public static void render(DrawContext context) {
        long now = System.currentTimeMillis();
        Iterator<Toast> it = ACTIVE.iterator();
        List<Toast> toRemove = new ArrayList<>();
        while (it.hasNext()) {
            Toast t = it.next();
            if (now - t.createdAt > VISIBLE_MS) {
                toRemove.add(t);
            }
        }
        ACTIVE.removeAll(toRemove);

        MinecraftClient client = MinecraftClient.getInstance();
        int screenWidth = client.getWindow().getScaledWidth();

        int y = 6;
        for (Toast t : ACTIVE) {
            long age = now - t.createdAt;
            float alpha = age > VISIBLE_MS - 500 ? Math.max(0f, (VISIBLE_MS - age) / 500f) : 1f;
            int argb = ((int) (alpha * 255) << 24) | 0xFFFFFF;

            int textWidth = client.textRenderer.getWidth(t.text);
            int boxWidth = textWidth + 14;
            int x = screenWidth - boxWidth - 6;

            int bgAlpha = (int) (alpha * 170) << 24;
            context.fill(x, y, x + boxWidth, y + 16, bgAlpha | 0x101014);
            context.fill(x, y, x + 3, y + 16, ((int) (alpha * 255) << 24) | 0x5A8CFF);
            context.drawText(client.textRenderer, t.text, x + 8, y + 4, argb, false);

            y += 20;
        }
    }
}
