<div dir="rtl" align="right">

<p align="center">
  <img src="website/assets/icon.png" alt="شعار سَكينة v4.0.0" width="112" height="112" />
</p>

<h1 align="center">سَكينة (<code>Sakinah v4.0.0</code>)</h1>

<p align="center">
  مكتبة إسلامية عربية مفتوحة المصدر لأندرويد، مبنية حول قاعدة «لا سند، لا نص»، دون إعلانات أو تتبّع أو ذكاء اصطناعي.
</p>

<p align="center">
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest"><img src="https://img.shields.io/badge/Download_APK-v4.0.0-105455?style=for-the-badge&logo=android&logoColor=white" alt="Download APK v4.0.0" /></a>
  <a href="https://moryjin.github.io/sakinah-islamic-library/"><img src="https://img.shields.io/badge/Website-Live_Site-9C6418?style=for-the-badge&logo=githubpages&logoColor=white" alt="Live Site" /></a>
  <a href="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/Moryjin/sakinah-islamic-library/ci.yml?branch=main&style=for-the-badge&label=Kotlin%20CI&color=1B6652" alt="CI Status" /></a>
</p>

<p align="center">
  <strong>العربية</strong> ·
  <a href="README_EN.md">English</a> ·
  <a href="https://moryjin.github.io/sakinah-islamic-library/">الموقع الرسمي</a> ·
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest">تحميل v4.0.0</a> ·
  <a href="#offline-matrix">ما يعمل أوفلاين</a> ·
  <a href="#madhabs">فهرس الكتب (48+1)</a> ·
  <a href="#privacy-audit">الخصوصية والتوثيق</a>
</p>

<p align="center">
  <img src="docs/images/sakinah-v4-showcase.png" alt="لقطات حقيقية لتطبيق سَكينة v4.0.0 في الوضع المظلم والنهاري وعلى التابلت" width="100%" />
</p>

## قاعدة «لا سند، لا نص» وحدودها بوضوح

بُني تطبيق سَكينة على مبدأ بسيط: أي نص ديني يظهر أمامك يجب أن يرافقه مصدره. يفرض ملف [`SakinahSecurityPolicy`](core/security/src/main/kotlin/com/app/sakinah/core/security/SakinahSecurityPolicy.kt) وجود بطاقة إسناد مكتملة (`CitationProofCard`) ورابط `HTTPS` ينتمي حصراً إلى قائمة النطاقات المعتمدة (`DEFAULT_ALLOWED_HOSTS`).

