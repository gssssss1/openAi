package com.cto.llm.core.model.request;

public interface Instruction {

    InstructionType getType();

    Object getPayload();
}
