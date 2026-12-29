# WhiteSmoke OBD – user guide

> This guide covers version 2.2.5. New in this version: the torque and power chart by engine speed shows a line of the highest measured values right away (4), more data for Ford (7.6). New in 2.2.4: new menus with search (2.9); discovering unknown data also works while driving, continues by itself and is reused for your other cars (7.6a). New in 2.2.3: tap anything for details (3.0), discover unknown data (7.6a), a more realistic torque and power curve (4), records from parts of longer runs (5.3); windows, sunroof, lights, comfort functions, instrument cluster and central display for BMW and MINI, data from the navigation, radio and clock (7.6), more functions for Hyundai, Kia and Nissan (7.7). settings for VW, Audi, Škoda and SEAT (7.7); fault numbers of VW, Audi, Škoda, Seat, BMW and Mini are no longer explained as other faults (6.2), reading stops sooner with the engine off. New in 2.2.2: car functions and settings (7.7), explanations and safety warnings for over 14,000 fault codes (6.2), older Toyota and Lexus hybrids (7.2), all publicly known data of your make (7.6). New in 2.2.0: the most likely root cause of several faults (6.1), fault codes from all control units for every known make, data from the second bus (MS-CAN) on Ford and Mazda with a capable adapter. New in 2.1.9: data from several control units – mileage check, tyres, 12 V battery, oil,
> engine, gearbox and more (7.5).

## 1. What is WhiteSmoke OBD

WhiteSmoke OBD is a free app for Android and iPhone that uses a small **ELM327** adapter (available for a few euros) to read
data from your car and show it in the language of your choice (English, German, French, Spanish, Italian, Portuguese,
Polish or Slovenian): engine speed, vehicle speed, engine temperature, battery voltage, fuel consumption and much more.
Every value has a short explanation of what it means and which values are normal.

> **What the app does:** it **reads** data from the vehicle – on its own it changes nothing in the
> vehicle. Only you send commands, after confirming: experimental car functions (7.7) and **clearing trouble codes** (Diagnosis → Clear codes), which you start yourself after a
> double confirmation and **at your own risk**. Clearing turns the warning light off but does not fix the cause of the
> fault (see 6.4).

## 2. Getting started

### 2.1 Installation

This section describes Android. For the **iPhone**, see chapter 11. Step-by-step instructions for both, with
screens to expect and troubleshooting, are also in `INSTALL.md` on the project's GitHub page.

1. Download `WhiteSmokeOBD-2.2.5-debug.apk` from the GitHub release page to your phone (or copy it by cable, e-mail,
   cloud …).
2. Open it. The phone asks you to allow "Install unknown apps" for the app you opened the file with (e.g. Files) –
   allow it.
3. Tap **Install**. If Play Protect shows a warning, choose "Install anyway" (the app is not from the Google Play
   store).

> **Updating from 2.0.0:** install the new file over the old one – settings and results are kept. From 2.1.0 on, the app
> finds new versions by itself (8.1).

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
them. When the terms change (as in 2.1.0), they have to be accepted again. The terms are always available in **Menu → Help and about → Terms of use**.

### 2.5 Connecting to the vehicle

**Menu → Vehicles and connection** → **Choose Bluetooth device** → on the first tap allow "Nearby devices" → choose the adapter. The
header shows the progress (ATZ, ATE0 … 0100). When it says "Connected", the values appear on My view. Next time the
**Reconnect** button is enough. If the connection drops while driving, the app tries to reconnect by itself. When connecting, the app reads the VIN and shows the manufacturer, model year and
country of manufacture (if the car sends it – many cars built before 2005 do not).

### 2.6 Several vehicles

In **Menu → Vehicles and connection** → **My vehicles** you can add several vehicles (e.g. "Van", "Mum's car"). Each one has **its
own adapter, its own My view and its own measurement history**. Tap a vehicle to select it. When you connect to a car
whose VIN is already saved, the right vehicle is selected automatically. If the connected car is none of the saved
ones, the app offers **Save as a new vehicle**.

### 2.7 Vehicle data and custom ranges

**The car fills in a lot by itself.** When connected, the app reads the make and model year (from the VIN), the fuel,
whether the engine has a turbo and – once you read the self-tests – the number of cylinders. These go into empty fields
(source "read from the car automatically"); anything you entered yourself is never overwritten. If the fuel you entered
does not match what the car reports (e.g. petrol on a diesel), the Vehicle data window tells you and the diagnosis uses
the car's value.

**Menu → Vehicles and connection → Vehicle data.** Enter only the **make, model, model year and fuel** (optionally also the VIN). Tap **Look up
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

**Better adapters:** with a capable adapter (for example OBDLink MX+) the app switches to fast mode by itself and reads
several values at once. Nothing has to be set.

> **Tip:** if a cheap adapter fails to connect, choose the **Economy / compatible** profile in Settings.

### 2.9 Where to find things

The bottom bar has five buttons:

| Button | What is there |
|---|---|
| **My view** | the most important values and the picture of your car |
| **Data** | **Live** (all sensors), **From car** (data from the control units), **Charts**, **Discover** (unknown data) |
| **Performance** | acceleration, braking, comparison, records |
| **Diagnosis** | what is wrong, faults explained, self-tests, clearing codes |
| **Menu** | every function of the app in groups: vehicles, car functions, service book, report, settings, help |

- **Search:** at the top of **Menu** type what you want (e.g. "tyre", "language"). You get functions, settings and sensors with live values.
- **Connection from any screen:** tap the line with the connection status at the top to connect, disconnect or change the vehicle.
- Functions your car does not support are not offered.

## 3. My view (dashboard)

### 3.0 Tap anything for details

- **Tap a value, a row, a chart or a part of the car** in the picture: a window shows the live value, its course, the lowest, average and highest
  value, what it means, where it comes from and related data. Tap a related item to jump to it; “back” returns.
- **Slide a finger across any chart** to read the exact values. Only measured points are shown; where nothing was measured you see “–”.
- In the car picture you can tap the engine, turbo, gearbox, filter, tank, battery, electric motor, each wheel and each temperature, if your car
  sends that data.
