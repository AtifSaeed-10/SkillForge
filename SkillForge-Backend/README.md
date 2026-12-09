# SkillForge Backend

FastAPI + PostgreSQL + SQLAlchemy backend for the SkillForge Android app (CS career roadmaps, skill trees, progress tracking, weekly goals).

## 1. Architecture

```text
app/
├── main.py              # FastAPI app, CORS, error handlers, /health
├── core/
│   ├── config.py        # settings from environment / .env (no hardcoded secrets)
│   ├── security.py      # Argon2 hashing + JWT (access + password-reset tokens)
│   └── dependencies.py  # DbSession, CurrentUser, OptionalUser
├── db/database.py       # engine + session (never calls create_all)
├── models/              # SQLAlchemy models that MAP the existing 11 tables
├── schemas/             # Pydantic request/response models
├── routers/             # HTTP layer (thin): auth, careers, roadmaps, nodes, users, progress, goals
└── services/            # business logic: auth_service, roadmap_service, progress_service
tests/                   # pytest suite (isolated test database)
scripts/check_schema.py  # read-only check: models vs. your real database
```

Key decisions:

* **Routers are thin, rules live in services.** The progress rules are in one file (`progress_service.py`), easy to read and change.
* **Existing database is the source of truth.** Models only map onto existing tables. The app never creates/alters/drops anything. No new tables were added.
* **Roadmap trees use a fixed number of queries** (nodes, prerequisites, resources), not one query per node.
* **Password reset needs no extra table:** the reset token is a signed JWT containing a fingerprint of the current password hash, so it becomes invalid once the password changes (single use).
* **Progress is never stored as a number.** Percentages and counts are recalculated from `user_node_progress` + `roadmap_nodes` on every request.

## 2. Prerequisites

* Python 3.11+ (developed on 3.12)
* PostgreSQL with your existing `skillforge_db`
* PowerShell (Windows) or any shell

## 3. Installation (Windows PowerShell)

```powershell
cd SkillForge-Backend
python -m venv .venv
.\.venv\Scripts\Activate.ps1          # if blocked: Set-ExecutionPolicy -Scope Process RemoteSigned
pip install -r requirements.txt
copy .env.example .env                 # then edit .env
```

Generate a JWT secret and paste it into `.env` as `JWT_SECRET_KEY`:

```powershell
python -c "import secrets; print(secrets.token_urlsafe(48))"
```

### Environment configuration (`.env`)

| Variable | Required | Meaning |
|---|---|---|
| `DB_HOST` `DB_PORT` `DB_NAME` `DB_USER` `DB_PASSWORD` | yes (password) | PostgreSQL connection parts. `DB_NAME=skillforge_db` |
| `DATABASE_URL` | no | Full URL; overrides the `DB_*` values |
| `JWT_SECRET_KEY` | **yes** (≥ 32 chars) | Signs tokens. The app refuses to start without it |
| `ACCESS_TOKEN_EXPIRE_MINUTES` | no (1440) | Access token lifetime |
| `PASSWORD_RESET_EXPIRE_MINUTES` | no (30) | Reset token lifetime |
| `APP_ENV` | no | `development` or `production` |
| `CORS_ORIGINS` | no | Comma-separated allowed web origins |
| `SMTP_*`, `PASSWORD_RESET_URL_TEMPLATE` | no | Enable real reset emails (see §6) |

## 4. Check the connection and schema (read-only)

```powershell
python -m scripts.check_schema
```

This compares the models with the real `skillforge_db` and reports missing columns, nullable mismatches, and primary keys that are not auto-generated (which would make `INSERT`s fail). **Run this first.** It changes nothing.

## 5. Run the server

```powershell
python -m uvicorn app.main:app --reload
```

* Swagger UI: http://127.0.0.1:8000/docs
* Health check (also tests the DB connection): http://127.0.0.1:8000/health

For the Android **emulator**, the host machine is `http://10.0.2.2:8000`. For a real phone use your PC's LAN IP and run uvicorn with `--host 0.0.0.0`.

In Swagger: call `/auth/login`, copy `access_token`, click **Authorize**, paste the token.

## 6. Authentication workflow

1. `POST /auth/register` or `POST /auth/login` → returns a token + user info.
2. Send `Authorization: Bearer <access_token>` on every protected request.
3. A missing/invalid/expired token gives `401`. A deactivated account gives `403`.

### Password reset (honest behaviour)

* `POST /auth/forgot-password` always gives the same answer for existing and unknown emails (no account enumeration).
* **If SMTP is configured** (`SMTP_HOST`, `SMTP_FROM`, …), a real email with the token/link is sent.
* **If SMTP is not configured and `APP_ENV=development`:** nothing is emailed. The token is printed in the **server console log only** (look for `DEV ONLY`). It is never returned in the API response.
* **If SMTP is not configured and `APP_ENV=production`:** the endpoint returns `503` rather than pretending an email was sent.
* `POST /auth/reset-password` with the token and a new password. Tokens expire (30 min) and work once.

