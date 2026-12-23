# Environment quirks

Mined from `.tmp/learning/` session notes (gitignored scratch) and kept here only where still true against the current build files. Verify against the cited file before relying on a workaround.

## Local JDK 21

CI uses JDK 17. On local JDK 21 Gradle/Kotlin tests can fail with "Failed to exec spawn helper" or leave stuck daemons. Workaround: `GRADLE_OPTS="-Djdk.lang.Process.launchMechanism=VFORK" ./gradlew ...`; kill stuck daemon PIDs found via `ps aux | grep | awk` (avoid broad `pkill -f`). Details in [build-test.md](build-test.md).

## CI Android SDK

`android-actions/setup-android@v4` is already used in `.github/workflows/build.yml` (v3 broke when cmdline-tools 16 dropped the `tools` package — environmental, not app code). If "Set up Android SDK" fails without code changes, check that action version first. The workflow also renames `platforms/android-37.0` to `android-37` because AGP 8.7 expects that path.

## Release recovery

Orphan draft releases can hide a version from the public release list while `gh release view` still resolves it. Re-run the workflow with `gh workflow run build.yml --ref master`; it reuses the existing tag and re-uploads with `--clobber`. See [release.md](release.md).

## Editor/tool note

The `edit` tool has historically normalized `&` in tool-call payloads; for literal `&` in XML (e.g. `strings.xml`), write via Python with `chr(38)` or verify the file after editing. (Session note; only relevant if a strings.xml edit produces a resource merge error.)
