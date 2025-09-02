package com.fikerjadid.example.exception_handling.mock.keycloak;

public class MockKeycloakDuplicatedUserException extends RuntimeException {

    public MockKeycloakDuplicatedUserException(String message) {
        super(message);
    }
}
