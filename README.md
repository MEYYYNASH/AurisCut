# AurisCut — Professional Android Video Editor

[![Android CI](https://github.com/auriscut-studio/auriscut-android/actions/workflows/android-ci.yml/badge.svg)](https://github.com/auriscut-studio/auriscut-android/actions/workflows/android-ci.yml)
[![Latest Release](https://img.shields.io/github/v/release/auriscut-studio/auriscut-android?label=Latest%20Release&color=22D3EE)](https://github.com/auriscut-studio/auriscut-android/releases/latest)
[![APK Downloads](https://img.shields.io/github/downloads/auriscut-studio/auriscut-android/total?color=10B981)](https://github.com/auriscut-studio/auriscut-android/releases)
[![Android API](https://img.shields.io/badge/Android-API%2024%2B-3DDC84)](https://developer.android.com)

AurisCut is a modern Android video editing suite built with **Kotlin**, **Jetpack Compose (Material 3)**, **Room**, and a native **GitHub Releases In-App Update System**. Designed with a charcoal dark studio workspace, multi-track timeline, beat-synced audio editing, and dedicated **Cambodian Creator & Khmer Unicode** support.

---

## GitHub Home Releases (Download Latest APK)

Download the latest verified Android build directly from the **GitHub Releases** tab:

- **[Latest Stable Release (`AurisCut.apk`)](https://github.com/auriscut-studio/auriscut-android/releases/latest)**
- **[All Published Releases & Changelogs](https://github.com/auriscut-studio/auriscut-android/releases)**
- **[Latest Version Metadata (`update.json`)](./update.json)**

Once installed, AurisCut automatically supports **in-app updates** directly from GitHub Releases under **Profile / Settings → About AurisCut → Check for Updates** — no external browser downloads required.

---

## Core Capabilities

- **Creative Home Dashboard**: Hero `+ New Project` Android Photo Picker launcher, Quick Tools (`Captions`, `Trim`, `Reels`), featured Templates (`Trending`, `Cinematic`, `Water Festival`, `Khmer New Year`, `Pchum Ben`, `Khmer Wedding`), and dynamic Recent Projects backed by Room SQLite.
- **Multi-Track Video & Audio Timeline**: Video, Audio, Text, Subtitle, PIP/Overlay, and Effects tracks with frame-stepping, magnetic snap-to-clip & beat markers, pinch/step zoom, undo/redo history, split, ripple delete, freeze frame, speed ramping, keyframes, masking, and chroma key.
- **5-Tab Audio & Beat Studio**: Basic mixing & ducking, Beat Detection & Beat-Synced triggers (Flash/Shake/Zoom/Auto Cut), Parametric EQ & Pitch, Microphone Voiceover Recorder, and SFX library.
- **Cambodian Creator & Khmer Unicode Support**: Bundled `Kantumruy Pro`, `Battambang`, and `Koulen` Khmer `.ttf` fonts, bilingual Khmer/English UI toggle, Khmer festival templates, and SRT subtitle import/export.
- **Accurate `versionCode` In-App Updater**: Compares installed Android `versionCode` against the latest published GitHub Release `update.json`, preventing false update prompts and blocking downgrades, with in-app progress tracking, APK package/signature verification, and Android Package Installer handoff.

---

## GitHub Actions CI/CD Workflows

Two automated workflows are pre-configured in `.github/workflows/`:

| Workflow | File | Trigger | Purpose |
| :--- | :--- | :--- | :--- |
| **Android CI** | [`.github/workflows/android-ci.yml`](./.github/workflows/android-ci.yml) | Push / PR to `main` | Runs `:app:testDebugUnitTest` (unit + Robolectric tests) and builds the debug APK artifact. |
| **GitHub Release Publisher** | [`.github/workflows/release-apk.yml`](./.github/workflows/release-apk.yml) | Push tag `v*.*.*` or Manual Run (`workflow_dispatch`) | Runs tests, extracts `versionName` & `versionCode` from `app/build.gradle.kts`, builds `AurisCut.apk`, generates `update.json` + `SHA256SUMS.txt`, and publishes a GitHub Release automatically. |

---

## How to Publish a New Release to GitHub Releases

### 1. Configure Signing Secrets (One-Time Setup)
To sign production release APKs with a consistent certificate (required for seamless Android in-app upgrades without signature mismatch), add these Repository Secrets in **GitHub → Settings → Secrets and variables → Actions**:

- `KEYSTORE_BASE64`: Base64-encoded upload keystore (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: Key password for alias `upload`

*(If these secrets are not yet set, the release workflow gracefully falls back to a signed debug APK for testing.)*

### 2. Update Repository Owner / Name in App Settings (or Default Config)
Replace `auriscut-studio` / `auriscut-android` in:
- `README.md` badge & release links
- `app/src/main/java/com/example/data/PreferencesRepository.kt` (or update directly inside the app under **Settings → About AurisCut → GitHub Release Connection**)

### 3. Bump Version & Push a Release Tag
Always increment `versionCode` in `app/build.gradle.kts` for every new installable build:

| Release | `versionName` | `versionCode` | In-App Update Result |
| :--- | :---: | :---: | :--- |
| First release | `1.0.0` | `1` | Baseline |
| Patch release | `1.0.1` | `2` | `Update available — Version 1.0.1` |
| Rebuild of same version | `1.0.1` | `3` | `Update available — New build available.` |
| Minor release | `1.1.0` | `4` | `Update available — Version 1.1.0` |

Then push a version tag (or run **Actions → AurisCut GitHub Release & APK Publisher → Run workflow**):

```bash
git tag v1.0.1
git push origin v1.0.1
```

GitHub Actions will automatically build `AurisCut.apk`, generate the matching `update.json` with exact `versionCode`, and attach both assets to the new GitHub Release.
