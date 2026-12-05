# Liquid Tracker Android

A minimal, offline-first hydration tracker for Android phones, built with Kotlin and Jetpack Compose.

Liquid Tracker Android helps you hit a daily water goal with one-tap logging, a live progress
ring, a drink history, and gentle local reminders when it has been a while since your
last glass.

![Kotlin](https://img.shields.io/badge/Kotlin-2.0-purple?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)
![License](https://img.shields.io/badge/License-GPLv3-blue)

## Screenshots

| Home | History | Settings |
| :---: | :---: | :---: |
| ![Home screen with progress ring and quick add buttons](docs/screenshots/home.png) | ![History screen with drink log and summary](docs/screenshots/history.png) | ![Settings screen with daily goal stepper](docs/screenshots/settings.png) |

## Features

- **Daily progress ring** — animated visual feedback of intake versus your goal.
- **Quick add** — log 125 ml, 250 ml, 333 ml, or 500 ml in a single tap, with a per-size counter.
- **Undo and reset** — remove the last drink or start the day over without leaving the home screen.
- **History** — every drink with its timestamp, plus a summary grouped by portion size and a total drink count.
- **Configurable goal** — set a daily target between 500 ml and 5,000 ml in 100 ml steps (default 2,500 ml).
- **Hydration reminders** — a local notification 90 minutes after the last logged drink.
- **Private by design** — no account, no network calls, no analytics. All data stays on the device.

## Architecture

Liquid Tracker Android is a small Jetpack Compose app that follows an MVVM-style split: composable screens observe a
single `ViewModel` that owns the state, persists it, and coordinates reminder
scheduling. There is no backend and no third-party dependency.

```mermaid
flowchart TD
    A[Compose UI<br/>HomeScreen · HistoryScreen · SettingsScreen] -->|observe / mutate| B[LiquidViewModel]
    B -->|save & load| C[LiquidRepository]
    C -->|read/write| D[(SharedPreferences)]
    B -->|schedule after each drink| E[ReminderScheduler]
    E -->|AlarmManager + BroadcastReceiver| F[Android notification]
    A -.->|progress ring · counters| B
```

### Layers

| Layer | Type | Responsibility |
| --- | --- | --- |
| Presentation | `HomeScreen`, `HistoryScreen`, `SettingsScreen` | Render state, capture taps, animate the progress ring and counters. |
| State | `LiquidViewModel` (`AndroidViewModel`) | Single source of truth for intake, goal, history, and per-size counts. Persists changes and schedules reminders. |
| Persistence | `LiquidRepository` | Lightweight on-device storage using `SharedPreferences` (JSON-encoded history and amount counts). |
| Services | `ReminderScheduler` / `ReminderReceiver` | Schedules and displays a hydration reminder notification 90 minutes after the last drink. |
| Platform | Jetpack Compose, Material 3, AlarmManager, NotificationManager | UI framework and local notification delivery. |

### Project structure

```text
Liquid-Tracker-Android/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/bmerza/liquidtracker/
│       │   ├── MainActivity.kt              # Entry point, notification permission, navigation
│       │   ├── model/
│       │   │   ├── IntakeRecord.kt          # Drink record model
│       │   │   ├── LiquidRepository.kt      # SharedPreferences persistence
│       │   │   ├── LiquidViewModel.kt       # Observable state and business logic
│       │   │   └── ReminderScheduler.kt     # Notification scheduling + receiver
│       │   └── ui/
│       │       ├── HomeScreen.kt            # Home screen, progress ring, quick add
│       │       ├── HistoryScreen.kt         # Drink log and summary
│       │       ├── SettingsScreen.kt        # Daily goal configuration
│       │       └── theme/
│       │           ├── Color.kt
│       │           └── Theme.kt
│       └── res/                             # Strings, theme, launcher icons
├── docs/
│   └── screenshots/
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

### Data model

| Key | Type | Persistence | Notes |
| --- | --- | --- | --- |
| `currentIntake` | `Double` | `SharedPreferences` | Total millilitres logged today. |
| `dailyGoal` | `Double` | `SharedPreferences` | Daily target, defaults to 2,500 ml. |
| `intakeHistory` | `List<IntakeRecord>` | `SharedPreferences` (JSON) | Ordered log of drinks, each with `id`, `amount`, and `timestamp`. |
| `amountCounts` | `Map<Double, Int>` | `SharedPreferences` (JSON) | Number of drinks per portion size; drives the quick-add counters and summary. |

`quickAddAmounts` (`125`, `250`, `333`, `500` ml) is a constant in `LiquidViewModel`.

### Core flows

- **Add a drink** — `addIntake(amount)` increases `currentIntake`, appends an `IntakeRecord`, and increments the matching amount count. State is persisted to `SharedPreferences`, and the next reminder is scheduled 90 minutes out.
- **Undo** — `undoLastIntake()` removes the last record, subtracts its amount (clamped at zero), and decrements the count, deleting the key when it reaches zero.
- **Reset day** — `resetDaily()` clears the intake, history, and counts.
- **Progress** — `getProgress()` returns `min(currentIntake / dailyGoal, 1.0)`, which the ring animates.
- **Reminders** — on launch the app creates a notification channel and requests notification permission (Android 13+). After each logged drink, `ReminderScheduler` replaces any pending alarm with a reminder scheduled 90 minutes later.

## Requirements

- Android Studio (latest stable recommended)
- Android SDK 35
- An Android phone or emulator running Android 8.0 (API 26) or newer
- JDK 17

## Getting started

1. Clone the repository:
   ```bash
   git clone https://github.com/bmerza/Liquid-Tracker-Android.git
   cd Liquid-Tracker-Android
   ```
2. Open the project folder in **Android Studio**.
3. Let Gradle sync complete.
4. Select an Android device or emulator and press **Run**.

### Run on a physical Android phone

1. On your phone, enable **Developer options** and **USB debugging**.
2. Connect the phone to your computer with a USB cable.
3. Accept the USB debugging prompt on the phone.
4. In Android Studio, select your phone from the device picker and press **Run**.

### Build from the command line

```bash
./gradlew :app:installDebug
```

## Permissions

- `POST_NOTIFICATIONS` — used to show hydration reminder notifications on Android 13+.

## License

Copyright (C) 2024 Bogdan Merza.

This program is free software: you can redistribute it and/or modify it under the
terms of the **GNU General Public License as published by the Free Software
Foundation, either version 3 of the License, or (at your option) any later version**.

This program is distributed in the hope that it will be useful, but **without any
warranty**; without even the implied warranty of merchantability or fitness for a
particular purpose. See the [GNU General Public License](LICENSE) for more details.
