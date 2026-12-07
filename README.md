<div dir="rtl" align="right">

# سَكينة — المكتبة الإسلامية الرقمية (`Sakinah v2.1.0`)

<p align="center">
  <img src="docs/images/sakinah-v2-hero-banner.png" alt="سَكينة الإصدار الثاني الأصيل — المكتبة الإسلامية الرقمية" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml"><img src="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml/badge.svg" alt="CI Status" /></a>
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest"><img src="https://img.shields.io/github/v/release/Moryjin/sakinah-islamic-library?color=0F5B4C&label=Release" alt="Latest Release" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.1.20" />
  <img src="https://img.shields.io/badge/Jetpack_Compose-Material_3-0F5B4C?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Policy-No_Source_No_Text-C3944B" alt="No Source No Text" />
  <img src="https://img.shields.io/badge/Privacy-Zero_Ads_%7C_Zero_Tracking-1D6B4A" alt="Zero Ads" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="MIT License" /></a>
</p>

<p align="center">
  <strong>العربية</strong> · <a href="README_EN.md">English</a> · <a href="https://moryjin.github.io/sakinah-islamic-library/">الموقع التعريفي المباشر</a> · <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest">تحميل APK / Play AAB</a>
</p>

---

## الرؤية وميثاق التوثيق («لا سند، لا نص»)

