# Deployment and Production Readiness

LaunchPath is configured for local development. Neon and Render hosting are intentionally deferred.

## API security
Public visitors can read opportunity and organization endpoints.
Admin authentication is required for opportunity and organization writes and all `/api/v1/admin/**` routes.
The API uses HTTP Basic authentication and BCrypt password encoding.

## Production environment variables
Required: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `ADMIN_USERNAME`,
`ADMIN_PASSWORD`, and `APP_CORS_ALLOWED_ORIGIN`.
Optional: `DB_POOL_SIZE` (defaults to 5).

Use HTTPS for all public production traffic. Set secrets in the hosting provider,
not in Git or source files.

## Before public hosting
- Create the hosted PostgreSQL database.
- Set strong, unique admin credentials.
- Configure the exact frontend origin for CORS.
- Configure the frontend API URL.
- Introduce and test database migrations such as Flyway.
- Rotate any database password previously committed to Git history.
