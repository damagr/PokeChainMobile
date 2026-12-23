---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/scanner/ScreenScannerService.kt:41
---
# ScreenScannerService

Foreground `MediaProjection` service: captures frames, drives the scanner stages (looking → Pokémon read → appraisal read), updates the floating chip and copies the result.

## Why this shape

Reading Pokémon GO while PokeChain is backgrounded needs a foreground service with screen capture permission and a system overlay. The service owns projection lifecycle, throttles frame processing, resets on Pokémon/form changes, and decides the value shown for each `ScannerMode` (IV `⁹³` or SHOWCASE `XXXX/1178`).

## Shape

- `class ScreenScannerService : Service()` (`:41`); `onStartCommand` (`:58`), `startForegroundInternal` (`:343`), `setupCapture` (`:362`), `onDestroy` (`:476`), companion `start(context, resultCode, data)` (`:525`).
- Flow: `processFrame` (`:138`) → `processLooking` (`:154`) → `processPokemonRead` (`:197`) → `processIvRead` (`:261`) → `publishIvs` (`:320`). OCR only runs in `processLooking`/dims rescue; waits for the user's ▶ and stops reading once data is confirmed.
- Showcase: after confirming the card it publishes a provisional total with 0 IVs, then asks to open the Appraisal; once 3 bars are confirmed `publishIvs` recomputes with IVs. Dims rescue in `processPokemonRead` also recalculates the provisional total.
- Actions: `resetFlow` (`:125`), `updateFormsForDex` (`:132`), `showcaseTotal` (`:426`), `cycleForm` (`:448`), `copyResult` (`:457`), `openApp` (`:470`).
- Uses `FrameAnalyzer`, `ShowcaseDataProvider`, `ScannerState`, and `ScannerOverlay`; downscaled frames via `Image.toBitmapDownscaled` (`:489`).

## Connected to

- **owns:** [live-scan.md](../../processes/live-scan.md) runtime loop; controls [scanner-overlay.md](../ui/scanner-overlay.md).
- **consumes:** [frame-analyzer.md](frame-analyzer.md), [scan-text-parser.md](scan-text-parser.md), [showcase-data-provider.md](showcase-data-provider.md), `IvFormat`.
- **starts from:** `IvScreen.kt:94`, `ShowcaseScreen.kt:113`.

## If you change this

- **Hits:** scanner flow/hints, overlay actions/buttons, permissions and Android foreground notifications, `ScannerState`.
- **Does not hit:** manual IV/Showcase calculations (they share calculator/data but not the service), rankings, release flow.

## Surfaces

| Surface | Role |
|---|---|
| `IvScreen` / `ShowcaseScreen` | request projection and `start(...)` |
| `ScannerOverlay` | observes state, triggers copy/form/stop |
| `MainActivity` | foreground flag hides the overlay inside PokeChain |

## See

- Source: `app/src/main/java/com/pokechain/data/scanner/ScreenScannerService.kt`
- Related: `app/src/main/java/com/pokechain/data/scanner/ScanModels.kt`
