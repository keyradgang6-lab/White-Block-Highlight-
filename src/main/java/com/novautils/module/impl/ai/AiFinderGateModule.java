package com.novautils.module.impl.ai;

import com.novautils.module.Category;
import com.novautils.module.Module;

public class AiFinderGateModule extends Module {
    public AiFinderGateModule() {
        super("ai_finder_gate", "module.aifindergate.name", "module.aifindergate.desc", Category.AI);
        setEnabled(true); // on by default so the Minus-key AI panel works out of the box
    }
}
