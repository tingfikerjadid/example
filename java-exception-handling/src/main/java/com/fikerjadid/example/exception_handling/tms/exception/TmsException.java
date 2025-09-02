package com.fikerjadid.example.exception_handling.tms.exception;

import com.fikerjadid.example.exception_handling.exception.ExternalServiceException;

/**
 * Exception class for errors related to Keycloak operations. Simple checked exception that will be
 * translated to business exceptions in the service layer.
 */
public class TmsException extends ExternalServiceException {

    private static final String SERVICE_NAME = "Keycloak";

    public TmsException(String message) {
        super(SERVICE_NAME, message);
    }

    public TmsException(String message, Throwable cause) {
        super(SERVICE_NAME, message, cause);
    }
}
