# Architecture

ProteinFiberTracker is a single-activity Android app (Java, XML Views, Material Components, `SQLiteOpenHelper`).

## Data flow

```mermaid
flowchart LR
    UI[Fragments] -->|actions| VM[ViewModels]
    VM -->|LiveData state| UI
    VM -->|Executor: database-io| Store[LogStore / DatabaseHelper]
    VM --> Catalog[FoodCatalog / FoodRepository]
    VM --> Date[DateProvider]
    VM --> Calc[SummaryCalculator]
    Catalog --> Assets[assets/foods.json]
    Store --> DB[(SQLite)]
```

1. A fragment forwards a user action (for example a food tap) to its ViewModel.
2. The ViewModel runs the database write and the follow-up read on the single `database-io` executor, so work is ordered and never touches the main thread.
3. `SummaryCalculator.buildDayLog` joins the stored rows with the catalog and goals into an immutable `DayLog`, posted as LiveData.
4. The fragment observes the LiveData and binds views. State survives rotation because it lives in the ViewModel.

## Package responsibilities

| Package | Responsibility |
|---|---|
| `model` | Immutable POJOs and pure logic (`DailyGoals`, `DayLog`, `SummaryCalculator`); no Android dependencies, so it is JVM-testable. |
| `data` | `LogStore` and `FoodCatalog` interfaces with `DatabaseHelper` / `FoodRepository` implementations; `DateProvider`; `AppExecutors`. All SQL lives in `DatabaseHelper`. |
| `ui` | `MainActivity` hosts bottom navigation; `AppViewModelFactory` wires production dependencies. |
| `ui.today`, `ui.foods`, `ui.history` | One fragment and ViewModel per tab. `TodayViewModel` is scoped to the activity so Foods and Today share one log state; `FoodsViewModel` keeps the selected category; `HistoryViewModel` pages history (30 dates at a time). |
| `ui.adapters` | `RecyclerView` adapters. |

## Conventions

- "Today" always comes from `DateProvider.today()` (ISO `YYYY-MM-DD`), read at action/resume time so midnight rollover is consistent.
- Logged rows whose food id is missing from the catalog are skipped in totals and reported through `DayLog.getUnknownItemCount()` rather than failing.
- ViewModels take their dependencies in the constructor; unit tests use fakes (`app/src/test/.../testing/Fakes.java`) and `InstantTaskExecutorRule` with a direct executor.
- Schema changes follow `database_files/*.sql` -> `DatabaseHelper.onCreate()` + versioned `onUpgrade()` -> `DatabaseHelperTest`. The schema is currently version 1.
- Backup: `allowBackup` is deliberately on; `backup_rules.xml` and `data_extraction_rules.xml` include only the app database.
- Release builds enable R8 optimization; `res/raw/keep_food_drawables.xml` keeps the food drawables that are looked up by name.

## Adding a module (Water, Exercise)

1. Spec it in `specs/` first.
2. Add a date-keyed table (`log_date TEXT` in `YYYY-MM-DD`) in `database_files/`, `onCreate()`, and a new `onUpgrade()` step with a `DB_VERSION` bump.
3. Add methods to a new store interface in `data` (or extend `LogStore`) implemented by `DatabaseHelper`.
4. Add `ui.<module>` with a fragment and ViewModel, register it in `AppViewModelFactory`, and reuse `DateProvider` and `AppExecutors`.
5. Add a bottom-navigation menu item and a branch in `MainActivity`.
6. Add JVM tests with fakes, and instrumented tests for the schema.
