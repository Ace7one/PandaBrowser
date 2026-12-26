# Changelog

All notable changes to PandaBrowser will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [3.3.1-alpha] - 2026-12-26

### Added
- Restored `(Alpha)` dynamic versioning and automated release build revision bumping.
- Added live download speed (MB/s / KB/s), percentage, and `LinearProgressIndicator` to `DownloadsSheet`.
- Built-in offline `PandaInspector` JavaScript DevTools for inspecting web pages without external dependencies.
- Added Fastlane metadata and screenshots structure for F-Droid and store publishing.

### Fixed
- Fixed `DownloadsSheet` dismissal race condition when opened from `QuickToolsSheet` or `SettingsSheet`.
- Fixed Scoped Storage file permission errors on Android 11+ by writing downloads via `MediaStore.Downloads`.
- Thread-safe rolling 1-second speed calculation in `PandaParallelDownloader`.
- Fixed F-Droid build configuration and added unsigned release fallback.

---

## [3.3.0-alpha] - 2026-12-26

### Added
- Complete open-source compliance pass: GNU GPLv3 `LICENSE`, `NOTICE`, `TRADEMARK.md`, `PRIVACY_POLICY.md`, and `THIRD_PARTY_NOTICES.md`.
- Draft F-Droid build recipe at `fdroid/com.panda.browser.yml`.

### Removed
- Removed `eruda.min.js` and all remote CDN script references (`cdn.jsdelivr.net`) to satisfy F-Droid security policies.

---

## [3.2.3-alpha] - 2026-12-13

### Fixed
- Fixed address bar text clipping in Classic Top mode by replacing `OutlinedTextField` with `BasicTextField`.
- Replaced full-height URL pill loading progress fill with a bottom-edge hairline progress bar.
- Removed duplicate top-left Home icon button from Classic Top mode bar.

---

## [3.2.2-alpha] - 2026-12-13

### Fixed
- Fixed Classic Top mode status bar and navigation bar transparent wallpaper bleed using 100% opaque bar surfaces.
- Synchronized system status bar and navigation bar icon contrast in light and dark themes.

---

## [3.2.1-alpha] - 2026-12-13

### Fixed
- Fixed `panda://flags` routing fall-through to search engines.
- Fixed WebRTC camera and microphone permission request hang with a two-step runtime permission dialog.

---

## [3.2.0-alpha] - 2026-12-13

### Added
- Support for `blob:` and `data:` URI downloads.
- Top-anchored Material You "Download started" capsule toast.
- Text selection "Web Search" `ActionMode.Callback2` menu item.
- Chrome-style Recently Closed Tabs stack with SQLite persistence.
- Experimental Flags page (`panda://flags`) with 10 starter flags.

---

## [3.1.5] - 2026-12-10

### Added
- Settings search indexing Quick Tools options with row-level filtering.
- Stored Site Data async bulk wipe via `WebStorageCompat`.
- Single notification channel authority.

---

## [3.0.0] - 2026-12-01

### Added
- Unified tab gestures and 2-column grid tab switcher view.
- True multi-profile Private Tab isolation (`ProfileStore`).
- Multi-window OAuth popup WebView dialog support.
- Passkeys and WebAuthn hardware security key support.
