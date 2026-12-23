# PokeChainMobile

Android companion app for Pokémon GO (Kotlin + Jetpack Compose). The source tree is the product; this workspace adds only routing, contracts and a change-impact map on top of it.

## Where am I

- Product guide (ES): [README.md](README.md)
- Repository rules: [CONTEXT.md](CONTEXT.md)
- Change-impact map: [map/AGENTS.md](map/AGENTS.md)

## Where things live

| Path | Holds |
|---|---|
| `app/src/main/java/com/pokechain/data/` | network, parsing, calculators, scanner engine — [contract](app/src/main/java/com/pokechain/data/CONTEXT.md) |
| `app/src/main/java/com/pokechain/ui/` | Compose screens, navigation, overlay — [contract](app/src/main/java/com/pokechain/ui/CONTEXT.md) |
| `app/src/main/java/com/pokechain/` | `MainActivity` and app entry — [contract](app/src/main/java/com/pokechain/CONTEXT.md) |
| `app/src/test/java/com/pokechain/` | JVM unit tests — [contract](app/src/test/CONTEXT.md) |
| `app/src/main/assets/` | bundled JSON: locales, Max snapshot, showcase sizes |
| `tools/` | offline generators — [contract](tools/CONTEXT.md) |
| `_shared/` | stable build, release, data-source and env rules — [index](_shared/CONTEXT.md) |
| `map/` | noun cards, process cards, change-impact index |
| `_tools/` | `links.py` checks links/inputs; `index.py` rebuilds map indexes |

## Route by task

| If the task is… | Start at | Then |
|---|---|---|
| change data loading, parsing or a calculator | [data contract](app/src/main/java/com/pokechain/data/CONTEXT.md) | [data-sources.md](_shared/data-sources.md) |
| change a screen or add a feature screen | [ui contract](app/src/main/java/com/pokechain/ui/CONTEXT.md) | [map/AGENTS.md](map/AGENTS.md) |
| add or fix a test | [test contract](app/src/test/CONTEXT.md) | [build-test.md](_shared/build-test.md) |
| build, test or cut a release | [build-test.md](_shared/build-test.md) | [release.md](_shared/release.md) |
| regenerate the bundled Max snapshot | [tools contract](tools/CONTEXT.md) | `tools/generate_max_snapshot.py` |
| ask "what else moves if I change X" | [map/AGENTS.md](map/AGENTS.md) | [effects/CONTEXT.md](map/effects/CONTEXT.md) |

## Done means

- `python -I _tools/links.py` passes.
- The check named in the touched folder's `CONTEXT.md` passes (usually `./gradlew testDebugUnitTest` or `./gradlew assembleDebug`).
