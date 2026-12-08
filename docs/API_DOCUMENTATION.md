# LaunchPath API Documentation

## Base URL

Local development:

`http://localhost:8080`

API prefix:

`/api/v1`

## Authentication and Authorization

LaunchPath uses Spring Security with stateless HTTP Basic authentication.

### Public endpoints

These endpoints are accessible without authentication:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/opportunities` | Browse approved opportunities |
| GET | `/api/v1/opportunities/{id}` | Retrieve an approved opportunity |
| GET | `/api/v1/organizations` | Browse organizations |
| GET | `/api/v1/organizations/{id}` | Retrieve an organization |
| GET | `/api/v1/organizations/{organizationId}/opportunities` | Browse an organization's opportunities |

### Administrator endpoints

These operations require the `ADMIN` role:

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

### Administrator credentials

Administrator credentials are configured through environment variables:

- `ADMIN_USERNAME`
- `ADMIN_PASSWORD`

Local development defaults are configured in the local application profile.

Production credentials must be configured separately. Never use local development defaults in a public deployment.

### Example authenticated request

Set the credentials in your local environment:

```bash
export ADMIN_USERNAME="your-admin-username"
export ADMIN_PASSWORD="your-admin-password"
