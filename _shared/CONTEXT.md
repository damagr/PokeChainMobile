# `_shared` — stable reference (factory)

Facts that change rarely and apply to every task. Load only the one file the task needs.

| File | Use when |
|---|---|
| [build-test.md](build-test.md) | running, writing or debugging tests and builds |
| [release.md](release.md) | bumping the version, cutting a release, fixing the updater |
| [data-sources.md](data-sources.md) | touching any upstream scraper, parser, bundled asset or cache |
| [env-quirks.md](env-quirks.md) | a build/CI tool fails in a way that looks environmental |

Do NOT load all four for one task. The version of record is always the code/workflow they cite; if a file here disagrees with `.github/workflows/build.yml`, `app/build.gradle.kts` or the Kotlin source, the source wins — fix this file in the same change.
