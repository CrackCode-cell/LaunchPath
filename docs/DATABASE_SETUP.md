# LaunchPath — Database Setup

## Requirements

- Java 17
- Maven
- PostgreSQL
- A PostgreSQL user with permission to create and access databases

LaunchPath uses separate databases for local development and automated integration tests.

## 1. Create the Development Database

Create a database named `launchpath`:

```bash
createdb launchpath
```

Alternatively, use PostgreSQL's interactive shell:

```sql
CREATE DATABASE launchpath;
```

## 2. Configure Local Database Credentials

The local Spring configuration file is:

`src/main/resources/application-local.properties`

This file is ignored by Git because it contains machine-specific database settings and credentials.

Configure the datasource using your local PostgreSQL installation:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/launchpath
spring.datasource.username=YOUR_POSTGRES_USERNAME
spring.datasource.password=YOUR_POSTGRES_PASSWORD

spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Replace the username and password placeholders with your local PostgreSQL credentials.

Do not commit this file.

## 3. Create the Test Database

The integration tests use a separate database named `launchpath_test`.

Create it with:

```bash
createdb launchpath_test
```

The test configuration is stored in:

`src/test/resources/application-test.properties`

The test profile uses Hibernate schema creation and cleanup for its test database.

Do not point the test profile at your development database.

## 4. Run the Backend

From the repository root:

```bash
mvn spring-boot:run
```

The application uses the local Spring profile by default.

The backend runs at:

`http://localhost:8080`

## 5. Run the Automated Tests

From the repository root:

```bash
mvn test
```

The test profile connects to `launchpath_test`.

## 6. Database Notes

The current MVP uses Hibernate schema management.

Flyway or another versioned migration strategy has not yet been introduced.

Before a public production deployment, review the database schema and establish a migration strategy.

For production database configuration, see [Deployment](DEPLOYMENT.md).
