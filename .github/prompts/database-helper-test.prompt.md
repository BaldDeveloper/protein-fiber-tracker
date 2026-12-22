---
description: Add isolated tests for DatabaseHelper behavior
agent: agent
---

Add tests for the `DatabaseHelper` behavior requested by the user.

1. Read `DatabaseHelper`, its schema reference files, existing
   `DatabaseHelperTest`, and relevant specifications.
2. Use a uniquely named, isolated test database, redirect every database path
   used by the platform, and assert that it differs from the app database.
   Clean up only the test database.
3. Cover the requested behavior and relevant data-preservation and error cases;
   never use real user data in test fixtures.
4. Build tests and run them only on a verified disposable emulator or device.
   Do not clear, replace, or uninstall a user's app or database.
