---
type: process
status: verified
consumes: []
produces: []
---
# release-apk

Turns a version bump into a tagged GitHub release with the APK attached, which the app's updater can then find.

## Input → Movement → Output

Bumped `versionName`/`versionCode` in `app/build.gradle.kts` are pushed to `master`; GitHub Actions extracts the version, runs `assembleRelease`, creates tag `v<VERSION>` if absent, creates the release and uploads the APK with `--clobber`.

## Why this shape

There is no Play Store distribution: releases are tags + attached APK, and `VersionChecker` reads the GitHub Releases API. Reusing an existing tag and `--clobber` makes re-runs recover an orphan draft.

## Steps

1. Bump `versionCode` and `versionName` in `app/build.gradle.kts:16-17`.
2. Commit + push `master` (or `gh workflow run build.yml --ref master`).
3. Workflow triggers on push/PR/dispatch (`.github/workflows/build.yml:3-8`); release job runs only when ref is not a tag (line 12), extracts `versionName` → tag (lines 24-29).
4. `./gradlew assembleRelease` (line 57) signs with `release` config; tag created/pushed if absent (lines 59-68).
5. `gh release create ... --generate-notes || true` then `gh release upload --clobber` (lines 71-76).
6. Separate `build` job (lines 79-120) builds `assembleDebug` and uploads artifact `PokeChainMobile-debug`.
7. App checks releases on start and downloads the APK from the latest non-prerelease tag; see [check-update.md](check-update.md) and [release.md](../../_shared/release.md).

## If you change this

- **Hits:** in-app updater availability/semantics, release asset names, tag format (`versionKey` parsing), APK signing/release build.
- **Does not hit:** debug UI behavior, unit tests (CI does not run them), runtime data engines.

## Surfaces

| Surface | Role |
|---|---|
| maintainer | bumps version + pushes |
| GitHub Actions | builds, tags, releases |
| app updater | reads release API/assets |

## See

- Rules: [release.md](../../_shared/release.md)
- Source: `.github/workflows/build.yml`, `app/build.gradle.kts`
