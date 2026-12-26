# ATA / DTP+ Work Management Frontend

Independent Next.js App Router frontend for the Spring Boot backend in the parent project. The app uses Next.js 16.5.3, React 19.3.1, TypeScript (strict), Tailwind CSS 4, Radix primitives/shadcn-style components, TanStack Query, Axios, React Hook Form, Zod, Recharts, date-fns, Zustand and Lucide.

## Run locally

Requirements: Node.js 20.9+ and npm. Start the backend separately; this folder does not start or package the backend and does not use Docker.

```bash
cd frontend
npm install
cp .env.example .env.local
npm run dev
```

Open `http://localhost:3000`. In development, the API client defaults to `http://localhost:8080/api/v1`; set `NEXT_PUBLIC_API_URL` to override it (the value must include `/api/v1`). Ensure the backend `CORS_ALLOWED_ORIGINS` includes the frontend origin; the current backend default includes `http://localhost:3000` for REST and WebSocket.

Available checks:

```bash
npm run typecheck
npm run lint
npm run build
```

## Authentication and access

- Login calls `POST /auth/login` and uses the returned Bearer token for API calls.
- The backend currently provides a JWT response, not an HttpOnly-cookie flow. The token is held in Zustand memory and `sessionStorage` (not `localStorage`), and cleared on logout or a 401 response. The backend remains responsible for authorization and organization/request-level access.
- UI navigation is filtered by the JWT role claims. Protected routes also check roles client-side; this is only presentation, never a security boundary.
- The JWT exposes email/roles but there is no current-user/profile endpoint. Profile settings therefore show the available claims rather than inventing a name or organization.
- No default/test account is hardcoded. A valid backend account is required.
- WebSocket notifications connect to `/ws` using the Bearer token, subscribe to `/user/queue/notifications`, and invalidate TanStack Query data on incoming messages. Notification polling runs as a fallback.

## Implemented API integration

| Area | Backend API used |
| --- | --- |
| Authentication | `POST /auth/login` |
| Dashboard | Admin summary `GET /dashboard`; customer/staff counts from their authorized `GET /work-requests` results |
| Requests | `GET/POST /work-requests`, `GET/PATCH /work-requests/{id}`, request revisions, status history, events, comments, admin status updates and staff assignment endpoints |
| Production | Request list, admin accept/status, estimate history/create, staff account list and assignment create |
| Accounts | Admin `GET/POST /users`, `PATCH /users/{id}`, `GET /staff`, `GET /organizations` |
| Deliverables | Per-request `GET/POST /work-requests/{id}/deliverables` |
| Time | `POST /time-entries`, `PATCH /time-entries/{entryId}`, per-request entries and monthly staff summary |
| Confirmed hours | Per-request confirmation history and admin create endpoint |
| Capacity | Admin `GET /monthly-capacities/{month}` and `PUT /monthly-capacities` |
| Notifications | List, unread count, mark one as read, authenticated STOMP WebSocket |

## Backend contract limitations shown in the UI

- Request DTOs contain title, description and deadline; department/contact, delivery format and planned delivery date are not part of the current request API. Request search by title and request code is done against the already-authorized result list because the backend's `search` parameter searches title only.
- The backend returns a numeric request `id` and no separate request-code field. The `WR-00001` string is a frontend-only display reference derived from that numeric ID, not a stored/backend-generated code.
- The request-list API returns an array without server pagination or date/department filters. The list applies title/reference search and pagination over the authorized results returned by the backend.
- There is no API for reading/removing current staff assignments, listing all deliverables globally, editing deliverables, capacity history, marking all notifications read, profile/password updates, or password reset. The UI does not pretend these actions are available.
- Deliverables are text metadata only. There is no upload field and no file URL.
- Dashboard aggregates for CUSTOMER/STAFF, recent activity feed, and a cross-month capacity history are not exposed by the backend. Customer/staff counts are derived from their real request responses; missing reports are not replaced with sample data.
- `Forgot password` and password change are omitted because no matching backend endpoints exist.

No fixture or mock API data is included. Pages display loading, empty, network, authorization and validation states from real endpoint results.