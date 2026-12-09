# LaunchPath — Project Overview

## 1. Introduction

LaunchPath is a full-stack opportunity discovery platform designed for high-school seniors and early-year college students.

Many opportunity platforms are difficult for students to navigate when they are just beginning their academic and professional journeys. Eligibility requirements, academic-year restrictions, and experience expectations can make it difficult to determine which opportunities are realistic to pursue.

LaunchPath aims to make early-career opportunities easier to discover and understand.

## 2. Problem

Students early in their education may have difficulty finding opportunities that are appropriate for their experience level.

Common challenges include:
- Finding opportunities that accept first-year students.
- Understanding eligibility requirements.
- Discovering internships outside familiar large-company platforms.
- Keeping opportunity information organized.
- Distinguishing current opportunities from outdated listings.

## 3. Target Users

The primary intended audience includes:
- High-school seniors preparing for college.
- First-year college students.
- Second-year college students.
- Students beginning to explore internships and early-career experiences.

## 4. Project Goals

LaunchPath is designed to:
- Provide a centralized opportunity discovery experience.
- Make opportunity information easier to browse.
- Support searching, filtering, sorting, and pagination.
- Organize opportunities around their associated organizations.
- Introduce an administrative review process before opportunities become publicly visible.
- Establish a backend architecture that can support future improvements.

## 5. Current MVP Features

### Opportunity discovery
- Browse approved opportunities.
- Search opportunity listings.
- Filter by opportunity type, work mode, and availability status.
- Sort results.
- Navigate paginated results.
- View individual opportunity details.

### Organization management
- Create and retrieve organization records.
- View organization details.
- Browse opportunities associated with an organization.

### Administrative review
- Newly created opportunities enter a pending review state.
- Administrators can retrieve pending opportunities.
- Administrators can approve or reject submissions.
- Public opportunity retrieval is limited to approved listings.

### Application architecture
- Spring Boot REST API.
- PostgreSQL persistence.
- React and Vite frontend.
- Layered backend architecture.
- Request validation and centralized exception handling.
- Security configuration for administrative operations.

## 6. Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 17, Spring Boot 3.4.4 |
| API | Spring Web, REST |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Security | Spring Security, BCrypt |
| Frontend | React 19, Vite 8, JavaScript, CSS |
| Testing | JUnit 5, Mockito, Spring Boot Test, MockMvc |
| Build | Maven, npm |

## 7. High-Level Architecture

The application follows a client-server architecture.

The React frontend communicates with the Spring Boot REST API. The backend processes requests through controllers and services, accesses persistent data through repositories, and stores application data in PostgreSQL.

```text
User
 |
 v
React Frontend
 |
 v
Spring Boot REST API
 |
 v
Controller Layer
 |
 v
Service Layer
 |
 v
Repository Layer
 |
 v
PostgreSQL
```

## 8. Current Scope Boundaries

The current MVP provides opportunity discovery, organization records, and administrative moderation.

It does not yet include:
- Student registration or student accounts.
- Saved opportunities or personalized student dashboards.
- Persistent administrator account management.
- Automated collection of opportunities from external sources.
- Automated duplicate detection.
- Automated eligibility matching.
- Public production deployment.

These capabilities may be considered for future versions.

## 9. Development Status

The core MVP implementation is complete. The remaining work is focused on documentation consistency, repository presentation, and eventual production deployment.

## 10. Long-Term Direction

The long-term goal is to evolve LaunchPath into a more comprehensive platform for discovering and evaluating early-career opportunities, while maintaining a clear focus on students who are just beginning their professional journeys.
