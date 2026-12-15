# SkillForge

**Build your skills. Grow your path.**

SkillForge is a full-stack career-development platform that converts career goals into structured skill-roadmaps. The Android client lets learners explore careers, navigate interactive skill trees, track node progress, manage weekly study goals, and keep their learning progress organized.

[![Android](https://img.shields.io/badge/Android-Java%2011-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Backend](https://img.shields.io/badge/Backend-FastAPI-009688?logo=fastapi&logoColor=white)](https://fastapi.tiangolo.com/)
[![Database](https://img.shields.io/badge/Database-PostgreSQL-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-Not%20specified-lightgrey)](#license)

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
- [Technology Stack](#technology-stack)
- [Repository Structure](#repository-structure)
- [Quick Start](#quick-start)
- [Android Configuration](#android-configuration)
- [API Overview](#api-overview)
- [Testing](#testing)
- [Database](#database)
- [Development Notes](#development-notes)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)
- [License](#license)

## Overview

The project is split into two independent applications:

| Component | Responsibility |
|---|---|
| `SkillForge-Android` | Native Android interface, session management, repositories, Retrofit networking, and learning UX |
| `SkillForge-Backend` | FastAPI REST API, JWT authentication, PostgreSQL access, roadmap logic, progress rules, and weekly goals |

The backend and Android app communicate over HTTP using JSON. Android emulator traffic should use `10.0.2.2`; a physical device should use the development PC's LAN IP.

## Key Features

### Android Application

- Splash-screen session routing
- Registration and login with email or username
- Forgot-password and password-reset flows
- Dashboard with navigation drawer and tab navigation
- Career catalog filtered by skill level
- Interactive roadmap skill trees
- Node details, prerequisites, and learning resources
- Started/completed node progress
- Overall and roadmap-specific progress views
- Weekly study targets and computed completed hours
- Context menu and popup menu actions for goal management
- Retrofit + Gson networking with a bearer-token interceptor

### Backend API

- Argon2 password hashing
- JWT access and password-reset tokens
- Protected and public API routes
- Career and skill-level catalogues
- Published roadmap filtering
- Nested roadmap trees
- Prerequisite validation
- Roadmap enrollment and pause/resume behavior
- Automatically calculated roadmap progress
- Weekly goals derived from completed node work
- Password-reset email support through SMTP
- Read-only PostgreSQL schema validation

## Technology Stack

### Mobile

- Java 11
- Android SDK 34
- Material 3
- XML layouts
- ViewBinding
- ViewPager2 and TabLayout
- Retrofit 2
- Gson
- OkHttp

### Backend

- Python 3.11+
- FastAPI
- SQLAlchemy 2
- PostgreSQL
- Pydantic and Pydantic Settings
- PyJWT
- Argon2
- pytest

## Repository Structure

```text
SkillForge/
├── SkillForge-Android/       # Native Android application
│   ├── app/src/main/java/    # Activities, fragments, repositories, and DTOs
│   ├── app/src/main/res/     # Layout, menu, drawable, and resource files
│   ├── app/build.gradle      # Android dependencies and build settings
│   └── README.md             # Android-specific setup and module guide
├── SkillForge-Backend/       # FastAPI REST API
│   ├── app/
│   │   ├── core/             # Configuration, security, and dependencies
│   │   ├── db/               # SQLAlchemy engine and session setup
│   │   ├── models/           # Existing PostgreSQL table mappings
│   │   ├── routers/          # HTTP routes
│   │   ├── schemas/          # Pydantic request and response schemas
│   │   └── services/         # Authentication and progress business logic
│   ├── scripts/check_schema.py
│   ├── tests/
│   └── README.md             # Complete backend and API documentation
├── database/
│   ├── schema.sql            # Database schema reference
│   └── seed.sql              # Database seed reference
├── imp/                      # Project planning/reference images
└── .gitignore
```

## Quick Start

### 1. Prerequisites

Install the following:

- Android Studio 2023 or newer
- Android SDK/API 34
- JDK 11
- Python 3.11 or newer
- PostgreSQL
- An Android emulator or physical device

### 2. Clone the Repository

```powershell
git clone https://github.com/AtifSaeed-10/SkillForge.git
cd SkillForge
```

### 3. Configure PostgreSQL

Create the primary database and ensure it matches the SQLAlchemy models:

```sql
CREATE DATABASE skillforge_db;
```

The repository is designed for an existing PostgreSQL schema. Do not run the backend without first confirming the database structure.

### 4. Configure and Start the Backend

```powershell
cd SkillForge-Backend
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
Copy-Item .env.example .env
```

Generate a JWT secret:

```powershell
python -c "import secrets; print(secrets.token_urlsafe(48))"
```

Add the generated value and PostgreSQL credentials to `.env`:

```dotenv
APP_ENV=development
DB_HOST=localhost
DB_PORT=5432
DB_NAME=skillforge_db
DB_USER=postgres
DB_PASSWORD=your_password
JWT_SECRET_KEY=your-generated-secret-at-least-32-characters
```

Validate the database mapping without changing the schema:

```powershell
python -m scripts.check_schema
```

Start the API:

```powershell
python -m uvicorn app.main:app --reload
```

Open:

- API documentation: http://127.0.0.1:8000/docs
- Health check: http://127.0.0.1:8000/health

### 5. Run the Android App

1. Open the `SkillForge-Android` directory in Android Studio.
2. Allow Gradle to sync.
3. Start the backend.
4. Run the app on an emulator or physical device.

Build the debug APK from the repository root:

```powershell
cd SkillForge-Android
.\gradlew.bat assembleDebug
```

The output is written to:

```text
SkillForge-Android/app/build/outputs/apk/debug/app-debug.apk
```

## Android Configuration

The API base URL is configured in `com.skillforge.app.network.ApiConfig`.

```java
public static final String DEFAULT_BASE_URL = "http://127.0.0.1:8000/";
```

Use the appropriate value:

| Target | Base URL |
|---|---|
| Android emulator | `http://10.0.2.2:8000/` |
| Physical device | `http://YOUR-PC-LAN-IP:8000/` |
| Backend on the same development machine | `http://127.0.0.1:8000/` |

For a physical device, run the backend on all interfaces:

```powershell
python -m uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

Cleartext HTTP is enabled for local development. Use HTTPS in a production deployment.

## API Overview

The complete request and response reference is available in the [backend README](SkillForge-Backend/README.md).

| Area | Example routes |
|---|---|
| Authentication | `POST /auth/register`, `POST /auth/login`, `GET /auth/me` |
| Password reset | `POST /auth/forgot-password`, `POST /auth/reset-password` |
| Catalogue | `GET /careers`, `GET /roadmaps`, `GET /nodes/{id}` |
| Roadmaps | `GET /roadmaps/{id}/tree`, `POST /roadmaps/{id}/enroll` |
| Progress | `GET /users/me/progress`, `PUT /users/me/nodes/{id}/progress` |
| Weekly goals | `GET /users/me/goals`, `POST /users/me/goals`, `PUT /users/me/goals/{id}` |

Protected routes require:

```http
Authorization: Bearer <access_token>
```

Example login request:

```json
{
  "identifier": "alice@example.com",
  "password": "Password1"
}
```

## Testing

Backend tests use a separate PostgreSQL database whose name must end in `_test`.

Create the test database once:

```sql
CREATE DATABASE skillforge_test;
```

Configure and run the suite:

```powershell
cd SkillForge-Backend
$env:TEST_DATABASE_URL = "postgresql+psycopg2://postgres:your_password@localhost:5432/skillforge_test"
$env:JWT_SECRET_KEY = "a-test-secret-that-is-at-least-32-characters"
python -m pytest -v
```

The test setup uses `tests/test_schema.sql` to create and isolate its schema. It refuses to run against a database without a `_test` suffix.

## Database

SkillForge uses an existing PostgreSQL database as the source of truth. The backend:

- Uses SQLAlchemy mappings for existing tables
- Does not call `create_all`
- Does not migrate or alter the production schema automatically
- Recalculates progress from enrollment and node-progress records
- Calculates weekly completed hours from nodes completed during the week

Use `python -m scripts.check_schema` before running the API against a database. The check reports missing tables, missing columns, nullable mismatches, and primary keys that cannot be auto-generated.

## Development Notes

- Native Android requests use the bearer-token stored in the app session.
- A `401` response should clear the session and route the user to login.
- JSON API fields use `snake_case`.
- Password reset tokens expire and become invalid after password changes.
- The backend never exposes whether a forgot-password email belongs to an account.
- Node progress can only move forward after all prerequisites are completed.
- API documentation and validation errors are available through FastAPI's Swagger UI.

## Troubleshooting

### Android emulator cannot reach the backend

Use `http://10.0.2.2:8000/` instead of `127.0.0.1`.

### Physical device cannot reach the backend

1. Connect the phone and PC to the same network.
2. Update `ApiConfig` with the PC's LAN IP.
3. Start uvicorn with `--host 0.0.0.0`.
4. Allow port `8000` through the PC firewall.

### PostgreSQL configuration error

Confirm `DB_PASSWORD` or `DATABASE_URL`, database name, host, port, and that PostgreSQL is running.

### JWT secret error

Set `JWT_SECRET_KEY` in `SkillForge-Backend/.env` to at least 32 characters.

### Gradle build issues

Open the project in Android Studio and allow Gradle to download dependencies. If needed, set `ANDROID_SDK_ROOT` or select an SDK in Android Studio.

## Contributing

Contributions are welcome.

1. Create a feature branch from `main`.
2. Make focused changes and follow the existing Java/Python structure.
3. Add or update tests for backend behavior.
4. Verify both the backend and Android build when relevant.
5. Open a pull request with a clear summary and testing steps.

## License

No license file is currently included. All rights are reserved by the repository owner unless an open-source license is added.
