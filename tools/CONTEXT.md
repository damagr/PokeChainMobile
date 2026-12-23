# tools — offline generators

One job: regenerate bundled data assets from upstream sites when they drift, using Python 3 stdlib only.

## Inputs

- Working (this run): `tools/generate_max_snapshot.py`
- Working (this run): `app/src/main/assets/max_battles_snapshot.json`
- Reference (every run): `_shared/data-sources.md`

Do NOT load: app source; the generator is standalone.

## Process

1. Run `python3 tools/generate_max_snapshot.py` (Python ≥ 3.8, no third-party deps, network access to `dittobase.com`).
2. The script fetches all 18 type pages, parses rows (`parse_rows`), and writes `generatedAt`, `source`, and `types` to `app/src/main/assets/max_battles_snapshot.json` (`tools/generate_max_snapshot.py:143-169`).
3. If Dittobase markup changes, update `parse_rows` in the script and the mirrored parser in `data/dialgadex/MaxBattleScrapingEngine.kt` (both must agree; `MaxBattleSnapshotTest` validates the asset shape).
4. Commit both the script change and the regenerated asset.

## Outputs

- `app/src/main/assets/max_battles_snapshot.json`

## Check

`./gradlew testDebugUnitTest --tests 'com.pokechain.data.dialgadex.MaxBattleSnapshotTest'` passes (checks all 18 types, coherent entries, consecutive ranks, fire leader, timestamp, corrupt JSON).
