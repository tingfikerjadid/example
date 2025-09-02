package com.fikerjadid.example.exception_handling.user.service;

import com.fikerjadid.example.exception_handling.event.CustomEventPublisher;
import com.fikerjadid.example.exception_handling.user.exception.TerminalRegistrationException;
import com.fikerjadid.example.exception_handling.user.exception.UserNotFoundException;
import com.fikerjadid.example.exception_handling.user.exception.UsernameDuplicatedException;
import com.fikerjadid.example.exception_handling.keycloak.exception.KeycloakDuplicatedUserException;
import com.fikerjadid.example.exception_handling.keycloak.service.KeycloakService;
import com.fikerjadid.example.exception_handling.tms.exception.TmsTerminalRegistrationException;
import com.fikerjadid.example.exception_handling.tms.service.TmsService;
import com.fikerjadid.example.exception_handling.user.event.UserCreatedEvent;
import com.fikerjadid.example.exception_handling.user.dto.CreateUserRequest;
import com.fikerjadid.example.exception_handling.user.dto.UpdateUserRequest;
import com.fikerjadid.example.exception_handling.user.dto.UserResponse;
import com.fikerjadid.example.exception_handling.user.entity.User;
import com.fikerjadid.example.exception_handling.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service layer for User operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final KeycloakService keycloakService;
    private final TmsService tmsService;
    private final CustomEventPublisher eventPublisher;

    /**
     * Create a new user
     */
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        log.info("Creating user with username: {}", request.getUsername());
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword()); // In real app, hash the password
        try {
            // Create user in Keycloak first
            keycloakService.createUserInKeycloak(request.getUsername(), request.getPassword());
        } catch (KeycloakDuplicatedUserException e) {
            // We want to handle it here as part of user creation flow and translate to business exception
            log.error("User exist in keycloak: {}", request.getUsername(), e);
            throw new UsernameDuplicatedException(request.getUsername(), e);
        }
        try {
            // Register terminal in TMS system to illustrate multiple external service calls
            tmsService.registerTerminal(request.getTerminalId());
        } catch (TmsTerminalRegistrationException e) {
            log.error("Terminal registration failed for user: {}", request.getUsername(), e);
            throw new TerminalRegistrationException(request.getTerminalId(), e);
        }
        User savedUser = userRepository.save(user);
        eventPublisher.publishCustomEvent(new UserCreatedEvent(this, savedUser.getUsername()));
        log.info("User created successfully with ID: {}", savedUser.getId());
        return mapToResponse(savedUser);
    }

    /**
     * Get user by ID
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        log.debug("Fetching user with ID: {}", id);

        User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(
                String.valueOf(id),
                "error.user.not.found",
                id
            ));

        return mapToResponse(user);
    }

    /**
     * Get user by username
     */
    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        log.debug("Fetching user with username: {}", username);

        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UserNotFoundException(
                username,
                "error.user.not.found.username",
                username
            ));

        return mapToResponse(user);
    }

    /**
     * Get all users with pagination
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        log.debug("Fetching all users with pagination: {}", pageable);

        Page<User> users = userRepository.findAll(pageable);
        return users.map(this::mapToResponse);
    }

    /**
     * Update user
     */
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        log.info("Updating user with ID: {}", id);

        User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(
                String.valueOf(id),
                "error.user.not.found",
                id
            ));
        // Update fields if provided
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getPassword() != null) {
            user.setPassword(request.getPassword()); // In real app, hash the password
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully with ID: {}", updatedUser.getId());

        return mapToResponse(updatedUser);
    }

    /**
     * Delete user
     */
    public void deleteUser(Long id) {
        log.info("Deleting user with ID: {}", id);

        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(
                String.valueOf(id),
                "error.user.not.found",
                id
            );
        }

        userRepository.deleteById(id);
        log.info("User deleted successfully with ID: {}", id);
    }

    /**
     * Map User entity to UserResponse DTO
     */
    private UserResponse mapToResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername());
    }
}