# Installing WhiteSmoke OBD

WhiteSmoke OBD is free and is not in the Google Play store or the Apple App Store. You install it from the project's
GitHub release page: **[latest release](../../releases/latest)** → section **Assets**.

| Phone | File | Needs | Adapter |
|---|---|---|---|
| Android 7.0 or newer | `WhiteSmokeOBD-<version>-debug.apk` | only the phone | ELM327 – Bluetooth classic or Bluetooth LE |
| iPhone with iOS 15 or newer (not iPad) | `WhiteSmokeOBD-<version>.ipa` | a Windows PC or Mac, a cable and a free Apple ID | ELM327 – **Bluetooth LE or Wi-Fi only** |

> **Use at your own risk.** By installing and using the app you accept its terms of use (shown on first start). Values
> and measurements are for information only. Do not operate the phone while driving.

---

## Android

1. On the phone, open the [latest release](../../releases/latest) and tap `WhiteSmokeOBD-<version>-debug.apk` under
   **Assets** to download it.
2. Open the downloaded file (from the notification or the **Files** / **Downloads** app).
3. The phone asks to allow **Install unknown apps** for the app you opened it with (browser or Files) – allow it,
   go back and tap **Install**.
4. If **Google Play Protect** shows a warning ("unknown developer" / "app not scanned"), choose **More details →
   Install anyway**. The app is free and open source; Play Protect warns about every app that is not from Google Play.
5. Open **WhiteSmoke OBD**, read and accept the terms of use.

**Connect the adapter:** plug the ELM327 into the car's OBD2 socket (usually under the dashboard on the driver's side)
and switch the ignition on.

- Bluetooth classic adapter: pair it first in the phone's **Settings → Bluetooth** (PIN usually **1234** or
  **0000**), then in the app: **Menu → Vehicles and connection → Choose Bluetooth device**.
- Bluetooth LE adapter: no pairing needed – in the app: **Menu → Vehicles and connection → Scan for BLE adapters**.

**Update:** from version 2.1.0 on, the app checks GitHub for a new version (at most once a day, can be turned off), and after
you press **Download and install** it downloads, verifies and offers to install it. The first time, the phone asks you to allow
installing from this app. **From 2.0.0 you have to install the new APK by hand once** – over the old one; your vehicles, layout
and results are kept.
**Uninstall:** hold the app icon → **Uninstall**. All data is removed with it.

---

## iPhone

Apple allows apps outside the App Store only if you sign them yourself. That is free with your own Apple ID and is done
with a small program on your computer. The app is then valid for **7 days** and has to be signed again (one click, or
automatically – see below). This is an Apple rule, not a limitation of the app.

### What you need

- an iPhone with **iOS 15 or newer** and its cable,
- a **Windows PC or Mac**,
- a free **Apple ID** (the one you use on the iPhone is fine),
- an ELM327 adapter with **Bluetooth LE** (often sold as "Bluetooth 4.0", "BLE" or "for iOS") **or Wi-Fi**. The cheapest
  classic-Bluetooth adapters (paired with a PIN) **do not work on iPhone** – Apple does not let apps use them.

### Install with Sideloadly (Windows or Mac)

1. **Windows only:** install **iTunes** and **iCloud** from Apple's website (apple.com) – not the versions from the
   Microsoft Store. Sideloadly needs them to talk to the iPhone.
2. Download and install **Sideloadly** from its official website, sideloadly.io (free).
3. Download `WhiteSmokeOBD-<version>.ipa` from the [latest release](../../releases/latest) to the computer.
4. Connect the iPhone by cable, unlock it and tap **Trust** ("Trust this computer?").
5. Start Sideloadly. Your iPhone appears at the top. Drag the `.ipa` file into the window.
6. Enter your **Apple ID** e-mail and press **Start**. When asked, enter your Apple ID password and, if you use it, the
   two-factor code – only in Sideloadly's window. WhiteSmoke OBD itself never asks for your Apple ID.
7. Wait until Sideloadly says **Done**.
8. On the iPhone: **Settings → General → VPN & Device Management** → tap your Apple ID → **Trust**.
9. **iOS 16 or newer:** **Settings → Privacy & Security → Developer Mode** → switch on → the iPhone restarts → confirm
   **Turn On**.
10. Open **WhiteSmoke OBD** and accept the terms of use. When asked, allow **Bluetooth** (BLE adapters) and **Local
    Network** (Wi-Fi adapters). **Location** is asked only if you show the GPS readings and tap **Allow location**.

> **Note:** the iPhone version is built and checked in Apple's iPhone simulator, but the connection to a real adapter
> on a real iPhone has not been tested yet. Feedback is welcome (GitHub issues).

### Every 7 days

With a free Apple ID the signature is valid for 7 days. After that the app does not open until you sign it again:

- **Sideloadly:** connect the iPhone (or use Wi-Fi sync) and press **Start** again with the same `.ipa` – your data in
  the app is kept. Sideloadly can also refresh automatically while the computer is on.
- **SideStore** (free, alternative): after a one-time setup from the computer it re-signs the app on the iPhone itself.
  See sidestore.io.

A free Apple ID can have at most **3** self-signed apps installed at the same time.

### Connect the adapter on iPhone

- **Bluetooth LE adapter:** plug it in, switch the ignition on, in the app: **Menu → Vehicles and connection → Scan for BLE adapters** → choose
  it. Do **not** pair it in the iPhone's Bluetooth settings.
- **Wi-Fi adapter:** plug it in, switch the ignition on, connect the iPhone to the adapter's Wi-Fi network in
  **Settings → Wi-Fi** (often called "WiFi_OBDII", "OBDII" or "V-LINK"; password, if any, is in the adapter's manual).
  Then in the app: **Menu → Vehicles and connection → Wi-Fi adapter** → **Connect** (the usual address 192.168.0.10, port 35000 is pre-filled; enter the address as numbers).
  While connected to the adapter, the iPhone has no internet over Wi-Fi – mobile data still works.

### Update and uninstall

**Update:** the app tells you when a new version is out and opens the release page. Install the new `.ipa` with Sideloadly the same way – data is kept. **Uninstall:** hold the app icon →
**Remove App** → **Delete App**.

---

## Troubleshooting

| Problem | Solution |
|---|---|
| Android: "App not installed" | Uninstall an older copy with a different signature first, or free up storage. |
| Android: the adapter is not in the list | Pair it in Settings → Bluetooth first; allow "Nearby devices" in the app. BLE adapters: use **Scan for BLE adapters**. |
| iPhone: "Untrusted Developer" | Settings → General → VPN & Device Management → your Apple ID → **Trust**. |
| iPhone: the app opens and closes immediately / "no longer available" | The 7-day signature expired – sign it again with Sideloadly or SideStore. |
| iPhone: Sideloadly does not see the iPhone | Windows: install iTunes and iCloud from apple.com (not the Microsoft Store); unlock the iPhone and tap **Trust**; try another cable. |
| iPhone: no adapter found | Only Bluetooth LE and Wi-Fi adapters work on iPhone. Check that Bluetooth / Local Network is allowed in Settings → WhiteSmoke OBD. |
| "The vehicle does not respond" | Switch the ignition on or start the engine. Some very old cars do not support OBD2. |

More help: the full user guide – [PDF](docs/WhiteSmoke-OBD-User-Guide.pdf) or [online](docs/NAVODILA_EN.md).
