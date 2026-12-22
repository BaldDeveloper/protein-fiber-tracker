---
description: Draft a new feature specification in specs/
agent: agent
---

Write a specification for the feature described by the user.

1. Read `specs/README.md`, `specs/_template.md`, the existing specs, and the
   code the feature touches.
2. Ask for clarification when a consequential requirement is ambiguous.
3. Create `specs/NNN-short-title.md` (next number) from the template with
   status `Proposed`. Cover acceptance criteria, schema and data (including
   migration needs or "No schema change"), UI and navigation, edge cases, and
   verification. Put unresolved choices under "Decisions and open questions".
4. Add the spec to the table in `specs/README.md`.
5. Do not change app source and do not describe the feature as implemented.
