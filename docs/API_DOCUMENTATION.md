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

### Query Parameters

| Parameter | Description | Default |
|---|---|---|
| `page` | Page number, starting at 0 | 0 |
| `size` | Results per page, between 1 and 50 | 10 |
| `opportunityType` | Filter by opportunity type | None |
| `workMode` | Filter by work arrangement | None |
| `availabilityStatus` | Filter by availability | None |

Results are sorted alphabetically by title.

### Supported Filter Values

**Opportunity Type**
- `INTERNSHIP`
- `RESEARCH`
- `FELLOWSHIP`
- `PROGRAM`
- `OTHER`

**Work Mode**
- `REMOTE`
- `HYBRID`
- `ON_SITE`
- `UNKNOWN`

**Availability Status**
- `OPEN`
- `CLOSED`
- `EXPIRED`
- `UNKNOWN`

### Combining Filters

Multiple filters can be supplied in the same request.

Combined filters use **AND logic**. An opportunity must match every supplied filter to appear in the results.

Examples:

Filter by opportunity type:

`GET /api/v1/opportunities?opportunityType=INTERNSHIP`

Filter by work mode:

`GET /api/v1/opportunities?workMode=REMOTE`

Filter by availability:

`GET /api/v1/opportunities?availabilityStatus=OPEN`

Combine two filters:

`GET /api/v1/opportunities?opportunityType=INTERNSHIP&workMode=HYBRID`

Combine all three filters:

`GET /api/v1/opportunities?opportunityType=INTERNSHIP&workMode=HYBRID&availabilityStatus=OPEN`

### Example cURL Request

```bash
curl "http://localhost:8080/api/v1/opportunities?opportunityType=INTERNSHIP&workMode=HYBRID&availabilityStatus=UNKNOWN"
