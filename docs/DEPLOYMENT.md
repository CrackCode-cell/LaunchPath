# LaunchPath Deployment Guide

## 1. Overview

LaunchPath includes initial deployment preparation for a hosted Spring Boot backend and PostgreSQL database.

The repository contains:
- A Dockerfile.
- A `.dockerignore` file.
- An `.env.example` file.
- A Render blueprint.
- Environment-based application configuration.

The application has not yet been publicly deployed. This document describes the intended deployment process and production considerations.

## 2. Intended Hosting Architecture

The planned production architecture is:

```text
User
 |
 v
React Frontend Hosting
 |
 v
Spring Boot Backend on Render
 |
 v
Hosted PostgreSQL Database
```

A hosted PostgreSQL provider such as Neon can provide the production database.

## 3. Prerequisites

Before deployment:
- Review the current Dockerfile.
- Review the Render blueprint.
- Confirm production application configuration.
- Provision a hosted PostgreSQL database.
- Prepare secure environment variables.
- Determine the production frontend hosting provider.
- Confirm the production frontend and backend URLs.

## 4. Database Configuration

Create a separate hosted PostgreSQL database for production.

Configure the backend with the provider's connection details through protected environment variables.

Do not commit production database credentials or connection strings to GitHub.

Production database configuration must be independent of local development and test databases.

## 5. Backend Deployment

The backend is prepared for container-based deployment.

The intended process is:
1. Connect the GitHub repository to the hosting provider.
2. Configure the backend service to build using the repository's Dockerfile.
3. Configure the production database connection.
4. Configure administrator credentials.
5. Configure the production profile and other required environment settings.
6. Deploy the service.
7. Verify API connectivity and protected endpoint behavior.

## 6. Environment Variables

Administrator credentials:

```text
ADMIN_USERNAME
ADMIN_PASSWORD
```

Database connection settings and other environment-specific values must follow the application's Spring configuration and hosting provider requirements.

Use strong, unique production credentials.

Never copy local development passwords into production.

## 7. Frontend Deployment

The React application is located in:

```text
frontend/
```

The frontend should be built using the project's production build command:

```bash
npm run build
```

Configure the frontend's API integration to use the deployed backend address.

The production frontend origin must be permitted by the backend CORS configuration.

Use the actual API configuration implemented in the frontend rather than assuming an environment variable name.

## 8. Security Checklist

Before public deployment:
- Use unique production database credentials.
- Use a strong administrator password.
- Store secrets in the hosting provider's protected environment settings.
- Use HTTPS for public traffic.
- Configure CORS for the intended frontend origin.
- Verify administrator-only endpoints require authentication and authorization.
- Verify public endpoints expose only approved opportunities.
- Review repository history for previously committed credentials.

If any real credentials were committed in repository history, rotate them before production deployment. Removing a secret from the latest file does not invalidate an exposed credential.

## 9. Production Verification

After deployment, verify:
- The backend starts successfully.
- The database connection works.
- Public opportunity endpoints respond correctly.
- Organization endpoints respond correctly.
- Search, filtering, sorting, and pagination work.
- Administrative endpoints enforce authorization.
- The frontend can communicate with the backend.
- CORS permits the deployed frontend.
- Application errors are handled appropriately.

## 10. Current Deployment Status

Deployment preparation is present in the repository.

The following work remains:
- Provision production PostgreSQL.
- Configure hosting services.
- Deploy the backend.
- Deploy the frontend.
- Verify the production environment.
- Add live application links to the README.

Do not describe LaunchPath as publicly deployed until these steps have been completed.
