package com.fikerjadid.example.exception_handling.exception;

import lombok.Getter;

/**
 * Base class for all application-specific exceptions.
 */
@Getter
public abstract class ApplicationException extends NestedRuntimeException {

    /**
     * A specific error code representing the type of error.
     */
    private final String errorCode;
    /**
     * A key for looking up localized error messages.
     */
    private final String messageKey;
    /**
     * Arguments to be used in the localized error message.
     */
    private final Object[] messageArgs;

    public ApplicationException(String msg) {
        super(msg);
        this.errorCode = null;
        this.messageKey = null;
        this.messageArgs = null;
    }

    public ApplicationException(String msg, Throwable cause) {
        super(msg, cause);
        this.errorCode = null;
        this.messageKey = null;
        this.messageArgs = null;
    }

    public ApplicationException(String msg, String errorCode, String messageKey,
        Object... messageArgs) {
        super(msg);
        this.errorCode = errorCode;
        this.messageKey = messageKey;
        this.messageArgs = messageArgs;
    }

    public ApplicationException(String msg, Throwable cause, String errorCode, String messageKey,
        Object... messageArgs) {
        super(msg, cause);
        this.errorCode = errorCode;
        this.messageKey = messageKey;
        this.messageArgs = messageArgs;
    }

}
