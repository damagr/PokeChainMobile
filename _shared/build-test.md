# Build and test

All commands run from the workspace root. Version of record: `app/build.gradle.kts`.

## Commands

- All JVM unit tests: `./gradlew testDebugUnitTest`
- One class: `./gradlew testDebugUnitTest --tests 'com.pokechain.data.dialgadex.MaxBattleScrapingEngineTest'`
- Compile debug APK: `./gradlew assembleDebug`
- Release APK (same task CI runs): `./gradlew assembleRelease`

## What the build is

- AGP app module, Kotlin 2 Compose, serialization, Jsoup, OkHttp, ML Kit OCR (`app/build.gradle.kts`).
- `compileSdk = 37`, `minSdk = 26`, `targetSdk = 37`, `applicationId = "com.pokechain"`; version at `app/build.gradle.kts:16-17`.
- `testOptions.unitTests.isReturnDefaultValues = true` lets `android.util.Log` no-op in JVM tests (`app/build.gradle.kts:64`).
- Tests are JUnit4, 16 classes under `app/src/test/java/com/pokechain/`; pure parsers/calculators and some network/asset-backed tests (snapshot tests read `app/src/main/assets/max_battles_snapshot.json`).
- CI does **not** run unit tests: `.github/workflows/build.yml` builds `assembleRelease` (release job) and `assembleDebug` (build job). Run tests locally before pushing.

## Local environment (JDK 21 machines)

CI uses JDK 17 (`.github/workflows/build.yml`). On a local JDK 21, Gradle/Kotlin may fail with "Failed to exec spawn helper" or hang daemons; use:

```sh
GRADLE_OPTS="-Djdk.lang.Process.launchMechanism=VFORK" ./gradlew testDebugUnitTest
```

If a daemon is stuck, find the Gradle/Kotlin daemon PID with `ps aux | grep ... | awk` and `kill -9 <pid>` (broad `pkill -f` patterns can hang). See [env-quirks.md](env-quirks.md).

## Check

Command exits 0 and the test report under `app/build/reports/tests/testDebugUnitTest/` shows 0 failures. For UI-only changes also run `./gradlew assembleDebug`.
