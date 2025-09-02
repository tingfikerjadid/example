package com.fikerjadid.example.exception_handling.user.exception;

import com.fikerjadid.example.exception_handling.exception.BusinessException;

public abstract class UserRegistrationException extends BusinessException {


    public UserRegistrationException(String msg, Throwable cause, String errorCode,
        String messageKey,
        Object... messageArgs) {
        super(msg, cause, errorCode, messageKey, messageArgs);
    }
}
