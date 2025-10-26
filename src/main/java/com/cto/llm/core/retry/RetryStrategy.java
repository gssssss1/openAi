package com.cto.llm.core.retry;

import java.time.Duration;

import com.cto.llm.core.exception.ModelException;
import com.cto.llm.core.model.request.ModelRequest;

public interface RetryStrategy {

    boolean shouldRetry(ModelRequest request, ModelException exception, int attempt);

    Duration getNextDelay(int attempt);

    int getMaxAttempts();

    RetryPolicy getPolicy();
}

