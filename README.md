# LaunchPath

LaunchPath is a full-stack opportunity discovery platform designed to help high-school seniors, college freshmen, and sophomores discover internships, research positions, fellowships, and other early-career opportunities.

The project focuses on making opportunity discovery more organized through searchable listings, structured opportunity information, organization relationships, and an administrative review process.

## Technology Stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Backend | Spring Boot 3.4.4 |
| API | Spring Web / REST |
| Database | PostgreSQL |
| Persistence | Spring Data JPA / Hibernate |
| Security | Spring Security, HTTP Basic, BCrypt |
| Frontend | React 19, JavaScript |
| Frontend tooling | Vite |
| Styling | CSS |
| Build | Maven, npm |
| Testing | JUnit 5, Mockito, Spring Boot Test, MockMvc |
| Containerization | Docker |

## Implemented Features

### Opportunity Discovery

- Browse approved opportunities.
- Search by opportunity title, description, and organization name.
- Filter by opportunity type, work mode, and availability.
- Combine multiple filters.
- Sort by title or deadline.
- Paginate opportunity results.
- View opportunity details.
- Follow external application links.

### Organization Management

- Create organizations through the administrator API.
- Retrieve organizations with pagination and sorting.
- Retrieve an organization by UUID.
- Associate opportunities with organizations.
- Browse approved opportunities belonging to an organization.

### Administrative Review

- New opportunities enter the `PENDING` review state.
- Administrators can view pending opportunities.
- Administrators can approve or reject pending opportunities.
- Public opportunity endpoints expose approved opportunities only.
- Reviewed opportunities cannot be reviewed again.

### Security

- Stateless HTTP Basic authentication.
- BCrypt password encoding.
- Public read access to opportunity and organization endpoints.
- Administrator-only write operations.
- Administrator-only review endpoints.
- Unauthorized requests receive `401`; insufficient permissions receive `403`.

The current MVP uses an in-memory administrator account rather than a persistent multi-user account system.

### Reliability and Testing

- Request validation using Jakarta Bean Validation.
- Centralized exception handling.
- Service-layer unit tests.
- Controller tests using MockMvc.
- PostgreSQL integration tests.
- Security integration tests.

### Frontend

- Responsive opportunity discovery interface.
- Search and filtering controls.
- Sorting and pagination.
- Opportunity detail modal.
- Loading, error, and empty-result states.
- External application links.

## Architecture

LaunchPath uses a layered Spring Boot backend and a React frontend.

```mermaid
flowchart TD
    A[React Frontend] --> B[REST API]
    B --> C[Spring Security]
    C --> D[Controllers]
    D --> E[Service Layer]
    E --> F[Repository Layer]
    F --> G[(PostgreSQL)]
```

The backend separates responsibilities:

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and responses |
| Service | Implements application and business logic |
| Repository | Handles database access |
| Entity | Represents persistent database records |
| DTO | Defines API request and response data |
| Security | Controls access to API endpoints |

## Repository Structure

```text
LaunchPath/
├── src/
│   ├── main/
│   │   ├── java/com/launchpath/
│   │   └── resources/
│   └── test/
├── frontend/
│   ├── public/
│   └── src/
├── docs/
├── Dockerfile
├── render.yaml
├── pom.xml
└── README.md
```

## Running Locally

### Prerequisites

- Java 17
- Maven
- PostgreSQL
- Node.js and npm

### 1. Configure PostgreSQL

Create the development database and configure the local Spring profile.

Follow [Database Setup](docs/DATABASE_SETUP.md).

The local configuration file is:

`src/main/resources/application-local.properties`

This file is intentionally excluded from Git so local credentials are not committed.

### 2. Start the Backend

From the repository root:

```bash
mvn spring-boot:run
```

The backend runs at:

`http://localhost:8080`

### 3. Start the Frontend

In another terminal:

```bash
cd frontend
npm ci
npm run dev
```

The frontend runs at:

`http://localhost:5173`

Vite proxies local `/api` requests to the Spring Boot backend.

### 4. Run Backend Tests

From the repository root:

```bash
mvn test
```

The test profile uses a separate PostgreSQL test database. See the database setup guide.

### 5. Run Frontend Checks

From the `frontend` directory:

```bash
npm run lint
npm run build
```

## API Documentation

The API uses the `/api/v1` prefix.

See [API Documentation](docs/API_DOCUMENTATION.md) for endpoint details, request examples, pagination, filtering, and authentication requirements.

## Additional Documentation

- [Project Overview](docs/PROJECT_OVERVIEW.md)
- [Architecture](docs/ARCHITECTURE.md)
- [System Design](docs/SYSTEM_DESIGN.md)
- [API Design](docs/API_DESIGN.md)
- [API Documentation](docs/API_DOCUMENTATION.md)
- [Database Design](docs/DATABASE_DESIGN.md)
- [Database Setup](docs/DATABASE_SETUP.md)
- [Frontend Guide](docs/FRONTEND_GUIDE.md)
- [Development Notes](docs/DEVELOPMENT_NOTES.md)
- [Deployment](docs/DEPLOYMENT.md)
- [Project Progress](docs/PROJECT_PROGRESS.md)
- [Roadmap](docs/ROADMAP.md)

## Project Status

The 16-phase development program produced a functional full-stack MVP with a Spring Boot backend, PostgreSQL persistence, a React frontend, administrative API security, opportunity review workflows, and automated tests.

The application has been built and tested locally. Public hosting through Neon and Render has intentionally been deferred.

Features such as automated opportunity ingestion, URL verification, duplicate detection, eligibility matching, and persistent student accounts are outside the current MVP scope.
