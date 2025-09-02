package com.fikerjadid.example.exception_handling.exception;

public class EntityNotFoundException extends BusinessException {

    private static final String ERROR_CODE = "ENTITY_NOT_FOUND";

    public EntityNotFoundException(String entityName, String identifier, String messageKey,
        Object... messageArgs) {
        super(
            String.format("%s with identifier '%s' not found", entityName, identifier),
            null,
            ERROR_CODE,
            messageKey, messageArgs
        );
    }
}
