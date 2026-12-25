---
type: object
cluster: ui
universe: live
status: verified
entity: app/src/main/java/com/pokechain/ui/HomeScreen.kt:50
---
# HomeScreen

Landing screen: search field that opens the Pokédex, chain card, and the Rankings and Calculators groups. Language and version live in the settings sheet.

## Why this shape

It is a stateless router surface: it receives `language`, `onLanguageChange` and one callback per feature from `MainScreen`, so no data logic lives here. Language selection is global and changes all descendants immediately.

## Shape

- `fun HomeScreen(language, onLanguageChange, onChainClick, onTypesClick, onTypeRankingClick, onMaxRankingClick, onIvCalcClick, onShowcaseClick)`.
- `SettingsSheet`: `LanguageSelector` and `rememberVersionName()` (reads `packageManager`).

## Connected to

- **used by:** `MainScreen.kt` route `Screen.HOME`.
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
