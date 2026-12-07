# WhiteSmoke OBD – user guide

> This guide covers version 2.0.0 (first official release).

## 1. What is WhiteSmoke OBD

WhiteSmoke OBD is a free Android app that reads data from your car through a small **ELM327** Bluetooth adapter and
shows it in plain language: engine speed, vehicle speed, coolant temperature, battery voltage, fuel rate and more.
Every value has a short explanation and typical ranges. The interface is in English by default; German, French, Spanish, Italian,
Portuguese, Polish and Slovenian can be chosen in Settings → Language.

> **What the app does:** it **reads** data from the vehicle – it does not code or change vehicle settings. The only
> exception is **clearing trouble codes** (Diagnosis → Clear codes), which you start yourself after a double
> confirmation and **at your own risk**. Clearing turns the light off but does not fix the cause (see "Clear codes").

## 2. Getting started

1. Install `WhiteSmokeOBD-2.0.0.apk` (allow "Install unknown apps" for the app you open it with).
2. Plug the adapter into the car's **OBD2** port (usually under the dashboard), switch the ignition on.
3. Pair the adapter in the phone's Bluetooth settings (PIN usually **1234** or **0000**). BLE adapters are found
   inside the app with "Scan for BLE adapters".
4. In the app: **Vehicle → Choose Bluetooth device**, allow "Nearby devices", pick the adapter. On connecting, the app
   reads the VIN and shows the manufacturer, model year and country (if the car sends it).

If a cheap adapter fails to connect, choose the **Economy / compatible** profile in Settings.

**Several vehicles:** Vehicle → **My vehicles** → **Add vehicle**. Each vehicle has its own adapter, dashboard and
measurement history. A vehicle with a known VIN is selected automatically when you connect.

**Vehicle data and adapted ranges:** Vehicle → **Vehicle data**. Enter only the **make, model, year and fuel** (and the
VIN, if you like), then press **Look up engine data online** – the app finds the displacement, cylinders, turbo and
fuel itself; if there are several engine versions, pick yours, then **Save**. Readings then show "Typical for your
vehicle: …" and whether each value is **within range**, **below** or **above**. Only the make, model, year (and VIN)
are sent – first to the open European vehicle register RDW (Netherlands; covers models sold in Europe), then to the
US agencies EPA and NHTSA. All free. If no data is found anywhere, the app says so clearly: the ranges are then only
rough estimates ("Approx. (general)" / "Approx. for your fuel").

**Help from AI:** if the online lookup does not find your engine, open **Help from AI (ChatGPT, Gemini …)** in Vehicle
data. Press your tool (ChatGPT, Gemini, Copilot, Perplexity or "Other tool") – the question is copied and the tool opens on your
phone (its app or the browser, with your own account)
(paste and send it if it is not filled in). Copy the answer, come back, paste it (or press **Paste**) and press
**Read and fill in**: the app finds displacement, cylinders, power, turbo, idle, redline and boost and fills them in.
Check the values and **Save**. Only make, model, year and fuel are in the question (no VIN); the app itself sends
nothing. AI can be wrong.

## 3. My view (dashboard)

**Key values** (at the top): up to six of the most important values as horizontal bars – oil and coolant temperature,
battery voltage, boost pressure, intake air temperature, fuel level; on hybrids the main battery charge comes first.
The light green band is the normal range, the dark vertical line the current value; colour, icon and text show the
state. **Quick remove:** every card has an **×** button at the top right; an **Undo** strip appears for a few seconds.

Tap the pencil to edit: change each card's display (*As in general setting*, *Digital*, *Analog* dial, *Both*, *Chart* 60 s / 5 min, *Bar*), move it up/down,
remove it, choose its size (half width, full width, large) or **Add** sensors and measurement results. The layout is
saved on the phone. The line **Typical: a–b** shows usual values for a warm engine. Card settings are in a **bordered
panel** ("Card setting") so they are not mixed up with the measurement. The general display (digital, analog or both)
is chosen in Settings → **Measurement display**. When connected, a **health banner** at the top shows the number of
warnings and forecasts; tap it to open Diagnosis.

## 4. Sensors

