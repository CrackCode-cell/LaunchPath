# LaunchPath

LaunchPath is a student-focused internship and opportunity discovery platform built with Java, Spring Boot, and PostgreSQL.

The goal is to make it easier for high-school seniors, college freshmen, and sophomores to discover internships, research positions, fellowships, and other early-career opportunities.

## Project Goals

- Centralize early-career opportunities.
- Make eligibility requirements easier to understand.
- Organize opportunities by organization, field, type, and work mode.
- Build a backend that can eventually support personalized opportunity matching.

## Technology Stack

- **Language:** Java
- **Backend:** Spring Boot
- **Database:** PostgreSQL
- **Persistence:** Spring Data JPA / Hibernate
- **API:** REST
- **Validation:** Jakarta Bean Validation
- **Testing:** JUnit 5, Mockito, Spring Boot Test, MockMvc

## Architecture

LaunchPath uses a layered backend architecture:

```mermaid
flowchart TD
    A[Client] --> B[REST Controller]
    B --> C[Service Layer]
    C --> D[Repository Layer]
    D --> E[(PostgreSQL Database)]

    C --> F[Business Logic]
    F --> D

    G[Organization] --> H[Opportunity]
    H --> G
```

### Main Backend Layers

| Layer | Responsibility |
|---|---|
| Controller | Receives HTTP requests and returns API responses |
| Service | Handles application logic and coordinates operations |
| Repository | Communicates with the database through Spring Data JPA |
| Entity | Represents persistent database objects |
| DTO | Defines the data accepted and returned by the API |

## Implemented Features

### Opportunity Management

- Create opportunities.
- Retrieve all opportunities.
- Retrieve an opportunity by ID.
- Update opportunities.
- Delete opportunities.
- Paginated opportunity retrieval.
- Filter opportunities by type, work mode, and availability status.
- Combine multiple filters.

### Organization Management

- Create organizations.
- Retrieve all organizations.
- Retrieve an organization by ID.
- Associate opportunities with organizations.
- Retrieve all opportunities belonging to an organization.
- Validate organization references when creating or updating opportunities.

### Validation and Error Handling

- Request validation.
- Centralized exception handling.
- Appropriate HTTP response statuses.
- Handling for missing organizations and opportunities.

### Testing

- Service-layer unit tests.
- Controller tests using MockMvc.
- PostgreSQL integration tests.
- Tests for CRUD operations, filtering, and organization relationships.

## REST API

Base URL:

```text
http://localhost:8080/api/v1
```

### Opportunity Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/opportunities` | Retrieve opportunities |
| GET | `/opportunities/{id}` | Retrieve an opportunity |
| POST | `/opportunities` | Create an opportunity |
| PUT | `/opportunities/{id}` | Update an opportunity |
| DELETE | `/opportunities/{id}` | Delete an opportunity |

#### Opportunity Filtering

The opportunity listing endpoint supports:

| Parameter | Description |
|---|---|
| `page` | Page number |
| `size` | Number of results per page |
| `opportunityType` | Filter by opportunity type |
| `workMode` | Filter by work arrangement |
| `availabilityStatus` | Filter by availability |

Example:

```text
GET /api/v1/opportunities?page=0&size=10&opportunityType=INTERNSHIP&workMode=REMOTE
```

#### Create Opportunity Example

```json
{
  "title": "Software Engineering Intern",
  "description": "An opportunity to work on software projects.",
  "field": "Computer Science",
  "opportunityType": "INTERNSHIP",
  "workMode": "HYBRID",
  "organizationId": "YOUR-ORGANIZATION-UUID",
  "applicationUrl": "https://example.com/apply",
  "deadline": "2027-06-01"
}
```

### Organization Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/organizations` | Create an organization |
| GET | `/organizations` | Retrieve all organizations |
| GET | `/organizations/{id}` | Retrieve an organization |
| GET | `/organizations/{organizationId}/opportunities` | Retrieve an organization's opportunities |

#### Create Organization Example

```json
{
  "name": "Example Technology Company",
  "website": "https://example.com",
  "description": "A technology organization."
}
```

#### Retrieve Organization Opportunities

```text
GET /api/v1/organizations/{organizationId}/opportunities
```

Returns the opportunities associated with that organization.

## Running the Project

### Prerequisites

- Java 17 or compatible JDK
- Maven
- PostgreSQL

### Database Setup

Create a PostgreSQL database named:

```text
launchpath
```

Configure the database connection in:

```text
src/main/resources/application.properties
```

Update the database URL, username, and password to match your local PostgreSQL setup.

The integration tests use a separate database named:

```text
launchpath_test
```

Configure it in:

```text
src/test/resources/application-test.properties
```

### Run the Application

```bash
mvn spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

### Run Tests

```bash
mvn test
```

## Project Roadmap

The architecture will evolve as the project develops.

### Planned Improvements

- Eligibility and matching services.
- Authentication and admin permissions.
- Opportunity verification.
- External data integrations.
- Frontend development.
- Backend and frontend deployment.

### Architecture Maintenance

The architecture diagram will be updated whenever the actual implementation changes. This keeps the documentation aligned with the real system rather than only planned features.

---

## Project Status

LaunchPath currently has a functional Spring Boot backend with PostgreSQL persistence, REST APIs, organization-opportunity relationships, filtering, validation, and automated tests.

Development is ongoing.
