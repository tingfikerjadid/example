package com.fikerjadid.example.exception_handling.keycloak.exception;

import com.fikerjadid.example.exception_handling.exception.ExternalServiceException;

/**
 * Exception thrown when Keycloak network operations fail. This represents network connectivity
 * issues, timeouts, or other infrastructure problems.
 */
public class KeycloakNetworkException extends ExternalServiceException {

    private static final String SERVICE_NAME = "Keycloak";

    public KeycloakNetworkException(String message) {
        super(SERVICE_NAME, message);
    }

    public KeycloakNetworkException(String message, Throwable cause) {
        super(SERVICE_NAME, message, cause);
    }
}