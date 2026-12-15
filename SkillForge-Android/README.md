# SkillForge (Android)

> **Build your skills. Grow your path.**

SkillForge is a career roadmap and skill development Android application that turns a student's career goal into a structured, interactive skill-tree roadmap.

This repository contains the **Android app (Java 11 + XML Layouts + ViewBinding)** integrated with the FastAPI + PostgreSQL backend.

---

## 🌟 Implemented Application Modules & Assignment 3 Features

### 1. Authentication & Session Management
- **Splash Screen (`SplashActivity`):** Checks session state and routes to Dashboard or Login.
- **Login (`LoginActivity`):** Supports JWT authentication via FastAPI backend with local fallback.
- **Register (`RegisterActivity`):** Account creation with complete input validation.
- **Forgot Password (`ForgotPasswordActivity`):** Password reset request flow.
- **Reset Password (`ResetPasswordActivity`):** Password update with validation.

### 2. Main Dashboard with Tab Navigation & Navigation Drawer (Assignment 3)
- **Material Navigation Drawer:**
  - Integrated using `DrawerLayout` and `NavigationView`.
  - Custom header (`nav_header_main.xml`) with user avatar initials, full name, and email.
  - Quick navigation menu to Overview, Careers & Roadmaps, Progress, Weekly Goals, Profile, and Logout.
  - Hamburger menu icon toggle via `ActionBarDrawerToggle`.
- **Tab Navigation (`TabLayout` + `ViewPager2`):**
  - **Overview Tab (`OverviewFragment`):** Greeting banner, quick module cards (Careers, Skill Tree, Resources, Progress, Weekly Goals, Projects).
  - **Careers Tab (`CareersFragment`):** Interactive career catalog filtered by difficulty level (Beginner, Intermediate, All).
  - **Progress Tab (`ProgressFragment`):** Overall enrolled roadmaps count, completion percentage, and enrolled roadmap progress cards.

### 3. Navigation Options Menu (Assignment 3)
- Hosted in `DashboardActivity` toolbar (`res/menu/options_menu.xml`).
- **Refresh:** Reloads the active tab content dynamically.
- **My Profile:** Navigates directly to `ProfileActivity`.
- **Settings:** Opens a dialog displaying app information, SDK details, and active user session.
- **Logout:** Clears the session and returns to `LoginActivity` with stack clearing flags (`FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`).

### 4. Context Menu & Popup Menu (Assignment 3)
- **Context Menu (`registerForContextMenu`):**
  - Implemented in `WeeklyGoalsActivity` on long-pressing any weekly goal card (`res/menu/goal_context_menu.xml`).
  - Actions: *View Details* (dialog summary), *Edit Goal* (update target hours), *Delete Goal* (destructive confirmation & API deletion).
- **Popup Menu (`PopupMenu`):**
  - Implemented on the three-dot overflow icon (`btnOverflow`) of individual goal items (`res/menu/goal_item_popup_menu.xml`).
  - Actions: *View Details*, *Edit Goal Target*, *Delete Goal*.
  - Fully independent execution from the Context Menu mechanism.

### 5. Career Tracks, Skill Trees & Progress
- **Careers Activity (`CareersActivity`):** Career path exploration powered by `CareerAdapter` and `RoadmapAdapter`.
- **Roadmap Tree (`RoadmapTreeActivity`):** Visual skill tree layout using `TreeNodeAdapter`.
- **Node Details (`NodeDetailActivity`):** View prerequisite nodes, resource links (`ResourceAdapter`), and update node completion state (`NOT_STARTED`, `IN_PROGRESS`, `COMPLETED`).
- **Weekly Goals (`WeeklyGoalsActivity`):** Complete weekly study goals management powered by `GoalAdapter`.

---

## 🏗️ Technical Architecture & Stack

- **Language:** Java 11
- **UI Framework:** Android XML Layouts, Material Design 3, ViewBinding
- **Navigation:** ViewPager2, TabLayout, DrawerLayout, Explicit Intents
- **Networking:** Retrofit 2, GsonConverterFactory, OkHttp Logging Interceptor
- **Authentication Header:** Custom `AuthInterceptor` adding `Authorization: Bearer <jwt_token>`
- **Database & Backend:** FastAPI + PostgreSQL REST APIs

---

## 📁 Project Structure

```text
com.skillforge.app/
├── SkillForgeApp.java           // Application entry & theme initialization
├── data/                        // Repositories & Data Sources
│   ├── AuthRepository.java
│   ├── LocalAuthRepository.java
│   ├── RemoteAuthRepository.java
│   ├── CatalogueRepository.java
│   ├── GoalsRepository.java
│   ├── ProgressRepository.java
│   ├── SessionManager.java
│   └── User.java
├── models/                      // Data Transfer Objects (DTOs)
│   ├── AuthResponse.java, CareerDto.java, GoalDto.java, ...
├── network/                     // Retrofit REST API Client
│   ├── ApiConfig.java, ApiService.java, AuthInterceptor.java, RetrofitClient.java
├── ui/                          // UI Features & Screens
│   ├── auth/                    // LoginActivity, RegisterActivity, ForgotPasswordActivity, ResetPasswordActivity
│   ├── career/                  // CareersActivity, CareerAdapter, RoadmapAdapter
│   ├── goals/                   // WeeklyGoalsActivity, GoalAdapter
│   ├── main/                    // DashboardActivity, ProfileActivity, DashboardPagerAdapter
│   │   └── fragments/           // OverviewFragment, CareersFragment, ProgressFragment
│   ├── progress/                // ProgressActivity, ProgressAdapter
│   ├── splash/                  // SplashActivity
│   └── tree/                    // RoadmapTreeActivity, NodeDetailActivity, TreeNodeAdapter, ResourceAdapter
└── util/                        // PasswordHasher, UiUtils, Validators
```

---

## 🚀 How to Run & Build

1. Open **Android Studio** (2023.x or newer).
2. Select **File > Open** and open `SkillForge-Android`.
3. Let Gradle sync project dependencies.
4. Make sure the FastAPI backend is running (default base URL: `http://10.0.2.2:8000/` for emulator or custom host URL in `ApiConfig.java`).
5. Run the app on an Android Emulator or Physical Device (`minSdk 24`, `targetSdk 34`).
6. Build debug APK directly via command line:
   ```bash
   gradlew.bat assembleDebug
   ```

---

## 👤 Repository & License

- **GitHub Repository:** [https://github.com/AtifSaeed-10/SkillForge](https://github.com/AtifSaeed-10/SkillForge)
