---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/dialgadex/MaxBattleScrapingEngine.kt:51
---
# MaxBattleScrapingEngine

Downloads Dittobase's "best attackers" Max Battle page per Pokémon type over async OkHttp and parses its HTML rows with Jsoup.

## Why this shape

The page is a Chakra UI FlexTable (`li[role=row]`), not a `<table>`, and its cell count changed from 7 to 8 with a leading spacer. The parser anchors on the cell containing the Pokémon sprite and reads offsets (±1 Max Move, +3 damage), which works for both layouts; the sprite URL carries the dex and the alt carries the full form name.

## Shape

- `class MaxBattleScrapingEngine(baseUrl = BASE_URL, timeoutMs)` (`:51`); `BASE_URL` = `https://www.dittobase.com/pokemon-go/best-attackers/max-battles` (`:70`); 18 `VALID_TYPES` (`:77`) and `MAX_MOVE_BY_TYPE` (`:108`).
- `computeMaxByType(type, count = 10)` (`:136`) → cache key lowercase type → `fetchHtml` async callback (`:162`) → `parseHtml` (`:205`) → `parseRow` (`:227`) → `getCachedByType` (`:310`) / `clearCache` (`:312`).
- Timeout is enforced by the coroutine deadline around the async OkHttp call so a hanging DNS lookup cannot block forever; failures return an empty list.

## Connected to

- **produces:** `PvERankingEntry` with Max move, Dynamax/Gigantamax form, sprite URL, damage.
- **joins:** [max-battle-loader.md](max-battle-loader.md) (wraps it with snapshot fallback), `PokemonTypeProvider` for clean display/sprite IDs.
- **looks-like-but-is-not:** dialgadex engine ([pve-scraping-engine.md](pve-scraping-engine.md)) — different source and parser.

## If you change this

- **Hits:** `ui/types/MaxRankingScreen.kt`, `ui/MainScreen.kt:58`, loader deadlines, parser tests `MaxBattleScrapingEngineTest`/`MaxBattleScrapingEngineNetworkTest`, snapshot asset parity.
- **Does not hit:** PvP/PvE dialgadex chains, pvpoke API, or [max-battle-snapshot.md](max-battle-snapshot.md)'s generator unless the page structure itself changed.

## Surfaces

| Surface | Role |
|---|---|
| `MaxRankingScreen` via `MainScreen` (`ui/MainScreen.kt:58`) | creates and calls per selected type |
| `MaxBattleLoader` | source lambda wrapping `computeMaxByType` |

## See

- Source: `app/src/main/java/com/pokechain/data/dialgadex/MaxBattleScrapingEngine.kt`
- Rules: [data-sources.md](../../../_shared/data-sources.md)
