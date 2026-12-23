---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/showcase/ShowcaseData.kt:49
---
# ShowcaseDataProvider

Loads per-species/form size data from the bundled `showcase_data.json`: base height/weight, max height, derived max weight, form lookup and fuzzy size lookup.

## Why this shape

Showcase scoring needs species size limits offline; the JSON asset stores base and max height per form (`n` name, `f` forms → list of numbers). Manual forms are selected by species/form suffix, while the scanner only has height/weight measurements, so `getSizeByMeasurements` picks the nearest form's data.

## Shape

- `data class SpeciesSize(baseHeight, baseWeight, maxHeight)` (`:12`) with `maxWeight = baseWeight * (maxHeight/baseHeight + 0.5)` (`:18`).
- `class ShowcaseDataProvider private constructor(data)` (`:49`): `getSize(dex, formSuffix?)` (`:63`), `getSizeByMeasurements(dex, heightM, weightKg)` (`:85`), `getForms(dex)` (`:115`), `search(query)` (`:122`), `SpeciesFormEntry` (`:180`).
- Parsed `SpeciesSize` carries `isSizeLocked` / `isSuperSize` for dex 710/711. Measurements select Pumpkaboo/Gourgeist forms by the website's height bands (Pumpkaboo 0.3–0.4/0.4–0.5/0.5–0.6/0.6–0.8 m; Gourgeist 0.7–0.9/0.9–1.1/1.1–1.4/1.4–1.7 m) instead of nearest base size.
- Secondary constructors: Android `Context` reads `showcase_data.json` from assets (`:147-155`); `String` constructor allows JVM tests.

## Connected to

- **consumes:** `app/src/main/assets/showcase_data.json`; [name-translator.md](name-translator.md) for search/display names.
- **used by:** `ShowcaseScreen.kt:56`, `ScreenScannerService` (`data/scanner/ScreenScannerService.kt`, `showcaseProvider`), [score-showcase.md](../../processes/score-showcase.md).
- **looks-like-but-is-not:** the Max snapshot or GameMaster species stats; no CP/base stats.

## If you change this

- **Hits:** showcase form picker/inputs, scanner showcase estimates, `ShowcaseDataProviderTest`, asset format.
- **Does not hit:** IV calculator, rankings, update checker.

## Surfaces

| Surface | Role |
|---|---|
| `ShowcaseScreen` | forms/search/size lookup |
| `ScreenScannerService` | nearest form by measured height/weight |
| tests | JSON parsing without Android; size-locked bands/screenshot cases |

## See

- Source: `app/src/main/java/com/pokechain/data/showcase/ShowcaseData.kt`
- Asset: `app/src/main/assets/showcase_data.json`
- Tests: `app/src/test/java/com/pokechain/data/showcase/ShowcaseDataProviderTest.kt`
