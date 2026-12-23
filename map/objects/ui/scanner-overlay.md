---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/scanner/ScannerOverlay.kt:39
---
# ScannerOverlay

System overlay chip (WindowManager `TYPE_APPLICATION_OVERLAY`) that floats over Pokémon GO: draggable, collapsible to a dot, shows scan stage/result and the action buttons (copy, form toggle, start/reset, collapse, stop).

## Why this shape

The scanner reads Pokémon GO while the user is there, so results must appear over another app. It is a plain Android `LinearLayout` view tree (not Compose) created by the service with fixed width per mode so the value + Copy + actions never resize; a collapsed dot remains tappable; the chip hides when `ScannerState.appInForeground` is true (PokeChain itself is open).

## Shape

- `class ScannerOverlay(context, language, onCopy, onStop, onTap, onReset, onStartScan, onCycleForm)` (`:39`); `WindowManager.LayoutParams` overlay at saved `ScannerState.chipX/chipY` (`:53-67`), background rounded pill (`:69-77`), value/hint column (`:80+`).
- Mode widths: IV vs SHOWCASE (`:272-273`); values = `result.showcaseTotal + "/1178"` or superscript perfection via `IvFormat` (`:293-298`); stage hints (`:302-318`); reserved button slots (`:327+`), form toggle (`:339-346`).
- All actions call callbacks wired by `ScreenScannerService` (`copyResult`, `cycleForm`, `stop`, start scan).

## Connected to

- **owned by:** [screen-scanner-service.md](../data-pipeline/screen-scanner-service.md).
- **consumes:** `ScannerState`, `ScanResult`, `ScannerMode`, `ScanStage`, `IvFormat`.
- **looks-like-but-is-not:** a Compose composable or an accessibility service; it's an overlay window managed imperatively.

## If you change this

- **Hits:** live scanner chip layout/buttons/text, permissions overlay behavior, copy/form actions.
- **Does not hit:** scanner frame analysis/service state machine, manual IV/Showcase screens.

## Surfaces

| Surface | Role |
|---|---|
| `ScreenScannerService` | creates, updates result, destroys |
| user | drag/collapse/tap/copy/cycle/stop |

## See

- Source: `app/src/main/java/com/pokechain/ui/scanner/ScannerOverlay.kt`
- Guide: [README.md](../../../README.md)
