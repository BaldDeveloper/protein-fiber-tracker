---
applyTo: "specs/**"
---
# Specification Standards
- Start new specs from `specs/_template.md`; keep its section order (User story, Scope and acceptance criteria, Schema and data, UI and navigation, Edge cases, Verification, Decisions and open questions).
- Name files `NNN-short-title.md` with the next number and add a row to the table in `specs/README.md`.
- Put `**Status:**` on line 3. Use `Proposed` for new work and `Implemented` once the code and tests match; add qualifiers such as "Implemented at version 1" only when they are factual.
- Write acceptance criteria as specific, observable checkboxes. Do not describe planned features or known limitations as implemented.
- Record unresolved choices under "Decisions and open questions".
- When behavior or schema changes, update the affected spec in the same change.
