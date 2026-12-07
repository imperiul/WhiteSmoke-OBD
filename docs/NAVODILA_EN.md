# WhiteSmoke OBD – user guide

> This guide covers version 2.0.0 (first official release).

## 1. What is WhiteSmoke OBD

WhiteSmoke OBD is a free app for Android and iPhone that uses a small **ELM327** adapter (available for a few euros) to read
data from your car and show it in the language of your choice (English, German, French, Spanish, Italian, Portuguese,
Polish or Slovenian): engine speed, vehicle speed, engine temperature, battery voltage, fuel consumption and much more.
Every value has a short explanation of what it means and which values are normal.

> **What the app does:** it **reads** data from the vehicle – it does not code anything and does not change vehicle
> settings. The only exception is **clearing trouble codes** (Diagnosis → Clear codes), which you start yourself after a
> double confirmation and **at your own risk**. Clearing turns the warning light off but does not fix the cause of the
> fault (see 6.4).

## 2. Getting started

### 2.1 Installation

This section describes Android. For the **iPhone**, see chapter 11. Step-by-step instructions for both, with
screens to expect and troubleshooting, are also in `INSTALL.md` on the project's GitHub page.

1. Download `WhiteSmokeOBD-2.0.0-debug.apk` from the GitHub release page to your phone (or copy it by cable, e-mail,
   cloud …).
2. Open it. The phone asks you to allow "Install unknown apps" for the app you opened the file with (e.g. Files) –
   allow it.
3. Tap **Install**. If Play Protect shows a warning, choose "Install anyway" (the app is not from the Google Play
   store).

### 2.2 ELM327 adapter

