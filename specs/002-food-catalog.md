# 002 - Food catalog

**Status:** Implemented.

## User story

As a user, I want to browse foods and their protein and fiber values so I can
add servings to my daily log.

## Data and UI

- `app/src/main/assets/foods.json` currently contains 60 foods in six
  categories. `FoodRepository` loads and caches the catalog.
- Each food has an ID, name, category, portion, nutrient values, display text,
  and drawable name. Food IDs are referenced by stored log entries.
- The Foods tab displays a two-column grid with an All filter and category
  chips. A food tap adds one serving for the current date.

## Acceptance criteria

- [x] The catalog loads with unique IDs and matching drawable resources.
- [x] Category selection filters the visible foods; All shows the entire catalog.
- [x] A food card displays its portion and protein/fiber information.
- [x] Food images show their full content without cropping.

## Edge cases

Entries with missing IDs or names, invalid nutrient values, or duplicate IDs,
as well as catalog read or JSON parsing failures, are logged and show an error
instead of an empty catalog or misleading totals.
Returning to a screen retries loading. Missing drawable resources render without
an image; dynamically named food drawables have resource-shrinker keep rules.

## Verification

`FoodRepositoryTest` checks the current catalog counts, IDs, categories,
nutrient values, lookups, and drawable resolution on Android.
