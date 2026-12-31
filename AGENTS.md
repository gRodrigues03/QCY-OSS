# QCY OSS development guide

QCY OSS is an Android companion app for supported QCY Bluetooth audio devices. This fork is maintained by rdrgs and credits mrSpy for the original QCYbutMOD app. Keep that attribution and the upstream MIT copyright notice in [LICENSE](LICENSE).

## Workspace and build

- This repository has one Gradle module, `:app`. UI code uses Kotlin, Jetpack Compose Material 3, and Navigation Compose. The app targets API 37, compiles against Android SDK 37.2, and supports API 26 and later.
- Use the checked-in Gradle wrapper with a JDK compatible with the project’s Java 17 toolchain. Run `./gradlew :app:assembleDebug :app:testDebugUnitTest` from the repository root. On Windows, use `gradlew.bat`.
- Keep **QCY OSS** in user-facing names. Preserve the current namespace and application ID (`com.aegissoft.qcybutmod`, with `.debug` for debug builds) unless a package migration is explicitly requested. Package IDs, saved preferences, notification channels, and intent actions are compatibility identifiers.
- Keep user-facing copy in English in `app/src/main/res/values/strings.xml`. Put visible names there and use descriptive resource IDs. Keep source comments and current documentation in English.

## Where to work

| Area | Location under `app/src/main` |
| --- | --- |
| Navigation, permissions, and theme preferences | `java/com/aegissoft/qcybutmod/ui/MainActivity.kt` |
| Compose screens, reusable UI, and theme | `java/com/aegissoft/qcybutmod/ui/{screens,components,theme}` |
| BLE connection, GATT commands, and state reconciliation | `java/com/aegissoft/qcybutmod/core/bluetooth` |
| Device capabilities and model metadata | `java/com/aegissoft/qcybutmod/core/models` and `res/raw/products.json` |
| EQ, earbud locator, and fit test | `java/com/aegissoft/qcybutmod/core/audio` |
| Panel cache and diagnostics | `java/com/aegissoft/qcybutmod/core/{net,utils}` |
| Quick Settings tile and connection notification | `java/com/aegissoft/qcybutmod/core/service` |

JVM tests live under `app/src/test`. Check [PROJECT.md](PROJECT.md) for protocol and implementation notes. [ADB_LIVE_TEST_NOTES.md](ADB_LIVE_TEST_NOTES.md) records historical observations.

## Implementation constraints

- Gate hardware controls by model capabilities and connection state. Keep protocol command encoding in `QcyProtocol` and reuse the existing GATT queue in `BleConnectionManager`.
- Preserve the distinction between unknown battery data and a valid reported level. Use `BatteryTracker` rather than adding independent readings to individual screens.
- Preserve the distinction between a missing multipoint response and a device-reported empty list. Keep local Android pairings labeled separately.
- Keep shading and accent preferences independent. Neutral accents grayscale the main palette. Warning, success, and charging colors convey state independently of the accent. Use the shared theme tokens instead of placing fixed colors in screens.
- Use the shared layout insets and the existing NavHost predictive back hooks. Make fit-test microphone access on demand. Do not reintroduce ambient microphone sampling, app-generated speech, or Live Translation as incidental changes.
- Keep local diagnostics and logs free of avoidable identifying data in documentation. When testing on hardware, distinguish observations from protocol assumptions and restore any device settings changed for verification.

## Verification

Run the debug build and JVM tests for code or resource changes. For BLE changes, use the existing protocol tests and note which model and firmware were exercised if hardware testing was performed. Separate build verification from device verification in reports.
