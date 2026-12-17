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
