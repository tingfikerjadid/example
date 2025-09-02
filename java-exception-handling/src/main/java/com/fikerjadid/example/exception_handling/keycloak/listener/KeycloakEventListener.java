package com.fikerjadid.example.exception_handling.keycloak.listener;

import com.fikerjadid.example.exception_handling.keycloak.event.KeycloakUserCreatedEvent;
import com.fikerjadid.example.exception_handling.keycloak.service.KeycloakService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@RequiredArgsConstructor
public class KeycloakEventListener {

    private KeycloakService keycloakService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK)
    public void onKeycloakUserCreated(KeycloakUserCreatedEvent event) {
        keycloakService.rollback(event.getUsername());
    }
}
