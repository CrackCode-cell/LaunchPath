# LaunchPath Development Notes

## 1. Project Summary

LaunchPath is a full-stack opportunity discovery platform for high-school seniors and early-year college students.

The MVP includes a Spring Boot backend, PostgreSQL persistence, a React frontend, organization management, opportunity discovery, and administrative moderation.

## 2. Technology Stack

### Backend
- Java 17
- Spring Boot 3.4.4
- Spring Web
- Spring Data JPA
- Spring Security
- Jakarta Validation
- Maven

### Database
- PostgreSQL
- Hibernate

### Frontend
- React 19
- Vite 8
- JavaScript
- CSS

### Testing
- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc

## 3. Backend Package Organization

The backend uses domain-oriented packages.

Important areas include:

```text
com.launchpath
├── common
├── config
├── exception
├── opportunity
└── organization
```

The opportunity domain contains its controller, service, repository, entity, DTOs, enums, and administrative controller.

The organization domain contains its entity, controller, service, repository, and DTOs.

## 4. Architectural Decisions

### Layered architecture

The backend separates HTTP handling, business logic, and persistence.

This improves maintainability and makes individual components easier to test.

### DTO-based API boundaries

Request and response DTOs separate external API contracts from JPA entities.

### Separate organization records

Organizations are modeled independently from opportunities. This supports multiple opportunities associated with one organization.

### Administrative moderation

New opportunities enter a pending review state. Administrative approval controls whether an opportunity appears in public discovery.

### Pagination and sorting

Collection endpoints support paginated retrieval and sorting to make larger result sets manageable.

## 5. Security Decisions

The backend uses Spring Security with:
- HTTP Basic authentication.
- BCrypt password encoding.
- Stateless REST API configuration.
- Administrator role authorization.
- Environment-based administrator credentials.

The current administrator configuration is in-memory. Persistent account management is a future improvement.

## 6. Local Development

Backend:

```bash
./mvnw spring-boot:run
```

Backend tests:

```bash
./mvnw test
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

Frontend checks:

```bash
npm run lint
npm run build
```

## 7. Database Notes

Local development uses PostgreSQL database `launchpath`.

Automated tests use the separate `launchpath_test` database.

Local credentials and environment-specific configuration should not be committed.

## 8. Deployment Preparation

The repository includes:
- Dockerfile.
- `.dockerignore`.
- `.env.example`.
- `render.yaml`.
- Deployment documentation.

These files prepare the project for deployment. They do not indicate that the application is already running in production.

## 9. Current Limitations

The current MVP does not include:
- Student account management.
- Saved opportunities.
- Persistent administrator accounts.
- Automated opportunity ingestion.
- Automated duplicate detection.
- Automated eligibility matching.
- Production monitoring.

## 10. Development Priorities

The next priorities are:
1. Complete documentation consistency review.
2. Review repository security and configuration.
3. Commit final documentation changes.
4. Deploy the backend and database.
5. Deploy the frontend.
6. Verify the live application.

Future feature development should follow after the MVP is deployed and reviewed.
