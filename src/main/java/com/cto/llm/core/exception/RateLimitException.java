package com.cto.llm.core.exception;

public class RateLimitException extends ModelException {
    
    private final long retryAfterMillis;
    
    public RateLimitException(String modelName, String message, long retryAfterMillis) {
        super(modelName, message);
        this.retryAfterMillis = retryAfterMillis;
    }
    
    public long getRetryAfterMillis() {
        return retryAfterMillis;
    }
}
