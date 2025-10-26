package com.cto.llm.core.result;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

public interface ResultMetadata {

    Long getPromptTokens();

    Long getCompletionTokens();

    Long getTotalTokens();

    Duration getDuration();

    String getModelVersion();

    Optional<TokenUsage> getTokenUsage();

    Map<String, Object> getAdditionalMetadata();
}

