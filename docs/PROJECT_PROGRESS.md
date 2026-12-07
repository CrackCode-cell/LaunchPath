# LaunchPath — Project Progress

## Overview

LaunchPath is a student-focused opportunity discovery platform designed to make it easier to find internships, research positions, fellowships, and early-career programs.

I started this project because finding opportunities as an early college student can be challenging. Listings are spread across different platforms, and eligibility requirements are not always clear. I wanted to explore how a centralized platform could make this process more organized and accessible.

My goal is to build a backend that can eventually support opportunity discovery, eligibility information, and a more transparent experience for students.

## Development Progress

### Phase 1 — Project Setup

Established the initial Spring Boot application using Java 17 and Maven.

The project includes dependencies for REST API development, database persistence, input validation, and testing.

### Phase 2 — Opportunity Data Model

Introduced the Opportunity entity to represent opportunities available through LaunchPath.

The entity includes:

- Opportunity title and description
- Field or area of work
- Opportunity type
- Work arrangement
- Organization name
- Application URL
- Application deadline
- Availability status

Separate enums define opportunity types, work modes, and availability statuses.

### Phase 3 — Repository Layer

Introduced OpportunityRepository using Spring Data JPA and JpaRepository.

The repository supports standard database operations and custom queries for opportunity filtering.

### Phase 4 — Service Layer and REST API

Implemented service-layer operations and REST endpoints.

The API supports:

- Retrieving opportunities through pagination
- Sorting opportunities alphabetically by title
- Retrieving an individual opportunity using its UUID
- Creating opportunities
- Updating existing opportunities
- Deleting opportunities
- Converting entities into response DTOs
- Validating incoming request data

The API exposes these operations through `/api/v1/opportunities`.

### Phase 5 — PostgreSQL Integration

Configured PostgreSQL as the application's persistent database.

Established separate development and test databases.

Configured JPA and Hibernate for database persistence and schema management.

### Phase 6 — Automated Testing

Introduced automated tests using JUnit 5, Mockito, and Spring Boot Test.

The test suite covers service behavior, controller request handling, validation, and database integration.

### Phase 7 — API Reliability and Error Handling

Implemented centralized exception handling and consistent API error responses.

Added validation for incoming requests, UUID values, pagination parameters, and other invalid inputs.

### Phase 8 — Pagination and API Documentation

Improved pagination by introducing a custom PageResponse DTO.

Added pagination metadata, including current page, page size, total elements, total pages, and whether the current page is the last page.

Updated API documentation to describe the available endpoints and response structure.

### Phase 9 — Opportunity Discovery and Filtering

Implemented opportunity filtering through optional query parameters.

The API currently supports:

- Filtering by opportunity type: INTERNSHIP, RESEARCH, FELLOWSHIP, PROGRAM, OTHER
- Filtering by work mode: REMOTE, HYBRID, ON_SITE, UNKNOWN
- Filtering by availability status: OPEN, CLOSED, EXPIRED, UNKNOWN
- Combining multiple filters in one request using AND logic

For example:

`GET /api/v1/opportunities?opportunityType=INTERNSHIP&workMode=HYBRID&availabilityStatus=OPEN`

An opportunity must satisfy every supplied filter to appear in the results.

Added repository queries for individual and combined filter conditions.

Expanded service and controller tests to verify filter selection and request handling.

Added PostgreSQL integration tests to verify that combined filters return the correct database results.

Updated `docs/API_DOCUMENTATION.md` with filter parameters, supported values, combined-filter behavior, and example requests.

## Current Status

The backend currently supports opportunity CRUD operations, PostgreSQL persistence, pagination, sorting, validation, centralized exception handling, and combined opportunity filtering.

Automated testing covers the service layer, REST controller, and PostgreSQL integration.

The project is being developed incrementally, with an emphasis on understanding the architecture, testing behavior, and maintaining clear documentation.

## Planned Next Steps

- Expand organization management.
- Introduce student profiles.
- Improve opportunity eligibility information.
- Develop student eligibility and opportunity matching.
- Introduce authentication and access controls.
- Explore opportunity data collection and verification.
- Build a frontend that communicates with the backend API.

I plan to continue developing LaunchPath incrementally, making sure I understand and can explain each part of the system as it grows.
