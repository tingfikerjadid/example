package com.fikerjadid.example.exception_handling.exception;

/**
 * Base class for all business-related exceptions.
 */
public abstract class BusinessException extends ApplicationException {

    public BusinessException(String msg, Throwable cause, String errorCode, String messageKey,
        Object... messageArgs) {
        super(msg, cause, errorCode, messageKey, messageArgs);
    }
}
