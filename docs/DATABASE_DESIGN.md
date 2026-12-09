# LaunchPath Database Design

## 1. Overview

LaunchPath uses PostgreSQL as its relational database.

Spring Data JPA and Hibernate provide object-relational mapping between Java entities and database records.

The current MVP centers on two primary domain entities:

- Organization
- Opportunity

## 2. Entity Relationship

An organization can be associated with multiple opportunities.

```text
+----------------------+
|      ORGANIZATION    |
+----------------------+
| id                   |
| name                 |
| website              |
| description          |
+----------------------+
           |
           | 1
           |
           | *
+----------------------+
|      OPPORTUNITY     |
+----------------------+
| id                   |
| title                |
| description          |
| field                |
| opportunityType      |
| workMode             |
| organization         |
| organizationName     |
| applicationUrl       |
| deadline             |
| availabilityStatus   |
| reviewStatus         |
+----------------------+
```

The diagram is a conceptual representation of the domain model, not a replacement for the actual JPA entity definitions.

## 3. Organization Entity

The Organization entity represents an organization offering opportunities.

Its request and response model includes:
- Name
- Website
- Description

The entity also has a persistent identifier.

## 4. Opportunity Entity

The Opportunity entity represents an opportunity displayed by LaunchPath.

Its domain includes:
- Title
- Description
- Field
- Opportunity type
- Work mode
- Organization association
- Application URL
- Deadline
- Availability status
- Review status

The organization association connects an opportunity to its organization.

A legacy `organizationName` field is retained for compatibility with the existing model. The organization relationship is the structured association.

## 5. Relationship Design

The primary relationship is one-to-many:

```text
Organization 1 -------- * Opportunity
```

This allows one organization to offer multiple opportunities while each opportunity is associated with an organization.

## 6. Persistence

Spring Data JPA repositories provide data access.

Hibernate manages entity persistence and object-relational mapping.

The application uses PostgreSQL for local development and is prepared for a hosted PostgreSQL database during deployment.

## 7. Database Environments

The project distinguishes between local application data and test data.

- Local development uses the `launchpath` database.
- Tests use the separate `launchpath_test` database.
- Production deployment will use a separately configured hosted database.

Keep environment-specific credentials outside version control.

## 8. Current Scope

The MVP database does not currently implement separate persistent tables for:
- Student accounts.
- Saved opportunities.
- Persistent administrator accounts.
- Automated collection jobs.
- Eligibility matching results.

These may be considered in future versions.

## 9. Future Database Considerations

Future extensions may introduce student profiles, saved opportunities, ingestion records, or additional moderation metadata.

New tables and relationships should be introduced only when the corresponding application functionality is implemented.
