package si.whitesmoke.obd.obd.raw

// USTVARJENO samodejno – ne urejaj ročno.
// Vir: OBDb (https://github.com/OBDb), licenca CC BY-SA 4.0 (https://creativecommons.org/licenses/by-sa/4.0/). Podatki so združeni
// po skupinah znamk, pretvorjeni v metrične enote in zapisani v drugi obliki. TA DATOTEKA je zato pod licenco CC BY-SA 4.0,
// ne pod Apache 2.0 kot ostala koda (glej NOTICE).

internal object RawData4 {
    const val HAVAL_0 = """=763/7A3///*
22A012;0:16:0.1:-20:4:c::655.25::Evaporator temperature, front
22A019;0:16:0.1:-30:4:c::655.15::Cabin temperature, front
=76C/7AC///*
220210;0:8:1.37::9:c::::Front left tire pressure;8:8::-50:4:c::::Front left tire temperature;16:8:1.37::9:c::::Front right tire pressure;24:8::-50:4:c::::Front right tire temperature;32:8:1.37::9:c::::Rear left tire pressure;40:8::-50:4:c::::Rear left tire temperature;48:8:1.37::9:c::::Rear right tire pressure;56:8::-50:4:c::::Rear right tire temperature
=782/7C2///*
226303;0:16:0.05625::16:c::::Front left wheel speed;16:16:0.05625::16:c::::Front right wheel speed;32:16:0.05625::16:c::::Rear left wheel speed;48:16:0.05625::16:c::::Rear right wheel speed
=787/7C7///*
221109;0:8::-40:4:c::::Motor temperature, generator
221110;0:16::-32768:17:cv::::Motor speed, generator;0:16:::17:scv::::Motor speed, GMCU
221111;0:8::-40:4:c::::Motor winding temperature, generator
222108;0:8::-40:4:c::::Inverter temperature
222109;0:8::-40:4:c::::Motor temperature
222110;0:16::-32768:17:cv::::Motor speed;0:16:::17:scv::::Motor speed
222111;0:8::-40:4:c::::Motor winding temperature
222304;0:16:::20:c::::Torque maximum, generator
222305;0:16::-1023:20:c::::Torque minimum, generator
222306;0:16::-1023:20:::::Torque, generator, actual
=78B/7CB///*
22E006;0:16:0.1::3:c::::HV battery voltage
22E007;0:16::1:3:c::::Cell voltages, total
22E008;0:16:::0:c::::Cell voltage, maximum
22E009;0:16:::0:c::::Cell voltage, minimum
22E00A;0:8::1::c::::Cell position, maximum voltage
22E00B;0:8::1::c::::Cell position, minimum voltage
22E088;0:8::-40:4:c::::Module temperature, maximum
22E089;0:8::-40:4:c::::Module temperature, minimum
22E0A1;0:8::-40:4:c::::Module temperature, average
22E0A4;0:16:0.2:-1200:2:c::::Battery current, bus
22E0C6;0:16:0.2:-1200:2:c::::Discharge current limit, pack
22E0C8;0:16:0.2:-1200:2:c::::Recharge current limit, pack
22E0DD;0:32:::10:c::::Sleep duration, last
22E0E4;0:8::-40:4:c::::Coolant inlet temperature, pack
22E0F1;0:16:0.1::1:c::100::Cell state of charge, maximum
22E0F2;0:16:0.1::1:c::100::Cell state of charge, minimum
22E0F4;0:16:0.1::1:c::100::State of charge
22E0F5;0:8:::1:c::100::State of health
22E0F6;0:16:0.1::31:c::::State of energy
22E114;0:16:::0:c::::Battery cell 01;16:16:::0:c::::Battery cell 02;32:16:::0:c::::Battery cell 03;48:16:::0:c::::Battery cell 04;64:16:::0:c::::Battery cell 05;80:16:::0:c::::Battery cell 06;96:16:::0:c::::Battery cell 07;112:16:::0:c::::Battery cell 08;128:16:::0:c::::Battery cell 09;144:16:::0:c::::Battery cell 10;160:16:::0:c::::Battery cell 11;176:16:::0:c::::Battery cell 12;192:16:::0:c::::Battery cell 13;208:16:::0:c::::Battery cell 14;224:16:::0:c::::Battery cell 15;240:16:::0:c::::Battery cell 16;256:16:::0:c::::Battery cell 17;272:16:::0:c::::Battery cell 18;288:16:::0:c::::Battery cell 19;304:16:::0:c::::Battery cell 20;320:16:::0:c::::Battery cell 21;336:16:::0:c::::Battery cell 22;352:16:::0:c::::Battery cell 23;368:16:::0:c::::Battery cell 24;384:16:::0:c::::Battery cell 25;400:16:::0:c::::Battery cell 26;416:16:::0:c::::Battery cell 27;432:16:::0:c::::Battery cell 28;448:16:::0:c::::Battery cell 29;464:16:::0:c::::Battery cell 30;480:16:::0:c::::Battery cell 31;496:16:::0:c::::Battery cell 32;512:16:::0:c::::Battery cell 33;528:16:::0:c::::Battery cell 34;544:16:::0:c::::Battery cell 35;560:16:::0:c::::Battery cell 36;576:16:::0:c::::Battery cell 37;592:16:::0:c::::Battery cell 38;608:16:::0:c::::Battery cell 39;624:16:::0:c::::Battery cell 40;640:16:::0:c::::Battery cell 41;656:16:::0:c::::Battery cell 42;672:16:::0:c::::Battery cell 43;688:16:::0:c::::Battery cell 44;704:16:::0:c::::Battery cell 45;720:16:::0:c::::Battery cell 46;736:16:::0:c::::Battery cell 47;752:16:::0:c::::Battery cell 48;768:16:::0:c::::Battery cell 49;784:16:::0:c::::Battery cell 50;800:16:::0:c::::Battery cell 51;816:16:::0:c::::Battery cell 52;832:16:::0:c::::Battery cell 53;848:16:::0:c::::Battery cell 54;864:16:::0:c::::Battery cell 55;880:16:::0:c::::Battery cell 56;896:16:::0:c::::Battery cell 57;912:16:::0:c::::Battery cell 58;928:16:::0:c::::Battery cell 59;944:16:::0:c::::Battery cell 60;960:16:::0:c::::Battery cell 61;976:16:::0:c::::Battery cell 62;992:16:::0:c::::Battery cell 63;1008:16:::0:c::::Battery cell 64;1024:16:::0:c::::Battery cell 65;1040:16:::0:c::::Battery cell 66;1056:16:::0:c::::Battery cell 67;1072:16:::0:c::::Battery cell 68;1088:16:::0:c::::Battery cell 69;1104:16:::0:c::::Battery cell 70;1120:16:::0:c::::Battery cell 71;1136:16:::0:c::::Battery cell 72;1152:16:::0:c::::Battery cell 73;1168:16:::0:c::::Battery cell 74;1184:16:::0:c::::Battery cell 75;1200:16:::0:c::::Battery cell 76;1216:16:::0:c::::Battery cell 77;1232:16:::0:c::::Battery cell 78;1248:16:::0:c::::Battery cell 79;1264:16:::0:c::::Battery cell 80;1280:16:::0:c::::Battery cell 81;1296:16:::0:c::::Battery cell 82;1312:16:::0:c::::Battery cell 83;1328:16:::0:c::::Battery cell 84;1344:16:::0:c::::Battery cell 85;1360:16:::0:c::::Battery cell 86;1376:16:::0:c::::Battery cell 87;1392:16:::0:c::::Battery cell 88;1408:16:::0:c::::Battery cell 89;1424:16:::0:c::::Battery cell 90;1440:16:::0:c::::Battery cell 91;1456:16:::0:c::::Battery cell 92
22E115;0:8::-40:4:c::::Battery module 1 temperature;8:8::-40:4:c::::Battery module 2 temperature;16:8::-40:4:c::::Battery module 3 temperature;24:8::-40:4:c::::Battery module 4 temperature;32:8::-40:4:c::::Battery module 5 temperature;40:8::-40:4:c::::Battery module 6 temperature
22E13D;0:16:0.2::32:c::::Discharge power limit, pack, 2 seconds
22E13E;0:16:0.2::32:c::::Discharge power limit, pack, 10 seconds
22E13F;0:16:0.2::32:c::::Recharge power limit, pack, 2 seconds
22E140;0:16:0.2::32:c::::Recharge power limit, pack, 10 seconds
22E15B;0:32:0.1::5:c::::Accumulated charge, pack, counter 1
22E15C;0:32:0.1::5:c::::Accumulated charge, pack, counter 2
=7E0/7E8///
220106;0:16:0.1::14:c::::Fuel level, liters
220107;0:16:0.023437:-273.15:4:cv::::Oil temperature;0:16:0.1:-273.15:4:cv::::Oil temperature
22010F;0:16:0.0078125::9:c::::Boost pressure, actual
220111;0:16:0.00429156::14:c::::Fuel flow
220112;0:16:0.0078125::9:c::::Boost pressure, target
220113;0:16:0.0078125::9:c::::Turbocharger inlet pressure
220114;0:16:0.023437:-273.15:4:c::::Turbocharger inlet temperature
220132;0:8::::c::::Gear position
220152;0:16:0.0156::15:sc::::Valve timing opening, intake, actual
220154;0:16:0.0078::15:sc::::Valve timing opening, intake, target
22016A;0:16:0.0078125::9:c::::Boost pressure
22016D;0:32:0.001::22:c::::Injection pulse width
220170;0:8:0.75::15:sc::::Knock retard, cylinder 1
220171;0:8:0.75::15:sc::::Knock retard, cylinder 2
220172;0:8:0.75::15:sc::::Knock retard, cylinder 3
220173;0:8:0.75::15:sc::::Knock retard, cylinder 4
220174;0:16:0.000076295109::3:cv::::Knock sensor voltage, cylinder 1;0:16:0.00007625::3:cv::::Knock sensor reference voltage cylinder 1
220175;0:16:0.000076295109::3:cv::::Knock sensor voltage, cylinder 2;0:16:0.00007625::3:cv::::Knock sensor reference voltage cylinder 2
220176;0:16:0.000076295109::3:cv::::Knock sensor voltage, cylinder 3;0:16:0.00007625::3:cv::::Knock sensor reference voltage cylinder 3
220177;0:16:0.000076295109::3:cv::::Knock sensor voltage, cylinder 4;0:16:0.00007625::3:cv::::Knock sensor reference voltage cylinder 4
22017F;0:16::::c::::Misfires, total count
220180;0:16::::c::::Misfires, cylinder 1
220181;0:16::::c::::Misfires, cylinder 3
220182;0:16::::c::::Misfires, cylinder 4
220183;0:16::::c::::Misfires, cylinder 2
221611;0:16:0.007812::1:c::::Turbocharger, target opening
221612;0:16:0.007812::1:c::::Turbocharger, actual opening
22210C;0:16:0.2::9:sc::::A/C pressure, enhanced
22002F;0:8:0.3921569::1:::::Fuel level
2200A6;0:32:::6:::::Vehicle odometer
2211A0;0:8::::::::Knock counter
2211A6;0:8:0.0882::15:::::Knock retard
221200;0:8:256:::::::Misfire current, total
221201;0:16::::::::Misfire history cylinder 1
221202;0:16::::::::Misfire history cylinder 2
221203;0:16::::::::Misfire history cylinder 3
221204;0:16::::::::Misfire history cylinder 4
221205;0:8::::::::Misfire current cylinder 2
221206;0:8::::::::Misfire current cylinder 1
221207;0:8::::::::Misfire current cylinder 3
221208;0:8::::::::Misfire current cylinder 4
22121E;0:16:10::6:::::Odometer, engine
2212C5;0:8:0.3921569::1:::::Fuel level, output
221469;0:16:0.125:-4096:9:::::A/C pressure
221602;0:8::-40:4:::::Oil temperature
221603;0:8::-40:4:::::Variable clutch pressure control, min oil temperature
221702;0:8:0.125::3:::::Battery voltage
22FD19;0:16:0.015625::9:::::Oil pressure
=7E1/7E9///
226901;0:16:10::6:::::Transmission odometer
226902;0:8:100::17:::::Transmission odd axis speed
226903;0:8:100::17:::::Transmission even axis speed
22690B;0:16:0.1:-200:9:::::Clutch 1 pressure;16:16::-2000:9:::::Odd clutch actual pressure
22690C;0:16:0.1:-200:9:::::Clutch 2 pressure;16:16::-2000:9:::::Even clutch actual pressure
22690D;0:8:100::17:::::Transmission input shaft speed
226915;0:8:4::20:s::::Engine torque;8:16::-510:20:::::Engine net torque
226925;0:8::::::::Current gear
226926;0:8::::::::Target gear
226932;0:8:16::20:::::Clutch 1 torque
226933;0:8:16::20:::::Clutch 2 torque
226934;0:8:4:-55:4:::::Clutch temperature
2269BC;0:16:::9:::::Odd clutch requested pressure
2269BD;0:16:::9:::::Even clutch requested pressure
226A0A;0:8:4:-55:4:::::Clutch temperature v2;8:16::-55:4:::::Transmission temperature, pan
226A1A;0:16:::17:::::Transmission electric pump speed
22D126;0:8::-60:4:::::Transmission fluid temperature"""
    const val JLR_0 = """=710/718///
223B03;8:8:0.01378952::12:c::::Suspension pressure front right
223B04;8:8:0.01378952::12:c::::Suspension pressure front left
223B05;8:8:0.01378952::12:c::::Suspension pressure rear right
223B06;8:8:0.01378952::12:c::::Suspension pressure rear left
223B3C;0:8::::c::::Suspension height
223B4D;0:8::::c::::Driving mode
223B71;0:8::::c::::Suspension height front
223B72;0:8::::c::::Suspension height rear
=726/72E///
220202;0:8::::c::::726 0202 raw
22DD09;0:8:::16:c::::Vehicle speed
22FD2A;0:8::::c::1::Brake
=732/73A///
22D928;0:7::::::::Gear;0:8::::c:::110:Gear selector;7:1:::25:c::::Parked?
22DA2A;0:8::::c::1::Contact ready
=733/73B///
229924;0:8:0.5:-40:4:c::::Outside temperature
22DD04;0:8::-40:4:c::::Cabin temperature
22995A;0:8:0.5:-40:4:::::Evaporator temperature
229990;0:8:12.5::9:::::Air conditioning pressure
=751/759///
222076;0:16:0.01373::12:c::::Front left tire pressure
222077;0:16:0.01373::12:c::::Front right tire pressure
222078;0:16:0.01373::12:c::::Rear right tire pressure
222079;0:16:0.01373::12:c::::Rear left tire pressure
22207A;0:16:1.372549::9:c::::Spare tire pressure
222A0A;0:8::-50:4:c::::Front left tire temperature
222A0B;0:8::-50:4:c::::Front right tire temperature
222A0C;0:8::-50:4:c::::Rear left tire temperature
222A0D;0:8::-50:4:c::::Rear right tire temperature
=753/75B///
224208;0:16:::2:c::::DC-DC, current out
22420A;0:8:0.1::3:c::::DC-DC voltage out
224837;0:16:::3:c::::DC-DC HV voltage in
22DD02;0:8:0.25::3:c::::12V battery
=754/75C///
22A0A6;72:8::::c::::Satellites in view
=760/768///
223800;0:16::-200:11:::::Front axle ride height calibration offset
223B35;0:16::-200:11:::::Calibration offset - front left height sensor
223B36;0:16::-200:11:::::Calibration offset - front right height sensor
223B37;0:16::-200:11:::::Calibration offset - rear left height sensor
223B38;0:16::-200:11:::::Calibration offset - rear right height sensor
=761/769///
22197C;0:16::::c::::197C raw
22D11C;0:8::::c::::D11C raw
=792/79A///
222A32;0:32::::::::2A32 raw
222A33;0:32::::::::2A33 raw
222A34;0:32::::::::2A34 raw
222A35;0:32::::::::2A35 raw
222A36;0:24::::::::2A36 distance counter
222A37;0:24::::::::2A37 raw
222A38;0:24::::::::2A38 raw
222A39;0:24::::::::2A39 raw
222A3A;0:24::::::::2A3A raw
222A3B;0:32::::::::2A3B raw
222A3C;0:24::::::::2A3C raw
=795/79D///
221E88;0:16::::::::1E88 raw
221E89;0:16::::::::1E89 raw
221E8A;0:8::-40:4:::150::Locking diff oil temp
=7D3/7DB///
222B12;0:16:::11:s::::Suspension height offset
223B00;0:32::::::::3B00 raw
223B01;0:32:::::::111:Ride height state
223B02;0:8::::::::3B02 byte 1;8:8::::::::3B02 byte 2;16:8::::::::3B02 byte 3;24:8::::::::3B02 byte 4
223B03;8:8:0.01378952::12:::::Suspension pressure front right
223B04;8:8:0.01378952::12:::::Suspension pressure front left
223B05;8:8:0.01378952::12:::::Suspension pressure rear right
223B06;8:8:0.01378952::12:::::Suspension pressure rear left
223B07;0:16::::::::Compressor activity
223B08;0:8::::::::3B08 raw
223B0B;0:16::::::::3B0B raw
223B3C;0:8:::::::112:Ride height mode
223B4D;0:8::::::::3B4D raw
223B71;0:8::::::::Front height sensor, inverted
223B72;0:8::::::::Rear height sensor, inverted
22D11A;0:8::::::::D11A raw
=7E0/7E8///
220317;7:1:0.003051347::7:c::::Exhaust camshaft position actuator, B - duty cycle bank 1
22033E;0:16:0.007629511::9:cv::::Boost absolute pressure raw value;0:16:::9:cv::30000::Fuel rail pressure
220396;0:16:::6:c::::Distance to next maintenance
2203DD;0:16:0.003051804::1:c::::Boost pressure actuator - controlled output
2203DF;0:16:0.001525902::1:c::::Boost pressure actuator - required
2203E6;0:8:::11:c::::Oil level
2203F2;0:8:0.09999999::14:c::::Oil volume
2203F3;0:8::-40:4:cv::120::Oil temp;0:8::-40:4:cv::::Sump oil temperature
2203F4;0:8:5::4:c::::Exhaust gas temperature sensor 1
2203F5;0:8:5::4:c::::Exhaust gas temperature sensor 2
2203F6;0:8:5::4:c::::Exhaust gas temperature sensor 3
220415;0:16:::9:c::::Engine oil pressure
220417;0:8:0.1::14:c::::Diesel particulate filter space left
220429;0:16:0.0156::4:sc::::Fuel temperature sensor A
220430;0:8:0.3921569::13:c::::Exhaust gas volumetric flow rate
220434;0:32::::c::::Distance since last DPF regen
22051C;0:8::-40:4:c::::Air charge temperature
22051D;0:8::-40:4:c::::Cylinder head temperature
220520;0:8::-40:4:c::::Intercooler outlet air temperature B1
220522;0:8::-40:4:c::::Fuel temperature a
22053B;0:8::::c::::Misfires for catalyst damage, cylinder 1;8:8::::c::::Misfires for catalyst damage, cylinder 2;16:8::::c::::Misfires for catalyst damage, cylinder 3;24:8::::c::::Misfires for catalyst damage, cylinder 4;32:8::::c::::Misfires for catalyst damage, cylinder 5;40:8::::c::::Misfires for catalyst damage, cylinder 6;64:8::::c::::Misfires for emissions failure, cylinder 1;72:8::::c::::Misfires for emissions failure, cylinder 2;80:8::::c::::Misfires for emissions failure, cylinder 3;88:8::::c::::Misfires for emissions failure, cylinder 4;96:8::::c::::Misfires for emissions failure, cylinder 5;104:8::::c::::Misfires for emissions failure, cylinder 6;128:16::::c::::Combined misfire - firing cycle counter, catalyst;144:16::::c::::Combined misfire - firing cycle counter, emission;160:16::::c::::Combined misfire - total misfire counters for catalyst damage during t;176:8::::c::::Total misfire counters for emission failure during this trip;200:8::::c::::Catalyst damage output counter, cylinder 1;208:8::::c::::Catalyst damage output counter, cylinder 2;216:8::::c::::Catalyst damage output counter, cylinder 3;224:8::::c::::Catalyst damage output counter, cylinder 4;232:8::::c::::Catalyst damage output counter, cylinder 5;240:8::::c::::Catalyst damage output counter, cylinder 6
220543;0:8::-40:4:c::::Intake air temperature B2
22057B;13:1:::7:c::::Too high oil temperature in turbocharger bearings
220598;0:16:::1:c::::Diesel particulate filter, maximum soot load - open loop
220599;21:1:::7:c::::Turbocharger temperature too high
2205A4;0:8:0.3921569::1:c::::Oil pump solenoid position
2205C8;7:1:0.01::7:c::::Exhaust gas recirculation low pressure
2205CF;0:8::::c::::Diesel exhaust fluid purge pump command
2205D0;0:8::::c::::Diesel exhaust fluid pump command
2205D6;0:8:0.3921569::1:c::::Auxiliary coolant pump, desired value
2205D9;7:1:0.003051804::7:c::::Piston cooling injector valve
2205DA;7:1:0.3921569::7:c::::Coolant pump variable flow drive position - measured
2205DB;7:1:0.0009765774::7:c::::Coolant pump variable flow drive position sensor voltage
2205DD;7:1::-40:7:c::::Cylinder temperature
2205F6;0:8::-40:4:c::::Variable valve control system oil temperature
22061B;0:16:0.01::13:sc::::Quantity correction for, cylinder 1;16:16:0.01::13:sc::::Quantity correction for, cylinder 2;32:16:0.01::13:sc::::Quantity correction for, cylinder 3;48:16:0.01::13:sc::::Quantity correction for, cylinder 4
22061F;0:16:0.001525902::13:cv::::Diesel particulate filter soot mass;0:16:0.0015259::13:cv::::Diesel particulate filter soot
221310;0:16:0.01:-40:4:c::::Engine oil temperature estimated
221E00;0:16:0.1::20:sc::::Calculated engine torque
226310;0:8::::c::::Gear display, raw count
22DD01;0:24:::6:c::::Odometer
22F401;0:32::::c::::Monitor status raw
22F403;0:8::::c:::73:Fuel system status B1;8:8::::c::::Fuel system status B2
22F404;0:8:0.3921569::1:c::::Calculated load
22F405;0:8::-40:4:c::::Coolant temp
22F406;0:8:0.78125:-100:1:c::::Short term fuel trim B1
22F407;0:8:0.78125:-100:1:c::::Long term fuel trim B1
22F408;0:8:0.78125:-100:1:c::::Short term fuel trim B2
22F409;0:8:0.78125:-100:1:c::::Long term fuel trim B2
22F40B;0:8:::9:c::::Manifold pressure
22F40C;0:16:0.25::17:c::::Engine speed
22F40D;0:8:::16:c::::Vehicle speed
22F40E;0:8:0.5:-64:15:c::::Timing advance
22F40F;0:8::-40:4:c::::Intake air temp
22F410;0:16:0.01::36:c::::Mass air flow
22F411;0:8:0.3921569::1:c::::Throttle position
22F413;0:8::::c::::O2 sensors present raw
22F415;0:8:0.005::3:c::::O2 voltage B1S2
22F41C;0:8::::c::::Emissions standard raw
22F41F;0:16:::10:c::::Run time since engine start
22F421;0:16:::6:c::::Distance with MIL on
22F423;0:16:10::9:c::::Fuel rail gauge pressure
22F42E;0:8:0.3921569::1:c::::Commanded evap purge
22F42F;0:8:0.3921569::1:c::::Fuel level
22F430;0:8::::c::::Warm-ups since codes cleared
22F431;0:16:::6:c::::Distance since codes cleared
22F433;0:8:::9:c::::Barometric pressure
22F434;0:16:0.000030517578:::c::::O2 lambda B1S1;16:16:0.00390625:-128:23:c::::O2 pump current B1S1
22F438;0:16:0.000030517578:::c::::O2 lambda B2S1;16:16:0.00390625:-128:23:c::::O2 pump current B2S1
22F43C;0:16:0.1:-40:4:c::::Catalyst temp B1S1
22F43D;0:16:0.1:-40:4:c::::Catalyst temp B2S1
22F441;0:32::::c::::Monitor status this cycle raw
22F442;0:16:0.001::3:c::::Battery voltage
22F443;0:16:0.3921569::1:c::::Absolute load
22F444;0:16:0.000030517578:::c::::Equivalence ratio
22F445;0:8:0.3921569::1:c::::Relative throttle position
22F446;0:8::-40:4:c::::Ambient air temp
22F447;0:8:0.3921569::1:c::::Absolute throttle position b
22F449;0:8:0.3921569::1:c::::Accelerator pedal d
22F44A;0:8:0.3921569::1:c::::Accelerator pedal e
22F44C;0:8:0.3921569::1:c::::Commanded throttle
22F451;0:8::::c::::Fuel type raw
22F456;0:8:0.78125:-100:1:c::::Long term secondary O2 trim B1
22F458;0:8:0.78125:-100:1:c::::Long term secondary O2 trim B2
22F466;8:16:0.03125::36:c::::Mass air flow a;24:16:0.03125::36:c::::Mass air flow b
22F467;16:8::-40:4:c::::Charge cooler coolant temp
22F468;8:8::-40:4:c::::Intake air temp sensor 1;16:8::-40:4:c::::Intake air temp sensor 2
22F470;24:16:0.03125::9:c::::Manifold pressure, fine
2203DB;0:16:0.0048828::3:::::Diesel particulate filter differential pressure sensor voltage
2203FB;0:8:0.3921569::1:::::Exhaust gas recirculation valve, commanded
220405;0:8:::9:s::::Diesel particulate filter differential pressure
22042C;0:8:0.3921569:::::::Diesel particulate filter soot concentration, g/m3
2205CA;0:8:5::4:::::Turbo exhaust gas intake temperature
2205FC;0:32:::13:::::Exhaust fluid mass
220635;0:8:0.1::13:::::Diesel particulate filter soot
221172;0:8:0.0625::3:::::Battery voltage
221670;0:16:7.8125::9:::::Fuel rail pressure
22168E;0:8:0.48::4:s::::Fuel rail temperature
2216C1;0:16:0.003051804::1:::100::Fuel tank level
2240F7;0:8::::::1::Handbrake
22D922;0:8::::::::Diesel particulate filter pressure drop measured
22DE11;0:24::::::::Distance since DPF replacement
=7E1/7E9///
221E12;0:8::::c::::Gear, commanded
221E1F;0:8::::c::::Gear engaged
221E65;0:8::::c::::Transmission fluid over temperature counter
221E66;0:8::::c::::Engine oil over temperature counter
221E68;0:8:32::17:cv::::Transmission output shaft speed;0:8::::cv::::1E68 raw
221E69;0:8::-40:4:cv::::Transmission fluid temperature;0:8::-40:4:cv::120::Gearbox temp
221E6A;0:8::::c::::1E6A raw
221E71;0:8::::c::::Engine coolant over temperature counter
221E72;0:8:32::17:c::::Turbine speed
221E7E;0:16:::13:c::::Clutch a filling pressure;16:16:::13:c::::Clutch b filling pressure;32:16:::13:c::::Clutch c filling pressure;48:16:::13:c::::Clutch d filling pressure;64:16:::13:c::::Clutch e filling pressure
221F12;0:8:2:-40:4:c::::Torque converter temperature
22201C;7:1:::7:c::::Transfer case high, 1/low, 0 range
22D9E0;0:8:4:-100:20:c::::Engine torque
22DD01;0:24::::c::::DD01 raw
22DD04;0:8::-40:4:c::::In-car temperature
221E7C;0:24:::6:::::Total distance
=7E4/7EC///
224903;0:16:::0:c::32767::Cell voltage, maximum
224904;0:16:::0:c::32767::Cell voltage, minimum
224905;0:8:0.5:-40:4:c::::Battery temperature, maximum
224906;0:8:0.5:-40:4:c::::Battery temperature, minimum
224907;0:8:0.5:-40:4:c::::Battery temperature
22490C;0:16:0.025::2:sc:-500:::Current
22490F;0:16:0.01::3:c::450::High voltage battery voltage
224910;0:16:0.01::1:c::100::State of charge
224918;0:8:0.5::1:c::100::Battery state of health, average
22DD01;0:24:::6:cv::1000000::Odometer;0:24:::6:v::::Odometer
22DD09;0:8:::16:c::::Vehicle speed
224911;0:16:::1:v::100::State of charge, minimum;0:16:0.01::1:v::100.1::State of charge, minimum
224912;0:16:::32:::80::Max discharge
224913;0:16:0.01::32:::::Battery, maximum regen
224914;0:16:::1:v::100::State of charge, maximum;0:16:0.01::1:v::100.1::State of charge, maximum
224915;0:8:0.5:::::::Battery power
224916;0:8:0.5:::::::Battery power, minimum
224917;0:8:0.5:::::::Battery power, maximum
224919;0:8:0.5::1:::100::Battery capacity, minimum
22491A;0:8:0.5::1:::100::Battery capacity, maximum
22491B;0:8::::::30::Battery coolant out
22491C;0:8:::4:::30::Battery coolant in
229924;0:8:0.5:-40:4:::::Ambient temperature
22DD00;0:32:::10:::::Elapsed
22DD04;0:8::-40:4:::::Cabin temperature
=7E5/7ED///
22FD37;8:8::::c:::108:Charging state
22FE0C;0:4::::c:::109:Charging state, vehicle;0:8::::::::Charging status;8:8::::::::Charger mode;16:8::::::::Connection status connected
22498F;0:8:2::3::200:240::Charge voltage;0:16:0.0078125::3:::::Charger input voltage;8:8:::2:::40::Charge, current
=7E6/7EE///
222808;0:16:0.065252::16:c::::Front left wheel speed;16:16:0.065252::16:c::::Front right wheel speed;32:16:0.065252::16:c::::Rear left wheel speed;48:16:0.065252::16:c::::Rear right wheel speed
222B06;0:8:::16:c::::Front left wheel speed
222B07;0:8:::16:c::::Front right wheel speed
222B08;0:8:::16:c::::Rear left wheel speed
222B09;0:8:::16:c::::Rear right wheel speed"""
    const val VOLVO_0 = """=61A/483///*
220223;8:8::-40:4:::::Charger cooling plate temperature;24:8::-40:4:::::Charger temperature;40:8::-40:4:::::Charging socket temperature
220225;16:16:0.1::2:::204.7::Charger mains current;32:16:0.1::2:::::Charging cable current code;112:16:0.1::2:::204.7::Charger HV output current
220226;16:8:0.1::3:::::Charger 12V output voltage;40:16:0.1::3:::819::Charger HV output voltage;56:16:0.1::3:::819::Charger mains voltage
22022A;24:8:::2:::::Charger current set point
=624/5A4///*
220201;16:16:0.1::3:::100::12V system voltage, hd
=720/728///
2261CC;0:24:::6:c::::Odometer at last service;24:16:6::13:c::::Total months at last service;40:16:::13:c::::Total engine running time at last service
2261D0;0:16:0.1::14:c::::Fuel level 2 of 2 ejector side saddle tank
2261D1;0:16:0.1::14:c::::Fuel level 1 of 2
22630E;0:16:::6:c::::Distance since last service;16:16:0.008333333:::c::::Months since last service;32:16:::13:c::::Engine time since last service
22D936;24:16:0.1::6:c::::Trip 1
22D937;24:16:0.1::6:c::::Trip 2
22DA10;16:8:::16:c::::Adaptive cruise set speed
22DA11;8:8:0.5:0.5:10:c::::Adaptive cruise time gap
22DA12;16:8:::16:c::::Adaptive cruise target vehicle
22DA18;8:16:5::16:c::::Traffic sign speed limit
22DD01;0:24:::6:c::::Odometer
22DD04;0:8::-40:4:c::::In-car temperature
22EE11;0:16:0.2::14:c::::Fuel level damped
22EE12;0:16:0.2::14:c::::Fuel level damped
22EEFD;0:16:::6:c::::Distance to empty
=726/72E///
223B71;0:8:0.025::3:c::::Front axle sensor
223B73;0:8:0.025::3:c::::Rear axle sensor
224025;0:16:0.5:-1000:23:c::::Quiescent current average
224027;0:16::::c::::Battery operation time since battery monitoring sensor reset, days
224028;0:8:::1:c::::Battery state of charge
224029;0:8::-40:4:c::::Battery temperature
22402A;0:8:0.05:6:3:c::::Battery voltage
224090;0:16:0.0625:-511.7:2:c::::Battery charge, amps
2240D1;0:8::::c::::Alternator control mode
224117;0:16:0.004887824::3:c::::Fuel level sensor
224118;0:16:0.004887824::3:c::::Fuel level sensor ejector side saddle tank
22411D;0:8:0.1::3:c::::Alternator charge voltage request
22412A;0:16:::3:c::::Twilight sensor
22412D;0:8::::c::::Remote key
22417E;0:8:0.1::3:c::::Secondary battery voltage
22419C;0:8::::c::::Secondary battery relay
2241A5;0:16::::c::::Battery charge balance, ah
2241A7;0:8::::c::::Battery management sensor reliable
227151;0:8::::c::::Dipped beam;8:8::::c::::High beam;16:8::::c::::Parking lights
22C150;0:8:0.015625:::c::::Boot lid sensor
22C154;0:8::::c::::Bonnet closed
22C259;0:8:0.5:::c::::Central lock
22DD01;0:24:::6:c::::Odometer
22DD04;0:8::-40:4:c::::In car temperature
22DD06;0:8::-192::c::::Power mode
22EEA2;0:8::::c::::Voltage/power sensitive loads connected
22EED2;0:8::-40:4:c::::Secondary battery temperature
22EED3;0:16:::10:c::::Secondary battery charge time
22EED4;0:8:0.1::3:c::::Secondary battery voltage latest stored
22EED5;0:16:::10:c::::Secondary battery needed charge time
22EED6;0:8:0.1::13:c::::Downtime
22EED7;0:8:0.1::3:c::::Secondary battery voltage average value
=730/738///
223301;0:8:4::13:c::::Steering wheel angle velocity
22330C;0:8:0.1:-12.7:20:c::::Steering shaft torque
224139;0:8:0.5::2:c::::Servo pump engine power consumption
22413A;0:8:20::17:c::::Servo pump speed, desired value
22413C;0:8:20::17:c::::Servo pump speed
22413D;0:8:0.1::3:c::::Servo supply voltage
22D11C;0:8::-40:4:c::::Servo control module temperature
22DD01;0:24:::6:c::::Odometer
=733/73B///
229A1B;0:16:0.015625:-100:4:::::In-car temperature
229A21;0:8:::4:::::Left seat heater
229A22;0:8:::4:::::Right seat heater
229A23;0:8:::4:::::Rear left seat heater
229A24;0:8:::4:::::Rear right seat heater
22D111;0:8:0.1::3:::::Control module power supply
22D900;0:16:0.1::1:::::Defroster damper motor wanted position
22D901;0:16:0.1::1:::::Recirculation damper motor wanted position
22D902;0:16:0.1::1:::::Left temperature damper motor wanted position
22D903;0:16:0.1::1:::::Right temperature damper motor wanted position
22D904;0:16:0.1::1:::::Air distribution damper motor wanted position
22D905;0:16:0.1::1:::::Defroster damper motor, actual position
22D906;0:16:0.1::1:::::Recirculation damper motor, actual position
22D907;0:16:0.1::1:::::Left temperature damper motor, actual position
22D908;0:16:0.1::1:::::Right temperature damper motor, actual position
22D909;0:16:0.1::1:::::Air distribution damper motor, actual position
22D918;0:8::::::::Rear defroster automatic
22D930;0:16:0.5::4:::::Temperature left setting
22D931;0:16:0.5::4:::::Temperature right setting
22D950;0:16:0.015625::1:::::Cabin fan speed, requested
22D998;0:16:0.015625:-100:4:::::Evaporator temperature
22D9FE;0:16::::::::Cold zone count
22DCF9;0:8::::::::Air quality sensor status
=736/73E///
22B112;0:8:::13:c::::Rear left distance
22B113;0:8:::13:c::::Rear right distance
22B114;0:8:::13:c::::Rear left inner distance
22B115;0:8:::13:c::::Rear right inner distance
22B116;0:8:::13:c::::Front left distance
22B117;0:8:::13:c::::Front right distance
22B118;0:8:::13:c::::Front left inner distance
22B119;0:8:::13:c::::Front right inner distance
22DD01;0:24:::6:c::::Odometer
=737/73F///
225B19;0:8:0.5:::c::::Seat buckle driver locked
225B1A;0:8:0.5:::c::::Seat buckle passenger locked
225B28;0:8:0.5:::c::::Passenger airbag cutoff switch
225B29;0:8::::c::::Passenger airbag activated
225B46;0:8::::c::::Seat buckle rear left locked
225B47;0:8::::c::::Seat buckle rear center locked
225B48;0:8::::c::::Seat buckle rear right locked
22D901;0:8:0.08::3:c::::Voltage supply
22DD01;0:24:::6:c::::Odometer
2261A5;16:8:0.03125:::::::Passenger airbag OFF lamp
=740/748///
22A4A7;0:16:0.01::3:::::Drivers door rear mirror x-axis
22A4A8;0:16:0.01::3:::::Drivers door rear mirror y-axis
22DD01;0:24:::6:::::Odometer
=741/749///
22A4A7;0:16:0.01::3:::::Passenger door rear mirror x-axis
22A4A8;0:16:0.01::3:::::Passenger door rear mirror x-axis
22DD01;0:24:::6:::::Odometer
=743/763///*
220188;0:16::::::::Service level
2201A0;0:16:::6:::::Distance at trip start
2201A2;0:24:::10:::::Time at trip start
220203;0:16:::6:::::Distance to next service
220204;0:16::::::::Days to next service
22200C;16:16:0.1:-40:4:::::Outside temperature
222104;0:24:::10:::::Trip time
=745/765///*
2125;0:8:::37:::1::Driver door locked
2174;64:16:0.75::9:::::Tire sensor 1 pressure;80:16:0.75::9:::::Tire sensor 2 pressure;96:16:0.75::9:::::Tire sensor 3 pressure;112:16:0.75::9:::::Tire sensor 4 pressure;128:8::-30:4:::::Tire sensor 1 temperature;136:8::-30:4:::::Tire sensor 2 temperature;144:8::-30:4:::::Tire sensor 3 temperature;152:8::-30:4:::::Tire sensor 4 temperature;172:1:::37:::::Tire sensor 4 battery low;173:1:::37:::::Tire sensor 3 battery low;174:1:::37:::::Tire sensor 2 battery low;175:1:::37:::::Tire sensor 1 battery low
2179;204:1:::37:::::Tire sensor 4 missing;205:1:::37:::::Tire sensor 3 missing;206:1:::37:::::Tire sensor 2 missing;207:1:::37:::::Tire sensor 1 missing
=756/75E///
222B14;0:8::::c::::Park brake switch
222B1A;8:8::::c::::Left parking brake pad;16:8::::c::::Right parking brake pad
222B20;16:16::::c::::Parking brake static use count
222B21;16:16::::c::::Parking brake dynamic use count
222B24;8:8::::c::::Parking brake normal 0 /maintenance 32
22DD01;0:24:::6:c::::Odometer
=760/768///
222B00;0:1:::7:c::::Brake light switch
222B05;0:8:0.015625:-1::c::::Traction control switch indicator
222B06;0:8:::16:c::::Front left wheel speed
222B07;0:8:::16:c::::Front right wheel speed
222B08;0:8:::16:c::::Rear left wheel speed
222B09;0:8:::16:c::::Rear right wheel speed
222B0B;0:16:0.2::13:sc::::Yaw rate signal
222B0C;0:16:::15:sc::::Lateral angle
222B0D;0:16:0.3333333::12:c::::Brake pressure
222B35;0:16:0.04::11:c::::- pedal position sensor
223302;0:16:0.1::13:sc::::Steering angle, actual value
22DD01;0:24:::6:c::::Odometer
22DD05;0:8::-40:4:c::::Outdoor temperature, BCM
22EE03;0:16:0.04375736::15:sc::::Steering wheel angle sensor offset;32:16:0.000625::12:c::::Brake pressure sensor offset;48:16:0.000008849558::26:c::::Lateral acceleration sensor offset;64:16:0.0002857143::13:c::::Yaw rate sensor offset
22EE04;0:16:0.0006844627::15:sc::::Steering wheel angle sensor stored offset;48:16:0.000000898473::26:c::::Lateral acceleration sensor stored offset
22EE07;0:8:3.6::4:c::::Front left brake disc temperature, calculated;8:8:3.6::4:c::::Front right brake disc temperature, calculated;16:8:3.6::4:c::::Rear left brake disc temperature, calculated;24:8:3.6::4:c::::Rear right brake disc temperature, calculated
22FDC6;0:8:::1:::::Indirect tire pressure monitoring low speed calibration;8:8:::1:::::Indirect tire pressure monitoring high speed calibration
=764/76C///
229969;0:8:0.08::3:::::Front camera voltage supply
22A220;0:16:::15:::::Automatic alignment offset
22A223;0:16::::::::Primary, target range, m
22D112;0:8:0.08::3:::::Voltage supply
22DD01;0:24:::6:::::Odometer
=775/77D///
22D111;0:8:0.1::3:::::Tailgate power supply
22D900;0:8::::::::Tailgate handle button
22D901;0:8::::::::Tailgate switch 1-2
22D904;0:8::::::::Tailgate hall sensor signal
22D907;0:8::::::::Tailgate opening motor
22D908;0:8::::::::Tailgate closing motor
22D909;0:16::::::::Tailgate opening position
22EE04;0:8::::::::Tailgate motor protection
=784/78C///
228012;0:16:0.005555556::15:::::Navigation altitude;80:8:::15:::::Navigation fix;104:16:::15:::::Navigation heading
228035;0:8::::::::Navigation number of satellites
22831F;0:8::::::::Infotainment ring optical fiber test
228335;0:8::::::::MOST network number of modules
22D904;0:16:0.01::3:::::Control module voltage
22D906;0:16:0.1:::s::::Display temperature
22DB01;0:8:::1:::::Display illumination intensity
22DB16;0:8::::::::MOST lock
22DD07;0:8::-99::::::Power mode
=791/799///
22D901;0:8::-1::c::::Charging
22D111;0:8:0.1::3:::::Voltage supply
=792/793///*
22503A;0:16:0.0625:-200:2:::::Mains current, phase 2
22503B;0:16:0.0625:-200:2:::::Mains current, phase 3
22503F;0:16:0.5::3:::::Mains voltage, phases 1-2
225041;0:16:0.5::3:::::Mains voltage, phases 2-3
225042;0:16:0.5::3:::::Mains voltage, phases 3-1
225049;0:16:0.0078125:10:43:::::Mains frequency
22504A;0:16:0.001:-20:32:::::Mains active power
225062;0:16:0.001:-32.768::::::Mains ground resistance
225064;0:8::::::::Leakage diagnostic code
225065;0:16:0.001:-32.768::::::Leakage DC current
225066;0:16:0.001:-32.768::::::Leakage current, 10 kilohertz
225067;0:16:0.001:-32.768::::::Leakage high-frequency current
225068;0:16:0.001:-32.768::::::Leakage low-frequency current
225070;0:16:0.001:-32.768::::::Mains current limit
227303;0:16:0.1::3:::5990.4::Charger mains voltage;48:16:0.1::2:::5990.4::Charger mains current, phase 1;64:16:0.1::2:::5990.4::Charger mains current, phase 2;96:16:0.0005::32:::29.952::Charger power 1;112:16:0.0005::32:::29.952::Charger power 2
=793/79B///
22DD01;0:24:::6:c::::Odometer
=794/79C///
22DD01;0:24:::6:c::::Odometer
=795/79D///
222B06;0:8:::16:c::::Front left wheel speed
222B07;0:8:::16:c::::Front right wheel speed
222B08;0:8:::16:c::::Rear left wheel speed
222B09;0:8:::16:c::::Rear right wheel speed
221944;0:16:0.1::13:::::All-wheel drive coupling pressure
221945;0:16:::23:::::All-wheel drive coupling current
221946;0:16:::23:::::All-wheel drive coupling current
22D116;0:8:::4:s::::All-wheel drive coupling module temperature sensor 1
22D900;0:8:::4:s::::All-wheel drive coupling module temperature sensor 2
22D930;0:16:::20:::::All-wheel drive coupling rear axle torque
22D953;0:16:::20:::::All-wheel drive coupling rear axle torque, requested
22D956;0:16:8:-16376:20:::::Input torque, requested
22D962;0:16:8:-16376:20:::::Input torque calculated
22DD01;0:24:::6:::::All-wheel drive coupling distance
22DD02;0:8:0.25::3:::::All-wheel drive coupling module voltage
22FD04;0:8::-60:4:::::All-wheel drive coupling oil temperature
=797/79F///
22DD01;0:24:::6:c::::Odometer
=79B/7BB///*
2102;0:32::::::::HV contactor cycles remaining;32:32::::::::HV contactor cycles, maximum
2104;0:16:0.015625::4:s::::HV battery temperature, minimum;16:16:0.015625::4:s::::HV battery temperature, maximum;32:16:0.015625::4:s::::HV battery temperature, average
2107;0:16:0.0009765625::3:::::Lowest cell voltage;16:16:0.0009765625::3:::::Highest cell voltage;32:16:0.015625::3:::::HV link voltage;48:16:0.015625::3:::::Sum of cell voltages;64:16:0.015625::3:::::HV battery voltage;80:16:-0.03125::2:s::::HV battery current;96:8::::::3::HV contactor state;104:8:::37:::1::HV plug interlock closed;112:8:::37:::1::Service interlock closed;136:16:0.5::17:::::Motor speed;168:8::::::7::Battery operating mode;176:8:0.125::3:::::12V supply voltage, battery controller
2108;0:16:0.01::3:::::HV battery open-circuit voltage;16:16:0.0625::1:::::Real state of charge, minimum;32:16:0.0625::1:::::Real state of charge, maximum;48:16:0.0625::1:::::State of charge;64:16:0.0625::1:::::Capacity loss;80:16:0.002777778::5:::::Initial capacity;96:16:0.002777778::5:::::Estimated capacity;112:8::::::4::Open-circuit voltage state
2125;0:8::::::3::State of charge recalibration state;8:16:0.0625::1:::::State of charge, displayed
2141;0:16:0.0009765625::3:::::Cell 1 voltage;16:16:0.0009765625::3:::::Cell 2 voltage;32:16:0.0009765625::3:::::Cell 3 voltage;48:16:0.0009765625::3:::::Cell 4 voltage;64:16:0.0009765625::3:::::Cell 5 voltage;80:16:0.0009765625::3:::::Cell 6 voltage;96:16:0.0009765625::3:::::Cell 7 voltage;112:16:0.0009765625::3:::::Cell 8 voltage;128:16:0.0009765625::3:::::Cell 9 voltage;144:16:0.0009765625::3:::::Cell 10 voltage;160:16:0.0009765625::3:::::Cell 11 voltage;176:16:0.0009765625::3:::::Cell 12 voltage;192:16:0.0009765625::3:::::Cell 13 voltage;208:16:0.0009765625::3:::::Cell 14 voltage;224:16:0.0009765625::3:::::Cell 15 voltage;240:16:0.0009765625::3:::::Cell 16 voltage;256:16:0.0009765625::3:::::Cell 17 voltage;272:16:0.0009765625::3:::::Cell 18 voltage;288:16:0.0009765625::3:::::Cell 19 voltage;304:16:0.0009765625::3:::::Cell 20 voltage;320:16:0.0009765625::3:::::Cell 21 voltage;336:16:0.0009765625::3:::::Cell 22 voltage;352:16:0.0009765625::3:::::Cell 23 voltage;368:16:0.0009765625::3:::::Cell 24 voltage;384:16:0.0009765625::3:::::Cell 25 voltage;400:16:0.0009765625::3:::::Cell 26 voltage;416:16:0.0009765625::3:::::Cell 27 voltage;432:16:0.0009765625::3:::::Cell 28 voltage;448:16:0.0009765625::3:::::Cell 29 voltage;464:16:0.0009765625::3:::::Cell 30 voltage;480:16:0.0009765625::3:::::Cell 31 voltage;496:16:0.0009765625::3:::::Cell 32 voltage;512:16:0.0009765625::3:::::Cell 33 voltage;528:16:0.0009765625::3:::::Cell 34 voltage;544:16:0.0009765625::3:::::Cell 35 voltage;560:16:0.0009765625::3:::::Cell 36 voltage;576:16:0.0009765625::3:::::Cell 37 voltage;592:16:0.0009765625::3:::::Cell 38 voltage;608:16:0.0009765625::3:::::Cell 39 voltage;624:16:0.0009765625::3:::::Cell 40 voltage;640:16:0.0009765625::3:::::Cell 41 voltage;656:16:0.0009765625::3:::::Cell 42 voltage;672:16:0.0009765625::3:::::Cell 43 voltage;688:16:0.0009765625::3:::::Cell 44 voltage;704:16:0.0009765625::3:::::Cell 45 voltage;720:16:0.0009765625::3:::::Cell 46 voltage;736:16:0.0009765625::3:::::Cell 47 voltage;752:16:0.0009765625::3:::::Cell 48 voltage
2142;0:16:0.0009765625::3:::::Cell 49 voltage;16:16:0.0009765625::3:::::Cell 50 voltage;32:16:0.0009765625::3:::::Cell 51 voltage;48:16:0.0009765625::3:::::Cell 52 voltage;64:16:0.0009765625::3:::::Cell 53 voltage;80:16:0.0009765625::3:::::Cell 54 voltage;96:16:0.0009765625::3:::::Cell 55 voltage;112:16:0.0009765625::3:::::Cell 56 voltage;128:16:0.0009765625::3:::::Cell 57 voltage;144:16:0.0009765625::3:::::Cell 58 voltage;160:16:0.0009765625::3:::::Cell 59 voltage;176:16:0.0009765625::3:::::Cell 60 voltage;192:16:0.0009765625::3:::::Cell 61 voltage;208:16:0.0009765625::3:::::Cell 62 voltage;224:16:0.0009765625::3:::::Cell 63 voltage;240:16:0.0009765625::3:::::Cell 64 voltage;256:16:0.0009765625::3:::::Cell 65 voltage;272:16:0.0009765625::3:::::Cell 66 voltage;288:16:0.0009765625::3:::::Cell 67 voltage;304:16:0.0009765625::3:::::Cell 68 voltage;320:16:0.0009765625::3:::::Cell 69 voltage;336:16:0.0009765625::3:::::Cell 70 voltage;352:16:0.0009765625::3:::::Cell 71 voltage;368:16:0.0009765625::3:::::Cell 72 voltage;384:16:0.0009765625::3:::::Cell 73 voltage;400:16:0.0009765625::3:::::Cell 74 voltage;416:16:0.0009765625::3:::::Cell 75 voltage;432:16:0.0009765625::3:::::Cell 76 voltage;448:16:0.0009765625::3:::::Cell 77 voltage;464:16:0.0009765625::3:::::Cell 78 voltage;480:16:0.0009765625::3:::::Cell 79 voltage;496:16:0.0009765625::3:::::Cell 80 voltage;512:16:0.0009765625::3:::::Cell 81 voltage;528:16:0.0009765625::3:::::Cell 82 voltage;544:16:0.0009765625::3:::::Cell 83 voltage;560:16:0.0009765625::3:::::Cell 84 voltage;576:16:0.0009765625::3:::::Cell 85 voltage;592:16:0.0009765625::3:::::Cell 86 voltage;608:16:0.0009765625::3:::::Cell 87 voltage;624:16:0.0009765625::3:::::Cell 88 voltage;640:16:0.0009765625::3:::::Cell 89 voltage;656:16:0.0009765625::3:::::Cell 90 voltage;672:16:0.0009765625::3:::::Cell 91 voltage;688:16:0.0009765625::3:::::Cell 92 voltage;704:16:0.0009765625::3:::::Cell 93 voltage;720:16:0.0009765625::3:::::Cell 94 voltage;736:16:0.0009765625::3:::::Cell 95 voltage;752:16:0.0009765625::3:::::Cell 96 voltage
2161;48:16:0.002777778::5:s::::Usable capacity, full;64:8:0.5::1:::::State of health;72:32:::6:::::Distance, battery controller
=7C0/7C8///
22D904;7:1:::7:::::Diesel particulate filter additive pump
=7E0/7E8///
22033E;0:16:0.007633588:-0.053435:9:c::::Boost pressure after turbocharger
220341;0:8:0.625:-40:4:c::::Boost air temperature
220707;0:8:0.3921569::1:c::::Grill shutter open
22D900;0:16:0.2::9:c::::Air conditioning pressure
22D909;0:8::::c::::Air conditioning relay
22D916;0:16:0.1:::c::::Air flow/cycle, mg/s
22D91C;0:16:0.001::4:c::::M3 IAT, MAF
22D91F;0:16:0.1::13:c::::Air mass, desired
22D924;0:16:0.01::2:c::::Alternator, amps
22D941;0:16:0.1::9:c::::Boost pressure
22D943;0:8:0.3921569:::c::::Brake switch
22D94F;0:8::::c::::System relay
22D950;0:8::::c::::Starter relay
22D953;0:8::::c::::Battery relay
22D95B;0:8::::c::::Coolant pump relay
22D96C;0:16:0.01::1:c::::M3 EGR DC
22D96D;0:16:0.01::1:c::::Exhaust gas recirculation valve, commanded position II
22D99C;0:16:0.1:-273:4:sc::::Fuel temperature
22D9A0;16:16:0.01::1:c::::Glow plugs
22D9A1;0:8::-60:4:c::::Transmission fluid temperature, variant 3
22D9AB;0:16:0.1:-273.14:4:sc::::Intake air temperature, manifold sensor
22D9B8;0:8:0.625:-40:4:c::::Control module temperature
22D9DC;0:16:0.1:-273.14:4:c::::Engine oil temperature
22D9E4;0:16:0.1::9:c::::Boost pressure, desired value
22D9EE;0:16:::23:c::::Fuel pressure regulator valve current
22D9F2;0:16:0.01::13:c::::Diesel particulate filter soot;16:16:0.0001::18:c::::M3 DPF soot
22D9F3;0:16:::13:c::::M3 diff.press.
22D9F9;0:16:0.1:-273.14:4:c::::Diesel particulate filter temperature
22D9FF;0:16:100::13:c::::Fuel pressure nominal value
22DA03;0:16::::c::::Misfire catalytic damage total - petrol
22DA04;0:16::::c::::Misfire emission related total - petrol
22DA12;0:8::::c::::Starter relay 1
22DA40;0:8::::sc::::Gear, AT position
22DA59;0:16:0.1::22:c::::Front oxygen sensor heating
22DAAD;0:16:0.01::1:scv::::Exhaust gas recirculation valve position sensor;0:16:::1:v::::Exhaust gas recirculation valve position sensor
22DAB6;0:16::::c::::Cylinder 1 misfire average;16:16::::c::::Cylinder 2 misfire average;32:16::::c::::Cylinder 3 misfire average;48:16::::c::::Cylinder 4 misfire average;64:16::::c::::Cylinder 5 misfire average;80:16::::c::::Cylinder 6 misfire average;96:16::::c::::Cylinder 7 misfire average;112:16::::c::::Cylinder 8 misfire average
22DAC8;0:16:::13:sc::::Diesel particulate filter pressure
22DAD2;0:16:0.01::1:c::::Exhaust gas recirculation cooler bypass actuator position
22DAD5;0:16:0.01::1:c::::Fuel volume control valve
22DC00;0:16:0.01220852::1:c::::Turbo control valve, bypass or variable nozzle
22DC01;0:16:0.01::1:cv::::Exhaust gas recirculation valve, commanded position;0:16:::1:v::::Exhaust gas recirculation valve, commanded position
22DC02;0:16:0.01::1:c::::Fan
22DC10;0:16:0.01220852::1:c::::Turbo control valve wastegate
22DC13;0:16:0.01::1:c::::Fuel volume control valve
22DC14;0:8::::c::::Fuel filter heater
22DD01;0:24:::6:c::::Odometer
22EE84;0:8::::c::::Supercharger clutch, requested position
22EEEB;0:8::::c::::Starter relay 2
22EF44;0:16:0.1::9:sc::::Start/stop brake booster pressure
22EF4E;0:16:0.1::9:c::::Engine oil pressure
22EF51;0:8::::c::::Start/stop battery relay
22EF52;0:8::::c::::Start/stop secondary battery relay
22EF59;0:16:0.01::1:c::::Fuel pump low pressure side duty cycle
22F404;0:8:0.3921569::1:c::::Calculated load
22F40E;0:8:0.5:-64::c::::Ignition angle before top dead center
22F40F;0:8::-40:4:c::::M3 IAT, butterfly
22F411;0:8:0.3921569::1:c::::Throttle absolute position
22F41F;0:16:::10:c::::Time since engine start
22F423;0:16:100::13:c::::Fuel pressure
22F42F;0:8:0.3921569::1:c::::Fuel level input
22F443;0:16:0.3921569::1:c::::Load
22F449;0:8:0.3921569::1:c::::Accelerator pedal position
22F44A;0:8:0.3921569::1:c::::M3 APP, CAN
22F6A2;96:8::::c::::Cylinder 1 misfire
22F6A3;96:8::::c::::Cylinder 2 misfire
22F6A4;96:8::::c::::Cylinder 3 misfire
22F6A5;96:8::::c::::Cylinder 4 misfire
22DB35;0:8::::::::Fuel filter heater
22DB77;0:16:0.1::22:::::Rear oxygen sensor heating
22EE7F;0:8:::1:::::Exhaust gas recirculation bypass valve
=7E1/7E9///
221E14;0:16::::scv::::A/T converter, raw signed count;0:16:::1:v::::A/T converter
221E16;0:16:0.0002441406:::c::::AT, actual gear ratio
221E19;0:16:0.001:::c::::Transmission expected gear ratio
221E1B;0:16:::17:c::::Slave A/T
221E1E;0:16:::23:c::::Transmission line pressure solenoid current, requested
221E24;0:8::::c::::Transmission fixed lock-up
221E2F;0:16:::17:c::::Leading A/T
221E3F;0:16:0.25::4:sc::::Transmission fluid temperature
221E40;0:16:::23:c::::Transmission line pressure solenoid current
221E41;0:16:::23:c::::Torque converter lock-up solenoid current, requested
221E42;0:16:::23:c::::Transmission linear pressure solenoid SLC1, requested, current
221E43;0:16:::23:c::::Transmission linear pressure solenoid SLC2, requested, current
221E44;0:16:::23:c::::Transmission linear pressure solenoid SLC3, requested, current
221E45;0:16:::23:c::::Transmission linear pressure solenoid SLB1, requested, current
221E47;0:16:::23:c::::Torque converter lock-up solenoid current
221E48;0:16:::23:c::::Transmission linear pressure solenoid SLC1 current
221E49;0:16:::23:c::::Transmission linear pressure solenoid SLC2 current
221E4A;0:16:::23:c::::Transmission linear pressure solenoid SLC3 current
226310;0:8::::c::::Transmission gear selector p, 0 r, 1 n, 2 d, 3
22D904;0:16:::4:sc::::Transmission fluid temperature, variant 2
22D910;0:16:::23:c::::SLC3 current
22DA34;0:16:0.0002441406:::c::::Gear ratio, actual
22DA3B;0:16:::4:sc::::Transmission fluid temperature, variant 2
22DA3C;0:8:0.3333333:-0.333333::c::::Transmission lock-up function
22DA47;0:16:0.001:::c::::Gear ratio expected
22DA49;0:16:::23:c::::Transmission line pressure solenoid current, requested
22DA4A;0:16:::23:c::::Transmission line pressure solenoid current
22DA4B;0:16:::23:c::::Torque converter lock-up solenoid, requested
22DA4C;0:16:::23:c::::Torque converter lock-up solenoid
22DA4D;0:16:::23:c::::Transmission linear pressure solenoid SL1, requested, current
22DA4E;0:16:::23:c::::Transmission linear pressure solenoid SL1 current
22DA4F;0:16:::23:c::::Transmission linear pressure solenoid SL2, requested, current
22DA50;0:16:::23:c::::Transmission linear pressure solenoid SL2 current
22DA51;0:16:::23:c::::Transmission linear pressure solenoid SL3, requested, current
22DA52;0:16:::23:c::::Transmission linear pressure solenoid SL3 current
22DCE4;0:8::::c::::Transmission kickdown
22DCEA;0:8:0.5:::c::::Transmission selector
22DCF0;0:16:0.1::20:c::::Transmission torque limiting
22DD01;0:24:::6:c::::Odometer
22DD02;0:8:0.25::3:c::::Transmission control module supply voltage
22DD81;8:8::::c::::Transmission gear
22DD89;0:8::::c::::Transmission solenoid S1 status
22DD8A;0:8::::c::::Transmission solenoid S2 status
22DD8D;0:16:0.1::20:sc::::Transmission torque
22DD8E;0:16:0.1::1:c::::Accelerator pedal position
22DF08;0:8:0.003921569:::c::::Transmission start lock - start approved
22E504;0:8::::c::::Brake pedal position
22D90C;0:16:::23:::::SLC1 current
22D90F;0:16:::23:::::SLC2 current
=7E3/7EB///
229A03;0:8:0.1::3:::::Fuel heater fan adjustment
229A04;0:8:0.3921569::1:::::Glow plug pulse ratio
229A06;0:8::::::::Combustion air fan
229A08;0:8::::::::Operating state
229A0B;0:16:::13:::::Burning time, hours;16:8::::::::Burning time, minutes
229A0C;0:16:::13:::::Running time, hours;16:8::::::::Running time, minutes
229A0D;0:16::::::::Counter
229A0E;0:16::::::::Parking heater counter
229A0F;0:16::::::::Supplementary heater counter
22DD04;0:8::-40:4:::::In car temperature
22DD06;0:8::::::::Power mode
22F405;0:8::-40:4:::::Water temperature
=7E4/7EC///
223022;0:8::::::::DC/DC activation request
223023;0:8:0.05:12:3:::::DC/DC voltage request
223024;0:8:0.1:4:3:::::DC/DC output voltage
223025;0:8:0.1::2:::::DC/DC output current
22320C;0:16:0.005::31:::::HV battery available energy
223301;0:8:0.06:6:3:::::Power distribution 12V voltage
22339D;4:4:::37:::1::Charging plug detected
223451;0:8::::::::Raw first byte of 7E4 22 3451
223494;0:16:10::30:::::DC/DC output power
223495;0:8:0.390625::1:::::DC/DC load
2234CB;0:8:2::1:::100::Cabin blower command
=7E5/7ED///
222005;0:8:0.1015686::3:::::Auxiliary battery voltage
222006;0:16:0.019531::3:::::Terminal 87 feedback
222041;0:16::::s::::Vacuum pump pressure 1
222043;0:16::::s::::Vacuum pump pressure 2
222047;0:16:0.125::4:::::Coolant temperature
222308;0:8:0.1::3:::::Coolant pump voltage
222309;8:8:0.2::2:::::Coolant pump current
22230A;0:8::-50:4:::::Coolant pump temperature
222526;0:16:0.125::4:s::100::HV battery coolant temperature
223008;7:1:::7:::::Terminal 15 status
226050;0:16:0.01::1:::100::HV battery state of charge
226053;0:16:0.1::2:s::100::HV battery amperage
226071;0:16:0.025::3:::100::DC converter requested voltage
226075;0:16:0.025::3:::100::HV battery voltage
226308;0:8:0.5::1:::::Battery age condition
226309;0:16:::29:::::Coolant pump operating time
22630A;0:16:::29:::::Cooling fan operating time
226321;0:16:::29:::::Battery heater operating time
226502;0:32:::6:::1000::HV battery remaining distance
226504;0:16:::6:::::Distance to next service
22D027;7:1:::7:::::Terminal 87 status
22D032;0:8:0.3921569::1:::::Coolant pump speed
22D041;0:8:0.3921569::1:::::Cooling fan speed
22D302;0:8:::7:::1::Battery heater on
=7E7/7EF///
220201;0:16:0.015625::4:s::::HV battery temperature
220202;0:16:0.015625::4:s::::Battery module 1 temperature;16:16:0.015625::4:s::::Battery module 2 temperature;32:16:0.015625::4:s::::Battery module 3 temperature;48:16:0.015625::4:s::::Battery module 4 temperature;64:16:0.015625::4:s::::Battery module 5 temperature;80:16:0.015625::4:s::::Battery module 6 temperature;96:16:0.015625::4:s::::Battery module 7 temperature;112:16:0.015625::4:s::::Battery module 8 temperature;128:16:0.015625::4:s::::Battery module 9 temperature
220203;0:16:0.03125::2:s::::HV battery current
220204;64:16:0.015625::3:::::HV battery voltage
220207;0:16::1500:0:::::Cell voltage reference, maximum;16:16::1500:0:::::Cell voltage reference, minimum;32:16:::0:::::Cell voltage reference, average
220208;0:16:0.001::3:::::Cell 1 voltage;16:16:0.001::3:::::Cell 2 voltage;32:16:0.001::3:::::Cell 3 voltage;48:16:0.001::3:::::Cell 4 voltage;64:16:0.001::3:::::Cell 5 voltage;80:16:0.001::3:::::Cell 6 voltage;96:16:0.001::3:::::Cell 7 voltage;112:16:0.001::3:::::Cell 8 voltage;128:16:0.001::3:::::Cell 9 voltage;144:16:0.001::3:::::Cell 10 voltage;160:16:0.001::3:::::Cell 11 voltage;176:16:0.001::3:::::Cell 12 voltage;192:16:0.001::3:::::Cell 13 voltage;208:16:0.001::3:::::Cell 14 voltage;224:16:0.001::3:::::Cell 15 voltage;240:16:0.001::3:::::Cell 16 voltage;256:16:0.001::3:::::Cell 17 voltage;272:16:0.001::3:::::Cell 18 voltage;288:16:0.001::3:::::Cell 19 voltage;304:16:0.001::3:::::Cell 20 voltage;320:16:0.001::3:::::Cell 21 voltage;336:16:0.001::3:::::Cell 22 voltage;352:16:0.001::3:::::Cell 23 voltage;368:16:0.001::3:::::Cell 24 voltage;384:16:0.001::3:::::Cell 25 voltage;400:16:0.001::3:::::Cell 26 voltage;416:16:0.001::3:::::Cell 27 voltage;432:16:0.001::3:::::Cell 28 voltage;448:16:0.001::3:::::Cell 29 voltage;464:16:0.001::3:::::Cell 30 voltage;480:16:0.001::3:::::Cell 31 voltage;496:16:0.001::3:::::Cell 32 voltage;512:16:0.001::3:::::Cell 33 voltage;528:16:0.001::3:::::Cell 34 voltage;544:16:0.001::3:::::Cell 35 voltage;560:16:0.001::3:::::Cell 36 voltage;576:16:0.001::3:::::Cell 37 voltage;592:16:0.001::3:::::Cell 38 voltage;608:16:0.001::3:::::Cell 39 voltage;624:16:0.001::3:::::Cell 40 voltage;640:16:0.001::3:::::Cell 41 voltage;656:16:0.001::3:::::Cell 42 voltage;672:16:0.001::3:::::Cell 43 voltage;688:16:0.001::3:::::Cell 44 voltage;704:16:0.001::3:::::Cell 45 voltage;720:16:0.001::3:::::Cell 46 voltage;736:16:0.001::3:::::Cell 47 voltage;752:16:0.001::3:::::Cell 48 voltage;768:16:0.001::3:::::Cell 49 voltage;784:16:0.001::3:::::Cell 50 voltage;800:16:0.001::3:::::Cell 51 voltage;816:16:0.001::3:::::Cell 52 voltage;832:16:0.001::3:::::Cell 53 voltage;848:16:0.001::3:::::Cell 54 voltage;864:16:0.001::3:::::Cell 55 voltage;880:16:0.001::3:::::Cell 56 voltage;896:16:0.001::3:::::Cell 57 voltage;912:16:0.001::3:::::Cell 58 voltage;928:16:0.001::3:::::Cell 59 voltage;944:16:0.001::3:::::Cell 60 voltage;960:16:0.001::3:::::Cell 61 voltage;976:16:0.001::3:::::Cell 62 voltage;992:16:0.001::3:::::Cell 63 voltage;1008:16:0.001::3:::::Cell 64 voltage;1024:16:0.001::3:::::Cell 65 voltage;1040:16:0.001::3:::::Cell 66 voltage;1056:16:0.001::3:::::Cell 67 voltage;1072:16:0.001::3:::::Cell 68 voltage;1088:16:0.001::3:::::Cell 69 voltage;1104:16:0.001::3:::::Cell 70 voltage;1120:16:0.001::3:::::Cell 71 voltage;1136:16:0.001::3:::::Cell 72 voltage;1152:16:0.001::3:::::Cell 73 voltage;1168:16:0.001::3:::::Cell 74 voltage;1184:16:0.001::3:::::Cell 75 voltage;1200:16:0.001::3:::::Cell 76 voltage;1216:16:0.001::3:::::Cell 77 voltage;1232:16:0.001::3:::::Cell 78 voltage;1248:16:0.001::3:::::Cell 79 voltage;1264:16:0.001::3:::::Cell 80 voltage;1280:16:0.001::3:::::Cell 81 voltage;1296:16:0.001::3:::::Cell 82 voltage;1312:16:0.001::3:::::Cell 83 voltage;1328:16:0.001::3:::::Cell 84 voltage;1344:16:0.001::3:::::Cell 85 voltage;1360:16:0.001::3:::::Cell 86 voltage;1376:16:0.001::3:::::Cell 87 voltage;1392:16:0.001::3:::::Cell 88 voltage;1408:16:0.001::3:::::Cell 89 voltage;1424:16:0.001::3:::::Cell 90 voltage;1440:16:0.001::3:::::Cell 91 voltage;1456:16:0.001::3:::::Cell 92 voltage;1472:16:0.001::3:::::Cell 93 voltage
220209;0:16:::19:::::HV isolation resistance;16:8::::::::HV DC fault code
22030B;8:24::::::::HV contactor cycles remaining
22030C;8:24::::::::HV contactor cycles, maximum
220310;8:24:::10:::::Time with HV off;80:8::::::::State of health, raw;104:16:0.0002777778::5:::::Cell capacity, maximum;136:16:0.0002777778::5:::::Cell capacity, minimum;152:16:0.0002777778::5:::::Cell capacity, average
22D000;0:8::::::::HV contactor state
=D01601/1EC02E80/1D//*
222B06;0:8:::16:::::Front left wheel speed
222B07;0:8:::16:::::Front right wheel speed
222B08;0:8:::16:::::Rear left wheel speed
222B09;0:8:::16:::::Rear right wheel speed
=D01602/1EC04E80/1D//*
220303;0:16:0.001::12:c::::Compressor inlet sensor pressure;16:16:0.01:-40:4:c::::Compressor inlet sensor temperature
220329;0:16:0.001::12:c::::Compressor outlet sensor pressure;16:16:0.01:-40:4:c::::Compressor outlet sensor temperature
22032B;0:16:0.01:-40:4:c::::High voltage coolant heater A, inlet temperature;16:16:0.01:-40:4:c::::High voltage coolant heater A, outlet temperature
22032F;16:8:50::17:c::::Air conditioning compressor module a speed;24:8::::c::::Air conditioning compressor module a status
220331;0:8:0.5::2:c::::Air conditioning compressor module A current
=D01630/1EC60E80/1D//*
22033E;0:16:0.01::9:c::::Boost air pressure after turbocharger
220341;0:8:0.625:-40:4:c::::Boost air temperature
22D9EE;7:1:::7:c::::Turbo bypass valve opened
22DC80;0:8:0.3921569::1:c::::Wastegate position
22EE34;0:16:2::9:sc::::Air conditioning pressure
22EE36;0:16:0.1:-273.14:4:c::::Compressor inlet sensor temperature
22EE37;0:16:::9:sc::::Engine oil pressure
22EE38;0:16:0.1:-273.14:4:c::::Compressor outlet sensor temperature
22EE3E;0:16:0.007812::9:c::::Charge air pressure
22EE40;0:16:0.1:-273.14:4:c::::Water cooled condenser outlet sensor temperature
22EE46;0:16:0.1:-273.14:4:c::::External temperature sensor, HV battery cooling module
22EE47;0:16:0.1:-273.14:4:c::::Outside heat exchanger outlet sensor temperature
22EE48;0:32:::13:sc::::Outside heat exchanger outlet sensor pressure
22EE4F;0:16:0.0005::13:c::::Fuel high pressure
22EE57;0:16:0.1::9:sc::::Fuel low pressure
22EE58;0:16:0.1:-273.14:4:c::::Engine oil temperature
22EE62;0:16:0.01::1:c::::Radiator cooling fan 1, requested speed
22EE6F;0:8:0.3921569::1:::::Accelerator pedal position;0:16:0.01::1:c::::Engine coolant fan
22EF71;0:8:::17:sc::::High voltage motor coolant pump;16:16::::c::::Misfires, cylinder 3;32:16::::c::::Misfires, cylinder 2
22EF73;0:16:::4:sc::::High voltage ED coolant temperature 2
=D01631/1EC62E80/1D//*
222B06;0:8:::16:c::::Front left wheel speed
222B07;0:8:::16:c::::Front right wheel speed
222B08;0:8:::16:c::::Rear left wheel speed
222B09;0:8:::16:c::::Rear right wheel speed
22FEE7;0:16:0.1::4:c::::Front left brake disc temperature;16:16:0.1::4:c::::Front right brake disc temperature;32:16:0.1::4:c::::Rear left brake disc temperature;48:16:0.1::4:c::::Rear right brake disc temperature
=D01632/1EC64E80/1D//*
22D900;0:16:0.1::4:scv::::Transmission fluid temperature;0:16:1000::4:sv::::Transmission fluid temperature
22D926;0:16:::4:sc::::Clutch 1 temperature
22D940;0:16:::4:sc::::Clutch 2 temperature
22D96B;0:16:::4:sc::::Clutch actuator 1 temperature
22D974;0:16:::4:sc::::Clutch actuator 2 temperature
22DA34;0:16:0.000244:::c::::Gear ratio, actual
22DA38;0:16:::17:c::::Driven shaft speed
22DA3B;0:16:::4:sc::::Transmission fluid temperature
22DA3C;0:8::::c::::Torque converter lock
22DA47;0:16:0.001:::c::::Gear ratio, requested
22DA85;8:8::::c::::Gear
22DA89;0:16:0.1:-512:20:c::::Engine torque
22DD01;0:24:::6:c::::Odometer
22D90D;0:16:0.01::4:::::Transmission fluid temperature
=D01634/1EC68E80/1D//*
22EE15;0:16:0.1::2:c::::Main charger current
22EE16;0:16:0.01::2:c::::DC charger current
22EE17;0:16:0.1::3:c::::DC charger voltage
22EE19;0:8:::4:sc::::On-board charger module temperature
22EE1C;0:16:::3:c::::Main charger voltage
22EE1D;0:8::::c::::Charging state
22EE8C;0:8::::cv:::115:Charging socket lock;0:8::::cv::::Charging socket, locked
22EE8D;0:16:0.1:-410:2:c::::Charger cable current
22EEB6;0:16:::21:c::::Average charging time left
=D01635/1EC6AE80/1D//*
224801;0:16:0.002::1:c::::High voltage battery state of charge
224802;0:16:0.02::2:scv::::High voltage battery current;0:16:0.1::2:scv::::High voltage battery current
224803;0:16:0.01::3:cv::::High voltage battery voltage;0:16:::3:cv::::High voltage battery voltage
224804;0:8::-50:4:c::::High voltage battery, inlet coolant temperature;0:16:0.1::4:sc::::High voltage battery coolant inlet temperature
224808;0:16:0.01::3:c::::High voltage battery, IEM fuse voltage
224809;0:16:0.01::3:c::::High voltage battery, IGM fuse voltage
22480A;0:16:0.01::3:c::::High voltage battery, high-voltage coolant heater fuse voltage
22480B;0:16:0.01::3:c::::High voltage battery, OBC fuse voltage
224857;0:16:0.1::3:c::::High voltage battery contactor voltage
224858;0:16:0.1::3:c::::High voltage battery - voltage at IHFA fuse
224859;0:16:0.1::3:c::::High voltage battery - voltage at IEM fuse
224866;0:8:24::17:c::::High voltage battery, coolant pump speed, requested
224867;0:8:24::17:c::::High voltage battery, coolant pump speed, actual
22489C;0:24:0.000256::32:c::::Charge power limit
22489E;0:24:0.000256::32:c::::Discharge power limit
22491B;0:16:0.01:-50:4:c::::High voltage battery, average temperature
224945;8:16:0.01:-50:4:c::::High voltage battery, max temperature
224946;0:16:0.065536::1:c::::12V battery state of charge
22496D;0:32:0.01::1:c::::High voltage battery state of health
22497C;0:16:0.01::3:c::::High voltage battery cell voltage sum
22498B;0:16:0.1::3:c::::Fuse DC charging voltage
224990;0:16:0.1::4:sc::::High voltage battery coolant outlet temperature
224A58;0:16:0.1::3:sc::::High voltage battery negative contactor voltage
224A88;0:16:::32:sc::::Actual power
22F442;0:16:0.001::3:c::::Control module supply voltage
=D01637/1EC6EE80/1D//*
224A00;0:32:0.1::4:sc::::Electric rear axle drive motor winding temperature sensor 1
224A01;0:32:0.1::4:sc::::Electric rear axle drive motor winding temperature sensor 2
224A0E;0:32:0.1::17:sc::::Electric rear axle drive motor speed
22985C;0:16:0.25::3:c::::High voltage system voltage
22985E;0:32::-40:4:sc::::Electric drivetrain coolant temperature, IEM inlet;32:32::-40:4:sc::::Electric drivetrain coolant temperature, IEM outlet
229861;0:16:0.1:40:2:sc::::High voltage system current
22DD01;0:24:::6:c::::Total distance
22EF12;0:16:4:-8188:20:c::::Electric rear axle drive calculated torque
22EF13;0:8:2:-250:2:c::::High voltage system current
22F40D;0:8:::16:c::::Vehicle speed
22EE09;0:16:4:-8188:20:::::Electric rear axle drive calculated torque
=D01638/1EC70E80/1D//*
221946;0:16:::23:c::::Module current
22D111;0:8:0.1::3:c::::Module voltage
22D920;0:8:::1:c::::Clutch pump duty
22DD01;0:24:::6:c::::Total distance
=D01692/1ED24E80/1D//*
2249D4;0:32::-1024:20:sc::::Electric front axle drive torque
22985C;0:16:0.25::3:c::::High voltage system voltage
22985E;0:32::-40:4:sc::::Electric drivetrain coolant temperature, IHFA inlet;32:32::-40:4:sc::::Electric drivetrain coolant temperature, IHFA outlet
229861;0:16:0.1:40:2:sc::::High voltage system current
=D01801/1F002E80/1D//*
2261BB;0:24:::6:c::::Odometer
22D903;0:16:::6:c::::Distance since last service;16:16:::13:c::::Days since last service;32:16:::29:c::::Motor hours since last service
22D906;0:24:::6:c::::Odometer at last service
=D01A01/1F402E80/1D//*
224025;0:16::-511:23:c::::Average static low range battery current
224028;0:16:0.1::1:cv::::Battery state of charge;0:16:0.1::1:v::100::State of charge
224090;0:16:0.0625:-512:2:c::::Battery current
2240CD;0:16:0.025:5:3:c::::Battery voltage
2240D3;0:8::-50:4:c::::Auxiliary battery temperature
224112;0:8::-127:2:c::::Auxiliary battery current
22417E;0:8:0.1::3:c::::Auxiliary battery voltage
=D01A11/1F422E80/1D//*
224336;0:8:::1:c::::Auxiliary water pump duty cycle
224337;0:8:3.2::4:sc::::Heat exchanger temperature, variant 2
224344;0:8::-40:4:c::::High-voltage coolant heater coolant inlet temperature;8:8::-40:4:c::::High-voltage coolant heater coolant outlet temperature
224345;0:8:0.25::2:c::::High-voltage coolant heater current consumption;8:16:20::30:c::::High-voltage coolant heater power consumption;24:16:20::30:c::::High-voltage coolant heater required power consumption
2243BE;0:8::-40:4:c::::Fuel-operated heater, inlet water temperature;8:8::-40:4:c::::Fuel-operated heater, outlet water temperature
229820;0:8:3.2::4:sc::::Evaporator temperature, variant 2
229843;0:8:0.8:-60:4:c::::Interior temperature
22984F;0:16:0.1::4:sc::::Evaporator temperature
229850;0:16:0.1::4:sc::::Heat exchanger temperature
=DA10F1/18DAF110///
22F40A;0:8:::9:::::Fuel pressure
=DA18F1/18DAF118///
221E3F;0:16:::4:s::::Transmission fluid temperature
22E004;0:16:::4:s::::Transmission fluid temperature
22E501;0:16:::20:::::Torque from engine"""
    const val MG_0 = """=710/718///
22B921;0:24:::6:c::::Odometer
22D001;0:8::::c::::Vehicle gateway status
=724/72C///
22B001;0:8:4::9:cv::::Front left tire pressure;0:8:4::9:v::300::Front left tire pressure;8:8:4::9:cv::::Front right tire pressure;8:8:4::9:v::300::Front right tire pressure;16:8:4::9:cv::::Rear right tire pressure;16:8:4::9:v::300::Rear right tire pressure;24:8:4::9:cv::::Rear left tire pressure;24:8:4::9:v::300::Rear left tire pressure
22B003;0:8:0.5::4:c::::Front left tire temperature;8:8:0.5::4:c::::Front right tire temperature;16:8:0.5::4:c::::Rear right tire temperature;24:8:0.5::4:c::::Rear left tire temperature
=740/748///
22D117;0:1:::7:c::::Headlights on
22E101;0:24:::6:c::::Odometer, body control module
22E209;0:8:2::9:::::Front left tire pressure;8:8:2::9:::::Front right tire pressure;16:8:2::9:::::Rear left tire pressure;24:8:2::9:::::Rear right tire pressure;32:8::-60:4:::::Front left tire temperature;40:8::-60:4:::::Front right tire temperature;48:8::-60:4:::::Rear left tire temperature;56:8::-60:4:::::Rear right tire temperature
=745/74D///
22B013;31:1:::37:c::::Vehicle unlocked
=750/758///
22B001;0:16:0.1::4:c::::Cabin temperature setting
22E00F;0:8::::::::Blower speed;0:16::::c::::Blower speed
22E013;0:16:0.1:-30:4:cv::::Face vent outlet temperature;0:16:::4:v::::FL face outlet temperature
22E01B;0:16:0.1:-40:4:cv::::Ambient temperature, climate control;0:16::::v::::Ambient temperature, raw count
22E01C;0:16:0.1:-40:4:cv::::Cabin heater temperature;0:16:0.01:-40:4:v::::Cabin heater temperature
=760/768///
22B101;0:24:::6:cv::::Odometer;0:24::::v::::Odometer reading, raw count
=781/789///
22B041;0:16:0.25::3:c::1000::HV battery bus voltage
22B042;0:16:0.25::3:c:300:450::High voltage battery voltage
22B043;0:16:0.025:-1000:2:cv::::High voltage battery current;0:16:0.025:-1000:23:v::::High voltage battery current
22B046;0:16:0.1::1:c::100::State of charge
22B048;6:1:::37:c::::Is charging;7:1:::37:c::::Is DC fast charging
22B056;0:8:0.5:-40:4:c::::HV battery temperature
22B05C;0:8:0.5:-40:4:c::::HV battery coolant temperature
22B061;0:16:0.01::1:c::100::State of health
22B001;0:16:0.0005:1:3:::10::Battery module 01 minimum voltage;16:16:0.0005:1:3:::10::Battery module 01 maximum voltage;32:8:0.5:-40:4:::::Battery module 01 minimum temperature;40:8:0.5:-40:4:::::Battery module 01 maximum temperature
22B009;0:16:0.0005:1:3:::10::Battery module 02 minimum voltage;16:16:0.0005:1:3:::10::Battery module 02 maximum voltage;32:8:0.5:-40:4:::::Battery module 02 minimum temperature;40:8:0.5:-40:4:::::Battery module 02 maximum temperature
22B011;0:16:0.0005:1:3:::10::Battery module 03 minimum voltage;16:16:0.0005:1:3:::10::Battery module 03 maximum voltage;32:8:0.5:-40:4:::::Battery module 03 minimum temperature;40:8:0.5:-40:4:::::Battery module 03 maximum temperature
22B019;0:16:0.0005:1:3:::10::Battery module 04 minimum voltage;16:16:0.0005:1:3:::10::Battery module 04 maximum voltage;32:8:0.5:-40:4:::::Battery module 04 minimum temperature;40:8:0.5:-40:4:::::Battery module 04 maximum temperature
22B021;0:16:0.0005:1:3:::10::Battery module 05 minimum voltage;16:16:0.0005:1:3:::10::Battery module 05 maximum voltage;32:8:0.5:-40:4:::::Battery module 05 minimum temperature;40:8:0.5:-40:4:::::Battery module 05 maximum temperature
22B029;0:16:0.0005:1:3:::10::Battery module 06 minimum voltage;16:16:0.0005:1:3:::10::Battery module 06 maximum voltage;32:8:0.5:-40:4:::::Battery module 06 minimum temperature;40:8:0.5:-40:4:::::Battery module 06 maximum temperature
22B045;0:16:0.5:::::8191::Battery internal resistance
22B047;0:8::::::::HV battery error code
22B049;0:8::::::::HV battery main relay b state
22B04A;0:8::::::::HV battery main relay g state
22B052;0:8::::::::HV battery main relay p state
22B058;0:16:0.001::3:::::Highest cell voltage
22B059;0:16:0.001::3:::::Lowest cell voltage
22B0A3;0:16:0.0005:1:3:::10::Battery module 07 minimum voltage;16:16:0.0005:1:3:::10::Battery module 07 maximum voltage;32:8:0.5:-40:4:::::Battery module 07 minimum temperature;40:8:0.5:-40:4:::::Battery module 07 maximum temperature
22B0AB;0:16:0.0005:1:3:::10::Battery module 08 minimum voltage;16:16:0.0005:1:3:::10::Battery module 08 maximum voltage;32:8:0.5:-40:4:::::Battery module 08 minimum temperature;40:8:0.5:-40:4:::::Battery module 08 maximum temperature
22B0B3;0:16:0.0005:1:3:::10::Battery module 09 minimum voltage;16:16:0.0005:1:3:::10::Battery module 09 maximum voltage;32:8:0.5:-40:4:::::Battery module 09 minimum temperature;40:8:0.5:-40:4:::::Battery module 09 maximum temperature
22B0CE;0:16::::::::HV battery range count
=784/78C///
22B001;0:16:0.2:-409.6:2:cv::::Charging current;0:16:0.1::2:v::::Charging current
22B003;0:8:0.4347826::2:cv::110::Charging current limit;0:8:0.25::2:v::::Charging current limit
22B00F;0:8::::c::::Charging status code
22B010;0:16:0.01075269::3:cv::352::Charging voltage;0:16:0.01030928::3:v::::Charging voltage
=785/78D///
22B022;0:16:::2:s::::DC-DC converter low-voltage current
22B025;0:16:0.25::1:v::::DC/DC converter load;0:16:0.25::2:v::::DC-DC converter power load
22B026;0:16::-40:4:::::DC/DC converter temperature
=7E0/7E8///
220112;0:8:0.1::3:c::::Control module voltage, engine module
22B001;0:16::::c::::Engine module B001 raw value
22B003;0:16::::c::::Engine module B003 raw value
22B009;0:16::::c::::Engine module B009 raw value
22B010;0:8::::c::::Engine module B010 raw value
22B011;0:8::::c::::Engine module B011 raw value
22B013;0:16::::c::::Engine module B013 raw value
22B019;0:16::::c::::Engine module B019 raw value
22B026;0:8::::c::::Engine module B026 raw value
22B029;0:16::::c::::Engine module B029 raw value
22B034;0:8:0.75:-48:4:c::::Engine oil temperature
22B036;0:16:0.0229::9:c::::Engine oil pressure
22B041;0:16::::c::::Engine module B041 raw value
22B042;0:16::::c::::Engine module B042 raw value
22B043;0:16:0.1::14:c::::Fuel tank level
22B045;0:8::::c::::Engine module B045 raw value
22B046;0:16::::c::::Engine module B046 raw value
22B049;0:8::::c::::Engine module B049 raw value
22B052;0:16::::c::::Engine module B052 raw value
22B058;0:8::::c::::Engine module B058 raw value
22B059;0:16::::sc::::Engine module B059 raw value
22B061;0:8::::c::::Engine module B061 raw value
22B101;0:16::::c::::Engine module B101 raw value
22B110;0:16::::sc::::Engine module B110 raw value
22B111;0:16::::sc::::Engine module B111 raw value
22B120;0:16::::sc::::Engine module B120 raw value
22B140;0:8:0.01960784::3:c::::Knock sensor voltage
22B143;0:16::::c::::Misfires, cylinder 1
22B144;0:16::::c::::Misfires, cylinder 2
22B145;0:16::::c::::Misfires, cylinder 3
22B146;0:16::::c::::Misfires, cylinder 4
22B401;0:32::::c::::Engine module B401 raw value
22B705;0:16::::sc::::Engine module B705 raw value
22B712;0:8::::c::::Engine module B712 raw value
22B921;0:32::::sc::::Engine module B921 raw value
22D001;0:8::::c::::Engine module D001 raw value
22E101;0:24:::6:c::::Odometer, engine module
22B021;0:16::::::::Engine read B021, raw
22B0B3;0:16::::::::Engine read B0B3, raw
22B115;0:16::::::::Engine read B115, raw
=7E1/7E9///
220112;0:8:0.1::3:c::::Control module voltage, transmission module
22B001;0:8::::c::::Transmission module B001 raw value
22B003;0:8::::c::::Transmission module B003 raw value
22B009;0:8::::c::::Transmission module B009 raw value
22B00F;0:8::::c::::Transmission module B00F raw value
22B011;0:8::::c::::Transmission module B011 raw value
22B013;0:8::::c::::Transmission module B013 raw value
22B019;0:8::::c::::Transmission module B019 raw value
22B025;0:16::::sc::::Transmission module B025 raw value
22B042;0:8::::c::::Transmission module B042 raw value
22B043;0:8::::c::::Transmission module B043 raw value
22B047;0:8::::c::::Transmission module B047 raw value
22B048;0:8::::c::::Transmission module B048 raw value
22B049;0:16::::sc::::Transmission module B049 raw value
22B04A;0:16::::c::::Transmission module B04A raw value
22B052;0:8::::c::::Transmission module B052 raw value
22B056;0:8::::c::::Transmission module B056 raw value
22B058;0:8::::c::::Transmission module B058 raw value
22B059;0:8::::c::::Transmission module B059 raw value
22B423;0:8::-40:4:c::::Transmission fluid temperature, ECU 10472701 and 11194479
22D001;0:8::::c::::Transmission module D001 raw value
221940;0:8::-40:4:::::Transmission fluid temperature, ECU 10513229
22B021;0:16::::::::Transmission read B021, raw
22B05C;0:8::::::::Transmission read B05C, raw
=7E2/7EA///
220112;0:8:0.1::3:c::::Control module voltage, module 7EA
22D001;0:8::::c::::Module 7EA D001 raw value
=7E3/7EB///
220112;0:8:0.1::3:c::::12V supply voltage
22B120;0:16:0.1::1:c::::Brake pedal
22B18C;0:8::::c::::Ignition state
22B309;0:8::-40:4:c::::Motor coolant temperature
22B401;0:16::-32767:20:c::::Motor torque
22B402;0:16::-32767:17:c::::Motor speed
22B405;0:8::-40:4:c::::Motor temperature
22B580;0:8::::c::::DC/DC converter mode
22B581;0:16:0.1:-3276.7:2:c::::DC/DC converter input current
22B582;0:16:0.1::3:c::::DC/DC converter input voltage
22B583;0:16:0.1::2:c::::DC/DC converter output current
22B584;0:16:0.1::3:c::::DC/DC converter output voltage
22B587;0:8::-40:4:c::::DC/DC converter temperature, vehicle control unit
22B703;7:1:::37:cv::::HV contactor closed;7:1:::25:v::::High voltage contactor closed
22B705;0:16:0.1::3:c::::HV battery voltage, vehicle control unit
22B712;0:16:0.1::2:c::::Charge current limit
22B71B;7:1:::37:cv::::Charger connected;7:1:::25:v::::Charger connected
22B900;0:8::::c::::Gear selector code
22BA00;0:16:0.01:-200:16:c::::Vehicle reported speed
22BA40;0:8:::37:cv::1::Parking brake applied;0:8::::v::::Parking brake state
22BB01;0:16::::c::::A/C power
22BB05;0:8::-40:4:c::80::External temperature
22BB06;7:1:::37:c::::Hood open
22BB91;0:8::::c::::Radiator fan state
22D112;2:1:::37:::::Door open, boot;3:1:::37:::::Door open, bonnet;4:1:::37:::::Door open, RH rear;5:1:::37:::::Door open, LH rear;6:1:::37:::::Door open, passenger;7:1:::37:::::Door open, driver
22E101;0:24:::6:::::Odometer, vehicle control unit
=7E4/7EC///
22B001;0:16:0.2:-409.6:2:cv::250::Current;0:16:0.0005:1:3:cv::10::HV battery module 01 min voltage;0:16::::v::::Engine module B001 raw value;16:16:0.0005:1:3:c::10::HV battery module 01 max voltage;32:8:0.5:-40:4:c::::HV battery module 01 min temperature;40:8:0.5:-40:4:c::::HV battery module 01 max temperature
22B003;0:8:0.4347826::2:c::::Max current;0:16::::::::Engine module B003 raw value
22B00F;0:8::::c::::Charging
22B010;0:8::::::::Engine module B010 raw value;0:16:0.01030928::3:c::::Voltage
=7E5/7ED///
22B001;0:16:0.0005:1:3:c::10::HV battery module 01 min voltage;16:16:0.0005:1:3:c::10::HV battery module 01 max voltage;32:8:0.5:-40:4:c::::HV battery module 01 min temperature;40:8:0.5:-40:4:c::::HV battery module 01 max temperature
22B009;0:16:0.0005:1:3:cv::10::HV battery module 02 min voltage;0:16::::v::::Engine module B009 raw value;16:16:0.0005:1:3:c::10::HV battery module 02 max voltage;32:8:0.5:-40:4:c::::HV battery module 02 min temperature;40:8:0.5:-40:4:c::::HV battery module 02 max temperature
22B011;0:8::::::::Engine module B011 raw value;0:16:0.0005:1:3:cv::10::HV battery module 03 min voltage;0:16::::cv::::Battery module B011 raw value;16:16:0.0005:1:3:c::10::HV battery module 03 max voltage;32:8:0.5:-40:4:c::::HV battery module 03 min temperature;40:8:0.5:-40:4:c::::HV battery module 03 max temperature
22B019;0:16:0.0005:1:3:cv::10::HV battery module 04 min voltage;0:16::::v::::Engine module B019 raw value;16:16:0.0005:1:3:c::10::HV battery module 04 max voltage;32:8:0.5:-40:4:c::::HV battery module 04 min temperature;40:8:0.5:-40:4:c::::HV battery module 04 max temperature
22B021;0:16:0.0005:1:3:cv::10::HV battery module 05 min voltage;0:16::::v::::Battery module read B021, raw;16:16:0.0005:1:3:c::10::HV battery module 05 max voltage;32:8:0.5:-40:4:c::::HV battery module 05 min temperature;40:8:0.5:-40:4:c::::HV battery module 05 max temperature
22B029;0:16:0.0005:1:3:cv::10::HV battery module 06 min voltage;0:16::::v::::Engine module B029 raw value;16:16:0.0005:1:3:c::10::HV battery module 06 max voltage;32:8:0.5:-40:4:c::::HV battery module 06 min temperature;40:8:0.5:-40:4:c::::HV battery module 06 max temperature
22B041;0:16:0.25::3:cv::1000::HV battery bus voltage;0:16:0.25::3:cv::1023.5::HV battery bus voltage
22B042;0:16:0.25::3:c::500::HV battery voltage
22B043;0:16:0.025:-1000:2:cv::250::HV battery current;0:16:0.025:-1000:2:cv::::HV battery current;0:16:0.1::14:v::::Fuel tank level
22B045;0:8::::::::Engine module B045 raw value;0:16:0.5:::cv::::HV battery internal resistance;0:16:0.5:::cv::8191::HV battery internal resistance
22B046;0:16:0.1::1:cv::100::HV battery raw charge;0:16:0.1::1:cv::100.1::High voltage battery charge
22B047;0:8::::c::::Battery error code
22B048;0:8::::c::::BMS Status;0:16::::c::::Battery module B048 raw value;7:1:::37:cv::::HV battery is charging?;7:1::::cv::::HV battery is charging?
22B049;0:8::::c::::HV battery main relay B state
22B04A;0:8::::c::::HV battery main relay G state
22B052;0:8::::c::::HV battery main relay P state
22B056;0:8:0.5:-40:4:c::::HV battery temperature;0:16::::c::::Battery module B056 raw value
22B058;0:16:0.001::3:c::::Highest cell voltage
22B059;0:16:0.001::3:c::::Lowest cell voltage
22B05C;0:8:0.5:-40:4:c::::HV battery coolant temperature
22B061;0:8::::::::Engine module B061 raw value;0:16:0.01::1:cv::100::HV battery health;0:16::::cv::::Battery module B061 raw value
22B0A3;0:16:0.0005:1:3:c::10::HV battery module 07 min voltage;16:16:0.0005:1:3:c::10::HV battery module 07 max voltage;32:8:0.5:-40:4:c::::HV battery module 07 min temperature;40:8:0.5:-40:4:c::::HV battery module 07 max temperature
22B0AB;0:16:0.0005:1:3:c::10::HV battery module 08 min voltage;16:16:0.0005:1:3:c::10::HV battery module 08 max voltage;32:8:0.5:-40:4:c::::HV battery module 08 min temperature;40:8:0.5:-40:4:c::::HV battery module 08 max temperature
22B0B3;0:16:0.0005:1:3:cv::10::HV battery module 09 min voltage;0:16::::v::::Battery module read B0B3, raw;16:16:0.0005:1:3:c::10::HV battery module 09 max voltage;32:8:0.5:-40:4:c::::HV battery module 09 min temperature;40:8:0.5:-40:4:c::::HV battery module 09 max temperature
22B0BB;0:16:0.0005:1:3:cv::10::HV battery module 10 min voltage;0:16::::v::::Battery module read B0BB, raw;16:16:0.0005:1:3:c::10::HV battery module 10 max voltage;32:8:0.5:-40:4:c::::HV battery module 10 min temperature;40:8:0.5:-40:4:c::::HV battery module 10 max temperature
22B0C3;0:16:0.0005:1:3:c::10::HV battery module 11 min voltage;16:16:0.0005:1:3:c::10::HV battery module 11 max voltage;32:8:0.5:-40:4:c::::HV battery module 11 min temperature;40:8:0.5:-40:4:c::::HV battery module 11 max temperature
22B0CB;0:16:0.0005:1:3:c::10::HV battery module 12 min voltage;16:16:0.0005:1:3:c::10::HV battery module 12 max voltage;32:8:0.5:-40:4:c::::HV battery module 12 min temperature;40:8:0.5:-40:4:c::::HV battery module 12 max temperature
22B0CE;0:16::::c::::HV battery range count
22B0DB;0:16:0.0005:1:3:c::10::HV battery module 13 min voltage;16:16:0.0005:1:3:c::10::HV battery module 13 max voltage;32:8:0.5:-40:4:c::::HV battery module 13 min temperature;40:8:0.5:-40:4:c::::HV battery module 13 max temperature
22B0DC;0:16:0.0005:1:3:c::10::HV battery module 14 min voltage;16:16:0.0005:1:3:c::10::HV battery module 14 max voltage;32:8:0.5:-40:4:c::::HV battery module 14 min temperature;40:8:0.5:-40:4:c::::HV battery module 14 max temperature
22B0DD;0:16:0.0005:1:3:c::10::HV battery module 15 min voltage;16:16:0.0005:1:3:c::10::HV battery module 15 max voltage;32:8:0.5:-40:4:c::::HV battery module 15 min temperature;40:8:0.5:-40:4:c::::HV battery module 15 max temperature
22B0DE;0:16:0.0005:1:3:c::10::HV battery module 16 min voltage;16:16:0.0005:1:3:c::10::HV battery module 16 max voltage;32:8:0.5:-40:4:c::::HV battery module 16 min temperature;40:8:0.5:-40:4:c::::HV battery module 16 max temperature
22B10E;0:16:0.0005:1:3:c::10::HV battery module 17 min voltage;16:16:0.0005:1:3:c::10::HV battery module 17 max voltage;32:8:0.5:-40:4:c::::HV battery module 17 min temperature;40:8:0.5:-40:4:c::::HV battery module 17 max temperature
22B10F;0:16:0.0005:1:3:c::10::HV battery module 18 min voltage;16:16:0.0005:1:3:c::10::HV battery module 18 max voltage;32:8:0.5:-40:4:c::::HV battery module 18 min temperature;40:8:0.5:-40:4:c::::HV battery module 18 max temperature
22B110;0:16:0.0005:1:3:cv::10::HV battery module 19 min voltage;0:16::::cv::::Battery module B110 raw value;0:16::::sv::::Engine module B110 raw value;16:16:0.0005:1:3:c::10::HV battery module 19 max voltage;32:8:0.5:-40:4:c::::HV battery module 19 min temperature;40:8:0.5:-40:4:c::::HV battery module 19 max temperature
22B111;0:16:0.0005:1:3:cv::10::HV battery module 20 min voltage;0:16::::cv::::Battery module B111 raw value;0:16::::sv::::Engine module B111 raw value;16:16:0.0005:1:3:c::10::HV battery module 20 max voltage;32:8:0.5:-40:4:c::::HV battery module 20 min temperature;40:8:0.5:-40:4:c::::HV battery module 20 max temperature
22B112;0:16:0.0005:1:3:cv::10::HV battery module 21 min voltage;0:16::::cv::::Battery module B112 raw value;16:16:0.0005:1:3:c::10::HV battery module 21 max voltage;32:8:0.5:-40:4:c::::HV battery module 21 min temperature;40:8:0.5:-40:4:c::::HV battery module 21 max temperature
22B113;0:16:0.0005:1:3:cv::10::HV battery module 22 min voltage;0:16::::cv::::Battery module B113 raw value;16:16:0.0005:1:3:c::10::HV battery module 22 max voltage;32:8:0.5:-40:4:c::::HV battery module 22 min temperature;40:8:0.5:-40:4:c::::HV battery module 22 max temperature
22B114;0:16:0.0005:1:3:cv::10::HV battery module 23 min voltage;0:16::::cv::::Battery module B114 raw value;16:16:0.0005:1:3:c::10::HV battery module 23 max voltage;32:8:0.5:-40:4:c::::HV battery module 23 min temperature;40:8:0.5:-40:4:c::::HV battery module 23 max temperature
22B115;0:16:0.0005:1:3:cv::10::HV battery module 24 min voltage;0:16::::cv::::Battery module B115 raw value;16:16:0.0005:1:3:c::10::HV battery module 24 max voltage;32:8:0.5:-40:4:c::::HV battery module 24 min temperature;40:8:0.5:-40:4:c::::HV battery module 24 max temperature"""
    const val MAZDA_0 = """=600/680///*
220C09;0:8:::16:::::Front left wheel speed
220C0A;0:8:::16:::::Front right wheel speed
220C0B;0:8:::16:::::Rear left wheel speed
220C0C;0:8:::16:::::Rear right wheel speed
=620/6A0///*
221086;0:16:0.03125::9:::::Boost pressure
221102;0:16:0.015625:-512:13:::::Main fuel injection quantity
221144;0:16:0.015625:-512:13:::::Cylinder 1 fuel compensation
221145;0:16:0.015625:-512:13:::::Cylinder 2 fuel compensation
221146;0:16:0.015625:-512:13:::::Cylinder 3 fuel compensation
221147;0:16:0.015625:-512:13:::::Cylinder 4 fuel compensation
221211;0:8::-40:4:::::Fuel temperature
221217;0:16::-40:4:::::Turbocharger outlet temperature
=621/6A1///*
22200A;0:8::-40:4:::::Transmission fluid temperature 1
222014;0:8:0.0311:::::::Gear ratio
222016;0:8::::::::Actual gear
222017;0:8::::::::Commanded gear
222018;0:16:0.5:-848:20:::::Actual engine torque
222022;0:8::-40:4:::::Transmission fluid temperature 2
22203A;0:16:::17:s::::Torque converter slip
=6F5/6FD///
224899;0:16:::2:v::::High voltage DC charger, maximum, current;0:16:0.01::2:v::::HV DC charger maximum current
22489D;0:16:::3:v::::High voltage DC charger, maximum voltage;0:16:0.1::3:v::::HV DC charger maximum voltage
=700/708///
221074;0:16:0.078125::9:::1000::Engine oil pressure
2210A5;0:8::::::::Misfire count, all
2210A7;0:8::::::::Misfire count, cylinder 1;8:8::::::::Misfire count, cylinder 2;16:8::::::::Misfire count, cylinder 3;24:8::::::::Misfire count, cylinder 4
2210CD;0:16:0.1:-3276.75:9:::::Low fuel pressure sensor
221F5C;0:8::-40:4:::::Engine oil temperature
=703/70B///
22017C;0:16:0.015625::15:::::Actuator cam position corrected
22017E;0:16:0.5::17:s::::Power transfer unit input shaft speed
22017F;0:16:0.003906::1:s::::Actuator duty cycle output, commanded
220182;0:16:::20:::::Power transfer unit, requested torque
220184;0:16:0.0625::4:s::::Power transfer unit sump temperature
220185;0:16:::20:::::Power transfer unit, requested torque capacity inferred
221E9E;0:16:0.01::2:s::::Measured current of clutch a actuator
223B40;6:1:::7:::::Foot brake
22D00F;0:16:0.01::2:::::Hydraulic pump motor current
=720/728///
222A05;0:8:0.01373::12:c::::Wheel 1 pressure
222A06;0:8:0.01373::12:c::::Wheel 2 pressure
222A07;0:8:0.01373::12:c::::Wheel 3 pressure
222A08;0:8:0.01373::12:c::::Wheel 4 pressure
222A0A;0:8::-50:4:c::::Wheel 1 temperature
222A0B;0:8::-50:4:c::::Wheel 2 temperature
222A0C;0:8::-50:4:c::::Wheel 3 temperature
222A0D;0:8::-50:4:c::::Wheel 4 temperature
226185;0:8:0.3921569::1:c::::Fuel tank level
2261A5;2:1:::7:c::::Tire pressure warning
2261B1;0:8:::14:cv::::Fuel level;0:8:::14:cv::55::Fuel level;0:8:::1:cv::100::Fuel level
22C901;0:8:0.01378952::12:cv::::Front left tire pressure;0:8::::cv::::Tire monitor one-byte reply;8:8:0.01378952::12:c::::Front right tire pressure;16:8:0.01378952::12:c::::Rear left tire pressure;24:8:0.01378952::12:c::::Rear right tire pressure
22C902;0:8::-50:4:c::::Front left tire temperature;8:8::-50:4:c::::Front right tire temperature;16:8::-50:4:c::::Rear left tire temperature;24:8::-50:4:c::::Rear right tire temperature
22DD01;0:24:::6:cv::::Odometer, instrument cluster;0:24:0.1::6:v::::Trip distance
22404C;0:24:0.1::6:::::Odometer
226180;0:24:0.1::6:::::Odometer
2261CC;0:24:::6:::::Odometer at last service;24:16:6::13:::::Total months at last service;40:16:::13:::::Total engine running time at last service
2261D0;0:16:0.1::14:::::Fuel level 2 of 2 ejector side saddle tank
2261D1;0:16:0.1::14:::::Fuel level 1 of 2
22630E;0:16:::6:::::Distance since last service;16:16:0.008333333:::::::Months since last service;32:16:::13:::::Engine time since last service
22D936;24:16:0.1::6:::::Trip 1
22D937;24:16:0.1::6:::::Trip 2
22DA10;16:8:::16:::::Adaptive cruise set speed
22DA11;8:8:0.5:0.5:10:::::Adaptive cruise time gap
22DA12;16:8:::16:::::Adaptive cruise target vehicle
22DA18;8:16:5::16:::::Traffic sign speed limit
22DD04;0:8::-40:4:::::In-car temperature
22EE11;0:16:0.2::14:::::Fuel level damped
22EE12;0:16:0.2::14:::::Fuel level damped
22EEFD;0:16:::6:::::Distance to empty
=723/72B///
22480D;0:16:0.01::3:c::::Battery pack voltage
22D90E;0:16:0.01::3:c::::12V battery voltage
22D914;0:16:0.1::1:c::100::High voltage battery state of charge
22DCE1;0:16:0.01666667::21:c::::Engine runtime
22DCE2;0:8:0.5::1:cv::100::12V battery state of charge;0:8:0.5::1:v::::12V battery state of charge
22DD01;0:24:::6:c::::Total distance
22DD05;0:8::-40:4:c::::Ambient air temperature
22F40C;0:16:0.25::17:c::::Engine RPM
22F40D;0:8:::16:c::::Vehicle speed
22F41F;0:16:::10:c::::Engine run time
224800;0:8::-50:4:::::Battery temperature 1
22D90B;0:8::-50:4:::::Battery temperature 2
=725/72D///
22DD8B;0:16:0.125::20:sc::::Motor torque, requested
22DD8C;0:16:::4:scv::::Motor coolant temperature;0:16:0.5555556:-17.77778:4:sv::::Coolant temperature
22DDAF;0:16:0.125::3:sc::::Capacitor voltage
22DDB1;0:16:0.125::4:sc::::Motor ambient air temperature
22DDB3;0:16:0.125::4:sc::::Insulated gate bipolar transistor temperature
22DDC3;0:16:::17:sc::::Motor RPM
22DDEF;0:16:0.125::4:sc::::Motor internal temperature
22DDF4;0:16:0.2:-350:20:c::::Motor torque, estimated
=726/72E///
224027;0:16:24::29:cv::::12V battery age;0:16::::v::1825::Battery age;0:16::::v::::Battery operation time since battery monitoring sensor reset, days
224028;0:8:0.3921569::1:cv::::12V battery state of charge;0:8:::1:cv::100::12V battery state of charge;0:8:::1:v::::Battery state of charge
224029;0:8::-40:4:cv::100::12V battery temperature;0:8::-40:4:v::::Battery temperature
22402A;0:8:0.05:6:3:c::::12V battery voltage;0:16:0.001::3:c::::12V battery voltage
22402B;0:8::-127:2:::::Aux 12V battery current;0:24:0.001:-2000:2:c::2000::Vehicle battery current
22407E;0:1::::c:::80:Exterior lighting state
227151;0:8::::c::::Dipped beam;0:16:::7:c::2::High beam status;8:8::::c::::High beam;16:8::::c::::Parking lights
22C150;0:8:0.015625:::c::::Boot lid sensor;11:1:::25:c::::Trunk ajar;12:1:::25:c::::Rear right door ajar;13:1:::25:c::::Rear left door ajar;16:1:::25:c::::Driver door ajar;17:1:::25:c::::Passenger door ajar
22C154;0:1:::25:c::::Hood ajar;0:8::::::::Bonnet closed
22C259;0:8::::cv:::81:Lock status;0:8:0.5:::v::::Central lock
22D922;0:8:0.01378952::12:c::::Front left pressure
22D923;0:8:0.01378952::12:c::::Front right pressure
22D924;0:8:0.01378952::12:c::::Rear left pressure
22D925;0:8:0.01378952::12:c::::Rear right pressure
22D926;0:8::-50:4:c::::Front left temperature
22D927;0:8::-50:4:c::::Front right temperature
22D928;0:8::-50:4:c::::Rear left temperature
22D929;0:8::-50:4:c::::Rear right temperature
22DA05;0:1:::7:c::::Brake switch
22DD01;0:24:::6:c::::Odometer, instrument panel
22DD06;0:8::-192::c::::Power mode
22280B;48:8::-40:4:::::Tire temperature
222813;0:16:0.00344738::12:::10.34214::Front left tire pressure
222814;0:16:0.00344738::12:::10.34214::Front right tire pressure
222815;0:16:0.00344738::12:v::10.34214::Rear right outer tire pressure;0:16:0.00344738::12:v::::Rear right outer tire pressure
222816;0:16:0.00344738::12:v::10.34214::Rear left outer tire pressure;0:16:0.00344738::12:v::::Rear left outer tire pressure
222817;0:16:0.00344738::12:::10.34214::Rear right inner tire pressure
222818;0:16:0.00344738::12:::10.34214::Rear left inner tire pressure
223B71;0:8:0.025::3:::::Front axle sensor
223B73;0:8:0.025::3:::::Rear axle sensor
22401E;0:16:0.1:::::::Normalized cumulative charge when ignition is on
224021;0:16:0.1:::::::Normalized cumulative discharge from battery with engine on
224025;0:16:0.5:-1000:23:::::Battery quiescent current, low range
224026;0:16:0.1:::::::Normalized cumulative discharge from battery with engine off
224090;0:16:0.0625:-511.7:2:::::Battery current
2240D1;0:8::::::::Aux 12V battery control mode
224117;0:16:0.004887824::3:::::Fuel level sensor
224118;0:16:0.004887824::3:::::Fuel level sensor ejector side saddle tank
22411D;0:8:0.1::3:::::Alternator charge voltage request
22412A;0:16:::1:v::::Driver window;0:16:::3:v::::Twilight sensor
22412D;0:8::::::::Remote key
22417E;0:8:0.1::3:::::Secondary battery voltage
22419C;0:8::::::::Secondary battery relay
2241A5;0:16::::::::Battery charge balance, ah
2241A7;0:8::::::::Battery management sensor reliable
2241A9;2:1:::7:::::Battery current too high for start/stop;3:1:::7:::::Battery voltage too low for start/stop;4:1:::7:::::Battery state of charge too low for start/stop;5:1:::7:::::Battery capacity too low for start/stop;6:1:::7:::::Battery voltage too low for cold cranking capability;12:1:::7:::::Battery voltage too low for auto restart;13:1:::7:::::Battery temperature too low for auto stop;14:1:::7:::::Battery refresh cycle in progress for start/stop
2241E8;0:8:0.05:6:3:::::Second battery voltage
224209;0:24:0.25::2:s::::Battery current, predicted
22420A;0:8::::::::Battery state detection status
22423C;0:16:0.03125::2:s::::Second battery current
22DD04;0:8:0.125::4:::::In car temperature
22EEA2;0:8::::::::Voltage/power sensitive loads connected
22EED2;0:8::-40:4:::::Secondary battery temperature
22EED3;0:16:::10:::::Secondary battery charge time
22EED4;0:8:0.1::3:::::Secondary battery voltage latest stored
22EED5;0:16:::10:::::Secondary battery needed charge time
22EED6;0:8:0.1::13:::::Downtime
22EED7;0:8:0.1::3:::::Secondary battery voltage average value
=730/738///
223301;0:8:4::13:c::::Steering wheel angle velocity
22330C;0:8:0.1:-12.7:20:c::::Steering shaft torque
224139;0:8:0.5::2:::::Servo pump engine power consumption
22413A;0:8:20::17:::::Servo pump speed, desired value
22413C;0:8:20::17:::::Servo pump speed
22413D;0:8:0.1::3:::::Servo supply voltage
22D11C;0:8::-40:4:::::Servo control module temperature
22DD01;0:24:::6:::::Odometer, power steering module
=733/73B///
22D111;0:8:0.1::3:c::::Control module power supply
229A1B;0:16:0.015625:-100:4:::::In-car temperature
229A21;0:8:::4:::::Left seat heater
229A22;0:8:::4:::::Right seat heater
229A23;0:8:::4:::::Rear left seat heater
229A24;0:8:::4:::::Rear right seat heater
22D900;0:16:0.1::1:::::Defroster damper motor wanted position
22D901;0:16:0.1::1:::::Recirculation damper motor wanted position
22D902;0:16:0.1::1:::::Left temperature damper motor wanted position
22D903;0:16:0.1::1:::::Right temperature damper motor wanted position
22D904;0:16:0.1::1:::::Air distribution damper motor wanted position
22D905;0:16:0.1::1:::::Defroster damper motor, actual position
22D906;0:16:0.1::1:::::Recirculation damper motor, actual position
22D907;0:16:0.1::1:::::Left temperature damper motor, actual position
22D908;0:16:0.1::1:::::Right temperature damper motor, actual position
22D909;0:16:0.1::1:::::Air distribution damper motor, actual position
22D918;0:8::::::::Rear defroster automatic
22D930;0:16:0.5::4:::::Temperature left setting
22D931;0:16:0.5::4:::::Temperature right setting
22D950;0:16:0.015625::1:::::Cabin fan speed, requested
22D998;0:16:0.015625:-100:4:::::Evaporator temperature
22D9FE;0:16::::::::Cold zone count
22DCF9;0:8::::::::Air quality sensor status
=736/73E///
22B112;0:8:::13:::::Rear left distance
22B113;0:8:::13:::::Rear right distance
22B114;0:8:::13:::::Rear left inner distance
22B115;0:8:::13:::::Rear right inner distance
22B116;0:8:::13:::::Front left distance
22B117;0:8:::13:::::Front right distance
22B118;0:8:::13:::::Front left inner distance
22B119;0:8:::13:::::Front right inner distance
22DD01;0:24:::6:::::Odometer
=737/73F///
225B19;0:8:0.5:::c::::Seat buckle driver locked
225B1A;0:8:0.5:::c::::Seat buckle passenger locked
225B28;0:8:0.5:::c::::Passenger airbag cutoff switch
225B29;0:8::::c::::Passenger airbag activated
22D901;0:8:0.08::3:c::::Voltage supply
225B46;0:8::::::::Seat buckle rear left locked
225B47;0:8::::::::Seat buckle rear center locked
225B48;0:8::::::::Seat buckle rear right locked
2261A5;16:8:0.03125:::::::Passenger airbag OFF lamp
22DD01;0:24:::6:::::Odometer
=740/748///
22A4A7;0:16:0.01::3:::::Drivers door rear mirror x-axis
22A4A8;0:16:0.01::3:::::Drivers door rear mirror y-axis
22DD01;0:24:::6:::::Odometer
=741/749///
22A4A7;0:16:0.01::3:::::Passenger door rear mirror x-axis
22A4A8;0:16:0.01::3:::::Passenger door rear mirror x-axis
22DD01;0:24:::6:::::Odometer
=746/74E///
224836;0:8:::2:::::Low voltage converter current, low side
22483A;0:8:0.1::2:v::::Low voltage converter current, high side;0:8:0.1::2:v::25::Low voltage converter input current
22483D;0:8:::7:::1::DC-DC converter
=747/74F///
220103;8:24:::6:::::Odometer
22182E;0:16:0.000076295109::3:::::HV battery cell #01 voltage;16:16:0.000076295109::3:::::HV battery cell #02 voltage;32:16:0.000076295109::3:::::HV battery cell #03 voltage;48:16:0.000076295109::3:::::HV battery cell #04 voltage;64:16:0.000076295109::3:::::HV battery cell #05 voltage;80:16:0.000076295109::3:::::HV battery cell #06 voltage;96:16:0.000076295109::3:::::HV battery cell #07 voltage;112:16:0.000076295109::3:::::HV battery cell #08 voltage;128:16:0.000076295109::3:::::HV battery cell #09 voltage;144:16:0.000076295109::3:::::HV battery cell #10 voltage;160:16:0.000076295109::3:::::HV battery cell #11 voltage;176:16:0.000076295109::3:::::HV battery cell #12 voltage;192:16:0.000076295109::3:::::HV battery cell #13 voltage;208:16:0.000076295109::3:::::HV battery cell #14 voltage;224:16:0.000076295109::3:::::HV battery cell #15 voltage;240:16:0.000076295109::3:::::HV battery cell #16 voltage;256:16:0.000076295109::3:::::HV battery cell #17 voltage;272:16:0.000076295109::3:::::HV battery cell #18 voltage;288:16:0.000076295109::3:::::HV battery cell #19 voltage;304:16:0.000076295109::3:::::HV battery cell #20 voltage;320:16:0.000076295109::3:::::HV battery cell #21 voltage;336:16:0.000076295109::3:::::HV battery cell #22 voltage;352:16:0.000076295109::3:::::HV battery cell #23 voltage;368:16:0.000076295109::3:::::HV battery cell #24 voltage;384:16:0.000076295109::3:::::HV battery cell #25 voltage;400:16:0.000076295109::3:::::HV battery cell #26 voltage;416:16:0.000076295109::3:::::HV battery cell #27 voltage;432:16:0.000076295109::3:::::HV battery cell #28 voltage;448:16:0.000076295109::3:::::HV battery cell #29 voltage;464:16:0.000076295109::3:::::HV battery cell #30 voltage;480:16:0.000076295109::3:::::HV battery cell #31 voltage;496:16:0.000076295109::3:::::HV battery cell #32 voltage;512:16:0.000076295109::3:::::HV battery cell #33 voltage;528:16:0.000076295109::3:::::HV battery cell #34 voltage;544:16:0.000076295109::3:::::HV battery cell #35 voltage;560:16:0.000076295109::3:::::HV battery cell #36 voltage;576:16:0.000076295109::3:::::HV battery cell #37 voltage;592:16:0.000076295109::3:::::HV battery cell #38 voltage;608:16:0.000076295109::3:::::HV battery cell #39 voltage;624:16:0.000076295109::3:::::HV battery cell #40 voltage;640:16:0.000076295109::3:::::HV battery cell #41 voltage;656:16:0.000076295109::3:::::HV battery cell #42 voltage;672:16:0.000076295109::3:::::HV battery cell #43 voltage;688:16:0.000076295109::3:::::HV battery cell #44 voltage;704:16:0.000076295109::3:::::HV battery cell #45 voltage;720:16:0.000076295109::3:::::HV battery cell #46 voltage;736:16:0.000076295109::3:::::HV battery cell #47 voltage;752:16:0.000076295109::3:::::HV battery cell #48 voltage;768:16:0.000076295109::3:::::HV battery cell #49 voltage;784:16:0.000076295109::3:::::HV battery cell #50 voltage;800:16:0.000076295109::3:::::HV battery cell #51 voltage;816:16:0.000076295109::3:::::HV battery cell #52 voltage;832:16:0.000076295109::3:::::HV battery cell #53 voltage;848:16:0.000076295109::3:::::HV battery cell #54 voltage;864:16:0.000076295109::3:::::HV battery cell #55 voltage;880:16:0.000076295109::3:::::HV battery cell #56 voltage;896:16:0.000076295109::3:::::HV battery cell #57 voltage;912:16:0.000076295109::3:::::HV battery cell #58 voltage;928:16:0.000076295109::3:::::HV battery cell #59 voltage;944:16:0.000076295109::3:::::HV battery cell #60 voltage;960:16:0.000076295109::3:::::HV battery cell #61 voltage;976:16:0.000076295109::3:::::HV battery cell #62 voltage;992:16:0.000076295109::3:::::HV battery cell #63 voltage;1008:16:0.000076295109::3:::::HV battery cell #64 voltage;1024:16:0.000076295109::3:::::HV battery cell #65 voltage;1040:16:0.000076295109::3:::::HV battery cell #66 voltage;1056:16:0.000076295109::3:::::HV battery cell #67 voltage;1072:16:0.000076295109::3:::::HV battery cell #68 voltage;1088:16:0.000076295109::3:::::HV battery cell #69 voltage;1104:16:0.000076295109::3:::::HV battery cell #70 voltage;1120:16:0.000076295109::3:::::HV battery cell #71 voltage;1136:16:0.000076295109::3:::::HV battery cell #72 voltage;1152:16:0.000076295109::3:::::HV battery cell #73 voltage;1168:16:0.000076295109::3:::::HV battery cell #74 voltage;1184:16:0.000076295109::3:::::HV battery cell #75 voltage;1200:16:0.000076295109::3:::::HV battery cell #76 voltage;1216:16:0.000076295109::3:::::HV battery cell #77 voltage;1232:16:0.000076295109::3:::::HV battery cell #78 voltage;1248:16:0.000076295109::3:::::HV battery cell #79 voltage;1264:16:0.000076295109::3:::::HV battery cell #80 voltage;1280:16:0.000076295109::3:::::HV battery cell #81 voltage;1296:16:0.000076295109::3:::::HV battery cell #82 voltage;1312:16:0.000076295109::3:::::HV battery cell #83 voltage;1328:16:0.000076295109::3:::::HV battery cell #84 voltage;1344:16:0.000076295109::3:::::HV battery cell #85 voltage;1360:16:0.000076295109::3:::::HV battery cell #86 voltage;1376:16:0.000076295109::3:::::HV battery cell #87 voltage;1392:16:0.000076295109::3:::::HV battery cell #88 voltage;1408:16:0.000076295109::3:::::HV battery cell #89 voltage;1424:16:0.000076295109::3:::::HV battery cell #90 voltage;1440:16:0.000076295109::3:::::HV battery cell #91 voltage;1456:16:0.000076295109::3:::::HV battery cell #92 voltage;1472:16:0.000076295109::3:::::HV battery cell #93 voltage;1488:16:0.000076295109::3:::::HV battery cell #94 voltage;1504:16:0.000076295109::3:::::HV battery cell #95 voltage;1520:16:0.000076295109::3:::::HV battery cell #96 voltage
=750/758//2A/2A*
2116;0:8::-40:4:::::Front left tire temperature;8:8::-40:4:::::Front right tire temperature;16:8::-40:4:::::Rear left tire temperature;24:8::-40:4:::::Rear right tire temperature;32:8::-40:4:::::Spare tire temperature
2130;0:8:0.01724138:-0.5:12::0:3.8::Front left tire pressure;8:8:0.01724138:-0.5:12::0:3.8::Front right tire pressure;16:8:0.01724138:-0.5:12::0:3.8::Rear left tire pressure;24:8:0.01724138:-0.5:12::0:3.8::Rear right tire pressure;32:8:0.01724138:-0.5:12::0:3.8::Spare tire pressure
221004;0:8::-40:4:::::Front left tire temperature;8:8::-40:4:::::Front right tire temperature;16:8::-40:4:::::Rear left tire temperature;24:8::-40:4:::::Rear right tire temperature;32:8::-40:4:::::Spare tire temperature
221005;8:8:0.01724138:-0.5:12::0:3.8::Front left tire pressure;24:8:0.01724138:-0.5:12::0:3.8::Front right tire pressure;40:8:0.01724138:-0.5:12::0:3.8::Rear left tire pressure;56:8:0.01724138:-0.5:12::0:3.8::Rear right tire pressure;72:8:0.01724138:-0.5:12::0:3.8::Spare tire pressure
222021;0:8:::::::69:Tire 1 position;8:8:::::::69:Tire 2 position;16:8:::::::69:Tire 3 position;24:8:::::::69:Tire 4 position
=756/75E///
222B14;0:8::::::::Park brake switch
222B1A;8:8::::::::Left parking brake pad;16:8::::::::Right parking brake pad
222B20;16:16::::::::Parking brake static use count
222B21;16:16::::::::Parking brake dynamic use count
222B24;8:8::::::::Parking brake normal 0 /maintenance 32
22DD01;0:24:::6:::::Odometer
=760/768///
222B00;0:1:::7:c::::Focus parking brake state
222B05;0:8:0.015625:-1::c::::Traction control switch indicator
222B06;0:8:::16:cv::200::Front right wheel speed;0:8:::16:cv::::Front left wheel speed
222B07;0:8:::16:cv::200::Front left wheel speed;0:8:::16:cv::::Front right wheel speed
222B08;0:8:::16:cv::200::Rear right wheel speed;0:8:::16:cv::::Rear left wheel speed
222B09;0:8:::16:cv::200::Rear left wheel speed;0:8:::16:cv::::Rear right wheel speed
222B0B;0:16:0.2::13:sc::::Yaw rate signal
222B0C;0:16::::scv::::Lateral angle, raw count;0:16:::15:scv::::Lateral angle
222B0D;0:16::::cv::::Brake hydraulic pressure, raw count;0:16:0.3333333::12:v::::Brake pressure
222B11;0:16::::scv::::Lateral acceleration, raw count;0:16:0.02:::scv:-1:1::Lateral acceleration
223201;0:8:6.25::15:sc:-790:::Steering wheel angle;0:16:0.05:-1638.4:15:::::Steering angle
223302;0:16:0.1::13:scv::::Steering angle, actual value;0:16:0.1:-780:15:cv::::Steering angle from the body module, actual value
223987;0:8:::16:c::::Anti-lock brake wheel speed 1;8:8:::16:c::::Anti-lock brake wheel speed 2;16:8:::16:c::::Anti-lock brake wheel speed 3;24:8:::16:c::::Anti-lock brake wheel speed 4
22DD01;0:24:::6:c::::Odometer, brake module
22DD05;0:8::-40:4:c::::Outdoor temperature, BCM
22EE03;0:8::::c::::Sensor offset one-byte reply;0:16:0.04375736::15:s::::Steering wheel angle sensor offset;32:16:0.000625::12:::::Brake pressure sensor offset;48:16:0.000008849558::26:::::Lateral acceleration sensor offset;64:16:0.0002857143::13:::::Yaw rate sensor offset
22EE04;0:8::::c::::Stored sensor offset one-byte reply;0:16:0.0006844627::15:s::::Steering wheel angle sensor stored offset;48:16:0.000000898473::26:::::Lateral acceleration sensor stored offset
22EE07;0:8::::cv::::Brake disc temperature one-byte reply;0:8:3.6::4:v::::Front left brake disc temperature, calculated;8:8:3.6::4:::::Front right brake disc temperature, calculated;16:8:3.6::4:::::Rear left brake disc temperature, calculated;24:8:3.6::4:::::Rear right brake disc temperature, calculated
222034;0:16:33.3::9:::30000::Brake fluid line hydraulic pressure
222823;0:16:0.01::1:s:-10:100::Brake pedal position
222B35;0:16:0.04::11:::::- pedal position sensor
223A51;0:16:0.02::18:::::Anti-lock brake lateral acceleration
22F40D;0:8:::16:::::Vehicle speed
22FDC6;0:8:::1:::::Indirect tire pressure monitoring low speed calibration;8:8:::1:::::Indirect tire pressure monitoring high speed calibration
=761/769///
221E7A;0:8:0.3921569::1:c::::Coupling solenoid duty cycle
=764/76C///
229969;0:8:0.08::3:::::Front camera voltage supply
22A220;0:16:0.1::15:sv::::Forward sensing module automatic alignment offset;0:16:::15:v::::Automatic alignment offset
22A223;0:16::::::::Primary, target range, m
22A224;0:16:0.36::16:s:-736:736::Target speed
22D112;0:8:0.08::3:::::Voltage supply
22DD01;0:24:::6:::::Odometer, forward sensing module
=775/77D///
22D111;0:8:0.1::3:c::::Tailgate power supply
22D900;0:8::::::::Tailgate handle button
22D901;0:8::::::::Tailgate switch 1-2
22D904;0:8::::::::Tailgate hall sensor signal
22D907;0:8::::::::Tailgate opening motor
22D908;0:8::::::::Tailgate closing motor
22D909;0:16::::::::Tailgate opening position
22EE04;0:8::::::::Tailgate motor protection
=784/78C///
228012;0:16:0.005555556::15:::::Navigation altitude;80:8:::15:::::Navigation fix;104:16:::15:::::Navigation heading
228035;0:8::::::::Navigation number of satellites
22831F;0:8::::::::Infotainment ring optical fiber test
228335;0:8::::::::MOST network number of modules
22D904;0:16:0.01::3:::::Control module voltage
22D906;0:16:0.1:::s::::Display temperature
22DB01;0:8:::1:::::Display illumination intensity
22DB16;0:8::::::::MOST lock
22DD07;0:8::-99::::::Power mode
=791/799///
22D111;0:8:0.1::3:::::Voltage supply
22D901;0:8::-1::::::Charging
=793/79B///
22D901;8:8:0.25::34:c::::Distance from bumper to target
22DD01;0:24:::6:::::Odometer
=794/79C///
22DD01;0:24:::6:::::Odometer
=795/79D///
221944;0:16:0.1::13:::::All-wheel drive coupling pressure
221945;0:16:::23:::::All-wheel drive coupling current
221946;0:16:::23:::::All-wheel drive coupling current
222B06;0:8:::16:::::Front left wheel speed
222B07;0:8:::16:::::Front right wheel speed
222B08;0:8:::16:::::Rear left wheel speed
222B09;0:8:::16:::::Rear right wheel speed
22D116;0:8:::4:s::::All-wheel drive coupling module temperature sensor 1
22D900;0:8:::4:s::::All-wheel drive coupling module temperature sensor 2
22D930;0:16:::20:::::All-wheel drive coupling rear axle torque
22D953;0:16:::20:::::All-wheel drive coupling rear axle torque, requested
22D956;0:16:8:-16376:20:::::Input torque, requested
22D962;0:16:8:-16376:20:::::Input torque calculated
22DD01;0:24:::6:::::All-wheel drive coupling distance
22DD02;0:8:0.25::3:::::All-wheel drive coupling module voltage
22FD04;0:8::-60:4:::::All-wheel drive coupling oil temperature
=797/79F///
22DD01;0:24:::6:::::Odometer
=7B0/7B8///
2103;0:8:1.28::16:::::Front right wheel speed;8:8:1.28::16:::::Front left wheel speed;16:8:1.28::16:::::Rear right wheel speed;24:8:1.28::16:::::Rear left wheel speed
2121;0:8:1.28::16:::::Vehicle speed
2147;0:8:0.02::18:s:-2.5:2.5::Lateral g;8:8:0.02::18:s:-2.5:2.5::Longitudinal g;16:8::-128:15:::::Yaw rate value (degrees/se;24:16:0.1:-3276.8:15:::::Steering wheel angle
221006;0:8::-80:4::-20:100::Master cylinder sensor temperature
=7B3/7BB///
221004;0:16:1.5::15:sc:-410:410::Steering angle
=7C0/7C8///
2129;0:8:0.5::14:::::Fuel level, volume
221021;0:8:0.1::3:::20::Battery voltage
221022;0:16:0.01::14:::::Fuel remaining
22D904;7:1:::7:::::Diesel particulate filter additive pump
=7C7/7CF///
2299AB;0:16:0.003051851::2:s::::A/C compressor current
=7D0/7D8///
228012;0:16::::::::Navigation altitude;88:16:3.6::16:::::Navigation speed;104:16:::15:::::Navigation heading
=7D0/7DA///*
2162;0:8:::::::39:Parking brake
=7D2/7DA///
220103;8:24:::6:c::::Odometer
221040;16:8::-40:4:c::::Transaxle oil temperature
22106C;8:8:0.5::1:c::100::HV battery charge, max;16:8:0.5::1:c::100::HV battery charge, min
221075;0:16:0.01:-327.68:16:c::::Front right wheel speed;16:16:0.01:-327.68:16:c::::Front left wheel speed;32:16:0.01:-327.68:16:c::::Rear right wheel speed;48:16:0.01:-327.68:16:c::::Rear left wheel speed
2210A1;0:16::-32768:17:c::::Motor RPM;48:16:0.125:-4096:20:c::::Motor torque
2210A2;0:16::-32768:20:c::::Rear motor torque, requested;48:16:0.125:-4096:20:c::::Rear motor torque
2210A6;0:8::-40:4:c::::Rear motor inverter, coolant temperature;16:8::-40:4:c::::Motor inverter, maximum temperature
2210B2;0:8::-40:4:c::100::Inverter coolant temperature
2215EE;0:8:0.31448:0.0125:3:c::::12V battery voltage
221F05;0:8::-40:4:c::::Coolant temperature
221F0D;0:8:::16:c::::Vehicle speed
221F46;0:8::-40:4:c::::Ambient temperature
221F49;0:8:0.3921569::1:c::::Accelerator pedal, position 1
221F4A;0:8:0.3921569::1:c::::Accelerator pedal, position 2
221F5B;0:8:0.3921569::1:c::::State of charge
221F9A;16:16:0.015625::3:c::::HV battery voltage;32:16:0.1::2:sc::::HV battery current
2215F7;0:16:0.0038147:-125:2:::::12V battery current
2215F8;0:16:0.1:-40:4:::::12V battery temperature
221609;0:16:0.1::3:::100::HV battery charge voltage
221829;0:8::-50:4:::::HV battery maximum temperature
22182A;0:8::-50:4:::::HV battery minimum temperature
224888;0:8::-40:4:::::Charge port coupler temp A
=7E0/7E8///
220200;0:8::::c::::Number of DTCs
220202;0:8::::c::::Number of DTCs
220301;0:16:0.0009765625::3:cv::5::Manifold absolute pressure sensor voltage;0:16:0.001::3:cv::4::MAP voltage;0:16:0.001::3:cv::5::Manifold absolute pressure sensor voltage
220304;0:16:0.000488::3:c::16::Commanded generator voltage
220306;0:16:0.01::11:c::100::Exhaust gas recirculation open
220307;0:16:0.003051758::1:c::100::Fuel pump duty cycle
220316;0:16:0.003051758::1:c::100::Variable camshaft timing, intake camshaft solenoid duty cycle
220317;0:16:0.003051758::1:c::100::Variable camshaft timing, exhaust camshaft solenoid duty cycle
220318;0:16:0.0625::15:scv::::Variable camshaft timing, intake camshaft actual;0:16:0.0625::15:cv::::Variable camshaft timing, intake camshaft actual;0:16:0.0625::15:sv:-50:50::VCT intake camshaft actual
220319;0:16:0.0625::15:cv::50::Variable camshaft timing, exhaust camshaft actual;0:16:0.0625::15:scv::::Variable cam timing exhaust camshaft actual;0:16:0.0625::15:sv:-50:50::VCT exhaust camshaft actual
22031A;0:16:0.0625::15:sc:-50:50::Intake cam timing error
220324;0:16:0.004887586::3:cv::5::High pressure fuel rail sensor voltage;0:16:0.004887585::3:v::5::High pressure fuel rail sensor voltage
22032B;0:8:0.5::1:c::100::Accelerator pedal position
220334;0:16:0.015625::4:sc::::Cylinder head temperature
220338;0:16:0.001953125::15:sc::::Electronic throttle control learned trim angle
22033C;0:16:0.004882812::3:c::5::Throttle inlet pressure sensor voltage
220345;0:32::::c::::Misfire events, latest cycle
220353;0:16:0.002499721::12:c::1.378952::Barometric pressure
22035A;0:16:0.004887585::3:cv::5::Barometric pressure sensor voltage;0:16:0.004887586::3:cv::5::Barometric pressure sensor voltage
22035F;0:16:0.0009765625::3:cv::1::Rear O2 voltage;0:16:0.0009765625::3:scv:-2:1::Rear O2 voltage
220378;0:16:0.003052::1:c::100::Generator control
220380;0:8::::c::::Diesel particulate filter regeneration status;6:1:::7:::::Diesel particulate filter regenerating
220382;0:8:0.015625:::sc::::Misfire acceleration, cylinder 1
220388;0:8:0.015625:::sc::::Misfire acceleration, cylinder 2
22038A;0:8:0.015625:::sc::::Misfire acceleration, cylinder 3
22038B;0:8:0.015625:::sc::::Misfire acceleration, cylinder 4
22038E;0:16:0.1998047::3:scv::5::Evaporative vapor pressure sensor voltage;0:16:0.001::3:cv::::Evaporative vapor pressure sensor voltage;0:16::::cv::::Evaporative pressure sensor, raw count
22038F;0:16:0.015625::4:scv:-40:148.889::Engine coolant temperature;0:16:0.015625::4:scv::::Coolant temperature
220393;0:16:0.02000001::12:c::68.9476::A/C compressor pressure
2203AF;0:8:::1:c::100::Torque request
2203B9;0:16:0.003051804::1:cv::::Cooling fan duty cycle;0:16:0.003051804::1:v::100::Fan speed, desired
2203BA;0:16:0.004887585::3:cv::5::Ambient air temperature sensor voltage;0:16:0.004887586::3:cv::5::Ambient temperature sensor voltage
2203BC;0:16:0.0625::15:scv::::VCT intake cam, desired;0:16:0.0625::15:sv:-50:40::VCT intake cam desired
2203BD;0:16:0.0001220703:::scv::3.9::Closed loop lambda correction;0:16:0.0001220703:::sv::::Closed loop lambda correction
2203C0;0:1:::7:c::::Misfire monitor status
2203CA;0:8:::4:c::148.889::Manifold charge temperature
2203DB;0:16:0.005::3:c::4.5::Exhaust differential pressure
2203DC;0:16:0.1::12:cv::241.3166::High pressure fuel pressure desired;0:16:0.1::12:cv::413.6856::High pressure fuel pressure desired;0:16:10::9:cv::::Fuel rail pressure, desired
2203DF;0:16:0.001525902::1:c::::Variable geometry turbocharger open
2203E8;0:16:0.000061035156:::scv:-1:1::Octane adjust ratio;0:16:0.000061035156:::scv::::Octane adjust ratio;0:16:0.000061035156:::sv::1::Octane adjust ratio
2203EC;0:16:0.001953125::15:sc::::Ignition correction, cylinder 1
2203FB;0:8:0.3921569::1:c::::Exhaust gas recirculation open
220403;0:16::::c::::Knock sensor, 1
220415;0:16:::9:sc::::Engine oil pressure
220416;0:8::-4::c::::Glow plug, commanded status;22:1:::7:c::::Low oil pressure switch
22042C;0:16:0.001525902::28:cv::::Diesel particulate filter particulate matter accumulation;0:16:0.08719441:-57.14286:1:v::::Diesel particulate filter soot level percentage
22042D;0:16:0.001525902::28:c::::Diesel particulate filter particulate matter generation
220432;0:16::::c::::Diesel particulate filter regeneration count
220433;0:16::::c::::Diesel particulate filter lamp count
220434;0:24:0.3862426::6:::::Distance since last complete regeneration;8:24:0.001525902::6:c::::Distance since last regeneration
220435;0:8::::c::::Oil dilution events
22044B;0:16:0.001525902::28:c::::Diesel particulate filter particulate matter accumulation (desired)
220451;0:8:0.3921569::1:c::::Oxygen concentration
220460;0:16:0.0009765625::3:sc::5::Charge air temperature sensor voltage
220462;0:16:0.003051758::1:c::100::Wastegate duty cycle
22050F;0:8:0.3921569::11:c::::Variable geometry turbocharger open
220519;0:16:4::6:c::::Distance since oil changed
220522;0:8::-40:4:c::::Fuel temp
22053B;0:8::::c::::Catalyst damaging misfires, cylinder 1;8:8::::c::::Catalyst damaging misfires, cylinder 2;16:8::::c::::Catalyst damaging misfires, cylinder 3;24:8::::c::::Catalyst damaging misfires, cylinder 4;64:8::::c::::Emission failure misfires, cylinder 1;72:8::::c::::Emission failure misfires, cylinder 2;80:8::::c::::Emission failure misfires, cylinder 3;88:8::::c::::Emission failure misfires, cylinder 4;160:16::::c::::Catalyst damaging misfires total during this trip;176:8::::c::::Emission failure misfires total during this trip
22057D;0:8:0.5:-40:4:c::::Ambient temperature, alternate
220580;0:8:0.3921569::1:c::::Grill shutter position
220700;0:8::::c::::Intake temperature fault
220707;0:8:0.3921569::1:c::::Grill shutter duty cycle
220900;0:16:0.001::3:c::::Manifold absolute pressure voltage
220914;0:16:0.001::3:c::::APP sensor 1 voltage
220915;0:16:0.001::3:c::::APP sensor 2 voltage
220917;0:16:0.001::3:c::::Throttle position 1 voltage
220918;0:16:0.001::3:c::::Throttle position 2 voltage
22091A;0:16:0.001953125::15:c::::Throttle control desired
22093C;0:16:0.001953125::15:c::::Throttle position actual
220967;5:1:::7:c::::Cooling fan relay control
220968;7:1:::7:c::::Generator warning light
22096E;0:16:0.25::17:c::::Idle speed
22097C;0:16:0.0004882812::3:c::::Generator voltage desired
22098E;0:16::::c::::Exhaust gas recirculation purge steps
22099B;0:8:::7:c::1::A/C compressor, state
2209CD;0:8::::c::::Engine 09CD one-byte reply;0:16:0.1:::::::Injector control module cam and crank sync
221101;0:1:::7:c::::Power steering position switch;4:1:::7:c::::In gear switch;6:1:::7:c::::Brake on/off switch;7:1:::7:c::::A/C relay
221103;2:1:::7:c::::Malfunction indicator lamp;3:1:::7:c::::Intake manifold runner control;4:1:::7:c::::Cooling fan relay control;5:1:::7:c::::Cooling fan relay control
221104;7:1:::7:c::::A/C refrigerant pressure switch
221126;0:8:::10:c::::Engine run time
22114A;0:16:0.001::3:cv::::Intake air temp voltage;0:16::::cv::::Intake air temp voltage, raw
22114D;0:16:0.001::3:cv::::Engine coolant temp voltage;0:16::::cv::::Engine coolant temp voltage, raw
221166;0:16:0.003051758::1:c::100::Evaporative purge
221169;0:16:0.015625::3:cv::::Throttle position closed voltage;0:16::::cv::::Throttle position closed voltage, raw
22116B;0:16:0.25::15:sc:-80:80::Ignition timing, cylinder 1
221174;0:16:0.0009765625::3:c::::O2 sensor 1-2 voltage
221177;0:16:0.001::3:cv::::Mass air-flow voltage;0:16::::cv::::Mass air-flow voltage, raw
2211B8;0:16:0.6103::17:c::::Torque converter slip
221279;0:16:0.004887586::3:c::5::Intake temperature sensor voltage
221310;0:8::::::::Engine oil temperature;0:16:0.01:-40:4:c::::Engine oil temperature
221340;0:8:0.3921569::1:c::::Accelerator pedal position, full range
221410;0:16:0.008:::cv::::Injector fuel pulse width;0:16:0.008::22:cv::::Fuel pulse width
221505;0:16:0.0078125::16:c::200::Vehicle speed, high resolution
22160D;6:1:::7:c::::Variable intake air control
221631;6:1:::7:c::::O2 sensor 2 heater control, rear;7:1:::7:c::::O2 sensor 1 heater control, front
22163E;0:16:0.01220703::1:cv::::Rear O2 sensor fuel trim;0:16::::cv::::Rear O2 sensor fuel trim, raw;0:16:0.01220703::1:scv::::Rear O2 sensor fuel trim
2216B3;0:16:0.001::3:cv::::BARO sensor voltage;0:16::::cv::::BARO sensor voltage, raw
2216CD;0:16:0.0625::15:c::::Valve timing actual
2216CE;0:16:0.0625::15:cv::::Valve timing error;0:16::::cv::::Valve timing error, raw
2216CF;0:16:0.003051804::1:c::::Valve timing OCV control duty
2216E8;0:16:0.003051804::1:cv::::Generator field coil control duty;0:16:0.003052::1:cv::100::Commanded generator duty
2216E9;0:16:0.125::3:c::::Generator output voltage
2216F0;0:16::::c::::Tire revolutions per mile
221706;1:1:::7:c::::Lambda modification switch;7:1:::7:c::::High detonation switch
221718;7:1:::7:c::::Fuel pump relay switch
221746;0:8:0.3521127::15:c::::Knock retard
22174F;0:8:0.1148:::c::::Air/fuel ratio, actual
2217F4;0:16:0.000000561::2:cv::0.036::EVAP LDP monitoring current;0:16:0.000000561::2:cv::::EVAP LDP monitoring current
2217F5;0:16:0.000000561::2:cv::0.036::EVAP LDP reference current;0:16:0.000000561::2:cv::::EVAP LDP reference current
2217F7;0:16:0.000000561::2:cv::0.036::EVAP LDP idle current;0:16:0.000000561::2:cv::::EVAP LDP idle current
2217F8;0:16:0.000000561::2:cv::0.036::EVAP LDP small leak detect value;0:16:0.000000561::2:cv::::EVAP LDP small leak detect value
2217FA;0:16:0.000000561::2:cv::0.036::EVAP LDP incorrect purge flow value;0:16:0.000000561::2:cv::::EVAP LDP incorrect purge flow value
221E12;0:8::::cv:::82:Current gear;0:8::::v:::88:Current gear, transmission module;0:8::::v::::Current gear
221E13;0:16:0.25::17:c::::Actual turbine shaft speed
221E14;0:16:0.25::17:sc::::Actual torque converter slip
221E16;0:16:0.0002441406:::c::10::Axle gear ratio, measured
221E19;0:16:0.0002441444:::c::::Gear ratio, commanded
221E1A;0:16:2::9:sc::::Transmission pressure, commanded
221E1B;0:16:0.25::17:c::::Actual output shaft speed
221E1C;0:16:0.0625::4:scv:-500:500::Transmission oil temperature;0:16:0.0625::4:scv:-40:255::Transmission oil temperature;0:16:0.0625::4:v::255::Transmission oil temperature
221E1F;0:8::::cv::6::Gear, engaged;0:8::::cv:::87:Gear, engaged
221E23;0:8::::cv:::83:Shift gear;0:8::::cv::::Transmission range code;0:8::::v:::89:Shift gear
221E35;0:16:0.25::17:sc::::Desired torque converter slip
222028;0:16:0.01::9:sc::::Brake booster pressure
22280A;0:16:0.78125::9:c::::Brake fluid pressure
224028;0:8:::1:c::::Battery estimated state of charge
224029;0:8::-40:4:c::::Battery fluid temperature
229800;0:16:0.0009765625::3:sc::5::A/C compressor pressure sensor voltage
22A211;0:16:0.1:::::::4 wheel drive engaged;3:1:::7:c::::Idle validation switch;5:1:::7:c::::Park neutral position switch;6:1:::7:c::::Brake pressure applied switch;7:1:::7:c::::Clutch pedal position switch
22A216;0:16:0.000076295109::3:c::::Cruise control voltage
22D137;0:8::::c::::DTC counter
22D988;0:16:0.005:-100:5:c::::Battery accumulated amp hours
22DA01;6:1:::7:c::::Oil pressure solenoid valve, open
22DA9D;0:16:0.00001::33:c::::Battery internal resistance
22DAB6;0:16::::c::::Cylinder 1 misfire average;16:16::::c::::Cylinder 2 misfire average;32:16::::c::::Cylinder 3 misfire average;48:16::::c::::Cylinder 4 misfire average;64:16::::c::::Cylinder 5 misfire average;80:16::::c::::Cylinder 6 misfire average;96:16::::c::::Cylinder 7 misfire average;112:16::::c::::Cylinder 8 misfire average
22DD01;0:24:::6:cv::::Odometer;0:24:::6:v::4294967::Odometer
22F404;0:8:0.3921569::1:c::::Engine load
22F405;0:8::-40:4:c::::Cylinder head temperature
22F406;0:8:0.78125:-100:1:c::::Fuel trim, short term
22F407;0:8:0.78125:-100:1:c::::Fuel trim, long term
22F40B;0:8:0.01000009::12:c::2.482114::Manifold pressure
22F40C;0:16:0.25::17:c::::Engine speed
22F40D;0:8:::16:c::::Vehicle speed
22F40E;0:8:0.5:-64::cv::::Ignition angle before top dead center;0:8:0.5:-64:15:cv::::Ignition timing advance
22F40F;0:8::-40:4:c::::Intake temperature, alternate
22F411;0:8:0.3921569::1:c::::Intake shutter valve position
22F41F;0:16:::10:c::::Engine run time
22F421;0:16:::6:c::::Distance with MIL
22F423;0:16:100::13:cv::::Fuel pressure;0:16:10::9:v::::Fuel rail gauge pressure
22F42C;0:8:::1:cv::100::Exhaust gas recirculation;0:8:0.3921569::1:cv::::Exhaust gas recirculation
22F42F;0:8:0.3921569::1:cv::::Fuel level;0:8::::v::::Fuel level (alternative)
22F430;0:8::::c::::Warm-ups since DTC clear
22F431;0:16:::6:c::::Distance since DTC clear
22F433;0:8:::9:c::::Barometric pressure
22F434;0:16:0.000446787:::c::::Air/fuel ratio
22F43C;0:16:0.1:-40:4:c::::Catalyst temperature
22F442;0:16:0.001::3:c::::Battery voltage
22F443;0:16:0.3921569::1:c::::Engine load, actual
22F446;0:8::-40:4:c::::Ambient air temperature
22F449;0:8:0.3921569::1:c::::Accelerator pedal position
22F44A;0:8:0.3921569::1:c::::M3 APP, CAN
22F45C;0:8::-40:4:cv::::Engine oil temperature;0:8::::v::::Engine oil pressure
22F45E;0:16:0.05::14:cv::::Engine fuel rate;0:16:0.05::38:cv::::Engine fuel rate
22F462;0:8::-125:1:cv::100::Actual engine percent torque;0:8::-125:1:cv::::Actual engine percent torque
22F463;0:16:::20:c::::Engine reference torque
22F469;8:8:0.3921569::1:c::::Exhaust gas recirculation A valve position, desired;16:8:0.3921569::1:c::::Exhaust gas recirculation A valve position;24:8:0.78125:-100:1:c::::Exhaust gas recirculation A error;32:8:0.3921569::1:c::::Exhaust gas recirculation B valve position, desired;40:8:0.3921569::1:c::::Exhaust gas recirculation B valve position;48:8:0.78125:-100:1:c::::Exhaust gas recirculation B error
22F47A;8:16:0.01::9:sc::::Diesel particulate filter differential pressure
22F4A6;0:32:0.1::6:c::::Vehicle odometer
22F817;32:32:0.1::6:c::::Total distance, lifetime
22FD18;0:8:12.15686::9:c::::Air conditioning pressure
2100;64:8::-40:4:::::Engine oil temperature;184:16:0.001::22:::::Injection time;304:16:0.01::36:::::Mass air flow rate
2121;8:8:::16:::::Cruise control speed
2151;40:16:0.01::6:::::Previous trip distance;56:8::-40:4:::::Variable valve timing oil temperature;72:8::-40:4:::::Engine oil temperature
2182;0:16:0.00390625:-40:4:::::Transmission temperature, pan;16:16:0.00390625:-40:4:::::Transmission temperature, torque converter
22030F;0:16:0.000030517578:::v::::Lambda, commanded;0:16:0.0000305176:::v::::Commanded lambda
22031B;0:16:0.0625::15:v::50::VCT exhaust camshaft error;0:16:0.0625::15:sv:-50:50::VCT exhaust camshaft error
22033D;0:16:0.25::43:::::Mass airflow sensor frequency
22033E;0:16:0.000076285436::12:v::4.136856::Throttle inlet pressure absolute;0:16:0.000076285438::12:v::4.136856::Throttle inlet pressure absolute;0:16:0.000076285434::12:v::4.136856::Throttle inlet pressure
220341;0:8:0.625:-40:4:::::Boost air temperature
220370;0:16:0.25::9:::::Manifold absolute pressure, high resolution
22038C;0:8:0.015625:::s::::Misfire acceleration, cylinder 5
220398;0:8:0.015625:::s::::Misfire acceleration, cylinder 6
2203BB;0:16:0.0625::15:sv::::VCT exhaust cam, desired;0:16:0.0625::15:sv::50::VCT exhaust cam desired
2203C3;0:8:0.5::1:::::Fuel rail pressure control
2203E3;0:16:0.000977::3:s::::PF differential pressure feedback EGR sensor voltage
2203E5;0:16:0.0048828::3:::::Air conditioning load signal voltage
2203F3;0:8::-40:4:::::Sump oil temperature measured
2203F4;0:8:5::4:::::Exhaust gas temperature 1
2203F5;0:8:5::4:::::Exhaust gas temperature 2
220404;0:16::::::::Knock sensor, 2
22041F;0:8:0.02999221::12:::7.584236::Fuel pressure, low desired
220427;0:8:0.003921569:::::::Bypass valve
220429;0:16:0.015625::4:s::::Fuel temperature a
22042B;0:16:0.001525902::28:::::Diesel particulate filter particulate matter accumulation 2
220455;0:16:0.003051851::1:::::Alternator 2 monitor
220461;0:16:0.015625:-40:4:s:-40:189::Charge air temperature
220466;0:16:0.000076285434::12:::::Throttle inlet pressure, desired
22046F;0:8::::::7::Injection mode
220487;0:8:0.25::14:::::Diesel exhaust fluid level
22048F;0:16:0.5::13:s::::Fuel correction, cylinder 6;8:24:0.0000078125:::s::::Cylinder 6 fuel balance correction
2204A5;8:24:0.0000078125:::s::::Cylinder 8 fuel balance correction
2204A6;8:24:0.0000078125:::s::::Cylinder 7 fuel balance correction
2204AA;8:24:0.0000078125:::s::::Cylinder 1 fuel quantity
2204AB;8:24:0.0000078125:::s::::Cylinder 2 fuel quantity
2204AC;8:24:0.0000078125:::s::::Cylinder 3 fuel quantity
2204AD;8:24:0.0000078125:::s::::Cylinder 4 fuel quantity
2204AE;8:24:0.0000078125:::s::::Cylinder 5 fuel quantity
2204AF;8:24:0.0000078125:::s::::Cylinder 6 fuel quantity
2204B0;8:24:0.0000078125:::s::::Cylinder 7 fuel quantity
2204B1;8:24:0.0000078125:::s::::Cylinder 8 fuel quantity
2204F7;0:16:0.01562::2:s::::Generator current
220508;0:16:8::13:::::Charge air cooler temperature;7:1:8::7:::::Calculated soot in oil
22051C;0:8::-40:4:::::Charge air temperature
22051D;0:8::-40:4:::::Cylinder head temperature
22052E;0:8:0.3921569::1:::::Exhaust gas recirculation open
22053F;0:16:0.01525902::13:::::Time since last oil change
220542;0:16:::6:::::Max distance to oil change
220543;0:8::-40:4:::::Exhaust gas recirculation temperature
220548;0:16:0.005000116::12:s::13.78952::Fuel pressure, low actual
22054B;0:8:::1:::100::Oil life remaining
22054C;0:8:::1:::::Dilution of oil with fuel
22054D;0:16:0.0009765625::3:s::5::Fuel pressure sensor voltage, low
22055D;0:16:0.0312::4:s::::Exhaust gas recirculation cooler outlet temperature
220569;0:16:0.0312::4:s::::Exhaust gas recirculation cooler inlet temperature
220579;0:16:::1:::::Diesel particulate filter soot load, variant 2
220598;0:8::::::::Raw first byte of 7E0 22 0598
2205AC;0:8::::::::Knock counter, cylinder 1
2205AD;0:8::::::::Knock counter, cylinder 2
2205AE;0:8::::::::Knock counter, cylinder 3
2205AF;0:8::::::::Knock counter, cylinder 4
2205B0;0:8::::::::Knock counter, cylinder 5
2205B1;0:8::::::::Knock counter, cylinder 6
2205BE;0:16:0.0625::9:::::Turbo inlet pressure
2205EF;0:16:::9:::::Engine oil pressure - desired
2205FC;0:16:0.015625::4:s::::Cylinder head temperature, sensor 2
220604;0:16:::9:s::::A/C refrigerant pressure
22064E;0:16:0.5::9:::::Low side fuel rail pressure
220651;0:8::::::::Raw first byte of 7E0 22 0651
22070D;0:16:0.0625::4:s::::Transfer case fluid temperature
22092C;0:16:0.5555556:-17.77778:4:::::Transmission fluid temperature, variant 6
220966;0:8:0.0078125:::::::Diesel particulate filter regen status
22096C;0:16:0.003051851::1:::::Exhaust gas recirculation throttle position signal
22096D;0:16:0.003051851::1:::::Variable geometry turbo duty cycle
22098A;0:16:0.5::13:s::::Fuel correction, cylinder 1;8:24:0.0000078125:::s::::Cylinder 1 fuel balance correction
22098B;0:16:0.5::13:s::::Fuel correction, cylinder 2;8:24:0.0000078125:::s::::Cylinder 2 fuel balance correction
22098C;0:16:0.5::13:s::::Fuel correction, cylinder 3;8:24:0.0000078125:::s::::Cylinder 3 fuel balance correction
22098D;0:16:0.5::13:s::::Fuel correction, cylinder 4;8:24:0.0000078125:::s::::Cylinder 4 fuel balance correction
220991;0:16::-40:4:::1500::Exhaust gas temperature after turbo, before oxidation catalyst
220992;0:16::-40:4:::1500::Exhaust gas temperature after oxidation catalyst, before particulate f
22099F;0:16:0.25::17:::::Fan speed sensor
2209CB;0:16:0.7375621::20:::::Torque into torque converter
2209CF;0:16:0.00390625::3:::::Injector control module logic power
2209D0;0:16:0.00390625::3:::::Injector control module main power
2209D2;0:16:0.003051851::1:::::Exhaust gas recirculation valve position, desired
2209D4;0:8:0.5::1:::::Accelerator pedal position
2209DB;0:8:::9:::::Turbo boost
2209FE;0:16:0.003051851::1:::::Exhaust gas recirculation valve position measured
22111F;0:8::-50:4:::::Engine oil temperature 2
221123;0:16:0.5555556:-17.77778:4:::::Intake air temperature 1
221127;0:8:0.4232988::9:v::::Barometric pressure;0:8:4.232988::9:v::::Barometric pressure
22113C;0:8:::1:::100::Exhaust gas recirculation duty cycle
221141;0:16:0.000022::10:v::0.05::Injector impulse width;0:16:0.2:::v::::Fuel pump pulse width, bank 1
221142;0:16:0.2:::::::Fuel pump pulse width, bank 2
22115F;0:16:0.1:-40:4:::::Exhaust gas recirculation temperature a
221161;0:16:0.1:-40:4:::::Exhaust gas recirculation inlet temperature
22116C;0:16:7.928974::9:::::Diesel particulate filter delta pressure
221171;0:16::-40:4:::1500::Exhaust gas temperature after particulate filter
221172;0:8:0.0625::3:::::Battery voltage
2211B3;0:8:0.5:::::::Transmission gear
2211B5;0:16:0.025::17:::::Transmission output shaft speed
2211BA;0:16:0.06097561:::::::Converter speed ratio
2211BD;0:16:0.0625::4:::::Transmission temperature, variant 5
2211C0;0:8:34.4738::9:::::Torque converter line pressure
2211D3;0:16:0.5::13:s::::Fuel correction, cylinder 5;8:24:0.0000078125:::s::::Cylinder 5 fuel balance correction
221305;0:16:0.00015625::12:::::Boost, desired
221313;0:8::-40:4:::::Engine oil temperature, variant 2
221411;0:16:0.0625:::::::Volume fuel, desired
221412;0:16:0.0625:::::::Mass fuel, desired
221434;0:8:0.390625::1:::::Injection pressure regulator duty cycle
221440;0:16:0.0689476::12:::::Boost
221445;0:16:0.00249935::12:::::Exhaust back pressure
221446;0:16:0.03930013::12:::::Injection control pressure
22160E;0:16::::::::Cylinder 1 misfire count
22160F;0:16::::::::Cylinder 2 misfire count
221610;0:16::::::::Cylinder 3 misfire count
221611;0:16::::::::Cylinder 4 misfire count
221612;0:16::::::::Cylinder 5 misfire count
221613;0:16::::::::Cylinder 6 misfire count
221614;0:16::::::::Cylinder 7 misfire count
221615;0:16::::::::Cylinder 8 misfire count
221616;0:16::::::::Total misfire count
221624;0:16:0.5555556:-17.77778:4:::::Cylinder head temperature
221639;0:16:0.009990507::12:::::Fuel tank pressure
22163A;0:8:0.2711636::20:::::Torque into torque converter
22163B;0:8:15.74803:::::::Transmission gear ratio
221672;0:8:0.78125::1:::::Fuel pump duty cycle
221674;0:16:0.06944444:-17.77778:4:::::Transmission fluid temperature, variant 1
221685;0:16:0.1561111:-17.77778:4:::::Cylinder head temperature, alternate
22168B;0:16:0.000008::10:::0.1::Fuel injection impulse width
2216A8;0:16:0.5555556:-17.77778:4:::::Intake air temperature 2
2216AD;0:8:0.01960784::3:::::Injection control pressure sensor voltage
2216C1;0:16:0.003051851::1:::::Fuel level
2216E0;0:8::-40:4:::::Manifold air temperature
2216E1;0:8:0.390625::1:::::Wastegate duty cycle;0:16:0.01526::1:::100::Wastegate control
221723;0:8:0.625:-39.4:4:::119::Boosted air temperature
2217B3;0:8:0.9333333:-49.44444:4:::::Transmission temperature, variant 1
221E62;0:8:0.3921569::1:::::All-wheel drive clutch diagnostic signal
221E63;0:8:0.3921569::1:::::All-wheel drive clutch, commanded control signal
224194;0:16:0.1::6:::::Distance to empty, calculated
224195;0:16:0.1::6:::::Distance to empty, displayed
229859;0:8:::1:::100::Cabin PTC heater output control
22C974;0:16:0.001:8.192::::::Diesel particulate filter soot level
22D113;0:16:0.05::2:::::Alternator current output
22D900;0:16:0.2::9:::::Air conditioning pressure
22D909;0:8::::::::Air conditioning relay
22D916;0:16:0.1:::::::Air flow/cycle, mg/s
22D91C;0:16:0.001::4:::::M3 IAT, MAF
22D91F;0:16:0.1::13:::::Air mass, desired
22D924;0:16:0.01::2:::::Alternator, amps
22D941;0:16:0.1::9:::::Boost pressure
22D943;0:8:0.3921569:::::::Brake switch
22D94F;0:8::::::::System relay
22D950;0:8::::::::Starter relay
22D953;0:8::::::::Battery relay
22D95B;0:8::::::::Coolant pump relay
22D96C;0:16:0.01::1:::::M3 EGR DC
22D96D;0:16:0.01::1:::::Exhaust gas recirculation valve, commanded position II
22D99C;0:16:0.1:-273:4:s::::Fuel temperature
22D9A0;16:16:0.01::1:::::Glow plugs
22D9A1;0:8::-60:4:::::Transmission fluid temperature, variant 3
22D9AB;0:16:0.1:-273.14:4:s::::Intake air temperature, manifold sensor
22D9B8;0:8:0.625:-40:4:::::Control module temperature
22D9DC;0:16:0.1:-273.14:4:::::Engine oil temperature
22D9E4;0:16:0.1::9:::::Boost pressure, desired value
22D9EE;0:16:::23:::::Fuel pressure regulator valve current
22D9F2;0:16:0.01::13:::::Diesel particulate filter soot;16:16:0.0001::18:::::M3 DPF soot
22D9F3;0:16:::13:::::M3 diff.press.
22D9F9;0:16:0.1:-273.14:4:::::Diesel particulate filter temperature
22D9FF;0:16:100::13:::::Fuel pressure nominal value
22DA03;0:16::::::::Misfire catalytic damage total - petrol
22DA04;0:16::::::::Misfire emission related total - petrol
22DA12;0:8::::::::Starter relay 1
22DA40;0:8::::s::::Gear, AT position
22DA59;0:16:0.1::22:::::Front oxygen sensor heating
22DAA1;0:16:0.001:-32.768::::::Timing chain elongation angle;16:16:0.001:-32.768::::::Timing chain elongation angle 2
22DAAD;0:16:::1:::::Exhaust gas recirculation valve position sensor
22DAC8;0:16:::13:s::::Diesel particulate filter pressure
22DAD2;0:16:0.01::1:::::Exhaust gas recirculation cooler bypass actuator position
22DAD5;0:16:0.01::1:::::Fuel volume control valve
22DB35;0:8::::::::Fuel filter heater
22DB77;0:16:0.1::22:::::Rear oxygen sensor heating
22DC00;0:16:0.01220852::1:::::Turbo control valve, bypass or variable nozzle
22DC01;0:16:::1:::::Exhaust gas recirculation valve, commanded position
22DC02;0:16:0.01::1:::::Fan
22DC10;0:16:0.01220852::1:::::Turbo control valve wastegate
22DC13;0:16:0.01::1:::::Fuel volume control valve
22DC14;0:8::::::::Fuel filter heater
22DD05;0:8::-40:4:::::Exterior ambient temperature
22EE7F;0:8:::1:::::Exhaust gas recirculation bypass valve
22EE84;0:8::::::::Supercharger clutch, requested position
22EEEB;0:8::::::::Starter relay 2
22EF44;0:16:0.1::9:s::::Start/stop brake booster pressure
22EF4E;0:16:0.1::9:::::Engine oil pressure
22EF51;0:8::::::::Start/stop battery relay
22EF52;0:8::::::::Start/stop secondary battery relay
22EF59;0:16:0.01::1:::::Fuel pump low pressure side duty cycle
22F403;0:8::::::::Fuel system 1 status
22F46B;0:16:0.1:-40:4:::::Exhaust gas recirculation temperature
22F46F;8:8:8::9:::::Turbocharger a compressor inlet pressure;16:8:8::9:::::Turbocharger b compressor inlet pressure
22F470;8:16:0.03125::9:::::Intake manifold absolute pressure, desired;24:16:0.03125::9:::::Intake manifold absolute pressure
22F477;16:8::-40:4:::::Charge air cooler temperature
22F478;0:16:0.1:-40:4:::::Exhaust gas temperature, bank 1
22F48B;0:16:0.1:::::::Diesel particulate filter regeneration status
22F49D;0:16:0.02::36:::::Engine fuel rate;16:16:0.02::36:::::Vehicle fuel rate
22F6A2;96:8::::::::Cylinder 1 misfire
22F6A3;96:8::::::::Cylinder 2 misfire
22F6A4;96:8::::::::Cylinder 3 misfire
22F6A5;96:8::::::::Cylinder 4 misfire
22FD8A;0:16:0.009977908::6:::::Distance since last complete DPF regeneration
=7E1/7E9///
2217B3;0:8:0.9333333:-49.44444:4:c::::Transmission temperature v5
221E12;0:8::::c:::88:Gear
221E16;0:16:0.0002441406:::c::::AT, actual gear ratio
221E1B;0:16:::17:c::::Slave A/T
221E1C;0:16:0.0625::4:scv:-500:500::Transmission temperature;0:16:0.0625::4:scv:-40:300::Transmission fluid temperature;0:16:0.0625::4:v::::Transmission fluid temperature, variant 4
221E24;0:8::::c::::Torque converter lock-up
221EC7;0:16:0.02::20:sc::::Torque, desired
221EE4;0:16:0.02::20:sc::::Torque, actual
22D904;0:16:::4:sc::::Transmission fluid temperature, variant 2
22DD01;0:24:::6:c::::Transmission odometer
2104;0:16:0.25:894:17:::::Torque converter slip;16:16:0.25::17:::::Primary pulley;32:16:0.25::17:::::Secondary pulley;48:8:::16:::::Vehicle speed;72:8::-40:4:::::Transmission fluid temperature;80:16:0.025::13:::::Line pressure;104:16:0.01:-327.68:1:::::Slope sensor;448:8:64::17:::::Engine RPM;576:16:0.001:::::::Gear ratio
2211B3;0:8:0.5:::::::Transmission gear
2211BD;0:16:0.0625::4:::::Transmission temperature, variant 6
22163A;0:8:0.2711636::20:::::Torque into torque converter, variant 2
221674;0:16:0.5555556:-17.77778:4:v::::Transmission fluid temperature, variant 2;0:16:0.06944444:-17.77778:4:v::::Transmission fluid temperature
22180F;0:8::::::::Transmission fluid fluid quality
221A12;0:8::::::::Selector and gear code
221E14;0:16:::1:::::A/T converter
221E19;0:16:0.001:::::::Transmission expected gear ratio
221E1E;0:16:::23:::::Transmission line pressure solenoid current, requested
221E1F;0:16:0.0625:::s::::Gear
221E2F;0:16:::17:::::Leading A/T
221E3F;0:16:::4:sv::::Transmission fluid temperature, variant 5;0:16:0.25::4:sv::::Transmission fluid temperature
221E40;0:16:::23:::::Transmission line pressure solenoid current
221E41;0:16:::23:::::Torque converter lock-up solenoid current, requested
221E42;0:16:::23:::::Transmission linear pressure solenoid SLC1, requested, current
221E43;0:16:::23:::::Transmission linear pressure solenoid SLC2, requested, current
221E44;0:16:::23:::::Transmission linear pressure solenoid SLC3, requested, current
221E45;0:16:::23:::::Transmission linear pressure solenoid SLB1, requested, current
221E47;0:16:::23:::::Torque converter lock-up solenoid current
221E48;0:16:::23:::::Transmission linear pressure solenoid SLC1 current
221E49;0:16:::23:::::Transmission linear pressure solenoid SLC2 current
221E4A;0:16:::23:::::Transmission linear pressure solenoid SLC3 current
224972;0:16:100:160:4:::::Generator coil temperature
226310;0:8::::::::Transmission gear selector p, 0 r, 1 n, 2 d, 3
22D90C;0:16:::23:::::SLC1 current
22D90F;0:16:::23:::::SLC2 current
22D910;0:16:::23:::::SLC3 current
22DA34;0:16:0.0002441406:::::::Gear ratio, actual
22DA3B;0:16:::4:s::::Transmission fluid temperature, variant 2
22DA3C;0:8:0.3333333:-0.333333::::::Transmission lock-up function
22DA47;0:16:0.001:::::::Gear ratio expected
22DA49;0:16:::23:::::Transmission line pressure solenoid current, requested
22DA4A;0:16:::23:::::Transmission line pressure solenoid current
22DA4B;0:16:::23:::::Torque converter lock-up solenoid, requested
22DA4C;0:16:::23:::::Torque converter lock-up solenoid
22DA4D;0:16:::23:::::Transmission linear pressure solenoid SL1, requested, current
22DA4E;0:16:::23:::::Transmission linear pressure solenoid SL1 current
22DA4F;0:16:::23:::::Transmission linear pressure solenoid SL2, requested, current
22DA50;0:16:::23:::::Transmission linear pressure solenoid SL2 current
22DA51;0:16:::23:::::Transmission linear pressure solenoid SL3, requested, current
22DA52;0:16:::23:::::Transmission linear pressure solenoid SL3 current
22DCE4;0:8::::::::Transmission kickdown
22DCEA;0:8:0.5:::::::Transmission selector
22DCF0;0:16:0.1::20:::::Transmission torque limiting
22DD02;0:8:0.25::3:::::Transmission control module supply voltage
22DD81;8:8::::::::Transmission gear
22DD89;0:8::::::::Transmission solenoid S1 status
22DD8A;0:8::::::::Transmission solenoid S2 status
22DD8D;0:16:0.1::20:s::::Transmission torque
22DD8E;0:16:0.1::1:::::Accelerator pedal position
22DF08;0:8:0.003921569:::::::Transmission start lock - start approved
22E504;0:8::::::::Brake pedal position
=7E2/7EA///
22480B;0:16:0.02::2:s::::High voltage current
22480D;0:16::::::::High-voltage battery voltage, raw count
224842;0:16:::2:::::High voltage charger current, requested
224844;0:8:2::3:::::High voltage charger voltage, requested
22484A;0:16::::v::::High voltage charger output voltage, raw count;0:16:0.01::3:v::600::HV charger output voltage
22484D;0:8::::::::High voltage charger status
22484E;0:16::::v::::High voltage charger input power available, raw count;0:16:0.005::32:v::::HV charger input power available
22484F;0:8::::::::High voltage charger status
224850;0:16:0.01::2:::::Charger DC output current
224851;0:8::::v::::Charging station connection, raw count;0:8::::v:::90:Charger type
22485E;0:16:0.01::3:::300::HV AC charger input voltage
22485F;0:8:::2:::100::HV AC charger input current"""
    const val MAZDA_1 = """=7E2/7EA///
224860;0:8:0.5::43:::90::HV AC charger input frequency
224861;0:8:0.5::1:::100::HV charger pilot duty cycle
224862;0:8:::::::91:HV charger proximity status
224888;0:8::-40:4:::::HV AC charger coupler temperature
224897;0:8::-40:4:::::HV DC charger coupler temperature 1
22489E;0:8::::v::::High voltage DC charger status;0:8::::v:::92:HV DC charger status
2248A0;0:8:0.02::3:::::HV charger proximity voltage
2248A4;0:8::-40:4:::::HV DC charger coupler temperature 3
2248A5;0:8:::1:v::100::HV charger output reduction temperature;0:8:::1:v::::High voltage charger output reduction temperature
2248B6;0:8:0.1::3:v::15::HV charger pilot voltage;0:8:0.1::3:v::::High voltage charger pilot voltage
2248B7;0:8:::::::93:Charger digital mode
2248BC;0:16:0.05::2:v::::HV battery maximum charge current;0:16::::v::::High voltage charger pilot voltage, raw count
2248C4;0:16:0.05::32:v::::HV charger maximum power;0:16:::32:v::::High voltage charger, maximum power
22D00C;0:8::-40:4:::::High voltage DC charger coupler temperature
22D117;0:8::-40:4:::::High voltage AC charger coupler temperature
22DD04;0:8::-40:4:::::Interior temperature
22DD05;0:8::-40:4:::::Exterior temperature
=7E3/7EB///
22F405;0:8::-40:4:c::::Coolant temperature
229A03;0:8:0.1::3:::::Fuel heater fan adjustment
229A04;0:8:0.3921569::1:::::Glow plug pulse ratio
229A06;0:8::::::::Combustion air fan
229A08;0:8::::::::Operating state
229A0B;0:16:::13:::::Burning time, hours;16:8::::::::Burning time, minutes
229A0C;0:16:::13:::::Running time, hours;16:8::::::::Running time, minutes
229A0D;0:16::::::::Counter
229A0E;0:16::::::::Parking heater counter
229A0F;0:16::::::::Supplementary heater counter
22DD04;0:8::-40:4:::::In car temperature
22DD06;0:8::::::::Power mode
=7E4/7EC///
22000F;0:8::-39.88889:4:::::High voltage battery intake air temperature
220117;0:8:::3:::::Coolant pump b control speed, commanded
22011A;0:8:::3:::::Coolant pump a control speed, commanded
2205A1;0:8:::1:::100::Target/desired state of charge
220701;0:8:25::17:::::Fan speed demanded
220702;0:8:25::17:::::Fan speed indicated
224800;0:8::-50:4:::::HV battery temperature
224801;0:16:0.002::1:::100::HV battery charge
224803;0:16:0.001::3:::::HV positive leakage voltage
224804;0:16:0.001::3:::::HV negative leakage voltage
224805;0:16:0.01::3:v::::Contactor voltage positive;0:16:0.1::3:v::300::Contactor voltage positive
224806;0:16:0.01::3:v::::Contactor voltage negative;0:16:0.1::3:v::300::Contactor voltage negative
224807;0:16:0.01::3:::::Contactor voltage total
224808;0:8::-50:4:::::Temperature range, maximum;8:8::-50:4:::::Temperature range, minimum;16:8::-50:4:::::Temperature range;24:8::-50:4:::::Temperature range average
224809;0:16:0.01::2:v::300::HV battery current high range;0:16:0.01::2:v::::Battery current, high range
22480A;0:16:0.02::2:s::::HV battery current, low range
22480B;0:16:0.02::2:sv:-300:300::HV battery current, alternate;0:16:0.02::2:sv::::High voltage battery current
22480D;0:16:0.01::3:::::HV battery voltage
224810;0:16:3.6::29:::::HV battery age
224811;0:16:::19:v::::High voltage leakage resistance bus positive;0:16::::v::::High voltage leakage resistance bus positive, raw count
224812;0:16:::19:::::High voltage leakage resistance bus negative
224813;0:16:::19:v::::Leakage resistance bus overall;0:16::::v::::High voltage leakage resistance bus overall, raw count;0:16:25:::v::::HV isolation resistance
224815;0:8:0.25::32:::::Maximum discharge power limit
224832;0:8:::4:::::Motor electronics coolant temperature
22483E;0:16:0.001::1:::::SOC variation battery modules
22483F;0:16:0.001::3:::::Voltage variation battery modules
224840;0:16:0.001::3:::::Minimum battery module voltage
224841;0:16:0.001::3:v::::Average battery module voltage;0:16:0.001::3:v::50::HV battery average module voltage
224842;0:16:0.01::2:::600::HV battery charge current requested
224844;0:8:2::3:::500::HV battery charge voltage requested
224845;0:8:0.5::1:::100::HV battery charge, displayed
224846;0:8::-50:4:::::HV battery coolant inlet temperature
224848;0:16:0.002::31:v::::HV battery energy;0:16:0.002::31:v::35::HV battery energy remaining
224849;0:8::-50:4:::::Lower pack coolant inlet temp;8:8::-50:4:::::Lower pack coolant outlet temp
22484A;0:16:0.01::3:::::Charger output voltage
22484D;0:8::::v:::94:HV battery charging status;0:8::::v:::100:Charging state
22484E;0:16:0.005::32:::::Charger input power available
22484F;0:8:::::::84:Charging state
224850;0:16:::2:v::::High voltage charger output current measured;0:16:0.01::2:v::600::HV charger output current measured
224851;0:8::::::::EV supply equipment type detected
224852;0:8:::32:::::Battery discharge power limit
22485C;0:16:0.1::5:::::Battery capacity
22485D;0:16:10::5:::::Battery pack lifetime charge out, throughput
224878;0:8::::::::Charging inhibit - requested
22489E;0:8::::::::DC charger status
2248AF;0:16:0.01::3:::::DC charging system contactor voltage
2248F9;0:16:0.1::2:sv:-600:600::HV battery current;0:16:0.1::2:sv::::High-voltage battery current
2248FB;0:16:0.1::32:::300::HV battery charge power limit
22490B;0:16:0.003051758::3:::::Traction battery voltage, alternate
22490C;0:8:0.5::1:::100::HV battery state of health
22496A;0:16:0.1::17:::::Traction motor speed
224983;0:8::-39.88889:4:::::Motor electronic coolant temperature II
226182;0:16:0.008192:::::::Odometer
22DD04;0:8::-40:4:::::Temperature inside car
22F45B;0:8:0.3921569::1:::::Hybrid battery pack remaining charge
=7E6/7EE///
221E1C;0:16:0.0625::4:sc:-300:300::Transmission temperature
221E12;0:8:::::::85:Gear commanded
221E2C;0:16:::17:s:-6000:12000::Primary motor speed
22481C;0:16:0.1::20:s:-200:200::Primary motor torque
22481D;0:16:0.1::3:s:-400:400::Primary motor inverter voltage
22481F;0:16:::4:sv:-40:300::Primary motor coil temperature;0:16:::4:sv::::Motor coil temperature
224820;0:16:1.8::4:s::::Generator coil temperature
224824;0:16:::4:s:-40:300::Primary motor inverter temperature
2248DE;0:16:0.001::32:::::Coolant heater power
2248DF;0:8:::::::95:Coolant heater operation mode
2248E0;0:8:::::::96:HV battery thermal operation mode
22DD05;0:8::-40:4:::::Outside temperature
=7E7/7EF///
224819;0:16:0.1::20:s::::Secondary motor torque, commanded
22481A;0:16:0.1::20:s:-200:200::Secondary motor torque
22481E;0:16:::4:s:-40:300::Secondary motor inverter temperature
224820;0:16:::4:s:-40:300::Secondary motor coil temperature
224821;0:16:::17:s:-6000:12000::Secondary motor speed
224823;0:16:0.1::3:s:-400:400::Secondary motor inverter voltage
=D01601/1EC02E80/1D//*
222B06;0:8:::16:::::Front left wheel speed
222B07;0:8:::16:::::Front right wheel speed
222B08;0:8:::16:::::Rear left wheel speed
222B09;0:8:::16:::::Rear right wheel speed
=D01602/1EC04E80/1D//*
220303;0:16:0.001::12:::::Compressor inlet sensor pressure;16:16:0.01:-40:4:::::Compressor inlet sensor temperature
220329;0:16:0.001::12:::::Compressor outlet sensor pressure;16:16:0.01:-40:4:::::Compressor outlet sensor temperature
22032B;0:16:0.01:-40:4:::::High voltage coolant heater A, inlet temperature;16:16:0.01:-40:4:::::High voltage coolant heater A, outlet temperature
22032F;16:8:50::17:::::Air conditioning compressor module a speed;24:8::::::::Air conditioning compressor module a status
220331;0:8:0.5::2:::::Air conditioning compressor module A current
=D01630/1EC60E80/1D//*
22033E;0:16:0.01::9:::::Boost air pressure after turbocharger
220341;0:8:0.625:-40:4:::::Boost air temperature
22D9EE;7:1:::7:::::Turbo bypass valve opened
22DC80;0:8:0.3921569::1:::::Wastegate position
22EE34;0:16:2::9:s::::Air conditioning pressure
22EE36;0:16:0.1:-273.14:4:::::Compressor inlet sensor temperature
22EE37;0:16:::9:s::::Engine oil pressure
22EE38;0:16:0.1:-273.14:4:::::Compressor outlet sensor temperature
22EE3E;0:16:0.007812::9:::::Charge air pressure
22EE40;0:16:0.1:-273.14:4:::::Water cooled condenser outlet sensor temperature
22EE46;0:16:0.1:-273.14:4:::::External temperature sensor, HV battery cooling module
22EE47;0:16:0.1:-273.14:4:::::Outside heat exchanger outlet sensor temperature
22EE48;0:32:::13:s::::Outside heat exchanger outlet sensor pressure
22EE4F;0:16:0.0005::13:::::Fuel high pressure
22EE57;0:16:0.1::9:s::::Fuel low pressure
22EE58;0:16:0.1:-273.14:4:::::Engine oil temperature
22EE62;0:16:0.01::1:::::Radiator cooling fan 1, requested speed
22EE6F;0:8:0.3921569::1:::::Accelerator pedal position;0:16:0.01::1:::::Engine coolant fan
22EF71;0:8:::17:s::::High voltage motor coolant pump;16:16::::::::Misfires, cylinder 3;32:16::::::::Misfires, cylinder 2
22EF73;0:16:::4:s::::High voltage ED coolant temperature 2
=D01631/1EC62E80/1D//*
222B06;0:8:::16:::::Front left wheel speed
222B07;0:8:::16:::::Front right wheel speed
222B08;0:8:::16:::::Rear left wheel speed
222B09;0:8:::16:::::Rear right wheel speed
22FEE7;0:16:0.1::4:::::Front left brake disc temperature;16:16:0.1::4:::::Front right brake disc temperature;32:16:0.1::4:::::Rear left brake disc temperature;48:16:0.1::4:::::Rear right brake disc temperature
=D01632/1EC64E80/1D//*
22D900;0:16:0.1::4:sv::::Transmission fluid temperature;0:16:1000::4:sv::::Transmission fluid temperature
22D90D;0:16:0.01::4:::::Transmission fluid temperature
22D926;0:16:::4:s::::Clutch 1 temperature
22D940;0:16:::4:s::::Clutch 2 temperature
22D96B;0:16:::4:s::::Clutch actuator 1 temperature
22D974;0:16:::4:s::::Clutch actuator 2 temperature
22DA34;0:16:0.000244:::::::Gear ratio, actual
22DA38;0:16:::17:::::Driven shaft speed
22DA3B;0:16:::4:s::::Transmission fluid temperature
22DA3C;0:8::::::::Torque converter lock
22DA47;0:16:0.001:::::::Gear ratio, requested
22DA85;8:8::::::::Gear
22DA89;0:16:0.1:-512:20:::::Engine torque
22DD01;0:24:::6:::::Odometer
=D01634/1EC68E80/1D//*
22EE15;0:16:0.1::2:::::Main charger current
22EE16;0:16:0.01::2:::::DC charger current
22EE17;0:16:0.1::3:::::DC charger voltage
22EE19;0:8:::4:s::::On-board charger module temperature
22EE1C;0:16:::3:::::Main charger voltage
22EE1D;0:8::::::::Charging state
22EE8C;0:8:::::::115:Charging socket lock
22EE8D;0:16:0.1:-410:2:::::Charger cable current
22EEB6;0:16:::21:::::Average charging time left
=D01635/1EC6AE80/1D//*
224801;0:16:0.002::1:::::High voltage battery state of charge
224802;0:16:0.02::2:s::::High voltage battery current
224803;0:16:0.01::3:::::High voltage battery voltage
224804;0:8::-50:4:::::High voltage battery, inlet coolant temperature;0:16:0.1::4:s::::High voltage battery coolant inlet temperature
224808;0:16:0.01::3:::::High voltage battery, IEM fuse voltage
224809;0:16:0.01::3:::::High voltage battery, IGM fuse voltage
22480A;0:16:0.01::3:::::High voltage battery, high-voltage coolant heater fuse voltage
22480B;0:16:0.01::3:::::High voltage battery, OBC fuse voltage
224857;0:16:0.1::3:::::High voltage battery contactor voltage
224858;0:16:0.1::3:::::High voltage battery - voltage at IHFA fuse
224859;0:16:0.1::3:::::High voltage battery - voltage at IEM fuse
224866;0:8:24::17:::::High voltage battery, coolant pump speed, requested
224867;0:8:24::17:::::High voltage battery, coolant pump speed, actual
22489C;0:24:0.000256::32:::::Charge power limit
22489E;0:24:0.000256::32:::::Discharge power limit
22491B;0:16:0.01:-50:4:::::High voltage battery, average temperature
224945;8:16:0.01:-50:4:::::High voltage battery, max temperature
224946;0:16:0.065536::1:::::12V battery state of charge
22496D;0:32:0.01::1:::::High voltage battery state of health
22497C;0:16:0.01::3:::::High voltage battery cell voltage sum
22498B;0:16:0.1::3:::::Fuse DC charging voltage
224990;0:16:0.1::4:s::::High voltage battery coolant outlet temperature
224A58;0:16:0.1::3:s::::High voltage battery negative contactor voltage
224A88;0:16:::32:s::::Actual power
22F442;0:16:0.001::3:::::Control module supply voltage
=D01637/1EC6EE80/1D//*
224A00;0:32:0.1::4:s::::Electric rear axle drive motor winding temperature sensor 1
224A01;0:32:0.1::4:s::::Electric rear axle drive motor winding temperature sensor 2
224A0E;0:32:0.1::17:s::::Electric rear axle drive motor speed
22985C;0:16:0.25::3:::::High voltage system voltage
22985E;0:32::-40:4:s::::Electric drivetrain coolant temperature, IEM inlet;32:32::-40:4:s::::Electric drivetrain coolant temperature, IEM outlet
229861;0:16:0.1:40:2:s::::High voltage system current
22DD01;0:24:::6:::::Total distance
22EE09;0:16:4:-8188:20:::::Electric rear axle drive calculated torque
22EF12;0:16:4:-8188:20:::::Electric rear axle drive calculated torque
22EF13;0:8:2:-250:2:::::High voltage system current
22F40D;0:8:::16:::::Vehicle speed
=D01638/1EC70E80/1D//*
221946;0:16:::23:::::Module current
22D111;0:8:0.1::3:::::Module voltage
22D920;0:8:::1:::::Clutch pump duty
22DD01;0:24:::6:::::Total distance
=D01692/1ED24E80/1D//*
2249D4;0:32::-1024:20:s::::Electric front axle drive torque
22985C;0:16:0.25::3:::::High voltage system voltage
22985E;0:32::-40:4:s::::Electric drivetrain coolant temperature, IHFA inlet;32:32::-40:4:s::::Electric drivetrain coolant temperature, IHFA outlet
229861;0:16:0.1:40:2:s::::High voltage system current
=D01801/1F002E80/1D//*
2261BB;0:24:::6:::::Odometer
22D903;0:16:::6:::::Distance since last service;16:16:::13:::::Days since last service;32:16:::29:::::Motor hours since last service
22D906;0:24:::6:::::Odometer at last service
=D01A01/1F402E80/1D//*
224025;0:16::-511:23:::::Average static low range battery current
224028;0:16:0.1::1:v::::Battery state of charge;0:16:0.1::1:v::100::State of charge
224090;0:16:0.0625:-512:2:::::Battery current
2240CD;0:16:0.025:5:3:::::Battery voltage
2240D3;0:8::-50:4:::::Auxiliary battery temperature
224112;0:8::-127:2:::::Auxiliary battery current
22417E;0:8:0.1::3:::::Auxiliary battery voltage
=D01A11/1F422E80/1D//*
224336;0:8:::1:::::Auxiliary water pump duty cycle
224337;0:8:3.2::4:s::::Heat exchanger temperature v.2
224344;0:8::-40:4:::::High-voltage coolant heater coolant inlet temperature;8:8::-40:4:::::High-voltage coolant heater coolant outlet temperature
224345;0:8:0.25::2:::::High-voltage coolant heater current consumption;8:16:20::30:::::High-voltage coolant heater power consumption;24:16:20::30:::::High-voltage coolant heater required power consumption
2243BE;0:8::-40:4:::::Fuel-operated heater, inlet water temperature;8:8::-40:4:::::Fuel-operated heater, outlet water temperature
229820;0:8:3.2::4:s::::Evaporator temperature v.2
229843;0:8:0.8:-60:4:::::Interior temperature
22984F;0:16:0.1::4:s::::Evaporator temperature
229850;0:16:0.1::4:s::::Heat exchanger temperature
=DA10F1/18DAF110///
22F40A;0:8:::9:::::Fuel pressure
=DA18F1/18DAF118///
221E3F;0:16:::4:s::::Transmission fluid temperature
22E004;0:16:::4:s::::Transmission fluid temperature
22E501;0:16:::20:::::Torque from engine"""
}
