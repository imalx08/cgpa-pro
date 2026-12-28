# Upgrade notes (v6)

## API
- Everything moved to `/api/v1/...`. Swagger UI: `/swagger-ui.html`, OpenAPI JSON: `/v3/api-docs`.
- `POST /api/v1/auth/login|register` return `{accessToken, refreshToken, email}`. Access tokens last 15 minutes; `POST /api/v1/auth/refresh` rotates the refresh token (14 days). Re-using an old refresh token revokes all sessions of that user.
- The server computes grade points from the student's grading system. Clients send only the grade letter.
- Errors share one shape: `{status, error, message, fields}`.
- `GET /semesters` and `GET /subjects` accept `page`, `size` and `sort`; the total is in the `X-Total-Count` header.
- New: `/scales` (custom grading systems), `/analytics`, `/subjects`.

## Configuration
| Variable | Notes |
|---|---|
| `JWT_SECRET` | Required in production (32+ characters). If missing, a random one is generated per run and users must refresh after every restart. |
| `CORS_ORIGIN` | Comma-separated exact origins. Defaults to `http://localhost:5173` (no wildcard). |
| `RATE_LIMIT` | Auth attempts per IP per minute. Default 10. |
| `SPRING_PROFILES_ACTIVE=prod` | Switches console logging to JSON. |

## Database
Flyway now owns the schema (`backend/src/main/resources/db/migration`). `V1__init.sql` is idempotent, so an existing database created by earlier versions is upgraded in place. Add future changes as `V2__...sql`, never by editing V1.

## Tests
`cd backend && mvn test` (H2 in PostgreSQL mode, no Docker needed) and `cd frontend && npm test`.
