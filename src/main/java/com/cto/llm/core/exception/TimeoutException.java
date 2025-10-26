package com.cto.llm.core.exception;

public class TimeoutException extends ModelException {
    
    private final long timeoutMillis;
    
    public TimeoutException(String modelName, String message, long timeoutMillis) {
        super(modelName, message);
        this.timeoutMillis = timeoutMillis;
    }
    
    public long getTimeoutMillis() {
        return timeoutMillis;
    }
}
