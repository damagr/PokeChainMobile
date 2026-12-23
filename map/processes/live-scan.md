---
type: process
status: verified
consumes: [../objects/data-pipeline/scan-text-parser.md, ../objects/data-pipeline/frame-analyzer.md, ../objects/data-pipeline/screen-scanner-service.md, ../objects/ui/scanner-overlay.md]
produces: [../objects/ui/scanner-overlay.md]
---
# live-scan

Reads Pokémon GO from screen frames with MediaProjection, OCRs the card and measures appraisal bars, then shows/copies the result in the floating overlay chip.

## Input → Movement → Output

Permission from `IvScreen`/`ShowcaseScreen` starts `ScreenScannerService`; it captures frames via MediaProjection/ImageReader, runs `FrameAnalyzer` per flow stage (`LOOKING_POKEMON` → `POKEMON_READ` → `IV_READ`), updates `ScannerState`, and `ScannerOverlay` displays `⁹³` or `XXXX/1178` that can be copied.

## Why this shape

The user stays inside Pokémon GO, so capture + overlay run in a foreground service outside Compose. The flow is staged because OCR is needed on the Pokémon page (name/CP/HP/height/weight) while bar IVs need pixel analysis on the appraisal screen; `ScannerState` bridges service and overlay and hides the chip while PokeChain is foreground.

## Steps

1. Screen sets mode and starts projection permission flow (`ui/iv/IvScreen.kt:79,94`; `ui/showcase/ShowcaseScreen.kt:98,111-113`).
2. `ScreenScannerService.onStartCommand` (`ScreenScannerService.kt:58`) → `startForegroundInternal` (`:343`) → `setupCapture` (`:362`, MediaProjection + ImageReader).
3. Frame loop `processFrame` (`:138`) throttles and dispatches to stage handlers: `processLooking` (`:154`), `processPokemonRead` (`:197`), `processIvRead` (`:261`), `publishIvs` (`:320`).
4. `FrameAnalyzer` OCRs the summary (`FrameAnalyzer.kt:52`), reads bars (`:88`) or checks presence (`:111`); `ScanTextParser` extracts CP/HP/height/weight and species (`ScanTextParser.kt:64,96`).
5. Service updates `ScannerState`/overlay values; Showcase publishes a provisional total after confirming the card, asks for the Appraisal, then recomputes with IVs once the 3 bars are read. `ScannerOverlay` shows stage/value (`ScannerOverlay.kt:293-318`); actions `cycleForm`/`copyResult`/stop (`ScreenScannerService.kt:448,457`).
6. `MainActivity` toggles `ScannerState.appInForeground` (`MainActivity.kt:24-34`) to hide the chip inside PokeChain; `onDestroy` releases projection/resources (`ScreenScannerService.kt:476`).

## If you change this

- **Hits:** live scanner accuracy/flow, overlay chip UI/actions, Android permissions/foreground notification, `ScanModelsTest`, manual screens' scanner entry.
- **Does not hit:** manual IV/Showcase inputs (only share calculators/format), rankings, release/update.

## Surfaces

| Surface | Role |
|---|---|
| user in Pokémon GO | sees overlay, triggers copy/form/stop |
| `ScreenScannerService` | owns capture + flow |
| `ScannerOverlay` | displays state, sends actions |

## See

- Objects: [screen-scanner-service.md](../objects/data-pipeline/screen-scanner-service.md), [frame-analyzer.md](../objects/data-pipeline/frame-analyzer.md), [scanner-overlay.md](../objects/ui/scanner-overlay.md)
- Guide: [README.md](../../README.md)
