---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/iv/IvScreen.kt:39
---
# IvScreen

Manual IV calculator UI: pick a Pokémon, enter CP and three IVs, show matching level(s)/perfection/HP, project level up to 51 with CP/HP and power-up costs (shadow option), and build a copyable GO-style name.

## Why this shape

`findLevel` can return several levels for one CP, so there is one projection card per level; the projection slider is bounded by the CPM table max (51.0, best buddy) to avoid inverted ranges when a result is 50.5/51.0. Costs and projections call `IvCalculator` directly; the formatted name truncates species names to fit 12 chars (`buildGoName`). The live scanner is started from the same screen.

## Shape

- `IvScreen(language, typeProvider, onBack)`, with the shared `PokemonTypeProvider`: `PokemonPicker` → form → result. The header (`PokemonHero`) takes the type colour and, with a result, shows the perfection %.
- `IvCalculator.findLevel` calculates; `ProjectionCard` holds the level slider (`calculateAtLevel`), `getPowerUpCost` and the shadow cost toggle; `defaultTargetLevel` proposes the next cap (40, 50). "Editar datos" returns to the form.
- `buildGoName` makes the name copied by `CopyButton`.
- Live scanner entry: `rememberScannerLauncher(ScannerMode.IV, …)` in `ui/scanner/ScannerLauncher.kt`, shared with Showcase; it explains the overlay permission before opening Settings, then requests `MediaProjection` and starts `ScreenScannerService`.
- Teclado: `ImeAction.Next` salta PC → Ataque → Defensa → Salud; Intro en Salud (`ImeAction.Done`) ejecuta `performCalculation()` y oculta el teclado sin soltar el foco (con `clearFocus()`, el Intro de un teclado físico acababa pulsando "Atrás").

## Connected to

- **consumes:** [iv-calculator.md](../data-pipeline/iv-calculator.md), [pokemon-type-provider.md](../data-pipeline/pokemon-type-provider.md), [screen-scanner-service.md](../data-pipeline/screen-scanner-service.md).
- **used by:** `MainScreen.kt` route `Screen.IV_CALC`; `HomeScreen` calculator card.

## If you change this

- **Hits:** IV form/result/projection UI, cost display, GO name copy, live scanner launch; `IvCalculator` call sites if formulas change.
- **Does not hit:** scanner service flow internals, Showcase screen, rankings.

## Surfaces

| Surface | Role |
|---|---|
| user | manual inputs, projection slider, copy, scanner start |
| `ScreenScannerService` | launched from here |

## See

- Source: `app/src/main/java/com/pokechain/ui/iv/IvScreen.kt`
- Guide: [README.md](../../../README.md)
