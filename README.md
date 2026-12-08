<p align="center"><img src="docs/promo/banner.png" alt="WhiteSmoke OBD – read your car's OBD2 data with a low-cost ELM327 adapter"></p>

# WhiteSmoke OBD

Free app for **Android and iPhone** that connects to your car's OBD2 port through an **ELM327** adapter and shows live vehicle data in
plain language. No ads, no tracking, no account. Licensed under Apache 2.0 – use at your own risk (see below).

**Download:** [latest release](../../releases/latest) → `WhiteSmokeOBD-<version>-debug.apk` (Android 7.0+) or
`WhiteSmokeOBD-<version>.ipa` (iPhone, iOS 15+).
**How to install:** [INSTALL.md](INSTALL.md) (Android and iPhone, step by step).
**User guide:** [PDF](docs/WhiteSmoke-OBD-User-Guide.pdf) · [online](docs/NAVODILA_EN.md)

## Screenshots

<p align="center">
<img src="docs/promo/01-dashboard.png" width="250" alt="My view: key values, gauges and charts">
<img src="docs/promo/02-diagnosis.png" width="250" alt="Trouble codes with causes and fixes">
<img src="docs/promo/03-performance.png" width="250" alt="0–100 km/h measurement with split times and chart">
</p>
<p align="center">
<img src="docs/promo/04-sensors.png" width="250" alt="Sensors with plain-language explanations">
<img src="docs/promo/05-hud.png" width="250" alt="Mirrored head-up display for the windscreen">
<img src="docs/promo/06-dark.png" width="250" alt="Dark theme">
</p>

Screenshots show the built-in demo vehicle (simulated data).

## Features

- **Reads, does not tamper:** a closed list of allowed commands (AT setup, Mode 01, 03, 07, 0A, 06, 09). Coding,
  actuator tests and similar are rejected before they reach the adapter. **The only exception is clearing trouble
  codes (Mode 04)** – only after a double confirmation by the user and at their own risk.
- **Works with cheap clones:** strictly sequential command queue, tolerant parsing, unsupported optional commands
  are skipped, three speed profiles.
- **My view:** key values as horizontal bars (oil, coolant, battery, boost; on hybrids the main battery), your own
  choice and order of sensors, digital / analog / both, charts.
- **Sensors:** ~200 parameters (the whole SAE J1979 standard) with normal ranges, an "i" button with a plain-language
  explanation, charts, live phone GPS, CSV recording and HUD (mirrored) mode.
- **Diagnosis:** warnings and predictions, trouble codes with explanations, causes and fixes, controller self-tests
  (misfires per cylinder), readiness for the roadworthiness test, clearing codes in a separate tab.
- **Performance:** 0–100 km/h, 0–402 m, custom ranges and distances, split times, five chart types, compare up to six
  runs (also from different vehicles), braking distance and target braking. Results are for information only.
- **Vehicles:** recognition from VIN, several vehicle profiles; engine data from free public sources (RDW, EPA, NHTSA)
  only when you press the button.
- **Languages:** English (default), German, French, Spanish, Italian, Portuguese, Polish, Slovenian.
- **iPhone:** the same functions with a Bluetooth LE or Wi-Fi ELM327 adapter (classic-Bluetooth adapters do not work on
  iPhone). Not in the App Store – installed from the release page with Sideloadly or SideStore and a free Apple ID.

## Install

- **Android:** download the APK from the [latest release](../../releases/latest), open it, allow "Install unknown apps"
  and, on a Play Protect warning, choose "Install anyway".
- **iPhone:** download the `.ipa` to a Windows PC or Mac and install it with **Sideloadly** and your free Apple ID; the
  signature has to be renewed every 7 days (Apple rule).

Full step-by-step instructions, adapter connection and troubleshooting: **[INSTALL.md](INSTALL.md)**.

## Build

JDK 17+ and Android SDK (platform 36); set `sdk.dir` in `local.properties`.

```
gradlew.bat testDebugUnitTest assembleDebug
```

Kotlin 2.2, Compose Multiplatform + Material 3 (own charts and gauges), kotlinx.coroutines. The screens and the
vehicle logic (ELM327 session, command whitelist, PID catalogue, fault codes, measurements, warnings) are a Kotlin
Multiplatform module (`shared/`) used by both Android and iPhone; only the adapter connection, GPS and storage are
platform-specific. All libraries are Apache 2.0.

**iPhone without a Mac:** GitHub Actions builds the unsigned `.ipa` and runs the app and the shared tests in the iPhone
simulator (`.github/workflows/ios.yml`, `shared-ios.yml`).

## Terms of use and disclaimer

The full terms (Slovenian and English) are shown in the app on first start and must be accepted.

- The app is free and provided **"as is", without any warranty**.
- You use it **entirely at your own risk** and are solely responsible for its use.
- The author is **not liable for any damage** of any kind, to the extent permitted by law.
- All values, ranges, explanations and measurements are for information only and are not a diagnosis.
- Do not operate the phone while driving; do not run performance measurements on public roads.

## Security

How to report a vulnerability and how the app is protected: [SECURITY.md](SECURITY.md).

## License

[Apache License 2.0](LICENSE) – see also [NOTICE](NOTICE).
