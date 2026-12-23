---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/MainScreen.kt:37
---
# MainScreen and MainActivity

The app shell: one Activity hosting `MainScreen`, which owns the current screen route, shared data engines, language state, and the startup update check/dialog.

## Why this shape

Single-activity Compose app: navigation is a private `Screen` enum switched in one `when`, with `SaveableStateProvider` per route so returning preserves scroll/form state. Long-lived engines are created once here (`remember`) and passed down, because WebView/HTTP caches should survive tab/screen switches. `DisposableEffect` destroys the WebView engine when the activity leaves composition.

## Shape

- `MainActivity` (`MainActivity.kt:11`) sets edge-to-edge and `MainScreen()` in `PokeChainTheme`.
- `MainScreen` (`:37`): `Screen` enum (`:34`) with HOME, CHAIN, TYPES, TYPE_RANKING, MAX_RANKING, IV_CALC, SHOWCASE; state for `language`, `pokedexEntryRequest`/`pokedexCameFrom` (`:65-71`); shared `pveEngine`, `maxEngine`, `pveTypeProvider` (`:50-56`); `BackHandler` predictive-back rules (`:90`).
- Startup update check (`:75-88`) calls [version-checker.md](../data-pipeline/version-checker.md); `UpdateDialog` (`:224`), `downloadApk` (`:317`), `installApk` (`:353`).
- Routes pass callbacks to `HomeScreen`, `ChainScreen`, `TypesScreen` (`:121`), `TypeRankingScreen`, `MaxRankingScreen`, `IvScreen` (`:161`), `ShowcaseScreen` (`:169`).

## Connected to

- **owns:** navigation, shared instances, update UI, foreground hide flag in `MainActivity`.
- **consumes:** all UI screen cards; engines from [data-pipeline](../data-pipeline/pve-scraping-engine.md).
- **looks-like-but-is-not:** a navigation library; routes are hand-rolled here.

## If you change this

- **Hits:** adding a screen requires a `Screen` value + `when` branch + route callback from `HomeScreen`; engine sharing affects PvE/Type/Max screens; back behavior on ranking → Pokédex.
- **Does not hit:** internal screen logic, data engines, CI/release config.

## Surfaces

| Surface | Role |
|---|---|
| Android launcher | starts `MainActivity` |
| all screen cards | receive state/callbacks/shared engines |

## See

- Sources: `app/src/main/java/com/pokechain/ui/MainScreen.kt`, `app/src/main/java/com/pokechain/MainActivity.kt`
- Design guide: [README.md](../../../README.md)
