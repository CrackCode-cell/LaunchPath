# LaunchPath

LaunchPath is a full-stack opportunity discovery platform designed to help high-school seniors and early-year college students find internships and other early-career opportunities.

The project focuses on making opportunities easier to discover, evaluate, and manage, with particular attention to transparent eligibility information for students who are early in their academic careers.

## Project Status

The core MVP implementation is complete. The application includes a Spring Boot REST API, PostgreSQL persistence, a React frontend, opportunity search and filtering, organization management, and an admin review workflow.

Deployment preparation is in place, but the application has not yet been deployed publicly.

## Technology Stack

### Backend
- Java 17
- Spring Boot 3.4.4
- Spring Web
- Spring Data JPA
- Spring Security
- Jakarta Bean Validation
- Maven

### Database
- PostgreSQL
- Hibernate / JPA

### Frontend
- React 19
- Vite 8
- JavaScript
- CSS
- Fetch API

### Testing
- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc

## Current Features

### Opportunity discovery
- Browse approved opportunities.
- Search opportunities.
- Filter by opportunity type, work mode, and availability status.
- Sort opportunity results.
- Navigate paginated results.
- View individual opportunity details.

### Organization management
- Create and browse organizations.
- View organization details.
- Browse opportunities associated with an organization.
- Paginate and sort organization results.

### Admin review workflow
- Newly submitted opportunities enter a pending review state.
- Administrators can view pending opportunities.
- Administrators can approve or reject submissions.
- Public opportunity endpoints expose approved opportunities.

### Security
- HTTP Basic authentication for protected operations.
- BCrypt password encoding.
- Role-based authorization for administrative operations.
- Environment-based admin credentials.
- CORS configuration.
- Stateless REST API security configuration.

### Frontend
- React-based opportunity discovery interface.
- API integration with the Spring Boot backend.
- Search, filtering, sorting, and pagination.
- Opportunity detail view.
- Responsive styling.

## Architecture

LaunchPath uses a layered backend architecture:

```text
React Frontend
      |
      v
Spring Boot REST API
      |
      v
Controllers
      |
      v
Services
      |
      v
Repositories
      |
      v
PostgreSQL
```

The backend separates opportunity, organization, configuration, common response, and exception-handling responsibilities.

## Repository Structure

```text
LaunchPath/
├── src/
│   ├── main/
│   │   ├── java/com/launchpath/
│   │   └── resources/
│   └── test/
├── frontend/
│   └── src/
├── docs/
├── Dockerfile
├── .dockerignore
├── .env.example
├── render.yaml
└── pom.xml
```

## Running Locally

### Backend

Requirements:
- Java 17
- Maven
- PostgreSQL

Create the local PostgreSQL database and configure the application using your local environment-specific configuration.

Then run:

```bash
./mvnw spring-boot:run
```

The API uses the `/api/v1` base path.

### Frontend

In another terminal:

```bash
cd frontend
npm install
npm run dev
```

The frontend development server will display its local URL in the terminal.

See the documentation for additional setup details.

## Testing

Run backend tests with:

```bash
./mvnw test
```

Frontend checks:

```bash
cd frontend
npm run lint
npm run build
```

## Documentation

Additional project documentation is available in `docs/`:

- [Project Overview](docs/PROJECT_OVERVIEW.md)
- [Project Progress](docs/PROJECT_PROGRESS.md)
- [Roadmap](docs/ROADMAP.md)
- [Architecture](docs/ARCHITECTURE.md)
- [System Design](docs/SYSTEM_DESIGN.md)
- [Database Design](docs/DATABASE_DESIGN.md)
- [Database Setup](docs/DATABASE_SETUP.md)
- [API Design](docs/API_DESIGN.md)
- [API Documentation](docs/API_DOCUMENTATION.md)
- [Frontend Guide](docs/FRONTEND_GUIDE.md)
- [Deployment Guide](docs/DEPLOYMENT.md)
- [Development Notes](docs/DEVELOPMENT_NOTES.md)

## Current Scope and Future Work

The current MVP focuses on opportunity discovery, organization records, and administrative review.

Potential future improvements include:
- Student accounts and saved opportunities.
- Persistent administrator account management.
- Automated opportunity collection from official sources.
- Duplicate detection and expiration management.
- More detailed eligibility matching.
- Production deployment and operational monitoring.

These are future improvements, not features currently claimed as implemented.

## Project Goal

LaunchPath aims to make early-career opportunities more accessible and understandable for students who are beginning their academic and professional journeys.

## Deployment Status

LaunchPath's backend is deployed on Render and connected to a
hosted PostgreSQL database on Neon.

- Backend: Deployed
- Database: Neon PostgreSQL
- Frontend: Pending deployment
- Production verification: In progress

The application is built with React, Java Spring Boot,
and PostgreSQL.
