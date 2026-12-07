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

</div>
