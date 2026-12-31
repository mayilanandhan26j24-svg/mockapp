# RainWater Calculator (`mockapp`)

> **A Flutter & Dart mobile/web application shell for rooftop rainwater harvesting estimation and storage tank planning.**

---

## 1. Project Metadata

| Field | Details |
|---|---|
| **App Name** | RainWater Calculator |
| **Package Name** | `rainwater_calculator` |
| **Android Application ID** | `com.example.rainwater_calculator` *(placeholder — update before store release)* |
| **Version** | `1.0.0+1` (`versionName: 1.0.0`, `versionCode: 1`) |
| **Repository (Target)** | https://github.com/mayilanandhan26j24-svg/mockapp.git |
| **Template Origin** | https://github.com/haseeb26bsccs-hash/greatest.git |
| **Platforms** | Android, Web (PWA manifest included) |
| **Framework & Language** | Flutter (`>=3.47.0`, stable channel) · Dart (`^3.14.3`) |
| **Design System** | Material 3 (`ThemeData`, light & dark themes, system mode) |
| **Package Visibility** | Private (`publish_to: 'none'`) |
| **Current Status** | Initial Prototype / App Shell *(core calculator, persistence, and guide screens pending)* |
| **Maintainer** | `mayilanandhan26j24-svg` (`mayilanandhan.26j24@kprcas.ac.in`) |

---

## 2. Overview

**RainWater Calculator** is a cross-platform Flutter application designed to help households, builders, and community planners estimate rooftop rainwater collection potential and choose suitable water storage tank capacities.

The repository currently contains the working **Material 3 application shell** inside `Source-Code/`: a four-destination bottom navigation layout (`Home`, `Calculate`, `History`, `Guide`), a styled dashboard hero card, system-aware light/dark theming, Android and Web platform scaffolding, a baseline widget test, and developer workflow automation (`setup/`, `.agents/`, `CHANGELOG.md`).

> **Current Implementation Scope:** The app runs offline with no backend or login required. Core calculation logic, `shared_preferences`-backed history persistence, and harvesting guide content are planned next; those screens currently serve as clean placeholders.

---

## 3. Objectives

1. **Simplify rainwater estimation:** Turn rooftop area, surface runoff coefficient, and rainfall inputs into clear harvestable water volume estimates.
2. **Recommend practical tank sizing:** Guide users toward suitable storage tank capacities based on estimated yield and household demand.
3. **Support offline-first usage:** Run reliably without requiring internet connectivity, accounts, or cloud servers.
4. **Keep navigation intuitive and accessible:** Provide a clean Material 3 interface supporting both light and dark system themes across mobile and web viewports.
5. **Maintain clean architecture & traceable progress:** Organize Dart code into modular folders (`core/`, `models/`, `providers/`, `routes/`, `screens/`, `services/`, `theme/`, `utils/`, `widgets/`) and track development through verified, meaningful Git commits and `CHANGELOG.md` entries.
6. **Ship installable builds:** Produce verified Android APK / AAB artifacts via `flutter build` with zero static-analysis errors and passing tests.

---

## 4. End-Users and Capabilities

| End-User Group | Goal | Current Capability (Shell) | Planned Capability (Full App) |
|---|---|---|---|
| **Homeowners & Households** | Estimate rainwater savings and choose a home tank size | View dashboard intro and jump to the `Calculate` tab | Enter roof dimensions, runoff type, and rainfall; view tank recommendations |
| **Property Managers & Builders** | Compare harvesting potential across buildings | Navigate across `Home`, `Calculate`, `History`, and `Guide` | Save, label, filter, and compare multiple site calculations offline |
| **Sustainability Learners & Students** | Understand rainwater harvesting fundamentals | Open the `Guide` tab placeholder | Browse tips on catchment efficiency, filtration, first-flush diverters, and maintenance |
| **Community / Urban Planners** | Run quick on-site feasibility checks offline | Use the app without network access or sign-in | Export/share calculation summaries for planning discussions |

---

## 5. Implemented Features

### Currently Implemented

