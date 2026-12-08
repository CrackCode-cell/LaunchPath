# LaunchPath — System Architecture

## 1. Overview

LaunchPath is a full-stack application built with a React frontend and a Java Spring Boot backend.

The backend uses a layered architecture to separate HTTP handling, business logic, database access, and persistent entities.

The application currently runs as a modular monolith rather than a collection of microservices.

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Main programming language |
| Spring Boot 3.4.4 | Backend framework |
| Maven | Build and dependency management |
| Spring Web | REST API development |
| Spring Data JPA | Database persistence |
| Hibernate / JPA | Object-relational mapping |
| Jakarta Validation | Request validation |
| Spring Security | Authentication and authorization |
| PostgreSQL | Relational database |
| React 19 | Frontend interface |
| Vite | Frontend development and build tooling |
| JavaScript | Frontend programming language |
| CSS | Frontend styling |
| JUnit 5 / Mockito | Automated testing |
| Docker | Backend containerization |

## 3. High-Level Architecture

```mermaid
flowchart TD
    A[React Frontend] --> B[REST API]
    B --> C[Spring Security]
    C --> D[Controllers]
    D --> E[Service Layer]
    E --> F[Repository Layer]
    F --> G[(PostgreSQL)]
```

## 4. Backend Request Flow

1. The frontend sends an HTTP request.
2. Spring Security evaluates access to the requested endpoint.
3. The controller receives and validates the request.
4. The service applies application and business logic.
5. The repository communicates with PostgreSQL.
6. The service converts entities into response DTOs.
7. The controller returns the API response.

## 5. Backend Package Structure

```text
src/main/java/com/launchpath/
├── LaunchPathApplication.java
├── common/
│   └── PageResponse.java
├── config/
│   ├── CorsConfig.java
│   └── SecurityConfig.java
├── exception/
│   └── GlobalExceptionHandler.java
├── opportunity/
│   ├── AdminOpportunityController.java
│   ├── AvailabilityStatus.java
│   ├── Opportunity.java
│   ├── OpportunityController.java
│   ├── OpportunityNotFoundException.java
│   ├── OpportunityRepository.java
│   ├── OpportunityResponse.java
│   ├── OpportunityService.java
│   ├── OpportunityType.java
│   ├── ReviewStatus.java
│   ├── WorkMode.java
│   └── dto/
│       ├── CreateOpportunityRequest.java
│       └── UpdateOpportunityRequest.java
└── organization/
    ├── Organization.java
    ├── OrganizationController.java
    ├── OrganizationNotFoundException.java
    ├── OrganizationRepository.java
    ├── OrganizationResponse.java
    ├── OrganizationService.java
    └── dto/
        └── CreateOrganizationRequest.java
```

## 6. Layer Responsibilities

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests, parameters, validation, and responses |
| Service | Coordinates operations and applies business rules |
| Repository | Provides database access through Spring Data JPA |
| Entity | Represents persistent application data |
| DTO | Defines the data accepted and returned by the API |
| Configuration | Defines security and CORS behavior |
| Exception handler | Converts application exceptions into API error responses |

## 7. Database Relationships

An organization can have multiple opportunities.

Each opportunity references an organization.

The relationship is represented through a JPA many-to-one association.

## 8. Security Architecture

Spring Security uses stateless HTTP Basic authentication.

- Public GET endpoints allow unauthenticated access.
- Opportunity creation, updating, and deletion require the `ADMIN` role.
- Organization creation requires the `ADMIN` role.
- Administrative review endpoints require the `ADMIN` role.
- Passwords are encoded using BCrypt.

The current administrator is configured in memory. Persistent user accounts are outside the current MVP scope.

## 9. Testing Architecture

The test suite includes:

- Service-layer unit tests.
- Controller tests using MockMvc.
- PostgreSQL integration tests.
- Security integration tests.

The test profile uses a separate database from local development.

## 10. Current Scope and Limitations

The current architecture supports opportunity discovery, organization management, administrative review, and API security.

The following capabilities are not implemented:

- Student accounts and profiles.
- Personalized eligibility matching.
- Automated external opportunity collection.
- Duplicate detection and merging.
- Automated application URL verification.
- Database schema migrations through Flyway.
- Persistent multi-user administrator management.

These are possible future improvements rather than features of the current MVP.
