package com.fikerjadid.example.exception_handling.tms.service;

import com.fikerjadid.example.exception_handling.event.CustomEventPublisher;
import com.fikerjadid.example.exception_handling.mock.keycloak.MockKeycloakNetworkException;
import com.fikerjadid.example.exception_handling.mock.tms.MockTmsServer;
import com.fikerjadid.example.exception_handling.tms.event.TerminalRegisteredEvent;
import com.fikerjadid.example.exception_handling.tms.exception.TmsTerminalRegistrationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TmsService {

    private final MockTmsServer mockTmsServer;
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
    public void registerTerminal(int terminalId)
        throws TmsTerminalRegistrationException {
        try {
            mockTmsServer.registerTerminal(terminalId);
            eventPublisher.publishCustomEvent(new TerminalRegisteredEvent(this, terminalId));
            log.info("Terminal registered successfully with terminal ID: {}", terminalId);
        } catch (MockKeycloakNetworkException e) {
            log.warn("Network issue when registering terminal ID: {}. Retrying...", terminalId, e);
            throw e; // Trigger retry
        } catch (Exception e) {
            log.error("Failed to register terminal ID: {}", terminalId, e);
            throw new TmsTerminalRegistrationException(
                "Failed to register terminal with terminalId: " + terminalId, e);
        }
    }

    public void rollback(int terminalId) {
        log.info("Rolling back terminal registration for terminal ID: {}", terminalId);
        // Implement rollback logic if needed}
    }

}
