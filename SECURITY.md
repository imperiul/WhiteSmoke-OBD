# Security policy

## Supported versions

Only the latest release receives security fixes.

| Version | Supported |
|---|---|
| latest release | yes |
| older | no |

## Reporting a vulnerability

Please **do not publish the details** of a security problem.

Open a normal issue in the **Issues** tab of this repository with the title "Security contact
request". Write only that you found a security problem and which app version it affects; leave out
what the problem is and how to reproduce it. Issues are public. The maintainer will reply there to
agree on how you can send the details privately.

Have these ready for the private report: the phone (Android or iPhone), the adapter type
(Bluetooth Classic, BLE or Wi-Fi) and the steps to reproduce.

You can expect a first answer within 14 days. This is a free hobby project maintained by one
person, so there is no bug bounty. Fixed issues are mentioned in the release notes.

## Security design in short

- **Reading by default.** Every command sent to the ELM327 adapter passes a closed allow-list
  (`CommandPolicy`). Another control unit can be addressed (`ATSH`) only at predefined addresses
  and only with the commands listed for that unit. The search for unknown data only reads.
- **Car functions and settings** (e.g. locking, lights, windows) send commands to the car. Only
  commands from a fixed list are possible, one at a time, after two confirmations by the user, when
  the make matches the VIN and the car reports standing still. They never run in the background.
  Brakes, airbags, ignition, seat belt warnings and keys are never touched, and the app never
  unlocks a control unit's security access.
- **Clearing trouble codes** needs two explicit confirmations by the
  user and is limited to the engine (Mode 04) and, on Toyota/Lexus, the ABS/VSC, instrument
  cluster and air-conditioning units. Airbag, hybrid and high-voltage battery units are never
  cleared.
- **No accounts, no server, no analytics, no ads.** Settings and drive summaries stay on the
  phone; on Android they are excluded from cloud backup and device transfer. Location is never stored.
- **Internet for two purposes only**, over HTTPS to a fixed list of hosts: the vehicle data lookup
  (RDW, NHTSA vPIC, EPA fueleconomy.gov), which runs only when the user presses the button and
  sends only make, model, year or VIN; and the update check (GitHub, at most once a day, can be
  turned off), which sends no data about the user or the car.
- **Verified updates (Android).** A downloaded update is offered for installation only if its size
  and SHA-256 match the release, the package name is the same, the version is higher and it is
  signed with the same key as the installed app. Android asks the user to confirm. The iPhone
  version only opens the release page.
- **Untrusted input.** Replies from the adapter and from the internet are size-limited and parsed defensively.
- **Published Android build is not debuggable** (since 2.1.1) and contains no demo or test screens.
- **Build chain.** The Gradle download is verified by checksum, GitHub Actions are pinned to exact
  commits and run with a read-only token.

The app follows OWASP MASVS 2.1 where it applies to an offline app without accounts.

## Out of scope

- Damage caused by a faulty or counterfeit ELM327 adapter itself.
- Security of the vehicle's own control units.
- Unofficial builds or modified APK/IPA files.
