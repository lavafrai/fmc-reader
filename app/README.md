# FMC Reader for Android and the web

## Features

- Create documents or import UTF-8 text and Markdown files up to 16 MiB.
- Edit text and preview Markdown before saving it to your watch.
- Rename, delete, or export documents from your library. Exported files include your checkmarks.

Your library lives on the watch. Drafts stay in memory, so **save or export your work before closing the app or browser tab**.

## Installation

- **Android 12 or later** — Install the `.apk` from [GitHub Releases][release-url].
- **Web** — Open [reader.fmc.lavafrai.id](https://reader.fmc.lavafrai.id). You need Web Bluetooth to sync.

Reader follows your device or browser language. It supports English and Russian and defaults to English for other languages. On Android 13 and later, you can choose a language for Reader in system settings.

## Connect your watch

1. Open **reader** on your watch and keep the library on screen.
2. Select **Connect** in the app. Allow Bluetooth access and select your watch if prompted.
3. Check that the six-digit codes match, then approve the connection on your watch.
4. Create or import a document and save it to the watch. Once the transfer finishes, you can disconnect and read offline.

## Build

Install JDK 21 and [Rust with rustup](https://rustup.rs/). Run the commands for your platform from the `app` directory. On Windows, use `.\gradlew.bat` instead of `./gradlew`.

### Android

Install Android SDK 37 and NDK `30.0.16248370`. Set `ANDROID_HOME` or specify `sdk.dir` in `local.properties`.

```sh
rustup target add aarch64-linux-android x86_64-linux-android
./gradlew :androidApp:assembleDebug
```

The APK is saved to `androidApp/build/outputs/apk/debug/androidApp-debug.apk`.

### Web

```sh
rustup target add wasm32-unknown-unknown
./gradlew :web:jsBrowserDistribution
python -m http.server 8173 --bind 127.0.0.1 --directory web/build/dist/js/productionExecutable
```

The last command serves your local build. The public version is at [reader.fmc.lavafrai.id](https://reader.fmc.lavafrai.id).

### iOS

The [iOS project](iosApp) is experimental. It requires an Apple Silicon Mac, Xcode, and XcodeGen. The build is unverified.

[release-url]: https://github.com/lavafrai/fmc-reader/releases
