package com.fikerjadid.example.exception_handling.mock.tms;

public class TerminalNotAllowedException extends RuntimeException {

    public TerminalNotAllowedException(String message) {
        super(message);
    }
}
