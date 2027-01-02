# EXE2APK

**Convert Windows (.exe) applications into Android (.apk) apps and run supported applications directly on Android.**

[![Android CI](https://github.com/stupidbreedy/EXE2APK/actions/workflows/android-ci.yml/badge.svg)](https://github.com/stupidbreedy/EXE2APK/actions/workflows/android-ci.yml)

EXE2APK is being built as a native Android application with a local compatibility runtime and an APK packaging workflow. The aim is to let users work with Windows application files on an Android device without installing Windows or relying on remote desktop.

> **Current status — early development.** This repository is the foundation of the converter. The native Android shell, Windows PE-header analyzer, and Windows-to-Android CPU architecture assessment are implemented. The assessment identifies when x86/x64 translation is needed; it does not include the translators. The Windows compatibility runtime, conversion pipeline, and application execution are not yet implemented. No EXE-to-APK conversion is currently available, and compatibility with Roblox Studio has not been established.

## What EXE2APK is building

A Windows executable cannot become an Android application by changing its extension. Windows and Android use different executable formats, system APIs, and runtime environments. EXE2APK is intended to provide the missing compatibility and packaging layers rather than simply rename files.

The planned workflow is:

1. Select a Windows `.exe` file on the Android device.
2. Inspect its metadata and determine relevant architecture and compatibility requirements.
3. Prepare the required Windows compatibility environment.
4. Package the application and its runtime components into an Android APK where feasible.
5. Install and launch the resulting Android package.

## Engineering principles

- **On-device operation:** the target is local execution on Android, not a Windows PC or remote streaming.
- **Real conversion:** report success only after the required runtime and packaging steps complete.
- **Compatibility transparency:** document tested applications, device architectures, and known limitations.
- **Reproducible builds:** keep the Android project and CI build process straightforward.
- **Responsible packaging:** respect third-party software licences and distribution restrictions.

## Development status

| Component | Status |
| --- | --- |
| Native Android application foundation | In progress |
| EXE selection and PE-header analysis (architecture, bitness, subsystem) | Implemented |\n| Windows CPU architecture vs Android ABI assessment | Implemented (diagnostic only) |
| Automatic device theme and manual theme control | Planned |
| Windows compatibility runtime | Not implemented |
| EXE compatibility analysis | Not implemented |
| APK packaging pipeline | Not implemented |
| Launching Windows applications on Android | Not implemented |
| Roblox Studio support | Not tested; not currently supported |

## Planned architecture

**Android app** handles file selection, configuration, progress, and results.

**Compatibility layer** provides the Windows-facing environment and architecture translation required by supported applications.

**Packaging engine** assembles the Android application and required runtime components into an APK.

**Compatibility checks** identify device capabilities, application requirements, and known limitations before conversion is attempted.

Runtime components will be selected only after evaluating their technical fit, licensing, security, and maintainability. Compatibility will be measured through real-device testing; it will not be assumed.

## Build from source

### Requirements

- Android Studio and Android SDK Platform 35
- JDK 17
- Gradle 8.9

### Get the source

```bash
git clone https://github.com/stupidbreedy/EXE2APK.git
cd EXE2APK
```

### Build

```bash
gradle assembleDebug
```

Run unit tests:

```bash
gradle testDebugUnitTest
```

If the build succeeds, the debug APK is located at:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Contributing

Contributions to Android platform support, compatibility research, testing, and documentation are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) before submitting a pull request.

Please include device model, Android version, CPU architecture, and reproducible steps when reporting compatibility results. Do not claim an application works unless it has been tested.

## Security

Do not upload private executables, credentials, signing keys, or personal files to public issues. See [SECURITY.md](SECURITY.md) for responsible disclosure guidance.

## Licence

Distributed under the MIT Licence. See [LICENSE](LICENSE).

---

EXE2APK is an independent project. Windows is a trademark of Microsoft Corporation. Android is a trademark of Google LLC. This project is not affiliated with or endorsed by either company.


## Latest test build

- App version: `0.2.0`
- Android install ID: `com.exe2apk.mobile` (changed to avoid package conflicts with earlier test APKs).
- APK filename: `Exe2Apk.apk`.
- The launcher icon uses the updated EXE-to-APK mark.
