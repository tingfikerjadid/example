package com.fikerjadid.example.exception_handling.keycloak.exception;

import com.fikerjadid.example.exception_handling.exception.ExternalServiceException;

/**
 * Exception class for errors related to Keycloak operations. Simple checked exception that will be
 * translated to business exceptions in the service layer.
 */
public class KeycloakDuplicatedUserException extends ExternalServiceException {

    private static final String SERVICE_NAME = "Keycloak";

    public KeycloakDuplicatedUserException(String message) {
        super(SERVICE_NAME, message);
    }

    public KeycloakDuplicatedUserException(String message, Throwable cause) {
        super(SERVICE_NAME, message, cause);
    }
}