- **Material 3 Light & Dark Theme (`Source-Code/lib/theme/app_theme.dart`)**
  - Seed-based `ColorScheme` (`#177B86`) supporting both `Brightness.light` and `Brightness.dark`.
  - Custom scaffold backgrounds (`#F5F9F8` light, `#101718` dark) and flat rounded card styling (`borderRadius: 20`).
  - Automatic system theme following (`ThemeMode.system`).
- **Persistent 4-Tab Navigation Shell (`Source-Code/lib/app.dart`)**
  - Uses `IndexedStack` so tab state is preserved when switching between `Home`, `Calculate`, `History`, and `Guide`.
  - Uses Material 3 `NavigationBar` with outlined/filled icon pairs.
- **Dashboard Screen (`Source-Code/lib/screens/dashboard_screen.dart`)**
  - Displays the `RainWater` header and `Collection planner` subtitle.
  - Features a primary-to-tertiary gradient hero card with a `Start calculation` button that routes directly to the `Calculate` tab (`_selectedIndex = 1`).
- **Platform & Entry Scaffolding**
  - Dart entry point (`Source-Code/lib/main.dart`), Android host (`MainActivity.kt`, `AndroidManifest.xml`, `build.gradle.kts`), and Web PWA shell (`web/index.html`, `web/manifest.json`).
  - Modular folder skeleton reserved with `.gitkeep` files under `Source-Code/lib/`.
- **Automated Baseline Test (`Source-Code/test/widget_test.dart`)**
  - Verifies the app shell renders `RainWater`, `Calculate`, `History`, and `Guide`.
- **Developer Workflow & Tooling**
  - `setup/setup.ps1` for Git identity/remote setup.
  - `.agents/skills/commit-progression-changelog-builder/` (skill + Python helper `update_changelog.py`) and `opencode.json` for two-commit progression tracking in `CHANGELOG.md`.

### Placeholders / Pending Implementation

- **Calculator Screen (`calculator_screen.dart`):** Placeholder (`"Calculator"`). Needs input form, validation, runoff coefficients, formula engine, and results view.
- **History Screen (`history_screen.dart`):** Placeholder (`"No saved calculations"`). Needs local CRUD via `shared_preferences`.
- **Guide Screen (`guide_screen.dart`):** Placeholder (`"Harvesting tips"`). Needs structured rainwater harvesting reference content.
- **Local Persistence Wiring:** `shared_preferences: ^2.5.3` is declared in `pubspec.yaml` but not yet imported in Dart code.
- **Release APK Artifact:** `apk/` currently contains only `apk/README.md`; no release `.apk` or `.aab` has been built/stored yet.
- **App Screenshots:** `assets/screenshots/01-app-shell.png` currently holds a planning reference image rather than a live capture of the running app.

---

## 6. Technical Stack

| Category | Technology / Package | Version / Source |
|---|---|---|
| **Framework** | Flutter (stable channel, rev `493b58a7f990b9f69491a0116208c713946ece77`) | `>=3.47.0` (`pubspec.lock`) |
| **Language** | Dart | `^3.14.3` (`>=3.14.3 <4.0.0`) |
| **UI Library** | `material_ui` (Material 3) | `^1.14.0` (locked `1.14.0`) |
| **Local Storage** | `shared_preferences` | `^2.5.3` (locked `2.5.6`) *(declared, not yet wired)* |
| **Testing** | `flutter_test` | Flutter SDK |
| **Linting / Static Analysis** | `flutter_lints` (`lints` `6.1.0`) | `^6.0.0` (locked `6.0.0`) |
| **App Icon Generator** | `flutter_launcher_icons` | `^0.14.3` *(declared in `pubspec.yaml`)* |
| **Android Build** | Gradle · AGP · Kotlin · Java | Gradle `9.5.0` · AGP `9.3.1` · Kotlin `2.4.20` · JVM `17` |
| **Web Target** | HTML5 + Web App Manifest (PWA) | `Source-Code/web/` |
| **Version Control & Scripting** | Git, GitHub, PowerShell, Python 3 | `setup/`, `.agents/skills/` |
| **Backend / Cloud** | None (offline-first architecture) | N/A |

---

## 7. Architecture & Workflow Diagram

