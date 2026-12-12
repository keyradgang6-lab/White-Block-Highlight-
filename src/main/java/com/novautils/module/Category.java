package com.novautils.module;

import com.novautils.lang.I18n;

public enum Category {
    MOVEMENT("category.movement"),
    RENDER("category.render"),
    PLAYER("category.player"),
    WORLD("category.world"),
    MISC("category.misc"),
    AI("category.ai");

    private final String langKey;

    Category(String langKey) {
        this.langKey = langKey;
    }

    public String displayName() {
        return I18n.t(langKey);
    }
}
