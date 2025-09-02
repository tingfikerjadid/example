package com.fikerjadid.example.exception_handling.user.exception;

public class TerminalRegistrationException extends UserRegistrationException {

    public TerminalRegistrationException(int terminalId, Throwable cause) {
        super("Terminal id is not valid: " + terminalId, cause, "TERMINAL_ID_NOT_VALID",
            "error.terminal.invalid", terminalId);
    }
}
