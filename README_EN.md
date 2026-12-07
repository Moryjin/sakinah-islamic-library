<p align="center">
  <img src="core/ui/src/main/res/drawable/sakinah_brand_icon.png" alt="Sakinah Brand Icon" width="112" height="112" />
</p>

<h1 align="center">Sakinah — Verified Digital Islamic Library (<code>v3.0.0</code>)</h1>

<p align="center">
  <strong>Astronomical Sanctuary Edition · Live 60fps Solar/Lunar Sky Dome · Physical Gliding Tasbih Beads · Smart Khatmah Planner &amp; Hifz Tap-to-Reveal Mode · 1080×1350 PNG Verse/Hadith Art Cards · Tactile Dhikr Deck · Shamela Citation Copy</strong>
</p>

<p align="center">
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest"><img src="https://img.shields.io/badge/Download_APK-v3.0.0-174E4F?style=for-the-badge&logo=android&logoColor=white" alt="Download APK v3.0.0" /></a>
  <a href="https://moryjin.github.io/sakinah-islamic-library/"><img src="https://img.shields.io/badge/Website-Live_Showcase-9C661F?style=for-the-badge&logo=githubpages&logoColor=white" alt="Live Showcase" /></a>
  <a href="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/Moryjin/sakinah-islamic-library/ci.yml?branch=main&style=for-the-badge&label=Kotlin%20CI&color=1B6652" alt="CI Status" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin 2.1.20" />
  <img src="https://img.shields.io/badge/Sources-48_Shamela_%2B_1_BinBaz-174E4F?style=for-the-badge" alt="48 Shamela + 1 BinBaz" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-0B1114?style=for-the-badge" alt="MIT License" /></a>
</p>

<p align="center">
  <a href="README.md">العربية</a> ·
  <strong>English</strong> ·
  <a href="https://moryjin.github.io/sakinah-islamic-library/">Live Interactive Showcase</a> ·
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest">Download APK &amp; Play AAB (v3.0.0)</a> ·
  <a href="#offline-matrix">Offline Matrix</a> ·
  <a href="#audio-licenses">Audio Licenses</a> ·
  <a href="#privacy-and-provenance">Privacy &amp; Provenance</a>
</p>

<p align="center">
  <img src="docs/images/sakinah-v2-hero-banner.png" alt="Sakinah v2.2.0 Andalusian Sanctuary Hero Banner" width="100%" />
</p>

> [!IMPORTANT]
> **"No Source, No Text" (`لا سند، لا نص`) — What It Guarantees & What It Does Not**
> - [`SakinahSecurityPolicy`](core/security/src/main/kotlin/com/app/sakinah/core/security/SakinahSecurityPolicy.kt) enforces that every religious item carries structured attribution fields (`CitationProofCard`) pointing to an allowlisted HTTPS domain.
> - **Attribution ≠ Absolute Textual Fidelity**: A citation card proves that text is attributed to a named allowlisted source — it does **not** guarantee zero upstream typos or 100% parity with a printed critical edition. Exact upstream text sources are documented in [`SECURITY.md`](SECURITY.md).
> - **Privacy Caveat**: Sakinah itself contains zero ads, zero analytics, and zero developer tracking. However, fetching pages in the in-app Shamela reader or streaming online content exposes your IP address and requested path directly to the third-party host (`shamela.ws`, `api.alquran.cloud`, `cdn.jsdelivr.net`, `hisnmuslim.com`, `cdn.islamic.network`, or `upload.wikimedia.org`).

---

## What's New in `Sakinah v3.0.0`

