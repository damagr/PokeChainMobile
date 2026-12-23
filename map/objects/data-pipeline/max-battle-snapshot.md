---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/dialgadex/MaxBattleSnapshot.kt:16
---
# MaxBattleSnapshot

Parses the bundled `app/src/main/assets/max_battles_snapshot.json` (generated offline from Dittobase) into per-type Max ranking entries used as the offline fallback.

## Why this shape

If the device cannot reach Dittobase, the Max screen still has data from the last generated snapshot instead of being blank. Parsing is separated from `Context` via `fromJson(raw)` so JVM tests can parse corrupt/valid JSON without Android.

## Shape

- `class MaxBattleSnapshot private constructor(generatedAt, byType)` (`:16`), `generatedAtLabel` = date before `T` (`:22`), `entriesFor(type)` case-insensitive (`:25`), `availableTypes` (`:29`).
- `companion.load(context)` opens `max_battles_snapshot.json` from assets and returns `null` on any error (`:40-46`); `internal fun fromJson(raw)` maps `SnapshotFile`/`SnapshotEntry` to `PvERankingEntry` (`:48-56`, `:59-78`).
- Asset contains `generatedAt`, `source`, `types` for the 18 types (validated by `MaxBattleSnapshotTest`).

## Connected to

- **consumes:** the asset produced by [generate-max-snapshot.md](../../processes/generate-max-snapshot.md) (`tools/generate_max_snapshot.py`).
- **joins:** [max-battle-loader.md](max-battle-loader.md) (supplies local entries and date).
- **looks-like-but-is-not:** a live ranking source; it never fetches.

## If you change this

- **Hits:** loader local phase, `MaxRankingScreen` header date, `tools/generate_max_snapshot.py` output schema, `MaxBattleSnapshotTest`, `MaxBattleLoaderTest`.
- **Does not hit:** Dittobase parser `MaxBattleScrapingEngine` except that both must map to the same `PvERankingEntry` fields; does not affect GitHub update flow.

## Surfaces

| Surface | Role |
|---|---|
| `MaxBattleLoader` | reads entries/date |
| `MaxRankingScreen` (`ui/types/MaxRankingScreen.kt:55`) | loads once with `remember` |

## See

- Source: `app/src/main/java/com/pokechain/data/dialgadex/MaxBattleSnapshot.kt`
- Asset: `app/src/main/assets/max_battles_snapshot.json`
