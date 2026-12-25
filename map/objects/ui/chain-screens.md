---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/ChainScreen.kt:34
---
# Chain screens (PvP / PvE / Limpiar)

Tabs under one screen that generate Pokémon GO search strings: PvP league/cup chains, PvE attacker chains, and cleanup attribute strings.

## Why this shape

All three produce a copyable search string, so `ChainScreen` is a tab shell while each tab owns its filter state and source: PvP filters pvpoke ranking data; PvE calls the dialgadex WebView engine; cleanup is a static 12-attribute list (`CleanScreen.kt:21-32`) combined with `!` base filter. Strings are shown via `SearchStringCard`.

## Shape

- `ChainScreen(language, engine, onBack)` (`ChainScreen.kt:34`): `TabRow` (`:112`) routes to `PvPScreen`, `PvEScreen`, `CleanScreen` inside a per-tab `SaveableStateProvider` (`:121`), so each tab keeps its form and result; hidden advanced-mode tap gesture (`:49`).
- `PvPScreen` (`ui/pvp/PvPScreen.kt:24`): `doGenerate` (`:53`) uses `PvPokeApi` + `PvPDataProcessor`; `buildPvPSearchString` (`:181`) is the pure string builder.
- `PvEScreen` (`ui/pve/PvEScreen.kt:27`): uses the shared `PvEScrapingEngine` from `MainScreen`; `doGenerate` (`:62`), `buildPvESearchString` (`:193`), `matchesPvEFilter` (`:222`).
- Both keep `generated` (the filters a result was built with) apart from the editable `filters`, so changing a chip or the language never relabels an old result.
- `CleanScreen` (`ui/clean/CleanScreen.kt:40`): `cleanAttributes` table (`:24`) and toggles; builds string in `SearchStringCard`.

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
