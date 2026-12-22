# 001 - SQLite schema

**Status:** Implemented at version 1.

## User story

As a user, I want my goals and daily food log stored on the device so they
remain available when I reopen the app.

## Schema and data

- The canonical current DDL is in `database_files/*.sql`. These are reference
  files; `DatabaseHelper.onCreate` creates the runtime SQLite tables.
- `user_goals` contains one row (`id = 1`) with protein and fiber goals.
  Creation inserts default goals of 60 g protein and 40 g fiber.
- `daily_log_items` stores an ID, ISO date key, food ID, and quantity, with a
  unique constraint on date and food ID. Food details come from the JSON asset.
- The database is currently version 1. No upgrade migrations have been needed
  yet; future changes must preserve data and support upgrades across versions.

## Acceptance criteria

- A fresh database has both documented tables and the default goals.
- Goal updates and dated food quantities persist across database reopen.
- Schema changes update the reference DDL and include tested migrations.

## Verification

`DatabaseHelperTest` covers fresh data, persistence, and log changes using an
isolated test database. It compares runtime table definitions with the reference
DDL. Migration tests must be added with the first migration.
