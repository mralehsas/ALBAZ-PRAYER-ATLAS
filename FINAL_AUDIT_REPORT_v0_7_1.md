# ALBAZ PRAYER ATLAS v0.7.1 — Final Audit Report

## Scope
Full final audit of UI structure, JavaScript integrity, prayer engine regression, Qibla, city/country metadata, IANA time zones, map/globe assets, PWA packaging, exports and DE440 integration structure.

## Corrections applied
- 21 country-capital coordinate/time-zone records were synchronized to matching city records where the original country-level geocoder had selected an ambiguous namesake.
- GPS timezone logic corrected.
- Next-prayer progress before Fajr corrected.
- PNG report solar engine consistency corrected.
- Manifest/service worker/version metadata synchronized.
- Qibla direction text added without adding UI clutter.

## Scientific boundary
DE440 supplies the solar ephemeris when loaded. Sunrise/sunset still use the program's adopted standard horizon model (fixed solar semidiameter/refraction convention plus observer-height horizon dip), so DE440 should not be described as a guarantee of observed horizon timing to fractions of a second. Local horizon, pressure, temperature and weather can shift observed events.

## Release decision
This build is intended as the final audited web baseline before Android packaging or any future observational-refraction module. No decorative feature was added merely to increase feature count.

## Prayer-method parameter audit
- Tehran: Fajr 17.7°, Maghrib 4.5°, Isha 14° implemented as the selected method parameters.
- Jafari: Fajr 16°, Maghrib 4°, Isha 14° implemented as the selected method parameters.
- Physical sunset remains stored separately in `extras.sunset`; the prayer-grid Maghrib can therefore differ from physical sunset without corrupting daylight length or sunset labels.
