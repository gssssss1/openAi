package com.cto.llm.core.function;

import java.util.List;

public interface FunctionSignature {

    String getName();

    String getDescription();

    List<FunctionParameter> getParameters();

    String getReturnType();
}
