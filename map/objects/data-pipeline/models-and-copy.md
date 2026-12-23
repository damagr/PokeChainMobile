---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/models/
---
# Shared models and Strings

Small data classes and bilingual copy shared across engines and screens: ranking entries, filter params/leagues, Pokémon stats/family, language enum and UI string helpers.

## Why this shape

Multiple screens and engines need the same shapes and copy; keeping them as plain Kotlin data classes and an `object Strings` avoids Android resources for dynamic messages and keeps JVM tests simple. UI label copy in `Strings` returns ES/EN from `AppLanguage`; `res/values/strings.xml` only holds the app name.

## Shape

- `PvERankingEntry` (`data/models/RankingEntry.kt:6`) used by dialgadex, Max engine/snapshot and ranking screens.
- `Pokemon`, `BaseStats`, `Family` (`data/models/Pokemon.kt:6,20,27`) mirror GameMaster species data.
- `PvPFilterParams` (`data/models/FilterParams.kt:3`), `PvPLeague(cp, cup?)` (`:12`), `PvEFilterParams` (`:47`), `AppLanguage(code)` (`:57`).
- `object Strings` (`data/models/Strings.kt:3`) has per-feature functions taking `AppLanguage` (e.g. `filters` `:4`, `generate` `:8`, `searchString` `:25`, showcase/scanner strings).

## Connected to

- **consumed by:** almost every engine/UI card; `PvPDataProcessor`, `PvEScrapingEngine`, `MaxBattle*`, `IvScreen`, `ChainScreen`, `ScannerOverlay`.
- **sibling:** [type-chart.md](type-chart.md) (`TypeData.kt` lives in the same package but owns type data).
- **looks-like-but-is-not:** `Strings` is not species/move localization ([name-translator.md](name-translator.md)).

## If you change this

- **Hits:** any screen displaying changed copy/fields; engines constructing entries; `StringsTest`; `PvPDataProcessorTest` for filter fields.
- **Does not hit:** parser internals, data-source URLs, assets.

## Surfaces

| Surface | Role |
|---|---|
| UI screens | read `Strings`/`AppLanguage` and filter params |
| engines | produce/consume ranking models |

## See

- Sources: `app/src/main/java/com/pokechain/data/models/{RankingEntry,Pokemon,FilterParams,Strings}.kt`
- Tests: `app/src/test/java/com/pokechain/data/models/StringsTest.kt`
