package si.whitesmoke.obd.obd.dtc

// Dodatni pomeni za skupino VW, NEPREVERJENI: zbirka vibesODB2 (github.com/orviwan/vibesODB2, licenca MIT, glej NOTICE).
// Izpuščen je C1034, ki mu pravi izpis diagnostike nasprotuje. Kode so urejene po abecedi.

internal object DtcData6 {
    const val VAG_MORE_0 = """B1000 Driver Airbag Igniter (N95) - Resistance Fault
B1001 Passenger Airbag Igniter (N131) - Resistance Fault
B1002 Front Passenger Seatbelt Tensioner Igniter
B1006 Driver Seatbelt Tensioner Igniter
B1016 Keyless Entry / KESSY Antenna Circuit
B1036 Left Front Door Contact / Lock Status
B104A Rain / Light Recognition Sensor Fault
B104B Key Transponder / Immobilizer Reader Coil
B1087 LIN Bus Air Conditioning / Flap Motor Communication
B108C Left Temperature Flap Motor Jammed / Fault
B108D Right Temperature Flap Positioning Motor (V159)
B1090 Defrost Flap Positioning Motor Fault
B1091 Front Air Distribution Flap Motor (V426)
B1094 Defroster Flap Positioning Motor (V107)
B109E Air Recirculation Flap Motor Fault
B10A4 Fresh Air Blower Front Fault
B10AF Air Quality Sensor (G238) - Fault
B10B3 Functional Restriction of Seat Heating
B10B9 Fresh Air Blower (V2) - Electrical / Control Fault
B10CD Function Limitation Due to Energy Management
B10E7 Park Assist Sensor Front - Open / Short
B10F5 Rear Park Assist Sensor - Open / Short
B1148 Terminal 15 Ignition Switch / Relay Implausible
B1168 Steering Angle Sensor (G85) No Basic Setting / Implausible
B1217 Side Airbag Igniter Driver Side Resistance
B1218 Side Airbag Igniter Passenger Side Resistance
B121D Left Daytime Running Lamp (DRL) Circuit
B121E Right Daytime Running Lamp (DRL) Circuit
B122C License Plate Lamp - Open / Short
B122D Lock Unit for Central Locking Fault
B1263 Tank Filler Flap Unlocking Motor (V155)
B131D Headlamp Range Control / Leveling Sensor
B131F Alarm Horn (H12) No Communication / Defective
B1479 Remote Key Battery Voltage Low
B2000 Control Module Defective (Internal Checksum / Hardware)
B2005 Data Record Invalid (Missing Dataset / Parameterization)
B2010 No Basic Setting
B2012 Data Set Implausible
C101A Front Left ABS Wheel Speed Sensor Fault
C101B Front Right ABS Wheel Speed Sensor Fault
C101C Rear Left ABS Wheel Speed Sensor Fault
C101D Rear Right ABS Wheel Speed Sensor Fault
C101E Front Left ABS Wheel Speed Sensor (G47)
C101F Front Right ABS Wheel Speed Sensor (G45)
C102D Tire Pressure Warning Active
C104A Steering Angle Sensor (G85) - No Basic Setting
C10AC Steering End Stops Not Learned
C10AD Sensor for Motor Position (EPS Steering)
C10E0 Electronic Parking Brake (EPB) Left Actuator Motor
C10E1 Electronic Parking Brake (EPB) Right Actuator Motor
C10E2 Electronic Parking Brake Switch (E538)
C1103 Adaptive Cruise Control (ACC) Sensor Misadjusted
C110B Adaptive Cruise Control Sensor Blocked / Dirty
C1146 Tire Pressure Monitoring Display - Signal Implausible
P1290 Turbocharger Bypass Valve (N249) - Short to Plus
P1296 Cooling System Malfunction
P1297 Pressure Drop Between Turbo and Throttle Valve
P1479 Brake Boost Vacuum System - Mechanical Failure
P1592 Altitude Sensor / Boost Pressure Sensor - Implausible Ratio
P164B Oil Pressure Switch Malfunction
P164D Reduced Oil Pressure Switch Malfunction
P1672 Fan 1 Control Circuit - Open / Short to Ground
P1701 Transmission Control Module Locked
P1735 Clutch 1 Position Sensor Electrical Malfunction
P1736 Clutch 2 Position Sensor Electrical Malfunction
P1740 Clutch Temperature Monitoring
P175D Clutch 1 Opens Unintentionally
P175E Clutch 2 Opens Unintentionally
P175F Basic Setting Not Performed (Transmission)
P176A Gear Selector 1 Cannot Be Regulated
P176B Gear Selector 2 Cannot Be Regulated
P176C Gear Selector 3 Cannot Be Regulated
P176E Clutch 2 Unintentionally Opened
P176F Clutch 2 Unintentionally Closed
P177B Clutch 1 Tolerance Limit Reached
P177C Clutch 2 Tolerance Limit Reached
P177D Dual-Clutch Excessive Torque / Slip Overload
P17BF Hydraulic Pump Play Protection Active
P17D8 Torque Limitation Due to Clutch Temperature
P1895 Functional Restriction due to Pressure Drop
P189C Functional Restriction due to Insufficient Pressure Build-Up
P1900 Coolant Fan 2 Control Circuit - Open / Short to Ground
P191A Coolant Fan Control Circuit 1 - Electrical Malfunction
P1950 Radiator Fan (V7) - Movement Restricted / Jammed
P1951 Radiator Fan 2 (V177) - Movement Restricted / Jammed
P3007 Camshaft Position Sensor (G40) - No Signal
P3043 Fuel Pump - Mechanical Malfunction
P3078 Throttle Control Unit - Airflow at Idle Too Low
P310B Low Fuel Pressure Regulation - Fuel Pressure Outside Specification
P3138 Intake Manifold Runner Control - Regulation Deviation
P3200 Exhaust Bank 1 Sensor 1 - Electrical Malfunction
P334A Charge Pressure Actuator - Electrical Malfunction
P334B Charge Pressure Actuator - Mechanical Malfunction
U1008 Diagnostic Interface for Data Bus (J533) - Read DTC Memory
U1014 Control Module Incorrectly Coded
U1017 ABS Brake Control Module - Read DTC Memory
U10BA Local Data Bus (LIN) - No Communication
U1101 Component Protection Active
U1110 Function Restriction Due to Communication Interruption
U1112 Function Limitation Due to Implausible Message
U1122 Databus Implausible Message
U1400 Function Restriction Due to Insufficient Voltage"""
}
