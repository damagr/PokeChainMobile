---
type: process
status: verified
consumes: []
produces: []
---
# build-and-test

Compiles the Kotlin/Compose app and runs the JVM unit tests through Gradle from the repo root.

## Input → Movement → Output

Source under `app/src/main/` and tests under `app/src/test/` are compiled by AGP/Kotlin; `testDebugUnitTest` executes JUnit4 tests on the JVM, `assembleDebug`/`assembleRelease` produce APKs.

## Why this shape

The Gradle layout is fixed: CI and tests reference `app/src/...` and asset paths relative to the workspace. Tests run locally only — CI builds APKs without running unit tests ([build-test.md](../../_shared/build-test.md)).

## Steps

1. Run from workspace root: `./gradlew testDebugUnitTest` (all tests) or `--tests 'com.pokechain...'`.
2. On JDK 21, prefix `GRADLE_OPTS="-Djdk.lang.Process.launchMechanism=VFORK"` if Kotlin daemon fails; see [env-quirks.md](../../_shared/env-quirks.md).
3. Compile UI: `./gradlew assembleDebug`; release build uses `./gradlew assembleRelease` (`app/build.gradle.kts`).
4. Unit tests configure `isReturnDefaultValues = true` (`app/build.gradle.kts:64`) and asset-backed tests read `app/src/main/assets/...`.
5. CI `.github/workflows/build.yml` runs `assembleRelease` (line 57) and `assembleDebug` (line 104) only.

## If you change this

- **Hits:** any source/test edit; test or asset query paths; CI release APK if Gradle config changes.
- **Does not hit:** CI release workflow (only if build scripts change), runtime behavior until APK is installed.

## Surfaces

| Surface | Role |
|---|---|
| developer | runs commands |
| `.github/workflows/build.yml` | runs Gradle builds |

## See

- Objects: [data contract](../../app/src/main/java/com/pokechain/data/CONTEXT.md), [ui contract](../../app/src/main/java/com/pokechain/ui/CONTEXT.md)
- Rules: [build-test.md](../../_shared/build-test.md)
- Source: `app/build.gradle.kts`, `app/src/test/CONTEXT.md`