- **Live Solar/Crescent Sky Dome (`LiveSolarArcSkyDome`) & Offline Hijri Date**: 60fps Canvas sky arc tracking sun/crescent position between Sunrise & Maghrib with rolling countdown digits (`SakinahRollingNumber`).
- **Magnetic Qibla Compass Lock (`±4.5°`)**: Shortest-arc angular delta (`359° ↔ 0°` wrap-safe), emerald-gold halo, and haptic lock feedback.
- **Smart Khatmah Planner & Hifz Blur Mode**: Configurable `15 / 30 / 60`-day reading pace (Juz + daily page target) and tap-to-reveal Ayah veiling for memorization review.
- **Shareable `1080×1350` PNG Verse & Hadith Art Cards**: 4 ornamental themes (`Emerald Night`, `Gold Parchment`, `Andalusian Marble`, `Deep Obsidian`) exported securely via `FileProvider`.
- **Physical Gliding Beaded Tasbih (`60fps`) & Tactile Hisn al-Muslim Dhikr Deck**: Spring-gliding prayer beads + full-focus dhikr card deck with haptic countdown and auto-advance.
- **Upgraded In-App Shamela Reader**: Top linear progress bar, instant in-page paragraph filter, and one-tap citation-formatted copy.

---

## Visual Showcase (`v3.0.0`)

<p align="center">
  <img src="docs/images/sakinah-v22-screens-showcase.png" alt="Sakinah v2.2.0 Four Screens Showcase" width="100%" />
</p>

---

<a id="offline-matrix"></a>
## Offline vs. Downloadable vs. Online Matrix

Because the native APK is only **`4.17 MB`**, large multi-megabyte text corpora and audio recitations are fetched on demand or downloaded locally rather than bundled inside the installer:

| Feature / Corpus | Works 100% Offline Out-of-the-Box? | Downloadable & Cached Locally? | Requires Live Internet? |
| :--- | :---: | :---: | :---: |
| **Prayer Times (`27` cities + optional GPS) & 60fps Qibla Compass** | **Yes (100% local)** | — | No |
| **Interactive Tasbih (`7` cited prophetic adhkar) & `WorkManager` Reminders** | **Yes (100% local)** | — | No |
| **Bundled Core Library (`sakinah_library_v2.json`), Bookmarks (`Room`) & Catalog Index** | **Yes** | — | No |
| **Full Quran (`114` Surahs, Uthmani script)** | No (fetched on open) | **Yes** (`pack:quran` from `api.alquran.cloud`) | Until pack downloaded |
| **Sahih al-Bukhari (`97` books) & Sahih Muslim (`57` sections)** | No (fetched on open) | **Yes** (`pack:bukhari`, `pack:muslim` from `jsDelivr`) | Until packs downloaded |
| **Quran (`114` Surahs) & Wikimedia Audio Recitations** | No (streamed) | **Yes** (per-track download to `sakinah_audio`) | For streaming / download |
| **Hisn al-Muslim Full Adhkar Categories (`hisnmuslim.com`)** | No (RAM session cache only) | No | **Yes** |
| **In-App Shamela Book Reader (`48` books from `shamela.ws`)** | No (RAM session cache only) | No | **Yes** |
| **External Reference Links (`binbaz.org.sa`, `sunnah.com`, `dorar.net`)** | No | No | **Yes (external browser)** |

---

## 49 References — Four Fiqh Madhabs & Athari/Salafi Creed (`48` Shamela + `1` BinBaz)

<p align="center">
  <img src="docs/images/sakinah-v22-madhabs-showcase.png" alt="Four Madhabs and Athari Creed — 48 Shamela Books + 1 BinBaz Reference" width="100%" />
</p>

