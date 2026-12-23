---
type: process
status: verified
consumes: [../objects/data-pipeline/pve-scraping-engine.md, ../objects/data-pipeline/name-translator.md]
produces: [../objects/data-pipeline/pve-scraping-engine.md]
---
# fetch-pve-rankings

Gets PvE "strongest by type" rankings and PvP/PvE chain data from dialgadex by driving the site's own JS in a hidden WebView.

## Input → Movement → Output

`PvEScrapingEngine` loads `https://dialgadex.com/?strongest&t=Any` in a WebView, calls `GetStrongestOfOneType(params)` through the JS bridge for a type/count, parses the JSON into `PvERankingEntry` and caches non-empty lists per type/mode.

## Why this shape

dialgadex exposes no plain JSON endpoint; its rankings are computed in browser JS. The single WebView + mutex + bridge serializes calls, and the cache avoids repeated page work across screens while the shared instance lives in `MainScreen`/`PvEScreen`.

## Steps

1. `init()` creates the hidden WebView and loads dialgadex (`PvEScrapingEngine.kt:46-69`), waiting for page ready.
2. `computeByType(type, count, suboptimal)` (`:116`) checks `typeCache`, invokes the JS expression via bridge (`:154-163`), slices to `count`.
3. Empty/failed responses are not cached; parsed entries get `originalRank` (`:171-190`).
4. `compute(count)` (`:196`) does the same for the all-types chain; `parseResults` (`:272`) decodes JSON to `PvERankingEntry`.
5. Screens: `PvEScreen` creates its own engine (`ui/pve/PvEScreen.kt:29`, compute at `:112`); `MainScreen` creates the shared instance (`ui/MainScreen.kt:51`) for `TypesScreen`/`TypeRankingScreen`.
6. `destroy()` releases the WebView when the activity leaves composition (`ui/MainScreen.kt:57-59`).

## If you change this

- **Hits:** PvE chain generation (`PvEScreen`), PvE rankings inside Pokédex detail (`TypesScreen`), Top por Tipo (`TypeRankingScreen`), shared engine lifecycle.
- **Does not hit:** PvP rankings (pvpoke), Max rankings (Dittobase), offline assets.

## Surfaces

| Surface | Role |
|---|---|
| `PvEScreen`, `TypesScreen`, `TypeRankingScreen` | call engine, show results |
| `MainScreen` | owns shared engine and disposes it |

## See

- Objects: [pve-scraping-engine.md](../objects/data-pipeline/pve-scraping-engine.md)
- Rules: [data-sources.md](../../_shared/data-sources.md)
- Source: `app/src/main/java/com/pokechain/data/dialgadex/PvEScrapingEngine.kt`
