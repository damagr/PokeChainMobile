---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/dialgadex/MaxBattleLoader.kt:23
---
# MaxBattleLoader

Coordinates the Max ranking screen's two phases: instant bundled snapshot entries, then a deadline-bounded network refresh.

## Why this shape

The UI must never hang or show a permanent spinner when Dittobase is unreachable (DNS/VPN/carrier). Logic lives here, not in Compose, so tests can inject a fake `MaxBattleSource` and a snapshotted `MaxBattleSnapshot`.

## Shape

- `fun interface MaxBattleSource { suspend fun fetch(type, count): List<PvERankingEntry> }` (`:9-11`).
- `class MaxBattleLoader(source, snapshot, timeoutMs = 8_000)` (`:23`) with `localEntries(type, count)` (`:39`), `snapshotDate` (`:43`), `hasSnapshot` (`:46`), and `sealed interface Result { Live(entries); Failed(message, isNetwork) }` (`:29-37`).
- `refresh(type, count)` (`:52`) lowercases the slug, runs `withTimeoutOrNull(timeoutMs)` around `source.fetch`, returns `Live` only for non-empty data, `Failed(NO_DATA)` for empty result, and `Failed(NETWORK_ERROR)` on exceptions/timeout (`:53-83`). `CancellationException` is rethrown.

## Connected to

- **consumes:** [max-battle-snapshot.md](max-battle-snapshot.md), [max-battle-scraping-engine.md](max-battle-scraping-engine.md).
- **owns:** phase ordering for [load-max-rankings.md](../../processes/load-max-rankings.md).
- **looks-like-but-is-not:** the engine's own timeout — this is the outer deadline and empty-vs-failed classification.

## If you change this

- **Hits:** `ui/types/MaxRankingScreen.kt:55-95`, `MaxBattleLoaderTest` (live, local, empty, failure, deadline, slug normalization), `MaxBattleSnapshot` usage.
- **Does not hit:** PvE dialgadex chains or the pvpoke API path.

## Surfaces

| Surface | Role |
|---|---|
| `MaxRankingScreen` (`ui/types/MaxRankingScreen.kt:55-95`) | local list first, background refresh, error copy when both empty |
| `MaxBattleLoaderTest` | unit-tests loader contract with fakes |

## See

- Source: `app/src/main/java/com/pokechain/data/dialgadex/MaxBattleLoader.kt`
- Rules: [build-test.md](../../../_shared/build-test.md)
