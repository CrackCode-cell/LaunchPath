# LaunchPath — API Documentation

## Base Endpoint

`/api/v1/opportunities`

## Opportunity Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/opportunities` | Retrieve paginated opportunities |
| GET | `/api/v1/opportunities/{id}` | Retrieve one opportunity |
| POST | `/api/v1/opportunities` | Create an opportunity |
| PUT | `/api/v1/opportunities/{id}` | Update an opportunity |
| DELETE | `/api/v1/opportunities/{id}` | Delete an opportunity |

## 1. Retrieve All Opportunities

`GET /api/v1/opportunities`

Query parameters:

- `page`: Page number, starting at 0. Defaults to 0.
- `size`: Number of results per page, between 1 and 50. Defaults to 10.

Results are sorted alphabetically by title.

Example request:

`GET /api/v1/opportunities?page=0&size=10`

Example response:

```json
{
  "content": [
    {
      "id": "783d78ee-50b9-4b38-b938-fc66360eaa07",
      "title": "Software Engineering Intern",
      "description": "An early-career software engineering opportunity.",
      "field": "Software Engineering",
      "opportunityType": "INTERNSHIP",
      "workMode": "HYBRID",
      "availabilityStatus": "UNKNOWN",
      "organizationName": "Example Organization",
      "applicationUrl": "https://example.com/apply",
      "deadline": "2027-03-15"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "last": true
}
```

Pagination metadata:

- `content`: Opportunities on the current page.
- `page`: Current page number.
- `size`: Requested page size.
- `totalElements`: Total number of opportunities.
- `totalPages`: Total number of available pages.
- `last`: Whether this is the final page.

## 2. Retrieve One Opportunity

`GET /api/v1/opportunities/{id}`

The ID must be a valid UUID.

Returns the requested opportunity.

## 3. Create an Opportunity

`POST /api/v1/opportunities`

Example request:

```json
{
  "title": "Software Engineering Intern",
  "description": "An early-career software engineering opportunity.",
  "field": "Software Engineering",
  "opportunityType": "INTERNSHIP",
  "workMode": "HYBRID",
  "organizationName": "Example Organization",
  "applicationUrl": "https://example.com/apply",
  "deadline": "2027-03-15"
}
```

Returns the created opportunity with HTTP 201.

## 4. Update an Opportunity

`PUT /api/v1/opportunities/{id}`

Accepts opportunity details in the same format as the creation request.

Returns the updated opportunity.

## 5. Delete an Opportunity

`DELETE /api/v1/opportunities/{id}`

The existing opportunity is removed if found.

Returns HTTP 204 when successful.

## HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Successful request |
| 201 | Opportunity created |
| 204 | Opportunity deleted |
| 400 | Invalid request or validation error |
| 404 | Opportunity not found |

## Current Scope

This API focuses on opportunity management.

Student profiles, organization management, authentication, eligibility matching, and frontend integration are future development areas.
