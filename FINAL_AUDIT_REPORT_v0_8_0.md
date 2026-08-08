# ALBAZ PRAYER ATLAS v0.8.0 — Final Audit

## Scope
Final static and numerical audit after adding automatic DE440 Web Pack loading and IndexedDB caching.

## Passed
- All JavaScript files and `sw.js` pass `node --check`.
- 106 HTML IDs inspected: no duplicates.
- 85 direct `#id` references from `app.js`: no missing HTML targets.
- All local Service Worker assets exist.
- No embedded font binaries.
- FAST regression for Baghdad, 2026-08-08, MWL: Fajr 03:47:39, Sunrise 05:20:05, Dhuhr 12:08:09, Asr 15:50:10, Maghrib 18:55:52, Isha 20:22:14 (Asia/Baghdad).
- Qibla regression from Baghdad: 199.908960 degrees; geodesic distance about 1391.8 km.

## DE440 behavior
- AUTO starts with FAST immediately.
- Adapter attempts IndexedDB cache, local web pack, local de440s, then remote Web Pack.
- SPK activation requires valid DE440 identity and Sun/Earth/EMB segments.
- Date coverage is tested before AUTO selects DE440.
- Outside coverage, AUTO remains on FAST.
- Manual full BSP loading remains available.

## Environment limitation
The build environment used for packaging has no outbound binary download access, so the remote 5.6 MB Web Pack was not downloaded into this ZIP. Runtime loading is intentionally implemented from the published GitHub raw source and has safe FAST/manual-file fallback.
