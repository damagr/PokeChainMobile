# app/src/test — JVM unit tests

One job: pin parser, calculator, loader and state-machine behavior that can run on the JVM without an Android device.

## Inputs

- Working (this run): `app/src/main/java/com/pokechain/data/CONTEXT.md`
- Working (this run): `app/src/main/assets/max_battles_snapshot.json`
- Reference (every run): `_shared/build-test.md`
- Tests: `app/src/test/java/com/pokechain/` (mirrors `data/` and `ui/` package paths)

Do NOT load: all source files; open the class under test and its existing test class.

## Process

1. Find the mirrored package under `app/src/test/java/com/pokechain/`; add a JUnit4 test class or method next to the existing one.
2. Pure logic tests call the function directly. Asset-backed tests locate `app/src/main/assets/...` relative to the working directory (see `MaxBattleLoaderTest` which checks both `src/main/assets/...` and `app/src/main/assets/...`).
3. Network tests use local HTTP servers/fakes rather than real dialgadex/dittobase/pvpoke; timeouts are tested with short deadlines (`MaxBattleScrapingEngineNetworkTest`, `MaxBattleLoaderTest`).
4. Android `Log` returns defaults thanks to `unitTests.isReturnDefaultValues = true` (`app/build.gradle.kts:64`); do not depend on `Log` side effects.

## Outputs

- Test sources and XML/HTML reports under `app/build/reports/tests/testDebugUnitTest/` (generated).

## Check

`./gradlew testDebugUnitTest` exits 0 with 0 failures; while iterating use `--tests 'com.pokechain...ClassName'`.
