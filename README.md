<div dir="rtl" align="right">

<p align="center">
  <img src="website/assets/icon.png" alt="شعار سَكينة" width="112" height="112" />
</p>

<h1 align="center">سَكينة (<code>Sakinah</code>)</h1>

<p align="center">
  تطبيق أندرويد مفتوح المصدر للقراءة الهادئة في القرآن الكريم والحديث الشريف وأمهات كتب الفقه والعقيدة، بلا إعلانات ولا حسابات ولا ذكاء اصطناعي، ومع كل نص مصدره.
</p>

<p align="center">
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest"><img src="https://img.shields.io/badge/Download_APK-v4.1.0-105455?style=for-the-badge&logo=android&logoColor=white" alt="Download APK v4.1.0" /></a>
  <a href="https://moryjin.github.io/sakinah-islamic-library/"><img src="https://img.shields.io/badge/Website-Live_Site-9C6418?style=for-the-badge&logo=githubpages&logoColor=white" alt="Live Site" /></a>
  <a href="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/Moryjin/sakinah-islamic-library/ci.yml?branch=main&style=for-the-badge&label=Kotlin%20CI&color=1B6652" alt="CI Status" /></a>
</p>

<p align="center">
  <strong>العربية</strong> ·
  <a href="README_EN.md">English</a> ·
  <a href="https://moryjin.github.io/sakinah-islamic-library/">الموقع الرسمي</a> ·
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest">تحميل التطبيق</a> ·
  <a href="#offline-matrix">العمل دون إنترنت</a> ·
  <a href="#madhabs">فهرس الكتب (48+1)</a> ·
  <a href="#privacy-audit">الخصوصية والتوثيق</a>
</p>

<p align="center">
  <img src="docs/images/sakinah-v4-showcase.png" alt="لقطات حقيقية لتطبيق سَكينة في الوضع المظلم والنهاري وعلى التابلت" width="100%" />
</p>

## لماذا بُني تطبيق سَكينة؟

تزدحم أغلب التطبيقات الإسلامية اليوم بإعلانات مزعجة، أو نصوص متداولة بلا تخريج، أو أدوات دردشة آلية تولّد إجابات غير موثوقة في مسائل الدين. أردتُ مكاناً هادئاً أفتح فيه المصحف أو كتاباً في الفقه أو حديثاً في الصحيحين، فأقرأ براحة عين وبخط عربي أصيل، وأرى أمامي من أين جاء النص بوضوح.

لذلك يقوم التطبيق على قاعدة واحدة لا يتنازل عنها: **لا سند، لا نص**. قبل عرض أي مادة علمية، يتحقق ملف [`SakinahSecurityPolicy`](core/security/src/main/kotlin/com/app/sakinah/core/security/SakinahSecurityPolicy.kt) من وجود بطاقة مصدر مكتملة (`CitationProofCard`) ورابط `HTTPS` ينتمي إلى قائمة النطاقات المعتمدة (`DEFAULT_ALLOWED_HOSTS`)، كما يمنع محرك الشبكة (`SakinahTrustedHttp`) أي تحويلات خفية (`HTTP Redirects`) إلى خارج تلك القائمة أو إلى روابط غير مشفرة.

مع ذلك، أحب أن أكون صريحاً في نقطتين:
- بطاقة التوثيق تخبرك من أي مصدر رقمي معتمد جُلب النص، لكنها لا تغني عن الرجوع إلى الطبعة الورقية المحققة ولا تضمن خلو المصدر الوسيط من أي خطأ مطبعي. ستجد تفاصيل مصادر المصحف والحديث والكتب في [`SECURITY.md`](SECURITY.md).
- التطبيق نفسه لا يجمع تحليلات ولا يعرض إعلانات ولا يطلب تسجيل دخول. لكن حين تفتح كتاباً في قارئ الشاملة أو تشغّل تلاوة عبر الإنترنت، فإن هاتفك يتصل مباشرةً بالموقع المستضيف (مثل `shamela.ws`)، وهو يرى بطبيعة الحال عنوان `IP` والمسار الذي طلبته فقط.