### Application Architecture (Current Shell + Planned Layers)

```mermaid
flowchart TD
    Main["lib/main.dart (runApp)"] --> App["RainWaterApp (lib/app.dart)"]
    App --> Theme["AppTheme (lib/theme/app_theme.dart)"]
    App --> Nav["Scaffold + IndexedStack + NavigationBar"]

    Nav --> Home["DashboardScreen (Implemented Hero UI)"]
    Nav --> Calc["CalculatorScreen (Placeholder)"]
    Nav --> Hist["HistoryScreen (Placeholder)"]
    Nav --> Guide["GuideScreen (Placeholder)"]

    Home -->|"onCalculate -> index 1"| Calc

    subgraph Planned["Planned Layers (folders currently contain .gitkeep)"]
        Providers["lib/providers/ (State Management)"]
        Models["lib/models/ (Calculation & Settings Models)"]
        Services["lib/services/ (Calculation Engine & Storage Service)"]
        Prefs["SharedPreferences (Offline Key-Value Store)"]
    end

    Calc -.-> Providers
    Hist -.-> Providers
    Providers -.-> Services
    Services -.-> Models
    Services -.-> Prefs
```

### Repository & Commit Progression Workflow

```mermaid
flowchart LR
    Edit["Edit Code / Docs"] --> Verify["flutter analyze & flutter test"]
    Verify --> Stage["Stage Changes (git add)"]
    Stage --> Commit1["Primary Commit (feat/fix/docs)"]
    Commit1 --> Log["Update CHANGELOG.md (update_changelog.py)"]
    Log --> Commit2["Changelog Commit (docs(changelog))"]
    Commit2 --> Push["git push origin main"]
```

### Folder Structure

```text
.
├── Source-Code/                    # Flutter application root (run flutter commands here)
│   ├── android/                    # Android Gradle, Manifest, Kotlin MainActivity, resources
│   ├── lib/
│   │   ├── main.dart               # App entry point
│   │   ├── app.dart                # Root RainWaterApp shell & bottom navigation
│   │   ├── theme/app_theme.dart    # Material 3 light & dark themes
│   │   ├── screens/                # dashboard, calculator, history, guide screens
│   │   ├── core/                   # .gitkeep (planned shared constants/config)
│   │   ├── models/                 # .gitkeep (planned data models)
│   │   ├── providers/              # .gitkeep (planned state management)
│   │   ├── routes/                 # .gitkeep (planned route definitions)
│   │   ├── services/               # .gitkeep (planned calculation & storage services)
│   │   ├── utils/                  # .gitkeep (planned formatters/validators)
│   │   └── widgets/                # .gitkeep (planned reusable UI components)
│   ├── test/widget_test.dart       # Baseline widget test
│   ├── web/                        # Web entry HTML, manifest, icons
│   ├── analysis_options.yaml       # flutter_lints configuration
│   ├── pubspec.yaml                # Dependencies & Flutter config
│   └── pubspec.lock                # Resolved dependency lockfile
├── apk/                            # Output directory for release APK/AAB copies
├── assets/screenshots/             # Screenshots for README and changelog docs
├── .agents/skills/                 # commit-progression-changelog-builder skill & script
├── setup/                          # setup.ps1, setup.sh, AGENTS.md, COMMIT_COMMAND.md, keylogger/
├── CHANGELOG.md                    # Two-commit progression history
├── PROMPT.md                       # 5-step Flutter build guide & standing rules
├── opencode.json                   # OpenCode skill/instruction/command wiring
└── README.md                       # Project documentation
```

---

## 8. Database and Storage Schemas

### Current State

- **Cloud Database:** None (no Firebase/Firestore, Supabase, SQLite, or REST API backend is configured).
- **Local Storage:** `shared_preferences: ^2.5.3` is declared in `Source-Code/pubspec.yaml` for offline-first key-value persistence, but **no schema or storage service is implemented yet** (`lib/models/` and `lib/services/` currently hold only `.gitkeep`).

### Planned Local Storage Schema (`SharedPreferences` — Not Yet Implemented)

