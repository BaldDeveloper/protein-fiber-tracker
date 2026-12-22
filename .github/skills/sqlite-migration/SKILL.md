---
name: sqlite-migration
description: Plan, implement, and verify versioned SQLiteOpenHelper schema migrations while preserving user data.
---

# SQLite migration

Use this skill when a change affects app database tables or schema versions.

1. Read the relevant spec, `database_files/*.sql`, `DatabaseHelper`, and
   `DatabaseHelperTest`. Determine supported starting versions and how existing
   rows should be preserved or transformed.
2. Update the canonical reference DDL and `onCreate` together. Increment
   `DB_VERSION` and add ordered `oldVersion`-gated steps in `onUpgrade`; retain
   earlier steps so an upgrade can skip versions. Use transactions where needed.
3. Use parameterized operations for data values and SQLite syntax supported by
   Android's minimum SDK. Never drop user data as a migration shortcut.
4. Add isolated tests for fresh installation, each supported upgrade path,
   skipped-version upgrades, and preservation of representative data. Test
   failure and rollback cases where applicable. Keep fixtures synthetic.
5. Run checks on a disposable emulator or device only after verifying the target.
   Do not clear or uninstall an existing user's app. Update the spec and schema
   reference documentation with the implemented behavior.
