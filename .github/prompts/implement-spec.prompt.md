---
description: Implement a project specification with tests and verification
agent: agent
---

Implement the specification identified by the user.

1. Read the spec, related implementation, tests, and applicable instructions.
   Identify acceptance criteria, dependencies, and unresolved behavior.
2. Ask for clarification when a consequential requirement is ambiguous. Do not
   treat planned features or known limitations as already implemented.
3. Add or update focused tests for the acceptance criteria, implement the
   smallest complete change, and update the spec's status and related docs.
4. Run relevant unit tests and build checks. Use instrumented tests only on a
   disposable emulator or device without user data; verify the target first and
   never uninstall or clear an existing app as a testing shortcut.
5. Report results, limitations, and anything not implemented.
