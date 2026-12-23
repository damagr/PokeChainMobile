# Release and update flow

Version of record: `app/build.gradle.kts` (`versionCode`, `versionName`), `.github/workflows/build.yml`, and `app/src/main/java/com/pokechain/data/version/VersionChecker.kt`.

## Cut a release

1. Bump `versionCode` (integer, +1) and `versionName` (semver like `1.11.24`) in `app/build.gradle.kts:16-17`.
2. Commit and push to `master` (or run `gh workflow run build.yml --ref master`).
3. CI `.github/workflows/build.yml`:
   - extracts `versionName` and forms tag `v<VERSION>` (workflow lines 24-29);
   - runs `./gradlew assembleRelease` (line 57) with signing config `release` from `app/build.gradle.kts`;
   - creates/pushes the git tag if missing (lines 59-68);
   - creates the GitHub release and uploads the APK with `--clobber` (lines 71-76).
   - A second `build` job builds `assembleDebug` and uploads it as artifact `PokeChainMobile-debug` (lines 79-120).
4. Verify the release and APK are actually public: `gh release view v<VERSION>` and check the release list, not only a single tag.

## Release hygiene (observed)

- A release can exist as an orphan draft from older runs and be missing from the public list even though `gh release view` finds it. Re-run `gh workflow run build.yml --ref master`: it reuses the existing tag and re-uploads the APK with `--clobber`. See [env-quirks.md](env-quirks.md).

## In-app updater

- On app start `MainScreen` calls `VersionChecker.checkForUpdate(versionName)` (`ui/MainScreen.kt:77-88`), which reads `https://api.github.com/repos/damagr/PokeChainMobile/releases` (`VersionChecker.kt:40`) and selects the newest non-prerelease release by semantic tag (`VersionChecker.kt:102-118`).
- If newer, `UpdateDialog` downloads the APK (`ui/MainScreen.kt:317`) and launches the installer (`ui/MainScreen.kt:353`). This is why the release tag/version and attached APK matter even outside the Play Store.

## Check

- `./gradlew testDebugUnitTest --tests 'com.pokechain.data.version.VersionCheckerTest'` passes.
- After a release: `gh release view v<VERSION>` shows the APK asset; the release is listed publicly.
