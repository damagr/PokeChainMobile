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

- `class PvEScrapingEngine(activity)`; `init()` loads the page, `computeByType(type, count, suboptimal)`, `compute(count)`, `destroy()`, `parseResults(json)`.
- `pollReady` waits for `jb_unpatch`, not just `jb_pkm`: dialgadex patches announced Pokémon in after loading all its files, and computing earlier returns a different ranking (falls back to base data after 20 s).
- In-memory `typeCache` / `lastResults`; empty responses are not cached; cache key includes type, count, suboptimal.
- Rank/fields come from `PvERankingEntryJson` mapped to `PvERankingEntry`.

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
| `MainScreen` (`ui/MainScreen.kt`) | creates, disposes |
| `PvEScreen` (`ui/pve/PvEScreen.kt`) | calls the shared instance |
| `TypesScreen`, `TypeRankingScreen`, `PvPScreen` | read ranking entries via shared instance |

## See

- Source: `app/src/main/java/com/pokechain/data/dialgadex/PvEScrapingEngine.kt`
- Rules: [data-sources.md](../../../_shared/data-sources.md)
