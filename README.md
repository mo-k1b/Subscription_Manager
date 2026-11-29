# Subscription Manager

An Android app to track and manage your recurring subscriptions in one place. Built with Jetpack Compose and Material 3.

## Features

- **Dashboard** — Overview of all active subscriptions with total spending, active count, and nearest expiring subscription at a glance.
- **Add / Edit Subscriptions** — Record name, price, category, billing cycle (days, weeks, months, years), linked account, and description.
- **Statistics** — Spending breakdowns and filtering by category and status, with the option to exclude individual subscriptions from stats.
- **Expiration Alerts** — Visual banners and badges for subscriptions that are expiring soon or already expired.
- **Delete with Confirmation** — Safe deletion with a confirmation dialog.

## Tech Stack

| Layer | Library |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose |
| Database | Room (SQLite) |
| Async | Kotlin Coroutines & Flow |
| Architecture | MVVM (ViewModel + StateFlow) |
| Networking | Retrofit, OkHttp, Moshi |
| Background Work | WorkManager |

## Project Structure

```
app/src/main/java/com/example/submanager/
├── data/
│   ├── db/          # Room database, DAOs, enums & converters
│   ├── entity/      # SubscriptionEntity, UserEntity
│   └── repository/  # SubscriptionRepository
├── domain/          # Business logic (end-date calculation, notification rules)
├── ui/
│   ├── components/  # Reusable composables (StatCard, AlertBanner, StatusBadge, …)
│   ├── dashboard/   # Dashboard screen & ViewModel
│   ├── navigation/  # NavHost setup
│   ├── stats/       # Statistics screen & ViewModel
│   ├── subscription/ # Add/Edit form screen & ViewModel
│   └── theme/       # Colors, typography, theme
├── work/            # WorkManager workers
└── MainActivity.kt
```

## Requirements

- Android Studio Ladybug or newer
- JDK 11+
- Min SDK 26 (Android 8.0)
- Target SDK 37

## Getting Started

1. Clone the repository.
2. Open the project in Android Studio.
3. Sync Gradle and run on an emulator or device.