## ماذا ستجد داخل التطبيق؟

أعدنا بناء سَكينة بالكامل بأندرويد أصلي (`Kotlin` و`Jetpack Compose`) ليكون خفيفاً وسريعاً على الهواتف والأجهزة اللوحية (`>= 600dp` مع شريط تنقل جانبي `NavigationRail`). تضم الواجهة ثلاثة مظاهر أساسية (رقّ، محراب، و`AMOLED`) مع خيار تأثير الزجاج السائل للشريط السفلي والمشغّل، إلى جانب أربعة أسطح قراءة مخصصة للمصحف والحديث والكتب (ورق، سيبيا، ليل، وأسود) دون أي شفافية مزعجة خلف النص.

الخطوط العربية كلها مضمّنة محلياً داخل التطبيق دون أي طلبات شبكية خارجية: خط `Amiri Quran` للرسم العثماني، وخط `Amiri` للأحاديث وكتب التراث، و`IBM Plex Sans Arabic` مع `Readex Pro` للواجهة والعناوين (تفاصيل التراخيص في [`docs/fonts-licenses.md`](docs/fonts-licenses.md))، مع خيار التبديل بين الأرقام العربية الهندية (`٠١٢٣`) والأرقام الغربية (`0123`) وتباين ألوان مختبر آلياً وفق `WCAG AA`.

أما الأقسام اليومية فتشمل:
- قراءة القرآن الكريم (`114` سورة) بالرسم العثماني بوضع المصحف المتصل أو آية بآية، مع مخطط ختمة مرن (`15` أو `30` أو `60` يوماً)، ووضع حفظ يخفي الآيات لتكشفها باللمس عند المراجعة، وتصميم بطاقات مشاركة للآيات والأحاديث (`1080×1350 PNG`) بخط `Amiri`.
- الاستماع المتواصل في الخلفية لـ `114` سورة عبر `Media3` مع أزرار شاشة القفل وسماعات `Bluetooth`، والتحكم بالسرعة (`0.75x` إلى `1.5x`)، وتكرار السورة للحفظ، ومؤقت النوم (`15 / 30 / 45 / 60` دقيقة).
- تصفح صحيح البخاري (`97` كتاباً) وصحيح مسلم (`57` قسماً)، وأذكار حصن المسلم، ومسبحة تفاعلية بـ `7` أذكار نبوية مسندة، وتذكيرات محلية عبر `WorkManager`.
- مواقيت الصلاة وبوصلة القبلة دون إنترنت اعتماداً على حسابات فلكية محلية (`Jean Meeus`) تغطي `6` طرق حساب و`27` مدينة مع خيار `GPS` محلي (مرتبط أيضاً بويدجت الشاشة الرئيسية)، وقوس سماوي يتتبع مسار الشمس والهلال، وتاريخ هجري، وبوصلة مغناطيسية (`±4.5°`).
- قارئ داخلي لـ `48` كتاباً من المكتبة الشاملة (`shamela.ws`) يعرض الفهرس ويفصل الحواشي ويتيح البحث داخل الصفحة وحفظ مكان القراءة والنسخ بالسند، مع زر جاهز لفتح الصفحة في المتصفح الخارجي، إضافةً إلى نسخ احتياطي آمن للمحفوظات والإعدادات ودعم الروابط العميقة (`sakinah://`).

<p align="center">
  <img src="docs/images/sakinah-v22-screens-showcase.png" alt="شاشات سَكينة الرئيسية وقارئ الشاملة ومواقيت الصلاة والقبلة ومشغّل الصوت" width="100%" />
</p>

<a id="offline-matrix"></a>
## ما الذي يعمل دون إنترنت؟

