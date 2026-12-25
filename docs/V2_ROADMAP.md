# LaunchPath V2 Engineering Roadmap

## Purpose

LaunchPath V2 is the development branch for improving the
architecture, reliability, performance, security, and user
experience of LaunchPath.

The main branch remains the stable V1 release.

## Milestone 1: API Reliability

- Review existing REST API endpoints.
- Improve request validation.
- Standardize API error responses.
- Handle invalid and missing resources consistently.
- Add tests for edge cases.

## Milestone 2: Database Performance

- Review database relationships and indexes.
- Identify inefficient queries.
- Evaluate pagination and query performance.
- Avoid unnecessary database calls.

## Milestone 3: Automated Testing

- Expand service-layer unit tests.
- Add integration tests for important API workflows.
- Test authorization and invalid requests.
- Verify regression behavior.

## Milestone 4: Security

- Review authentication and authorization.
- Verify admin-only operations are protected.
- Validate incoming user data.
- Review CORS and configuration practices.

## Milestone 5: Performance and Scalability

- Measure API response times.
- Evaluate caching opportunities.
- Review connection-pool configuration.
- Consider concurrent-user workloads.
- Avoid premature optimization.

## Milestone 6: Product Improvements

- Improve opportunity discovery.
- Refine search and filtering.
- Improve accessibility and usability.
- Incorporate student feedback.

## Development Rules

1. Keep V1 stable on main.
2. Develop V2 on version-2.
3. Make focused, reviewable changes.
4. Run relevant tests before committing.
5. Document important architectural decisions.
6. Never commit credentials or secrets.
7. Do not merge V2 into main without an explicit review.

## First Development Priority

Start with API reliability: inspect existing validation,
exception handling, and API response behavior before
changing implementation.
