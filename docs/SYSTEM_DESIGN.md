# LaunchPath System Design

## 1. Architecture

LaunchPath is implemented as a modular monolith using Spring Boot and React.

The backend exposes REST endpoints, while the React frontend communicates with the API.

PostgreSQL stores organization and opportunity information.

## 2. Request Flow

1. The frontend sends an HTTP request.
2. Spring Security evaluates the request's access requirements.
3. The controller receives and validates the request.
4. The service applies business logic.
5. The repository communicates with PostgreSQL.
6. The service converts entities into response DTOs.
7. The API returns the response to the frontend.

## 3. Implemented Modules

### Opportunity

Responsible for opportunity entities, API operations, search, filtering, sorting, pagination, and review status.

### Organization

Responsible for organization entities, persistence, retrieval, pagination, and relationships with opportunities.

### Security and Configuration

Responsible for administrator authorization, HTTP Basic authentication, BCrypt password encoding, and CORS configuration.

### Common and Exception Handling

Provides shared pagination response structures and centralized API exception handling.

## 4. Engineering Decisions

### Modular Monolith

A modular monolith keeps the application straightforward to develop and deploy while maintaining separation between backend responsibilities.

Microservices would introduce unnecessary operational complexity for the current MVP.

### PostgreSQL

PostgreSQL provides relational persistence for organizations and opportunities.

### DTOs

Request and response DTOs separate the external API contract from persistence entities.

### UUID Identifiers

UUIDs provide identifiers for organization and opportunity resources.

### Administrative Review

New opportunities begin in a pending state.

Only approved opportunities are publicly visible.

### Separate Status Concepts

Review status and availability status represent different information.

An opportunity may be approved while its availability is unknown or closed.

## 5. Data Quality

The current MVP supports administrative approval and rejection.

Unknown eligibility or availability should not be represented as confirmed information.

Automated data collection, source verification, duplicate detection, and expiration processing are not implemented.

## 6. Security

Spring Security protects administrative write and review operations.

Public read endpoints remain accessible without authentication.

The current administrator account is configured in memory. Persistent user account management is not implemented.

## 7. Current Scope

The current system supports opportunity discovery and administration.

Future modules may include:

- Eligibility
- Student profiles
- Opportunity sources
- Verification
- Preparation resources
- Personalized matching

These modules are not part of the current implementation.
