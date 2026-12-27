package si.whitesmoke.obd.obd.dtc

// USTVARJENO samodejno – ne urejaj ročno. Pomeni kod napak: zbirka Wal33D/dtc-database (licenca MIT, © 2024 Waleed Judah,
// glej NOTICE); Toyota / Lexus dopolnjena z lastnimi kratkimi opisi po javno dostopni servisni dokumentaciji.

internal object DtcData2 {
    const val GM_0 = """P1031 HO2S Heater Current Monitor Control Circuit Sensors 1
P1032 HO2S Heater Warm Up Control Circuit Sensors 1
P1105 Secondary Vacuum Sensor Circuit
P1106 MAP Sensor Circuit Intermittent High Voltage
P1107 MAP Sensor Circuit Intermittent Low Voltage
P1108 BARO To MAP Sensor Circuit Comparison Too High
P1109 Secondary Port Throttle System
P1111 Intake Air Temperature (IAT) Sensor Circuit Intermittent High Voltage
P1112 Intake Air Temperature (IAT) Sensor Circuit Intermittent Low Voltage
P1113 Intake Resonance Switchover Valve Circuit
P1114 Engine Coolant Temperature (ECT) Sensor Circuit Intermittent Low Voltage
P1115 Engine Coolant Temperature (ECT) Sensor Circuit Intermittent High Voltage
P1116 ECT Signal Unstable Or Intermittent
P1117 Engine Coolant Temp Signal Out Of Range Low
P1118 Engine Coolant Temp Signal Out Of Range High
P1119 ECT Signal Out Of Range With TFT Sensor
P1120 Throttle Position (TP) Sensor 1 Circuit
P1121 TP Sensor Circuit Intermittent High Voltage
P1122 TP Sensor Circuit Intermittent Low Voltage
P1125 Accelerator Pedal Position (APP) System
P1130 HO2S Circuit Low Variance Bank 1 Sensor 1
P1131 HO2S Circuit Low Variance Bank 1 Sensor 2
P1132 H02S Circuit Low Variance Bank 2 Sensor 1
P1133 HO2S Insufficient Switching
P1134 HO2S Transition Time Ratio
P1135 HO2S Lean Average Bank 1 Sensor 1
P1136 HO2S Rich Average Bank 1 Sensor 1
P1137 HO2S Bank 1 Sensor 2 Lean Or Low Voltage
P1138 HO2S Bank 1 Sensor 2 Rich Or High Voltage
P1139 HO2S Insufficient Switching Bank 1 Sensor 2
P1140 HO2S Transition Time Ratio Bank 1 Sensor 2
P1141 HO2S Bank 1 Sensor 2 Average Voltage Level
P1143 HO2S Bank 1 Sensor 3 Lean Or Low Voltage
P1144 HO2S Bank 1 Sensor 3 Rich Or High Voltage
P1145 HO2S Cross Counts Bank 1 Sensor 3
P1153 HO2S Insufficient Switching
P1154 HO2S Transition Time Ratio
P1155 HO2S Lean Average Bank 2 Sensor 1
P1156 HO2S Rich Average Bank 2 Sensor 1
P1157 HO2S Bank 2 Sensor 2 Lean System Or Low Voltage
P1158 HO2S Bank 2 Sensor 2 Rich Or High Voltage
P1159 HO2S Cross Counts Bank 2 Sensor 2
P1161 HO2S Heater Power Stage Circuit Bank 2 Sensor 2
P1163 HO2S Bank 2 Sensor 3 Lean System Or Low Voltage
P1164 HO2S Bank 2 Sensor 3 Rich Or High Voltage
P1165 HO2S Cross Counts Bank 2 Sensor 2
P1170 Bank To Bank Fuel Trim Offset
P1171 Fuel System Lean During Acceleration
P1185 Engine Oil Temperature Circuit
P1186 EOT Circuit Performance
P1187 EOT Sensor Circuit Low Voltage
P1188 EOT Sensor Circuit High Voltage
P1189 Engine Oil Pressure Switch Circuit
P1190 Engine Vacuum Leak
P1191 Intake Air Duct Air Leak
P1200 Injector Control Circuit
P1201 Alternative Fuel Gas Mass Sensor Circuit Range Performance
P1202 Alternative Fuel Gas Mass Sensor Circuit Low Frequency
P1203 Alternative Fuel Gas Mass Sensor Circuit High Frequency
P1211 Mass Air Flow Circuit Intermittent High
P1212 Mass Air Flow Circuit Intermittent Low
P1214 Injection Pump Timing Offset
P1215 Ground Fault Detection Indicated
P1216 Fuel Solenoid Response Time Too Short
P1217 Fuel Solenoid Response Time Too Long
P1218 Injection Pump Calibration Circuit
P1219 Throttle Position Sensor Reference Voltage
P1220 Throttle Position (TP) Sensor 2 Circuit
P1221 Throttle Position (TP) Sensor 1 2 Correlation
P1222 Injector Control Circuit Intermittent
P1225 Injector Circuit Cylinder 2 Intermittent
P1228 Injector Circuit Cylinder 3 Intermittent
P1231 Injector Circuit Cylinder 4 Intermittent
P1234 Injector Circuit Cylinder 5 Intermittent
P1237 Injector Circuit Cylinder 6 Intermittent
P1240 Injector Circuit Cylinder 7 Intermittent
P1243 Injector Circuit Cylinder 8 Intermittent
P1245 Intake Plenum Switchover Valve
P1250 Early Fuel Evaporation Heater Circuit
P1257 Supercharger System Overboost
P1258 Engine Coolant Overtemperature Protection Mode Active
P1260 Last Test Failed SCC Or Theft Detected Vehicle Immobilized
P1270 Accelerator Pedal Position Sensor A/D Converter Error
P1271 APP Sensor 1 2 Performance
P1272 Accelerator Pedal Position Sensor 2
P1273 Accelerator Pedal Position Sensor 1
P1274 Injectors Wired Incorrectly
P1275 Accelerator Pedal Position (APP) Sensor 1 Circuit
P1276 Accelerator Pedal Position (APP) Sensor 1 Performance
P1277 Accelerator Pedal Position Sensor 1 Circuit Low Voltage
P1278 Accelerator Pedal Position Sensor 1 Circuit High Voltage
P1280 Accelerator Pedal Position (APP) Sensor 2 Circuit
P1281 Accelerator Pedal Position (APP) Sensor 2 Performance
P1282 Accelerator Pedal Position Sensor 2 Circuit Low Voltage
P1283 Accelerator Pedal Position Sensor 2 Circuit High Voltage
P1285 Accelerator Pedal Position (APP) Sensor 3 Circuit
P1286 Accelerator Pedal Position (APP) Sensor 3 Performance
P1287 Accelerator Pedal Position Sensor 3 Circuit Low Voltage
P1288 Accelerator Pedal Position Sensor 3 Circuit High Voltage
P1300 Ignitor Circuit
P1305 Ignition Coil 2 Primary Feedback Circuit
P1310 Ignition Coil 3 Primary Feedback Circuit
P1315 Ignition Coil 4 Primary Feedback Circuit
P1320 IC Module 4X Ref Circuit Intermittent No Pulses
P1321 Electronic Ignition System Fault Line
P1322 EI System Or Ignition Control Missing
P1323 24X Reference Circuit Low Frequency
P1324 Crank RPM Too Low
P1335 CKP Circuit
P1336 Crankshaft Position (CKP) System Variation Not Learned
P1345 CKP/CMP Correlation
P1346 Intake Camshaft Position (CMP) Sensor System Performance
P1349 Intake Camshaft Position System
P1350 Ignition Control System
P1351 IC Circuit High Voltage
P1352 IC Output High Pulse Detected When Grounded Cyl 2
P1353 IC Output High Pulse Detected When Grounded Cyl 3
P1354 IC Output High Pulse Detected When Grounded Cyl 4
P1355 IC Output High Pulse Detected When Grounded Cyl 5
P1356 IC Output High Pulse Detected When Grounded Cyl 6
P1357 IC Output High Pulse Detected When Grounded Cyl 7
P1358 IC Output High Pulse Detected When Grounded Cyl 8
P1359 Ignition Control Circuit Group A
P1360 Ignition Control Circuit Group B
P1361 IC Circuit Low Voltage
P1362 IC Cylinder 2 Not Toggling After Enable
P1363 IC Cylinder 3 Not Toggling After Enable
P1364 IC Cylinder 4 Not Toggling After Enable
P1365 IC Cylinder 5 Not Toggling After Enable
P1366 IC Cylinder 6 Not Toggling After Enable
P1367 IC Cylinder 7 Not Toggling After Enable
P1368 IC Cylinder 8 Not Toggling After Enable
P1370 IC Module 4X Reference Circuit Too Many Pulses
P1371 DI Low Resolution Circuit
P1372 Crankshaft Position Sensor Circuit Performance
P1374 3X Reference Circuit
P1375 24X Reference Circuit High Voltage
P1376 Ignition Ground Circuit
P1377 IC Module CAM Pulse To 4X Reference Pulse Comparison
P1380 Misfire Detected Rough Road Data Not Available
P1381 Misfire Detected No Communication with Brake Control Module
P1390 Wheel Speed Sensor 1 G-Sensor Circuit
P1391 Wheel Speed Sensor 1 G-Sensor Circuit Performance
P1392 Wheel Speed Sensor 1 G-Sensor Circuit Low Voltage
P1393 Wheel Speed Sensor 1 G-Sensor Circuit High Voltage
P1394 Wheel Speed Sensor 1 G-Sensor Circuit Intermittent
P1395 Wheel Speed Sensor 2 G-Sensor Circuit
P1396 Wheel Speed Sensor 2 G-Sensor Circuit Performance
P1397 Wheel Speed Sensor 2 G-Sensor Circuit Low Voltage
P1398 Wheel Speed Sensor 2 G-Sensor Circuit High Voltage
P1399 Wheel Speed Sensor 2 G-Sensor Circuit Intermittent
P1403 Exhaust Gas Recirculation System Valve 1
P1404 Exhaust Gas Recirculation System Valve 2
P1405 Exhaust Gas Recirculation System Valve 3
P1406 EGR Valve Pintle Position Circuit
P1407 EGR Air Intrusion In Exhaust Supply To EGR Valve
P1408 Intake Manifold Pressure Sensor Circuit
P1409 EGR Vacuum System Leak
P1410 Fuel Tank Pressure System
P1415 Secondary Air Injection (AIR) System
P1416 AIR System Bank 1
P1418 Secondary Air Injection System Relay A Control Circuit High
P1420 Intake Air Low Pressure Switch Circuit Low Voltage
P1421 Intake Air Low Pressure Switch Circuit High Voltage
P1423 Intake Air High Pressure Switch Circuit High Voltage
P1431 Fuel Level Sensor 2 Performance
P1432 Fuel Level Sensor 2 Circuit Low Voltage
P1433 Fuel Level Sensor 2 Circuit High Voltage
P1441 Evaporative Emission (EVAP) System Flow During Non-Purge
P1442 EVAP Vacuum Switch High Voltage During Ignition On
P1450 Barometric Pressure Sensor Circuit
P1451 Barometric Pressure Sensor Performance
P1460 Cooling Fan Control System
P1480 Cooling Fan 1 Control Circuit High
P1483 Engine Cooling System Performance
P1500 Starter Signal Circuit
P1501 Vehicle Speed Sensor Circuit Intermittent
P1502 Theft Deterrent System No Password Received
P1503 Theft Deterrent System Password Incorrect
P1504 Vehicle Speed Output Circuit
P1508 IAC System Low RPM
P1509 IAC System High RPM
P1510 Back UP Power Supply
P1511 Throttle Control System Backup System Performance
P1514 Throttle Body Performance
P1515 Control Module Throttle Actuator Position Performance
P1516 Throttle Actuator Control (TAC) Module Throttle Actuator Position Performance
P1517 Throttle Actuator Control (TAC) Module Performance
P1518 Throttle Actuator Control (TAC) Module Serial Data Circuit
P1519 Electronic Throttle Module Low Volts Communication Disable
P1520 Gear Indicator System
P1521 Transmission Engaged At High Throttle Angle
P1522 Park Neutral To Drive Reverse At High RPM
P1523 Electronic Throttle Control Throttle Return
P1524 TP Sensor Learned CI Throttle Angle Out Of Range
P1525 Throttle Body Service Required
P1526 TP Sensor Learn Not Complete
P1527 Transmission Range Pressure Switch Comparison
P1528 Governor
P1529 Heated Windshield Request Problem
P1530 Ignition Timing Adjustment Switch Circuit
P1531 A/C Low Side Temperature Sensor Fault
P1532 A/C Evaporator Temperature Sensor Circuit Low Voltage
P1533 A/C Evaporator Temperature Sensor Circuit High Voltage
P1534 A/C High Side Temperature Sensor Low Voltage
P1535 A/C High Side Temperature Sensor Circuit
P1536 A/C System ECT Overtemperature
P1537 A/C Request Circuit Low Voltage
P1538 A/C Request Circuit High Voltage
P1539 Air Conditioning (A/C) Clutch Feedback Circuit High Voltage
P1540 A/C System High Pressure
P1541 A/C High Side Over Temperature
P1542 A/C System High Pressure High Temperature
P1543 A/C System Performance
P1544 A/C Refrigerant Condition Very Low
P1545 A/C Clutch Relay Control Circuit
P1546 Air Conditioning (A/C) Clutch Feedback Circuit Low Voltage
P1547 A/C System Performance Degraded
P1548 A/C Recirculation Circuit
P1554 Cruise Engaged Circuit High Voltage
P1555 Electronic Variable Orifice Output
P1558 Cruise Control Servo Indicates Low
P1559 Cruise Control Power Management Mode
P1560 Cruise Control System Transaxle Not In Drive
P1561 Cruise Vent Solenoid
P1562 Cruise Vacuum Solenoid
P1563 Cruise Vehicle Speed Set Speed Difference Too High
P1564 Cruise Control System Vehicle Accel Too High
P1565 Cruise Servo Position Sensor
P1566 Cruise Control System Engine RPM Too High
P1567 Cruise Control System Active Braking Control Active
P1568 Cruise Servo Stroke Greater Than Commanded In Cruise
P1569 Cruise Servo Stroke High While Not In Cruise
P1570 Cruise Control System Traction Control Active
P1571 TCS PWM Circuit No Frequency
P1572 ASR Active Circuit Low Too Long
P1573 PCM EBTCM Serial Data Circuit
P1574 Stoplamp Switch Circuit
P1575 Extended Travel Brake Switch Circuit
P1576 BBV Sensor Circuit High Voltage
P1577 BBV Sensor Circuit Low Voltage
P1578 BBV Sensor Circuit Low Vacuum
P1579 P/N To D/R At High Throttle Angle
P1580 Cruise Move Circuit Low Voltage
P1581 Cruise Move Circuit High Voltage
P1582 Cruise Direction Circuit Low Voltage
P1583 Cruise Direction Circuit High Volume
P1584 Cruise Control Disabled
P1585 Cruise Inhibit Control Circuit
P1586 Cruise Control Brake Switch 2 Circuit
P1587 Cruise Control Clutch Control Circuit Low
P1588 Cruise Control Clutch Control Circuit High
P1599 Engine Stall Or Near Stall Detected
P1600 PCM Battery
P1601 Serial Communication Problem With Device 1
P1602 Loss Of EBTCM Serial Data
P1603 Loss Of SDM Serial Data
P1604 Loss Of IPC Serial Data
P1605 Loss Of HVAX Serial Data
P1606 Serial Communication Problem With Device 6
P1607 Serial Communication Problem With Device 7
P1608 Serial Communication Problem With Device 8
P1609 Loss Of TCS Serial Data
P1610 Loss Of PZM Serial Data
P1611 Loss Of CVRTD Serial Data
P1612 Loss Of IPM Serial Data
P1613 Loss Of DIM Serial Data
P1614 Loss Of RIM Serial Data
P1615 Loss Of VTD Serial Data
P1617 Engine Oil Level Switch Circuit
P1619 Engine Oil Life Monitor Reset Circuit
P1620 Low Coolant Circuit
P1621 PCM Memory Performance
P1622 Cylinder Select
P1623 Transmission Temp Pull-Up Resistor
P1624 Customer Snapshot Data Available
P1625 PCM System Reset
P1626 Theft Deterrent Fuel Enable Signal Lost
P1627 A/D Performance
P1628 ECT Pull-Up Resistor
P1629 Theft Deterrent System Cranking Signal
P1630 Theft Deterrent Learn Mode Active
P1631 Theft Deterrent Start Enable Signal Not Correct
P1632 Theft Deterrent System Fuel Disabled
P1633 Ignition Supply Power Circuit Low Voltage
P1634 Ignition 1 Power Circuit Low Voltage
P1635 5 Volt Reference 1 Circuit
P1636 PCM Stack Overrun
P1637 Generator L-Terminal Circuit
P1638 Generator F-Terminal Circuit
P1639 5 Volt Reference 2 Circuit
P1640 Driver 1 Input High Voltage
P1641 FC Relay 1 Control Circuit
P1642 FC Relay 2 And 3 Control Circuit
P1643 Engine Speed Output Circuit
P1644 TP Output Circuit
P1645 EVAP Solenoid Output Circuit
P1646 Driver 1 Line 6
P1647 Driver 1 Line 7
P1650 Driver 2 Input High Voltage
P1651 Fan 1 Relay Control Circuit
P1652 Powertrain Induced Chassis Pitch Output Circuit
P1653 Oil Level Lamp Control Circuit
P1654 Service Throttle Soon Lamp Control Circuit
P1655 EVAP Purge Solenoid Control Circuit
P1656 Driver 2 Line 6
P1657 1 4 Upshift Solenoid Control Circuit
P1658 Starter Enable Relay Control Circuit
P1660 Cooling Fans Control Circuit
P1661 MIL Control Circuit
P1662 Cruise Control Inhibit Control Circuit
P1663 Oil Life Lamp Control Circuit
P1664 1 4 Upshift Lamp Control Circuit
P1665 Driver 3 Line 5
P1666 Driver 3 Line 6
P1667 Reverse Inhibit Solenoid Control Circuit
P1669 ABS Unit Expected
P1670 Driver 4
P1671 Driver 4 Line 1
P1672 Low Engine Oil Level Lamp Control Circuit
P1673 Engine Hot Lamp Control Circuit
P1674 Tachometer Control Circuit
P1675 EVAP Vent Solenoid Control Circuit
P1676 Driver 4 Line 6
P1677 Driver 4 Line 7
P1680 Driver 5
P1681 Driver 5 Line 1
P1682 Driver 5 Line 2
P1683 Driver 5 Line 3
P1684 Driver 5 Line 4
P1685 Driver 5 Line 5
P1686 Driver 5 Line 6
P1687 Driver 5 Line 7
P1689 Delivered Torque Circuit Fault
P1690 ECM Loop Overrun
P1691 Coolant Gage Circuit Low Voltage
P1692 Coolant Gage Circuit High Voltage
P1693 Tachometer Circuit Low Voltage
P1694 Tachometer Circuit High Voltage
P1695 Remote Keyless Entry Circuit Low
P1696 Remote Keyless Entry Voltage High
P1700 Transmission MIL Request
P1701 Transmission MIL Request Circuit
P1705 P/N Signal Output Circuit
P1740 Transmission Torque Reduction Request Circuit
P1743 TP Signal From ECM
P1760 ECM Supply Voltage Interrupted
P1779 Engine Torque Delivered To TCM Signal
P1780 Park Neutral Position (PNP) Switch Circuit Engine Torque Signal Circuit
P1790 Transmission Control Module Checksum
P1791 Transmission Control Module Loop
P1792 Transmission Control Module Reprogrammable Memory
P1793 Transmission Control Module Stack Overrun
P1795 CAN Bus Throttle Body Position
P1800 TCM Power Control Relay Circuit Open
P1801 Performance Selector Switch Failure
P1804 Ground Control Relay
P1810 TFP Valve Position Switch Circuit
P1811 Maximum Adapt And Long Shift
P1812 Transmission Over Temperature Condition
P1813 Torque Control
P1814 Torque Converter Overstressed
P1815 Transmission Range Switch Start In Wrong Range
P1816 TFP Valve Position Switch Park Neutral With Drive Ratio
P1817 TFP Valve Position Switch Reverse With Drive Ratio
P1818 TFP Valve Position Switch Drive Without Drive Ratio
P1819 Internal Mode Switch No Start Wrong Range
P1820 Internal Mode Switch Circuit A Low
P1822 Internal Mode Switch Circuit B High
P1823 Internal Mode Switch Circuit P Low
P1825 Internal Mode Switch Illegal Range
P1826 Internal Mode Switch Circuit C High
P1831 PC Solenoid Power Circuit Low Voltage
P1833 A/T Solenoids Power Circuit Low Voltage
P1835 Kick-Down Switch
P1836 Kick-Down Switch Failed Open
P1837 Kick-Down Switch Failed Short
P1842 1 2 Shift Solenoid Circuit Low Voltage
P1843 1 2 Shift Solenoid Circuit High Voltage
P1844 Torque Reduction Signal Circuit Desired By TCM
P1845 Transmission Gear Ratio Output Circuit
P1847 2 3 Shift Solenoid Circuit High Voltage
P1850 Brake Band Apply Solenoid Circuit
P1851 Brake Band Apply Solenoid Performance
P1852 Brake Band Apply Solenoid Low Voltage
P1853 Brake Band Apply Solenoid High Voltage
P1860 TCC PWM Solenoid Circuit Electrical
P1864 Torque Converter Clutch Circuit
P1868 Transmission Fluid Life
P1870 Transmission Component Slipping
P1871 Undefined Gear Ratio
P1873 TCC Stator Temp Switch Circuit Low
P1874 TCC Stator Temp Switch Circuit High
P1875 4WD Low Switch Circuit
P1884 TCC Enable Shift Light Circuit
P1886 Shift Timing Solenoid
P1887 TCC Release Switch Circuit
P1890 ECM Data Input Circuit
P1891 Throttle Position Sensor PWM Signal Low
P1892 Throttle Position Sensor PWM Signal High
P1893 Engine Torque Signal Low Voltage
P1894 Engine Torque Signal High Voltage
P1895 TCM To ECM Torque Reduction Circuit"""
    const val VAG_0 = """P1101 Oxygen Sensor Circuit Bank 1 Sensor 1 Voltage Too Low/Air Leak
P1102 Oxygen Sensor Heating Circuit Bank 1 Sensor 1 Voltage Too Low/Air Leak
P1103 Oxygen Sensor Heating Circuit Bank 1 Sensor 1 Short To B+
P1104 Oxygen Sensor Bank 1 Sensor 2 Voltage Too Low/Air Leak
P1105 Oxygen Sensor Heating Circuit Bank 1 Sensor 2 Short To B+
P1106 Oxygen Sensor Circuit Bank 2 Sensor 1 Voltage Too Low/Air Leak
P1107 Oxygen Sensor Heating Circuit Bank 2 Sensor 1 Short To B+
P1108 Oxygen Sensor Heating Circuit Bank 2 Sensor 1 Output Too Low
P1109 Oxygen Sensor Circuit Bank 2 Sensor 2 Voltage Too Low/Air Leak
P1110 Oxygen Sensor Heating Circuit Bank 2 Sensor 2 Short To B+
P1111 Oxygen Sensor Control Bank 1 System Too Lean
P1112 Oxygen Sensor Control Bank 1 System Too Rich
P1113 Oxygen Sensor Heater Resistance Too High Bank 1 Sensor 1
P1114 Bank 1 Sensor 2 Resistance Too High
P1115 Oxygen Sensor Heater Circuit Short To Ground Bank 1 Sensor 1
P1116 Oxygen Sensor Heater Circuit Open Bank 1 Sensor 1
P1117 Oxygen Sensor Heater Circuit Short To Ground Bank 1 Sensor 2
P1118 Oxygen Sensor Heater Circuit Open Bank 1 Sensor 2
P1119 Oxygen Sensor Heater Circuit Bank 2 Sensor 1 Short To Ground
P1120 Oxygen Sensor Heater Circuit Bank 2 Sensor 1 Open
P1121 Oxygen Sensor Heater Circuit Bank 2 Sensor 2 Short To Ground
P1122 Oxygen Sensor Heater Circuit Bank 2 Sensor 2 Open
P1123 Long Term Fuel Trim Add Air Bank 1 System Too Rich
P1124 Long Term Fuel Trim Add Air Bank 1 System Too Lean
P1125 Long Term Fuel Trim Add Air Bank 2 System Too Rich
P1126 Long Term Fuel Trim Add Air Bank 2 System Too Lean
P1127 Long Term Fuel Trim Bank 1 System Too Rich
P1128 Long Term Fuel Trim Bank 1 System Too Lean
P1129 Long Term Fuel Trim Bank 2 System Too Rich
P1130 Long Term Fuel Trim Bank 2 System Too Lean
P1131 Bank 2 Sensor 1 Resistance Too High
P1132 Oxygen Sensor Heating Circuit Bank 1 + 2 Sensor 1 Short To B+
P1133 Oxygen Sensor Heating Circuit Bank 1 + 2 Sensor 1 Electrical Malfunction
P1134 Oxygen Sensor Heating Circuit Bank 1 + 2 Sensor 2 Short To B+
P1135 Oxygen Sensor Heating Circuit Bank 1 + 2 Sensor 2 Electrical Malfunction
P1136 Long Term Fuel Trim Add Fuel Bank 1 System Too Lean
P1137 Long Term Fuel Trim Add Fuel Bank 1 System Too Rich
P1138 Long Term Fuel Trim Add Fuel Bank 2 System Too Lean
P1139 Long Term Fuel Trim Add Fuel Bank 2 System Too Rich
P1140 Bank 2 Sensor 2 Resistance Too High
P1141 Load Calculation Cross Check Range Performance
P1142 Load Calculation Cross Check Lower Limit Exceeded
P1143 Load Calculation Cross Check Upper Limit Exceeded
P1144 Mass Or Volume Air Flow Circuit Open/Short To Ground
P1145 Mass Or Volume Air Flow Circuit Short To B+
P1146 Mass Or Volume Air Flow Circuit Power Supply Malfunction
P1147 Oxygen Sensor Control Bank 2 System Too Lean
P1148 Oxygen Sensor Control Bank 2 System Too Rich
P1149 Oxygen Sensor Control Bank 1 Out Of Range
P1150 Oxygen Sensor Control Bank 2 Out Of Range
P1151 Bank 1 Long Term Fuel Trim Range 1 Lower Lean Limit Exceeded
P1152 Bank 1 Long Term Fuel Trim Range 2 Lower Lean Limit Exceeded
P1154 Manifold Switch Over Malfunction
P1155 Manifold Absolute Pressure Sensor Circuit Short To B+
P1156 Manifold Absolute Pressure Sensor Circuit Open/Short To Ground
P1157 Manifold Absolute Pressure Sensor Circuit Power Supply Malfunction
P1158 Manifold Absolute Pressure Sensor Circuit Range Performance
P1160 Manifold Temperature Sensor Circuit Short To Ground
P1161 Manifold Temperature Sensor Circuit Open/Short To B+
P1162 Fuel Temperature Sensor Circuit Short To Ground
P1163 Fuel Temperature Sensor Circuit Open/Short To B+
P1164 Fuel Temperature Sensor Range Performance
P1165 Bank 1 Long Term Fuel Trim Range 1 Lower Lean Limit Exceeded
P1166 Bank 1 Long Term Fuel Trim Range 2 Upper Rich Limit Exceeded
P1171 Throttle Actuation Potentiometer Signal 2 Range Performance
P1172 Throttle Actuation Potentiometer Signal 2 Signal Too Low
P1173 Throttle Actuation Potentiometer Signal 2 Signal Too High
P1174 Fuel Trim Bank 1 Different Injection Times
P1176 Rear Oxygen Sensor Correction
P1177 Oxygen Sensor Correction Behind Catalyst Bank 1 Limit Attained
P1178 Linear Oxygen Sensor Pump Current Open
P1179 Linear Oxygen Sensor Pump Current Short To Ground
P1180 Linear Oxygen Sensor Pump Current Short To B+
P1181 Linear Oxygen Sensor Reference Voltage Open
P1182 Linear Oxygen Sensor Reference Voltage Short To Ground
P1183 Linear Oxygen Sensor Reference Voltage Short To B+
P1184 Linear Oxygen Sensor Common Ground Wire Open
P1185 Linear Oxygen Sensor Common Ground Wire Short To Ground
P1186 Linear Oxygen Sensor Common Ground Short To B+
P1187 Linear Oxygen Sensor Compensation Resistor Open
P1188 Linear Oxygen Sensor Compensation Resistor Short To Ground
P1189 Linear Oxygen Sensor Compensation Resistor Short To B+
P1190 Linear Oxygen Sensor Reference Voltage Incorrect Signal
P1196 Oxygen Sensor Heater Circuit Bank 1 Sensor 1 Electrical Malfunction
P1197 Oxygen Sensor Heater Circuit Bank 2 Sensor 1 Electrical Malfunction
P1198 Oxygen Sensor Heater Circuit Bank 1 Sensor 2 Electrical Malfunction
P1199 Oxygen Sensor Heater Circuit Bank 2 Sensor 2 Electrical Malfunction
P1201 Cylinder 1 Fuel Injector Circuit Electrical Malfunction
P1202 Cylinder 2 Fuel Injector Circuit Electrical Malfunction
P1203 Cylinder 3 Fuel Injector Circuit Electrical Malfunction
P1204 Cylinder 4 Fuel Injector Circuit Electrical Malfunction
P1205 Cylinder 5 Fuel Injector Circuit Electrical Malfunction
P1206 Cylinder 6 Fuel Injector Circuit Electrical Malfunction
P1207 Cylinder 7 Fuel Injector Circuit Electrical Malfunction
P1208 Cylinder 8 Fuel Injector Circuit Electrical Malfunction
P1209 Intake Valves For Cylinder Shut-Off Short Circuit To Ground
P1210 Intake Valves For Cylinder Shut-Off Short To B+
P1211 Intake Valves For Cylinder Shut-Off Open Circuit
P1213 Cylinder 1 Fuel Injector Circuit Short To B+
P1214 Cylinder 2 Fuel Injector Circuit Short To B+
P1215 Cylinder 3 Fuel Injector Circuit Short To B+
P1216 Cylinder 4 Fuel Injector Circuit Short To B+
P1217 Cylinder 5 Fuel Injector Circuit Short To B+
P1218 Cylinder 6 Fuel Injector Circuit Short To B+
P1219 Cylinder 7 Fuel Injector Circuit Short To B+
P1220 Cylinder 8 Fuel Injector Circuit Short To B+
P1225 Cylinder 1 Injector Circuit Short To Ground
P1226 Cylinder 2 Injector Circuit Short To Ground
P1227 Cylinder 3 Injector Circuit Short To Ground
P1228 Cylinder 4 Injector Circuit Short To Ground
P1229 Cylinder 5 Injector Circuit Short To Ground
P1230 Cylinder 6 Injector Circuit Short To Ground
P1231 Cylinder 7 Injector Circuit Short To Ground
P1232 Cylinder 8 Injector Circuit Short To Ground
P1237 Cylinder 1 Injector Circuit Open Circuit
P1238 Cylinder 2 Injector Circuit Open Circuit
P1239 Cylinder 3 Injector Circuit Open Circuit
P1240 Cylinder 4 Injector Circuit Open Circuit
P1241 Cylinder 5 Injector Circuit Open Circuit
P1242 Cylinder 6 Injector Circuit Open Circuit
P1243 Cylinder 7 Injector Circuit Open Circuit
P1244 Cylinder 8 Injector Circuit Open Circuit
P1245 Needle Lift Sensor Circuit Short To Ground
P1246 Needle Lift Sensor Circuit Range Performance
P1247 Needle Lift Sensor Circuit Open/Short To B+
P1248 Injection Start Control Deviation
P1249 Fuel Consumption Signal Electrical Fault In Circuit
P1250 Fuel Level Too Low
P1251 Start Of Injection Solenoid Circuit Short To B+
P1252 Start Of Injection Solenoid Circuit Open/Short To Ground
P1253 Fuel Consumption Signal Short To Ground
P1254 Fuel Consumption Signal Short To B+
P1255 Engine Coolant Temperature Circuit Short To Ground
P1256 Engine Coolant Temperature Circuit Open/Short To B+
P1257 Engine Coolant System Valve Open
P1258 Engine Coolant System Valve Short To B+
P1259 Engine Coolant System Valve Short To Ground
P1280 Fuel Injection Air Control Valve Circuit Flow Too Low
P1283 Fuel Injection Air Control Valve Circuit Electrical Malfunction
P1284 Fuel Injection Air Control Valve Circuit Open
P1285 Fuel Injection Air Control Valve Circuit Short To Ground
P1286 Fuel Injection Air Control Valve Circuit Short To B+
P1287 Turbocharge Bypass Valve Open
P1288 Turbocharge Bypass Valve Short To B+
P1289 Turbocharge Bypass Valve Short To Ground
P1300 Misfire Detected Fuel Level Too Low
P1319 Knock Sensor 1 Circuit Short To Ground
P1320 Knock Sensor 2 Circuit Short To Ground
P1321 Knock Sensor 3 Circuit Low Input
P1322 Knock Sensor 3 Circuit High Input
P1323 Knock Sensor 4 Circuit Low Input
P1324 Knock Sensor 4 Circuit High Input
P1325 Cylinder 1 Knock Control Limit Attained
P1326 Cylinder 2 Knock Control Limit Attained
P1327 Cylinder 3 Knock Control Limit Attained
P1328 Cylinder 4 Knock Control Limit Attained
P1329 Cylinder 5 Knock Control Limit Attained
P1330 Cylinder 6 Knock Control Limit Attained
P1331 Cylinder 7 Knock Control Limit Attained
P1332 Cylinder 8 Knock Control Limit Attained
P1335 Engine Torque Monitoring 2 Control Limit Exceeded
P1336 Engine Torque Adaptation At Limit
P1337 CMP Sensor Bank 1 Short To Ground
P1338 CMP Sensor Bank 1 Open Circuit Or Short To B+
P1339 Crankshaft Position Engine Speed Sensor Cross Connected
P1340 CKP CMP Sensor Signals Out Of Sequence
P1341 Ignition Coil Output Stage 1 Short To Ground
P1342 Ignition Coil Power Output State 1 Short To B+
P1343 Ignition Coil Output Stage 2 Short To Ground
P1345 Ignition Coil Output Stage 3 Short To Ground
P1346 Ignition Coil Power Output State 3 Short To B+
P1347 Bank 2 Crankshaft Camshaft Position Sensor Signal Out Of Sequence
P1348 Ignition Coil Power Output Stage 1 Open
P1349 Ignition Coil Power Output Stage 2 Open
P1350 Ignition Coil Power Output Stage 3 Open
P1354 Modulation Piston Displacement Sensor Circuit Malfunction
P1355 Cylinder 1 Ignition Circuit Open
P1356 Cylinder 1 Ignition Circuit Short To B+
P1357 Cylinder 1 Ignition Circuit Short To Ground
P1358 Cylinder 2 Ignition Circuit Open
P1359 Cylinder 2 Ignition Circuit Short To B+
P1360 Cylinder 2 Ignition Circuit Short To Ground
P1361 Cylinder 3 Ignition Circuit Open
P1362 Cylinder 3 Ignition Circuit Short To B+
P1363 Cylinder 3 Ignition Circuit Short To Ground
P1364 Cylinder 4 Ignition Circuit Open
P1365 Cylinder 4 Ignition Circuit Short To B+
P1366 Cylinder 4 Ignition Circuit Short To Ground
P1367 Cylinder 5 Ignition Circuit Open
P1368 Cylinder 5 Ignition Circuit Short To B+
P1369 Cylinder 5 Ignition Circuit Short To Ground
P1370 Cylinder 6 Ignition Circuit Open
P1371 Cylinder 6 Ignition Circuit Short To B+
P1372 Cylinder 6 Ignition Circuit Short To Ground
P1373 Cylinder 7 Ignition Circuit Open
P1374 Cylinder 7 Ignition Circuit Short To B+
P1375 Cylinder 7 Ignition Circuit Short To Ground
P1376 Cylinder 8 Ignition Circuit Open
P1377 Cylinder 8 Ignition Circuit Short To B+
P1378 Cylinder 8 Ignition Circuit Short To Ground
P1386 Internal Control Module Knock Control Error
P1387 Control Unit Internal Altitude Sensor
P1388 Control Unit Internal Throttle Control
P1391 CMP Sensor Bank 2 Short To Ground
P1392 CMP Sensor Bank 2 Open Circuit Short To B+
P1393 Ignition Coil Power Output Stage 1 Malfunction
P1394 Ignition Coil Power Output Stage 2 Malfunction
P1395 Ignition Coil Power Output Stage 3 Malfunction
P1396 Engine Speed Sensor Missing Tooth
P1397 Engine Speed Wheel Adaptation At Limit
P1398 Engine RPM Signal Short To Ground
P1399 Engine RPM Signal Short To B+
P1400 EGR Valve Circuit Electrical Malfunction
P1401 EGR Valve Power Stage Short To Ground
P1402 EGR Valve Circuit Short To B+
P1403 EGR Flow Deviation
P1404 EGR Flow Adaptation Not Carried Out
P1406 EGR Temperature Sensor Range Performance
P1407 EGR Temperature Sensor Signal Too Low
P1408 EGR Temperature Sensor Signal Too High
P1409 Tank Ventilation Valve Electrical Malfunction
P1410 Tank Ventilation Valve Circuit Short To B+
P1411 Secondary Air Injection System Bank 2 Flow Too Lean
P1412 EGR Differential Pressure Sensor Signal Too Low
P1413 EGR Differential Pressure Sensor Signal Too High
P1414 Secondary Air Injection System Bank 2 Leak Detected
P1417 Fuel Level Sensor Signal Too Low
P1418 Fuel Level Sensor Signal Too High
P1420 Secondary Air Injection Control Module Electrical Malfunction
P1421 Secondary Air Injection Valve Circuit Short To Ground
P1422 Secondary Air Injection Valve Circuit Short To B+
P1423 Secondary Air Injection System Bank 1 Flow Too Low
P1424 Secondary Air Injection System Bank 1 Leak Detected
P1425 Tank Ventilation Valve Short To Ground
P1426 Tank Ventilation Valve Open Circuit
P1432 Secondary Air Injection Valve Open
P1433 Secondary Air Injection Pump Relay Circuit Open
P1434 Secondary Air Injection Pump Relay Circuit Short To B+
P1435 Secondary Air Injection Pump Relay Circuit Short To Ground
P1436 Secondary Air Injection Pump Relay Circuit Electrical Malfunction
P1439 EGR Valve Position Sensor Adaptation At Limit
P1440 EGR Valve Power Stage Open
P1441 EGR Valve Circuit Open Short To Ground
P1442 EGR Valve Position Sensor Signal Too High
P1443 EGR Valve Position Sensor Signal Too Low
P1444 EGR Valve Position Sensor Range Performance
P1445 Catalyst Temperature Sensor 2 Circuit Range Performance
P1446 Catalyst Temperature Circuit Short To Ground
P1447 Catalyst Temperature Circuit Open Short To B+
P1448 Catalyst Temperature Sensor 2 Circuit Short To Ground
P1449 Catalyst Temperature Sensor 2 Circuit Open Short To B+
P1450 Secondary Air Injection System Circuit Short To B+
P1451 Secondary Air Injection Circuit Short To Ground
P1452 Secondary Air Injection System Circuit Open
P1453 Exhaust Gas Temperature Sensor 1 Open Short To B+
P1454 Exhaust Gas Temperature Sensor 1 Short To Ground
P1455 Exhaust Gas Temperature Sensor 1 Range Performance
P1456 Exhaust Gas Temperature Control Bank 1 Limit Attained
P1457 Exhaust Gas Temperature Sensor 2 Open Short To B+
P1458 Exhaust Gas Temperature Sensor 2 Short To Ground
P1459 Exhaust Gas Temperature Sensor 2 Range Performance
P1460 Exhaust Gas Temperature Control Bank 2 Limit Attained
P1461 Exhaust Gas Temperature Control Bank 1 Range Performance
P1462 Exhaust Gas Temperature Control Bank 2 Range Performance
P1465 Additive Pump Short To B+
P1466 Additive Pump Open Short To Ground
P1467 EVAP Canister Purge Solenoid Valve Short To B+
P1468 EVAP Canister Purge Solenoid Valve Short To Ground
P1469 EVAP Canister Purge Solenoid Valve Open
P1470 EVAP Emission Control System LDP Circuit Electrical Malfunction
P1471 EVAP Emission Control System LDP Circuit Short To B+
P1472 EVAP Emission Control System LDP Circuit Short To Ground
P1473 EVAP Emission Control System LDP Open Circuit
P1475 EVAP Emission Control System LDP Malfunction Signal Circuit Open
P1476 EVAP Emission Control System LDP Malfunction Insufficient Vacuum
P1477 EVAP Emission Control System LDP Malfunction
P1478 EVAP Emission Control System LDP Clamped Tube Detected
P1500 Fuel Pump Relay Electrical Circuit Malfunction
P1501 Fuel Pump Relay Circuit Short To Ground
P1502 Fuel Pump Relay Circuit Short To B+
P1503 Load Signal From Generator Range Performance
P1504 Intake Air System Bypass Leak Detected
P1505 Closed Throttle Position Does Not Close Open Circuit
P1506 Closed Throttle Position Switch Does Not Open Short To Ground
P1507 Idle System Learned Value Lower Limit Attained
P1508 Idle System Learned Value Upper Limit Attained
P1509 Idle Air Control Circuit Electrical Malfunction
P1510 Idle Air Control Circuit Short To B+
P1511 Intake Manifold Changeover Valve Circuit Electrical Malfunction
P1512 Intake Manifold Changeover Valve Circuit Short To B+
P1513 Intake Manifold Changeover Valve 2 Circuit Short To B+
P1514 Intake Manifold Changeover Valve 2 Circuit Short To Ground
P1515 Intake Manifold Changeover Valve Circuit Short To Ground
P1516 Intake Manifold Changeover Valve Circuit Open
P1517 Main Relay Circuit Electrical Malfunction
P1518 Main Relay Circuit Short To B+
P1519 Intake Camshaft Control Bank 1 Malfunction
P1520 Intake Manifold Changeover Valve 2 Circuit Open
P1521 Intake Manifold Changeover Valve 2 Circuit Electrical Malfunction
P1522 Intake Camshaft Control Bank 2 Malfunction
P1523 Crash Signal From Airbag Control Unit Range Performance
P1525 Intake Camshaft Control Circuit Bank 1 Electrical Malfunction
P1526 Intake Camshaft Control Circuit Bank 1 Short To B+
P1527 Intake Camshaft Control Circuit Bank 1 Short To Ground
P1528 Intake Camshaft Control Circuit Bank 1 Open
P1529 Intake Camshaft Control Circuit Short To B+
P1530 Intake Camshaft Control Circuit Short To Ground
P1531 Intake Camshaft Control Circuit Open
P1533 Intake Camshaft Control Circuit Bank 2 Electrical Malfunction
P1534 Intake Camshaft Control Circuit Bank 2 Short To B+
P1535 Intake Camshaft Control Circuit Bank 2 Short To Ground
P1536 Intake Camshaft Control Circuit Bank 2 Open
P1537 Engine Shutoff Solenoid Malfunction
P1538 Engine Shutoff Solenoid Open Short To Ground
P1539 Clutch Pedal Switch Signal Fault
P1540 Vehicle Speed Sensor High Input
P1541 Fuel Pump Relay Circuit Open
P1542 Throttle Actuation Potentiometer Range Performance
P1543 Throttle Actuation Potentiometer Signal Too Low
P1544 Throttle Actuation Potentiometer Signal Too High
P1545 Throttle Position Control Malfunction
P1546 Boost Pressure Control Valve Short To B+
P1547 Boost Pressure Control Valve Short To Ground
P1548 Boost Pressure Control Valve Open
P1549 Boost Pressure Control Valve Open Short To Ground
P1550 Charge Pressure Deviation
P1551 Barometric Pressure Sensor Circuit Short To B+
P1552 Barometric Pressure Sensor Circuit Open Short To Ground
P1553 Barometric Manifold Pressure Signal Ratio Out Of Range
P1554 Idle Speed Control Throttle Position Missing Adaptation Conditions
P1555 Charge Pressure Upper Limit Exceeded
P1556 Charge Pressure Negative Deviation
P1557 Charge Pressure Positive Deviation
P1558 Throttle Actuator Electrical Malfunction
P1559 Idle Speed Control Throttle Position Adaptation Malfunction
P1560 Maximum Engine Speed Exceeded
P1561 Quantity Adjuster Deviation
P1562 Quantity Adjuster Upper Limit Attained
P1563 Quantity Adjuster Lower Limit Attained
P1564 Idle Speed Control Throttle Position Low Voltage During Adaptation
P1565 Idle Speed Control Throttle Position Lower Limit Not Obtained
P1566 Load Signal From A/C Compressor Range Performance
P1567 Load Signal From A/C Compressor No Signal
P1568 Idle Speed Control Throttle Position Mechanical Malfunction
P1569 Switch For CCS Signal Faulty
P1570 Control Unit Locked
P1571 Left Engine Mount Solenoid Valve Short To B+
P1572 Left Engine Mount Solenoid Valve Short To Ground
P1573 Left Engine Mount Solenoid Valve Open Circuit
P1574 Left Engine Mount Solenoid Valve Electrical Fault In Circuit
P1575 Right Engine Mount Solenoid Valve Short To B+
P1576 Right Engine Mount Solenoid Valve Short To Ground
P1577 Right Engine Mount Solenoid Valve Open Circuit
P1578 Right Engine Mount Solenoid Valve Electrical Fault In Circuit
P1579 Idle Speed Control Throttle Position Adaptation Not Started
P1580 Throttle Actuator Bank 1 Malfunction
P1581 Idle Speed Control Throttle Position Adaptation Not Carried Out
P1582 Idle Adaptation At Limit
P1583 Transmission Mount Valves Short To B+
P1584 Transmission Mount Valves Short To Ground
P1585 Transmission Mount Valves Open Circuit
P1586 Engine Mount Solenoid Valves Short To B+
P1587 Engine Mount Solenoid Valves Short To Ground
P1588 Engine Mount Solenoid Valves Open Circuit
P1600 Power Supply Terminal No 15 Low Voltage
P1602 Power Supply Terminal No 30 Low Voltage
P1603 Internal Control Module Self Check
P1604 Internal Control Module Driver Error
P1605 Rough Road Acceleration Sensor Electrical Malfunction
P1606 Rough Road Spec Engine Torque ABS ECU Electrical Malfunction
P1607 Vehicle Speed Signal Error Message From Instrument Cluster
P1608 Steering Angle Signal Error Message From Steering Angle Sensor
P1609 Crash Shut Down Activated
P1611 MIL Call-Up Circuit TCM Short To Ground
P1612 Engine Control Module Incorrect Coding
P1613 MIL Call-Up Circuit Open Short To B+
P1614 MIL Call-Up Circuit Transmission Control Module Range Performance
P1615 Engine Oil Temperature Sensor Circuit Range Performance
P1616 Glow Plug Heater Indicator Circuit Short To B+
P1617 Glow Plug Heater Indicator Circuit Open Short To Ground
P1618 Glow Plug Heater Relay Circuit Short To B+
P1619 Glow Plug Heater Relay Circuit Open Short To Ground
P1620 Engine Coolant Temperature Signal Open Short To B+
P1621 Engine Coolant Temperature Signal Short To Ground
P1622 Engine Coolant Temperature Signal Range Performance
P1623 Data Bus Powertrain No Communication
P1624 MIL Request Signal Active
P1625 CAN Bus Unplausible Message From Transmission Control
P1626 Data Bus Drive Missing Command From M/T
P1627 Data Bus Powertrain Missing Message From Fuel Injection Pump
P1628 Data Bus Powertrain Missing Message From Distance Control
P1629 Data Bus Powertrain Missing Message From Distance Control
P1630 Accelerator Pedal Position Sensor 1 Signal Too Low
P1631 Accelerator Pedal Position Sensor 1 Signal Too High
P1632 Accelerator Pedal Position Sensor 1 Power Supply Malfunction
P1633 Accelerator Pedal Position Sensor 2 Signal Too Low
P1634 Accelerator Pedal Position Sensor 2 Signal Too High
P1635 Data Bus Powertrain Missing Message From Air Condition Control
P1636 Data Bus Powertrain Missing Message From Airbag Control
P1637 Data Bus Powertrain Missing Message From Central Electronic Control
P1638 Data Bus Powertrain Missing Message From Clutch Control
P1639 Accelerator Pedal Position Sensor 1/2 Range Performance
P1640 Internal Control Module EEPROM Error
P1641 Check DTC Memory Of Air Condition ECU
P1642 Check DTC Memory Of Airbag ECU
P1643 Check DTC Memory Of Central ECU
P1644 Check DTC Memory Of Clutch ECU
P1645 Data Bus Powertrain Defect
P1646 Check DTC Memory Of All Wheel Drive ECU
P1647 Check Coding Of ECUs In Data Bus Powertrain
P1648 Data Bus Powertrain Malfunction
P1649 Data Bus Powertrain Missing Message From Brake Controller
P1650 Data Bus Powertrain Missing Message From Instrument Panel ECU
P1651 Data Bus Powertrain Missing Messages
P1652 Check DTC Memory Of Transmissions ECU
P1653 Check DTC Memory Of Brake ECU
P1654 Check DTC Memory Of Control Panel ECU
P1655 Check DTC Memory Of Distance Control ECU
P1656 A/C Clutch Relays Circuit Short To Ground
P1657 A/C Clutch Relays Circuit Short To B+
P1658 Data Bus Powertrain Range Performance From Distance Control
P1676 Drive By Wire MIL Circuit Electrical Malfunction
P1677 Drive By Wire MIL Circuit Short To B+
P1678 Drive By Wire MIL Circuit Short To Ground
P1679 Drive By Wire MIL Circuit Open Circuit
P1681 Control Module Programming Not Finished
P1684 Control Unit Programming Communication Error
P1686 Control Unit Error Programming
P1690 MIL Malfunction
P1691 MIL Open Circuit
P1692 MIL Short To Ground
P1693 MIL Short To B+
P1694 MIL Open Short To Ground
P1704 Kick Down Switch Malfunction
P1711 Wheel Speed Signal 1 Range Performance
P1716 Wheel Speed Signal 2 Range Performance
P1721 Wheel Speed Signal 3 Range Performance
P1723 Starter Interlock Circuit Open
P1724 Starter Interlock Circuit Short To Ground
P1726 Wheel Speed Signal 4 Range Performance
P1728 Different Wheel Speed Signals Range Performance
P1729 Starter Interlock Circuit Short To B+
P1733 Tiptronic Switch Down Circuit Short To Ground
P1739 Tiptronic Switch Up Circuit Short To Ground
P1741 Clutch Pressure Adaptation At Limit
P1742 Clutch Torque Adaptation At Limit
P1743 Clutch Slip Control Signal Too High
P1744 Tiptronic Switch Recognition Circuit Short To Ground
P1745 Transmission Control Unit Relay Short To B+
P1746 Transmission Control Unit Relay Malfunction
P1747 Transmission Control Unit Relay Open Short To Ground
P1748 Transmission Control Unit Self-Check
P1749 Transmission Control Unit Incorrect Coding
P1750 Power Supply Voltage Low
P1751 Power Supply Voltage High
P1752 Power Supply Malfunction
P1760 Shift Lock Malfunction
P1761 Shift Lock Short To Ground
P1762 Shift Lock Short To B+
P1763 Shift Lock Open
P1765 Hydraulic Pressure Sensor 2 Adaptation At Limit
P1766 Throttle Angle Signal Stuck Off
P1767 Throttle Angle Signal Stuck On
P1768 Hydraulic Pressure Sensor 2 Too High
P1769 Hydraulic Pressure Sensor 2 Too Low
P1770 Load Signal Range Performance
P1771 Load Signal Stuck Off
P1772 Load Signal Stuck On
P1773 Hydraulic Pressure Sensor 1 Too High
P1774 Hydraulic Pressure Sensor 1 Too Low
P1775 Hydraulic Pressure Sensor 1 Adaptation At Limit
P1778 Solenoid EV7 Electrical Malfunction
P1780 Engine Intervention Readable
P1781 Engine Torque Reduction Open Short To Ground
P1782 Engine Torque Reduction Short To B+
P1784 Shift Up Down Wire Open Short To Ground
P1785 Shift Up Down Wire Short To B+
P1786 Reversing Light Circuit Open
P1787 Reversing Light Circuit Short To Ground
P1788 Reversing Light Circuit Short To B+
P1789 Idle Speed Intervention Circuit Error Message From Engine Control
P1790 Transmission Range Display Circuit Open
P1791 Transmission Range Display Circuit Short To Ground
P1792 Transmission Range Display Circuit Short To B+
P1793 Output Speed Sensor 2 Circuit No Signal
P1795 Vehicle Speed Signal Circuit Open
P1796 Vehicle Speed Signal Short To Ground
P1797 Vehicle Speed Signal Short To B+
P1798 Output Speed Sensor 2 Circuit Range Performance
P1799 Output Speed Sensor 2 Circuit RPM Too High
P1813 Pressure Control Solenoid 1 Electrical
P1814 Pressure Control Solenoid 1 Open Short To Ground
P1815 Pressure Control Solenoid 1 Short To B+
P1818 Pressure Control Solenoid 2 Electrical
P1819 Pressure Control Solenoid 2 Open Short To Ground
P1820 Pressure Control Solenoid 2 Short To B+
P1823 Pressure Control Solenoid 3 Electrical
P1824 Pressure Control Solenoid 3 Open Short To Ground
P1825 Pressure Control Solenoid 3 Short To B+
P1828 Pressure Control Solenoid 4 Electrical
P1829 Pressure Control Solenoid 4 Open Short To Ground
P1830 Pressure Control Solenoid 4 Short To B+
P1834 Pressure Control Solenoid 5 Open Short To Ground
P1835 Pressure Control Solenoid 5 Short To B+
P1841 Engine Transmission Control Do Not Match
P1842 Check DTC Memory Of Instrument Panel ECU
P1843 Check DTC Memory Of Distance Control ECU
P1844 Check DTC Memory Of Central Electronic Control ECU
P1847 Check DTC Memory Of Brake System ECU
P1848 Check DTC Memory Of Engine ECU
P1849 Check DTC Memory Of Transmission ECU
P1850 CAN Bus Missing Message From Engine Control
P1851 CAN Bus Missing Message From Brake Control
P1852 CAN Bus Unplausible Message From Engine Control
P1853 CAN Bus Unplausible Message From Brake Control
P1854 CAN Bus Hardware Defective
P1855 CAN Bus Software Version Control
P1856 Throttle Pedal Position Sensor A Circuit Error Message From Engine Control
P1857 Load Signal Error Message From Engine Control
P1858 Engine Speed Input Circuit Error Message From Engine Control
P1859 Brake Switch Circuit Error Message From Engine Control
P1860 Kick Down Switch Error Message From Engine Control
P1861 Throttle Position Sensor Error Message From ECM
P1862 Data Bus Powertrain Missing Message From Instrument Panel ECU
P1863 Data Bus Powertrain Missing Message From Steering Angle Sensor
P1864 Data Bus Powertrain Missing Message From ADR Control Module
P1865 Data Bus Powertrain Missing Message From Central Electronics
P1866 Data Bus Powertrain Missing Messages"""
    const val BMW_0 = """P1083 Fuel Control Mixture Lean Bank 1 Sensor 1
P1084 Fuel Control Mixture Rich Bank 1 Sensor 1
P1085 Fuel Control Mixture Lean Bank 2 Sensor 1
P1086 Fuel Control Mixture Rich Bank 2 Sensor 1
P1087 O2 Sensor Circuit Slow Response in Lean Control Range Bank 1 Sensor 1
P1088 O2 Sensor Circuit Slow Response in Rich Control Range Bank 1 Sensor 1
P1089 O2 Sensor Circuit Slow Response in Lean Control Range Bank 1 Sensor 2
P1090 Pre-Catalyst Fuel Trim Too Lean Bank 1
P1091 Pre-Catalyst Fuel Trim Too Rich Bank 1
P1092 Pre-Catalyst Fuel Trim Too Lean Bank 2
P1093 Pre-Catalyst Fuel Trim Too Rich Bank 2
P1094 O2 Sensor Circuit Slow Response in Rich Control Range Bank 2 Sensor 1
P1095 O2 Sensor Circuit Slow Switching From Lean to Rich Bank 1 Sensor 1
P1096 O2 Sensor Circuit Slow Switching From Lean to Rich Bank 2 Sensor 1
P1097 O2 Sensor Circuit Slow Response After Coast Down Fuel Cut-off Bank 1 Sensor 2
P1098 O2 Sensor Circuit Slow Response After Coast Down Fuel Cutoff Bank 2 Sensor 2
P1111 Engine Coolant Temperature Radiator Outlet Sensor Low Input
P1112 Engine Coolant Temperature Radiator Outlet Sensor High Input
P1115 Coolant Temperature Sensor Plausibility
P1116 Mass Or Volume Air Flow Circuit Range Performance Problem Bank 2
P1117 Mass Or Volume Air Flow Circuit Low Input Bank 2
P1118 Mass Or Volume Air Flow Circuit High Input Bank 2
P1120 Pedal Position Sensor Circuit
P1121 Pedal Position Sensor 1 Range Performance Problem
P1122 Pedal Position Sensor 1 Low Input
P1123 Pedal Position Sensor 1 High Input
P1132 O2 Sensor Heater Control Circuit Bank 1 Sensor 1
P1133 O2 Sensor Heater Control Circuit Bank 2 Sensor 1
P1134 O2 Sensor Heater Circuit Signal Intermittent Bank 1 Sensor 1
P1135 O2 Sensor Heater Circuit Low Voltage Bank 1 Sensor 1
P1136 O2 Sensor Heater Circuit High Voltage Bank 1 Sensor 1
P1137 O2 Sensor Heater Circuit Signal Intermittent Bank 1 Sensor 2
P1138 O2 Sensor Heater Circuit Low Voltage Bank 1 Sensor 2
P1139 O2 Sensor Heater Circuit High Voltage Bank 1 Sensor 2
P1140 Mass Or Volume Air Flow Circuit Range Performance Problem
P1145 Solenoid Valve Running Losses Control Circuit Electrical
P1151 O2 Sensor Heater Circuit Signal Intermittent Bank 2 Sensor 1
P1152 O2 Sensor Heater Circuit Low Voltage Bank 2 Sensor 1
P1153 O2 Sensor Heater Circuit High Voltage Bank 2 Sensor 1
P1155 O2 Sensor Heater Circuit Intermittent Bank 2 Sensor 2
P1156 O2 Sensor Heater Circuit Low Voltage Bank 2 Sensor 2
P1157 O2 Sensor Heater Circuit High Voltage Bank 2 Sensor 2
P1158 Fuel Trim Adaptation Additive Bank 1 Low
P1159 Fuel Trim Adaptation Additive Bank 1 High
P1160 Fuel Trim Adaptation Additive Bank 2 Low
P1161 Fuel Trim Adaptation Additive Bank 2 High
P1162 Fuel Trim Adaptation Additive Per Ignition Bank 1 Low
P1163 Fuel Trim Adaptation Additive Per Ignition Bank 1 High
P1164 Fuel Trim Adaptation Additive Per Ignition Bank 2 Low
P1165 Fuel Trim Adaptation Additive Per Ignition Bank 2 High
P1174 Fuel Trim Adaptation Additive Bank 1 Malfunction
P1175 Fuel Trim Adaptation Additive Bank 2 Malfunction
P1176 O2 Sensor Slow Response Bank 1
P1177 O2 Sensor Slow Response Bank 2
P1178 O2 Sensor Signal Circuit Slow Switching From Rich to Lean Bank 1 Sensor 1
P1179 O2 Sensor Signal Circuit Slow Switching From Rich to Lean Bank 2 Sensor 1
P1180 O2 Sensor Signal Circuit Slow Switching From Rich to Lean Bank 1 Sensor 2
P1181 O2 Sensor Signal Circuit Slow Switching From Rich to Lean Bank 2 Sensor 2
P1182 O2 Sensor Bank 1 Sensor 2 Open Circuit During Coast Down Fuel Cut-off
P1183 O2 Sensor Bank 2 Sensor 2 Open Circuit During Coast Down Fuel Cut-off
P1186 O2 Sensor Heater Control Circuit Bank 1 Sensor 2
P1187 O2 Sensor Heater Control Circuit Bank 2 Sensor 2
P1188 Fuel Control Bank 1 Sensor 1
P1189 Fuel Control Bank 2 Sensor 1
P1190 Pre-Catalyst Fuel Trim System Bank 1
P1191 Pre-Catalyst Fuel Trim System Bank 2
P1192 Post-Catalyst Fuel Trim System Bank 1
P1193 Post-Catalyst Fuel Trim System Bank 2
P1221 Pedal Position Sensor 2 Range Performance Problem
P1222 Pedal Position Sensor 2 Low Input
P1223 Pedal Position Sensor 2 High Input
P1270 Control Module Self-Test Torque Monitoring
P1271 Ambient Air Pressure Sensor Electrical
P1283 Switching Solenoid for Air Assisted Injection Valves Bank 1 Control Circuit Electrical
P1284 Switching Solenoid for Air Assisted Injection Valves Bank 1 Control Circuit Signal Low
P1285 Switching Solenoid for Air Assisted Injection Valves Bank 1 Control Circuit Signal High
P1287 Switching Solenoid for Air Assisted Injection Valves Bank 2 Control Circuit Electrical
P1288 Switching Solenoid for Air Assisted Injection Valves Bank 2 Control Circuit Signal Low
P1289 Switching Solenoid for Air Assisted Injection Valves Bank 2 Control Circuit Signal High
P1313 A Camshaft Position Plausibility
P1317 B Camshaft Position Plausibility
P1327 Knock Sensor 2 Bank 1 Low Input
P1328 Knock Sensor 2 Bank 1 High Input
P1332 Knock Sensor 4 Low Input
P1333 Knock Sensor 4 High Input
P1340 Multiple Cylinder Misfire During Start
P1341 Multiple Cylinder Misfire With Fuel Cut-off
P1342 Misfire During Start Cylinder 1
P1343 Misfire Cylinder 1 With Fuel Cut-off
P1344 Misfire During Start Cylinder 2
P1345 Misfire Cylinder 2 With Fuel Cut-off
P1346 Misfire During Start Cylinder 3
P1347 Misfire Cylinder 3 With Fuel Cut-off
P1348 Misfire During Start Cylinder 4
P1349 Misfire Cylinder 4 With Fuel Cut-off
P1350 Misfire During Start Cylinder 5
P1351 Misfire Cylinder 5 With Fuel Cut-off
P1352 Misfire During Start Cylinder 6
P1353 Misfire Cylinder 6 With Fuel Cut-off
P1354 Misfire During Start Cylinder 7
P1355 Misfire Cylinder 7 With Fuel Cut-off
P1356 Misfire During Start Cylinder 8
P1357 Misfire Cylinder 8 With Fuel Cut-off
P1358 Misfire During Start Cylinder 9
P1359 Misfire Cylinder 9 With Fuel Cut-off
P1360 Misfire During Start Cylinder 10
P1361 Misfire Cylinder 10 With Fuel Cut-off
P1362 Misfire During Start Cylinder 11
P1363 Misfire Cylinder 11 With Fuel Cut-off
P1364 Misfire During Start Cylinder 12
P1365 Misfire Cylinder 12 With Fuel Cut-off
P1384 Knock Sensor 3 Circuit
P1385 Knock Sensor 4 Circuit
P1386 Control Module Self-test Knock Control Baseline Test Bank 1
P1396 Crankshaft Position Sensor Segment Timing Plausibility
P1397 Camshaft Position Sensor B Circuit Bank 1
P1400 Heated Catalyst Battery Voltage or Current Too Low During Heating Bank 1
P1401 Heated Catalyst Current Too High During Heating Bank 1
P1402 Heated Catalyst Power Switch Overtemperature Condition Bank 1
P1403 Carbon Canister Shut Off Valve Control Circuit Electrical
P1404 Heated Catalyst Current Too High During Heating Bank 2
P1405 Heated Catalyst Power Switch Overtemperature Condition Bank 2
P1406 Heated Catalyst Internal Control Module Checksum ROM Error
P1413 Secondary Air Injection Pump Relay Control Circuit Signal Low
P1414 Secondary Air Injection System Monitor Circuit High
P1420 Secondary Air Valve Control Circuit Electrical
P1421 Secondary Air System Bank 1
P1422 Secondary Air System Bank 2
P1432 Secondary Air Injection System Incorrect Flow Detected
P1438 Purge Control Valve Control Open Circuit
P1439 Purge Control Valve Control Circuit Signal Low
P1440 Purge Control Valve Control Circuit Signal High
P1441 Leakage Diagnostic Pump Control Open Circuit
P1442 Leakage Diagnostic Pump Control Circuit Signal Low
P1443 Leakage Diagnostic Pump Control Circuit Signal High
P1444 Diagnostic Module Tank Leakage DM-TL Pump Control Open Circuit
P1445 Diagnostic Module Tank Leakage DM-TL Pump Control Circuit Signal Low
P1446 Diagnostic Module Tank Leakage DM-TL Pump Control Circuit Signal High
P1447 Diagnostic Module Tank Leakage DM-TL Pump Too High During Switching
P1448 Diagnostic Module Tank Leakage DM-TL Pump Too Low During Switching
P1449 Diagnostic Module Tank Leakage DM-TL Pump Too High
P1450 Diagnostic Module Tank Leakage DM-TL Switching Solenoid Open Circuit
P1451 Diagnostic Module Tank Leakage DM-TL Switching Solenoid Control Circuit Signal Low
P1452 Diagnostic Module Tank Leakage DM-TL Switching Solenoid Control Circuit Signal High
P1453 Secondary Air Injection Pump Relay Control Circuit Electrical
P1454 Secondary Air Injection Pump With Series Resistor Control Circuit Electrical
P1456 Heated Catalyst Heater Power Supply Open Circuit Bank 1
P1457 Heated Catalyst Heater Power Switch Temperature Sensor Electrical Bank 1
P1459 Heated Catalyst Heater Power Supply Open Circuit Bank 2
P1460 Heated Catalyst Heater Power Switch Temperature Sensor Electrical Bank 2
P1461 Heated Catalyst Gate Voltage Signal Low
P1462 Heated Catalyst Internal Control Module Checksum ROM Error
P1463 Heated Catalyst Battery Temperature Sensor 1 Electrical
P1464 Heated Catalyst Battery Temperature Sensor 2 Electrical
P1465 Heated Catalyst Battery Temperature Sensor 1 or 2 Plausibility
P1466 Heated Catalyst Power Switch Temperature Sensor Plausibility
P1467 Heated Catalyst Comparison Battery Voltages of Power Switches Plausibility
P1468 Heated Catalyst Battery Disconnecting Switch Plausibility
P1470 Leakage Diagnostic Pump Control Circuit Electrical
P1472 Diagnostic Module Tank Leakage DM-TL Switching Solenoid Control Circuit Electrical
P1473 Diagnostic Module Tank Leakage DM-TL Pump Current Plausibility
P1475 Leakage Diagnostic Pump Reed Switch Did Not Close
P1476 Leakage Diagnostic Pump Clamped Tube
P1477 Leakage Diagnostic Pump Reed Switch Did Not Open
P1500 Idle Speed Control Valve Stuck Open
P1501 Idle Speed Control Valve Stuck Closed
P1502 Idle Speed Control Valve Closing Solenoid Control Circuit Signal High Or Low
P1503 Idle Speed Control Valve Closing Solenoid Control Circuit Signal Low
P1504 Idle Speed Control Valve Closing Solenoid Control Open Circuit
P1505 Idle Speed Control Valve Closing Solenoid Control Circuit Electrical
P1506 Idle Speed Control Valve Open Solenoid Control Circuit Signal High
P1507 Idle Speed Control Valve Open Solenoid Control Circuit Signal Low
P1508 Idle Speed Control Valve Opening Solenoid Control Open Circuit
P1509 Idle Speed Control Valve Opening Solenoid Control Circuit Electrical
P1510 Idle Speed Control Valve Stuck
P1511 DISA Control Circuit Electrical
P1512 DISA Control Circuit Signal Low
P1513 DISA Control Circuit Signal High
P1519 A Camshaft Position Actuator Bank 1
P1520 B Camshaft Position Actuator Bank 1
P1522 A Camshaft Position Actuator Bank 2
P1523 A Camshaft Position Actuator Signal Low Bank 1
P1524 A Camshaft Position Actuator Signal High Bank 1
P1525 A Camshaft Position Actuator Control Open Circuit Bank 1
P1526 A Camshaft Position Actuator Control Open Circuit Bank 2
P1527 A Camshaft Position Actuator Control Circuit Signal Low Bank 1
P1528 A Camshaft Position Actuator Control Circuit Signal High Bank 1
P1529 B Camshaft Position Actuator Control Circuit Signal Low Bank 1
P1530 B Camshaft Position Actuator Control Circuit Signal High Bank 1
P1531 B Camshaft Position Actuator Control Open Circuit Bank 1
P1532 B Camshaft Position Actuator Control Open Circuit Bank 2
P1533 B Camshaft Position Actuator Control Circuit Signal Low Bank 2
P1534 B Camshaft Position Actuator Control Circuit Signal High Bank 2
P1540 Pedal Position Sensor
P1541 Pedal Position Sensor Double Error
P1542 Pedal Position Sensor Electrical
P1543 Pedal Position Sensor
P1544 Pedal Position Sensor
P1545 Pedal Position Sensor
P1546 Pedal Position Sensor
P1550 Idle Speed Control Valve Closing Solenoid Control Circuit Electrical
P1551 A Camshaft Position Actuator Control Open Circuit Bank 1
P1552 A Camshaft Position Actuator Control Open Circuit Bank 1
P1556 A Camshaft Position Actuator Control Open Circuit Bank 1
P1560 B Camshaft Position Actuator Control Open Circuit Bank 1
P1564 Control Module Selection
P1565 B Camshaft Position Actuator Control Open Circuit Bank 1
P1569 A Camshaft Position Actuator Control Open Circuit Bank 2
P1580 Throttle Valve Mechanically Stuck
P1581 B Camshaft Position Actuator Control Open Circuit Bank 2
P1589 Control Module Self Test Knock Control Test Pulse Bank 1
P1593 DISA Control Circuit Electrical
P1594 B Camshaft Position Actuator Control Open Circuit Bank 2
P1602 Control Module Self Test Control Module Defective
P1603 Control Module Self Test Torque Monitoring
P1604 Control Module Self Test Speed Monitoring
P1607 CAN Version
P1608 Serial Communicating Link Control Module
P1609 Serial Communicating Link EML
P1611 Serial Communicating Link Transmission Control Module
P1619 MAP Cooling Control Circuit Signal Low
P1620 MAP Cooling Control Circuit Signal High
P1622 MAP Cooling Control Circuit Electrical
P1623 Pedal Position Sensor Potentiometer Supply
P1624 Pedal Position Sensor Potentiometer Supply Channel 1 Electrical
P1625 Pedal Position Sensor Potentiometer Supply Channel 2 Electrical
P1632 Throttle Valve Adaptation Adaptation Condition Not Met
P1633 Throttle Valve Adaptation Limp Home Position
P1634 Throttle Valve Adaptation Spring Test Failed
P1635 Throttle Valve Adaptation Lower Mechanical Stop Not Adapted
P1636 Throttle Valve Control Circuit
P1637 Throttle Valve Position Control Control Deviation
P1638 Throttle Valve Position Control Throttle Stuck Temporarily
P1639 Throttle Valve Position Control Throttle Stuck Permanently
P1640 Internal Control Module ROM RAM Error
P1690 Malfunction Indicator Lamp MIL Electrical
P1734 Pressure Control Solenoid B Electrical
P1738 Pressure Control Solenoid C Electrical
P1743 Pressure Control Solenoid E Electrical
P1744 Pressure Control Solenoid A Electrical
P1746 Transmission Control Module Output Stage
P1747 CAN Bus Monitoring
P1748 Transmission Control Module Self Test
P1749 Secondary Pressure Solenoid Communication Error
P1750 Secondary Pressure Solenoid Circuit Range Performance
P1751 Secondary Pressure Solenoid Open Circuit
P1761 Shift Solenoid Malfunction
P1765 CAN Throttle Valve
P1770 CAN Torque Interface
P1780 CAN Torque Reduction"""
    const val MAZDA_0 = """P1000 OBD II Monitor Testing Not Completed
P1001 Unable to Achieve Self-Test Function Or SCP Error
P1100 Mass Air Flow Sensor Circuit Intermittent
P1101 Mass Air Flow Sensor Circuit Out Of Self-Test Range
P1102 Mass Air Flow Sensor Signal Inconsistent With Throttle Position Sensor
P1103 Mass Air Flow Sensor Signal Inconsistent With Engine Speed
P1110 Intake Air Temperature Sensor Signal Dynamic Chamber Circuit
P1112 Intake Air Temperature Sensor Circuit Intermittent
P1113 Intake Air Temperature Sensor Signal Dynamic Chamber Circuit
P1114 Intake Air Temperature Sensor Circuit Low Input
P1116 ECT Sensor Circuit Out Of Self Test Range
P1117 ECT Sensor Signal Intermittent
P1120 Throttle Position Sensor Out Of Range Low
P1121 Throttle Position Sensor Signal Not Consistent With Mass Air Flow Signal
P1122 Throttle Position Stuck Closed
P1123 Throttle Position Stuck Open
P1124 Throttle Position Sensor Signal Out Of Self Test Range
P1125 Throttle Position Sensor Signal Intermittent
P1126 Throttle Position Narrow Range Sensor Circuit
P1127 HO2S Bank 1 Sensor 2 Heater Not On During Key On Engine Running Self Test
P1128 HO2S Bank 1 Sensor 1 Signals Swapped In Key On Engine Running Self Test
P1129 Downstream H02S Sensors Swapped
P1130 HO2S Bank 1 Sensor 1 Not Switching Fuel Control Limit Reached
P1131 HO2S Bank 1 Sensor 1 Signal Below 0.45v AF Ratio Too Lean
P1132 HO2S Bank 1 Sensor 1 Signal Above 0.45v AF Ratio Too Rich
P1133 Bank 1 Fuel Control Shifted Lean
P1134 Bank 1 Fuel Control Shifted Rich
P1135 HO2S Bank 1 Sensor 1 Heater Circuit Low Input
P1136 HO2S Bank 1 Sensor 1 Heater Circuit High Input
P1137 HO2S Bank 1 Sensor 2 Not Switching Fuel Control Limit Reached
P1138 HO2S Bank 1 Sensor 2 Signal Above 0.45v AF Ratio Too Rich
P1141 HO2S Bank 1 Sensor 2 Heater Circuit Low Input
P1142 HO2S Bank 1 Sensor 2 Heater Circuit High Input
P1143 HO2S Bank 1 Sensor 3 Signal Below 0.45v AF Ratio Too Lean
P1144 HO2S Bank 1 Sensor 3 Signal Above 0.45v AF Ratio Too Rich
P1150 HO2S Bank 2 Sensor 1 Not Switching Fuel Control Limit Reached
P1151 HO2S Bank 2 Sensor 1 Signal Below 0.45v AF Ratio Too Lean
P1152 HO2S Bank 2 Sensor 1 Signal Above 0.45v AF Ratio Too Rich
P1153 Bank 2 Fuel Control Shifted Lean FAOSC
P1154 Bank 2 Fuel Control Shifted Rich FAOSC
P1169 HO2S Bank 1 Sensor 1 Circuit Fixed Bank 1 Sensor 1
P1170 HO2S Bank 1 Sensor 1 Circuit Fixed Bank 1 Sensor 1
P1173 HO2S Bank 2 Sensor 1 Circuit Fixed Bank 2 Sensor 1
P1182 Fuel Shut Off Solenoid Circuit
P1189 Pump Speed Signal
P1190 Calibration Resistor Out Of Range
P1191 TP Controlled Circuit
P1194 ECM PCM A D Converter
P1195 EGR Boost Sensor Circuit
P1196 Ignition Switch Start Circuit
P1197 Mileage Switch Circuit
P1213 Start Injector Circuit
P1221 Traction Control System
P1222 Traction Control Output Circuit
P1226 Control Sleeve Sensor Circuit
P1235 Fuel Pump Control Circuit
P1236 Fuel Pump Control Out Range
P1248 Turbo Boost Pressure Not Detected
P1250 Pressure Regulator Control Solenoid Circuit
P1251 Air Mixture Solenoid Circuit
P1252 Pressure Regulator Control Solenoid 2 Circuit Malfunction
P1260 Anti-Theft System Signal Detected Engine Disabled
P1270 Engine RPM or Vehicle Speed Limit Reached
P1279 Control Sleeve Sensor Circuit Range Performance
P1298 Injector Driver Module Failure
P1309 Misfire Detection Monitor
P1312 Injection Pump Timing Actuator Circuit
P1318 Injection Timing Piston Position Sensor Circuit
P1319 Injection Timing Piston Position Sensor Circuit Range Performance
P1345 No CMP or SGC Signal
P1351 Ignition Diagnostic Monitor Signal Lost To PCM Or Out Of Range
P1352 Ignition Coil A Primary Circuit
P1353 Ignition Coil B Primary Circuit
P1354 Ignition Coil C Primary Circuit
P1358 Ignition Diagnostic Monitor Signal Out Of Self Test Range
P1359 SPOUT Signal Lost To Powertrain Control Module Or Out Of Range
P1360 Ignition Coil A Secondary Circuit
P1361 Ignition Coil B Secondary Circuit
P1362 Ignition Coil C Secondary Circuit
P1364 Ignition Coil Primary Circuit
P1365 Ignition Coil Secondary Circuit
P1382 Camshaft Position Timing Solenoid 1 Circuit
P1387 Camshaft Position Timing Solenoid 2 Circuit
P1390 Octane Adjust Shorting Bar Out Or Circuit Open
P1400 DPFE Sensor Circuit Low Input
P1401 DPFE Sensor Circuit High Input
P1402 EGR Valve Position Sensor Circuit
P1405 DPFE Sensor Upstream Hose Off Or Plugged
P1406 DPFE Sensor Downstream Hose Off Or Plugged
P1407 No EGR Flow Detected
P1408 EGR System Flow Out Of Key On Engine Running Self Test Range
P1409 EGR Vacuum Regulator Solenoid Circuit
P1410 EGR Boost Solenoid Valve Stuck
P1412 Exhaust Gas Recirculation Valve Frozen
P1415 Air Pump Circuit
P1416 Port Air Circuit
P1417 Port Air Relief Circuit
P1418 Split Air 1 Circuit
P1419 Split Air 2 Circuit
P1439 Floor Temp Switch Circuit
P1443 EVAP System Purge Flow Fault
P1444 EVAP Purge Flow Sensor Circuit Low Voltage
P1445 EVAP Purge Flow Sensor Circuit High Voltage
P1446 Evaporative Vacuum Solenoid Circuit
P1449 Evaporative Check Solenoid Circuit
P1450 Unable To Bleed Up Fuel Tank Vacuum
P1451 Canister Vent Solenoid Circuit
P1455 Fuel Tank Level Sensor Circuit
P1456 Fuel Tank Temperature Sensor Circuit
P1457 Purge Solenoid Control System
P1458 A/C Compressor Clutch Signal Fault
P1475 Fan Relay Low Circuit
P1476 Fan Relay High Circuit
P1508 Idle Air Control Circuit Open
P1509 Idle Air Control Circuit Shorted
P1514 High Load Neutral Drive Fault
P1516 Gear Change Neutral Drive Fault
P1517 Cranking Neutral Drive Fault
P1534 Restraint Deployment Indicator Circuit
P1562 Powertrain Control Module +B Voltage Low
P1566 TCM B+ Voltage Low
P1569 IMRC Circuit Low
P1570 IMRC Circuit High
P1600 Loss Of KAM Power Circuit Open
P1601 Powertrain Control Module Communication Line To TCM Error
P1602 Powertrain Control Module Communication Line To TCM Error, Immobilizer System Communication Error With Powertrain Control Module
P1603 Immobilizer System Fault
P1604 Immobilizer System Fault
P1605 Powertrain Control Module Keep Alive Memory Test Error
P1608 Powertrain Control Module ECM CPU DTC Test Fault
P1609 Powertrain Control Module ECM CPU Knock Sensor Circuit
P1621 Immobilizer System Fault
P1622 Immobilizer System Fault
P1623 Immobilizer System Fault
P1624 Immobilizer System Fault
P1627 Powertrain Control Module ECM TCS Line Communication Error
P1628 Powertrain Control Module ECM TCS Any Line Communication Error
P1630 Alternator Regulator 1 Control Circuit
P1631 Generator Output Voltage Signal No Output
P1632 Battery Voltage Detection Circuit for Alternator Regulator
P1633 Battery Overcharge Fault
P1634 Generator Terminal B Circuit Open
P1645 Fuel Pump Resistor Switch Circuit
P1649 Fuel Injection Pump Module
P1650 Power Steering Pressure Switch Out Of Range Fault
P1651 Power Steering Pressure Switch Circuit
P1652 Power Steering Pressure Switch Circuit
P1680 Metering Oil Pump Failure
P1682 Metering Oil Pump Failure
P1683 Metering Oil Pump Temperature Sensor Circuit
P1684 Metering Oil Pump Position Sensor Circuit
P1685 Metering Oil Pump Stepping Motor Cont Circuit
P1686 Metering Oil Pump Stepping Motor Cont Circuit
P1687 Metering Oil Pump Stepping Motor Cont Circuit
P1688 Metering Oil Pump Stepping Motor Cont Circuit
P1689 Oil Pressure Control Solenoid Circuit
P1690 Wastegate Solenoid Circuit
P1691 Turbo Pressure Control Solenoid Circuit
P1692 Turbo Control Solenoid Circuit
P1693 Turbo Charge Control Circuit
P1694 Turbo Charge Relief Circuit
P1701 Transmission Range Sensor Reverse Engagement Error
P1702 Transmission Range Sensor Circuit Intermittent
P1703 Brake On Off Switch Out Of Self Test Range
P1705 Transmission Range Sensor Out Of Self Test Range
P1706 High Vehicle Speed Observed In Park
P1708 Clutch Switch Circuit
P1709 Clutch Pedal Position Switch Circuit
P1710 Transmission Control Module Solenoid Internal Ground Circuit
P1711 Transmission Fluid Temperature Sensor Circuit Out Of Self Test Range
P1713 Transmission Fluid Temperature Sensor Circuit
P1714 Shift Solenoid 1 Mechanical Fault
P1715 Shift Solenoid 2 Mechanical Fault
P1716 Shift Solenoid 3 Mechanical Fault
P1717 Shift Solenoid 4 Mechanical Fault
P1718 Transmission Fluid Temperature Sensor Circuit
P1719 Engine Torque Signal
P1720 Vehicle Speed Sensor 2 Signal Error
P1721 Gear 1 Incorrect Ratio
P1722 Gear 2 Incorrect Ratio
P1723 Gear 3 Incorrect Ratio
P1724 Gear 4 Incorrect Ratio
P1729 Transmission 4x4 Low Switch Error
P1735 First Gear Switch Circuit Failure
P1736 Second Gear Switch Circuit Failure
P1737 Lockup Solenoid
P1738 Shift Time Error
P1739 Slip Solenoid
P1740 Torque Converter Clutch Solenoid Mechanical Fault
P1741 Torque Converter Clutch Control Electrical Fault
P1742 Torque Converter Clutch Solenoid Shorted
P1743 Torque Converter Clutch Failed On TCIL Is On
P1744 Torque Converter Clutch Solenoid Mechanical Fault
P1745 Line Pressure Solenoid
P1746 Electronic Pressure Control Solenoid Circuit Open
P1747 Electronic Pressure Control Solenoid Circuit
P1748 Pressure Control Solenoid A
P1749 Electronic Pressure Control Solenoid Circuit Low
P1751 Transmission Shift Solenoid A Mechanical Fault
P1752 Transmission Shift Solenoid A Circuit Shorted
P1754 Transmission Coast Clutch Solenoid Electrical Fault
P1756 Transmission Shift Solenoid B Mechanical Fault
P1757 Transmission Shift Solenoid B Circuit Shorted
P1759 2-4 Brake Failsafe Valve Malfunction
P1761 Transmission Shift Solenoid 3 Mechanical Fault
P1762 Transmission SS3 SS4 OD Band Fault
P1763 Low And Reverse Brake Pressure Switch Circuit
P1764 Low And Reverse Brake Failsafe Valve Malfunction
P1765 Transmission 3-2 Timing Solenoid Valve
P1767 Torque Converter Clutch Solenoid Circuit
P1770 Clutch Solenoid Circuit
P1771 Throttle Position Sensor Circuit Open To Transmission Control Module
P1772 Throttle Position Sensor Circuit Shorted To Transmission Control Module
P1775 Torque Down Signal 1 Circuit
P1776 Torque Down Signal 2 Circuit
P1777 Torque Down Response Signal Circuit
P1780 Transmission Control Switch Circuit, Overdrive Off Switch Not Cycled During The Self Test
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
    const val JAGUAR_0 = """P1000 OBD Systems Readiness Test Not Complete
P1104 Mass Air Flow Sensor Circuit Ground
P1111 System Pass
P1121 Pedal Position Sensor A Circuit Range Performance
P1122 Pedal Position Sensor A Circuit Low Input
P1123 Pedal Position Sensor A Circuit High Input
P1136 Control Box Fan Circuit
P1137 Lack Of HO2S12 Switches Sensor Indicates Lean
P1138 Lack Of HO2S12 Switches Sensor Indicates Rich
P1143 Air Assisted Injector Control Valve Range Performance
P1144 Air Assisted Injector Control Valve Circuit
P1157 Lack Of HO2S22 Switches Sensor Indicates Lean
P1158 Lack Of HO2S22 Switches Sensor Indicates Rich
P1171 System Too Lean Banks 1 And 2 (Lean Fuel Fault)
P1172 System Too Rich Banks 1 And 2 (Rich Fuel Fault)
P1174 System Too Lean Banks 1 And 2 (Suspect HO2S)
P1175 System Too Rich Banks 1 And 2 (Suspect HO2S)
P1176 Long Term Fuel Trim Too Lean Banks 1 And 2 (FMFR)
P1177 Long Term Fuel Trim Too Rich Banks 1 And 2 (FMFR)
P1178 Long Term Fuel Trim Too Lean Banks 1 And 2 (AMFR)
P1179 Long Term Fuel Trim Too Rich Banks 1 And 2 (AMFR)
P1185 O2 Sensor Heater Circuit Open, Hardware Fault
P1186 O2 Sensor Heater Circuit Shorted, Hardware Fault
P1187 O2 Sensor Heater Circuit Open, Inferred Fault
P1188 O2 Sensor Heater Circuit Resistance
P1189 O2 Sensor Heater Circuit Low Resistance Fault 1
P1190 O2 Sensor Heater Circuit Low Resistance Fault 2
P1191 O2 Sensor Heater Circuit Open, HArdware Fault
P1192 O2 Sensor Heater Circuit Shorted
P1193 O2 Sensor Heater Circuit Open, Inferred Fault
P1194 O2 Sensor Heater Circuit Resistance Fault
P1195 O2 Sensor Heater Circuit Low Resistance Fault 1
P1196 O2 Sensor Heater Circuit Low Resistance Fault 2
P1198 Fuel Level Input Circuit High
P1199 Fuel Level Input Circuit Low
P1201 Cylinder 1 Injector Circuit Open/Shorted
P1202 Cylinder 2 Injector Circuit Open/Shorted
P1203 Cylinder 3 Injector Circuit Open/Shorted
P1204 Cylinder 4 Injector Circuit Open/Shorted
P1205 Cylinder 5 Injector Circuit Open/Shorted
P1206 Cylinder 6 Injector Circuit Open/Shorted
P1207 Cylinder 7 Injector Circuit Open/Shorted
P1208 Cylinder 8 Injector Circuit Open/Shorted
P1221 Pedal Demand Sensor B Circuit Range Performance
P1224 Electronic Throttle Control Position Error
P1226 Mechanical Guard Circuit Range Performance
P1227 Mechanical Guard Circuit Low Input
P1228 Mechanical Guard Circuit High Input
P1229 Electronic Throttle Control Circuit
P1230 Fuel Pump Relay
P1235 VSV 1/2/3 Circuit Range Performance
P1236 VSV 1 Circuit
P1237 VSV 2 Circuit
P1238 VSV 3 Circuit
P1240 Sensor Power Supply
P1241 Sensor Power Supply Low Input
P1242 Sensor Power Supply High Input
P1243 Analog Ground
P1245 Crank Signal Low Input
P1246 Crank Signal High Input
P1250 Throttle Valve Spring
P1251 Throttle Position
P1252 VSV Stuck On VA/VV
P1253 VSV Stuck On VR
P1260 Theft Detected Vehicle Immobilized
P1313 Misfire Rate Catalyst Damage Fault Bank 1
P1314 Misfire Rate Catalyst Damage Fault Bank 2
P1315 Persistent Misfire
P1316 Misfire Rate Exceeds Emissions
P1336 Crankshaft Camshaft Sensor Range Performance
P1340 Camshaft Position Sensor B Circuit
P1341 Camshaft Position Sensor B Circuit Range Performance
P1361 Ignition Coil Cylinder 1 No Activation
P1362 Ignition Coil Cylinder 2 No Activation
P1363 Ignition Coil Cylinder 3 No Activation
P1364 Ignition Coil Cylinder 4 No Activation
P1365 Ignition Coil Cylinder 5 No Activation
P1366 Ignition Coil Cylinder 6 No Activation
P1367 Ignition System Failure Group 1
P1368 Ignition System Failure Group 2
P1370 Insufficient RPM Increase During Spark Test
P1371 Ignition Coil Cylinder 1 Early Activation Fault
P1372 Ignition Coil Cylinder 2 Early Activation Fault
P1373 Ignition Coil Cylinder 3 Early Activation Fault
P1374 Ignition Coil Cylinder 4 Early Activation Fault
P1375 Ignition Coil Cylinder 5 Early Activation Fault
P1376 Ignition Coil Cylinder 6 Early Activation Fault
P1384 Variable Valve Timing Solenoid A Circuit
P1392 Variable Valve Timing Solenoid A Circuit Low Input
P1393 Variable Valve Timing Solenoid A Circuit High Input
P1396 Variable Valve Timing Solenoid B Circuit
P1397 Variable Valve Timing Solenoid B Circuit Low Input
P1398 Variable Valve Timing Solenoid B Circuit High Input
P1400 Exhaust Gas Recirculation Valve Position Control
P1401 Exhaust Gas Recirculation Valve Position Circuit
P1408 Exhaust Gas Recirculation Thermistor
P1409 Exhaust Gas Recirculation Valve Circuit
P1440 Purge Valve Stuck Open
P1441 ELC System 1
P1447 ELC System Closure Valve Flow
P1448 ELC System 2
P1453 Fuel Tank Pressure Relief Valve Malfunction
P1454 Evaporative Emission Control System Vacuum Test
P1475 Fan Relay Low Circuit
P1476 Fan Relay High Circuit
P1508 Idle Air Control Circuit Open
P1509 Idle Air Control Circuit Shorted
P1514 High Load Neutral Drive Fault
P1516 Gear Change Neutral Drive Fault
P1517 Cranking Neutral Drive Fault
P1534 Restraint Deployment Indicator Circuit
P1565 Speed Control Command Switch Out Of Range High
P1566 Speed Control Command Switch Out Range Low
P1567 Speed Control Output Circuit
P1568 Speed Control Unable To Hold Speed
P1571 Brake Switch
P1582 Electronic Throttle Monitor Data Available
P1600 Loss Of Kam Power Circuit Open
P1603 EEPROM Malfunction
P1605 Keep Alive Memory Test Failure
P1606 ECM Control Relay Output Circuit
P1607 MIL Output Circuit
P1608 Watchdog Malfunction
P1609 Internal Control Module CPU To CPU Communication Failure
P1611 Throttle Target Malfunction 1
P1612 Throttle Offset Malfunction
P1637 CAN Link ECM ABS Control Module Circuit Network
P1638 CAN Link ECM INSTM Circuit Network
P1641 Fuel Pump Primary Circuit
P1642 CAN Link Circuit
P1643 CAN Link Engine Control Module Transmission Control Module Circuit Network
P1646 Linear O2 Sensor Control Chip Bank 1
P1647 Linear O2 Sensor Control Chip Bank 2
P1648 Knock Sensor Input Chip
P1696 CAN Link Engine Control Module Cruise Control Module Circuit Network
P1697 Cruise Control Distance Control Input Circuit
P1700 Transmission Indeterminate Failure Failed To Neutral
P1720 Vehicle Speed Meter Circuit
P1722 Stall Speed
P1726 Engine Overspeed
P1730 Gear Control Malfunction 2 3 5
P1731 Inconsistent Gear Ratio
P1734 Gear Control Malfunction
P1745 Pressure Regulator 1
P1746 Pressure Regulator 2
P1747 Pressure Regulator 3
P1748 Pressure Regulator 5
P1758 Pressure Solenoid Control System Incorrect Current
P1775 Transmission System MIL Fault
P1776 Ignition Retard Request Duration
P1777 Ignition Retard Request Circuit
P1778 Transmission Reverse IP Circuit
P1779 Load Control
P1789 Ignition Supply Malfunction
P1790 Ignition Supply Malfunction
P1791 Ignition Supply Malfunction
P1792 Ignition Supply Malfunction
P1793 Ignition Supply Malfunction
P1794 Battery Voltage Circuit
P1795 Inconsistent CAN Level
P1796 CAN Controller Circuit Bus Off
P1797 CAN TCM ECM Circuit Malfunction
P1798 CAN TCM INST Circuit Malfunction"""
}
