# Project Plan

Build a native Android app "Subscription Manager" in Kotlin using SQLite (Room), Jetpack Compose, Material 3, MVVM, DataStore session management, WorkManager periodic notifications, custom launcher icon, responsive layout (phones/tablets).

Features:
- Register & Login with salted PBKDF2 password hashing, DataStore session, Initials avatar based on gender (blue for male, pink for female).
- Dashboard: Header with Avatar/Logout, Notification banners (0d critical, 1d urgent, 2-3d warning), 3 Stat Cards (Total Spent, Active Subscriptions, Nearest Ending), Nearest Ending gradient card (#667eea to #764ba2), Active Subscriptions list with inline actions, FAB for Add, link to Stats.
- Add / Edit Subscription: Shared composable, validation, category dropdown, duration & unit (days/months/years), date picker, status, exclude from stats & enable notification checkboxes.
- Statistics screen: Filter by Status & Category, summary cards, top 10 highest spent subscriptions, spending by category, subscriptions by status.
- Background WorkManager ExpiryCheckWorker for daily local notifications.
- Custom green adaptive launcher icon with white renewal/currency glyph & notification small icon.
- Full M3 styling (#F5F7FA background, custom badge & alert banner colors, currency formatting, dark mode support, phone/tablet adaptive).

## Project Brief

# Project Brief: Subscription Manager

## Features

1. **User Authentication & Session Management**: Secure registration and login using salted PBKDF2 password hashing, DataStore-backed session persistence, and custom gender-based avatar styling.
2. **Dashboard & Renewal Alerts**: Interactive home dashboard featuring top notification banners for upcoming renewals (0d critical, 1d urgent, 2-3d warning), summary statistic cards, nearest ending subscription banner, and active subscription management.
3. **Subscription CRUD Management**: Dynamic form screens for creating and editing subscriptions with category dropdowns, dynamic duration and unit inputs (days/months/years), date picker integration, and notification toggles.
4. **Analytics & Spending Insights**: Dedicated statistics screen with status and category filtering, featuring top 10 highest-spent subscriptions, category cost breakdowns, and status distribution summaries.
5. **Automated Background Notifications**: Daily local notifications powered by Android WorkManager (`ExpiryCheckWorker`) to alert users of impending subscription renewals.

## High-Level Tech Stack

- **Language**: Kotlin
- **UI Framework & Design System**: Jetpack Compose with Material 3 styling, custom color palettes (#F5F7FA background, alert badges), and dark mode support
- **Architecture**: MVVM (Model-View-ViewModel) utilizing Kotlin Coroutines and StateFlow
- **Navigation & Adaptive Strategy**: **Jetpack Navigation 3** (state-driven navigation) and **Compose Material Adaptive** library for adaptive phone and tablet layouts
- **Data Persistence**:
  - **Room Database**: Local SQLite abstraction for managing subscription entities
  - **Jetpack DataStore**: Lightweight session and preference storage
- **Background Processing**: WorkManager for periodic background checking and local notification dispatch
- **Security & Assets**: Salted PBKDF2 password hashing and custom adaptive launcher icon with renewal glyph

## Implementation Steps
**Total Duration:** 108h 56m 14s

### Task_1_DataAndAuth: Implement Room database for Subscriptions, DataStore session manager, salted PBKDF2 password hashing utility, unit tests, and Auth feature with Register and Login Compose screens.
- **Status:** COMPLETED
- **Updates:** Task 1 completed successfully. Room database entities, DAOs, AppDatabase created with foreign key enforcement. PBKDF2 salted password hashing implemented. SessionManager using Jetpack DataStore set up. EndDateCalculator and NotificationRules domain models built. AuthViewModel, LoginScreen, RegisterScreen created and integrated. All 20 unit tests passed and assembleDebug built cleanly.
- **Acceptance Criteria:**
  - Room database with Subscription entity and DAO implemented
  - PBKDF2 salted password hashing utility and DataStore session manager set up
  - Register and Login screens created with AuthViewModel and authentication flow
  - Unit tests for Auth and password hashing pass
- **Duration:** 13m 54s

### Task_2_SubscriptionCRUDAndWorker: Implement Subscription Repository, Subscription ViewModel, dynamic Create/Edit subscription form screens (category dropdown, dynamic duration/unit inputs, date picker, notification toggles), and WorkManager ExpiryCheckWorker for local renewal notifications.
- **Status:** COMPLETED
- **Updates:** Task 2 completed successfully. SubscriptionRepository implemented with user-scoping. SubscriptionFormViewModel and SubscriptionFormScreen created with validation, dropdowns, date picker, checkboxes, and edit/add modes. WorkManager ExpiryCheckWorker, NotificationHelper, NotificationScheduler, and ic_stat_subscription created. 28 unit tests passed and assembleDebug built cleanly.
- **Acceptance Criteria:**
  - Subscription CRUD form screens and ViewModel fully integrated with Room
  - Dynamic duration/unit inputs, category dropdown, and date picker functional
  - WorkManager ExpiryCheckWorker created to send daily local renewal notifications
- **Duration:** 7m 27s

### Task_3_DashboardAnalyticsAdaptive: Implement Dashboard screen with renewal alert banners (0d/1d/2-3d), summary cards, and nearest subscription banner. Implement Analytics screen with top 10 expenses, category breakdowns, and status distribution. Integrate Navigation 3 and adaptive layouts for phone/tablet alongside custom launcher icons.
- **Status:** COMPLETED
- **Updates:** Task 3 completed successfully. M3 design system with custom color palette, InitialsAvatar, StatusBadge, AlertBanner, StatCard implemented. DashboardScreen built with banners, summary cards, gradient nearest ending card, active subs list with delete confirmation and quick toggles. StatsScreen built with filters, top 10 expenses, category breakdown, status distribution. Navigation graph set up with session check. Custom launcher icons created and POST_NOTIFICATIONS permission added. All 34 unit tests passed and assembleDebug built cleanly.
- **Acceptance Criteria:**
  - Dashboard screen displaying renewal alert banners, summary cards, and active subscriptions
  - Analytics screen rendering spending insights, category breakdowns, and top expenses
  - Navigation 3 state-driven routing and Compose Material Adaptive layout support for phone/tablet integrated
  - Custom adaptive app launcher icon created
- **Duration:** 108h 34m 53s

### Task_4_RunAndVerify: Build application, execute full unit test suite, verify runtime stability, and instruct critic_agent to verify application stability (no crashes), confirm alignment with user requirements, and report critical UI issues.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - make sure all existing tests pass
  - build pass
  - app does not crash
  - critic_agent verified application stability, zero crashes, alignment with user requirements, and reported no critical UI issues
- **StartTime:** 2026-11-23 22:15:08 CET

