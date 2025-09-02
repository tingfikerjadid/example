package com.fikerjadid.example.exception_handling.user.event;

import com.fikerjadid.example.exception_handling.event.CustomEvent;
import lombok.Getter;

@Getter
public class UserCreatedEvent extends CustomEvent {

    private final String username;

    public UserCreatedEvent(Object source, String username) {
        super(source);
        this.username = username;
    }
}
