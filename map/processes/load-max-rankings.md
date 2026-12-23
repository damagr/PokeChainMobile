---
type: process
status: verified
consumes: [../objects/data-pipeline/max-battle-snapshot.md, ../objects/data-pipeline/max-battle-scraping-engine.md, ../objects/data-pipeline/max-battle-loader.md]
produces: [../objects/data-pipeline/max-battle-loader.md]
---
# load-max-rankings

Shows the Top por Max list immediately from the bundled snapshot, then refreshes it from Dittobase in the background without blocking the screen.

## Input → Movement → Output

`MaxRankingScreen` loads `MaxBattleSnapshot`, creates a `MaxBattleLoader` wrapping `MaxBattleScrapingEngine`, renders local entries for the selected type at once, then calls `loader.refresh` under a deadline and replaces the list only on `Result.Live`.

## Why this shape

Dittobase may be unreachable (DNS/VPN/carrier). The loader policy is local-first: snapshot entries avoid a blank screen/spinner; background refresh updates if it succeeds; failures keep local data and only show an error if both are empty. `isNetwork` distinguishes "no connection" from "no data" copy.

## Steps

1. Screen loads snapshot once: `MaxBattleSnapshot.load(context)` (`ui/types/MaxRankingScreen.kt:55`).
2. Build loader with source lambda `engine.computeMaxByType` (`:56-58`, `:87`).
3. On type change read `loader.localEntries(slug, 10)` (`:64-80`); if non-empty show immediately, else spinner.
4. Background `loader.refresh(slug, 10)` → engine HTTP+Jsoup parse (`MaxBattleScrapingEngine.kt:136-205`) or timeout/empty failure (`MaxBattleLoader.kt:52-83`).
5. On `Live` update `results`; on `Failed` with empty results set error by `isNetwork` (`MaxRankingScreen.kt:86-100`).
6. Tap row → Pokédex detail entry via `onPokemonClick` wired in `MainScreen`.

## If you change this

- **Hits:** Top por Max loading states/errors/offline behavior, snapshot date display, `MaxRankingScreen`, `MaxBattleLoaderTest`, `MaxBattleScrapingEngineTest`.
- **Does not hit:** PvE/PvP chain flows, Top por Tipo (dialgadex WebView), manual IV/Showcase.

## Surfaces

| Surface | Role |
|---|---|
| `MaxRankingScreen` | drives phases |
| user | sees local list then refresh |

## See

- Objects: [max-battle-loader.md](../objects/data-pipeline/max-battle-loader.md), [max-battle-scraping-engine.md](../objects/data-pipeline/max-battle-scraping-engine.md), [max-battle-snapshot.md](../objects/data-pipeline/max-battle-snapshot.md)
- Source: `app/src/main/java/com/pokechain/ui/types/MaxRankingScreen.kt`
