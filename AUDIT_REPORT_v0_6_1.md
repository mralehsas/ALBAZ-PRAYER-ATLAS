# ALBAZ PRAYER ATLAS v0.6.1 — Correction Audit

## Root cause found
`app.js` runs in strict mode. `themeMode` was assigned before being declared. This raised `ReferenceError: themeMode is not defined` inside `init()`. The exception occurred after the controls were partially populated but before `calculate()`, `requestAnimationFrame(animate)`, and the final map/globe calls. This matches the observed screenshot: blank Qibla metrics and an unrendered globe/map.

## Corrections
- Declared `themeMode` and globe render state explicitly.
- Added local world texture and globe fallback assets.
- Added dynamic globe raster mapping using the local world texture plus astronomical day/night shading.
- Added a mini world map to the upper dashboard and retained the full interactive atlas section.
- Fixed capital duplication logic; Baghdad now resolves to the PPLC record instead of an injected duplicate when available.
- Added display normalization for mixed-language city labels.
- Corrected remaining v0.5.0 metadata in PNG/JSON export to v0.6.1.
- PWA cache bumped to `albaz-prayer-v0.6.1`, with immediate activation helpers.

## Checks passed
- `node --check` on all JavaScript files.
- Runtime initialization harness: `INIT_OK`; Baghdad location, Qibla, sunrise and map summary populated.
- HTML ID uniqueness check.
- Service-worker asset existence check.
- No bundled font file in the distributable. The UI requests `Janna LT Bold` locally and falls back safely.
- Palestine naming policy preserved; no `Israel` label in the user-facing database files.

## Notes
The included map raster is an offline visual base generated from the same bundled world geometry; dynamic city markers, Qibla route, day/night overlay and globe rotation are still computed at runtime.
