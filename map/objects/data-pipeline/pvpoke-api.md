---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/pvpoke/PvPokeApi.kt:12
---
# PvPokeApi

HTTP client for pvpoke's `data` endpoints: the GameMaster (`gamemaster.min.json`) and per-league/cup ranking JSON.

## Why this shape

Both the GameMaster (species stats, families, movesets) and rankings come from static JSON files under `https://pvpoke.com/data`. Failures must return `null` rather than throw because calls originate in `LaunchedEffect`; a 45 s call timeout bounds stuck DNS; rankings are cached in memory per `cup-cp` key.

## Shape

- `object PvPokeApi` (`:12`); `BASE_URL` (`:14`), `GAMEMASTER_URL` (`:15`), `RANKINGS_URL` = `rankings/%s/overall/rankings-%d.json` (`:16`).
- OkHttp client with connect 15 s / read 30 s / call 45 s (`:18-25`); `rankingsCache` `ConcurrentHashMap` (`:30`).
- `fetchGameMaster()` (`:39`) returns `GameMasterResponse?` decoded with `ignoreUnknownKeys`; `fetchRankings(cp, cup)` (`:59`) returns `List<PvPRawEntry>?` and caches parsed results.

## Connected to

- **produces:** `GameMasterResponse`, `PvPRawEntry` ([pvpoke models](../../../app/src/main/java/com/pokechain/data/pvpoke/PvPokeModels.kt)).
- **feeds:** [pvp-data-processor.md](pvp-data-processor.md), [pokemon-type-provider.md](pokemon-type-provider.md), `PvPScreen`, `PvEScreen`, `TypesScreen`.
- **looks-like-but-is-not:** dialgadex scraper; pvpoke is plain JSON posts.

## If you change this

- **Hits:** [fetch-pvp-rankings.md](../../processes/fetch-pvp-rankings.md), `PvPDataProcessor`, `PokemonTypeProvider.ensureLoaded`, caching behavior of rankings across searches.
- **Does not hit:** Max rankings (Dittobase), PvE chains (dialgadex WebView), update check (GitHub).

## Surfaces

| Surface | Role |
|---|---|
| `PokemonTypeProvider.ensureLoaded` (`data/dialgadex/PokemonTypeProvider.kt:365`) | fetches GameMaster once |
| `PvPScreen`, `PvEScreen`, `TypesScreen` (`ui/**`) | rank/top/type detail fetches |

## See

- Source: `app/src/main/java/com/pokechain/data/pvpoke/PvPokeApi.kt`
- Models: `app/src/main/java/com/pokechain/data/pvpoke/PvPokeModels.kt`
- Rules: [data-sources.md](../../../_shared/data-sources.md)
