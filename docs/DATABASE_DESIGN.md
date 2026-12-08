# LaunchPath Database Design

## 1. Overview

LaunchPath uses PostgreSQL as its relational database.

Spring Data JPA and Hibernate handle object-relational mapping between Java entities and database records.

The current MVP primarily models two entities:

- Organizations
- Opportunities

## 2. Current Entities

### Organizations

The Organization entity represents an organization that offers opportunities.

Current fields:

- `id`: UUID identifier.
- `name`: Organization name.
- `website`: Organization website.
- `description`: Organization description.

### Opportunities

The Opportunity entity represents an internship, research position, fellowship, program, or other opportunity.

Current fields include:

- `id`: UUID identifier.
- `title`: Opportunity title.
- `description`: Opportunity description.
- `field`: Area of work or study.
- `opportunityType`: Opportunity category.
- `workMode`: Remote, hybrid, on-site, or unknown.
- `availabilityStatus`: Current availability information.
- `reviewStatus`: Administrative review state.
- `organizationName`: Organization name retained in the opportunity record.
- `organization`: Associated Organization entity.
- `applicationUrl`: External application URL.
- `deadline`: Application deadline.

## 3. Entity Relationship

One organization can have multiple opportunities.

Each opportunity references one organization.

```mermaid
erDiagram
    ORGANIZATION ||--o{ OPPORTUNITY : offers

    ORGANIZATION {
        UUID id
        string name
        string website
        string description
    }

    OPPORTUNITY {
        UUID id
        string title
        string description
        string field
        string opportunity_type
        string work_mode
        string availability_status
        string review_status
        UUID organization_id
        string application_url
        date deadline
    }
```

## 4. Enumerated Values

The application uses Java enums to constrain several fields.

### OpportunityType

- `INTERNSHIP`
- `RESEARCH`
- `FELLOWSHIP`
- `PROGRAM`
- `OTHER`

### WorkMode

- `REMOTE`
- `HYBRID`
- `ON_SITE`
- `UNKNOWN`

### AvailabilityStatus

- `OPEN`
- `CLOSED`
- `EXPIRED`
- `UNKNOWN`

### ReviewStatus

- `PENDING`
- `APPROVED`
- `REJECTED`

## 5. Review and Availability

Review status and availability status represent different concepts.

Review status describes the administrative decision about whether an opportunity can be publicly listed.

Availability status describes whether the opportunity is open, closed, expired, or unknown.

A newly created opportunity receives `PENDING` review status.

Only approved opportunities appear through public opportunity endpoints.

## 6. Persistence

Spring Data JPA repositories provide database access.

Hibernate manages entity persistence and relationships.

The current local and production configurations use Hibernate schema management.

Flyway migrations are not currently implemented.

## 7. Future Database Improvements

The following concepts may be introduced in future versions:

- Eligibility requirements.
- Opportunity source records.
- Verification history.
- Review notes and audit history.
- Student profiles.
- Saved opportunities.
- Personalized matching results.

These are proposed extensions and are not represented as implemented tables in the current MVP.
