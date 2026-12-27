package si.whitesmoke.obd.obd.raw

// USTVARJENO samodejno – ne urejaj ročno.
// Vir: OBDb (https://github.com/OBDb), licenca CC BY-SA 4.0 (https://creativecommons.org/licenses/by-sa/4.0/). Podatki so združeni
// po skupinah znamk, pretvorjeni v metrične enote in zapisani v drugi obliki. TA DATOTEKA je zato pod licenco CC BY-SA 4.0,
// ne pod Apache 2.0 kot ostala koda (glej NOTICE).

internal object RawData3 {
    const val NISSAN_0 = """=707/727///*
220103;0:1:::7:c::::Right turn signal;1:1:::7:c::::Left turn signal
=723/735///*
220101;0:16:0.1::15:sc::::Yaw rate
220107;0:16:0.1::34:c::::Radar distance
220108;0:16:0.1::45:sc::::Relative speed
220110;0:16:0.1::15:sc::::Steering wheel angle
=740/760///*
221102;0:8:::16:c::::Front left wheel speed
221103;0:8:::16:c::::Front right wheel speed
221104;0:8:::16:c::::Rear left wheel speed
221105;0:8:::16:c::::Rear right wheel speed
221115;0:8:0.5::1:c::::Accelerator pedal position
221208;0:16:0.1::15:sc::::Anti-lock brake steering angle
221209;0:16::::scv::::Brake master cylinder pressure count;0:16:0.6510417::13:cv::::Brake master cylinder pressure;0:16:0.6510417::13:scv::::Brake master cylinder pressure
=743/763///*
2101;56:24:::6:cv::::Odometer, meter group 1;56:24:1.609344::6:cv::::Odometer;64:16:::6:::::Odometer, meter group 1;80:16:0.125::17:::::Engine speed, instrument cluster;104:8::-40:4:::::Engine coolant temperature, instrument cluster;129:1:::7:::::Stability control off indicator;132:1:::7:::::Door open indicator;260:1:::7:::::Driver belt reminder;296:8::-40:4:::::Outside temperature, instrument cluster;496:8::::::::Cruise and limiter mode code;504:8::::::::Cruise target code
220E01;0:24:::6:cv::::Odometer;0:24:1.609344::6:cv::::Odometer;0:24:16.09344::6:cv::::Odometer
220E25;0:8:0.0172369::12:cv::::Front right tire pressure;0:8:1.723689::9:cv::::Front right tire pressure;0:8:0.0344738::12:cv::::Front right tire pressure
220E26;0:8:0.0172369::12:cv::::Front left tire pressure;0:8:1.723689::9:cv::::Front left tire pressure;0:8:0.0344738::12:cv::::Front left tire pressure
220E27;0:8:0.0172369::12:cv::::Rear right tire pressure;0:8:1.723689::9:cv::::Rear right tire pressure;0:8:0.0344738::12:cv::::Rear right tire pressure
220E28;0:8:0.0172369::12:cv::::Rear left tire pressure;0:8:1.723689::9:cv::::Rear left tire pressure;0:8:0.0344738::12:cv::::Rear left tire pressure
220E2D;112:8:::1:c::100::State of charge, as the dash shows it
220E2E;0:16:::6:c::2047::Range remaining
220E00;0:16:0.01::16:::::Vehicle speed output
220E03;0:8:0.8::14:::::Fuel gauge volume
220E04;0:8::-40:4:::::Coolant temperature gauge
220E09;0:8::-40:4:::::Outside air temperature
22F40D;0:16:0.01::16:::::Speedometer speed
=744/74C///
224007;0:8:::7:c::::Air conditioning status
224008;0:8::-40:4:c::::Ambient air temperature
22F467;0:8::-40:4:c::::Engine coolant temperature
=744/764///*
2110;0:8::-40:4:c::::Ambient air temperature, climate module;8:8::-40:4:c::::Cabin temperature;16:8::-40:4:c::::Evaporator temperature;24:8::::c::::Sun load;80:1:::7:c::::Air conditioning on;88:1:::7:c::::Blower on;89:7:::3:c::::Blower voltage;168:16:::17:c::::Air conditioning compressor speed
224007;0:8:::7:cv::::A/C status;0:8::::cv::::Air conditioning status code
224008;0:8::-40:4:c::::Ambient air temperature
22F467;0:8::-40:4:c::::Engine coolant temperature
2153;0:8:::1:::::Ih_feetventactrposition;8:8:::1:::::Ih_leftmixactrposition;16:8:::1:::::Ih_recyactrposition;24:8:::1:::::Ih_rightmixactrposition;32:8:::1:::::Ih_defactrposition;40:8:::1:::::Ih_reserveactrposition;48:8:::1:::::Oh_feetventactrreq;56:8:::1:::::Oh_leftmixactrreq;64:8:::1:::::Oh_recyactrreq;72:8:::1:::::Oh_rightmixactrreq;80:8:::1:::::Oh_defactrreq;88:8:::1:::::Oh_reserveactrreq;96:8:::1:::::Ih_rearmixactrposition;104:8:::1:::::Oh_rearmixactrreq
22426C;0:16:0.1::12:::::Refrigerant pressure
=748/768///*
221103;7:1:0.02::7:::::All-wheel drive electronic traction support solenoid
221104;7:1:2.5::7:s::::All-wheel drive request engine torque
221105;7:1:2.5::7:s::::All-wheel drive estimated engine torque
221107;7:1:2::7:::::AWD, target traction control torque
221114;7:1:::7:::::All-wheel drive coupling temperature
221201;7:1:0.00390631::7:::::All-wheel drive front right wheel speed
221202;7:1:0.00390631::7:::::All-wheel drive front left wheel speed
221203;7:1:0.00390631::7:::::All-wheel drive rear right wheel speed
221204;7:1:0.00390631::7:::::All-wheel drive rear left wheel speed
221314;0:1:::7:::::All-wheel drive clutch high temperature signal 1
221315;7:1:::7:::::All-wheel drive clutch high temperature signal 2
=758/778///*
2110;16:8:0.0172369::12:cv::::Wheel 1 pressure;16:8:0.0344738::12:v::::Wheel 1 pressure;24:8:0.0172369::12:cv::::Wheel 2 pressure;24:8:0.0344738::12:v::::Wheel 2 pressure;32:8:0.0172369::12:cv::::Wheel 3 pressure;32:8:0.0344738::12:v::::Wheel 3 pressure;40:8:0.0172369::12:cv::::Wheel 4 pressure;40:8:0.0344738::12:v::::Wheel 4 pressure
220201;0:8:0.0172369::12:c::::Front left tire pressure
220202;0:8:0.0172369::12:c::::Front right tire pressure
220203;0:8:0.0172369::12:c::::Rear right tire pressure
220204;0:8:0.0172369::12:c::::Rear left tire pressure
22020D;0:8:0.0172369::12:c::::Front left tire pressure, warning
22020E;0:8:0.0172369::12:c::::Front right tire pressure, warning
22020F;0:8:0.0172369::12:c::::Rear right tire pressure, warning
220210;0:8:0.0172369::12:c::::Rear left tire pressure, warning
=75C/77C///*
2101;16:16:0.1::15:::::Steer angle;32:16:0.1::16:::::Vehicle speed;48:8::::::::Selector position;56:1:::7:::::Head lamp;57:1:::7:::::Reverse;64:16:5:1024:3:::::Height sensor signal rear;80:16:5:1024:3:::::Height sensor signal front;96:16:0.392::1:::::Headlamp level;112:16:0.1:-32000:15:::::Swivel sensor left;128:16:0.1:-32000:15:::::Swivel sensor right;144:16:0.1:-32000:15:::::Swivel angle left;160:16:0.1:-32000:15:::::Swivel angle right;176:16:0.004882812::3:::::Height sensor initial value rear;192:16:0.004882812::3:::::Height sensor initial value front;208:16:0.1::15:s::::Front pinion angle
=797/79A///*
221102;0:8:::16:c::::Vehicle speed, vehicle control module
221103;0:8:0.08::3:c::::12V battery voltage
221106;0:8:::7:c::1::A/C state
22110F;0:8::::c:::74:Rear heater state
221128;0:16:0.015625::20:sc::::Motor torque, nominal
221146;0:16:40::30:c::::Motor power
22114E;0:8::::c:::75:Charging mode
221151;0:8:250::30:c::::Power used by both the A/C and PTC heater.
221152;0:8:100::30:c::::Power used by auxiliary equipment (lights, radio, navigation, rear def
221156;0:8::::c:::76:Gear
22115D;0:8:0.5:-40.5:4:c:-38.22778:::Ambient air temperature
221183;0:16:0.00390625::2:sc::::12V battery current
221203;0:16::::c::::Quick charge count
221205;0:16::::c::::Quick charge count
22121A;0:16:0.1::16:c::1000::Vehicle speed
221234;0:8::::c:::77:L1/L2 charge port plug state
221236;0:16:100::30:c::::Charging power
221248;0:16:0.5::2:sc::::HV battery current
221254;0:16:0.015625::20:sc::::Motor torque, actual
221255;0:16::::sc::::Engine RPM
221261;0:8:50::30:c::::Power used by air conditioning
221262;0:8:250::30:c::::Power used by cabin positive temperature coefficient (PTC) heaters.
221304;0:1:::7:c::::Power switch
221318;0:8::::c:::78:ECO mode state
22131A;0:8::::c:::79:E-pedal mode
221155;0:16:0.1::6:::::Range shown on the display
=79B/7BB///*
2101;144:16:0.01::3:c::::High voltage battery voltage;160:16:0.001::3:c:6:20::Low voltage supply at the battery controller;232:24:0.0001::1:c::100::High voltage battery charge;248:24:0.0001221001:-17:1:c::100::High voltage battery charge;264:24:0.0001::5:c::1000::High voltage battery capacity;280:24:0.0001::5:c::1000::High voltage battery capacity
2103;80:16:0.001::3:c::4.5::Maximum cell voltage;96:16:0.001::3:c::4.5::Minimum cell voltage
210C;8:32::::c::4500::Battery controller distance counter
2161;0:16:0.01::1:c::200::High voltage battery Hx index;16:16:0.01::1:c::100::High voltage battery health
2102;0:16:0.001::3:::::HV battery cell 1 voltage;16:16:0.001::3:::::HV battery cell 2 voltage;32:16:0.001::3:::::HV battery cell 3 voltage;48:16:0.001::3:::::HV battery cell 4 voltage;64:16:0.001::3:::::HV battery cell 5 voltage;80:16:0.001::3:::::HV battery cell 6 voltage;96:16:0.001::3:::::HV battery cell 7 voltage;112:16:0.001::3:::::HV battery cell 8 voltage;128:16:0.001::3:::::HV battery cell 9 voltage;144:16:0.001::3:::::HV battery cell 10 voltage;160:16:0.001::3:::::HV battery cell 11 voltage;176:16:0.001::3:::::HV battery cell 12 voltage;192:16:0.001::3:::::HV battery cell 13 voltage;208:16:0.001::3:::::HV battery cell 14 voltage;224:16:0.001::3:::::HV battery cell 15 voltage;240:16:0.001::3:::::HV battery cell 16 voltage;256:16:0.001::3:::::HV battery cell 17 voltage;272:16:0.001::3:::::HV battery cell 18 voltage;288:16:0.001::3:::::HV battery cell 19 voltage;304:16:0.001::3:::::HV battery cell 20 voltage;320:16:0.001::3:::::HV battery cell 21 voltage;336:16:0.001::3:::::HV battery cell 22 voltage;352:16:0.001::3:::::HV battery cell 23 voltage;368:16:0.001::3:::::HV battery cell 24 voltage;384:16:0.001::3:::::HV battery cell 25 voltage;400:16:0.001::3:::::HV battery cell 26 voltage;416:16:0.001::3:::::HV battery cell 27 voltage;432:16:0.001::3:::::HV battery cell 28 voltage;448:16:0.001::3:::::HV battery cell 29 voltage;464:16:0.001::3:::::HV battery cell 30 voltage;480:16:0.001::3:::::HV battery cell 31 voltage;496:16:0.001::3:::::HV battery cell 32 voltage;512:16:0.001::3:::::HV battery cell 33 voltage;528:16:0.001::3:::::HV battery cell 34 voltage;544:16:0.001::3:::::HV battery cell 35 voltage;560:16:0.001::3:::::HV battery cell 36 voltage;576:16:0.001::3:::::HV battery cell 37 voltage;592:16:0.001::3:::::HV battery cell 38 voltage;608:16:0.001::3:::::HV battery cell 39 voltage;624:16:0.001::3:::::HV battery cell 40 voltage;640:16:0.001::3:::::HV battery cell 41 voltage;656:16:0.001::3:::::HV battery cell 42 voltage;672:16:0.001::3:::::HV battery cell 43 voltage;688:16:0.001::3:::::HV battery cell 44 voltage;704:16:0.001::3:::::HV battery cell 45 voltage;720:16:0.001::3:::::HV battery cell 46 voltage;736:16:0.001::3:::::HV battery cell 47 voltage;752:16:0.001::3:::::HV battery cell 48 voltage;768:16:0.001::3:::::HV battery cell 49 voltage;784:16:0.001::3:::::HV battery cell 50 voltage;800:16:0.001::3:::::HV battery cell 51 voltage;816:16:0.001::3:::::HV battery cell 52 voltage;832:16:0.001::3:::::HV battery cell 53 voltage;848:16:0.001::3:::::HV battery cell 54 voltage;864:16:0.001::3:::::HV battery cell 55 voltage;880:16:0.001::3:::::HV battery cell 56 voltage;896:16:0.001::3:::::HV battery cell 57 voltage;912:16:0.001::3:::::HV battery cell 58 voltage;928:16:0.001::3:::::HV battery cell 59 voltage;944:16:0.001::3:::::HV battery cell 60 voltage;960:16:0.001::3:::::HV battery cell 61 voltage;976:16:0.001::3:::::HV battery cell 62 voltage;992:16:0.001::3:::::HV battery cell 63 voltage;1008:16:0.001::3:::::HV battery cell 64 voltage;1024:16:0.001::3:::::HV battery cell 65 voltage;1040:16:0.001::3:::::HV battery cell 66 voltage;1056:16:0.001::3:::::HV battery cell 67 voltage;1072:16:0.001::3:::::HV battery cell 68 voltage;1088:16:0.001::3:::::HV battery cell 69 voltage;1104:16:0.001::3:::::HV battery cell 70 voltage;1120:16:0.001::3:::::HV battery cell 71 voltage;1136:16:0.001::3:::::HV battery cell 72 voltage;1152:16:0.001::3:::::HV battery cell 73 voltage;1168:16:0.001::3:::::HV battery cell 74 voltage;1184:16:0.001::3:::::HV battery cell 75 voltage;1200:16:0.001::3:::::HV battery cell 76 voltage;1216:16:0.001::3:::::HV battery cell 77 voltage;1232:16:0.001::3:::::HV battery cell 78 voltage;1248:16:0.001::3:::::HV battery cell 79 voltage;1264:16:0.001::3:::::HV battery cell 80 voltage;1280:16:0.001::3:::::HV battery cell 81 voltage;1296:16:0.001::3:::::HV battery cell 82 voltage;1312:16:0.001::3:::::HV battery cell 83 voltage;1328:16:0.001::3:::::HV battery cell 84 voltage;1344:16:0.001::3:::::HV battery cell 85 voltage;1360:16:0.001::3:::::HV battery cell 86 voltage;1376:16:0.001::3:::::HV battery cell 87 voltage;1392:16:0.001::3:::::HV battery cell 88 voltage;1408:16:0.001::3:::::HV battery cell 89 voltage;1424:16:0.001::3:::::HV battery cell 90 voltage;1440:16:0.001::3:::::HV battery cell 91 voltage;1456:16:0.001::3:::::HV battery cell 92 voltage;1472:16:0.001::3:::::HV battery cell 93 voltage;1488:16:0.001::3:::::HV battery cell 94 voltage;1504:16:0.001::3:::::HV battery cell 95 voltage;1520:16:0.001::3:::::HV battery cell 96 voltage;1536:16:0.01::3:::::HV battery pack voltage;1552:16:0.01::3:::::HV bus voltage
2104;0:16::::::::Battery thermistor 1 raw value;16:8:::4:s::::HV battery pack 1 temperature;24:16::::::::Battery thermistor 2 raw value;40:8:::4:s::::HV battery pack 2 temperature;48:16::::::::Battery thermistor 3 raw value;72:16::::::::Battery thermistor 4 raw value;88:8:::4:s::::HV battery pack 4 temperature;96:8:::4:s::::HV battery pack 5 temperature
=7E0/7E8///
22110A;0:8:-1:110:15:cv::::Ignition timing advance;0:8::::v::::Timing advance #1
221110;0:8:0.5::1:cv::::EVAP purge duty;0:8:0.5::1:v::100::EVAP valve duty cycle
221111;0:8::-50:4:c::::Fuel temperature
22111F;0:8::-50:4:c::::Variable valve timing oil temperature
221123;0:8::-100:1:cv::::A/F ratio adj;0:8:0.78125:-100:1:v::::Short term fuel trim, bank 1
221124;0:8::-100:1:c::::Air/fuel ratio adjustment, bank 2
22112A;0:8:0.02::3:c::::Manifold pressure sensor voltage
221135;0:8:0.5:-64:15:cv::::Camshaft adv angle;0:8:0.5:-64::v::::Intake valve timing, bank 1
221137;0:8:0.5:-64:15:c::::Intake camshaft advance, bank 2
221138;0:8:0.390625::1:cv::::Camshaft valve duty;0:8:0.3921569::1:v::::Intake valve timing control solenoid, bank 1
221139;0:8:0.390625::1:c::::Intake valve timing solenoid duty, bank 2
22113C;0:8:-1:112::c::::Ignition advance
221186;0:8:::14:c::::Remaining fuel
221201;0:16:12.5::17:cv::::Current engine speed;0:16:12.5::17:v::6000::Engine RPM
221204;0:16:0.005::3:c::::Mass air flow volts
221208;0:16:0.0004882812::22:c::::Fuel base pulse width
221209;0:16:0.01::36:c::::Mass air flow
221223;0:16:0.005::3:c::::Refrigerant fluid sensor voltage
221225;0:16:0.005::3:c::::Upstream oxygen sensor voltage
22122B;0:16:0.05625::16:cv::::Cruise control set speed;0:16::::cv::::Engine read 122B, raw;0:16:0.05625::16:v::500::Cruise speed, set
221266;0:16:0.0234375:-273:4:c::::Variable valve timing oil temperature
221305;5:1::::cv::::Brake switch;5:1:::7:v::::Brake?
221307;1:1::::cv::::Air conditioning compressor;1:1:::7:v::::Air conditioning compressor;6:1::::cv::::Idle control mode;6:1:::7:v::::Idle control mode
22130D;2:1:::7:c::::BRAKE SWITCH, number 2;3:1:::7:c::::BRAKE SWITCH, number 1
221313;5:1::::cv::::Cooling fan low;5:1:::7:v::::Cooling fan low;7:1::::cv::::Cooling fan high;7:1:::7:v::::Cooling fan high
222004;0:16:0.5:-400:20:c::::Engine torque
22200F;0:8::::c::::Braking detected multiplex signal
222026;7:1:::7:c::::Wired brake contact
22204B;0:8::::c::::Cruise control/speed limiter buttons
222079;3:1:::7:c::::Parking brake;4:1:::7:c::::Cruise control;5:1:::7:c::::Traction control/anti-yaw control;6:1:::7:c::::Engage reverse gear;7:1:::7:c::::Starter button
22207A;0:16:0.05::10:c::::Duration of resume button press
22207B;0:16:0.05::10:c::::Duration of + button press
22207C;0:16:0.05::10:c::::Duration of - button press
22207D;0:16:0.05::10:c::::Duration of suspend button press
22207E;0:8::::c::::Number of abnormal cc/sl transitions
222170;4:1:::7:c::::Change of vehicle speed unit;5:1:::7:c::::Auto emergency braking system request;7:1:::7:c::::Stop warning light
222225;7:1:::7:c::::Vehicle speed multiplexed information
22222B;0:8::::c::::Manual or assisted parking brake
2222AA;40:24::::c::::Starter wear counter
222C04;0:8::::c::::Gearbox ratio
2169;0:16:0.02::3:::::ALTERNATOR set point VOLTAGE
21AD;0:8::::::::Cold starting programming;8:8:0.01953125::3:::::Fuel rail temperature sensor voltage;16:8:0.75:-48:4:::::Fuel rail temperature;24:8:0.75:-48:4:::::Vapor lock temperature;32:8:0.01953125::3:::::Fuel tank temperature sensor voltage;40:8:0.75:-48:4:::::Fuel tank temperature;120:16:0.5::13:::::Tank pressure;160:16:0.0015259::1:::::Low-pressure fuel pump drive duty;176:8:0.125::36:::::Fuel pump flow;184:16:0.000015259022:-0.5:1:::::Electric fuel pump learning value;200:8:0.39065::1:::::Butane percentage
221101;0:8::-50:4:::::Engine coolant temperature
221102;0:8::::v::::Engine read 1102, raw;0:8:2::16:v::::Vehicle speed
221103;0:8:0.08::3:::::Battery voltage, engine module
221104;0:8::-50:4:::::Fuel temperature
221105;0:8:0.02::4:::::Exhaust gas recirculation temperature
221106;0:8::-50:4:::::Intake air temperature
221107;0:8::::::::Timing advance #2
221108;0:8::::::::Timing advance #3
221109;0:8::::::::Timing advance #4
22110E;0:8:0.02::3:::::Manifold absolute pressure voltage
221114;0:8:0.3921569::1:::::Fuel level
221115;0:8:0.02::3:::::EVAP system pressure sensor voltage
221117;0:8:0.3921569::1:::::Calculated load
22111A;0:8:0.01::3:::::Downstream oxygen sensor voltage
221125;0:8::-100:1:v::::Long term fuel trim, bank 1;0:8:0.78125:-100:1:v::::Long term fuel trim, bank 1
22112D;0:8::::v::::Engine read 112D, raw;0:8:::15:sv::::Timing advance correction
22112E;0:8::::v::::Engine read 112E, raw;0:8:12.5::15:v::::Idle RPM correction
221133;0:8::-110:15:::::Injection timing angle #3
221146;0:8::::::::Engine read 1146, raw
221147;0:8::-100:1:v::::Short term fuel trim, bank 1, low;0:8:0.78125:-100:1:v::::Short term fuel trim, bank 1, lowest
221148;0:8::-100:1:v::::Short term fuel trim, bank 1, high;0:8:0.78125:-100:1:v::::Short term fuel trim, bank 1, highest
22114E;0:8:0.3921569::1:::::Air-fuel alpha, bank 1
221164;0:8:0.5::15:::63.5::Exhaust valve timing, bank 1
221178;0:8:::1:v::100::Cooling fan duty;0:8::::v::::Fan duty
22117B;0:8:0.5::1:v::::Alternator duty;0:8:0.5:::v::::Alternator duty
221203;0:16:::6:::::Distance traveled with the MIL on
221205;0:16:0.005::3:::::Mass air flow sensor voltage, bank 2
221206;0:16:0.01::22:::::Injection pulse width
22120C;0:16:0.0003051804::9:::::Fuel pressure
22120D;0:16:0.005::3:::::Pedal potentiometer track 1 voltage
22120E;0:16:0.005::3:::::Pedal potentiometer track 2 voltage
22120F;0:16:0.005::3:::::Voltage measured throttle track 1
221210;0:16:0.005::3:::::Voltage measured throttle track 2
22122A;0:16:0.05625::16:v::::Cruise control set speed;0:16:0.0625::24:v::::Air mass per stroke;0:16:0.05625::16:v::500::Cruise speed
221246;0:16:5::0:::::Battery voltage
221248;0:16:0.003047484::12:::::Fuel pressure
22124E;0:16:0.5:-16384:15:::::Intake valve timing, bank 2
22126C;0:16:0.5:-16384:15:::::Intake valve timing, bank 1
221287;0:16:0.1::20:s::::Engine target torque
221302;2:1:::7:::::Load signal;3:1:::7:::::Air conditioning signal;4:1:::7:::::Power steering signal;5:1:::7:::::P/N position switch;6:1:::7:::::Starting;7:1:::7:v::::Motorized throttle;7:1:::25:v::::Throttle closed?
221304;0:1:::7:::::Computer + after ignition;3:1:::7:::::Heater fan switch;6:1:::7:::::A/C pressure?
22130A;0:16::::::::Engine read 130A, raw;2:1:::25:::::Cold start?
22130C;0:1:::25:::::EGR/VVT ready?;0:16::::::::Engine read 130C, raw;1:1:::25:::::HO2S heater ready?;2:1:::25:::::HO2S ready?;3:1:::25:::::Refrigerant ready?;7:1:::25:::::Catalyst ready?
22130E;0:16::::::::Engine read 130E, raw;2:1:::7:::::Cruise control set?;5:1:::7:::::Cruise control?
221406;0:8::-40:4:::::Coolant temperature
22140E;0:8:1000::13:::::Manifold pressure
22140F;0:8:0.35::15:::::Throttle opening
222056;4:4::::::::Combustion mode code
222095;0:8:0.75:-48:4:::::Engine oil temperature
22242C;0:16:0.01:::::::Diesel particulate filter soot estimate
222442;0:16:0.1:-273:4:::::Diesel particulate filter inlet temperature
223006;0:8::-40:4:::::Exhaust gas recirculation temperature
22300A;0:8:0.005296927::12:::::Ambient pressure
223024;0:8:0.5::9:::::Exhaust pressure
223040;0:8::-40:4:::::Fuel temperature
223058;0:8:0.5::1:::100.5::Alternator duty cycle
22307A;0:8::-50:4:::::Engine oil temperature
22308C;0:8:0.5:-64:15:::::Exhaust valve timing, bank 1
2230AC;0:8:0.5:-64:15:::::Exhaust valve timing, bank 2
2230E6;0:8::-50:4:::::Radiator coolant temperature
228820;0:16:0.1::9:::::Manifold absolute pressure
228861;0:16:0.001538462::1:::100::Engine oil dilution
2288C8;0:16:0.01:::::::Diesel particulate filter soot mass
22C020;0:16:::12:::::Fuel rail pressure
=7E1/7E9///
2101;16:8:::16:::::Vehicle speed sensor;24:8:::16:::::Estimated vehicle speed;32:8:32::17:::::Primary pulley speed sensor;40:8:32::17:::::Engine speed sensor;40:16:::17:::::Output speed;48:8:0.01960784::3:::::Secondary pressure sensor voltage;56:8:0.01960784::3:::::Primary pressure sensor voltage;56:16:::17:::::Turbine speed;64:8:0.009803922::3:::::Fluid temperature sensor voltage;72:8:0.07843137::3:::::Ignition voltage;80:8:::16:::::Vehicle speed;96:8:32::17:::::Primary pulley speed;104:8:64::17:::::Secondary pulley speed;112:8:32::17:::::Engine speed;120:8:::17:s::::Torque converter slip speed;120:16:::17:sv::::Torque converter slip;120:16:::17:v::::Torque converter slip;128:8:0.01:::::::Gear ratio;136:8:0.031::18:s::::Longitudinal acceleration;144:8:0.03137255:::::::Accelerator pedal position sensor 1;152:8::-55:4:::::Transmission fluid temperature, variant 1;160:8::-55:4:::::Transmission fluid temperature, variant 2;208:8:0.015625:::::::Torque converter torque ratio;216:8:25::9:::::Secondary pressure;224:8:25::9:::::Primary pressure;232:8::::::::Fluid temperature sensor count;240:8:32::17:::::Target input speed;248:8:0.01:::::::Target gear ratio;256:8::-30::::::Target stepper motor step;264:8::-30::::::Stepper motor step;272:8:10::9:s::::Lock-up pressure;280:8:25::9:::::Line pressure;288:8:25::9:::::Target secondary pressure;320:16:0.001::2:::::Solenoid 1 commanded current;336:16:0.001::2:::::Solenoid 2 commanded current;352:16:0.001::2:::::Solenoid 3 commanded current;368:16:0.001::2:::::Solenoid 1 monitored current;384:16:0.001::2:::::Solenoid 2 monitored current;400:16:0.001::2:::::Solenoid 3 monitored current;424:1:::7:::::Drive position;425:1:::7:::::Neutral position;426:1:::7:::::Reverse position;427:1:::7:::::Park position;428:1:::7:::::Brake switch;429:1:::7:::::Low position switch;430:1:::7:::::Full throttle switch;431:1:::7:::::Idle switch;432:1:::7:::::Sport mode switch;434:1:::7:::::Steering wheel downshift switch;435:1:::7:::::Steering wheel upshift switch;436:1:::7:::::Downshift switch;437:1:::7:::::Upshift switch;438:1:::7:::::Not in manual mode;439:1:::7:::::Manual mode;441:1:::7:::::Vehicle dynamic control active;443:1:::7:::::Traction control active;447:1:::7:::::Anti-lock brakes active;496:8::::::::Selector range code;504:8::1::::::Manual mode gear;520:8::::::::Engine brake level code;544:16:0.01:::s::::Road slope estimate;562:1:::7:::::Neutral idle control;568:8:32::17:::::Input speed;592:8::::::::Drive mode code
2103;0:32::::::::Transmission ATF deterioration date
2110;0:16::::::::Transmission-B;32:16:0.1666667::29:::::Transmission work hours;64:8::::::::Transmission-A;192:16:0.1666667::29:::::Transmission work hours warm engine
2130;88:8::-50:4:::::Transmission fluid temperature, variant 2
220230;88:8::-50:4:::::Transmission fluid temperature, variant 1
221101;0:8:::16:::::Vehicle speed sensor
221102;0:8:::16:::::Estimated vehicle speed
221103;0:8:::16:::::Vehicle speed
22110A;0:8::::::::Secondary pulley pressure count;0:16:25::9:::::Secondary pulley pressure
22110B;0:8::::::::Primary pulley pressure count;0:16:25::9:::::Primary pulley pressure
22110C;0:8::-40:4:::::Transmission fluid temperature
22110D;0:8:10::9:s::::Lubrication pressure
22110E;0:8:25::9:::::Line pressure
22110F;0:8:25::9:::::Target primary pulley pressure
221110;0:8:25::9:::::Target select pressure
221111;0:8:25::9:::::Target secondary pulley pressure
221112;0:8:2:100:20:s::::Requested torque delta
221113;0:8:2:100:20:s::::Requested torque
221114;0:8:50::17:::::Requested engine speed
221201;0:16:::17:::::Input speed
221202;0:16:::17:::::Primary pulley speed
221203;0:16:::17:::::Secondary pulley speed
221204;0:16:::17:::::Engine speed
221205;0:16:0.004887586::3:::::Secondary pressure sensor voltage
221206;0:16:0.004887586::3:::::Primary pressure sensor voltage
221207;0:16:0.004887586::3:::::Fluid temperature sensor voltage
221208;0:16:0.0001::3:s::::Acceleration sensor voltage
22120C;0:16:::17:::::Input speed, alternate
22120D;0:16:::17:::::Primary pulley speed, alternate
22120E;0:16:::17:::::Secondary pulley speed, alternate
22120F;0:16:::17:::::Engine speed, alternate
221210;0:16:0.0001:::::::Pulley ratio
221212;0:16:0.1::20:s::::Engine torque, active
221213;0:16:0.1::20:s::::Engine torque, transmitted
221214;0:16:0.1::20:s::::Engine torque
221215;0:16:0.1::20:s::::Primary pulley torque
221216;0:16:0.00360625:::::::Torque ratio
221218;0:16:0.0001:::::::Target pulley ratio
221219;0:8:0.001::2:::::Isolation solenoid 1 current;0:16:0.001::2:::::Isolation solenoid 1 current
22121A;0:8:0.001::2:::::Isolation solenoid 2 current;0:16:0.001::2:::::Isolation solenoid 2 current
22121B;0:8:0.001::2:::::Primary solenoid current;0:16:0.001::2:::::Primary solenoid current
22121C;0:8:0.001::2:::::Secondary solenoid current;0:16:0.001::2:::::Secondary solenoid current
22121D;0:8:0.001::2:::::Select solenoid current;0:16:0.001::2:::::Select solenoid current
22121E;0:8:0.001::2:::::Solenoid 1 monitor current;0:16:0.001::2:::::Solenoid 1 monitor current
22121F;0:8:0.001::2:::::Solenoid 2 monitor current;0:16:0.001::2:::::Solenoid 2 monitor current
221221;0:8:0.001::2:::::Primary solenoid monitor current;0:16:0.001::2:::::Primary solenoid monitor current
221222;0:8:0.001::2:::::Secondary solenoid monitor current;0:16:0.001::2:::::Secondary solenoid monitor current
221223;0:8:0.001::2:::::Select solenoid monitor current;0:16:0.001::2:::::Select solenoid monitor current
223048;0:8::-40:4:::::Transmission fluid temperature
=DA15F1/18DAF115///
222004;0:16:0.03125:-400:20:c::::Engine torque
222005;0:16:0.01::3:c::::Battery voltage
222007;0:16:0.1:-273:4:c::::Engine oil temperature
222030;0:16:0.02::15:c::::Intake camshaft phase position target
222033;0:16:0.01::1:c::::Camshaft phaser solenoid valve duty cycle
222057;0:16:10::30:c::::Alternator power
222069;0:16:0.03125::20:c::::Engine reference torque
2220C6;0:16:::0:c::::Boost pressure sensor voltage
222113;0:16:0.1:-273:4:c::::Oil temperature
222161;7:1:::7:c::::Crank signal, correction
22222A;0:16:0.1::12:c::::Refrigerant pressure
222255;0:16:0.02::1:c::::Camshaft phase, measured position
222401;0:16:::13:c::::Inlet pressure
22243F;0:16:0.1:-273:4:c::::Inlet air temperature
22244D;0:16:0.1:-273:4:c::::Manifold air temperature
2224D7;0:16:0.1::13:c::::Estimated manifold pressure
222874;0:16::::c::::Combustion misfire counter
2228C6;0:16:0.08192::13:c::::Fuel flow
2230D9;0:16::::c::::Engine starts after PF regen
22F40B;0:8:10::13:c::::Rough turbocharger pressure
22FD7A;0:16::::c::::Misfire counter 1
22FD7B;0:16::::c::::Misfire counter 2
22FD7C;0:16::::c::::Misfire counter 3
22FD7D;0:16::::c::::Misfire counter 4
22FD7E;0:16:0.001220722::3:c::::Knock value 2
22FD7F;0:16:0.001220722::3:c::::Knock value 1
22FDC2;0:8:0.01952941::3:c::::Average knock signal
22FDDA;0:8::-50:4:c::::Engine control module temperature
22FE1D;0:8::::c::::Boost pressure wastegate control
221207;0:16:0.0004882812::22:::::Base injection timing
22121F;0:16:0.005::3:::::Roll-over sensor voltage
=DA18F1/18DAF118///
221115;0:8:0.02::3:c::::EVAP pressure sensor voltage
22111F;0:8::-50:4:c::::Engine oil temperature
222170;232:8::-40:4:c::::Transmission fluid temperature
221105;0:8:0.02::3:::::Exhaust gas recirculation temperature sensor voltage
221111;0:8::-50:4:::::Fuel temperature
221114;0:8:0.04::3:::::Fuel level input
221207;0:16:0.0004882812::22:::::Base injection timing
22120C;0:16:0.0003051804::3:::::Fuel pressure sensor voltage
22120D;0:16:0.005::3:::::Accelerator pedal position sensor 1, volts
22120E;0:16:0.005::3:::::Accelerator pedal position sensor 2, volts
22120F;0:16:0.005::3:::::Throttle position sensor 1, volts
221210;0:16:0.005::3:::::Throttle position sensor 2, volts
22121F;0:16:0.005::3:::::Roll-over sensor voltage
=DA2DF1/18DAF12D///
224B00;0:16:0.01::16:c::::Front left wheel speed
224B01;0:16:0.01::16:c::::Front right wheel speed
224B02;0:16:0.01::16:c::::Rear left wheel speed
224B03;0:16:0.01::16:c::::Rear right wheel speed
220100;0:16:0.1:-3276.7:15:::::Steering angle
224B0E;0:8:::12:::::Main brake cylinder pressure
=DADAF1/18DAF1DA///
222003;0:16:0.01::16:c::::Vehicle speed
2220FE;0:16:0.1::3:c::::DC battery voltage
2221CC;0:16:-0.25:500:2:c::::DC battery current
221102;0:8:::16:::::Vehicle speed
221104;0:16:0.2::1:::::Water pump 1
221105;0:8:2::1:::::Water pump 1, target duty
221106;0:16:0.2::1:::::Water pump 1 current speed duty
22111A;0:16:0.125::4:s::::High voltage coolant temperature
22111C;0:8::-40:4:::::Traction motor temperature
221128;0:16:0.015625::20:s::::Target motor torque
22112E;0:8:0.000002::13:::0.0005::Refrigerant pressure sensor
221144;0:8:::1:::::Available motor, maximum output
221145;0:8:::1:::::Motor regenerative power, maximum
221146;0:16:0.05::1:::::Motor power consumption
22114B;0:8:::1:::::High voltage battery available charge display
221254;0:16:::17:s::::Motor RPM
229002;0:16:0.01::1:::::DC battery state of charge
229003;0:16:0.01::1:::::DC battery state of health
2291C8;0:24:0.001::31:::::DC battery capacity
=DADBF1/18DAF1DB///
229001;0:16:0.01:-3:1:c::::Traction battery state of charge
229005;0:16:0.1::3:c::::Open circuit voltage
229006;0:32:0.0009765625::3:sc::1000::Traction battery voltage
229007;0:16:0.000976563::3:c::::Highest cell voltage level
229008;0:8::1::c::::Cell with the highest voltage
229009;0:16:0.000976563::3:c::::Lowest cell voltage level
22900A;0:8::1::c::::Cell with the lowest voltage
229011;0:16:0.000976563::3:c::::Computer power supply
229012;0:16:0.0625:-40:4:c::::Traction battery compartment temperature
229013;0:16:0.0625:-40:4:c::::Traction battery minimum temperature
229014;0:16:0.0625:-40:4:c::::Traction battery maximum temperature
229021;0:16:0.000976563::3:c::::Cell 1 voltage
229022;0:16:0.000976563::3:c::::Cell 2 voltage
229023;0:16:0.000976563::3:c::::Cell 3 voltage
229024;0:16:0.000976563::3:c::::Cell 4 voltage
229025;0:16:0.000976563::3:c::::Cell 5 voltage
229026;0:16:0.000976563::3:c::::Cell 6 voltage
229027;0:16:0.000976563::3:c::::Cell 7 voltage
229028;0:16:0.000976563::3:c::::Cell 8 voltage
229029;0:16:0.000976563::3:c::::Cell 9 voltage
22902A;0:16:0.000976563::3:c::::Cell 10 voltage
22902B;0:16:0.000976563::3:c::::Cell 11 voltage
22902C;0:16:0.000976563::3:c::::Cell 12 voltage
22902D;0:16:0.000976563::3:c::::Cell 13 voltage
22902E;0:16:0.000976563::3:c::::Cell 14 voltage
22902F;0:16:0.000976563::3:c::::Cell 15 voltage
229030;0:16:0.000976563::3:c::::Cell 16 voltage
229031;0:16:0.000976563::3:c::::Cell 17 voltage
229032;0:16:0.000976563::3:c::::Cell 18 voltage
229033;0:16:0.000976563::3:c::::Cell 19 voltage
229034;0:16:0.000976563::3:c::::Cell 20 voltage
229035;0:16:0.000976563::3:c::::Cell 21 voltage
229036;0:16:0.000976563::3:c::::Cell 22 voltage
229037;0:16:0.000976563::3:c::::Cell 23 voltage
229038;0:16:0.000976563::3:c::::Cell 24 voltage
229039;0:16:0.000976563::3:c::::Cell 25 voltage
22903A;0:16:0.000976563::3:c::::Cell 26 voltage
22903B;0:16:0.000976563::3:c::::Cell 27 voltage
22903C;0:16:0.000976563::3:c::::Cell 28 voltage
22903D;0:16:0.000976563::3:c::::Cell 29 voltage
22903E;0:16:0.000976563::3:c::::Cell 30 voltage
22903F;0:16:0.000976563::3:c::::Cell 31 voltage
229041;0:16:0.000976563::3:c::::Cell 32 voltage
229042;0:16:0.000976563::3:c::::Cell 33 voltage
229043;0:16:0.000976563::3:c::::Cell 34 voltage
229044;0:16:0.000976563::3:c::::Cell 35 voltage
229045;0:16:0.000976563::3:c::::Cell 36 voltage
229046;0:16:0.000976563::3:c::::Cell 37 voltage
229047;0:16:0.000976563::3:c::::Cell 38 voltage
229048;0:16:0.000976563::3:c::::Cell 39 voltage
229049;0:16:0.000976563::3:c::::Cell 40 voltage
22904A;0:16:0.000976563::3:c::::Cell 41 voltage
22904B;0:16:0.000976563::3:c::::Cell 42 voltage
22904C;0:16:0.000976563::3:c::::Cell 43 voltage
22904D;0:16:0.000976563::3:c::::Cell 44 voltage
22904E;0:16:0.000976563::3:c::::Cell 45 voltage
22904F;0:16:0.000976563::3:c::::Cell 46 voltage
229050;0:16:0.000976563::3:c::::Cell 47 voltage
229051;0:16:0.000976563::3:c::::Cell 48 voltage
229052;0:16:0.000976563::3:c::::Cell 49 voltage
229053;0:16:0.000976563::3:c::::Cell 50 voltage
229054;0:16:0.000976563::3:c::::Cell 51 voltage
229055;0:16:0.000976563::3:c::::Cell 52 voltage
229056;0:16:0.000976563::3:c::::Cell 53 voltage
229057;0:16:0.000976563::3:c::::Cell 54 voltage
229058;0:16:0.000976563::3:c::::Cell 55 voltage
229059;0:16:0.000976563::3:c::::Cell 56 voltage
22905A;0:16:0.000976563::3:c::::Cell 57 voltage
22905B;0:16:0.000976563::3:c::::Cell 58 voltage
22905C;0:16:0.000976563::3:c::::Cell 59 voltage
22905D;0:16:0.000976563::3:c::::Cell 60 voltage
22905E;0:16:0.000976563::3:c::::Cell 61 voltage
22905F;0:16:0.000976563::3:c::::Cell 62 voltage
229061;0:16:0.000976563::3:c::::Cell 63 voltage
229062;0:16:0.000976563::3:c::::Cell 64 voltage
229063;0:16:0.000976563::3:c::::Cell 65 voltage
229064;0:16:0.000976563::3:c::::Cell 66 voltage
229065;0:16:0.000976563::3:c::::Cell 67 voltage
229066;0:16:0.000976563::3:c::::Cell 68 voltage
229067;0:16:0.000976563::3:c::::Cell 69 voltage
229068;0:16:0.000976563::3:c::::Cell 70 voltage
229069;0:16:0.000976563::3:c::::Cell 71 voltage
22906A;0:16:0.000976563::3:c::::Cell 72 voltage
22906B;0:16:0.000976563::3:c::::Cell 73 voltage
22906C;0:16:0.000976563::3:c::::Cell 74 voltage
22906D;0:16:0.000976563::3:c::::Cell 75 voltage
22906E;0:16:0.000976563::3:c::::Cell 76 voltage
22906F;0:16:0.000976563::3:c::::Cell 77 voltage
229070;0:16:0.000976563::3:c::::Cell 78 voltage
229071;0:16:0.000976563::3:c::::Cell 79 voltage
229072;0:16:0.000976563::3:c::::Cell 80 voltage
229073;0:16:0.000976563::3:c::::Cell 81 voltage
229074;0:16:0.000976563::3:c::::Cell 82 voltage
229075;0:16:0.000976563::3:c::::Cell 83 voltage
229076;0:16:0.000976563::3:c::::Cell 84 voltage
229077;0:16:0.000976563::3:c::::Cell 85 voltage
229078;0:16:0.000976563::3:c::::Cell 86 voltage
229079;0:16:0.000976563::3:c::::Cell 87 voltage
22907A;0:16:0.000976563::3:c::::Cell 88 voltage
22907B;0:16:0.000976563::3:c::::Cell 89 voltage
22907C;0:16:0.000976563::3:c::::Cell 90 voltage
22907D;0:16:0.000976563::3:c::::Cell 91 voltage
22907E;0:16:0.000976563::3:c::::Cell 92 voltage
22907F;0:16:0.000976563::3:c::::Cell 93 voltage
229081;0:16:0.000976563::3:c::::Cell 94 voltage
229082;0:16:0.000976563::3:c::::Cell 95 voltage
229083;0:16:0.000976563::3:c::::Cell 96 voltage
229129;20:1::::c::::Secondary battery management board 12;21:1::::c::::Secondary battery management board 11;22:1::::c::::Secondary battery management board 10;23:1::::c::::Secondary battery management board 9;24:1::::c::::Secondary battery management board 8;25:1::::c::::Secondary battery management board 7;26:1::::c::::Secondary battery management board 6;27:1::::c::::Secondary battery management board 5;28:1::::c::::Secondary battery management board 4;29:1::::c::::Secondary battery management board 3;30:1::::c::::Secondary battery management board 2;31:1::::c::::Secondary battery management board 1
22912E;0:8:32::17:c::::Fan speed
22912F;20:1::::c::::Module 12 temperature sensor flag;21:1::::c::::Module 11 temperature sensor flag;22:1::::c::::Module 10 temperature sensor flag;23:1::::c::::Module 9 temperature sensor flag;24:1::::c::::Module 8 temperature sensor flag;25:1::::c::::Module 7 temperature sensor flag;26:1::::c::::Module 6 temperature sensor flag;27:1::::c::::Module 5 temperature sensor flag;28:1::::c::::Module 4 temperature sensor flag;29:1::::c::::Module 3 temperature sensor flag;30:1::::c::::Module 2 temperature sensor flag;31:1::::c::::Module 1 temperature sensor flag
229131;0:16:0.0625:-40:4:c::::Module 1 temperature
229132;0:16:0.0625:-40:4:c::::Module 2 temperature
229133;0:16:0.0625:-40:4:c::::Module 3 temperature
229134;0:16:0.0625:-40:4:c::::Module 4 temperature
229135;0:16:0.0625:-40:4:c::::Module 5 temperature
229136;0:16:0.0625:-40:4:c::::Module 6 temperature
229137;0:16:0.0625:-40:4:c::::Module 7 temperature
229138;0:16:0.0625:-40:4:c::::Module 8 temperature
229139;0:16:0.0625:-40:4:c::::Module 9 temperature
22913A;0:16:0.0625:-40:4:c::::Module 10 temperature
22913B;0:16:0.0625:-40:4:c::::Module 11 temperature
22913C;0:16:0.0625:-40:4:c::::Module 12 temperature
2291C9;0:8:0.5::1:c::::Motor-driven fan unit request
2291CC;20:1::::c::::Bus bar 12 flag;21:1::::c::::Bus bar 11 flag;22:1::::c::::Bus bar 10 flag;23:1::::c::::Bus bar 9 flag;24:1::::c::::Bus bar 8 flag;25:1::::c::::Bus bar 7 flag;26:1::::c::::Bus bar 6 flag;27:1::::c::::Bus bar 5 flag;28:1::::c::::Bus bar 4 flag;29:1::::c::::Bus bar 3 flag;30:1::::c::::Bus bar 2 flag;31:1::::c::::Bus bar 1 flag
2291CD;0:16:0.0625:-40:4:c::::Traction battery input water temperature
2291CF;0:32:0.03125:67108864:6:sc::::Traction battery total mileage
2291EF;7:1:::7:c::::Fan unit
2291F0;0:8::::c::::Fan speed
2291F6;0:8::::c::::Traction battery service plug interlock
2291F7;0:8::::c::::Traction battery interlock
229216;0:1::::c::::Traction battery overheating;1:1::::c::::Cells overvoltage;2:1::::c::::Traction battery overcurrent;3:1::::c::::Cells undervoltage
229221;0:16:0.000976563::3:sc::::Bus bar 1 voltage
229222;0:16:0.000976563::3:sc::::Bus bar 2 voltage
229223;0:16:0.000976563::3:sc::::Bus bar 3 voltage
229224;0:16:0.000976563::3:sc::::Bus bar 4 voltage
229225;0:16:0.000976563::3:sc::::Bus bar 5 voltage
229226;0:16:0.000976563::3:sc::::Bus bar 6 voltage
229227;0:16:0.000976563::3:sc::::Bus bar 7 voltage
229228;0:16:0.000976563::3:sc::::Bus bar 8 voltage
229242;0:8::::c::::Module with the minimum temperature
229245;0:32:0.001::31:sc::::Cumulative energy when discharging
229256;160:1::::c::::Cell 96 flag;161:1::::c::::Cell 95 flag;162:1::::c::::Cell 94 flag;163:1::::c::::Cell 93 flag;164:1::::c::::Cell 92 flag;165:1::::c::::Cell 91 flag;166:1::::c::::Cell 90 flag;167:1::::c::::Cell 89 flag;168:1::::c::::Cell 88 flag;169:1::::c::::Cell 87 flag;170:1::::c::::Cell 86 flag;171:1::::c::::Cell 85 flag;172:1::::c::::Cell 84 flag;173:1::::c::::Cell 83 flag;174:1::::c::::Cell 82 flag;175:1::::c::::Cell 81 flag;176:1::::c::::Cell 80 flag;177:1::::c::::Cell 78 flag;179:1::::c::::Cell 77 flag;180:1::::c::::Cell 76 flag;181:1::::c::::Cell 75 flag;182:1::::c::::Cell 74 flag;183:1::::c::::Cell 73 flag;184:1::::c::::Cell 72 flag;185:1::::c::::Cell 71 flag;186:1::::c::::Cell 70 flag;187:1::::c::::Cell 69 flag;188:1::::c::::Cell 68 flag;189:1::::c::::Cell 67 flag;190:1::::c::::Cell 66 flag;191:1::::c::::Cell 65 flag;192:1::::c::::Cell 64 flag;193:1::::c::::Cell 63 flag;194:1::::c::::Cell 62 flag;195:1::::c::::Cell 61 flag;196:1::::c::::Cell 60 flag;197:1::::c::::Cell 59 flag;198:1::::c::::Cell 58 flag;199:1::::c::::Cell 57 flag;200:1::::c::::Cell 56 flag;201:1::::c::::Cell 55 flag;202:1::::c::::Cell 54 flag;203:1::::c::::Cell 53 flag;204:1::::c::::Cell 52 flag;205:1::::c::::Cell 51 flag;206:1::::c::::Cell 50 flag;207:1::::c::::Cell 49 flag;208:1::::c::::Cell 48 flag;209:1::::c::::Cell 47 flag;210:1::::c::::Cell 46 flag;211:1::::c::::Cell 45 flag;212:1::::c::::Cell 44 flag;213:1::::c::::Cell 43 flag;214:1::::c::::Cell 42 flag;215:1::::c::::Cell 41 flag;216:1::::c::::Cell 40 flag;217:1::::c::::Cell 39 flag;218:1::::c::::Cell 38 flag;219:1::::c::::Cell 37 flag;220:1::::c::::Cell 36 flag;221:1::::c::::Cell 35 flag;222:1::::c::::Cell 34 flag;223:1::::c::::Cell 33 flag;224:1::::c::::Cell 32 flag;225:1::::c::::Cell 31 flag;226:1::::c::::Cell 30 flag;227:1::::c::::Cell 29 flag;228:1::::c::::Cell 28 flag;229:1::::c::::Cell 27 flag;230:1::::c::::Cell 26 flag;231:1::::c::::Cell 25 flag;232:1::::c::::Cell 24 flag;233:1::::c::::Cell 23 flag;234:1::::c::::Cell 22 flag;235:1::::c::::Cell 21 flag;236:1::::c::::Cell 20 flag;237:1::::c::::Cell 19 flag;238:1::::c::::Cell 18 flag;239:1::::c::::Cell 17 flag;240:1::::c::::Cell 16 flag;241:1::::c::::Cell 15 flag;242:1::::c::::Cell 14 flag;243:1::::c::::Cell 13 flag;244:1::::c::::Cell 12 flag;245:1::::c::::Cell 11 flag;246:1::::c::::Cell 10 flag;247:1::::c::::Cell 9 flag;248:1::::c::::Cell 8 flag;249:1::::c::::Cell 7 flag;250:1::::c::::Cell 6 flag;251:1::::c::::Cell 5 flag;252:1::::c::::Cell 4 flag;253:1::::c::::Cell 3 flag;254:1::::c::::Cell 2 flag;255:1::::c::::Cell 1 flag
22925A;0:8:4::43:c::::Fan unit feed
229261;0:24:::21:c::::Absolute time since first ignition
22927A;160:1::::c::::Cell 96 state of health flag;161:1::::c::::Cell 95 state of health flag;162:1::::c::::Cell 94 state of health flag;163:1::::c::::Cell 93 state of health flag;164:1::::c::::Cell 92 state of health flag;165:1::::c::::Cell 91 state of health flag;166:1::::c::::Cell 90 state of health flag;167:1::::c::::Cell 89 state of health flag;168:1::::c::::Cell 88 state of health flag;169:1::::c::::Cell 87 state of health flag;170:1::::c::::Cell 86 state of health flag;171:1::::c::::Cell 85 state of health flag;172:1::::c::::Cell 84 state of health flag;173:1::::c::::Cell 83 state of health flag;174:1::::c::::Cell 82 state of health flag;175:1::::c::::Cell 81 state of health flag;176:1::::c::::Cell 80 state of health flag;177:1::::c::::Cell 79 state of health flag;178:1::::c::::Cell 78 state of health flag;179:1::::c::::Cell 77 state of health flag;180:1::::c::::Cell 76 state of health flag;181:1::::c::::Cell 75 state of health flag;182:1::::c::::Cell 74 state of health flag;183:1::::c::::Cell 73 state of health flag;184:1::::c::::Cell 72 state of health flag;185:1::::c::::Cell 71 state of health flag;186:1::::c::::Cell 70 state of health flag;187:1::::c::::Cell 69 state of health flag;188:1::::c::::Cell 68 state of health flag;189:1::::c::::Cell 67 state of health flag;190:1::::c::::Cell 66 state of health flag;191:1::::c::::Cell 65 state of health flag;192:1::::c::::Cell 64 state of health flag;193:1::::c::::Cell 63 state of health flag;194:1::::c::::Cell 62 state of health flag;195:1::::c::::Cell 61 state of health flag;196:1::::c::::Cell 60 state of health flag;197:1::::c::::Cell 59 state of health flag;198:1::::c::::Cell 58 state of health flag;199:1::::c::::Cell 57 state of health flag;200:1::::c::::Cell 56 state of health flag;201:1::::c::::Cell 55 state of health flag;202:1::::c::::Cell 54 state of health flag;203:1::::c::::Cell 53 state of health flag;204:1::::c::::Cell 52 state of health flag;205:1::::c::::Cell 51 state of health flag;206:1::::c::::Cell 50 state of health flag;207:1::::c::::Cell 49 state of health flag;208:1::::c::::Cell 48 state of health flag;209:1::::c::::Cell 47 state of health flag;210:1::::c::::Cell 46 state of health flag;211:1::::c::::Cell 45 state of health flag;212:1::::c::::Cell 44 state of health flag;213:1::::c::::Cell 43 state of health flag;214:1::::c::::Cell 42 state of health flag;215:1::::c::::Cell 41 state of health flag;216:1::::c::::Cell 40 state of health flag;217:1::::c::::Cell 39 state of health flag;218:1::::c::::Cell 38 state of health flag;219:1::::c::::Cell 37 state of health flag;220:1::::c::::Cell 36 state of health flag;221:1::::c::::Cell 35 state of health flag;222:1::::c::::Cell 34 state of health flag;223:1::::c::::Cell 33 state of health flag;224:1::::c::::Cell 32 state of health flag;225:1::::c::::Cell 31 state of health flag;226:1::::c::::Cell 30 state of health flag;227:1::::c::::Cell 29 state of health flag;228:1::::c::::Cell 28 state of health flag;229:1::::c::::Cell 27 state of health flag;230:1::::c::::Cell 26 state of health flag;231:1::::c::::Cell 25 state of health flag;232:1::::c::::Cell 24 state of health flag;233:1::::c::::Cell 23 state of health flag;234:1::::c::::Cell 22 state of health flag;235:1::::c::::Cell 21 state of health flag;236:1::::c::::Cell 20 state of health flag;237:1::::c::::Cell 19 state of health flag;238:1::::c::::Cell 18 state of health flag;239:1::::c::::Cell 17 state of health flag;240:1::::c::::Cell 16 state of health flag;241:1::::c::::Cell 15 state of health flag;242:1::::c::::Cell 14 state of health flag;243:1::::c::::Cell 13 state of health flag;244:1::::c::::Cell 12 state of health flag;245:1::::c::::Cell 11 state of health flag;246:1::::c::::Cell 10 state of health flag;247:1::::c::::Cell 9 state of health flag;248:1::::c::::Cell 8 state of health flag;249:1::::c::::Cell 7 state of health flag;250:1::::c::::Cell 6 state of health flag;251:1::::c::::Cell 5 state of health flag;252:1::::c::::Cell 4 state of health flag;253:1::::c::::Cell 3 state of health flag;254:1::::c::::Cell 2 state of health flag;255:1::::c::::Cell 1 state of health flag
229284;0:32:-0.001::2:sc::::Traction battery current
22F1A0;0:8::::c::::Fault finding version
22CF00;0:8:0.1::3:::::12V battery supply voltage
22CF04;0:8:0.5::1:::::High voltage state of charge
22CF05;0:16:0.01::3:::::High voltage battery voltage
22CF06;0:16:0.001::3:::::Max cell voltage
22CF07;0:16:0.001::3:::::Min cell voltage
22CF08;0:16:0.05:-1600:2:::::High voltage battery current
22CF09;0:16:0.05:-1600:2:::::High voltage battery current, low
22CF0A;0:16:0.05:-1600:2:::::High voltage battery current, high
22CF0D;0:8::-100:4:::::High voltage battery temperature sensor 1
22CF0E;0:8::-100:4:::::High voltage battery temperature sensor 2
22CF0F;0:8::-100:4:::::High voltage battery temperature sensor 3
22CF11;0:8::-100:4:::::High voltage battery temperature sensor 4
22CF12;0:8::-100:4:::::High voltage battery intake air temperature
22CF19;0:16:0.25::32:::::Output possible power
22CF1A;0:16:0.25::32:::::Output possible power, short
22CF1B;0:16:0.25::32:::::Input possible power
22CF1C;0:16:0.25::32:::::Input possible power, short
22CF1D;0:16:0.001::3:::::Battery cell 01
22CF1E;0:16:0.001::3:::::Battery cell 02
22CF1F;0:16:0.001::3:::::Battery cell 03
22CF20;0:16:0.001::3:::::Battery cell 04
22CF21;0:16:0.001::3:::::Battery cell 05
22CF22;0:16:0.001::3:::::Battery cell 06
22CF23;0:16:0.001::3:::::Battery cell 07
22CF24;0:16:0.001::3:::::Battery cell 08
22CF25;0:16:0.001::3:::::Battery cell 09
22CF26;0:16:0.001::3:::::Battery cell 10
22CF27;0:16:0.001::3:::::Battery cell 11
22CF28;0:16:0.001::3:::::Battery cell 12
22CF29;0:16:0.001::3:::::Battery cell 13
22CF2A;0:16:0.001::3:::::Battery cell 14
22CF2B;0:16:0.001::3:::::Battery cell 15
22CF2C;0:16:0.001::3:::::Battery cell 16
22CF2D;0:16:0.001::3:::::Battery cell 17
22CF2E;0:16:0.001::3:::::Battery cell 18
22CF2F;0:16:0.001::3:::::Battery cell 19
22CF30;0:16:0.001::3:::::Battery cell 20
22CF31;0:16:0.001::3:::::Battery cell 21
22CF32;0:16:0.001::3:::::Battery cell 22
22CF33;0:16:0.001::3:::::Battery cell 23
22CF34;0:16:0.001::3:::::Battery cell 24
22CF35;0:16:0.001::3:::::Battery cell 25
22CF36;0:16:0.001::3:::::Battery cell 26
22CF37;0:16:0.001::3:::::Battery cell 27
22CF38;0:16:0.001::3:::::Battery cell 28
22CF39;0:16:0.001::3:::::Battery cell 29
22CF3A;0:16:0.001::3:::::Battery cell 30
22CF3B;0:16:0.001::3:::::Battery cell 31
22CF3C;0:16:0.001::3:::::Battery cell 32
22CF3D;0:16:0.001::3:::::Battery cell 33
22CF3E;0:16:0.001::3:::::Battery cell 34
22CF3F;0:16:0.001::3:::::Battery cell 35
22CF40;0:16:0.001::3:::::Battery cell 36
22CF41;0:16:0.001::3:::::Battery cell 37
22CF42;0:16:0.001::3:::::Battery cell 38
22CF43;0:16:0.001::3:::::Battery cell 39
22CF44;0:16:0.001::3:::::Battery cell 40
22CF45;0:16:0.001::3:::::Battery cell 41
22CF46;0:16:0.001::3:::::Battery cell 42
22CF47;0:16:0.001::3:::::Battery cell 43
22CF48;0:16:0.001::3:::::Battery cell 44
22CF49;0:16:0.001::3:::::Battery cell 45
22CF4A;0:16:0.001::3:::::Battery cell 46
22CF4B;0:16:0.001::3:::::Battery cell 47
22CF4C;0:16:0.001::3:::::Battery cell 48
22CF4D;0:16:0.001::3:::::Battery cell 49
22CF4E;0:16:0.001::3:::::Battery cell 50
22CF4F;0:16:0.001::3:::::Battery cell 51
22CF50;0:16:0.001::3:::::Battery cell 52
22CF51;0:16:0.001::3:::::Battery cell 53
22CF52;0:16:0.001::3:::::Battery cell 54
22CF53;0:16:0.001::3:::::Battery cell 55
22CF54;0:16:0.001::3:::::Battery cell 56
22CF55;0:16:0.001::3:::::Battery cell 57
22CF56;0:16:0.001::3:::::Battery cell 58
22CF57;0:16:0.001::3:::::Battery cell 59
22CF58;0:16:0.001::3:::::Battery cell 60
22CF59;0:16:0.001::3:::::Battery cell 61
22CF5A;0:16:0.001::3:::::Battery cell 62
22CF5B;0:16:0.001::3:::::Battery cell 63
22CF5C;0:16:0.001::3:::::Battery cell 64
22CF5D;0:16:0.001::3:::::Battery cell 65
22CF5E;0:16:0.001::3:::::Battery cell 66
22CF5F;0:16:0.001::3:::::Battery cell 67
22CF60;0:16:0.001::3:::::Battery cell 68
22CF61;0:16:0.001::3:::::Battery cell 69
22CF62;0:16:0.001::3:::::Battery cell 70
22CF63;0:16:0.001::3:::::Battery cell 71
22CF64;0:16:0.001::3:::::Battery cell 72
22CF65;0:16:0.001::3:::::Battery cell 73
22CF66;0:16:0.001::3:::::Battery cell 74
22CF67;0:16:0.001::3:::::Battery cell 75
22CF68;0:16:0.001::3:::::Battery cell 76
22CF69;0:16:0.001::3:::::Battery cell 77
22CF6A;0:16:0.001::3:::::Battery cell 78
22CF6B;0:16:0.001::3:::::Battery cell 79
22CF6C;0:16:0.001::3:::::Battery cell 80"""
    const val FISKER_0 = """=7C1/7C9///
223409;0:32:0.01::6:::2000000::Odometer
=7E1/7E9///
222003;0:16:0.1::3::59:601::High voltage battery voltage
222026;0:16:0.5:-50:4:::101::Battery coolant inlet temperature
222027;0:16:0.5:-50:4:::101::Battery coolant outlet temperature
222038;0:16:0.5:-50:4:::101::Battery temperature, average
222039;0:16:0.5:-50:4:::101::Battery temperature, maximum
222040;0:16:0.5:-50:4:::101::Battery temperature, minimum
222050;0:16:0.1::1:::100.1::High voltage battery charge
222069;0:16:::19:::::Isolation resistance
222130;0:16:0.001::3::7.99:18.01::Low voltage battery voltage
222136;0:16:::0::999:5001::Cell voltage, average
222137;0:16:::0::999:5001::Cell voltage, maximum
222138;0:16:::0::999:5001::Cell voltage, minimum"""
    const val FORD_0 = """=6F5/6FD///
224899;0:16:0.01::2:cv::::HV DC charger maximum current;0:16:::2:v::::High voltage DC charger, maximum, current
22489D;0:16:0.1::3:cv::::HV DC charger maximum voltage;0:16:::3:v::::High voltage DC charger, maximum voltage
=703/70B///
22017C;0:16:0.015625::15:c::::Actuator cam position corrected
22017E;0:16:0.5::17:sc::::Power transfer unit input shaft speed
22017F;0:16:0.003906::1:sc::::Actuator duty cycle output, commanded
220182;0:16:::20:c::::Power transfer unit, requested torque
220184;0:16:0.0625::4:sc::::Power transfer unit sump temperature
220185;0:16:::20:c::::Power transfer unit, requested torque capacity inferred
221E9E;0:16:0.01::2:sc::::Measured current of clutch a actuator
223B40;6:1:::7:c::::Foot brake
22D00F;0:16:0.01::2:::::Hydraulic pump motor current
=720/728///
22404C;0:24:0.1::6:c::::Odometer
226180;0:24:0.1::6:c::::Odometer
226185;0:8:0.3921569::1:c::::Fuel tank level
2261A5;2:1:::7:c::::Tire pressure warning
22DD01;0:24:0.1::6:c::::Trip distance
=726/72E///
22280B;48:8::-40:4:c::::Tire temperature
222813;0:16:0.00344738::12:cv::10.34214::Front left tire pressure;0:16:0.00344738::12:cv::::Front left tire pressure;0:16:0.00344738::12:cv::10.33869::Front left tire pressure
222814;0:16:0.00344738::12:cv::10.34214::Front right tire pressure;0:16:0.00344738::12:cv::::Front right tire pressure;0:16:0.00344738::12:cv::10.33869::Front right tire pressure
222815;0:16:0.00344738::12:cv::10.34214::Rear right outer tire pressure;0:16:0.00344738::12:cv::::Rear right outer tire pressure;0:16:0.00344738::12:cv::10.33869::Rear right outer tire pressure
222816;0:16:0.00344738::12:cv::10.34214::Rear left outer tire pressure;0:16:0.00344738::12:cv::::Rear left outer tire pressure;0:16:0.00344738::12:cv::10.33869::Rear left outer tire pressure
222817;0:16:0.00344738::12:cv::10.34214::Rear right inner tire pressure;0:16:0.00344738::12:cv::10.33869::Rear right inner tire pressure;0:16::::cv::::Rear right inner tire pressure slot
222818;0:16:0.00344738::12:cv::10.34214::Rear left inner tire pressure;0:16:0.00344738::12:cv::10.33869::Rear left inner tire pressure;0:16::::cv::::Rear left inner tire pressure slot
22401E;0:16:0.1:::c::::Normalized cumulative charge when ignition is on
224021;0:16:0.1:::c::::Normalized cumulative discharge from battery with engine on
224025;0:16:0.5:-1000:23:c::::Battery quiescent current, low range
224026;0:16:0.1:::c::::Normalized cumulative discharge from battery with engine off
224027;0:16:24::29:cv::::12V battery age;0:16::::cv::1825::Battery age
224028;0:8:::1:c::100::12V battery state of charge
224029;0:8::-40:4:c::100::12V battery temperature
22402A;0:8:0.05:6:3:c::::12V battery voltage
22402B;0:8::-127:2:c::::12V battery current
22407E;0:1::::c:::80:Exterior lighting state;0:8::::c:::97:Exterior lighting state
224090;0:16:0.0625:-511.7:2:c::::Battery current
2240D1;0:8::::c::::Aux 12V battery control mode
22412A;0:16:::1:c::::Driver window
2241A9;2:1:::7:c::::Battery current too high for start/stop;3:1:::7:c::::Battery voltage too low for start/stop;4:1:::7:c::::Battery state of charge too low for start/stop;5:1:::7:c::::Battery capacity too low for start/stop;6:1:::7:c::::Battery voltage too low for cold cranking capability;12:1:::7:c::::Battery voltage too low for auto restart;13:1:::7:c::::Battery temperature too low for auto stop;14:1:::7:c::::Battery refresh cycle in progress for start/stop
2241E8;0:8:0.05:6:3:c::::Second battery voltage
224209;0:24:0.25::2:sc::::Battery current, predicted
22420A;0:8::::c::::Battery state detection status
22423C;0:16:0.03125::2:sc::::Second battery current
227151;0:16:::7:c::2::High beam status
22C150;11:1:::25:c::::Trunk ajar?;12:1:::25:c::::Rear right door ajar?;13:1:::25:c::::Rear left door ajar?;16:1:::25:c::::Driver door ajar;17:1:::25:c::::Passenger door ajar?
22C154;0:1:::25:c::::Hood ajar?
22C259;0:8::::c:::81:Lock status
22DD01;0:24:::6:c::::Odometer, instrument panel
22DD04;0:8:0.125::4:cv::::In car temperature;0:8::-40:4:cv::::In car temperature
=730/738///
22330C;0:8:0.1:-12.7:20:c::::Steering shaft torque
22DD01;0:24:::6:c::::Odometer, power steering module
=745/74D///
22490B;0:16:0.03051758::3:::::Traction battery voltage, battery controller
224911;0:8::-40:4:::::Battery module temperature, maximum;8:8::-40:4:::::Battery module temperature, minimum;24:8::-40:4:::::Battery module temperature, average
22A914;0:8::-40:4:::::Traction battery temperature
=746/74E///
224836;0:8:::2:c::::Low voltage converter current, low side
22483A;0:8:0.1::2:cv::::Low voltage converter current, high side;0:8:0.1::2:cv::25::Low voltage converter input current
22483D;0:8:::7:c::1::DC-DC converter
=760/768///
222034;0:16:33.3::9:c::30000::Brake fluid line hydraulic pressure
222823;0:16:0.01::1:sc:-10:100::Brake pedal position
222B00;0:1:::7:c::::Parking brake state
222B06;0:8:::16:c::200::Front right wheel speed
222B07;0:8:::16:c::200::Front left wheel speed
222B08;0:8:::16:c::200::Rear right wheel speed
222B09;0:8:::16:c::200::Rear left wheel speed
222B0B;0:16:0.2::13:sc::::Yaw rate signal
222B0C;0:16::::sc::::Lateral angle, raw count
222B0D;0:8:::9:c::::Brake hydraulic pressure;0:16::::c::::Brake hydraulic pressure, raw count
222B11;0:16:0.02:::sc:-1:1::Lateral acceleration
223201;0:8:6.25::15:sc:-790:::Steering wheel angle;0:16:0.05:-1638.4:15:c::::Steering wheel angle
223302;0:16:0.1:-780:15:c::::Steering angle from the body module, actual value
223987;0:8:::16:c::::Anti-lock brake wheel speed 1;8:8:::16:c::::Anti-lock brake wheel speed 2;16:8:::16:c::::Anti-lock brake wheel speed 3;24:8:::16:c::::Anti-lock brake wheel speed 4
223A51;0:16:0.02::18:c::::Anti-lock brake lateral acceleration
22DD01;0:24:::6:c::::Odometer, brake module
22DD05;0:8::-40:4:c::::Outdoor temperature, BCM
22F40D;0:8:::16:c::::Vehicle speed
=764/76C///
22A220;0:16:0.1::15:sc::::Forward sensing module automatic alignment offset
22A224;0:16:0.36::16:scv:-736:736::Target speed;0:16::::cv::::Cruise target speed, raw;0:16::::scv::::Target speed, raw
22DD01;0:24:::6:c::::Odometer, forward sensing module
=7C7/7CF///
2299AB;0:16:0.003051851::2:sc::::A/C compressor current
=7D0/7D8///
228012;0:16::::c::::Navigation altitude;88:16:3.6::16:cv::::Navigation speed;88:16:3.6::16:cv::406.7::Navigation speed;104:16:::15:c::::Navigation heading
=7D2/7DA///
224888;0:8::-40:4:c::::Charge port coupler temp A
=7E0/7E8///
220301;0:16:0.0009765625::3:c::5::Manifold pressure sensor voltage
220304;0:16:0.000488::3:c::16::Commanded generator voltage
220307;0:16:0.003051758::1:c::100::Fuel pump duty cycle, low pressure
22030F;0:16:0.000030517578:::cv::::Lambda, commanded;0:16:0.0000305176:::cv::::Commanded lambda
220316;0:16:0.003051758::1:c::100::Camshaft solenoid duty cycle, intake
220317;0:16:0.003051758::1:c::100::Camshaft solenoid duty cycle, exhaust
220318;0:16:0.0625::15:scv::::Camshaft position, intake actual;0:16:0.0625::15:scv:-50:50::VCT intake camshaft actual;0:16:0.0625::15:cv::0::Camshaft position, intake actual
220319;0:16:0.0625::15:cv::50::Camshaft position, exhaust actual;0:16:0.0625::15:scv:-50:50::Camshaft position, exhaust actual
22031A;0:16:0.0625::15:sc:-50:50::Camshaft position error, intake
22031B;0:16:0.0625::15:cv::50::Camshaft position error, exhaust;0:16:0.0625::15:scv:-50:50::Camshaft position error, exhaust
220324;0:16:0.004887586::3:cv::5::Fuel rail sensor voltage, high pressure;0:16:0.004887585::3:cv::5::High pressure fuel rail sensor voltage
22032B;0:8:0.5::1:c::100::Accelerator position
220334;0:16:0.015625::4:sc::::Cylinder head temperature
220338;0:16:0.001953125::15:sc::::Throttle control trim angle, learned
22033C;0:16:0.004882812::3:c::5::Throttle inlet pressure sensor voltage
22033D;0:16:0.25::43:c::::Mass airflow sensor frequency
22033E;0:16:0.000076285434::12:cv::4.136856::Throttle inlet pressure;0:16:0.000076285438::12:cv::4.136856::Throttle inlet pressure absolute;0:16:0.000076285436::12:cv::4.136856::Throttle inlet pressure absolute
220345;0:32::::c::::Misfire events, latest cycle
220353;0:16:0.002499721::12:c::1.378952::Barometric pressure
22035A;0:16:0.004887586::3:cv::5::Barometric pressure sensor voltage;0:16:0.004887585::3:cv::5::Barometric pressure sensor voltage
22035F;0:16:0.0009765625::3:c::1::O2 sensor voltage, rear
220370;0:16:0.25::9:c::::Manifold absolute pressure, high resolution
220378;0:16:0.003052::1:c::100::Generator control
220382;0:8:0.015625:::sc::::Misfire acceleration, cylinder 1
220388;0:8:0.015625:::sc::::Misfire acceleration, cylinder 2
22038A;0:8:0.015625:::sc::::Misfire acceleration, cylinder 3
22038B;0:8:0.015625:::sc::::Misfire acceleration, cylinder 4
22038C;0:8:0.015625:::sc::::Misfire acceleration, cylinder 5
22038E;0:16:0.001::3:cv::::Evaporative pressure sensor voltage;0:16::::cv::::Evaporative pressure sensor, raw count
22038F;0:16:0.015625::4:scv::::Coolant temperature;0:16:0.015625::4:scv:-40:148.889::Engine coolant temperature
220393;0:16:0.02000001::12:c::68.9476::A/C compressor pressure
220398;0:8:0.015625:::sc::::Misfire acceleration, cylinder 6
2203AF;0:8:::1:c::100::Torque request
2203B9;0:16:0.003051804::1:c::100::Fan speed, desired
2203BA;0:16:0.004887586::3:cv::5::Ambient temperature sensor voltage;0:16:0.004887585::3:cv::5::Ambient air temperature sensor voltage
2203BB;0:16:0.0625::15:scv::::Camshaft position, exhaust desired;0:16:0.0625::15:scv::50::Variable cam timing exhaust cam desired;0:16:0.0625::15:scv:-50:50::VCT exhaust cam desired
2203BC;0:16:0.0625::15:scv::::Camshaft position, intake desired;0:16:0.0625::15:scv:-50:40::Variable cam timing intake cam desired;0:16:0.0625::15:scv:-50:50::VCT intake cam desired
2203BD;0:16:0.0001220703:::scv::3.9::Lambda correction;0:16:0.0001220703:::scv::::Closed loop lambda correction
2203C0;0:1:::7:c::::Misfire monitor status
2203C3;0:8:0.5::1:c::::Fuel rail pressure control
2203CA;0:8:::4:c::148.889::Manifold temperature
2203DC;0:16:0.1::12:cv::241.3166::Fuel pressure, high desired;0:16:10::9:cv::::Fuel rail pressure, desired
2203E3;0:16:0.000977::3:sc::::PF differential pressure feedback EGR sensor voltage
2203E8;0:16:0.000061035156:::scv:-1:1::Octane adjustment;0:16:0.000061035156:::scv::1::Octane adjustment
2203EC;0:16:0.001953125::15:sc::::Ignition correction, cylinder 1
2203F3;0:8::-40:4:c::::Sump oil temperature measured
2203F4;0:8:5::4:c::::Exhaust gas temperature 1
2203F5;0:8:5::4:c::::Exhaust gas temperature 2
220403;0:16::::c::::Knock sensor, 1
220404;0:16::::c::::Knock sensor, 2
220415;0:16:::9:sc::::Oil pressure
220416;0:8::-4::c::::Glow plug, commanded status;22:1:::7:c::::Low oil pressure switch
22041F;0:8:0.02999221::12:c::7.584236::Fuel pressure, low desired
220427;0:8:0.003921569:::c::::Bypass valve
220429;0:16:0.015625::4:sc::::Fuel temperature a
220455;0:16:0.003051851::1:c::::Alternator 2 monitor
220460;0:16:0.0009765625::3:sc::5::Charge air temperature sensor voltage
220461;0:16:0.015625:-40:4:sc:-40:189::Charge air temperature
220462;0:16:0.003051758::1:c::100::Wastegate duty cycle
220466;0:16:0.000076285434::12:c::::Throttle inlet pressure, desired
22046F;0:8::::c::7::Injection mode
220487;0:8:0.25::14:c::::Diesel exhaust fluid level
22048F;0:16:0.5::13:sc::::Fuel correction, cylinder 6;8:24:0.0000078125:::sc::::Cylinder 6 fuel balance correction
2204A5;8:24:0.0000078125:::sc::::Cylinder 8 fuel balance correction
2204A6;8:24:0.0000078125:::sc::::Cylinder 7 fuel balance correction
2204AA;8:24:0.0000078125:::sc::::Cylinder 1 fuel quantity
2204AB;8:24:0.0000078125:::sc::::Cylinder 2 fuel quantity
2204AC;8:24:0.0000078125:::sc::::Cylinder 3 fuel quantity
2204AD;8:24:0.0000078125:::sc::::Cylinder 4 fuel quantity
2204AE;8:24:0.0000078125:::sc::::Cylinder 5 fuel quantity
2204AF;8:24:0.0000078125:::sc::::Cylinder 6 fuel quantity
2204B0;8:24:0.0000078125:::sc::::Cylinder 7 fuel quantity
2204B1;8:24:0.0000078125:::sc::::Cylinder 8 fuel quantity
2204F7;0:16:0.01562::2:sc::::Generator current
220508;0:16:8::13:c::::Charge air cooler temperature;7:1:8::7:c::::Calculated soot in oil
22051C;0:8::-40:4:c::::Charge air temperature
22051D;0:8::-40:4:c::::Cylinder head temperature
220522;0:8::-40:4:c::::Fuel temperature
22052E;0:8:0.3921569::1:c::::Exhaust gas recirculation open
22053F;0:16:0.01525902::13:cv::::Time since last oil change;0:16:0.01525902:::cv::::Time since last oil change
220542;0:16:::6:c::::Distance since last oil change
220543;0:8::-40:4:c::::Exhaust gas recirculation temperature
220548;0:16:0.005000116::12:sc::13.78952::Fuel pressure, low actual
22054B;0:8:::1:c::100::Oil life remaining
22054C;0:8:::1:c::::Dilution of oil with fuel
22054D;0:16:0.0009765625::3:sc::5::Fuel pressure sensor voltage, low
22055D;0:16:0.0312::4:sc::::Exhaust gas recirculation cooler outlet temperature
220569;0:16:0.0312::4:sc::::Exhaust gas recirculation cooler inlet temperature
220579;0:16:::1:c::::Diesel particulate filter soot load, variant 2
22057D;0:8:0.5:-40:4:c::::Ambient temperature, alternate
220580;0:8:0.3921569::1:c::::Grill shutter position
220598;0:8::::c::::Raw first byte of 7E0 22 0598
2205AC;0:8::::c::::Knock counter, cylinder 1
2205AD;0:8::::c::::Knock counter, cylinder 2
2205AE;0:8::::c::::Knock counter, cylinder 3
2205AF;0:8::::c::::Knock counter, cylinder 4
2205B0;0:8::::c::::Knock counter, cylinder 5
2205B1;0:8::::c::::Knock counter, cylinder 6
2205BE;0:16:0.0625::9:c::::Turbo inlet pressure
2205EF;0:16:::9:c::::Engine oil pressure - desired
2205FC;0:16:0.015625::4:sc::::Cylinder head temperature, sensor 2
220604;0:16:::9:sc::::A/C refrigerant pressure
220651;0:8::::c::::Raw first byte of 7E0 22 0651
220700;0:8::::c::::Intake temperature fault
220707;0:8:0.3921569::1:c::::Grill shutter duty cycle
22070D;0:16:0.0625::4:sc::::Transfer case fluid temperature
220914;0:16:0.0009765625::3:c::5::Accelerator pedal position sensor 1 voltage
22091A;0:16:0.001953125::15:c::::Throttle angle, desired
22093C;0:16:0.001953125::15:c::::Throttle angle, actual
220966;0:8:0.0078125:::c::::Diesel particulate filter regen status
22096C;0:16:0.003051851::1:c::::Exhaust gas recirculation throttle position signal
22096D;0:16:0.003051851::1:c::::Variable geometry turbo duty cycle
22098A;0:16:0.5::13:sc::::Fuel correction, cylinder 1;8:24:0.0000078125:::sc::::Cylinder 1 fuel balance correction
22098B;0:16:0.5::13:sc::::Fuel correction, cylinder 2;8:24:0.0000078125:::sc::::Cylinder 2 fuel balance correction
22098C;0:16:0.5::13:sc::::Fuel correction, cylinder 3;8:24:0.0000078125:::sc::::Cylinder 3 fuel balance correction
22098D;0:16:0.5::13:sc::::Fuel correction, cylinder 4;8:24:0.0000078125:::sc::::Cylinder 4 fuel balance correction
220991;0:16::-40:4:c::1500::Exhaust gas temperature after turbo, before oxidation catalyst
220992;0:16::-40:4:c::1500::Exhaust gas temperature after oxidation catalyst, before particulate f
22099B;0:8:::7:c::1::A/C compressor, state
22099F;0:16:0.25::17:c::::Fan speed sensor
2209CB;0:16:0.7375621::20:c::::Torque into torque converter
2209D2;0:16:0.003051851::1:c::::Exhaust gas recirculation valve position, desired
2209D4;0:8:0.5::1:c::::Accelerator pedal position
2209DB;0:8:::9:c::::Turbo boost
2209FE;0:16:0.003051851::1:c::::Exhaust gas recirculation valve position measured
221126;0:8:::10:c::::Engine run time
221127;0:8:0.4232988::9:cv::::Barometric pressure;0:8:4.232988::9:v::::Barometric pressure
22113C;0:8:::1:c::100::Exhaust gas recirculation duty cycle
22115F;0:16:0.1:-40:4:c::::Exhaust gas recirculation temperature a
221161;0:16:0.1:-40:4:c::::Exhaust gas recirculation inlet temperature
221166;0:16:0.003051758::1:c::100::Evaporative purge
22116B;0:16:0.25::15:sc:-80:80::Ignition timing, cylinder 1
22116C;0:16:7.928974::9:c::::Diesel particulate filter delta pressure
221171;0:16::-40:4:c::1500::Exhaust gas temperature after particulate filter
221172;0:8:0.0625::3:c::::Battery voltage
2211B3;0:8:0.5:::c::::Transmission gear
2211B5;0:16:0.025::17:c::::Transmission output shaft speed
2211B8;0:16:0.6103::17:c::::Torque converter slip
2211BA;0:16:0.06097561:::c::::Converter speed ratio
2211D3;0:16:0.5::13:sc::::Fuel correction, cylinder 5;8:24:0.0000078125:::sc::::Cylinder 5 fuel balance correction
221279;0:16:0.004887586::3:c::5::Intake temperature sensor voltage
221310;0:8::::c::::Engine oil temperature;0:16:0.01:-40:4:c::::Engine oil temperature
221411;0:16:0.0625:::c::::Volume fuel, desired
221412;0:16:0.0625:::c::::Mass fuel, desired
221440;0:16:0.0689476::12:c::::Boost
221445;0:16:0.00249935::12:c::::Exhaust back pressure
221505;0:16:0.0078125::16:c::200::Vehicle speed, high resolution
22160E;0:16::::c::::Cylinder 1 misfire count
22160F;0:16::::c::::Cylinder 2 misfire count
221610;0:16::::c::::Cylinder 3 misfire count
221611;0:16::::c::::Cylinder 4 misfire count
221612;0:16::::c::::Cylinder 5 misfire count
221613;0:16::::c::::Cylinder 6 misfire count
221614;0:16::::c::::Cylinder 7 misfire count
221615;0:16::::c::::Cylinder 8 misfire count
221616;0:16::::c::::Total misfire count
221639;0:16:0.009990507::12:c::::Fuel tank pressure
22163A;0:8:0.2711636::20:c::::Torque into torque converter
22163B;0:8:15.74803:::c::::Transmission gear ratio
221672;0:8:0.78125::1:c::::Fuel pump duty cycle
221674;0:16:0.06944444:-17.77778:4:c::::Transmission fluid temperature, variant 1
221685;0:16:0.1561111:-17.77778:4:c::::Cylinder head temperature, alternate
22168B;0:16:0.000008::10:c::0.1::Fuel injection impulse width
2216A8;0:16:0.5555556:-17.77778:4:c::::Intake air temperature 2
2216C1;0:16:0.003051851::1:c::::Fuel level
2216E1;0:16:0.01526::1:c::100::Wastegate control
2216E8;0:16:0.003052::1:c::100::Commanded generator duty
221E12;0:8::::cv:::82:Current gear;0:8::::cv:::88:Current gear, transmission module;0:8::::cv::::Current gear
221E13;0:16:0.25::17:c::::Actual turbine shaft speed
221E14;0:16:0.25::17:sc::::Actual torque converter slip
221E16;0:16:0.0002441406:::c::10::Axle gear ratio, measured
221E19;0:16:0.0002441444:::c::::Gear ratio, commanded
221E1A;0:16:2::9:sc::::Transmission pressure, commanded
221E1B;0:16:0.25::17:c::::Actual output shaft speed
221E1C;0:16:0.0625::4:scv:-500:500::Transmission oil temperature;0:16:0.0625::4:cv::255::Transmission oil temperature;0:16:0.0625::4:scv:-40:255::Transmission oil temperature
221E1F;0:8::::cv:::87:Gear, engaged;0:8::::cv:::82:Gear, engaged;0:8::::cv::6::Gear, engaged
221E23;0:8::::cv:::83:Gear, shift;0:8::::cv::::Shift gear;0:8::::cv:::86:Gear, shift
221E35;0:16:0.25::17:sc::::Desired torque converter slip
221E62;0:8:0.3921569::1:c::::All-wheel drive clutch diagnostic signal
221E63;0:8:0.3921569::1:c::::All-wheel drive clutch, commanded control signal
224194;0:16:0.1::6:c::::Distance to empty, calculated
224195;0:16:0.1::6:c::::Distance to empty, displayed
229800;0:16:0.0009765625::3:sc::5::A/C compressor pressure sensor voltage
229859;0:8:::1:c::100::Cabin PTC heater output control
22A211;0:16:0.1:::c::::4 wheel drive engaged;4:1:::7:::::Four-wheel drive engaged
22C974;0:16:0.001:8.192::c::::Diesel particulate filter soot level
22D113;0:16:0.05::2:c::::Alternator current output
22D137;0:8::::c::::DTC counter
22DD01;0:24:::6:cv::::Odometer;0:24:::6:cv::4294967::Odometer
22DD05;0:8::-40:4:c::::Exterior ambient temperature
22F403;0:8::::c::::Fuel system 1 status
22F404;0:8:0.3921569::1:c::::Engine load
22F405;0:8::-40:4:c::::Cylinder head temperature
22F406;0:8:0.78125:-100:1:c::::Fuel trim, short term
22F407;0:8:0.78125:-100:1:c::::Fuel trim, long term
22F40B;0:8:0.01000009::12:cv::2.482114::Manifold pressure;0:8:0.01000009::12:cv::::Manifold pressure
22F40C;0:16:0.25::17:c::::Engine speed
22F40D;0:8:::16:c::::Vehicle speed
22F40F;0:8::-40:4:c::::Intake temperature, alternate
22F41F;0:16:::10:c::::Engine run time
22F421;0:16:::6:c::::Distance with MIL
22F423;0:16:10::9:c::::Fuel rail gauge pressure
22F42C;0:8:::1:c::100::Exhaust gas recirculation
22F42F;0:8:0.3921569::1:cv::::Fuel level;0:8::::cv::::Fuel level, alternative
22F430;0:8::::c::::Warm-ups since DTC clear
22F431;0:16:::6:c::::Distance since DTC clear
22F434;0:16:0.000446787:::c::::Air/fuel ratio
22F43C;0:16:0.1:-40:4:c::::Catalyst temperature
22F442;0:16:0.001::3:c::::Battery voltage
22F443;0:16:0.3921569::1:c::::Engine load, actual
22F446;0:8::-40:4:c::::Ambient air temperature
22F45C;0:8::-40:4:cv::::Engine oil temperature, alternate;0:8::::cv::::Engine oil pressure
22F45E;0:16:0.05::14:cv::::Engine fuel rate;0:16:0.05::38:cv::::Engine fuel rate
22F462;0:8::-125:1:c::100::Actual engine percent torque
22F463;0:16:::20:c::::Engine reference torque
22F46B;0:16:0.1:-40:4:c::::Exhaust gas recirculation temperature
22F478;0:16:0.1:-40:4:c::::Exhaust gas temperature, bank 1
22F48B;0:16:0.1:::c::::Diesel particulate filter regeneration status
22F49D;0:16:0.02::36:c::::Engine fuel rate;16:16:0.02::36:c::::Vehicle fuel rate
22F4A6;0:32:0.1::6:c::::Vehicle odometer
22F817;32:32:0.1::6:c::::Total distance, lifetime
22FD18;0:8:12.15686::9:c::::Air conditioning pressure
22042C;0:16:0.08719441:-57.14286:1:::::Diesel particulate filter soot level percentage
220434;0:24:0.3862426::6:::::Distance since last complete regeneration
22064E;0:16:0.5::9:::::Low side fuel rail pressure
22092C;0:16:0.5555556:-17.77778:4:::::Transmission fluid temperature, variant 6
2209CD;0:16:0.1:::::::Injector control module cam and crank sync
2209CF;0:16:0.00390625::3:::::Injector control module logic power
2209D0;0:16:0.00390625::3:::::Injector control module main power
221101;7:1:::7:::::Air conditioning clutch command
221123;0:16:0.5555556:-17.77778:4:::::Intake air temperature 1
221141;0:16:0.000022::10:v::0.05::Injector impulse width;0:16:0.2:::v::::Fuel pump pulse width, bank 1
221142;0:16:0.2:::::::Fuel pump pulse width, bank 2
2211C0;0:8:34.4738::9:::::Torque converter line pressure
221313;0:8::-40:4:::::Engine oil temperature, variant 2
221410;0:16:0.008::22:::::Fuel pulse width
221434;0:8:0.390625::1:::::Injection pressure regulator duty cycle
221446;0:16:0.03930013::12:::::Injection control pressure
221624;0:16:0.5555556:-17.77778:4:::::Cylinder head temperature
22168C;0:16:0.0005386531::12:::::Fuel rail pressure
2216AD;0:8:0.01960784::3:::::Injection control pressure sensor voltage
2216E0;0:8::-40:4:::::Manifold air temperature
222028;0:16:0.01::9:s::::Brake booster pressure
22229F;0:8:5::4:::::Exhaust gas temperature, bank 1 sensor 3
224028;0:8:::1:::::Battery percentage, state of charge
225A7A;0:8::::::::Transmission gear, raw code
229DEA;0:8:0.3921569::1:::::Fuel level
22FD8A;0:16:0.009977908::6:::::Distance since last complete DPF regeneration
=7E1/7E9///
2211B3;0:8:0.5:::c::::Transmission gear
22163A;0:8:0.2711636::20:c::::Torque into torque converter, variant 2
221674;0:16:0.5555556:-17.77778:4:cv::::Transmission fluid temperature, variant 2;0:16:0.06944444:-17.77778:4:sv::::Transmission fluid temperature
22180F;0:8::::c::::Transmission fluid fluid quality
221E12;0:8::::cv:::88:Current gear, transmission module;0:8::::v::::Current gear
221E1C;0:16:0.0625::4:scv:-500:500::Transmission oil temperature;0:16:0.0625::4:v::::Transmission fluid temperature, variant 4;0:16:0.0625::4:v::255::Transmission oil temperature
221E1F;0:16:0.0625:::sc::::Gear
221E23;0:8::::c:::83:Shift gear
221E3F;0:16:::4:sc::::Transmission fluid temperature, variant 5
22DD01;0:24:::6:cv::::Transmission odometer;0:24:::4:v::::Transmission odometer
22490B;0:16:0.03051758::3:::::Traction battery voltage, transmission controller
22496A;0:16:::17:s::::Traction motor speed
22496F;0:16:::4:s::::Traction motor inverter temperature
224970;0:16:::4:s::::Traction motor winding temperature
224971;0:16:::4:s::::Generator inverter temperature
224972;0:16:100:160:4:v::::Generator coil temperature;0:16:::4:sv::::Generator winding temperature
224973;0:16:::17:s::::Generator speed
224983;0:8::-40:4:::::Motor electronics coolant temperature
=7E2/7EA///
22480B;0:16:0.02::2:sc::::High voltage current
22480D;0:16::::c::::High-voltage battery voltage, raw count
224842;0:16:::2:c::::High voltage charger current, requested
224844;0:8:2::3:c::::High voltage charger voltage, requested
22484A;0:16::::cv::::High voltage charger output voltage, raw count;0:16:0.01::3:cv::600::HV charger output voltage;0:16:0.01::3:cv::::Charger DC output voltage
22484D;0:8::::c::::High voltage charger status
22484E;0:16:0.005::32:cv::::HV charger input power available;0:16::::cv::::High voltage charger input power available, raw count
22484F;0:8::::c::::High voltage charger status
224850;0:16:0.01::2:c::::Charger DC output current
224851;0:8::::cv::::Charging station connection, raw count;0:8::::cv:::90:Charger type;0:8::::cv:::99:Charger type
22485E;0:16:0.01::3:c::300::HV AC charger input voltage
22485F;0:8:::2:c::100::HV AC charger input current
224860;0:8:0.5::43:cv::90::HV AC charger input frequency;0:8:0.5::43:cv:30:90::HV AC charger input frequency
224861;0:8:0.5::1:c::100::HV charger pilot duty cycle
224862;0:8::::c:::91:HV charger proximity status
224888;0:8::-40:4:c::::HV AC charger coupler temperature
224897;0:8::-40:4:c::::HV DC charger coupler temperature 1
22489E;0:8::::cv:::92:HV DC charger status;0:8::::v::::High voltage DC charger status
2248A0;0:8:0.02::3:c::::HV charger proximity voltage
2248A4;0:8::-40:4:c::::HV DC charger coupler temperature 3
2248A5;0:8:::1:cv::100::HV charger output reduction temperature;0:8:::1:v::::High voltage charger output reduction temperature
2248B6;0:8:0.1::3:cv::15::HV charger pilot voltage;0:8:0.1::3:v::::High voltage charger pilot voltage
2248B7;0:8::::c:::93:Charger digital mode
2248BC;0:16:0.05::2:cv::::HV battery maximum charge current;0:16::::v::::High voltage charger pilot voltage, raw count
2248C4;0:16:0.05::32:cv::500::HV charger maximum power;0:16:0.05::32:v::::HV charger maximum power;0:16:::32:v::::High voltage charger, maximum power
22D00C;0:8::-40:4:c::::High voltage DC charger coupler temperature
22D117;0:8::-40:4:c::::High voltage AC charger coupler temperature
22DD04;0:8::-40:4:c::::Interior temperature
22DD05;0:8::-40:4:c::::Exterior temperature
=7E4/7EC///
220117;0:8:::3:c::::Coolant pump b control speed, commanded
22011A;0:8:::3:c::::Coolant pump a control speed, commanded
2205A1;0:8:::1:c::100::Target/desired state of charge
220701;0:8:25::17:c::::Fan speed demanded
220702;0:8:25::17:c::::Fan speed indicated
224800;0:8::-50:4:c::::HV battery temperature
224801;0:16:0.002::1:c::100::HV battery charge
224803;0:16:0.001::3:c::::HV positive leakage voltage
224804;0:16:0.001::3:c::::HV negative leakage voltage
224805;0:16:0.01::3:cv::::Contactor voltage positive;0:16:0.02::3:cv::::Contactor voltage positive;0:16:0.1::3:cv::300::Contactor voltage positive
224806;0:16:0.01::3:cv::::Contactor voltage negative;0:16:0.1::3:cv::300::Contactor voltage negative;0:16:0.02::3:cv::::Contactor voltage negative
224807;0:16:0.01::3:c::::Contactor voltage total
224808;0:8::-50:4:c::::Temperature range, maximum;8:8::-50:4:c::::Temperature range, minimum;16:8::-50:4:c::::Temperature range;24:8::-50:4:c::::Temperature range average
224809;0:16:0.01::2:cv::300::HV battery current high range;0:16:0.01::2:cv::::Battery current, high range
22480A;0:16:0.02::2:sc::::HV battery current, low range
22480B;0:16:0.02::2:scv::::High voltage battery current;0:16:0.02::2:scv:-300:300::HV battery current, alternate
22480D;0:16:0.01::3:c::::HV battery voltage
224810;0:16:3.6::29:c::::HV battery age
224811;0:16:::19:cv::::High voltage leakage resistance bus positive;0:16::::cv::::High voltage leakage resistance bus positive, raw count
224812;0:16:::19:cv::::High voltage leakage resistance bus negative;0:16::::cv::::High voltage leakage resistance bus negative, raw count
224813;0:16:::19:cv::::Leakage resistance bus overall;0:16::::cv::::High voltage leakage resistance bus overall, raw count;0:16:25:::cv::::HV isolation resistance
224815;0:8:0.25::32:c::::Maximum discharge power limit
22483E;0:16:0.001::1:c::::State of charge spread across battery modules
22483F;0:16:0.001::3:c::::Voltage variation battery modules
224840;0:16:0.001::3:c::::Minimum battery module voltage
224841;0:16:0.001::3:cv::::Average battery module voltage;0:16:0.001::3:cv::50::HV battery average module voltage
224842;0:16:0.01::2:c::600::HV battery charge current requested
224844;0:8:2::3:c::500::HV battery charge voltage requested
224845;0:8:0.5::1:c::100::HV battery charge, displayed
224846;0:8::-50:4:c::::HV battery coolant inlet temperature
224848;0:16:0.002::31:cv::::HV battery energy;0:16:0.002::31:cv::35::HV battery energy remaining
224849;0:8::-50:4:c::::Lower pack coolant inlet temp;8:8::-50:4:c::::Lower pack coolant outlet temp
22484A;0:16:0.01::3:c::::Charger output voltage
22484D;0:8::::cv:::94:HV battery charging status;0:8::::cv:::100:Charging state
22484E;0:16:0.005::32:c::::Charger input power available
22484F;0:8::::c:::84:Charging state
224850;0:16:::2:cv::::High voltage charger output current measured;0:16:0.01::2:cv::600::HV charger output current measured
224851;0:8::::c::::EV supply equipment type detected
224852;0:8:::32:c::::Battery discharge power limit
22485C;0:16:0.1::5:c::::Battery capacity
22485D;0:16:10::5:c::::Battery pack lifetime charge out, throughput
224878;0:8::::c::::Charging inhibit - requested
22489E;0:8::::c::::DC charger status
2248AF;0:16:0.01::3:c::::DC charging system contactor voltage
2248F9;0:16:0.1::2:scv:-600:600::HV battery current;0:16:0.1::2:sv::::High-voltage battery current
2248FB;0:16:0.1::32:c::300::HV battery charge power limit
22490C;0:8:0.5::1:c::100::HV battery state of health
22DD04;0:8::-40:4:c::::Temperature inside car
22F45B;0:8:0.3921569::1:c::::Hybrid battery pack remaining charge
22000F;0:8::-39.88889:4:::::High voltage battery intake air temperature
224832;0:8:::4:::::Motor electronics coolant temperature
22490B;0:16:0.003051758::3:::::Traction battery voltage, alternate
22496A;0:16:0.1::17:::::Traction motor speed
224983;0:8::-39.88889:4:::::Motor electronic coolant temperature II
226182;0:16:0.008192:::::::Odometer
=7E5/7ED///
221E1C;0:16::::c::::Transmission oil temperature, raw count
=7E6/7EE///
221E12;0:8::::cv:::85:Gear commanded;0:8::::cv:::114:Gear commanded
221E1C;0:16:0.0625::4:sc:-300:300::Transmission temperature
221E23;0:8::::c:::89:Shift gear
221E2C;0:16:::17:sc:-6000:12000::Primary motor speed
22481C;0:16:0.1::20:sc:-200:200::Primary motor torque
22481D;0:16:0.1::3:sc:-400:400::Primary motor inverter voltage
22481F;0:16:::4:scv:-40:300::Primary motor coil temperature;0:16:::4:scv::::Motor coil temperature
224820;0:16:1.8::4:scv::::Generator coil temperature;0:16::::cv::::Generator coil temperature raw
224824;0:16:::4:sc:-40:300::Primary motor inverter temperature
2248DE;0:16:0.001::32:c::::Coolant heater power
2248DF;0:8::::c:::95:Coolant heater operation mode
2248E0;0:8::::c:::96:HV battery thermal operation mode
22DD05;0:8::-40:4:cv::::Outside temperature;0:8::-38.88889:4:cv::::Outside temperature
=7E7/7EF///
224819;0:16:0.1::20:sc::::Secondary motor torque, commanded
22481A;0:16:0.1::20:sc:-200:200::Secondary motor torque
22481E;0:16:::4:sc:-40:300::Secondary motor inverter temperature
224820;0:16:::4:sc:-40:300::Secondary motor coil temperature
224821;0:16:::17:sc:-6000:12000::Secondary motor speed
224823;0:16:0.1::3:sc:-400:400::Secondary motor inverter voltage"""
    const val GAC_0 = """=720/7A0///*
2211FF;0:8:0.01378952::12:c::::Tire channel 1 pressure;8:8::-50:4:c::::Tire channel 1 temperature;16:8:0.01378952::12:c::::Tire channel 2 pressure;24:8::-50:4:c::::Tire channel 2 temperature;32:8:0.01378952::12:c::::Tire channel 3 pressure;40:8::-50:4:c::::Tire channel 3 temperature;48:8:0.01378952::12:c::::Tire channel 4 pressure;56:8::-50:4:c::::Tire channel 4 temperature
=7E2/7EA///
221000;0:8:0.1::3:c::::Battery management system 12 V supply voltage
221101;0:8::::c::::Highest-voltage cell reported index
221103;0:8::::c::::Lowest-voltage cell reported index
221105;0:16:0.1::3:c::::Battery pack voltage, second reading
221106;0:16:0.1::3:c::::Sum of cell voltages
221114;0:8:::1:c::::Average cell charge
221115;0:8::::c::::Hottest battery sensor reported index
221116;0:8::::c::::Coolest battery sensor reported index
22111A;0:16:::1:c::100::Displayed battery state of charge
22111E;0:16:::1:c::100::Battery state of health
221136;0:8:0.1::3:c::::Charging plug CC2 detection voltage
22114D;0:24:0.1::31:c::::Lifetime battery energy charged
221150;0:8::-40:4:c::::Battery temperature slot 1;8:8::-40:4:c::::Battery temperature slot 2;16:8::-40:4:c::::Battery temperature slot 3;24:8::-40:4:c::::Battery temperature slot 4;32:8::-40:4:c::::Battery temperature slot 5;40:8::-40:4:c::::Battery temperature slot 6;48:8::-40:4:c::::Battery temperature slot 7;56:8::-40:4:c::::Battery temperature slot 8;64:8::-40:4:c::::Battery temperature slot 9;72:8::-40:4:c::::Battery temperature slot 10;80:8::-40:4:c::::Battery temperature slot 11;88:8::-40:4:c::::Battery temperature slot 12;96:8::-40:4:c::::Battery temperature slot 13;104:8::-40:4:c::::Battery temperature slot 14;112:8::-40:4:c::::Battery temperature slot 15;120:8::-40:4:c::::Battery temperature slot 16;128:8::-40:4:c::::Battery temperature slot 17;136:8::-40:4:c::::Battery temperature slot 18;144:8::-40:4:c::::Battery temperature slot 19;152:8::-40:4:c::::Battery temperature slot 20;160:8::-40:4:c::::Battery temperature slot 21;168:8::-40:4:c::::Battery temperature slot 22;176:8::-40:4:c::::Battery temperature slot 23;184:8::-40:4:c::::Battery temperature slot 24
221151;0:16::-5000:0:c::::Cell voltage slot 1;16:16::-5000:0:c::::Cell voltage slot 2;32:16::-5000:0:c::::Cell voltage slot 3;48:16::-5000:0:c::::Cell voltage slot 4;64:16::-5000:0:c::::Cell voltage slot 5;80:16::-5000:0:c::::Cell voltage slot 6;96:16::-5000:0:c::::Cell voltage slot 7;112:16::-5000:0:c::::Cell voltage slot 8;128:16::-5000:0:c::::Cell voltage slot 9;144:16::-5000:0:c::::Cell voltage slot 10;160:16::-5000:0:c::::Cell voltage slot 11;176:16::-5000:0:c::::Cell voltage slot 12;192:16::-5000:0:c::::Cell voltage slot 13;208:16::-5000:0:c::::Cell voltage slot 14;224:16::-5000:0:c::::Cell voltage slot 15;240:16::-5000:0:c::::Cell voltage slot 16;256:16::-5000:0:c::::Cell voltage slot 17;272:16::-5000:0:c::::Cell voltage slot 18;288:16::-5000:0:c::::Cell voltage slot 19;304:16::-5000:0:c::::Cell voltage slot 20;320:16::-5000:0:c::::Cell voltage slot 21;336:16::-5000:0:c::::Cell voltage slot 22;352:16::-5000:0:c::::Cell voltage slot 23;368:16::-5000:0:c::::Cell voltage slot 24;384:16::-5000:0:c::::Cell voltage slot 25;400:16::-5000:0:c::::Cell voltage slot 26;416:16::-5000:0:c::::Cell voltage slot 27;432:16::-5000:0:c::::Cell voltage slot 28;448:16::-5000:0:c::::Cell voltage slot 29;464:16::-5000:0:c::::Cell voltage slot 30;480:16::-5000:0:c::::Cell voltage slot 31;496:16::-5000:0:c::::Cell voltage slot 32;512:16::-5000:0:c::::Cell voltage slot 33;528:16::-5000:0:c::::Cell voltage slot 34;544:16::-5000:0:c::::Cell voltage slot 35;560:16::-5000:0:c::::Cell voltage slot 36;576:16::-5000:0:c::::Cell voltage slot 37;592:16::-5000:0:c::::Cell voltage slot 38;608:16::-5000:0:c::::Cell voltage slot 39;624:16::-5000:0:c::::Cell voltage slot 40;640:16::-5000:0:c::::Cell voltage slot 41;656:16::-5000:0:c::::Cell voltage slot 42;672:16::-5000:0:c::::Cell voltage slot 43;688:16::-5000:0:c::::Cell voltage slot 44;704:16::-5000:0:c::::Cell voltage slot 45;720:16::-5000:0:c::::Cell voltage slot 46;736:16::-5000:0:c::::Cell voltage slot 47;752:16::-5000:0:c::::Cell voltage slot 48;768:16::-5000:0:c::::Cell voltage slot 49;784:16::-5000:0:c::::Cell voltage slot 50;800:16::-5000:0:c::::Cell voltage slot 51;816:16::-5000:0:c::::Cell voltage slot 52;832:16::-5000:0:c::::Cell voltage slot 53;848:16::-5000:0:c::::Cell voltage slot 54;864:16::-5000:0:c::::Cell voltage slot 55;880:16::-5000:0:c::::Cell voltage slot 56;896:16::-5000:0:c::::Cell voltage slot 57;912:16::-5000:0:c::::Cell voltage slot 58;928:16::-5000:0:c::::Cell voltage slot 59;944:16::-5000:0:c::::Cell voltage slot 60;960:16::-5000:0:c::::Cell voltage slot 61;976:16::-5000:0:c::::Cell voltage slot 62;992:16::-5000:0:c::::Cell voltage slot 63;1008:16::-5000:0:c::::Cell voltage slot 64;1024:16::-5000:0:c::::Cell voltage slot 65;1040:16::-5000:0:c::::Cell voltage slot 66;1056:16::-5000:0:c::::Cell voltage slot 67;1072:16::-5000:0:c::::Cell voltage slot 68;1088:16::-5000:0:c::::Cell voltage slot 69;1104:16::-5000:0:c::::Cell voltage slot 70;1120:16::-5000:0:c::::Cell voltage slot 71;1136:16::-5000:0:c::::Cell voltage slot 72;1152:16::-5000:0:c::::Cell voltage slot 73;1168:16::-5000:0:c::::Cell voltage slot 74;1184:16::-5000:0:c::::Cell voltage slot 75;1200:16::-5000:0:c::::Cell voltage slot 76;1216:16::-5000:0:c::::Cell voltage slot 77;1232:16::-5000:0:c::::Cell voltage slot 78;1248:16::-5000:0:c::::Cell voltage slot 79;1264:16::-5000:0:c::::Cell voltage slot 80;1280:16::-5000:0:c::::Cell voltage slot 81;1296:16::-5000:0:c::::Cell voltage slot 82;1312:16::-5000:0:c::::Cell voltage slot 83;1328:16::-5000:0:c::::Cell voltage slot 84;1344:16::-5000:0:c::::Cell voltage slot 85;1360:16::-5000:0:c::::Cell voltage slot 86;1376:16::-5000:0:c::::Cell voltage slot 87;1392:16::-5000:0:c::::Cell voltage slot 88;1408:16::-5000:0:c::::Cell voltage slot 89;1424:16::-5000:0:c::::Cell voltage slot 90;1440:16::-5000:0:c::::Cell voltage slot 91;1456:16::-5000:0:c::::Cell voltage slot 92;1472:16::-5000:0:c::::Cell voltage slot 93;1488:16::-5000:0:c::::Cell voltage slot 94;1504:16::-5000:0:c::::Cell voltage slot 95;1520:16::-5000:0:c::::Cell voltage slot 96;1536:16::-5000:0:c::::Cell voltage slot 97;1552:16::-5000:0:c::::Cell voltage slot 98;1568:16::-5000:0:c::::Cell voltage slot 99;1584:16::-5000:0:c::::Cell voltage slot 100;1600:16::-5000:0:c::::Cell voltage slot 101;1616:16::-5000:0:c::::Cell voltage slot 102;1632:16::-5000:0:c::::Cell voltage slot 103;1648:16::-5000:0:c::::Cell voltage slot 104;1664:16::-5000:0:c::::Cell voltage slot 105;1680:16::-5000:0:c::::Cell voltage slot 106;1696:16::-5000:0:c::::Cell voltage slot 107;1712:16::-5000:0:c::::Cell voltage slot 108;1728:16::-5000:0:c::::Cell voltage slot 109;1744:16::-5000:0:c::::Cell voltage slot 110;1760:16::-5000:0:c::::Cell voltage slot 111;1776:16::-5000:0:c::::Cell voltage slot 112
221180;0:8::-40:4:c::::Battery controller temperature slot 1;8:8::-40:4:c::::Battery controller temperature slot 2;16:8::-40:4:c::::Battery controller temperature slot 3;24:8::-40:4:c::::Battery controller temperature slot 4;32:8::-40:4:c::::Battery controller temperature slot 5;40:8::-40:4:c::::Battery controller temperature slot 6;48:8::-40:4:c::::Battery controller temperature slot 7;56:8::-40:4:c::::Battery controller temperature slot 8;64:8::-40:4:c::::Battery controller temperature slot 9;72:8::-40:4:c::::Battery controller temperature slot 10;80:8::-40:4:c::::Battery controller temperature slot 11;88:8::-40:4:c::::Battery controller temperature slot 12;96:8::-40:4:c::::Battery controller temperature slot 13;104:8::-40:4:c::::Battery controller temperature slot 14;112:8::-40:4:c::::Battery controller temperature slot 15;120:8::-40:4:c::::Battery controller temperature slot 16
221181;0:8::-40:4:c::::Highest battery controller temperature
221182;0:8::-40:4:c::::Lowest battery controller temperature
221183;0:8::-40:4:c::::Average battery controller temperature
221184;0:8::::c::::Hottest battery controller reported index
221189;0:24:0.1::31:c::::Lifetime battery energy discharged
221401;0:16:0.1::3:c::::Battery pack voltage
22141E;0:16:::1:c::100::Battery state of charge, second reading
222020;0:16::-5000:0:c::::Highest cell voltage
222022;0:16::-5000:0:c::::Lowest cell voltage
222023;0:16::-5000:0:c::::Average cell voltage
222024;0:8::-40:4:c::::Highest battery temperature
222026;0:8::-40:4:c::::Lowest battery temperature
22117D;0:8::::::::Raw first byte of 7E2 22 117D
221400;0:8::::::::Raw first byte of 7E2 22 1400
221402;0:8::::::::Raw first byte of 7E2 22 1402
221404;0:8::::::::Raw first byte of 7E2 22 1404
=7E3/7EB///
221000;0:8:0.1::3:c::::Vehicle control unit 12 V supply voltage
221442;0:16:0.1::3:c::::Vehicle control unit battery pack voltage
22144D;0:16::-40:4:c::::Drive motor temperature 1
22144E;0:16::-40:4:c::::Drive motor temperature 2
22146B;0:8:0.5::1:c::100::Vehicle control unit battery state of charge
221477;0:16:0.005::16:c::::Wheel speed channel 1
221478;0:16:0.005::16:c::::Wheel speed channel 2
221479;0:16:0.005::16:c::::Wheel speed channel 3
22147A;0:16:0.005::16:c::::Wheel speed channel 4
222313;0:8::::::::Raw first byte of 7E3 22 2313
=7E4/7EC///
221000;0:8:0.1::3:c::::Motor controller 12 V supply voltage
221100;0:16:::3:c::::Inverter DC bus voltage
221104;0:8::-40:4:c::::Motor or inverter temperature, second reading"""
    const val HK_0 = """=730/738///
22F010;32:16:0.03125::16:lcv::::Front right wheel speed, high resolution;32:16:0.03125::16:cv::::Front right wheel speed, high resolution;32:16:0.03125::16:lcv::2032::Front right wheel speed, high resolution;48:16:0.03125::16:lcv::::Front left wheel speed, high resolution;48:16:0.03125::16:cv::::Front left wheel speed, high resolution;48:16:0.03125::16:lcv::2032::Front left wheel speed, high resolution;64:16:0.03125::16:lcv::::Rear right wheel speed, high resolution;64:16:0.03125::16:cv::::Rear right wheel speed, high resolution;64:16:0.03125::16:lcv::2032::Rear right wheel speed, high resolution;80:16:0.03125::16:lcv::::Rear left wheel speed, high resolution;80:16:0.03125::16:cv::::Rear left wheel speed, high resolution;80:16:0.03125::16:lcv::2032::Rear left wheel speed, high resolution;96:16:0.1::15:slcv::::Steering wheel angle;96:16:0.1::15:scv::::Steering wheel angle;112:16:0.0001274739:-4.177:26:lcv::::Lateral acceleration;112:16:0.0001274739:-4.177:26:cv::::Lateral acceleration;128:16:0.0001274739:-4.177:26:lcv::::Longitudinal acceleration;128:16:0.0001274739:-4.177:26:cv::::Longitudinal acceleration;144:8:0.005::15:c::::Yaw rate
=740/748///
2201A1;40:16:0.125::20:scv::::4WD calculated, commanded torque;40:16:0.125::20:v::::Computed command torque;56:16:0.1::1:scv::100::4WD pump PWM duty;56:16:0.1::1:v::::Motor PWM duty;72:16:0.1::1:scv::100::4WD clutch duty;72:16:0.01562::4:sv::::Coupling module circuit board temperature;88:16:0.0019531::1:cv::100::4WD max clutch stress;88:16:0.001953155::1:v::::Max clutch stress;104:16:0.001953::1:sc::::4WD clutch stress;112:16:0.0078125::2:scv::::4WD pump current;112:16:0.00781::2:sv::::Motor current;128:16:0.125::20:sc::::4WD clutch, actual torque;144:16:0.001953::12:scv::::4WD clutch, actual pressure;144:16:0.00195::12:sv::::Actual clutch pressure;184:16:0.125::15:sc::::4WD steering wheel angle;200:16:0.0625::20:sc::::4WD clutch torque;216:16:0.001953::12:sc::::4WD clutch pressure
2201A3;56:16:0.0039062::31:cv::::4WD calculated clutch power;56:16:0.000030518044:::scv::::4WD front axle ratio;56:16:0.00390631::31:v::::Computed clutch work;72:16:0.0009766::31:cv::::4WD calculated engine power;72:16:0.0009765774::31:v::::Computed motor work;112:16:0.5::12:slc::::4WD engine RPM;144:16:0.0625::17:sc::::4WD delta speed between front and rear axle
21C0;32:16:0.25::17:::::Engine RPM;48:8:::16:::::Vehicle speed;56:8:0.3921569::1:::::Relative accelerator pedal position;64:8:0.1::3:::::Supply voltage;72:8:0.1::3:::::System voltage;80:8:10::20:::::Commanded torque;88:8:::1:::::Clutch solenoid duty;96:8:::4:::::Heat;104:8:::16:::::Front right wheel speed;112:8:::16:::::Front left wheel speed;120:8:::16:::::Rear right wheel speed;128:8:::16:::::Rear left wheel speed;151:1:::7:::::Lock switch;160:8::-88:15:::::Steering wheel angle;175:1:::7:::::Malfunction indicator;176:8:0.25::12:::::Pressure sensor
=744/74C///
22E001;88:16:0.01::3:c::::Auxiliary battery voltage;140:1:::7:c::::DC charging state;141:1:::7:c::::AC charging state;152:16:0.1::3:c::::On-board charger, charging DC voltage;168:16:0.1::2:c::::On-board charger, charging DC current;184:16:0.1::2:c::::On-board charger, charging AC current;200:8:::3:c::::On-board charger, charging AC voltage;208:8:::2:c::::On-board charger, discharging DC current;216:8:::2:c::::On-board charger, discharging AC current;224:16:10:-50:30:c::::Estimated charging power
22E002;72:16:0.1::3:c::::Electric vehicle supply equipment, voltage, max;88:16:0.1::2:c::::Electric vehicle supply equipment, current, max;104:16:0.1::3:c::::Electric vehicle supply equipment, voltage, min;120:16:0.1::2:c::::Electric vehicle supply equipment, current, min;136:16:0.1::3:c::::Electric vehicle supply equipment, voltage;152:16:0.1::2:c::::Electric vehicle supply equipment, current;176:8::-50:2:c::::Electric vehicle supply equipment, regulation tolerance;184:16:0.01::31:c::::Electric vehicle supply equipment, power, delivered;200:16:10::30:c::::Electric vehicle supply equipment, power, max;216:8:::32:c::::Electric vehicle supply equipment, power, main
22E003;48:8:0.1::3:c::::Control pilot voltage;56:16:0.1::1:c::100::Control pilot duty cycle;88:16:0.001::3:c::::Proximity detection voltage;104:16:0.1::3:c::::High voltage battery, voltage;120:8:0.5::1:c::100::High voltage battery, state of charge;128:16:0.1::3:c::::Electric vehicle supply equipment, target voltage;144:16:0.1::2:c::::Electric vehicle supply equipment, target current;160:16:0.1::3:c::::High voltage battery, max voltage;176:16:0.1::2:c::::High voltage battery, max current;192:16:0.1::3:c::::High voltage battery, target voltage;208:16:0.1::2:c::::High voltage battery, target current;240:16::::c::::A/C charging counter;256:16::::c::::DC charging counter;272:16:::29:c::::A/C charging time;288:16:::29:c::::Cumulative DC charging time;304:16:0.01::2:c::::A/C charger current;320:16:0.01::2:c::::DC charger current capability;336:16:::21:c::::A/C charging time, after plug-in;352:16:::21:c::::DC charging time, after plug-in
22E004;37:1:::7:c::::Battery main relay status;38:1:::7:c::::Charging socket connected;42:1:::7:c::::400V relay status;43:1:::7:c::::400V relay on/off request;64:8::-50:4:c::::DC inlet temperature 1;72:8::-50:4:c::::DC inlet temperature 2;80:8::-50:4:c::::AC inlet temperature 1
=770/778///
22BC03;32:1:::25:c::::Trunk open?;32:8::::c::::Body status, raw;34:1:::25:c::::Front left door open?;35:1:::25:c::::Front right door open?;36:1:::25:cv::::Handbrake engaged?;36:1::::cv::::Rear right door locked?;37:1:::25:c::::Rear right door open?;38:1::::c::::Rear left door locked?;39:1:::25:c::::Rear left door open?;41:2::::c::::Ignition state;45:1:::25:c::::Passenger seatbelt latched?;46:1:::25:c::::Driver seatbelt latched?;47:1:::25:c::::Hood latched?;48:8::::c::::Low beams;62:1:::25:c::::Defogging?
22BC04;35:1:::25:c::::Reverse gear selected;36:1::::c::::Front left door locked?;37:1::::c::::Front right door locked?;52:1:::25:c::::Rear middle seatbelt latched?;53:1:::25:c::::Rear left seatbelt latched?;54:1:::25:c::::Rear right seatbelt latched?
22BC05;32:8::::c::::Hazard switch;48:8:::25:cv::2::Headlight switch;48:8:::25:cv::1::Headlight switch;48:8::::cv::::Headlight switch position
22BC06;32:8::::c::::Brake light
22BC07;40:8:::25:c::1::Defog light on;46:1:::7:c::::Rear defogger;47:1:::7:c::::Defog light;60:2::::c::::Turn signal state
22BC08;32:8:::25:::1::Left turn signal on?, raw >1;37:1:::7:c::::Right turn signal on?;38:1:::7:c::::Left turn signal on?
22BC09;48:2::::c::::Low beam state;48:8:0.08333333::25:c::1::Headlight high beam on;55:1:::7:c::::Headlight high beam;56:8:0.08333333::25:c::1::Headlight low beam on;58:2::::c::::Parking light state;62:2::::c::::High beam state;63:1:::7:c::::Headlight low beam
22BC10;32:4::::c::::Exterior lights state code
=794/79C///
2102;48:16:0.1::3:::::Charger input voltage, AC;136:8:0.3333333::1:::::Control pilot duty cycle;144:8:::4:s::::Charger temperature, channel 1;152:8:::4:s::::Charger temperature, channel 2;160:8:::4:s::::Charger temperature, channel 3
=7A0/7A8///
22B008;51:1:::7:c::::Brake switch
22B009;32:8::::c::::Parking sensor rear center left level;40:8::::c::::Parking sensor rear center right level
22B00C;34:1:::7:c::::Heated steering wheel;42:1:::7:c::::Heated steering wheel, alternate bit
22C00B;32:8:0.01378952::12:c::::Tire pressure front left;40:8::-50:4:cv::::Tire temperature front left;40:8::-50:4:cv::100::Tire temperature front left;40:8::-50:4:cv:-40:65::Front left tire temperature;48:8::::c:::105:Tire battery front left;56:8:::25:cv::1::Tire alert front left;56:8::::cv::::Tire sensor status front left;62:1:::25:c::::Front left tire reading invalid?;64:8:0.01378952::12:c::::Tire pressure front right;70:1:::25:c::::Front left tire reading invalid?;72:8:0.01378952::12:cv::::Tire pressure front right;72:8::-50:4:cv::::Tire temperature front right;80:8::-50:4:cv::::Tire temperature front right;80:8::-50:4:cv::100::Tire temperature front right;80:8::-50:4:cv:-40:65::Front right tire temperature;88:8::::cv:::105:Tire battery front right;88:8:::25:cv::1::Tire alert front right;94:1:::25:c::::Front right tire reading invalid?;96:8:0.01378952::12:cv::::Tire pressure rear right;96:8:::25:cv::1::Tire alert front right;96:8::::cv::::Tire sensor status front right;104:8::-50:4:c::::Tire temperature rear right;110:1:::25:c::::Front right tire reading invalid?;112:8:0.01378952::12:c::::Tire pressure rear left;120:8::-50:4:cv::::Tire temperature rear left;120:8::-50:4:cv::100::Tire temperature rear left;120:8:::25:cv::1::Tire alert rear right;126:1:::25:c::::Rear left tire reading invalid?;128:8:0.01378952::12:cv::::Tire pressure rear left;128:8::::cv:::105:Tire battery rear left;136:8::-50:4:cv::::Tire temperature rear left;136:8:::25:cv::1::Tire alert rear left;136:8::::cv::::Tire sensor status rear left;150:1:::25:c::::Rear left tire reading invalid?;152:8:0.01378952::12:cv::::Tire pressure rear right;152:8:::25:cv::1::Tire alert rear left;158:1:::25:c::::Rear right tire reading invalid?;160:8::-50:4:cv::::Tire temperature rear right;160:8::-50:4:cv::100::Tire temperature rear right;160:8::-50:4:cv:-40:65::Rear right tire temperature;168:8::::c:::105:Tire battery rear right;176:8:::25:cv::1::Tire alert rear right;176:8::::cv::::Tire sensor status rear right;190:1:::25:c::::Rear right tire reading invalid?
22C00C;272:24:0.1::6:c::::Sensor 1 odometer event 1;296:24:0.1::6:c::::Sensor 1 odometer event 2;320:24:0.1::6:c::::Sensor 1 odometer event 3
22C00D;272:24:0.1::6:c::::Sensor 2 odometer event 1;296:24:0.1::6:c::::Sensor 2 odometer event 2;320:24:0.1::6:c::::Sensor 2 odometer event 3
22C00E;272:24:0.1::6:c::::Sensor 3 odometer event 1;296:24:0.1::6:c::::Sensor 3 odometer event 2;320:24:0.1::6:c::::Sensor 3 odometer event 3
22C00F;272:24:0.1::6:c::::Sensor 4 odometer event 1;296:24:0.1::6:c::::Sensor 4 odometer event 2;320:24:0.1::6:c::::Sensor 4 odometer event 3
22B00E;35:1:::25:::::Charge port door open?
=7B3/7BB///
220100;40:8:0.5:-40:4:cv::80::Interior temperature;40:8:0.5:-40:4:cv::::Interior temperature, front;48:8:0.5:-40:4:cv::80::Exterior temperature;48:8:0.5:-40:4:cv::::Outdoor temperature;56:8:0.5:-40:4:c::::Evaporator temperature;200:8:::1:c::100::Humidity sensor for automatic defogger;216:8:0.5:-40:4:c::::Interior temperature, driver vent;224:8:0.5:-40:4:c::::Interior temperature, driver legs vent;232:8:::16:c::::Vehicle speed
220101;64:8:0.5:-40:4:c::::Interior temperature, passenger vent;72:8:0.5:-40:4:c::::Interior temperature, passenger legs vent
220102;32:8:0.5:-40:4:c::::Coolant temperature;96:8:0.5:-40:4:c::::Inverter temperature
=7C5/7CD///
2101;40:8:0.1::3:::::DC converter output voltage;48:8:::2:::::DC converter output current;56:8:2::3:::::DC converter input voltage;64:8::-100:4:::::DC converter temperature
=7C6/7CE///
22B002;32:8:0.5::14:c::::Fuel level, volume;40:8:0.078125::3:c::18::Cluster voltage;48:24:::6:c::::Odometer, metric;72:24:1.609344::6:c::::Odometer, imperial
=7D1/7D9///
2101;48:8:::16:c::::Vehicle speed;88:8:::16:cv::::Front left wheel speed;88:8:::16:scv::::Front left wheel speed;96:8:::16:cv::::Front right wheel speed;96:8:::16:scv::::Front right wheel speed;104:8:::16:cv::::Rear left wheel speed;104:8:::16:scv::::Rear left wheel speed;112:8:::16:cv::::Rear right wheel speed;112:8:::16:scv::::Rear right wheel speed;150:1:::25:c::::Wheel traction control switch;200:16:0.1::15:sc::::Steering wheel angle;256:16:0.01153403::1:sc::100::Brake pressure
220104;48:8:::16:c::::Vehicle speed, average;80:8:::16:c::::Front left wheel speed;88:8:::16:c::::Front left wheel speed;96:8:::16:c::::Front right wheel speed;104:8:::16:c::::Rear right wheel speed;112:8:::16:c::::Rear left wheel speed;150:1:::25:c::::Vehicle traction control switch, raw;200:16:0.1::15:sc::::Steering wheel angle;256:16:0.01153403::1:sc::100::Brake pressure
224000;48:8:::16:cv::::Front left wheel speed;48:8::-50:16:v::::Front left wheel speed;56:8:::16:cv::::Front right wheel speed;56:8::-50:16:v::::Front right wheel speed;64:8:::16:cv::::Rear left wheel speed;64:8::-50:16:v::::Rear left wheel speed;72:8:::16:cv::::Rear right wheel speed;72:8::-50:16:v::::Rear right wheel speed
22C101;88:8:::16:c::::Front left wheel speed;96:8:::16:c::::Front right wheel speed;104:8:::16:c::::Rear left wheel speed;112:8:::16:c::::Rear right wheel speed
22C104;64:32:::6:::::Tire pressure monitor latest deflation odometer;96:32:::6:::::Tire pressure monitor deflation odometer history 1;128:32:::6:::::Tire pressure monitor deflation odometer history 2;160:32:::6:::::Tire pressure monitor deflation odometer history 3;192:32:::6:::::Tire pressure monitor deflation odometer history 4;224:32:::6:::::Tire pressure monitor deflation odometer history 5;256:32:::6:::::Tire pressure monitor deflation odometer history 6;288:32:::6:::::Tire pressure monitor deflation odometer history 7;320:32:::6:::::Tire pressure monitor deflation odometer history 8;352:32:::6:::::Tire pressure monitor deflation odometer history 9;384:32:::6:::::Tire pressure monitor latest set odometer;416:32:::6:::::Tire pressure monitor set odometer history 1;448:32:::6:::::Tire pressure monitor set odometer history 2;480:32:::6:::::Tire pressure monitor set odometer history 3;512:32:::6:::::Tire pressure monitor set odometer history 4;544:32:::6:::::Tire pressure monitor set odometer history 5;576:32:::6:::::Tire pressure monitor set odometer history 6;608:32:::6:::::Tire pressure monitor set odometer history 7;640:32:::6:::::Tire pressure monitor set odometer history 8;672:32:::6:::::Tire pressure monitor set odometer history 9
=7D4/7DC///
2101;24:16:0.1::15:sc::::Steering angle;72:16:0.1::15:sc::::Steering wheel angle
220101;32:8:0.5::1:c::100::State of charge;40:16:0.01::32:c::::Available charge power;56:16:0.1::15:scv::::Wheel turn angle, absolute;56:16:0.01::32:cv::::Available discharge power;88:8:::2:sc::::Motor-driven power steering current;120:8:::4:sc:-40:80::Battery min temp;128:8:::4:sc:-40:80::Battery mod 1 temp;136:8:::4:sc:-40:80::Battery mod 2 temp;144:8:::4:sc:-40:80::Battery mod 3 temp;152:8:::4:sc:-40:80::Battery mod 4 temp
=7D6/7DE///
2106;0:8:0.01378952::12:c::::Front left tire pressure;0:16:0.1::9:::::Sensor 1 pressure;8:8::-50:4:c::::Front left tire temperature;16:16:::4:s::::Sensor 1 temperature;32:8:0.01378952::12:cv::::Front right tire pressure;32:8:0.0172369::12:v::::Front left tire pressure;40:8::-50:4:c::::Front right tire temperature;48:16:0.1::9:::::Sensor 2 pressure;64:8:0.01378952::12:c::::Rear left tire pressure;64:16:::4:s::::Sensor 2 temperature;72:8::-50:4:c::::Rear left tire temperature;96:8:0.01378952::12:cv::::Rear right tire pressure;96:8:0.0172369::12:v::::Front right tire pressure;96:16:0.1::9:::::Sensor 3 pressure;104:8::-50:4:c::::Rear right tire temperature;112:16:::4:s::::Sensor 3 temperature;144:16:0.1::9:::::Sensor 4 pressure;160:8:0.01378952::12:cv::::Sensor 3 pressure;160:8:0.0172369::12:v::::Rear left tire pressure;160:16:::4:s::::Sensor 4 temperature;168:8::-50:4:c::::Rear left tire temperature;224:8:0.01378952::12:cv::::Sensor 4 pressure;224:8:0.0172369::12:v::::Rear right tire pressure;232:8::-50:4:c::::Rear right tire temperature
=7E0/7D8///*
2101;56:16::::lc::::Misfire count #1;72:16::::lc::::Misfire count #2;88:16::::lc::::Misfire count #3;104:16::::lc::::Misfire count #4
2118;272:8::-48:4:::::Variable valve timing temperature
=7E0/7E8///
2100;88:8::::c::::Fuel cut;120:8::::c::::Idle control mode;170:1:::7:c::::Coolant fan low speed;171:1:::7:c::::Coolant fan high speed;200:8::::c::::Knock detected
2101;40:8:::3:cv::::Control module voltage;40:8::::cv::::Control module voltage, raw count;48:8:::3:cv::::Control module voltage after ignition;48:8::::cv::::Control module voltage after ignition, raw count;56:16:0.25::17:lcv::::Engine RPM;56:16::::lcv::::Misfire count #1;72:8:10::17:c::::Commanded engine idle RPM;72:16::::lc::::Misfire count #2;88:16::::lc::::Misfire count #3;104:16::::lc::::Misfire count #4;112:16:0.004882812::3:lc::::Manifold absolute pressure sensor voltage;128:16:0.00390625::9:lc::::Intake manifold absolute pressure;184:16:0.004882812::3:lc::::Coolant temperature sensor voltage;200:8:0.75:-48:4:c::::Engine coolant temperature;248:16:0.004882812::3:lc::::IAT sensor voltage;264:8:0.75:-48:4:c::::Intake air temperature;272:8:0.75:-48:4:c::::Engine oil temperature
2102;32:8:0.00521:-0.2:3:cv::1.12::Oxygen sensor 1 bank 1;32:8:0.00521:-0.2:3:cv::::Oxygen sensor 1 bank 1;48:8:0.00521:-0.2:3:cv::1.12::Oxygen sensor 2 bank 1;48:8:0.00521:-0.2:3:cv::::Oxygen sensor 2 bank 1;96:8:1.25::16:c::::Vehicle speed, v2;160:8:0.390625::1:c::::Commanded evaporative purge;176:16:0.8192::22:lc::::Fuel injection timing #1;192:16:0.8192::22:lc::::Fuel injection timing #2;208:16:0.8192::22:lc::::Fuel injection timing #3;224:16:0.8192::22:lc::::Fuel injection timing #4
2103;368:8:4.709804:99:4:c::::Exhaust gas temperature;392:32:0.001::6:c::::Odometer at last DPF regeneration;424:32:0.001::6:c::::Distance since last DPF regeneration;456:32:0.001::6:c::::Odometer
2104;109:1:::7:c::::Coolant fan high speed, 1.8;110:1:::7:c::::Coolant fan low speed, 1.8
2105;64:16:0.001525::1:lc::::Torque, actual
2106;207:1:::7:c::::Diesel particulate filter regeneration state;736:16:0.0625::2:slc::::Battery current, battery sensor;752:16:0.0004882887::3:lc::::Battery voltage, battery sensor;768:16:0.007812::4:slc::::Battery temperature, battery sensor;784:8:0.3921569::1:c::::Battery state of charge, battery sensor
2107;96:8:0.3921569::14:c::::Main injection volume;104:16:::14:c::::Pilot injection volume;128:16:::14:c::::Post injection volume;488:8:0.75::15:s::::Knock retard cylinder 1;496:8:0.75::15:s::::Knock retard cylinder 2;504:8:0.75::15:s::::Knock retard cylinder 3;512:8:0.75::15:s::::Knock retard cylinder 4;520:8:0.75::15:s::::Knock retard cylinder 5;528:8:0.75::15:s::::Knock retard cylinder 6;552:8:0.75::15:s::::Knock control adaptation value, cylinder 1;560:8:0.75::15:s::::Knock control adaptation value, cylinder 2;568:8:0.75::15:s::::Knock control adaptation value, cylinder 3;576:8:0.75::15:s::::Knock control adaptation value, cylinder 4;584:8:0.75::15:s::::Knock control adaptation value, cylinder 5;592:8:0.75::15:s::::Knock control adaptation value, cylinder 6;632:8:5:-50:4:::::Exhaust gas temperature
2108;128:16::::lc::::Emission relevant misfires total, cylinder 1;144:16::::lc::::Emission relevant misfires total, cylinder 2;160:16::::lc::::Emission relevant misfires total, cylinder 3;176:16::::lc::::Emission relevant misfires total, cylinder 4;192:16::::lc::::Emission relevant misfires total, cylinder 5;208:16::::lc::::Emission relevant misfires total, cylinder 6;256:16::::lc::::Catalyst damaging misfires total, cylinder 1;272:16::::lc::::Catalyst damaging misfires total, cylinder 2;288:16::::lc::::Catalyst damaging misfires total, cylinder 3;304:16::::lc::::Catalyst damaging misfires total, cylinder 4;320:16::::lc::::Catalyst damaging misfires total, cylinder 5;336:16::::lc::::Catalyst damaging misfires total, cylinder 6;384:16::::lc::::Emission relevant misfires total all cylinders;400:16::::lc::::Catalyst damaging misfires total all cylinders;536:8::::c::::Misfires current, cylinder 1;544:8::::c::::Misfires current, cylinder 2;552:8::::c::::Misfires current, cylinder 3;560:8::::c::::Misfires current, cylinder 4;568:8::::c::::Misfires current, cylinder 5;576:8::::c::::Misfires current, cylinder 6;584:8::::c::::Misfires current total
210A;160:8:0.75::15:c::::Knock retard cylinder 1, alternate;168:8:0.75::15:c::::Knock retard cylinder 2, alternate;176:8:0.75::15:c::::Knock retard cylinder 3, alternate;184:8:0.75::15:c::::Knock retard cylinder 4, alternate
210B;32:16:0.007629511::22:lc::::Direct injection time 1;48:16:0.007629511::22:lc::::Direct injection time 2;64:16:0.007629511::22:lc::::Direct injection time 3;80:16:0.007629511::22:lc::::Direct injection time 4;96:16:0.007629511::22:lc::::Direct injection time 5;112:16:0.007629511::22:lc::::Direct injection time 6
210D;48:16::::lc::::Emission-relevant misfires, cylinder #1;64:16::::lc::::Emission-relevant misfires, cylinder #2;80:16::::lc::::Emission-relevant misfires, cylinder #3;96:16::::lc::::Emission-relevant misfires, cylinder #4;176:16::::lc::::Misfires total counter, cylinder #1;192:16::::lc::::Misfires total counter, cylinder #2;208:16::::lc::::Misfires total counter, cylinder #3;224:16::::lc::::Misfires total counter, cylinder #4;432:16::::lc::::Misfires total counter, all cylinders
210E;80:16:6::21:lc::::Engine run time, total
2113;32:8:0.75::15:sc::::Timing advance #1;40:8:0.75::15:sc::::Timing advance #2;48:8:0.75::15:sc::::Timing advance #3;56:8:0.75::15:sc::::Timing advance #4;312:8:0.5::9:c::::Barometric pressure
2114;40:8:0.390625::1:c::::Commanded throttle actuator;48:16:0.02441406::1:slc::::Throttle position #1;64:16:0.02441406::1:slc::::Throttle position #2;80:16:0.001220703::3:lc::79::Throttle position sensor voltage #2;96:8:::1:c::100::Coolant;112:16:0.2::3:slcv::::Relative accelerator pedal position voltage;112:16::::lcv::::Relative accelerator pedal position voltage raw;112:16::::cv::::Relative accelerator pedal position voltage, raw;128:8:0.390625::1:c::::Relative accelerator pedal position;176:16:0.001526::1:c::::Requested torque;360:16:0.001220703::3:lc::79::Throttle position sensor voltage #1
2115;48:16:0.046875::1:slc::100::Short term fuel % trim, bank 1 idle;80:16:0.003051758:-100:1:lc::::Short term fuel % trim, bank 1
2116;96:8:0.75::15:c::::Knock retard cylinder #1;104:8:0.75::15:c::::Knock retard cylinder #2;112:8:0.75::15:c::::Knock retard cylinder #3;120:8:0.75::15:c::::Knock retard cylinder #4
2117;32:8:0.5::15:sc::::Intake camshaft position commanded;40:16:0.0078125::15:slc::::Intake camshaft position actual
2118;272:8::-48:4:c::::Variable valve timing temperature
2119;64:16:0.08291::13:lc::::Turbo boost pressure;104:8:0.75:-191.25:15:cv::::Ignition retard due to knock control 1;104:8:0.75::15:cv::::Ignition retard due to knock control 1;112:8:0.75:-191.25:15:cv::::Ignition retard due to knock control 2;112:8:0.75::15:cv::::Ignition retard due to knock control 2;120:8:0.75:-191.25:15:cv::::Ignition retard due to knock control 3;120:8:0.75::15:cv::::Ignition retard due to knock control 3;128:8:0.75:-191.25:15:cv::::Ignition retard due to knock control 4;128:8:0.75::15:cv::::Ignition retard due to knock control 4;168:8:0.75:-191.25:15:c::::Knock retard cylinder 1;176:8:0.75:-191.25:15:c::::Knock retard cylinder 2;184:8:0.75:-191.25:15:c::::Knock retard cylinder 3;192:8:0.75:-191.25:15:c::::Knock retard cylinder 4;384:16:0.000153::3:slc::::Adaptation value for lower stop of wastegate actuator;400:16:0.000153::3:slc::::Wastegate position voltage;416:16:0.003051851::1:slc::::Wastegate control PWM, wastegate actuator;432:16:0.006103702::1:slcv::::Wastegate position, wastegate actuator;432:16::::lcv::::Wastegate position, raw count;432:16::::slcv::::Wastegate position raw, wastegate actuator;448:16:0.006103702::1:slcv::::Wastegate position target, wastegate actuator;448:16::::lcv::::Wastegate position target, raw count;448:16::::slcv::::Wastegate position target raw, wastegate actuator;464:16:0.000153::3:lc::::Max adaptation value for lower mechanical stop of the boost pressure a;480:16:0.000153::3:lc::::Max adaptation value for lower mechanical stop of the boost pressure a;496:16:0.000153::3:lc::::Min adaptation value for lower mechanical stop of the boost pressure a;512:16:0.000153::3:lc::::Min adaptation value for lower mechanical stop of the boost pressure a
211B;0:16:0.5::13:c::::Diesel particulate filter differential pressure
211D;32:16::::lc::::Misfires, cylinder 1;48:16::::lc::::Misfires, cylinder 2;64:16::::lc::::Misfires, cylinder 3;80:16::::lc::::Misfires, cylinder 4;160:16::::lc::::Misfires harmful for catalyst cylinder 1;176:16::::lc::::Misfires harmful for catalyst cylinder 2;192:16::::lc::::Misfires harmful for catalyst cylinder 3;208:16::::lc::::Misfires harmful for catalyst cylinder 4
2120;72:8:0.375:60:15:c::155::Camshaft intake position, actual;80:8:-0.375:-40:15:c:-135:::Camshaft exhaust position, actual;104:8:0.375:60:15:c::155::Camshaft intake position, commanded;112:8:-0.375:-40:15:c:-135:::Camshaft exhaust position, commanded;144:8:0.3921569::1:c::::Intake cam oil control valve duty;160:8:0.3921569::1:c::::Exhaust cam oil control valve duty
2121;56:16:0.008291:::c::::Turbo boost pressure;392:16:0.000152588::3:c::::Waste gate voltage;408:16:0.00305176::1:c::::Waste gate duty;424:16:0.00610352::1:c::::Waste gate position;440:16:0.00610352::1:c::::Waste gate target
2122;32:8:0.75:-48:4:c::::Liquefied petroleum gas low side temperature;48:16:0.5::13:lc::::Liquefied petroleum gas pressure in fuel rail, average;88:8:0.3921569::1:c::::Liquefied petroleum gas electrical fuel pump PWM;104:8:0.3921569::1:c::::Butane in liquefied petroleum gas
2123;32:16:5.3067::13:lc::::Fuel pressure;48:16:5.3067::13:lc::::Fuel pressure set point;80:16:5.3067::13:slc::::Fuel pressure deviation;200:16:0.004::22:lc::::Cylinder 1 injection time, 2nd pulse;216:16:0.004::22:lc::::Cylinder 2 injection time, 2nd pulse;232:16:0.004::22:lc::::Cylinder 3 injection time, 2nd pulse;248:16:0.004::22:lc::::Cylinder 4 injection time, 2nd pulse;264:16:0.004::22:lc::::Cylinder 1 injection time, 1st pulse;280:16:0.004::22:lc::::Cylinder 2 injection time, 1st pulse;296:16:0.004::22:lc::::Cylinder 3 injection time, 1st pulse;312:16:0.004::22:lc::::Cylinder 4 injection time, 1st pulse
2127;48:16:0.1::2:sc::::Battery current, battery sensor;64:16:0.001:6:3:c::::Battery voltage, battery sensor;80:16:0.5:-40:4:c::::Battery temperature, battery sensor;96:8:::1:c::::Battery state of charge, battery sensor;104:8:::1:c::::Battery state of health, battery sensor;112:8:0.05::3:c::::Battery state of function, battery sensor;160:16:0.001525902::1:c::::Desired alternator voltage duty cycle, battery sensor
22E001;32:8:0.06811765::3:cv::::Battery voltage;32:8:0.06811765::3:cv:1:::Battery voltage;40:8:0.06811765::3:c::::Battery voltage after ignition;48:8:::1:cv::::12V battery state of charge;48:8::::cv::::12V battery state of charge raw;48:8:0.3921569::1:cv::::Battery state of charge;264:8:0.75:-48:4:cv::::Intake air temperature;264:8:0.7500188:-48:4:cv::::Intake air temperature;272:8:0.75:-48:4:cv::::Engine oil temperature;272:8:0.7500188:-48:4:cv::::Engine oil temperature
22E002;176:16:0.0008192021::22:lcv::53::Injection duration cylinder 1;176:16:0.0008192021::22:lcv::::Injection duration cylinder 1;176:16:0.0008192021::10:lcv::53::Injection duration cylinder 1;192:16:0.0008192021::22:lcv::53::Injection duration cylinder 2;192:16:0.0008192021::22:lcv::::Injection duration cylinder 2;192:16:0.0008192021::10:lcv::53::Injection duration cylinder 2;208:16:0.0008192021::22:lcv::53::Injection duration cylinder 3;208:16:0.0008192021::22:lcv::::Injection duration cylinder 3;208:16:0.0008192021::10:lcv::53::Injection duration cylinder 3;224:16:0.0008192021::22:lcv::53::Injection duration cylinder 4;224:16:0.0008192021::22:lcv::::Injection duration cylinder 4;224:16:0.0008192021::10:lcv::53::Injection duration cylinder 4;240:16:0.0008192021::22:lc::::Injection duration cylinder 5;256:16:0.0008192021::22:lc::::Injection duration cylinder 6
22E003;280:16:0.078::13:lc::::Boost pressure upstream;312:16:0.078::13:lc::::Boost pressure upstream, desired
22E004;0:8::::cv::100::Engine status byte;0:8::::cv::::Engine status byte;64:8::::c::::Fuel cut;72:8::::c::::Wide open throttle;168:8::::c::::Knock detected;320:8:::1:c::100::Aux battery state of charge;328:8:::1:c::100::Aux battery state of health
22E005;224:16:0.1::22:lc::::Gasoline direct injection time bank a, 1;240:16:0.1::22:lc::::Gasoline direct injection time bank a, 2;256:16:0.1::22:lc::::Gasoline direct injection time bank a, 3;272:16:0.1::22:lc::::Gasoline direct injection time bank a, 4;352:16:0.1::22:lc::::Gasoline direct injection time bank b, 1;368:16:0.1::22:lc::::Gasoline direct injection time bank b, 2;384:16:0.1::22:lc::::Gasoline direct injection time bank b, 3;400:16:0.1::22:lc::::Gasoline direct injection time bank b, 4
22E006;352:16:0.1::9:lc::::Fuel rail low pressure
22E007;112:16:0.1::14:lc::::Fuel level input;208:16:0.000030518044:::lc::::Injector correction factor 1;224:16:0.000030518044:::lc::::Injector correction factor 2;240:16:0.000030518044:::lc::::Injector correction factor 3;256:16:0.000030518044:::lc::::Injector correction factor 4
22E009;256:16:0.004882811::3:lc::::Gasoline particulate filter inlet temperature sensor raw voltage;272:16:0.004882811::3:lc::::Gasoline particulate filter outlet temperature sensor raw voltage;288:16:0.096::4:lc::::Exhaust gas temperature before gasoline particulate filter sensor 1;304:16:0.096::4:lc::::Exhaust gas temperature before gasoline particulate filter sensor 2;320:8::::c::::Gasoline particulate filter charge state;328:32:0.001::6:lc::::Odometer at last gasoline particulate filter regeneration;360:32:0.001::6:lc::::Distance since last gasoline particulate filter regeneration;392:32:0.001::6:lc::::Coverage driven length
22E00A;96:8:0.2::15:scv:-25:25::Knock retard, cylinder 1;96:8:0.2::15:scv::::Knock retard cylinder 1;104:8:0.2::15:scv:-25:25::Knock retard, cylinder 2;104:8:0.2::15:scv::::Knock retard cylinder 2;112:8:0.2::15:scv:-25:25::Knock retard, cylinder 3;112:8:0.2::15:scv::::Knock retard cylinder 3;120:8:0.2::15:scv:-25:25::Knock retard, cylinder 4;120:8:0.2::15:scv::::Knock retard cylinder 4;160:8:0.2::15:scv:-25:25::Knock learn, cylinder 1;160:8:0.2::15:scv::::Knock learn cylinder 1;168:8:0.2::15:scv:-25:25::Knock learn, cylinder 2;168:8:0.2::15:scv::::Knock learn cylinder 2;176:8:0.2::15:scv:-25:25::Knock learn, cylinder 3;176:8:0.2::15:scv::::Knock learn cylinder 3;184:8:0.2::15:scv:-25:25::Knock learn, cylinder 4;184:8:0.2::15:scv::::Knock learn cylinder 4
22E00D;48:16::::lcv::::Misfires, current, cylinder 1;48:16::::cv::::Misfires, current, cylinder 1;64:16::::lcv::::Misfires, current, cylinder 2;64:16::::cv::::Misfires, current, cylinder 2;80:16::::lcv::::Misfires, current, cylinder 3;80:16::::cv::::Misfires, current, cylinder 3;96:16::::lcv::::Misfires, current, cylinder 4;96:16::::cv::::Misfires, current, cylinder 4;176:16::::lcv::::Emission relevant misfires total, cylinder 1;176:16::::cv::::Emission relevant misfires total, cylinder 1;192:16::::lcv::::Emission relevant misfires total, cylinder 2;192:16::::cv::::Emission relevant misfires total, cylinder 2;208:16::::lcv::::Emission relevant misfires total, cylinder 3;208:16::::cv::::Emission relevant misfires total, cylinder 3;224:16::::lcv::::Emission relevant misfires total, cylinder 4;224:16::::cv::::Emission relevant misfires total, cylinder 4;304:16::::lcv::::Catalyst damaging misfires total, cylinder 1;304:16::::cv::::Catalyst damaging misfires total, cylinder 1;320:16::::lcv::::Catalyst damaging misfires total, cylinder 2;320:16::::cv::::Catalyst damaging misfires total, cylinder 2;336:16::::lcv::::Catalyst damaging misfires total, cylinder 3;336:16::::cv::::Catalyst damaging misfires total, cylinder 3;352:16::::lcv::::Catalyst damaging misfires total, cylinder 4;352:16::::cv::::Catalyst damaging misfires total, cylinder 4;432:16::::lcv::::Emission relevant misfires total all cylinders;432:16::::cv::::Emission relevant misfires total all cylinders;448:16::::lcv::::Catalyst damaging misfires total all cylinders;448:16::::cv::::Catalyst damaging misfires total all cylinders
22E00E;80:16:6::21:lc::::Engine running time total
22E010;208:8:0.04239::13:lc::::Mass air flow rate
22E011;304:8::-40:4:c::::Calculated oil temperature
22E013;48:16:0.04::13:slc::::Brake booster pressure
22E014;88:8:0.3921569::1:c::::Coolant fan PWM;88:16:0.001521::1:c::::Coolant fan PWM;112:8:13.79::9:cv::::Air conditioning pressure;112:8:13.80392::9:cv::::Air conditioning pressure;112:8:13.79::9:lcv::::Air conditioning pressure;132:1:::7:c::::Overheat protection, active
22E019;168:8:0.75:-191.25:15:c::::Knock retard cylinder 1, alternate;176:8:0.75:-191.25:15:c::::Knock retard cylinder 2, alternate;184:8:0.75:-191.25:15:c::::Knock retard cylinder 3, alternate;192:8:0.75:-191.25:15:c::::Knock retard cylinder 4, alternate
22E01D;32:16::::lc::::Misfires, cylinder 1;48:16::::lc::::Misfires, cylinder 2;64:16::::lc::::Misfires, cylinder 3;80:16::::lc::::Misfires, cylinder 4;160:16::::lc::::Misfires harmful for catalyst, cylinder 1;176:16::::lc::::Misfires harmful for catalyst, cylinder 2;192:16::::lc::::Misfires harmful for catalyst, cylinder 3;208:16::::lc::::Misfires harmful for catalyst, cylinder 4
22E020;72:16:0.0078125::15:slc::::Intake camshaft position;88:16:0.0078125::15:slc::::Exhaust camshaft position
22E021;56:16:0.008291::9:cv::::Turbo boost pressure;56:16:0.000082913868:-0.8273712:12:cv:-0.689476:::Turbo boost gauge pressure;64:16:0.000082913868:-0.8273712:12:lc:-0.689476:::Turbo boost pressure (gauge);384:16:0.0001525902::3:lcv::::Waste gate voltage;384:16:0.000152588::3:lcv::::Waste gate voltage;392:16:0.000152588::3:cv::::Waste gate voltage;392:16:0.0001525902::3:cv::::Waste gate voltage;400:16:0.003051804::1:lcv::::Waste gate duty;400:16:0.00305176::1:lcv::::Waste gate duty;408:16:0.00305176::1:cv::::Waste gate duty;408:16:0.003051804::1:cv::::Waste gate duty;424:16:0.00610352::1:scv::::Waste gate position;424:16:0.006103609::1:scv::::Waste gate position;424:16:0.00610352::1:cv::::Waste gate position;432:16:0.006103609::1:slcv::::Waste gate position;432:16:0.00610352::1:slcv::::Waste gate position;440:16:0.00610352::1:scv::::Waste gate set point;440:16:0.006103609::1:scv::100::Waste gate set point;440:16:0.00610352::1:cv::::Waste gate set point;448:16:0.006103609::1:slcv::::Waste gate setpoint;448:16:0.00610352::1:slcv::::Waste gate set point
22E023;32:16:5.3067::13:lcv::::Fuel pressure, actual;32:16:0.0061::13:lcv::::Fuel pressure;32:16::::lcv::::Emission relevant misfires total, cylinder 1;48:16:5.3067::13:lcv::::Fuel pressure, set point;48:16:0.0061::13:lcv::::Fuel pressure target;48:16::::lcv::::Emission relevant misfires total, cylinder 2;64:16::::lc::::Emission relevant misfires total, cylinder 3;80:16:5.3066::13:slcv::::Fuel pressure set point deviation;80:16::::lcv::::Emission relevant misfires total, cylinder 4;96:16::::lc::::Emission relevant misfires total, cylinder 5;112:16::::lc::::Emission relevant misfires total, cylinder 6;160:16::::lc::::Catalyst damaging misfires total, cylinder 1;176:16::::lc::::Catalyst damaging misfires total, cylinder 2;192:16::::lc::::Catalyst damaging misfires total, cylinder 3;200:16:0.004::22:lc::::Injection impulse 1, cylinder 1;208:16::::lc::::Catalyst damaging misfires total, cylinder 4;216:16:0.004::22:lc::::Injection impulse 1, cylinder 2;224:16::::lc::::Catalyst damaging misfires total, cylinder 5;232:16:0.004::22:lc::::Injection impulse 1, cylinder 3;240:16::::lc::::Catalyst damaging misfires total, cylinder 6;248:16:0.004::22:lc::::Injection impulse 1, cylinder 4;264:16:0.004::22:lc::::Injection impulse 2, cylinder 1;280:16:0.004::22:lc::::Injection impulse 2, cylinder 2;296:16:0.004::22:lc::::Injection impulse 2, cylinder 3;312:16:0.004::22:lc::::Injection impulse 2, cylinder 4;328:16:0.04::22:lc::::Injection impulse 3, cylinder 1;344:16:0.04::22:lc::::Injection impulse 3, cylinder 2;360:16:0.04::22:lcv::::Injection impulse 3, cylinder 3;360:16:0.004::22:lcv::::Direct injection time 2nd pulse, cylinder 5;376:16:0.04::22:lcv::::Injection impulse 3, cylinder 4;376:16:0.004::22:lcv::::Direct injection time 2nd pulse, cylinder 6;392:16:0.004::22:lc::::Direct injection time 1st pulse, cylinder 5;408:16:0.004::22:lc::::Direct injection time 1st pulse, cylinder 6;416:8:0.08478::13:c::::Cycle fuel consumption
22E0F1;144:8:0.75:-48:4:c::::Engine oil temperature;240:8:7.8449::13:c::::Exhaust gas volume flow;248:8:4.31373:-100:13:cv::::Diesel particulate filter differential pressure;248:8::::cv::::Engine read E0F1, byte 31, raw;248:8:4.3137:-100:13:cv::::Diesel particulate filter differential pressure
22E0F2;432:16::::c::::Diesel particulate filter successful regeneration count;496:16:::13:scv::::Boost pressure;496:16::::cv::::Engine read E0F2, byte 62, raw
22ED01;40:8:9803.922::13:::::Fuel pressure;55:1:0.3921569::7:c::::Rail pressure control valve;101:1:::7:c::::Air conditioning relay;136:8:0.39216::1:::::Glow relay duty;176:8:0.3921569::1:c::::Engine coolant fan low speed;184:8::::c::::Engine coolant fan high speed, on/off;200:8:13.72549::13:::::Boost pressure;208:8:0.3921569::1:::::Boost regulator duty;216:8:0.7843:-50:4:cv::::Fuel temperature;216:8:0.784:-50:4:v::::Fuel temperature;216:8:0.78431:-50:4:v::::Fuel temperature;240:8:2.3529::20:c::::Engine, actual torque
22ED02;184:8::-4:4:cv::::Engine oil temperature;184:8::-4:4:cv::215::Engine oil temperature;184:8::-40:4:v::::Engine oil temperature;192:8:0.42969:18:11:::127::Engine oil level - last average value
22ED03;40:8:1.28235::14:::::Fuel consumption;256:8:7843.14::14:::::Exhaust gas flow in the particulate filter;272:8:4.71:99:4:::::Exhaust gas temperature at catalyst;288:8:4.31373::13:cv::::Diesel particulate filter differential pressure;288:8:128.498::13:v::::NOx trap outlet pressure;288:8:4.31373:100:13:v::::Diesel particulate filter differential pressure;296:8:4.7098:99:4:cv::::Exhaust temperature 1, upstream of oxidation catalyst;296:8:::1:v::100::Diesel particulate filter load, from model;296:8:4.71:99:4:v::::Exhaust temperature sensor 1 value, upstream of the oxidation catalyst;304:8:4.7098:99:4:cv::::Exhaust temperature 2, upstream of DPF;304:8:4.71:99:4:v::::Exhaust temperature sensor 2 value, upstream of the oxidation catalyst;304:32:0.001::6:::::Odometer at last DPF regen;320:8::::c::::Regeneration demand counter by soot load;328:32:0.001::6:c::::Diesel particulate filter odometer at last regeneration;336:32:0.001::6:::::Distance since last DPF regen;360:32:0.001::6:cv::50000::Distance since last DPF regeneration;360:32:0.001::6:v::::Diesel particulate filter distance since last regeneration;368:32:0.001::6:::::Odometer;392:32:0.001::6:c::::Odometer;407:1:::7:::::Diesel particulate filter regen success state;424:8::::c::1::Successful regeneration state;431:1:::7:::::Diesel particulate filter regeneration state;432:8:1.2549::14:cv::::Fuel consumption since last DPF regeneration;432:8::::v::::Diesel particulate filter regen demand counter;440:8::::c::::Diesel particulate filter regeneration count
22ED04;240:8:0.2509804::26:c::::Actual acceleration
22ED05;176:8::::c::::Gear;240:8:2.352941::20:c::::Crankshaft torque
22ED06;120:8:0.3921569::1:c::::Requested torque limitation from traction control;200:8::::::::Diesel particulate filter regen, completed state
22ED07;152:8:0.7843:-50:4:c::::Engine oil temperature
22ED08;48:16:0.003662::2:sl::::12V battery current;64:16:0.001:6:3:lc::::12V battery voltage;80:8:0.75:-48:4:c::::12V battery temperature;88:8:::1:::::12V battery state of charge;96:8:::1:::::12V battery state of health;104:8:0.05::3:::::12V battery state of function
22ED13;71:1:0.3921569::7:c::::Oil pump PWM
22ED1D;32:16:0.00390631::13:lc::::Diesel particulate filter soot
22ED27;36:1:::7:::::Gear in neutral position;48:8:0.1::2:c::::Battery current, battery sensor;56:8:0.05:6:3:c::::Battery voltage, battery sensor;64:8:0.5:-40:4:c::::Battery temperature, battery sensor;72:8:::1:cv::100::Battery state of charge, battery sensor;72:8:::1:v::::Battery state of charge, battery sensor;80:8:::1:cv::100::Battery state of health, battery sensor;80:8:::1:v::::Battery state of health, battery sensor;88:8:0.05::3:c::::Battery state of function, battery sensor;128:16:0.039:-1200:13:::::Brake booster vacuum pressure;160:8:::5:c::::Battery capacity, battery sensor;178:1:::7:c::::Response error from battery sensor flag, battery sensor;179:1:::7:c::::Battery sensor invalid condition flag, battery sensor;180:1:::7:cv::::Battery quiescent current flag, battery sensor;180:1:::7:sv::::Battery quiescent current flag, battery sensor;181:1:::7:c::::Battery is in use to crank the engine flag, battery sensor;182:1:::7:c::::Battery health aging flag, battery sensor;183:1:::7:c::::Battery charge flag, battery sensor;256:16:0.1::2:sc::::Battery current;272:16:0.001:6:3:c::::Battery voltage;288:16:0.5::4:cv::::Battery temperature;288:16:0.5:-40:4:v::::Battery temperature
22ED29;0:16:0.15259::13:c::::Total sulfur mass
211A;32:16:0.1::2:sl::::Battery current, battery sensor;48:16:0.001:6:3:l::::Battery voltage, battery sensor;64:8:0.5:-40:4:::::Battery temperature, battery sensor;80:8:::1:::::Battery state of charge;88:8:::1:::::Battery state of health, battery sensor;96:8:0.05::3:::::Battery state of function, battery sensor
21A0;64:16:0.25::17:::::Turbine speed;80:16:0.25::17:::::Output speed;104:16:0.25:-512:17:::::Torque converter slip;264:8::-40:4:::::Transmission fluid temperature
2221A0;16:8::-40:4:::123.8889::Transmission fluid temperature
22ED94;56:8:0.3882353::18:v::::Diesel particulate filter soot mass;56:8:0.3882353::13:v::::Diesel particulate filter soot mass
=7E1/7E9///
21A0;32:16:0.25::17:cv::::Engine RPM;32:16:0.25::17:lcv::::Engine RPM;48:8:::16:c::::Vehicle speed;56:8:0.3921569::1:c::::Relative accelerator pedal position;64:8:0.3921569::1:c::::Relative accelerator pedal position;64:16:0.25::17:c::::Turbine speed;72:16:0.25::17:cv::::Turbine speed;72:16:0.25::17:lcv::::Turbine speed;80:16:0.25::17:c::::Output speed;88:16:0.25::17:cv::::Output speed;88:16:0.25::17:lcv::::Output speed;104:8::-40:4:c::::Automatic transmission fluid temperature;128:16:0.25:-512:17:cv::::Torque converter slip;128:16:0.25:-512:17:lcv::::Torque converter slip;152:8::::c:::102:Current gear;168:8::::c::::Current gear;176:8::::c::::Commanded gear;192:8::::c::::Brake pedal
21A1;32:8::::c::::Current gear
2201A0;32:16:0.25::17:c::::Engine RPM;48:8:::16:c::::Vehicle speed;64:8:0.3921569::1:c::::Relative accelerator pedal position;72:16:0.25::17:c::::Turbine speed;88:16:0.25::17:cv::::Output speed;88:16:0.25::17:scv::::Output speed;104:8::-40:4:c::::Automatic transmission fluid temperature;128:16:0.25:-512:17:c::::Torque converter slip;160:8::::cv:::103:Gear selector;160:8::::cv::::Gear selector;168:8::::c::::Current gear;176:8::::c::::Commanded gear;192:8::::c::::Brake pedal
2201A4;188:4::::cv:::104:Current gear;188:4::::cv::::Current gear;196:4::::c::::Next gear;216:8::::c::15::Current gear;232:16:2:-40:4:c::300::Clutch #1 temperature;248:16:2:-40:4:c::300::Clutch #2 temperature
2201A5;32:8::::c::::Dual-clutch transmission odd shaft, gear engaged;40:8::::c::::Dual-clutch transmission even shaft, gear engaged;48:8::-40:4:c::::Dual-clutch transmission fluid temperature 1;56:8::-40:4:c::::Dual-clutch transmission fluid temperature 2;192:16:0.001953::12:c::127::Dual-clutch transmission clutch 1, pressure sensor a;208:16:0.001953::12:c::127::Dual-clutch transmission clutch 2, pressure sensor b;224:16:0.001953::12:c::127::Dual-clutch transmission line pressure, sensor c
21A4;32:16:0.25::17:::::Dual-clutch transmission engine RPM;48:8:::16:::::Dual-clutch transmission vehicle speed;56:8:0.3921569::1:::::Dual-clutch transmission throttle position;64:8:0.3921569::1:::::Dual-clutch transmission absolute pedal position d;72:16:0.5:-16384:17:::::Dual-clutch transmission input shaft 1;88:16:0.5:-16384:17:::::Dual-clutch transmission input shaft 2;112:16:0.001:::::::Dual-clutch transmission gear ratio;128:16:0.25:-512:17:::::Dual-clutch transmission clutch 1 slip;144:8:0.07352941::3:::::Dual-clutch transmission control module voltage;152:8:0.3921569::4:::::Dual-clutch transmission clutch 1 temperature;224:16:0.25:-512:17:::::Dual-clutch transmission clutch 2 slip
=7E2/7EA///
2101;44:1:::7:cv::::Gear position D;44:1:::37:v::::Drive selected;44:4::::c:::106:Gear selector;45:1:::7:cv::::Gear position N;45:1:::37:v::::Neutral selected;46:1:::7:cv::::Gear position R;46:1:::37:v::::Reverse selected;47:1:::7:cv::::Gear position P;47:1:::37:v::::Park selected;54:1:::7:c::::Brakes applied;55:1:::7:c::::Brake lamp status;96:8:0.5::1:cv::::Accelerator pedal depth;96:8:0.5::1:v::100::Accelerator pedal position;104:16:0.01609344::16:slcv:-289.6819:289.6819::Vehicle speed;104:16:0.01::16:sv::::Vehicle speed
2102;128:16:0.01::2:c::::AUX amps LDC;152:16:0.001::3:slc::::Auxiliary battery voltage, vehicle control unit;168:16:0.001::2:slcv::::Auxiliary battery current;168:16:::2:cv::::Auxiliary battery current;184:8:::1:c::::Auxiliary battery state of charge
22E003;288:16:0.0009765774::12:lc::::Clutch fluid pressure;328:16:0.0002441444::12:lc::::Engine clutch pressure command
22E004;64:16:0.001953125::1:lc::100::Accelerator pedal position;80:16:0.015625::16:slc::::Vehicle speed, high resolution;96:16:0.0004883::3:lc::::Auxiliary battery voltage;116:4::::c:::107:Gear selector;152:8:::1:cv::100::12v battery charge;152:8:0.1::3:cv::::12V battery voltage
22E005;32:16:0.0078125::11:lc::::Disconnector stroke position;48:16:0.0078125::11:lc::::Disconnector meet point;64:16:0.0078125::11:lc::::Disconnector end point;80:8:::22:c::::Disconnector disengage last time;96:8:2::2:sc::::Disconnector actuator motor current;104:16:0.0078125::1:slc::100::Disconnector inverter PWM duty;120:16::::slc::::Disconnector zero count offset
2100;57:1:::7:::::Charge timer off;58:1:::7:::::Economy mode off;59:1:::7:::::Selector flag, B;60:1:::7:::::Selector flag, D;61:1:::7:::::Selector flag, N;62:1:::7:::::Selector flag, R;63:1:::7:::::Selector flag, P;78:1:::7:::::Brake pedal released;79:1:::7:::::Brake light flag;107:1:::7:::::Ignition flag;108:1:::7:::::Radiator fan flag;109:1:::7:::::Coolant pump flag
=7E3/7EB///
2102;32:16:::17:slcv::::Drive motor speed, vehicle control unit;32:16:::17:cv::::Drive motor speed, vehicle control unit;112:8:::4:sc::::Inverter temperature;120:8:::4:sc::::Motor temperature
220102;88:8:::4:sc::::Motor temperature;96:8:::4:sc::::Inverter temperature
22E001;112:16:0.001::3:lc::::Ignition voltage;120:16:0.001::3:lc::::Ignition voltage;128:16:::17:slcv::::Motor RPM;128:16:0.001::3:lcv::::Ignition voltage;136:16:::17:slc::::Motor RPM;144:16:0.1::20:slc::::Nominal torque value;152:16:0.1::20:slc::::Nominal torque value;160:16:0.1::20:slc::::Motor actual torque;168:16:0.1::20:slc::::Motor actual torque;176:16:0.1::2:lc::::Motor phase current;184:16:0.1::2:lc::::Motor phase current;192:16:0.01::4:slc::::Motor temperature;200:16:0.01::4:slc::::Motor temperature;208:16:0.01::4:slc::::Inverter temperature;216:16:0.01::4:slcv::::Inverter temperature;216:16::::lcv::::Inverter temperature, raw bytes;224:8::::c::::Inverter temperature raw;448:16:0.01::4:slc::::Heat sink temperature;456:16:0.01::4:slc::::Heat sink temperature
22E002;32:16:::17:slc::::Actual drive motor speed;48:16:0.1::20:slc::::Drive motor torque reference;64:16:0.1::20:slc::::Drive motor torque, actual;96:16:0.01::4:slc::::Drive motor temperature;344:16:0.1::4:slcv::::Heat sink temperature;344:16::::lcv::::Heat sink temperature sensor count
22E003;96:16:0.01::4:slcv::::Hybrid starter generator temperature;96:16::::lcv::::Hybrid starter generator temperature, raw bytes;112:16:0.01::4:slcv::::Generator controller temperature;112:16::::lcv::::Generator controller temperature, raw bytes
22E009;56:8:0.1::2:c::::Electric water pump, current DC;64:8:0.1::3:c::::Electric water pump, voltage DC;88:8:24::17:c::::Electric water pump, commanded rotation speed;96:8:24::17:c::::Electric water pump, actual rotation speed;112:8:20::17:c::::Electric oil pump, actual speed;152:8:20::17:c::::Electric oil pump, commanded speed;176:8:::2:c::::Electric oil pump, current DC;184:8:::2:c::::Electric oil pump, current IQ
22E100;48:16:0.001::3:cv::::Low voltage converter output voltage;48:16::::cv::::Low voltage converter output voltage, raw bytes;64:16:0.01::2:cv::::Low voltage converter output current;64:16::::cv::::Low voltage converter output current, raw bytes;80:16:0.1::3:cv::::Low voltage converter input voltage;80:16::::cv::::Low voltage converter input voltage, raw bytes;112:16:0.01:-327:2:cv::::Aux battery current;112:16::::cv::::Aux battery current, raw bytes;128:8:::1:cv::::Aux battery state of charge;128:8::::cv::::Aux battery state of charge, raw byte;152:16:0.5:-40:4:cv::::Aux battery temperature;152:16::::cv::::Aux battery temperature, raw bytes
=7E4/7EC///
2101;32:8:0.5::1:cv::::State of charge BMS;32:8:0.5::1:v::100.5::Battery state of charge;40:16:0.01::32:c::::Available charge power;56:16:0.01::32:c::::Available discharge power;72:1:::7:c::::Hv_charging;73:1:::7:c::::Rapid charge port;74:1:::7:c::::Normal charge port;79:1:::7:cv::::Battery management main relay;79:1::::v::::Main relay flag;80:16:0.1::2:sc::::Battery current;96:16:0.1::3:c::::Battery DC voltage;112:8:::4:sc::::Battery max temperature;120:8:::4:sc::::Battery min temperature;128:8:::4:sc::::Battery module 01 temperature;136:8:::4:sc::::Battery module 02 temperature;144:8:::4:scv::::Battery module 03 temperature;144:8::::cv::::Niro_battery unknown 03 raw;152:8:::4:scv::::Battery module 04 temperature;152:8::::cv::::Battery read 21 01 byte 19, raw;160:8:::4:scv::::Battery module 05 temperature;160:8::::cv::::Niro_battery unknown 05 raw;176:8:::4:sc::::Battery inlet temperature;184:8:0.02::3:c::::Maximum cell voltage;192:8::::c::::Maximum cell voltage no.;200:8:0.02::3:c::::Minimum cell voltage;208:8::::c::::Minimum cell voltage no.;216:8::::c::::Battery fan status;224:8:::43:c::::Battery fan feedback;232:8:0.1::3:c::::Auxiliary battery voltage;240:32:0.1::5:c::::Cumulative charge current;272:32:0.1::5:c::::Cumulative discharge current;304:32:0.1::31:c::::Cumulative energy charged;336:32:0.1::31:c::::Cumulative energy discharged;368:32:0.0002777778::13:cv::::Operating time;368:32:0.0002777778::29:cv::::Battery controller operating time;405:1:::7:cv::::Battery management ignition;405:1::::v::::Ignition flag;408:16:::3:c::::Inverter capacitor voltage;424:16:::17:sc::::Drive motor speed 1;440:16:::17:scv::::Drive motor speed 2;440:16:::17:cv::::Niro_rpm unknown;456:16:::19:c::::Isolation resistance
2102;32:8:0.02::3:c::::Niro_cell voltage 01;40:8:0.02::3:c::::Niro_cell voltage 02;48:8:0.02::3:c::::Niro_cell voltage 03;56:8:0.02::3:c::::Niro_cell voltage 04;64:8:0.02::3:c::::Niro_cell voltage 05;72:8:0.02::3:c::::Niro_cell voltage 06;80:8:0.02::3:c::::Niro_cell voltage 07;88:8:0.02::3:c::::Niro_cell voltage 08;96:8:0.02::3:c::::Niro_cell voltage 09;104:8:0.02::3:c::::Niro_cell voltage 10;112:8:0.02::3:c::::Niro_cell voltage 11;120:8:0.02::3:c::::Niro_cell voltage 12;128:8:0.02::3:c::::Niro_cell voltage 13;136:8:0.02::3:c::::Niro_cell voltage 14;144:8:0.02::3:c::::Niro_cell voltage 15;152:8:0.02::3:c::::Niro_cell voltage 16;160:8:0.02::3:c::::Niro_cell voltage 17;168:8:0.02::3:c::::Niro_cell voltage 18;176:8:0.02::3:c::::Niro_cell voltage 19;184:8:0.02::3:c::::Niro_cell voltage 20;192:8:0.02::3:c::::Niro_cell voltage 21;200:8:0.02::3:c::::Niro_cell voltage 22;208:8:0.02::3:c::::Niro_cell voltage 23;216:8:0.02::3:c::::Niro_cell voltage 24;224:8:0.02::3:c::::Niro_cell voltage 25;232:8:0.02::3:c::::Niro_cell voltage 26;240:8:0.02::3:c::::Niro_cell voltage 27;248:8:0.02::3:c::::Niro_cell voltage 28;256:8:0.02::3:c::::Niro_cell voltage 29;264:8:0.02::3:c::::Niro_cell voltage 30;272:8:0.02::3:c::::Niro_cell voltage 31;280:8:0.02::3:c::::Niro_cell voltage 32
2103;32:8:0.02::3:c::::Niro_cell voltage 33;40:8:0.02::3:c::::Niro_cell voltage 34;48:8:0.02::3:c::::Niro_cell voltage 35;56:8:0.02::3:c::::Niro_cell voltage 36;64:8:0.02::3:c::::Niro_cell voltage 37;72:8:0.02::3:c::::Niro_cell voltage 38;80:8:0.02::3:c::::Niro_cell voltage 39;88:8:0.02::3:c::::Niro_cell voltage 40;96:8:0.02::3:c::::Niro_cell voltage 41;104:8:0.02::3:c::::Niro_cell voltage 42;112:8:0.02::3:c::::Niro_cell voltage 43;120:8:0.02::3:c::::Niro_cell voltage 44;128:8:0.02::3:c::::Niro_cell voltage 45;136:8:0.02::3:c::::Niro_cell voltage 46;144:8:0.02::3:c::::Niro_cell voltage 47;152:8:0.02::3:c::::Niro_cell voltage 48;160:8:0.02::3:c::::Niro_cell voltage 49;168:8:0.02::3:c::::Niro_cell voltage 50;176:8:0.02::3:c::::Niro_cell voltage 51;184:8:0.02::3:c::::Niro_cell voltage 52;192:8:0.02::3:c::::Niro_cell voltage 53;200:8:0.02::3:c::::Niro_cell voltage 54;208:8:0.02::3:c::::Niro_cell voltage 55;216:8:0.02::3:c::::Niro_cell voltage 56;224:8:0.02::3:c::::Niro_cell voltage 57;232:8:0.02::3:c::::Niro_cell voltage 58;240:8:0.02::3:c::::Niro_cell voltage 59;248:8:0.02::3:c::::Niro_cell voltage 60;256:8:0.02::3:c::::Niro_cell voltage 61;264:8:0.02::3:c::::Niro_cell voltage 62;272:8:0.02::3:c::::Niro_cell voltage 63;280:8:0.02::3:c::::Niro_cell voltage 64
2104;32:8:0.02::3:c::::Cell voltage 65;40:8:0.02::3:c::::Cell voltage 66;48:8:0.02::3:c::::Cell voltage 67;56:8:0.02::3:c::::Cell voltage 68;64:8:0.02::3:c::::Cell voltage 69;72:8:0.02::3:c::::Cell voltage 70;80:8:0.02::3:c::::Cell voltage 71;88:8:0.02::3:c::::Cell voltage 72;96:8:0.02::3:c::::Cell voltage 73;104:8:0.02::3:c::::Cell voltage 74;112:8:0.02::3:c::::Cell voltage 75;120:8:0.02::3:c::::Cell voltage 76;128:8:0.02::3:c::::Cell voltage 77;136:8:0.02::3:c::::Cell voltage 78;144:8:0.02::3:c::::Cell voltage 79;152:8:0.02::3:c::::Cell voltage 80;160:8:0.02::3:c::::Cell voltage 81;168:8:0.02::3:c::::Cell voltage 82;176:8:0.02::3:c::::Cell voltage 83;184:8:0.02::3:c::::Cell voltage 84;192:8:0.02::3:c::::Cell voltage 85;200:8:0.02::3:c::::Cell voltage 86;208:8:0.02::3:c::::Cell voltage 87;216:8:0.02::3:c::::Cell voltage 88;224:8:0.02::3:c::::Cell voltage 89;232:8:0.02::3:c::::Cell voltage 90;240:8:0.02::3:c::::Cell voltage 91;248:8:0.02::3:c::::Cell voltage 92;256:8:0.02::3:c::::Cell voltage 93;264:8:0.02::3:c::::Cell voltage 94;272:8:0.02::3:c::::Cell voltage 95;280:8:0.02::3:c::::Cell voltage 96
2105;32:8:0.02::3:::::HV battery module 097 voltage;40:8:0.02::3:::::HV battery module 098 voltage;48:8:0.02::3:::::HV battery module 099 voltage;56:8:0.02::3:::::HV battery module 100 voltage;72:8:::4:sc::::Niro_battery unknown 06 temperature;80:8:::4:sc::::Niro_battery unknown 07 temperature;88:8:::4:sc::::Niro_battery unknown 08 temperature;96:8:::4:scv::::Battery module 09 temperature;96:8::::cv::::Niro_battery unknown 09 raw;104:8:::4:sc::::Niro_battery unknown 10 temperature;112:8:::4:scv::::Battery module 11 temperature;112:8::::cv::::Niro_battery unknown 11 raw;120:8:::4:scv::::Battery module 12 temperature;120:8::::cv::::Niro_battery unknown 12 raw;160:8:0.02::3:c::::Battery cell voltage deviation;176:8::::c::::Niro_airbag h/wire duty;184:8:::4:sc::::Battery heater 1 temperature;192:8:::4:sc::::Battery heater 2 temperature;200:16:0.1::1:cv::::Niro_maximum deterioration;200:16:0.1::1:cv::100::HV battery health;200:16::::cv::::Niro_maximum deterioration raw;216:8::::cv::::Niro_maximum deterioration cell no.;216:8::::v::101::Cell index, maximum deterioration;224:16:0.1::1:cv::::Minimum cell deterioration;224:16::::cv::::Niro_minimum deterioration raw;224:16:0.1::1:v::100.1::Reported deterioration, minimum;240:8::::cv::::Niro_minimum deterioration cell no.;240:8::::v::101::Cell index, minimum deterioration;248:8:0.5::1:cv::100::HV battery charge, displayed;248:8:0.5::1:v::100.5::HV battery charge;280:16:0.1::1:c::100::HV battery health;304:8:0.5::1:c::100::HV battery displayed charge
220101;32:8:0.5::1:c::100::HV battery charge, dashboard;40:16:0.01::32:c::::Available charge power;56:16:0.01::32:c::::Available discharge power;72:1:::7:cv::::HV battery charging;72:1:::25:cv::::Charging?;73:1:::7:c::::Rapid charge port state;74:1:::7:cv::::Normal charge port state;74:1::::cv::::Normal charge port;77:1:::7:c::::Normal charge port state;78:1:::7:c::::Rapid charge port state;79:1::::cv::::Battery management system main relay;79:1:::7:cv::::Battery main relay;80:16:0.1::2:sc::::HV battery current;96:16:0.1::3:cv::::HV battery DC voltage;96:16:0.1::3:cv::1000::Battery DC voltage;112:8:::4:scv::::HV battery temperature, maximum;112:8:::4:scv:-40:80::Battery max temperature;120:8:::4:scv::::HV battery temperature, minimum;120:8:::4:scv:-40:80::Battery min temperature;128:8:::4:scv::::HV battery temperature, module 1;128:8:::4:scv:-40:80::Battery pack B01;136:8:::4:scv::::HV battery temperature, module 2;136:8:::4:scv:-40:80::Battery pack B02;144:8:::4:scv::::HV battery temperature, module 3;144:8:::4:scv:-40:80::Battery pack B03;152:8:::4:scv::::HV battery temperature, module 4;152:8:::4:scv:-40:80::Battery pack B04;160:8:::4:sc:-40:80::Battery pack B05;176:8:::4:scv::::Battery inlet temperature;176:8::-40:4:cv::::Battery inlet temperature;184:8:0.02::3:cv::::Maximum cell voltage;184:8:0.02::3:cv:2.8:4.2::Maximum cell voltage;192:8::::c::::Maximum cell voltage id;200:8:0.02::3:cv::::Minimum cell voltage;200:8:0.02::3:cv:2.8:4.2::Minimum cell voltage;208:8::::c::::Minimum cell voltage id;216:8::::cv::::HV battery fan status;216:8::::cv::9::Battery fan status;224:8:::43:cv::::HV battery fan;224:8:::43:cv::120::Battery fan feedback;232:8:0.1::3:cv::::Battery auxiliary voltage;232:8:0.1::3:cv:11:14.6::Auxiliary battery voltage;240:32:0.1::5:c::::Total charge current;272:32:0.1::5:c::::Total discharge current;304:32:0.1::31:c::::Total charge energy;336:32:0.1::31:c::::Total discharge energy;368:32:::10:c::::Total drive time;405:1:::7:cv::::Ignition;405:1::::cv::::Battery management system ignition;408:16:::3:cv::::Inverter capacitor voltage;408:16:::3:cv::1000::Inverter capacitor voltage;408:16:::3:cv::6553::Inverter capacitor voltage;424:16:::17:scv::::Drive motor speed;424:16:::17:cv::::Drive motor speed;424:16:::17:scv:-10100:10100::Drive motor speed 1;440:16:::17:sc::::Drive motor speed 2;456:16:::19:cv::::Isolation resistance;456:16:::19:cv::3000::Isolation resistance"""
    const val HK_1 = """=7E4/7EC///
220102;32:8:0.02::3:cv::::Cell voltage 001;32:8:0.02::3:cv:2.8:4.2::HV battery module 001 voltage;40:8:0.02::3:cv::::Cell voltage 002;40:8:0.02::3:cv:2.8:4.2::HV battery module 002 voltage;48:8:0.02::3:cv::::Cell voltage 003;48:8:0.02::3:cv:2.8:4.2::HV battery module 003 voltage;56:8:0.02::3:cv::::Cell voltage 004;56:8:0.02::3:cv:2.8:4.2::HV battery module 004 voltage;64:8:0.02::3:cv::::Cell voltage 005;64:8:0.02::3:cv:2.8:4.2::HV battery module 005 voltage;72:8:0.02::3:cv::::Cell voltage 006;72:8:0.02::3:cv:2.8:4.2::HV battery module 006 voltage;80:8:0.02::3:cv::::Cell voltage 007;80:8:0.02::3:cv:2.8:4.2::HV battery module 007 voltage;88:8:0.02::3:cv::::Cell voltage 008;88:8:0.02::3:cv:2.8:4.2::HV battery module 008 voltage;96:8:0.02::3:cv::::Cell voltage 009;96:8:0.02::3:cv:2.8:4.2::HV battery module 009 voltage;104:8:0.02::3:cv::::Cell voltage 010;104:8:0.02::3:cv:2.8:4.2::HV battery module 010 voltage;112:8:0.02::3:cv::::Cell voltage 011;112:8:0.02::3:cv:2.8:4.2::HV battery module 011 voltage;120:8:0.02::3:cv::::Cell voltage 012;120:8:0.02::3:cv:2.8:4.2::HV battery module 012 voltage;128:8:0.02::3:cv::::Cell voltage 013;128:8:0.02::3:cv:2.8:4.2::HV battery module 013 voltage;136:8:0.02::3:cv::::Cell voltage 014;136:8:0.02::3:cv:2.8:4.2::HV battery module 014 voltage;144:8:0.02::3:cv::::Cell voltage 015;144:8:0.02::3:cv:2.8:4.2::HV battery module 015 voltage;152:8:0.02::3:cv::::Cell voltage 016;152:8:0.02::3:cv:2.8:4.2::HV battery module 016 voltage;160:8:0.02::3:cv::::Cell voltage 017;160:8:0.02::3:cv:2.8:4.2::HV battery module 017 voltage;168:8:0.02::3:cv::::Cell voltage 018;168:8:0.02::3:cv:2.8:4.2::HV battery module 018 voltage;176:8:0.02::3:cv::::Cell voltage 019;176:8:0.02::3:cv:2.8:4.2::HV battery module 019 voltage;184:8:0.02::3:cv::::Cell voltage 020;184:8:0.02::3:cv:2.8:4.2::HV battery module 020 voltage;192:8:0.02::3:cv::::Cell voltage 021;192:8:0.02::3:cv:2.8:4.2::HV battery module 021 voltage;200:8:0.02::3:cv::::Cell voltage 022;200:8:0.02::3:cv:2.8:4.2::HV battery module 022 voltage;208:8:0.02::3:cv::::Cell voltage 023;208:8:0.02::3:cv:2.8:4.2::HV battery module 023 voltage;216:8:0.02::3:cv::::Cell voltage 024;216:8:0.02::3:cv:2.8:4.2::HV battery module 024 voltage;224:8:0.02::3:cv::::Cell voltage 025;224:8:0.02::3:cv:2.8:4.2::HV battery module 025 voltage;232:8:0.02::3:cv::::Cell voltage 026;232:8:0.02::3:cv:2.8:4.2::HV battery module 026 voltage;240:8:0.02::3:cv::::Cell voltage 027;240:8:0.02::3:cv:2.8:4.2::HV battery module 027 voltage;248:8:0.02::3:cv::::Cell voltage 028;248:8:0.02::3:cv:2.8:4.2::HV battery module 028 voltage;256:8:0.02::3:cv::::Cell voltage 029;256:8:0.02::3:cv:2.8:4.2::HV battery module 029 voltage;264:8:0.02::3:cv::::Cell voltage 030;264:8:0.02::3:cv:2.8:4.2::HV battery module 030 voltage;272:8:0.02::3:cv::::Cell voltage 031;272:8:0.02::3:cv:2.8:4.2::HV battery module 031 voltage;280:8:0.02::3:cv::::Cell voltage 032;280:8:0.02::3:cv:2.8:4.2::HV battery module 032 voltage
220103;32:8:0.02::3:cv::::Cell voltage 033;32:8:0.02::3:cv:2.8:4.2::HV battery module 033 voltage;40:8:0.02::3:cv::::Cell voltage 034;40:8:0.02::3:cv:2.8:4.2::HV battery module 034 voltage;48:8:0.02::3:cv::::Cell voltage 035;48:8:0.02::3:cv:2.8:4.2::HV battery module 035 voltage;56:8:0.02::3:cv::::Cell voltage 036;56:8:0.02::3:cv:2.8:4.2::HV battery module 036 voltage;64:8:0.02::3:cv::::Cell voltage 037;64:8:0.02::3:cv:2.8:4.2::HV battery module 037 voltage;72:8:0.02::3:cv::::Cell voltage 038;72:8:0.02::3:cv:2.8:4.2::HV battery module 038 voltage;80:8:0.02::3:cv::::Cell voltage 039;80:8:0.02::3:cv:2.8:4.2::HV battery module 039 voltage;88:8:0.02::3:cv::::Cell voltage 040;88:8:0.02::3:cv:2.8:4.2::HV battery module 040 voltage;96:8:0.02::3:cv::::Cell voltage 041;96:8:0.02::3:cv:2.8:4.2::HV battery module 041 voltage;104:8:0.02::3:cv::::Cell voltage 042;104:8:0.02::3:cv:2.8:4.2::HV battery module 042 voltage;112:8:0.02::3:cv::::Cell voltage 043;112:8:0.02::3:cv:2.8:4.2::HV battery module 043 voltage;120:8:0.02::3:cv::::Cell voltage 044;120:8:0.02::3:cv:2.8:4.2::HV battery module 044 voltage;128:8:0.02::3:cv::::Cell voltage 045;128:8:0.02::3:cv:2.8:4.2::HV battery module 045 voltage;136:8:0.02::3:cv::::Cell voltage 046;136:8:0.02::3:cv:2.8:4.2::HV battery module 046 voltage;144:8:0.02::3:cv::::Cell voltage 047;144:8:0.02::3:cv:2.8:4.2::HV battery module 047 voltage;152:8:0.02::3:cv::::Cell voltage 048;152:8:0.02::3:cv:2.8:4.2::HV battery module 048 voltage;160:8:0.02::3:cv::::Cell voltage 049;160:8:0.02::3:cv:2.8:4.2::HV battery module 049 voltage;168:8:0.02::3:cv::::Cell voltage 050;168:8:0.02::3:cv:2.8:4.2::HV battery module 050 voltage;176:8:0.02::3:cv::::Cell voltage 051;176:8:0.02::3:cv:2.8:4.2::HV battery module 051 voltage;184:8:0.02::3:cv::::Cell voltage 052;184:8:0.02::3:cv:2.8:4.2::HV battery module 052 voltage;192:8:0.02::3:cv::::Cell voltage 053;192:8:0.02::3:cv:2.8:4.2::HV battery module 053 voltage;200:8:0.02::3:cv::::Cell voltage 054;200:8:0.02::3:cv:2.8:4.2::HV battery module 054 voltage;208:8:0.02::3:cv::::Cell voltage 055;208:8:0.02::3:cv:2.8:4.2::HV battery module 055 voltage;216:8:0.02::3:cv::::Cell voltage 056;216:8:0.02::3:cv:2.8:4.2::HV battery module 056 voltage;224:8:0.02::3:cv::::Cell voltage 057;224:8:0.02::3:cv:2.8:4.2::HV battery module 057 voltage;232:8:0.02::3:cv::::Cell voltage 058;232:8:0.02::3:cv:2.8:4.2::HV battery module 058 voltage;240:8:0.02::3:cv::::Cell voltage 059;240:8:0.02::3:cv:2.8:4.2::HV battery module 059 voltage;248:8:0.02::3:cv::::Cell voltage 060;248:8:0.02::3:cv:2.8:4.2::HV battery module 060 voltage;256:8:0.02::3:cv::::Cell voltage 061;256:8:0.02::3:cv:2.8:4.2::HV battery module 061 voltage;264:8:0.02::3:cv::::Cell voltage 062;264:8:0.02::3:cv:2.8:4.2::HV battery module 062 voltage;272:8:0.02::3:cv::::Cell voltage 063;272:8:0.02::3:cv:2.8:4.2::HV battery module 063 voltage;280:8:0.02::3:cv::::Cell voltage 064;280:8:0.02::3:cv:2.8:4.2::HV battery module 064 voltage
220104;32:8:0.02::3:cv::::HV battery module 065 voltage;32:8:0.02::3:cv:2.8:4.2::HV battery module 065 voltage;40:8:0.02::3:cv::::HV battery module 066 voltage;40:8:0.02::3:cv:2.8:4.2::HV battery module 066 voltage;48:8:0.02::3:cv::::HV battery module 067 voltage;48:8:0.02::3:cv:2.8:4.2::HV battery module 067 voltage;56:8:0.02::3:cv::::HV battery module 068 voltage;56:8:0.02::3:cv:2.8:4.2::HV battery module 068 voltage;64:8:0.02::3:cv::::HV battery module 069 voltage;64:8:0.02::3:cv:2.8:4.2::HV battery module 069 voltage;72:8:0.02::3:cv::::HV battery module 070 voltage;72:8:0.02::3:cv:2.8:4.2::HV battery module 070 voltage;80:8:0.02::3:cv::::HV battery module 071 voltage;80:8:0.02::3:cv:2.8:4.2::HV battery module 071 voltage;88:8:0.02::3:cv::::HV battery module 072 voltage;88:8:0.02::3:cv:2.8:4.2::HV battery module 072 voltage;96:8:0.02::3:cv::::HV battery module 073 voltage;96:8:0.02::3:cv:2.8:4.2::HV battery module 073 voltage;104:8:0.02::3:cv::::HV battery module 074 voltage;104:8:0.02::3:cv:2.8:4.2::HV battery module 074 voltage;112:8:0.02::3:cv::::HV battery module 075 voltage;112:8:0.02::3:cv:2.8:4.2::HV battery module 075 voltage;120:8:0.02::3:cv::::HV battery module 076 voltage;120:8:0.02::3:cv:2.8:4.2::HV battery module 076 voltage;128:8:0.02::3:cv::::HV battery module 077 voltage;128:8:0.02::3:cv:2.8:4.2::HV battery module 077 voltage;136:8:0.02::3:cv::::HV battery module 078 voltage;136:8:0.02::3:cv:2.8:4.2::HV battery module 078 voltage;144:8:0.02::3:cv::::HV battery module 079 voltage;144:8:0.02::3:cv:2.8:4.2::HV battery module 079 voltage;152:8:0.02::3:cv::::HV battery module 080 voltage;152:8:0.02::3:cv:2.8:4.2::HV battery module 080 voltage;160:8:0.02::3:cv::::HV battery module 081 voltage;160:8:0.02::3:cv:2.8:4.2::HV battery module 081 voltage;168:8:0.02::3:cv::::HV battery module 082 voltage;168:8:0.02::3:cv:2.8:4.2::HV battery module 082 voltage;176:8:0.02::3:cv::::HV battery module 083 voltage;176:8:0.02::3:cv:2.8:4.2::HV battery module 083 voltage;184:8:0.02::3:cv::::HV battery module 084 voltage;184:8:0.02::3:cv:2.8:4.2::HV battery module 084 voltage;192:8:0.02::3:cv::::HV battery module 085 voltage;192:8:0.02::3:cv:2.8:4.2::HV battery module 085 voltage;200:8:0.02::3:cv::::HV battery module 086 voltage;200:8:0.02::3:cv:2.8:4.2::HV battery module 086 voltage;208:8:0.02::3:cv::::HV battery module 087 voltage;208:8:0.02::3:cv:2.8:4.2::HV battery module 087 voltage;216:8:0.02::3:cv::::HV battery module 088 voltage;216:8:0.02::3:cv:2.8:4.2::HV battery module 088 voltage;224:8:0.02::3:cv::::HV battery module 089 voltage;224:8:0.02::3:cv:2.8:4.2::HV battery module 089 voltage;232:8:0.02::3:cv::::HV battery module 090 voltage;232:8:0.02::3:cv:2.8:4.2::HV battery module 090 voltage;240:8:0.02::3:cv::::HV battery module 091 voltage;240:8:0.02::3:cv:2.8:4.2::HV battery module 091 voltage;248:8:0.02::3:cv::::HV battery module 092 voltage;248:8:0.02::3:cv:2.8:4.2::HV battery module 092 voltage;256:8:0.02::3:cv::::HV battery module 093 voltage;256:8:0.02::3:cv:2.8:4.2::HV battery module 093 voltage;264:8:0.02::3:cv::::HV battery module 094 voltage;264:8:0.02::3:cv:2.8:4.2::HV battery module 094 voltage;272:8:0.02::3:cv::::HV battery module 095 voltage;272:8:0.02::3:cv:2.8:4.2::HV battery module 095 voltage;280:8:0.02::3:cv::::HV battery module 096 voltage;280:8:0.02::3:cv:2.8:4.2::HV battery module 096 voltage
220105;72:8:::4:sc:-40:80::Battery pack B06;80:8:::4:sc:-40:80::Battery pack B07;88:8:::4:sc:-40:80::Battery pack B08;96:8:::4:sc:-40:80::Battery pack B09;104:8:::4:sc:-40:80::Battery pack B10;112:8:::4:sc:-40:80::Battery pack B11;120:8:::4:sc:-40:80::Battery pack B12;160:8:0.02::3:c::::HV cell voltage deviation;176:8::::c::::Airbag hard-wire duty;184:8:::4:sc::::HV battery heater 1 temperature;192:8:::4:scv::::HV battery heater 2 temperature;192:8::::cv::::Battery read 22 0105 byte 24, raw;200:16:0.1::1:c::100::HV battery state of health;216:8::::cv::200::HV battery max deterioration cell id;216:8::::cv::98::HV battery max deterioration cell id;224:16:0.002::31:cv::100::HV battery remaining energy;224:16:0.1::1:cv::100::HV battery min deterioration;224:16:0.002::31:cv::::HV battery remaining energy;240:8::::cv::200::HV battery min deterioration cell id;240:8::::cv::98::HV battery min deterioration cell id;248:8:0.5::1:c::100::HV battery charge;272:8:0.02::3:cv:2.8:4.2::HV battery module 097 voltage;272:8:0.02::3:cv::4.2::HV battery module 097 voltage;280:8:0.02::3:cv:2.8:4.2::HV battery module 098 voltage;280:8::::cv::::Battery read 0105 byte 35, raw;280:8:0.02::3:cv::4.2::HV battery module 098 voltage;312:8:::4:sc:-40:80::Battery pack B13;320:8:::4:sc:-40:80::Battery pack B14;328:8:::4:sc:-40:80::Battery pack B15;336:8:::4:sc:-40:80::Battery pack B16
220106;0:8::::cv::15::Battery management state;0:8::::cv::::Battery management state;32:8:::4:sc::::Battery temperature at cooling input;64:8:::1:cv::100::Battery fan duty feedback;64:8:::1:cv::::Battery fan duty feedback;96:8:20::17:c::::Climate compressor operation RPM, variant 1;160:8:2::4:sc::::Battery temperature, power relay assembly
22010A;32:8:0.02::3:cv::::HV battery module 097 voltage;32:8::::cv::::Battery read 010A byte 4, raw;40:8:0.02::3:c::::HV battery module 098 voltage;48:8:0.02::3:c::::HV battery module 099 voltage;56:8:0.02::3:c::::HV battery module 100 voltage;64:8:0.02::3:c::::HV battery module 101 voltage;72:8:0.02::3:c::::HV battery module 102 voltage;80:8:0.02::3:c::::HV battery module 103 voltage;88:8:0.02::3:c::::HV battery module 104 voltage;96:8:0.02::3:c::::HV battery module 105 voltage;104:8:0.02::3:c::::HV battery module 106 voltage;112:8:0.02::3:c::::HV battery module 107 voltage;120:8:0.02::3:c::::HV battery module 108 voltage;128:8:0.02::3:c::::HV battery module 109 voltage;136:8:0.02::3:c::::HV battery module 110 voltage;144:8:0.02::3:c::::HV battery module 111 voltage;152:8:0.02::3:c::::HV battery module 112 voltage;160:8:0.02::3:c::::HV battery module 113 voltage;168:8:0.02::3:c::::HV battery module 114 voltage;176:8:0.02::3:c::::HV battery module 115 voltage;184:8:0.02::3:c::::HV battery module 116 voltage;192:8:0.02::3:c::::HV battery module 117 voltage;200:8:0.02::3:c::::HV battery module 118 voltage;208:8:0.02::3:c::::HV battery module 119 voltage;216:8:0.02::3:c::::HV battery module 120 voltage;224:8:0.02::3:c::::HV battery module 121 voltage;232:8:0.02::3:c::::HV battery module 122 voltage;240:8:0.02::3:c::::HV battery module 123 voltage;248:8:0.02::3:c::::HV battery module 124 voltage;256:8:0.02::3:c::::HV battery module 125 voltage;264:8:0.02::3:c::::HV battery module 126 voltage;272:8:0.02::3:c::::HV battery module 127 voltage;280:8:0.02::3:c::::HV battery module 128 voltage
22010B;32:8:0.02::3:c::::HV battery module 129 voltage;40:8:0.02::3:c::::HV battery module 130 voltage;48:8:0.02::3:c::::HV battery module 131 voltage;56:8:0.02::3:c::::HV battery module 132 voltage;64:8:0.02::3:c::::HV battery module 133 voltage;72:8:0.02::3:c::::HV battery module 134 voltage;80:8:0.02::3:c::::HV battery module 135 voltage;88:8:0.02::3:c::::HV battery module 136 voltage;96:8:0.02::3:c::::HV battery module 137 voltage;104:8:0.02::3:c::::HV battery module 138 voltage;112:8:0.02::3:c::::HV battery module 139 voltage;120:8:0.02::3:c::::HV battery module 140 voltage;128:8:0.02::3:c::::HV battery module 141 voltage;136:8:0.02::3:c::::HV battery module 142 voltage;144:8:0.02::3:c::::HV battery module 143 voltage;152:8:0.02::3:c::::HV battery module 144 voltage;160:8:0.02::3:c::::HV battery module 145 voltage;168:8:0.02::3:c::::HV battery module 146 voltage;176:8:0.02::3:c::::HV battery module 147 voltage;184:8:0.02::3:c::::HV battery module 148 voltage;192:8:0.02::3:c::::HV battery module 149 voltage;200:8:0.02::3:c::::HV battery module 150 voltage;208:8:0.02::3:c::::HV battery module 151 voltage;216:8:0.02::3:c::::HV battery module 152 voltage;224:8:0.02::3:c::::HV battery module 153 voltage;232:8:0.02::3:c::::HV battery module 154 voltage;240:8:0.02::3:c::::HV battery module 155 voltage;248:8:0.02::3:c::::HV battery module 156 voltage;256:8:0.02::3:c::::HV battery module 157 voltage;264:8:0.02::3:c::::HV battery module 158 voltage;272:8:0.02::3:c::::HV battery module 159 voltage;280:8:0.02::3:c::::HV battery module 160 voltage
22010C;32:8:0.02::3:c::::HV battery module 161 voltage;40:8:0.02::3:c::::HV battery module 162 voltage;48:8:0.02::3:c::::HV battery module 163 voltage;56:8:0.02::3:c::::HV battery module 164 voltage;64:8:0.02::3:c::::HV battery module 165 voltage;72:8:0.02::3:c::::HV battery module 166 voltage;80:8:0.02::3:c::::HV battery module 167 voltage;88:8:0.02::3:c::::HV battery module 168 voltage;96:8:0.02::3:c::::HV battery module 169 voltage;104:8:0.02::3:c::::HV battery module 170 voltage;112:8:0.02::3:c::::HV battery module 171 voltage;120:8:0.02::3:c::::HV battery module 172 voltage;128:8:0.02::3:c::::HV battery module 173 voltage;136:8:0.02::3:c::::HV battery module 174 voltage;144:8:0.02::3:c::::HV battery module 175 voltage;152:8:0.02::3:c::::HV battery module 176 voltage;160:8:0.02::3:c::::HV battery module 177 voltage;168:8:0.02::3:c::::HV battery module 178 voltage;176:8:0.02::3:c::::HV battery module 179 voltage;184:8:0.02::3:c::::HV battery module 180 voltage;192:8:0.02::3:c::::HV battery module 181 voltage;200:8:0.02::3:c::::HV battery module 182 voltage;208:8:0.02::3:c::::HV battery module 183 voltage;216:8:0.02::3:c::::HV battery module 184 voltage;224:8:0.02::3:c::::HV battery module 185 voltage;232:8:0.02::3:c::::HV battery module 186 voltage;240:8:0.02::3:c::::HV battery module 187 voltage;248:8:0.02::3:c::::HV battery module 188 voltage;256:8:0.02::3:c::::HV battery module 189 voltage;264:8:0.02::3:c::::HV battery module 190 voltage;272:8:0.02::3:c::::HV battery module 191 voltage;280:8:0.02::3:c::::HV battery module 192 voltage
220111;32:32::::c::::Number of standard charging;64:32::::c::::Number of quick charging;96:32:::31:c::::Accumulated normal charging energy;128:32:::31:c::::Quick charging energy, total;208:8:::4:sc:-40:80::Battery pack B17;216:8:::4:sc:-40:80::Battery pack B18
220114;208:16:20::17:c::::A/C compressor operation RPM
220133;32:8::-98:4:c:-48:::HV battery temperature, sensor 1;40:8::-98:4:c:-48:::HV battery temperature, sensor 2;48:8::-98:4:c:-48:::HV battery temperature, sensor 3;56:8::-98:4:c:-48:::HV battery temperature, sensor 4;64:8::-98:4:c:-48:::HV battery temperature, sensor 5;72:8::-98:4:c:-48:::HV battery temperature, sensor 6;80:8::-98:4:c:-48:::HV battery temperature, sensor 7
2201F2;64:16::::c::::Charge time estimate at 50 kW, raw;168:16::::c::::Charge time estimate at 100 kW, raw;912:16::::c::::Charge time estimate at 175 kW, raw
220201;144:16:0.1::1:lc::::48V battery state of charge;152:16:0.1::1:l::::48 battery state of charge
220204;32:16:0.1::2:sc::::Current sensor narrow range, amps;48:16:0.1::2:sc::::Current sensor wide range, amps;64:16:0.1::2:sc::::48V battery current monitoring;80:16:0.1::2:sc::::48V battery current;96:16:0.1::4:sc::::Battery temperature 1;112:16:0.1::4:sc::::Battery temperature 2;128:16:::0:c::::Minimum 48V battery cell voltage;144:16:::0:c::::Maximum 48V battery cell voltage;304:16:0.001220005::3:c::::Current sensor narrow range, volts;320:16:0.001220005::3:cv::::Current sensor wide range, volts;320:16:0.001220005::2:v::::Current sensor wide range, volts
220205;40:16:0.1::1:c::::48V battery state of charge 2;216:16:::2:sc::::48V battery charge limit;328:16:0.01::3:cv::::48V battery voltage;328:16:::0:v::::48V battery voltage
220203;48:16:::0:::::48V battery cell 01 voltage;64:16:::0:::::48V battery cell 02 voltage;80:16:::0:::::48V battery cell 03 voltage;96:16:::0:::::48V battery cell 04 voltage;112:16:::0:::::48V battery cell 05 voltage;128:16:::0:::::48V battery cell 06 voltage;144:16:::0:::::48V battery cell 07 voltage;160:16:::0:::::48V battery cell 08 voltage;176:16:::0:::::48V battery cell 09 voltage;192:16:::0:::::48V battery cell 10 voltage;208:16:::0:::::48V battery cell 11 voltage;224:16:::0:::::48V battery cell 12 voltage;240:8:::13:::::48V battery cell 01 resistance;248:8:::13:::::48V battery cell 02 resistance;256:8:::13:::::48V battery cell 03 resistance;264:8:::13:::::48V battery cell 04 resistance;272:8:::13:::::48V battery cell 05 resistance;280:8:::13:::::48V battery cell 06 resistance;288:8:::13:::::48V battery cell 07 resistance;296:8:::13:::::48V battery cell 08 resistance;304:8:::13:::::48V battery cell 09 resistance;312:8:::13:::::48V battery cell 10 resistance;320:8:::13:::::48V battery cell 11 resistance;328:8:::13:::::48V battery cell 12 resistance;336:16:::0:::::48V battery cell voltage max deviation
=7E5/7ED///
2101;72:8:2.56::3:c::::Charger AC input voltage, RMS;104:8::-100:4:c::::Charger temperature a;200:8:2.56::2:c::::Charger AC input current, RMS;304:8:2.56:-100:3:c::::Charger AC input voltage, instant;336:8::-100:4:c::::Charger temperature b;360:8:::3:c::::On-board charger AC voltage;392:16:0.1::3:c::::On-board charger battery voltage
21C0;32:16:0.25::17:c::::Engine RPM;48:8:::16:c::::Vehicle speed;56:8:0.3921569::1:c::::Relative accelerator pedal position;64:8:0.1::3:c::::Supply voltage;72:8:0.1::3:c::::System voltage;80:8:10::20:c::::Commanded torque;88:8:::1:c::::Clutch solenoid duty;96:8:::4:c::::Heat;104:8:::16:c::::Front right wheel speed;112:8:::16:c::::Front left wheel speed;120:8:::16:c::::Rear right wheel speed;128:8:::16:c::::Rear left wheel speed;151:1:::7:c::::Lock switch;160:8::-88:15:c::::Steering wheel angle;175:1:::7:c::::Malfunction indicator;176:8:0.25::12:c::::Pressure sensor
22E001;56:16:0.1::3:c::::Charge mode DC target voltage;64:16:0.1::3:c::::Charge mode DC target voltage;80:16:0.1::2:c::::Charge mode DC maximum current limit;96:16:0.1::2:c::::Charge mode A/C maximum current limit;112:8:::3:c::::Discharge mode A/C target voltage;128:8:::2:c::::Discharge mode DC maximum current limit;136:8:::2:c::::Discharge mode A/C maximum current limit
22E002;32:16:0.1::3:c::::On-board charger, AC voltage a;32:24::::c::::On-board charger, raw bytes 4 to 6;40:16:0.1::3:c::::On-board charger, AC voltage a;48:16:0.1::3:cv::::On-board charger, AC voltage b;48:16::::cv::::On-board charger, raw bytes 6 to 7;48:16:0.1::3:cv::6000::On-board charger, AC voltage b;56:16:0.1::3:c::::On-board charger, AC voltage b;80:8:::43:c::::On-board charger, AC frequency;88:16:0.01::2:sc::::On-board charger, AC total current;104:16:0.01::2:sc::::On-board charger, AC current a;120:16:0.01::2:sc::::On-board charger, AC current b;136:16::::c::::On-board charger, raw bytes 17 to 18;152:16:0.1::3:cv::::On-board charger, DC voltage;152:16::::cv::::On-board charger, raw bytes 19 to 20;152:16:0.1::3:cv::6000::On-board charger, DC voltage;168:16:0.01::2:sc::::On-board charger, DC current total;184:16:0.01::2:sc::::On-board charger, DC current a;200:16:0.01::2:sc::::On-board charger, DC current b;208:8::::c::::On-board charger, raw byte 26;216:8::-40:4:c::::On-board charger, temperature a;216:16::::c::::On-board charger, raw bytes 27 to 28;224:8::-40:4:c::::On-board charger, temperature b;256:16::::c::::On-board charger, DC voltage raw;296:16:0.01::3:c::::On-board charger, AC input current sensor a signal voltage;312:16:0.01::3:c::::On-board charger, AC input current sensor b signal voltage
22E003;64:16:0.1::3:c::::On-board charger, charge mode DC target voltage;80:16:0.1::2:c::::On-board charger, charge mode DC target current
22E011;72:8::-100:4:c::::Low-voltage dc-dc converter, temperature;80:16:0.001::3:c::::Low-voltage dc-dc converter, output voltage;96:16:0.01::2:c::::Low-voltage dc-dc converter, output current;112:16:0.1::3:c::::Low-voltage dc-dc converter, input voltage;144:16:0.01:-327:2:c::::Auxiliary battery current;160:8:::1:c::100::Auxiliary battery state of charge;168:16:0.001:6:3:c::::Auxiliary battery voltage;184:16:0.5:-40:4:c::::Auxiliary battery temperature
22E101;72:8::-100:4:c::::Low-voltage dc-dc converter, temperature;80:16:0.001::3:c::::Low-voltage dc-dc converter, output voltage;96:16:0.01::2:c::::Low-voltage dc-dc converter, output current;112:16:0.1::3:c::::Low-voltage dc-dc converter, input voltage;144:16:0.01:-327:2:c::::Auxiliary battery current;160:8:::1:c::100::Auxiliary battery state of charge;168:16:0.001:6:3:c::::Auxiliary battery voltage;184:16:0.5:-40:4:c::::Auxiliary battery temperature
2103;32:16:0.01::2:::::On-board charger AC current
=7E6/7EE///
2180;96:8:0.5:-40:4:scv::::Ambient temperature, vehicle control unit;96:8:0.5:-40:4:cv::::Ambient temperature, vehicle control unit
=7E7/7EF///
22C101;88:8:::16:c::::Front left wheel speed;96:8:::16:c::::Front right wheel speed;104:8:::16:c::::Rear left wheel speed;112:8:::16:c::::Rear right wheel speed"""
}
