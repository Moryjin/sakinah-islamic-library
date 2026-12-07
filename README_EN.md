<p align="center">
  <img src="core/ui/src/main/res/drawable/sakinah_brand_icon.png" alt="Sakinah Andalusian Sanctuary Emblem" width="96" />
</p>

<h1 align="center">Sakinah — Source-First Islamic Digital Library (<code>v2.2.0</code>)</h1>

<p align="center">
  <strong>Andalusian Sanctuary Edition · In-App Shamela Reader · 49 Four Madhabs &amp; Ahl al-Sunnah Classics · Offline Prayer &amp; Live Qibla · Media3 Background Audio</strong>
</p>

<p align="center">
  <a href="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml"><img src="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml/badge.svg" alt="CI Status" /></a>
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/tag/v2.2.0"><img src="https://img.shields.io/badge/Release-v2.2.0-174E4F?style=flat-square" alt="Release v2.2.0" /></a>
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/download/v2.2.0/sakinah-v2.2.0-kotlin.apk"><img src="https://img.shields.io/badge/Android_APK-4.17_MB-9C661F?style=flat-square&logo=android&logoColor=white" alt="APK 4.17 MB" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.1.20" />
  <img src="https://img.shields.io/badge/Jetpack_Compose-Material_3-174E4F?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Privacy-Zero_Ads_%7C_Zero_Tracking-0B1114?style=flat-square" alt="Zero Ads" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue?style=flat-square" alt="MIT License" /></a>
</p>

<p align="center">
  <a href="README.md">العربية</a> ·
  <strong>English</strong> ·
  <a href="https://moryjin.github.io/sakinah-islamic-library/">Interactive Showcase Website</a> ·
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/tag/v2.2.0">Download APK / Play AAB</a>
</p>

<p align="center">
  <img src="docs/images/sakinah-v2-hero-banner.png" alt="Sakinah v2.2 Andalusian Sanctuary Hero Banner" width="100%" />
</p>

<p align="center">
  <img src="docs/images/divider-andalusian.svg" alt="" width="100%" />
</p>

## Visual Experience Gallery

<p align="center">
  <img src="docs/images/sakinah-v22-screens-showcase.png" alt="Sakinah v2.2 Four Core Experiences Showcase" width="100%" />
</p>

## 49 Verified Classics — Four Fiqh Madhabs & Ahl al-Sunnah

<p align="center">
  <img src="docs/images/sakinah-v22-madhabs-showcase.png" alt="Four Madhabs and Ahl al-Sunnah 49 Verified Books" width="100%" />
</p>

## Core Engineering Highlights

- **Andalusian Sanctuary Identity (`v2.2.0`)**: 4x-supersampled Mihrab & Rub el Hizb emblem, asymmetric Bento Home layout, and 3 WCAG AA calibrated themes (**Andalusian Parchment** `#F5EFE4`/`#174E4F`, **Midnight Sanctuary** `#0B1114`/`#6FE0C8`, **Obsidian Night** `#050708`).
- **In-App Shamela Book Reader (`:core:data` + `:app`)**: Read pages of 48 live-verified `shamela.ws` classics across **Hanafi (9)**, **Maliki (9)**, **Shafi'i (10)**, **Hanbali (10)**, and **Ahl al-Sunnah / Salaf (10 + Imam Ibn Baz Fatawa)** directly inside Sakinah with searchable TOC, separated footnotes (`الحاشية`), quick page jump, and exact-page Room bookmarks.
- **Offline Prayer Times & Live 60fps Qibla Compass**: Pure Jean Meeus/NOAA solar ephemeris supporting 6 calculation methods (Umm Al-Qura, MWL, Egyptian, North Africa, Karachi, ISNA), Shafi'i/Hanafi Asr toggle, 27 built-in cities + optional GPS, and a sensor-driven compass with haptic alignment feedback and distance to the Holy Kaaba.
- **Background Audio Playback (`Media3 MediaSessionService`)**: Uninterrupted Quran (114 Surahs via verified `cdn.islamic.network`) and CC0 recitation playback with lock-screen controls, expandable player sheet, `±10s` seek, playback speed (`0.75x–1.5x`), `Repeat One` memorization mode, and sleep timer (`15/30/45/60m`).
- **Strict Source-First Gate ("No Source, No Text") & Zero Ads**: Every displayed religious text and URL passes `SakinahSecurityPolicy`, with CI-verified manifest privacy (zero ads, zero trackers, zero `RECORD_AUDIO`) and a lean **`4.17 MB`** native APK.

## Release Artifacts (`v2.2.0`)

| Artifact | Size | SHA-256 |
| :--- | :--- | :--- |
| [**`sakinah-v2.2.0-kotlin.apk`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v2.2.0/sakinah-v2.2.0-kotlin.apk) | `4.17 MB` | `53337C8D7E62FF38A0E78B25D05954CFD0CD2F8525815B991089FFCF39228528` |
| [**`sakinah-v2.2.0-play.aab`**](https://github.com/Moryjin/sakinah-islamic-library/releases/download/v2.2.0/sakinah-v2.2.0-play.aab) | `7.71 MB` | `A84A504E46D2F7E4C4DD1DA2242492A45A23BCC320E081AC1E196B76209F1EAF` |

## Build & Verify

```bash
./gradlew :core:model:test :core:security:test :core:database:testDebugUnitTest :core:data:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleRelease :app:bundleRelease
```

## Archive & License

Legacy Expo `v1.0.15` is preserved intact on [`archive/expo-v1`](https://github.com/Moryjin/sakinah-islamic-library/tree/archive/expo-v1). Licensed under [MIT](LICENSE).