- Charts of control unit and hybrid data start when you open the window, because the app does not store older values.
- Tap a record or a past run to see its chart, or a sensor name under a warning to see that sensor.

### 3.1 Choose the look

In **Menu → Settings → Look → Home screen look** choose how the first tab looks. You can switch at any time; your own cards stay saved.

- **Clear status** (default): the verdict in one sentence ("Everything looks fine" or what needs attention), a diagram of
  the drivetrain inside the outline of the car, and a grid of key values. Each value has a scale: the **green band** is the
  normal range, the **orange pointer** is the current reading. The state is written in words only when a value is not
  normal. Tap a value to see its trend.
- **Drivetrain diagram** (the car seen from above, front to the right): for petrol and diesel the tank, turbo, engine,
  gearbox, exhaust with catalyst (diesel: also the particulate filter) and the 12 V battery with live values; for hybrids
  the engine, MG1, MG2, inverter and HV battery; for electric cars the battery in the floor, inverter and motor. A dashed
  coloured line shows where the energy flows: brown for fuel, blue for electricity, green for charging. Only what your car
  has and reports is drawn.
- **Cockpit:** a large rev counter and smaller gauges. While the engine is cold, the suggested rev limit is marked on the
  scale.
- **Custom cards:** build the page yourself (3.2).

In *Clear status* and *Cockpit* the tiles are chosen automatically to suit the drivetrain (petrol, diesel, hybrid,
electric). To choose them yourself (up to 8), tap **Choose tiles** at the bottom; **Automatic choice by drivetrain** restores
the default. Tapping a tile opens the sensor page (chapter 4).

### 3.2 Custom cards

With this look you build My view yourself: besides the two fixed cards below it shows only the cards you choose.

- **Key values** (at the top): up to six of the most important values as horizontal bars – oil and coolant
  temperature, battery voltage, boost pressure (turbo), intake air temperature, fuel level; on hybrids the charge of the
  main battery comes first. The light green band is the normal range, the dark vertical line the current value; colour,
  icon and text show the state (within range / below range / above range).
- **Always there:** the key value bars (temperatures …) and the picture of the car with its engine are always on the home
  screen, in every look. You can move them, but not remove them.
- **Move with your finger:** hold a card (or a value in *Clear status* and *Cockpit*) and drag it to a new place.
- **Quick remove:** every other card has an **×** button at the top right. The card disappears and an **Undo** strip appears
  at the bottom for a few seconds in case you made a mistake.
- **Edit:** tap the pencil at the top right. For every card you can:
  - change the **display**: *As in general setting* (default), *Digital* (large number, min/max of this session and a
    description), *Analog* (dial with a needle), *Both* (dial with a number), *Chart* (60 s to 1 h) or *Bar*,
  - move it **up/down**,
  - **remove** it.
- **Add:** in edit mode tap **Add** and choose a sensor or a measurement result (best 0–100, last braking …).
- Tap the tick when you are done. The layout is saved on the phone.
- Card settings are in a **bordered panel** labelled "Card setting", so you do not mix them up with a reading.
- The general display of all cards (digital, analog or both) is chosen in Menu → Settings → Look → **Measurement display**.
- When a vehicle is connected, a **health banner** at the top shows "No warnings" or the number of warnings and
  forecasts. Tapping it opens the Diagnosis screen.

The colour label next to a value (e.g. *cold*, *normal*, *raised*) is only a rough guide. The line **Typical: a–b**
shows the usual values for a warm engine. The **i** button opens an explanation. The card size (half width, full
width, large) is chosen in edit mode.

### 3.3 Cold engine

After a cold start My view shows **Engine is cold – drive gently**, then **Engine is warming up** and finally **Engine is
warm**, with the oil temperature and a suggested rev limit. If you exceed it, you get a warning. Many cars do not report the oil
temperature; the app then uses the coolant temperature and says so (oil warms up later than coolant). The limit is a general
recommendation, not a figure from your car's manufacturer.

## 4. Data

**Data → Live** lists all the parameters your car supports. You can search by name (e.g. "oil", "pressure"). The **Add to dashboard**
button adds the sensor to your custom cards.

At the top you can choose a group (Engine, Temperatures, Turbo, Exhaust …). Every sensor shows its usual range.

**Sensor page:** the **"i" button** at every sensor (also on My view) opens a page with the current value, a chart and five
short answers: **What** it is, **How much** is normal, **Why** it matters, **When** to pay attention and **How** to act.

**Charts:** choose a period of 60 s, 5, 15 or 30 min or 1 h. The line is always continuous: a **dashed** part means there was
no reading at that time (for example while another screen was open). The **green band** is the normal range. The history is
kept only while the app is running.

Every card (also in **compact view**, with two sensors in a row) has a **chart of the last minute**: time runs across
(from "−60 s" to "now"), the value with its unit runs up the side.

When the adapter is connected, **Data → From car** has the 12 V battery and **Data → Charts** the trip computer, torque and your own chart (you can
also add these cards to My view):

