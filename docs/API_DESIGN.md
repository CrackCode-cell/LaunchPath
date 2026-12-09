# LaunchPath API Design

## 1. Purpose

The LaunchPath API provides the application interface for opportunity discovery, organization management, and administrative moderation.

The backend is implemented with Spring Boot and exposes versioned REST endpoints.

## 2. API Base Path

```text
/api/v1
```

## 3. Design Approach

The API follows REST-oriented conventions:

- GET retrieves resources.
- POST creates resources.
- PUT updates existing resources.
- PATCH applies targeted state changes.
- DELETE removes resources.

Controllers handle HTTP communication, services implement application logic, and repositories manage persistence.

## 4. Opportunity Resources

The opportunity resource represents an internship or other early-career opportunity.

Core operations:

| Operation | Method | Endpoint |
|---|---|---|
| List opportunities | GET | `/api/v1/opportunities` |
| Retrieve opportunity | GET | `/api/v1/opportunities/{id}` |
| Create opportunity | POST | `/api/v1/opportunities` |
| Update opportunity | PUT | `/api/v1/opportunities/{id}` |
| Delete opportunity | DELETE | `/api/v1/opportunities/{id}` |

The listing endpoint supports:
- Pagination.
- Search.
- Opportunity type filtering.
- Work mode filtering.
- Availability filtering.
- Sorting.

Public opportunity discovery is limited to approved opportunities.

## 5. Organization Resources

Organizations provide a structured way to associate opportunities with the organizations offering them.

| Operation | Method | Endpoint |
|---|---|---|
| Create organization | POST | `/api/v1/organizations` |
| List organizations | GET | `/api/v1/organizations` |
| Retrieve organization | GET | `/api/v1/organizations/{id}` |
| List organization opportunities | GET | `/api/v1/organizations/{organizationId}/opportunities` |

Organization listings support pagination and sorting.

## 6. Administrative Review Resources

The moderation API separates opportunity submission from public availability.

| Operation | Method | Endpoint |
|---|---|---|
| List pending opportunities | GET | `/api/v1/admin/opportunities/pending` |
| Approve opportunity | PATCH | `/api/v1/admin/opportunities/{id}/approve` |
| Reject opportunity | PATCH | `/api/v1/admin/opportunities/{id}/reject` |

These operations require administrator authorization.

## 7. Opportunity Review Workflow

New opportunities enter the PENDING state.

An administrator reviews the submission and either approves or rejects it.

Only approved opportunities are exposed through public discovery endpoints.

This workflow provides a basic moderation boundary between opportunity creation and public listing.

## 8. Pagination and Sorting

Collection endpoints use page-based pagination.

The `page` parameter represents a zero-based page index. The `size` parameter controls the requested page size.

Sorting is supported for opportunity and organization collections.

Supported sort fields and parameter formats should follow the corresponding controller and service implementations.

## 9. Request and Response Design

The API uses dedicated DTOs for incoming requests and outgoing responses.

This approach:
- Separates API contracts from persistence entities.
- Supports request validation.
- Reduces direct exposure of internal entity structure.
- Makes API behavior easier to maintain.

## 10. Validation and Errors

Request validation is handled by Jakarta Validation.

Centralized exception handling provides consistent error responses for invalid input and application errors.

## 11. Security

Spring Security provides:
- HTTP Basic authentication.
- BCrypt password encoding.
- Stateless API security.
- Administrator role checks for protected operations.

Public discovery endpoints remain accessible without administrator credentials.

## 12. Versioning

The `/api/v1` prefix provides a version boundary for future API evolution.

Breaking API changes can be introduced through a new version rather than silently changing existing contracts.
