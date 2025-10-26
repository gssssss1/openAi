package com.cto.llm.core.model.request;

import com.cto.llm.core.options.ModelOptions;

public interface ModelRequest {

    Instruction getInstruction();

    ModelOptions getOptions();
}