> Limitation: email delivery has not been tested against a real SMTP server (no credentials were provided). The code path uses Python's standard `smtplib`.

## 7. API reference

Errors use `{"detail": "message"}` (validation errors: `detail` is a list). 🔒 = needs Bearer token.

### Auth

| Method & path | Purpose |
|---|---|
| `POST /auth/register` | Create account → `201` + token |
| `POST /auth/login` | Login by email **or** username |
| `GET /auth/me` 🔒 | Current user |
| `POST /auth/forgot-password` | Start reset (see §6) |
| `POST /auth/reset-password` | Finish reset |

### Catalogue (public)

| Method & path | Purpose |
|---|---|
| `GET /careers`, `GET /careers/{id}` | Active careers |
| `GET /careers/{id}/roadmaps?level_id=` | Published roadmaps of a career |
| `GET /roadmaps?career_id=&level_id=` | Published roadmaps (filters optional) |
| `GET /roadmaps/{id}` | Roadmap with career + level |
| `GET /roadmaps/{id}/tree` | Nested nodes + prerequisites + resources. Add a token to also get `user_status` per node |
| `GET /nodes/{id}` | Node detail: parent, children, prerequisites, resources |
| `GET /nodes/{id}/resources`, `GET /nodes/{id}/prerequisites` | Sub-lists |

### User data 🔒

| Method & path | Purpose |
|---|---|
| `POST /roadmaps/{id}/enroll` | Enroll (`201`); duplicate → `409`; paused → resumed (`200`) |
| `GET /users/me/roadmaps` | My enrollments, each with progress summary |
| `GET /users/me/progress` | All enrollments + totals |
| `GET /users/me/roadmaps/{id}/progress` | Summary + status of every node |
| `GET /users/me/nodes/{id}/progress` | One node's status |
| `PUT /users/me/nodes/{id}/progress` | Body `{"status": "not_started" \| "started" \| "completed"}` |
| `GET /users/me/goals` | My goals (newest first; `limit`, `offset`) |
| `GET /users/me/goals/current` | This week's goal (`404` if none) |
| `POST /users/me/goals` | Create goal `{"target_hours": 6.5, "week_start": "2026-12-07"?}` |
| `PUT /users/me/goals/{id}` | Change `target_hours` only |

### Progress rules (intentional restrictions)

1. You can only change nodes of a roadmap you are **enrolled** in (`403` otherwise).
2. A **paused** enrollment is read-only (`409`); enrolling again resumes it.
3. A node can be set to `started`/`completed` only when **all its prerequisites are completed** (`409`, message lists which). Going back to `not_started` is always allowed (it does not cascade to dependent nodes).
4. `started_at` is set the first time a node leaves `not_started`; `completed_at` when completed. Going back to `started` clears `completed_at`; to `not_started` clears both.
5. `completion_percentage` = completed required nodes ÷ required nodes (all nodes if none are required). Counts (`completed_nodes`, `started_nodes`, `not_started_nodes`, `remaining_nodes`) cover all nodes.
6. When every required node is completed the enrollment becomes `completed` (with `completed_at`); un-completing a node returns it to `active`.
7. Nodes of unpublished roadmaps are hidden (`404`).

### Weekly goal rules

* `week_start` is a **Monday** (UTC). Default is the current week. One goal per user per week (`409` on duplicates).
* `target_hours`: greater than 0 and at most 100.
* `completed_hours` **cannot be set by clients.** It is recalculated as the sum of `estimated_hours` of the nodes the user completed that week (by `completed_at`, UTC). It rises and falls with real progress updates. Nodes without `estimated_hours` count as 0. If the database has no study-session log, this is the only honest source of "hours done".
* Another user's goal returns `404` (does not reveal that it exists).

## 8. Example requests and responses

**Register** `POST /auth/register`

```json
{ "full_name": "Alice Smith", "username": "alice", "email": "alice@example.com", "password": "Password1" }
```
Password: 8–128 chars, at least one letter and one number. Username: 3–30 chars of letters, digits, `_`, `.`.
```json
{ "access_token": "eyJhbGciOi...", "token_type": "bearer", "user_id": 1,
  "full_name": "Alice Smith", "username": "alice", "email": "alice@example.com" }
```

**Login** `POST /auth/login`
```json
{ "identifier": "alice@example.com", "password": "Password1" }
```
Same response as register. Wrong credentials → `401 {"detail": "Invalid email/username or password"}`.

