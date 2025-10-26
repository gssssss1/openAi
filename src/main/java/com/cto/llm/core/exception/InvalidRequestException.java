package com.cto.llm.core.exception;

public class InvalidRequestException extends ModelException {

    public InvalidRequestException(String modelName, String message) {
        super(modelName, message);
    }

    public InvalidRequestException(String modelName, String message, Throwable cause) {
        super(modelName, message, cause);
    }
}
