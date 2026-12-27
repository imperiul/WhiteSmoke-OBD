package si.whitesmoke.obd.obd.dtc

// USTVARJENO samodejno – ne urejaj ročno. Pomeni kod napak: zbirka Wal33D/dtc-database (licenca MIT, © 2024 Waleed Judah,
// glej NOTICE); Toyota / Lexus dopolnjena z lastnimi kratkimi opisi po javno dostopni servisni dokumentaciji.

internal object DtcData3 {
    const val CHRYSLER_0 = """P1105 Open Or Shorted Condition Detected In The Baro Read Solenoid Control Circuit
P1192 Inlet Air Temp Circuit Low
P1193 Inlet Air Temp Circuit High
P1194 Incorrect Or Irrational Performance Has Been Detected For The PWM
P1195 O2 Sensor 1/1 Bank 1 Sensor 1 Slow During Catalyst Monitor
P1196 O2 Sensor 2/1 Bank 2 Sensor 1 Slow During Catalyst Monitor
P1197 O2 Sensor 1/2 Bank 1 Sensor 2 Slow During Catalyst Monitor
P1198 Radiator Temperature Sensor Voltage Too High
P1199 Radiator Temperature Sensor Voltage Too Low
P1243 Open Or Shorted Condition Detected In The Turbocharger Surge Valve Solenoid Control
P1280 Open Or Shorted Condition Detected In The Fuel System Relay Control Circuit
P1281 Engine Operating Temp Below Acceptable Range
P1282 Fuel Pump Relay Control Circuit Open Or Shorted
P1283 Idle Select Signal Invalid
P1284 Fuel Injection Pump Battery Voltage Out Of Range
P1285 Fuel Injection Pump Controller Always On
P1286 Accelerator Pedal Position Sensor Supply Voltage Too High
P1287 Fuel Injection Pump Controller Supply Voltage Low
P1288 Intake Manifold Short Runner Solenoid Circuit Open Or Shorted
P1289 Manifold Tune Valve Solenoid Circuit Open Or Shorted
P1290 CNG Fuel Pressure Too High
P1291 No Temp Rise Seen From Fuel Heaters
P1292 CNG Pressure Sensor Voltage Too High
P1293 CNG Pressure Sensor Voltage Too Low
P1294 Target Idle Not Reached
P1295 Loss Of 5 Volts To TP Sensor
P1296 Loss Of 5 Volts To MAP Sensor
P1297 No Change In MAP From Start To Run
P1298 Lean Operation At Wide Open Throttle
P1299 Vacuum Leak Found (IAC Fully Seated)
P1388 Auto Shutdown (ASD) Relay Control Circuit Open Or Shorted
P1389 No Auto Shutdown (ASD) Relay Output Voltage At PCM
P1390 Timing Belt Skipped One Tooth Or More
P1391 Intermittent Loss of CMP Or CKP
P1398 PCM Is Unable To Learn The Crankshaft Position Sensor's Signal
P1399 Wait To Start Lamp Circuit Open Or Shorted
P1403 Loss Of 5 Volts To EGR Sensor
P1475 Auxiliary 5 Volt Output Too High
P1476 Too Little Secondary Air
P1477 Too Much Secondary Air
P1478 Battery Temp Sensor Voltage Out Of Limit
P1479 Transmission Fan Relay Circuit Open Or Shorted
P1480 PCV Solenoid Valve Open Or Shorted
P1481 EATX RPM Pulse Generator Signal For Misfire Detection
P1482 Catalyst Temperature Sensor Circuit Shorted Low
P1483 Catalyst Temperature Sensor Circuit Shorted High
P1484 Catalytic Converter Overheat Detected
P1485 Air Injection Solenoid Circuit Open Or Shorted
P1486 Evap Leak Monitor Pinched Hose
P1487 Hi Speed Rad Fan CTRL Relay Circuit Open Or Shorted
P1488 Auxiliary 5 Volt Supply Output Too Low
P1489 High Speed Fan CTRL Relay Circuit Open Or Shorted
P1490 Low Speed Fan CTRL Relay Circuit Open Or Shorted
P1491 Radiator Fan Control Relay Circuit Open Or Shorted
P1492 Battery Temperature Sensor Voltage Too High
P1493 Battery Temperature Sensor Voltage Too Low
P1494 Leak Detection Pump Switch Or Mechanical Fault
P1495 Leak Detection Pump Solenoid Circuit Open Or Shorted
P1496 5 Volt Supply Output Too Low
P1498 High Speed Rad Fan Ground CTRL Rly Circuit
P1499 Open Or Shorted Condition Detected In The Hydraulic Cooling Fan Solenoid Control
P1594 Charging System Voltage Too High
P1595 Speed Control Solenoid Circuit Open Or Shorted
P1596 Speed Control Switch Always High
P1597 Speed Control Switch Always Low
P1598 A/C Pressure Sensor Voltage Too High
P1599 A/C Pressure Sensor Voltage Too Low
P1602 PCM Not Programmed
P1680 Clutch Released Switch Circuit Open Or Shorted
P1681 No Instrument Panel Cluster CCD J1850 Messages Received
P1682 Charging System Voltage Too Low
P1683 Speed Control Power Relay Or Speed Control 12 Volt Driver Circuit Open Or Shorted
P1684 Battery Disconnected Within Last 50 Starts
P1685 Skim Invalid Key
P1686 No SKIM Bus Message Received
P1687 No Cluster Bus Message
P1688 Internal Fuel Injection Pump Controller Failure
P1689 No Communication Between ECM & Injection Pump Module
P1690 Fuel Injection Pump CKP Sensor Does Not Agree With ECM CKP Sensor
P1691 Fuel Injection Pump Controller Calibration Failure
P1693 DTC Detected In ECM Or PCM
P1694 No CCD Messages Received From ECM
P1695 No CCD J1850 Message From BCM
P1696 PCM Failure EEPROM Write Denied
P1697 PCM Failure SRI Mile Not Stored
P1698 No CCD Messages Received From PCM
P1699 No CCD J1850 Messages Received From The Climate Control Module (CCM)
P1719 Skip Shift Solenoid Circuit Open Or Shorted
P1740 TCC Or OD Solenoid Performance
P1756 Governor Pressure Not Equal To Target At 15-20 PSI
P1757 Governor Pressure Above 3 PSI When Request Is 0 PSI
P1762 Governor Pressure Sensor Offset Improper Voltage
P1763 Governor Pressure Sensor Voltage Too High
P1764 Governor Pressure Sensor Voltage Too Low
P1765 Trans 12 Volt Supply Relay Control Circuit Open Or Shorted
P1830 Open Or Shorted Condition Detected In The Clutch Pedal Switch Override Relay Control
P1899 Park Neutral Position Switch Stuck In Park Or In Gear"""
    const val HONDA_0 = """P1106 BARO Circuit Range Performance Malfunction
P1107 BARO Circuit Low Input
P1108 BARO Circuit High Input
P1121 Throttle Position Lower Than Expected
P1122 Throttle Position Higher Than Expected
P1128 MAP Lower Than Expected
P1129 MAP Higher Than Expected
P1162 HO2S11 Circuit Fault Bank 1 Sensor 1
P1163 HO2S11 Slow Response Bank 1 Sensor 1
P1164 HO2S11 Circuit Fault Bank 1 Sensor 1
P1165 HO2S11 Slow Response Bank 1 Sensor 1
P1166 HO2S11 Heater Circuit Fault Bank 1 Sensor 1
P1167 HO2S11 Heater Circuit VS+ Fault Bank 1 Sensor 1
P1168 HO2S11 Label Circuit Low Voltage Fault Bank 1 Sensor 1
P1169 HO2S11 Label Circuit High Voltage Fault Bank 1 Sensor 1
P1201 Cylinder 1 Misfire
P1202 Cylinder 2 Misfire
P1203 Cylinder 3 Misfire
P1204 Cylinder 4 Misfire
P1205 Cylinder 5 Misfire
P1206 Cylinder 6 Misfire
P1241 Throttle Vent Control Motor Circuit 1 Malfunction
P1242 Throttle Vent Control Motor Circuit 2 Malfunction
P1243 Throttle Position Insufficient
P1244 Closed Throttle Position Insufficient
P1246 Accelerator Position Sensor 1 Circuit Malfunction
P1247 Accelerator Position Sensor 2 Circuit Malfunction
P1248 Accelerator Position Sensors 1 & 2 Improper Correlation
P1253 VTEC System Circuit Fault
P1259 VTEC System Malfunction Rear Bank 1
P1279 VTEC System Malfunction Front Bank 2
P1297 ELD Circuit Low Input
P1298 Electrical Load Detector Circuit High Voltage
P1300 Random Misfire
P1301 Cylinder 1 Misfire
P1302 Cylinder 2 Misfire
P1303 Cylinder 3 Misfire
P1304 Cylinder 4 Misfire
P1305 Cylinder 5 Misfire
P1306 Cylinder 6 Misfire
P1316 Spark Plug Voltage Detection Circuit Malfunction Front Bank
P1317 Spark Plug Voltage Detection Circuit Malfunction Rear Bank
P1318 Spark Plug Voltage Detection Module Reset Circuit Malfunction Front Bank
P1319 Spark Plug Voltage Detection Module Reset Circuit Malfunction Rear Bank
P1324 Knock Sensor Power Source Circuit Low Voltage
P1336 CKP Sensor B Range Performance
P1337 CKP Sensor B Low Input
P1359 CKP TDC Sensor Circuit Connector Disconnection
P1361 TDC Sensor Intermittent Interruption
P1362 TDC1 Sensor No Signal
P1366 TDC2 Sensor Intermittent
P1367 TDC2 Sensor No Signal
P1381 CYP Sensor A Intermittent Interruption
P1382 CYP Sensor A No Signal
P1386 CYP Sensor B Intermittent Interruption
P1387 CYP Sensor B No Signal
P1456 Evaporative Emission Control System Leak Detected Fuel Tank System
P1457 Evaporative Emission Control System Leak Detected Control Canister System
P1459 EVAP Purge Flow Switch Malfunction
P1491 EGR Valve Lift Insufficient Detected
P1498 EGR Valve Lift Sensor High Voltage
P1508 IAC Valve Circuit Failure
P1519 IAC Valve Circuit Failure
P1607 ECM Internal Circuit Failure A
P1608 ECM Internal Circuit Failure B
P1655 TMA or TMB Signal Line Fault
P1656 Automatic Transmission System Malfunction
P1660 A/T FI Data Line Failure
P1671 A/T FI Data Line No Signal
P1672 A/T FI Data Line Failure
P1676 Traction Control System FI Data Line No Signal
P1677 Traction Control System FI Data Line Failure
P1678 FPTDR Signal Line Failure
P1681 A/T FI Signal A Low Input
P1682 A/T FI Signal A High Input
P1686 A/T FI Signal B Low Input
P1687 A/T FI Signal B High Input
P1690 Traction Control System STB Line Failure
P1696 Traction Control Fuel Cut Signal Low Input
P1697 Traction Control Fuel Cut Signal High Input
P1705 TCM A/T Gear Position Switch Circuit Shorted
P1706 TCM A/T Gear Position Switch Circuit Open
P1709 Automatic Transmission System Malfunction
P1738 Automatic Transmission System Malfunction
P1739 Automatic Transmission System Malfunction
P1753 TCM A/T Lockup Solenoid Valve A Fault
P1758 TCM A/T Lockup Solenoid Valve B Fault
P1768 Automatic Transmission System Malfunction
P1773 Automatic Transmission System Malfunction
P1788 Automatic Transmission System Malfunction
P1790 TCM A/T TP Sensor Circuit Fault
P1791 TCM A/T Vehicle Speed Sensor Circuit Fault
P1792 TCM A/T ECT Sensor Circuit Fault
P1793 Automatic Transmission System Malfunction
P1795 Automatic Transmission System Malfunction"""
    const val SUBARU_0 = """P1086 Tumble Generator Valve #2 LH Position Sensor Circuit Low Input
P1087 Tumble Generator Valve #2 LH Position Sensor Circuit High Input
P1088 Tumble Generator Valve #1 RH Position Sensor Circuit Low Input
P1089 Tumble Generator Valve #1 RH Position Sensor Circuit High Input
P1090 Tumble Generator Valve #1 RH Malfunction Stuck Open
P1091 Tumble Generator Valve #1 RH Malfunction Stuck Close
P1092 Tumble Generator Valve #2 LH Malfunction Stuck Open
P1093 Tumble Generator Valve #2 LH Malfunction Stuck Close
P1094 Tumble Generator Valve Circuit #1 Open Circuit
P1095 Tumble Generator Valve Circuit #1 Over Current
P1096 Tumble Generator Valve Circuit #2 Open Circuit
P1097 Tumble Generator Valve Circuit #2 Over Current
P1100 Starter Switch Circuit Malfunction
P1101 Neutral Position Switch Circuit Malfunction M/T
P1102 Pressure Sources Solenoid Valve Circuit Malfunction
P1103 Pressure Sources Switching Solenoid Valve Circuit
P1104 Engine Torque Control Signal Circuit Malfunction
P1106 Engine Torque Control Signal 2 Circuit Malfunction
P1107 AIR System Diagnosis Solenoid Circuit Fault
P1110 Atmospheric Pressure Sensor Low Input
P1111 Atmospheric Pressure Sensor High Input
P1112 Atmospheric Pressure Sensor Range Performance Problem
P1115 Engine Torque Control Cut Signal Circuit High Input
P1116 Engine Torque Control Cut Signal Circuit Low Input
P1120 Starter Switch High Input
P1121 Neutral Position Switch Circuit Low Input AT Vehicles
P1122 Pressure Sources Switching Valve Circuit High Input
P1124 TCS Signal Circuit High Input
P1130 Front Oxygen Sensor Circuit Malfunction Open Circuit
P1131 Front Oxygen Sensor Circuit Malfunction Short Circuit
P1134 Front Oxygen AF Sensor Microcomputer Problem
P1137 Front Oxygen AF Sensor Circuit Range Performance Problem
P1139 Front Oxygen AF Sensor #1 Heater Circuit Performance Range Problem
P1141 Mass Air Flow Sensor Circuit High Input
P1142 Mass Air Flow Sensor Circuit Low Input
P1143 Pressure Sensor Circuit Low Input
P1144 Pressure Sensor Circuit High Input
P1146 Pressure Sensor Circuit Range Performance Problem High Input
P1150 Front Oxygen Sensor Heater Circuit High Input
P1151 Rear Oxygen Sensor Heater Circuit High Input
P1230 Fuel Pump Control Unit Malfunction
P1244 Wastegate Control Solenoid Valve Malfunction Low Input
P1245 Wastegate Control Solenoid Valve Malfunction Fail Safe
P1301 Fire Due To Increased Exhaust Temperature
P1312 Exhaust Temperature Sensor Malfunction
P1325 Knock Sensor Circuit Low Input
P1400 Fuel Tank Pressure Control Solenoid Low Input
P1401 Fuel Tank Pressure Control System Performance
P1402 Fuel Level Pressure Sensor Circuit Fault
P1420 Fuel Tank Pressure Control Solenoid High Input
P1421 Exhaust Gas Recirculation Circuit High Input
P1422 EVAP Purge Control Solenoid Valve Circuit High Input
P1423 EVAP Vent Control High Input
P1440 Fuel Tank Pressure Control System Low Input
P1441 Fuel Tank Pressure Control System High Input
P1442 Fuel Level Sensor Circuit Range Performance
P1443 EVAP Control System Vent Control Function Problem
P1480 Cooling Fan Relay 1 Circuit High Input
P1500 Radiator Fan Relay 1 Circuit Malfunction
P1501 Idle Control System Malfunction Fail Safe
P1502 Radiator Fan Function Problem
P1507 Idle Control System Malfunction Fail Safe
P1510 Idle Air Control Solenoid Signal 1 Circuit Low Input
P1511 Idle Air Control Solenoid Signal 1 Circuit High Input
P1512 Idle Air Control Solenoid Signal 2 Circuit Low Input
P1513 Idle Air Control Solenoid Signal 2 Circuit High Input
P1514 Idle Air Control Solenoid Signal 3 Circuit Low Input
P1515 Idle Air Control Solenoid Signal 3 Circuit High Input
P1516 Idle Air Control Solenoid Signal 4 Circuit Low Input
P1517 Idle Air Control Solenoid Signal 4 Circuit High Input
P1518 Starter Switch Circuit Low Input
P1520 Radiator Fan Relay 1 Circuit High Input
P1540 Vehicle Speed Sensor Malfunction
P1544 High Exhaust Temperature Detected
P1560 Back-Up Voltage Circuit Malfunction
P1590 Neutral Position Switch Circuit High Input
P1591 Neutral Position Switch Circuit Low Input
P1592 Neutral Position Switch Circuit MT Model
P1594 Automatic Transmission Diagnosis Input Signal Circuit Malfunction
P1595 Automatic Transmission Diagnosis Input Signal Circuit Low Input
P1596 Automatic Transmission Diagnosis Input Signal Circuit High Input
P1698 Engine Torque Control Cut Signal Circuit Low Input
P1699 Engine Torque Control Cut Signal Circuit High Input
P1700 Throttle Position Sensor Circuit Malfunction AT
P1701 Cruise Control Set Signal Circuit Malfunction AT
P1702 Auto Trans Diagnosis Input Signal Circuit
P1703 Low Clutch Timing Control Solenoid Valve Circuit Malfunction
P1704 2-4 Brake Timing Solenoid Valve Circuit Malfunction
P1705 2-4 Brake Pressure Solenoid Valve Solenoid D Circuit
P1711 Engine Torque Control Signal 1 Circuit Malfunction
P1712 Engine Torque Control Signal 2 Circuit Malfunction
P1722 Auto Trans Diagnosis Input Signal High Input
P1742 Auto Trans Diagnosis Input Signal Malfunction"""
    const val HK_0 = """P1102 HO2S11 Heater Circuit High Voltage
P1105 HO2S12 Heater Circuit High Voltage
P1115 H02S12 Heater Circuit Low Voltage
P1117 HO2S12 Heater Circuit Low Voltage
P1123 Long Term Fuel Trim Adaptive Air System Low
P1124 Long Term Fuel Trim Adaptive Air System High
P1127 Long Term Fuel Trim Multiplicative Air System Low
P1128 Long Term Fuel Trim Multiplicative Air System High
P1140 Load Calculation Cross Check
P1170 HO2S11 Circuit Voltage Stuck At Mid-Range
P1195 EGR Boost Or Pressure Sensor Circuit Fault
P1196 Ignition Switch Start Circuit Fault
P1213 Fuel Injector 1 Circuit High Voltage
P1214 Fuel Injector 2 Circuit High Voltage
P1215 Fuel Injector 3 Circuit High Voltage
P1216 Fuel Injector 4 Circuit High Voltage
P1225 Fuel Injector 1 Circuit Low Voltage
P1226 Fuel Injector 2 Circuit Low Voltage
P1227 Fuel Injector 3 Circuit Low Voltage
P1228 Fuel Injector 4 Circuit Low Voltage
P1250 Pressure Regulator Control Solenoid Valve Open Or Short
P1252 Pressure Regulator Control Solenoid Valve No. 2 Circuit Malfunction
P1307 Chassis Acceleration Sensor Signal Malfunction
P1308 Chassis Acceleration Sensor Signal Low
P1309 Chassis Acceleration Sensor Signal High
P1345 No SGC Signal 1.6L
P1386 Knock Sensor Control Zero Test
P1401 EGR Control Solenoid Circuit Signal Low
P1402 EGR Control Solenoid Circuit Signal High
P1410 EVAP Purge Control Solenoid Circuit High Voltage
P1412 EGR Differential Pressure Sensor Signal Low
P1413 EGR Differential Pressure Sensor Signal High
P1425 EVAP Purge Control Solenoid Circuit Low Voltage
P1449 Canister Drain Cut Valve Open Or Short 1.8L
P1450 Excessive Vacuum Leak
P1455 Fuel Tank Sending Unit Open Or Short 1.8L
P1457 Purge Solenoid Valve Low System Malfunction
P1458 A/C Compressor Clutch Signal Fault
P1485 EGR Vent Control Solenoid Circuit Fault
P1486 EGR Vacuum Control Solenoid Circuit Fault
P1487 EGR Boost Sensor Solenoid Circuit Fault
P1496 EGR Stepper Motor Malfunction Circuit 1 1.8L
P1497 EGR Stepper Motor Malfunction Circuit 2 1.8L
P1498 EGR Stepper Motor Malfunction Circuit 3 1.8L
P1499 EGR Stepper Motor Malfunction Circuit 4 1.8L
P1500 No Vehicle Speed Signal to TCM
P1505 Idle Air Control Valve Opening Coil Voltage Low
P1506 Idle Air Control Valve Opening Coil Voltage High
P1507 Idle Air Control Valve Closing Coil Voltage Low
P1508 Idle Air Control Valve Closing Coil Voltage High
P1510 Idle Air Control Valve Closing Coil High Voltage
P1513 Idle Air Control Valve Closing Coil Low Voltage
P1515 A/T To M/T Codification
P1523 VICS Solenoid Valve
P1552 Idle Air Control Valve Opening Coil Low Voltage
P1553 Idle Air Control Valve Opening Coil High Voltage
P1586 A/T To M/T Codification
P1606 Chassis Accelerator Sensor Signal Circuit Fault
P1608 PCM Malfunction
P1611 MIL Request Circuit Voltage Low
P1614 MIL Request Circuit Voltage High
P1616 Chassis Accelerator Sensor Signal Low Voltage
P1617 Chassis Accelerator Sensor Signal High Voltage
P1624 TCM To PCM MIL Request Signal Circuit Fault
P1631 Alternator T Open Or No Power Output 1.8L
P1632 Battery Voltage Detection Circuit for Alternator Regulator 1.8L
P1633 Battery Overcharge
P1634 Alternator B Open 1.8L
P1655 Unused Power Stage 'B'
P1660 Power Stage Group 'B'
P1665 Power Stage Group 'A'
P1693 MIL Circuit Malfunction
P1743 Torque Converter Clutch Solenoid Valve Open Or Short
P1794 Battery Or Circuit Failure
P1795 4WD Switch Signal Malfunction
P1797 Clutch Pedal Switch MT Or P/N Switch Circuit Fault"""
    const val NISSAN_0 = """P1105 MAP BARO Pressure Switch Solenoid Valve
P1110 Intake Valve Timing Control Solenoid
P1120 Secondary Throttle Position Sensor Circuit Fault
P1125 Tandem Throttle Position Sensor Circuit Fault
P1126 Thermostat Function
P1130 Swirl Control Valve Control Solenoid Valve
P1135 Intake Valve Timing Control Circuit Bank 2
P1140 Intake Valve Timing Control Position Sensor Bank 1
P1145 Intake Valve Timing Control Position Sensor Bank 2
P1148 Closed Loop Control Bank 1
P1165 Swirl Control Valve Control Vacuum Switch
P1168 Closed Loop Control Bank 2
P1210 Traction Control System Signal Fault
P1211 ABS TCS Control Unit
P1212 ABS TCS Communication Line
P1217 Engine Over Temperature Overheat
P1220 Fuel Pump Control Signal Fault
P1320 Ignition Signal
P1335 Crankshaft Position Sensor REF
P1336 Crankshaft Position Sensor CKPS
P1400 EGRC Solenoid Valve
P1401 EGR Temperature Sensor
P1402 EGR System
P1440 EVAP Control System Small Leak
P1441 Vacuum Cut Valve Bypass Valve
P1443 EVAP Canister Control Vacuum Switch Circuit Fault
P1444 Canister Purge Volume Control Solenoid Valve
P1445 EVAP Canister Purge Volume Control Valve
P1446 EVAP Canister Vent Control Valve Closed
P1447 EVAP Control System Purge Flow Monitoring
P1448 EVAP Canister Vent Control Valve Open
P1464 Fuel Level Sensor Circuit Ground Signal
P1490 Vacuum Cut Valve Bypass Valve Circuit
P1491 Vacuum Cut Valve Bypass Valve
P1492 EVAP Canister Purge Control Solenoid Valve Circuit
P1493 EVAP Canister Purge Control Valve Solenoid Valve
P1550 TCC Solenoid Valve
P1605 AT Diagnostic Communication Line
P1701 Fuel Trim
P1705 Throttle Position Sensor Circuit AT
P1706 Park Neutral Position PNP Switch
P1760 Overrun Clutch Solenoid Valve Circuit
P1780 Transmission Control Switch Circuit Overdrive Off Switch Not Cycled During The Self Test
P1781 Transmission 4x4 Low Switch Out Of Range Fault
P1783 Transmission Fluid Temperature High Input
P1788 Pressure Control Solenoid B Circuit Open
P1789 Pressure Control Solenoid B Circuit Shorted
P1790 TP Mechanical Circuit
P1791 TP Electric Circuit
P1792 Barometer Pressure Circuit
P1793 Intake Air Volume Circuit
P1794 Powertrain Control Module Battery Direct Power Circuit
P1795 Idle Switch Circuit
P1796 Kick Down Switch Circuit
P1797 P/N Switch Open Or Short Circuit
P1798 Coolant Temperature Circuit
P1799 Hold Switch Circuit
P1900 Turbine Speed Sensor Circuit Intermittent
P1901 Torque Converter Clutch Circuit Intermittent"""
}
