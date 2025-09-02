# Java Exception Handling Framework

A comprehensive Spring Boot application demonstrating enterprise-grade exception handling patterns, external service integration with resilience mechanisms, and robust error response structures.

## 🏗️ Project Overview

This project showcases a complete exception handling framework for Spring Boot applications, featuring:

- **Hierarchical Exception Structure**: Organized exception hierarchy with base classes for different error types
- **External Service Integration**: Resilient integration patterns with retry mechanisms and circuit breakers
- **Localization Support**: Internationalization-ready error messages with message keys and arguments
- **AWS-Style Error Responses**: Structured error responses following AWS API standards
- **Spring Retry Integration**: Automatic retry mechanisms for transient failures
- **Comprehensive Global Exception Handling**: Centralized exception handling for all error scenarios
- **OpenAPI/Swagger Documentation**: Complete API documentation with error response schemas

## 📁 Project Structure

```
src/main/java/com/fikerjadid/example/exception_handling/
├── config/                    # Configuration classes
│   ├── OpenApiConfig.java     # Swagger/OpenAPI configuration
│   ├── RetryConfig.java       # Spring Retry configuration
│   └── SecurityConfig.java    # Security configuration for Swagger access
├── exception/                 # Exception hierarchy
│   ├── ApplicationException.java      # Base application exception
│   ├── BusinessException.java         # Base business logic exception
│   ├── EntityNotFoundException.java   # Entity not found exception
│   ├── ExternalServiceException.java  # External service failures
│   ├── ValidationException.java       # Validation errors
│   ├── NestedRuntimeException.java    # Base unchecked exception
│   └── NestedCheckedException.java    # Base checked exception
├── handler/                   # Exception handlers
│   └── GlobalExceptionHandler.java    # Global exception handling
├── response/                  # Response DTOs
│   └── ErrorResponse.java             # Standardized error response
├── user/                      # User module
│   ├── controller/UserController.java # REST API endpoints
│   ├── service/UserService.java       # Business logic
│   ├── repository/UserRepository.java # Data access
│   ├── entity/User.java               # User entity
│   ├── dto/                           # Data transfer objects
│   ├── exception/                     # User-specific exceptions
│   ├── event/                         # User domain events
│   └── listener/                      # Event listeners
├── keycloak/                  # Keycloak integration
│   ├── service/KeycloakService.java   # Service with retry logic
│   ├── exception/                     # Keycloak-specific exceptions
│   ├── event/                         # Keycloak events
│   └── listener/                      # Keycloak event listeners
├── tms/                       # Terminal Management System integration
│   ├── service/TmsService.java        # TMS service with resilience
│   ├── exception/                     # TMS-specific exceptions
│   ├── event/                         # TMS events
│   └── listener/                      # TMS event listeners
├── mock/                      # Mock external services
│   ├── keycloak/MockKeycloakServer.java
│   └── tms/MockTmsServer.java
└── event/                     # Generic event handling
    ├── CustomEvent.java
    └── CustomEventPublisher.java
```

## 🏛️ Architecture Patterns

### Exception Hierarchy

```
ApplicationException (Base)
├── BusinessException (Business Logic)
│   ├── EntityNotFoundException
│   ├── ValidationException  
│   ├── UserNotFoundException
│   ├── UsernameDuplicatedException
│   └── UserRegistrationException
└── ExternalServiceException (External Systems)
    ├── KeycloakException
    │   ├── KeycloakNetworkException
    │   └── KeycloakDuplicatedUserException
    └── TmsException
        ├── TmsNetworkException
        └── TmsTerminalRegistrationException
```

### Service Integration Pattern

```
Controller → Service Layer → External Service Adapter → Mock External Service
     ↓              ↓                    ↓                        ↓
Error Response ← Exception ← Translation ← Generic Exception
```

## 🚀 Getting Started

### Prerequisites

- Java 21
- Gradle 7+
- Spring Boot 3.4.1

### Running the Application

