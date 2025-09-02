package com.fikerjadid.example.exception_handling.user.exception;

public class UsernameDuplicatedException extends UserRegistrationException {

    public UsernameDuplicatedException(String username, Throwable cause) {
        super("Username is already taken: " + username, cause, "USERNAME_DUPLICATED",
            "error.username.duplicated", username);
    }
}
