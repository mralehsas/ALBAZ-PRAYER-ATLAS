# ALBAZ PRAYER ATLAS v0.6.0 — Audit Report

## UI
- Default theme: Daylight Professional.
- Optional modes: Day / Auto / Night.
- Janna LT Bold configured as preferred local font family with system fallbacks.
- Prayer timeline and daylight-cycle indicators added.
- Scientific DE440 comparison panel moved after primary daily/monthly views.

## Static validation
- JavaScript syntax: PASS for app.js, prayer-engine.js, spk-de440.js.
- HTML IDs: 89 unique IDs, no duplicates.
- Required v0.6 UI IDs: PASS.
- Script asset references: PASS.
- Font binaries included in package: none.

## Regression
FAST regression retained for Baghdad 2026-08-08 at elevation 0 m, MWL:
- Fajr 03:47:39
- Sunrise 05:20:05
- Dhuhr 12:08:09
- Asr 15:50:10
- Maghrib 18:55:52
- Isha 20:22:14

Qibla WGS84 regression:
- Bearing: 199.9089599°
- Distance: 1391.803 km

Polar-day regression (Tromsø): expected null sunrise/sunset where no crossing exists.

## Environment limitation
A full rendered-browser screenshot test could not be completed in the current execution environment because local browser navigation is blocked by administrator policy. Static, syntax, and numerical regression tests were completed instead.
