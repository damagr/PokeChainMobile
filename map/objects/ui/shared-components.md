---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/components/
---
# Shared components and theme

Reusable Compose pieces and theme used across screens: filter chips/toggles/language selector, Pokémon row, search-string card with copy, error dialog, and Material theme.

## Why this shape

Screens share the same visual/behavior vocabulary (filters, copyable strings, ranked rows, ES/EN selector). Keeping them in `ui/components/` and `ui/theme/` avoids duplicated layout and copy logic per screen.

## Shape

- `FilterBottomSheet.kt`: `ToggleRow` (`:15`), `LanguageSelector` (`:31`), `LeagueDropdown` (`:55`), `PvPFilterChips` (`:128`), `PvEFilterChips` (`:149`).
- `RankRangeFields.kt`: `parseRankRange` (`:20`, pure), `RankRangeFields` (`:30`), `GenerationProgress` (`:93`); used by PvP/PvE chains.
- `CopyIconButton.kt`: copy with visual confirmation; used by IV and Showcase.
- `PokemonRow.kt`: `PokemonRow` (`:18`) clickable card/badge; used by ranking and search lists.
- `SearchStringCard.kt`: `SearchStringCard` (`:20`) shows generated string + copy button; `GeneratedChain` (`:82`) adds title, count and the no-matches notice.
- `ErrorDialog.kt`: `ErrorDialog` (`:18`, readable message + retry, technical details only via copy) and `LoadErrorCard` (`:57`); `Theme.kt`: `PokeChainTheme` (`:50`) with light/dark color schemes.

## Connected to

- **used by:** `HomeScreen`, `ChainScreen`/`PvPScreen`/`PvEScreen`/`CleanScreen`, `TypesScreen`, ranking screens, `IvScreen`, `ShowcaseScreen`.
- **looks-like-but-is-not:** screen-specific cards in `TypesScreen`/`IvScreen` (those stay private to their screens).

## If you change this

- **Hits:** every screen that imports a changed component; copy/search-string behavior; app colors in all Compose UI.
- **Does not hit:** scanner overlay (plain Android views), data engines, map cards except screens' Surfaces.

## Surfaces

| Surface | Role |
|---|---|
| all Compose screens | render shared controls/cards |
| `MainActivity` | wraps app in `PokeChainTheme` |

## See

- Sources: `app/src/main/java/com/pokechain/ui/components/*.kt`, `app/src/main/java/com/pokechain/ui/theme/Theme.kt`
