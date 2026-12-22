<div align="center">

<img src="fastlane/metadata/android/en-US/images/icon.png" width="140" height="140" align="center" alt="Seal Icon">

# Seal (Glassmorphism Fork)

### Video/Audio Downloader for Android — Revamped UI & Modern `yt-dlp` Fixes

> **Unofficial Fork** of [JunkFood02/Seal](https://github.com/JunkFood02/Seal), licensed under **GNU GPLv3**.

</div>

---

## What's New in This Fork

### 1. Glassmorphism UI Revamp (Zero Stroke, Pure Shadow + Blur)
- **Floating Frosted Glass Bottom Bar**: Replaces the legacy navigation drawer sidebar with a floating pill bar featuring live backdrop blur (`GraphicsLayer` + Android 12+ `RenderEffect`), spring-animated active pill, and auto-hide when modals/sheets are open.
- **Custom Glass Wallpaper & Blur Slider**: Pick any background image in **Settings → Look & feel** and adjust the blur intensity (`0–40 dp`) in real time.
- **Compact Accent Color Grid**: Replaces the 10-page horizontal color pager with an all-at-once color swatch grid + 4-pill Monet style selector (`Tonal`, `Spritz`, `Fruit`, `Vibrant`).
- **Revamped Settings, Modals & Cards**:
  - Grouped frosted glass cards in **Settings** (`SettingsPage`).
  - Stroke-free `GlassCard`, `GlassFab`, `GlassPillButton`, `GlassSecondaryButton`, `GlassTextField`, and `FormatItem`.
  - Native Android 12+ `FLAG_BLUR_BEHIND` on `ModalBottomSheet` dialogs.
  - Fixed multi-select `BottomAppBar` overlap in **Downloads**.

### 2. Functional & Stability Fixes
- **YouTube QuickJS Runtime (`youtubedl-android:0.18.1`)**: Restores YouTube format fetching & downloads with modern `yt-dlp` (`libqjs.so` / `--js-runtimes quickjs`).
- **Peace-of-Mind Error Reporting**:
  - `GlassErrorBanner` directly on failed queue cards with the actual error reason + one-tap **Copy Error** and **Restart** buttons.
  - Full `stackTraceToString()` fallback in the fetch-info error dialog when `yt-dlp` returns an empty stderr message.
- **`ULTRA_LOW` Audio Preset Fix**: Added `ULTRA_LOW -> "abr~32"` in `toAudioFormatSorter()`.
- **Cellular Network Restriction in `DownloaderV2`**: Enforces the cellular download restriction in `enqueue()`, `restart()`, and `doYourWork()`.

---

## Recommended Output Templates (Facebook & Instagram)

Facebook and Instagram captions can exceed Android's filename length limit (`File name too long`). Use these `yt-dlp` templates in **Custom command** or **Settings → Download directory → Output template**:

- **Global Safe Template**:
  ```text
  %(title).80B [%(id)s].%(ext)s
  ```
- **Facebook (ID only)**:
  ```text
  -o "%(id)s.%(ext)s" -f "bv*+ba/b" --merge-output-format mp4
  ```
- **Instagram (Reels / Posts / Carousel)**:
  ```text
  -o "%(uploader,channel)s - %(id)s.%(ext)s" -f "bv*+ba/b" --merge-output-format mp4
  ```

---

## Build from Source

Requires **JDK 21** and **Android SDK 35**.

```powershell
# Single arm64-v8a Release APK (requires keystore.properties)
.\gradlew.bat assembleGenericRelease -PnoSplits

# Fast Debug APK install to connected device/emulator
.\gradlew.bat installGenericDebug -PnoSplits
```

---

## License & Attribution

This project is a fork of **[JunkFood02/Seal](https://github.com/JunkFood02/Seal)** and is distributed under the **GNU General Public License v3.0 (GPL-3.0)**. See [LICENSE](LICENSE) for full details.
