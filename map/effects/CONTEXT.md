# Change-impact index

Start here with "I am changing X"; open only the cards for that row, then their sources. Each card's own **If you change this** lists first-order **Hits** and the obvious **Does not hit**.

| If you change… | Open these cards |
|---|---|
| dialgadex WebView scraping / PvE rankings / PvE chain | [pve-scraping-engine](../objects/data-pipeline/pve-scraping-engine.md), [chain-screens](../objects/ui/chain-screens.md), [types-screen](../objects/ui/types-screen.md), [ranking-screens](../objects/ui/ranking-screens.md), [fetch-pve-rankings](../processes/fetch-pve-rankings.md) |
| Dittobase Max HTML parsing | [max-battle-scraping-engine](../objects/data-pipeline/max-battle-scraping-engine.md), [max-battle-loader](../objects/data-pipeline/max-battle-loader.md), [load-max-rankings](../processes/load-max-rankings.md) |
| bundled Max snapshot schema or generator | [max-battle-snapshot](../objects/data-pipeline/max-battle-snapshot.md), [max-battle-loader](../objects/data-pipeline/max-battle-loader.md), [ranking-screens](../objects/ui/ranking-screens.md), [generate-max-snapshot](../processes/generate-max-snapshot.md) |
| pvpoke GameMaster/rankings fetching or filtering | [pvpoke-api](../objects/data-pipeline/pvpoke-api.md), [pvp-data-processor](../objects/data-pipeline/pvp-data-processor.md), [chain-screens](../objects/ui/chain-screens.md), [types-screen](../objects/ui/types-screen.md), [fetch-pvp-rankings](../processes/fetch-pvp-rankings.md) |
| species search, sprites, ES/EN names | [pokemon-type-provider](../objects/data-pipeline/pokemon-type-provider.md), [name-translator](../objects/data-pipeline/name-translator.md), [types-screen](../objects/ui/types-screen.md), [ranking-screens](../objects/ui/ranking-screens.md), [iv-screen](../objects/ui/iv-screen.md) |
| type effectiveness or type names/colors | [type-chart](../objects/data-pipeline/type-chart.md), [types-screen](../objects/ui/types-screen.md), [pokemon-type-provider](../objects/data-pipeline/pokemon-type-provider.md) |
| IV math, level search or power-up costs | [iv-calculator](../objects/data-pipeline/iv-calculator.md), [iv-screen](../objects/ui/iv-screen.md), [compute-iv](../processes/compute-iv.md), [scanner-overlay](../objects/ui/scanner-overlay.md) (superscript) |
| Showcase score formula or species size data | [showcase-calculator](../objects/data-pipeline/showcase-calculator.md), [showcase-data-provider](../objects/data-pipeline/showcase-data-provider.md), [showcase-screen](../objects/ui/showcase-screen.md), [score-showcase](../processes/score-showcase.md), [screen-scanner-service](../objects/data-pipeline/screen-scanner-service.md) |
| OCR parsing, scanner state or flow | [scan-text-parser](../objects/data-pipeline/scan-text-parser.md), [frame-analyzer](../objects/data-pipeline/frame-analyzer.md), [screen-scanner-service](../objects/data-pipeline/screen-scanner-service.md), [scanner-overlay](../objects/ui/scanner-overlay.md), [live-scan](../processes/live-scan.md) |
| scanner capture service or overlay chip | [screen-scanner-service](../objects/data-pipeline/screen-scanner-service.md), [scanner-overlay](../objects/ui/scanner-overlay.md), [live-scan](../processes/live-scan.md), [iv-screen](../objects/ui/iv-screen.md), [showcase-screen](../objects/ui/showcase-screen.md) |
| UI copy/labels, filters or shared components/theme | [models-and-copy](../objects/data-pipeline/models-and-copy.md), [shared-components](../objects/ui/shared-components.md), plus the touched screen card |
| navigation, shared engines or update dialog | [main-screen](../objects/ui/main-screen.md), [home-screen](../objects/ui/home-screen.md), [check-update](../processes/check-update.md) |
| update check/version comparison | [version-checker](../objects/data-pipeline/version-checker.md), [check-update](../processes/check-update.md), [main-screen](../objects/ui/main-screen.md), [release-apk](../processes/release-apk.md) |
| build, tests, CI or release | [build-and-test](../processes/build-and-test.md), [release-apk](../processes/release-apk.md), [_shared/build-test.md](../../_shared/build-test.md), [_shared/release.md](../../_shared/release.md) |

## What points in from outside the tree

- **GitHub Actions** (`.github/workflows/build.yml`) reads `app/build.gradle.kts` version fields and assumes Gradle paths `app/`, `gradlew`, `app/build/outputs/apk/release`.
- **App updater** (`VersionChecker`) expects releases at `github.com/damagr/PokeChainMobile` with semver tags and an attached `.apk`.
- **Upstream sites** (dialgadex, pvpoke, dittobase, PokeAPI, pokemongohub, GitHub API) have no contract with us; markup/schema shifts only appear through parsers/tests. See [data-sources.md](../../_shared/data-sources.md).
- **User guide** (`README.md`) documents behavior under its own names; update it when user-facing flows change.

If you change a fact here and a card disagrees, fix the card (and any row of this index) in the same change; then run `python -I _tools/links.py` and rebuild indexes with `python -I _tools/index.py map/objects/data-pipeline map/objects/ui map/processes`.
