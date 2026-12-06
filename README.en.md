# HTML2APK · On-device HTML → APK Converter

[简体中文](README.md) | English

HTML2APK is an Android app that turns a local HTML file into an installable APK entirely on the phone. It asks for an app name and package name, then builds, signs, and launches the installer locally. Binary manifest encoding, ZIP assembly, and v1/v2 signing are implemented in pure Java, with no aapt2 / d8 / Gradle / Android SDK / server dependency.

Current release: **v1.3.1** (same APK build as v1.3) | Minimum Android: **8.0 (API 26)** | License: **MIT**

## Features

- Fully offline packaging and signing on the phone.
- Pure Java pipeline: handwritten AXML, ZIP assembly, and embedded apksig for v1/v2 signing.
- Custom app name and package name, with one-tap generation and installer launch.
- Runtime per-package RSA 2048 signing identities generated on device; no private keys are stored in the repository.
- Signing keys can be exported to a password-protected PKCS12 backup and restored on another device through the system file picker.
- Bilingual UI (Chinese/English), following the system language.

## Requirements

- Runtime: Android 8.0 (API 26) or later.
- Build: JDK 17, Android build-tools 34, and platform 34.

## Download

- Release page: https://github.com/gfgjdkf/HTML-TO-APK/releases/tag/v1.3.1
- APK: https://github.com/gfgjdkf/HTML-TO-APK/releases/download/v1.3.1/HTML2APK-v1.3.1.apk
- Source archive: https://github.com/gfgjdkf/HTML-TO-APK/releases/download/v1.3.1/HTML2APK-Android-v1.3.1-source.zip (the source is also in this repository)

## Backing up and migrating signing keys

1. On the old device, tap "Export keys" at the bottom of the main screen, set a password of at least 6 characters, and choose a save location to create a `.p12` file.
2. Move the `.p12` file to the new device, or keep it somewhere safe.
3. On the new device, install this app, tap "Import keys", select the file, and enter the password.
4. Imported keys keep in-place upgrades working for the same package names. Importing overwrites any existing keys for those packages.

## Build

```bash
export JDK=/path/to/jdk-17
export SDK=/path/to/android-sdk    # must contain build-tools/34.0.0 and platforms/android-34/android.jar
bash tools/build.sh
# output: build/HTML2APK.apk
```

The first build creates `keys/app.p12` and a random password file `keys/.pass` (mode 600, ignored by Git). You can override them with `KS_PATH`, `KS_ALIAS`, and `KS_PASS`.

## Versions and signing

- Release assets: `HTML2APK-v1.3.1.apk` and `HTML2APK-Android-v1.3.1-source.zip`; both report versionName `1.3` / versionCode `4` and package `com.htmitoapk.A`.
- The source is imported in this repository (commit `ba78678`); the release tag is `v1.3.1`. The APK's `assets/shell.dex` is byte-identical to the file in the source archive.
- Current `main` adds PKCS12 signing-key export/import on top of v1.3.1; the existing v1.3.1 APK asset does not include this feature yet.
- Generated apps are signed at runtime with per-package RSA 2048 keys stored in the app's private `files/signing/` directory. The same package on the same device keeps its key, so in-place upgrades work; clearing app data, uninstalling, or switching devices creates a new key, and previously generated apps must be uninstalled before reinstalling.
- "Export keys" writes all package identities to a password-protected PKCS12 file; "Import keys" restores them. The backup contains private keys, so keep it safe. Importing overwrites existing keys for the same packages.
- No private keys or keystores are committed. Build keys live in `keys/` and are ignored by Git.

## License

MIT. `libs/apksigner.jar` comes from the Android Open Source Project and is licensed under Apache License 2.0.
