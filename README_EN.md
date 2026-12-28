<p align="center">
  <img src="website/assets/icon.png" alt="Sakinah Icon" width="112" height="112" />
</p>

<h1 align="center">Sakinah</h1>

<p align="center">
  An open-source Arabic Islamic library for Android built for quiet reading, with every text tied to its source and no ads, accounts, or AI chat.
</p>

<p align="center">
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest"><img src="https://img.shields.io/badge/Download_APK-v4.1.0-105455?style=for-the-badge&logo=android&logoColor=white" alt="Download APK v4.1.0" /></a>
  <a href="https://moryjin.github.io/sakinah-islamic-library/"><img src="https://img.shields.io/badge/Website-Live_Site-9C6418?style=for-the-badge&logo=githubpages&logoColor=white" alt="Live Site" /></a>
  <a href="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/Moryjin/sakinah-islamic-library/ci.yml?branch=main&style=for-the-badge&label=Kotlin%20CI&color=1B6652" alt="CI Status" /></a>
</p>

<p align="center">
  <a href="README.md">العربية</a> ·
  <strong>English</strong> ·
  <a href="https://moryjin.github.io/sakinah-islamic-library/">Website</a> ·
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest">Download v4.1.0</a> ·
  <a href="#offline-matrix">Offline support</a> ·
  <a href="#audio-licenses">Audio licenses</a> ·
  <a href="#privacy-and-provenance">Privacy</a>
</p>

<p align="center">
  <img src="docs/images/sakinah-v4-showcase.png" alt="Sakinah Dark, Light, and Tablet screenshots" width="100%" />
</p>

## Why Sakinah exists

Most Islamic apps on Android are crowded with banners, unsourced quotes, or chatbot widgets guessing at religious answers. Sakinah started from a simpler goal: open the Quran, Sahih al-Bukhari, or a classical fiqh book in clear Arabic typography, and see exactly where the text comes from.

The app enforces one rule throughout: **no source, no text**. Before any religious entry renders, [`SakinahSecurityPolicy`](core/security/src/main/kotlin/com/app/sakinah/core/security/SakinahSecurityPolicy.kt) checks that it carries a complete `CitationProofCard` pointing to an allowlisted HTTPS domain. On the network side, `SakinahTrustedHttp` blocks SSL downgrades and verifies every HTTP redirect hop against that same allowlist, backed by `usesCleartextTraffic="false"` in the Android manifest.

Two caveats are worth keeping in mind:
- A citation card confirms which digital dataset supplied a text. It does not guarantee 100% parity with a printed critical edition or immunity from upstream typos. Upstream sources are listed in [`SECURITY.md`](SECURITY.md).
- Sakinah itself includes no ads, telemetry, or login screens. When you read a book from Shamela or stream recitations online, your phone connects directly to the upstream host (`shamela.ws`, `api.alquran.cloud`, `cdn.jsdelivr.net`, `hisnmuslim.com`, `cdn.islamic.network`, or `upload.wikimedia.org`), which sees your IP address and the requested path.

## What is in the app

Sakinah is a native Android app (`Kotlin 2.1.20` and `Jetpack Compose Material 3`) that adapts to phones and tablets (`>= 600dp` with a side navigation rail). You can pick from three base themes (Parchment, Mihrab dark, and AMOLED), toggle translucent Liquid Glass chrome on the bottom bar and mini-player, and choose a dedicated reading surface (Paper, Sepia, Night, or Black) with zero translucency behind text.

All Arabic fonts are bundled locally (`0` network font requests): `Amiri Quran` for Uthmani script, `Amiri` for Hadith and classical books, and `IBM Plex Sans Arabic` plus `Readex Pro` for UI chrome (licenses documented in [`docs/fonts-licenses.md`](docs/fonts-licenses.md)). You can also switch between Arabic-Indic (`٠١٢٣`) and Western (`0123`) numerals, and every theme and reading surface is unit-tested against `WCAG AA` contrast ratios.

