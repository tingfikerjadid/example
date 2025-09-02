package com.fikerjadid.example.exception_handling.tms.event;

import com.fikerjadid.example.exception_handling.event.CustomEvent;
import lombok.Getter;

@Getter
public class TerminalRegisteredEvent extends CustomEvent {

    private final int terminalId;

    public TerminalRegisteredEvent(Object source, int terminalId) {
        super(source);
        this.terminalId = terminalId;
    }


}