- **Battery and charging:** the current voltage and whether the alternator is charging (e.g. "Alternator is charging:
  14.3 V – OK"). 13.5–14.8 V is normal; 12.7–13.5 V may mean a *smart alternator* that charges only when needed; below
  that or above 15 V is a warning. With the engine off (ignition on) it shows the resting voltage with an estimated
  state of charge, and during cranking the lowest voltage (below ~9.6 V means a weak battery). Measuring through the
  socket is approximate (±0.2 V).
- **Trip computer:** distance driven, driving time, average speed, current and average fuel consumption. If the car
  does not send fuel consumption, the app estimates it for petrol engines from the air flow (marked "estimate"); if that is not possible either, only distance and time are shown. The
  **Reset** button starts again. On a hybrid there is an extra line, **Driving with engine off** – how much of the time
  (in %) and how many kilometres you drove on electricity alone.
- **Engine torque and power** (if the car sends them): the current torque (Nm) and power (kW and hp) with a chart on
  which both are drawn live. **Over time** shows the last minute (or the chosen period), **By engine speed** shows the
  curve of one full-throttle pull in the same gear (over at least 1000 rpm). Dots are single readings at any throttle. Until there is such a pull, a thinner line shows the highest values actually measured so far, with rings on the highest torque and power – this is not yet the full power of the engine. Toyota and Lexus hybrids
  have no ordinary gears, so there is no curve for them. Below the chart are the highest power and torque of this drive. The app calculates the
  values from the engine control unit's data (marked "calculated") – this is engine power; at the wheels it is a bit lower.
  The highest values and the curve of every drive are saved in **Performance → Records** (recording runs for the
  whole drive, even when you look at something else in the app; it follows the setting "Monitor key sensors in the background"). If the car does not send engine friction, the numbers can be higher than the factory figures – the app says so.
  A **hybrid** has three views: **Combined** (the main one – combined power, with engine and battery drawn separately on
  the same chart), **Engine** and **Electric motor** (torque and power). Combined power is engine power plus battery power;
  the torques are not added together because the two motors turn at different speeds. Only what the car really sends is
  shown: if it does not send engine torque, only the Electric motor view remains. The electric motor is not recorded
  during an acceleration or braking measurement, when speed has priority.
- **Build your own chart:** pick up to 4 sensors (or a suggestion, e.g. speed + rpm) and follow them together. With two,
  each has its own axis with values; with three or four each curve is stretched to its own range, so you can see what
  changes at the same time. You can add the chart to My view as well.

Values that do not change (fuel type, reference torque …) are read once and have no chart.

**Recording:** the **Record to CSV** button writes all displayed sensors to a CSV file (time, code, name, value, unit; no
location). **Stop and share** lets you choose where to send the file (e-mail, Drive …) – you can open it in a
spreadsheet.

**HUD** (button at the top of My view when the adapter is connected): a large mirrored number for reflecting in the
windscreen at night – speed, engine speed, coolant temperature or voltage. Tap to close.

**Phone GPS:** the group *Location (phone GPS)* shows the GPS speed, altitude, coordinates, heading and accuracy. When
it is first shown, the app asks for location permission. The **compass** shows a car pointing where you are heading and the
path you have driven (kept only in memory). The location is used only while it is on screen and is **never saved or sent** by
the app. Only if you press **Open on a map** does the browser open OpenStreetMap with your current position.

> **Limitation:** every car supports a different set of data. Older and diesel cars often have fewer.

### 4.1 The “estimate” and “calculated” marks

Most numbers are measured by the car or the phone. Where that is not the case, a mark stands next to the number or word:

- **estimate** – a conclusion or approximation, such as the 12 V battery charge, battery health or the usual ranges;
- **calculated** – worked out from measured values, such as electric motor power or distance driven.

Tap the mark. A window explains **how this is worked out** (including the formula and limits) and **how far you can trust it**.
On a sensor page the **Source** row tells you whether the car’s control unit sends the value, calculates it, or whether the adapter
or the phone measures it.

## 5. Performance

> **Warning:** do measurements **only on safe, closed areas** without other traffic. Do not operate the phone while
> driving – timing starts automatically. Results are for information only.

### 5.1 Acceleration

1. Choose a measurement: **0–100 km/h**, **0–402 m**, **0–60**, **60–120**, **80–120**, enter your own interval (from–to
   km/h) or your own distance from standstill (e.g. 0–201 m). The selected measurement is shown in the **Selected
   measurement** panel and its button has a tick.
2. Tap **Arm**.
3. For a standing start, stop the vehicle – the text changes to "Ready – waiting for launch". For an interval (e.g.
   80–120), drive below the lower limit – "waiting to enter the interval". The time always counts from the moment you
   cross the start speed.
4. Accelerate. Timing starts and stops by itself. The time, end speed, distance and a chart are shown.
5. **Split times:** for longer runs (e.g. 0–160 km/h) the app also records 0–60, 0–80, 0–100, 0–120, 0–140 … You see
   them in the "Split times" table and as orange dots with labels on the chart.

**Chart type:** above the chart choose *Speed–time*, *Speed (area)*, *Speed–distance*, *Acceleration (g)* or
*Distance–time*. The choice applies to all measurement charts.

**Compare cars:** tap **Compare cars** or open the **Compare** tab (chapter 5.4).

A **large coloured panel** shows the state: orange = not ready yet (stop or slow down), **green = ready**, blue =
measuring, red = aborted. The chart shows time in seconds across and speed up the side.

A gear change, wheel slip or a brief speed drop **does not stop the run** – the clock keeps going to the target and the result
tells you how big the drop was. After a run the app is ready for the next one by itself.

History shows the latest attempts; the best one has a star. You can add a result to My view.

**Accuracy:** the adapter reports the speed in whole km/h and only a few times per second. The app therefore time-stamps
every reading and calculates the values in between (interpolation). At 5 readings per second the error is about
±0.1–0.2 s. For a better result choose the **Fast** profile and keep only a few sensors on My view.

### 5.2 Braking distance

**Target braking** (e.g. 50 → 0 km/h):

1. Choose 50 → 0, 80 → 0, 100 → 0, 100 → 50 km/h or enter your own start and end speed.
2. Tap **Arm** and accelerate. The panel is grey ("Accelerate to 50 km/h"), and **orange** just before the target
   ("Almost").
3. The panel turns **green – "BRAKE NOW"** only while you drive at the start speed **or faster**. Brake when it is safe.
4. You need not hit the exact speed: if you brake from 65 km/h, the panel tells you to keep braking, and **time and distance
   count only from 50 km/h down**. Results are therefore comparable. Lifting off the throttle does not count as braking.
5. The braking distance, time, deceleration and a chart are shown. If it is the shortest distance so far, it says
   "★ New record!".

If you release the brake too early or start too slowly, the app tells you and you simply try again – there is no need to arm it
once more.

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
all vehicles" is shown at the top. Parts of longer runs count too: if 0–100 was faster within a 0–120 km/h run, that is the 0–100 record.

### 5.4 Compare cars

**Performance → Compare** puts your cars side by side:

1. Choose **Acceleration** or **Braking distance** and the measurement. The number in brackets tells how many vehicles have it.
2. **Numbers:** each car is a column. The best value has a ★, the others show the gap (e.g. +0.25).
3. **Chart:** the curves of all selected cars in different colours; choose the chart type above it.
4. **Intermediate speeds** are in the table and shown as dots on the chart. For acceleration you see the time and after how many
   metres the car reached e.g. 60 km/h. For braking, the row "30 → 0 km/h" tells how many metres are left from 30 km/h to a stop.
5. **Choose runs:** the best run of each car is selected automatically. You can tick up to six runs.

The runs need not be equally long: 0–100 km/h is also taken from a 0–160 km/h or 0–402 m run, and braking 50 → 0 from
100 → 0. Such a run is marked "from run …".

> A result is stored with the vehicle selected at that time. Select the right car under **Menu → Vehicles and connection** before measuring.

## 6. Diagnosis

The **Diagnosis** screen first tells you whether anything is wrong. Below are the pages **Faults explained**, **All control units**, **System status**
(warnings), **Self-tests**, **Clear codes** and **Report for a mechanic**; the **Read all faults** button is always at the bottom. The number on the
icon in the bottom menu shows how many warnings there are at the moment.

**By vehicle system** (at the top of System status) sorts everything by engine, exhaust, cooling, charging, gearbox, hybrid system,
brakes, airbags and climate. Tap **Read all faults** to check them all. Until a system has been read it says "faults not read
yet" – never "no faults".

**Report for a mechanic** collects codes, conditions at the fault, self-tests, warnings and current values in one text that you
can copy and send. It does not contain the VIN.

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
background** (switch off: Menu → Settings → Data reading).

**Connecting the dots like a mechanic.** Once you read the faults (**Read all faults**), the app links codes from different
control units with live readings into one conclusion. Examples:

- a diesel shudders and has a misfire code for one cylinder → **most likely that cylinder's injector** (a workshop checks
  the injector corrections and does a leak-off test);
