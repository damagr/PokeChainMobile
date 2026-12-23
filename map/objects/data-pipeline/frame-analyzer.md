---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/scanner/FrameAnalyzer.kt:35
---
# FrameAnalyzer

Analyzes screen frames from Pokémon GO: ML Kit OCR for the Pokémon page (name, CP, HP, height, weight) and pixel analysis for the three appraisal bars.

## Why this shape

The live scanner has two kinds of screens with different signals: text on the Pokémon summary and orange/pink bars on the appraisal. Text is read with ML Kit OCR; bars are measured from luminance/color tracks (`x=128..502` calibrated at 1080×2400) rather than OCR. `barsPresence` is a cheap pixel-only check used to poll without OCR cost.

## Shape

- `class FrameAnalyzer(context)` (`:35`) builds `TextRecognizer` (`:37`) and bilingual `nameToDex` map from `NameTranslator` (`:38-48`).
- Bar zone is `ZONE_TOP_REL = 0.70` .. `ZONE_BOTTOM_REL = 0.90` (widened from 0.76–0.92 because current appraisals put the first bar at y≈1803/2400); pure `groupBarBands` groups the 3 bands and `FrameAnalyzerBandsTest` covers screenshot layouts.
- `analyzeLooking(bitmap, maskRect)` OCRs the Pokémon page (`:52`); `readBars(bitmap, maskRect): Triple<Int,Int,Int>?` measures the 3 appraisal bars (`:88`); `barsPresence(bitmap, maskRect): Boolean` (`:111`).
- Bar helpers: `coveredBarRows` (`:122`), `barBands` (`:165`), color predicates (`isWarmColor` `:225`), `awaitTask` (`:229`). Warm track color is also used by labels; bars are distinguished by coverage >55% of the track.

## Connected to

- **consumes:** [scan-text-parser.md](scan-text-parser.md), [name-translator.md](name-translator.md); returns `ScanResult`.
- **used by:** [screen-scanner-service.md](screen-scanner-service.md) (`processLooking`, `processIvRead`).
- **looks-like-but-is-not:** OCR-only parsing; bar measurement is pure pixel code and does not use text.

## If you change this

- **Hits:** [live-scan.md](../../processes/live-scan.md) OCR accuracy/bar calibration (`ScanResult` fields), scanner flow stages, tests `ScanModelsTest` where state is involved.
- **Does not hit:** manual IV/Showcase screens, ranking data, update check.

## Surfaces

| Surface | Role |
|---|---|
| `ScreenScannerService` | calls per frame (throttled) |

## See

- Source: `app/src/main/java/com/pokechain/data/scanner/FrameAnalyzer.kt`
- Related: `app/src/main/java/com/pokechain/data/scanner/ScanTextParser.kt`
