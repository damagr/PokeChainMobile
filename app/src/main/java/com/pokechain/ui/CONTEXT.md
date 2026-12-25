# ui — Compose screens and navigation

One job: present data-pipeline results, collect inputs and drive scanner/update flows as Compose screens under one `MainScreen` router.

## Inputs

- Working (this run): `app/src/main/java/com/pokechain/ui/MainScreen.kt`
- Reference (every run): `app/src/main/java/com/pokechain/data/CONTEXT.md`
- Reference (every run): `app/src/main/java/com/pokechain/data/models/Strings.kt`
- Reference (every run): `app/src/main/res/values/strings.xml`

Do NOT load: network engines or parser internals; call `data/` through its public API and open the matching [map object card](../../../../../../../map/objects/CONTEXT.md) when needed.

## Process

1. Navigation lives only in `MainScreen.kt` (`Screen` enum, `when` routes); back behavior uses `BackHandler` and `leaveTypes()` for ranking → Pokédex return.
2. Shared long-lived engines (`PvEScrapingEngine`, `MaxBattleScrapingEngine`, `PokemonTypeProvider`) are created once in `MainScreen` with `remember` and passed down where the screen signature allows; dispose the WebView engine via `DisposableEffect`.
3. UI copy goes through `Strings` (`data/models/Strings.kt`) for inline labels and `res/values*/strings.xml` for Android resources; support both `AppLanguage.ES` and `AppLanguage.EN`.
4. Scanner entry points: IV (`ui/iv/IvScreen.kt`) and Showcase (`ui/showcase/ShowcaseScreen.kt`) start it through `ui/scanner/ScannerLauncher.kt`, which explains and requests the permissions and starts `ScreenScannerService`; `ScannerOverlay` renders `ScannerState`.
5. Every screen uses `ScreenHeader` and `Scaffold(contentWindowInsets = screenInsets)`; colours come from `MaterialTheme.poke` / `headerColors`, never hardcoded.
6. After changing a screen, update its card under `map/objects/ui/` and run the build check.

## Outputs

- Composables under `ui/**/*.kt` (screens, components, theme, overlay).
- Compiled UI in the APK; no files written at runtime except update APK cache.

## Check

`./gradlew assembleDebug` exits 0; for device-only behavior (scanner overlay, update install) do a manual smoke test on a device/emulator as described in the README.
