# Security policy

## Supported versions

Only the latest release receives security fixes.

| Version | Supported |
|---|---|
| 2.0.x (latest) | yes |
| older | no |

## Reporting a vulnerability

Please **do not open a public issue** for security problems.

Report them privately on GitHub: open the **Security** tab of this repository and choose
**Report a vulnerability**. Include the app version, phone (Android or iPhone), adapter type
(Bluetooth Classic, BLE or Wi-Fi) and the steps to reproduce.

You can expect a first answer within 14 days. This is a free hobby project maintained by one
person, so there is no bug bounty. Fixed issues are mentioned in the release notes.

## Security design in short

- **Read-only towards the vehicle.** Every command sent to the ELM327 adapter passes a closed
  allow-list (`CommandPolicy`); commands that could change the vehicle (Mode 08, 2E, 31, ATSH …)
  are never sent. The only exception is clearing trouble codes (Mode 04), which needs two
  explicit confirmations by the user.
- **No accounts, no server, no analytics, no ads.** Settings and drive summaries stay on the
  phone and are excluded from cloud backup and device transfer. Location is never stored.
- **Internet only on request.** The vehicle data lookup (RDW, NHTSA vPIC, EPA fueleconomy.gov)
  runs only when the user presses the button, over HTTPS to those three hosts only, and sends
  only make, model, year or VIN.
- **Untrusted adapter input.** Replies from the adapter are size-limited and parsed defensively.

The app follows OWASP MASVS 2.1 where it applies to an offline app without accounts.

## Out of scope

- Damage caused by a faulty or counterfeit ELM327 adapter itself.
- Security of the vehicle's own control units.
- Unofficial builds or modified APK/IPA files.
