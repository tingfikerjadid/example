package com.fikerjadid.example.exception_handling.keycloak.event;

import com.fikerjadid.example.exception_handling.event.CustomEvent;
import lombok.Getter;

@Getter
public class KeycloakUserCreatedEvent extends CustomEvent {

    private final String username;

    public KeycloakUserCreatedEvent(Object source, String username) {
        super(source);
        this.username = username;
    }
}
