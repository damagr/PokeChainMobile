---
type: object
cluster: data-pipeline
universe: live
status: verified
entity: app/src/main/java/com/pokechain/data/dialgadex/PokemonTypeProvider.kt:338
---
# PokemonTypeProvider

Loads the GameMaster once, exposes searchable `PokemonTypeEntry` lists, and resolves display names and sprite IDs for forms (shadow, mega, dynamax, gmax, regional).

## Why this shape

The app has no local species database; the GameMaster from pvpoke is the only species/base-stat source. One shared provider avoids re-downloading it per screen. Sprite resolution is nontrivial because PokeAPI home sprites key by numeric ID while pvpoke keys by speciesId with form suffixes.

## Shape

- `data class PokemonTypeEntry(speciesId, dex, name, types, baseStats)` (`:9`) with `isBaseForm` (`:16`), `spriteId` from override map (`:19`), `displayName(language, translator)` (`:22`) translating form suffixes.
- `class PokemonTypeProvider` (`:338`): `gameMasterResponse` (`:347`), `isLoaded` (`:349`), `ensureLoaded()` (`:351`, debounced fetch of GameMaster), `searchAll` (`:391`), `resolveSpriteHomeId` (`:435`), `resolveSpriteIdForRanking` (`:485`).
- Sprite URL helpers: PokeAPI home URL (`:600`), pokemongohub official thumbs incl. `_gmax`/`_dynamax` (`:607-615`).

## Connected to

- **consumes:** [pvpoke-api.md](pvpoke-api.md) GameMaster, [name-translator.md](name-translator.md) for localized names.
- **produces:** entries/sprites for `TypesScreen`, ranking screens, IV screen search.
- **looks-like-but-is-not:** a cache of dialgadex results; it only builds species info from pvpoke.

## If you change this

- **Hits:** Pokédex detail screen, type/global rankings sprites and names, IV calculator species search, shared `pveTypeProvider` in `MainScreen.kt:60`.
- **Does not hit:** PvE/PvP ranking extraction (engines), Max snapshot parsing, update check.

## Surfaces

| Surface | Role |
|---|---|
| `MainScreen` (`ui/MainScreen.kt:60`), passed to screens | shared instance |
| `TypesScreen`, `TypeRankingScreen`, `MaxRankingScreen`, `IvScreen` | read entries/sprites |

## See

- Source: `app/src/main/java/com/pokechain/data/dialgadex/PokemonTypeProvider.kt`
- Rules: [data-sources.md](../../../_shared/data-sources.md)
