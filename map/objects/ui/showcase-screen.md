---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/showcase/ShowcaseScreen.kt:38
---
# ShowcaseScreen (Calculadora de Exhibición)

Manual Showcase score screen: pick species/form, enter height and weight (and optional IVs), get total 0–1178, XXL/XXS badges, per-component breakdown and tier, plus copy and live-scanner entry.

## Why this shape

Species size data comes from the bundled `ShowcaseDataProvider` (per-form base/max height/weight), so the screen resolves the selected form and calls the pure `ShowcaseCalculator`. Form suffix is extracted from `speciesId` when searching (e.g. `pikachu_libre`). The same provider/scorer power the scanner's Showcase mode, keeping manual and live results consistent.

## Shape

- `ShowcaseScreen` (`ui/showcase/ShowcaseScreen.kt`): provider `ShowcaseDataProvider(context)`, species search by name/#dex via `PokemonTypeProvider`, form chips from `showcaseProvider.getForms(dex)`, base/max/XXL figures, height/weight inputs and optional IVs.
- The result is **live** (`ShowcaseCalculator.calculate` derived from inputs; no Calculate button), matching pokexperience.com/showcase. No shiny toggle. The header shows total and tier; `ShowcaseBreakdown` shows points per component, XXL/XXS, ×base ratio, and the capped warning with species maxima; `CopyButton` copies the score.
- Teclado: `ImeAction.Next` salta Altura → Peso → IV Ataque → IV Defensa → IV Salud; Intro en el último (`ImeAction.Done`) cierra el teclado (el cálculo ya es en vivo).
- Scanner launch goes through `rememberScannerLauncher(ScannerMode.SHOWCASE, …)` (`ui/scanner/ScannerLauncher.kt`); the chip shows a provisional score from the card and updates with IVs after appraisal.

## Connected to

- **consumes:** [showcase-calculator.md](../data-pipeline/showcase-calculator.md), [showcase-data-provider.md](../data-pipeline/showcase-data-provider.md), [screen-scanner-service.md](../data-pipeline/screen-scanner-service.md).
- **used by:** `MainScreen.kt` route `Screen.SHOWCASE`; `HomeScreen` card.

## If you change this

- **Hits:** manual live Showcase inputs/results/badges/copy, form picker/info card, scanner start; formula calls if calculator changes.
- **Does not hit:** IV calculator, scanner service flow internals, ranking screens.

## Surfaces

| Surface | Role |
|---|---|
| user | manual inputs, result, copy, scanner start |
| `ScreenScannerService` | launched from here |

## See

- Source: `app/src/main/java/com/pokechain/ui/showcase/ShowcaseScreen.kt`
- Guide: [README.md](../../../README.md)
