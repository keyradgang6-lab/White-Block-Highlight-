package com.novautils.module.impl.ai;

import com.novautils.module.Category;
import com.novautils.module.Module;

public class AiChatGateModule extends Module {
    public AiChatGateModule() {
        super("ai_chat_gate", "module.aichatgate.name", "module.aichatgate.desc", Category.AI);
        setEnabled(true); // on by default so the Minus-key AI panel works out of the box
    }
}
