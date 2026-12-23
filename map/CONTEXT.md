# Map — how to walk

Read one card, then the source it cites. Never load all of `objects/` or `processes/` for one task.

## Walking

1. Start from [AGENTS.md](AGENTS.md) or the root [AGENTS.md](../AGENTS.md) for the task.
2. Open one card in `objects/<cluster>/` (a noun) or `processes/` (a verb).
3. Follow `See` / citations to the owning file and line; the code wins on any disagreement.
4. Before editing, open [effects/CONTEXT.md](effects/CONTEXT.md) for the "if you change X" routing.

## Universes

| Universe | Meaning here |
|---|---|
| `live` | In force; wired into the app/CI now. All current cards are `live`. |
| `leftover` | Still present but no longer the main path. None identified as of 2026-12-23. |
| `ghost` | Named in docs/comments but not wired. None identified as of 2026-12-23. |

## Name collisions (product ES ↔ code)

| User/product word | Code name |
|---|---|
| Cadena de búsqueda | `ChainScreen` / `SearchStringCard`; PvP, PvE and Limpiar tabs |
| Pokédex / Tipos | `TypesScreen` (type detail, PvP/PvE rankings, movesets) |
| Top por Tipo | `TypeRankingScreen` (PvE eDPS by type, global or per type) |
| Top por Max | `MaxRankingScreen` (Dynamax/Gigantamax, Combates Max) |
| Exhibición | `ShowcaseScreen`, `ShowcaseCalculator`, `ShowcaseDataProvider` |
| Valoración | In-game appraisal screen read by `FrameAnalyzer.readBars`; IV % = `IvCalculator` perfection |
| Escáner en vivo / chip | `ScreenScannerService` + `ScannerOverlay` + `ScannerState` |
| Oscuro | Shadow (`_shadow`, `isShadow`, `PvPResult.isShadow`) |
| Primigenio | `Primal` (dialgadex sends `form='Mega'`; detected by name) |
| Combates Max | Dynamax/Gigantamax Max Battles (`MaxBattle*`) |
| IVs / PC / PS | attack/defense/stamina IVs; CP; HP |

## Outside consumers (what points in from outside the tree)

- GitHub Releases API is read by `VersionChecker` inside the app (tag/version/APK must stay compatible with [release rules](../_shared/release.md)).
- `.github/workflows/build.yml` triggers on `master`, reads `app/build.gradle.kts` and the `app/` layout; renaming paths breaks CI silently.
- The update installer expects a release asset `.apk` attached to the latest non-prerelease tag.

## Checks

- Every card cites `path:line`; `status: verified` only with citations.
- `python -I _tools/links.py` reports 0 broken links/inputs.
