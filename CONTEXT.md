---
type: catalog
---
# PokeChainMobile — repository contract

Single-module Android app (`:app`), package `com.pokechain`. Source of truth is the code under `app/src/`; contracts and map cards cite it and never replace it.

## Layout

- `app/src/main/java/com/pokechain/data/` — factory-like layer: HTTP/WebView scrapers, parsers, caches, pure calculators. No Compose.
- `app/src/main/java/com/pokechain/ui/` — Compose screens, navigation shell (`MainScreen`), scanner overlay.
- `app/src/main/java/com/pokechain/MainActivity.kt` — single activity, hosts `MainScreen`, tracks app foreground for the overlay.
- `app/src/main/assets/` — bundled data: `locales/pokedata_{en,es}.json`, `max_battles_snapshot.json`, `showcase_data.json`.
- `app/src/test/java/com/pokechain/` — JUnit4 JVM tests mirroring `data/` and `ui/`.
- `tools/` — Python 3 offline generators (`generate_max_snapshot.py`).
- `.github/workflows/build.yml` — CI: release APK + debug artifact on push/PR/dispatch.

## Stable reference (`_shared/`)

Never restate these in contracts or cards; link them.

- [build-test.md](_shared/build-test.md) — local commands, JDK quirk, what tests exist.
- [release.md](_shared/release.md) — version bump → CI tag/APK → in-app updater.
- [data-sources.md](_shared/data-sources.md) — upstream sites, bundled assets, caches.
- [env-quirks.md](_shared/env-quirks.md) — tooling/CI failure modes seen in practice.

## Map (`map/`)

- [map/AGENTS.md](map/AGENTS.md) — how to walk the system map.
- [map/effects/CONTEXT.md](map/effects/CONTEXT.md) — "if I change X, open these cards".

## Domains (route to a contract)

| User feature | Data entry | UI entry |
|---|---|---|
| Cadena PvP / PvE / Limpiar | `data/pvpoke/`, `data/dialgadex/` | `ui/ChainScreen.kt`, `ui/pvp/`, `ui/pve/`, `ui/clean/` |
| Pokédex (Tipos) | `data/dialgadex/PokemonTypeProvider.kt`, `data/pvpoke/` | `ui/types/TypesScreen.kt` |
| Top por Tipo / Top por Max | `data/dialgadex/`, `data/pvpoke/` | `ui/types/TypeRankingScreen.kt`, `ui/types/MaxRankingScreen.kt` |
| Calculadora IV | `data/iv/` | `ui/iv/IvScreen.kt` |
| Exhibición | `data/showcase/` | `ui/showcase/ShowcaseScreen.kt` |
| Escáner en vivo | `data/scanner/` | `ui/scanner/ScannerOverlay.kt` |
| Update check | `data/version/` | `ui/MainScreen.kt` |

## Rules

- Keep the Gradle layout; Gradle, CI and tests hardcode `app/src/...` paths. Contracts live beside code as `CONTEXT.md` (Gradle ignores `.md`).
- Facts have one home: command lists in `_shared/`, folder inputs/steps in `CONTEXT.md`, per-noun behavior in `map/objects/`, per-verb steps in `map/processes/`.
- A change is done when the touched contract's check passes and `python -I _tools/links.py` passes.
