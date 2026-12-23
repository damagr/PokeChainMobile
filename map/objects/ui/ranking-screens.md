---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/types/TypeRankingScreen.kt:31
---
# Ranking screens (Top por Tipo and Top por Max)

Two list screens: `TypeRankingScreen` shows eDPS top attackers globally or per type with a Mega toggle; `MaxRankingScreen` shows the top 10 Dynamax/Gigantamax attackers per type with fast move and Max move.

## Why this shape

Both share the same pattern: engine created in `MainScreen`, provider for names/sprites, list rows that open the Pokédex detail; back returns to the list preserving selected type/results through `SaveableStateProvider`. TypeRanking filters the Mega toggle client-side so toggling does not refetch; MaxRanking loads the bundled snapshot instantly then refreshes from Dittobase in the background under a deadline.

## Shape

- `TypeRankingScreen(language, onBack, engine: PvEScrapingEngine, typeProvider, onPokemonClick)` (`TypeRankingScreen.kt:31`); `LaunchedEffect` calls `engine.computeByType(typeKey, count)` (`:57-65`); client filter `showMega` (`:80-84`); `cleanName` (`:250`).
- `MaxRankingScreen(language, onBack, engine: MaxBattleScrapingEngine, typeProvider, onPokemonClick)` (`MaxRankingScreen.kt:33`); `MaxBattleSnapshot.load` (`:55`), `MaxBattleLoader` (`:56-58`), local entries then background `loader.refresh` (`:64-100`), `cleanMaxName` (`:262`).
- Max error copy distinguishes no connection vs no data from `Result.Failed.isNetwork`.

## Connected to

- **consumes:** [pve-scraping-engine.md](../data-pipeline/pve-scraping-engine.md), [max-battle-scraping-engine.md](../data-pipeline/max-battle-scraping-engine.md), [max-battle-loader.md](../data-pipeline/max-battle-loader.md), [max-battle-snapshot.md](../data-pipeline/max-battle-snapshot.md), [pokemon-type-provider.md](../data-pipeline/pokemon-type-provider.md).
- **used by:** `MainScreen` routes TYPE_RANKING / MAX_RANKING; `HomeScreen` cards.

## If you change this

- **Hits:** Top por Tipo / Top por Max lists, Mega filter, type selectors, ranking → detail navigation.
- **Does not hit:** `TypesScreen` detail internals, chain screens, Max snapshot generator (unless entry fields change).

## Surfaces

| Surface | Role |
|---|---|
| `MainScreen` | creates engines and routes |
| `HomeScreen` | entry cards |
| user | select global/type, tap card |

## See

- Sources: `ui/types/TypeRankingScreen.kt`, `ui/types/MaxRankingScreen.kt`
- Guide: [README.md](../../../README.md)
