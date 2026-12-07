<p align="center"><img src="docs/logo.png" width="128" alt="WhiteSmoke OBD logo"></p>

# WhiteSmoke OBD

Free Android app that connects to your car's OBD2 port through an **ELM327** adapter and shows live vehicle data in
plain language. No ads, no tracking, no account. Licensed under Apache 2.0 – use at your own risk (see below).

**Download:** [latest release](../../releases/latest) → `WhiteSmokeOBD-<version>-debug.apk` (Android 7.0+).
**User guide:** [PDF](docs/WhiteSmoke-OBD-User-Guide.pdf) · [online](docs/NAVODILA_EN.md)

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

## Install

1. Download the APK from the [latest release](../../releases/latest) and open it on the phone.
2. Allow "Install unknown apps" for the app you opened it with; on a Play Protect warning choose "Install anyway".
3. Pair the ELM327 adapter in the phone's Bluetooth settings (PIN 1234 or 0000), then in the app:
   Vehicle → Select Bluetooth device.

## Build

JDK 17+ and Android SDK (platform 36); set `sdk.dir` in `local.properties`.

```
gradlew.bat testDebugUnitTest assembleDebug
```

Kotlin 2.2, Jetpack Compose + Material 3 (own charts and gauges), kotlinx.coroutines, SharedPreferences.
All libraries are Apache 2.0.

## Terms of use and disclaimer

The full terms (Slovenian and English) are shown in the app on first start and must be accepted.

- The app is free and provided **"as is", without any warranty**.
- You use it **entirely at your own risk** and are solely responsible for its use.
- The author is **not liable for any damage** of any kind, to the extent permitted by law.
- All values, ranges, explanations and measurements are for information only and are not a diagnosis.
- Do not operate the phone while driving; do not run performance measurements on public roads.

## License

[Apache License 2.0](LICENSE) – see also [NOTICE](NOTICE).
