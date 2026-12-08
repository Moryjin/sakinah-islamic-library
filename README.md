<div dir="rtl" align="right">

<p align="center">
  <img src="website/assets/icon.png" alt="شعار سَكينة v4.0.0 — الزجاج السائل المزدوج" width="112" height="112" />
</p>

<h1 align="center">سَكينة — المكتبة الإسلامية الرقمية (<code>Sakinah v4.0.0</code>)</h1>

<p align="center">
  <strong>إصدار «الزجاج السائل المزدوج v4.0» · زجاج سائل مظلم ونهاري (<code>Apple Liquid Glass</code>) · صفر ذكاء اصطناعي (<code>0% AI</code>) · توقيع رسمي دائم <code>RSA-2048</code> · دعم التابليت بشريط جانبي · أنيميشن نوابض فيزيائي · القبة الفلكية · مسبحة <code>60fps</code> · قارئ داخلي لـ 48 كتاباً من الشاملة</strong>
</p>

<p align="center">
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest"><img src="https://img.shields.io/badge/Download_APK-v4.0.0-105455?style=for-the-badge&logo=android&logoColor=white" alt="Download APK v4.0.0" /></a>
  <a href="https://moryjin.github.io/sakinah-islamic-library/"><img src="https://img.shields.io/badge/Website-Liquid_Glass_Live-9C6418?style=for-the-badge&logo=githubpages&logoColor=white" alt="Live Showcase" /></a>
  <a href="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/Moryjin/sakinah-islamic-library/ci.yml?branch=main&style=for-the-badge&label=Kotlin%20CI&color=1B6652" alt="CI Status" /></a>
  <img src="https://img.shields.io/badge/Zero_AI-100%25_Authentic-22C55E?style=for-the-badge" alt="Zero AI" />
  <img src="https://img.shields.io/badge/Signing-Official_RSA--2048-E8B04A?style=for-the-badge" alt="Official Permanent Signing" />
  <img src="https://img.shields.io/badge/Sources-48_Shamela_%2B_1_BinBaz-174E4F?style=for-the-badge" alt="48 Shamela + 1 BinBaz" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-0B1114?style=for-the-badge" alt="MIT License" /></a>
</p>

<p align="center">
  <strong>العربية</strong> ·
  <a href="README_EN.md">English</a> ·
  <a href="https://moryjin.github.io/sakinah-islamic-library/">الموقع التفاعلي المباشر</a> ·
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest">تحميل APK &amp; Play AAB (v4.0.0 موقّع رسمياً)</a> ·
  <a href="#gallery">المعرض البصري</a> ·
  <a href="#offline-matrix">العمل دون إنترنت</a> ·
  <a href="#madhabs">الفهرس (48+1)</a> ·
  <a href="#privacy-audit">الخصوصية والتوثيق</a>
</p>

<p align="center">
  <img src="docs/images/sakinah-v4-showcase.png" alt="سَكينة الإصدار v4.0.0 — لقطات حقيقية لوضعي الزجاج السائل المظلم والنهاري والتابلت" width="100%" />
</p>

<p align="center">
  <img src="docs/images/divider-andalusian.svg" alt="" width="100%" />
</p>

