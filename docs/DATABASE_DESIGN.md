# Initial Database Design

## Proposed Tables

### organizations
- id
- name
- website_url
- organization_type

### opportunities
- id
- organization_id
- title
- description
- opportunity_type
- field
- work_mode
- deadline
- availability_status
- review_status

### eligibility_requirements
- id
- opportunity_id
- requirement_text
- requirement_type

### opportunity_sources
- id
- opportunity_id
- source_url
- last_verified_at

### opportunity_reviews
- id
- opportunity_id
- review_status
- review_notes
- reviewed_at

## Relationships
One organization can have many opportunities.
One opportunity can have many requirements and sources.

This is a conceptual schema. SQL migrations and final constraints
will be added during backend implementation.
