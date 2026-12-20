# LaunchPath API Documentation

## Overview

LaunchPath provides a REST API for discovering early-career opportunities,
managing organizations, and reviewing submitted opportunities.

**API base path:** `/api/v1`

## Authentication and authorization

The backend uses Spring Security with stateless HTTP Basic authentication.

| Access level | Capabilities |
|---|---|
| Anonymous visitor | Read approved opportunities and organizations |
| Administrator | Create, update, and delete opportunities and organizations |
| Administrator | View pending submissions and approve or reject them |

Administrator credentials are configured through environment-based application
properties. Passwords are encoded with BCrypt.

Never commit real credentials or include them in public documentation.

## Pagination

Collection endpoints use zero-based pagination.

| Parameter | Default | Description |
|---|---:|---|
| `page` | `0` | Zero-based page index |
| `size` | `10` | Number of results; maximum 50 |

Paginated responses use this structure:

```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "last": true
}
```

## Admin moderation summary

Returns the number of opportunities in each moderation status.

**Endpoint:** `GET /api/v1/admin/opportunities/summary`

**Example response:**
```json
{
  "pending": 1,
  "approved": 1,
  "rejected": 1
}
```

## Moderation history

### Get opportunity moderation history

**Endpoint:** `GET /api/v1/admin/opportunities/{id}/history`

**Authentication:** Administrator required.

Returns a paginated history of moderation decisions for the specified
opportunity. Records are ordered by review timestamp, newest first.

| Parameter | Required | Default | Description |
|---|---|---:|---|
| `id` | Yes | — | Opportunity UUID in the URL |
| `page` | No | `0` | Zero-based page index |
| `size` | No | `10` | Number of records per page; maximum 50 |
| `reviewedBy` | No | — | Filter by reviewer username; case-insensitive |
| `decision` | No | — | Filter by final decision: `APPROVED` or `REJECTED` |

Reviewer and decision filters can be used independently or together.

**Example request:**

```http
GET /api/v1/admin/opportunities/OPPORTUNITY_UUID/history?page=0&size=2
