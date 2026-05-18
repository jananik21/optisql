package com.optisql.exception;

public class AiOptimizationException extends BusinessException {

    public AiOptimizationException(String message) {
        super(message);
    }

    public AiOptimizationException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }
}
