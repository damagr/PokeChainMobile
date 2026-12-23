---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/pvpoke/PvPDataProcessor.kt:5
---
# PvPDataProcessor

Turns raw pvpoke ranking rows plus the GameMaster into filtered, deduplicated `PvPResult` entries with species family/base dex resolution.

## Why this shape

pvpoke rankings are lists of species IDs, movesets and scores; the app needs cleaned names, shadow/XL flags, elite moves, dex IDs, and family base forms to build search strings. Keeping it a pure class over an in-memory snapshot makes filtering tests cheap.

## Shape

- `class PvPDataProcessor(gameMaster)` (`:5`) builds `pokemonMap` by `speciesId`.
- `processRankings(raw, PvPFilterParams)` (`:10`) takes `filters.count`, maps rows to `PvPResult` (`:90`) with `isShadow` from `_shadow`, `needsXL` via `needsXLCandy` (`:83`), elite moves present in moveset, dex, original rank; filters via `matchesFilter` (`:75`) and dedupes base species.
- `traceBaseForm` (`:32`), `traceBaseFormForDex` (`:44`), `traceBaseDex` (`:61`), `traceBaseDexForDex` (`:66`) walk `family.parent` chains safely (`seen` set).

## Connected to

- **consumes:** `GameMasterResponse`/`PvPRawEntry` from [pvpoke-api.md](pvpoke-api.md), `PvPFilterParams`/`PvPLeague` from `data/models/FilterParams.kt`.
- **produces:** `PvPResult` consumed by `PvPScreen`, `PvEScreen`, `TypesScreen`.
- **joins:** [models-and-copy.md](models-and-copy.md) for filter params.

## If you change this

- **Hits:** PvP/PvE chain generation UI, `TypesScreen.fetchLeagueRank`/form ranks, `PvPDataProcessorTest`.
- **Does not hit:** Max rankings loader, dialgadex `PvEScrapingEngine` parsing (different model), showcase/IV calculator.

## Surfaces

| Surface | Role |
|---|---|
| `ui/pvp/PvPScreen.kt`, `ui/pve/PvEScreen.kt`, `ui/types/TypesScreen.kt` | call `processRankings` |

## See

- Source: `app/src/main/java/com/pokechain/data/pvpoke/PvPDataProcessor.kt`
- Tests: `app/src/test/java/com/pokechain/data/pvpoke/PvPDataProcessorTest.kt`
