package com.fikerjadid.example.exception_handling.tms.exception;

import com.fikerjadid.example.exception_handling.exception.ExternalServiceException;

/**
 * Exception thrown when Keycloak network operations fail. This represents network connectivity
 * issues, timeouts, or other infrastructure problems.
 */
public class TmsNetworkException extends ExternalServiceException {

    private static final String SERVICE_NAME = "Keycloak";

    public TmsNetworkException(String message) {
        super(SERVICE_NAME, message);
    }

    public TmsNetworkException(String message, Throwable cause) {
        super(SERVICE_NAME, message, cause);
    }
}