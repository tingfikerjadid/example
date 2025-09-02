package com.fikerjadid.example.exception_handling.exception;

import lombok.Getter;

/**
 * Base class for all exceptions related to external service interactions. We want it to be a
 * checked exception to force the caller to handle it.
 */
@Getter
public abstract class ExternalServiceException extends NestedCheckedException {

    private final String serviceName;

    public ExternalServiceException(String serviceName, String msg) {
        super(String.format("Error in service %s: %s", serviceName, msg));
        this.serviceName = serviceName;
    }

    public ExternalServiceException(String serviceName, String msg, Throwable cause) {
        super(String.format("Error in service %s: %s", serviceName, cause));
        this.serviceName = serviceName;
    }

}
