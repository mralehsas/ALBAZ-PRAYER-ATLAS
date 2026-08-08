# v0.8.0 — Embedded DE440 Web

- تشغيل DE440 Web Pack تلقائيًا في الخلفية بعد بدء FAST الفوري.
- تخزين الحزمة داخل IndexedDB لتجنب إعادة التنزيل في الزيارات اللاحقة.
- وضع AUTO جديد: DE440 داخل التغطية وFAST خارجها أو عند تعذر التحميل.
- شريط تقدم وحالة تحميل/Cache داخل لوحة الدقة العلمية.
- البحث أولًا عن Web Pack محلي، ثم de440s محلي، ثم المصدر الشبكي.
- إبقاء اختيار BSP كامل من جهاز المستخدم للنطاقات الأوسع.
- تحديث PWA/Manifest/تقارير التصدير إلى v0.8.0.

# v0.7.1 — Final Audited
- Final global metadata audit.
- Repaired ambiguous capital coordinates/time zones from local city records.
- GPS timezone inference now uses nearest local city while retaining exact GPS coordinates.
- Corrected before-Fajr progress interval.
- PNG solar data now follows selected FAST/DE440 engine.
- Added Arabic 16-point Qibla direction label.
- Manifest/PWA cache/export version synchronized.

# v0.7.0 — Prayer Horizon

- Daily-first information architecture.
- Prayer Horizon solar/prayer visualization.
- Daily / Scientific view modes.
- Interactive click-to-select world map and globe.
- Globe focus controls for selected city and Mecca.
- Stronger bold/color hierarchy.
- Profile ribbon for method/asr/time-zone/engine.
- Version/cache/report metadata updated to v0.7.0.

# v0.6.1 — Corrected Maps

- Fixed undeclared `themeMode` strict-mode runtime failure.
- Restored complete initialization, prayer calculation, Qibla values, globe and world map rendering.
- Added offline `world-texture.png` and dynamic textured globe renderer.
- Added visible mini world map to the top dashboard.
- Fixed duplicate capital injection and improved city display labels.
- Added functional prayer/section color hierarchy.
- Bumped PWA cache and forced faster service-worker activation.
- Corrected exported report/JSON version metadata.

# v0.6.0
- Daylight-first professional UI.
- Day / Auto / Night theme control.
- Janna LT Bold local-family preference (font binary not bundled).
- Prayer timeline and daylight cycle indicators.
- Visual hierarchy reordered; DE440 audit moved below core daily/monthly views.
- Brighter scientific world map and globe in Day mode while preserving astronomical night shading.

# Changelog

## v0.5.0 — DE440 SPK Scientific Engine

### Fixed
- Compass initialization crash caused by `sensorHeading` lifecycle.
- High-latitude Fajr night interval.
- Selected-date live countdown logic.
- Time-zone aware progress start.
- Vincenty antipodal fallback distance.
- Missing PWA icons.

### Added
- Browser-native DAF/SPK reader.
- SPK Type 2 and Type 3 support.
- LTL-IEEE and BIG-IEEE support.
- JPL DE440/DE440s file loader.
- Actual prayer-engine routing through DE440 solar position.
- DE440 vs FAST per-prayer comparison in seconds.
- SPK coverage display.
- DUT1 input.
- DE440 subsolar point for map/globe.
- Audit and scientific source documentation.

### Retained
- 231 country entries.
- 23,454 city/location entries.
- Palestine / Jerusalem naming policy.
- WGS84 Qibla.
- Monthly schedule and CSV.
- Daily PNG, JSON and print/PDF export.
- Offline map/globe/PWA architecture.
