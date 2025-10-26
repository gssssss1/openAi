package com.cto.llm.core.retry;

public enum RetryPolicy {
    NONE,
    FIXED_INTERVAL,
    EXPONENTIAL_BACKOFF,
    CUSTOM
}
