# LaunchPath System Design

## Architecture
LaunchPath starts as a modular monolith using Spring Boot.

## Request Flow
1. Client sends an HTTP request.
2. Controller receives and validates the request.
3. Service applies business logic.
4. Repository communicates with PostgreSQL.
5. Controller returns a DTO.

## Planned Modules
- Opportunity
- Organization
- Eligibility
- Source
- Review
- Location

## Engineering Decisions
- Modular monolith instead of microservices.
- PostgreSQL for relational data.
- Curated listings for initial data quality.
- DTOs instead of exposing persistence entities.
- Archive expired opportunities rather than deleting history.

## Data Quality
Review status and availability status are separate.
Unknown eligibility must remain unknown.
