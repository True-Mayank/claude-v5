# LUXE Music

> A premium, offline-first Android music player built with modern architecture.

[![Build LUXE Music APK](https://github.com/your-username/freellm-luxe-main/actions/workflows/build-release.yml/badge.svg)](https://github.com/your-username/freellm-luxe-main/actions/workflows/build-release.yml)

## 1. Project Overview

**LUXE Music** is a high-performance, feature-rich Android music player designed to deliver a premium listening experience entirely offline. It utilizes a **Hybrid Native + WebView Architecture** — combining the raw power of Android's native media APIs (ExoPlayer, MediaSession) with a highly customizable, modern HTML5/CSS3/ES6+ frontend interface.

### Key Features
- **Native Android Architecture:** Kotlin, Hilt DI, Room DB, DataStore, Media3/ExoPlayer
- **WebView UI:** Modern, fluid HTML5/CSS3/ES6+ interface driven by a custom Native Bridge
- **Storage Access Framework (SAF):** Persistent folder permissions without duplicating files
- **Advanced Audio:** 10-band EQ, crossfade, speed/pitch control, reverb, bass boost, visualizer
- **Library Management:** Playlists, favorites, recent tracks, smart sorting
- **Premium Themes:** Dynamic album colors, Material You support, 5 UI styles
- **Gesture Control:** Swipe volume/brightness, tap playback, haptic feedback
- **Background Playback:** Foreground service, MediaSession, lock screen controls
- **Lyrics Support:** LRC parsing with timed display

---

## 2. Architecture

### System Overview

```
+-------------------------------------------------------------+
|                      UI Layer (WebView)                      |
|  assets/index.html + app.js, player.js, equalizer.js, etc. |
+-------------------------------------------------------------+
                              |
                     JavaScriptBridge.kt
                              |
+-------------------------------------------------------------+
|                     Native Android Core                     |
|  - MainActivity.kt (WebView Container)                       |
|  - LuxeMediaSessionService.kt (ExoPlayer + MediaSession)    |
|  - AudioEffectsManager.kt & EqualizerManager.kt             |
|  - Repositories & Room DB (Song, Playlist, PlayHistory)     |
+-------------------------------------------------------------+
```

### Tech Stack
| Layer | Technology | Purpose |
|-------|-----------|---------|
| Frontend UI | HTML5, CSS3, Modern JS | Highly customizable, themeable audio UI |
| Bridge | `androidx.webkit` + `@JavascriptInterface` | Native <-> WebView bi-directional messaging |
| Dependency Injection | Hilt | Scoped dependency injection |
| Audio Engine | AndroidX Media3 / ExoPlayer | Background audio, MediaSession, foreground service |
| Database | Room | Local caching for songs, playlists, history |
| Preferences | DataStore | App settings and user choices |

---

## 3. Project Structure

```
freellm-luxe-main/
├── .github/
│   └── workflows/
│       └── build-release.yml   # GitHub Action to build APK
├── app/
│   ├── build.gradle.kts        # App-level Gradle config
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml
│   │   │   ├── assets/         # WebView UI (index.html, app.js, etc.)
│   │   │   ├── java/com/luxe/music/
│   │   │   │   ├── LuxeApplication.kt
│   │   │   │   ├── di/         # Hilt Modules
│   │   │   │   ├── player/     # ExoPlayer, Audio Effects, Media Service
│   │   │   │   ├── ui/         # MainActivity, JS Bridge
│   │   │   │   └── data/       # Room DB, Repositories, DataStore
│   │   │   └── res/            # Android resources (icons, themes)
│   │   ├── test/               # Unit tests (Robolectric, MockK)
│   │   └── androidTest/        # Instrumentation tests
├── gradle/                     # Gradle wrapper
├── build.gradle.kts            # Project-level Gradle config
├── settings.gradle.kts
├── gradle.properties           # AndroidX enabled, JVM settings
└── README.md
```

---

## 4. Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| JDK | 17 | Required by Gradle configuration |
| Android SDK | API 35 (Compile), API 24+ (Min) | Make sure build-tools and platforms are installed |
| Gradle | Included wrapper (v8.x) | Use `./gradlew` or `gradlew.bat` |

---

## 5. Local Setup & Build

1. **Open Project:**
   Open the `freellm-luxe-main` directory in Android Studio.

2. **Build Debug APK:**
   ```bash
   ./gradlew assembleDebug
   ```

3. **Run Unit Tests:**
   ```bash
   ./gradlew test
   ```

4. **Run On Device/Emulator:**
   Deploy `app-debug.apk` onto an Android 7.0+ (API 24+) device or emulator.

---

## 6. GitHub Actions: Build APK Automatically

This project is configured with a GitHub Actions workflow (`.github/workflows/build-release.yml`) that automatically builds the debug APK on every push to `main` and on manual dispatch.

### How to use it:
1. Push your code to the `main` branch of your GitHub repository.
2. Go to the **Actions** tab in your GitHub repository.
3. Select the **Build LUXE Music APK** workflow.
4. The workflow will:
   - Check out the code
   - Setup JDK 17 and Android SDK 35
   - Compile and build the APK using `./gradlew assembleDebug`
   - Upload the generated APK as a downloadable artifact (`LUXE-Music-APK`)
5. Once complete, click on the workflow run, scroll to **Artifacts**, and download `LUXE-Music-APK.zip`.
6. Extract the zip to find `app-debug.apk`, which you can install on any Android device.

---

## 7. Key Files & Modules

### Native Code (`app/src/main/java/com/luxe/music/`)

| File / Folder | Purpose |
|---------------|---------|
| `LuxeApplication.kt` | Application class with Hilt setup |
| `ui/MainActivity.kt` | Main Entry Point; hosts WebView and connects JS bridge |
| `ui/JavaScriptBridge.kt` | Exposes Native methods to JavaScript and calls JS back |
| `player/LuxeMediaSessionService.kt` | Foreground media service handles background play & notification |
| `player/ExoPlayerWrapper.kt` | ExoPlayer setup and state observation |
| `player/AudioEffectsManager.kt` | 10-band EQ, Reverb, Pitch, Speed, Bass Boost, Virtualizer |
| `data/db/` | Room database schema, DAOs (`SongDao`, `PlaylistDao`, etc.) |
| `data/repository/` | Clean Architecture Repositories |

### Web Assets (`app/src/main/assets/`)

| File | Purpose |
|------|---------|
| `index.html` | Single Page Application entry point |
| `bridge.js` | JS-side bridge to native Android functions |
| `app.js` | App initialization and global state |
| `player.js` | Player controls, progress bar, queue |
| `equalizer.js` | Graphic equalizer and audio effect controls |
| `library.js` | Song, playlist, folder rendering |
| `theme.js` | Material You & custom theme handling |
| `visualizer.js` | Audio visualizer canvas rendering |

---

## 8. Contributing

### Branch Strategy
- `main` protected
- feature/fix branches with ticket IDs

### PR Requirements
- CI green
- Tests updated
- Why documented
- Self-review completed

### Commit Convention
- `feat(scope): ...`
- `fix(scope): ...`
- `docs: ...`

---

## 9. License

This project is licensed under the MIT License - see the LICENSE file for details.