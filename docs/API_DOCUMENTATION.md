# LaunchPath API Documentation

## Base URL

Local backend:

`http://localhost:8080`

API prefix:

`/api/v1`

## Authentication and Authorization

LaunchPath uses stateless HTTP Basic authentication.

Public visitors can read approved opportunities and organization information.

The following operations require an administrator account:

- Creating, updating, and deleting opportunities.
- Creating organizations.
- Viewing pending opportunities.
- Approving and rejecting opportunities.

Administrator passwords are encoded using BCrypt.

Production credentials are supplied through:

- `ADMIN_USERNAME`
- `ADMIN_PASSWORD`

Never use local development credentials in a public deployment.

### Example Authenticated Request

Set credentials in your local shell:

```bash
export ADMIN_USERNAME="your-admin-username"
export ADMIN_PASSWORD="your-admin-password"
```

Retrieve pending opportunities:

```bash
curl -u "$ADMIN_USERNAME:$ADMIN_PASSWORD" \
  "http://localhost:8080/api/v1/admin/opportunities/pending"
```

## Public Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/opportunities` | Browse approved opportunities |
| GET | `/api/v1/opportunities/{id}` | Retrieve an approved opportunity |
| GET | `/api/v1/organizations` | Browse organizations |
| GET | `/api/v1/organizations/{id}` | Retrieve an organization |
| GET | `/api/v1/organizations/{organizationId}/opportunities` | Browse an organization's approved opportunities |

## Administrator Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/opportunities` | Create an opportunity |
| PUT | `/api/v1/opportunities/{id}` | Update an opportunity |
| DELETE | `/api/v1/opportunities/{id}` | Delete an opportunity |
| POST | `/api/v1/organizations` | Create an organization |
| GET | `/api/v1/admin/opportunities/pending` | View pending opportunities |
| PATCH | `/api/v1/admin/opportunities/{id}/approve` | Approve a pending opportunity |
| PATCH | `/api/v1/admin/opportunities/{id}/reject` | Reject a pending opportunity |

Unauthenticated requests to protected endpoints receive `401 Unauthorized`.

Authenticated users without the required role receive `403 Forbidden`.

## Opportunity API

### Browse Opportunities

`GET /api/v1/opportunities`

Query parameters:

| Parameter | Default | Description |
|---|---|---|
| `page` | `0` | Zero-based page number |
| `size` | `10` | Results per page; maximum 50 |
| `opportunityType` | None | Filter by opportunity type |
| `workMode` | None | Filter by work arrangement |
| `availabilityStatus` | None | Filter by availability |
| `search` | None | Search title, description, or organization name |
| `sortBy` | `title` | Sort by `title` or `deadline` |
| `direction` | `asc` | Sort direction: `asc` or `desc` |

Supported opportunity types:

- `INTERNSHIP`
- `RESEARCH`
- `FELLOWSHIP`
- `PROGRAM`
- `OTHER`

Supported work modes:

- `REMOTE`
- `HYBRID`
- `ON_SITE`
- `UNKNOWN`

Supported availability statuses:

- `OPEN`
- `CLOSED`
- `EXPIRED`
- `UNKNOWN`

Multiple filters can be combined. Results must satisfy all supplied filters.

Only opportunities with `APPROVED` review status appear in public results.

Example:

```bash
curl "http://localhost:8080/api/v1/opportunities?page=0&size=10&opportunityType=INTERNSHIP&workMode=REMOTE&sortBy=deadline&direction=asc"
```

Search example:

```bash
curl "http://localhost:8080/api/v1/opportunities?search=software&page=0&size=10"
```

### Retrieve an Opportunity

`GET /api/v1/opportunities/{id}`

Returns an approved opportunity matching the supplied UUID.

### Create an Opportunity

`POST /api/v1/opportunities`

Requires administrator authentication.

Required fields:

- `title`
- `opportunityType`
- `workMode`
- `organizationId`

Optional fields include:

- `description`
- `field`
- `applicationUrl`
- `deadline`

Example request body:

```json
{
  "title": "Software Engineering Intern",
  "description": "Work with a software engineering team.",
  "field": "Software Engineering",
  "opportunityType": "INTERNSHIP",
  "workMode": "REMOTE",
  "organizationId": "YOUR-ORGANIZATION-UUID",
  "applicationUrl": "https://example.com/apply",
  "deadline": "2027-06-01"
}
```

The referenced organization must already exist.

New opportunities are assigned `PENDING` review status and are not visible through public opportunity endpoints until approved.

### Update an Opportunity

`PUT /api/v1/opportunities/{id}`

Requires administrator authentication.

Accepts the opportunity fields used by the creation request.

### Delete an Opportunity

`DELETE /api/v1/opportunities/{id}`

Requires administrator authentication.

## Organization API

### Browse Organizations

`GET /api/v1/organizations`

Query parameters:

| Parameter | Default | Description |
|---|---|---|
| `page` | `0` | Zero-based page number |
| `size` | `10` | Results per page; maximum 50 |
| `sortBy` | `name` | Organization sort field |
| `direction` | `asc` | Sort direction: `asc` or `desc` |

Example:

```bash
curl "http://localhost:8080/api/v1/organizations?page=0&size=10&sortBy=name&direction=asc"
```

### Retrieve an Organization

`GET /api/v1/organizations/{id}`

Returns an organization matching the supplied UUID.

### Browse an Organization's Opportunities

`GET /api/v1/organizations/{organizationId}/opportunities`

Returns approved opportunities associated with the specified organization.

### Create an Organization

`POST /api/v1/organizations`

Requires administrator authentication.

Example request body:

```json
{
  "name": "Example Organization",
  "website": "https://example.com",
  "description": "An example organization."
}
```

The `name` field is required.

## Administrative Review API

All endpoints in this section require administrator authentication.

### View Pending Opportunities

`GET /api/v1/admin/opportunities/pending`

Query parameters:

| Parameter | Default | Constraint |
|---|---:|---|
| `page` | `0` | Minimum 0 |
| `size` | `10` | Between 1 and 50 |

### Approve an Opportunity

`PATCH /api/v1/admin/opportunities/{id}/approve`

Approves a pending opportunity.

### Reject an Opportunity

`PATCH /api/v1/admin/opportunities/{id}/reject`

Rejects a pending opportunity.

Only pending opportunities can be reviewed.

## Pagination Response

Paginated endpoints return a response containing:

- `content`: Results for the current page.
- `page`: Current zero-based page number.
- `size`: Requested page size.
- `totalElements`: Total number of matching records.
- `totalPages`: Total number of pages.
- `last`: Whether the current page is the last page.

## Common HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Request successful |
| 201 | Resource created |
| 204 | Resource deleted successfully |
| 400 | Invalid request or validation failure |
| 401 | Authentication required |
| 403 | Insufficient permissions |
| 404 | Requested resource not found |

## Related Documentation

- [Project README](../README.md)
- [Architecture](ARCHITECTURE.md)
- [Database Setup](DATABASE_SETUP.md)
- [Deployment](DEPLOYMENT.md)
