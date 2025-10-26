package com.cto.llm.core.function;

public interface Tool {

    String getName();

    String getDescription();

    FunctionCall getFunction();
}
