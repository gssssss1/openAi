package com.cto.llm.core.function;

import java.util.Map;

public interface FunctionCall {

    FunctionSignature getSignature();

    Map<String, Object> getArguments();

    String getInvocationId();
}

