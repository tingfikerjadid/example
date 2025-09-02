package com.fikerjadid.example.exception_handling.mock.tms;

import java.util.Random;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

/**
 * Mock Keycloak server for testing various exception scenarios. This represents an external service
 * that throws generic exceptions.
 */
@Getter
@Setter
@Service
public class MockTmsServer {

    private final Random random = new Random();
    private boolean simulateRandomFailures = true;

    /**
     * Simulates terminal registration
     */
    public void registerTerminal(int terminalId) {
        if (simulateRandomFailures && random.nextInt(10) < 2) { // 20% chance
            throw new TmsNetworkException("Service temporarily unavailable",
                new RuntimeException("Service overloaded"));
        }

        if (terminalId < 0) { // 20% chance
            throw new TerminalNotAllowedException("Not allowed to register terminal");
        }


    }
}
