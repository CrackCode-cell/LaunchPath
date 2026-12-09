# LaunchPath API Documentation

## Overview

LaunchPath exposes a REST API through the Spring Boot backend.

Base path:

```text
/api/v1
```

The API supports opportunity discovery, organization management, and administrative opportunity moderation.

## Authentication and Authorization

The application uses Spring Security with HTTP Basic authentication.

- Public GET endpoints support opportunity and organization discovery.
- Administrative and write operations require an authorized administrator.
- Passwords are encoded using BCrypt.
- The application uses stateless API security.
- Administrator credentials are supplied through environment variables.

Required administrator environment variables:

```text
ADMIN_USERNAME
ADMIN_PASSWORD
```

Do not commit real credentials or include them in public documentation.

## Opportunity Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/opportunities` | Browse approved opportunities |
| GET | `/api/v1/opportunities/{id}` | Retrieve an approved opportunity |
| POST | `/api/v1/opportunities` | Create an opportunity |
| PUT | `/api/v1/opportunities/{id}` | Update an opportunity |
| DELETE | `/api/v1/opportunities/{id}` | Delete an opportunity |

Write operations require administrator authorization.

### Opportunity Listing

```http
GET /api/v1/opportunities
```

Supported query parameters include:

| Parameter | Purpose |
|---|---|
| `page` | Requested page index |
| `size` | Number of results per page |
| `search` | Search opportunity listings |
| `opportunityType` | Filter by opportunity type |
| `workMode` | Filter by work arrangement |
| `availabilityStatus` | Filter by availability |
| `sort` | Select supported sorting behavior |

Pagination uses a zero-based page index.

The listing endpoint returns approved opportunities rather than pending submissions.

### Create Opportunity

```http
POST /api/v1/opportunities
```

Example request:

```json
{
  "title": "Software Engineering Intern",
  "description": "An example internship opportunity.",
  "field": "Software Engineering",
  "opportunityType": "INTERNSHIP",
  "workMode": "REMOTE",
  "organizationId": 1,
  "applicationUrl": "https://example.com/apply",
  "deadline": "2027-03-15"
}
```

The example illustrates the request structure. Actual enum values must match the application's enum definitions.

New opportunities enter the pending review workflow.

### Update Opportunity

```http
PUT /api/v1/opportunities/{id}
```

Uses the update request DTO to modify an existing opportunity.

### Delete Opportunity

```http
DELETE /api/v1/opportunities/{id}
```

Deletes the specified opportunity when authorized.

## Organization Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/organizations` | Create an organization |
| GET | `/api/v1/organizations` | Browse organizations |
| GET | `/api/v1/organizations/{id}` | Retrieve an organization |
| GET | `/api/v1/organizations/{organizationId}/opportunities` | Retrieve opportunities for an organization |

Organization creation is a protected write operation.

### Create Organization

```http
POST /api/v1/organizations
```

Example request:

```json
{
  "name": "Example Organization",
  "website": "https://example.com",
  "description": "An example organization."
}
```

### List Organizations

```http
GET /api/v1/organizations
```

Supports pagination and organization sorting.

## Administrative Moderation Endpoints

These endpoints are restricted to authorized administrators.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/admin/opportunities/pending` | Retrieve pending opportunities |
| PATCH | `/api/v1/admin/opportunities/{id}/approve` | Approve an opportunity |
| PATCH | `/api/v1/admin/opportunities/{id}/reject` | Reject an opportunity |

### Retrieve Pending Opportunities

```http
GET /api/v1/admin/opportunities/pending?page=0&size=10
```

Returns a paginated collection of opportunities awaiting review.

### Approve Opportunity

```http
PATCH /api/v1/admin/opportunities/{id}/approve
```

Changes the opportunity's review status to approved.

### Reject Opportunity

```http
PATCH /api/v1/admin/opportunities/{id}/reject
```

Changes the opportunity's review status to rejected.

## Opportunity Review Lifecycle

```text
Opportunity Created
        |
        v
     PENDING
        |
        v
 Administrator Review
      /     \
     v       v
 APPROVED  REJECTED
```

Approved opportunities are available through the public discovery endpoints. Pending and rejected opportunities are not part of the public approved listing.

## Data Transfer Objects

Opportunity creation and update requests contain fields for:
- Title
- Description
- Field
- Opportunity type
- Work mode
- Organization ID
- Application URL
- Deadline

Organization creation requests contain:
- Name
- Website
- Description

Responses use dedicated DTOs rather than exposing persistence entities directly.

## Error Handling

The backend uses centralized exception handling to provide consistent API error responses.

Common error situations include:
- Invalid request data.
- Missing resources.
- Validation failures.
- Unauthorized requests.
- Forbidden administrative operations.

The exact response structure is defined by the application's global exception handler.

## Additional Notes

- The API is versioned under `/api/v1`.
- Pagination is used for collection endpoints.
- Request validation is handled by the backend.
- Authentication and authorization are enforced by Spring Security.
- Refer to the controller and DTO implementations for the authoritative endpoint and field definitions.
