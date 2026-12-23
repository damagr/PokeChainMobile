---
type: process
status: verified
consumes: [../objects/data-pipeline/version-checker.md]
produces: []
---
# check-update

Checks GitHub Releases against the installed version at startup and offers to download/install a newer APK.

## Input → Movement → Output

`MainScreen` calls `VersionChecker.checkForUpdate(versionName)`; the checker fetches GitHub releases, picks the latest non-prerelease by semantic version, compares to current, and returns `UpdateAvailable` with notes/APK URL or `UpToDate`/`Error`; the dialog downloads and launches the APK installer.

## Why this shape

Distribution is via GitHub Releases, so the app self-updates outside any store. The check is fire-and-forget on start: network errors are swallowed into `VersionCheckResult.Error`, never blocking the UI; the dialog is only shown on a newer version.

## Steps

1. `MainScreen` LaunchedEffect gets `versionName` (`HomeScreen.kt:33`) and calls `VersionChecker().checkForUpdate(versionName)` (`ui/MainScreen.kt:75-88`).
2. `VersionChecker` GETs `https://api.github.com/repos/damagr/PokeChainMobile/releases` (`VersionChecker.kt:37-52`), selects latest via `selectLatest`/`versionKey` (`:102-118`), compares versions (`:84`), finds `.apk` asset URL (`:65`).
3. On `UpdateAvailable`, `showUpdateDialog = true` and `UpdateDialog` (`ui/MainScreen.kt:224`) shows notes/release link.
4. Download uses `downloadApk(url, context, onProgress)` (`ui/MainScreen.kt:317`) with progress; install uses `installApk(context, file)` (`:353`).
5. Updater depends on the release tag/version/asset contract in [release-apk.md](release-apk.md).

## If you change this

- **Hits:** update prompt on every launch, APK download/install flow, `VersionCheckerTest`.
- **Does not hit:** CI release creation unless release/version format changes, data sources, scanner.

## Surfaces

| Surface | Role |
|---|---|
| `MainScreen` | triggers check, shows update dialog |
| user | accepts download/install |

## See

- Objects: [version-checker.md](../objects/data-pipeline/version-checker.md), [main-screen.md](../objects/ui/main-screen.md)
- Rules: [release.md](../../_shared/release.md)
