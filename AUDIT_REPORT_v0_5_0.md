# ALBAZ PRAYER ATLAS — Audit Report v0.4.0 → v0.5.0

## نتيجة التدقيق

تمت مراجعة بنية المشروع، JavaScript، HTML، CSS، PWA، قواعد المدن والدول، محرك الصلاة، القبلة، الخريطة، الكرة، التصدير، وطبقة DE440.

## أخطاء/نواقص v0.4.0 التي عولجت

1. **Runtime initialization bug**
   - كان `sensorHeading` يُقرأ قبل تعريفه في strict mode.
   - النتيجة المحتملة: توقف أول render.
   - الإصلاح: تعريف الحالة قبل أي render/needle calculation.

2. **DE440 لم يكن محرك صلاة فعليًا**
   - قائمة المحرك كانت موجودة لكن `prayer-engine.js` كان يستخدم FAST دائمًا.
   - الإصلاح: حقن astro engine في كل عمليات altitude crossing وsolar transit وAsr.

3. **High-latitude Fajr night definition**
   - فجر اليوم كان يعتمد طول الليل بعد مغرب اليوم نفسه.
   - الإصلاح: Fajr يستخدم previous sunset → current sunrise؛ Isha يستخدم current sunset → next sunrise.

4. **Selected-date countdown**
   - كان عداد الصلاة يقارن أوقات تاريخ مختار بالوقت الحقيقي الحالي.
   - الإصلاح: العد الحي يعمل فقط عندما يكون التاريخ المختار هو اليوم في المنطقة الزمنية المختارة.

5. **Progress midnight timezone**
   - بداية اليوم كانت مرتبطة بتوقيت المتصفح.
   - الإصلاح: استخدام `localDayBounds()` وفق IANA timezone.

6. **Qibla fallback distance**
   - fallback الكروي كان يعيد اتجاهًا لكن بلا مسافة.
   - الإصلاح: إضافة Haversine distance على كرة متوسط نصف قطرها 6371008.8 m.

7. **PWA icons**
   - Manifest بلا icons.
   - الإصلاح: 192×192 و512×512.

8. **DE440 honesty/traceability**
   - تم منع إظهار DE440 كمحرك فعال قبل تحميل ملف SPK فعلي والتحقق من بنيته.

## SPK Reader tests

### Type 2 / LTL-IEEE
Polynomial synthetic segment:
- ET 0 position = [1, 3, 4]
- velocity X = 0.002 km/s
- PASS

### Type 2 / BIG-IEEE
نفس القيم السابقة بترتيب bytes كبير النهاية:
- PASS

### Type 3
Synthetic position/velocity coefficients:
- position at ET 500 = [2, 3, 4]
- velocity = [0.002, 0.003, 0.004]
- PASS

## FAST regression — Baghdad

Input:
- 2026-08-08
- 33.3152 N, 44.3661 E
- elevation 0 m
- Asia/Baghdad
- MWL, Asr factor 1

Result:
- Fajr 03:47:39
- Sunrise 05:20:05
- Dhuhr 12:08:09
- Asr 15:50:10
- Maghrib 18:55:52
- Isha 20:22:14

هذه القيم تطابق regression baseline للنسخة السابقة عند نفس المدخلات.

## Qibla regression — Baghdad

- Bearing: 199.9089599°
- WGS84 Vincenty distance: 1,391,803.5 m
- PASS

## High-latitude regression

Stockholm, MWL, middle-of-night:
- 2026-05-20: Fajr مطابق لـ sunrise − nightBefore/2، وIsha مطابق لـ sunset + nightAfter/2.
- 2026-06-01: PASS.
- 2026-07-10: PASS.

Tromsø 2026-06-21:
- لا sunrise/sunset ضمن اليوم المدني بسبب polar day.
- المحرك يعيد null بدل اختلاق وقت فلكي غير موجود.

## Static checks

- JS syntax: PASS.
- HTML duplicate IDs: 0.
- JS selectors missing from HTML: 0.
- Missing Service Worker assets: 0.
- Manifest JSON: PASS.
- Country records: 231.
- City records: 23,454.
- Palestine present: PASS.
- Jerusalem present: PASS.
- Font binaries bundled: 0.

## ملاحظة التحقق من DE440 الرسمي

بيئة البناء تحققت من بنية القارئ بملفات SPK اصطناعية معروفة القيم ومن توافق الأهداف/المراكز مع ملخصات NAIF الرسمية. ملف JPL binary نفسه غير مضمّن داخل هذه الحزمة؛ لذلك المقارنة النهائية الرقمية DE440 ↔ JPL Horizons يجب تنفيذها بعد تحميل الملف الرسمي داخل البرنامج. واجهة المقارنة جاهزة لهذا الغرض.
