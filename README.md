<p align="center"><img src="docs/promo/banner.png" alt="WhiteSmoke OBD – read your car's OBD2 data with a low-cost ELM327 adapter"></p>

# WhiteSmoke OBD

Free app for **Android and iPhone** that connects to your car's OBD2 port through an **ELM327** adapter and shows live vehicle data in
plain language. No ads, no tracking, no account. Licensed under Apache 2.0 – use at your own risk (see below).

**Download:** [latest release](../../releases/latest) → `WhiteSmokeOBD-<version>-debug.apk` (Android 7.0+) or
`WhiteSmokeOBD-<version>.ipa` (iPhone, iOS 15+).
**How to install:** [INSTALL.md](INSTALL.md) (Android and iPhone, step by step).
**User guide:** [PDF](docs/WhiteSmoke-OBD-User-Guide.pdf) · [online](docs/NAVODILA_EN.md)

## Video

<p align="center"><a href="../../raw/main/docs/promo/film.mp4"><img src="docs/promo/film.webp" width="720" alt="WhiteSmoke OBD film: a warning light, the adapter, live data, fault codes, torque and power, battery test"></a></p>

**[Download the film](../../raw/main/docs/promo/film.mp4)** (1:42, with sound, 8 MB) · [Full HD](https://github.com/imperiul/WhiteSmoke-OBD/releases/download/v2.1.7/WhiteSmoke-OBD-film.mp4) (92 MB) ·
[subtitles](docs/promo/film.srt). App screens come from the built-in demo with simulated data; the 3D scenes are an illustration. The voice is computer
generated (Kokoro-82M).

## Screenshots

<p align="center">
<img src="docs/promo/01-dashboard.png" width="200" alt="Clear status: the verdict in one sentence and tiles with trends">
<img src="docs/promo/07-electric.png" width="200" alt="Electric drive: live energy flow and battery">
<img src="docs/promo/08-hybrid.png" width="200" alt="Hybrid system: engine, motor and battery">
<img src="docs/promo/06-dark.png" width="200" alt="Cockpit look in the dark theme">
</p>
<p align="center">
<img src="docs/promo/02-diagnosis.png" width="200" alt="Trouble codes with causes and fixes">
<img src="docs/promo/03-performance.png" width="200" alt="0–100 km/h measurement with split times and chart">
<img src="docs/promo/04-sensors.png" width="200" alt="Engine torque and power drawn live on one chart">
<img src="docs/promo/05-hud.png" width="200" alt="Mirrored head-up display for the windscreen">
</p>
<p align="center">
<img src="docs/promo/09-combined.png" width="200" alt="Build your own chart with up to four sensors">
<img src="docs/promo/10-control-units.png" width="200" alt="Trouble codes from all control units">
<img src="docs/promo/11-battery-test.png" width="200" alt="Hybrid battery test with internal resistance per cell or block">
<img src="docs/promo/12-menu.png" width="200" alt="One menu with every function and a search">
</p>

Screenshots show the built-in demo vehicle (simulated data).

## Features

- **Reads, does not tamper:** every command passes a closed allow-list (adapter setup, OBD2 read modes, and read-only
  requests to a fixed list of control units). Everything else is rejected before it reaches the adapter. **Two exceptions,**
  both only after a double confirmation by the user and at their own risk: clearing trouble codes, and car functions.
- **Car functions and settings (experimental):** locking, boot, lights and a few comfort settings for Toyota/Lexus, Hyundai/Kia,
  Nissan, Renault, smart and GM/Opel, using publicly documented commands. Sent only while the car reports standing still; not yet
  tested by us on real cars. Brakes, airbags, ignition, seat belt warnings and keys are never touched.
- **Works with cheap clones:** strictly sequential command queue, tolerant parsing, unsupported optional commands
  are skipped, three speed profiles. Capable adapters (e.g. OBDLink MX+) are recognised and read faster; a dropped
  connection is restored automatically.
- **My view in three looks:** *Clear status* (the verdict in one sentence and tiles with trends), *Cockpit* (large rev counter
  and gauges) or your own cards. Cold-engine marking with a suggested rev limit.
- **Electric and hybrid cars (experimental):** live energy-flow picture, charge, battery and motor power, battery health from cell differences, cells and
  temperatures for Hyundai/Kia, the Volkswagen group, Nissan, Renault/Dacia, MG, Peugeot/Citroën/Opel/Fiat, Ford, Chevrolet,
  BYD, Volvo/Polestar, Mercedes-Benz, Honda, Mitsubishi and Toyota/Lexus hybrids. Read only; what is shown depends on the
  model ([list](docs/NAVODILA_EN.md#72-which-cars)).
- **Control unit data (experimental):** odometers of several control units compared with each other, tyre pressures, 12 V battery, oil and
  service, particulate filter, misfires, gearbox, brakes and more for 24 groups of makes – whatever your car sends ([details](docs/NAVODILA_EN.md#75-control-unit-data-and-mileage-check)).
- **Car picture with three views:** overview, wheels and temperatures – each value at its place in the car; a low tyre pressure turns red.
- **Vehicle functions (experimental):** lights, indicators, doors, locking, seat belts, heating and climate for many makes, as far
  as the car sends them. Read only ([list](docs/NAVODILA_EN.md#74-vehicle-functions)).
- **Easy to find:** one menu lists every function in groups, with a search over functions, settings and live sensor values.
- **Data:** ~200 parameters (the whole SAE J1979 standard) with normal ranges and a page that explains what, how much, why,
  when and how; charts from 60 s to 1 h, your own chart with up to 4 sensors, live engine torque and power (over time or by
  rpm, like a dynamometer), an optional "read everything the car sends" mode, compass with the path driven, CSV recording
  and HUD (mirrored) mode.
- **All car data:** one search asks the control units for every publicly known value of your make (over 22,000 records for 25 groups of
  makes) and shows what the car answers; unconfirmed records are marked. Read only.
- **Tap anything:** a value, a chart or a part of the car in the picture opens its details; slide a finger across a chart to read values.
- **Discover unknown data (experimental):** finds data in your car that nobody has published; the search also runs while you drive, continues by itself on the next drive, and is reused for your other cars of the same group of makes; you compare, name and optionally share it. Read only.
- **Car functions and settings (experimental, sends commands to the car):** e.g. windows, locking, lights and display tests on makes with
  publicly known commands, only after two confirmations and while the car stands still ([list](docs/NAVODILA_EN.md#77-car-functions-and-settings-experimental)).
- **Diagnosis:** the most likely root cause of several faults – cause, effects, evidence and what to check (estimate), overview by vehicle system, warnings and predictions, over 14,000 trouble codes (generic and per make) with explanations, causes, fixes and safety warnings,
  conditions at the fault (freeze frame), self-tests (misfires per cylinder), readiness for the roadworthiness test, a report
  for a mechanic. Codes from all known control units (ABS/ESP, airbags, steering, cluster, body, climate, radar, camera …) for 25 groups
  of makes, with a wider search for unlisted ones – read only, experimental. On Ford/Mazda also from the MS-CAN bus with an adapter
  that supports it (e.g. OBDLink MX+). Hybrid battery test with internal resistance per block.
- **Performance:** 0–100 km/h, 0–402 m, custom ranges and distances, split times, five chart types, braking
  distance and target braking. Compare your cars side by side (up to six runs) in a table and on one chart. Results are for information only.
- **Vehicles:** recognition from VIN, several vehicle profiles; engine data from free public sources (RDW, EPA, NHTSA)
  only when you press the button.
- **Updates:** the app checks GitHub for a new version at most once a day (can be turned off), then downloads, verifies
  and offers to install it. On iPhone it opens the release page.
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

[Apache License 2.0](LICENSE) – except the data files in `shared/src/commonMain/kotlin/si/whitesmoke/obd/obd/raw/` adapted from [OBDb](https://github.com/OBDb), which are CC BY-SA 4.0. See [NOTICE](NOTICE).
