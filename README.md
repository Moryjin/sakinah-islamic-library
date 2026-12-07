<div dir="rtl" align="right">

<p align="center">
  <img src="core/ui/src/main/res/drawable/sakinah_brand_icon.png" alt="شعار سَكينة — رقّ الأندلس" width="96" />
</p>

<h1 align="center">سَكينة — المكتبة الإسلامية الرقمية (<code>Sakinah v2.2.0</code>)</h1>

<p align="center">
  <strong>إصدار «رقّ الأندلس وسكون المحراب» · القارئ الداخلي للشاملة · المذاهب الأربعة وأهل السنة · مواقيت الصلاة والقبلة · صوت بالخلفية</strong>
</p>

<p align="center">
  <a href="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml"><img src="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml/badge.svg" alt="CI Status" /></a>
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/tag/v2.2.0"><img src="https://img.shields.io/badge/Release-v2.2.0-174E4F?style=flat-square" alt="Release v2.2.0" /></a>
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/download/v2.2.0/sakinah-v2.2.0-kotlin.apk"><img src="https://img.shields.io/badge/Android_APK-4.17_MB-9C661F?style=flat-square&logo=android&logoColor=white" alt="APK 4.17 MB" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.1.20" />
  <img src="https://img.shields.io/badge/Jetpack_Compose-Material_3-174E4F?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Shamela_In--App-49_Books-1B6652?style=flat-square" alt="49 Verified Books" />
  <img src="https://img.shields.io/badge/Privacy-Zero_Ads_%7C_Zero_Tracking-0B1114?style=flat-square" alt="Zero Ads" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue?style=flat-square" alt="MIT License" /></a>
</p>

<p align="center">
  <strong>العربية</strong> ·
  <a href="README_EN.md">English</a> ·
  <a href="https://moryjin.github.io/sakinah-islamic-library/">الموقع التفاعلي المباشر</a> ·
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/tag/v2.2.0">تحميل APK &amp; Play AAB</a> ·
  <a href="#معرض-واجهات-سَكينة-v22">المعرض البصري</a> ·
  <a href="#فهرس-المذاهب-الأربعة-وأهل-السنة-49-مرجعاً-موثّقاً">المذاهب الأربعة</a>
</p>

<p align="center">
  <img src="docs/images/sakinah-v2-hero-banner.png" alt="سَكينة الإصدار v2.2.0 — رقّ الأندلس وسكون المحراب" width="100%" />
</p>

<p align="center">
  <img src="docs/images/divider-andalusian.svg" alt="" width="100%" />
</p>

> [!IMPORTANT]
> **العهد العلمي والبرمجي غير القابل للتفاوض — «لا سند، لا نص» (`No Source, No Text`)**
> محرّك [`SakinahSecurityPolicy`](core/security/src/main/kotlin/com/app/sakinah/core/security/SakinahSecurityPolicy.kt) يمنع برمجياً عرض أي نص شرعي دون بطاقة توثيق مكتملة (`CitationProofCard`) ورابط `HTTPS` ينتمي حصراً إلى قائمة المصادر المعتمدة. خالٍ تماماً من الإعلانات وأدوات التتبع و`RECORD_AUDIO` — ومفحوص آلياً في كل تشغيل لبوابة `GitHub Actions CI`.

---

## معرض واجهات سَكينة `v2.2`

<p align="center">
  <img src="docs/images/sakinah-v22-screens-showcase.png" alt="معرض شاشات سَكينة v2.2 — الرئيسية، قارئ الشاملة الداخلي، الصلاة والقبلة، وصوت الخلفية Media3" width="100%" />
</p>

