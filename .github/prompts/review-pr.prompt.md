---
description: Review a change against the project's guardrails
agent: agent
---

Review the pull request or diff identified by the user. Report only
substantive problems (bugs, data loss, guardrail violations), not style.

Check:

1. The change matches its spec in `specs/`, and the spec status is accurate.
2. Tech stack rules: Java, XML Views with Material Components, no Compose,
   Kotlin, Room, or network libraries, no `.kts` Gradle files.
3. SQL stays inside `DatabaseHelper`, is parameterized, and cursors use
   try-with-resources; dates are `YYYY-MM-DD` strings.
4. Schema changes are mirrored in `database_files/*.sql`,
   `DatabaseHelper.onCreate()`, a versioned `onUpgrade()` that preserves user
   data, and `DatabaseHelperTest`.
5. Tests cover the acceptance criteria; JVM tests have no Android dependencies.
6. No build output, local configuration, or secrets are committed.

List findings by severity with file and line, and say if nothing needs changing.
