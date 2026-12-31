# LYNK backend MVP

## Run locally

Set `POSTGRES_USER` and `POSTGRES_PASSWORD` in the current PowerShell session or in an ignored root `.env` file. `POSTGRES_DB` defaults to `lynk_db`.

```powershell
docker compose up --build -d
```

For `mvnw` on Windows, this checkout is under a directory with Cyrillic characters. Maven 3.10 currently fails to start when its working directory contains those characters. An ASCII drive alias avoids the Maven launcher issue without moving the project:

```powershell
$projectRoot = (Resolve-Path ..).Path
subst Y: $projectRoot
Set-Location Y:\backend
.\mvnw.cmd test
Set-Location $env:USERPROFILE
subst Y: /d
```

The API listens on port `8080`. PostgreSQL is the source of truth in normal development (`ddl-auto=validate`). Spring Boot tests use an isolated H2 database and do not require Docker.

`LYNK_JWT_SECRET` should be set to at least 32 UTF-8 bytes for tokens that need to remain valid across application restarts. When it is unset, the backend creates an in-memory random signing key for a local session; tokens then expire after restart. Passwords are stored with BCrypt. User responses are DTOs and do not include password hashes.

Expo development origins default to `http://localhost:8081` and `http://localhost:19006`. Set `LYNK_CORS_ALLOWED_ORIGINS` to a comma-separated list when the app uses other origins.

## Existing database migration

The original `activity_participants` check constraint did not permit `INVITED`, although the requested participant lifecycle includes it. Fresh databases get the updated named check constraint from `../databases/schema.sql`. To update an existing `lynk-postgres` volume, run this once from the repository root:

```powershell
Get-Content -Raw -Encoding utf8 databases/migrations/001_add_invited_participant_status.sql | docker exec -i lynk-postgres psql -U $env:POSTGRES_USER -d $env:POSTGRES_DB
```

The schema script is run by PostgreSQL only when it initializes a fresh data volume; it does not alter an existing volume automatically.
The starter interest catalog is also included in the schema. Existing databases can add it with `databases/migrations/002_seed_demo_interests.sql`.

## Design points for the project defense

- `Activity` encapsulates updates and capacity status changes. `ActivityService` runs ownership and membership rules inside transactions.
- `ActivityReader` and `ActivityCreator` keep the existing Activity vertical slice interfaces. `RecommendationStrategy` allows a simple interest and saved-event strategy to be replaced without changing its controller.
- Request DTOs validate incoming JSON. Entities map PostgreSQL tables. Response DTOs avoid exposing account credentials.
- Repositories isolate persistence queries. UUID foreign key columns and composite keys follow the relationships in `databases/schema.sql`.
- Passwords use BCrypt. The small HS256 token service provides a bearer-token boundary without introducing a full Spring Security configuration to the MVP.

## API areas

- Auth: register and login.
- Activities: public discovery, create/update/delete, join/leave, creator invite/approve/reject, and participant-only lobby messages.
- Users: profile/search, interest assignment, rule-based event recommendations, saved events, and activity calendar/history.
- Events: search filters, details, create, save, and unsave.
- Friends and safety: requests, decisions, notifications, blocks, and reports.

WebSockets, refresh/revocation tokens, rate limiting, external event ingestion, full GDPR deletion workflow, and production secret rotation are outside this MVP.