> [!IMPORTANT]
> **العهد العلمي والبرمجي — «لا سند، لا نص» (`No Source, No Text`) وحدوده الصريحة**
> - محرّك [`SakinahSecurityPolicy`](core/security/src/main/kotlin/com/app/sakinah/core/security/SakinahSecurityPolicy.kt) يمنع برمجياً عرض أي مادة دينية دون بطاقة إسناد مكتملة (`CitationProofCard`) ورابط `HTTPS` ينتمي حصراً إلى قائمة النطاقات المعتمدة (`DEFAULT_ALLOWED_HOSTS`).
> - **إيضاح مهم**: بطاقة التوثيق **تثبت نسبة النص إلى مصدره الرقمي المعتمد، ولا تضمن بذاتها المطابقة المطلقة للطبعة الورقية أو خلوّ المصدر الوسيط من خطأ طباعي**. راجع [`SECURITY.md`](SECURITY.md) لتفاصيل مصادر المصحف والحديث والطبعات الرقمية.
> - **إيضاح الخصوصية**: لا يحتوي تطبيق سَكينة نفسه على أي إعلانات أو تحليلات أو تتبع؛ غير أن جلب الصفحات أو النصوص أو التلاوات عبر الإنترنت يكشف للموقع المستضيف (مثل `shamela.ws`) عنوان `IP` والمسار المطلوب فقط. التفاصيل في [قسم الخصوصية أدناه](#privacy-audit).

---

## الجديد في `Sakinah v4.0.0` (الزجاج السائل المزدوج · صفر AI · التوقيع الدائم)

| الميزة الجديدة في `v4.0.0` | التفاصيل العملية داخل التطبيق |
| :--- | :--- |
| **نظام الزجاج السائل المزدوج (`Liquid Glass Dark & Light`)** | مظهر **زجاج سائل مظلم** ومظهر **زجاج سائل نهاري** مستوحيان من `Apple iOS 26` بحدود انكسار علوية لامعة (`Specular Rim`)، وهالات محيطة خلف البطاقات الشفافة، وتبديل ناعم للألوان مع الإبقاء على المظاهر الكلاسيكية الثلاثة. |
| **أنيميشن نوابض فيزيائي + تفاعل لمسي (`Haptics`)** | استجابة لمسية فورية (`tactilePressScale`) واهتزازات خفيفة على البطاقات وشريط التنقل الزجاجي السفلي والشريط الجانبي. |
| **دعم الشاشات الكبيرة والتابليت (`>= 600dp`)** | شريط تنقل جانبي زجاجي ثابت (`SakinahTabletNavigationRail`) + تفعيل `resizeableActivity` لاستغلال كامل عرض التابليت. |
| **أيقونة ستوديو جديدة `v4.0.0` + توقيع رسمي دائم `RSA-2048`** | أيقونة هلال ونجمة ثمانية زجاجية زمردية-ذهبية جديدة، وشهادة إصدار دائمة (`SHA-256: 09:98:54:CA:88:D1:4E:4B:BD:14:5C:3C:C6:17:33:24:C7:CF:A4:31:CD:89:6A:DD:CA:04:18:85:08:ED:C8:2F`) + حارس `CI` يمنع أي كود أو تبعية `AI` بنسبة `100%`. |

## الجديد في `Sakinah v3.0.0` (إصدار المحراب الفلكي)

| الميزة الجديدة في `v3.0.0` | التفاصيل العملية داخل التطبيق |
| :--- | :--- |
| **القبة السماوية الحية (`LiveSolarArcSkyDome`) + التاريخ الهجري** | قوس فلكي `60fps` يتتبع مسار الشمس نهاراً والهلال ليلاً وفق مواقيت مدينتك الفعلية، مع عدّاد تنازلي متدحرج للصلاة القادمة وتاريخ هجري محلي دون إنترنت. |
| **بوصلة القبلة المغناطيسية (`±4.5°`)** | دوران بأقصر زاوية دون قفزات عند `359° ↔ 0°` مع هالة زمردية-ذهبية واهتزاز لمسي عند محاذاة القبلة بدقة. |
| **مخطط الختمة الذكي + وضع الحفظ (`Hifz Mode`)** | حدّد هدف الختمة (`15 / 30 / 60` يوماً) وتابع الجزء والصفحة اليومية؛ وفي السورة فعّل وضع الحفظ لإخفاء الآيات وكشفها بالضغط عند المراجعة. |
| **بطاقات الآيات والأحاديث الفنية (`1080×1350 PNG`)** | صمّم وشارك أي آية أو حديث كبطاقة فنية مزخرفة بـ `4` أنماط (`زمردي ليلي`، `رقّ مذهّب`، `رخام أندلسي`، `ليل حالك`) مباشرة عبر `FileProvider`. |
| **مسبحة الخرز الحركية (`60fps`) + بطاقات الأذكار التفاعلية** | خرز مسبحة ينزلق بفيزياء نابضية مع كل تسبيحة وعدّاد متدحرج، بالإضافة إلى وضع البطاقات التفاعلي في حصن المسلم بالانتقال التلقائي عند اكتمال الذكر. |
| **ترقية قارئ الشاملة الداخلي** | شريط تقدّم للقراءة أعلى الصفحة، تصفية فورية للفقرات داخل الصفحة، وزر نسخ موثّق بالسند (`«النص» — [الكتاب · صفحة X]`). |

---

<a id="gallery"></a>
## معرض واجهات سَكينة `v3.0`

<p align="center">
  <img src="docs/images/sakinah-v22-screens-showcase.png" alt="معرض شاشات سَكينة v2.2 — الرئيسية، قارئ الشاملة الداخلي، الصلاة والقبلة، وصوت الخلفية Media3" width="100%" />
</p>

| التجربة | ماذا تقدّم لك فعلياً داخل التطبيق؟ |
| :--- | :--- |
| **هوية «رقّ الأندلس وسكون المحراب»** | شعار محراب أندلسي ونجمة ثمانية ومصحف مضيء، تخطيط `Bento` للرئيسية، انتقالات تنقّل سلسة تدعم `RTL`، واجهة قراءة صافية، و`3` مظاهر متوازنة التباين: **رقّ الأندلس** (`#F5EFE4` / `#174E4F`) · **سكون المحراب** (`#0B1114` / `#6FE0C8`) · **ليلة السكينة `AMOLED`** (`#050708`). |
| **القارئ الداخلي للمكتبة الشاملة** | قراءة صفحات **`48` كتاباً من `shamela.ws`** داخل التطبيق مباشرة مع **فهرس الأبواب (`TOC`) القابل للبحث**، **فصل الحاشية والهوامش**، **القفز لأي صفحة**، **زر الفتح المباشر في المتصفح**، و**حفظ الصفحة الدقيقة في `Room`** — إضافةً إلى **مرجع خارجي واحد** من `binbaz.org.sa` (`48 + 1 = 49` مرجعاً). |
| **مواقيت الصلاة وبوصلة القبلة الحية** | محرّك فلكي محلي يعمل **دون إنترنت بالكامل** (`6` طرق حساب معتمدة + تبديل وقت العصر الشافعي/الحنفي + `27` مدينة + `GPS` اختياري) مع **بوصلة قبلة حية `60fps`** واهتزاز لطيف عند المحاذاة والمسافة بالكيلومتر. |
| **صوت بالخلفية وشاشة القفل (`Media3`)** | خدمة `SakinahMediaService` للاستماع مع إغلاق الشاشة وأزرار شاشة القفل و`Bluetooth`، شريط قابل للتوسيع (`±10s`، سرعة `0.75x–1.5x`، تكرار للحفظ `Repeat One`، ومؤقت نوم `15/30/45/60` د) لبثّ وتنزيل **١١٤ سورة** (`cdn.islamic.network`) ومختارات ويكيميديا كومنز — راجع [جدول التراخيص الفعلية](#audio-licenses). |
| **المصحف والصحيحان وحصن المسلم والمسبحة** | المصحف بوضعين (**مصحف متصل** / **آية بآية** مع نسخ ومشاركة الآية)، صحيح البخاري (`97` كتاباً)، صحيح مسلم (`57` قسماً)، حصن المسلم، **المسبحة الهادئة (`7` أذكار نبوية مسندة)**، وتذكيرات محلية عبر `WorkManager`. |

---

<a id="offline-matrix"></a>
## ماذا يعمل دون إنترنت؟ وماذا يحتاج اتصالاً أو تنزيلاً؟

لأن حجم حزمة `APK` هو **`4.17 MB`** فقط، لا تُدمج موسوعات الـ `114` سورة والصحيحين والكتب الكاملة داخل ملف التثبيت مسبقاً؛ بل يعمل التطبيق بالآلية الواضحة التالية:

| القسم / الميزة | يعمل دون إنترنت فور التثبيت؟ | يُنزَّل مرة واحدة ويُحفظ محلياً؟ | يحتاج اتصالاً حياً بالإنترنت؟ |
| :--- | :---: | :---: | :---: |
| **مواقيت الصلاة (`27` مدينة + `GPS`) وبوصلة القبلة `60fps`** | **نعم (100% محلي)** | — | لا |
| **المسبحة التفاعلية (`7` أذكار نبوية مسندة) والتذكيرات (`WorkManager`)** | **نعم (100% محلي)** | — | لا |
| **المكتبة الأساسية المدمجة (`sakinah_library_v2.json`) والمحفوظات (`Room`)** | **نعم** *(الفاتحة، آية الكرسي، مختارات موثّقة، فهرس الـ `49` مرجعاً)* | — | لا |
| **القرآن الكريم كاملاً (`114` سورة — رسم عثماني)** | لا *(يُجلب عند فتح السورة)* | **نعم** *(عبر مدير التنزيلات: `pack:quran` من `api.alquran.cloud`)* | فقط قبل تنزيل الحزمة |
| **صحيح البخاري (`97` كتاباً) وصحيح مسلم (`57` قسماً)** | لا *(يُجلب عند التصفح)* | **نعم** *(عبر مدير التنزيلات: `pack:bukhari` و`pack:muslim` من `jsDelivr`)* | فقط قبل تنزيل الحزمتين |
| **التلاوات الصوتية (`114` سورة + مختارات ويكيميديا)** | لا *(بثّ حي)* | **نعم** *(يمكن تنزيل كل سورة أو تسجيل محلياً في `sakinah_audio`)* | للبثّ أو التنزيل الأول |
| **أبواب حصن المسلم الكاملة (`hisnmuslim.com`)** | لا *(تُحفظ مؤقتاً في الذاكرة أثناء الجلسة فقط)* | لا *(غير مدرجة حالياً في حزم التنزيل الدائمة)* | **نعم** |
| **القارئ الداخلي للمكتبة الشاملة (`48` كتاباً من `shamela.ws`)** | لا *(تُحفظ الصفحات مؤقتاً في الذاكرة أثناء الجلسة فقط)* | لا *(تُجلب حياً من `shamela.ws`)* | **نعم** |
| **الروابط المرجعية الخارجية (`binbaz.org.sa`, `sunnah.com`, `dorar.net`)** | لا | لا | **نعم (متصفح خارجي)** |

<p align="center">
  <img src="docs/images/divider-andalusian.svg" alt="" width="100%" />
</p>

<a id="madhabs"></a>
## فهرس المذاهب الأربعة والعقيدة الأثرية (`49` مرجعاً = `48` من الشاملة + `1` من ابن باز)

<p align="center">
  <img src="docs/images/sakinah-v22-madhabs-showcase.png" alt="مكتبة المذاهب الفقهية الأربعة والعقيدة الأثرية — 48 كتاباً من الشاملة + مرجع ابن باز" width="100%" />
</p>

- **توضيح العدد (`48` مقابل `49`)**: يحتوي الفهرس على **`49` مرجعاً إجمالاً** = **`48` كتاباً** مستضافاً على `shamela.ws` (قابلة للقراءة داخل قارئ الشاملة المدمج) + **مرجع واحد خارجي** هو [موسوعة فتاوى الشيخ ابن باز](https://binbaz.org.sa/categories/fiqhi) على `binbaz.org.sa` (يُفتح في المتصفح الخارجي).
- **توضيح نطاق الاختبارات الآلية**: جرى التحقق اليدوي من وصول الروابط وقت إعداد الفهرس، بينما تفحص اختبارات الوحدات الآلية في [`SakinahSecurityUnitTest.kt`](core/security/src/test/kotlin/com/app/sakinah/core/security/SakinahSecurityUnitTest.kt) **دون اتصال شبكي** (`offline / deterministic`): صحة صيغة `HTTPS`، والانتماء إلى قائمة النطاقات المعتمدة (`DEFAULT_ALLOWED_HOSTS`)، وتفرّد المعرّفات، واكتمال بيانات المؤلف والعنوان، وتطابق التوزيع الدقيق (`48` شاملة + `1` ابن باز) — ولا تعتمد اختبارات `CI` على فحص شبكي حيّ هش في كل تشغيل.
- **ملاحظة تحريرية حول تسمية قسم العقيدة**: سُمّي القسم الخامس بدقّة **«العقيدة الأثرية ومنهج السلف»** بدلاً من التعميم بـ «أهل السنة والجماعة»، لأن المراجع الـ `11` الحالية تنتمي تحديداً إلى مدرسة الحديث والأثر والمنهج السلفي، مع التقدير الكامل لوجود جمهور واسع من أهل السنة على المنهجين الأشعري والماتريدي. التسمية الدقيقة تنسجم مع عهد **«لا سند، لا نص»**، ونرحّب بالمساهمات (`PR`) الموثّقة لإضافة أقسام مستقلة ومعنونة بوضوح للمتون الأشعرية والماتريدية المعتمدة.

<details>
<summary><strong>افتح الفهرس الكامل للمراجع الـ ٤٩ (٤٨ كتاباً من shamela.ws + ١ مرجع من binbaz.org.sa)</strong></summary>

| المذهب / القسم | المراجع المعتمدة داخل الفهرس |
| :--- | :--- |
| **المذهب الحنفي (`9` كتب — الشاملة)** · [القسم](https://shamela.ws/category/14) | [الأصل للشيباني](https://shamela.ws/book/6164) · [الخراج لأبي يوسف](https://shamela.ws/book/26333) · [المبسوط للسرخسي](https://shamela.ws/book/5423) · [بدائع الصنائع](https://shamela.ws/book/8183) · [الهداية للمرغيناني](https://shamela.ws/book/11820) · [الاختيار](https://shamela.ws/book/1066) · [تبيين الحقائق](https://shamela.ws/book/23023) · [البحر الرائق](https://shamela.ws/book/12227) · [حاشية ابن عابدين (رد المحتار)](https://shamela.ws/book/21613) |
| **المذهب المالكي (`9` كتب — الشاملة)** · [القسم](https://shamela.ws/category/15) | [المدونة الكبرى](https://shamela.ws/book/587) · [الرسالة للقيرواني](https://shamela.ws/book/11373) · [الكافي لابن عبد البر](https://shamela.ws/book/7367) · [بداية المجتهد](https://shamela.ws/book/21739) · [الذخيرة للقرافي](https://shamela.ws/book/1717) · [مواهب الجليل](https://shamela.ws/book/569) · [التاج والإكليل](https://shamela.ws/book/21611) · [الشرح الكبير وحاشية الدسوقي](https://shamela.ws/book/21604) · [بلغة السالك (الصاوي)](https://shamela.ws/book/21607) |
| **المذهب الشافعي (`10` كتب — الشاملة)** · [القسم](https://shamela.ws/category/16) | [كتاب الأم للشافعي](https://shamela.ws/book/1655) · [مختصر المزني](https://shamela.ws/book/914) · [الحاوي الكبير للماوردي](https://shamela.ws/book/6157) · [المهذب للشيرازي](https://shamela.ws/book/11813) · [المجموع شرح المهذب](https://shamela.ws/book/2186) · [منهاج الطالبين](https://shamela.ws/book/12096) · [روضة الطالبين](https://shamela.ws/book/499) · [مغني المحتاج](https://shamela.ws/book/11444) · [تحفة المحتاج](https://shamela.ws/book/9059) · [نهاية المحتاج](https://shamela.ws/book/3565) |
| **المذهب الحنبلي (`10` كتب — الشاملة)** · [القسم](https://shamela.ws/category/17) | [الجامع لعلوم الإمام أحمد](https://shamela.ws/book/20878) · [عمدة الفقه](https://shamela.ws/book/11315) · [المقنع](https://shamela.ws/book/19233) · [الكافي لابن قدامة](https://shamela.ws/book/21731) · [المغني لابن قدامة](https://shamela.ws/book/6910) · [الإنصاف للمرداوي](https://shamela.ws/book/19228) · [زاد المستقنع](https://shamela.ws/book/11230) · [الروض المربع](https://shamela.ws/book/147658) · [كشاف القناع](https://shamela.ws/book/21642) · [الشرح الممتع لابن عثيمين](https://shamela.ws/book/10649) |
| **العقيدة الأثرية ومنهج السلف (`10` من الشاملة + `1` من `binbaz.org.sa`)** · [القسم](https://shamela.ws/category/1) | [أصول السنة للإمام أحمد](https://shamela.ws/book/6418) · [شرح السنة للمزني](https://shamela.ws/book/6484) · [الإيمان لأبي عبيد](https://shamela.ws/book/11316) · [السنة لعبد الله بن أحمد](https://shamela.ws/book/323) · [العقيدة الطحاوية (بتعليق الألباني)](https://shamela.ws/book/9568) · [لمعة الاعتقاد](https://shamela.ws/book/30855) · [العقيدة الواسطية](https://shamela.ws/book/22665) · [التدمرية](https://shamela.ws/book/22666) · [تيسير العزيز الحميد](https://shamela.ws/book/2378) · [شرح الأصول الثلاثة](https://shamela.ws/book/17774) · [موسوعة فتاوى الشيخ ابن باز (`binbaz.org.sa` — خارجي)](https://binbaz.org.sa/categories/fiqhi) |

</details>

---

<a id="audio-licenses"></a>
## مصادر التلاوات الصوتية ورخصها الفعلية

لا نُطلق صفة `CC0` على جميع التلاوات؛ بل نبيّن كل مجموعة وقارئ ومصدر ورخصة بدقّة (التفاصيل والروابط الكاملة في [`docs/audio-sources.md`](docs/audio-sources.md)):

| المجموعة | القارئ / المقطع | المصدر | الرخصة الفعلية |
| :--- | :--- | :--- | :--- |
| **المصحف المرتّل (`114` سورة)** | مشاري راشد العفاسي (`ar.alafasy`) · عبد الباسط عبد الصمد (`ar.abdulbasitmurattal`) · عبد الله بصفر (`ar.abdullahbasfar`) | `cdn.islamic.network` (`Al Quran Cloud`) | **ليست `CC0`** — بثّ عبر واجهة `Islamic Network` المجانية للاستماع الشخصي غير التجاري دون إقرار `CC0` صريح. |
| **مختارات ويكيميديا (`3` ملفات)** | الفاتحة (`Ibrahimmusa4`) · الفاتحة بأسلوب حمزة الكوفي (`PeaceSeekers`) · آية الكرسي — سعود الشريم (`StroveAnimations`) | `Wikimedia Commons` | **`CC0 1.0`** *(تنبيه: ملف الشريم مرفوع من طرف ثالث ويُنصح بالتحقق من حقوقه قبل الاستخدام التجاري)*. |
| **مختارات ويكيميديا (`1` ملف)** | آية الكرسي — **الشيخ ماهر المعيقلي** (`Science&Vérité`) | `Wikimedia Commons` | **`CC BY-SA 4.0`** *(إسناد + مشاركة بالمثل — **ليست `CC0`**)*. |
| **مختارات ويكيميديا (`1` ملف)** | البقرة `256` — **الشيخ عبد الرحمن السديس** (`Fauzan`) | `Wikimedia Commons` | **`CC BY 4.0`** *(إسناد صريح — **ليست `CC0`**)*. |

---

<a id="privacy-audit"></a>
## الخصوصية، شروط استخدام الشاملة، ودقّة المصادر

- **الخصوصية والاتصالات الخارجية**: تطبيق سَكينة نفسه خالٍ تماماً من الإعلانات والتحليلات وحسابات المستخدمين (`Zero App Tracking`). لكن عند فتح كتاب في **القارئ الداخلي للمكتبة الشاملة**، يتصل جهازك مباشرة بخادم `shamela.ws` عبر `HTTPS`، فيرى الموقع **عنوان `IP` الخاص بك ورقم الكتاب ورقم الصفحة** التي تقرؤها. وينطبق الشيء نفسه على طلبات `HTTPS` المباشرة لـ `api.alquran.cloud` و`cdn.jsdelivr.net` و`hisnmuslim.com` و`cdn.islamic.network` و`upload.wikimedia.org`.
- **تنبيه قبل النشر على `Google Play` (شروط استخدام `shamela.ws`)**: قبل نشر التطبيق على `Google Play`، يجب مراجعة شروط استخدام موقع `shamela.ws` والحصول على إذن خطّي لجلب صفحاته وعرضها داخل التطبيق (أو الاكتفاء بزر فتح الصفحة في المتصفح الخارجي / `Custom Tabs`).
- **السند يثبت المصدر لا الدقة النصية المطلقة**: راجع [`SECURITY.md`](SECURITY.md) لبيان مصادر نص المصحف (`api.alquran.cloud` / `quran-uthmani`) وصحيحي البخاري ومسلم (`fawazahmed0/hadith-api`) وحصن المسلم وطبعات الشاملة، بالإضافة إلى جدول الصلاحيات الكامل (بما فيها صلاحية الموقع الاختيارية `ACCESS_COARSE_LOCATION` للقبلة والصلاة).

<p align="center">
  <img src="docs/images/divider-andalusian.svg" alt="" width="100%" />
</p>

<a id="architecture"></a>
## القفزة المعمارية (`Expo v1` ← `Native Kotlin v2.2`)

| المحور | الجيل الأول (`v1.0.15` — Expo / RN) | الجيل الثاني (`v2.2.0` — Native Kotlin) |
| :--- | :--- | :--- |
| **المحرك والواجهة** | `Expo SDK 54` + `React Native` + جسر JS | **`Kotlin 2.1.20` + `Jetpack Compose Material 3` أصيل بالكامل** |
| **حجم الحزمة (`APK`)** | حزمة JS/Hermes ضخمة (`~55 MB`) | **`4.17 MB` فقط (مضغوطة بـ `R8` مع 6 خطوط عربية مدمجة؛ والموسوعات تُجلب أو تُنزّل حسب الطلب)** |
| **الهندسة المعمارية** | مشروع أحادي | **6 وحدات Gradle معزولة**: `model`, `security`, `database`, `data`, `ui`, `app` |
| **قراءة كتب التراث** | روابط متصفح فقط | **قارئ داخلي لـ 48 كتاباً من الشاملة (TOC + هوامش + حفظ الصفحة) + زر المتصفح الخارجي** |
| **مواقيت الصلاة والقبلة** | غير متوفرة | **محرّك فلكي دون إنترنت (6 طرق + 27 مدينة + GPS اختياري) + بوصلة حية 60fps** |
| **الصوت في الخلفية** | تشغيل داخل الصفحة فقط | **`Media3 MediaSessionService` (شاشة القفل + مؤقت نوم + سرعة + تكرار للحفظ)** |
| **قاعدة البيانات والحالة** | `AsyncStorage` | **`Room SQLite` + `DataStore` + `WorkManager`** |

</div>

```mermaid
flowchart TD
    APP[":app — MainActivity, Bento Home, ShamelaReader, PrayerQibla, Media3 Service, WorkManager"]
    UI[":core:ui — Andalusian Parchment / Midnight / Obsidian Themes, Canvas Geometry, CitationProofCard, Audio Sheet"]
    DATA[":core:data — ShamelaReaderRepository, PrayerAndQiblaEngine, Quran/Bukhari/Muslim/Hisn Repo, DownloadManager"]
    DB[":core:database — Room SQLite (Bookmarks & Offline Downloads) + DataStore (Settings, Ward, City, Tasbih)"]
    SEC[":core:security — SakinahSecurityPolicy (No Source No Text Gate, HTTPS Allowlist, WCAG AA Contrast)"]
    MOD[":core:model — Serializable Library, 49 References (48 Shamela + 1 BinBaz), Prayer/City, Quran & Audio Models"]

    APP --> UI
    APP --> DATA
    APP --> DB
    APP --> SEC
    APP --> MOD
    UI --> SEC
    UI --> MOD
    DATA --> DB
    DATA --> SEC
    DATA --> MOD
    DB --> MOD
    SEC --> MOD
```

<div dir="rtl" align="right">

<p align="center">
  <img src="docs/images/divider-andalusian.svg" alt="" width="100%" />
</p>

## التحميل والتحقق (`v2.2.0` — جاهز للتثبيت)

| الحزمة | الاستخدام | الحجم | البصمة الأمنية (`SHA-256`) |
| :--- | :--- | :--- | :--- |
| [**`sakinah-v2.2.0-kotlin.apk`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v2.2.0/sakinah-v2.2.0-kotlin.apk) | التثبيت المباشر على أجهزة Android (`7.0+`) | **`4.17 MB`** | `53337C8D7E62FF38A0E78B25D05954CFD0CD2F8525815B991089FFCF39228528` |
| [**`sakinah-v2.2.0-play.aab`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v2.2.0/sakinah-v2.2.0-play.aab) | حزمة التوزيع المهيّأة لـ `Google Play` *(راجع تنبيه شروط الشاملة والتلاوات في `SECURITY.md` قبل النشر)* | **`7.71 MB`** | `A84A504E46D2F7E4C4DD1DA2242492A45A23BCC320E081AC1E196B76209F1EAF` |

### البناء والتشغيل للمطورين

</div>

```bash
# تشغيل جميع اختبارات الوحدات (الأمان + الشاملة + مواقيت الصلاة والقبلة + منطق التطبيق — تعمل دون إنترنت)
./gradlew :core:model:test :core:security:test :core:database:testDebugUnitTest :core:data:testDebugUnitTest :app:testDebugUnitTest

# بناء حزمتي الإصدار Release APK و Google Play AAB
./gradlew :app:assembleRelease :app:bundleRelease
```

<div dir="rtl" align="right">

---

## الأرشيف، الأمان، والترخيص

- **أرشيف الجيل الأول (`Expo v1.0.15`)**: محفوظ بالكامل على الفرع [`archive/expo-v1`](https://github.com/Moryjin/sakinah-islamic-library/tree/archive/expo-v1).
- **الترخيص والمساهمة**: مفتوح المصدر بالكامل برخصة **[MIT License](LICENSE)** — نرحّب بمساهماتكم عبر [CONTRIBUTING.md](CONTRIBUTING.md)، وسياسة الأمان والخصوصية والتوثيق المفصّلة في [SECURITY.md](SECURITY.md)، وسجل تراخيص التلاوات في [docs/audio-sources.md](docs/audio-sources.md).

</div>
