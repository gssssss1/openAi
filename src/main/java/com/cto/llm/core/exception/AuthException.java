package com.cto.llm.core.exception;

public class AuthException extends ModelException {
    
    public AuthException(String modelName, String message) {
        super(modelName, message);
    }
    
    public AuthException(String modelName, String message, Throwable cause) {
        super(modelName, message, cause);
    }
}
