---
applyTo: "app/src/test/**,app/src/androidTest/**"
---
# Testing Standards
- **Layout:** JVM unit tests live in `app/src/test`; device tests live in `app/src/androidTest`. Mirror the production package.
- **Naming:** `<ClassUnderTest>Test` classes; test methods describe behavior, e.g. `calculatesRemainingProteinWhenUnderGoal`.
- **JVM tests:** Keep them free of Android dependencies (no `Context`, `SQLiteDatabase`, `android.*`). Test `model` logic such as `SummaryCalculator` directly; extract pure logic rather than mocking the framework.
- **Database tests:** Exercise `DatabaseHelper` and `FoodRepository` in `androidTest` with an isolated database file or in-memory setup, and delete it in teardown. Never touch the user's real app data.
- **Schema:** Cover fresh `onCreate()` and each versioned `onUpgrade()` path, including preservation of existing rows, in `DatabaseHelperTest`.
- **Dates:** Pass explicit `YYYY-MM-DD` strings; do not depend on the current date.
- **Scope:** Add a few focused cases per behavior change; do not test trivial accessors or framework behavior.
- Instrumented tests need an emulator or device and are not run in CI.
