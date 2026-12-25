---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/version/VersionChecker.kt:28
---
# VersionChecker

Queries GitHub Releases for `Damagr/PokeChainMobile`, compares semantic tags with the installed version and returns an update result with APK URL/notes.

## Why this shape

The app is distributed via GitHub Releases, not the Play Store, so it self-checks on start. Prereleases and drafts must not be offered; ordering is semantic (`versionKey`), not lexicographic; network failures return an `Error` instead of throwing.

## Shape

- Serializable `GitHubRelease(tagName, name, htmlUrl, body, prerelease, assets)` (`:13`), `GitHubReleaseAsset` (`:23`).
- `class VersionChecker` (`:28`): OkHttp 10 s connect/read; `checkForUpdate(currentVersion, repoOwner = "damagr", repoName = "PokeChainMobile")` (`:37`) GETs `https://api.github.com/repos/.../releases` (`:40`), picks `selectLatest`, compares `compareVersions` (`:84`), locates `.apk` asset (`:65`).
- Helpers: `versionKey` (`:102`) parses `vMAJOR.MINOR.PATCH`; `selectLatest` (`:114`) filters prereleases and picks highest key; `sealed interface VersionCheckResult` (`:119`) has `UpdateAvailable`, `UpToDate`, `Error`.

## Connected to

- **used by:** [check-update.md](../../processes/check-update.md), `ui/MainScreen.kt:82-92` (on start).
- **depends on:** GitHub release tags/APKs produced by [release-apk.md](../../processes/release-apk.md).
- **looks-like-but-is-not:** CI workflow logic; this only reads releases.

## If you change this

- **Hits:** update dialog availability/semantics, update download URL, `VersionCheckerTest`.
- **Does not hit:** CI release creation (`.github/workflows/build.yml`), in-app data sources, scanner.

## Surfaces

| Surface | Role |
|---|---|
| `MainScreen` (`ui/MainScreen.kt:82`) | calls on startup, shows dialog |
| `VersionCheckerTest` | version comparison/selection |

## See

- Source: `app/src/main/java/com/pokechain/data/version/VersionChecker.kt`
- Rules: [release.md](../../../_shared/release.md)
