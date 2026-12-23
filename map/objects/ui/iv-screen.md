---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/iv/IvScreen.kt:50
---
# IvScreen

Manual IV calculator UI: pick a Pokémon, enter CP and three IVs, show matching level(s)/perfection/HP, project level up to 51 with CP/HP and power-up costs (shadow option), and build a copyable GO-style name.

## Why this shape

`findLevel` can return several levels for one CP, so the result card shows the list and lets the user pick one; the projection slider is bounded by the CPM table max (51.0, best buddy) to avoid inverted ranges when a result is 50.5/51.0. Costs and projections call `IvCalculator` directly; the formatted name truncates species names to fit 12 chars (`buildGoName` line 741). The live scanner is started from the same screen.

## Shape

- `IvScreen(language, onBack?)` (`:50`); search via `PokemonTypeProvider`/`NameTranslator` (`:55-56`, `:129`); calculate `IvCalculator.findLevel` (`:163`); result card `IvResultCard` (`:435`); projection `calculateAtLevel` (`:470`), `getPowerUpCost` (`:473`); shadow cost toggle; name helper `buildGoName` (`:741`), formatters (`:718`, `:726`, `:752`).
- Live scanner entry: requests overlay permission + `MediaProjection`, sets `ScannerState.mode = ScannerMode.IV` (`:79`) and calls `ScreenScannerService.start` (`:94`).
- Copy action uses clipboard; result card has "Copy" for name.
- Teclado: `ImeAction.Next` salta PC → Ataque → Defensa → Salud; Intro en Salud (`ImeAction.Done`) ejecuta `performCalculation()` y cierra el teclado.

## Connected to

- **consumes:** [iv-calculator.md](../data-pipeline/iv-calculator.md), [pokemon-type-provider.md](../data-pipeline/pokemon-type-provider.md), [screen-scanner-service.md](../data-pipeline/screen-scanner-service.md).
- **used by:** `MainScreen.kt:161` route `Screen.IV_CALC`; `HomeScreen` calculator card.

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
