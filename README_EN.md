<p align="center">
  <img src="website/assets/icon.png" alt="Sakinah Brand Icon" width="112" height="112" />
</p>

<h1 align="center">Sakinah (<code>v4.0.0</code>)</h1>

<p align="center">
  Open-source Arabic Islamic library for Android, built around mandatory source attribution with zero ads, zero tracking, and zero AI.
</p>

<p align="center">
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest"><img src="https://img.shields.io/badge/Download_APK-v4.0.0-105455?style=for-the-badge&logo=android&logoColor=white" alt="Download APK v4.0.0" /></a>
  <a href="https://moryjin.github.io/sakinah-islamic-library/"><img src="https://img.shields.io/badge/Website-Live_Site-9C6418?style=for-the-badge&logo=githubpages&logoColor=white" alt="Live Site" /></a>
  <a href="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/Moryjin/sakinah-islamic-library/ci.yml?branch=main&style=for-the-badge&label=Kotlin%20CI&color=1B6652" alt="CI Status" /></a>
</p>

<p align="center">
  <a href="README.md">العربية</a> ·
  <strong>English</strong> ·
  <a href="https://moryjin.github.io/sakinah-islamic-library/">Live Website</a> ·
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest">Download v4.0.0</a> ·
  <a href="#offline-matrix">Offline Matrix</a> ·
  <a href="#audio-licenses">Audio Licenses</a> ·
  <a href="#privacy-and-provenance">Privacy &amp; Provenance</a>
</p>

<p align="center">
  <img src="docs/images/sakinah-v4-showcase.png" alt="Sakinah v4.0.0 Dark, Light, and Tablet Screenshots" width="100%" />
</p>

## "No Source, No Text" and Its Clear Limits

Sakinah is built around one rule: every religious text displayed in the app must carry its source. [`SakinahSecurityPolicy`](core/security/src/main/kotlin/com/app/sakinah/core/security/SakinahSecurityPolicy.kt) enforces a complete `CitationProofCard` pointing to an allowlisted HTTPS domain before content is rendered.

Two practical caveats are worth stating plainly:
- Attribution proves which digital source a text comes from, not 100% parity with a printed critical edition or immunity from upstream typos. Upstream datasets for the Quran, Hadith, and books are documented in [`SECURITY.md`](SECURITY.md).
- Sakinah itself includes no ads, analytics, or user accounts. When you open a book in the in-app Shamela reader or stream online audio, your device connects directly to the third-party host (`shamela.ws`, `api.alquran.cloud`, `cdn.jsdelivr.net`, `hisnmuslim.com`, `cdn.islamic.network`, or `upload.wikimedia.org`), which sees your IP address and the requested path.

## What's Inside `Sakinah v4.0.0`

Version `v4.0.0` adds Dark and Light Liquid Glass themes alongside the three classic themes, a persistent tablet navigation rail (`>= 600dp`), subtle haptic feedback, a new app icon, permanent `RSA-2048` release signing (`SHA-256: 09:98:54:CA:88:D1:4E:4B:BD:14:5C:3C:C6:17:33:24:C7:CF:A4:31:CD:89:6A:DD:CA:04:18:85:08:ED:C8:2F`), and a CI check enforcing zero AI SDKs or dependencies.

Core reading and daily worship tools include:
- **Offline Astronomical Prayer Times & Qibla**: Local `Jean Meeus` solar engine for `6` calculation methods and `27` cities (plus optional local `GPS`), a `60fps` sky dome tracking the sun and crescent, local Hijri date, and a `±4.5°` magnetic Qibla compass with haptic alignment lock.
- **Quran, Khatmah Planner & Hifz Mode**: Uthmani script in continuous or verse-by-verse view, configurable `15 / 30 / 60`-day reading plans, tap-to-reveal verse veiling for memorization review, and shareable `1080×1350 PNG` verse and Hadith cards exported via `FileProvider`.
- **Hadith, Adhkar & Tasbih**: Sahih al-Bukhari (`97` books), Sahih Muslim (`57` sections), Hisn al-Muslim dhikr cards, a `60fps` gliding bead Tasbih with `7` cited prophetic adhkar, and local `WorkManager` reminders.
- **In-App Shamela Reader**: Read `48` classical books from `shamela.ws` inside the app with searchable TOC, separated footnotes, in-page filtering, saved page progress in `Room`, citation-formatted copy, and a one-tap button to open in your external browser.
- **Background Audio (`Media3`)**: Lock-screen and Bluetooth playback for all `114` Surahs with speed controls (`0.75x` to `1.5x`), repeat-one for memorization, and a sleep timer (`15 / 30 / 45 / 60` min).

<p align="center">
  <img src="docs/images/sakinah-v22-screens-showcase.png" alt="Sakinah Home, Shamela Reader, Prayer and Qibla, and Audio Player" width="100%" />
</p>

<a id="offline-matrix"></a>
## Offline vs. Downloadable vs. Online

Because the signed APK is only `4.57 MB`, multi-megabyte text collections and audio recitations are fetched on demand or downloaded locally rather than bundled inside the installer:

| Feature / Corpus | Works Offline Out of the Box? | Downloadable Locally? | Needs Live Internet? |
| :--- | :---: | :---: | :---: |
| Prayer Times (`27` cities + optional GPS) & 60fps Qibla Compass | Yes (100% local) | Not needed | No |
| Interactive Tasbih (`7` cited adhkar) & `WorkManager` Reminders | Yes (100% local) | Not needed | No |
| Bundled Core Library (`sakinah_library_v2.json`), Bookmarks (`Room`) & Catalog | Yes | Not needed | No |
| Full Quran (`114` Surahs, Uthmani script) | No (fetched on open) | Yes (`pack:quran` from `api.alquran.cloud`) | Until pack downloaded |
| Sahih al-Bukhari (`97` books) & Sahih Muslim (`57` sections) | No (fetched on open) | Yes (`pack:bukhari`, `pack:muslim` from `jsDelivr`) | Until packs downloaded |
| Quran (`114` Surahs) & Wikimedia Audio Recitations | No (streamed) | Yes (per-track download to `sakinah_audio`) | For streaming or first download |
| Hisn al-Muslim Full Adhkar Categories (`hisnmuslim.com`) | No (session RAM cache only) | No | Yes |
| In-App Shamela Book Reader (`48` books from `shamela.ws`) | No (session RAM cache only) | No | Yes |
| External Reference Links (`binbaz.org.sa`, `sunnah.com`, `dorar.net`) | No | No | Yes (external browser) |

## 49 References: Four Fiqh Madhabs & Athari/Salafi Creed

<p align="center">
  <img src="docs/images/sakinah-v22-madhabs-showcase.png" alt="Four Madhabs and Athari Creed catalog of 48 Shamela books and 1 BinBaz reference" width="100%" />
</p>

The catalog lists `49` references in total: `48` classical books hosted on `shamela.ws` readable inside the built-in reader (**Hanafi 9**, **Maliki 9**, **Shafi'i 10**, **Hanbali 10**, **Athari & Salafi Creed 10**), plus `1` external reference ([Imam Ibn Baz Fatawa](https://binbaz.org.sa/categories/fiqhi) on `binbaz.org.sa`, opened in your browser).

The fifth section is titled **Athari & Salafi Creed (`العقيدة الأثرية ومنهج السلف`)** rather than the broader "Ahl al-Sunnah" label so the title accurately reflects its `11` texts while respecting that large Sunni communities follow the Ash'ari and Maturidi creed traditions. Verified pull requests adding clearly labeled Ash'ari or Maturidi classical creed sections are welcome.

Live link availability was checked manually during curation. Automated CI unit tests in [`SakinahSecurityUnitTest.kt`](core/security/src/test/kotlin/com/app/sakinah/core/security/SakinahSecurityUnitTest.kt) run offline and verify HTTPS syntax, allowlist membership, unique IDs, required metadata, and the exact `48 + 1` split without making flaky live network calls.

<a id="audio-licenses"></a>
## Audio Reciters & Actual Licenses

Not all audio in Sakinah is `CC0`. Per-track attribution and source URLs are listed in [`docs/audio-sources.md`](docs/audio-sources.md):

| Audio Group | Reciters / Tracks | Upstream Host | Actual License Status |
| :--- | :--- | :--- | :--- |
| Full 114-Surah Recitations | Mishary Alafasy (`ar.alafasy`), Abdul Basit (`ar.abdulbasitmurattal`), Abdullah Basfar (`ar.abdullahbasfar`) | `cdn.islamic.network` | **Not `CC0`**: streamed via Islamic Network's free public API for personal, non-commercial listening; no `CC0` dedication exists. |
| Wikimedia Curated (`3` tracks) | Al-Fatihah (`Ibrahimmusa4`), Al-Fatihah Hamzah style (`PeaceSeekers`), Ayat al-Kursi by Saud Al-Shuraim (`StroveAnimations`) | `Wikimedia Commons` | **`CC0 1.0`** *(third-party upload note applies to the Al-Shuraim track before commercial reuse)*. |
| Wikimedia Curated (`1` track) | Ayat al-Kursi by Sheikh Maher Al-Muaiqly (`Science&Vérité`) | `Wikimedia Commons` | **`CC BY-SA 4.0`** *(Attribution + ShareAlike required, not `CC0`)*. |
| Wikimedia Curated (`1` track) | Al-Baqarah 2:256 by Sheikh Abdul Rahman Al-Sudais (`Fauzan`) | `Wikimedia Commons` | **`CC BY 4.0`** *(Attribution required, not `CC0`)*. |

<a id="privacy-and-provenance"></a>
## Privacy & Google Play Pre-Release Notice

Sakinah collects no telemetry, ads, or user accounts. Using the in-app Shamela reader makes direct HTTPS requests to `shamela.ws/book/{id}/{page}`, which exposes your IP address, book ID, and page number to `shamela.ws`.

Before commercial or Google Play publication, fetching and parsing `shamela.ws` HTML inside the app and streaming third-party Quran recitations from `cdn.islamic.network` should be reviewed against `shamela.ws` Terms of Use and audio rights holders. The reader already includes a one-tap **Open in External Browser** button. Full permission details (including optional `ACCESS_COARSE_LOCATION` for GPS prayer and Qibla) are documented in [`SECURITY.md`](SECURITY.md).

## Official Downloads (`v4.0.0`)

| Artifact | Size | SHA-256 |
| :--- | :--- | :--- |
| [**`sakinah-v4.0.0-kotlin.apk`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v4.0.0/sakinah-v4.0.0-kotlin.apk) | `4.57 MB` | `08e0771cc6e1c28554fbe9f2380c4ff1c5d98155e1fd9126bc7dd21e0417dee0` |
| [**`sakinah-v4.0.0-play.aab`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v4.0.0/sakinah-v4.0.0-play.aab) | `8.21 MB` | `74cf3879bf7c10abc8521fd07b9071ea191643283ef46fed9b9efb654a2ad9f4` |

<details>
<summary>Build &amp; verify locally</summary>

```bash
./gradlew :core:model:test :core:security:test :core:database:testDebugUnitTest :core:data:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleRelease :app:bundleRelease
```

</details>

## License

Released under the [MIT License](LICENSE). The legacy Expo v1 codebase is preserved on [`archive/expo-v1`](https://github.com/Moryjin/sakinah-islamic-library/tree/archive/expo-v1).
