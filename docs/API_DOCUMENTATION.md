# LaunchPath — API Documentation

## Base Endpoint

/api/v1/opportunities

## Opportunity Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/v1/opportunities | Retrieve paginated opportunities |
| GET | /api/v1/opportunities/{id} | Retrieve one opportunity |
| POST | /api/v1/opportunities | Create an opportunity |
| PUT | /api/v1/opportunities/{id} | Update an opportunity |
| DELETE | /api/v1/opportunities/{id} | Delete an opportunity |

## 1. Retrieve All Opportunities

GET /api/v1/opportunities

Query parameters:
- page: Page number, starting at 0.
- size: Number of results per page, between 1 and 50.

Results are sorted alphabetically by title.

## 2. Retrieve One Opportunity

GET /api/v1/opportunities/{id}

The ID must be a valid UUID.

## 3. Create an Opportunity

POST /api/v1/opportunities

Example request:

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

## 4. Update an Opportunity

PUT /api/v1/opportunities/{id}

Accepts opportunity details in the same format as
the creation request.

## 5. Delete an Opportunity

DELETE /api/v1/opportunities/{id}

The existing opportunity is removed if found.

## HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Successful request |
| 201 | Opportunity created |
| 204 | Opportunity deleted |
| 400 | Invalid request |
| 404 | Opportunity not found |

## Current Scope

This API focuses on opportunity management.

Student profiles, organization management, authentication,
eligibility matching, and frontend integration are future
development areas.
