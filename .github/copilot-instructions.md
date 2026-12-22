# Copilot instructions

## Project overview

ProteinFiberTracker is an Android application built with Gradle (Groovy DSL), Java, and Android XML Views with Material Components.

## Project Architecture & Guardrails

### Tech Stack (Strict)

- **Build:** Gradle with Groovy build scripts (`build.gradle`, `settings.gradle`) and the version catalog `gradle/libs.versions.toml`. Never generate `.kts` Gradle files.
- **Language:** Java (minSdk 26; source/target compatibility is Java 11 as set in `app/build.gradle`). Never generate Kotlin code for new work.
- **UI:** Android XML Views + Material Components (`com.google.android.material`). Never use Jetpack Compose.
- **Persistence:** Built-in `android.database.sqlite.SQLiteOpenHelper` (`DatabaseHelper`) for user data (`user_goals`, `daily_log_items`), and static `app/src/main/assets/foods.json` parsed via `org.json` for the 60-item food catalog. Do not add Room, Retrofit, or third-party ORM dependencies.
- **Extensibility:** Design navigation, fragments, and database tables so future modules (`Water`, `Exercise`) plug into the existing bottom-tab navigation and date-keyed (`YYYY-MM-DD`) storage pattern cleanly.
- **Specifications:** Keep feature specifications and acceptance criteria in `specs/` when introducing a spec-driven process. Keep non-runtime reference materials in `artifacts/`.
- **Schema changes:** `database_files/*.sql` is the canonical definition of the current table schemas; these files are not executed by the app. Mirror changes in `DatabaseHelper.onCreate()` and, for existing installations, a versioned `onUpgrade()` migration. Cover schema creation and upgrades in `app/src/androidTest/java/com/simlow/proteinfibertracker/data/DatabaseHelperTest.java`.

### Package Structure

Base package: `com.simlow.proteinfibertracker`

- `model` — Immutable POJOs (`FoodItem`, `DailyLogEntry`, `DailySummary`)
- `data` — `DatabaseHelper` and `FoodRepository` (singleton/cached catalog loader)
- `ui.foods` — Category chips and food grid
- `ui.today` — Today's active log and goals dialog
- `ui.history` — Historical date list and summary views
- `ui.adapters` — `RecyclerView.Adapter` implementations

## Source layout

- Application source lives under `app/src/main`.
- The food catalog is the JSON asset at `app/src/main/assets/foods.json`.
- Food images are drawable resources named `food_01.webp` through `food_60.webp`.
- The reference schema definitions are in `database_files/`; app databases live on the device.

## Development guidelines

- Preserve existing AndroidX and Material Components patterns.
- Keep model classes small, immutable where practical, and validate data at the repository boundary.
- Use `DatabaseHelper` for SQLite schema/connection management and `FoodRepository` for data access.
- Do not commit generated build output, local configuration, credentials, or secrets.
- After source changes, run `./gradlew testDebugUnitTest lint assembleDebug` (on Windows: `gradlew.bat testDebugUnitTest lint assembleDebug`). This is the same command CI runs (`.github/workflows/ci.yml`, JDK 17).
- Instrumented tests (e.g. `DatabaseHelperTest`) need an emulator or device and are not run in CI: `./gradlew connectedAndroidTest`.
