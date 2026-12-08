# LaunchPath — Deployment and Production Readiness

## 1. Current Status

LaunchPath has local development and production-oriented configuration prepared.

The application has not yet been deployed publicly.

The planned hosting approach is:

- Neon for hosted PostgreSQL.
- Render for the Spring Boot backend.
- Render static hosting for the React frontend.

The repository includes a Dockerfile and Render blueprint.

## 2. Application Profiles

The application uses Spring profiles to separate local and production configuration.

The default profile is `local`.

Production can be activated with:

```text
SPRING_PROFILES_ACTIVE=prod
```

The production configuration reads database, administrator, and CORS settings from environment variables.

## 3. Production Environment Variables

The backend expects the following environment variables:

| Variable | Purpose |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Activates the production profile |
| `DB_URL` | PostgreSQL JDBC connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `ADMIN_USERNAME` | Administrator username |
| `ADMIN_PASSWORD` | Administrator password |
| `APP_CORS_ALLOWED_ORIGIN` | Allowed frontend origin |
| `DB_POOL_SIZE` | Database connection pool size |

The frontend uses:

| Variable | Purpose |
|---|---|
| `VITE_API_BASE_URL` | Backend API base URL |

Set production secrets through the hosting provider's environment configuration.

Do not commit real credentials to Git.

## 4. Security Considerations

- Use HTTPS for public traffic.
- Configure strong, unique administrator credentials.
- Never use local development credentials in production.
- Restrict CORS to the actual frontend origin.
- Keep database credentials out of source control.
- Rotate any database credentials that may have been committed to Git history.
- Review HTTP Basic authentication and administrator access before public release.

The current administrator account is in memory. Persistent user and administrator account management is outside the current MVP scope.

## 5. Database Considerations

The current production profile uses PostgreSQL and Hibernate schema management.

Before public deployment:

- Create the hosted PostgreSQL database.
- Configure its connection URL and credentials.
- Review the current database schema.
- Introduce and test versioned database migrations, such as Flyway.
- Verify that the application can connect to the hosted database.

Do not assume that local database data will automatically be transferred to the hosted database.

## 6. CORS Configuration

The backend uses a configurable allowed origin.

Set `APP_CORS_ALLOWED_ORIGIN` to the exact deployed frontend origin.

The frontend API URL must point to the deployed backend.

## 7. Render Configuration

The repository includes `render.yaml`, which describes the backend and static frontend services.

The backend is configured to use the Dockerfile.

The frontend is built using npm and published from its `dist` directory.

Review service names, generated hostnames, environment variables, and CORS values before creating the hosted services.

## 8. Final Deployment Verification

After deployment, verify:

- The backend starts successfully.
- The backend connects to the hosted PostgreSQL database.
- Public opportunity and organization GET endpoints work.
- Administrator authentication works.
- Unauthorized write requests are rejected.
- Authorized administrator operations work.
- The frontend can communicate with the backend.
- Search, filters, sorting, and pagination work.
- CORS allows the deployed frontend.
- No secrets appear in public source files or logs.
