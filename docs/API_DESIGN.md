# LaunchPath API Design

## Overview

LaunchPath exposes a REST API under the `/api/v1` prefix.

The API supports opportunity discovery, organization information, and administrative opportunity management.

The implementation uses Spring MVC controllers, request and response DTOs, service-layer business logic, and centralized exception handling.

## Public Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/opportunities` | Browse approved opportunities |
| GET | `/api/v1/opportunities/{id}` | Retrieve an approved opportunity |
| GET | `/api/v1/organizations` | Browse organizations |
| GET | `/api/v1/organizations/{id}` | Retrieve an organization |
| GET | `/api/v1/organizations/{organizationId}/opportunities` | Browse an organization's approved opportunities |

## Administrator Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/opportunities` | Create an opportunity |
| PUT | `/api/v1/opportunities/{id}` | Update an opportunity |
| DELETE | `/api/v1/opportunities/{id}` | Delete an opportunity |
| POST | `/api/v1/organizations` | Create an organization |
| GET | `/api/v1/admin/opportunities/pending` | View pending opportunities |
| PATCH | `/api/v1/admin/opportunities/{id}/approve` | Approve an opportunity |
| PATCH | `/api/v1/admin/opportunities/{id}/reject` | Reject an opportunity |

## Discovery Parameters

The opportunity listing endpoint supports:

- Pagination through `page` and `size`.
- Filtering through `opportunityType`, `workMode`, and `availabilityStatus`.
- Search through `search`.
- Sorting through `sortBy` and `direction`.

Search covers opportunity titles, descriptions, and organization names.

Opportunity sorting supports `title` and `deadline`.

Organization listing supports pagination and sorting by name.

## API Design Principles

- Validate incoming request data.
- Use DTOs instead of exposing persistence entities.
- Keep business logic in the service layer.
- Use pagination for collection endpoints.
- Perform filtering and sorting on the server.
- Use UUIDs for resource identifiers.
- Return appropriate HTTP status codes.
- Protect administrative operations with role-based authorization.
- Keep public opportunity discovery limited to approved listings.

## Authentication

Spring Security protects administrator operations using stateless HTTP Basic authentication.

The current MVP uses an in-memory administrator account with BCrypt password encoding.

Persistent student accounts and multi-user account management are not implemented.

## Review Workflow

New opportunities enter the `PENDING` state.

Administrators can approve or reject pending opportunities.

Only approved opportunities are returned by public opportunity endpoints.

See [API Documentation](API_DOCUMENTATION.md) for request examples and response details.
