<div dir="rtl" align="right">

# الدروس المستفادة (`Lessons_Learned.md`) — مشروع سَكينة

---

## ١. تجنب Smart-Cast للخصائص القابلة للـ Null عبر الوحدات في Kotlin
- **الخطأ / الوقاية (`Mistake / Prevention`)**: فحص خاصية قابلة للـ `null` على كائن قادم من وحدة أخرى مثل `task?.error` ثم تمرير `task.error` مباشرة يفشل في التجميع بـ Kotlin عبر حدود الوحدات.
- **السبب الجذري (`Root Cause`)**: مترجم Kotlin لا يسمح بالـ smart-cast للخصائص العامة القادمة من Module خارجي لاحتمال اختلاف التنفيذ.
- **بروتوكول الوقاية (`Future Prevention Protocol`)**: انسخ دائماً الخاصية إلى متغير محلي `val taskError = task?.error` قبل التحقق منها واستخدامها.

## ٢. التحقق من دعم `libraqm` قبل رسم نصوص عربية بـ Pillow
- **الخطأ / الوقاية (`Mistake / Prevention`)**: مكتبة `Pillow` على Windows قد تعمل بدون `libraqm` (`features.check('raqm') == False`)، مما يجعل النص العربي يظهر مقطّعاً ومعكوساً في الصور المولّدة.
- **السبب الجذري (`Root Cause`)**: غياب محرك تشكيل الحروف `HarfBuzz / FriBidi` في نسخة Pillow المثبتة على Windows.
- **بروتوكول الوقاية (`Future Prevention Protocol`)**: تحقق دائماً من `PIL.features.check('raqm')` قبل توليد اللافتات، واعتمد النصوص الإنجليزية المصممة مع الشعار الرسمي عند غياب `libraqm`، مع فحص بصري إلزامي عبر وكيل فرعي للقراءة فقط (`research` subagent) قبل النشر.

## ٣. تنظيف الملفات الجزئية واستخدام أسماء قصيرة للتلاوات
- **الخطأ / الوقاية (`Mistake / Prevention`)**: روابط `Wikimedia Commons` الطويلة كانت تسبب `ENAMETOOLONG` وبقاء ملفات `.part` تالفة عند إعادة التنزيل.
- **السبب الجذري (`Root Cause`)**: حدود طول المسار في أنظمة ملفات Android وعدم مسح الملف المؤقت قبل إعادة المحاولة.
- **بروتوكول الوقاية (`Future Prevention Protocol`)**: توليد اسم حتمي قصير بـ `SHA-256` (`recitation_<20hex>.<ext>`) وحذف `.part` والملف القديم والتحقق من `HTTP 200` + `MIME` + حجم الملف + صلاحية `JSON` قبل حفظ السجل في `Room`.

## ٤. الدقة الصارمة في ادعاءات الخصوصية والتراخيص والتوثيق وروابط `Markdown`
- **الخطأ / التصحيح (`Mistake`)**: إطلاق عبارات عامة غير دقيقة مثل `تلاوات CC0` على مجموعات تشمل `CC BY` و`CC BY-SA` و`cdn.islamic.network`، أو `Zero Tracking` دون توضيح رؤية الخوادم الخارجية (`shamela.ws`) لعنوان `IP` والصفحة، أو `محقّقة حياً ومختبرة آلياً` مع أن اختبارات `CI` تعمل دون شبكة، أو عنونة قسم أثري بـ «أهل السنة والجماعة»، أو استخدام روابط داخلية بتشكيل عربي على `GitHub`.
- **السبب الجذري (`Root Cause`)**: التعميم التسويقي في ملفات `README` والواجهة دون مطابقة حرفية لكل سطر في `docs/audio-sources.md` و`AndroidManifest.xml` و`SakinahSecurityUnitTest.kt`.
- **بروتوكول الوقاية (`Future Prevention Protocol`)**:
  1. قبل كتابة أي شارة أو سطر في `README` / `SECURITY.md` / الواجهة، طابق كل ادعاء مع مصدر الحقيقة في الكود (`AndroidManifest.xml`, `sakinah_library_v2.json`, اختبارات `JUnit`, ومصادر `API`).
  2. افصل دائماً بين «لا تتبع من التطبيق» وبين «رؤية الخوادم الخارجية لعنوان `IP`»، وبين «إسناد المصدر» و«المطابقة النصية المطلقة».
  3. استخدم دائماً `<a id="ascii-slug"></a>` للروابط الداخلية في ملفات `Markdown` العربية على `GitHub` تفادياً لاختلاف معالجة التشكيل والشدّة.

## ٥. التحقق من تحويلات `OkHttp` و`ProGuard` لكلاسات `@Serializable` خارج `core.model` واختبارات `CI`
- **الخطأ / التصحيح (`Mistake`)**: (1) فحص الرابط قبل إرسال الطلب في `OkHttp` دون `NetworkInterceptor` يترك تحويلات `301/302` مفتوحة لتجاوز القائمة البيضاء؛ (2) وضع كلاس `@Serializable` مثل `SakinahBackupSnapshot` داخل حزمة `com.app.sakinah` دون قاعدة `-keep` في `proguard-rules.pro` يعرّض نسخة الإصدار للتعطل تحت `R8`؛ (3) إضافة اختبارات وحدة جديدة في `:core:ui` دون إدراجها في `.github/workflows/ci.yml` يتركها غير منفّذة في `CI`.
- **السبب الجذري (`Root Cause`)**: الافتراض بأن الفحص المسبق للرابط وقواعد `ProGuard` المحدودة بحزمة واحدة كافية دون مراجعة دورية شاملة مع نمو الوحدات.
- **بروتوكول الوقاية (`Future Prevention Protocol`)**:
  1. أنشئ جميع عملاء الشبكة عبر `SakinahTrustedHttp.newClient(...)` حصراً لضمان فحص كل قفزة شبكة ومنع خفض `HTTPS -> HTTP`.
  2. عند إضافة أي كلاس `@Serializable` خارج `com.app.sakinah.core.model`، أضف قواعده فوراً في `app/proguard-rules.pro`.
  3. عند إضافة اختبارات لأي وحدة `Gradle` جديدة، تأكد من إدراج مهمة اختبارها في `.github/workflows/ci.yml`.

</div>
