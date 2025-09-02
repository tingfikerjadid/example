package com.fikerjadid.example.exception_handling.event;

import org.springframework.context.ApplicationEvent;

public abstract class CustomEvent extends ApplicationEvent {

    public CustomEvent(Object source) {
        super(source);
    }
}
