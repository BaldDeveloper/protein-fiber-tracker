# Project Improvements and TODOs

This is the maintenance tracker for future work identified during repository
review. Update status as work is completed and add evidence or follow-up notes
beside each item.

**Status values:** `Not started`, `In progress`, `Blocked`, `Done`

## Fix first

### 1. Decide and configure Android backup behavior

- **Status:** Not started
- **Priority:** High
- **Evidence:** `app/src/main/AndroidManifest.xml:6-8`,
  `app/src/main/res/xml/backup_rules.xml:6-8`, and
  `app/src/main/res/xml/data_extraction_rules.xml:7-14`
- **TODO:** Decide whether user goals and dated dietary logs should be included
  in Android cloud backup or device transfer.
- **Next step:** If backup is not required, set `android:allowBackup="false"` and
  remove or refine the extraction rules. If it remains enabled, document the
  privacy tradeoff and assess encryption or opt-in requirements.

### 2. Validate goals at model and store boundaries

- **Status:** Not started
- **Priority:** High
- **Evidence:** `DailyGoals.java:12-15`,
  `DatabaseHelper.java:76-82`, and `GoalsDialog.java:47-60`
- **TODO:** Prevent negative, infinite, and NaN goal values from reaching
  `DatabaseHelper`.
- **Next step:** Add finite, positive validation to `DailyGoals` and
  `LogStore.updateDailyGoals()` implementations or a shared model/store boundary,
  then add focused tests for invalid values.

### 3. Surface Today database failures to the UI

- **Status:** Not started
- **Priority:** High
- **Evidence:** `TodayViewModel.java:43-72`
- **TODO:** Add consistent error state handling for refresh and database actions.
- **Next step:** Introduce a Today state or error LiveData, catch runtime
  persistence failures, publish a clear error, and let `LogFragment` and
  `FoodsFragment` render it without stale success state.

### 4. Re-run and reconcile instrumented tests

- **Status:** Not started
- **Priority:** High
- **Evidence:** `.github/workflows/ci.yml:31` and the existing report in
  `app/build/outputs/androidTest-results/connected/debug/`
- **TODO:** Obtain current database and catalog test results on an emulator or
  disposable device.
- **Next step:** Run `./gradlew connectedAndroidTest` only on a verified
  disposable emulator or device. The existing report appears stale and currently
  references the old package `com.simlow.proteinfibertracker`; replace or
  remove stale evidence after a successful run.

## Improve next

### 5. Align README build instructions with CI

- **Status:** Not started
- **Priority:** Medium
- **Evidence:** `README.md:18-22`, `CONTRIBUTING.md:11-12`, and
  `.github/workflows/ci.yml:20-31`
- **TODO:** State JDK 17 explicitly and use the CI command consistently.
- **Next step:** Document Android SDK setup, JDK 17, and
  `./gradlew testDebugUnitTest lint assembleDebug` in the README, with
  `gradlew.bat` usage for Windows.

### 6. Replace broad RecyclerView invalidation

- **Status:** Not started
- **Priority:** Low
- **Evidence:** `FoodGridAdapter.java:39-45`, `LogAdapter.java:40`, and
  `HistoryAdapter.java:36`
- **TODO:** Avoid `notifyDataSetChanged()` if list updates grow or become frequent.
- **Next step:** Adopt `DiffUtil` or stable item IDs and targeted notifications.
  Keep this deferred unless list size or interaction profiling justifies it.

### 7. Review scheduled dependency and lint warnings

- **Status:** Not started
- **Priority:** Medium
- **Evidence:** `gradle/libs.versions.toml` and the existing lint report in
  `app/build/reports/lint-results-debug.html`
- **TODO:** Review AGP, AndroidX, Material, and compile/target SDK warnings
  instead of applying unrelated upgrades together.
- **Next step:** Update dependencies in a deliberate maintenance change and run
  `./gradlew testDebugUnitTest lint assembleDebug`.

## Optional polish

### 8. Add an open-source license if distribution requires it

- **Status:** Not started
- **Priority:** Low
- **TODO:** Decide whether external use or contribution is intended.
- **Next step:** If the project is public but intended for redistribution or
  contribution, add an appropriate `LICENSE`. Otherwise state the intentional
  closed-license position explicitly.

### 9. Add security reporting guidance when needed

- **Status:** Not started
- **Priority:** Low
- **TODO:** Create `SECURITY.md` only if public releases or accepted vulnerability
  reports are intended.

### 10. Improve Android SDK and emulator setup troubleshooting

- **Status:** Not started
- **Priority:** Low
- **TODO:** Add concise setup and troubleshooting notes for SDK configuration,
  emulator selection, and disposable-device test safety.

## Maintained findings

The following items were reviewed and did not currently require a TODO:

- Runtime SQL is centralized in `DatabaseHelper` and uses parameterized values
  for user-controlled fields.
- No hardcoded credentials, private keys, or token patterns were identified in
  source.
- Unit-test report evidence showed 16 tests with 0 failures and 0 skipped.
- Build identities agree across namespace, application ID, package declarations,
  Gradle root project name, and repository documentation.
- The Gradle wrapper uses a checksum and dependency repositories are restricted
  to Google and Maven Central.
