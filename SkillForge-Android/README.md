# SkillForge (Android)

> **Build your skills. Grow your path.**

SkillForge turns a student's career goal into a structured, interactive skill-tree roadmap.
This repository contains the **Android app (Java + XML)**. This milestone implements the
common application screens with **simulated, on-device authentication** (no backend required).
The FastAPI + PostgreSQL backend lives in a separate project (`SkillForge-Backend`).

## Implemented features

| # | Screen | What it does |
|---|--------|--------------|
| 1 | **Splash** | Logo + app name, animated; routes to Dashboard if a session exists, otherwise Login |
| 2 | **Login** | Email/username + password, Login, Register and Forgot Password; shows a loading state |
| 3 | **Register** | Name, email, password, confirm password with validation; creates a local account |
| 4 | **Forgot Password** | Accepts an email, simulates sending a reset link (dialog) |
| 5 | **Reset Password** | New password + confirm password with validation, then back to Login |
| 6 | **Dashboard** | Six module cards (icon + text) in a `GridLayout`; greeting by time of day |
| 7 | **Profile** | User info, dark-mode switch, Logout (with confirmation) |

### Navigation flow (explicit Intents)

```
Splash ──► Login ──► Dashboard ──► Profile ──► (Logout) ──► Login
              │
              ├──► Register ──(success)──► Login (email pre-filled)
              │
              └──► Forgot Password ──► Reset Password ──(success)──► Login
```

Back stacks are managed with `FLAG_ACTIVITY_CLEAR_TASK` / `CLEAR_TOP`, so pressing *Back* on the
Dashboard never returns to Login, and logging out never returns to the Dashboard.

### Demo account
`student@skillforge.com` / `Skill@123` (username: `student`). New accounts can be registered;
they are stored on the device with **salted SHA-256 hashed** passwords (never plain text).

## Technical requirements checklist

- **Layouts:** `ConstraintLayout` (Splash, Forgot Password, Dashboard root, Profile),
  `LinearLayout` (Login, Register, Reset Password, header/banner), `GridLayout` (Dashboard cards)
- **Resources:** `strings.xml` (all text), `colors.xml`, `dimens.xml`, `styles.xml`, `themes.xml`
- **Alternative resources:** `values-night/` (dark colours and theme), `values-sw600dp/` (tablet dimensions)
- **Input controls:** `textEmailAddress`, `textPersonName`, `textPassword` (with show/hide toggle) in Material `TextInputLayout`s
- **Validation:** `util/Validators.java` (name, email, username, password strength, confirm match)
- **Navigation:** explicit `Intent`s between 7 Activities
- **Consistent UI:** Material 3 theme, shared styles for text, buttons, inputs and cards

## Project structure

```
app/src/main/java/com/skillforge/app/
├── SkillForgeApp.java            applies the saved light/dark theme at start-up
├── data/                         User, SessionManager, AuthRepository (interface), LocalAuthRepository
├── util/                         Validators, PasswordHasher, UiUtils
└── ui/
    ├── splash/SplashActivity
    ├── auth/  LoginActivity, RegisterActivity, ForgotPasswordActivity, ResetPasswordActivity
    └── main/  DashboardActivity, ProfileActivity
```

`AuthRepository` is an interface. The activities only talk to the interface, so the local
implementation can later be swapped for a Retrofit implementation that calls the FastAPI backend
without touching any screen code.

## How to run

1. Open **Android Studio** > *File > Open* > select this `SkillForge-Android` folder.
2. Let Gradle sync (needs internet the first time).
3. Select an emulator (API 24+) or a physical device and press **Run**.

Tech: Java 11, XML, ViewBinding, Material Components 1.12, AndroidX AppCompat, ConstraintLayout.
`minSdk 24`, `targetSdk 34`.

## Roadmap

- **Phase 1 (next):** connect to FastAPI (Retrofit), career selection, roadmap skill tree (RecyclerView), skill details, progress tracking
- **Phase 2:** weekly goals, study sessions, project tracker, analytics
- **Phase 3:** AI suggestions, assessments, GitHub integration
