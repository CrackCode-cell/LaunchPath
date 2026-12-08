# LaunchPath Frontend

The LaunchPath frontend is a React application built with Vite.

It provides the user interface for browsing and discovering internship, research, fellowship, and other early-career opportunities.

## Technology

- React 19
- Vite
- JavaScript
- CSS
- Fetch API

## Requirements

- Node.js
- npm
- A running LaunchPath Spring Boot backend for local API integration

## Install Dependencies

From the frontend directory:

```bash
npm ci
```

## Start the Development Server

```bash
npm run dev
```

The frontend runs at:

`http://localhost:5173`

For local development, Vite proxies `/api` requests to the Spring Boot backend running on port `8080`.

## Available Commands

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

Preview the production build:

```bash
npm run preview
```

## Implemented Features

- Browse approved opportunities.
- Search by title, description, and organization.
- Filter by opportunity type, work mode, and availability.
- Sort by title or deadline.
- Navigate paginated results.
- View opportunity details.
- Follow external application links.
- Display loading, error, and empty-result states.

## API Integration

The frontend communicates with the Spring Boot API under `/api/v1`.

The API helper is located at:

`src/api/opportunityApi.js`

The backend handles search, filtering, sorting, and pagination.

For production hosting, configure `VITE_API_BASE_URL` to point to the deployed backend API.

See the root [README](../README.md) and [Frontend Guide](../docs/FRONTEND_GUIDE.md) for additional information.