حافظنا على حجم المثبّت (`APK`) خفيفاً (`4.92 MB` في إصدار `v4.1.0` شاملاً خطوط `Amiri` المضمّنة) لأن النصوص الكاملة والتلاوات تُجلب عند الطلب أو تُنزّل مرة واحدة لتبقى على جهازك:

| القسم أو الميزة | يعمل فور التثبيت بلا إنترنت؟ | حفظ محلي دائم على الجهاز؟ | متى يحتاج اتصالاً؟ |
| :--- | :---: | :---: | :--- |
| مواقيت الصلاة (`27` مدينة + `GPS`) وبوصلة القبلة | نعم (محلي بالكامل) | لا يلزم | لا يحتاج |
| المسبحة (`7` أذكار مسندة) والتذكيرات (`WorkManager`) | نعم (محلي بالكامل) | لا يلزم | لا يحتاج |
| المكتبة الأساسية المدمجة (`sakinah_library_v2.json`) والمحفوظات (`Room`) | نعم | لا يلزم | لا يحتاج |
| القرآن الكريم كاملاً (`114` سورة، رسم عثماني) | لا (يُجلب عند فتح السورة) | نعم (`pack:quran` من `api.alquran.cloud`) | قبل تنزيل الحزمة فقط |
| صحيح البخاري (`97` كتاباً) وصحيح مسلم (`57` قسماً) | لا (يُجلب عند التصفح) | نعم (`pack:bukhari` و`pack:muslim` من `jsDelivr`) | قبل تنزيل الحزمتين فقط |
| التلاوات الصوتية (`114` سورة + مختارات ويكيميديا) | لا (بث مباشر) | نعم (تنزيل كل سورة في `sakinah_audio`) | للبث أو التنزيل الأول |
| أبواب حصن المسلم (`hisnmuslim.com`) | لا | نعم (كل باب يُفتح يُحفظ تلقائياً في `hisn_offline_cache`) | عند الفتح الأول للباب |
| قارئ الشاملة الداخلي (`48` كتاباً من `shamela.ws`) | لا | نعم (كل فهرس وصفحة تُفتح تُحفظ تلقائياً في `shamela_offline_cache`) | عند الفتح الأول للصفحة |
| الروابط الخارجية (`binbaz.org.sa`, `sunnah.com`, `dorar.net`) | لا | لا | نعم (تُفتح في المتصفح) |

<a id="madhabs"></a>
## فهرس المذاهب الأربعة والعقيدة الأثرية (`48` كتاباً + `1` مرجع خارجي)

<p align="center">
  <img src="docs/images/sakinah-v22-madhabs-showcase.png" alt="فهرس المذاهب الفقهية الأربعة والعقيدة الأثرية في سَكينة" width="100%" />
</p>

