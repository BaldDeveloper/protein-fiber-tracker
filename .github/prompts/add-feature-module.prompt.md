---
description: Add a new tracking module (e.g. Water or Exercise) as a bottom tab
agent: agent
---

Add the tracking module named by the user (such as Water or Exercise) so it
plugs into the existing app structure.

1. Read the existing specs, the bottom-tab navigation, `DatabaseHelper`, and
   the `ui.today` / `ui.history` patterns. Write or update the spec first
   (see the write-spec prompt).
2. Add a bottom-tab destination and fragment in a new `ui.<module>` package,
   reusing existing layouts, dimens, and Material Components.
3. Store data in a new table keyed by date (`YYYY-MM-DD`) like
   `daily_log_items`. Mirror it in `database_files/*.sql` and
   `DatabaseHelper.onCreate()`, bump the version, add a versioned `onUpgrade()`
   migration that preserves existing data, and cover both in
   `DatabaseHelperTest`.
4. Keep SQL in `DatabaseHelper`, models as small immutable POJOs in `model`,
   and avoid new dependencies.
5. Add unit tests for pure logic, run
   `./gradlew testDebugUnitTest lint assembleDebug`, and report what was not
   verified (instrumented tests need an emulator or device).
