# 003 - Daily logging

**Status:** Implemented.

## User story

As a user, I want to track food servings for today and see my progress toward
protein and fiber goals.

## Schema and data

Entries use a local `YYYY-MM-DD` date and food ID, with one stored quantity
per date and food. Totals are the catalog nutrient values multiplied by the
quantity. Remaining amounts are clamped to zero.

## UI and acceptance criteria

- Tapping a food adds a serving; repeat taps increment its quantity.
- The Today tab shows today's entries and supports increase, decrease, and
  removal. Decreasing the last serving removes the entry.
- The summary shows consumed, goal, and remaining values for protein and fiber.
- An empty log displays an empty state; quantities on the Foods tab reflect
  today's log.

## Edge cases

Unknown food IDs and nonpositive quantities are excluded from summaries. Rows
whose food is no longer in the catalog are counted (`DayLog.getUnknownItemCount()`)
and the Today tab and history day details show a note that they are not
counted. "Today" comes from `DateProvider` and is re-read on every action and
resume, so a screen resumed after midnight shows the new day.
Incrementing a serving uses a transaction compatible with Android API 26.

## Verification

`SummaryCalculatorTest` covers totals, quantities, and remaining values;
`TodayViewModelTest` covers actions, the midnight rollover, and orphaned rows;
`DatabaseHelperTest` covers increments, decrements, deletion, and date isolation.
