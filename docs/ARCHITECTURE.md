# LaunchPath Architecture

## 1. Overview

LaunchPath is a full-stack application built around a Spring Boot REST API, PostgreSQL database, and React frontend.

The backend follows a layered architecture. The frontend communicates with the backend through HTTP requests rather than accessing the database directly.

## 2. High-Level Architecture

```text
                 User
                   |
                   v
             React Frontend
                   |
             HTTP Requests
                   |
                   v
           Spring Boot REST API
                   |
                   v
             Controllers
                   |
                   v
               Services
                   |
                   v
             Repositories
                   |
                   v
              PostgreSQL
```

## 3. Backend Architecture

The backend is organized by application domain and responsibility.

### Controller Layer

Controllers expose REST endpoints and handle incoming HTTP requests.

Responsibilities:
- Map HTTP requests to application operations.
- Receive request DTOs.
- Return response DTOs.
- Delegate business logic to services.

### Service Layer

Services contain application logic.

Responsibilities:
- Coordinate business operations.
- Apply opportunity and organization rules.
- Manage opportunity review transitions.
- Coordinate repository operations.

### Repository Layer

Repositories use Spring Data JPA to access persisted data.

Responsibilities:
- Retrieve entities.
- Save and update records.
- Delete records.
- Support query and filtering operations.

### DTOs

Request and response DTOs define the API boundary.

They help separate external API contracts from internal persistence entities and support request validation.

### Exception Handling

The common exception-handling package provides centralized API error handling.

## 4. Domain Structure

### Opportunity

Represents an opportunity available for discovery.

It includes information such as its title, description, field, type, work mode, organization association, application URL, deadline, availability, and review status.

### Organization

Represents an organization associated with opportunities.

An organization can be associated with multiple opportunities.

## 5. Frontend Architecture

The frontend uses React and Vite.

The main application is organized around:
- Application entry point.
- Main application component.
- API integration module.
- Shared styling.
- Static assets.

The frontend requests data from the Spring Boot API and presents opportunity information to users.

## 6. Security Architecture

Spring Security protects application operations.

Current security design includes:
- HTTP Basic authentication.
- BCrypt password encoding.
- Stateless request handling.
- Administrator role authorization.
- Public GET access for discovery endpoints.
- Protected administrative and write operations.
- CORS configuration.

The current administrator account configuration is in-memory and environment-based. Persistent user management is not implemented.

## 7. Testing Architecture

The backend uses:
- JUnit 5.
- Mockito.
- Spring Boot Test.
- MockMvc.

Test coverage includes service behavior, controller behavior, persistence integration, sorting, and security.

## 8. Deployment Preparation

The repository includes deployment preparation such as:
- Dockerfile.
- Docker ignore configuration.
- Environment variable example file.
- Render blueprint.
- Deployment documentation.

These files prepare the project for deployment but do not mean a public production deployment is already active.

## 9. Design Principles

The architecture emphasizes:
- Separation of concerns.
- Maintainable domain organization.
- Clear API boundaries.
- Reusable service logic.
- Persistent relational data.
- Explicit authorization boundaries.
- Testable backend components.

## 10. Future Architectural Extensions

Potential future improvements include persistent administrator accounts, student accounts, automated opportunity collection, and more advanced eligibility matching.

These are outside the current MVP architecture.