- on a Toyota or Lexus the **VSC and ABS** lights are on together with an engine fault → the brakes are not the cause; once
  the engine fault is fixed, the lights go out too;
- the voltage while driving is below 13.2 V and several control units store low-voltage codes → **fix the charging
  first**, then clear the codes;
- the control unit adds fuel only at idle → **an air leak**; also under load → fuel supply or the air-flow sensor;
- a thermostat, catalyst or turbo code is confirmed or ruled out by readings while driving;
- diesel: a high particulate filter pressure while standing still → **clogged filter**; when the car reports that the
  filter is cleaning itself, the app asks you not to stop the drive.

**Most likely root cause.** When the codes belong together, the first card (in Warnings and in Faults) shows:

- **what is most likely faulty** and how sure the app is: *codes and measurements agree*, *likely* or *possible*;
- **cause and effect, step by step** – e.g. the injector of cylinder 1 leaks → the engine shakes → the engine light comes on →
  the brake unit switches stability control off and turns on VSC, ESP or ABS;
- **what points to it** – stored codes, misfires per cylinder, fuel rail pressure, conditions when the fault occurred;
- **what a mechanic should check**, from cheap to expensive;
- which codes this cause explains and **which it does not** – check those separately.

If the codes do not point to one cause, the app says so instead of guessing.

**Injectors:** no car reports the pressure of a single injector; the app reads the common **fuel rail pressure** if the car sends
it. Corrections of individual injectors are read on some Hyundai/Kia, Ford and GM engines. On other makes, Toyota included, no
public record of them is known, so the app relies on the codes, misfire counts, idle shake and rail pressure.

Each conclusion says what it is based on and what to check first. Conclusions are estimates – a check always confirms the cause.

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

**Numbers instead of codes (VW, Audi, Škoda, Seat, BMW, Mini):** some control units of these makes do not store standard codes but the
maker's own numbers, shown for example as **VAG 8208** or **BMW 480A12**. Their meaning is not published, so the app says so instead of
guessing. Diagnostics for the make (e.g. VCDS, ODIS or ISTA) show the meaning.

The app knows more than 14,000 codes, including those of individual makes. Codes that concern the brakes, steering, airbags, high voltage or
another important system also carry a **safety warning**. If the meaning of a code is not publicly known, the app says so instead of guessing.

> **Warning:** the explanations are general and may not be correct for your vehicle. They are not a diagnosis and do
> not replace a workshop. If the engine light is flashing, the engine is overheating or the brakes are affected, stop
> in a safe place.

**What was happening at the fault:** when a fault occurs the car saves a "freeze frame" – how warm the engine was, how fast you
drove, how hard it worked. Tap **Read** to see it; it helps a mechanic find the cause.

**Other control units (Toyota / Lexus, experimental):** the app can also read codes from ABS/VSC, airbags, the hybrid system,
the high-voltage battery, the instrument cluster and the air conditioning.

**All control units (every known make, experimental):** **Read all control units** reads the codes of the engine, gearbox and other
standard OBD units, plus every unit the app knows for the make – for example ABS/ESP, airbags, power steering, instrument cluster,
body electronics, air conditioning, front radar and camera. On Toyota and Lexus this adds the units not listed above. Only units
that answer are shown; a unit without a confirmed name is shown by its address (e.g. "Control unit 7A5"). These codes are read
only; they cannot be cleared.

If part of an answer is lost or the reading is interrupted, the app says so; run the reading again.

**Search wider** appears after the first reading. It also asks the other known diagnostic addresses and takes one to two minutes.

**Ford and Mazda:** some units sit on a second bus (MS-CAN) that only a capable adapter can reach (e.g. OBDLink MX+). With such an
adapter the app looks there by itself, both for codes and for data; **Menu → Vehicles and connection → Connection details** shows what your adapter offers. With
a basic adapter the app says so and everything else works the same.

