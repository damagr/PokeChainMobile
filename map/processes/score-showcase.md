---
type: process
status: verified
consumes: [../objects/data-pipeline/showcase-calculator.md, ../objects/data-pipeline/showcase-data-provider.md]
produces: [../objects/data-pipeline/showcase-calculator.md]
---
# score-showcase

Scores a Pokémon for PokéStop Showcases from species/form size data and entered (or OCR-read) height, weight and optional IVs.

## Input → Movement → Output

`ShowcaseScreen` resolves the selected species/form via `ShowcaseDataProvider`, passes `SpeciesSize` + height/weight/IVs to `ShowcaseCalculator.calculate`, and renders total (0–1178), tiers/badges and breakdown.

## Why this shape

Showcase score caps height and weight at species max and adds an XXL bonus above 1.5× base height; keeping data lookup and pure scoring separate lets the same provider/calculator serve manual input and the scanner's Showcase mode.

## Steps

1. `ShowcaseScreen` constructs `ShowcaseDataProvider(context)` and searches species by name/#dex.
2. Form is chosen from `getForms(dex)`; size comes from `getSize(dex, formKey)` or scanner bands for Pumpkaboo/Gourgeist.
3. Live calculation calls `ShowcaseCalculator.calculate(...)` whenever species/height/weight (and all optional IVs) are valid; no Calculate button.
4. Result card shows total, badges, tier, breakdown, ratio, capped warning and copy score.
5. Scanner path: `ScreenScannerService.showcaseTotal` uses provider measurements/forms + calculator; provisional 0-IV score on card, final score after appraisal bars.

## If you change this

- **Hits:** Showcase screen results/badges/breakdown/copy, scanner Showcase `XXXX/1178` value, `ShowcaseCalculatorTest`, `ShowcaseDataProviderTest`.
- **Does not hit:** IV calculator, rankings, chain screens.

## Surfaces

| Surface | Role |
|---|---|
| `ShowcaseScreen` | manual inputs/results |
| `ScreenScannerService` | live Showcase total |

## See

- Objects: [showcase-calculator.md](../objects/data-pipeline/showcase-calculator.md), [showcase-data-provider.md](../objects/data-pipeline/showcase-data-provider.md)
- Source: `app/src/main/java/com/pokechain/data/showcase/`
