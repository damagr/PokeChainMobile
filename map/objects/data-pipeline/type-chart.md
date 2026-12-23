---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/models/TypeData.kt:5
---
# TypeChart / PokemonType

The 18 Pokémon types with ES/EN names and colors, plus the defending-type → attacking-type effectiveness table used for weaknesses and resistances.

## Why this shape

Type weaknesses are static game data, so they are compiled into `TypeChart` instead of fetched. The chart is keyed by *defending* type: multiplier 2.0 = weak, 0.5 = resists, 0.0 = immune; dual types multiply values.

## Shape

- `enum class PokemonType(color, nameEs, nameEn)` (`TypeData.kt:5`) with `displayName(lang)` (`:29`) and `fromString` (`:34`).
- `object TypeChart` (`:53`) holds a private `Map<PokemonType, Map<PokemonType, Double>>`; helper functions compute defensive multipliers for single/dual types used by `TypesScreen`.

## Connected to

- **consumes:** `AppLanguage` from [models-and-copy.md](models-and-copy.md).
- **used by:** [pokemon-type-provider.md](pokemon-type-provider.md) (`PokemonTypeEntry.types`), `ui/types/TypesScreen.kt` (badges, weakness/resistance card), ranking screens (type icons).
- **looks-like-but-is-not:** the ranked list of best attackers by type (`TypeRankingScreen`) or the dialgadex type page data.

## If you change this

- **Hits:** type badges/colors, weakness/resistance display, `TypeChartTest`; any screen importing `PokemonType`.
- **Does not hit:** rankings, search-string parsing, type-specific Max moves.

## Surfaces

| Surface | Role |
|---|---|
| `TypesScreen` (`ui/types/TypesScreen.kt`) | renders weaknesses/resistances and badges |
| `PokemonTypeProvider` | attaches `List<PokemonType>` to entries |

## See

- Source: `app/src/main/java/com/pokechain/data/models/TypeData.kt`
- Tests: `app/src/test/java/com/pokechain/data/models/TypeChartTest.kt`
