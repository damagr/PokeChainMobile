---
type: process
status: verified
consumes: [../objects/data-pipeline/iv-calculator.md, ../objects/data-pipeline/pokemon-type-provider.md]
produces: [../objects/data-pipeline/iv-calculator.md]
---
# compute-iv

From a selected Pokémon, its CP and three IVs, computes possible levels/perfection/HP, projects a target level's CP/HP and power-up costs, and formats a GO-style name.

## Input → Movement → Output

`IvScreen` resolves species base stats via `PokemonTypeProvider`, calls `IvCalculator.findLevel`, lets the user pick a matching level, projects with `calculateAtLevel` and `getPowerUpCost` (regular/shadow/Eternatus table), and renders a copyable name via `IvFormat`.

## Why this shape

One CP can match several levels, so results are a list. Power-up costs depend on starting level, shadow (+20%) and species (Eternatus own table), kept as pure lookup functions for unit tests. Max target 51.0 matches the CPM table and best-buddy cap.

## Steps

1. `IvScreen` loads species search (`ui/iv/IvScreen.kt:55-56,129`) and reads CP/IV inputs.
2. Calculate: `IvCalculator.findLevel(baseStats.atk, ..., cp, atkIv, defIv, staIv)` (`ui/iv/IvScreen.kt:163`; `IvCalculator.kt:195`).
3. Show `IvResultCard` (`IvScreen.kt:435`); user selects level; slider up to 51.0.
4. Project: `IvCalculator.calculateAtLevel` (`IvScreen.kt:470`; `IvCalculator.kt:224`).
5. Costs: `IvCalculator.getPowerUpCost(result.level, targetLevel, isShadow, dex)` (`IvScreen.kt:473`; `IvCalculator.kt:460`).
6. Copyable name: `buildGoName` (`IvScreen.kt:741`) + `IvFormat.superscript`.

## If you change this

- **Hits:** IV screen inputs/result/projection/cost card, copied name, `IvCalculatorTest`; scanner IV value uses `IvFormat` only.
- **Does not hit:** Showcase scoring, ranking/chains.

## Surfaces

| Surface | Role |
|---|---|
| `IvScreen` | input, calculate, project, copy |
| scanner overlay | shares `IvFormat` for superscript % |

## See

- Objects: [iv-calculator.md](../objects/data-pipeline/iv-calculator.md), [iv-screen.md](../objects/ui/iv-screen.md)
- Source: `app/src/main/java/com/pokechain/data/iv/IvCalculator.kt`