```bash
# Navigate to project directory
cd java-exception-handling

# Build the project
./gradlew build

# Run tests
./gradlew test

# Start the application
./gradlew bootRun
```

### Accessing the API

- **Application**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/v3/api-docs
- **H2 Console**: http://localhost:8080/h2-console

## 📋 API Endpoints

### User Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users` | Create a new user |
| GET | `/api/users/{id}` | Get user by ID |
| GET | `/api/users/username/{username}` | Get user by username |
| GET | `/api/users` | Get all users (paginated) |
| PUT | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Delete user |

## 🧪 Testing Different Exception Scenarios

### 1. Validation Exceptions (400 Bad Request)

#### Missing Required Fields
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{}'
```

**Expected Response:**
```json
{
  "type": "com.fikerjadid.example.exception_handling#ValidationError",
  "message": "Request validation failed",
  "messageKey": "error.request.validation.failed",
  "errorCode": "VALIDATION_FAILED",
  "httpStatus": 400,
  "requestPath": "/api/users",
  "timestamp": "2025-01-02T10:30:00",
  "validationErrors": [
    {
      "field": "username",
      "code": "NotBlank",
      "message": "Username is required"
    },
    {
      "field": "password", 
      "code": "NotBlank",
      "message": "Password is required"
    }
  ]
}
```

#### Invalid Field Length
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "ab",
    "password": "123",
    "terminalId": 1
  }'
```

#### Invalid Terminal ID (Negative)
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "validuser",
    "password": "validpass123",
    "terminalId": -1
  }'
```

### 2. Business Logic Exceptions (400 Bad Request)

#### Duplicate Username
```bash
# First, create a user
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "password": "password123",
    "terminalId": 1
  }'

# Then try to create the same username again
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "password": "differentpass",
    "terminalId": 2
  }'
```

**Expected Response:**
```json
{
  "type": "com.fikerjadid.example.exception_handling#BusinessError",
  "message": "Username already exists: johndoe",
  "messageKey": "user.username.duplicate",
  "messageArgs": ["johndoe"],
  "errorCode": "USERNAME_DUPLICATE",
  "httpStatus": 400,
  "requestPath": "/api/users",
  "timestamp": "2025-01-02T10:30:00"
}
```

### 3. Entity Not Found Exceptions (404 Not Found)

#### User Not Found by ID
```bash
curl -X GET http://localhost:8080/api/users/99999
```

**Expected Response:**
```json
{
  "type": "com.fikerjadid.example.exception_handling#EntityNotFound",
  "message": "User not found with ID: 99999",
  "messageKey": "user.not.found.id",
  "messageArgs": [99999],
  "errorCode": "USER_NOT_FOUND",
  "httpStatus": 404,
  "requestPath": "/api/users/99999",
  "timestamp": "2025-01-02T10:30:00"
}
```

#### User Not Found by Username
```bash
curl -X GET http://localhost:8080/api/users/username/nonexistentuser
```

### 4. External Service Exceptions (503 Service Unavailable)

#### Keycloak Network Failure
```bash
# Create user with username 'network-fail' to trigger Keycloak network exception
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "network-fail",
    "password": "password123",
    "terminalId": 1
  }'
```

**Expected Response:**
```json
{
  "type": "com.fikerjadid.example.exception_handling#ExternalServiceError",
  "message": "External service temporarily unavailable",
  "messageKey": "error.external.service.unavailable",
  "messageArgs": ["Keycloak"],
  "errorCode": "EXTERNAL_SERVICE_ERROR",
  "httpStatus": 503,
  "requestPath": "/api/users",
  "timestamp": "2025-01-02T10:30:00"
}
```

#### Terminal Registration Failure
```bash
# Create user with terminalId 999 to trigger TMS failure
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "validuser",
    "password": "password123",
    "terminalId": 999
  }'
```

### 5. Malformed Request Exceptions (400 Bad Request)

#### Invalid JSON
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"username": "test", "password": "pass", invalid json}'
```

