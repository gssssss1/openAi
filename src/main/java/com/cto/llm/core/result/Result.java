package com.cto.llm.core.result;

import java.util.List;
import java.util.Optional;

public interface Result {

    Object getOutput();

    GenerationInfo getGenerationInfo();

    ResultType getResultType();

    Optional<List<ResultContent>> getContents();
}

