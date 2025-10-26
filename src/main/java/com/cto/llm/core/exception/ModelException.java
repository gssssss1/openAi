package com.cto.llm.core.exception;

public abstract class ModelException extends RuntimeException {
    
    private final String modelName;
    
    public ModelException(String modelName, String message) {
        super(message);
        this.modelName = modelName;
    }
    
    public ModelException(String modelName, String message, Throwable cause) {
        super(message, cause);
        this.modelName = modelName;
    }
    
    public String getModelName() {
        return modelName;
    }
}