**سَكينة (`Sakinah`)** مكتبة إسلامية عربية مفتوحة المصدر، صُممت لقراءة هادئة وموثوقة دون إعلانات أو تتبع أو تشويش.
في **الإصدار الثاني (`v2.0.0`)** انتقل التطبيق نقلةً جذريةً كاملة من `Expo / React Native` (المحفوظ سليماً على الفرع [`archive/expo-v1`](https://github.com/Moryjin/sakinah-islamic-library/tree/archive/expo-v1)) إلى **تطبيق أندرويد أصيل بـ `Kotlin 2.1` و `Jetpack Compose Material 3`** مقسّم إلى **6 وحدات `Gradle` معمارية**.

> [!IMPORTANT]
> **القاعدة التأسيسية الملزمة برمجياً (`SakinahSecurityPolicy`)**:
> لا يُعرض أي نص شرعي داخل سَكينة دون بطاقة مصدر مكتملة (`CitationProofCard`) ورابط `HTTPS` ينتمي حصراً إلى قائمة المصادر العشرة المعتمدة. لا اختلاق لأحاديث، ولا نسب قراءات دون مصدر وترخيص صريح، ولا إعلانات ولا تتبع.

---

## ما الجديد في الجيل الثاني (`v2.0.0` — النقلة النوعية)

| المحور | الجيل الأول (`v1.0.15` — Expo / RN) | الجيل الثاني (`v2.0.0` — Native Kotlin) |
| :--- | :--- | :--- |
| **المحرك والواجهة** | `Expo SDK 54` + `React Native` + جسر JS | **`Kotlin 2.1.20` + `Jetpack Compose Material 3` أصيل بالكامل** |
| **الهندسة المعمارية** | مشروع أحادي | **6 وحدات معزولة**: `:core:model`, `:core:security`, `:core:database`, `:core:data`, `:core:ui`, `:app` |
| **قاعدة البيانات والحالة** | `AsyncStorage` | **`Room SQLite` للمحفوظات والتنزيلات + `DataStore` لإعدادات القراءة والورد** |
| **مشغّل التلاوات الصوتية** | `expo-audio` | **`AndroidX Media3 ExoPlayer`** مع شريط مصغّر عائم وتشغيل تلقائي للملفات المحلية |
| **مدير التنزيلات (Offline)** | تنزيل عبر جسر JS | **محرك `OkHttp` أصيل** مع تحقق `HTTP` + `MIME` + `JSON` + أسماء ملفات قصيرة آمنة |
| **التذكيرات المحلية** | `expo-notifications` | **`AndroidX WorkManager` + `NotificationChannel`** تعمل محلياً دون خادم |
| **المظاهر والتباين** | فاتح + داكن | **3 مظاهر محققة بتباين `WCAG AA`**: نهاري عاجي (`#FAF7F0`) · ليلي زمردي (`#071511`) · `AMOLED` (`#000000`) |
| **التحقق وبناء الإصدار** | بناء يدوي | **اختبارات `JUnit` آلية متعددة الوحدات + بوابة `GitHub Actions CI` لإنتاج `APK` و `Google Play AAB`** |

---

## المعمارية متعددة الوحدات (`6-Module Architecture`)

</div>

```mermaid
flowchart TD
    APP[":app — MainActivity, NavHost, ViewModel, Compose Screens, Media3 Audio, WorkManager"]
    UI[":core:ui — SakinahTheme (Light/Dark/AMOLED), Arabic Fonts, CitationProofCard, MiniPlayer"]
    DATA[":core:data — SakinahLibraryLoader, Online Repo (Quran/Bukhari/Muslim/Hisn), DownloadManager"]
    DB[":core:database — Room SQLite (Bookmarks & Downloads) + DataStore (Settings & Ward)"]
    SEC[":core:security — SakinahSecurityPolicy (HTTPS Allowlist, Citation Gate, WCAG Contrast)"]
    MOD[":core:model — Serializable Library, Quran, Hadith, Adhkar, Download & Settings Models"]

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

---

## الأصول العلمية والمزايا الكاملة (`v2.1.0`)

1. **تشغيل الصوت في الخلفية وشاشة القفل (`Media3 MediaSessionService`)**: استماع متواصل مع إغلاق الشاشة وإشعارات النظام و`Bluetooth`، مع شريط مصغّر قابل للتوسيع (`ModalBottomSheet`) يتضمن **شريط تمرير زمني**، **تقديم/رجوع ±10 ثوانٍ**، **التحكم بالسرعة (`0.75x–1.5x`)**، **التكرار للحفظ (`Repeat One`)**، و**مؤقت النوم التلقائي (`15/30/45/60` دقيقة)** لـ **١١٤ سورة** بأصوات العفاسي وعبد الباسط وعبد الله بصفر (`AlQuran Cloud CDN`) والتلاوات المرخّصة `CC0`.
2. **مكتبة المذاهب الفقهية الأربعة وأهل السنة والجماعة والسلفية (٤٩ مرجعاً أصيلاً موثّقاً)**:
   - **المذهب الحنفي (٩ أمهات كتب)**: الأصل، الخراج، المبسوط، بدائع الصنائع، الهداية، الاختيار، تبيين الحقائق، البحر الرائق، حاشية ابن عابدين (`رد المحتار`).
   - **المذهب المالكي (٩ أمهات كتب)**: المدونة الكبرى، رسالة ابن أبي زيد، الكافي لابن عبد البر، بداية المجتهد، الذخيرة، مواهب الجليل، التاج والإكليل، الشرح الكبير وحاشية الدسوقي، بلغة السالك.
   - **المذهب الشافعي (١٠ أمهات كتب)**: الأم، مختصر المزني، الحاوي الكبير، المهذب، المجموع شرح المهذب، منهاج الطالبين، روضة الطالبين، مغني المحتاج، تحفة المحتاج، نهاية المحتاج.
   - **المذهب الحنبلي (١٠ أمهات كتب)**: الجامع لعلوم الإمام أحمد، عمدة الفقه، المقنع، الكافي، المغني لابن قدامة، الإنصاف، زاد المستقنع، الروض المربع، كشاف القناع، الشرح الممتع.
   - **أهل السنة والجماعة والسلف الصالح (١١ مرجعاً أصيلاً)**: أصول السنة للإمام أحمد، شرح السنة للمزني، الإيمان لأبي عبيد، السنة لعبد الله بن أحمد، العقيدة الطحاوية، لمعة الاعتقاد، العقيدة الواسطية، التدمرية، تيسير العزيز الحميد (شرح كتاب التوحيد)، شرح الأصول الثلاثة، وموسوعة فتاوى الشيخ ابن باز.
3. **المصحف الشريف بوضعين للقراءة (١١٤ سورة بالرسم العثماني)**: التبديل الفوري بين **وضع المصحف المتصل (`Mushaf Flow`)** و**وضع البطاقات آية بآية** مع نسخ ومشاركة الآية بمرجعها، والتشغيل الصوتي المباشر وتنزيل `MP3` لكل سورة، والانتقال السريع للسورة التالية والسابقة.
4. **واجهة جديدة وهوية بصرية إسلامية أصيلة + المسبحة الهادئة**: بطاقة ترحيب ذكية حسب وقت اليوم بخلفية هندسية إسلامية مرسومة بـ `Compose Canvas`، **إشراقة اليوم الموثّقة**، و**المسبحة التفاعلية** بـ `7` أذكار نبوية مسندة وحلقة تقدم واهتزاز لطيف (`Haptic Feedback`) وعدّاد يومي محفوظ.
5. **صحيح البخاري (٩٧ كتاباً) وصحيح مسلم (٥٧ قسماً) وحصن المسلم والتنزيلات دون إنترنت**: فهرسة كاملة مع روابط تحقق مباشرة، وحزم قراءة وتلاوات دون إنترنت، وتذكيرات محلية عبر `WorkManager`.

---

## المصادر العشرة المعتمدة في القائمة البيضاء (`HTTPS Allowlist`)

| المصدر | النطاق العلمي | النطاق المسموح |
| :--- | :--- | :--- |
| **مجمع الملك فهد / مصحف المدينة** | النص القرآني بالرسم العثماني والقراءات | `qurancomplex.gov.sa` |
| **مصحف جامعة الملك سعود** | المصحف الإلكتروني وكتب التفسير المعتمدة | `quran.ksu.edu.sa` |
| **AlQuran Cloud** | واجهة النص العثماني للسور الـ ١١٤ والحزمة الكاملة | `api.alquran.cloud` |
| **موسوعة الدرر السنية** | تخريج الأحاديث والأسانيد والحكم والدرجة | `dorar.net` |
| **Sunnah.com & Fawaz Hadith API** | صحيح البخاري (٩٧ كتاباً) وصحيح مسلم (٥٧ قسماً) | `sunnah.com`, `cdn.jsdelivr.net` |
| **حصن المسلم** | أبواب الأذكار والأدعية المأثورة | `hisnmuslim.com` |
| **المكتبة الشاملة** | مراجع العقيدة والفقه والتفسير والسيرة والتزكية | `shamela.ws` |
| **موقع الشيخ ابن باز** | الفتاوى والبحوث والفوائد العلمية الموثّقة | `binbaz.org.sa` |
| **Wikimedia Commons & CC** | التلاوات الصوتية المرخّصة صراحة (`CC0`) | `commons.wikimedia.org`, `upload.wikimedia.org`, `creativecommons.org` |

---

## الخصوصية والأذونات الدنيا

- **الأذونات المطلوبة فقط**: `INTERNET` و `ACCESS_NETWORK_STATE` (للمحتوى المباشر والتنزيلات من النطاقات الموثّقة) و `POST_NOTIFICATIONS` (اختياري للتذكيرات المحلية فقط).
- **بلا `RECORD_AUDIO`**، **بلا `AD_ID`**، **بلا إعلانات**، **بلا تتبع**، **بلا حسابات إجبارية** — ويتم التحقق من ذلك تلقائياً في كل تشغيل لـ `GitHub Actions CI`.

---

## البناء والتشغيل المحلي (`Build & Test`)

</div>

```bash
# تشغيل جميع اختبارات الوحدات (الأمان + سلامة التوثيق + منطق التطبيق)
./gradlew :core:model:test :core:security:test :core:database:testDebugUnitTest :core:data:testDebugUnitTest :app:testDebugUnitTest

# بناء حزمة Android APK و Google Play AAB للإصدار
./gradlew :app:assembleRelease :app:bundleRelease
```

<div dir="rtl" align="right">

---

## الأرشيف والترخيص

- تم الحفاظ على الجيل الأول (`Expo / React Native v1.0.15`) كاملاً على الفرع [`archive/expo-v1`](https://github.com/Moryjin/sakinah-islamic-library/tree/archive/expo-v1).
- المشروع مرخّص بالكامل تحت رخصة **[MIT License](LICENSE)** — المساهمات العلمية والتقنية مرحّب بها عبر [CONTRIBUTING.md](CONTRIBUTING.md) و [SECURITY.md](SECURITY.md).

</div>
