package com.fikerjadid.example.exception_handling.user.exception;

import com.fikerjadid.example.exception_handling.exception.EntityNotFoundException;

public class UserNotFoundException extends EntityNotFoundException {

    private static final String DEFAULT_MESSAGE_KEY = "error.user.not.found";
    private static final String DEFAULT_IDENTIFIER = "User";

    public UserNotFoundException(String userId, Object... messageArgs) {
        super(
            DEFAULT_IDENTIFIER,
            userId,
            DEFAULT_MESSAGE_KEY,
            messageArgs
        );
    }
}
