# PandaBrowser

PandaBrowser is an ad-free, local-first Android web browser built with Jetpack Compose and Android System WebView. It is currently in Alpha.

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Android Version](https://img.shields.io/badge/Android-12%2B%20%28API%2031%2B%29-green.svg)](https://developer.android.com)
[![Latest Release](https://img.shields.io/github/v/release/Ace7one/PandaBrowser?include_prereleases&color=purple)](https://github.com/Ace7one/PandaBrowser/releases)

---

## Why I Built This

I built PandaBrowser because I wanted a fast, lightweight mobile browser that respects user privacy and feels comfortable to use with one hand. Most modern browsers have grown heavy with background telemetry, news feeds, and promotional clutter. PandaBrowser focuses on the essentials: fast page loading, zero analytics or telemetry, and an interface that stays out of your way.

---

## Screenshots

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1_home.png" width="200" alt="Home Screen" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2_webpage.png" width="200" alt="Web Browsing" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3_flags.png" width="200" alt="Experimental Flags" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4_about.png" width="200" alt="About Screen" />
</p>

---

## What's Working Right Now

- **Dual Toolbar Layouts:** Choose between a Floating Bottom toolbar built for one-handed reach and a Classic Top docked address bar.
- **Panda Privacy Shield:** Network-level ad and tracker blocking with automatic tracking parameter stripping (`utm_*`, `fbclid`, `gclid`).
- **Parallel Downloader:** Multi-threaded chunk downloader writing through Android `MediaStore.Downloads` with live speed (MB/s) and percentage updates.
- **Blob & Data URI Downloads:** Full support for `blob:` and `data:` downloads.
- **WebRTC Permission Controls:** Two-step runtime dialog prompts for camera and microphone access.
- **Offline DevTools (PandaInspector):** Built-in offline Web Inspector with DOM preview, console log stream, network monitor, and JS REPL.
- **Experimental Flags (`panda://flags`):** Chrome-style flags page for toggling experimental features.
- **Private Tabs (`ProfileStore`):** In-memory isolated cookie and cache stores that leave zero traces on disk upon tab closure.
- **Recently Closed Tabs:** SQLite-backed stack of closed tabs with one-tap restoration.
- **Settings Backup & Restore:** Encrypted or plain JSON export and import for all browser preferences.

---

## Building from Source

### Prerequisites
- JDK 11 or higher
- Android SDK 35/37 (Android 12+, `minSdk 31`)
- Gradle 9.6 / AGP 9.5+

### Development Build
Clone the repository and build a debug APK:

```bash
git clone https://github.com/Ace7one/PandaBrowser.git
cd PandaBrowser
./gradlew assembleDebug
```

### Reproducible Unsigned Build (F-Droid Style)
To build an unsigned release APK without mutating version properties or attaching a keystore:

```bash
./gradlew assembleRelease -PnoBump
```

---

## License & Trademark Note

- **Source Code:** Licensed under the [GNU General Public License v3.0 (GPL-3.0-only)](LICENSE).
- **Trademarks:** The **PandaBrowser** name, application icon artwork, and `com.panda.browser` package ID are reserved under [TRADEMARK.md](TRADEMARK.md). If you fork or redistribute modified versions of this project, you must rebrand your distribution with a different name, icon, and package ID.

---

## Acknowledgements

- **Google Gemini:** Served as a technical sounding board for architecture decisions, UX edge cases, F-Droid packaging compliance, and QC reviews.
- **Antigravity:** Provided hands-on implementation support, Gradle and build troubleshooting, and live ADB device verification.
- **Open-Source Stack:** Built on top of AndroidX, Jetpack Compose, Android System WebView, Kotlin Coroutines, Coil, and Open-Meteo. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for full library attributions and licenses.
