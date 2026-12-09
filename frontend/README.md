# LaunchPath Frontend

The LaunchPath frontend is a React application powered by Vite.

It provides the user-facing opportunity discovery interface and communicates with the Spring Boot backend.

## Technology

- React 19
- Vite 8
- JavaScript
- CSS
- Fetch API

## Requirements

- Node.js
- npm
- LaunchPath backend for API-connected functionality

## Installation

From the frontend directory:

```bash
npm install
```

## Development

Start the local development server:

```bash
npm run dev
```

Vite displays the local development URL in the terminal.

## Available Scripts

```bash
npm run dev
npm run lint
npm run build
```

- `dev` starts the local development server.
- `lint` runs the frontend lint checks.
- `build` creates the production frontend build.

## Source Structure

```text
src/
├── api/
│   └── opportunityApi.js
├── assets/
├── App.css
├── App.jsx
├── index.css
└── main.jsx
```

## Backend Integration

The frontend communicates with the LaunchPath Spring Boot API.

The backend API is versioned under:

```text
/api/v1
```

The API integration module is located at `src/api/opportunityApi.js`.

Use the existing API configuration when setting the backend address for local development or production deployment.

## Current Features

- Opportunity browsing.
- Search and filtering.
- Sorting.
- Pagination.
- Opportunity detail viewing.
- Responsive styling.

## Notes

The current frontend focuses on public opportunity discovery. Administrative moderation is implemented through protected backend endpoints and is not represented as a dedicated admin dashboard in the current frontend.
