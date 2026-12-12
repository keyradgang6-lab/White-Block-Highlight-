package com.novautils.module.impl.player;

import com.novautils.module.Category;
import com.novautils.module.Module;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.text.Text;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Prefixes incoming chat/system messages with a local HH:mm timestamp.
 * Registered once; the callback itself checks isEnabled() so toggling the
 * module on/off works without re-registering anything.
 */
public class ChatTimestampModule extends Module {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public ChatTimestampModule() {
        super("chattimestamp", "module.chattimestamp.name", "module.chattimestamp.desc", Category.PLAYER);

        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
            if (!isEnabled() || overlay) return message;
            return prefixed(message);
        });
        ClientReceiveMessageEvents.MODIFY_SYSTEM.register((message) -> {
            if (!isEnabled()) return message;
            return prefixed(message);
        });
    }

    private Text prefixed(Text message) {
        String stamp = "[" + LocalTime.now().format(FORMAT) + "] ";
        return Text.literal(stamp).formatted(net.minecraft.util.Formatting.GRAY).append(message);
    }
}