You clear codes on the separate **Clear codes** page (6.4).

### 6.3 Self-tests

While driving, the control unit checks the oxygen sensors, catalytic converter, misfires and more by itself. Diagnosis →
**Self-tests** → **Read self-tests** shows the results with limits and a *within limits* / *out of limits* label, and
misfires as bars per cylinder. This often shows a problem before the engine light comes on. It works on newer vehicles
(CAN, roughly from 2008); on older ones the app tells you so.

### 6.4 Clear codes

Diagnosis → **Clear codes**. This **sends a command to the vehicle** (the generic OBD2 command "Mode 04").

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
- codes of **ABS/ESP, the instrument cluster and the air conditioning** are not reachable through generic OBD. On
  **Toyota / Lexus** you can clear them in the section **Other control units** with the same double confirmation, after reading
  them first. Clearing turns the warning light off until the next self-check; it does not repair ABS or stability control,
- **airbag, hybrid system and high-voltage battery** codes are **never cleared** by the app – faults there must be repaired by
  a workshop.

Steps: **Read codes** (so you know what you are clearing) → red **Clear codes …** button → window 1/2 with the
consequences, where you must tick "I understand that clearing does not fix the cause …" → window 2/2 **Final
confirmation** → **Clear now**. Clearing is also possible while driving, but let a passenger do it; many control units
refuse to clear while moving – then stop, switch the engine off, leave the ignition on and try again.

**Service reminder:** the app does not reset it (that would mean writing to the instrument cluster). At the bottom of the
tab you find how to reset it yourself and a **Find instructions for this car** button (searches by make, model and year,
never the VIN).

### 6.5 Vehicle screen

At the top of **Menu → Vehicles and connection** is the bordered **ELM327 ADAPTER** panel (connect, reconnect, disconnect). The
screen also shows:

- **Connection diagnostics:** ELM chip version, vehicle protocol, average response time, number of successful and
  failed packets, how much data the car supports, how often the speed is read.
- **Command log:** the latest commands and replies (useful if the adapter misbehaves).
- **Engine control unit** (if the vehicle reports it): the control unit name, software identifier (calibration) and
  checksum – it helps a mechanic check whether an update is available.

## 7. Electric and hybrid cars

> **Experimental.** Car makers do not publish this data. The formats were worked out by the driver community and compared with
> recorded replies of real cars, and the hybrid data was confirmed on a real Lexus CT 200h. Other models have not been confirmed yet. Values may be missing or wrong. The
> app only reads – nothing in the car is changed.

### 7.1 What you see

On My view a diagram of the car seen from above shows where the energy flows: from the battery to the motor and wheels, back to the battery
when slowing down, from the engine (hybrids), or from the charger. Tap the picture to open **Electric drive** (electric cars)
or **Hybrid system**:

- **High-voltage battery:** charge, power (giving or charging), voltage and current, current consumption.
- **Battery health:** good, fair or poor. A battery is only as strong as its weakest part, so the app compares the voltages of the
  cells or blocks while the car stands still and while it accelerates firmly. A weak part often hides at rest, but under load its
  voltage drops more than the others. For the full assessment open this screen, let the car stand ready to drive for a minute with the climate control off, then
  let the driver accelerate firmly a few times in a safe place while a passenger watches the screen. It is **not** the percentage of
  remaining capacity, and the limits are approximate, because makers do not publish them.
- **Electric motor power** (Toyota and Lexus): calculated from motor speed and torque. It can differ from battery power, because the
  engine supplies part of the electricity through the generator.
- **Battery health (SOH):** how much of its original capacity the battery has kept, as calculated by the car. The mark shows the
  usual warranty limit of 70 %.
- **Battery cells:** the voltage of every cell, with the weakest one marked; some cars report only the lowest and the highest.
  The smaller the difference, the better balanced the battery. Toyota hybrids with a NiMH battery (e.g. Corolla 2019) measure
  **battery blocks** instead of cells; larger blocks are converted to the same size so they can be compared.
- **Temperatures** of the battery, motor and inverter, and an estimate of the **battery internal resistance** – accelerate and
  brake moderately a few times to get it. Its trend over the years matters, not a single value.
- **Battery test:** tap **Start test**, then drive normally and accelerate firmly a few times and slow down with regenerative
  braking – only where it is safe and legal, and without looking at the phone. Once there are enough readings at different
  currents (usually a few minutes), the app calculates the internal resistance of every block and shows whether one stands out
  (up to 25 % above the others is good, up to 50 % fair, more is weak). It compares the blocks of your own car; it is not factory
  data, and all resistances are higher in the cold.

What the car does not send is not shown.

### 7.2 Which cars

| Make | Models with a known format |
|---|---|
| Hyundai / Kia / Genesis | Kona, Niro EV, Soul EV, IONIQ 5 / 6, EV6, EV9; Ioniq, Niro, Tucson / Sportage Hybrid, Optima |
| Volkswagen / Audi / Škoda / SEAT / Cupra | ID.3 / 4 / 5 / 7 / Buzz, Enyaq, Elroq, Born, Q4 e-tron; e-Golf, e-up! / Citigo / Mii, GTE / iV plug-in hybrids |
| Nissan | Leaf, e-NV200, Ariya; Qashqai / X-Trail e-POWER |
| Renault / Dacia | ZOE, Megane / Scenic E-Tech, Spring, Kangoo Z.E. |
| MG | MG4, MG5, ZS EV |
| Peugeot / Citroën / DS / Opel / Fiat | e-208, e-2008, ë-C4, DS 3, Corsa, Mokka, Ampera-e; Fiat 500e (from 2020) |
| Ford | Mustang Mach-E; Kuga, Mondeo, C-Max (hybrid and plug-in hybrid) |
| Chevrolet | Bolt EV / EUV |
| BYD | Atto 3, Dolphin, Seal, Seal U |
| Volvo / Polestar | XC40 / EX40, C40, Polestar 2 |
| Mercedes-Benz | EQA, EQB, EQC |
| Honda | CR-V, Accord, Civic, HR-V, Jazz e:HEV |
| Mitsubishi | Outlander PHEV, Eclipse Cross PHEV |
| Toyota / Lexus | hybrids from about 2019 (worked out on the Corolla Hybrid); older hybrids from about 2009 to 2017, e.g. CT 200h (confirmed on a real Lexus CT 200h, 2011) |

