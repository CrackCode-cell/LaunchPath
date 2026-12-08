# LaunchPath Frontend Guide

## 1. Technology

The frontend is built using:

- React 19
- Vite
- JavaScript
- CSS
- Fetch API

The frontend communicates with the Spring Boot REST API.

## 2. Local Development

Start the Spring Boot backend on port `8080`.

In another terminal:

```bash
cd frontend
npm ci
npm run dev
```

Open:

`http://localhost:5173`

Vite proxies local API requests through `/api` to the backend.

## 3. Implemented Features

The frontend supports:

- Browsing approved opportunities.
- Searching opportunity titles, descriptions, and organizations.
- Filtering by opportunity type.
- Filtering by work mode.
- Filtering by availability.
- Sorting by title or deadline.
- Navigating paginated results.
- Viewing opportunity details.
- Following external application links.
- Clearing search and filter selections.
- Displaying loading, error, and empty-result states.

## 4. API Integration

The frontend communicates with the following public endpoints:

- `GET /api/v1/opportunities`
- `GET /api/v1/opportunities/{id}`

Search, filtering, sorting, and pagination are handled by the backend.

The API helper is located at:

`frontend/src/api/opportunityApi.js`

## 5. API Base URL

For local development, the Vite proxy forwards `/api` requests to the local backend.

For a deployed frontend, `VITE_API_BASE_URL` configures the backend API base URL.

The production value should point to the deployed backend.

## 6. Frontend Commands

Start the development server:

```bash
npm run dev
```

Run ESLint:

```bash
npm run lint
```

Create a production build:

```bash
npm run build
```

Preview the production build locally:

```bash
npm run preview
```

## 7. Current Scope

The current frontend focuses on public opportunity discovery.

Administrator management is performed through protected backend API endpoints. A complete administrator dashboard and persistent student account interface are not part of the current MVP.
