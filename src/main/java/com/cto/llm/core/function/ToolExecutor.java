package com.cto.llm.core.function;

import java.util.List;

public interface ToolExecutor {

    Object execute(FunctionCall call);

    Object executeChain(List<FunctionCall> calls);

    void registerTool(Tool tool);

    void unregisterTool(String toolName);

    List<Tool> getAvailableTools();
}

