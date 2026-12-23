# Processes — verbs that actually run

A process card states one movement end to end: inputs → steps (cited) → output. Open the card for the flow you are changing; do not load all of them.

| Process card | Movement |
|---|---|
| [build-and-test.md](build-and-test.md) | edit source → Gradle compile/tests → APK / test report |
| [release-apk.md](release-apk.md) | version bump → CI release job → tagged GitHub release with APK |
| [generate-max-snapshot.md](generate-max-snapshot.md) | Dittobase HTML → `tools/generate_max_snapshot.py` → bundled snapshot JSON |
| [fetch-pve-rankings.md](fetch-pve-rankings.md) | dialgadex page JS via WebView → PvE ranking entries / chains |
| [fetch-pvp-rankings.md](fetch-pvp-rankings.md) | pvpoke GameMaster/rankings + filters → PvP results |
| [load-max-rankings.md](load-max-rankings.md) | bundled snapshot first + background Dittobase refresh → Max top list |
| [compute-iv.md](compute-iv.md) | CP + IVs + species stats → level/perfection/HP + power-up projection/cost |
| [score-showcase.md](score-showcase.md) | height/weight (+IVs) + species size data → showcase score 0–1178 |
| [live-scan.md](live-scan.md) | MediaProjection frames → OCR/bars → ScanResult → overlay → copy |
| [check-update.md](check-update.md) | GitHub releases API vs app version → update dialog → APK download/install |

Rules for writing a card: [_meta/schema.md](../_meta/schema.md). Generated index: [_index.md](_index.md).