What is shown depends on the model and year. Other makes show only the basic data required by the OBD2 standard. **Tesla and BMW
i3 are not supported.**

### 7.3 If nothing appears

1. The car must be **ready to drive** (or charging), not just unlocked.
2. Set the drivetrain to *Electric* or *Hybrid* in **Menu → Vehicles and connection → Vehicle data**.
3. The app recognises the make from the VIN or the vehicle profile. If it is wrong, choose it in **Menu → Settings → Data reading → Make for battery
   data** (*Automatic*, a make, or *Do not show*).
4. Some newer cars do not give this data through the OBD2 socket. The app tries again every half minute.
5. Make a **Report to the developer** (at the bottom of the screen) and send it, so support for your model can be improved (12).

### 7.4 Vehicle functions

Tap **Vehicle functions** on My view (it appears shortly after connecting, and only if your car sends this data) to see lights, indicators, doors, locking, seat belts, heating and climate – as far as your
car sends them. This screen only reads; to switch things, see 7.7. The data is **experimental**.

| Make | What may be shown |
|---|---|
| Hyundai / Kia / Genesis | low and high beam, indicators, doors, boot, locking, seat belts, parking brake, heated steering wheel and rear window, cabin and outside temperature |
| Peugeot / Citroën / DS / Opel | low and high beam, indicators, hazard, brake, reverse and rear fog lights, doors, boot, locking, seat belts, rear wiper |
| Fiat / Jeep / Alfa Romeo / Lancia | as Peugeot (models on the same platform), doors and boot |
| Renault / Dacia | low beam, indicators, hazard and fog lights, doors, boot, locking, parking brake, rear wiper, cabin temperature, fan |
| Ford | parking lights, low and high beam, doors, boot, bonnet, locking, parking brake, outside temperature |
| Mazda | parking lights, low and high beam, doors, boot, bonnet, locking, seat heater temperatures, fan |
| Volvo / Polestar | parking lights, low and high beam, brake lights, locking, seat heater temperatures, fan |
| MG | low beam, doors, boot, bonnet, parking brake |
| Nissan / Infiniti | low beam, indicators, air conditioning, cabin and outside temperature |
| Volkswagen / Audi / Škoda / SEAT / Cupra / Porsche | cabin and outside temperature, recirculation flap |
| Toyota / Lexus | brake lights, parking brake, set, cabin and outside temperature, fan |
| Mitsubishi, Subaru, Suzuki, Jaguar / Land Rover, Chevrolet, smart | single values only |

No make is known to send the state of heated mirrors or a heated windscreen. **BMW / MINI, Mercedes-Benz, Honda and Tesla are not
supported.** Newer cars often block this data at the OBD2 socket. What your car does not send is listed at the bottom of the
screen – that does **not** mean it is off or broken. A state tells you that a function is switched on, not that the bulb really
lights up. If the make is wrong, choose it on the same screen.

### 7.5 Control unit data and mileage check

**The car picture has up to three views.** Switch between them with the buttons above it:

- **Overview:** engine and drivetrain, fuel, battery, pressure next to each wheel.
  A hybrid shows two electric machines: **MG1** is mainly the generator, **MG2** is the electric motor that drives the wheels. Its power is shown next to MG2 if the car sends it.
- **Wheels:** pressure, speed of each wheel and brakes.
- **Temperatures:** coolant, oil, gearbox, exhaust, high-voltage battery, cabin, outside. A colour is a verdict; where no reliable limit exists, there is no colour.

A low pressure is red, and the text under the picture names the wheel. A view is not offered if the car sends no data for it.

**All data by section** is further down the home screen: wheels and brakes, mileage and service, engine and exhaust, gearbox and drive, 12 V battery,
cabin and climate. Tap a section to open it; a section with a problem comes first. Only sections your car sends data for are shown. **All control unit data** opens
the full list; the first check can take a minute or more.

- **Mileage:** the odometers of several control units, one below the other. If they do not match, the app warns you. The cause may be a replaced
  control unit, but also a changed mileage – check the service history. **A match is not proof** that the mileage is genuine.
- **Tyres:** pressure and temperature next to each wheel, if the car has sensors.
- **More:** 12 V battery, oil and service, particulate filter, engine, turbo, exhaust, gearbox, steering and brakes, climate, wheel speeds.

Every make and model sends a different set. BMW, MINI and the tyre pressures of Toyota and Subaru need an adapter with special addressing, which some
cheap adapters lack. The data is **experimental**; the app only reads it and cannot change the mileage. If something is missing, make a report at the bottom of the screen.

### 7.6 All car data

**Data → From car → All car data → Find all data.** The app asks the control units for all publicly known data of your make and shows everything the car
answers. The search takes a few minutes, longer with a slow adapter; do it while parked with the ignition on. Next time the app reads only
what it has already found on this car.

You can search by name or show **Confirmed only**. **Unconfirmed** means that the meaning or the number may be wrong on your car. The app does
not use these values for warnings. It only reads.

### 7.6a Discover unknown data

**Data → Discover** (or **Menu → Discover unknown data**). Your car knows a lot of data that its maker never published. To find it:

1. Switch the ignition on or start the engine (when parked, outdoors only).
2. **Find control units**, then choose one and tap **Quick search** or **Full search**, which can take long. The search also runs while you drive: start it before you set off and put the phone away.
3. With the car standing still: **Remember starting state.** Then change just one thing, e.g. open a window, and tap **I changed it**.
4. Close the window and tap **I put it back**. Rows with a tick returned to their first value, so they very likely show the window.
5. **Name** the data. From then on it is shown live on this screen.