All parameters your car supports, with search, group filter, live values, typical ranges, explanations and
**+ Add to dashboard**. The group *Location (phone GPS)* shows GPS speed, altitude, coordinates, heading and accuracy;
the app asks for location permission when you first view them. Location is used only while shown and is never stored.


The **"i" button** at every sensor (also on the dashboard) explains in plain words what the reading means (e.g. intake
air temperature), why it matters, its current value and the usual range. An expanded card shows a **chart of the last
minute**: time across (from "−60 s" to "now"), value up the side – on every card, also in **compact view** (Settings,
two readings per row).

When connected, two special cards are at the top (you can also add them to My view):

- **Battery & charging:** current voltage and whether the alternator is charging (e.g. "Alternator is charging: 14.3 V
  – OK"). 13.5–14.8 V is normal; 12.7–13.5 V can be a *smart alternator* that charges only when needed; lower, or above
  15 V, is a warning. With the engine off (ignition on) it shows resting voltage with an estimated charge, and the
  lowest voltage while cranking (below ~9.6 V = weak battery). Measured through the OBD socket – approximate (±0.2 V).
- **Trip computer:** distance, driving time, average speed, instant and average fuel consumption. If the car does not
  report fuel rate, petrol engines get an estimate from air flow (marked "estimate"). **Reset** starts again.

**Recording:** **Record** writes all shown sensors to a CSV file (time, code, name, value, unit; no location).
**Stop & share** lets you send it (e-mail, Drive …) and open it in a spreadsheet.

**HUD** (button at the top of My view while connected): a large mirrored number for reflecting in the windscreen at
night – speed, RPM, coolant temperature or voltage. Tap to close.

## 5. Performance

> **Pozor:** Measure only on safe, closed areas without traffic. Do not touch the phone while driving – timing
> starts and stops automatically. Results are informative.

- **Acceleration:** choose 0–100 km/h, 0–402 m, 0–60, 60–120, 80–120, a custom interval (from–to km/h) or a custom
  distance from standstill (e.g. 0–201 m), press **Arm**, then launch (or drive below the lower limit for intervals). A
  **large coloured panel** shows the state: orange = not ready, **green = ready**, blue = running, red = cancelled.
  The selected measurement is shown in a **"Selected measurement"** panel and its button has a tick.
  Results: time, end speed, distance, speed chart (time in seconds across), history with best time.
- **Split times:** longer runs (e.g. 0–160 km/h) also record 0–60, 0–80, 0–100, 0–120, 0–140 … – shown in a table and
  as orange dots with labels on the chart.
- **Chart type:** *Speed–time*, *Speed (area)*, *Speed–distance*, *Acceleration (g)* or *Distance–time*.
- **Compare runs:** in History, tick up to six runs of the same measurement – also from your other vehicles (e.g. car 1:
  9.2 s, car 2: 9.0 s, car 3: 8.34 s to 100 km/h). They are drawn on one chart in different colours with a legend
  showing the gap to the fastest.
- **Accuracy:** ELM327 reports whole km/h a few times per second; the app timestamps every reading and interpolates.
  At 5 Hz the error is about ±0.1–0.2 s.
- **Braking distance:** calculator (speed, deceleration, reaction time → reaction, braking and total distance) and
  passive monitoring of real braking (average deceleration, distance, estimated stopping distance).
- **Brake test** (e.g. 50 → 0 km/h): choose 50 → 0, 80 → 0, 100 → 0, 100 → 50 or your own start and end speed, press
  **Arm** and accelerate. The panel is grey ("Accelerate to 50 km/h"), **orange** just before ("Almost") and turns
  **green – "BRAKE NOW"** once you reach the start speed. Brake when it is safe; timing runs from dropping below the
  start speed to the end speed. Result: braking distance, time, deceleration, chart and "★ New record!" if it is your
  shortest. Cancelled if speed rises or braking lasts over 30 s.
- **Records** (Performance → Records): best results of every measured vehicle – **shortest time** for acceleration,
  **shortest braking distance** for brake tests, with dates; with several vehicles also "Best of all vehicles". Demo
  results are not counted.

## 6. Diagnosis

The **Diagnosis** screen has four tabs: **Warnings**, **Faults**, **Self-tests** and **Clear codes**. The number on the bottom-menu icon
shows the current number of warnings.

**Inspection readiness** (top of Self-tests): **Read** shows whether the engine computer has completed all its
self-tests (catalyst, oxygen sensor, EVAP …) and whether the check-engine light is on. After clearing faults or
disconnecting the battery some stay incomplete for a few days, which can fail a roadworthiness test.

**Warnings and forecasts.** The app evaluates all measurements **together as a whole** – e.g. an engine that does not
warm up (thermostat), low running voltage (alternator), large fuel trims on a warm engine (air leak), coolant that keeps
rising (forecast of minutes until overheating), misfires on one cylinder. After each drive a short **summary** (averages,
no location) is kept on the phone; after at least 5 drives the app also shows **trends**, e.g. "The battery is getting
weaker – below 12.0 V in about 6 drives". Each finding has an urgency, a type (now / trend / forecast), a description and
"What you can do". A few key sensors are read **rarely in the background** (can be switched off in Settings). Warnings
and forecasts are automatic estimates and informative only – not a diagnosis.

**Self-tests** (Mode 06): **Read self-tests** shows the ECU's own test results for oxygen sensors, catalyst, misfires etc.
with limits and "within / outside limits", misfires as bars per cylinder. Works on newer (CAN) vehicles.

### Faults

**Diagnosis → Faults → Read codes.** Each code shows its meaning, urgency (colour, icon and text), possible causes and what you can
do. A label shows the code type: *Stored* (confirmed, usually turns on the engine light), *Pending* (detected but not yet
confirmed – an early warning) or *Permanent* (stays until the vehicle itself verifies the repair; clearing at a
workshop does not remove it). **Search the web** opens the phone browser with the code and vehicle make; there you can also use an online AI
assistant. Clearing codes is in the separate **Clear codes** tab.

> **Pozor:** Explanations are general and may not be correct for your vehicle. They are not a diagnosis and do not
> replace a workshop.

### Clear codes

**Diagnosis → Clear codes** is the **only action that sends a command to the vehicle** (generic OBD2 "Mode 04").

> **Warning – at your own risk.** Clearing does **not** fix the cause; if the fault remains, the code and the light come
> back. Do not clear codes before a workshop visit. The author is not liable for any consequence.

It clears stored and pending codes of the engine (and gearbox, if it answers) computer, turns off the check-engine
light, erases freeze-frame data and resets all self-tests (the vehicle may fail a roadworthiness test for a few days);
some vehicles also reset learned values. Permanent codes stay until the computer confirms the repair. **ESP/ESC, ABS,
airbag, air-conditioning** codes cannot be cleared – they are not reachable through generic OBD.

Steps: **Read codes** → red **Clear codes …** → window 1/2 with the consequences and the required "I understand" tick →
window 2/2 **Final confirmation** → **Clear now**. Clearing while driving is possible, but let a passenger do it; many
computers refuse while moving – then stop, switch the engine off, leave the ignition on and try again.

## 6.1 Vehicle screen and settings

Vehicle: the bordered **ELM327 ADAPTER** panel at the top (connect, reconnect, disconnect), profiles, recognised vehicle (VIN), diagnostics (ELM chip, protocol, response time, packets),
command log, engine control unit (name, software calibration ID, checksum) if reported. Settings (gear icon, top right),
each group in a bordered "SETTING" panel: measurement display (digital / analog / both, compact view), warnings and forecasts
(background reading, drive history), refresh profile, appearance, language (8 languages; detailed sensor and fault
explanations are in English in the new languages), **Buy the developer a coffee** (opens Buy Me a Coffee in the
browser – the cup icon at the top does the same; a friendly reminder appears rarely, at most once a month); then About.

## 7. Demo mode

Since version 2.0 the demo mode is no longer part of the app – you need an ELM327 adapter and a vehicle. (The simulator
remains only for the developer's automated tests.)

## 7a. Terms of use

On first start you must accept the **terms of use and limitation of liability** (tick the box, then **I accept**).
The app is free and provided without warranty; you use it at your own risk and are solely responsible; the author
is not liable for any damage. The terms are shown in Slovenian and English together; by accepting, you confirm that
you understand the language in which you read them. They are always in Settings → About.

## 8. Privacy

Everything stays on your phone; GPS location is never stored. The app uses the internet only when you press the
online lookup in the vehicle data – it then sends only the make, model, year and VIN (if entered).
