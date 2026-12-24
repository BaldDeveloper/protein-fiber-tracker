# Contributing

## Workflow (spec first)

1. Write or update the spec in `specs/` (copy `specs/_template.md`; new
   proposals start as `Proposed`). Add it to the table in `specs/README.md`.
2. Add or update focused tests for the acceptance criteria.
3. Implement the smallest complete change, following the guardrails in
   [AGENTS.md](AGENTS.md) and `.github/copilot-instructions.md`.
4. Set the spec status to match reality and update related docs.
5. Run `./gradlew testDebugUnitTest lint assembleDebug` (`gradlew.bat` on
   Windows). Run `./gradlew connectedAndroidTest` on a disposable emulator or
   device when data-layer code changed; CI does not run it.

## Schema-change checklist

- [ ] Spec updated (`specs/001-sqlite-schema.md` or the feature spec).
- [ ] `database_files/*.sql` updated (canonical definition; not executed by the app).
- [ ] `DatabaseHelper.onCreate()` mirrors the new schema.
- [ ] `DATABASE_VERSION` bumped and a versioned `onUpgrade()` migration
      preserves existing user data.
- [ ] `app/src/androidTest/java/com/balddeveloper/proteinfibertracker/data/DatabaseHelperTest.java`
      covers fresh creation and upgrade from the previous version.

## Pull requests

Use the pull request template. Include screenshots for UI changes. Do not
commit build output, local configuration, credentials, or secrets.
