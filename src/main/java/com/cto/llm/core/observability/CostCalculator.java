package com.cto.llm.core.observability;

import com.cto.llm.core.result.ResultMetadata;

public interface CostCalculator {

    double calculate(ResultMetadata metadata);

    double getPromptCostPerToken();

    double getCompletionCostPerToken();

    String getCurrency();

    String getModelName();
}