Daily reading and worship tools include:
- The full Quran (`114` Surahs in Uthmani script) in continuous Mushaf or verse-by-verse mode, a `15 / 30 / 60`-day Khatmah planner, tap-to-reveal Hifz mode for memorization review, and `1080×1350 PNG` verse and Hadith cards rendered with `Amiri` and shared via `FileProvider`.
- Background `Media3` audio for all `114` Surahs with lock-screen and Bluetooth controls, playback speed (`0.75x` to `1.5x`), repeat-one for memorization, and a sleep timer (`15 / 30 / 45 / 60` minutes).
- Sahih al-Bukhari (`97` books), Sahih Muslim (`57` sections), Hisn al-Muslim adhkar, a gliding-bead Tasbih with `7` cited prophetic adhkar, and local `WorkManager` reminders.
- Offline astronomical prayer times (`Jean Meeus` solar math for `6` methods and `27` cities plus optional local `GPS`, synced to the home-screen prayer widget), a live solar sky dome, local Hijri date, and a `±4.5°` magnetic Qibla compass.
- An in-app reader for `48` classical books on `shamela.ws` with TOC navigation, separated footnotes, in-page filtering, saved reading bookmarks in `Room`, citation-formatted copy, and a button to open any page in your browser, alongside validated JSON backup/restore and `sakinah://` deep links.

<p align="center">
  <img src="docs/images/sakinah-v22-screens-showcase.png" alt="Sakinah Home, Shamela Reader, Prayer and Qibla, and Audio Player" width="100%" />
</p>

<a id="offline-matrix"></a>
## What works offline

The signed `v4.1.0` APK stays at `4.92 MB` (including the bundled `Amiri` fonts) because multi-megabyte corpora and audio files are fetched on demand or downloaded locally instead of packed into the installer:

| Feature or dataset | Works offline right away? | Saved locally on disk? | When is internet needed? |
| :--- | :---: | :---: | :--- |
| Prayer times (`27` cities + optional GPS) and Qibla compass | Yes (100% local) | Not needed | Never |
| Interactive Tasbih (`7` cited adhkar) and `WorkManager` reminders | Yes (100% local) | Not needed | Never |
| Bundled core library (`sakinah_library_v2.json`) and bookmarks (`Room`) | Yes | Not needed | Never |
| Full Quran (`114` Surahs, Uthmani script) | No (fetched on open) | Yes (`pack:quran` from `api.alquran.cloud`) | Until the pack is downloaded |
| Sahih al-Bukhari (`97` books) and Sahih Muslim (`57` sections) | No (fetched on open) | Yes (`pack:bukhari`, `pack:muslim` from `jsDelivr`) | Until the packs are downloaded |
| Quran (`114` Surahs) and Wikimedia audio recitations | No (streamed) | Yes (saved per track in `sakinah_audio`) | For streaming or first download |
| Hisn al-Muslim categories (`hisnmuslim.com`) | No | Yes (opened categories cache to `hisn_offline_cache`) | First time opening a category |
| In-app Shamela reader (`48` books from `shamela.ws`) | No | Yes (opened indexes and pages cache to `shamela_offline_cache`) | First time opening a page |
| External references (`binbaz.org.sa`, `sunnah.com`, `dorar.net`) | No | No | Always (external browser) |

## 49 references: four fiqh madhabs and Athari/Salafi creed

<p align="center">
  <img src="docs/images/sakinah-v22-madhabs-showcase.png" alt="Four Madhabs and Athari Creed catalog of 48 Shamela books and 1 BinBaz reference" width="100%" />
</p>

