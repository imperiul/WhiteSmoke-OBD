package si.whitesmoke.obd.obd.raw

// USTVARJENO samodejno – ne urejaj ročno.
// Vir: OBDb (https://github.com/OBDb), licenca CC BY-SA 4.0 (https://creativecommons.org/licenses/by-sa/4.0/). Podatki so združeni
// po skupinah znamk, pretvorjeni v metrične enote in zapisani v drugi obliki. TA DATOTEKA je zato pod licenco CC BY-SA 4.0,
// ne pod Apache 2.0 kot ostala koda (glej NOTICE).

internal object RawData5 {
    const val MERCEDES_0 = """=60A/481///*
220001;0:24:::6:c::::Odometer
=624/5A4///*
220200;16:16:0.1:-40:4:::::Electric machine 2 rotor temperature;32:16:0.1:-40:4:::::Electric machine 2 coolant temperature;48:16:0.1:-40:4:::::Electric machine 2 stator temperature 1;64:16:0.1:-40:4:::::Electric machine 2 stator temperature 2
220201;16:16:0.1::3:::100::12V system voltage, hd
220202;80:16:0.1:-819.2:2:::::AC current;96:16:0.1:-819.2:2:::::Phase U current;112:16:0.1:-819.2:2:::::Phase V current;128:16:0.1:-819.2:2:::::Phase W current
220205;16:16:::17:::::Electric machine 2 rpm;80:16:::17:::::Electric machine 1 rpm
220206;0:8:::3:::::Electric machine 2 state, diagnostic
220207;0:16:0.1:-500:20:::::Electric machine 2, actual torque
=662/5E2///*
22012C;0:8::::::::High voltage components, N129/1 locked state
22012F;0:16:::3:::::High voltage system voltage at power machine 1 unit, N129/1
220200;0:16:0.1:-500:20:::::Power machine 1, actual torque;32:16:0.5:-40:4:::::Power machine 1 stator temperature;48:16:0.1:-500:20:::::Power machine 1, maximum available torque
220203;0:8::::::::Terminal 30C state
220301;0:8::::::::Parking lock adaptation state
220302;0:8::::::::Parking lock state
220306;0:8::::::::Electric machine, N129/1 power level, 0-4;8:8::::::::Electric machine, N129/1 requested power level, 0-4
=7E0/7E8///
220163;48:16:0.1:-273.1:4:c::::Boost air temperature;120:16:::13:sc::::Boost pressure
220168;0:16:::13:sc::::Exhaust back pressure;320:16:::13:sc::::Diesel particulate filter differential pressure
22016F;128:16:0.1:-273:4:c::::Fuel temperature
222017;0:16:0.46875::4:c::::Radiator temperature
222030;0:8:::14:c::::Fuel tank level;0:16:0.09993482::14:c::::Fuel tank level
222071;0:16:0.4998701::9:c::::Fuel rail pressure
222095;0:8:0.75:-47.77778:4:cv::::Engine oil temperature;0:8::-40:4:cv::::Engine oil temperature
22016B;288:16:2::6:::::Odometer
220444;0:16:0.1428571::1:::::Particulate filter fill level
22140C;0:8::::::::Transmission gear, raw code
221414;0:8:::14:::::Fuel tank level
222529;0:16::::::::Particulate filter regeneration count
222961;0:16:0.1:-273.15:4:::::Exhaust gas temperature before catalyst
222984;0:16:0.1:-273.15:4:::::Exhaust gas temperature before SCR catalyst
222BB8;0:8:0.5::1:::100::Fuel pump duty cycle
228000;0:16:0.1::9:::::Exhaust pressure
228008;0:16:0.1::9:::::Barometric pressure
228010;0:16:0.1::9:::::Absolute boost pressure
228020;0:16:0.1:-273.15:4:::::Exhaust gas temperature before particulate filter
228022;0:16:0.1:-273.15:4:::::Charge air temperature
228028;0:16:0.1:-273.15:4:::::Ambient air temperature
228032;0:16:0.1:-273.15:4:::::Engine oil temperature
228039;0:8:0.75:-47.77778:4:::::Engine oil temperature
22803A;0:16:0.46875::4:::::Radiator temperature
228060;0:16:0.1:-273.15:4:::::Fuel temperature
228070;0:16:10::9:::::Fuel rail pressure
228090;0:16:0.1::14:::::Fuel tank level
2280B4;0:16:0.5::9:::::Fuel rail pressure
228E2C;0:16:0.1:-273.15:4:::::Exhaust gas temperature before turbocharger
=7E1/7E9///
2130;8:8:::17:c::::Torque converter slip;80:8::::c::::Current gear;88:8::-50:4:c::::Transmission fluid temperature, variant 1
2134;72:16:0.1::4:sc::::Transmission fluid temperature, variant 3
220230;88:8::-50:4:c::::Transmission fluid temperature, variant 2
220234;24:8::-50:4:c::::Transmission fluid temperature, variant 4
=7E2/7EA///
222001;0:16:0.01::16:cv::::Front left wheel speed;0:16:0.05625::16:cv::::Front left wheel speed;0:16:0.05625::16:v::1000::Front left wheel speed;16:16:0.01::16:cv::::Front right wheel speed;16:16:0.05625::16:cv::::Front right wheel speed;16:16:0.05625::16:v::1000::Front right wheel speed;32:16:0.01::16:cv::::Rear left wheel speed;32:16:0.05625::16:cv::::Rear left wheel speed;32:16:0.05625::16:v::1000::Rear left wheel speed;48:16:0.01::16:cv::::Rear right wheel speed;48:16:0.05625::16:cv::::Rear right wheel speed;48:16:0.05625::16:v::1000::Rear right wheel speed
222002;0:16:0.001593372::18:sc::::Longitudinal acceleration;8:16:0.00005::18:scv::::Longitudinal acceleration;8:16:0.000005188148::18:sv::::Longitudinal acceleration;24:16:0.001593372::18:scv::::Lateral acceleration;24:16:0.015625::18:scv::::Lateral acceleration;48:16:0.000061037019::41:scv::::Yaw rate;48:16:0.003497::15:scv::::Yaw rate;72:16:0.1::15:sc::::Steering wheel angle;96:16:0.01530015::12:scv::::Master brake cylinder pressure;96:16:0.0153::12:scv::::Master break cylinder pressure;144:16:0.001::12:cv::65::Brake booster vacuum pressure;144:16:0.001::12:scv::::Brake booster vacuum;144:16:0.001::12:scv:-32:32::Vaccuum cylinder pressure
=7E5/7ED///
222005;0:8:0.1015686::3:c::::12 V battery voltage;0:16::::c::::Service 22 2005 raw value
222006;0:16:0.019531::3:c::::Terminal 87 feedback
222526;0:16:0.125::4:scv::100::HV battery coolant temperature;0:16::::cv::::Service 22 2526 raw value
223008;7:1:::7:c::::Terminal 15 status
226050;0:16:0.01::1:cv::100::HV battery state of charge;0:16::::cv::::Module 7E5 value 6050, raw
226053;0:16::::cv::::Module 7E5 value 6053, raw;0:16:0.1::2:scv::::HV battery amperage;0:16:0.1::2:scv:-1000:1000::HV battery amperage
226071;0:16::::cv::::Module 7E5 value 6071, raw;0:16:0.025::3:cv::::DC converter requested voltage;0:16:0.025::3:cv::1000::DC converter requested voltage
226075;0:16:0.025::3:cv::::HV battery voltage;0:16::::cv::::Module 7E5 value 6075, raw;0:16:0.025::3:cv::1000::HV battery voltage
226502;0:32:::6:c::1000::HV battery remaining distance
226504;0:16:::6:c::::Distance to next service
22D027;7:1:::7:c::::Terminal 87 status
222525;0:16:0.125::4:s::::Power electric unit temperature sensor, B11/5
223505;7:1:::7:::::Terminal 50 status
225504;0:8:0.125::3:::::Coolant pump voltage, M13/5
225506;0:8:0.125::3:::::Coolant pump voltage, M43/1
22550A;0:16:0.025::3:::::High voltage PTC heater voltage, N33/5
22550C;7:1:::7:::::High voltage PTC heater state, N33/5
22550F;0:8:::1:::::Radiator grill, M2/39 position
225510;0:8::::::::Radiator grill, M2/39 status, closing
226074;0:8:::2:::::DC/DC module state, boost
226503;0:16::-2048:13:::::Remaining operating time
22D50A;0:8:0.3921569::1:::::Fan motor duty, M4/7"""
    const val MITSUBISHI_0 = """=600/500///*
2123;64:8:0.01378952::12:c::::Pressure front left;72:8::-50:4:c::::Temperature front left
2124;64:8:0.01378952::12:c::::Pressure rear left;72:8::-50:4:c::::Temperature rear left
2125;64:8:0.01378952::12:c::::Pressure rear right;72:8::-50:4:c::::Temperature rear right
2126;64:8:0.01378952::12:c::::Pressure front right;72:8::-50:4:c::::Temperature front right
2127;64:8:0.01378952::12:::::Pressure spare tire;72:8::-50:4:::::Temperature spare tire
=600/601///*
210D;32:8::::::::Keyless operating system button
=61E/61F///*
2101;0:16:0.001::3:::::Cell monitoring unit 1 module voltage
=62E/62F///*
2101;0:16:0.001::3:::::Cell monitoring unit 2 module voltage
=63E/63F///*
2101;0:16:0.001::3:::::Cell monitoring unit 3 module voltage
=64E/64F///*
2101;0:16:0.001::3:::::Cell monitoring unit 4 module voltage
=65E/65F///*
2101;0:16:0.001::3:::::Cell monitoring unit 5 module voltage
=66E/66F///*
2101;0:16:0.001::3:::::Cell monitoring unit 6 module voltage
=67E/67F///*
2101;0:16:0.001::3:::::Cell monitoring unit 7 module voltage
=688/511///*
2110;0:8:0.25:-16:4:c::::Interior temperature;8:8:0.25:-16:4:c::::Air temperature sensor;16:8:0.01294118::13:c::::Pressure;24:8:0.02156863:::c::::Solar sensor;32:8::-40:4:c::::Engine coolant temperature
2111;0:8:0.5:-40:4:c::::Ambient air temperature
2113;8:16:::17:c::7000::Engine RPM;24:16:::16:cv::250::Vehicle speed;24:16:0.0078125::16:cv::250::Vehicle speed
2122;0:8:0.5:::c::16::Driver side output speed;8:8:0.5:::c::16::Passenger side output speed;16:8::::c::16::Output mode
2123;6:1:::7:c::::Air conditioning switch;7:1:::7:c::::A/C compressor drive request;8:8:::17:c::::Idle up request
2132;5:1:::7:c::::Leak indicator at 20%;7:1:::7:c::::Leak indicator
2134;0:8:0.5::4:c::50::Driver temperature setting;8:8:0.5::4:c::50::Passenger temperature setting;16:8:0.5::4:c::50::Corrected driver temperature setting;24:8:0.5::4:c::50::Corrected passenger temperature setting
2170;7:1:::7:c::::A/C compressor drive flag
2180;0:24:5:::c::::System work time;24:24::::c::::Compressor ON/OFF count;48:16::::c::::Rear defogger ON/OFF count
2181;96:8:0.01294118::13:c::::Max pressure;104:24:5:::c::::Conditioner work time;128:24:5:::c::::Compressor work time;176:16:5::21:c::::Recirculation time
2183;40:24:5:::c::::Fan M1 work time;64:24:5:::c::::Fan M2 work time
=688/689///*
2115;8:16:0.01:-327:2:::::Climate high-voltage current;24:16:0.1::3:::::Climate high-voltage voltage
2125;0:8::::::::Electric heater step;8:8:40::30:::::Electric heater power
=68E/68F///*
2101;0:16:0.001::3:::::Cell monitoring unit 8 module voltage
=69E/69F///*
2101;0:16:0.001::3:::::Cell monitoring unit 9 module voltage
=6A0/514///*
21A3;16:8::-16:1:c::100::Fuel level
21AD;0:24:::6:lc::::Odometer
21AF;0:8:0.1::3:c::::Dashboard voltage
21BC;0:8:100::6:c::::Mileage before servicing;32:8::::c::::Months before servicing
=6AE/6AF///*
2101;0:16:0.001::3:::::Cell monitoring unit 10 module voltage
=6BE/6BF///*
2101;0:16:0.001::3:::::Cell monitoring unit 11 module voltage
=718/719///*
2101;64:8::::::::Adaptive cruise control targets
=71A/71B///*
2101;0:8:0.01::3:::::Lane departure warning supply voltage
=724/725///*
2112;0:24:0.1::6:::::Electric compressor odometer
=73A/73B///*
2101;0:16:0.01:::::::Electric vehicle unit supply voltage;16:16:0.01:::::::Electric vehicle unit ignition 1 voltage
=743/763///*
220E00;0:16:0.01::16:c::::Speed output
220E01;0:24:::6:c::::Odometer
220E03;0:8:0.8::14:c::::Fuel meter
220E25;0:8:0.0172369::12:c::::Front right tire pressure
220E26;0:8:0.0172369::12:c::::Front left tire pressure
220E27;0:8:0.0172369::12:c::::Rear right tire pressure
220E28;0:8:0.0172369::12:c::::Rear left tire pressure
22F40D;0:16:0.1::16:c::::Speed meter
=748/768///*
221002;0:8::::::::AT position
22100C;0:16:0.041667::17:::::Wheel speed RL
22100D;0:16:0.041667::17:::::Wheel speed RR
221013;0:16:0.041667::17:::::Wheel speed FL
221014;0:16:0.041667::17:::::Wheel speed FR
221106;0:8::::::::T/F status
=753/754///*
2101;32:8::-40:4:::::Rear motor and inverter coolant temperature
2102;32:16:::3:::::Rear inverter capacitor voltage
=755/756///*
2101;32:8::-40:4:::::Front motor and inverter coolant temperature
2102;32:16:::3:::::Front inverter capacitor voltage;64:8::-40:4:::::Front motor coil maximum temperature;72:8::-40:4:::::Front inverter transistor maximum temperature;80:8::-40:4:::::Front inverter processor temperature;88:8::-40:4:::::Front inverter transistor estimated temperature;96:8::-40:4:::::Front inverter capacitor temperature;176:8::-40:4:::::Front inverter transistor 1 temperature;184:8::-40:4:::::Front inverter transistor 2 temperature;192:8::-40:4:::::Front motor u-phase coil temperature;200:8::-40:4:::::Front motor w-phase coil temperature;208:8:::14:::::Front motor requested coolant flow;216:16::::::::Front inverter processor operating time;232:8::::::::Front motor controller software version;240:8::-40:4:::::Front inverter transistor 3 temperature
=761/762///*
2101;16:16:0.001::3:::::Highest cell voltage;32:8::::::::Highest voltage cell number;40:16:0.001::3:::::Lowest cell voltage;56:8::::::::Lowest voltage cell number;200:8:0.1::44:::::Highest cell internal resistance;208:8:0.1::44:::::Lowest cell internal resistance;216:16:0.1::5:::::Battery capacity;232:16:0.1::5:::::Battery remaining capacity;248:8:0.25::32:::::Maximum charging power;256:8:0.25::32:::::Maximum output power;264:16:0.001::3:::::Cell voltage difference;280:16:0.001::3:::::Target cell voltage;296:8:0.1::3:::::Battery unit OR supply voltage;304:8:0.1::3:::::Battery unit ignition supply voltage;312:8:::1:::::Battery cooling fan duty;384:16:0.001::3:::::Average cell voltage;400:16:0.001::3:::::Cell voltage difference fault limit;416:8:0.1::44:::::Cell internal resistance difference maximum
2102;0:16:0.001::3:::::Cell 1 voltage;16:16:0.001::3:::::Cell 2 voltage;32:16:0.001::3:::::Cell 3 voltage;48:16:0.001::3:::::Cell 4 voltage;64:16:0.001::3:::::Cell 5 voltage;80:16:0.001::3:::::Cell 6 voltage;96:16:0.001::3:::::Cell 7 voltage;112:16:0.001::3:::::Cell 8 voltage;128:16:0.001::3:::::Cell 9 voltage;144:16:0.001::3:::::Cell 10 voltage;160:16:0.001::3:::::Cell 11 voltage;176:16:0.001::3:::::Cell 12 voltage;192:16:0.001::3:::::Cell 13 voltage;208:16:0.001::3:::::Cell 14 voltage;224:16:0.001::3:::::Cell 15 voltage;240:16:0.001::3:::::Cell 16 voltage;256:16:0.001::3:::::Cell 17 voltage;272:16:0.001::3:::::Cell 18 voltage;288:16:0.001::3:::::Cell 19 voltage;304:16:0.001::3:::::Cell 20 voltage;320:16:0.001::3:::::Cell 21 voltage;336:16:0.001::3:::::Cell 22 voltage;352:16:0.001::3:::::Cell 23 voltage;368:16:0.001::3:::::Cell 24 voltage;384:16:0.001::3:::::Cell 25 voltage;400:16:0.001::3:::::Cell 26 voltage;416:16:0.001::3:::::Cell 27 voltage;432:16:0.001::3:::::Cell 28 voltage;448:16:0.001::3:::::Cell 29 voltage;464:16:0.001::3:::::Cell 30 voltage;480:16:0.001::3:::::Cell 31 voltage;496:16:0.001::3:::::Cell 32 voltage;512:16:0.001::3:::::Cell 33 voltage;528:16:0.001::3:::::Cell 34 voltage;544:16:0.001::3:::::Cell 35 voltage;560:16:0.001::3:::::Cell 36 voltage;576:16:0.001::3:::::Cell 37 voltage;592:16:0.001::3:::::Cell 38 voltage;608:16:0.001::3:::::Cell 39 voltage;624:16:0.001::3:::::Cell 40 voltage;640:16:0.001::3:::::Cell 41 voltage;656:16:0.001::3:::::Cell 42 voltage;672:16:0.001::3:::::Cell 43 voltage;688:16:0.001::3:::::Cell 44 voltage;704:16:0.001::3:::::Cell 45 voltage;720:16:0.001::3:::::Cell 46 voltage;736:16:0.001::3:::::Cell 47 voltage;752:16:0.001::3:::::Cell 48 voltage;768:16:0.001::3:::::Cell 49 voltage;784:16:0.001::3:::::Cell 50 voltage;800:16:0.001::3:::::Cell 51 voltage;816:16:0.001::3:::::Cell 52 voltage;832:16:0.001::3:::::Cell 53 voltage;848:16:0.001::3:::::Cell 54 voltage;864:16:0.001::3:::::Cell 55 voltage;880:16:0.001::3:::::Cell 56 voltage;896:16:0.001::3:::::Cell 57 voltage;912:16:0.001::3:::::Cell 58 voltage;928:16:0.001::3:::::Cell 59 voltage;944:16:0.001::3:::::Cell 60 voltage;960:16:0.001::3:::::Cell 61 voltage;976:16:0.001::3:::::Cell 62 voltage;992:16:0.001::3:::::Cell 63 voltage;1008:16:0.001::3:::::Cell 64 voltage;1024:16:0.001::3:::::Cell 65 voltage;1040:16:0.001::3:::::Cell 66 voltage;1056:16:0.001::3:::::Cell 67 voltage;1072:16:0.001::3:::::Cell 68 voltage;1088:16:0.001::3:::::Cell 69 voltage;1104:16:0.001::3:::::Cell 70 voltage;1120:16:0.001::3:::::Cell 71 voltage;1136:16:0.001::3:::::Cell 72 voltage;1152:16:0.001::3:::::Cell 73 voltage;1168:16:0.001::3:::::Cell 74 voltage;1184:16:0.001::3:::::Cell 75 voltage;1200:16:0.001::3:::::Cell 76 voltage;1216:16:0.001::3:::::Cell 77 voltage;1232:16:0.001::3:::::Cell 78 voltage;1248:16:0.001::3:::::Cell 79 voltage;1264:16:0.001::3:::::Cell 80 voltage
2114;0:16::::::::DBCAM1 value, raw count;16:16::::::::DBCAM2 value, raw count;32:16::::::::DBCAM3 value, raw count;48:16::::::::DBCAM4 value, raw count;64:16::::::::DBCAM5 value, raw count;80:16::::::::DBCAM6 value, raw count;96:16::::::::DBCAM7 value, raw count;112:16::::::::DBCAM8 value, raw count;128:16::::::::DBCAM9 value, raw count;144:16::::::::DBCAM10 value, raw count
2115;0:16::::::::DBCAM1 odometer, raw count;16:16::::::::DBCAM2 odometer, raw count;32:16::::::::DBCAM3 odometer, raw count;48:16::::::::DBCAM4 odometer, raw count;64:16::::::::DBCAM5 odometer, raw count;80:16::::::::DBCAM6 odometer, raw count;96:16::::::::DBCAM7 odometer, raw count;112:16::::::::DBCAM8 odometer, raw count;128:16::::::::DBCAM9 odometer, raw count;144:16::::::::DBCAM10 odometer, raw count
=765/766///*
2101;0:16::::::::Charge count at 100 v;16:16::::::::Charge count at 200 v
=773/774///*
21A1;64:8:0.01378952::12:cv::::Front left tire pressure;64:8:0.01379::12:v::::Front left pressure;72:8::-50:4:c::::Front left tire temperature
21A2;64:8:0.01378952::12:v::::Rear right tire pressure;64:8:0.01379::12:v::::Rear right pressure;72:8::-50:4:::::Rear right tire temperature
21A3;64:8:0.01378952::12:v::::Rear left tire pressure;64:8:0.01379::12:v::::Rear left pressure;72:8::-50:4:::::Rear left tire temperature
21A4;64:8:0.01378952::12:v::::Spare tire pressure;64:8:0.01379::12:v::::Spare tire pressure;72:8::-50:4:::::Spare tire temperature
21A5;64:8:0.01378952::12:v::::Front right tire pressure;64:8:0.01379::12:v::::Front right pressure;72:8::-50:4:::::Front right tire temperature
21A8;120:8:0.01378952::12:::::Tire #1 pressure;128:8:0.01378952::12:::::Tire #2 pressure;136:8:0.01378952::12:::::Tire #3 pressure;144:8:0.01378952::12:::::Tire #4 pressure;160:8::-50:4:::::Tire #1 temperature;168:8::-50:4:::::Tire #2 temperature;176:8::-50:4:::::Tire #3 temperature;184:8::-50:4:::::Tire #4 temperature
=784/785///*
2101;0:16:0.01::16:c::::Front left wheel speed sensor;16:16:0.01::16:c::::Front right wheel speed sensor;32:16:0.01::16:c::::Rear left wheel speed sensor;48:16:0.01::16:c::::Rear right wheel speed sensor
2154;24:16:25.6::6:c::::Odometer
=796/797///*
2120;0:8::-128:2:::::Power steering, motor, current;8:8::-128:2:::::Power steering, motor, current, unlimited, target;16:8::-128:2:::::Power steering, motor, current, target
=7B6/7B7///*
2113;7:1:::7:c::::Ignition 1;8:16:0.015625::3:c::::Module voltage;24:16:0.015625::3:c::::External voltage
2130;16:24:0.1::6:c::::Mileage
2101;0:8::::::::4WD mode;40:8:0.012:::::::Center coupling current
2104;0:16:0.5:-2048:15:::::Steering angle;16:16:0.5:-2048::::::Steering speed;32:8::::::::Steering status
2105;0:8:0.390625::1:::::Accelerator position;8:16:::17:::::Engine RPM
2107;0:16:0.5::17:::::Front left wheel rotation;16:16:0.5::17:::::Front right wheel rotation;32:16:0.5::17:::::Rear left wheel rotation;48:16:0.5::17:::::Rear right wheel rotation;64:16:0.01::16:::::Front left wheel speed;80:16:0.01::16:::::Front right wheel speed;96:16:0.01::16:::::Rear left wheel speed;112:16:0.01::16:::::Rear right wheel speed
210A;0:16:0.01:-327.68::::::Yaw rate;16:8:0.1:-12.8:26:::::Lateral acceleration;24:8:0.1:-12.8:26:::::Longitudinal acceleration
210D;7:1:::7:::::Brake status;15:1:::7:::::Parking brake;16:8::::::::Ignition status;24:8:0.1::3:::::Accessory voltage;39:1:::7:::::Ignition-off draw fuse;40:24:0.1::6:::::Odometer;64:8:0.5:-40:4:::::Ambient air temperature;72:8:::21:::::Ignition off time
2116;8:8:0.125:-16:15:::::Steering angle sensor
=7E0/7E8///
2101;0:8:0.07058824::3:c::::Battery voltage;8:8:2::16:c::200::Vehicle speed;16:16:0.125::17:c::8000::Crank angle sensor;32:8:7.843137::17:c::::Target idle RPM
2102;0:8::-40:4:cv::120::Intake air temperature;0:8::::v::::Engine block 2102 byte 0, raw;8:8::-40:4:cv::::Engine coolant temperature;8:8::::v::::Engine block 2102 byte 1, raw;16:8:0.01329654::12:cv::::Boost pressure;16:8::::v::::Engine block 2102 byte 2, raw
2103;0:16:0.001953125::9:c::126::Manifold pressure;16:8:0.01960784::3:c::::Air flow sensor voltage;32:8:0.3921569::1:c::::Engine load
2104;0:8:0.01960784::3:c::::Main throttle position;8:8:0.01960784::3:c::::Sub throttle position;16:8:0.01960784::3:c::::Target main throttle position;24:8:0.01960784::3:c::::Main accelerator position;32:8:0.01960784::3:c::::Sub accelerator position
2105;0:8::-20::c::::Ignition advance;8:8:0.25::22:c::::Injector drive time
2107;8:8:0.3921569:-50.19608:1:c::::Short term fuel correction;16:8:0.3921569:-50.19608:1:c::::Long term fuel correction
2108;8:8:0.3529412:::c::::Detonation retard;16:8:0.3921569::1:c::::Detonation control learned
2109;0:16:0.0007629394:-2.5:3:c::::Accelerator pedal closed position learning, main
210A;16:8:0.625:-80:15:c::::Variable valve timing phase angle
210E;0:8:0.3922::1:c::::Cooling fan duty
210F;0:8:0.3921569::1:c::::Purge valve control
2110;0:8:5:-200:4:cv::::Exhaust gas temperature;0:8::::cv::::Exhaust gas temperature, raw byte;8:8:5:-200:4:c::::Catalyst temperature;16:8:5:-200:4:c::::Diesel particulate filter temperature;24:8:0.5:-10:9:c::::Diesel particulate filter differential pressure;40:8:5:-200:4:c::::Exhaust thermistor temperature
2111;8:8:10::6:c::::Diesel particulate filter soot accumulation for distance 1;16:8:0.05:::c::::Diesel particulate filter soot load, summation method;24:8:0.05:::c::::Diesel particulate filter soot pressure method, g/l
2112;0:16:0.001953125::3:c::5::Target throttle control;16:8:0.3921569::1:c::::Throttle control servo
2115;0:24:::6:c::::Diesel particulate filter odometer;24:8:::13:c::::Diesel particulate filter soot;32:8:10:-400:4:c::::Diesel particulate filter, maximum temperature 1
211A;0:8:0.3921569::1:c::::Calculated load;8:8:0.3921569::1:c::::Absolute load
211D;0:1:::7:c::::Idle status;1:1:::7:c::::Cranking signal;4:1:::7:c::::Off condition;6:1:::7:c::::Neutral status;15:1:::7:c::::Ignition switch;30:1:::7:c::::Normal brake closed status;31:1:::7:c::::Brake switch
211E;2:1:::7:c::::Engine control relay;5:1:::7:c::::Throttle control relay;6:1:::7:c::::Fuel pump relay;7:1:::7:c::::A/C compressor relay
2128;16:8:10:-400:4:c::::Diesel particulate filter, maximum temperature, previous;24:8:10:-400:4:c::::Diesel particulate filter, maximum temperature 3;32:8:10:-400:4:c::::Diesel particulate filter, maximum temperature 4;40:8:10:-400:4:c::::Diesel particulate filter, maximum temperature 5
2142;32:8::1::c::::Small injection quantity learning
2143;0:8:0.1::13:c::::Fuel injection volume control, cylinder 1;8:8:0.1::13:c::::Fuel injection volume control, cylinder 2;16:8:0.1::13:c::::Fuel injection volume control, cylinder 3
2146;16:8::-40:4:c::::Battery temperature
2147;8:8:0.3922::1:c::::Exhaust gas recirculation valve duty
2149;32:8::-40:4:c::::Fuel temperature
214A;0:8:0.5::13:c::::Cycle consumption
214B;0:8::-128::c::::Main injection timing;8:8:0.1::22:c::::Fuel injection interval
214C;8:8:10.00016::12:c::::Fuel rail pressure
214E;24:1:::7:c::::A/C compressor
2151;0:8:0.5::14:cv::::Injection qty;0:8:0.5:::cv::::Injection quantity
2159;0:8::::c::::Particulate filter regeneration
215B;16:8:5:-200:4:c::::Exhaust gas temperature after DPF;24:8:10:-400:4:c::::Diesel particulate filter, maximum temperature 2
21A8;8:8:::1:c::::Cooling fan duty
21C2;24:8:7.843125::12:::::Fuel rail pressure;32:8:0.3922::1:::::Fuel rail valve duty;48:8:0.3922::13:::::Injection qty;88:8::-40:4:::::Fuel temperature
21C3;72:8:0.3922::1:::::Exhaust gas recirculation valve duty
21C4;24:8:0.01176494::12:::::Boost pressure
21C5;0:8:0.3922::1:::::Particulate filter load
=7E1/7E9///
2101;0:8::::::::Transmission block 2101 byte 0, raw;8:8::::::::Transmission block 2101 byte 1, raw;16:8::::::::Transmission block 2101 byte 2, raw;24:8:0.09189708:-5.878472:12:cv::::Primary pressure;24:8::::v::::Transmission block 2101 byte 3, raw
2102;8:16:0.5::17:c::::Input speed;24:16:0.5::17:c::::Output speed;40:8::-40:4:c::::Transmission fluid temperature;64:8::-51:17:c::::Slip speed
2103;0:8:32:-64:17:c::::Primary pulley speed;0:16::::c::::Transmission read 2103, raw;8:8:64:-128:17:c::::Secondary pulley speed;16:8:::17:sc::::Sleep revolution;16:16::::::::Transmission block 2103 word 1, raw;24:8:::17:sc::::Slip speed;32:8:0.01:::c::::Current gear ratio;32:16::::::::Transmission block 2103 word 2, raw;40:8:6.4::20:sc::::Real engine torque;48:16::::::::Transmission block 2103 word 3, raw;56:8:6.4::20:sc::::Input torque;64:8:0.01560784:::c::::Torque ratio;64:16::::::::Transmission block 2103 word 4, raw;72:8::-55:4:c::::Transmission fluid temperature;88:8:0.2501::12:c::::Secondary pressure;96:8:0.2501::12:c::::Primary pressure;104:8::::c::::Transmission temperature sensor count
2104;0:8::::c::::Current gear;0:16::::c::::Transmission read 2104, raw;8:8:0.01:::cv::::Target gear ratio;8:8::::v::::Transmission block 2104 byte 1, raw;16:8::::::::Transmission block 2104 byte 2, raw;24:8:0.02470588::13:cv::::Line pressure;24:8::::v::::Transmission block 2104 byte 3, raw
2105;0:16:::23:cv::::Lock-up solenoid output current;0:16::::v::::Transmission block 2105 word 0, raw;16:16::::::::Transmission block 2105 word 1, raw;32:16::::::::Transmission block 2105 word 2, raw;48:16:::23:cv::::Lock-up solenoid monitor current;48:16::::v::::Transmission block 2105 word 3, raw;64:16::::::::Transmission block 2105 word 4, raw;80:16::::::::Transmission block 2105 word 5, raw;96:16::::::::Transmission block 2105 word 6, raw;107:1:::7:c::::Lock-up/select changeover solenoid output;112:16::::::::Transmission block 2105 word 7, raw;115:1:::7:c::::Lock-up/select changeover solenoid monitor;128:16::::::::Transmission block 2105 word 8, raw;144:16::::::::Transmission block 2105 word 9, raw;160:16::::::::Transmission block 2105 word 10, raw;176:16::::::::Transmission block 2105 word 11, raw
2106;0:16::::::::Transmission block 2106 word 0, raw;3:1:::7:c::::Sport mode selected;12:1:::7:c::::Paddle shift mode;16:8::1::c::::Gear number;16:16::::::::Transmission block 2106 word 1, raw;32:16::::::::Transmission block 2106 word 2, raw;48:16::::::::Transmission block 2106 word 3, raw;64:16::::::::Transmission block 2106 word 4, raw;80:16::::::::Transmission block 2106 word 5, raw;96:16::::::::Transmission block 2106 word 6, raw;112:16::::::::Transmission block 2106 word 7, raw;128:16::::::::Transmission block 2106 word 8, raw;144:16::::::::Transmission block 2106 word 9, raw;160:16::::::::Transmission block 2106 word 10, raw;176:16::::::::Transmission block 2106 word 11, raw
2107;0:1:::7:c::::Drive selected;0:16::::::::Transmission block 2107 word 0, raw;1:1:::7:c::::Neutral selected;2:1:::7:c::::Reverse selected;3:1:::7:c::::Park selected;4:1:::7:c::::Brake pedal;5:1:::7:c::::Low selected;7:1:::7:c::::Accelerator pedal;16:16::::::::Transmission block 2107 word 1, raw;17:1:::7:c::::Stability control actuator signal;19:1:::7:c::::Traction control actuator signal;23:1:::7:c::::Anti-lock brake actuator signal;32:16::::::::Transmission block 2107 word 2, raw;48:16::::::::Transmission block 2107 word 3, raw;64:16::::::::Transmission block 2107 word 4, raw;80:16::::::::Transmission block 2107 word 5, raw;96:16::::::::Transmission block 2107 word 6, raw;112:16::::::::Transmission block 2107 word 7, raw;128:16::::::::Transmission block 2107 word 8, raw;144:16::::::::Transmission block 2107 word 9, raw;160:16::::::::Transmission block 2107 word 10, raw;176:16::::::::Transmission block 2107 word 11, raw;192:16::::::::Transmission block 2107 word 12, raw;208:16::::::::Transmission block 2107 word 13, raw;224:16::::::::Transmission block 2107 word 14, raw;240:16::::::::Transmission block 2107 word 15, raw;256:16::::::::Transmission block 2107 word 16, raw;272:16::::::::Transmission block 2107 word 17, raw;288:16::::::::Transmission block 2107 word 18, raw
2110;32:16:0.1666667::13:c::::Operating time;192:16::::c::::Fluid degradation, output 3;224:16::::c::::Fluid degradation
2133;0:8::-50:4:c::::Transmission temperature
21A5;0:16::-50:4:::::Clutch 1 temperature;0:32::::c::::Transmission read 21A5, raw;16:16::-50:4:::::Clutch 2 temperature
21A6;0:16:::17:::::Clutch 1 slip speed;0:32::::c::::Transmission read 21A6, raw
=7E2/7EA///
2103;104:8:::12:::::Brake pressure
2124;24:1::::::::Selector in p;25:1::::::::Selector in r;26:1::::::::Selector in n;27:1::::::::Selector in d;28:4::::::::Regenerative braking level
=DA15F1/18DAF115///
221105;0:8:0.02::3:c::::Exhaust gas recirculation temperature sensor voltage
221111;0:8::-50:4:c::::Fuel temperature
221114;0:8:0.04::3:c::::Fuel level input
221115;0:8:0.02::3:c::::EVAP pressure sensor voltage
22111F;0:8::-50:4:c::::Engine oil temperature
221207;0:16:0.0004882812::22:c::::Base injection timing
22120C;0:16:0.0003051804::3:c::::Fuel pressure sensor voltage
22120D;0:16:0.005::3:c::::Accelerator pedal position sensor 1 voltage
22120E;0:16:0.005::3:c::::Accelerator pedal position sensor 2 voltage
22120F;0:16:0.005::3:c::::Throttle position sensor 1 voltage
221210;0:16:0.005::3:c::::Throttle position sensor 2 voltage
22121F;0:16:0.005::3:c::::Roll-over sensor voltage
224000;0:8:0.0732::3:c::::Engine control module voltage
224002;0:8:25::17:c::::Engine speed
22403B;0:8::-40:4:::::Fuel temperature
22408F;0:8:1.3332::9:::::Boost pressure, actual
224093;0:8:4::9:::::Engine oil pressure
224500;0:8:5:-200:4:::::Exhaust gas temperature sensor 0;8:8:5:-200:4:::::Exhaust gas temperature sensor 1;16:8:5:-200:4:::::Exhaust gas temperature sensor 2;24:8:5:-200:4:::::Exhaust gas temperature sensor 3;32:8:5:-200:4:::::Exhaust gas temperature sensor 4;40:8:0.5:-10:9:::::Diesel particulate filter differential pressure
224501;0:8:0.1::13:::::Fuel injection amount, pilot 1;8:8:0.1::13:::::Fuel injection amount, pilot 2;16:8:0.1::13:::::Fuel injection amount, pilot 3
224502;0:8:0.5::13:::::Final fuel injection amount;8:8:0.5::13:::::Fuel injection amount at startup;16:8:0.5::13:::::Injection amount, smoke limit;24:8:0.1::13:::::Fuel injection amount, pilot
224503;0:8:0.01:-1.28:22:::::Fuel quantity correction, cylinder 1;8:8:0.01:-1.28:22:::::Fuel quantity correction, cylinder 2;16:8:0.01:-1.28:22:::::Fuel quantity correction, cylinder 3;24:8:0.01:-1.28:22:::::Fuel quantity correction, cylinder 4
224506;0:8:::1:::::Turbocharger, target position;8:8:1.3332::9:::::Boost pressure target;16:8:::1:::::Turbocharger, actual position
224507;0:8:0.5::13:::::Fuel injection amount, main;8:8:0.1::13:::::Fuel injection amount, after;16:8:0.1::13:::::Fuel injection amount, post 1;24:8:0.1::13:::::Fuel injection amount, post 2;32:8:0.1::13:::::Fuel injection amount, post 3
224510;0:16:0.001::22:::::Fuel injection duration, pilot;16:16:0.001::22:::::Fuel injection duration, main
22451D;0:16:0.001::22:::::Engine speed deviation time 1;16:16:0.001::22:::::Engine speed deviation time 2
22451E;0:16:0.001::22:::::Engine speed deviation time 3;16:16:0.001::22:::::Engine speed deviation time 4
224522;0:8:::13:::::Fuel pressure
22452B;0:8:0.5:-10:9:::::Diesel particulate filter differential pressure 2
224534;0:8::-40:4:::::Oil temperature
224535;0:8:10::9:::::Fuel pressure, low
224539;0:8:::13:::::Target common rail fuel pressure
22454C;0:8:10::6:::::Distance since last DPF regeneration;8:8:0.05::28:::::Diesel particulate filter soot accumulation;16:16:0.01:::::::Diesel particulate filter regeneration total count;32:8:10::6:::::Diesel particulate filter regeneration request mileage;40:8:0.05::28:::::Regeneration request soot deposit
=DA18F1/18DAF118///
221105;0:8:0.02::3:c::::Exhaust gas recirculation temperature sensor voltage
221115;0:8:0.02::3:c::::EVAP pressure sensor voltage
22111F;0:8::-50:4:c::::Engine oil temperature
222170;232:8::-40:4:c::::Transmission fluid temperature
221111;0:8::-50:4:::::Fuel temperature
221114;0:8:0.04::3:::::Fuel level input
221207;0:16:0.0004882812::22:::::Base injection timing
22120C;0:16:0.0003051804::3:::::Fuel pressure sensor voltage
22120D;0:16:0.005::3:::::Accelerator pedal position sensor 1 voltage
22120E;0:16:0.005::3:::::Accelerator pedal position sensor 2 voltage
22120F;0:16:0.005::3:::::Throttle position sensor 1 voltage
221210;0:16:0.005::3:::::Throttle position sensor 2 voltage
22121F;0:16:0.005::3:::::Roll-over sensor voltage
22150D;0:16:0.125::17:::::Engine speed;16:16:0.125::1:::::Throttle pedal sensor;32:16:0.5:-400:20:::::Static engine torque
22150E;8:16:0.5::17:::::Input shaft speed;24:16:0.5::17:::::Output shaft speed;40:8::-50:4:::::Transmission fluid temperature, pipe;48:8::-50:4:::::Transmission fluid temperature, pan;56:8:2.8::16:::::Vehicle speed;72:8::::::::Gear
22150F;7:1:::7:::::Lock-up solenoid;8:8:0.3921569::1:::::Lock-up control solenoid duty;16:8:0.3921569::1:::::Line pressure control solenoid duty;24:8:0.3921569::1:::::Linear solenoid 1 duty;32:8:0.3921569::1:::::Linear solenoid 2 duty;40:8:0.3921569::1:::::Linear solenoid 3 duty;48:8:0.3921569::1:::::Linear solenoid 4 duty;56:8:0.3921569::1:::::Electromagnetic oil pump duty
=DA2DF1/18DAF12D///
224B00;0:16:0.01::16:c::::Front left wheel speed
224B01;0:16:0.01::16:c::::Front right wheel speed
224B02;0:16:0.01::16:c::::Rear left wheel speed
224B03;0:16:0.01::16:c::::Rear right wheel speed"""
    const val SUBARU_0 = """=745/74D///
22106E;0:8:0.05::32:c::::Climate power, charging control
2210D1;0:8::::c:::65:Control system mode
2210D4;0:16:0.01:-327.68:32:c::::Battery charging power
221619;0:16:0.01:-327.68:32:c::::AC target power;16:8::::c:::66:Charger operation status;24:16:0.01:-327.68:2:c::::AC current limit
22161C;0:8::::c:::67:Charger supply voltage type
22161D;0:16:0.005::32:c::::Charger input power
22161E;0:16:0.005::32:c::::Charger output power;16:16:0.005::32:c::::Charger output power, target
221625;14:1:::25:c::::Charging lid open
221665;0:8:0.01::32:c::::AC usable power
221666;0:8::::c::::DC high level communication state
221667;0:8::::c::::Charge stop request code
221669;0:8::::c::::Plug-in switch status
22166A;0:16:0.01::32:c::::DC charger maximum power
22166B;0:16:::3:c::::DC charger present voltage
22166C;0:16:::2:c::::DC charger present current
22166D;0:16:::2:c::::Target charging current
221679;0:16:::2:c::::DC charger maximum current
221681;0:16:::3:c::::DC charger maximum voltage
221684;0:8::::c:::68:AC charging operation status
221688;0:8::::c::::Last charge outcome code
221692;15:1:::25:c::::Cabin mode active while parked
2216A1;0:16:0.01::32:sc::::Minimum permission power
221738;0:8:::1:c::100::State of charge, charging control
221739;0:8:::1:c::100::Displayed HV battery charge
=746/74E///
221032;0:8:5::15:sc::::Steering wheel angle, v2
=747/74F///
220103;0:8::::c:::63:Odometer unit;8:24::::c::::Odometer, in the cluster's unit
22182E;0:16:0.000076295109::3:c::::HV battery module 01 voltage;16:16:0.000076295109::3:c::::HV battery module 02 voltage
221D3E;0:16:0.01::5:c::::Full charge capacity 1;16:16:0.01::5:c::::Full charge capacity 2;32:16:0.01::5:c::::Full charge capacity 3;48:16:0.01::5:c::::Full charge capacity 4;64:16:0.01::5:c::::Full charge capacity 5;80:16:0.01::5:c::::Full charge capacity 6;96:16:0.01::5:c::::Full charge capacity 7;112:16:0.01::5:c::::Full charge capacity 8
221F5B;0:8:0.3921569::1:c::::State of charge, battery ECU
=750/758//2A/2A*
2116;0:8::-40:4:c::::Rear left tire temperature;8:8::-40:4:c::::Front right tire temperature;16:8::-40:4:c::::Front left tire temperature;24:8::-40:4:c::::Rear right tire temperature;32:8::-40:4:c::::Spare tire temperature
221004;0:8::-40:4:c:-30:100::Front right tire temperature;8:8::-40:4:c:-30:100::Front left tire temperature;16:8::-40:4:c:-30:100::Rear right tire temperature;24:8::-40:4:c:-30:100::Rear left tire temperature
221005;8:8:0.01671457:-0.3927924:12:c:0:::Rear left tire pressure;24:8:0.01671457:-0.3927924:12:c:0:::Front left tire pressure;40:8:0.01671457:-0.3927924:12:c:0:::Rear right tire pressure;56:8:0.01671457:-0.3927924:12:c:0:::Front right tire pressure
222021;0:8::::c:::69:Tire 1 position;8:8::::c:::69:Tire 2 position;16:8::::c:::69:Tire 3 position;24:8::::c:::69:Tire 4 position
2115;0:8:0.01724138:-0.5:12:::::Front left tire pressure, variant 2;8:8:0.01724138:-0.5:12:::::Front right tire pressure, variant 2;16:8:0.01724138:-0.5:12:::::Rear left tire pressure, variant 2;24:8:0.01724138:-0.5:12:::::Rear right tire pressure, variant 2;32:8:0.01724138:-0.5:12:::::Spare tire pressure, variant 2
2130;0:8:0.01724138:-0.5:12:::::Front left tire pressure;8:8:0.01724138:-0.5:12:::::Front right tire pressure;16:8:0.01724138:-0.5:12:::::Rear left tire pressure;24:8:0.01724138:-0.5:12:::::Rear right tire pressure;32:8:0.01724138:-0.5:12:::::Spare tire pressure
=753/75B///
221022;0:8:0.01378952::12:c::::Front left tire pressure;8:8:0.01378952::12:c::::Front right tire pressure;16:8:0.01378952::12:c::::Rear right tire pressure;24:8:0.01378952::12:c::::Rear left tire pressure
221028;0:24::::c::::Tire 1 id;24:24::::c::::Tire 2 id;48:24::::c::::Tire 3 id;72:24::::c::::Tire 4 id
=7A2/7AA///
220005;0:8::-40:4:c::::Coolant temperature
22003C;0:16:::4:c::::Exhaust gas temperature, catalyst inlet
2210A1;0:8:0.02::3:cv::::Mass airflow sensor voltage;0:8::::cv::::Body module 10A1 raw value
2210A4;0:8:0.256::22:c::::Fuel injector #2 pulse width
2210A5;0:16:2::6:c::::Odometer
2210A6;0:8:0.3921569::1:c::::Accelerator pedal position
2210AB;0:8:::1:c::200::Radiator fan control
2210AC;0:8:0.3921569::1:c::::Primary boost control
2210AE;0:8:0.3921569::1:c::::Canister purge control valve duty cycle
2210B1;0:8::::c::::Exhaust gas recirculation steps
2210B2;0:8:::1:c::::Alternator duty
2210B3;0:8:0.3921569::1:c::::Fuel pump duty
2210B4;0:8::-50:15:c::::Intake VVT advance angle right
2210B5;0:8::-50:15:c::::Intake VVT advance angle left
2210B6;0:8:0.3921569::1:c::::Oil control valve duty right
2210B7;0:8:0.3921569::1:c::::Oil control valve duty left
2210BE;0:8:0.007803922:::c::::A/F sensor #1
2210D2;0:8:0.1560784:-10:11:c::29::Electric waste gate valve position sensor learning value at fully-clos
2210D3;0:16:0.0006103609:-10:11:c::::Electric waste gate valve request position value
2210D4;0:16:0.0006103609:-10:11:c::::Electric waste gate valve actual position value
2210DE;0:8:0.784:-100:1:c::::Throttle motor duty
2210E3;0:8:::16:c::::Cruise speed, set
2210E5;0:16:2::6:c::::Odometer
2210E6;0:16:0.01::13:c::::Fuel tank air pressure
2210E8;0:8:0.3921569::1:c::::Oil supply value, duty right
2210E9;0:8:0.3921569::1:c::::Oil supply value, duty left
2210EE;0:8:0.3921569::1:c::::Exhaust OCV duty right
2210EF;0:8:0.3921569::1:c::::Exhaust OCV duty left
22110B;0:8::::c::::Roughness monitor #1
22110C;0:8::::c::::Roughness monitor #2
22110D;0:8::::c::::Roughness monitor #3
22110E;0:8::::c::::Roughness monitor #4
221116;0:16::::c::::Final injection amount
221118;0:8:::9:c::50::Target intake manifold pressure
22111F;0:8::-40:4:c::::Inlet air temperature, after air filter
221121;0:16:0.25::17:c::::Target engine speed
22112D;0:8:::22:cv::::Quantity correction cylinder #1;0:8:0.01:-1:22:v::::Quantity correction cylinder #1
221135;0:8::-128:23:c::::12V battery current
221136;0:8::-40:4:cv::::12V battery temperature;0:8::::cv::::12V battery temperature raw
221158;0:8:::22:cv::::Micro-quantity-injection final learning value #1 cylinder #1;0:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #1 cylinder #1;8:8:::22:cv::::Micro-quantity-injection final learning value #2 cylinder #1;8:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #2 cylinder #1;16:8:::22:cv::::Micro-quantity-injection final learning value #3 cylinder #1;16:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #3 cylinder #1;24:8:::22:cv::::Micro-quantity-injection final learning value #4 cylinder #1;24:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #4 cylinder #1;32:8:::22:cv::::Micro-quantity-injection final learning value #5 cylinder #1;32:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #5 cylinder #1
22115A;0:8:::22:cv::::Micro-quantity-injection final learning value #1 cylinder #3;0:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #1 cylinder #3;8:8:::22:cv::::Micro-quantity-injection final learning value #2 cylinder #3;8:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #2 cylinder #3;16:8:::22:cv::::Micro-quantity-injection final learning value #3 cylinder #3;16:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #3 cylinder #3;24:8:::22:cv::::Micro-quantity-injection final learning value #4 cylinder #3;24:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #4 cylinder #3;32:8:::22:cv::::Micro-quantity-injection final learning value #5 cylinder #3;32:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #5 cylinder #3
2211D0;0:8:::15:c::::Knocking signal
22122F;0:8::::c::::Clutch switch
221230;0:8::::c::::Stop light switch
221231;0:8::::c::::Cruise control set/coast switch
221232;0:8::::c::::Cruise control resume/accelerate switch
221233;0:8::::c::::Brake switch
221234;0:8::::c::::Cruise control main toggle switch
22124A;0:8::::c::::Cruise control cancel switch
22124C;0:8::::c::::Oil level switch
221254;0:8::::c::::Injector learning switch
22129C;0:16:10::22:c::::Engine starting time
2212ED;0:16:0.01::36:cv::::Mass air flow, average;0:16:0.01::36:cv::5::Mass air flow average
221314;0:16:0.25::17:c::::Cylinder monitor #1
221315;0:16:0.25::17:c::::Cylinder monitor #2
221316;0:16:0.25::17:c::::Cylinder monitor #3
221317;0:16:0.25::17:c::::Cylinder monitor #4
221321;0:16:0.001::3:c::::Battery terminal voltage
221322;0:32:0.001:-2000:2:c::::Battery charge/discharge current
221323;0:16:0.5:-40:4:c::::Estimated battery temperature
221324;0:16:0.1::1:c::100::Remaining battery capacity
220023;0:16:::9:v::::Fuel rail pressure;0:16:10::9:v::::Fuel rail pressure
22003E;0:16:::4:::::Exhaust gas temperature at DPF inlet
2210A7;0:8::-40:4:::::Fuel temperature
22111B;0:8::-50:15:::::Exhaust gas recirculation target valve opening angle
22111C;0:8::-50:15:::::Exhaust gas recirculation valve opening angle
22112A;0:16:5::6:::::Mileage after injector learning
22112B;0:16:5::6:::::Mileage after injector replacement
22112C;0:8::::::::Interior heater
22112E;0:8:::22:v::::Quantity correction cylinder #2;0:8:0.01:-1:22:v::::Quantity correction cylinder #2
22112F;0:8:::22:v::::Quantity correction cylinder #3;0:8:0.01:-1:22:v::::Quantity correction cylinder #3
221130;0:8:::22:v::::Quantity correction cylinder #4;0:8:0.01:-1:22:v::::Quantity correction cylinder #4
221149;0:8:::1:::::Cumulative ash ratio
22114A;0:8:::9:::::Pressure difference between DPF inlet and outlet
22114B;0:8:5:-40:4:::::Estimated catalyst temperature
22114C;0:8:5:-40:4:::::Estimated DPF temperature
22114D;0:8:::1:::::Soot accumulation ratio
22114E;0:8:::1:::::Oil dilution ratio
221155;0:8:100::6:::::Estimated distance to oil change
221156;0:16:::6:::::Running distance since last DPF regeneration
221157;0:16::::::::Diesel particulate filter regeneration count
221159;0:8:::22:v::::Micro-quantity-injection final learning value #1 cylinder #2;0:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #1 cylinder #2;8:8:::22:v::::Micro-quantity-injection final learning value #2 cylinder #2;8:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #2 cylinder #2;16:8:::22:v::::Micro-quantity-injection final learning value #3 cylinder #2;16:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #3 cylinder #2;24:8:::22:v::::Micro-quantity-injection final learning value #4 cylinder #2;24:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #4 cylinder #2;32:8:::22:v::::Micro-quantity-injection final learning value #5 cylinder #2;32:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #5 cylinder #2
22115B;0:8:::22:v::::Micro-quantity-injection final learning value #1 cylinder #4;0:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #1 cylinder #4;8:8:::22:v::::Micro-quantity-injection final learning value #2 cylinder #4;8:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #2 cylinder #4;16:8:::22:v::::Micro-quantity-injection final learning value #3 cylinder #4;16:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #3 cylinder #4;24:8:::22:v::::Micro-quantity-injection final learning value #4 cylinder #4;24:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #4 cylinder #4;32:8:::22:v::::Micro-quantity-injection final learning value #5 cylinder #4;32:8:0.005:-0.64:22:v::::Micro-quantity-injection final learning value #5 cylinder #4
221161;0:16:::23:v::::Individual pump difference learning value;0:16::-1000:23:v::::Individual pump difference learning value
221162;0:16:0.001::22:::::Final main injection period
22116A;0:16:::6:::::Distance since particulate filter warning
221189;0:8:0.005:::::::Oil dilution amount
2211A1;0:16::::::::Diesel particulate filter regeneration attempts
22124F;0:8::::::::Glow relay switch
221251;0:8::::::::Sub fuel pump relay switch
22125B;0:8::::::::Diesel particulate filter active regeneration switch
22307A;0:8::-40:4::-34.44444:148.8889::Inlet air temperature
=7A3/7AB///
2210C8;0:8:0.5::1:c::::Lock up duty ratio
2210C9;0:8:0.5::1:c::::Transfer duty ratio
2210CB;0:8:32::17:c::::Turbine speed
2210D2;0:8::-50:4:c::::Continuously variable transmission temperature
221138;0:16:::17:c::::Secondary pulley speed
22113A;0:16:0.000390631::13:c::::Actual secondary pressure
22113B;0:16:::23:c::::Secondary set current
22113C;0:16:::23:c::::Secondary actual current
22113D;0:8:0.00390631:::c::::Target gear ratio
22113E;0:16:0.00390631:::c::::Actual gear ratio
221141;0:16:0.000390631::13:c::::Actual primary pressure
221146;0:16:::17:c::::Primary pulley speed
221147;0:16:::17:c::::Front wheel speed
2212B1;0:16:0.000390631::13:c::::Actual line pressure
2212B2;0:16:::23:c::::Lin. solenoid actual current
2212B4;0:16:::23:c::::All-wheel drive solenoid set current
2212B5;0:16:::23:c::::All-wheel drive solenoid actual current
=7B0/7B8///
2103;0:8:1.28::16:c::::Rear left wheel speed;8:8:1.28::16:c::::Front right wheel speed;16:8:1.28::16:c::::Front left wheel speed;24:8:1.28::16:c::::Rear right wheel speed
2147;0:8:0.02::18:sc:-2.5:2.5::Lateral g;8:8:0.02::18:sc:-2.5:2.5::Longitudinal g;16:8::-128:15:c::::Yaw rate;24:16:0.1:-3276.8:15:c::::Steering wheel angle
221006;0:8::-80:4:c:-20:100::Master cylinder sensor temperature
221024;0:16:0.05625::16:cv::::Front right wheel speed;0:16::::cv::::Front right wheel speed
221025;0:16:0.05625::16:cv::::Front left wheel speed;0:16::::cv::::Front left wheel speed
221026;0:16:0.05625::16:cv::::Rear right wheel speed;0:16::::cv::::Rear right wheel speed
221027;0:16:0.05625::16:cv::::Rear left wheel speed;0:16::::cv::::Rear left wheel speed
221029;0:16:::15:sc::::Steering wheel angle
221045;0:8::::c:::45:Parking brake actuator status
22104C;0:8:::11:c::::Brake pedal stroke
=7C0/7C8///
2129;0:8:0.5::14:c::::Fuel level, volume
=7C4/7CC///
221001;0:16:0.01::4:sc::::Cabin temperature
221002;0:16:0.01::4:sc::::Ambient temperature, climate
221036;0:8::::c::::Climate set point code
221086;0:16::::c::::Electric heater power count
222801;0:8::::c::7::Blower level
=7D2/7DA///
220103;0:8::::c:::63:Odometer unit;8:24::::c::::Odometer, in the cluster's unit
221004;0:8::::c:::70:Drive mode
221060;0:8:0.5::1:c::100::Accelerator pedal position
221061;0:8::::c:::71:Shift position
22106C;8:8:0.5::1:c::100::Maximum HV battery charge;16:8:0.5::1:c::100::Minimum HV battery charge
22106E;0:8:0.05::32:c::::Climate power
221075;0:16:0.01:-327.68:16:c::::Front right wheel speed;16:16:0.01:-327.68:16:c::::Front left wheel speed;32:16:0.01:-327.68:16:c::::Rear right wheel speed;48:16:0.01:-327.68:16:c::::Rear left wheel speed
221076;15:1:::25:c::::Ready to drive
221087;8:8::::c:::72:All-wheel drive mode
2210A1;0:16::-32768:17:c::::Motor RPM;48:16:0.125:-4096:20:c::::Motor torque
2210A2;0:16::-32768:20:c::::Rear motor torque, requested;48:16:0.125:-4096:20:c::::Rear motor torque
2210A6;0:8::-40:4:c::::Rear motor inverter, coolant temperature;16:8::-40:4:c::::Motor inverter, maximum temperature
2210B2;0:8::-40:4:c::100::Inverter coolant temperature
2215E5;0:8:0.5::5:c::::12V battery full charge capacity
2215E8;0:32:0.1::5:c::::12V battery charge, total;32:32:0.1::5:c::::12V battery discharge, total;80:16:::29:c::::Ready-on time, total
2215EE;0:8:0.31448:0.0125:3:c::::12V battery voltage
2215F7;0:16:0.0038147:-125:2:c::::12V battery current
2215F8;0:16:0.1:-40:4:c::::12V battery temperature
221609;0:16:0.1::3:c::100::HV battery charge voltage
221829;0:8::-50:4:c::::HV battery maximum temperature
22182A;0:8::-50:4:c::::HV battery minimum temperature
221F0D;0:8:::16:c::::Vehicle speed
221F46;0:8::-40:4:c::::Ambient temperature
221F49;0:8:0.3921569::1:c::::Accelerator pedal, position 1
221F4A;0:8:0.3921569::1:c::::Accelerator pedal, position 2
221F5B;0:8:0.3921569::1:c::::HV battery charge
221F9A;16:16:0.015625::3:c::::HV battery voltage;32:16:0.1::2:sc::::HV battery current
221FA6;0:32:0.1::6:c::::Odometer
221040;16:8::-40:4:::::Transaxle oil temperature
221F05;0:8::-40:4:::::Coolant temperature
=7E0/7E8///
2101;224:8::-40:4:c::::Engine oil temperature;304:8::-40:4:c::::Engine oil temperature
2121;8:8:::16:c::::Cruise control speed
2151;40:16:0.01::6:c::::Previous trip distance;56:8::-40:4:c::::Variable valve timing oil temperature;72:8::-40:4:c::::Engine oil temperature
220005;0:8::-40:4:c::::Coolant temperature
22002F;0:8:0.3921569::1:c::::Fuel level
22101E;0:16::::c::::Trip counter
2210A3;0:8:0.256::22:c::::Fuel injection 1 pulse width
2210AC;0:8:0.3921569::1:c::::Primary boost control
2210AF;0:8:0.02::3:c::::Tumble generator valve position sensor right
2210B0;0:8:0.02::3:c::::Tumble generator valve position sensor left
2210E5;0:16:2::6:c::::Odometer
2210E7;0:8::-40:4:c::::Engine oil temperature
2210EC;0:8::-50:15:c::::Exhaust VVT retard angle right
2210ED;0:8::-50:15:c::::Exhaust VVT retard angle left
2211BE;0:8::::c::::Intake VVT cleaning self-recovery counter
2211BF;0:8::::c::::Exhaust VVT cleaning self-recovery counter
22122F;0:8:0.3921569::1:c::::Clutch pedal position
221233;0:8:0.3921569::1:c::::Brake pedal position
221275;0:8:0.08::3:c::::Throttle motor voltage
221276;0:8:0.02::3:c::::Sub throttle sensor
221277;0:8:0.02::3:c::::Main throttle sensor
221278;0:8:0.02::3:c::::Sub accelerator sensor
221279;0:8:0.02::3:c::::Main accelerator sensor
221289;0:16:0.01::36:c::::Idle mass air flow
22128A;0:16:0.01:-300:36:c::::Idle mass air flow feedback correction
22128B;0:16:0.01:-300:36:c::::Idle speed control learning value
22128C;0:8:0.01::36:c::::Idle A/C load correction
22128D;0:8:0.01::36:c::::Electric load feedback value
22128E;0:16:0.01:-300:36:c::::Idle dirty throttle correction
22128F;0:8::-50:15:c::::Intake VVT advance, target angle right
221290;0:8::-50:15:c::::Intake VVT advance, target angle left
221291;0:8::-50:15:c::::Exhaust VVT retard, target angle right
221292;0:8::-50:15:c::::Exhaust VVT retard, target angle left
221295;0:8:0.7811765:-100:1:c::::Purge density learn value
221298;0:16:::17:c::::Transmission turbine speed
221299;0:8:::1:c::100::Transmission lock-up
2212CE;0:8:0.5:-40:4:c::::Ambient temperature for sensor signal
2212D1;0:8:0.5:-40:4:c::::Ambient temperature for control
221352;0:8:0.3921569::1:c::::Split ratio of fuel injection 1
221353;0:8:0.3921569::1:c::::Split ratio of fuel injection 2
221354;0:8:0.3921569::1:c::::Split ratio of fuel injection 3
221355;0:8:0.3921569::1:c::::Split ratio of fuel injection 4
221357;0:16:0.004::22:c::::Direct fuel injection time 1
221358;0:16:0.004::22:c::::Direct fuel injection time 2
221359;0:16:0.004::22:c::::Direct fuel injection time 3
22135A;0:16:0.004::22:c::::Direct fuel injection time 4
221149;0:8:::1:::::Cumulative ash ratio
221155;0:8:100::6:::::Estimated distance to oil change
22116A;0:16:::6:::::Distance since particulate filter warning
=7E1/7E9///
221017;0:8::-50:4:::::CVT fluid temperature
221045;0:8:0.5::1:::::Torque converter lock-up duty
221065;0:8:0.5::1:::::All-wheel drive transfer clutch duty
221067;0:8:32::17:::::Turbine speed
2211CB;0:16:32::17:::::Turbine revolution speed
22300E;0:16:::17:::::CVT primary pulley speed
2230D0;0:16:::17:::::CVT secondary pulley speed
2230DA;0:16:0.003921569:::::::CVT gear ratio, actual
2230F8;0:16:0.003921569:::::::CVT gear ratio, target
=7E3/7EB///
221021;0:8:0.5::1:::100::High voltage battery state of charge
22102A;0:16:0.5:-100:4:::::High voltage battery temperature 1
22102B;0:16:0.5:-100:4:::::High voltage battery temperature 2
22102C;0:16:0.5:-100:4:::::High voltage battery temperature 3
22102D;0:16:0.5:-100:4:::::High voltage battery intake air temperature
221143;0:16:0.1:-100:4:::::High voltage battery cell temperature estimated
=7E6/7EE///
221052;0:16:0.1::20:sc::::Drive motor torque output actual
221055;0:16:::30:sc::::Drive motor output power
221057;0:16:0.1::20:sc::::Drive motor torque target
221058;0:16:::17:sc::::Drive motor speed
221059;0:16:::17:sc::::Drive motor speed target
22105D;0:8:::20:sc::::Drive motor torque upper limit
22105E;0:8:::20:sc::::Drive motor torque lower limit
221063;0:16:0.25::3:c::::Drive motor inverter input HV sensor
221065;0:8::-50:4:c::::Inverter temperature estimated
221066;0:8::-50:4:c::::Drive motor inverter temperature a
221067;0:8::-50:4:c::::Drive motor inverter temperature b
221068;0:8::-50:4:c::::Drive motor inverter temperature c
22106D;0:8::-55:4:c::::Drive motor temperature a
22106E;0:8::-55:4:c::::Drive motor temperature b
22106B;0:8::-50:4:::::Transmission fluid temperature
221081;0:16:::17:::::High voltage battery cooling fan speed
221082;0:8:::1:::100::High voltage battery cooling fan duty, target
221084;0:32:::1:::100::High voltage battery cooling fan duty output
=7E7/7EF///
221037;0:8:0.1::3:c::::12V aux battery voltage
221039;0:8:0.1::3:c::::12V engine restart battery voltage
221077;0:8:0.5::1:c::100::12V engine restart battery soc
221079;0:8::-40:4:c::::12V engine restart battery temperature
222006;0:16:0.1:-1000:20:c::::Engine torque target
222012;0:16:0.1:-2000:2:c::::12V engine restart battery current
222014;0:8:0.5::1:c::100::12V engine restart battery soc control
222034;0:16:::17:c::::Electric oil pump speed
222035;0:8:0.0625::2:c::::Electric oil pump current
222061;0:8:1.6::20:c::::Engine torque upper
222062;0:16:0.1:-1000:20:c::::Engine torque actual
2220E2;0:8:0.5:-40:4:c::::12V aux battery temperature
221033;0:8:0.5::1:::100::High voltage battery state of charge
22107A;0:8:::1:::100::High voltage battery cooling fan duty, target
222009;0:16:0.1::3:::::High voltage battery total voltage
22200A;0:16:0.1:-200:2:::::High voltage battery current
22200C;0:16:::17:::::High voltage battery cooling fan duty, target
222021;0:8:0.5::1:::100::High voltage battery state of health
222022;0:8:0.5:-40:1:::::High voltage battery temperature max
222023;0:8:0.5:-40:1:::::High voltage battery temperature min
222024;0:8:0.5:-40:1:::::High voltage battery intake air temperature
222025;0:8:0.1::32:::::High voltage battery discharge power
222026;0:8:0.1::32:::::High voltage battery charge power"""
    const val SUZUKI_0 = """=261/661///*
2100;56:8:::16:::::Front right wheel speed;64:8:::16:::::Front left wheel speed;72:8:::16:::::Rear right wheel speed;80:8:::16:::::Rear left wheel speed;88:8:0.02:-2.56:18:::::Longitudinal acceleration;96:8:0.07843137::3:::::Supply voltage, brake controller;112:8:0.5:-64:15:::::Steering angle offset;136:8:100:-2000:9:::::Master cylinder pressure indication;144:8:0.02:-2.56:18:::::Lateral acceleration;176:16:0.25::17:::::Engine speed, brake controller;192:16:::15:s::::Steering wheel angle estimate;313:1:::7:::::Reverse gear selected;316:1:::7:::::Brake light relay;317:1:::7:::::Hill descent button;318:1:::7:::::Hill hold;319:1:::7:::::Hill descent braking;327:1:::7:::::Brake pedal switch;332:1:::7:::::Extended traction control flag;333:1:::7:::::Traction control braking;337:1:::7:::::Steering outside center band;340:1:::7:::::Stability control button pressed;342:1:::7:::::Stability control disabled by button;353:1:::7:::::Brake pump motor running;358:1:::7:::::Front left and rear right circuit closed;359:1:::7:::::Front right and rear left circuit closed
=263/663///*
2108;0:16::-32768::::::Stored steering center offset code;56:8:0.1176471::3:::::Power steering supply voltage;64:8:0.02431373::3:::::Steering torque sensor supply voltage;72:8:0.153:-19.584:20:::::Main steering sensor torque estimate;80:8:0.153:-19.584:20:::::Secondary steering sensor torque estimate;88:8:0.06125:-7.84:20:::::Steering assist control torque estimate;96:8:0.2::2:::::Steering motor target current;104:8:0.2::2:::::Steering motor measured current;112:8:::16:::::Vehicle speed, power steering
=271/671///*
2108;0:8::-40:4:::::Outside air temperature;8:8:0.078::3:::::Supply voltage estimate, body controller;32:8:0.01960784::3:::::Automatic light sensor voltage;160:8:::16:::::Vehicle speed, body controller;168:16:0.25::17:::::Engine speed, body controller
=700/708///
220103;0:8:::::::63:Odometer unit;8:24::::::::Odometer, in the cluster's unit
221002;0:16:0.0012207::3:::79::Battery voltage
221017;0:16:0.0003125::14:::20::Injection volume
221018;0:16:0.001::22:::::Injector port
221019;0:8:::::::64:Injection
22102A;0:8:0.3921569:-50:1:::::A/F ratio learned idle, bank 1;8:8:0.3921569:-50:1:::::A/F ratio learned low, bank 1;16:8:0.3921569:-50:1:::::A/F ratio learned mid 1, bank 1;24:8:0.3921569:-50:1:::::A/F ratio learned mid 2, bank 1;32:8:0.3921569:-50:1:::::A/F ratio learned high, bank 1
221041;0:8:0.625:-40:4:::::Engine coolant temperature, at ignition;8:8:0.625:-40:4:::::Engine coolant temperature, initial
221043;0:8:25::17:::::Electric water pump target speed;8:8:25::17:::::Electric water pump RPM
221046;0:8:0.5::1:::::Cooling fan duty ratio
221059;0:8:0.7042254:-28.873:1:::100::Accelerator pedal
22105C;0:16:0.03125:-1024::::::Knock correction, learned value;16:16:0.03125:-1024::::::Knock feedback value
22105E;0:8::-40:4:::::Internal temperature
221062;0:16:0.006103609::1:::::Exhaust VVT oil control valve control duty
22106A;0:16:0.06097561::9:::::Fuel pump duty ratio
22106C;0:16:::6:::::Distance since last battery cable disconnection
22106F;0:16:0.009764248::15:::::Intake VVT target angle B1
221071;0:16:0.009764248::15:::::Exhaust VVT target angle B1
221074;0:16:0.078125::9:v::::Engine oil pressure;0:16:0.078125::9:v::1000::Engine oil pressure
221075;0:16::::::::Intercooler water pump speed, raw count
221078;0:8:0.0625::15:::::Idle spark advance control, cylinder 1;8:8:0.0625::15:::::Idle spark advance control, cylinder 2;16:8:0.0625::15:::::Idle spark advance control, cylinder 3;24:8:0.0625::15:::::Idle spark advance control, cylinder 4
22107B;192:8::-40:4:::::Intake air temperature
221084;0:8:::15:::::Rough idle, cylinder 1;8:8:::15:::::Rough idle, cylinder 2;16:8:::15:::::Rough idle, cylinder 3;24:8:::15:::::Rough idle, cylinder 4;28:1:::7:::::Rough idle cyl.4;29:1:::7:::::Rough idle cyl.3;30:1:::7:::::Rough idle cyl.2;31:1:::7:::::Rough idle cyl.1
221087;0:16:0.009764248::15:::::Intake VVT change angle, bank 1
221088;0:16:0.009764248::15:::::Exhaust VVT change angle, bank 1
221089;0:16:0.006102083::1:v::::Exhaust VVT hold learn value, bank 1;0:16:0.006102083::1:v::100::Exhaust VVT hold learn value bank 1
22108A;0:15:0.006102083:-200:1:::::VVT-ie duty ratio bank 1;0:16:0.006102083:-200:1:::::Variable valve timing duty ratio, bank 1;15:1:::7:::::VVT-ie motor direction forward bank 1
22108D;0:16:0.009765621::15:::::Intake VVT most over-retarded learn value, bank 1
22108F;0:16:0.009765621::15:::::Exhaust VVT timing most over-advanced learn value, bank 1
22109A;0:8::-40:4:::::Fuel filter temperature
2210A2;0:8:0.3921569:-50:1:v::::A/F ratio learn value idle, bank 1;0:8:0.3905882:-50:1:v::49::A/F ratio learn value idle, bank 1;8:8:0.3921569:-50:1:v::::A/F ratio learn value low, bank 1;8:8:0.3905882:-50:1:v::49::A/F ratio learn value low, bank 1;16:8:0.3921569:-50:1:v::::A/F ratio learn value mid.1, bank 1;16:8:0.3905882:-50:1:v::49::A/F ratio learn value mid.1, bank 1;24:8:0.3921569:-50:1:v::::A/F ratio learn value mid.2, bank 1;24:8:0.3905882:-50:1:v::49::A/F ratio learn value mid.2, bank 1;32:8:0.3921569:-50:1:v::::A/F ratio learn value high, bank 1;32:8:0.3905882:-50:1:v::49::A/F ratio learn value high, bank 1
2210A5;0:8::::::::Misfire count, all cylinders
2210A7;0:8::::::::Misfire count, cylinder 1;8:8::::::::Misfire count, cylinder 2;16:8::::::::Misfire count, cylinder 3;24:8::::::::Misfire count, cylinder 4
2210AA;0:8:2::1:::::Misfire load;24:8:25::17:::::Misfire RPM;32:8::-128:17:::::Misfire margin
2210CD;0:16:0.1:-3276.8:9:::::Low fuel pressure
221105;0:8:2::1:::15::PM accumulation ratio - bank 1
22112B;0:8:0.15625:-20:13:::15::Injection feedback value 1;8:8:0.15625:-20:13:::15::Injection feedback value 2;16:8:0.15625:-20:13:::15::Injection feedback value 3;24:8:0.15625:-20:13:::15::Injection feedback value 4
22112C;0:16:0.019531::13:::15::Injection volume - target
22112F;0:16:0.019531:-640:13:::15::Injection volume total
221131;0:16:0.019531:-640:13:::15::Cylinder 1 injection volume;16:16:0.019531:-640:13:::15::Cylinder 2 injection volume;32:16:0.019531:-640:13:::15::Cylinder 3 injection volume;48:16:0.019531:-640:13:::15::Cylinder 4 injection volume
22113C;0:16:10::9:::50000::Fuel pressure 1;16:16:10::9:::50000::Fuel pressure 2;32:16:10::9:::50000::Fuel pressure 3;48:16:10::9:::50000::Fuel pressure 4
22113E;0:8::-40:4:::::Fuel temperature 1;8:8::-40:4:::::Fuel temperature 2;16:8::-40:4:::::Fuel temperature 3;24:8::-40:4:::::Fuel temperature 4
221141;0:8::-40:4:::::Fuel return temperature
22118B;0:16:0.019531:-640:13::-40:300::Injection volume 1;16:16:0.019531:-640:13::-40:300::Injection volume 2;32:16:0.019531:-640:13::-40:300::Injection volume 3;48:16:0.019531:-640:13::-40:300::Injection volume 5;64:16:0.019531:-640:13::-40:300::Injection volume 6
22119B;0:8::::::::Diesel particulate and nitrogen oxide reduction regeneration status
22119C;0:8::-40:4:::::Intercooler coolant temperature
2211AF;0:16:0.01::9:::300::2nd turbocharger outlet pressure
2211B8;0:8:0.1562353:-19.99812:13:::::Injection feedback value 1;8:8:0.1562353:-19.99812:13:::::Injection feedback value 2;16:8:0.1562353:-19.99812:13:::::Injection feedback value 3;24:8:0.1562353:-19.99812:13:::::Injection feedback value 4;32:8:0.1562353:-19.99812:13:::::Injection feedback value 5;40:8:0.1562353:-19.99812:13:::::Injection feedback value 6
2211C4;0:16:10::9:::300::Fuel pressure 1;16:16:10::9:::300::Fuel pressure 2;32:16:10::9:::300::Fuel pressure 3;48:16:10::9:::300::Fuel pressure 4;64:16:10::9:::300::Fuel pressure 5;80:16:10::9:::300::Fuel pressure 6
2211C5;0:8::-40:4:::::Fuel temperature 1;8:8::-40:4:::::Fuel temperature 2;16:8::-40:4:::::Fuel temperature 3;24:8::-40:4:::::Fuel temperature 4;32:8::-40:4:::::Fuel temperature 5;40:8::-40:4:::::Fuel temperature 6
2211CD;0:16:0.01::9:::300::1st turbocharger outlet pressure, control valve;16:16:0.01::9:::300::2nd turbocharger outlet pressure, control valve
2215E5;0:8:127.5::5:::::Battery status of full charge
2215E7;0:16:::23:::::Dark current of battery
2215E8;0:32:0.1::5:::::Charging integrated current of aux. battery;32:32:0.1::5:::::Discharging integrated current of aux. battery;64:8::-128:5:::::Aux. battery capacity after IG ON;72:8::-128:5:::::Aux. battery capacity after IG OFF;80:16:::29:::::Integrated engine run time
2215EE;0:16:0.001220691::3:::::Voltage of battery sensor
2215F0;0:8:::29:::::Sleep time of battery sensor
2215F6;16:8:0.1::3:::::Initial engine battery voltage lower limit
2215F7;0:16:0.00381323:-125:2:::::Battery current
2215F8;0:16:0.1:-40:4:::::Battery temperature
2215FA;0:16:0.006097561::1:::::Alternator output duty cycle
221620;7:1:::7:::::Lock up state
221621;0:8::::::::Gear
221622;0:16:0.0002441291:::::::Transmission shift state ratio
221627;0:16:0.00390625:-40:4:::::Transmission fluid temperature, pan var.3
221628;0:16:0.00390625:-40:4:::::Transmission fluid post-converter temperature, variant 3
221638;0:8::-40:4:::::Transmission fluid temperature
221F2F;0:8:0.3921569::1:::::Fuel level
221F3C;0:16:0.1:-40:4:::::Catalyst temperature, bank 1 sensor 1
221F3D;0:16:0.1:-40:4:::::Catalyst temperature bank 2 sensor 1
221F3E;0:16:0.1:-40:4:::::Catalyst temperature, bank 1 sensor 2
221F3F;0:16:0.1:-40:4:::::Catalyst temperature bank 2 sensor 2
221F46;0:8::-40:4:::::Ambient temperature
221F5C;0:8::-40:4:::::Engine oil temperature, variation 2
221F6D;8:16:10::9:::::High fuel pressure, target;24:16:10::9:::::High fuel pressure, actual;64:16:10::9:::::Low fuel pressure
221F77;8:8::-40:4:::::Intake air temperature, bank 1 sensor 1;16:8::-40:4:::::Intake air temperature, bank 1 sensor 2
221F7A;8:16:0.01::9:s::::Diesel particulate filter differential pressure
221FF8;0:16:0.1:-40:4:::::Battery temperature
222820;0:16:0.006103609::1:::300::Intercooler water pump
222827;0:8:40::17:::::Electric water pump
222829;0:8:::1:::::Electric thermostat duty ratio
22282C;15:1:::25:::::Coolant water route switching valve 1, closed?
222843;0:8:::1:::::Variable valve timing opening angle bank 1
222847;15:1:::25:::::Coolant water route switching valve 2, closed?
222848;0:16:0.0762939::23:::::Engine oil pressure control valve
22F19D;0:16:0.02::36:::::Engine fuel rate;16:16:0.02::36:::::Vehicle fuel rate
=701/709///
220103;0:8:::::::63:Odometer unit;8:24::::::::Odometer, in the cluster's unit
221614;0:16:::17:::10000::NC1 speed
221616;0:16:::17:::10000::Secondary speed
221618;0:16:::17:::10000::NO speed
22161A;0:16:::17:::10000::NT speed
221620;7:1:::7:::::Lock up state
221622;0:16:0.0002441291:::::::Transmission shift state ratio
221627;0:16:0.00390625:-40:4:v::176.6667::Transmission fluid pan temperature;0:16:0.00390625:-40:4:v::::Transmission fluid temperature, pan
221628;0:16:0.00390625:-40:4:::176.6667::Transmission fluid post-converter temperature
22162A;0:16:0.0019531:-64:13:::::Transmission belt clamping force sensor
22162B;0:16::::::::Automatic transmission fluid thermal degradation estimate
221634;0:16:0.00390631::11:::::Synchronize stroke sensor position
=720/728///
222A05;0:8:0.01373::12:::::Tire pressure, wheel 1
222A06;0:8:0.01373::12:::::Tire pressure, wheel 2
222A07;0:8:0.01373::12:::::Tire pressure, wheel 3
222A08;0:8:0.01373::12:::::Tire pressure, wheel 4
2261B1;0:8:::1:::100::Fuel level
22DD01;0:24:::6:::::Odometer, instrument cluster
=745/74D///
22106E;0:8:0.05::32:::::Climate power, charging control
2210D1;0:8:::::::65:Control system mode
2210D4;0:16:0.01:-327.68:32:::::Battery charging power
221619;0:16:0.01:-327.68:32:::::AC target power;16:8:::::::66:Charger operation status;24:16:0.01:-327.68:2:::::AC current limit
22161C;0:8:::::::67:Charger supply voltage type
22161D;0:16:0.005::32:::::Charger input power
22161E;0:16:0.005::32:::::Charger output power;16:16:0.005::32:::::Charger output power, target
221625;14:1:::25:::::Charging lid open
221665;0:8:0.01::32:::::AC usable power
221666;0:8::::::::DC high level communication state
221667;0:8::::::::Charge stop request code
221669;0:8::::::::Plug-in switch status
22166A;0:16:0.01::32:::::DC charger maximum power
22166B;0:16:::3:::::DC charger present voltage
22166C;0:16:::2:::::DC charger present current
22166D;0:16:::2:::::Target charging current
221679;0:16:::2:::::DC charger maximum current
221681;0:16:::3:::::DC charger maximum voltage
221684;0:8:::::::68:AC charging operation status
221688;0:8::::::::Last charge outcome code
221692;15:1:::25:::::Cabin mode active while parked
2216A1;0:16:0.01::32:s::::Minimum permission power
221738;0:8:::1:::100::State of charge, charging control
221739;0:8:::1:::100::HV battery charge, displayed
=746/74E///
221032;0:8:5::15:s::::Steering wheel angle, v2
=747/74F///
220103;0:8:::::::63:Odometer unit;8:24::::::::Odometer, in the cluster's unit
22106E;0:8:0.0005:-12500:32:v::-12500::Air conditioning power consumption;0:8:0.05::32:v::::Air conditioning power consumption
221802;16:8:0.5::1:::::Hybrid battery 1 fan
22180B;0:16:0.003882573:-50:4:::::Hybrid battery intake air temperature 1;16:16:0.003882573:-50:4:::::Hybrid battery intake air temperature 2
221814;0:16:0.0039062:-50:4:::::Battery temperature 01;16:16:0.0039062:-50:4:::::Battery temperature 02;32:16:0.0039062:-50:4:::::Battery temperature 03;48:16:0.0039062:-50:4:::::Battery temperature 04;64:16:0.0039062:-50:4:::::Battery temperature 05;80:16:0.0039062:-50:4:::::Battery temperature 06;96:16:0.0039062:-50:4:::::Battery temperature 07;112:16:0.0039062:-50:4:::::Battery temperature 08;128:16:0.0039062:-50:4:::::Battery temperature 09;144:16:0.0039062:-50:4:::::Battery temperature 10;160:16:0.0039062:-50:4:::::Battery temperature 11;176:16:0.0039062:-50:4:::::Battery temperature 12;192:16:0.0039062:-50:4:::::Battery temperature 13;208:16:0.0039062:-50:4:::::Battery temperature 14;224:16:0.0039062:-50:4:::::Battery temperature 15;240:16:0.0039062:-50:4:::::Battery temperature 16
221819;0:16:0.000042385525:-17.77778:4:::::Hybrid battery block 1 average voltage;16:16:0.000042385525:-17.77778:4:::::Hybrid battery block 2 average voltage;32:16:0.000042385525:-17.77778:4:::::Hybrid battery block 3 average voltage;48:16:0.000042385525:-17.77778:4:::::Hybrid battery block 4 average voltage;64:16:0.000042385525:-17.77778:4:::::Hybrid battery block 5 average voltage
221824;0:8::-50:4:::::Battery heater temperature
221825;0:8::-50:4:::::Hybrid battery heater temperature 2
22182E;0:16:0.000076295109::3:::::HV battery cell #01 voltage;16:16:0.000076295109::3:::::HV battery cell #02 voltage;32:16:0.000076295109::3:::::HV battery cell #03 voltage;48:16:0.000076295109::3:::::HV battery cell #04 voltage;64:16:0.000076295109::3:::::HV battery cell #05 voltage;80:16:0.000076295109::3:::::HV battery cell #06 voltage;96:16:0.000076295109::3:::::HV battery cell #07 voltage;112:16:0.000076295109::3:::::HV battery cell #08 voltage;128:16:0.000076295109::3:::::HV battery cell #09 voltage;144:16:0.000076295109::3:::::HV battery cell #10 voltage;160:16:0.000076295109::3:::::HV battery cell #11 voltage;176:16:0.000076295109::3:::::HV battery cell #12 voltage;192:16:0.000076295109::3:::::HV battery cell #13 voltage;208:16:0.000076295109::3:::::HV battery cell #14 voltage;224:16:0.000076295109::3:::::HV battery cell #15 voltage;240:16:0.000076295109::3:::::HV battery cell #16 voltage;256:16:0.000076295109::3:::::HV battery cell #17 voltage;272:16:0.000076295109::3:::::HV battery cell #18 voltage;288:16:0.000076295109::3:::::HV battery cell #19 voltage;304:16:0.000076295109::3:::::HV battery cell #20 voltage;320:16:0.000076295109::3:::::HV battery cell #21 voltage;336:16:0.000076295109::3:::::HV battery cell #22 voltage;352:16:0.000076295109::3:::::HV battery cell #23 voltage;368:16:0.000076295109::3:::::HV battery cell #24 voltage;384:16:0.000076295109::3:::::HV battery cell #25 voltage;400:16:0.000076295109::3:::::HV battery cell #26 voltage;416:16:0.000076295109::3:::::HV battery cell #27 voltage;432:16:0.000076295109::3:::::HV battery cell #28 voltage;448:16:0.000076295109::3:::::HV battery cell #29 voltage;464:16:0.000076295109::3:::::HV battery cell #30 voltage;480:16:0.000076295109::3:::::HV battery cell #31 voltage;496:16:0.000076295109::3:::::HV battery cell #32 voltage;512:16:0.000076295109::3:::::HV battery cell #33 voltage;528:16:0.000076295109::3:::::HV battery cell #34 voltage;544:16:0.000076295109::3:::::HV battery cell #35 voltage;560:16:0.000076295109::3:::::HV battery cell #36 voltage;576:16:0.000076295109::3:::::HV battery cell #37 voltage;592:16:0.000076295109::3:::::HV battery cell #38 voltage;608:16:0.000076295109::3:::::HV battery cell #39 voltage;624:16:0.000076295109::3:::::HV battery cell #40 voltage;640:16:0.000076295109::3:::::HV battery cell #41 voltage;656:16:0.000076295109::3:::::HV battery cell #42 voltage;672:16:0.000076295109::3:::::HV battery cell #43 voltage;688:16:0.000076295109::3:::::HV battery cell #44 voltage;704:16:0.000076295109::3:::::HV battery cell #45 voltage;720:16:0.000076295109::3:::::HV battery cell #46 voltage;736:16:0.000076295109::3:::::HV battery cell #47 voltage;752:16:0.000076295109::3:::::HV battery cell #48 voltage;768:16:0.000076295109::3:::::HV battery cell #49 voltage;784:16:0.000076295109::3:::::HV battery cell #50 voltage;800:16:0.000076295109::3:::::HV battery cell #51 voltage;816:16:0.000076295109::3:::::HV battery cell #52 voltage;832:16:0.000076295109::3:::::HV battery cell #53 voltage;848:16:0.000076295109::3:::::HV battery cell #54 voltage;864:16:0.000076295109::3:::::HV battery cell #55 voltage;880:16:0.000076295109::3:::::HV battery cell #56 voltage;896:16:0.000076295109::3:::::HV battery cell #57 voltage;912:16:0.000076295109::3:::::HV battery cell #58 voltage;928:16:0.000076295109::3:::::HV battery cell #59 voltage;944:16:0.000076295109::3:::::HV battery cell #60 voltage;960:16:0.000076295109::3:::::HV battery cell #61 voltage;976:16:0.000076295109::3:::::HV battery cell #62 voltage;992:16:0.000076295109::3:::::HV battery cell #63 voltage;1008:16:0.000076295109::3:::::HV battery cell #64 voltage;1024:16:0.000076295109::3:::::HV battery cell #65 voltage;1040:16:0.000076295109::3:::::HV battery cell #66 voltage;1056:16:0.000076295109::3:::::HV battery cell #67 voltage;1072:16:0.000076295109::3:::::HV battery cell #68 voltage;1088:16:0.000076295109::3:::::HV battery cell #69 voltage;1104:16:0.000076295109::3:::::HV battery cell #70 voltage;1120:16:0.000076295109::3:::::HV battery cell #71 voltage;1136:16:0.000076295109::3:::::HV battery cell #72 voltage;1152:16:0.000076295109::3:::::HV battery cell #73 voltage;1168:16:0.000076295109::3:::::HV battery cell #74 voltage;1184:16:0.000076295109::3:::::HV battery cell #75 voltage;1200:16:0.000076295109::3:::::HV battery cell #76 voltage;1216:16:0.000076295109::3:::::HV battery cell #77 voltage;1232:16:0.000076295109::3:::::HV battery cell #78 voltage;1248:16:0.000076295109::3:::::HV battery cell #79 voltage;1264:16:0.000076295109::3:::::HV battery cell #80 voltage;1280:16:0.000076295109::3:::::HV battery cell #81 voltage;1296:16:0.000076295109::3:::::HV battery cell #82 voltage;1312:16:0.000076295109::3:::::HV battery cell #83 voltage;1328:16:0.000076295109::3:::::HV battery cell #84 voltage;1344:16:0.000076295109::3:::::HV battery cell #85 voltage;1360:16:0.000076295109::3:::::HV battery cell #86 voltage;1376:16:0.000076295109::3:::::HV battery cell #87 voltage;1392:16:0.000076295109::3:::::HV battery cell #88 voltage;1408:16:0.000076295109::3:::::HV battery cell #89 voltage;1424:16:0.000076295109::3:::::HV battery cell #90 voltage;1440:16:0.000076295109::3:::::HV battery cell #91 voltage;1456:16:0.000076295109::3:::::HV battery cell #92 voltage;1472:16:0.000076295109::3:::::HV battery cell #93 voltage;1488:16:0.000076295109::3:::::HV battery cell #94 voltage;1504:16:0.000076295109::3:::::HV battery cell #95 voltage;1520:16:0.000076295109::3:::::HV battery cell #96 voltage
221D3E;0:16:0.01::5:::::Full charge capacity 1;16:16:0.01::5:::::Full charge capacity 2;32:16:0.01::5:::::Full charge capacity 3;48:16:0.01::5:::::Full charge capacity 4;64:16:0.01::5:::::Full charge capacity 5;80:16:0.01::5:::::Full charge capacity 6;96:16:0.01::5:::::Full charge capacity 7;112:16:0.01::5:::::Full charge capacity 8
221F5B;0:8:0.3921569::1:::::State of charge, battery ECU
221F9A;32:16:0.1::2:::::Hybrid battery current
22F19A;16:8:4::3:::::Hybrid battery voltage
=750/758//2A/2A*
2115;0:8:0.01725:-0.5:12:v::::Tire pressure 1, set 2;0:8:0.01724138:-0.5:13:v::::Front left tire pressure;8:8:0.01725:-0.5:12:v::::Tire pressure 2, set 2;8:8:0.01724138:-0.5:13:v::::Front left tire pressure;16:8:0.01725:-0.5:12:v::::Tire pressure 3, set 2;16:8:0.01724138:-0.5:13:v::::Front left tire pressure;24:8:0.01725:-0.5:12:v::::Tire pressure 4, set 2;24:8:0.01724138:-0.5:13:v::::Front left tire pressure;32:8:0.01725:-0.5:12:v::::Tire pressure 5, set 2;32:8:0.01724138:-0.5:13:v::::Front left tire pressure
2116;0:8::-40:4:v::150::Front left tire temperature;0:8::-40:4:v::::Front left tire temperature;8:8::-40:4:v::150::Front right tire temperature;8:8::-40:4:v::::Front right tire temperature;16:8::-40:4:v::150::Rear left tire temperature;16:8::-40:4:v::::Rear left tire temperature;24:8::-40:4:v::150::Rear right tire temperature;24:8::-40:4:v::::Rear right tire temperature;32:8::-40:4:v::150::Spare tire temperature;32:8::-40:4:v::::Spare tire temperature
2130;0:8:0.01724138:-0.5:13:v::::Front left tire pressure;0:8:0.01724138:-0.5:12:v:0:::Front left tire pressure;8:8:0.01724138:-0.5:13:v::::Front left tire pressure;8:8:0.01724138:-0.5:12:v:0:::Front right tire pressure;16:8:0.01724138:-0.5:13:v::::Front left tire pressure;16:8:0.01724138:-0.5:12:v:0:::Rear left tire pressure;24:8:0.01724138:-0.5:13:v::::Front left tire pressure;24:8:0.01724138:-0.5:12:v:0:::Rear right tire pressure;32:8:0.01724138:-0.5:13:v::::Front left tire pressure;32:8:0.01724138:-0.5:12:v:0:::Spare tire pressure
221004;0:8::-40:4:v:-30:100::Front right tire temperature;0:8::-40:4:v::::Tire sensor 1 temperature;0:8::-40:4:v:-30:::Front left tire temperature;8:8::-40:4:v:-30:100::Rear right tire temperature;8:8::-40:4:v::::Tire sensor 2 temperature;8:8::-40:4:v:-30:::Front right tire temperature;16:8::-40:4:v:-30:100::Front left tire temperature;16:8::-40:4:v::::Tire sensor 3 temperature;16:8::-40:4:v:-30:::Rear left tire temperature;24:8::-40:4:v:-30:100::Rear left tire temperature;24:8::-40:4:v::::Tire sensor 4 temperature;24:8::-40:4:v:-30:::Rear right tire temperature;32:8::-40:4:v:-30:100::Spare tire temperature;32:8::-40:4:v::::Spare tire temperature;32:8::-40:4:v:-30:::Spare tire temperature
221005;8:8:0.01671457:-0.3927924:12:v:0:::Front right tire pressure;8:8:0.01724138:-0.5:12:v::::Tire sensor 1 pressure;8:8:0.01724138:-0.5:12:v:0:3.8::Front left tire pressure;24:8:0.01671457:-0.3927924:12:v:0:::Rear right tire pressure;24:8:0.01724138:-0.5:12:v::::Tire sensor 2 pressure;24:8:0.01724138:-0.5:12:v:0:3.8::Front right tire pressure;40:8:0.01671457:-0.3927924:12:v:0:::Front left tire pressure;40:8:0.01724138:-0.5:12:v::::Tire sensor 3 pressure;40:8:0.01724138:-0.5:12:v:0:3.8::Rear left tire pressure;56:8:0.01671457:-0.3927924:12:v:0:::Rear left tire pressure;56:8:0.01724138:-0.5:12:v::::Tire sensor 4 pressure;56:8:0.01724138:-0.5:12:v:0:3.8::Rear right tire pressure;72:8:0.01671457:-0.3927924:12:v:0:::Spare tire pressure;72:8:0.01724138:-0.5:12:v::::Spare tire pressure;72:8:0.01724138:-0.5:12:v:0:3.8::Spare tire pressure
222021;0:8:::::::69:Tire 1 position;8:8:::::::69:Tire 2 position;16:8:::::::69:Tire 3 position;24:8:::::::69:Tire 4 position
=753/75B///
221022;0:8:0.01378952::12:::::Rear left tire pressure;8:8:0.01378952::12:::::Rear right tire pressure;16:8:0.01378952::12:::::Front right tire pressure;24:8:0.01378952::12:::::Front left tire pressure
221028;0:24::::::::Tire 1 id;24:24::::::::Tire 2 id;48:24::::::::Tire 3 id;72:24::::::::Tire 4 id
=760/768///
222B00;0:1:::7:::::Parking brake
222B06;0:8:::16:::200::Front right wheel speed
222B07;0:8:::16:::200::Front left wheel speed
222B08;0:8:::16:::200::Rear right wheel speed
222B09;0:8:::16:::200::Rear left wheel speed
222B0C;0:16::::s::::Lateral angle, raw count
222B0D;0:16::::::::Brake hydraulic pressure, raw count
222B11;0:16::::s::::Lateral acceleration, raw count
22DD01;0:24:::6:::::Odometer, stability control module
=772/782///*
221000;0:8:0.1::3:::::Four-wheel drive controller supply voltage;170:1:::7:::::Hub lock valve state;171:1:::7:::::Hub unlock valve state;173:1:::7:::::Hub locking vacuum switch;174:1:::7:::::Low range switch;175:1:::7:::::Four-wheel drive selector switch;206:1:::7:::::Hub lock unconfirmed flag;207:1:::7:::::Four-wheel drive indicator
=780/788///
2104;24:8::::::::Buckle switch, right side;32:8::::::::Buckle switch, left side
=793/79B///
22D901;8:8:0.25::34:::::Distance from bumper to target
=798/7A8///*
2100;0:8:0.1::3:::::Tire monitoring supply voltage;112:5::::::::Sensor record 1 learned position code;120:8::-50:4:::::Sensor record 1 air temperature;128:8:0.01378952::12:::::Sensor record 1 pressure;192:5::::::::Sensor record 2 learned position code;200:8::-50:4:::::Sensor record 2 air temperature;208:8:0.01378952::12:::::Sensor record 2 pressure;272:5::::::::Sensor record 3 learned position code;280:8::-50:4:::::Sensor record 3 air temperature;288:8:0.01378952::12:::::Sensor record 3 pressure;352:5::::::::Sensor record 4 learned position code;360:8::-50:4:::::Sensor record 4 air temperature;368:8:0.01378952::12:::::Sensor record 4 pressure;640:16:0.0078125::16:::::Vehicle speed, tire monitor;720:1:::7:::::Low tire pressure lamp
=7A2/7AA///
220005;0:8::-40:4:::::Coolant temperature
220023;0:16:10::9:::::Fuel rail pressure
2210A1;0:8:0.02::3:::::Mass airflow sensor voltage
2210A4;0:8:0.256::22:::::Fuel injector #2 pulse width
2210A5;0:16:2::6:::::Odometer
2210A6;0:8:0.3921569::1:::::Accelerator pedal position
2210AB;0:8:::1:::200::Radiator fan control
2210AE;0:8:0.3921569::1:::::Canister purge control valve duty cycle
2210B1;0:8::::::::Exhaust gas recirculation steps
2210B2;0:8:::1:::::Alternator duty
2210B3;0:8:0.3921569::1:::::Fuel pump duty
2210B4;0:8::-50:15:::::Intake VVT advance angle right
2210B5;0:8::-50:15:::::Intake VVT advance angle left
2210B6;0:8:0.3921569::1:::::Oil control valve duty right
2210B7;0:8:0.3921569::1:::::Oil control valve duty left
2210BE;0:8:0.007803922:::::::A/F sensor #1
2210DE;0:8:0.784:-100:1:::::Throttle motor duty
2210E3;0:8:::16:::::Cruise speed, set
2210E5;0:16:2::6:::::Odometer
2210E6;0:16:0.01::13:::::Fuel tank air pressure
2210E8;0:8:0.3921569::1:::::Oil supply value, duty right
2210E9;0:8:0.3921569::1:::::Oil supply value, duty left
2210EE;0:8:0.3921569::1:::::Exhaust OCV duty right
2210EF;0:8:0.3921569::1:::::Exhaust OCV duty left
22110B;0:8::::::::Roughness monitor #1
22110C;0:8::::::::Roughness monitor #2
22110D;0:8::::::::Roughness monitor #3
22110E;0:8::::::::Roughness monitor #4
221118;0:8:::9:::50::Target intake manifold pressure
22111B;0:8::-50:15:::::Exhaust gas recirculation target valve opening angle
22111C;0:8::-50:15:::::Exhaust gas recirculation valve opening angle
22111F;0:8::-40:4:::::Inlet air temperature, after air filter
221121;0:16:0.25::17:::::Target engine speed
22112C;0:8::::::::Interior heater
221135;0:8::-128:23:::::12V battery current
221136;0:8::-40:4:::::12V battery temperature
22114B;0:8:5:-40:4:::::Estimated catalyst temperature
221155;0:8:100::6:::::Estimated distance to oil change
2211D0;0:8:::15:::::Knocking signal
22122F;0:8::::::::Clutch switch
221230;0:8::::::::Stop light switch
221231;0:8::::::::Cruise control set/coast switch
221232;0:8::::::::Cruise control resume/accelerate switch
221233;0:8::::::::Brake switch
221234;0:8::::::::Cruise control main toggle switch
22124A;0:8::::::::Cruise control cancel switch
22124C;0:8::::::::Oil level switch
221251;0:8::::::::Sub fuel pump relay switch
22129C;0:16:10::22:::::Engine starting time
2212ED;0:16:0.01::36:::::Mass air flow, average
221314;0:16:0.25::17:::::Cylinder monitor #1
221315;0:16:0.25::17:::::Cylinder monitor #2
221316;0:16:0.25::17:::::Cylinder monitor #3
221317;0:16:0.25::17:::::Cylinder monitor #4
221321;0:16:0.001::3:::::Battery terminal voltage
221322;0:32:0.001:-2000:2:::::Battery charge/discharge current
221323;0:16:0.5:-40:4:::::Estimated battery temperature
221324;0:16:0.1::1:::100::Remaining battery capacity
22307A;0:8::-40:4::-34.44444:148.8889::Inlet air temperature
=7A3/7AB///
2210C8;0:8:0.5::1:::::Lock up duty ratio
2210CB;0:8:32::17:::::Turbine speed
2210D2;0:8::-50:4:::::Transmission fluid temperature
=7B0/7B8///
2103;0:8:1.28::16:::::Front right wheel speed;8:8:1.28::16:::::Front left wheel speed;16:8:1.28::16:::::Rear right wheel speed;24:8:1.28::16:::::Rear left wheel speed
2105;0:8:0.1425882:-18.18:26:::::Deceleration;8:8:0.1425882:-18.18:26:::::Deceleration 2
2106;0:8::-128::v::::Yaw rate, sensor 1;0:8::-128:15:v::::Yaw rate sensor;8:8::-128::v::::Yaw rate, sensor 2;8:8::-128:15:v::::Yaw rate sensor, alternate
2107;0:8:0.01960784::3:::::Wheel cylinder pressure
211D;1:1:::7:::::Reservoir warning;2:1:::7:::::Main idle
211F;0:1:::7:::::Stop light;1:1:::7:::::Parking brake
2121;0:8:1.35::16:v::323.85::Vehicle speed;0:8:1.28::16:v::::Vehicle speed, 7B0
213C;0:1:::7:::::Stop light relay
213D;0:1:::7:::::ABS warning light;1:1:::7:::::Brake warning light;2:1:::7:::::Slip indicator light;3:1:::7:::::Buzzer;6:1:::7:::::ECB warning light
2142;0:8:1.56906::26:sv::::Front right wheel acceleration;0:8:::26:v::::FR wheel acceleration;8:8:1.56906::26:sv::::Front left wheel acceleration;8:8:::26:v::::FL wheel acceleration;16:8:1.56906::26:sv::::Rear right wheel acceleration;16:8:::26:v::::RR wheel acceleration;24:8:1.56906::26:sv::::Rear left wheel acceleration;24:8:::26:v::::RL wheel acceleration
2146;0:8:0.02::18:s::::Zero point of deceleration;8:8:0.02::18:s::::Zero point of deceleration 2;16:8::-128::v::::Zero point of yaw rate (degrees/sec);16:8::-128:15:v::::Zero point of yaw rate
2147;0:8:0.02::18:s:-2.5:2.5::Lateral g;8:8:0.02::18:s:-2.5:2.5::Longitudinal g;16:8::-128:15:v::::Yaw rate value (degrees/sec);16:8::-128::v::::Yaw rate value;24:16:0.1:-3276.8:15:::::Steering wheel angle
2148;0:16:::20:::::Regenerative request;16:16:::20:::::Regenerative operation
2158;0:1:::7:::::Regenerative braking cooperation
215A;0:1:::7:::::Traction control, status;1:1:::7:::::Traction control, engine status;2:1:::7:::::Traction control, brake status;8:1:::7:::::Front right wheel vehicle stability control status;9:1:::7:::::Front left wheel vehicle stability control status;10:1:::7:::::Rear right wheel vehicle stability control status;11:1:::7:::::Rear left wheel vehicle stability control status
215F;0:1:::7:::::Front right wheel ABS status;1:1:::7:::::Front left wheel ABS status;2:1:::7:::::Rear right wheel ABS status;3:1:::7:::::Rear left wheel ABS status;6:1:::7:::::Rear right wheel EBS status;7:1:::7:::::Rear left wheel EBS status;11:1:::7:::::Brake assist status;12:1:::7:::::Predictive brake assist status
21A1;0:8::-128::::::Zero point of yaw rate
21A3;0:8:::23:::::Main relay a, solenoid current;8:8:::23:::::Main relay r solenoid current;16:8:::23:::::Service contactor solenoid current;24:8:::23:::::Charge contactor current;32:8:::23:::::Main connector solenoid current;40:8:::23:::::Relay control solenoid current
21A6;0:1:::7:::::Inspection mode
21BC;2:1:::::::44:Hazard switch history
21BE;0:1:::25:::::Front right wheel speed?;1:1:::25:::::Front left wheel speed?;2:1:::25:::::Rear right wheel speed?;3:1:::25:::::Rear left wheel speed?;5:1:::25:::::Yaw rate, error?;6:1:::25:::::Deceleration open;8:1:::25:::::Master cylinder open;10:1:::25:::::Stroke open;12:1:::25:::::Front right wheel cylinder open;16:1:::25:::::Accumulator open;17:1:::25:v::::Hydraulic valve, communication open;17:1:::7:v::::HV communication open
221006;0:8::-80:4::-20:100::Master cylinder sensor temperature
221024;0:16:0.05625::16:::::Front right wheel speed
221025;0:16:0.05625::16:::::Front left wheel speed
221026;0:16:0.05625::16:::::Rear right wheel speed
221027;0:16:0.05625::16:::::Rear left wheel speed
221029;0:16:::15:s::::Steering wheel angle
221045;0:8:::::::45:Parking brake actuator status
22104C;0:8:::11:::::Brake pedal stroke
=7B1/7B9///
220103;0:32::::::150::Total distance
221003;0:8:1.278431::16:::150::Front right wheel speed;8:8:1.278431::16:::150::Front left wheel speed;16:8:1.278431::16:::150::Rear right wheel speed;24:8:1.278431::16:::150::Rear left wheel speed
221009;32:16:0.03125::20:s:-20:150::Real engine torque;48:16:0.1:-3276.8:15::-20:150::Steering angle
22100E;0:16:0.001::2:::::Front axle coupling clutch current;16:16:0.001::2:::::Rear axle coupling clutch current;32:16:0.001::2:::::Left coupling clutch current;48:16:0.001::2:::::Right coupling clutch current
22100F;8:1:::7:::::Front axle coupling clutch position sensor status;9:1:::7:::::Rear axle coupling clutch position sensor status
221026;0:16:0.0078125::4:::100::Coupling temperature
=7B3/7BB///
221004;0:16:1.5::15:s:-410:410::Steering angle
=7C0/7C8///
2112;2:1:::7:::::Tail cancel SW;8:1:::7:::::P-seatbelt buckle SW;15:1:::7:::::Check engine SW;35:1:::7:::::Oil pressure switch
2113;0:8:0.1::3:::::Battery voltage
2121;0:8:::16:::::Speed
2123;0:8:0.5::4:::::Engine coolant temperature
2129;0:8:0.5000544::14:v::79.49365::Fuel level (volume);0:8:::14:v::::Fuel input
2141;0:8:160.9344::6:::::Distance since oil change
2168;0:8::::::::Rheostat
21A1;0:8::::::::Key remind sound
21A7;0:1:::7:::::Seat belt beep, driver;0:8::::::::Seat belt beeps;1:1:::7:::::Seat belt beep, passenger;2:1:::7:::::Seat belt beep, reminder
21AC;1:1:::35:::::Reverse beep
221021;0:8:0.1::3:::20::B+ battery voltage
221022;0:16:0.01::14:::::Fuel level
=7C4/7CC///
2121;0:8:0.25:-6.5:4:::::Cabin temperature
2122;0:8:0.35:-23.3:4:::::Ambient air temperature
2124;0:8::::::::Solar sensor, driver side
2126;0:8:0.35:1.3:4:::::Engine coolant temperature
2129;0:8:::4:::::Set temperature, driver side
213C;0:8::::::::Blower motor speed level
213D;0:8:0.32:-30.8:4:::::Adjusted ambient temperature
2141;0:8::::::::Air mix servo target pulse, driver;8:8::::::::Air mix servo, actual pulse, d
2143;0:8::::::::Air outlet servo pulse, driver;8:8::::::::Air outlet servo actual pulse, driver
2144;0:8::::::::Air inlet damper target pulse;8:8::::::::Air inlet damper actual pulse
2149;0:16:::17:::::Compressor speed
214A;0:16:::17:::::Compressor, target speed
214B;0:8:0.35:-29.7:4:::::Evaporator fin thermistor
214C;0:16:0.01:-327.68::::::Evaporator target temperature
2153;0:8:14.71:-456.68:9:::::Regulator pressure
21AF;0:16:0.01:-327.6667:4:::::Glass temperature
21B1;0:16:0.001525902::1:::::Glass humidity
221001;0:16:0.01::4:s::::Cabin temperature
221002;0:16:0.01::4:s::::Ambient temperature, climate
221036;0:8::::::::Climate set point code
221086;0:16::::::::Electric heater power count
222801;0:8::::::7::Blower level
=7D0/7D8///
2162;6:1:::7:::::Parking brake
=7D2/7DA///
220102;0:16::::::::Key cycle
220103;0:8:::::::63:Odometer unit;8:24::::::::Odometer, in the cluster's unit
221002;0:16:0.00122::3:::::Auxiliary battery voltage
221004;0:8:::::::70:Drive mode
221039;16:16:0.001:-32.768::::::Front/rear motor torque ratio
221040;16:8::-40:4:::::Transaxle oil temperature
221060;0:8:0.5::1:::100::Accelerator pedal position
221061;0:8:::::::71:Shift position
221069;0:16:0.125:-4096:32:::::Motor regenerative brake torque, requested;16:16:0.125:-4096:32:::::Motor regenerative brake torque
22106A;0:16:0.125:-4096:32:::::Rear motor regenerative brake torque, requested;16:16:0.125:-4096:32:::::Rear motor regenerative brake torque
22106C;8:8:0.5::1:::100::HV battery charge, maximum;16:8:0.5::1:::100::HV battery charge, minimum
22106E;0:8:0.05::32:::::Air conditioning power consumption
221075;0:16:0.01:-327.68:16:::::Front right wheel speed;16:16:0.01:-327.68:16:::::Front left wheel speed;32:16:0.01:-327.68:16:::::Rear right wheel speed;48:16:0.01:-327.68:16:::::Rear left wheel speed
221076;15:1:::25:::::Ready to drive
22107E;0:8:0.00122:11.25:3:::::12V battery voltage before system main relay
221087;8:8:::::::72:All-wheel drive mode
2210A1;0:16::-32768:17:::::Motor RPM;48:16:0.125:-4096:20:::::Motor torque
2210A2;0:16::-32768:17:::::Rear motor speed;48:16:0.125:-4096:20:::::Rear motor torque
2210A4;0:8::-40:4:::::Generator inverter temperature
2210A5;0:8::-40:4:::::Motor inverter temperature;8:8::-40:4:::::Motor inverter temperature after ignition on;16:8::-40:4:::::Maximum motor inverter temperature
2210A6;0:8::-40:4:::::Rear motor inverter, coolant temperature;16:8::-40:4:::::Motor inverter, maximum temperature
2210A7;0:8::-40:4:::::Boosting converter temperature, upper;8:8::-40:4:::::Boosting converter temperature, lower
2210A8;0:8::-40:4:::::Generator inverter temperature;8:8::-40:4:::::Generator inverter temperature after ignition on;16:8::-40:4:::::Maximum generator inverter temperature
2210B0;0:16:0.5::3:::::Boost converter voltage before boosting;16:16:0.5::3:::::Boost converter voltage after boosting
2210B2;0:8::-40:4:::100::Inverter coolant temperature
221112;0:16:0.0030518::1:::::Inverter water pump duty
22111C;0:8:0.78125::2:::::DC-DC converter output current
22111D;0:8:0.07812::3:::::DC-DC converter low side voltage
22111E;0:16:0.1220703::3:::::DC-DC converter high side voltage
22111F;0:16:0.1220703::3:::::DC-DC converter, target voltage before charging
2215E5;0:8:0.5::5:::::12V battery full charge capacity
2215E8;0:32:0.1::5:::::12V battery charge, total;32:32:0.1::5:::::12V battery discharge, total;80:16:::29:::::Ready-on time, total
2215EE;0:8:0.31448:0.0125:3:::::12V battery voltage
2215F7;0:16:0.0038147:-125:2:::::12V battery current
2215F8;0:16:0.1:-40:4:::::12V battery temperature
221609;0:16:0.1::3:::100::HV battery charge voltage
221802;0:8:0.1926452:-12500:2:::::Auxiliary battery current;16:8:0.5::1:::::Hybrid battery 1 fan
221814;0:16:0.003882573:-50:4:::::Hybrid battery temperature 1;16:8::-50:4:::::Hybrid battery temperature 2;32:16:0.003882573:-50:4:::::Hybrid battery temperature 3
221829;0:8::-50:4:::::HV battery maximum temperature
22182A;0:8::-50:4:::::HV battery minimum temperature
221F05;0:8::-40:4:::::Coolant temperature
221F0D;0:8:::16:::::Vehicle speed
221F42;0:16:0.001::3:::::12V battery voltage smoothed
221F46;0:8::-40:4:::::Ambient temperature
221F49;0:8:0.3921569::1:::::Accelerator pedal, position 1
221F4A;0:8:0.3921569::1:::::Accelerator pedal, position 2
221F5B;0:8:0.3921569::1:::::State of charge
221F9A;16:16:0.015625::3:::::HV battery voltage;32:16:0.1::2:s::::HV battery current
221FA6;0:32:0.1::6:::::Odometer
22F19A;16:8:4::3:::::Hybrid battery voltage
=7E0/7E8///
2121;0:8:::16:c::::Cruise control speed;0:16:::6:::::Distance traveled with MIL on;8:8:::16:c::::Cruise control speed;16:8:0.4:-51.2::c::::Requested driving force;24:1:::7:c::::Cruise control, on;25:1:::25:c::::Cruise control, activated?;26:1:::7:c::::Cruise control indicator;28:1:::25:c::::Cruise control ready?;30:1:::7:c::::Cruise control, main switch;32:1:::7:c::::Cruise control stop light switch 1;33:1:::7:c::::Cruise control stop light switch 2;35:1:::7:c::::Resume/accelerate switch;36:1:::7:c::::Coast switch;37:1:::7:c::::Cancel switch
2125;4:1::::c::::Power steering;5:1::::c::::Stop light;6:1::::c::::Cruise control live brake cancel;11:1::::c::::Starter signal;12:1::::c::::Starter control;16:1::::c::::Electrical load signal 1;17:1::::c::::Electrical load signal 2;24:1::::c::::Shift SW status, parking;25:1::::c::::Shift SW status, reverse;26:1::::c::::Shift SW status, neutral;27:1::::c::::Shift SW status, drive;32:1::::c::::Sports mode selection;33:1::::c::::Sports shift up;34:1::::c::::Sports shift down;42:1::::c::::Pattern switch;53:1::::c::::Neutral position;61:1::::c::::TC;64:1:::7:c::::A/C compressor
2128;0:24::::cv::::Engine module 2128 first value, raw;0:24:::6:v::::Odometer
2145;8:8:25::17:c::::Misfire RPM;16:8:0.015625:::c::::Misfire load;24:8::::c::::Cylinder #1 misfire count;32:8::::c::::Cylinder #2 misfire count;40:8::::c::::Cylinder #3 misfire count;48:8::::c::::Cylinder #4 misfire count;56:8::::c::::All cylinders misfire count;64:8::::::::Cylinder #6 misfire count;64:16::::c::::Ignition trigger count;80:8::-128:1:c::::Misfire margin;96:8::-128:1:::::Misfire margin
2100;104:8:::1:::::Calculated engine load;112:8:::4:::::Engine coolant temperature;120:8:::1:v::::Short term fuel trim, bank 1;120:8::::v:::117:Fuel system status;128:8:::1:::::Long term fuel trim, bank 1;136:8:::1:v::::Short term fuel trim, bank 2;136:8:0.78125:-100:1:v::::Short term fuel trim;144:8:::1:v::::Long term fuel trim, bank 2;144:8:0.78125:-100:1:v::::Long term fuel trim;152:8:::9:::::Intake manifold absolute pressure;160:16:::17:::::Engine RPM;168:8:0.78125:-100:1:::::Total fuel trim;176:8:::16:::::Vehicle speed;184:8:::15:::::Timing advance;184:16:0.001::22:::::Injector pulse width;192:8:::4:::::Intake air temperature;200:8:::36:::::Mass air flow;216:8:::1:v::::Throttle position;216:8:0.5:-64:15:v::::Desired ignition timing advance;232:8:::3:::::Oxygen sensor 1 bank 1;240:8:::3:::::Oxygen sensor 2 bank 1;248:8:::3:::::Oxygen sensor 1 bank 2;256:8:::3:::::Oxygen sensor 2 bank 2;272:8:0.3921569::1:::::Calculated engine load;280:8:::17:::::Engine RPM, commanded;280:16:0.25::17:::::Engine speed;288:8:::3:::::Throttle position sensor voltage;296:8:7.843137::17:::::Target idle speed;296:16:::22:::::Fuel injection timing bank 1;312:16:::22:::::Fuel injection timing bank 2;320:8:::16:::::Vehicle speed;328:8:::9:::::Barometric pressure;336:8::-40:4:::::Engine coolant temperature;344:8::-40:4:::::Intake air temperature;352:8:::9:::::Barometric pressure;360:8:0.3921569::1:::::Evaporative purge duty cycle;384:8:::1:::::Total fuel trim;392:8:::3:v::::Control module voltage;392:8:0.3529412:-45.18:15:v::::Variable valve timing angle deviation;416:8:::1:::::Fuel level;464:8:0.3921569::1:::::Idle air control throttle opening;472:8:0.01960784::3:::::Throttle position sensor 1 voltage;480:8:0.01960784::3:::::Throttle position sensor 2 voltage;488:8:0.01960784::3:::::Accelerator pedal sensor 1 voltage;496:8:0.01960784::3:::::Accelerator pedal sensor 2 voltage;504:8:0.3921569::1:::::Accelerator pedal position;512:8:0.3921569::1:::::Throttle position;520:8:0.3921569::1:::::Target throttle position;592:8:0.005::3:::::Oxygen sensor bank 1 sensor 1 voltage;600:8:0.005::3:::::Oxygen sensor bank 1 sensor 2 voltage;776:16:0.001::3:::::Battery voltage;792:8:0.3921569::1:::::Fuel tank level;800:8:40:-2000:9::-40:::A/C refrigerant absolute pressure;960:8:0.1::3:::::Commanded generator regulated voltage;995:1:::::::118:A/C compressor relay state;998:2:::::::119:Radiator fan state;1014:1:::::::120:Intake tuning solenoid command;1015:1:::::::118:Fuel pump command;1057:1:::::::118:Cabin blower switch state;1060:1:::::::118:A/C operation command;1062:1:::::::118:Starter relay output;1066:1:::::::121:Clutch pedal switch;1069:1:::::::118:Electrical load state;1070:1:::::::118:Brake pedal switch;1072:1:::::::118:Speed limiter switch;1074:1:::::::122:Cruise control on/off switch;1075:1:::::::122:Cruise control cancel switch;1076:1:::::::122:Cruise control set/coast switch;1077:1:::::::122:Cruise control resume/accelerate switch;1083:1:::::::118:Speed limiter main switch;1084:1:::::::123:Speed limiter state;1094:1:::::::124:Closed throttle state;1095:1:::::::118:Fuel cut state;1102:1:::::::123:Oxygen sensor bank 1 sensor 2 active state;1103:1:::::::123:Oxygen sensor bank 1 sensor 1 active state;1118:2:::::::125:Intake tuning valve actuator state
2101;0:1:::7:::::MIL;0:8:0.3921569::1:::::Calculated load_7e0;1:7::::::::Number of emission DTCs;8:16:0.001525902::1:v::::Vehicle load;8:16:0.3921569::1:v::::Vehicle load;24:16:::36:v::655.35::Mass air flow;24:16:0.01::36:v::::Mass air flow;32:8:::9:::::Manifold absolute pressure;40:8:::9:v::::Manifold absolute pressure;40:8::-40:4:v::::Intake air temperature;48:8::-40:4:v::::Intake air;48:8:::9:v::::Barometric pressure;56:8::-40:4:v::::Ambient temperature;56:8:::9:v::::Atmosphere pressure;64:8:::9:v::::Atmosphere pressure;64:8::-40:4:v::::Coolant temperature;64:16:0.25::17:::::Engine speed;72:8::-40:4:::::Coolant temp;72:16:0.25::17:::::Engine speed;80:8:::16:::::Vehicle speed;80:16:::17:v::16383::Engine speed;80:16:0.25::17:v::::Engine speed;88:8:::16:::::Vehicle speed;96:8:::16:::::Vehicle speed;96:16:::10:::::Engine run time;104:16:::10:::::Engine run time;112:8:0.3921569::1:::::Throttle sensor position;120:8:0.3921569::1:::::Throttle sensor position;128:8:0.3921569::1:::::Throttle sensor volt %, 1;136:8:0.3921569::1:::::Throttle sensor volt %, 2;144:8:0.3921569::1:::::Accelerator sensor volt %, 1;152:8:0.3921569::1:v::::Accelerator sensor volt %, 2;152:8::::v::::Warm-up cycles since DTCs cleared;160:8:0.3921569::1:v::::Throttle motor DUTY;160:8::::v::::Warm-up cycles since DTCs cleared;168:8::::::::Warm-up cycles since DTCs cleared;168:16:::21:::::Time since DTCs cleared;176:8::::::::Warm-up cycle cleared DTC;176:16:::21:::::Time since DTCs cleared;184:16:0.001::3:v::::Battery voltage;184:16:::21:v::::Time since DTCs cleared;192:16:::21:v::::Time after DTC cleared;192:16:0.001::3:v::::Battery voltage;200:16:0.001::3:::::Battery voltage;208:16:::3:::65.535::Battery voltage;224:8::-40:4:::::Engine oil temperature
2103;0:8:::::::73:Fuel system 1 status;8:8:::::::73:Fuel system 2 status;16:8:0.78125:-100:1:::::Short FT B1S1;24:8:0.78125:-100:1:::::Long FT B1S1;32:8:::15:v::::Ignition advance;32:8:0.78125:-100:1:v::::Short term fuel trim, bank 2;32:8:0.5:-64:15:v::::Ignition timing advance;40:8:0.3921569::1:v::::EVAP purge duty;40:8:0.78125:-100:1:v::::Long term fuel trim, bank 2
2104;0:8:0.3921569::1:::::Calculated engine load;0:16:0.000030365454:::::::Target air-fuel ratio;16:16:0.000030365454:::::::AF lambda, bank 1 sensor 1;32:16:0.0001219196::3:::::Air fuel sensor voltage, bank 1 sensor 1;48:16:0.000030365454:::::::Air-fuel ratio, bank 2 sensor 1;64:16::-128:23:v::127.99::Air fuel sensor current, bank 1 sensor 1;64:16:0.00390625:-128:23:v::::Air-fuel sensor current, bank 1 sensor 1;64:16:0.0001219196::3:v::::Air-fuel sensor voltage, bank 2 sensor 1;80:8:0.005::3:::::O2S, bank 1 sensor 2;96:16:0.00390625:-128:23:::::Air-fuel sensor current, bank 1 sensor 1;128:16:0.00390625:-128:23:::::Air-fuel sensor current, bank 2 sensor 1;144:8:0.005::3:::::O2S, bank 1 sensor 2;160:8:0.005::3:::::O2S, bank 2 sensor 2
2105;0:8::-40:4:::::Engine coolant temperature;16:16:0.1:-40:4:::::Catalyst temperature B1S1;32:16:0.1:-40:4:::::Catalyst temperature B1S2;48:16:0.1:-40:4:::::Catalyst temperature, bank 1 sensor 2
2106;0:1:::7:::::MIL;0:8:0.78125:-100:1:::::Short term fuel trim, bank 1;1:7::::::::Number of emission DTC;13:1:::7:::::Complete parts monitor_avail;14:1:::7:::::Fuel system monitor_avail;15:1:::7:::::Misfire monitor_avail;16:1:::7:::::EGR/VVT monitor_avail;17:1:::7:::::O2S heater monitor_avail;18:1:::7:::::O2S monitor_avail;19:1:::7:::::A/C monitor_avail;20:1:::7:::::2nd air monitor_avail;21:1:::7:::::EVAP monitor_avail;22:1:::7:::::Heated catalyst monitor_avail;23:1:::7:::::Catalyst monitor_avail;24:1:::7:::::EGR/VVT monitor_incmpl;25:1:::7:::::O2S heater monitor_incmpl;26:1:::7:::::O2S monitor_incmpl;27:1:::7:::::A/C monitor_incmpl;28:1:::7:::::2nd air monitor_incmpl;29:1:::7:::::EVAP monitor_icmpl;30:1:::7:::::Heated catalyst monitor_incmpl;31:1:::7:::::Catalyst monitor_incmpl;48:16:::6:::::MIL ON run distance;64:16:::21:::::Running time from MIL ON
2107;0:8:0.7809804:-100:1:::::Long-term fuel trim, bank 1
210D;0:8:::16:::::Vehicle speed
210E;0:8:0.5:-64:15:::::Ignition advance
210F;0:8::-40:4:::::Intake air temperature
2110;0:16:0.01::36:::::Mass air flow
2111;0:8:0.3921569::1:::::Throttle position
2114;0:8:0.004996078::3:::::Oxygen sensor voltage, bank 1 sensor 1
2124;0:16:0.000030517578:::::::Oxygen sensor 1 equivalence ratio;2:1:::7:::::Communication with HV;4:1:::7:::::Communication with brake;5:1:::7:::::Communication with air conditioner;6:1::::::::Communication with valvematic;16:16:0.0001220703::3:::::Oxygen sensor 1 voltage
212E;0:8:0.3921569::1:::::Evaporative purge duty
2131;0:16:0.009765625::15:::::Valvematic current angle
2137;0:8:0.6247059:-40::::::Initial engine coolant temperature;8:8:0.625:-40:4:::::Initial intake air temperature;16:16:0.03125:-1024:15:::::Knock correct learn value;32:16:0.03125048:-1024:15:::::Knock adjust;48:16:0.03125048:-1024:15:::::Knock feedback;64:16::::::::Evaporative purge flow, raw count;80:16:10::21:::::IG OFF elapsed time;96:16:::6:::::Dist battery cable disconnect;120:1::::::::Immobilizer communication on;121:1:::7:::::Fuel cut;125:1::::::::Closed throttle position switch on;127:1::::::::Fuel cut TAU on
2138;72:8:2::1:::100::Diesel particulate filter accumulation level
2139;3:1::::::::Acoustic control induction system vacuum switching valve on;11:1::::::::Evaporative purge vacuum switching valve on;14:1::::::::Fuel pump/speed status on;22:1::::::::Variable valve timing control status 1 on;30:1::::::::Torque converter and TE1 on;34:1::::::::Electric fan motor on;46:1::::::::Accessory relay on;47:1::::::::Starter relay on
213A;0:16:0.009765625::15:::::Valvematic, target angle;16:16:0.006103516::1:::::Purge cut vacuum switching valve duty;24:16:0.006103516::1:::::Purge cut vacuum switching valve duty, 2013 and earlier;32:16:0.006103516::1:::::A/F heater duty bank 1 sensor 1;40:16:0.006103516::1:::::A/F heater duty bank 1 sensor 1, 2013 and earlier;48:16:0.000076295109::2:::::O2 heater current val bank 1 sensor 2;56:16:0.000076295109::2:::::O2 heater current val bank 1 sensor 2, 2013 and earlier;68:1::::::::O2 heater b1s2_active;76:1::::::::O2 heater b1s2_active, 2013 and earlier
213C;0:16:0.00000003125::14:::0.002::Injection volume per 10 injections, cylinder 1;16:16:0.001::22:::::Injection duration for cylinder 1;32:8:0.390625:-50:1:::::Total fuel trim, bank 1
213E;0:16:0.1:-40:4:::::Catalyst temperature, bank 1 sensor 2, variant 2
2141;0:8:0.01953125::3:::::Throttle sensor open position 1;8:8:0.01953125::3:::::Throttle sensor open position 2;16:8:0.4882812::15:::::Accelerator fully close learn 1;24:8:0.4882812::15:::::Accelerator fully close learn 2;32:8:0.01953125::3:::::Throttle position command;40:16:0.006103516::1:::::Accelerator position;56:16:0.001220703::3:::::+BM voltage;72:8:0.01953125::3:::::Accelerator sensor out, number 1;80:8:0.01953125::3:::::Accelerator sensor out, number 2;88:8:0.01953125::3:::::Throttle position, number 1;96:8:0.01953125::3:::::Throttle position, number 2;104:8:0.01953125::3:::::Throttle require position;112:8:0.01953125::3:::::Throttle fully close learn;120:8:::1:::::Throttle motor duty, open;128:8:::1:::::Throttle motor duty, close;136:8:0.078125::2:::::Throttle motor current;144:1::::::::System guard on;145:1::::::::Open side malfunction on;146:1::::::::Actuator power supply on;148:1::::::::Accelerator idle position on;149:1::::::::Throttle idle position on
2142;0:16:0.003814755:-125:2:::::Battery current;16:16:::4:::6513.5::Battery temperature;32:16:0.001220703::3:::::Alt voltage - non active test;48:16:0.001220703::3:::::Alt voltage - active test;64:16:0.006103516::1:::::Alternator output duty
2144;0:16:0.006102083::1:v::::Variable valve timing aim angle 1;0:16::::v::::Variable valve timing aim angle 1, raw count;16:16:0.006102083::1:::::Variable valve timing oil control valve duty 1;32:16:0.009764248::15:::::Variable valve timing change angle 1
2147;0:8::::::::Exhaust gas recirculation step position
2149;0:16:0.25:::::::Requested engine torque;16:8:25::17:::::High voltage, target engine speed;24:16::-32768:20:::::Actual engine torque;40:8:::10:::::Engine run time, up to 255 sec. only;48:8:0.1::10:::::Request engine run time;56:8:0.1::10:::::Judge time engine ignition;64:8:0.1::10:::::Judge time engine output;72:16:0.001220691:::::::Idle speed control learning value, l/s;88:1:::7:::::Engine independent control;89:1:::7:::::Request warm-up;90:1:::7:::::Racing operation;91:1:::7:::::Engine independent;92:1:::7:::::Fuel cut for engine stop request;93:1:::7:::::Idle speed control learning
2151;0:16:10::22:::::Engine starting time;16:16:0.78125::17:::::Engine speed, starter off;32:1:::7:::::Immobilizer fuel cut;33:7::::::::Starter count;40:16:0.01::6:::::Previous trip distance;56:8::-40:4:::::Variable valve timing oil temperature;64:8::-40:4:::::Intake air temperature, previous trip;72:8::-40:4:::::Engine oil temperature;80:8::-40:4:::::Engine oil temperature, previous trip;88:8::-40:4:::::Ambient temperature for A/C;96:8::-40:4:::::Ambient temperature, previous trip;104:16:0.007629395::15:::::Throttle position;120:16:0.001220703:::::::Idle speed control flow;136:16:0.007629395::15:::::Idle speed control position;168:16:0.001220703:-40::::::Idle speed control feedback;184:16:0.001220703:-40::::::Idle speed control learning value;200:16:0.001220703:-40::::::Electric load feedback;216:16:0.001220703:-40::::::Air conditioner feedback;232:1:::7:::::Neutral range status;233:1:::7:::::Neutral control;234:1:::7:::::Low revolution control;235:1:::7:::::Variable valve timing advance fail;236:1:::7:::::Low revolution for engine start;237:1:::7:::::Engine start hesitation
2152;0:8:0.0625::15:::::Idle spark advance control 1;8:8:0.0625::15:::::Idle spark advance control 2;16:8:0.0625::15:::::Idle spark advance control 3;24:8:0.0625::15:::::Idle spark advance control 4;32:16:0.78125::17:::::Minimum engine speed;48:16:0.001220703:-40::::::Engine stall control FB flow;64:16:1.048828:::::::Fuel cut time
2154;0:16:0.78125::17:::::Engine speed of cylinder 1;16:16:0.78125::17:::::Engine speed of cylinder 2;32:16:0.78125::17:::::Engine speed of cylinder 3;48:16:0.78125::17:::::Engine speed of cylinder 4;64:16:0.78125::17:::::Average engine speed of all cylinders
2181;0:8:50::17:::::Turbine speed;8:16:0.000076295109::3:::::Turbine speed sensor voltage;24:8:50::17:::::Input shaft speed;32:8:50::17:::::Output shaft speed;40:16:0.000076295109::3:::::Output speed sensor voltage
2182;0:16:0.00390625:-40:4:::::Transmission temperature, pan;16:16:0.00390625:-40:4:::::Transmission temperature, torque converter
2183;1:1::::::::Transmission oil pressure calibration, complete;2:1::::::::G sensor calibration, complete;8:16:0.001220703::3:::::G sensor learning value
2185;0:8::::v::20::Gear;0:8::::v::::Gear, variant;8:1:::7:::::Torque converter lock-up
21B2;0:16:0.03125048:-64:15:::::Knock adjust;16:16:0.03125048:-64:15:::::Knock feedback
21BD;0:8:50::17:::::Transmission output shaft speed
21BE;0:8:40::9:::::Continuously variable transmission oil pressure
21C1;104:8::::::::Cylinder number;120:8::::::::Destination;128:8::1900::::::Model year
21CD;0:8:1.000051:-128.0066:20:::::ICE, actual torque
21D3;8:8:::16:::::Cruise control speed;25:1:::7:::::Cruise control on
21D9;0:16:0.00390625:-40:4:::::Transmission fluid temperature, variant 14;24:8::-40:4:::::Transmission fluid temperature, variant 21;32:16:0.00390625:-40:4:::::Transmission fluid temperature, variant 5;48:16:0.00390625:-40:4:::::Transmission fluid temperature, variant 8
21DA;0:8::::::::Current gear
21DD;7:1:::37:::::Continuously variable transmission learning complete
21E1;0:8::::::::Codes, include history
21E3;0:1::::::::Check mode on;2:1::::::::Vehicle speed sensor test result, incomplete;5:1::::::::Misfire test result, incomplete;7:1:::7:::::OXS1, A/FS2 test result, incomplete;15:1::::::::A/F test results 1, incomplete
21E4;0:8:0.1278431::22:::::Injector pulse width
21E6;1:1:::7:::::Idle control;2:1:::7:::::Air conditioning compressor;9:1:::7:::::Fuel cut
21E7;0:8::::::::Exhaust gas recirculation valve step
21ED;0:8:0.6235294::4:::::Exhaust gas recirculation temperature
21F3;0:8:0.128::22:::::Fuel injection timing;16:8:0.128::22:::::Injector pulse width
220005;0:8::-40:4:::::Coolant temperature
22002F;0:8:0.3921569::1:::::Fuel level
220202;0:8::::::::Number of DTCs
220301;0:16:0.0009765625::3:::5::Manifold absolute pressure sensor voltage
220307;0:16:0.003051758::1:::100::Low pressure fuel pump commanded duty cycle
220316;0:16:0.003051758::1:::100::Intake camshaft solenoid duty cycle
220317;0:16:0.003051758::1:::100::Exhaust camshaft solenoid duty cycle
220318;0:16:0.0625::15:s:-50:60::Intake camshaft timing, actual
220319;0:16:0.0625::15:::50::Exhaust camshaft timing, actual
220324;0:16:0.004887586::3:::5::High pressure fuel rail sensor voltage
22032B;0:8:0.5::1:::100::Accelerator pedal position
22035F;0:16:0.0009765625::3:::1::Rear O2 voltage
220393;0:16:0.02000001::12:::68.9476::A/C compressor pressure
2203BA;0:16:0.004887585::3:::5::Ambient air temperature sensor voltage
2203BD;0:16:0.0001220703:::s::3.9::Closed loop lambda correction
2203DC;0:16:0.1::12:::241.3166::High pressure fuel pressure desired
2203E8;0:16:0.000061035156:::s:-1:1::Octane adjust ratio
2203EC;0:16:0.001953125::15:s::::Ignition correction, cylinder 1
220415;0:16:::9:s::::Engine oil pressure
22057D;0:8:0.5:-40:4:::::Ambient temperature, alternate
220700;0:8::::::::Intake temperature fault
220914;0:16:0.001::3:::::APP sensor 1 voltage
220915;0:16:0.001::3:::::APP sensor 2 voltage
220917;0:16:0.001::3:::::Throttle position 1 voltage
220918;0:16:0.001::3:::::Throttle position 2 voltage
22091A;0:16:0.001953125::15:::::Throttle control desired
22093C;0:16:0.001953125::15:::::Throttle position actual
22099B;0:8:::7:::1::A/C compressor, state
22101E;0:16::::::::Trip counter
2210A3;0:8:0.256::22:::::Fuel injection 1 pulse width
2210E5;0:16:2::6:::::Odometer
2210E7;0:8::-40:4:::::Engine oil temperature
2210EC;0:8::-50:15:::::Exhaust VVT retard angle right
2210ED;0:8::-50:15:::::Exhaust VVT retard angle left
221155;0:8:100::6:::::Estimated distance to oil change
221166;0:16:0.003051758::1:::100::Evaporative purge
2211BE;0:8::::::::Intake VVT cleaning self-recovery counter
2211BF;0:8::::::::Exhaust VVT cleaning self-recovery counter
22122F;0:8:0.3921569::1:::::Clutch pedal position
221233;0:8:0.3921569::1:::::Brake pedal position
221275;0:8:0.08::3:::::Throttle motor voltage
221276;0:8:0.02::3:::::Sub throttle sensor
221277;0:8:0.02::3:::::Main throttle sensor
221278;0:8:0.02::3:::::Sub accelerator sensor"""
    const val SUZUKI_1 = """=7E0/7E8///
221279;0:8:0.02::3:::::Main accelerator sensor;0:16:0.004887586::3:::5::Intake temperature sensor voltage
221289;0:16:0.01::36:::::Idle mass air flow
22128A;0:16:0.01:-300:36:::::Idle mass air flow feedback correction
22128B;0:16:0.01:-300:36:::::Idle speed control learning value
22128C;0:8:0.01::36:::::Idle A/C load correction
22128D;0:8:0.01::36:::::Electric load feedback value
22128E;0:16:0.01:-300:36:::::Idle dirty throttle correction
22128F;0:8::-50:15:::::Intake VVT advance, target angle right
221290;0:8::-50:15:::::Intake VVT advance, target angle left
221291;0:8::-50:15:::::Exhaust VVT retard, target angle right
221292;0:8::-50:15:::::Exhaust VVT retard, target angle left
221295;0:8:0.7811765:-100:1:::::Purge density learn value
221298;0:16:::17:::::Transmission turbine speed
221299;0:8:::1:::100::Transmission lock-up
2212CE;0:8:0.5:-40:4:::::Ambient temperature for sensor signal
2212D1;0:8:0.5:-40:4:::::Ambient temperature for control
221310;0:16:0.01:-40:4:::::Engine oil temperature
221352;0:8:0.3921569::1:::::Split ratio of fuel injection 1
221353;0:8:0.3921569::1:::::Split ratio of fuel injection 2
221354;0:8:0.3921569::1:::::Split ratio of fuel injection 3
221355;0:8:0.3921569::1:::::Split ratio of fuel injection 4
221357;0:16:0.004::22:::::Direct fuel injection time 1
221358;0:16:0.004::22:::::Direct fuel injection time 2
221359;0:16:0.004::22:::::Direct fuel injection time 3
22135A;0:16:0.004::22:::::Direct fuel injection time 4
2216E8;0:16:0.003051804::1:::::Generator field coil control duty
2216E9;0:16:0.125::3:::::Generator output voltage
221E1F;0:8::::::6::Gear, engaged
229800;0:16:0.0009765625::3:s::5::A/C compressor pressure sensor voltage
22DD01;0:24:::6:::::Odometer
22F404;0:8:0.3921569::1:::::Engine load
22F406;0:8:0.78125:-100:1:::::Fuel trim, short term
22F407;0:8:0.78125:-100:1:::::Fuel trim, long term
22F40B;0:8:0.01000009::12:::2.482114::Manifold pressure
22F40C;0:16:0.25::17:::::Engine speed
22F40D;0:8:::16:::::Vehicle speed
22F40F;0:8::-40:4:::::Intake temperature, alternate
22F41F;0:16:::10:::::Engine run time
22F421;0:16:::6:::::Distance with MIL
22F42F;0:8:0.3921569::1:::::Fuel level
22F430;0:8::::::::Warm-ups since DTC clear
22F431;0:16:::6:::::Distance since DTC clear
22F43C;0:16:0.1:-40:4:::::Catalyst temperature
22F443;0:16:0.3921569::1:::::Engine load, actual
22F462;0:8::-125:1:::100::Actual engine percent torque
22F463;0:16:::20:::::Engine reference torque
22F4A6;0:32:0.1::6:::::Vehicle odometer
=7E1/7E9///
2182;0:16:0.00390625:-40:4:::::Transmission fluid temperature, variant 10;16:16:0.00390625:-40:4:::::Transmission fluid temperature, variant 11
21D9;0:16:0.00390625:-40:4:::::Transmission fluid temperature, variant 14;24:8::-40:4:::::Transmission fluid temperature, variant 21;32:16:0.00390625:-40:4:::::Transmission fluid temperature, variant 9;48:16:0.00390625:-40:4:::::Transmission fluid temperature, variant 12
21DA;0:8:12750::17:::6::Torque converter turbine wheel speed
221067;0:8:32::17:::::Turbine speed
2211CB;0:16:32::17:::::Turbine revolution speed
221E1C;0:16:0.0625::4:::3871.111::Transmission temperature
=7E2/7EA///
2101;0:8:0.3921569::1:::::Calculated load_7e2;8:8:::9:::::Manifold air pressure_7e2;16:8::-40:4:::::Intake air temperature_7e2;24:8::-40:4:::::Ambient temperature;32:8:::9:::::Atmosphere pressure_7e2;40:8::-40:4:::::Engine coolant temperature_7e2;48:16:0.25::17:::::Engine speed_7e2;64:8:::16:::::Vehicle speed_7e2;72:16:::10:::::Engine run time;88:8:0.3921569::1:::::Throttle position;96:8:0.3921569::1:::::Accelerator pedal position 1;104:8:0.3921569::1:::::Accelerator pedal position 2;112:8::::::::DTC clear warm up;120:16:::6:::::DTC clear run distance;136:16::::::::DTC clear min, raw count;152:16:0.001::3:::::+B;168:8:0.3921569::1:::::State of charge, all bat
2121;0:8:::16:::::Cruise control vehicle speed;8:8:::16:::::Cruise control remembered vehicle speed;24:1:::7:::::Cruise operation status;25:1:::7:::::Cruise control;35:1:::7:::::Cruise resume and accelerate switch;36:1:::7:::::SET/COAST switch;37:1:::7:::::Cancel switch
2141;0:8:0.01952941::3:::::Shift sensor main;8:8:0.01952941::3:::::Shift sensor sub;16:8:0.01952941::3:::::Shift sensor select main;24:8:0.01952941::3:::::Shift sensor select sub;32:8::-40::::::Auxiliary battery temperature;40:16:0.25::17:::::Engine rev, sensor;56:8:0.3137207::3:::::Park position switch terminal voltage
2161;0:8::-40:4:::::MG1 temperature;8:8::-40:4:::::MG1 temperature at ignition on;16:8::-40:4:::::MG1 temperature max;24:16::-32768:17:::::MG1 revolution
2162;0:8::-40:4:::::MG2 temperature;8:8::-40:4:::::MG2 temperature at ignition on;16:8::-40:4:::::MG2 temperature max;24:16::-32768:17:::::MG2 revolution
2167;0:16:0.125:-4096:20:::::MG1 torque;16:16:0.125:-4096:20:::::MG1 torque execution value;32:8::::::::MG1 control mode, pwm=0,variable pwm=1,rectangular wave=2
2168;0:16:0.125:-4096:20:::::MG2 torque;16:16:0.125:-4096:20:::::MG2 torque execution value;32:8::::::::MG2 control mode, pwm=0,variable pwm=1,rectangular wave=2
2170;0:8::-40:4:::::Inverter MG1 temperature;8:8::-40:4:::::Inverter MG1 temperature at ignition on;16:8::-40:4:::::Inverter MG1 temperature max;24:1:::7:::::MG1 gate status
2171;0:8::-40:4:::::Inverter MG2 temperature;8:8::-40:4:::::Inverter MG2 temperature at ignition on;16:8::-40:4:::::Inverter MG2 temperature max;24:1:::7:::::MG2 gate status
2174;0:8::-40:4:::::Boost converter temperature, upper;8:8::-40:4:::::Boost converter temperature, lower;16:8::-40:4:::::Boost converter temperature at ignition on;24:8::-40:4:::::Boost converter temperature max;32:1:::7:::::Converter gate status;33:1:::7:::::Input over-voltage to converter;34:1:::7:::::Input over-voltage to inverter;40:16:0.5::3:::::Vl-voltage before boosting;56:16:0.5::3:::::Vh-voltage after boosting
2175;1:1:::7:::::Prohibit DC/DC converter signal;2:1:::7:::::A/C gate status;3:1:::7:::::Water pump running;8:16:::17:::::Inverter water pump revolution;24:8::-40::v::::Inverter coolant temperature;24:8::-40:4:v::::Inverter coolant temperature
2178;0:1:::7:::::MG1 inverter shutdown;1:1:::7:::::MG1 inverter fail;8:1:::7:::::MG2 inverter shutdown;9:1:::7:::::MG2 inverter fail
2179;0:16:0.006102083::1:::::DC/DC converter, target pulse duty;16:8:6.25::1:::::Water pump run control duty;24:1:::7:::::Converter shutdown;25:1:::7:::::Converter fail
217C;0:8:50::43:::::MG1 carrier frequency;8:8:50::43:::::MG2 carrier frequency
217D;0:8:0.5::1:::::Boost ratio;8:8::::::::Converter carrier frequency, 9.55khz=0,9.13khz=1,8.71khz=2,8.29khz=3,7;16:8:50:::v::::Air conditioning consumption power, w;16:8:50::30:v::::A/C electric power
2181;0:16:0.001220569::3:::::Battery block 1 voltage;16:16:0.001220569::3:::::Battery block 2 voltage;32:16:0.001220569::3:::::Battery block 3 voltage;48:16:0.001220569::3:::::Battery block 4 voltage;64:16:0.001220569::3:::::Battery block 5 voltage;80:16:0.001220569::3:::::Battery block 6 voltage;96:16:0.001220569::3:::::Battery block 7 voltage;112:16:0.001220569::3:::::Battery block 8 voltage;128:16:0.001220569::3:::::Battery block 9 voltage;144:16:0.001220569:::v::::Battery block 10 voltage, raw count;144:16:0.001220569::3:v::::HV battery block 10 voltage;160:16:0.001220569::3:::::Battery block 11 voltage;176:16:0.001220569::3:::::Battery block 12 voltage;192:16:0.001220569::3:::::Battery block 13 voltage;208:16:0.001220569::3:::::Battery block 14 voltage;224:16:0.001219196:-40:3:v::::Auxiliary battery voltage;224:16:0.001220569::3:v::::Battery block 15 voltage;240:16:0.1::3:::::Battery block 16 voltage;256:16:0.001220569::3:::::Battery block 17 voltage
2187;0:16:0.003904784:-50:4:::::High voltage battery intake air temperature;16:16:0.003904784:-50:4:::::Battery temperature TB1;32:16:0.003904784:-50:4:::::Battery temperature TB2;48:16:0.003904784:-50:4:::::Battery temperature TB3
218A;0:16:10:-327.68:23:::::Power resource IB
218E;0:8:0.5::1:::::Cooling fan 0;8:1:::7:::::Cooling fan relay status
2192;0:16:0.001220569::3:::::Battery block, minimum voltage;16:8::1::v::::Battery block number with, minimum voltage;16:8::::v::::HV battery weakest block;24:16:0.001220569::3:::::Battery block, maximum voltage;40:8::1::::::Battery block number with, maximum voltage;48:8::::::::Number of battery blocks;56:16::::::::Accumulated time of battery low;72:16::::::::Accumulated time of DC inhibit;88:16::::::::Accumulated time of battery too high;104:16::::::::Accumulated time of hot temperature
2195;0:8:0.001::33:v::::Internal resistance R01;0:8:::40:v::::HV battery block 1 internal resistance;8:8:0.001::33:v::::Internal resistance R02;8:8:::40:v::::HV battery block 2 internal resistance;16:8:0.001::33:v::::Internal resistance R03;16:8:::40:v::::HV battery block 3 internal resistance;24:8:0.001::33:v::::Internal resistance R04;24:8:::40:v::::HV battery block 4 internal resistance;32:8:0.001::33:v::::Internal resistance R05;32:8:::40:v::::HV battery block 5 internal resistance;40:8:0.001::33:v::::Internal resistance R06;40:8:::40:v::::HV battery block 6 internal resistance;48:8:0.001::33:v::::Internal resistance R07;48:8:::40:v::::HV battery block 7 internal resistance;56:8:0.001::33:v::::Internal resistance R08;56:8:::40:v::::HV battery block 8 internal resistance;64:8:0.001::33:v::::Internal resistance R09;64:8:::40:v::::HV battery block 9 internal resistance;72:8:0.001::33:v::::Internal resistance R10;72:8:::40:v::::HV battery block 10 internal resistance;80:8:0.001::33:v::::Internal resistance R11;80:8:::40:v::::HV battery block 11 internal resistance;88:8:0.001::33:v::::Internal resistance R12;88:8:::40:v::::HV battery block 12 internal resistance;96:8:0.001::33:v::::Internal resistance R13;96:8:::40:v::::HV battery block 13 internal resistance;104:8:0.001::33:v::::Internal resistance R14;104:8:::40:v::::HV battery block 14 internal resistance;112:8:0.001::33:::::Internal resistance R15;120:8:0.001::33:::::Internal resistance R16;128:8:0.001::33:::::Internal resistance R17
2198;0:16:10:-327680:23:v::::Battery pack current;0:16:0.01:-327.68:2:v::::HV battery current;16:8:0.5:-64::v::::High voltage battery charge control, kw;16:8:0.5:-64:32:v::::HV battery discharge power limit;24:8:0.5:-64::v::::High voltage battery discharge control, kw;24:8:0.5:-64:32:v::::HV battery charge power limit;32:8:0.5::1:::::Delta SOC;40:8:0.5::1:::::SOC at ignition on;48:8:0.5::1:::::SOC max;56:8:0.5::1:::::SOC min
219B;0:8::::::::Engine control module control mode, driving control mode=1,current sen;8:8::::::::Cooling fan mode 1;16:1:::7:::::Standby blower request status;24:8:0.01952941::3:::::Short circuit wave highest value
21C1;120:8::::::::Destination code;102811536:8::::::::Model code_7e2, raw count;695928576:8::::::::Engine code, P410, raw count
21C2;154160:8::::::::Engine control module code, raw count
21C3;0:16::-16383:17:::::Motor generator 2 speed;16:16:0.125:-500:20:::::Motor generator 2 torque;32:8:4::20:::::Regenerative brake torque;40:8:4::20:::::Regenerative brake torque requested;48:16::-16383:17:::::Motor generator 1 speed;64:16:0.125:-500:20:::::Motor generator 1 torque;80:16:10::30:::::Power request;96:16:::17:::::Target engine speed;112:16:::17:::::Engine speed;136:8:4:-512:20:::::Master cylinder torque;144:8:0.392::1:::::HV battery charge, hybrid control;152:8:320::30:::::HV battery discharge power limit;184:8::::::::Drive condition;192:8::-50:4:::::Motor generator 1 inverter temperature;200:8::-50:4:::::Motor generator 2 inverter temperature;208:8::-50:4:::::Motor temperature 2;216:8::-50:4:::::Motor temperature 1;224:8:2::3:::::Power resource voltage;240:8:2:-256:2:::::Power resource current;248:8:0.01960784::3:::::Shift sensor main voltage;256:8:0.01960784::3:::::Shift sensor sub voltage;264:8:0.01960784::3:::::Shift select sensor main voltage;272:8:0.01960784::3:::::Shift select sensor sub voltage;280:8:0.01960784::3:::::Shift position sensor voltage
21C4;0:1:::7:::::Loading condition;5:1:::7:::::Driving pattern 3;6:1:::7:::::Driving pattern 2;7:1:::7:::::Driving pattern 1;8:1:::7:::::Check mode;9:1:::7:::::Engine stop requested;10:1:::7:::::Engine idle requested;11:1:::7:::::Main battery charging requested;12:1:::7:::::Climate control engine run requested;13:1:::7:::::Engine stop inhibit requested;14:1:::7:::::Air conditioning requested;15:1:::7:::::Engine warm-up requested;16:8:0.392::1:::::Accelerator pedal position;24:8:2::3:::::Boost converter input voltage;32:8:2::3:::::Boost converter output voltage;40:8::-50:4:::::Boost converter temperature;48:8:0.706::15:::::Crank position;61:1:::7:::::System main relay 3;62:1:::7:::::System main relay 2;63:1:::7:::::System main relay 1;64:1:::7:::::Motor generator 1 inverter gate;65:1:::7:::::Motor generator 2 inverter gate;66:1:::7:::::Boost converter gate;67:1:::7:::::Air conditioning inverter gate;69:1:::7:::::Smart key;71:1:::7:::::Boost converter carrier frequency;72:8:4:-512:20:::::Motor generator 2 torque executed;80:8:4:-512:20:::::Motor generator 1 torque executed;88:8:0.01960784::3:::::Short circuit wave highest value;112:8:0.392::1:::::Boost converter pressure ratio;120:8:0.01960784::32:::::Air conditioning power consumption
21CE;8:16::::::::Battery pack, current value;24:16:::3:::::Battery block 1 voltage;40:16:::3:::::Battery block 2 voltage;56:16:::3:::::Battery block 3 voltage;72:16:::3:::::Battery block 4 voltage;88:16:::3:::::Battery block 5 voltage;104:16:::3:::::Battery block 6 voltage;120:16:::3:::::Battery block 7 voltage;136:16:::3:::::Battery block 8 voltage;152:16:::3:::::Battery block 9 voltage;168:16:::3:::::Battery block 10 voltage;184:16:::3:::::Battery block 11 voltage;200:16:::3:::::Battery block 12 voltage;216:16:::3:::::Battery block 13 voltage;232:16:::3:::::Battery block 14 voltage;248:16:::3:::::Battery block 15 voltage
21CF;64:16:::4:::::Temperature of battery 1;80:16:::4:::::Temperature of battery 2;96:16:::4:::::Temperature of battery 3;112:16:::4:::::Temperature of battery 4;128:16:::4:::::Temperature of battery 5;144:16:::4:::::Temperature of battery 6;160:16:::4:::::Temperature of battery 7;176:16:::4:::::Temperature of battery 8
21D0;120:8:::44:::::Internal resistance 1;128:8:::44:::::Internal resistance 2;136:8:::44:::::Internal resistance 3;144:8:::44:::::Internal resistance 4;152:8:::44:::::Internal resistance 5;160:8:::44:::::Internal resistance 6;168:8:::44:::::Internal resistance 7;176:8:::44:::::Internal resistance 8;184:8:::44:::::Internal resistance 9;192:8:::44:::::Internal resistance 10;200:8:::44:::::Internal resistance 11;208:8:::44:::::Internal resistance 12;216:8:::44:::::Internal resistance 13;224:8:::44:::::Internal resistance 14;232:8:::44:::::Internal resistance 15
21D3;0:8:::16:::::Cruise control set speed;8:8:0.3922::1:::::Cruise control throttle opening;16:1:::7:::::Shift in drive;17:1:::7:::::Cruise control active;18:1:::7:::::Cruise control indicator;21:1:::7:::::Cruise control ready;23:1:::7:::::Cruise control main switch;26:1:::7:::::Cruise control cancel switch;27:1:::7:::::Cruise control set switch;28:1:::7:::::Cruise control resume switch;29:1:::7:::::Stop light switch 1, main processor;30:1:::7:::::Stop light switch 2, sub processor;31:1:::7:::::Stop light switch 1, sub processor
21E1;0:8::::::::Number of current code;8:8::::::::Number of history code
=7E3/7EB///
21CE;0:8:0.5::1:::::HV battery charge;8:16:0.01:-327.68:2:::::HV battery current;24:16:0.01:-327.68:3:::::HV battery block 1 voltage;40:16:0.01:-327.68:3:::::HV battery block 2 voltage;56:16:0.01:-327.68:3:::::HV battery block 3 voltage;72:16:0.01:-327.68:3:::::HV battery block 4 voltage;88:16:0.01:-327.68:3:::::HV battery block 5 voltage;104:16:0.01:-327.68:3:::::HV battery block 6 voltage;120:16:0.01:-327.68:3:::::HV battery block 7 voltage;136:16:0.01:-327.68:3:::::HV battery block 8 voltage;152:16:0.01:-327.68:3:::::HV battery block 9 voltage;168:16:0.01:-327.68:3:::::HV battery block 10 voltage;184:16:0.01:-327.68:3:::::HV battery block 11 voltage;200:16:0.01:-327.68:3:::::HV battery block 12 voltage;216:16:0.01:-327.68:3:::::HV battery block 13 voltage;232:16:0.01:-327.68:3:::::HV battery block 14 voltage
21CF;0:16:0.01:-327.68:4:::::HV battery intake air temperature;16:8:0.2:-25.6:3:::::HV battery fan motor voltage;24:8:0.2:-25.6:3:::::Auxiliary battery voltage;32:8::-64:32:::::HV battery charge power limit;40:8::-64:32:::::HV battery discharge power limit;48:8:0.01::1:::::HV battery charge spread;64:8::::::::HV battery fan speed;80:16:0.01:-327.68:4:::::HV battery temperature 1;96:16:0.01:-327.68:4:::::HV battery temperature 2;112:16:0.01:-327.68:4:::::HV battery temperature 3
21D0;0:8::::::::HV battery block count;8:16:::10:::::HV battery low charge time;24:16:::10:::::HV battery DC inhibit time;40:16:::10:::::HV battery high charge time;56:16:::10:::::HV battery hot temperature time;72:16:0.01:-327.68:3:::::HV battery block voltage, lowest;88:8::::::::HV battery block with the lowest voltage;96:16:0.01:-327.68:3:::::HV battery block voltage, highest;112:8::::::::HV battery block with the highest voltage;120:8:::40:::::HV battery block 1 internal resistance;128:8:::40:::::HV battery block 2 internal resistance;136:8:::40:::::HV battery block 3 internal resistance;144:8:::40:::::HV battery block 4 internal resistance;152:8:::40:::::HV battery block 5 internal resistance;160:8:::40:::::HV battery block 6 internal resistance;168:8:::40:::::HV battery block 7 internal resistance;176:8:::40:::::HV battery block 8 internal resistance;184:8:::40:::::HV battery block 9 internal resistance;192:8:::40:::::HV battery block 10 internal resistance;200:8:::40:::::HV battery block 11 internal resistance;208:8:::40:::::HV battery block 12 internal resistance;216:8:::40:::::HV battery block 13 internal resistance;224:8:::40:::::HV battery block 14 internal resistance"""
    const val SMART_0 = """=60A/481///*
220001;0:24:::6:::::Odometer
=61A/483///*
220223;8:8::-40:4:::::Charger cooling plate temperature;24:8::-40:4:::::Charger temperature;40:8::-40:4:::::Charging socket temperature
220225;16:16:0.1::2:::204.7::Charger mains current;32:16:0.1::2:::::Charging cable current code;112:16:0.1::2:::204.7::Charger HV output current
220226;16:8:0.1::3:::::Charger 12V output voltage;40:16:0.1::3:::819::Charger HV output voltage;56:16:0.1::3:::819::Charger mains voltage
22022A;24:8:::2:::::Charger current set point
=624/5A4///*
220200;16:16:0.1:-40:4:::::Electric machine 2 rotor temperature;32:16:0.1:-40:4:::::Electric machine 2 coolant temperature;48:16:0.1:-40:4:::::Electric machine 2 stator temperature 1;64:16:0.1:-40:4:::::Electric machine 2 stator temperature 2
220201;16:16:0.1::3:::100::12V system voltage, hd
220202;80:16:0.1:-819.2:2:::::AC current;96:16:0.1:-819.2:2:::::Phase U current;112:16:0.1:-819.2:2:::::Phase V current;128:16:0.1:-819.2:2:::::Phase W current
220205;16:16:::17:::::Electric machine 2 rpm;80:16:::17:::::Electric machine 1 rpm
220206;0:8:::3:::::Electric machine 2 state, diagnostic
220207;0:16:0.1:-500:20:::::Electric machine 2, actual torque
=662/5E2///*
22012C;0:8::::::::High voltage components, N129/1 locked state
22012F;0:16:::3:::::High voltage system voltage at power machine 1 unit, N129/1
220200;0:16:0.1:-500:20:::::Power machine 1, actual torque;32:16:0.5:-40:4:::::Power machine 1 stator temperature;48:16:0.1:-500:20:::::Power machine 1, maximum available torque
220203;0:8::::::::Terminal 30C state
220301;0:8::::::::Parking lock adaptation state
220302;0:8::::::::Parking lock state
220306;0:8::::::::Electric machine, N129/1 power level, 0-4;8:8::::::::Electric machine, N129/1 requested power level, 0-4
=743/763///*
220188;0:16::::::::Service level
2201A0;0:16:::6:::::Distance at trip start
2201A2;0:24:::10:::::Time at trip start
220203;0:16:::6:::::Distance to next service
220204;0:16::::::::Days to next service
220207;0:24:::6:::::Odometer
22200C;16:16:0.1:-40:4:::::Outside temperature
222104;0:24:::10:::::Trip time
=745/765///*
2125;0:8:::37:::1::Driver door locked
2174;64:16:0.75::9:::::Tire sensor 1 pressure;80:16:0.75::9:::::Tire sensor 2 pressure;96:16:0.75::9:::::Tire sensor 3 pressure;112:16:0.75::9:::::Tire sensor 4 pressure;128:8::-30:4:::::Tire sensor 1 temperature;136:8::-30:4:::::Tire sensor 2 temperature;144:8::-30:4:::::Tire sensor 3 temperature;152:8::-30:4:::::Tire sensor 4 temperature;172:1:::37:::::Tire sensor 4 battery low;173:1:::37:::::Tire sensor 3 battery low;174:1:::37:::::Tire sensor 2 battery low;175:1:::37:::::Tire sensor 1 battery low
2179;204:1:::37:::::Tire sensor 4 missing;205:1:::37:::::Tire sensor 3 missing;206:1:::37:::::Tire sensor 2 missing;207:1:::37:::::Tire sensor 1 missing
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
=79B/7BB///*
2102;0:32::::::::HV contactor cycles remaining;32:32::::::::HV contactor cycles, maximum
2104;0:16:0.015625::4:s::::HV battery temperature, minimum;16:16:0.015625::4:s::::HV battery temperature, maximum;32:16:0.015625::4:s::::HV battery temperature, average
2107;0:16:0.0009765625::3:::::Lowest cell voltage;16:16:0.0009765625::3:::::Highest cell voltage;32:16:0.015625::3:::::HV link voltage;48:16:0.015625::3:::::Sum of cell voltages;64:16:0.015625::3:::::HV battery voltage;80:16:-0.03125::2:s::::HV battery current;96:8::::::3::HV contactor state;104:8:::37:::1::HV plug interlock closed;112:8:::37:::1::Service interlock closed;136:16:0.5::17:::::Motor speed;168:8::::::7::Battery operating mode;176:8:0.125::3:::::12V supply voltage, battery controller
2108;0:16:0.01::3:::::HV battery open-circuit voltage;16:16:0.0625::1:::::Real state of charge, minimum;32:16:0.0625::1:::::Real state of charge, maximum;48:16:0.0625::1:::::State of charge;64:16:0.0625::1:::::Capacity loss;80:16:0.002777778::5:::::Initial capacity;96:16:0.002777778::5:::::Estimated capacity;112:8::::::4::Open-circuit voltage state
2125;0:8::::::3::State of charge recalibration state;8:16:0.0625::1:::::State of charge, displayed
2141;0:16:0.0009765625::3:::::Cell 1 voltage;16:16:0.0009765625::3:::::Cell 2 voltage;32:16:0.0009765625::3:::::Cell 3 voltage;48:16:0.0009765625::3:::::Cell 4 voltage;64:16:0.0009765625::3:::::Cell 5 voltage;80:16:0.0009765625::3:::::Cell 6 voltage;96:16:0.0009765625::3:::::Cell 7 voltage;112:16:0.0009765625::3:::::Cell 8 voltage;128:16:0.0009765625::3:::::Cell 9 voltage;144:16:0.0009765625::3:::::Cell 10 voltage;160:16:0.0009765625::3:::::Cell 11 voltage;176:16:0.0009765625::3:::::Cell 12 voltage;192:16:0.0009765625::3:::::Cell 13 voltage;208:16:0.0009765625::3:::::Cell 14 voltage;224:16:0.0009765625::3:::::Cell 15 voltage;240:16:0.0009765625::3:::::Cell 16 voltage;256:16:0.0009765625::3:::::Cell 17 voltage;272:16:0.0009765625::3:::::Cell 18 voltage;288:16:0.0009765625::3:::::Cell 19 voltage;304:16:0.0009765625::3:::::Cell 20 voltage;320:16:0.0009765625::3:::::Cell 21 voltage;336:16:0.0009765625::3:::::Cell 22 voltage;352:16:0.0009765625::3:::::Cell 23 voltage;368:16:0.0009765625::3:::::Cell 24 voltage;384:16:0.0009765625::3:::::Cell 25 voltage;400:16:0.0009765625::3:::::Cell 26 voltage;416:16:0.0009765625::3:::::Cell 27 voltage;432:16:0.0009765625::3:::::Cell 28 voltage;448:16:0.0009765625::3:::::Cell 29 voltage;464:16:0.0009765625::3:::::Cell 30 voltage;480:16:0.0009765625::3:::::Cell 31 voltage;496:16:0.0009765625::3:::::Cell 32 voltage;512:16:0.0009765625::3:::::Cell 33 voltage;528:16:0.0009765625::3:::::Cell 34 voltage;544:16:0.0009765625::3:::::Cell 35 voltage;560:16:0.0009765625::3:::::Cell 36 voltage;576:16:0.0009765625::3:::::Cell 37 voltage;592:16:0.0009765625::3:::::Cell 38 voltage;608:16:0.0009765625::3:::::Cell 39 voltage;624:16:0.0009765625::3:::::Cell 40 voltage;640:16:0.0009765625::3:::::Cell 41 voltage;656:16:0.0009765625::3:::::Cell 42 voltage;672:16:0.0009765625::3:::::Cell 43 voltage;688:16:0.0009765625::3:::::Cell 44 voltage;704:16:0.0009765625::3:::::Cell 45 voltage;720:16:0.0009765625::3:::::Cell 46 voltage;736:16:0.0009765625::3:::::Cell 47 voltage;752:16:0.0009765625::3:::::Cell 48 voltage
2142;0:16:0.0009765625::3:::::Cell 49 voltage;16:16:0.0009765625::3:::::Cell 50 voltage;32:16:0.0009765625::3:::::Cell 51 voltage;48:16:0.0009765625::3:::::Cell 52 voltage;64:16:0.0009765625::3:::::Cell 53 voltage;80:16:0.0009765625::3:::::Cell 54 voltage;96:16:0.0009765625::3:::::Cell 55 voltage;112:16:0.0009765625::3:::::Cell 56 voltage;128:16:0.0009765625::3:::::Cell 57 voltage;144:16:0.0009765625::3:::::Cell 58 voltage;160:16:0.0009765625::3:::::Cell 59 voltage;176:16:0.0009765625::3:::::Cell 60 voltage;192:16:0.0009765625::3:::::Cell 61 voltage;208:16:0.0009765625::3:::::Cell 62 voltage;224:16:0.0009765625::3:::::Cell 63 voltage;240:16:0.0009765625::3:::::Cell 64 voltage;256:16:0.0009765625::3:::::Cell 65 voltage;272:16:0.0009765625::3:::::Cell 66 voltage;288:16:0.0009765625::3:::::Cell 67 voltage;304:16:0.0009765625::3:::::Cell 68 voltage;320:16:0.0009765625::3:::::Cell 69 voltage;336:16:0.0009765625::3:::::Cell 70 voltage;352:16:0.0009765625::3:::::Cell 71 voltage;368:16:0.0009765625::3:::::Cell 72 voltage;384:16:0.0009765625::3:::::Cell 73 voltage;400:16:0.0009765625::3:::::Cell 74 voltage;416:16:0.0009765625::3:::::Cell 75 voltage;432:16:0.0009765625::3:::::Cell 76 voltage;448:16:0.0009765625::3:::::Cell 77 voltage;464:16:0.0009765625::3:::::Cell 78 voltage;480:16:0.0009765625::3:::::Cell 79 voltage;496:16:0.0009765625::3:::::Cell 80 voltage;512:16:0.0009765625::3:::::Cell 81 voltage;528:16:0.0009765625::3:::::Cell 82 voltage;544:16:0.0009765625::3:::::Cell 83 voltage;560:16:0.0009765625::3:::::Cell 84 voltage;576:16:0.0009765625::3:::::Cell 85 voltage;592:16:0.0009765625::3:::::Cell 86 voltage;608:16:0.0009765625::3:::::Cell 87 voltage;624:16:0.0009765625::3:::::Cell 88 voltage;640:16:0.0009765625::3:::::Cell 89 voltage;656:16:0.0009765625::3:::::Cell 90 voltage;672:16:0.0009765625::3:::::Cell 91 voltage;688:16:0.0009765625::3:::::Cell 92 voltage;704:16:0.0009765625::3:::::Cell 93 voltage;720:16:0.0009765625::3:::::Cell 94 voltage;736:16:0.0009765625::3:::::Cell 95 voltage;752:16:0.0009765625::3:::::Cell 96 voltage
2161;48:16:0.002777778::5:s::::Usable capacity, full;64:8:0.5::1:::::State of health;72:32:::6:::::Distance, battery controller
=7E0/7E8///
220163;48:16:0.1:-273.1:4:::::Boost air temperature;120:16:::13:s::::Boost pressure
220168;0:16:::13:s::::Exhaust back pressure;320:16:::13:s::::Diesel particulate filter differential pressure
22016B;288:16:2::6:::::Odometer
22016F;128:16:0.1:-273:4:::::Fuel temperature
220444;0:16:0.1428571::1:::::Particulate filter fill level
22140C;0:8::::::::Transmission gear, raw code
221414;0:8:::14:::::Fuel tank level
222017;0:16:0.46875::4:::::Radiator temperature
222030;0:16:0.09993482::14:::::Fuel tank level
222071;0:16:0.4998701::9:::::Fuel rail pressure
222095;0:8:0.75:-47.77778:4:::::Engine oil temperature
222529;0:16::::::::Particulate filter regeneration count
222961;0:16:0.1:-273.15:4:::::Exhaust gas temperature before catalyst
222984;0:16:0.1:-273.15:4:::::Exhaust gas temperature before SCR catalyst
222BB8;0:8:0.5::1:::100::Fuel pump duty cycle
228000;0:16:0.1::9:::::Exhaust pressure
228008;0:16:0.1::9:::::Barometric pressure
228010;0:16:0.1::9:::::Absolute boost pressure
228018;0:16:0.1::9:::::Particulate filter differential pressure
228020;0:16:0.1:-273.15:4:::::Exhaust gas temperature before particulate filter
228022;0:16:0.1:-273.15:4:::::Charge air temperature
228028;0:16:0.1:-273.15:4:::::Ambient air temperature
228030;0:16:0.1:-273.15:4:::::Charge air temperature
228032;0:16:0.1:-273.15:4:::::Engine oil temperature
228039;0:8:0.75:-47.77778:4:::::Engine oil temperature
22803A;0:16:0.46875::4:::::Radiator temperature
228060;0:16:0.1:-273.15:4:::::Fuel temperature
228070;0:16:10::9:::::Fuel rail pressure
228090;0:16:0.1::14:::::Fuel tank level
2280B4;0:16:0.5::9:::::Fuel rail pressure
228E2C;0:16:0.1:-273.15:4:::::Exhaust gas temperature before turbocharger
22AC2E;0:16:0.1::9:::::Barometric pressure
=7E1/7E9///
2130;8:8:::17:::::Torque converter slip;80:8::::::::Current gear;88:8::-50:4:::::Transmission fluid temperature, variant 1
2134;72:16:0.1::4:s::::Transmission fluid temperature, variant 3
220230;88:8::-50:4:::::Transmission fluid temperature, variant 2
220234;24:8::-50:4:::::Transmission fluid temperature, variant 4
=7E2/7EA///
222001;0:16:0.05625::16:v::1000::Front left wheel speed;0:16:0.05625::16:v::::Front left wheel speed;16:16:0.05625::16:v::1000::Front right wheel speed;16:16:0.05625::16:v::100::Front right wheel speed;16:16:0.05625::16:v::::Front right wheel speed;32:16:0.05625::16:v::1000::Rear left wheel speed;32:16:0.05625::16:v::100::Rear left wheel speed;32:16:0.05625::16:v::::Rear left wheel speed;48:16:0.05625::16:v::1000::Rear right wheel speed;48:16:0.05625::16:v::100::Rear right wheel speed;48:16:0.05625::16:v::::Rear right wheel speed
222002;8:16:0.000005188148::18:sv::::Longitudinal acceleration;8:16:0.00005::18:sv::::Longitudinal acceleration;24:16:0.001593372::18:sv::::Lateral acceleration;24:16:0.015625::18:sv::::Lateral acceleration;48:16:0.000061037019::41:s::::Yaw rate;72:16:0.1::15:s::::Steering wheel angle;96:16:0.01530015::12:sv::::Master break cylinder pressure;96:16:0.0153::12:sv::::Master break cylinder pressure;144:16:0.001::12:sv:-32:32::Vaccuum cylinder pressure;144:16:0.001::12:v::65::Vacuum break pressure;144:16:0.001::12:sv::::Brake booster vacuum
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
222005;0:8:0.1015686::3:::::Auxiliary battery voltage;0:16::::::::Service 22 2005 raw value
222006;0:16:0.019531::3:::::Terminal 87 feedback
222041;0:16::::s::::Vacuum pump pressure 1
222043;0:16::::s::::Vacuum pump pressure 2
222047;0:16:0.125::4:::::Coolant temperature
222308;0:8:0.1::3:::::Coolant pump voltage
222309;8:8:0.2::2:::::Coolant pump current
22230A;0:8::-50:4:::::Coolant pump temperature
222525;0:16:0.125::4:s::::Power electric unit temperature sensor, B11/5
222526;0:16:0.125::4:sv::100::HV battery coolant temperature;0:16::::v::::Service 22 2526 raw value
223008;7:1:::7:::::Terminal 15 status
223505;7:1:::7:::::Terminal 50 status
225504;0:8:0.125::3:::::Coolant pump voltage, M13/5
225506;0:8:0.125::3:::::Coolant pump voltage, M43/1
22550A;0:16:0.025::3:::::High voltage heater voltage, N33/5
22550C;7:1:::7:::::High voltage heater state, N33/5
22550F;0:8:::1:::::Radiator grill, M2/39 position
225510;0:8::::::::Radiator grill, M2/39 status, closing
226050;0:16:0.01::1:v::100::HV battery state of charge;0:16::::v::::Module 7E5 value 6050, raw
226053;0:16:0.1::2:sv::100::HV battery amperage;0:16::::v::::Module 7E5 value 6053, raw;0:16:0.1::2:sv:-1000:1000::HV battery amperage
226071;0:16:0.025::3:v::100::DC converter requested voltage;0:16::::v::::Module 7E5 value 6071, raw;0:16:0.025::3:v::1000::DC converter requested voltage
226074;0:8:::2:::::DC/DC module state, boost
226075;0:16:0.025::3:v::100::HV battery voltage;0:16::::v::::Module 7E5 value 6075, raw;0:16:0.025::3:v::::48V system voltage
226308;0:8:0.5::1:::::Battery age condition
226309;0:16:::29:::::Coolant pump operating time
22630A;0:16:::29:::::Cooling fan operating time
226321;0:16:::29:::::Battery heater operating time
226502;0:32:::6:::1000::HV battery remaining distance
226503;0:16::-2048:13:::::Remaining operating time
226504;0:16:::6:::::Distance to next service
22D027;7:1:::7:::::Terminal 87 status
22D032;0:8:0.3921569::1:::::Coolant pump speed
22D041;0:8:0.3921569::1:::::Cooling fan speed
22D302;0:8:::7:::1::Battery heater on
22D50A;0:8:0.3921569::1:::::Fan motor duty, M4/7
=7E7/7EF///
220201;0:16:0.015625::4:s::::HV battery temperature
220202;0:16:0.015625::4:s::::Battery module 1 temperature;16:16:0.015625::4:s::::Battery module 2 temperature;32:16:0.015625::4:s::::Battery module 3 temperature;48:16:0.015625::4:s::::Battery module 4 temperature;64:16:0.015625::4:s::::Battery module 5 temperature;80:16:0.015625::4:s::::Battery module 6 temperature;96:16:0.015625::4:s::::Battery module 7 temperature;112:16:0.015625::4:s::::Battery module 8 temperature;128:16:0.015625::4:s::::Battery module 9 temperature
220203;0:16:0.03125::2:s::::HV battery current
220204;64:16:0.015625::3:::::HV battery voltage
220207;0:16::1500:0:::::Cell voltage reference, maximum;16:16::1500:0:::::Cell voltage reference, minimum;32:16:::0:::::Cell voltage reference, average
220208;0:16:0.001::3:::::Cell 1 voltage;16:16:0.001::3:::::Cell 2 voltage;32:16:0.001::3:::::Cell 3 voltage;48:16:0.001::3:::::Cell 4 voltage;64:16:0.001::3:::::Cell 5 voltage;80:16:0.001::3:::::Cell 6 voltage;96:16:0.001::3:::::Cell 7 voltage;112:16:0.001::3:::::Cell 8 voltage;128:16:0.001::3:::::Cell 9 voltage;144:16:0.001::3:::::Cell 10 voltage;160:16:0.001::3:::::Cell 11 voltage;176:16:0.001::3:::::Cell 12 voltage;192:16:0.001::3:::::Cell 13 voltage;208:16:0.001::3:::::Cell 14 voltage;224:16:0.001::3:::::Cell 15 voltage;240:16:0.001::3:::::Cell 16 voltage;256:16:0.001::3:::::Cell 17 voltage;272:16:0.001::3:::::Cell 18 voltage;288:16:0.001::3:::::Cell 19 voltage;304:16:0.001::3:::::Cell 20 voltage;320:16:0.001::3:::::Cell 21 voltage;336:16:0.001::3:::::Cell 22 voltage;352:16:0.001::3:::::Cell 23 voltage;368:16:0.001::3:::::Cell 24 voltage;384:16:0.001::3:::::Cell 25 voltage;400:16:0.001::3:::::Cell 26 voltage;416:16:0.001::3:::::Cell 27 voltage;432:16:0.001::3:::::Cell 28 voltage;448:16:0.001::3:::::Cell 29 voltage;464:16:0.001::3:::::Cell 30 voltage;480:16:0.001::3:::::Cell 31 voltage;496:16:0.001::3:::::Cell 32 voltage;512:16:0.001::3:::::Cell 33 voltage;528:16:0.001::3:::::Cell 34 voltage;544:16:0.001::3:::::Cell 35 voltage;560:16:0.001::3:::::Cell 36 voltage;576:16:0.001::3:::::Cell 37 voltage;592:16:0.001::3:::::Cell 38 voltage;608:16:0.001::3:::::Cell 39 voltage;624:16:0.001::3:::::Cell 40 voltage;640:16:0.001::3:::::Cell 41 voltage;656:16:0.001::3:::::Cell 42 voltage;672:16:0.001::3:::::Cell 43 voltage;688:16:0.001::3:::::Cell 44 voltage;704:16:0.001::3:::::Cell 45 voltage;720:16:0.001::3:::::Cell 46 voltage;736:16:0.001::3:::::Cell 47 voltage;752:16:0.001::3:::::Cell 48 voltage;768:16:0.001::3:::::Cell 49 voltage;784:16:0.001::3:::::Cell 50 voltage;800:16:0.001::3:::::Cell 51 voltage;816:16:0.001::3:::::Cell 52 voltage;832:16:0.001::3:::::Cell 53 voltage;848:16:0.001::3:::::Cell 54 voltage;864:16:0.001::3:::::Cell 55 voltage;880:16:0.001::3:::::Cell 56 voltage;896:16:0.001::3:::::Cell 57 voltage;912:16:0.001::3:::::Cell 58 voltage;928:16:0.001::3:::::Cell 59 voltage;944:16:0.001::3:::::Cell 60 voltage;960:16:0.001::3:::::Cell 61 voltage;976:16:0.001::3:::::Cell 62 voltage;992:16:0.001::3:::::Cell 63 voltage;1008:16:0.001::3:::::Cell 64 voltage;1024:16:0.001::3:::::Cell 65 voltage;1040:16:0.001::3:::::Cell 66 voltage;1056:16:0.001::3:::::Cell 67 voltage;1072:16:0.001::3:::::Cell 68 voltage;1088:16:0.001::3:::::Cell 69 voltage;1104:16:0.001::3:::::Cell 70 voltage;1120:16:0.001::3:::::Cell 71 voltage;1136:16:0.001::3:::::Cell 72 voltage;1152:16:0.001::3:::::Cell 73 voltage;1168:16:0.001::3:::::Cell 74 voltage;1184:16:0.001::3:::::Cell 75 voltage;1200:16:0.001::3:::::Cell 76 voltage;1216:16:0.001::3:::::Cell 77 voltage;1232:16:0.001::3:::::Cell 78 voltage;1248:16:0.001::3:::::Cell 79 voltage;1264:16:0.001::3:::::Cell 80 voltage;1280:16:0.001::3:::::Cell 81 voltage;1296:16:0.001::3:::::Cell 82 voltage;1312:16:0.001::3:::::Cell 83 voltage;1328:16:0.001::3:::::Cell 84 voltage;1344:16:0.001::3:::::Cell 85 voltage;1360:16:0.001::3:::::Cell 86 voltage;1376:16:0.001::3:::::Cell 87 voltage;1392:16:0.001::3:::::Cell 88 voltage;1408:16:0.001::3:::::Cell 89 voltage;1424:16:0.001::3:::::Cell 90 voltage;1440:16:0.001::3:::::Cell 91 voltage;1456:16:0.001::3:::::Cell 92 voltage;1472:16:0.001::3:::::Cell 93 voltage
220209;0:16:::19:::::HV isolation resistance;16:8::::::::HV DC fault code
220305;0:16:0.002777778::5:s::::Battery capacity
220309;0:16:0.001::1:s::::Battery capacity loss
22030B;8:24::::::::HV contactor cycles remaining
22030C;8:24::::::::HV contactor cycles, maximum
220310;8:24:::10:::::Time with HV off;80:8::::::::State of health, raw;104:16:0.0002777778::5:::::Cell capacity, maximum;136:16:0.0002777778::5:::::Cell capacity, minimum;152:16:0.0002777778::5:::::Cell capacity, average
22D000;0:8::::::::HV contactor state"""
}
