# AGENTS.md

ProteinFiberTracker is an Android app (Java, XML Views + Material Components,
`SQLiteOpenHelper`, Gradle Groovy DSL). The detailed rules live in
[`.github/copilot-instructions.md`](.github/copilot-instructions.md) and the
scoped files in `.github/instructions/`; read them before changing code.

## Commands

Run after source changes (same as CI, JDK 17). On Windows use `gradlew.bat`.

```
./gradlew testDebugUnitTest lint assembleDebug
```

Instrumented tests (e.g. `DatabaseHelperTest`) need an emulator or device and
are not run in CI:

```
./gradlew connectedAndroidTest
```

Run them only on a disposable emulator or device; never uninstall or clear an
existing app to make tests pass.

## Guardrails

- Java only (minSdk 26, Java 11 compatibility); no Kotlin, no `.kts` Gradle
  files, no Jetpack Compose.
- Persistence is `DatabaseHelper` (`SQLiteOpenHelper`) plus the static
  `app/src/main/assets/foods.json` catalog. Do not add Room, Retrofit, or other
  ORM/network dependencies.
- Dates are `YYYY-MM-DD` strings; keep SQL inside `DatabaseHelper`, parameterized.
- Schema changes: update `database_files/*.sql`, `DatabaseHelper.onCreate()`, a
  versioned `onUpgrade()` migration, and `DatabaseHelperTest`.
- Behavior changes start from a spec in `specs/` (see `specs/_template.md`).
- Do not commit build output, `local.properties`, credentials, or secrets.

See [CONTRIBUTING.md](CONTRIBUTING.md) for the workflow.
