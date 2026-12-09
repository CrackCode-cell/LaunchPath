# LaunchPath Roadmap

This roadmap distinguishes implemented MVP functionality from future improvements.

## Phase 1 — Project Foundation
- [x] Establish the Spring Boot project.
- [x] Set up the initial package structure.
- [x] Configure Maven and application properties.
- [x] Establish the initial development workflow.

## Phase 2 — Opportunity Domain
- [x] Create the Opportunity entity.
- [x] Define opportunity types and related enums.
- [x] Establish request and response DTOs.
- [x] Define the opportunity repository.

## Phase 3 — Opportunity API
- [x] Implement opportunity endpoints.
- [x] Add service-layer business logic.
- [x] Add not-found handling.
- [x] Implement create, read, update, and delete operations.

## Phase 4 — Service and API Structure
- [x] Separate controller, service, and repository responsibilities.
- [x] Add request validation.
- [x] Add consistent exception handling.

## Phase 5 — Project Documentation
- [x] Document project goals and architecture.
- [x] Document development decisions.
- [x] Establish project documentation structure.

## Phase 6 — Database Integration
- [x] Integrate PostgreSQL.
- [x] Configure JPA persistence.
- [x] Verify opportunity persistence.

## Phase 7 — Backend Reliability
- [x] Add backend unit tests.
- [x] Add integration tests.
- [x] Improve error handling and API behavior.

## Phase 8 — Organization Domain
- [x] Implement the Organization entity.
- [x] Add organization repository and service.
- [x] Add organization endpoints.
- [x] Associate opportunities with organizations.

## Phase 9 — API and Documentation Improvements
- [x] Expand technical documentation.
- [x] Document API behavior and data relationships.

## Phase 10 — Organization Management
- [x] Create organizations.
- [x] Retrieve organizations.
- [x] Retrieve opportunities associated with an organization.

## Phase 11 — Organization Pagination
- [x] Add paginated organization responses.
- [x] Support organization result navigation.

## Phase 12 — Sorting
- [x] Add opportunity sorting.
- [x] Add organization sorting.
- [x] Add sorting-related controller tests.

## Phase 13 — Opportunity Moderation
- [x] Introduce opportunity review statuses.
- [x] Add pending opportunity retrieval.
- [x] Add approval and rejection endpoints.
- [x] Protect administrative operations.

## Phase 14 — Frontend
- [x] Build the React and Vite application.
- [x] Integrate the frontend with the backend.
- [x] Implement opportunity browsing.
- [x] Add search and filtering.
- [x] Add sorting and pagination.
- [x] Implement opportunity detail viewing.
- [x] Add responsive styling.

## Phase 15 — Security and Deployment Preparation
- [x] Configure Spring Security.
- [x] Add HTTP Basic authentication.
- [x] Configure BCrypt password encoding.
- [x] Add role-based administrative authorization.
- [x] Configure environment-based deployment settings.
- [x] Add CORS configuration.
- [x] Add Docker deployment files.
- [x] Add Render deployment configuration.
- [x] Add an environment variable example file.

## Phase 16 — Final MVP Verification
- [x] Expand security integration test coverage.
- [x] Update API documentation.
- [x] Complete frontend lint and build verification.
- [x] Complete MVP implementation review.

---

## Remaining MVP Completion Work

- [ ] Complete final documentation consistency review.
- [ ] Review repository configuration and public-facing presentation.
- [ ] Commit final documentation updates.
- [ ] Provision hosted PostgreSQL.
- [ ] Deploy the backend.
- [ ] Deploy the frontend.
- [ ] Verify production configuration and application behavior.
- [ ] Add live deployment links and screenshots to the README.

## Future Enhancements

These are not part of the completed MVP:

- [ ] Student registration and authentication.
- [ ] Student profiles and saved opportunities.
- [ ] Persistent administrator account management.
- [ ] Automated opportunity collection from official sources.
- [ ] Duplicate detection and review tools.
- [ ] Automatic expiration management.
- [ ] More advanced student eligibility matching.
- [ ] Monitoring and operational analytics.

The priority is to finish, deploy, and present the existing MVP before expanding its scope.
