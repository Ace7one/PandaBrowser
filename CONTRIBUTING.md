# Contributing to PandaBrowser

Thank you for your interest in contributing to PandaBrowser!

---

## Guidelines

1. **FOSS-Only Dependencies:**
   - PandaBrowser strictly forbids proprietary closed-source SDKs (no Google Play Services, Firebase, Crashlytics, or tracker SDKs).
   - Only use open-source dependencies available via `mavenCentral()` or `google()`.

2. **UI & Layout Integrity:**
   - Maintain support for both **Floating Bottom** and **Classic Top** toolbar modes.
   - Test UI changes across light, dark, and AMOLED themes.

3. **Building and Testing:**
   - Ensure the app compiles cleanly with `./gradlew assembleDebug`.
   - Verify changes on an Android device or emulator before submitting a pull request.

4. **Trademark Notice:**
   - If you distribute a fork or modified version of PandaBrowser, please review [TRADEMARK.md](TRADEMARK.md) for rebranding requirements.
