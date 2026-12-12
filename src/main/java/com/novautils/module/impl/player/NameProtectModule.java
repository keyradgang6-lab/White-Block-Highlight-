package com.novautils.module.impl.player;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * Replaces your own username with "Player" inside chat/system messages so
 * screenshots/clips don't reveal it. Scope note: this covers chat text
 * only (not the nameplate above your head or the tab list), to keep the
 * implementation small and reliable.
 */
public class NameProtectModule extends Module {

    private static final String REPLACEMENT = "Player";

    public NameProtectModule() {
        super("nameprotect", "module.nameprotect.name", "module.nameprotect.desc", Category.PLAYER);

        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
            if (!isEnabled()) return message;
            return redact(message);
        });
        ClientReceiveMessageEvents.MODIFY_SYSTEM.register((message) -> {
            if (!isEnabled()) return message;
            return redact(message);
        });
    }

    private Text redact(Text message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getSession() == null) return message;
        String myName = client.getSession().getUsername();
        if (myName == null || myName.isEmpty()) return message;

        String plain = message.getString();
        if (!plain.contains(myName)) return message;
        return Text.literal(plain.replace(myName, REPLACEMENT));
    }
}
