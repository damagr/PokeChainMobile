---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/iv/IvCalculator.kt:25
---
# IvCalculator

Pure IV/CP math: CP/HP formulas, perfection, finding levels that match an input CP, and power-up cost tables (regular, shadow +20%, Eternatus own table).

## Why this shape

The game gives only CP (and optionally HP) plus IVs; multiple levels can produce the same CP, so `findLevel` returns *all* matches. Cost tables are static game data (regular candy until level 40, XL after; shadow costs 20% more; Eternatus uses its own Pokexperto table from a fix).

## Shape

- `data class IvResult(level, cp, hp, perfection)` (`:13`).
- `object IvCalculator` (`:25`): `cpmTable` from 1.0 to 51.0 in 0.5 steps (`:32`), `allLevels` (`:137`), `calculateCp` (`:146`), `calculateHp` (`:165`), `calculatePerfection` (`:177`), `findLevel(baseAtk, baseDef, baseSta, cp, atkIv, defIv, staIv)` (`:195`), `calculateAtLevel(...)` (`:224`).
- `data class PowerUpCost(dust, candy, xlCandy)` (`:238`); `costPerPowerUp` (`:250`), `shadowCostPerPowerUp` (`:298`), `costPerPowerUpEternatus` (`:345`), `getPowerUpCost(fromLevel, toLevel, isShadow, dex)` (`:460`).
- Sibling `IvFormat.superscript` / `superscriptFromSum` (`data/iv/IvFormat.kt:6-14`) renders the superscript % name.

## Connected to

- **used by:** [iv-screen.md](../ui/iv-screen.md) (`findLevel` line 163, projection `calculateAtLevel` line 470, cost line 473), `ui/scanner/ScannerOverlay.kt` via `IvFormat`, [live-scan.md](../../processes/live-scan.md) for % display.
- **consumes:** base stats from `PokemonTypeEntry`/GameMaster.
- **looks-like-but-is-not:** showcase scoring (`ShowcaseCalculator`) which also produces a score but not CP/level.

## If you change this

- **Hits:** [compute-iv.md](../../processes/compute-iv.md), IV result/projection card, scanner IV perfection display, `IvCalculatorTest` (CP, HP, perfection, levels, regular/shadow/Eternatus costs).
- **Does not hit:** PvP/PvE rankings, Showcase score formula, Max snapshot.

## Surfaces

| Surface | Role |
|---|---|
| `IvScreen` (`ui/iv/IvScreen.kt:125,455,458`) | calculate + project + cost |
| scanner overlay (`ui/scanner/ScannerOverlay.kt:298`) | superscript perfection |

## See

- Source: `app/src/main/java/com/pokechain/data/iv/IvCalculator.kt`
- Tests: `app/src/test/java/com/pokechain/data/iv/IvCalculatorTest.kt`
