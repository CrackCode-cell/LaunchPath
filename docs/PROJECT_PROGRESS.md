# LaunchPath — Project Progress

## Overview

LaunchPath is a student-focused opportunity discovery platform designed to make it easier to find internships, research positions, fellowships, and early-career programs.

I started this project because finding opportunities as an early college student can be challenging. Listings are spread across different platforms, and eligibility requirements are not always clear. I wanted to explore how a centralized platform could make this process more organized and accessible.

My goal is to build a backend that can eventually support opportunity discovery, eligibility information, and a more transparent experience for students.

## Development Progress

### Phase 1 — Project Setup

I established the initial Spring Boot application using Java 17 and Maven.

The project includes dependencies for REST API development, database persistence, input validation, and testing.

This provided the foundation for developing the application incrementally.

### Phase 2 — Opportunity Data Model

I introduced the Opportunity entity to represent opportunities available through LaunchPath.

The entity includes:

- Opportunity title and description
- Field or area of work
- Opportunity type
- Work arrangement
- Organization name
- Application URL
- Application deadline
- Availability status

I also created separate enums for opportunity type, work mode, and availability status to keep predefined values consistent.

### Phase 3 — Repository Layer

I introduced OpportunityRepository using Spring Data JPA.

By extending JpaRepository, the application can use standard database operations without requiring me to manually implement every query.

This separates data-access responsibilities from the rest of the application.

### Phase 4 — Service Layer and REST API

I expanded the opportunity functionality by implementing service-layer operations.

The current implementation supports:

- Retrieving opportunities through pagination.
- Sorting opportunities alphabetically by title.
- Retrieving an individual opportunity using its UUID.
- Creating opportunities through an HTTP POST request.
- Converting saved entities into response DTOs.
- Validating incoming opportunity information.

The API currently exposes these operations through `/api/v1/opportunities`.

The project successfully passed `mvn clean test` after these changes. Maven reported that there were no automated tests to run, so additional testing is still needed.

## Current Status

The initial opportunity-management backend is in place. It includes an entity, repository, service, request and response DTOs, and REST endpoints.

The broader platform is still under development. Student and organization management, database integration testing, authentication, eligibility matching, and frontend development remain future goals.

## Planned Next Steps

- Expand student and organization functionality.
- Add more opportunity search and filtering capabilities.
- Introduce automated unit and integration tests.
- Verify PostgreSQL database integration.
- Develop student eligibility and opportunity matching.
- Introduce authentication and access controls.
- Build a frontend that communicates with the backend API.

I plan to continue developing LaunchPath incrementally, making sure I understand and can explain each part of the system as it grows.
