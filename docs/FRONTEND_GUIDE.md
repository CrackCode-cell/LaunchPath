# LaunchPath Frontend Guide

## 1. Overview

The LaunchPath frontend is built with React and Vite.

It provides the user-facing opportunity discovery experience and communicates with the Spring Boot backend through HTTP requests.

## 2. Technology

- React 19
- Vite 8
- JavaScript
- CSS
- Fetch API

## 3. Project Structure

```text
frontend/
├── src/
│   ├── api/
│   │   └── opportunityApi.js
│   ├── assets/
│   ├── App.css
│   ├── App.jsx
│   ├── index.css
│   └── main.jsx
├── package.json
└── ...
```

## 4. Setup

Requirements:
- Node.js.
- npm.
- A running LaunchPath backend for API-connected functionality.

From the repository root:

```bash
cd frontend
npm install
```

Start the development server:

```bash
npm run dev
```

Vite prints the local development URL in the terminal.

## 5. Backend Integration

The frontend communicates with the Spring Boot REST API.

The API integration module is located at:

```text
src/api/opportunityApi.js
```

The backend API base path is:

```text
/api/v1
```

The frontend must be configured to communicate with the correct backend address for the current environment.

Use the existing API integration configuration as the source of truth when changing local or production API addresses.

## 6. Current Frontend Functionality

The current interface supports:
- Opportunity browsing.
- Search.
- Opportunity filtering.
- Sorting.
- Pagination.
- Opportunity detail viewing.
- Responsive styling.

The frontend is focused on public opportunity discovery. Administrative moderation is handled through protected backend API endpoints; a dedicated admin frontend is not claimed as part of the current MVP.

## 7. Available Scripts

Run the development server:

```bash
npm run dev
```

Run lint checks:

```bash
npm run lint
```

Create a production build:

```bash
npm run build
```

## 8. Frontend and Backend Responsibilities

The frontend:
- Presents opportunity information.
- Collects search and filter input.
- Requests data from the API.
- Displays paginated results and details.

The backend:
- Validates requests.
- Applies application logic.
- Enforces authorization.
- Retrieves and persists database records.
- Returns API responses.

## 9. Future Improvements

Potential frontend extensions include:
- Student accounts.
- Saved opportunities.
- Personalized opportunity recommendations.
- Student dashboards.
- Dedicated administrator interface.

These features are not currently implemented.