**Expected Response:**
```json
{
  "type": "com.fikerjadid.example.exception_handling#MalformedRequestError",
  "message": "Malformed request body",
  "messageKey": "error.request.malformed",
  "errorCode": "MALFORMED_REQUEST",
  "httpStatus": 400,
  "requestPath": "/api/users",
  "timestamp": "2025-01-02T10:30:00"
}
```

### 6. Type Mismatch Exceptions (400 Bad Request)

#### Invalid Path Variable Type
```bash
curl -X GET http://localhost:8080/api/users/not-a-number
```

**Expected Response:**
```json
{
  "type": "com.fikerjadid.example.exception_handling#TypeMismatchError", 
  "message": "Invalid parameter type for: id",
  "messageKey": "error.parameter.type.mismatch",
  "messageArgs": ["id", "Long"],
  "errorCode": "TYPE_MISMATCH",
  "httpStatus": 400,
  "requestPath": "/api/users/not-a-number",
  "timestamp": "2025-01-02T10:30:00"
}
```

### 7. Method Not Allowed (405)

#### Wrong HTTP Method
```bash
curl -X PATCH http://localhost:8080/api/users/1
```

**Expected Response:**
```json
{
  "type": "com.fikerjadid.example.exception_handling#MethodNotSupportedError",
  "message": "HTTP method not supported: PATCH",
  "messageKey": "error.method.not.supported", 
  "messageArgs": ["PATCH"],
  "errorCode": "METHOD_NOT_SUPPORTED",
  "httpStatus": 405,
  "requestPath": "/api/users/1",
  "timestamp": "2025-01-02T10:30:00"
}
```

## 🔄 Retry Mechanisms

The application includes Spring Retry integration for resilient external service calls:

### Keycloak Service Retry Configuration
- **Max Attempts**: 3
- **Backoff**: 1000ms initial, multiplier 2.0
- **Recoverable Exceptions**: `KeycloakNetworkException`
- **Fallback**: Returns default response on final failure

### TMS Service Retry Configuration  
- **Max Attempts**: 3
- **Backoff**: 1500ms initial, multiplier 1.5
- **Recoverable Exceptions**: `TmsNetworkException`
- **Fallback**: Logs failure and continues operation

## 🌐 Localization Support

The framework supports internationalization through:

- **Message Keys**: Each exception includes a `messageKey` for i18n
- **Message Arguments**: Dynamic values for parameterized messages
- **MessageSource Integration**: Ready for `messages.properties` files
- **Locale Support**: Accepts `Accept-Language` header for localized responses

Example message properties:
```properties
user.not.found.id=User not found with ID: {0}
user.username.duplicate=Username already exists: {0}
error.external.service.unavailable=External service {0} is temporarily unavailable
validation.failed=Request validation failed
```

## 📊 Monitoring & Observability

The application includes comprehensive logging:

- **ERROR Level**: External service failures, unexpected exceptions
- **WARN Level**: Business logic violations, validation failures  
- **INFO Level**: User operations (create, update, delete)
- **DEBUG Level**: Query operations (get user by ID/username)

## 🔧 Configuration

### Application Properties
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
  h2:
    console:
      enabled: true
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
```

### Retry Configuration
- Configurable retry attempts and backoff policies
- Circuit breaker patterns for failing services
- Fallback mechanisms for graceful degradation

## 🧪 Testing

Run the complete test suite:
```bash
./gradlew test
```

The project includes:
- Unit tests for all service methods
- Integration tests for API endpoints
- Exception scenario testing
- Retry mechanism validation

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch  
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Contact

- **Author**: Fiker Jadid
- **GitHub**: [fikerjadid](https://github.com/fikerjadid)
- **Email**: contact@fikerjadid.com

---

This example demonstrates enterprise-grade exception handling patterns suitable for production Spring Boot applications with external service dependencies, comprehensive error responses, and robust resilience mechanisms.