لكن من الأمانة توضيح أمرين مهمين:
- بطاقة التوثيق تثبت نسبة النص إلى مصدره الرقمي المعتمد، لكنها لا تضمن بذاتها المطابقة الحرفية المطلقة للطبعة الورقية أو خلوّ المصدر الوسيط من أي خطأ مطبعي. تفاصيل مصادر المصحف والحديث موثّقة بالكامل في [`SECURITY.md`](SECURITY.md).
- التطبيق نفسه خالٍ تماماً من الإعلانات والتحليلات وحسابات المستخدمين. غير أن فتح الكتب في قارئ الشاملة أو بثّ التلاوات عبر الإنترنت يعني أن جهازك يتصل مباشرة بالموقع المستضيف (مثل `shamela.ws`)، فيرى ذلك الموقع عنوان `IP` والمسار المطلوب فقط. التفاصيل الكاملة في [قسم الخصوصية أدناه](#privacy-audit).

## أبرز ما في سَكينة `v4.0.0`

يضيف الإصدار `v4.0.0` مظهرين جديدين للزجاج السائل (مظلم ونهاري) مع الإبقاء على المظاهر الكلاسيكية الثلاثة (رقّ الأندلس، سكون المحراب، وليلة السكينة `AMOLED`)، إلى جانب دعم الشاشات الكبيرة والتابلت (`>= 600dp`) بشريط تنقّل جانبي ثابت (`SakinahTabletNavigationRail`)، واستجابة لمسية هادئة على الأزرار والبطاقات، وأيقونة جديدة بتوقيع إصدار دائم `RSA-2048` (`SHA-256: 09:98:54:CA:88:D1:4E:4B:BD:14:5C:3C:C6:17:33:24:C7:CF:A4:31:CD:89:6A:DD:CA:04:18:85:08:ED:C8:2F`)، مع فحص آلي في `CI` يضمن خلو المشروع من أي مكتبات ذكاء اصطناعي.

أما تجربة القراءة والعبادة اليومية داخل التطبيق فتشمل:
- **القبة الفلكية ومواقيت الصلاة والقبلة**: محرّك فلكي محلي (`Jean Meeus`) يعمل دون إنترنت لـ `6` طرق حساب و`27` مدينة (مع `GPS` اختياري) وتبديل العصر الشافعي والحنفي، مع قوس سماوي حي (`60fps`) يتتبع مسار الشمس والهلال، وتاريخ هجري محلي، وبوصلة قبلة مغناطيسية (`±4.5°`) تهتز بلطف عند المحاذاة.
- **المصحف ومخطط الختمة ووضع الحفظ**: قراءة بالرسم العثماني بوضع المصحف المتصل أو آية بآية، مع خطة ختمة لـ `15` أو `30` أو `60` يوماً، ووضع حفظ (`Hifz Mode`) يخفي الآيات ويكشفها بالضغط عند المراجعة، وإمكانية تصميم بطاقات آيات وأحاديث (`1080×1350 PNG`) بأربعة قوالب للمشاركة عبر `FileProvider`.
- **الصحيحان وحصن المسلم والمسبحة**: صحيح البخاري (`97` كتاباً)، وصحيح مسلم (`57` قسماً)، وبطاقات أذكار حصن المسلم، ومسبحة خرز حركية (`60fps`) بـ `7` أذكار نبوية مسندة، وتذكيرات محلية عبر `WorkManager`.
- **قارئ المكتبة الشاملة الداخلي**: تصفّح `48` كتاباً من `shamela.ws` داخل التطبيق مع فهرس الأبواب (`TOC`)، وفصل الحاشية، والبحث داخل الصفحة، وحفظ رقم الصفحة في `Room`، ونسخ النص مع السند، مع زر دائم لفتح الصفحة في المتصفح الخارجي.
- **التلاوات بالخلفية (`Media3`)**: استماع متواصل لـ `114` سورة مع إغلاق الشاشة وأزرار شاشة القفل و`Bluetooth`، وسرعة تشغيل `0.75x` إلى `1.5x`، وتكرار للحفظ، ومؤقت نوم (`15 / 30 / 45 / 60` دقيقة).

<p align="center">
  <img src="docs/images/sakinah-v22-screens-showcase.png" alt="شاشات سَكينة الرئيسية وقارئ الشاملة ومواقيت الصلاة والقبلة ومشغّل الصوت" width="100%" />
</p>

<a id="offline-matrix"></a>
## ماذا يعمل دون إنترنت، وماذا يحتاج اتصالاً أو تنزيلاً؟

حجم حزمة التثبيت `APK` هو `4.57 MB` فقط لأن المصحف الكامل والصحيحين والتلاوات لا تُدمج مسبقاً داخل المثبّت، بل تُجلب عند الحاجة أو تُنزّل مرة واحدة لحفظها محلياً:

| القسم أو الميزة | يعمل أوفلاين فور التثبيت؟ | يُنزّل مرة واحدة محلياً؟ | يحتاج إنترنت حي؟ |
| :--- | :---: | :---: | :---: |
| مواقيت الصلاة (`27` مدينة + `GPS`) وبوصلة القبلة `60fps` | نعم (محلي بالكامل) | لا يلزم | لا |
| المسبحة التفاعلية (`7` أذكار مسندة) والتذكيرات (`WorkManager`) | نعم (محلي بالكامل) | لا يلزم | لا |
| المكتبة الأساسية المدمجة (`sakinah_library_v2.json`) والمحفوظات (`Room`) | نعم | لا يلزم | لا |
| القرآن الكريم كاملاً (`114` سورة، رسم عثماني) | لا (يُجلب عند فتح السورة) | نعم (`pack:quran` من `api.alquran.cloud`) | قبل تنزيل الحزمة فقط |
| صحيح البخاري (`97` كتاباً) وصحيح مسلم (`57` قسماً) | لا (يُجلب عند التصفح) | نعم (`pack:bukhari` و`pack:muslim` من `jsDelivr`) | قبل تنزيل الحزمتين فقط |
| التلاوات الصوتية (`114` سورة + مختارات ويكيميديا) | لا (بث حي) | نعم (تنزيل كل سورة في `sakinah_audio`) | للبث أو التنزيل الأول |
| أبواب حصن المسلم الكاملة (`hisnmuslim.com`) | لا (ذاكرة الجلسة فقط) | لا | نعم |
| قارئ الشاملة الداخلي (`48` كتاباً من `shamela.ws`) | لا (ذاكرة الجلسة فقط) | لا | نعم |
| الروابط الخارجية (`binbaz.org.sa`, `sunnah.com`, `dorar.net`) | لا | لا | نعم (متصفح خارجي) |

<a id="madhabs"></a>
## فهرس المذاهب الأربعة والعقيدة الأثرية (`48` كتاباً + `1` مرجع خارجي)

<p align="center">
  <img src="docs/images/sakinah-v22-madhabs-showcase.png" alt="فهرس المذاهب الفقهية الأربعة والعقيدة الأثرية في سَكينة" width="100%" />
</p>

يضم الفهرس `49` مرجعاً في المجموع: `48` كتاباً مستضافاً على `shamela.ws` تُقرأ داخل قارئ التطبيق (`9` حنفية، `9` مالكية، `10` شافعية، `10` حنبلية، و`10` في العقيدة الأثرية)، بالإضافة إلى مرجع واحد خارجي هو [موسوعة فتاوى الشيخ ابن باز](https://binbaz.org.sa/categories/fiqhi) على `binbaz.org.sa` يُفتح في المتصفح.

اخترنا تسمية القسم الخامس بدقة **«العقيدة الأثرية ومنهج السلف»** بدلاً من التعميم بـ «أهل السنة والجماعة»، لأن المراجع الـ `11` المدرجة فيه تنتمي تحديداً إلى مدرسة الحديث والأثر، مع التقدير الكامل لوجود جمهور واسع من أهل السنة على المنهجين الأشعري والماتريدي. نرحّب بأي مساهمة (`PR`) موثّقة تضيف أقساماً مستقلة ومعنونة بوضوح للمتون الأشعرية والماتريدية المعتمدة.

وبالنسبة للاختبارات، فقد جرى التحقق اليدوي من الروابط وقت إعداد الفهرس، بينما تعمل اختبارات الوحدات الآلية في [`SakinahSecurityUnitTest.kt`](core/security/src/test/kotlin/com/app/sakinah/core/security/SakinahSecurityUnitTest.kt) دون اتصال شبكي لفحص صيغة `HTTPS`، وقائمة النطاقات المعتمدة، وتفرّد المعرّفات، واكتمال بيانات كل كتاب، والتوزيع الدقيق (`48 + 1`).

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
## مصادر التلاوات الصوتية ورخصها الفعلية

ليست كل التلاوات في التطبيق تحت رخصة `CC0`. تفاصيل كل مقطع ورابطه المباشر محفوظة في [`docs/audio-sources.md`](docs/audio-sources.md):

| المجموعة | القارئ أو المقطع | المصدر | الرخصة الفعلية |
| :--- | :--- | :--- | :--- |
| المصحف المرتّل (`114` سورة) | مشاري راشد العفاسي (`ar.alafasy`) · عبد الباسط عبد الصمد (`ar.abdulbasitmurattal`) · عبد الله بصفر (`ar.abdullahbasfar`) | `cdn.islamic.network` (`Al Quran Cloud`) | **ليست `CC0`**: بث عبر واجهة `Islamic Network` المجانية للاستماع الشخصي غير التجاري دون إقرار `CC0`. |
| مختارات ويكيميديا (`3` ملفات) | الفاتحة (`Ibrahimmusa4`) · الفاتحة بأسلوب حمزة الكوفي (`PeaceSeekers`) · آية الكرسي، سعود الشريم (`StroveAnimations`) | `Wikimedia Commons` | **`CC0 1.0`** *(ملف الشريم مرفوع من طرف ثالث ويُنصح بمراجعة حقوقه قبل أي استخدام تجاري)*. |
| مختارات ويكيميديا (`1` ملف) | آية الكرسي، الشيخ ماهر المعيقلي (`Science&Vérité`) | `Wikimedia Commons` | **`CC BY-SA 4.0`** *(يتطلب الإسناد والمشاركة بالمثل، ليست `CC0`)*. |
| مختارات ويكيميديا (`1` ملف) | البقرة `256`، الشيخ عبد الرحمن السديس (`Fauzan`) | `Wikimedia Commons` | **`CC BY 4.0`** *(يتطلب الإسناد، ليست `CC0`)*. |

<a id="privacy-audit"></a>
## الخصوصية وشروط الاستخدام

لا يجمع التطبيق أي بيانات تحليلية ولا يعرض إعلانات ولا يطلب إنشاء حساب. عند فتح كتاب في قارئ الشاملة الداخلي، يتصل جهازك مباشرة بخادم `shamela.ws` عبر `HTTPS`، فيرى الموقع عنوان `IP` الخاص بك ورقم الكتاب والصفحة التي تقرؤها. وينطبق الأمر نفسه عند جلب النصوص أو التلاوات من `api.alquran.cloud` أو `cdn.jsdelivr.net` أو `hisnmuslim.com` أو `cdn.islamic.network` أو `upload.wikimedia.org`.

وقبل أي نشر تجاري أو رفع على `Google Play`، يجب مراجعة شروط استخدام موقع `shamela.ws` وحقوق التلاوات والحصول على الأذونات اللازمة (أو الاكتفاء بزر فتح الصفحة في المتصفح الخارجي الموجود داخل القارئ). جدول الصلاحيات الكامل، بما فيها صلاحية الموقع الاختيارية `ACCESS_COARSE_LOCATION` للقبلة والصلاة، مشروح في [`SECURITY.md`](SECURITY.md).

## التحميل والتحقق (`v4.0.0`)

| الحزمة | الاستخدام | الحجم | البصمة (`SHA-256`) |
| :--- | :--- | :--- | :--- |
| [**`sakinah-v4.0.0-kotlin.apk`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v4.0.0/sakinah-v4.0.0-kotlin.apk) | التثبيت المباشر على أندرويد `7.0+` | `4.57 MB` | `08e0771cc6e1c28554fbe9f2380c4ff1c5d98155e1fd9126bc7dd21e0417dee0` |
| [**`sakinah-v4.0.0-play.aab`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v4.0.0/sakinah-v4.0.0-play.aab) | حزمة `Google Play` *(راجع تنبيه الشاملة والتلاوات في `SECURITY.md` قبل النشر)* | `8.21 MB` | `74cf3879bf7c10abc8521fd07b9071ea191643283ef46fed9b9efb654a2ad9f4` |

</div>

<details>
<summary>Build, tests &amp; module architecture (for developers)</summary>

Sakinah is built with `Kotlin 2.1.20` and `Jetpack Compose Material 3` across 6 Gradle modules (`:app`, `:core:ui`, `:core:data`, `:core:database`, `:core:security`, `:core:model`), using `Room SQLite`, `DataStore`, `WorkManager`, and `Media3`. The legacy `Expo v1.0.15` codebase is archived on [`archive/expo-v1`](https://github.com/Moryjin/sakinah-islamic-library/tree/archive/expo-v1).

```mermaid
flowchart TD
    APP[":app - MainActivity, Bento Home, ShamelaReader, PrayerQibla, Media3 Service, WorkManager"]
    UI[":core:ui - Liquid Glass & Classic Themes, Canvas Geometry, CitationProofCard, Audio Sheet"]
    DATA[":core:data - ShamelaReaderRepository, PrayerAndQiblaEngine, Quran/Bukhari/Muslim/Hisn Repo, DownloadManager"]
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
# Run offline unit tests across all modules
./gradlew :core:model:test :core:security:test :core:database:testDebugUnitTest :core:data:testDebugUnitTest :app:testDebugUnitTest

# Build Release APK and Play AAB
./gradlew :app:assembleRelease :app:bundleRelease
```

</details>

<div dir="rtl" align="right">

## الترخيص والمساهمة

التطبيق مفتوح المصدر برخصة [MIT License](LICENSE). نرحّب بالمساهمات عبر [CONTRIBUTING.md](CONTRIBUTING.md)، ويمكنك مراجعة تفاصيل الأمان والخصوصية في [SECURITY.md](SECURITY.md) وسجل التلاوات في [docs/audio-sources.md](docs/audio-sources.md).

</div>
