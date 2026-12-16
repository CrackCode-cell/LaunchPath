# Contributing to LaunchPath

Thanks for your interest in contributing to LaunchPath!

LaunchPath helps college students and early-career applicants discover
internships and opportunities relevant to their experience and eligibility.

## Technology Stack

- Java 17
- Spring Boot 3.4.4
- Maven
- PostgreSQL
- React 19
- Vite
- JavaScript
- CSS

## Project Structure

```text
LaunchPath/
├── src/
│   ├── main/java/com/launchpath/
│   └── test/java/com/launchpath/
├── frontend/
│   └── src/
├── docs/
├── Dockerfile
├── render.yaml
└── README.md
```

## Getting Started

### Backend

1. Install Java 17 and Maven.
2. Configure PostgreSQL.
3. Set the required environment variables.
4. Start the backend:

```bash
./mvnw spring-boot:run
```

### Frontend

1. Install Node.js and npm.
2. Navigate to the frontend directory.
3. Install dependencies and start the development server:

```bash
cd frontend
npm install
npm run dev
```

Configure `VITE_API_BASE_URL` when the frontend needs to connect to a
specific backend deployment.

## Development Guidelines

- Keep changes focused and explain their purpose.
- Follow the existing Java and JavaScript conventions.
- Validate user input before processing it.
- Avoid committing passwords, API keys, or other secrets.
- Update documentation when API behavior or configuration changes.
- Add or update tests when changing application behavior.

## Verification

Before submitting changes, run the relevant checks.

Backend:

```bash
./mvnw test
```

Frontend:

```bash
cd frontend
npm run lint
npm run build
```

## Branches and Pull Requests

1. Start from the latest `main` branch.
2. Create a descriptive feature branch.
3. Keep commits focused and use clear commit messages.
4. Push your branch to GitHub.
5. Open a pull request targeting `main`.
6. Describe the changes and report the checks you ran.
7. Address review feedback before merging.

Example branch names:

- `feature/opportunity-filter`
- `fix/pagination-validation`
- `docs/api-documentation`

## Reporting Issues

When reporting a bug, include:

- What you expected to happen.
- What actually happened.
- Steps to reproduce the issue.
- Relevant error messages, without sharing secrets.

Thanks for helping improve LaunchPath!