The app only reads: it does not search for or guess control commands. It does not read airbags, the VIN or serial numbers. With **Send** you can
send the list to the developer, so that it can be added for everyone. The search stops when the battery is below 11.9 V.

**While driving.** Brakes, steering, driver assistance and unidentified control units wait until the car stands still; a red light is enough. A switch lets
you include them. If the car behaves oddly or a warning lamp comes on, pull over safely and tap **End search** or **Stop**.

**Continuing.** When you switch the car off, the search stops. On the next drive it continues by itself once the app is connected; you do not need to open
this screen.

**Everything found.** Tap **Show** next to a control unit. Tap an item for its current value byte by byte, and tap a byte to name it. Values are raw
numbers; the app does not guess their meaning.

**Other cars.** What you found is reused on this phone for your other vehicles of the same group of makes: they check that data first. Names taken over are
marked as not checked until you confirm them.

### 7.7 Car functions and settings (experimental)

**Menu → Car functions and settings.** This screen **sends commands to the car**. It appears only for makes with publicly known commands.

| Make | What is possible | Documented for |
|---|---|---|
| Toyota, Lexus | lock, unlock (all or driver only), boot | Prius Alpha 2011, Prius Plug-in 2014 |
| BMW, MINI, Rolls-Royce | windows, sunroof, locking, boot, lights, horn, mirrors, wipers, heating of the steering wheel, seats and rear window, parking heater, interior lights, instrument cluster, central display | F, G and I series (from about 2009), MINI from 2014 |
| Hyundai, Kia, Genesis | locking, boot, all exterior lights, cabin light, horn, mirrors, wipers, rear window heating, power driver seat, warning lamp test | Ioniq (most actions), Soul EV, e-Niro, Kona EV, Ioniq 5 |
| Nissan, Infiniti | locking, boot, lights, horn, mirrors, wipers, rear window heating, buzzer | Qashqai J10 (most actions), Leaf, 370Z; Almera N18 unlock only |
| Renault | lock, unlock | Kangoo Z.E. |
| smart | lock, unlock, boot, indicators and 9 permanent settings (lock beep and boot by remote, automatic lights …) | EQ fortwo / forfour (453) |
| Volkswagen, Audi, Škoda, SEAT, Cupra | permanent settings only (see below) | MQB and PQ26 models (about 2012–2020), Audi A3 8V, Transporter T6 |
| Chevrolet, Opel, Vauxhall, Cadillac, Buick, GMC | lock, unlock, parking lights, cabin light | Volt / Ampera, Bolt / Ampera-e |

1. The car must stand still with the ignition on. **Keep the key with you, outside the car.**
2. Tick **I understand**, choose an action and confirm with **Send**.
3. Check on the car that the right thing happened. On other models a command may not work, or lock and unlock may be swapped.

**BMW and MINI.** When closing windows or the sunroof, keep hands, heads and pets out of the opening: the anti-pinch protection may not work. Watch the
glass until it is closed. Lights, and on older cars (F01–F13) also windows and wipers, need an adapter with an **STN chip**. The parking heater burns fuel:
**never use it in a garage**. The app first checks that the right control unit is in the car; if it does not answer, nothing is sent. The E series is not supported.

**Instrument cluster and central display (BMW, MINI).** Cluster self-test (needles and lamps), head-up display on, off and test, central display off, red, green
and blue test picture (to find faulty pixels), chime, next audio source, factory volumes, the car's Bluetooth and Wi-Fi, head unit fan and disc eject. While the
display is off it does not show the reversing camera either. You can also keep the interior lights off and return them to automatic.

Data **from** the cluster, radio and navigation is under **Data → From car → All car data** (7.6): the car's clock and date, fuel in each part of the tank, average
consumption since new and over the last 10,000 km and 33 km, trip computer, climate timers, radio frequency and signal, number of satellites, GPS status,
infotainment temperatures, display brightness and free storage. The app deliberately does not read your position, last destinations or phones.

**There is no remote engine start:** no command that starts a car without its key is publicly known. Window commands for other makes are not publicly known either.

**Volkswagen, Audi, Škoda, SEAT, Cupra.** Depending on the model: needle sweep, lap timer, fuel that still fits in the tank, 12-hour clock, fan speed in
AUTO mode, remembered air recirculation, mirror heating with the rear window, and on the Transporter T6 automatic locking and Coming / Leaving Home
lights; on radios up to about 2019 hiding the AM band, on Rapid and Fabia a sound when locking, on Rapid the infotainment start screen. The colour and
brightness of ambient lighting and the clock cannot be set on these cars: the maker protects them with a login. Tap **Read current settings**: only settings your car is known to have are listed. To change one you need the engine **off**, the ignition **on**,
a battery above 12 V and an adapter with an **STN chip**; cheap adapters can only read. Newer cars (Golf 8, Octavia 4, ID) lock these changes and the
app does not unlock them. The number of comfort indicator flashes cannot be changed for the same reason.

Read permanent settings first; the app remembers the original value. It sends no commands while driving. It does not touch the brakes,
airbags, ignition or seat belt warnings, and does not register new keys.

## 8. Settings

Open **Menu → Settings**. The settings are on seven short pages, and you can search them by name; go back with the arrow. Every setting is in a **bordered panel**
labelled "SETTING", so you do not confuse it with a reading.

- **Home screen look:** *Clear status*, *Cockpit* or *Custom cards* (3.1).
- **Make for battery data** and **Toyota / Lexus hybrid: advanced data:** see chapter 7.
- **Measurement display:** *Digital* (large number), *Analog* (dial with a needle) or *Both* (default). **Compact view**
  puts two readings in one row (My view and Data → Live).
- **Warnings and forecasts:** switch background reading of key sensors on/off, the number of saved drive summaries and a
  button to clear this history.
- **Read everything the car sends** (off by default): all sensors the car supports, and the hybrid system data, are read
  all the time, even when they are not on screen – charts in Data already have history when you open them. Sensors on
  screen then update a little more slowly, especially with basic adapters.
- **Refresh speed:** *Economy / compatible* (cheap clones, default), *Standard*, *Fast* (quality adapters; recognised capable
  adapters use it by themselves).
