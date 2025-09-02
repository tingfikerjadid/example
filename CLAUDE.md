# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Structure

This repository contains a comprehensive Java Spring Boot application demonstrating enterprise-grade exception handling patterns:

- `java-exception-handling/` - Spring Boot 3.4.1 application with Java 21
- Package structure: `com.fikerjadid.example.exception_handling`
- Modular domain architecture: `user/`, `keycloak/`, `tms/` modules with mock external services
- Centralized exception handling with `GlobalExceptionHandler`

## Build Commands

```bash
# Navigate to project directory
cd java-exception-handling

# Build and test
./gradlew build
./gradlew test

# Run the application
./gradlew bootRun

# Clean build
./gradlew clean build

# Single test class
./gradlew test --tests "UserServiceTest"

# Test with specific pattern
./gradlew test --tests "*Exception*"
```

## Exception Architecture

### Exception Hierarchy
The application uses a structured exception hierarchy:

```
ApplicationException (extends NestedRuntimeException)
├── BusinessException (business logic errors)
│   ├── EntityNotFoundException
│   ├── ValidationException
│   ├── UserNotFoundException
│   ├── UsernameDuplicatedException
│   └── UserRegistrationException
└── ExternalServiceException (external system failures)
    ├── KeycloakException
    │   ├── KeycloakNetworkException
    │   └── KeycloakDuplicatedUserException
    └── TmsException
        ├── TmsNetworkException
        └── TmsTerminalRegistrationException
```

### Global Exception Handling
`GlobalExceptionHandler` provides centralized exception handling with:
- Structured `ErrorResponse` objects following AWS-style error responses
- Internationalization support via `messageKey` and `messageArgs`
- HTTP status code mapping (400, 404, 503, etc.)
- Validation error aggregation
- Request path and timestamp tracking

### Error Response Structure
All errors return consistent JSON structure:
```json
{
  "type": "com.fikerjadid.example.exception_handling#ErrorType",
  "message": "Human readable message",
  "messageKey": "i18n.message.key",
  "messageArgs": ["arg1", "arg2"],
  "errorCode": "ERROR_CODE_ENUM",
  "httpStatus": 400,
  "requestPath": "/api/users",
  "timestamp": "2025-01-02T10:30:00",
  "validationErrors": []
}
```

## Service Integration Pattern

Services follow a layered exception translation approach:
1. **Controller Layer** → handles HTTP concerns, delegates to services
2. **Service Layer** → contains business logic, translates external exceptions
3. **External Service Adapters** → integrate with Keycloak/TMS systems
4. **Mock Services** → simulate external system failures for testing

Example in `UserService.createUser()`:
- Catches `KeycloakDuplicatedUserException` → translates to `UsernameDuplicatedException`
- Catches `TmsTerminalRegistrationException` → translates to `TerminalRegistrationException`

## Testing Exception Scenarios

The application includes mock services that trigger specific exceptions based on input:

### Keycloak Exceptions
- Username `"network-fail"` → `KeycloakNetworkException`
- Duplicate username → `KeycloakDuplicatedUserException`

### TMS Exceptions  
- Terminal ID `999` → `TmsTerminalRegistrationException`
- Terminal ID `888` → `TmsNetworkException`

### Validation Exceptions
- Empty/null fields trigger `@Valid` annotation failures
- Field length violations trigger validation errors
- Invalid terminal ID (negative) triggers business validation

## Retry Mechanisms

Spring Retry is enabled via `@EnableRetry` with service-specific configurations:
- Keycloak service: 3 attempts, exponential backoff
- TMS service: 3 attempts, linear backoff
- Network exceptions are retryable, business logic exceptions are not

## Development Guidelines

When adding new exceptions:
1. Extend appropriate base class (`BusinessException` vs `ExternalServiceException`)
2. Include `errorCode`, `messageKey`, and `messageArgs` in constructor
3. Add handler method in `GlobalExceptionHandler` if new HTTP status needed
4. Update mock services to trigger new exception scenarios for testing
5. Add test cases covering the new exception path

## Key Dependencies

- Spring Boot 3.4.1 (Web, Security, Data JPA, AOP, Validation, Mail, Cache)
- H2 Database (in-memory for testing)
- Spring Retry for resilience patterns
- Lombok for code generation
- SpringDoc OpenAPI for API documentation
- JUnit 5 with Spring Boot Test

## Application Endpoints

- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **API Docs**: `http://localhost:8080/v3/api-docs` 
- **H2 Console**: `http://localhost:8080/h2-console`
- **User API**: `/api/users` (CRUD operations)