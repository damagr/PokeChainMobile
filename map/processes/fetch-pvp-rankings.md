---
type: process
status: verified
consumes: [../objects/data-pipeline/pvpoke-api.md, ../objects/data-pipeline/pvp-data-processor.md]
produces: [../objects/data-pipeline/pvp-data-processor.md]
---
# fetch-pvp-rankings

Downloads pvpoke GameMaster/rankings, processes them with filters, and produces PvP chains, top attackers, or per-league rank cards.

## Input → Movement → Output

`PvPokeApi` fetches `gamemaster.min.json` and `rankings/{cup}/overall/rankings-{cp}.json`; `PvPDataProcessor` maps raw rows + GameMaster to `PvPResult` with names, XL/shadow/elite flags and base-form dex; screens render chains or rankings.

## Why this shape

pvpoke provides JSON data directly; network errors must yield `null` (LaunchedEffect safety) and rankings cache per `cup-cp`. Processing is pure over the fetched GameMaster so filtering/dedup/family tracing can be tested without network.

## Steps

1. `PvPokeApi.fetchGameMaster()` (`PvPokeApi.kt:39`) → `GameMasterResponse?`; `fetchRankings(cp, cup)` (`:59`) → cached `List<PvPRawEntry>?`.
2. `PvPDataProcessor(gameMaster).processRankings(raw, filters)` (`PvPDataProcessor.kt:10`) applies `count`, maps to `PvPResult` (`:90`), filters (`:75`) and dedupes base species.
3. `PvPScreen.startPvPFetch` (`ui/pvp/PvPScreen.kt:301`) builds league/cup chains and applies filters; `PvEScreen` also requests GameMaster (`:116`).
4. Pokédex detail `TypesScreen` fetches each league in parallel (`fetchLeagueRank` `:779`), `resolveDex` (`:795`), `buildFormRanks` (`:745`).
5. `PokemonTypeProvider.ensureLoaded` uses the same GameMaster fetch (`PokemonTypeProvider.kt:365`) and shares it across screens.

## If you change this

- **Hits:** PvP chain screen, PvE filter options, Pokédex PvP ranking sections, `PvPDataProcessorTest`.
- **Does not hit:** dialgadex PvE scraper/WebView, Max rankings (Dittobase), IV/Showcase maths.

## Surfaces

| Surface | Role |
|---|---|
| `PvPScreen`, `PvEScreen`, `TypesScreen` | trigger fetches and render |
| `PokemonTypeProvider` | shares GameMaster |

## See

- Objects: [pvpoke-api.md](../objects/data-pipeline/pvpoke-api.md), [pvp-data-processor.md](../objects/data-pipeline/pvp-data-processor.md)
- Source: `app/src/main/java/com/pokechain/data/pvpoke/`