- **Exact 48 + 1 Breakdown**: The catalog lists **49 total references**: **48 classics hosted on `shamela.ws`** (readable directly inside the in-app Shamela reader: **Hanafi 9**, **Maliki 9**, **Shafi'i 10**, **Hanbali 10**, **Athari & Salafi Creed 10**) plus **1 external reference** ([Imam Ibn Baz Fatawa](https://binbaz.org.sa/categories/fiqhi) on `binbaz.org.sa`, opened in your browser).
- **Honest CI Test Scope**: Live link availability was verified manually at curation time. Automated CI unit tests ([`SakinahSecurityUnitTest.kt`](core/security/src/test/kotlin/com/app/sakinah/core/security/SakinahSecurityUnitTest.kt)) run **strictly offline** (deterministic, non-flaky) and verify HTTPS syntax, allowlist membership, unique IDs, required metadata, and the exact `48 + 1` split — they do **not** make live HTTP checks on every CI run.
- **Editorial Naming Note**: The fifth section is explicitly titled **Athari & Salafi Creed (`العقيدة الأثرية ومنهج السلف`)** rather than the broader "Ahl al-Sunnah" label, accurately matching its 11 Athari/Salafi texts while respecting that large Sunni populations follow the Ash'ari and Maturidi creed schools. Verified PRs adding dedicated, clearly labeled Ash'ari or Maturidi classical creed sections are welcome.

---

<a id="audio-licenses"></a>
## Audio Reciters & Actual Licenses

Not all audio in Sakinah is `CC0`. Full per-track attribution and URLs are maintained in [`docs/audio-sources.md`](docs/audio-sources.md):

| Audio Group | Reciters / Tracks | Upstream Host | Actual License Status |
| :--- | :--- | :--- | :--- |
| **Full 114-Surah Recitations** | Mishary Alafasy (`ar.alafasy`), Abdul Basit (`ar.abdulbasitmurattal`), Abdullah Basfar (`ar.abdullahbasfar`) | `cdn.islamic.network` | **NOT `CC0`** — streamed via Islamic Network's public API for free personal/non-commercial listening; no `CC0` dedication exists. |
| **Wikimedia Curated (`3` tracks)** | Al-Fatihah (`Ibrahimmusa4`), Al-Fatihah Hamzah style (`PeaceSeekers`), Ayat al-Kursi — Saud Al-Shuraim (`StroveAnimations`) | `Wikimedia Commons` | **`CC0 1.0`** *(third-party upload note applies to Al-Shuraim track before commercial reuse)*. |
| **Wikimedia Curated (`1` track)** | Ayat al-Kursi — **Sheikh Maher Al-Muaiqly** (`Science&Vérité`) | `Wikimedia Commons` | **`CC BY-SA 4.0`** *(Attribution + ShareAlike required — **NOT `CC0`**)*. |
| **Wikimedia Curated (`1` track)** | Al-Baqarah 2:256 — **Sheikh Abdul Rahman Al-Sudais** (`Fauzan`) | `Wikimedia Commons` | **`CC BY 4.0`** *(Attribution required — **NOT `CC0`**)*. |

---

<a id="privacy-and-provenance"></a>
## Privacy, Shamela Terms of Use & Google Play Pre-Release Notice

- **Zero App Tracking vs. Third-Party Requests**: Sakinah collects zero telemetry, ads, or user accounts. When you use the in-app Shamela reader, your device makes a direct HTTPS request to `shamela.ws/book/{id}/{page}` — meaning `shamela.ws` sees your IP address, book ID, and page number.
- **Pre-Play Store Compliance Review**: Fetching and parsing `shamela.ws` HTML inside an app and streaming third-party Quran recitations from `cdn.islamic.network` must be reviewed against `shamela.ws` Terms of Use and audio rights holders before commercial or Google Play publication (the reader already includes a one-tap **Open in External Browser** button).
- **Full Security, Permissions & Upstream Provenance**: See [`SECURITY.md`](SECURITY.md) (documents optional `ACCESS_COARSE_LOCATION` for GPS prayer/Qibla, `api.alquran.cloud` Uthmani text, `fawazahmed0/hadith-api` Bukhari/Muslim datasets, and `hisnmuslim.com`).

---

## Official Downloads (`v2.2.0`)

| Artifact | Size | SHA-256 |
| :--- | :--- | :--- |
| [**`sakinah-v2.2.0-kotlin.apk`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v2.2.0/sakinah-v2.2.0-kotlin.apk) | `4.17 MB` | `53337C8D7E62FF38A0E78B25D05954CFD0CD2F8525815B991089FFCF39228528` |
| [**`sakinah-v2.2.0-play.aab`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v2.2.0/sakinah-v2.2.0-play.aab) | `7.71 MB` | `A84A504E46D2F7E4C4DD1DA2242492A45A23BCC320E081AC1E196B76209F1EAF` |

## Build & Verify Locally

```bash
./gradlew :core:model:test :core:security:test :core:database:testDebugUnitTest :core:data:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleRelease :app:bundleRelease
```

## License

Released under the [MIT License](LICENSE). Legacy Expo v1 archive is preserved on [`archive/expo-v1`](https://github.com/Moryjin/sakinah-islamic-library/tree/archive/expo-v1).
