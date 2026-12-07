# Sakinah — Source-First Islamic Digital Library (`v2.2.0`)

<p align="center">
  <img src="docs/images/sakinah-v2-hero-banner.png" alt="Sakinah v2.0 Native Kotlin Android Banner" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml"><img src="https://github.com/Moryjin/sakinah-islamic-library/actions/workflows/ci.yml/badge.svg" alt="CI Status" /></a>
  <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest"><img src="https://img.shields.io/github/v/release/Moryjin/sakinah-islamic-library?color=0F5B4C&label=Release" alt="Latest Release" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.1.20" />
  <img src="https://img.shields.io/badge/Jetpack_Compose-Material_3-0F5B4C?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="MIT License" />
</p>

<p align="center">
  <a href="README.md">العربية</a> · <strong>English</strong> · <a href="https://moryjin.github.io/sakinah-islamic-library/">Live Showcase Website</a> · <a href="https://github.com/Moryjin/sakinah-islamic-library/releases/latest">Download APK / AAB</a>
</p>

---

## Overview

**Sakinah (`سَكينة`)** is a calm, open-source, ad-free Arabic Islamic digital library engineered around one strict rule: **"No Source, No Text" (`لا سند، لا نص`)**.

In **`v2.0.0`**, Sakinah was completely rebuilt from its legacy `Expo / React Native` codebase (preserved intact on branch [`archive/expo-v1`](https://github.com/Moryjin/sakinah-islamic-library/tree/archive/expo-v1)) into a **native 6-module Android application** built with **Kotlin 2.1.20, Jetpack Compose Material 3, Room SQLite, DataStore, WorkManager, OkHttp, and AndroidX Media3 ExoPlayer**.

## Highlights

- **Programmatic Source Enforcement (`:core:security`)**: Every bundled and online religious item passes `SakinahSecurityPolicy.hasCompleteCitation(...)` and strict HTTPS host allowlisting across 10 trusted Islamic/academic authorities before rendering.
- **Complete Core Library**:
  - Full **Holy Quran (114 Surahs, Uthmani script)** with live font-size/line-height controls, last-read auto-resume, Daily Ward streak tracking, and direct King Saud University Tafsir links.
  - Full **Sahih Al-Bukhari (97 books)** and **Sahih Muslim (57 sections)** with book/chapter/number citations and `Sunnah.com` / `Dorar.net` verification links.
  - **Hisn Al-Muslim Adhkar** + interactive tasbih counter + offline local reminders via `WorkManager`.
  - **17 Library Sections**, **17 Book Catalog entries**, and **25 verified curated local items** with full `CitationProofCard` metadata.
- **Offline Download Manager (`:core:data`)**: Download complete Quran, Bukhari, and Muslim JSON packs plus CC0-licensed Wikimedia recitations with HTTP/MIME/JSON integrity validation, short hash-safe filenames, cancellation, and clean deletion.
- **Complete Andalusian Sanctuary Visual Identity (`v2.2.0`)**: New 4x-supersampled Mihrab & Rub el Hizb emblem, asymmetric Bento Home layout, and 3 WCAG AA calibrated themes (**Andalusian Parchment** `#F5EFE4` / `#174E4F`, **Midnight Sanctuary** `#0B1114` / `#6FE0C8`, and **Obsidian Night** `#050708`).
- **In-App Shamela Book Reader + Four Madhabs & Ahl al-Sunnah (`49` Verified Classics)**: Read pages of **Hanafi (9)**, **Maliki (9)**, **Shafi'i (10)**, **Hanbali (10)**, and **Ahl al-Sunnah / Salaf (11)** books directly inside Sakinah with searchable TOC drawer, separated footnotes (`الحاشية`), page jumping, exact-page Room bookmarks, and `shamela.ws` proof cards.
- **Offline Prayer Times & Live Qibla Compass**: Pure astronomical solar ephemeris supporting 6 calculation methods (Umm Al-Qura, MWL, Egyptian, North Africa, Karachi, ISNA), Shafi'i/Hanafi Asr toggle, 27 built-in cities + optional GPS, and a live 60fps sensor-driven Qibla compass with haptic alignment feedback and distance to the Holy Kaaba.
- **Background Audio Playback (`Media3 MediaSessionService`)**: Uninterrupted Quran & licensed CC0 recitation playback with screen off, lock-screen controls, expandable player sheet, seek ±10s, playback speed (`0.75x–1.5x`), repeat-one, and sleep timer across all **114 Surahs**.
- **WCAG AA Calibrated Themes**: Warm Ivory Light (`#FAF7F0`), High-Contrast Emerald Dark (`#071511`), and True Black `AMOLED` (`#000000`), verified in unit tests.
- **Zero Ads / Zero Tracking**: Strictly minimal permissions (`INTERNET`, `ACCESS_NETWORK_STATE`, optional `POST_NOTIFICATIONS`), verified automatically in GitHub Actions CI.

## Build & Test

```bash
./gradlew :core:model:test :core:security:test :core:database:testDebugUnitTest :core:data:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleRelease :app:bundleRelease
```

## License

MIT License — see [LICENSE](LICENSE).