When persistence is wired in `lib/services/`, the recommended JSON-encoded key-value schema is:

| Key | Type | Purpose |
|---|---|---|
| `rw_calculations_v1` | `String` (JSON array) | Saved rainwater calculation records |
| `rw_settings_v1` | `String` (JSON object) | User unit preferences and theme override |
| `rw_schema_version` | `int` | Local migration marker (default: `1`) |

**Planned Calculation Record (`rw_calculations_v1[]` item):**

```json
{
  "id": "uuid-v4-string",
  "title": "Main House Roof",
  "roofAreaSqM": 120.0,
  "runoffCoefficient": 0.85,
  "annualRainfallMm": 950.0,
  "estimatedLiters": 96900.0,
  "recommendedTankLiters": 10000,
  "createdAt": "2026-12-31T10:45:00Z"
}
```

**Planned Settings Object (`rw_settings_v1`):**

```json
{
  "areaUnit": "sq_m",
  "rainfallUnit": "mm",
  "volumeUnit": "liters",
  "themeMode": "system"
}
```

> **Note:** Never store passwords, tokens, or sensitive personal data in `SharedPreferences` (it is unencrypted plaintext on device storage).

---

## 9. Collection and Rules Summary

### Cloud Collections & Security Rules

- **Status:** **Not applicable / None implemented.** This repository does not contain Firebase, Cloud Firestore, Realtime Database, or Cloud Storage collections, nor any `firestore.rules` or `storage.rules` files.

### Active Code, Repository & Workflow Rules

| Rule Area | File(s) | Summary |
|---|---|---|
| **Dart Static Analysis** | `Source-Code/analysis_options.yaml` | Enables `package:flutter_lints/flutter.yaml`; excludes `build/**`, `android/**`, and `web/**` |
| **Android Manifest Policy** | `Source-Code/android/app/src/main/AndroidManifest.xml` | Exports `.MainActivity` as `LAUNCHER`; uses `flutterEmbedding = 2`; queries only `ACTION_PROCESS_TEXT` (`text/plain`); declares zero runtime permissions in `main` |
| **Dev/Profile Permissions** | `src/debug/AndroidManifest.xml`, `src/profile/AndroidManifest.xml` | Declares `android.permission.INTERNET` strictly for Flutter dev tooling and hot reload |
| **Git Ignore Hygiene** | `.gitignore`, `Source-Code/.gitignore` | Ignores `.DS_Store`, `.dart_tool/`, `/build/`, `/coverage/`, `.idea/`, `*.iml`, `*.log`, `app.*.symbols`, and `app.*.map.json` |
| **Commit Workflow Rules** | `setup/AGENTS.md`, `setup/COMMIT_COMMAND.md`, `.agents/skills/commit-progression-changelog-builder/SKILL.md` | Enforces staged-only commits, separate `docs(changelog)` commit, no force-pushing, and no committing secrets or `android/local.properties` |

> **Repo Maintenance Note:** `setup/AGENTS.md`, `setup/COMMIT_COMMAND.md`, `setup/README.md`, and `setup/keylogger/README.md` currently contain unresolved Git merge conflict markers (`<<<<<<< HEAD` ... `>>>>>>> c3486bc`) from the template repo and should be resolved cleanly before relying on them in automated tooling.

### Planned Rules (If Cloud Sync Is Added Later)

| Collection | Proposed Access Rule |
|---|---|
| `users/{uid}/calculations/{calcId}` | Authenticated owner read/write only (`request.auth != null && request.auth.uid == uid`); validate numeric bounds |
| `guides/{guideId}` | Public read-only; admin-only write |

---

## 10. Installation & Setup Steps

### Prerequisites

- **Flutter SDK** (`>=3.47.0`, stable channel) and Dart (`^3.14.3`)
- **Android Studio / Android SDK** and **JDK 17** (for Android builds & emulator)
- **Google Chrome** (for quick web preview)
- **Git** (and optionally **GitHub CLI `gh`**)
- **Python 3** *(optional — used by `.agents/skills/commit-progression-changelog-builder/scripts/update_changelog.py`)*

