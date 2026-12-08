# LaunchPath — Development Notes

## Purpose

This document records the technical decisions, implementation lessons, and current limitations encountered while developing LaunchPath.

The goal is to understand why particular implementation choices were made rather than simply knowing what the code does.

## 1. Why I Chose Spring Boot

I chose Java and Spring Boot because I wanted to build a backend that demonstrates practical object-oriented programming, REST API development, and database interaction.

Spring Boot provides a structured environment for developing backend applications while handling much of the underlying infrastructure.

It also gives me the opportunity to understand how controllers, services, repositories, and entities work together.

## 2. Layered Architecture

LaunchPath separates responsibilities across several backend layers:

- **Controllers:** Handle incoming HTTP requests and return API responses.
- **Services:** Coordinate operations and application business logic.
- **Repositories:** Handle database access.
- **Entities:** Represent persistent database objects.
- **DTOs:** Define the information exchanged through the API.

For example, the controller does not need to know how an opportunity is stored in the database. It delegates the operation to the service layer.

This separation makes the code easier to maintain and test.

## 3. Why I Use UUIDs

Opportunity and organization records use UUID identifiers.

UUIDs provide unique identifiers without relying on a single sequential database sequence.

They are useful for identifying resources through REST endpoints and representing relationships between entities.

## 4. Why I Use Enums

OpportunityType, WorkMode, AvailabilityStatus, and ReviewStatus are represented using Java enums.

This restricts these fields to predefined values and helps prevent inconsistent data.

For example, work arrangements use values such as:

- `REMOTE`
- `HYBRID`
- `ON_SITE`
- `UNKNOWN`

Enum values are persisted as strings rather than ordinal numbers, making database values easier to interpret.

## 5. Why I Use DTOs

LaunchPath uses separate request and response objects rather than exposing database entities directly through every API endpoint.

Examples include:

- `CreateOpportunityRequest`
- `UpdateOpportunityRequest`
- `CreateOrganizationRequest`
- `OpportunityResponse`
- `OrganizationResponse`

This separation gives the API control over which information it accepts and returns.

## 6. Organization Relationships

An opportunity references an organization through a JPA many-to-one relationship.

This avoids treating organization information as entirely independent text on every opportunity.

The service layer verifies that the referenced organization exists before creating or updating an opportunity.

## 7. Pagination and Sorting

Collection endpoints use Spring Data pagination.

Instead of returning every opportunity or organization in one response, the API returns a specific page of results.

Opportunity sorting supports title and deadline.

Organization sorting supports name.

Pagination metadata is returned through the custom `PageResponse` DTO.

## 8. Search and Filtering

The opportunity listing endpoint supports:

- Filtering by opportunity type.
- Filtering by work mode.
- Filtering by availability status.
- Combining multiple filters.
- Searching titles, descriptions, and organization names.
- Sorting and pagination.

When multiple filters are supplied, an opportunity must satisfy all supplied filter conditions.

## 9. Input Validation and Error Handling

Request DTOs use Jakarta Validation annotations.

Examples include:

- `@NotBlank` for required text.
- `@NotNull` for required values.
- `@Size` for maximum text lengths.

The application also uses centralized exception handling to produce consistent API error responses.

## 10. Security

Spring Security protects administrator operations.

The current configuration uses:

- Stateless HTTP Basic authentication.
- BCrypt password encoding.
- An in-memory administrator account.
- Role-based authorization for write and review operations.

Public GET endpoints remain accessible without administrator credentials.

The current MVP does not include persistent student accounts or a full user-management system.

## 11. Testing

The project uses JUnit 5, Mockito, Spring Boot Test, and MockMvc.

The test suite includes:

- Service-layer unit tests.
- Controller tests.
- PostgreSQL integration tests.
- Organization integration tests.
- Security integration tests.

A successful Maven test run verifies the automated tests in the configured test environment. Manual end-to-end checks remain useful for verifying the complete user experience.

## 12. Current Limitations

The current MVP does not implement:

- Student registration and persistent student profiles.
- Personalized eligibility matching.
- Automated opportunity collection from external sources.
- Duplicate detection and merging.
- Automated application URL verification.
- Automated expiration processing.
- Persistent multi-user administrator management.
- Flyway database migrations.

These are possible future improvements rather than completed features.

## 13. Development Approach

My approach was to develop LaunchPath incrementally.

For each component, I aimed to understand:

1. What problem the component solves.
2. Why it belongs in its particular layer.
3. How it communicates with other components.
4. How the implementation can be tested.
5. What limitations remain.

I used Maven builds, automated tests, frontend linting, and production builds to verify development changes.

The goal was not simply to finish a project, but to understand the engineering decisions behind it and be able to explain how the system works.
