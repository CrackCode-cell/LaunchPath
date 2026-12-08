# LaunchPath Frontend

## Technology
- React
- Vite
- JavaScript
- CSS
- Fetch API

## Run locally

Start the Spring Boot backend on port 8080.

In another terminal, run `cd frontend`, `npm install`, and `npm run dev`.

Open http://localhost:5173.

## Features
- Browse approved opportunities
- Search titles, descriptions, and organizations
- Filter by opportunity type, work mode, and availability
- Sort by title or deadline
- Navigate paginated results
- View opportunity details
- Follow application links
- Clear searches

## Validation
Run `npm run lint` and `npm run build` from the frontend directory.

## API integration
- GET /api/v1/opportunities
- GET /api/v1/opportunities/{id}

Search, filtering, sorting, and pagination are handled by the backend.
