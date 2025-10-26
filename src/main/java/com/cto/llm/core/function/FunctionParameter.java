package com.cto.llm.core.function;

public interface FunctionParameter {

    String getName();

    Class<?> getType();

    boolean isRequired();

    Object getDefaultValue();

    String getDescription();
}
