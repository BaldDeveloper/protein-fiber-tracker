# 004 - History and goals

**Status:** Implemented.

## User story

As a user, I want to set daily goals and review logged days so I can compare
past consumption with my current targets.

## Schema and data

Protein and fiber goals are stored as one global pair. History uses the current
goals, not a snapshot of the goals that applied on each date.

## UI and acceptance criteria

- The goals dialog is opened from the Foods tab, shows current values, and
  accepts finite positive protein and fiber values.
- Saving updates the stored goals; cancelling leaves them unchanged.
- History lists dates with logged food, newest first, including today when
  present. Selecting a date shows its foods, quantities, and totals.
- History shows an empty state when no dates have logged entries.
- History loads in the background in pages of 30 dates (newest first); more
  pages load as the list is scrolled. Loading and database errors are shown in
  place of the list.

## Edge cases

Invalid goal input keeps the dialog open with validation errors. Foods no longer
in the catalog are omitted from displayed entries and totals and reported as an
unknown-item note.

## Verification

`DatabaseHelperTest` covers stored goal updates and date ordering/paging;
`HistoryViewModelTest` covers paging and orphaned foods. Add UI tests
for goal validation and history interaction when extending these flows.
