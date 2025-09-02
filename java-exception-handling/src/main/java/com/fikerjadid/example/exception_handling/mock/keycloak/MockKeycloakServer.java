package com.fikerjadid.example.exception_handling.mock.keycloak;

import com.fikerjadid.example.exception_handling.keycloak.exception.KeycloakNetworkException;
import java.net.SocketTimeoutException;
import java.util.Random;
import java.util.concurrent.TimeoutException;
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
public class MockKeycloakServer {

    private final Random random = new Random();
    private boolean simulateRandomFailures = true;
    private boolean throwNetworkIssueOnCreateUser = true;

    /**
     * Simulates user creation
     */
    public String createUser(String username, String password) throws MockKeycloakNetworkException {
        if("network_issue".equalsIgnoreCase(username)) {
            throw new MockKeycloakNetworkException("Network error while creating user: " + username,
                new SocketTimeoutException("Connection timed out"));
        }
        if("network_issue_recover".equalsIgnoreCase(username) && throwNetworkIssueOnCreateUser) {
            throwNetworkIssueOnCreateUser = false; // Only throw once
            throw new MockKeycloakNetworkException("Network error while creating user: " + username,
                new SocketTimeoutException("Connection timed out"));
        }
        throwNetworkIssueOnCreateUser = true;
        if("duplicated_user".equalsIgnoreCase(username)) {
            throw new MockKeycloakDuplicatedUserException("username duplicated: " + username);
        }
        return "user_id_" + username;
    }

    /**
     * Simulates getting user roles
     */
    public String[] getUserRoles(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        }

        if ("nonexistent_user".equals(userId)) {
            throw new RuntimeException("User not found: " + userId);
        }

        if ("admin_user".equals(userId)) {
            return new String[]{"admin", "user"};
        }

        return new String[]{"user"};
    }

    /**
     * Simulates service health check
     */
    public boolean healthCheck() {
        if (simulateRandomFailures && random.nextInt(10) < 3) { // 30% chance
            throw new RuntimeException("Health check failed");
        }

        return true;
    }

    /**
     * Simulates network timeout scenario
     */
    public void simulateTimeout() {
        throw new RuntimeException("Request timeout",
            new TimeoutException("Request took longer than 30 seconds"));
    }

    /**
     * Simulates various HTTP error scenarios
     */
    public void simulateHttpError(int statusCode) {
        switch (statusCode) {
            case 400:
                throw new RuntimeException("Bad request");
            case 401:
                throw new RuntimeException("Unauthorized");
            case 403:
                throw new RuntimeException("Forbidden");
            case 404:
                throw new RuntimeException("Resource not found");
            case 500:
                throw new RuntimeException("Internal server error",
                    new RuntimeException("Keycloak internal error"));
            case 503:
                throw new RuntimeException("Service unavailable");
            default:
                throw new RuntimeException("HTTP error " + statusCode);
        }
    }
}
