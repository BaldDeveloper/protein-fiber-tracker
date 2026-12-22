---
name: android-testing
description: Choose and implement safe unit or instrumented tests for the Java and XML Android application.
---

# Android testing

1. Read the relevant specification and existing tests before selecting coverage.
2. Put pure Java logic tests under `app/src/test/java` using JUnit; place Android
   framework, SQLite, asset, and UI tests under `app/src/androidTest/java`.
3. For `DatabaseHelper` tests, use a unique test database and redirect both
   `getDatabasePath` and database-opening methods. Assert that the test path
   differs from the application database, and delete only the test database.
4. Use synthetic fixtures. Cover behavior, edge cases, persistence, and
   migrations as appropriate; do not copy private data into tests.
5. Run `gradlew.bat :app:testDebugUnitTest :app:assembleDebugAndroidTest` on
   Windows for local unit tests and test compilation. Run instrumented tests
   only on a verified disposable device or emulator without user data: Gradle
   test tasks can install or uninstall app packages. Report any checks not run.