### Step-by-Step Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/mayilanandhan26j24-svg/mockapp.git
   cd mockapp
   ```

2. **Install Flutter dependencies** *(always run Flutter commands inside `Source-Code/`)*
   ```bash
   cd Source-Code
   flutter pub get
   ```

3. **Verify environment & code quality**
   ```bash
   flutter doctor
   flutter analyze
   flutter test
   ```

4. **Run the app locally**
   ```bash
   # Quick preview in Chrome
   flutter run -d chrome --web-port=8080

   # Run on a connected Android device or emulator
   flutter run
   ```

5. **Optional — Configure Git identity and remote (Windows template script)**
   From the repository root:
   ```powershell
   .\setup\setup.ps1
   ```
   *(Prompts for `user.name`, `user.email`, optional `gh auth switch`, and `origin` URL. Note: the script also attempts to launch `setup\keylogger\Windows\klog_logger.exe` if present; run the `git config` / `git remote` commands manually if you do not want that helper started.)*

---

## 11. Building and Installing the APK

### 1. Build Release APK

```bash
cd Source-Code
flutter build apk --release
```

Output path:
```text
Source-Code/build/app/outputs/flutter-apk/app-release.apk
```

*(Optional smaller per-ABI builds:)*
```bash
flutter build apk --release --split-per-abi
```

### 2. Build Play Store App Bundle (AAB)

```bash
cd Source-Code
flutter build appbundle --release
```

Output path:
```text
Source-Code/build/app/outputs/bundle/release/app-release.aab
```

### 3. Archive Artifacts in `apk/` (Local Copy)

PowerShell:
```powershell
Copy-Item Source-Code\build\app\outputs\flutter-apk\app-release.apk apk\rainwater_calculator-1.0.0.apk
```

Bash:
```bash
cp Source-Code/build/app/outputs/flutter-apk/app-release.apk apk/rainwater_calculator-1.0.0.apk
```

> Do not commit large `.apk`/`.aab` binaries to Git unless explicitly required.

### 4. Install on an Android Device

Via `adb`:
```bash
adb devices
adb install -r apk/rainwater_calculator-1.0.0.apk
```

Or directly via Flutter:
```bash
cd Source-Code
flutter install
```

### 5. Optional Custom App Icon

1. Place a `1024×1024` PNG at `assets/icon.png` (matching `image_path: "../assets/icon.png"` in `Source-Code/pubspec.yaml`).
2. Inside `Source-Code/`, run:
   ```bash
   flutter pub get
   dart run flutter_launcher_icons
   ```
3. Rebuild the APK.

> **Signing Notice:** `Source-Code/android/app/build.gradle.kts` currently configures `release` builds with `signingConfigs.getByName("debug")`. Create a private release keystore and reference it via `key.properties` (excluded from Git) before distributing publicly or uploading to Google Play.

---

## 12. Security Practices Implemented

### Currently Implemented

- **Least-privilege Android manifest:** `android/app/src/main/AndroidManifest.xml` declares **zero** dangerous or runtime permissions. `INTERNET` is restricted to `debug` and `profile` manifests only.
- **Explicit package visibility:** Only the `ACTION_PROCESS_TEXT` (`text/plain`) intent query required by Flutter's `ProcessTextPlugin` is declared.
- **Zero hardcoded secrets or external endpoints:** No API keys, OAuth tokens, cloud credentials, or third-party tracking SDKs exist in the codebase.
- **Offline-first privacy:** All planned user inputs stay locally on the device with no telemetry transmitted externally.
- **Accidental publish protection:** `publish_to: 'none'` in `Source-Code/pubspec.yaml` prevents accidental uploads to `pub.dev`.
- **Static analysis & hygiene:** `flutter_lints: ^6.0.0` catches unsafe Dart/Flutter patterns; `.gitignore` rules exclude build outputs, IDE files, logs (`*.log`), and obfuscation/symbolication maps; project rules forbid committing `android/local.properties` or secrets.

### Known Gaps & Hardening Needed Before Production

| Item | Risk | Recommended Fix |
|---|---|---|
| Debug signing on `release` build | APK cannot be safely published to Play Store | Configure a release keystore loaded from an ignored `android/key.properties` file |
| Placeholder `applicationId` | `com.example.rainwater_calculator` conflicts with store publishing | Change to a unique reverse-domain ID |
| Unencrypted `SharedPreferences` | Not safe for secrets/PII | Keep only non-sensitive calculation preferences here; use `flutter_secure_storage` if auth tokens are ever added |
| Merge conflict markers in `setup/` | Broken documentation/config state | Resolve markers in `AGENTS.md`, `COMMIT_COMMAND.md`, `README.md`, and `keylogger/README.md` |
| Unignored `.txt` log files in `setup/keylogger/` | Potential accidental commit of local logs | Avoid committing `logs/log.txt` files; add them to `.gitignore` if keeping the template tool |

---

## 13. Future Enhancements

1. **Full Calculator Engine:** Implement rooftop area input (length × width or direct area), roof surface runoff coefficients (metal, tile, concrete, green roof), monthly/annual rainfall input, unit conversion (metric/imperial), and tank sizing recommendations.
2. **Offline History & Comparison:** Wire `shared_preferences` with `lib/models/` and `lib/services/` to save, rename, filter, compare, and delete past calculations.
3. **Interactive Water Harvesting Guide:** Populate `GuideScreen` with best practices for first-flush diverters, gutter maintenance, filtration layers, overflow management, and tank materials.
4. **Data Visualization:** Add monthly yield vs. demand charts and storage fill indicators.
5. **In-App Theme Toggle & Custom Branding:** Add manual light/dark/system switcher and a custom `assets/icon.png` launcher icon.
6. **Export & Share:** Generate downloadable PDF/CSV calculation summaries.
7. **Location-Based Rainfall Presets:** Optional offline regional rainfall table (with future opt-in live weather lookup).
8. **Optional Cloud Sync & Auth:** If multi-device sync is needed later, add Firebase Auth + Firestore with strict per-user security rules.
9. **Expanded Testing & CI:** Add unit tests for the formula engine, persistence tests, integration tests, and GitHub Actions checks for `flutter analyze` and `flutter test`.
10. **Production Release Setup:** Unique `applicationId`, release keystore signing, and Play Store metadata.

---

## 14. Contributions

Contributions are welcome! To keep the repository clean and traceable:

1. **Fork & branch:** Create a feature branch from `main` (e.g., `feat/calculator-form`, `fix/tank-rounding`, `docs/readme-update`).
2. **Keep app code in `Source-Code/`:** Do not move the Flutter project root or commit generated build folders (`build/`, `.dart_tool/`).
3. **Verify before committing:**
   ```bash
   cd Source-Code
   flutter analyze
   flutter test
   ```
4. **Never commit sensitive or oversized files:** Do not commit `android/local.properties`, keystores, `.log` files, secrets, or release `.apk`/`.aab` binaries.
5. **Use clear, meaningful commits:** Follow Conventional Commits (`feat:`, `fix:`, `docs:`, `test:`, `chore:`). When using the repository's changelog workflow, pair each milestone commit with its `docs(changelog): record progression for <hash>` entry and never pad history with empty commits.
6. **Open a Pull Request:** Summarize what changed, paste real `flutter analyze` / `flutter test` output, and include updated screenshots in `assets/screenshots/` for UI changes.

### Suggested Real Milestone Roadmap (~30–40 Meaningful Commits)

Using real feature increments paired with the repository's two-commit progression workflow (`feature commit` + `docs(changelog) commit`), building out the full app naturally reaches ~30–40 genuine commits without empty padding:

- Template cleanup, conflict resolution & architecture plan (4–6 commits)
- Data models, calculation engine & unit tests (6–8 commits)
- `shared_preferences` storage service & tests (4–6 commits)
- `CalculatorScreen` UI, validation & results card (6–8 commits)
- `HistoryScreen` CRUD, filtering & comparison (4–6 commits)
- `GuideScreen` content, theme toggle & app icon (4–6 commits)
- Release hardening, final APK verification & docs (4–6 commits)

---

## License & Status

No open-source `LICENSE` file is currently present in the repository root. All rights default to the repository owner unless a license file is added.
