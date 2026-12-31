# QCY OSS

QCY OSS is an open-source Android companion app for supported QCY earbuds and headphones. It connects over Bluetooth Low Energy (BLE) to read device state and adjust hardware settings.

Maintained by **rdrgs**. This project is a fork of **[QCYbutMOD](https://github.com/MrSpy00/QCYbutMOD)**, originally developed by **[mrSpy (MrSpy00)](https://github.com/MrSpy00)**. Thanks to the original developer for the Android app and the QCY protocol work this fork builds on.

## Features

- **Battery and connection status** for the left earbud, right earbud, and charging case when the hardware reports those values.
- **Noise control** with ANC, transparency, and normal modes. Environment presets and intensity controls depend on the device.
- **Audio controls** for gaming mode, LDAC, in-ear detection, sleep mode, channel balance, and built-in earbud prompt volume where supported.
- **Parametric EQ and touch gestures** with presets, channel controls, and earbud button remapping on compatible models.
- **Multipoint, Find My Earbuds, and fit testing** where available. Multipoint distinguishes earbud-reported devices from the Android phone’s local Bluetooth pairings.
- **Android integration** with an ANC Quick Settings tile and a device-status notification.
- **Appearance** with independent shading and accent choices. Shading offers Auto, Light, Dark, and pure OLED Black. Colors include Material You (the default), rdrgs Neutral, and custom accents.

Feature availability varies by model and firmware. The bundled device catalog helps the app identify capabilities. Testing on one model does not establish compatibility with every catalog entry.

## Getting started

1. Pair your QCY device in Android’s Bluetooth settings.
2. Open QCY OSS and grant the Bluetooth permissions it requests. Android may also request location access for device discovery.
3. Choose your earbuds from the device picker. If the official QCY app is running, close it to avoid connection conflicts.
4. Use Settings to manage the device, customize appearance, or share local diagnostics.

The app supports **Android 8.0 and later** (API 26+). Wallpaper-based Material You colors require Android 12 or later.

## Build from source

Use Android Studio with JDK 17 or a compatible Gradle JDK and Android SDK Platform **37.2**. The project uses the checked-in Gradle wrapper.

```sh
git clone https://github.com/gRodrigues03/QCY-OSS.git
cd QCY-OSS
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

On Windows, run `gradlew.bat :app:assembleDebug :app:testDebugUnitTest`. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. You can also open the repository in Android Studio and run the `app` configuration.

The debug application ID ends in `.debug`. Release builds currently use the local debug signing configuration. Android requires matching package IDs and signing keys for in-place updates, so use a consistent signing key for builds you distribute.

## Privacy

Earbud controls run locally over Bluetooth. The app may contact QCY’s service to download model-specific panel metadata, which it caches locally. The microphone is used for the ear tip fit test and requested when needed. Bluetooth diagnostics and crash reports are stored locally and can be shared from Settings.

## Contributing

See [AGENTS.md](AGENTS.md) for the project layout, implementation constraints, and verification commands. For device-specific issues, include the earbud model, firmware version, Android version, and steps to reproduce. Review diagnostic logs for Bluetooth addresses or other identifying data before sharing them.

## License

QCY OSS is distributed under the [MIT License](LICENSE), which includes the upstream copyright notice. This is an independent community project and is not affiliated with QCY.
