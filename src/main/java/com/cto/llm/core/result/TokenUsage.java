package com.cto.llm.core.result;

public interface TokenUsage {

    int getPromptTokens();

    int getCompletionTokens();

    default int getTotalTokens() {
        return getPromptTokens() + getCompletionTokens();
    }
}
