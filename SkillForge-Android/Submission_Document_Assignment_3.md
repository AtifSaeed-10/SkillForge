# Android Application Development — Assignment 3 Submission Document

**Student / Developer Project:** SkillForge Android Application  
**Repository URL:** [https://github.com/AtifSaeed-10/SkillForge](https://github.com/AtifSaeed-10/SkillForge)  
**Package:** `com.skillforge.app`  
**Tech Stack:** Java 11, Material Components 3, ViewBinding, Retrofit 2, OkHttp, FastAPI Backend, PostgreSQL Database  

---

## 📋 Executive Summary

This document presents the complete implementation of **Assignment 3** for the **SkillForge** Android application. All mandatory features—including custom adapters, FastAPI/PostgreSQL backend data source integration, Options Menu, Context Menu, Popup Menu, Tab Navigation, and Material Navigation Drawer—have been fully implemented, integrated, and verified against the existing Assignment 2 application structure.

---

## 1. Custom Adapters & UI Components (`A`)

Existing adapters were verified, maintained, and updated to support interaction callbacks, context menus, and popup overflow menus:

- **`GoalAdapter.java`:** Displays weekly goal history using `LinearProgressIndicator` and Material Cards. Updated with a three-dot overflow button (`btnOverflow`) for Popup Menu and item view long-click listener for Context Menu. Handles empty states and updates dynamically upon goal creation, edition, or deletion.
- **`CareerAdapter.java` & `RoadmapAdapter.java`:** Displays career paths and nested roadmaps with filtering based on skill level.
- **`TreeNodeAdapter.java`:** Displays skill tree nodes with visual status indicators (`NOT_STARTED`, `IN_PROGRESS`, `COMPLETED`).
- **`ProgressAdapter.java`:** Renders user-enrolled roadmaps and completion percentages.
- **`ResourceAdapter.java`:** Renders external learning resources and documentation links.

---

## 2. Backend & Data Source Integration (`B`)

The application consumes data dynamically from the **FastAPI + PostgreSQL** backend via Retrofit 2:

- **JWT Authentication:** Handled via `AuthInterceptor` which appends `Authorization: Bearer <jwt_token>` header to all requests.
- **API Endpoints Integrated:**
  - `GET /careers`, `GET /roadmaps`, `GET /roadmaps/{id}/tree` (Career catalog & skill tree)
  - `GET /users/me/progress`, `GET /users/me/roadmaps` (User progress tracking)
  - `GET /users/me/goals`, `POST /users/me/goals`, `PUT /users/me/goals/{id}`, `DELETE /users/me/goals/{id}` (Weekly goals management)
- **UI State Handling:** Circular progress indicators, error toast messages, and empty state text views implemented across screens.

---

## 3. Options Menu Implementation (`C`)

Implemented in `DashboardActivity.java` via `res/menu/options_menu.xml`:

- **Menu Items:**
  1. **Refresh (`action_refresh`):** Reloads active tab content dynamically via `DashboardPagerAdapter.reloadTabContent()`.
  2. **My Profile (`action_profile`):** Navigates to `ProfileActivity`.
  3. **Settings (`action_settings`):** Opens a dialog displaying app version, active user email, and backend status.
  4. **Logout (`action_logout`):** Asks confirmation dialog, clears `SessionManager`, and redirects to `LoginActivity` with stack clearing flags (`FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`).

*Code Excerpt (`DashboardActivity.java`):*
```java
@Override
public boolean onCreateOptionsMenu(Menu menu) {
    getMenuInflater().inflate(R.menu.options_menu, menu);
    return true;
}

@Override
public boolean onOptionsItemSelected(@NonNull MenuItem item) {
    int itemId = item.getItemId();
    if (itemId == R.id.action_refresh) {
        pagerAdapter.reloadTabContent(binding.viewPager.getCurrentItem());
        Toast.makeText(this, "Refreshed current view", Toast.LENGTH_SHORT).show();
        return true;
    } else if (itemId == R.id.action_profile) {
        startActivity(new Intent(this, ProfileActivity.class));
        return true;
    } else if (itemId == R.id.action_settings) {
        showSettingsDialog();
        return true;
    } else if (itemId == R.id.action_logout) {
        confirmLogout();
        return true;
    }
    return super.onOptionsItemSelected(item);
}
```

---

## 4. Context Menu Implementation (`D`)

Implemented in `WeeklyGoalsActivity.java` on long-pressing goal history items via `res/menu/goal_context_menu.xml`:

- **Registration:** `registerForContextMenu(binding.goalsHistoryRecyclerView);`
- **Menu Items:**
  1. **View Details:** Displays full goal breakdown (Week start date, target hours, completed hours, percentage, status).
  2. **Edit Goal:** Opens a dialog to update target study hours, invoking `goalsRepository.updateGoal(...)`.
  3. **Delete Goal:** Prompts destructive confirmation dialog, calls `goalsRepository.deleteGoal(...)` endpoint, and reloads history.

*Code Excerpt (`WeeklyGoalsActivity.java`):*
```java
@Override
public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
    super.onCreateContextMenu(menu, v, menuInfo);
    getMenuInflater().inflate(R.menu.goal_context_menu, menu);
    int pos = goalAdapter.getContextMenuPosition();
    GoalDto selectedGoal = goalAdapter.getGoalAt(pos);
    if (selectedGoal != null) {
        menu.setHeaderTitle("Goal: Week of " + selectedGoal.getWeekStart());
    }
}
```

---

## 5. Popup Menu Implementation (`E`)

Implemented as a separate, independent popup menu triggered by tapping the three-dot overflow button (`btnOverflow`) on individual goal items (`res/menu/goal_item_popup_menu.xml`):

- **Mechanism:** Uses `androidx.appcompat.widget.PopupMenu(context, view)`.
- **Menu Items:** *View Details*, *Edit Goal Target*, *Delete Goal*.

*Code Excerpt (`GoalAdapter.java`):*
```java
private void showPopupMenu(View view, GoalDto item) {
    PopupMenu popupMenu = new PopupMenu(context, view);
    popupMenu.inflate(R.menu.goal_item_popup_menu);
    popupMenu.setOnMenuItemClickListener(menuItem -> {
        if (listener == null) return false;
        int itemId = menuItem.getItemId();
        if (itemId == R.id.action_popup_view_details) {
            listener.onViewDetails(item);
            return true;
        } else if (itemId == R.id.action_popup_edit) {
            listener.onEditGoal(item);
            return true;
        } else if (itemId == R.id.action_popup_delete) {
            listener.onDeleteGoal(item);
            return true;
        }
        return false;
    });
    popupMenu.show();
}
```

---

## 6. Tab Navigation Implementation (`F`)

Implemented in `DashboardActivity.java` using Material Components `TabLayout` + `ViewPager2` + `FragmentStateAdapter` + `TabLayoutMediator`:

- **Tabs:**
  1. **Overview Tab (`OverviewFragment`):** Features greeting banner, user avatar, and 6 core module cards (Careers, Skill Tree, Resources, Progress, Goals, Projects).
  2. **Careers Tab (`CareersFragment`):** Displays career catalog and roadmap lists with difficulty filtering chips.
  3. **Progress Tab (`ProgressFragment`):** Displays overall completion stats (Enrolled count, Completed count) and enrolled roadmaps list.

---

## 7. Navigation Drawer Implementation (`G`)

Implemented in `DashboardActivity.java` using `DrawerLayout` and `NavigationView`:

- **Navigation Header (`nav_header_main.xml`):** Features SkillForge branding banner, user avatar circle with initials, user name, and email.
- **Drawer Menu Items (`res/menu/drawer_menu.xml`):**
  - *Dashboard Overview* (Switches to Tab 0)
  - *Careers & Roadmaps* (Switches to Tab 1)
  - *My Progress* (Switches to Tab 2)
  - *Weekly Goals* (Launches `WeeklyGoalsActivity`)
  - *My Profile* (Launches `ProfileActivity`)
  - *Logout* (Clears session & launches `LoginActivity`)
- **Toggle:** `ActionBarDrawerToggle` attached to MaterialToolbar hamburger icon.

---

## 8. Verification & Build Status

- **Gradle Build:** Executed `gradlew.bat assembleDebug` -> **BUILD SUCCESSFUL**.
- **Compilation:** 0 errors. All ViewBinding, resources, and menu references verified.
- **Preservation:** All Assignment 2 authentication flows, local fallback auth, and REST API clients retained without breaking changes.

---

## 📸 Recommended Manual Screenshot Capture Checklist (for Submission Report)

For the final 2–3 page submission report, capture the following screenshots from the running app / emulator:

1. **Dashboard with Tab Navigation & Options Menu:** Capture `DashboardActivity` showing the top Toolbar, Options Menu opened (Refresh, Profile, Settings, Logout), and `TabLayout` (Overview, Careers, Progress).
2. **Navigation Drawer:** Capture `DashboardActivity` with the Navigation Drawer opened, showing the custom user header banner and drawer menu options.
3. **Weekly Goals with Context Menu:** Capture `WeeklyGoalsActivity` after long-pressing a goal card to show the Context Menu ("Goal Options").
4. **Weekly Goals with Popup Menu:** Capture `WeeklyGoalsActivity` after tapping the three-dot overflow icon (`btnOverflow`) on a goal item to display the Popup Menu.
5. **Careers & Filter Chips (Tab 2):** Capture the Careers tab showing difficulty level filter chips (All Levels, Beginner, Intermediate) and career item cards.
6. **Progress Breakdown (Tab 3):** Capture the Progress tab showing the enrolled and completed counter widgets and enrolled roadmap cards.
7. **GitHub Repository:** Capture the updated GitHub repository page at `https://github.com/AtifSaeed-10/SkillForge`.
