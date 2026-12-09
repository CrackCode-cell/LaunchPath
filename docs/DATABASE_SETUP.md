# LaunchPath Database Setup

## 1. Requirements

Local backend development requires:
- PostgreSQL.
- Java 17.
- Maven.
- Access to the LaunchPath repository.

## 2. Local Databases

The project uses separate databases for application development and automated tests.

Development database:

```text
launchpath
```

Test database:

```text
launchpath_test
```

Keeping test data separate from development data helps prevent automated tests from interfering with local application records.

## 3. Create the Development Database

Using `psql`, create the local development database:

```sql
CREATE DATABASE launchpath;
```

Create the test database:

```sql
CREATE DATABASE launchpath_test;
```

Use a PostgreSQL role with appropriate permissions to access these databases.

## 4. Application Configuration

Configure the local database connection using the project's local Spring configuration.

The repository uses an environment-specific local properties file:

```text
application-local.properties
```

This file is intended for local configuration and should remain outside version control.

Do not commit database passwords, administrator credentials, or other secrets.

## 5. Test Configuration

The test database configuration is maintained separately in:

```text
src/test/resources/application-test.properties
```

Tests should use the dedicated test database rather than the local development database.

## 6. Running the Backend

From the repository root:

```bash
./mvnw spring-boot:run
```

Ensure PostgreSQL is running and that the application is configured to use the intended local database settings.

## 7. Database Persistence

The application uses:
- Spring Data JPA.
- Hibernate.
- PostgreSQL.

The current project configuration uses Hibernate schema update behavior during development.

For a production system, a versioned database migration strategy should be considered before making significant schema changes.

## 8. Troubleshooting

### Database connection failure
- Confirm PostgreSQL is running.
- Confirm the database exists.
- Verify the configured username and password.
- Verify the configured host and port.

### Authentication failure
- Check the PostgreSQL role and database permissions.
- Confirm the local properties file contains the correct connection details.

### Test database issues
- Confirm `launchpath_test` exists.
- Verify the test profile configuration.
- Keep test and development database credentials separate.

## 9. Security Notes

Never commit:
- Database passwords.
- Production connection strings containing credentials.
- Administrator passwords.
- Private environment files.

Use environment variables or protected deployment configuration for production secrets.
