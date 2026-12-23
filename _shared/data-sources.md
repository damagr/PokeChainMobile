# Data sources and bundled assets

Version of record: the engines under `app/src/main/java/com/pokechain/data/` and `tools/generate_max_snapshot.py`.

## Upstream sources

| Source | Used for | Code | Transport / cache |
|---|---|---|---|
| `dialgadex.com` | PvE ranking chains (strongest by type) | `data/dialgadex/PvEScrapingEngine.kt:21` | Hidden WebView runs page JS (`loadUrl` line 69); in-memory per-type cache |
| `pvpoke.com/data` | GameMaster (`gamemaster.min.json`) + per-league/cup rankings | `data/pvpoke/PvPokeApi.kt:14-16`, `:39`, `:59` | OkHttp with 45 s call timeout; rankings cache in memory; failures return `null`, never throw |
| `dittobase.com` | Top por Max (Dynamax/Gigantamax rankings per type) | `data/dialgadex/MaxBattleScrapingEngine.kt:51` | OkHttp async + Jsoup HTML parse (`:205`); per-type cache; anchor on sprite cell, not fixed columns |
| `raw.githubusercontent.com/PokeAPI` | Home sprites by dex | `data/dialgadex/PokemonTypeProvider.kt:600` | URL built, loaded by Compose image lib |
| `db.pokemongohub.net` | Official thumbs incl. `_gmax` / `_dynamax` | `data/dialgadex/PokemonTypeProvider.kt:607-615` | URL built |
| `api.github.com` | App update check against GitHub Releases | `data/version/VersionChecker.kt:40` | OkHttp; see [release.md](release.md) |

## Bundled assets

| Asset | Produced by | Read by |
|---|---|---|
| `app/src/main/assets/locales/pokedata_en.json`, `pokedata_es.json` | maintained by hand | `NameTranslator` (`data/dialgadex/NameTranslator.kt:10`) for names/moves in ES/EN |
| `app/src/main/assets/max_battles_snapshot.json` | `python3 tools/generate_max_snapshot.py` from Dittobase | `MaxBattleSnapshot.load` (`data/dialgadex/MaxBattleSnapshot.kt:40`), fallback for Max rankings |
| `app/src/main/assets/showcase_data.json` | maintained by hand | `ShowcaseDataProvider` (`data/showcase/ShowcaseData.kt:49`) for species base/max height and weight |

## Known source quirks (verified in code/tests/notes)

- **dialgadex forms are inconsistent**: `form` may be CamelCase (`MegaY`, `MegaZ`, `Mega`) while `speciesId` suffixes use underscores (`primal`, `gmax`, `crowned_sword`); Primal can arrive with `form='Mega'` and a name starting `Primal`. Detect Primal by display name, Megas by lowercase `form` prefix (`PokemonTypeProvider.kt`, session notes in `.tmp/learning/insights/`).
- **dittobase HTML is a Chakra FlexTable** with `<li role="row">`/`[role=cell]`, 7 or 8 cells depending on version; parse relative to the sprite cell (`MaxBattleScrapingEngine.kt:205-285`).
- **Network failures must return null/empty, never throw**: several fetches run from `LaunchedEffect`; an uncaught exception closes the app (see `PvPokeApi.kt:33-38`).
- **Caches are in-memory** (`ConcurrentHashMap` / `mutableMapOf`), lost on process restart; no disk cache except bundled assets.

## When adding or changing a source

1. Put parsing in a pure function/class so JVM tests cover it (`app/src/test/...`).
2. Keep the failure mode (null/empty/cached) and the timeout/deadline.
3. Update the noun card and any process card in `map/` that cites this source.
4. If a new bundled asset is produced offline, add/extend a script under `tools/` and its contract.
