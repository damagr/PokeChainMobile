---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/components/
---
# Shared components and theme

Reusable Compose pieces and theme used across screens: headers, Pokémon picker, type chips, ranked rows, figures, copy buttons, search-string card, error dialog, and Material theme.

## Why this shape

Screens share the same visual/behavior vocabulary (filters, copyable strings, ranked rows, ES/EN selector). Keeping them in `ui/components/` and `ui/theme/` avoids duplicated layout and copy logic per screen.

## Shape

- `ScreenHeader.kt`: `ScreenHeader` (coloured header, sets status-bar icon contrast), `HeaderTabs`, `PokemonHero` (compacts with the keyboard open or in landscape), `HeaderSearchField`, `ChangePokemonButton`, `ScanButton`, `screenInsets` (every `Scaffold` uses it so the body lines up with the header).
- `PokemonPicker.kt`: search results, loading and error for Pokédex, IV and Showcase; `LoadingMessage`.
- `TypeChips.kt`: `TypeBadge`, `TypePicker`, `HeaderToggle`. `Figures.kt`: `BigFigure`, `SmallFigure`, `IvBar`, `ErrorMessage`.
- `CopyButton.kt`: `PrimaryButton`, `CopyButton` (confirms with "Copiado"), `CopyBar` (fixed at the bottom).
- `PokemonRow.kt`: ranked row with comparison bar. `SearchStringCard.kt`: `SearchStringCard`, `GeneratedChain`.
- `FilterBottomSheet.kt`: `ToggleChip`, `LanguageSelector`, `LeagueDropdown`, `PvPFilterChips`, `PvEFilterChips`. `RankRangeFields.kt`: `parseRankRange` (pure), `RankRangeFields`, `GenerationProgress`.
- `ErrorDialog.kt`: `ErrorDialog` (readable message + retry, technical details only via copy) and `LoadErrorCard`.
- `Theme.kt`: `PokeChainTheme`, `MaterialTheme.poke` (hero, accent and action colours) and `PokemonType.headerColors(dark)`; `HeaderColorsTest` keeps every type at 4.5:1 or better. Fonts: Barlow (`res/font`, licence in `assets/licenses`).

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
