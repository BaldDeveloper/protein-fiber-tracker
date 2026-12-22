# Database schema

The SQL files are the canonical definitions of the current table schemas; they
are reference DDL and are not executed by the app. `DatabaseHelper.onCreate`
must mirror them when creating the runtime schema and seed the default goals.
Do not include real user records in these files.

When changing the schema, update the DDL and `onCreate`, increment `DB_VERSION`,
and implement each required upgrade in `DatabaseHelper.onUpgrade`. Cover schema
creation and migrations in `DatabaseHelperTest`, testing upgrades from supported
older versions and preservation of existing data. Keep prior migration steps so
upgrades can skip versions.
