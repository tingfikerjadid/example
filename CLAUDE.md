# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Structure

This repository contains Java example projects demonstrating various patterns and practices:

- `java-exception-handling/` - Spring Boot application demonstrating exception handling patterns
  - Uses Spring Boot 3.4.1 with Java 21
  - Package structure: `com.fikerjadid.example.exception_handling`
  - Exception hierarchy: `ApplicationException` (base) → `BusinessException` (specific business logic exceptions)

## Build Commands

For the Java exception handling project:

```bash
# Navigate to project directory
cd java-exception-handling

# Build the project
./gradlew build

# Run tests
./gradlew test

# Run the application
./gradlew bootRun

# Clean build
./gradlew clean build
```

## Dependencies and Frameworks

The Spring Boot application uses:
- Spring Boot Web, Security, Data JPA, AOP
- H2 database (runtime)
- Lombok for code generation
- MapStruct for object mapping
- JWT tokens for authentication
- Redis for caching
- Validation, Mail, Retry mechanisms
- JUnit 5 for testing

## Architecture Notes

- Exception handling follows a hierarchical pattern with `ApplicationException` as the base class extending Spring's `NestedRuntimeException`
- Business logic exceptions extend `BusinessException` which extends `ApplicationException`
- Project follows standard Maven/Gradle directory structure with Spring Boot conventions