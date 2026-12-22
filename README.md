# ProteinFiberTracker

An Android app for tracking daily protein and fiber intake. The app uses Java
11, XML Views, Material Components, and SQLiteOpenHelper (minimum SDK 26).

## Project layout

- `app/src/main/`: application code, Android resources, and the food catalog.
- `app/src/test/`: JVM unit tests; `app/src/androidTest/`: Android tests.
- `specs/`: feature specifications, status, and a template for new work.
- `database_files/`: canonical reference DDL; `DatabaseHelper` creates and
  migrates the actual database on the Android device.
- `.github/`: Copilot instructions, reusable prompts, and skills.
- `artifacts/`: reference material not used at runtime.

## Build and test

Install a compatible JDK and Android SDK, configure the local SDK in the IDE,
and run from the project root on Windows:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest
```

Instrumented tests require a **disposable emulator or device without user data**.
Verify the target before running them: Gradle's connected test tasks can install
or uninstall packages, which can remove app data. Database tests use isolated
test database names, but that does not make package installation safe.

## Specifications and schema changes

Read the relevant `specs/` document before changing behavior and update its
acceptance criteria and status with the implementation. For a schema change,
update the DDL and `DatabaseHelper`, increment the database version, add
data-preserving migrations, and test fresh creation and supported upgrade paths.
Do not place real user data in the repository.
