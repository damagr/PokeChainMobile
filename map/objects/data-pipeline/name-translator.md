---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/dialgadex/NameTranslator.kt:10
---
# NameTranslator

Loads the bundled `locales/pokedata_{en,es}.json` assets and translates species and move names/IDs between English and Spanish.

## Why this shape

Upstream sources send English names and IDs (dialgadex, pvpoke, OCR); the UI supports ES/EN at runtime and the scanner must match localized names from the device. A single asset-pair loader avoids network dependencies for translation.

## Shape

- `class NameTranslator(context)` (`:10`) parses `locales/pokedata_en.json` and `pokedata_es.json` from assets (`:24-35`) for species lists, moves and special moves.
- Normalizes `-` to spaces in move keys (`:34`, `:83`) because dialgadex uses `x_scissor` while JSON has `X-Scissor`.
- `getName(dex, language)` (`:58`), `getAllNames(language)` (`:70`) returns `(dex, name)` pairs, `getMoveName(moveIdOrName, language)` (`:82`).
- Missing/corrupt assets fall back to empty lists/maps (try/catch in `loadJson`).

## Connected to

- **consumes:** `app/src/main/assets/locales/pokedata_en.json`, `pokedata_es.json`, `AppLanguage` ([models-and-copy.md](models-and-copy.md)).
- **used by:** [pokemon-type-provider.md](pokemon-type-provider.md), [frame-analyzer.md](frame-analyzer.md) (OCR name→dex map), chain/type/IV screens.
- **looks-like-but-is-not:** `Strings` in `models/Strings.kt` (UI strings, not species/move data).

## If you change this

- **Hits:** `TypesScreen`, `ChainScreen` and ranking displays, `FrameAnalyzer` OCR name matching, scanner.
- **Does not hit:** GameMaster fetching or ranking maths; does not require network.

## Surfaces

| Surface | Role |
|---|---|
| `FrameAnalyzer` (`data/scanner/FrameAnalyzer.kt:38`) | builds bilingual name→dex map |
| UI screens (`ui/pvp`, `ui/pve`, `ui/types`, `ui/iv`, `ui/showcase`) | display names |

## See

- Source: `app/src/main/java/com/pokechain/data/dialgadex/NameTranslator.kt`
- Assets: `app/src/main/assets/locales/pokedata_en.json`, `app/src/main/assets/locales/pokedata_es.json`
