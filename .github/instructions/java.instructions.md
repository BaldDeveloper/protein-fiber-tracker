---
applyTo: "**/*.java"
---
# Java Coding Standards
- **Visibility & Immutability:** Mark fields `private final` where possible; expose getters rather than mutable public fields on domain models.
- **Null Safety:** Use `@NonNull` and `@Nullable` (`androidx.annotation`) on method parameters and return values. Never return `null` collections—return `Collections.emptyList()` or `Collections.emptyMap()`.
- **Database Safety:** Always use parameterized SQL queries (`?` placeholders) and `try-with-resources` around `Cursor` objects. Keep all SQL inside `DatabaseHelper`—never write raw SQL inside Activities or Fragments.
- **Dates:** Store and pass dates strictly as ISO-8601 strings (`YYYY-MM-DD`) and obtain "today" only from `DateProvider.today()` (injected), never from `LocalDate.now()` directly.
- **Naming:** Use descriptive method names (`incrementFoodServing`, `calculateRemainingMacros`) and avoid single-letter variables outside loop counters.
