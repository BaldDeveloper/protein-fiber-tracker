---
applyTo: "**/data/*.java,database_files/*.sql"
---
# SQLite standards

- `database_files/*.sql` defines the current table schemas; these reference files
  are not executed by Android. Mirror schema changes in `DatabaseHelper.onCreate`.
- For an existing schema change, increment `DB_VERSION`, preserve sequential
  `onUpgrade` steps, and test fresh creation and upgrades from supported
  versions in `DatabaseHelperTest`, including existing data preservation.
- Keep runtime SQL in `DatabaseHelper`, parameterize values, close cursors, and
  use transactions for multi-statement changes.
- Keep date keys in `YYYY-MM-DD` form and support SQLite versions provided by
  the app's minimum Android SDK; do not assume modern SQLite syntax is available.
- Never put real user records into schema files, tests, logs, or specifications.