| التجربة | ماذا تقدّم لك فعلياً داخل التطبيق؟ |
| :--- | :--- |
| **هوية «رقّ الأندلس وسكون المحراب»** | شعار محراب أندلسي ونجمة ثمانية ومصحف مضيء جديد، تخطيط `Bento` غير متماثل للرئيسية، و`3` مظاهر محقّقة بتباين `WCAG AA`: **رقّ الأندلس** (`#F5EFE4` / `#174E4F`) · **سكون المحراب** (`#0B1114` / `#6FE0C8`) · **ليلة السكينة `AMOLED`** (`#050708`). |
| **القارئ الداخلي للمكتبة الشاملة** | قراءة صفحات **٤٨ كتاباً من `shamela.ws`** داخل سَكينة مباشرة مع **فهرس الأبواب القابل للبحث (`TOC`)**، **فصل الحاشية والهوامش (`الحاشية`)**، **القفز لأي صفحة**، **التحكم بحجم الخط**، و**حفظ الصفحة الدقيقة في `Room`**. |
| **مواقيت الصلاة وبوصلة القبلة الحية** | محرّك فلكي محلي يعمل **دون إنترنت** (`6` طرق حساب معتمدة + تبديل وقت العصر الشافعي/الحنفي + `27` مدينة + `GPS` اختياري) مع **بوصلة قبلة حية `60fps`** واهتزاز لطيف عند المحاذاة للكعبة المشرفة والمسافة بالكيلومتر. |
| **صوت بالخلفية وشاشة القفل (`Media3`)** | خدمة `SakinahMediaService` أصلية للاستماع المتواصل مع إغلاق الشاشة وأزرار شاشة القفل و`Bluetooth`، شريط قابل للتوسيع (`±10s`، سرعة `0.75x–1.5x`، تكرار للحفظ `Repeat One`، ومؤقت نوم `15/30/45/60` د) لـ **١١٤ سورة** وتلاوات `CC0`. |
| **المصحف والصحيحان وحصن المسلم والمسبحة** | المصحف بوضعين (**مصحف متصل** / **آية بآية** مع نسخ ومشاركة الآية)، صحيح البخاري (`97` كتاباً)، صحيح مسلم (`57` قسماً)، حصن المسلم، **المسبحة الهادئة بالاهتزاز (`7` أذكار نبوية مسندة)**، وتذكيرات محلية عبر `WorkManager`. |

<p align="center">
  <img src="docs/images/divider-andalusian.svg" alt="" width="100%" />
</p>

## فهرس المذاهب الأربعة وأهل السنة (`49` مرجعاً موثّقاً)

<p align="center">
  <img src="docs/images/sakinah-v22-madhabs-showcase.png" alt="مكتبة المذاهب الفقهية الأربعة وأهل السنة والجماعة والسلفية — 49 كتاباً موثّقاً" width="100%" />
</p>

جميع الكتب التالية محقّقة الروابط حياً ومختبرة آلياً في [`SakinahSecurityUnitTest.kt`](core/security/src/test/kotlin/com/app/sakinah/core/security/SakinahSecurityUnitTest.kt)، وتُقرأ صفحاتها من المكتبة الشاملة **داخل التطبيق مباشرة**:

<details>
<summary><strong>افتح الفهرس الكامل للمراجع الـ ٤٩ الموثّقة (الحنفية · المالكية · الشافعية · الحنبلية · أهل السنة والسلفية)</strong></summary>

