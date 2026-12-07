<div dir="rtl" align="right">

# سجل مصادر وتراخيص التلاوات الصوتية في سَكينة (`Audio Provenance & Licensing`)

توضّح هذه الوثيقة بدقة **مصدر ورخصة كل مجموعة صوتية** متاحة في تطبيق سَكينة دون تعميم، تفادياً لنسبة رخصة `CC0` إلى تسجيلات لا تحملها.

---

## المجموعة الأولى: تلاوات المصحف الكامل (`114` سورة) — **ليست `CC0`**

تُبث أو تُنزَّل السور الكاملة في التطبيق عبر خادم `Al Quran Cloud / Islamic Network CDN` بصيغة `MP3` (`128 kbps`):

| القارئ | معرّف النسخة (`editionId`) | الرواية / النمط | رابط المصدر النمطي | الحالة الترخيصية الفعلية |
| :--- | :--- | :--- | :--- | :--- |
| **مشاري راشد العفاسي** | `ar.alafasy` | مرتّل · حفص عن عاصم | `https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/{1..114}.mp3` | **ليست `CC0`** — متاحة عبر واجهة `Islamic Network` المجانية للاستماع الشخصي غير التجاري دون إقرار `CC0` صريح من القارئ أو الجهة المنتجة. |
| **عبد الباسط عبد الصمد** | `ar.abdulbasitmurattal` | مرتّل · حفص عن عاصم | `https://cdn.islamic.network/quran/audio-surah/128/ar.abdulbasitmurattal/{1..114}.mp3` | **ليست `CC0`** — بثّ مجاني عبر `Islamic Network CDN`؛ تجب مراجعة حقوق البث وإعادة التوزيع قبل أي نشر تجاري أو على `Google Play`. |
| **عبد الله بصفر** | `ar.abdullahbasfar` | مرتّل · حفص عن عاصم | `https://cdn.islamic.network/quran/audio-surah/128/ar.abdullahbasfar/{1..114}.mp3` | **ليست `CC0`** — بثّ مجاني عبر `Islamic Network CDN` للاستماع الشخصي؛ غير مكرّسة للملكية العامة `CC0`. |

> **ملاحظة امتثال قبل النشر على المتاجر**: لا يضمّن التطبيق هذه الملفات الصوتية داخل حزمة `APK/AAB`، بل يجلبها عند طلب المستخدم من `cdn.islamic.network`. ومع ذلك ينبغي مراجعة شروط استخدام `Islamic Network` وحقوق التسجيلات الأصلية قبل النشر الرسمي على `Google Play`.

---

## المجموعة الثانية: مختارات ويكيميديا كومنز (`5` تسجيلات مدمجة الفهرس في `sakinah_library_v2.json`)

تحمل هذه التسجيلات المختارة رخصاً متباينة (`CC0 1.0` و`CC BY 4.0` و`CC BY-SA 4.0`)، ويُعرض اسم الناشر والرخصة الفعلية على كل بطاقة داخل التطبيق:

| المقطع | القارئ كما ورد في صفحة المصدر | الناشر على ويكيميديا | الرخصة الفعلية المعلنة في صفحة الملف | صفحة المصدر الأصلية |
| :--- | :--- | :--- | :--- | :--- |
| **سورة الفاتحة** | غير محدد في صفحة الملف | `Ibrahimmusa4` | **`CC0 1.0`** | [AlFātihatulKitāb.ogg](https://commons.wikimedia.org/wiki/File:AlF%C4%81tihatulKit%C4%81b.ogg) |
| **سورة الفاتحة (بأسلوب قراءة حمزة الكوفي)** | أسلوب حمزة الكوفي بحسب وصف الملف | `PeaceSeekers` | **`CC0 1.0`** | [Al_Fatiha_in_Hamzah_al-Kufi_qiraat_style_or_harf.ogg](https://commons.wikimedia.org/wiki/File:Al_Fatiha_in_Hamzah_al-Kufi_qiraat_style_or_harf.ogg) |
| **آية الكرسي (البقرة ٢٥٥)** | **الشيخ سعود الشريم** | `StroveAnimations` | **`CC0 1.0`** *(مرفوع من طرف ثالث — يُنصح بالتحقق من حقوق التسجيل الأصلي قبل النشر التجاري)* | [Ayatul_Kursi-_Saud_Al-Shuraim.wav](https://commons.wikimedia.org/wiki/File:Ayatul_Kursi-_Saud_Al-Shuraim.wav) |
| **آية الكرسي (البقرة ٢٥٥)** | **الشيخ ماهر المعيقلي** | `Science&Vérité` | **`CC BY-SA 4.0`** *(تتطلب الإسناد والمشاركة بالمثل — **ليست `CC0`**)* | [Verset_du_Trône,_par_Maher_Al_Meaqly.ogg](https://commons.wikimedia.org/wiki/File:Verset_du_Tr%C3%B4ne,_par_Maher_Al_Meaqly.ogg) |
| **سورة البقرة — الآية ٢٥٦** | **الشيخ عبد الرحمن السديس** | `Fauzan` | **`CC BY 4.0`** *(تتطلب الإسناد الصريح — **ليست `CC0`**)* | [AbdurRahman_Al_Sudais_002.256.wav](https://commons.wikimedia.org/wiki/File:AbdurRahman_Al_Sudais_002.256.wav) |

---

## قواعد التحقق الفني للتنزيل الصوتي

- يقتصر تنزيل الصوتيات وتشغيلها على النطاقات المسموحة (`cdn.islamic.network`, `upload.wikimedia.org`).
- يتحقق `SakinahDownloadManager` من حالة `HTTP 200`، ونوع `MIME` الصوتي (`audio/*` أو `application/ogg`)، وحجم أدنى `1 KB`، ويولّد أسماء ملفات محلية قصيرة عبر `SHA-256` لتفادي أخطاء أسماء الملفات الطويلة في نظام أندرويد.

</div>
