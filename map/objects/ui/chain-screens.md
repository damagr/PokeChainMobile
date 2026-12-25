---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/ChainScreen.kt:29
---
# Chain screens (PvP / PvE / Limpiar)

Tabs under one screen that generate Pokémon GO search strings: PvP league/cup chains, PvE attacker chains, and cleanup attribute strings.

## Why this shape

All three produce a copyable search string, so `ChainScreen` is a tab shell while each tab owns its filter state and source: PvP filters pvpoke ranking data; PvE calls the dialgadex WebView engine; cleanup is a static 12-attribute list (`cleanAttributes`) combined with `!` base filter. Strings are shown via `SearchStringCard` and copied from a `CopyBar` fixed at the bottom.

## Shape

- `ChainScreen(language, engine, typeProvider, onBack)`: `ScreenHeader` with `HeaderTabs` routes to `PvPScreen`, `PvEScreen`, `CleanScreen` inside a per-tab `SaveableStateProvider`, so each tab keeps its form and result; tapping Fuecoco 5 times unlocks the hidden advanced mode.
- `PvPScreen` (`ui/pvp/PvPScreen.kt`): `doGenerate` uses `PvPokeApi` + `PvPDataProcessor`; `buildPvPSearchString` is the pure string builder.
- `PvEScreen` (`ui/pve/PvEScreen.kt`): uses the shared `PvEScrapingEngine` from `MainScreen`; `buildPvESearchString`, `matchesPvEFilter`.
- Both keep `generated` (the filters a result was built with) apart from the editable `filters`, so changing a chip or the language never relabels an old result. After generating, the form collapses (`editing`) and "Filtros" reopens it.
- `CleanScreen` (`ui/clean/CleanScreen.kt`): `cleanAttributes` table and chips; the string updates live, there is no generate step.

## Connected to

- **consumes:** [pvpoke-api.md](../data-pipeline/pvpoke-api.md), [pvp-data-processor.md](../data-pipeline/pvp-data-processor.md), [pve-scraping-engine.md](../data-pipeline/pve-scraping-engine.md).
- **used by:** `MainScreen` route `Screen.CHAIN`; `HomeScreen` chain card.
- **looks-like-but-is-not:** ranking lists (`TypeRankingScreen`/`MaxRankingScreen` display attackers; these build filters).

## If you change this

- **Hits:** chain search syntax/filters, strings in `models/Strings.kt`, `PvPScreen`/`PvEScreen`/`CleanScreen` behavior, tap-advanced gesture.
- **Does not hit:** Pokémon detail/ranking screens except shared ranking models; Max rankings.

## Surfaces

| Surface | Role |
|---|---|
| `MainScreen` | route `Screen.CHAIN` |
| user | toggles filters, copies generated string |

## See

- Sources: `ui/ChainScreen.kt`, `ui/pvp/PvPScreen.kt`, `ui/pve/PvEScreen.kt`, `ui/clean/CleanScreen.kt`
- Guide: [README.md](../../../README.md)