The catalog holds `49` references in total: `48` classical books hosted on `shamela.ws` readable inside the app (Hanafi `9`, Maliki `9`, Shafi'i `10`, Hanbali `10`, Athari and Salafi creed `10`), plus `1` external reference ([Imam Ibn Baz Fatawa](https://binbaz.org.sa/categories/fiqhi) on `binbaz.org.sa`, opened in your browser).

The fifth section is named **Athari & Salafi Creed (`العقيدة الأثرية ومنهج السلف`)** instead of the broader "Ahl al-Sunnah" label so it accurately describes its `11` texts while respecting that large Sunni communities follow the Ash'ari and Maturidi schools. Pull requests adding clearly labeled, sourced Ash'ari or Maturidi classical creed sections are welcome.

Links were verified manually during curation. Automated CI tests in [`SakinahSecurityUnitTest.kt`](core/security/src/test/kotlin/com/app/sakinah/core/security/SakinahSecurityUnitTest.kt) run offline and verify HTTPS syntax, allowlist membership, unique IDs, required metadata, and the exact `48 + 1` split without flaky live network checks.

<a id="audio-licenses"></a>
## Audio reciters and actual licenses

Not all audio in Sakinah is `CC0`. Per-track attribution and source URLs are listed in [`docs/audio-sources.md`](docs/audio-sources.md):

| Audio group | Reciters or tracks | Upstream host | Actual license status |
| :--- | :--- | :--- | :--- |
| Full 114-Surah recitations | Mishary Alafasy (`ar.alafasy`), Abdul Basit (`ar.abdulbasitmurattal`), Abdullah Basfar (`ar.abdullahbasfar`) | `cdn.islamic.network` | **Not `CC0`**: streamed via Islamic Network's free public API for personal, non-commercial listening; no `CC0` dedication exists. |
| Wikimedia curated (`3` tracks) | Al-Fatihah (`Ibrahimmusa4`), Al-Fatihah Hamzah style (`PeaceSeekers`), Ayat al-Kursi by Saud Al-Shuraim (`StroveAnimations`) | `Wikimedia Commons` | **`CC0 1.0`** *(check third-party upload provenance on the Al-Shuraim track before commercial reuse)*. |
| Wikimedia curated (`1` track) | Ayat al-Kursi by Sheikh Maher Al-Muaiqly (`Science&Vérité`) | `Wikimedia Commons` | **`CC BY-SA 4.0`** *(Attribution + ShareAlike required, not `CC0`)*. |
| Wikimedia curated (`1` track) | Al-Baqarah 2:256 by Sheikh Abdul Rahman Al-Sudais (`Fauzan`) | `Wikimedia Commons` | **`CC BY 4.0`** *(Attribution required, not `CC0`)*. |

<a id="privacy-and-provenance"></a>
## Privacy and Google Play notice

Sakinah has no analytics, ad SDKs (`AD_ID` is blocked in CI), `RECORD_AUDIO`, or AI dependencies. Reading pages from `shamela.ws` inside the app sends direct HTTPS requests to `shamela.ws/book/{id}/{page}`, which exposes your IP address, book ID, and page number to `shamela.ws`.

Before commercial or Google Play distribution, review `shamela.ws` Terms of Use and recitation rights for `cdn.islamic.network` (the reader already provides a one-tap external browser button). Full permission details, including optional `ACCESS_COARSE_LOCATION` for local GPS prayer and Qibla, plus the permanent `RSA-2048` signing certificate (`SHA-256: 09:98:54:CA:88:D1:4E:4B:BD:14:5C:3C:C6:17:33:24:C7:CF:A4:31:CD:89:6A:DD:CA:04:18:85:08:ED:C8:2F`), are documented in [`SECURITY.md`](SECURITY.md).

## Downloads (latest tagged release `v4.1.0`)

| Artifact | Size | SHA-256 |
| :--- | :--- | :--- |
| [**`sakinah-v4.1.0-kotlin.apk`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v4.1.0/sakinah-v4.1.0-kotlin.apk) | `4.92 MB` | `a6816d62f25f592395cbed110a8e9f94a5eb6a847318c3070b05977e3e77d7e3` |
| [**`sakinah-v4.1.0-play.aab`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v4.1.0/sakinah-v4.1.0-play.aab) | `8.58 MB` | `9446698710f8abf76605efcb8bc5b8251cc10ac936aca58d7434ff6bab5bf33f` |

*(Fresh signed CI artifacts from `main` are also built on every push in [GitHub Actions](https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml)).*

<details>
<summary>Build and test locally</summary>

```bash
./gradlew :core:model:test :core:security:test :core:database:testDebugUnitTest :core:data:testDebugUnitTest :core:ui:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleRelease :app:bundleRelease
```

</details>

## License

Released under the [MIT License](LICENSE). Bundled font licenses are listed in [docs/fonts-licenses.md](docs/fonts-licenses.md), and the archived Expo v1 codebase lives on [`archive/expo-v1`](https://github.com/Moryjin/sakinah-islamic-library/tree/archive/expo-v1).
