# Schema — rules of this map

Closed set of note types for the PokeChainMobile system map. If practice and this file disagree, fix the file the same day.

## Node types

| `type:` | Lives at | Frontmatter | Body |
|---|---|---|---|
| `object` | `objects/<cluster>/<kebab-name>.md` | `type`, `cluster`, `universe`, `status`, `entity`, `title`, `description` | one-sentence identity; Why this shape; Shape; Connected to; If you change this; Surfaces; See |
| `process` | `processes/<kebab-name>.md` | `type`, `status`, `consumes`, `produces`, `title`, `description` | Input → Movement → Output; Why this shape; Steps; If you change this; Surfaces; See |

`consumes:` / `produces:` are markdown links relative to the process card pointing at object cards or source files; links must resolve.

## Clusters

- `data-pipeline` — engines, parsers, calculators, scanner logic, bundled assets/view-models.
- `ui` — Compose screens, navigation shell, overlay, shared components.

## Labels

- `universe`: `live` | `leftover` | `ghost` (see [CONTEXT.md](../CONTEXT.md)).
- `status`: `verified` (citations confirmed against current source, date noted in `entity` or body) | `stale` | `stub`.
- `entity`: owning file `path:line` (or path for multi-file cards).

## Naming and rule

- Kebab-case filenames matching `# Title` (product name in the heading when it differs from the code name).
- One home per fact: code/commands live in source and `_shared/`; cards cite, never copy. "If you change this" names first-order hits and the obvious wrong noun under Does not hit.
- Generated `_index.md` files are rebuilt with `python -I _tools/index.py <folder>` and never edited.
