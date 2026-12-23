# com.pokechain — app shell

One job: host the single Activity, start Compose and tell the scanner whether PokeChain is in the foreground.

## Inputs

- Working (this run): `app/src/main/java/com/pokechain/MainActivity.kt`
- Reference (every run): `app/src/main/java/com/pokechain/ui/CONTEXT.md`
- Reference (every run): `app/src/main/java/com/pokechain/data/CONTEXT.md`

Do NOT load: `ui/` screens or `data/` engines to do shell work; open their contracts instead.

## Process

1. `MainActivity.onCreate` calls `enableEdgeToEdge()` and `setContent { PokeChainTheme { MainScreen() } }` (`MainActivity.kt:11`).
2. `onResume`/`onPause` toggle `ScannerState.appInForeground` (`MainActivity.kt:24-34`) so `ScannerOverlay` hides while PokeChain itself is visible.
3. New features are new routes in `ui/MainScreen.kt` and new composables under `ui/`, never new activities here.

## Outputs

- App entry point linked into every debug/release APK under `app/build/outputs/apk/`.

## Check

`./gradlew assembleDebug` exits 0.
