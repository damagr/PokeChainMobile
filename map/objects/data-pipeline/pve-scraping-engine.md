---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/dialgadex/PvEScrapingEngine.kt:21
---
# PvEScrapingEngine

Scrapes dialgadex's PvE "strongest by type" rankings and PvP/PvE search strings by running the site's own JS inside a hidden WebView.

## Why this shape

dialgadex computes rankings client-side, so there is no plain JSON endpoint; the engine loads `https://dialgadex.com/?strongest&t=Any` and calls the page function `GetStrongestOfOneType(params)` through a JS bridge. A mutex serializes WebView access and caches non-empty results per type.

## Shape

- `class PvEScrapingEngine(activity)` (`:21`); `init()` loads the page (`:46-69`), `computeByType(type, count, suboptimal)` (`:116`), `compute(count)` (`:196`), `destroy()` (`:266`), `parseResults(json)` (`:272`).
- In-memory `typeCache` / `lastResults` (`:30-35`); empty responses are not cached (`:190`); cache key includes type, count, suboptimal.
- Rank/fields come from `PvERankingEntryJson` (`:279`) mapped to `PvERankingEntry`.

## Connected to

- **produces:** `PvERankingEntry` lists consumed by PvE/PvP chain screens, rankings, and `PokemonTypeProvider` consumers.
- **joins:** `NameTranslator` for Spanish names (UI side); [pvp-data-processor.md](pvp-data-processor.md) for PvP ranking entries.
- **looks-like-but-is-not:** [max-battle-scraping-engine.md](max-battle-scraping-engine.md) — that one is plain HTTP+Jsoup from Dittobase, not WebView/dialgadex.

## If you change this

- **Hits:** [fetch-pve-rankings.md](../../processes/fetch-pve-rankings.md), `ui/pve/PvEScreen.kt`, `ui/pvp/PvPScreen.kt`, `ui/types/TypesScreen.kt`, `ui/types/TypeRankingScreen.kt`, `ui/MainScreen.kt` (shared instance).
- **Does not hit:** PvP rankings from pvpoke (`PvPokeApi`/`PvPDataProcessor`) or Max rankings (Dittobase loader).

## Surfaces

| Surface | Role |
|---|---|
| `MainScreen` (`ui/MainScreen.kt:56`) | creates, disposes |
| `PvEScreen` (`ui/pve/PvEScreen.kt`) | calls the shared instance |
| `TypesScreen`, `TypeRankingScreen`, `PvPScreen` | read ranking entries via shared instance |

## See

- Source: `app/src/main/java/com/pokechain/data/dialgadex/PvEScrapingEngine.kt`
- Rules: [data-sources.md](../../../_shared/data-sources.md)