1. Plug the adapter into the **OBD2** socket (usually under the dashboard on the driver's side).
2. Switch the ignition on (or start the engine).
3. On the phone open **Settings → Bluetooth**, find the device (often "OBDII", "OBD2" or "V-LINK") and pair it. The
   PIN is usually **1234** or **0000**.
4. BLE adapters (Bluetooth 4.0) do not need pairing – the app finds them with the **Scan for BLE adapters** button.

### 2.3 First start

On first start the app explains what it does and how to use it safely. Choose **Connect adapter** or **Later**.

### 2.4 Terms of use

On first start the app shows the **terms of use and limitation of liability**. Read them, tick the box "I have read
the terms, I understand the language in which they are written, and I accept them …" and tap **I accept**. The app
cannot be used without accepting them. In short: the app is free and comes without any warranty; you use it at your
own risk and are solely responsible for its use; the author is not liable for any damage. The terms are written in
Slovenian and English (shown together); by accepting, you confirm that you understand the language in which you read
them. The terms are always available in **Settings → About → Terms of use**.

### 2.5 Connecting to the vehicle

**Vehicle** screen → **Choose Bluetooth device** → on the first tap allow "Nearby devices" → choose the adapter. The
header shows the progress (ATZ, ATE0 … 0100). When it says "Connected", the values appear on My view. Next time the
**Reconnect** button is enough. When connecting, the app reads the VIN and shows the manufacturer, model year and
country of manufacture (if the car sends it – many cars built before 2005 do not).

### 2.6 Several vehicles

On the **Vehicle** screen → **My vehicles** you can add several vehicles (e.g. "Van", "Mum's car"). Each one has **its
own adapter, its own My view and its own measurement history**. Tap a vehicle to select it. When you connect to a car
whose VIN is already saved, the right vehicle is selected automatically. If the connected car is none of the saved
ones, the app offers **Save as a new vehicle**.

### 2.7 Vehicle data and custom ranges

**Vehicle → Vehicle data.** Enter only the **make, model, model year and fuel** (optionally also the VIN). Tap **Look up
engine data online** – the app finds the displacement, number of cylinders, turbo and fuel by itself. If the model has
several engine versions, choose yours. Then tap **Save**.

From then on, the ranges of the readings are adapted to your vehicle ("Typical for your vehicle: …") and every value
shows whether it is **within range**, **below range** or **above range**. A diesel, for example, has lower engine
speeds and a cooler exhaust than a petrol engine.

- Only the make, model, year (and the VIN, if you entered it) are sent online – first to the open European vehicle
  register RDW (the Netherlands; it knows models sold in Europe), then to the US agencies EPA and NHTSA. Nothing else.
  Everything is free of charge.
- With European data the turbo is estimated from the engine power; if it is wrong, correct it in the "Engine data"
  section.
- If no data can be found for your vehicle anywhere, the app says so clearly: the ranges are then **rough estimates**
  (for passenger cars in general or for your fuel). Range labels: *Typical for your vehicle* (from the engine data),
  *Approximate for your fuel*, *Approximate (general)*.
- The ranges are approximate: a value outside them is not necessarily a fault.

**Help from AI:** if the online lookup does not find your engine, open the section **Help from AI (ChatGPT, Gemini …)**:

1. Tap the button of your tool (ChatGPT, Gemini, Copilot or Perplexity) or **Other tool (copy)**. The app copies the
   question and opens the tool on your phone (in its app or in the browser, with your account). If the question is not
   filled in already, paste it and send it.
2. Copy the AI's answer, return to the app and paste it into the field (or tap **Paste**).
3. Tap **Read and fill in** – the app finds the displacement, cylinders, power, turbo, idle speed, red line and boost
   pressure and fills them in. Check the values and tap **Save**.

The question contains only the make, model, year and fuel (no VIN). The app itself sends nothing – you do everything
in the browser. The AI can be wrong, so check the values.

> **Tip:** if a cheap adapter fails to connect, choose the **Economy / compatible** profile in Settings.

## 3. My view (dashboard)

My view is yours: it shows only the cards you choose.

- **Key values** (at the top): up to six of the most important values as horizontal bars – oil and coolant
  temperature, battery voltage, boost pressure (turbo), intake air temperature, fuel level; on hybrids the charge of the
  main battery comes first. The light green band is the normal range, the dark vertical line the current value; colour,
  icon and text show the state (within range / below range / above range).
- **Quick remove:** every card has an **×** button at the top right. The card disappears and an **Undo** strip appears
  at the bottom for a few seconds in case you made a mistake.
- **Edit:** tap the pencil at the top right. For every card you can:
  - change the **display**: *As in general setting* (default), *Digital* (large number, min/max of this session and a
    description), *Analog* (dial with a needle), *Both* (dial with a number), *Chart* (last 60 s or 5 min) or *Bar*,
  - move it **up/down**,
  - **remove** it.
- **Add:** in edit mode tap **Add** and choose a sensor or a measurement result (best 0–100, last braking …).
- Tap the tick when you are done. The layout is saved on the phone.
- Card settings are in a **bordered panel** labelled "Card setting", so you do not mix them up with a reading.
- The general display of all cards (digital, analog or both) is chosen in Settings → **Measurement display**.
- When a vehicle is connected, a **health banner** at the top shows "No warnings" or the number of warnings and
  forecasts. Tapping it opens the Diagnosis screen.

The colour label next to a value (e.g. *cold*, *normal*, *raised*) is only a rough guide. The line **Typical: a–b**
shows the usual values for a warm engine. The **i** button opens an explanation. The card size (half width, full
width, large) is chosen in edit mode.

## 4. Sensors

A list of all the parameters your car supports. You can search by name (e.g. "oil", "pressure"). Tapping a card
expands the explanation. The **Add to dashboard** button adds the sensor to My view.

At the top you can choose a group (Engine, Temperatures, Turbo, Exhaust …). Every sensor shows its usual range.

The **"i" button** at every sensor (also on My view) explains in plain words what the reading means (e.g. what the
"intake air temperature" is), why it matters, what the current value is and what the usual limits are.

Every card (also in **compact view**, with two sensors in a row) has a **chart of the last minute**: time runs across
(from "−60 s" to "now"), the value with its unit runs up the side.

When the adapter is connected, two special cards are at the top of the list (you can also add them to My view):

- **Battery and charging:** the current voltage and whether the alternator is charging (e.g. "Alternator is charging:
  14.3 V – OK"). 13.5–14.8 V is normal; 12.7–13.5 V may mean a *smart alternator* that charges only when needed; below
  that or above 15 V is a warning. With the engine off (ignition on) it shows the resting voltage with an estimated
  state of charge, and during cranking the lowest voltage (below ~9.6 V means a weak battery). Measuring through the
  socket is approximate (±0.2 V).
- **Trip computer:** distance driven, driving time, average speed, current and average fuel consumption. If the car
  does not send fuel consumption, the app estimates it for petrol engines from the air flow (marked "estimate"). The
  **Reset** button starts again.

**Recording:** the **Record to CSV** button writes all displayed sensors to a CSV file (time, code, name, value, unit; no
location). **Stop and share** lets you choose where to send the file (e-mail, Drive …) – you can open it in a
spreadsheet.

**HUD** (button at the top of My view when the adapter is connected): a large mirrored number for reflecting in the
windscreen at night – speed, engine speed, coolant temperature or voltage. Tap to close.

**Phone GPS:** the group *Location (phone GPS)* shows the GPS speed, altitude, coordinates, heading and accuracy. When
it is first shown, the app asks for location permission. The location is used only while it is on screen and is
**never saved or sent**.

> **Limitation:** every car supports a different set of data. Older and diesel cars often have fewer.

## 5. Performance

> **Warning:** do measurements **only on safe, closed areas** without other traffic. Do not operate the phone while
> driving – timing starts automatically. Results are for information only.

### 5.1 Acceleration

1. Choose a measurement: **0–100 km/h**, **0–402 m**, **0–60**, **60–120**, **80–120**, enter your own interval (from–to
   km/h) or your own distance from standstill (e.g. 0–201 m). The selected measurement is shown in the **Selected
   measurement** panel and its button has a tick.
2. Tap **Arm**.
3. For a standing start, stop the vehicle – the text changes to "Ready – waiting for launch". For an interval (e.g.
   80–120), drive below the lower limit – "waiting to enter the interval".
4. Accelerate. Timing starts and stops by itself. The time, end speed, distance and a chart are shown.
5. **Split times:** for longer runs (e.g. 0–160 km/h) the app also records 0–60, 0–80, 0–100, 0–120, 0–140 … You see
   them in the "Split times" table and as orange dots with labels on the chart.

**Chart type:** above the chart choose *Speed–time*, *Speed (area)*, *Speed–distance*, *Acceleration (g)* or
*Distance–time*. The choice applies to all measurement charts.

**Compare runs:** in History, the **Compare runs** section lists all results of the same measurement – also from your
other vehicles (e.g. car 1: 9.2 s, car 2: 9.0 s, car 3: 8.34 s to 100 km/h). Tick up to six; they are drawn on the same
chart in different colours, with a legend below showing the gap to the fastest (+0.2 s …).

A **large coloured panel** shows the state: orange = not ready yet (stop or slow down), **green = ready**, blue =
measuring, red = aborted. The chart shows time in seconds across and speed up the side.

History shows the latest attempts; the best one has a star. You can add a result to My view.

**Accuracy:** the adapter reports the speed in whole km/h and only a few times per second. The app therefore time-stamps
every reading and calculates the values in between (interpolation). At 5 readings per second the error is about
±0.1–0.2 s. For a better result choose the **Fast** profile and keep only a few sensors on My view.

### 5.2 Braking distance

**Target braking** (e.g. 50 → 0 km/h):

1. Choose 50 → 0, 80 → 0, 100 → 0, 100 → 50 km/h or enter your own start and end speed.
2. Tap **Arm** and accelerate. The panel is grey ("Accelerate to 50 km/h"), and **orange** just before the target
   ("Almost").
3. When you reach the start speed, the panel turns **green – "BRAKE NOW"**. Brake when it is safe.
4. Measuring runs from the moment the speed drops below the start speed until the end speed. The braking distance,
   time, deceleration and a chart are shown. If it is the shortest distance so far, it says "★ New record!".

If the speed increases during braking or braking takes longer than 30 s, the measurement is cancelled.

**Calculator:** choose the speed (50, 80, 100, 130, current or your own), the average deceleration (normal ~5 m/s²,
hard ~8, wet ~4) and the reaction time (usually 1 s). The app shows the **reaction distance** (the car is still moving
before you press the brake), the **braking distance** and the **total**.

> **Example:** at 100 km/h, a 1 s reaction time and a deceleration of 8 m/s², the reaction distance is 27.8 m, the
> braking distance 48.2 m, 76 m in total.

**Monitoring real braking:** switch on **Monitor braking**. When the speed drops quickly, the app calculates the
average deceleration, the distance travelled and an estimated distance to a stop. Completely passive – the app does not
affect the brakes, ABS or ESP.

### 5.3 Records

**Performance → Records** shows the best results of all vehicles you have measured: the **shortest time** for
acceleration and the **shortest braking distance** for target braking – with the date. With several vehicles, "Best of
all vehicles" is shown at the top.

## 6. Diagnosis

The **Diagnosis** screen has four tabs: **Warnings**, **Faults**, **Self-tests** and **Clear codes**. The number on the
icon in the bottom menu shows how many warnings there are at the moment.

**Inspection readiness** (at the top of Self-tests): the **Check readiness** button tells you whether the engine control
unit has completed all self-tests (catalytic converter, oxygen sensors, EVAP …) and whether the "check engine" light is
on. After clearing codes or disconnecting the battery they are not complete for a few days – at a roadworthiness test
this could mean a fail.

### 6.1 Warnings and forecasts

The app assesses all readings **together as a whole** – not just each one on its own. Examples: the engine has not
warmed up after 15 minutes of driving (thermostat), the voltage while driving is too low (alternator), the control unit
adds a lot of fuel with a warm engine (air leak), the temperature keeps rising (forecast of how many minutes until the
engine overheats), misfires on one cylinder. After every drive the app keeps a short **summary** on the phone
(averages, no location). After at least 5 drives it also shows **trends**, e.g. "Battery getting weaker – at this rate
it will be below 12.0 V in about 6 drives".

Every finding has an urgency (*Danger*, *Warning*, *Info*, *OK*), a type (*now*, *trend*, *forecast*), a description and
"What you can do". To make the assessments as good as possible, the app also reads a few key sensors **rarely in the
background** (switch off: Settings → Warnings and forecasts).

> **Warning:** warnings and forecasts are automatic estimates and are for information only. They are not a diagnosis.

### 6.2 Faults

Diagnosis → **Faults** → **Read codes**. For every code (e.g. P0420) you see:

- **what it means** and **how urgent** it is (not urgent / check soon / serious – colour, icon and text),
- the **type of code**: *Stored* (confirmed fault, usually turns on the engine light), *Pending* (the vehicle has
  detected the problem but not confirmed it yet – an early warning) or *Permanent* (stays until the vehicle itself
  checks that the problem is fixed; clearing at a workshop does not remove it). Older cars often do not support
  permanent codes,
- **possible causes** and **what you can do**,
- a **Search the web** button that opens the phone's browser with a search for the code and the vehicle make. There you
  can also use an online AI assistant. The app itself sends nothing when looking up faults.

> **Warning:** the explanations are general and may not be correct for your vehicle. They are not a diagnosis and do
> not replace a workshop. If the engine light is flashing, the engine is overheating or the brakes are affected, stop
> in a safe place.

You clear codes in the separate **Clear codes** tab (6.4).

### 6.3 Self-tests

While driving, the control unit checks the oxygen sensors, catalytic converter, misfires and more by itself. Diagnosis →
**Self-tests** → **Read self-tests** shows the results with limits and a *within limits* / *out of limits* label, and
misfires as bars per cylinder. This often shows a problem before the engine light comes on. It works on newer vehicles
(CAN, roughly from 2008); on older ones the app tells you so.

### 6.4 Clear codes

Diagnosis → **Clear codes**. This is the **only action that sends a command to the vehicle** (the generic OBD2 command
"Mode 04").

> **Warning – at your own risk.** Clearing **does not fix the cause**. If the fault is still there, the code and the
> light come back. Do not clear codes before a workshop visit – the mechanic loses the data needed to find the cause.
> The author is not liable for any consequences.

What happens:

- stored and pending codes of the engine control unit (and the gearbox, if it answers) are cleared,
- the engine light (MIL) goes off and the freeze-frame data (the state at the time of the fault) is erased,
- all self-tests are reset – they are not complete for a few days of driving, so the vehicle may fail a roadworthiness
  test,
- some vehicles reset learned values (mixture, idle) – the engine may run differently for a while,
- **permanent** codes stay until the control unit itself confirms the repair,
- the app cannot clear **ESP/ESC, ABS, airbag, air-conditioning** codes and similar (they are not reachable through
  generic OBD).

Steps: **Read codes** (so you know what you are clearing) → red **Clear codes …** button → window 1/2 with the
consequences, where you must tick "I understand that clearing does not fix the cause …" → window 2/2 **Final
confirmation** → **Clear now**. Clearing is also possible while driving, but let a passenger do it; many control units
refuse to clear while moving – then stop, switch the engine off, leave the ignition on and try again.

### 6.5 Vehicle screen

At the top of the **Vehicle** screen is the bordered **ELM327 ADAPTER** panel (connect, reconnect, disconnect). The
screen also shows:

- **Connection diagnostics:** ELM chip version, vehicle protocol, average response time, number of successful and
  failed packets, how much data the car supports, how often the speed is read.
- **Command log:** the latest commands and replies (useful if the adapter misbehaves).
- **Engine control unit** (if the vehicle reports it): the control unit name, software identifier (calibration) and
  checksum – it helps a mechanic check whether an update is available.

## 7. Settings

Open Settings with the **gear** icon at the top right; go back with the arrow. Every setting is in a **bordered panel**
labelled "SETTING", so you do not confuse it with a reading.

- **Measurement display:** *Digital* (large number), *Analog* (dial with a needle) or *Both* (default). **Compact view**
  puts two readings in one row (My view and Sensors).
- **Warnings and forecasts:** switch background reading of key sensors on/off, the number of saved drive summaries and a
  button to clear this history.
- **Refresh speed:** *Economy / compatible* (cheap clones, default), *Standard*, *Fast* (quality adapters).
- **Appearance:** as system, light, dark.
- **Language:** English (default), Deutsch, Français, Español, Italiano, Português, Polski or Slovenščina. In the new
  languages, the detailed explanations of sensors and faults are (still) in English.
- **Buy the developer a coffee:** the app is free and has no ads; the button opens the Buy Me a Coffee page in the
  browser. The cup icon at the top right does the same. Now and then (at most every three weeks) a friendly, light-hearted
  invitation appears after connecting to a vehicle – "your car needs oil, the developer needs coffee"; if the app helps
  you, you can toss a coin for a coffee. No pressure – close it with **Maybe next time**.
- **About:** version, what the app does, limitation of liability, privacy, open-source libraries.

## 8. Demo mode

Since version 2.0 the demo mode is no longer part of the app – you need an ELM327 adapter and a vehicle. (The simulator
remains only for the developer's automated tests.)

## 9. Privacy in brief

Settings, vehicles and results stay only on your phone. The app uses the internet only when you tap the online lookup
in the vehicle data – it then sends only the make, model, year and VIN (if entered). The GPS location is not saved. You
can delete all data by uninstalling the app or in the phone settings (Apps → WhiteSmoke OBD → Storage → Clear data).

## 10. Frequently asked questions

| Question | Answer |
|---|---|
| The adapter does not connect. | Is the ignition on? Is the adapter paired and not used by another app? Try the Economy profile and Reconnect. |
| "The vehicle does not respond" | Switch the ignition on or start the engine. Some cars (very old ones, some built before 2004) do not support OBD2. |
| Some sensors are missing. | The car does not support them – the app shows only the supported ones. |
| Values refresh slowly. | Cheap adapters are slow. Keep fewer sensors on My view or choose a faster profile. |
| The speed differs a little from the car's speedometer. | Normal – the speedometer in the car usually shows a bit more. |
| Can I damage the car? | Reading does not affect the vehicle. Clearing codes (with a double confirmation) turns the light off and resets the self-tests – it does not fix the cause; you use it at your own risk. |
| Does it work on iPhone? | Yes, with a Bluetooth LE or Wi-Fi adapter; it is installed from GitHub with Sideloadly (chapter 11). |
| Can I clear an ABS/ESP fault? | No. These systems are not reachable through generic OBD2 – only the manufacturer's workshop tool can do that. |

## 11. iPhone (iOS)

The iPhone version has the same screens, functions and safety rules as the Android app – the part that talks to the
vehicle is the same program code on both. What is different:

- **Adapter:** on the iPhone only ELM327 adapters with **Bluetooth LE** (often sold as "Bluetooth 4.0", "BLE" or "for
  iOS") or **Wi-Fi** work. The cheapest classic-Bluetooth adapters (paired with a PIN) do not work on iPhone – Apple
  does not let apps use them.
- **Installation:** the app is not in the App Store (that would require a paid Apple membership, and the app is free).
  You install the file `WhiteSmokeOBD-<version>.ipa` from the GitHub release page with the free program **Sideloadly**
  (Windows or Mac) and your own free Apple ID:
  1. Windows: install iTunes and iCloud from Apple's website (not from the Microsoft Store), then Sideloadly.
  2. Connect the iPhone by cable and tap **Trust**.
  3. Drag the `.ipa` file into Sideloadly, enter your Apple ID and press **Start**. You enter your password only in
     Sideloadly – WhiteSmoke OBD never asks for it.
  4. On the iPhone: Settings → General → **VPN & Device Management** → your Apple ID → **Trust**; on iOS 16 or newer
     also Settings → Privacy & Security → **Developer Mode** → on (the iPhone restarts).
- **Every 7 days:** with a free Apple ID the app runs for 7 days, then it must be signed again – press **Start** in
  Sideloadly again (your data is kept), or use **SideStore**, which re-signs it on the iPhone itself. At most 3 such
  apps can be installed at the same time.
- **Connecting:** Bluetooth LE adapter – **Vehicle → Scan for BLE adapters** (do not pair it in the iPhone's Bluetooth
  settings). Wi-Fi adapter – first connect the iPhone to the adapter's Wi-Fi network (e.g. "WiFi_OBDII") in Settings →
  Wi-Fi, then **Vehicle → Wi-Fi adapter → Connect** (address 192.168.0.10, port 35000 is pre-filled). While connected
  to the adapter, the iPhone has no internet over Wi-Fi; mobile data still works.
  Enter the adapter's address as a number (an IP address); the app waits up to 8 seconds for it to answer.
- **Permissions:** the app asks for Bluetooth (BLE adapters), Local Network (Wi-Fi adapters) and – only when GPS
  readings are on screen and you tap **Allow location** – Location while using the app. Nothing else.
- **Small differences:** there is no system Back button – close Settings with the arrow at the top. CSV recordings are
  saved in the app's folder (**Files → On My iPhone → WhiteSmoke OBD → recordings**); **Stop and share** opens the
  iPhone's share window. "Search the web" for a trouble code opens Safari. If you decline the terms of use, the terms
  stay on screen (iPhone apps do not close themselves). iPhone only, in portrait – iPad is not supported.
- **Not yet tested:** the iPhone version was built and checked in Apple's iPhone simulator; the connection to a real
  adapter on a real iPhone has not been tested yet. Please report how it works for you.

## 12. Problems and help

If the adapter misbehaves, look at the **command log** on the Vehicle screen and send it (as a screenshot) to the
app's developer, e.g. as an issue on the project's GitHub page.
