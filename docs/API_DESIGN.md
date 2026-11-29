# Proposed REST API

Base path: /api/v1

## Public Endpoints

GET /opportunities
GET /opportunities/{id}
GET /organizations/{id}
GET /filters
GET /preparation-resources

## Planned Admin Endpoints

POST /admin/opportunities
PATCH /admin/opportunities/{id}
POST /admin/opportunities/{id}/review

## API Principles
- Validate incoming data.
- Use pagination.
- Filter on the server.
- Return DTOs.
- Use consistent HTTP status codes.
- Protect administrative endpoints.
