# HTML2APK · On-device HTML → APK Converter

[简体中文](README.md) | English

HTML2APK is an Android app that turns a local HTML file into an installable APK entirely on the phone. It asks for an app name, package name, and version info, then builds, signs, and launches the installer locally. Binary manifest encoding, ZIP assembly, and v1/v2 signing are implemented in pure Java, with no aapt2 / d8 / Gradle / Android SDK / server dependency.

Current release: **v1.3.2** | Minimum Android: **8.0 (API 26)** | License: **MIT**

## Features

- Fully offline packaging and signing on the phone.
- Pure Java pipeline: handwritten AXML, ZIP assembly, and embedded apksig for v1/v2 signing.
- Custom app name, package name, version name, and version code (defaults `1.0` / `1`), with one-tap generation and installer launch.
- Runtime per-package RSA 2048 signing identities generated on device; no private keys are stored in the repository.
- Generated apps load local assets only: `file://` cross-origin access and cleartext traffic are disabled, no `INTERNET` permission is requested, and JavaScript is kept only for local pages.
- Bilingual UI (Chinese/English), following the system language.

## Usage

1. Open HTML2APK and pick a local HTML file.
2. Enter the app name, package name (a lowercase reverse-domain name such as `com.example.myapp` is recommended), and version name / version code (defaults `1.0` / `1`).
3. Tap Build and wait for the APK.
4. Tap Install and allow unknown sources when prompted.
5. The page is bundled into the APK and loaded over `file://`; only same-origin local resources are allowed and the generated app has no network permission.

## Requirements

- Runtime: Android 8.0 (API 26) or later.
- Build: JDK 17, Android build-tools 34, and platform 34.

## Download

- Release page: https://github.com/gfgjdkf/HTML-TO-APK/releases/tag/v1.3.2
- APK: https://github.com/gfgjdkf/HTML-TO-APK/releases/download/v1.3.2/HTML2APK-v1.3.2.apk
- Source archive: https://github.com/gfgjdkf/HTML-TO-APK/releases/download/v1.3.2/HTML2APK-v1.3.2-source.zip (the source is also in this repository)
- Signing: v1.3.2 uses a new signing certificate, SHA-256 `A9:B2:84:26:6F:80:2E:DC:88:18:F2:F0:4E:03:07:EA:53:16:4D:66:89:FB:0A:95:EC:3B:DF:DF:0B:EA:19:31`, different from v1.3.1; uninstall the old version before installing this one.

## Build

```bash
export JDK=/path/to/jdk-17
export SDK=/path/to/android-sdk    # must contain build-tools/34.0.0 and platforms/android-34/android.jar
bash tools/build.sh
# output: build/HTML2APK.apk
```

The first build creates `keys/app.p12` and a random password file `keys/.pass` (mode 600, ignored by Git). You can override them with `KS_PATH`, `KS_ALIAS`, and `KS_PASS`.

The script compiles `src/com/doubao/html2apk/shell/ShellActivity.java` with `javac`, converts it to `build/assets/shell.dex` with `d8` from build-tools, and packages that dex into the APK. `app/assets/shell.dex` is only a checked-in prebuilt copy; every build regenerates the dex from source instead of reusing it. If build-tools are missing, the script stops with an explicit message naming the expected directory and environment variables instead of silently falling back to the old dex.

## Limitations

- Generated apps do not request `INTERNET` and have cleartext traffic disabled, so they can only use local assets packaged into the APK and cannot call remote endpoints.
- Generated apps have no custom icon (`resources.arsc` is not produced on the phone) and show the system default icon.
- In-place upgrades rely on the signing key stored on the device; clearing app data or switching devices requires uninstalling the old app first.

## Versions and signing

- Release assets: `HTML2APK-v1.3.2.apk` and `HTML2APK-v1.3.2-source.zip`; both report versionName `1.3.2` / versionCode `5` and package `com.htmitoapk.A`.
- The release tag `v1.3.2` points to source commit `b18d15c`. The APK's `assets/shell.dex` is regenerated from source by `tools/build.sh`, not reused from a prebuilt binary.
- Release assets and tags are immutable after publication.
- v1.3.2 uses a new signing certificate, different from v1.3.1; uninstall v1.3.1 before installing v1.3.2. SHA-256 fingerprint: `A9:B2:84:26:6F:80:2E:DC:88:18:F2:F0:4E:03:07:EA:53:16:4D:66:89:FB:0A:95:EC:3B:DF:DF:0B:EA:19:31`.
- Generated apps are signed at runtime with per-package RSA 2048 keys stored in the app's private `files/signing/` directory. The same package on the same device keeps its key, so in-place upgrades work; clearing app data, uninstalling, or switching devices creates a new key, and previously generated apps must be uninstalled before reinstalling.
- No private keys or keystores are committed. Build keys live in `keys/` and are ignored by Git.

## License

MIT. `libs/apksigner.jar` comes from the Android Open Source Project and is licensed under Apache License 2.0.
