package com.novautils.module.impl.ai;

import com.novautils.module.Category;
import com.novautils.module.Module;

public class AiAgentGateModule extends Module {
    public AiAgentGateModule() {
        super("ai_agent_gate", "module.aiagentgate.name", "module.aiagentgate.desc", Category.AI);
        setEnabled(true); // on by default so the Minus-key AI panel works out of the box
    }
}