- **Appearance:** as system, light, dark.
- **Language:** English (default), Deutsch, Français, Español, Italiano, Português, Polski or Slovenščina. In the new
  languages, the detailed explanations of sensors and faults are (still) in English.
- **Buy the developer a coffee:** the app is free and has no ads; the button opens the Buy Me a Coffee page in the
  browser. The orange **Coffee** button at the top right and the card at the bottom of the home screen do the same (the card hides for a while after you use it). Now and then (at most every three weeks) a friendly, light-hearted
  invitation appears after connecting to a vehicle – "your car needs oil, the developer needs coffee"; if the app helps
  you, you can toss a coin for a coffee. No pressure – close it with **Maybe next time**.
- **About:** version, what the app does, limitation of liability, privacy, open-source libraries.

- **Keep working when the app is not open** (on by default): the connection stays on with the screen off or navigation open; a
  permanent notification with a **Disconnect** button shows it. If the engine is off for 5 minutes (20 with
  the app open), the connection ends by itself to protect the car battery. Unplug the adapter when you park: it draws some current itself. If you swipe the app away from the list of open apps, it ends at once.
- **Sound alert for dangerous values:** for example engine overheating. The phone asks for permission to send notifications
  at the first connection.
- **Backup:** **Save backup** creates one file with vehicles, records, drives, the service book and settings. On a new phone
  choose **Restore from backup** – it replaces all data of the app. The file contains the VIN, so do not post it publicly.
- **Command terminal:** for the curious. It sends only reading commands (e.g. `010C` = engine speed) and shows the raw answer;
  it refuses other commands and explains why.

### 8.0 Service book, DPF, costs and PDF

- **Menu → Service book:** enter the odometer reading, the last service and the interval from your car's service manual
  (kilometres, months or both). The app reminds you when less than 1,000 km or 30 days are left. When the work is done, press
  **Done**. Nothing is written to the car, so it does not reset the reminder on the dashboard.
- **DPF cleaning** (diesel, if the car sends it): when it ran, for how long and how many kilometres passed. It logs only while
  connected.
- **Trip costs:** enter the fuel price on the trip card in Data → Charts; it shows the cost of the trip and per 100 km.
- **PDF report:** Diagnosis → Warnings → **Create PDF** – codes, battery, measurements and completed services for a mechanic or
  for selling the car. The VIN is included only if you switch it on.

### 8.1 Updates

At most once a day on start, the app checks GitHub for a newer version. If there is one, a window with the changes appears
(not while connected to the car):

1. Press **Download and install**. The app downloads the file and checks that it is genuine.
2. On the first update the phone asks for permission: **Settings → Allow from this source**, then go back and press
   **Install**.
3. Confirm the update. Settings and measurements are kept.

**Later** hides the window for three days. Turn the check off or run it manually in **Menu → Settings → Updates**. On iPhone the
release page opens, where you install the new version as you did the first time.

## 9. Privacy in brief

Settings, vehicles and results stay only on your phone. The app uses the internet for two things only:

- **vehicle data lookup** – only when you tap it; it sends only the make, model, year and VIN (if entered),
- **updates** – at most once a day it asks GitHub for the latest version; no data about you or the car is sent and you can turn
  it off (8.1).

The GPS location is not saved. You can delete all data by uninstalling the app or in the phone settings (Apps → WhiteSmoke OBD →
Storage → Clear data).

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
| Can I clear an ABS/ESP fault? | On Toyota and Lexus yes, with a double confirmation (6.4). On other makes the app only reads these codes. Airbag codes are never cleared. |
| Can I reset the service reminder? | Not with the app – that would mean writing to the car. Diagnosis → Clear codes explains how to do it yourself and finds the instructions for your car. |
| My electric car shows almost nothing. | See 7.3. Over generic OBD2 electric cars share very little. |
| Is there a demo mode? | No. You need an ELM327 adapter and a vehicle. |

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
- **Connecting:** Bluetooth LE adapter – **Menu → Vehicles and connection → Scan for BLE adapters** (do not pair it in the iPhone's Bluetooth
  settings). Wi-Fi adapter – first connect the iPhone to the adapter's Wi-Fi network (e.g. "WiFi_OBDII") in Settings →
  Wi-Fi, then **Menu → Vehicles and connection → Wi-Fi adapter → Connect** (address 192.168.0.10, port 35000 is pre-filled). While connected
  to the adapter, the iPhone has no internet over Wi-Fi; mobile data still works.
  Enter the adapter's address as a number (an IP address); the app waits up to 8 seconds for it to answer.
- **Permissions:** the app asks for Bluetooth (BLE adapters), Local Network (Wi-Fi adapters) and – only when GPS
  readings are on screen and you tap **Allow location** – Location while using the app. Nothing else.
- **Updates:** the app tells you about a new version and opens the release page; you install it with Sideloadly as before.
- **Small differences:** there is no system Back button – close Settings with the arrow at the top. CSV recordings are
  saved in the app's folder (**Files → On My iPhone → WhiteSmoke OBD → recordings**); **Stop and share** opens the
  iPhone's share window. "Search the web" for a trouble code opens Safari. If you decline the terms of use, the terms
  stay on screen (iPhone apps do not close themselves). iPhone only, in portrait – iPad is not supported.
- **Not yet tested:** the iPhone version was built and checked in Apple's iPhone simulator; the connection to a real
  adapter on a real iPhone has not been tested yet. Please report how it works for you.

## 12. Problems and help

If the adapter misbehaves, look at the **command log** on the Vehicle screen and attach a screenshot of it to your report.

- **Data of your car is missing or wrong:** open *Hybrid system* / *Electric drive* or *Vehicle functions*, press **Report to the
  developer** and then **Send**. The text is copied and the report page on GitHub opens; paste the text there and submit it.
- **Any other problem:** Menu → Help and about → **Report a problem**.

You need a free GitHub account and the report is public. The VIN is not included, and the app itself sends nothing.
