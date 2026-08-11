# ALBAZ PRAYER ATLAS — Android v1.0.0

Native Android shell for the existing ALBAZ PRAYER ATLAS scientific web application.

## Architecture

- Kotlin application shell.
- Android WebView backed by `WebViewAssetLoader`.
- The original web application is packaged unchanged under `app/src/main/assets/web/`.
- The existing DE440 binary web pack is embedded with the app assets.
- Android runtime location permissions are bridged to WebView geolocation.
- Blob/data-URL exports are saved through Android storage APIs.
- External top-level links open in the system browser.

## Build requirements

- Android Studio with Android SDK 36 installed.
- JDK 17 or newer supported by the selected Android Studio/Gradle environment.
- Android Gradle Plugin 9.0.1.
- Gradle 9.1.0.

If a Gradle wrapper is not yet present, generate it once from the `android` directory with an installed Gradle 9.1.0:

```bash
gradle wrapper --gradle-version 9.1.0
```

Then build:

```bash
./gradlew assembleDebug
./gradlew bundleRelease
```

On Windows use `gradlew.bat` after generating the wrapper.

## Scientific-code policy

The Android shell intentionally does not duplicate or reimplement the prayer-time/astronomical algorithms. `index.html`, `styles.css`, the service worker, media, and the DE440 files are copied from the same repository revision into Android assets so the web and Android editions share the same scientific implementation.

## Offline behavior

The calculation core and embedded static data/DE440 files are packaged locally. Any third-party online map tiles or remote network layers used by the web UI still require network connectivity unless separately replaced by offline tile data.
