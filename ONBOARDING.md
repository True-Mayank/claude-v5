# LUXE Music - Onboarding Guide

A premium, offline-first Android music player with a hybrid Native-WebView architecture.

---

## Quick Start

### Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| JDK | 17 | Required by Gradle configuration |
| Android SDK | API 34 (Compile), API 24+ (Min) | Make sure build-tools and platforms are installed |
| Gradle | Included wrapper (v8.x) | Use `./gradlew` or `gradlew.bat` |

### Setup & Build (5 minutes)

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

## Architecture Overview

LUXE Music uses a **Hybrid Native/WebView** architecture:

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
| Frontend UI | HTML5, CSS3, Modern JS (ES6+) | Highly customizable, themeable audio UI |
| Bridge | `androidx.webkit` + `@JavascriptInterface` | Native <-> WebView bi-directional messaging |
| Dependency Injection | Hilt | Scoped dependency injection |
| Audio Engine | AndroidX Media3 / ExoPlayer | Background audio, MediaSession, foreground service |
| Database | Room | Local caching for songs, playlists, history |
| Preferences | DataStore | App settings and user choices |

---

## Key Files & Modules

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

## Common Developer Tasks

### Add a New Native Feature to the UI

1. Add a `@JavascriptInterface` method in `JavaScriptBridge.kt`.
2. Expose the call in `assets/bridge.js`.
3. Call it from relevant JS modules (e.g., `player.js`).

### Add a New Database Field or Table

1. Update/create Entity class in `data/db/entity/`.
2. Update/create DAO in `data/db/dao/`.
3. Increment `AppDatabase` version and add migration if needed.
4. Update repository implementation.

---

## Testing Strategy

- **Unit Tests (`app/src/test/`):** Covers repositories (`SongRepositoryTest`, `PlaylistRepositoryTest`) and `SettingsDataStoreTest` using `MockK`, `Robolectric`, `Truth`, and `Turbine`.
- Run tests via Gradle:
  ```bash
  ./gradlew test
  ```
