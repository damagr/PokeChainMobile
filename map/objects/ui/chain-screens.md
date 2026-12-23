---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/ChainScreen.kt:31
---
# Chain screens (PvP / PvE / Limpiar)

Tabs under one screen that generate Pokémon GO search strings: PvP league/cup chains, PvE attacker chains, and cleanup attribute strings.

## Why this shape

All three produce a copyable search string, so `ChainScreen` is a tab shell while each tab owns its filter state and source: PvP filters pvpoke ranking data; PvE calls the dialgadex WebView engine; cleanup is a static 12-attribute list (`CleanScreen.kt:21-32`) combined with `!` base filter. Strings are shown via `SearchStringCard`.

## Shape

- `ChainScreen` (`ChainScreen.kt:31`): `tabs = PvP, PvE, Limpiar` (`:36`), `TabRow` (`:104`), routes to `PvPScreen`, `PvEScreen`, `CleanScreen` (`:113-116`); hidden advanced-mode tap gesture (`:43-48`).
- `PvPScreen` (`ui/pvp/PvPScreen.kt:25`): `startPvPFetch` (`:301`) uses `PvPokeApi.fetchGameMaster` + `PvPDataProcessor` with `PvPFilterParams` (league/cup, XL/shadow/elite filters).
- `PvEScreen` (`ui/pve/PvEScreen.kt:24`): creates/uses `PvEScrapingEngine` (`:29`), `engine.compute` (`:112`), filters `matchesPvEFilter` (`:373`, unreleased/dark/etc).
- `CleanScreen` (`ui/clean/CleanScreen.kt:37`): `cleanAttributes` table (`:21`) and toggles; builds string in `SearchStringCard`.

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
