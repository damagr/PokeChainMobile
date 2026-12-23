---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/HomeScreen.kt:45
---
# HomeScreen

Landing screen: app title/version, ES/EN language selector, and navigation cards for chains, Pokédex, Top por Tipo, Top por Max, IV calculator and Showcase.

## Why this shape

It is a stateless router surface: it receives `language`, `onLanguageChange` and one callback per feature from `MainScreen`, so no data logic lives here. Language selection is global and changes all descendants immediately.

## Shape

- `fun HomeScreen(language, onLanguageChange, onChainClick, onTypesClick, onTypeRankingClick, onMaxRankingClick, onIvCalcClick, onShowcaseClick)` (`:45`).
- `rememberVersionName()` (`:33`) reads `packageManager` versionName for display.
- Base language switch uses `LanguageSelector` from shared components; cards call `Strings` labels in ES/EN.

## Connected to

- **used by:** `MainScreen.kt:100-101` route `Screen.HOME`.
- **consumes:** [models-and-copy.md](../data-pipeline/models-and-copy.md) (`Strings`), [shared-components.md](shared-components.md).
- **looks-like-but-is-not:** feature logic for chains/rankings; only routes to them.

## If you change this

- **Hits:** available entry points and callback names wired in `MainScreen`; `MainScreen` route signatures if adding/removing a card.
- **Does not hit:** feature screens, engines, data sources.

## Surfaces

| Surface | Role |
|---|---|
| `MainScreen` | passes language + route callbacks |

## See

- Source: `app/src/main/java/com/pokechain/ui/HomeScreen.kt`
