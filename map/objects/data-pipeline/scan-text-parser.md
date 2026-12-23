---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/scanner/ScanTextParser.kt:24
---
# ScanTextParser

Pure OCR text parser and scanner state: extracts CP/HP/weight/height from card lines, picks species names fuzzily, and holds the flow state (`ScannerState`) shared with the overlay.

## Why this shape

OCR output is noisy (labels fused with numbers, `O/0`, `S/5` confusions, Spanish/English labels). The parser strips size labels and matches raw lines before normalized ones, keeping units intact (`PS`, `HP`). It has no Android dependencies so `ScanTextParserTest` can pin behavior on the JVM.

## Shape

- `object ScanTextParser` (`:24`): `CardNumbers(cp, hp, heightM, weightKg)` (`:26`), `OcrLine(text, centerY)` (`:34`), `isNameCandidate(line)` (`:45`), `pickSpecies(lines, nameToDex)` (`:64`), `parse(rawLines): CardNumbers` (`:96`), `stripSizeLabels` (`:146`), `normalizeOcrLine` (`:166`).
- `ScanModels.kt`: `ScanResult` (`:12`), `ScannerMode { IV, SHOWCASE }` (`:53`), `ScanStage { LOOKING_POKEMON, POKEMON_READ, IV_READ }` (`:61`), `ScannerState` with `mode`, `stage`, `formKeys`, `formIndex`, `needsCard`, `cycleForm()`, `reset()` (`:64`).

## Connected to

- **used by:** [frame-analyzer.md](frame-analyzer.md), [screen-scanner-service.md](screen-scanner-service.md), [scanner-overlay.md](../ui/scanner-overlay.md).
- **consumes:** `nameToDex` built by `FrameAnalyzer` from `NameTranslator`.
- **looks-like-but-is-not:** `FrameAnalyzer` bar pixel analysis; this is text/state only.

## If you change this

- **Hits:** [live-scan.md](../../processes/live-scan.md), scanner chip hints/values, `ScanTextParserTest`, `ScanModelsTest`.
- **Does not hit:** manual IV or Showcase screen inputs, rankings.

## Surfaces

| Surface | Role |
|---|---|
| `FrameAnalyzer` | calls `parse`, `pickSpecies`, `isNameCandidate` |
| `ScreenScannerService` / `ScannerOverlay` | mutate and observe `ScannerState` |

## See

- Source: `app/src/main/java/com/pokechain/data/scanner/ScanTextParser.kt`, `app/src/main/java/com/pokechain/data/scanner/ScanModels.kt`
- Tests: `app/src/test/java/com/pokechain/data/scanner/ScanTextParserTest.kt`, `ScanModelsTest.kt`
