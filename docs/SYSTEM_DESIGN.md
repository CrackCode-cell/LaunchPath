# LaunchPath System Design

## 1. System Overview

LaunchPath is a full-stack opportunity discovery application.

The system consists of:
1. A React frontend.
2. A Spring Boot REST API.
3. A PostgreSQL database.
4. An administrative review workflow.

The frontend communicates with the backend over HTTP. The backend handles application logic and database access.

## 2. System Architecture

```text
+--------------------------+
|          User            |
+--------------------------+
             |
             v
+--------------------------+
|      React Frontend      |
|                          |
| Search / Filters         |
| Opportunity Listings     |
| Opportunity Details      |
+--------------------------+
             |
             v
+--------------------------+
|     Spring Boot API      |
+--------------------------+
             |
             v
+--------------------------+
|       Controllers        |
+--------------------------+
             |
             v
+--------------------------+
|         Services         |
+--------------------------+
             |
             v
+--------------------------+
|       Repositories       |
+--------------------------+
             |
             v
+--------------------------+
|       PostgreSQL         |
+--------------------------+
```

## 3. Opportunity Discovery Flow

1. A user opens the React application.
2. The frontend requests opportunity data from the API.
3. The controller receives the request.
4. The service applies the relevant application logic.
5. The repository retrieves matching records.
6. PostgreSQL provides the persisted data.
7. The API returns response DTOs.
8. The frontend renders the opportunity results.

Search, filtering, sorting, and pagination are supported by the opportunity API.

## 4. Organization Data Flow

Organizations are stored separately from opportunities.

An opportunity is associated with an organization through the domain relationship.

The API supports organization retrieval and organization-specific opportunity lookup.

## 5. Administrative Review Flow

New opportunities enter a pending review state.

An authorized administrator can:
- Retrieve pending opportunities.
- Approve an opportunity.
- Reject an opportunity.

Public discovery endpoints expose approved opportunities.

The review workflow separates administrative operations from public browsing.

## 6. Security Design

The backend uses Spring Security.

Current security controls include:
- HTTP Basic authentication.
- BCrypt password encoding.
- Stateless API configuration.
- Administrator role authorization.
- CORS configuration.

The current administrator account is configured in memory using environment-based credentials. Persistent user account management is not part of the MVP.

## 7. Error Handling

The backend includes centralized exception handling.

This allows application errors, missing resources, and validation failures to be handled consistently at the API boundary.

## 8. Testing Strategy

The backend testing strategy includes:
- Service unit tests.
- Controller tests.
- Integration tests.
- Sorting tests.
- Security integration tests.

The frontend includes linting and production build verification.

## 9. Deployment Design

The repository contains deployment preparation for a containerized backend and Render-based hosting.

The intended production architecture includes:
- Hosted PostgreSQL.
- Deployed Spring Boot backend.
- Deployed React frontend.
- Environment-based configuration.
- HTTPS-enabled public access.

Production deployment and live environment verification remain outstanding.

## 10. Current Limitations

The current system does not yet include:
- Student accounts.
- Saved opportunities.
- Automated external opportunity ingestion.
- Automatic duplicate detection.
- Automated eligibility matching.
- Persistent administrator accounts.
- Production monitoring.

These capabilities are potential future extensions rather than current system behavior.