**Roadmap tree** `GET /roadmaps/1/tree` (abridged)
```json
{ "roadmap": { "roadmap_id": 1, "career_title": "Software Engineer", "level_name": "Beginner", "title": "SWE Beginner", "node_count": 4, "...": "..." },
  "nodes": [ { "node_id": 1, "node_code": "M1", "title": "Programming Basics", "node_type": "module",
      "children": [
        { "node_id": 3, "node_code": "S2", "title": "Control Flow", "estimated_hours": 7, "user_status": "not_started",
          "prerequisites": [ { "node_id": 2, "node_code": "S1", "title": "Variables", "node_type": "skill" } ],
          "resources": [], "children": [] } ] } ] }
```

**Update progress** `PUT /users/me/nodes/2/progress` with `{"status": "completed"}`
```json
{ "node": { "node_id": 2, "roadmap_id": 1, "status": "completed",
            "started_at": "2026-12-10T09:00:00Z", "completed_at": "2026-12-10T09:00:00Z", "updated_at": "2026-12-10T09:00:00Z" },
  "roadmap_progress": { "roadmap_id": 1, "total_nodes": 4, "completed_nodes": 1, "started_nodes": 0, "not_started_nodes": 3,
                        "remaining_nodes": 3, "required_nodes": 3, "required_completed": 1, "completion_percentage": 33.3,
                        "estimated_hours_total": 32, "estimated_hours_completed": 5, "enrollment_status": "active" } }
```

**Weekly goal** `POST /users/me/goals` with `{"target_hours": 10}`
```json
{ "goal_id": 1, "week_start": "2026-12-07", "target_hours": 10.0, "completed_hours": 0.0,
  "remaining_hours": 10.0, "progress_percentage": 0.0, "created_at": "2026-12-10T09:00:00Z" }
```
Hours are plain JSON numbers (not strings) so Gson/Moshi map them to `double`.

## 9. Android integration guide

Nothing in the Android project was changed. To swap `LocalAuthRepository` for a remote one later:

1. Add Retrofit + Gson (or Moshi) and OkHttp. Base URL `http://10.0.2.2:8000/` on the emulator.
2. Create `RemoteAuthRepository implements AuthRepository` calling `POST /auth/register` and `POST /auth/login`.
3. Map the response to your existing classes: `user_id`, `full_name`, `username`, `email` → `User`; `access_token` → store in `SessionManager` (use `EncryptedSharedPreferences` instead of plain prefs).
4. Add an OkHttp interceptor that adds `Authorization: Bearer <token>`. On `401`, clear the session and show login.
5. JSON field names are `snake_case`; use `@SerializedName("access_token")` etc.
6. Login accepts one `identifier` field (email **or** username), so the existing login screen can be reused as is.
7. Cleartext `http://` needs `android:usesCleartextTraffic="true"` (or a network security config) for development only; use HTTPS in production.

Suggested DTOs:

```java
class AuthResponse { @SerializedName("access_token") String accessToken; @SerializedName("token_type") String tokenType;
                     @SerializedName("user_id") long userId; @SerializedName("full_name") String fullName;
                     String username; String email; }
class LoginRequest { String identifier; String password; }
class RegisterRequest { @SerializedName("full_name") String fullName; String username; String email; String password; }
```

## 10. Testing

Tests run against a **separate** PostgreSQL database. The suite drops and recreates the schema inside it, so the name **must end with `_test`**; the suite refuses to run otherwise. It never touches `skillforge_db`.

```powershell
# one-time: create an empty database (pgAdmin, or psql -U postgres -c "CREATE DATABASE skillforge_test;")
$env:TEST_DATABASE_URL = "postgresql+psycopg2://postgres:YOUR_PASSWORD@localhost:5432/skillforge_test"
$env:JWT_SECRET_KEY = "any-test-secret-at-least-32-characters-long"
python -m pytest -v
```

`tests/test_schema.sql` builds the test schema and a tiny seed catalogue. **Its constraints are my assumptions** (the real database's constraints were not provided), so it mirrors the column list you supplied but is not a copy of your DDL.

Coverage: DB connectivity, register, duplicates, validation, login by email/username, invalid credentials, JWT (expired/forged/wrong type), deactivated users, password reset (single-use), careers, roadmaps + filters, unpublished hiding, tree, node detail, enrollment, progress rules (prerequisites, timestamps, auto-completion, ownership, paused), weekly goals (create/duplicate/validation/ownership/derived hours).

## 11. Known limitations

* Not yet run against your real `skillforge_db`. Run `python -m scripts.check_schema`, then try the API.
* Real SMTP delivery is untested.
* No refresh tokens or logout/token revocation: access tokens simply expire (default 24 h).
* No rate limiting on login (add e.g. `slowapi` or a reverse proxy before production).
* Hours in weekly goals come only from completed nodes' `estimated_hours`; there is no study-session log table.
* Week boundaries are UTC, not the user's local time zone.
* Tests use a small seed set, not your 29-node dataset.
