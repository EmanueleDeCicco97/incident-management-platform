# API

Base path: `/api`.

Authentication: `POST /api/auth/login` returns a Bearer JWT.

Important incident operations:

- `GET /api/incidents` with filters, paging and sorting
- `POST /api/incidents`
- `GET /api/incidents/{id}`
- `PUT /api/incidents/{id}`
- `DELETE /api/incidents/{id}` (only OPEN)
- `PATCH /api/incidents/{id}/assign`
- `PATCH /api/incidents/{id}/take`
- `PATCH /api/incidents/{id}/status`
- `PATCH /api/incidents/{id}/priority`
- `PATCH /api/incidents/{id}/resolution`
- `POST /api/incidents/{id}/resolve`
- `POST /api/incidents/{id}/close`
- `POST /api/incidents/{id}/reopen`
- `GET|POST /api/incidents/{id}/comments`
- `GET /api/incidents/{id}/history`
- `GET /api/incidents/statistics`

User administration is under `/api/users` and requires `ADMIN`.

The centralized error payload contains timestamp, status, error, message, path, correlation ID and optional validation errors. Swagger UI is available at `/swagger-ui.html`.
