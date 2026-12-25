---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/types/TypesScreen.kt:47
---
# TypesScreen (Pokédex detail)

Search-driven Pokédex/type detail: sprite, types, weaknesses/resistances, PvP ranking across leagues/cups, PvE global/type rankings with best moveset, and attack selection including "Mega nivel 4" supermega.

## Why this shape

This is the densest screen: it combines species search (GameMaster provider), static type chart, pvpoke league rankings fetched in parallel (`fetchLeagueRank`) and dialgadex PvE ratings. Helper functions are pure/internal so ranking parsing and form ranking can be unit-tested (`bestChoosableMoveset`, `buildFormRanks`, `pvpTableRows`; `BestChoosableMovesetTest`, `BuildFormRanksTest`, `PvpTableTest`).

## Shape

- `TypesScreen(language, onBack, engine, typeProvider, initialRankingEntry?)`: `PokemonPicker` until a Pokémon is chosen, then `PokemonTypeDetail` with tabs Tipos / PvP / PvE.
- Tipos: `EffectivenessSection` groups attackers by `TypeChart.goMultiplier` (Pokémon GO values: ×2.56, ×1.6, ×0.63, ×0.39).
- PvP: `PvpFormRank`, `PvpLeagueRank` → `pvpTableRows` → `PvpRankings`, one row per league and form with normal and shadow ranks side by side.
- PvE: `PveSection`, used for the global ranking and once per type; data from the passed `PvEScrapingEngine`.
- Entry from rankings passes `initialRankingEntry` + back behavior handled by `MainScreen.leaveTypes()`.

## Connected to

- **consumes:** [pokemon-type-provider.md](../data-pipeline/pokemon-type-provider.md), [type-chart.md](../data-pipeline/type-chart.md), [pvpoke-api.md](../data-pipeline/pvpoke-api.md), [pvp-data-processor.md](../data-pipeline/pvp-data-processor.md), [pve-scraping-engine.md](../data-pipeline/pve-scraping-engine.md).
- **used by:** `MainScreen.kt` route `Screen.TYPES`; ranking cards navigate here with an entry.

## If you change this

- **Hits:** Pokédex search/detail UI, PvP/PvE ranking displays inside detail, "Mega nivel 4" attack selection, unit tests for form ranks/moveset.
- **Does not hit:** `TypeRankingScreen`/`MaxRankingScreen` list screens (separate card), chain generation, scanner.

## Surfaces

| Surface | Role |
|---|---|
| `MainScreen` | route + initial entry |
| `HomeScreen` | opens via the search field |
| ranking screens | tap card → open detail entry |

## See

- Source: `app/src/main/java/com/pokechain/ui/types/TypesScreen.kt`
- Guide: [README.md](../../../README.md)
- Tests: `app/src/test/java/com/pokechain/ui/types/`
