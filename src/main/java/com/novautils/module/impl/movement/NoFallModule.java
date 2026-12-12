package com.novautils.module.impl.movement;

import com.novautils.module.Category;
import com.novautils.module.Module;

/**
 * Removes fall damage. For fairness/scope reasons this is intentionally
 * restricted (see FallDamageMixin) to:
 *  - Creative/Spectator game modes, where vanilla already removes fall damage
 *    for the host anyway, and
 *  - Worlds you are hosting yourself (singleplayer, or singleplayer opened
 *    to LAN).
 * It never does anything on a remote dedicated server, because this mod
 * only loads in your own client JVM - there is nothing server-side for it
 * to patch on a server you don't own/host.
 */
public class NoFallModule extends Module {

    public NoFallModule() {
        super("nofall", "module.nofall.name", "module.nofall.desc", Category.MOVEMENT);
    }
}
