---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/types/TypesScreen.kt:46
---
# TypesScreen (Pokédex detail)

Search-driven Pokédex/type detail: sprite, types, weaknesses/resistances, PvP ranking across leagues/cups, PvE global/type rankings with best moveset, and attack selection including "Mega nivel 4" supermega.

## Why this shape

This is the densest screen: it combines species search (GameMaster provider), static type chart, pvpoke league rankings fetched in parallel (`fetchLeagueRank` line 779) and dialgadex PvE ratings. Helper functions are pure/internal so ranking parsing and form ranking can be unit-tested (`bestChoosableMoveset` line 735, `buildFormRanks` line 745, `BestChoosableMovesetTest`, `BuildFormRanksTest`).

## Shape

- `TypesScreen(language, onBack, engine, typeProvider, initialRankingEntry?)` (`:46`); `translator` (`:55`), `PokemonTypeDetail` (`:334`), `SectionCard` (`:564`), `TypeBadge` (`:601`).
- Data classes `PvpFormRank` (`:621`), `PvpLeagueRank` (`:628`), `PvpRankingsCard` (`:634`).
- PvE card: `PveRankingCard` (`:803`), `PveRankRow` (`:948`), `PveTypeRankingCard` (`:976`); fetch via passed `PvEScrapingEngine`.
- Entry from rankings passes `initialRankingEntry` + back behavior handled by `MainScreen.leaveTypes()`.

## Connected to

- **consumes:** [pokemon-type-provider.md](../data-pipeline/pokemon-type-provider.md), [type-chart.md](../data-pipeline/type-chart.md), [pvpoke-api.md](../data-pipeline/pvpoke-api.md), [pvp-data-processor.md](../data-pipeline/pvp-data-processor.md), [pve-scraping-engine.md](../data-pipeline/pve-scraping-engine.md).
- **used by:** `MainScreen.kt:130` route `Screen.TYPES`; ranking cards navigate here with an entry.

## If you change this

- **Hits:** Pokédex search/detail UI, PvP/PvE ranking displays inside detail, "Mega nivel 4" attack selection, unit tests for form ranks/moveset.
- **Does not hit:** `TypeRankingScreen`/`MaxRankingScreen` list screens (separate card), chain generation, scanner.

## Surfaces

| Surface | Role |
|---|---|
| `MainScreen` | route + initial entry |
| `HomeScreen` | opens via "Tipos" card |
| ranking screens | tap card → open detail entry |

## See

- Source: `app/src/main/java/com/pokechain/ui/types/TypesScreen.kt`
- Guide: [README.md](../../../README.md)
- Tests: `app/src/test/java/com/pokechain/ui/types/`
