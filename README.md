# Fahad-Ai

> All-in-one open-source Android productivity assistant featuring Hijri/Gregorian scheduling, prayer conflict alerts, ZATCA VAT & Zakat calculators, and smart AI workflows.

## Overview

Initial public open-source release of **Fahad-Ai**, an Android daily productivity and personal assistant tailored for localized Saudi workflows, smart scheduling, and financial utilities. Built with Kotlin and Jetpack Compose in a clean **White Smooth Flowing** Material 3 aesthetic, it supports work-shift (`Dawam`) management, Islamic worship tracking, a digital services store, and instant bilingual Arabic/English (`RTL`/`LTR`) switching.

---

## Key Features

### 1. Home Hub & Daily Brief
- **Floating Capsule Top Bar:** Displays the live Umm Al-Qura Hijri date, user achievement progress ring, points wallet balance (`1 point = 1 SAR`), and one-tap Arabic/English language switcher.
- **Today's Summary:** Highlights the next prayer time, active work-shift (`Dawam`) check-in status, and automatic conflict banners when appointments overlap with prayer times.
- **Behavioral Insights:** Contextual daily reminders encouraging prayer consistency and Quran reading goals.
- **Quick Saudi Calculators & Tools:** Instant access to the Zakat calculator, ZATCA 15% VAT calculator, and a haptic quick-Tasbeeh counter.

### 2. Smart Dual Calendar & Dawam (Work-Shift) System
- **Synchronized Hijri / Gregorian Calendar:** Dynamically computes the Hijri date as you navigate across days and highlights **Ayyam al-Beed** (13th–15th of the Hijri month) and Sunnah Monday/Thursday fasting days.
- **Dawam Schedule Management:** Supports Saudi work schedules including Government, Private Sector, Rotating Shifts, Military, University lectures, and School timetables, complete with a check-in action and reward points.
- **Automatic Conflict Detection:** Flags newly added or existing events when they overlap with prayer times (orange alert) or active work hours (red alert).

### 3. Islamic Worship Suite
- **Five Daily Prayers & Sunnah Tracker:** Track Fajr, Dhuhr, Asr, Maghrib, and Isha attendance (`Mosque`, `Solo`, `Late`) along with before/after Sunnah prayers, Duha, and Qiyam al-Layl, earning reward points for consistency.
- **Qibla Compass:** Calculates the precise azimuth bearing toward the Holy Kaaba in Makkah from the user's coordinates.
- **Fasting & Ramadan Countdown:** Tracks daily fasting status and estimates the remaining days until Ramadan.
- **Quran Progress & Reader:** Tracks daily pages read, Juz progress (30 Juz / 604 pages), and includes Uthmani script rendering.
- **Digital Tasbeeh:** Interactive dhikr counter with customizable phrases and haptic vibration feedback.

### 4. Saudi Financial & Legal Utilities
- **Zakat Calculator:** Computes the 2.5% annual Zakat due on net Zakatable wealth in SAR.
- **ZATCA VAT Calculator:** Calculates 15% Saudi Value Added Tax for both tax-exclusive and tax-inclusive amounts.
- **Labor Law Templates:** Generates structured employment contract summaries aligned with Saudi Labor Law standards.

### 5. AI Agents Marketplace & Chat
- **Specialized Saudi Assistants:** Includes five domain-focused assistants—Daily Personal Assistant, Career Coach (`ATS` CV & interview prep), Executive Business Secretary, Educator, and University Study Guide.
- **Interactive Chat:** Multi-turn conversation interface with quick prompt suggestions, contextual responses, and one-tap copy.

### 6. Digital Services Store & Points Economy
- **Digital Products:** ATS-ready CV templates, restaurant menu designs, daily Saudi job digests, Qiwa-aligned labor contract bundles, and ZATCA tax invoice templates.
- **Points & Coupons:** Redeem points earned through daily habits (`1 point = 1 SAR`), apply discount coupons, or top up balances with single-use recharge codes.

### 7. Privacy-First Settings
- Offline-first local state architecture (`android:allowBackup="false"`).
- Granular toggles for prayer, work-shift, and calendar notifications, Umm Al-Qura calculation preferences, and local data reset.
- Debug-only developer mode (automatically disabled in release builds).

---

## Tech Stack

- **Language:** Kotlin 2.2
- **UI Framework:** Jetpack Compose + Material Design 3 (M3)
- **Architecture:** Clean Architecture / MVVM (`domain`, `data`, `ui`)
- **State & Concurrency:** Kotlin Coroutines & `StateFlow`
- **Navigation & Media:** Jetpack Navigation Compose, Coil
- **Local Storage & Networking (Ready):** Room, Retrofit, OkHttp, Moshi
- **Build System:** Gradle Kotlin DSL (`.gradle.kts`) with Version Catalog (`gradle/libs.versions.toml`) & Secrets Gradle Plugin
- **Testing:** JUnit 4, Kotlinx Coroutines Test, Robolectric
- **SDK Targets:** `minSdk = 24` | `compileSdk = 36` | `targetSdk = 36`

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge Compose host activity
├── data/
│   └── repository/
│       └── FahadRepository.kt       # Offline-first state flows & business logic
├── domain/
│   ├── model/
│   │   └── Models.kt                # Worship, Calendar, Dawam, Agent, Store & User models
│   └── util/
│       ├── HijriCalendarHelper.kt   # Astronomical Umm Al-Qura Hijri date converter
│       ├── QiblaCalculator.kt       # Bearing calculation toward Makkah
│       └── SaudiCalculators.kt      # Zakat (2.5%), ZATCA VAT (15%), and contract helpers
└── ui/
    ├── FahadApp.kt                  # Root navigation shell & instant RTL/LTR provider
    ├── components/                  # WhiteFlowingCard, FloatingCapsuleTopBar, SmoothBottomNavBar, AchievementProgressRing
    ├── screens/
    │   ├── home/                    # HomeScreen
    │   ├── calendar/                # CalendarScreen (Hijri + Dawam + conflict alerts)
    │   ├── agents/                  # AgentsScreen & AgentChatScreen
    │   ├── store/                   # StoreScreen
    │   ├── worship/                 # WorshipScreen (Prayers, Qibla, Fasting, Quran, Tasbeeh)
    │   └── settings/                # SettingsScreen
    └── theme/                       # Material 3 Color, Theme & Typography
```

---

## Getting Started

### Prerequisites
- **Android Studio** Ladybug or newer (supporting AGP 9.x)
- **JDK 11** or higher
- **Android SDK 36** installed

### Setup Instructions

1. **Clone the repository**
   ```bash
   git clone https://github.com/bbm055633/fahad-in-humain-.git
   cd fahad-in-humain-
   ```

2. **Configure environment variables (optional)**
   Copy `.env.example` to `.env` if you plan to supply optional API keys via the Secrets Gradle Plugin:
   ```bash
   cp .env.example .env
   ```
   > **Note:** Never commit `.env`, `local.properties`, `app/google-services.json`, or release `.jks`/`.keystore` files. All of these are excluded in `.gitignore`.

3. **Build & Run**
   - Open the project in Android Studio and let Gradle sync.
   - Or build the debug APK from the command line:
     ```bash
     ./gradlew :app:assembleDebug
     ```

4. **Run Unit Tests**
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```

---

## Contributing

Contributions, issues, and feature requests are welcome! Feel free to open a pull request or submit an issue.

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
