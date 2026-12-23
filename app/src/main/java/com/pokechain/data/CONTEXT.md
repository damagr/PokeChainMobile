# data — sources, parsers, calculators and scanner engine

One job: turn upstream sites, bundled assets and device frames into typed results and pure calculations for `ui/`.

## Inputs

- Working (this run): `app/src/main/assets/max_battles_snapshot.json`
- Working (this run): `app/src/main/assets/showcase_data.json`
- Working (this run): `app/src/main/assets/locales/pokedata_en.json`
- Working (this run): `app/src/main/assets/locales/pokedata_es.json`
- Reference (every run): `_shared/data-sources.md`
- Reference (every run): [map/processes](../../../../../../../map/processes/CONTEXT.md) for the verb you are changing

Do NOT load: `ui/` composables (except types they import), README, or all map cards. Open the one noun/process card for the area.

## Process

1. If a source URL, asset key or file format changes, re-check the matching engine under `data/dialgadex/`, `data/pvpoke/`, `data/showcase/`, `data/version/` against [data-sources.md](../../../../../../../_shared/data-sources.md) (keep the link relative: `_shared/data-sources.md` from the repo root).
2. Keep parsing/calculation in pure classes/objects so JVM tests can call them without Android (`MaxBattleScrapingEngine.parseHtml`, `ScanTextParser`, `IvCalculator`, `ShowcaseCalculator`, `PvPDataProcessor`).
3. Network code must fail soft with timeouts/deadlines: return `null` / empty list, never throw into a composable (see `PvPokeApi.kt:33`, `MaxBattleLoader.kt:52`).
4. Caches are in-memory per process; do not assume they survive restart. Bundled assets are the only offline fallback (`MaxBattleSnapshot`).
5. Add/extend the matching JUnit test under `app/src/test/java/com/pokechain/data/` and update the noun/process card in `map/`.

## Outputs

- `data/models/*`, `data/pvpoke/PvPResult`, `data/dialgadex/*Entry`, `data/iv/IvResult`, `data/showcase/ShowcaseResult`, `data/scanner/ScanResult` consumed by `ui/`.
- New or updated `data/**/*.kt`.

## Check

`./gradlew testDebugUnitTest` passes (all data tests; use `--tests` while iterating per [build-test.md](../../../../../../../_shared/build-test.md)).