يضم الفهرس `49` مرجعاً: `48` كتاباً من `shamela.ws` تُقرأ داخل التطبيق (`9` حنفية، `9` مالكية، `10` شافعية، `10` حنبلية، و`10` في العقيدة الأثرية)، إلى جانب مرجع خارجي واحد هو [موسوعة فتاوى الشيخ ابن باز](https://binbaz.org.sa/categories/fiqhi) على `binbaz.org.sa` يُفتح في المتصفح.

اخترنا تسمية القسم الخامس بدقة **العقيدة الأثرية ومنهج السلف** بدل التعميم باسم «أهل السنة والجماعة»، لأن الكتب الـ `11` المدرجة فيه تنتمي تحديداً إلى مدرسة الحديث والأثر، مع التقدير الكامل لجمهور أهل السنة على المنهجين الأشعري والماتريدي. وأي مساهمة (`PR`) موثّقة تضيف أقساماً واضحة ومستقلة للمتون الأشعرية والماتريدية مرحّب بها دائماً.

جرى فحص الروابط يدوياً عند إعداد الفهرس، بينما تعمل اختبارات الوحدات في [`SakinahSecurityUnitTest.kt`](core/security/src/test/kotlin/com/app/sakinah/core/security/SakinahSecurityUnitTest.kt) دون إنترنت للتأكد من صيغة `HTTPS`، وقائمة النطاقات المعتمدة، وتفرّد المعرّفات، واكتمال بيانات كل كتاب، والتوزيع الدقيق (`48 + 1`).

<details>
<summary><strong>عرض الفهرس الكامل للمراجع الـ 49</strong></summary>

| المذهب أو القسم | المراجع المعتمدة داخل الفهرس |
| :--- | :--- |
| الحنفي (`9` كتب، الشاملة) · [القسم](https://shamela.ws/category/14) | [الأصل للشيباني](https://shamela.ws/book/6164) · [الخراج لأبي يوسف](https://shamela.ws/book/26333) · [المبسوط للسرخسي](https://shamela.ws/book/5423) · [بدائع الصنائع](https://shamela.ws/book/8183) · [الهداية للمرغيناني](https://shamela.ws/book/11820) · [الاختيار](https://shamela.ws/book/1066) · [تبيين الحقائق](https://shamela.ws/book/23023) · [البحر الرائق](https://shamela.ws/book/12227) · [حاشية ابن عابدين (رد المحتار)](https://shamela.ws/book/21613) |
| المالكي (`9` كتب، الشاملة) · [القسم](https://shamela.ws/category/15) | [المدونة الكبرى](https://shamela.ws/book/587) · [الرسالة للقيرواني](https://shamela.ws/book/11373) · [الكافي لابن عبد البر](https://shamela.ws/book/7367) · [بداية المجتهد](https://shamela.ws/book/21739) · [الذخيرة للقرافي](https://shamela.ws/book/1717) · [مواهب الجليل](https://shamela.ws/book/569) · [التاج والإكليل](https://shamela.ws/book/21611) · [الشرح الكبير وحاشية الدسوقي](https://shamela.ws/book/21604) · [بلغة السالك (الصاوي)](https://shamela.ws/book/21607) |
| الشافعي (`10` كتب، الشاملة) · [القسم](https://shamela.ws/category/16) | [كتاب الأم للشافعي](https://shamela.ws/book/1655) · [مختصر المزني](https://shamela.ws/book/914) · [الحاوي الكبير للماوردي](https://shamela.ws/book/6157) · [المهذب للشيرازي](https://shamela.ws/book/11813) · [المجموع شرح المهذب](https://shamela.ws/book/2186) · [منهاج الطالبين](https://shamela.ws/book/12096) · [روضة الطالبين](https://shamela.ws/book/499) · [مغني المحتاج](https://shamela.ws/book/11444) · [تحفة المحتاج](https://shamela.ws/book/9059) · [نهاية المحتاج](https://shamela.ws/book/3565) |
| الحنبلي (`10` كتب، الشاملة) · [القسم](https://shamela.ws/category/17) | [الجامع لعلوم الإمام أحمد](https://shamela.ws/book/20878) · [عمدة الفقه](https://shamela.ws/book/11315) · [المقنع](https://shamela.ws/book/19233) · [الكافي لابن قدامة](https://shamela.ws/book/21731) · [المغني لابن قدامة](https://shamela.ws/book/6910) · [الإنصاف للمرداوي](https://shamela.ws/book/19228) · [زاد المستقنع](https://shamela.ws/book/11230) · [الروض المربع](https://shamela.ws/book/147658) · [كشاف القناع](https://shamela.ws/book/21642) · [الشرح الممتع لابن عثيمين](https://shamela.ws/book/10649) |
| العقيدة الأثرية ومنهج السلف (`10` الشاملة + `1` `binbaz.org.sa`) · [القسم](https://shamela.ws/category/1) | [أصول السنة للإمام أحمد](https://shamela.ws/book/6418) · [شرح السنة للمزني](https://shamela.ws/book/6484) · [الإيمان لأبي عبيد](https://shamela.ws/book/11316) · [السنة لعبد الله بن أحمد](https://shamela.ws/book/323) · [العقيدة الطحاوية (بتعليق الألباني)](https://shamela.ws/book/9568) · [لمعة الاعتقاد](https://shamela.ws/book/30855) · [العقيدة الواسطية](https://shamela.ws/book/22665) · [التدمرية](https://shamela.ws/book/22666) · [تيسير العزيز الحميد](https://shamela.ws/book/2378) · [شرح الأصول الثلاثة](https://shamela.ws/book/17774) · [موسوعة فتاوى الشيخ ابن باز (`binbaz.org.sa`، خارجي)](https://binbaz.org.sa/categories/fiqhi) |

</details>

<a id="audio-licenses"></a>
## التلاوات الصوتية ورخصها الفعلية

ليست كل التلاوات في التطبيق برخصة `CC0`. السجل الكامل لكل مقطع ورابطه المباشر محفوظ في [`docs/audio-sources.md`](docs/audio-sources.md):

| المجموعة | القارئ أو المقطع | المصدر | الرخصة الفعلية |
| :--- | :--- | :--- | :--- |
| المصحف المرتّل (`114` سورة) | مشاري راشد العفاسي (`ar.alafasy`) · عبد الباسط عبد الصمد (`ar.abdulbasitmurattal`) · عبد الله بصفر (`ar.abdullahbasfar`) | `cdn.islamic.network` (`Al Quran Cloud`) | **ليست `CC0`**: بث عبر واجهة `Islamic Network` المجانية للاستماع الشخصي غير التجاري دون إقرار `CC0`. |
| مختارات ويكيميديا (`3` ملفات) | الفاتحة (`Ibrahimmusa4`) · الفاتحة بأسلوب حمزة الكوفي (`PeaceSeekers`) · آية الكرسي، سعود الشريم (`StroveAnimations`) | `Wikimedia Commons` | **`CC0 1.0`** *(ملف الشريم مرفوع من طرف ثالث ويُنصح بمراجعة حقوقه قبل أي استخدام تجاري)*. |
| مختارات ويكيميديا (`1` ملف) | آية الكرسي، الشيخ ماهر المعيقلي (`Science&Vérité`) | `Wikimedia Commons` | **`CC BY-SA 4.0`** *(يتطلب الإسناد والمشاركة بالمثل، ليست `CC0`)*. |
| مختارات ويكيميديا (`1` ملف) | البقرة `256`، الشيخ عبد الرحمن السديس (`Fauzan`) | `Wikimedia Commons` | **`CC BY 4.0`** *(يتطلب الإسناد، ليست `CC0`)*. |

<a id="privacy-audit"></a>
## الخصوصية وتنبيه قبل النشر على `Google Play`

لا يوجد في التطبيق أي إعلانات (`AD_ID` محظور آلياً في `CI`)، ولا `RECORD_AUDIO`، ولا أي مكتبات ذكاء اصطناعي، وتُمنع الاتصالات غير المشفرة على مستوى النظام (`usesCleartextTraffic="false"`). وعند طلب صفحات من `shamela.ws` أو نصوص وصوتيات من `api.alquran.cloud` أو `cdn.jsdelivr.net` أو `hisnmuslim.com` أو `cdn.islamic.network` أو `upload.wikimedia.org`، يتصل جهازك مباشرةً بتلك الخوادم فتطّلع على عنوان `IP` والمسار المطلوب فقط.

قبل أي توزيع تجاري أو نشر على `Google Play`، ينبغي مراجعة شروط استخدام `shamela.ws` وحقوق التلاوات والحصول على الموافقات اللازمة (أو الاكتفاء بزر الفتح في المتصفح الخارجي الموجود داخل القارئ). تفاصيل الصلاحيات كلها، بما فيها صلاحية الموقع الاختيارية `ACCESS_COARSE_LOCATION` للقبلة والصلاة، وبصمة التوقيع الدائم `RSA-2048` (`SHA-256: 09:98:54:CA:88:D1:4E:4B:BD:14:5C:3C:C6:17:33:24:C7:CF:A4:31:CD:89:6A:DD:CA:04:18:85:08:ED:C8:2F`) موثّقة في [`SECURITY.md`](SECURITY.md).

## التحميل والتحقق (آخر إصدار منشور `v4.1.0`)

| الحزمة | الاستخدام | الحجم | البصمة (`SHA-256`) |
| :--- | :--- | :--- | :--- |
| [**`sakinah-v4.1.0-kotlin.apk`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v4.1.0/sakinah-v4.1.0-kotlin.apk) | التثبيت المباشر على أندرويد `7.0+` | `4.92 MB` | `a6816d62f25f592395cbed110a8e9f94a5eb6a847318c3070b05977e3e77d7e3` |
| [**`sakinah-v4.1.0-play.aab`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v4.1.0/sakinah-v4.1.0-play.aab) | حزمة `Google Play` *(راجع تنبيه الشاملة والتلاوات في `SECURITY.md` قبل النشر)* | `8.58 MB` | `9446698710f8abf76605efcb8bc5b8251cc10ac936aca58d7434ff6bab5bf33f` |

*(كما يبني `GitHub Actions` حزم `APK` و`AAB` محدثة تلقائياً مع كل تحديث على فرع `main` داخل صفحة [Actions](https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml)).*

</div>

<details>
<summary>Build, tests &amp; module architecture (for developers)</summary>

Sakinah is written in `Kotlin 2.1.20` and `Jetpack Compose Material 3` across 6 Gradle modules (`:app`, `:core:ui`, `:core:data`, `:core:database`, `:core:security`, `:core:model`), using `Room SQLite`, `DataStore`, `WorkManager`, and `Media3`. The earlier `Expo v1.0.15` codebase stays archived on [`archive/expo-v1`](https://github.com/Moryjin/sakinah-islamic-library/tree/archive/expo-v1).

```mermaid
flowchart TD
    APP[":app - MainActivity, Deep Links, Bento Home, ShamelaReader, PrayerQibla, Media3 Service, WorkManager"]
    UI[":core:ui - Parchment/Mihrab/AMOLED & Glass Chrome, Amiri/Amiri Quran Fonts, Reading Surfaces, CitationProofCard"]
    DATA[":core:data - SakinahTrustedHttp, ShamelaReaderRepository, PrayerAndQiblaEngine, Quran/Hadith/Hisn Repo, DownloadManager"]
    DB[":core:database - Room SQLite (Bookmarks & Offline Downloads) + DataStore (Settings, Ward, City, Tasbih)"]
    SEC[":core:security - SakinahSecurityPolicy (No Source No Text Gate, HTTPS Allowlist, WCAG AA Contrast)"]
    MOD[":core:model - Serializable Library, 49 References (48 Shamela + 1 BinBaz), Prayer/City, Quran & Audio Models"]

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

```bash
# Run offline unit tests across all 6 modules
./gradlew :core:model:test :core:security:test :core:database:testDebugUnitTest :core:data:testDebugUnitTest :core:ui:testDebugUnitTest :app:testDebugUnitTest

# Build Release APK and Play AAB
./gradlew :app:assembleRelease :app:bundleRelease
```

</details>

<div dir="rtl" align="right">

## الترخيص والمساهمة

المشروع مفتوح المصدر تحت رخصة [MIT License](LICENSE). يسعدني استقبال أي تصحيح أو مساهمة عبر [CONTRIBUTING.md](CONTRIBUTING.md)، ويمكنك الاطلاع على تفاصيل الأمان في [SECURITY.md](SECURITY.md) ورخص الخطوط في [docs/fonts-licenses.md](docs/fonts-licenses.md) وسجل التلاوات في [docs/audio-sources.md](docs/audio-sources.md).

</div>
