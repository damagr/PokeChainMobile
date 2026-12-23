---
type: process
status: verified
consumes: [../objects/data-pipeline/max-battle-snapshot.md]
produces: [../objects/data-pipeline/max-battle-snapshot.md]
---
# generate-max-snapshot

Fetches Dittobase Max Battle rankings for all 18 types and writes the bundled offline snapshot JSON.

## Input → Movement → Output

`tools/generate_max_snapshot.py` requests each type page under `https://www.dittobase.com/pokemon-go/best-attackers/max-battles/{type}`, parses the FlexTable rows, and writes `app/src/main/assets/max_battles_snapshot.json`.

## Why this shape

The app needs a fallback when the device cannot reach Dittobase. Generating offline with Python stdlib keeps the snapshot reproducible and testable; the asset is read by `MaxBattleSnapshot.load` at runtime.

## Steps

1. Run `python3 tools/generate_max_snapshot.py` from workspace root (Python ≥ 3.8, network to Dittobase).
2. Script defines `BASE_URL` (`tools/generate_max_snapshot.py:26`) and output path `OUT_PATH` (`:28`), fetches each slug (`:146`), parses rows (`parse_rows` `:68`), builds `generatedAt`, `source`, `types` (`:163`) and writes JSON (`:166-169`).
3. Runtime parity: `MaxBattleScrapingEngine` uses the same source, but parses live HTML on-device; `MaxBattleSnapshot` parses the JSON (`MaxBattleSnapshot.kt:40-56`).
4. Commit script and asset together; run `MaxBattleSnapshotTest` to validate 18 types, coherent entries, ranks, fire leader, timestamp.

## If you change this

- **Hits:** offline fallback in `MaxRankingScreen`, `MaxBattleSnapshotTest`, `MaxBattleLoaderTest`, parser parity if Dittobase markup changes.
- **Does not hit:** live Dittobase fetch path (`MaxBattleScrapingEngine`) unless you change the script only; PvE/PvP rankings.

## Surfaces

| Surface | Role |
|---|---|
| maintainer | runs generator |
| app/`MaxBattleSnapshot` | reads asset at runtime |
| tests | validate asset shape |

## See

- Objects: [max-battle-snapshot.md](../objects/data-pipeline/max-battle-snapshot.md), [max-battle-scraping-engine.md](../objects/data-pipeline/max-battle-scraping-engine.md)
- Source: `tools/generate_max_snapshot.py`, [tools contract](../../tools/CONTEXT.md)
