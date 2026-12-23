---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/showcase/ShowcaseCalculator.kt:12
---
# ShowcaseCalculator

Stateless PokéStop Showcase scoring: 800 height + 150 weight + 50 IVs + 178 XXL bonus (capped values, rounded to 1178 max).

## Why this shape

The formula matches PokeXperience's community-verified calculator and depends only on a species' `SpeciesSize` and the entered height/weight/IVs, so it is a pure object callable from UI, scanner service and tests. Values are clamped to species max (height cap, `maxWeight = baseWeight * (maxHeight/baseHeight + 0.5)` in [showcase-data-provider.md](showcase-data-provider.md)).

## Shape

- `object ShowcaseCalculator` (`:12`); `calculate(size, inputHeight, inputWeight, atkIv?, defIv?, hpIv?): ShowcaseResult` (`:24-60`).
- Same rules as pokexperience.com/showcase: height `800 * cappedHeight / maxHeight`, weight `150 * cappedWeight / maxWeight`, IVs `50 * sum/45` only when all three present.
- XXL is `heightRatio >= 1.5` for normal species; for `size.isSizeLocked` (Pumpkaboo/Gourgeist, dex 710/711) only `isSuperSize` is XXL (+178), `isXXS` is false, and `capped` ignores weight above max. Total rounded.
- Returns `ShowcaseResult` with points, flags `isXXL`/`isXXS`, `ratio`, `capped`, limits and `total` (`ShowcaseData.kt:24-37`).

## Connected to

- **consumes:** `SpeciesSize` + `ShowcaseResult` from [showcase-data-provider.md](showcase-data-provider.md).
- **used by:** [showcase-screen.md](../ui/showcase-screen.md) (`ShowcaseScreen.kt:162`), `ScreenScannerService.showcaseTotal` (`data/scanner/ScreenScannerService.kt:426`).
- **looks-like-but-is-not:** IV perfection calculator; does not compute CP or power-up costs.

## If you change this

- **Hits:** [score-showcase.md](../../processes/score-showcase.md), `ShowcaseScreen` live result/badges/tier, live scanner provisional and final `XXXX/1178`, `ShowcaseCalculatorTest` (size-locked cases).
- **Does not hit:** IV calculator, PvP/PvE rankings, Max snapshot.

## Surfaces

| Surface | Role |
|---|---|
| `ShowcaseScreen` | manual calculator form/result |
| `ScreenScannerService` | mode `SHOWCASE` live total |
| tests | pure JVM assertions |

## See

- Source: `app/src/main/java/com/pokechain/data/showcase/ShowcaseCalculator.kt`
- Tests: `app/src/test/java/com/pokechain/data/showcase/ShowcaseCalculatorTest.kt`