| المذهب / القسم | أمهات الكتب الموثّقة داخل سَكينة |
| :--- | :--- |
| **المذهب الحنفي (`9` كتب)** · [الشاملة](https://shamela.ws/category/14) | [الأصل للشيباني](https://shamela.ws/book/6164) · [الخراج لأبي يوسف](https://shamela.ws/book/26333) · [المبسوط للسرخسي](https://shamela.ws/book/5423) · [بدائع الصنائع](https://shamela.ws/book/8183) · [الهداية للمرغيناني](https://shamela.ws/book/11820) · [الاختيار](https://shamela.ws/book/1066) · [تبيين الحقائق](https://shamela.ws/book/23023) · [البحر الرائق](https://shamela.ws/book/12227) · [حاشية ابن عابدين (رد المحتار)](https://shamela.ws/book/21613) |
| **المذهب المالكي (`9` كتب)** · [الشاملة](https://shamela.ws/category/15) | [المدونة الكبرى](https://shamela.ws/book/587) · [الرسالة للقيرواني](https://shamela.ws/book/11373) · [الكافي لابن عبد البر](https://shamela.ws/book/7367) · [بداية المجتهد](https://shamela.ws/book/21739) · [الذخيرة للقرافي](https://shamela.ws/book/1717) · [مواهب الجليل](https://shamela.ws/book/569) · [التاج والإكليل](https://shamela.ws/book/21611) · [الشرح الكبير وحاشية الدسوقي](https://shamela.ws/book/21604) · [بلغة السالك (الصاوي)](https://shamela.ws/book/21607) |
| **المذهب الشافعي (`10` كتب)** · [الشاملة](https://shamela.ws/category/16) | [كتاب الأم للشافعي](https://shamela.ws/book/1655) · [مختصر المزني](https://shamela.ws/book/914) · [الحاوي الكبير للماوردي](https://shamela.ws/book/6157) · [المهذب للشيرازي](https://shamela.ws/book/11813) · [المجموع شرح المهذب](https://shamela.ws/book/2186) · [منهاج الطالبين](https://shamela.ws/book/12096) · [روضة الطالبين](https://shamela.ws/book/499) · [مغني المحتاج](https://shamela.ws/book/11444) · [تحفة المحتاج](https://shamela.ws/book/9059) · [نهاية المحتاج](https://shamela.ws/book/3565) |
| **المذهب الحنبلي (`10` كتب)** · [الشاملة](https://shamela.ws/category/17) | [الجامع لعلوم الإمام أحمد](https://shamela.ws/book/20878) · [عمدة الفقه](https://shamela.ws/book/11315) · [المقنع](https://shamela.ws/book/19233) · [الكافي لابن قدامة](https://shamela.ws/book/21731) · [المغني لابن قدامة](https://shamela.ws/book/6910) · [الإنصاف للمرداوي](https://shamela.ws/book/19228) · [زاد المستقنع](https://shamela.ws/book/11230) · [الروض المربع](https://shamela.ws/book/147658) · [كشاف القناع](https://shamela.ws/book/21642) · [الشرح الممتع لابن عثيمين](https://shamela.ws/book/10649) |
| **أهل السنة والجماعة والسلف (`11` مرجعاً)** · [الشاملة](https://shamela.ws/category/1) | [أصول السنة للإمام أحمد](https://shamela.ws/book/6418) · [شرح السنة للمزني](https://shamela.ws/book/6484) · [الإيمان لأبي عبيد](https://shamela.ws/book/11316) · [السنة لعبد الله بن أحمد](https://shamela.ws/book/323) · [العقيدة الطحاوية (الألباني)](https://shamela.ws/book/9568) · [لمعة الاعتقاد](https://shamela.ws/book/30855) · [العقيدة الواسطية](https://shamela.ws/book/22665) · [التدمرية](https://shamela.ws/book/22666) · [تيسير العزيز الحميد (شرح كتاب التوحيد)](https://shamela.ws/book/2378) · [شرح الأصول الثلاثة](https://shamela.ws/book/17774) · [موسوعة فتاوى الشيخ ابن باز](https://binbaz.org.sa/categories/fiqhi) |

</details>

<p align="center">
  <img src="docs/images/divider-andalusian.svg" alt="" width="100%" />
</p>

## القفزة المعمارية (`Expo v1` ← `Native Kotlin v2.2`)

| المحور | الجيل الأول (`v1.0.15` — Expo / RN) | الجيل الثاني (`v2.2.0` — Native Kotlin) |
| :--- | :--- | :--- |
| **المحرك والواجهة** | `Expo SDK 54` + `React Native` + جسر JS | **`Kotlin 2.1.20` + `Jetpack Compose Material 3` أصيل بالكامل** |
| **حجم الحزمة (`APK`)** | حزمة JS/Hermes ضخمة (`~55 MB`) | **`4.17 MB` فقط (مضغوطة بـ `R8` مع 6 خطوط عربية مدمجة!)** |
| **الهندسة المعمارية** | مشروع أحادي | **6 وحدات Gradle معزولة**: `model`, `security`, `database`, `data`, `ui`, `app` |
| **قراءة كتب التراث** | روابط متصفح فقط | **قارئ داخلي متكامل لصفحات المكتبة الشاملة (TOC + هوامش + حفظ الصفحة)** |
| **مواقيت الصلاة والقبلة** | غير متوفرة | **محرّك فلكي دون إنترنت (6 طرق + 27 مدينة + GPS) + بوصلة حية 60fps** |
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
    MOD[":core:model — Serializable Library, 49 Four Madhabs Books, Prayer/City, Quran & Audio Models"]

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
| [**`sakinah-v2.2.0-play.aab`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v2.2.0/sakinah-v2.2.0-play.aab) | حزمة النشر الرسمية لـ `Google Play` | **`7.71 MB`** | `A84A504E46D2F7E4C4DD1DA2242492A45A23BCC320E081AC1E196B76209F1EAF` |

### البناء والتشغيل للمطورين

</div>

```bash
# تشغيل جميع اختبارات الوحدات الست (الأمان + الشاملة + مواقيت الصلاة والقبلة + منطق التطبيق)
./gradlew :core:model:test :core:security:test :core:database:testDebugUnitTest :core:data:testDebugUnitTest :app:testDebugUnitTest

# بناء حزمتي الإصدار Release APK و Google Play AAB
./gradlew :app:assembleRelease :app:bundleRelease
```

<div dir="rtl" align="right">

---

## الأرشيف، الأمان، والترخيص

- **أرشيف الجيل الأول (`Expo v1.0.15`)**: محفوظ بالكامل على الفرع [`archive/expo-v1`](https://github.com/Moryjin/sakinah-islamic-library/tree/archive/expo-v1).
- **الترخيص والمساهمة**: مفتوح المصدر بالكامل برخصة **[MIT License](LICENSE)** — نرحّب بمساهماتكم عبر [CONTRIBUTING.md](CONTRIBUTING.md) وسياسة الأمان في [SECURITY.md](SECURITY.md).

</div>
