package com.fikerjadid.example.exception_handling.keycloak.service;

import com.fikerjadid.example.exception_handling.event.CustomEventPublisher;
import com.fikerjadid.example.exception_handling.keycloak.event.KeycloakUserCreatedEvent;
import com.fikerjadid.example.exception_handling.keycloak.exception.KeycloakDuplicatedUserException;
import com.fikerjadid.example.exception_handling.mock.keycloak.MockKeycloakDuplicatedUserException;
import com.fikerjadid.example.exception_handling.mock.keycloak.MockKeycloakNetworkException;
import com.fikerjadid.example.exception_handling.mock.keycloak.MockKeycloakServer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeycloakService {

    private final MockKeycloakServer keycloakServer;
    private final CustomEventPublisher eventPublisher;

    /**
     * Creates user in Keycloak with retry mechanism for network failures. Try to be resilient
     * against transient network issues. We need be careful to handle idempotency here.
     */
    @Retryable(
        retryFor = {MockKeycloakNetworkException.class},
        maxAttempts = 5,
        backoff = @Backoff(
            delay = 1000,           // 1 second initial delay
            multiplier = 2.0,       // Double the delay each retry
            maxDelay = 5000         // Maximum 5 seconds delay
        )
    )
    public void createUserInKeycloak(String username, String password)
        throws KeycloakDuplicatedUserException {

        log.debug("Attempting to create user in Keycloak: {}", username);

        try {
            // Create user (may throw MockKeycloakDuplicatedUserException)
            keycloakServer.createUser(username, password);
            eventPublisher.publishCustomEvent(new KeycloakUserCreatedEvent(this, username));
            log.info("Successfully created user in Keycloak: {}", username);

        } catch (MockKeycloakDuplicatedUserException e) {
            log.warn("User already exists in Keycloak: {}", username);
            throw new KeycloakDuplicatedUserException(
                String.format("User '%s' already exists in Keycloak", username), e);
        } catch (MockKeycloakNetworkException e) {
            log.warn("Network error connecting to Keycloak (attempt will be retried): {}",
                e.getMessage());
            throw e; // This will trigger retry
        }
    }

    public void rollback(String username) {
        log.info("Rolling back user creation in Keycloak for username: {}", username);
        // Implement rollback logic if needed
    }

}
