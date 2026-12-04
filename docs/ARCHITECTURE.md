# LaunchPath — System Architecture

## 1. Overview

LaunchPath is being developed as a Java Spring Boot backend using a layered architecture.

The purpose of this structure is to give each part of the application a clear responsibility.

The current design follows this general flow:

Client
  |
  v
REST Controller
  |
  v
Service Layer
  |
  v
Repository Layer
  |
  v
Database

This separation helps keep the application organized, maintainable, and easier to test.

## 2. Technology Stack

| Technology | Purpose |
| --- | --- |
| Java 17 | Main programming language |
| Spring Boot 3.4.4 | Backend framework |
| Maven | Build and dependency management |
| Spring Web | REST API development |
| Spring Data JPA | Database persistence |
| Hibernate / JPA | Object-relational mapping |
| Jakarta Validation | Request validation |
| PostgreSQL | Planned relational database |
| Spring Boot Test | Testing framework |

## 3. Current Package Structure

```text
src/main/java/com/launchpath/
|
├── LaunchPathApplication.java
|
└── opportunity/
    ├── AvailabilityStatus.java
    ├── Opportunity.java
    ├── OpportunityController.java
    ├── OpportunityNotFoundException.java
    ├── OpportunityRepository.java
    ├── OpportunityResponse.java
    ├── OpportunityService.java
    ├── OpportunityType.java
    ├── WorkMode.java
    |
    └── dto/
        └── CreateOpportunityRequest.java
