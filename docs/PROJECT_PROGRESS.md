# LaunchPath — Project Progress

## Overview

LaunchPath is a student-focused opportunity discovery platform designed to make it easier to find internships, research positions, fellowships, and early-career programs.

I started this project because finding opportunities as an early college student can be challenging. Listings are spread across different platforms, and eligibility requirements are not always clear.

My goal was to build a full-stack application that demonstrates practical backend engineering, database design, API development, frontend integration, security, and testing.

## Development Progress

### Phase 1 — Project Setup

Established the initial Spring Boot application using Java 17 and Maven.

Configured dependencies for REST API development, database persistence, input validation, and testing.

### Phase 2 — Opportunity Data Model

Introduced the Opportunity entity and enums representing opportunity types, work modes, and availability statuses.

Added fields for opportunity information, application links, deadlines, and review status.

### Phase 3 — Repository Layer

Introduced OpportunityRepository using Spring Data JPA.

Added repository operations for persistence and opportunity retrieval.

### Phase 4 — Service Layer and REST API

Implemented the service layer and REST endpoints for opportunity operations.

Added creation, retrieval, updating, deletion, and DTO conversion.

### Phase 5 — PostgreSQL Integration

Configured PostgreSQL as the application's persistent database.

Established separate development and test database configurations.

### Phase 6 — Automated Testing

Introduced automated tests using JUnit 5, Mockito, and Spring Boot Test.

Added service, controller, and database integration tests.

### Phase 7 — API Reliability and Error Handling

Implemented centralized exception handling and request validation.

Improved handling of invalid requests and missing resources.

### Phase 8 — Pagination

Introduced a custom PageResponse DTO.

Added pagination metadata, including page number, page size, total elements, total pages, and last-page information.

### Phase 9 — Opportunity Discovery and Filtering

Implemented filtering by opportunity type, work mode, and availability status.

Added support for combining filters using AND logic.

Expanded automated tests for filtering behavior.

### Phase 10 — Organization Management

Introduced the Organization entity, repository, service, controller, and response DTO.

Implemented organization creation and retrieval.

Connected opportunities to organizations through a JPA relationship.

### Phase 11 — Organization Pagination

Added pagination for organization listings.

Introduced pagination constraints and response metadata.

### Phase 12 — API Sorting

Implemented sorting for opportunity and organization collection endpoints.

Opportunity sorting supports title and deadline.

Organization sorting supports name.

### Phase 13 — Administrative Review Workflow

Implemented opportunity review states and administrative review operations.

New opportunities enter the pending review queue.

Administrators can approve or reject pending opportunities.

Public opportunity endpoints expose approved opportunities only.

### Phase 14 — React Frontend

Built the React and Vite frontend.

Integrated the frontend with the Spring Boot API.

Implemented opportunity discovery, search, filters, sorting, pagination, and opportunity details.

Added responsive styling and user-facing loading, error, and empty states.

### Phase 15 — Production Readiness and API Security

Introduced production-oriented configuration and environment-based settings.

Added Spring Security with HTTP Basic authentication and BCrypt password encoding.

Protected administrator operations while keeping public read endpoints accessible.

Added CORS configuration, Docker configuration, and a Render deployment blueprint.

### Phase 16 — Security Testing and API Documentation

Expanded security integration tests to cover public access, unauthorized operations, role restrictions, and administrator operations.

Updated API documentation to describe the implemented endpoints, authentication requirements, and request behavior.

Completed the planned 16-phase development program.

## Current Project Status

The current MVP includes:

- Spring Boot backend.
- PostgreSQL persistence.
- Opportunity and organization management.
- Search, filtering, sorting, and pagination.
- Administrative review workflow.
- Spring Security authorization.
- React frontend.
- Frontend/backend integration.
- Automated backend tests.
- Frontend linting and production build configuration.
- Docker and production configuration.
- Technical documentation.

The application has been built and tested locally.

## Current Limitations

The current MVP does not include:

- Student accounts and persistent profiles.
- Personalized eligibility matching.
- Automated opportunity collection.
- Duplicate detection and merging.
- Automated application URL verification.
- Automated expiration processing.
- Persistent multi-user administrator management.
- Flyway database migrations.

## Deployment Status

Public hosting has intentionally been deferred until after the local development program.

The repository contains production-oriented configuration for a future Neon PostgreSQL and Render deployment.

The application should be described as a locally implemented and tested MVP until public deployment is completed.
