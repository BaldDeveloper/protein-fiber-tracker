---
description: Add a food catalog entry and its drawable
agent: agent
---

Add the food requested by the user to the existing catalog.

1. Inspect `app/src/main/assets/foods.json`, existing drawable names, catalog
   validation, and `FoodRepositoryTest`. Confirm the food's ID, category,
   portion, nutrient values, and image source; do not invent nutritional data.
2. Add a unique, stable food ID and the next available `food_XX.webp` drawable
   using an authorized image. Preserve existing IDs because logs refer to them.
   If a suitable image or required values are missing, ask the user.
3. Add the JSON entry in the appropriate category and update relevant catalog
   tests, expected counts, and documentation as needed. Ensure the resource name
   resolves and the image is packaged even if resource shrinking is enabled.
4. Run relevant checks. Run instrumentation only on a disposable device or
   emulator after verifying the target; never clear or uninstall a user's app.
