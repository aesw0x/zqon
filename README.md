<p align="center">
  <img src="branding/zqon-logo.svg" alt="zqon logo" width="104" height="104" />
</p>

<h1 align="center">zqon</h1>

<p align="center">
  <strong>Local-first Android fitness, interactive muscle-map workout tracker, nutrition &amp; wellness app.</strong><br />
  Built with Jetpack Compose and the Frosted Jelly design system.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android_12%2B_(API_31--36)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Platform" />
  <img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose_M3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Compose" />
  <img src="https://img.shields.io/badge/Storage-Local--First-0A0A0A?style=flat-square" alt="Local-First" />
  <a href="https://github.com/aesw0x/zqon/releases/latest">
    <img src="https://img.shields.io/github/v/release/aesw0x/zqon?style=flat-square&color=111111&label=Release" alt="Latest Release" />
  </a>
</p>

---

## Downloads

Pre-built, signed release APKs are published automatically to **[GitHub Releases](https://github.com/aesw0x/zqon/releases)** whenever `versionName` changes on `main`.

| APK Variant | Best For |
| --- | --- |
| `arm64-v8a` | Almost all modern Android phones (smallest download) |
| `armeabi-v7a` | Older 32-bit Android devices |
| `x86_64` / `x86` | Android emulators and x86 tablets |
| `universal` | Works on every device if you're unsure |

---

## Features

### Training & Interactive Muscle Map
- **Per-Muscle Coverage Map & 3D Body Model**: Switch between a male/female 3D figure and an interactive muscle map colored dynamically by completed volume percentage.
- **Active Workout Sessions**: Guided rep-based and time-based sessions (including long martial-arts rounds), rest timers, interval audio cues, haptic feedback, wake-lock option, exercise icons by movement category, and draft resume.
- **Weekly Split Planner & Presets**: Customize your 7-day schedule, save/apply/edit reusable weekly routine presets (8 starter presets included), and browse workout history.
- **Smart Exercise Library**: Fuzzy search (handles spacing, hyphens, and spelling variations), primary/secondary muscle targeting, duplicate detection, and manual custom exercise creation including boxing and martial arts (with Kalaripayattu).

### Nutrition & Wellness
- **Multi-Source Food Tracking**: Local USDA & IFCT-2017 food catalog plus optional Open Food Facts lookup and Google Play Services barcode scanning.
- **Smart Calorie & Macro Estimator**: Mifflin-St Jeor target calculator based on your birthday (auto-updating age), height, weight, target weight, gender, training phase, and weekly frequency.
- **Hydration, Steps, Sleep & Meditation**: Quick water logging with undo toasts, hardware step-sensor tracking with manual fallback, sleep logs, and guided breathing/meditation timer.
- **Activity Rings & Trends**: Daily health rings, weight history chart, muscle target breakdowns, and weekly summaries.

### Connected Health, Privacy & Backup
- **Local-First by Default**: All workouts, nutrition logs, routines, and settings live on your device. No account or cloud backend required.
- **Optional Google Health Connect Sync**: Read steps, sleep, weight, VO₂ max, and resting heart rate; optionally write workouts, calories, nutrition, hydration, and weight — strictly for permissions you approve.
- **Full JSON Backup & CSV Exports**: Export/restore your entire app state as JSON, export workouts and nutrition logs to CSV, and restore backups directly from onboarding.
- **In-App GitHub Auto-Updater**: Silently checks GitHub Releases on launch, pops up a Frosted Jelly update card with changelog and download progress when a newer version is available, and lets you manually check from **Settings → About zqon**.

### Experience & Motion
- **Frosted Jelly Design System**: Warm near-white light mode and true-black AMOLED dark mode, borderless quiet cards, custom Jelly press & Physics Bounce overscroll, and predictive-back screen transitions.
- **Adaptive & Monochrome Icon + Theme-Following Splash**: Soft-Corner Twin-Z launcher icon (with Android 13+ monochrome support) and a synchronized stroke-trace splash animation that adapts to light/dark theme and respects Reduce Motion.
- **Guided Onboarding**: 5-step skippable setup covering backup restore, personal details (with birthday picker), goals, experience & smart equipment matching, and starter weekly splits.

---

## Project Structure

```text
zqon/
├── app/                     # Android app (com.aeswox.zqon)
│   ├── src/main/java/com/aeswox/zqon/
│   │   ├── data/            # State store, models, catalogs, backup, onboarding logic
│   │   ├── health/          # Google Health Connect integration
│   │   ├── notifications/   # Workout, weekly summary & hydration reminders
│   │   ├── sensors/         # Hardware step counter & WorkManager snapshots
│   │   └── ui/              # Home, Workouts, Session, Wellness, Stats, Profile, Settings, Onboarding
│   └── src/test/            # Unit tests
├── frosted-jelly/           # Reusable Compose design system library
├── branding/                # Brand assets (zqon-logo.svg)
├── .github/workflows/       # Automated signed multi-ABI APK releases
├── AGENTS.md                # UI & Frosted Jelly implementation rules
└── FROSTED_JELLY.md         # Frosted Jelly design system documentation
```

---

## Building Locally

Requires **JDK 21** and the **Android SDK** (compileSdk 37, minSdk 31, targetSdk 36).

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Run unit tests & lint
./gradlew :app:testDebugUnitTest :app:lintDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

### Signed Release Builds

Release builds use R8 minification/shrinking and multi-ABI splits (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`, `universal`). To sign locally, provide these environment variables before running `./gradlew :app:assembleRelease`:

- `KEYSTORE_PATH` — path to your `.jks` keystore
- `STORE_PASSWORD` — keystore password
- `KEY_ALIAS` — signing key alias
- `KEY_PASSWORD` — key password

In CI, these are configured as repository secrets (`KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) and triggered automatically on `main` whenever `versionName` in `app/build.gradle.kts` is bumped to a new version.

---

## License

All rights reserved. Feel free to inspect the source for learning; add an explicit open-source license before redistributing.
