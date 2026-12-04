# LaunchPath — Development Notes

## Purpose

This document records the technical decisions, implementation lessons, and challenges encountered while developing LaunchPath.

It serves as a reference for revisiting earlier parts of the codebase and making decisions about future features.

My goal is to understand why particular implementation choices are made, rather than simply knowing what the code does.

## 1. Why I Chose Spring Boot

I chose Java and Spring Boot because I wanted to build a backend that demonstrates practical object-oriented programming, REST API development, and database interaction.

Spring Boot provides a structured environment for developing backend applications while handling much of the underlying infrastructure.

It also gives me the opportunity to understand how controllers, services, repositories, and entities work together.

## 2. Layered Architecture

An important concept I have been learning is separation of responsibilities.

Rather than placing all application logic inside a controller, LaunchPath uses separate layers:

- **Controllers:** Handle incoming HTTP requests and return API responses.
- **Services:** Coordinate application operations and business logic.
- **Repositories:** Handle database access.
- **Entities:** Represent persistent application data.
- **DTOs:** Define the information exchanged through the API.

For example, the controller does not need to know how an opportunity is stored in the database. It delegates the operation to the service layer.

## 3. Why I Use UUIDs

The Opportunity entity uses a UUID as its identifier.

UUIDs provide unique identifiers without relying on a single sequential database sequence. This can be useful as the application grows and resources are created across different parts of the system.

## 4. Why I Use Enums

OpportunityType, WorkMode, and AvailabilityStatus are represented using separate Java enums.

This restricts these fields to predefined values and helps prevent inconsistent data.

For example, work arrangements use values such as REMOTE, HYBRID, ON_SITE, and UNKNOWN.

The entity uses EnumType.STRING to store enum names as strings rather than ordinal numbers. This makes database values easier to interpret and avoids potential issues if the order of enum constants changes.

## 5. Why I Use DTOs

LaunchPath uses separate request and response objects rather than exposing the database entity directly through every API endpoint.

- CreateOpportunityRequest defines the information accepted when creating an opportunity.
- OpportunityResponse defines the information returned by the API.

This separation gives the API greater control over the data it accepts and exposes.

## 6. Pagination and Sorting

The opportunity collection endpoint uses Spring Data's Page and PageRequest functionality.

Instead of returning every opportunity in a single response, the API can return a specific page of results.

The current implementation also sorts opportunities alphabetically by title.

Pagination will become increasingly useful as the number of opportunities grows.

## 7. Input Validation

The opportunity creation request uses Jakarta Validation annotations.

Examples include:

- @NotBlank ensures required text fields are not empty.
- @NotNull ensures required values, such as opportunity type and work mode, are provided.
- @Size restricts the maximum length of selected text fields.

The controller uses @Valid to trigger validation when a request is received.

This provides an initial layer of input validation. Additional checks, such as URL format validation and deadline rules, can be introduced as the application develops.

## 8. Current Limitations

Several areas still require implementation and improvement:

- Automated tests need to be added.
- The API needs integration testing with PostgreSQL.
- More comprehensive error handling is needed for invalid requests.
- Additional search and filtering operations are planned.
- Student and organization functionality has not yet been implemented in the current opportunity-focused codebase.
- Authentication and authorization remain future requirements.
- Eligibility matching has not yet been implemented.

These areas will be addressed incrementally so that each feature fits into the existing architecture.

## 9. Development Approach

My approach is to develop LaunchPath one phase at a time.

For each component, I aim to understand:

1. What problem the component solves.
2. Why it belongs in its particular layer.
3. How it communicates with other components.
4. How the implementation can be tested.
5. What limitations remain.

I use Maven builds to check that changes compile before moving forward.

A successful build confirms that the project compiles, but it does not replace automated tests or manually verifying API behavior.

## 10. What I Want to Learn Next

As LaunchPath develops, I want to become more comfortable with:

- Designing and implementing REST APIs.
- Writing maintainable Java service classes.
- Working with relational databases and SQL.
- Understanding JPA relationships and database constraints.
- Writing unit and integration tests.
- Handling application errors consistently.
- Designing secure backend systems.
- Connecting a frontend to a backend API.

The long-term goal is not simply to finish a project, but to understand the engineering decisions behind it and be able to explain how the system works.
