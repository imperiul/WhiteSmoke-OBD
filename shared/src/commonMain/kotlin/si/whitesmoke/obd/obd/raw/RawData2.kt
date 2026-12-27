package si.whitesmoke.obd.obd.raw

// USTVARJENO samodejno – ne urejaj ročno.
// Vir: OBDb (https://github.com/OBDb), licenca CC BY-SA 4.0 (https://creativecommons.org/licenses/by-sa/4.0/). Podatki so združeni
// po skupinah znamk, pretvorjeni v metrične enote in zapisani v drugi obliki. TA DATOTEKA je zato pod licenco CC BY-SA 4.0,
// ne pod Apache 2.0 kot ostala koda (glej NOTICE).

internal object RawData2 {
    const val CHANGAN_0 = """=780/788///
22FD05;0:16:0.1::12:s::250::Master cylinder brake pressure;16:16:0.1::15:s:-780:780::Steering wheel angle;32:16:0.01::18:s:-5:5::Longitudinal acceleration;48:16:0.01::18:s:-5:5::Lateral acceleration;64:16:0.1::15:s:-150:150::Yaw rate
=7A1/7A9///
22F228;0:16:0.1::3:::500::HV battery voltage
22F229;0:16:0.1:-1000:2:::1000::HV battery current
22F22F;0:16:0.1::1:::100::HV battery charge, displayed
22F250;0:16:0.001::3:::5::Maximum HV battery cell voltage
22F251;0:16:0.001::3:::5::Minimum HV battery cell voltage
22F252;0:8::-40:4:::::Maximum HV battery temperature
22F253;0:8::-40:4:::::Minimum HV battery temperature
22F25B;0:16:0.1::2:::500::Requested charge current
22F25C;0:8:::::::22:Charging status"""
    const val RENAULT_0 = """=740/760///*
220100;0:16:0.1:-3276.7:15:cv::::Steering wheel angle;0:16::-32768:15:cv::::Steering wheel angle;0:16:::15:cv::::Steering wheel angle
22012F;0:8:0.1::3:cv::::Computer supply voltage;0:8:::3:cv::::Computer supply voltage
224B00;0:16:0.01::16:cv::::Speed of front l/h wheel;0:16:::16:cv::::FL wheel speed
224B01;0:16:0.01::16:cv::::Speed of front r/h wheel;0:16:::16:cv::::FR wheel speed
224B02;0:16:0.01::16:cv::::Speed of rear l/h wheel;0:16:::16:cv::::RL wheel speed
224B03;0:16:0.01::16:cv::::Speed of rear r/h wheel;0:16:::16:cv::::RR wheel speed
224B04;0:16:0.01::16:cv::::Vehicle speed;0:16:::16:v::::Vehicle speed
224B06;0:32:::6:cv::::Computer, current mileage;0:32:0.01::6:cv::::Odometer
224B07;0:8::::cv::::Acceleration, longitudinal;0:8:0.1:-12.7::cv::::Longitudinal acceleration
224B0B;0:8:::18:cv::::Acceleration, lateral;0:8:0.02:-2.54:18:cv::::Transverse acceleration
224B0C;0:16:0.2:-6553.4:13:cv::::Yaw angle;0:16::-32768:13:cv::::Yaw angle;0:16:::13:cv::::Yaw angle
224B0D;0:8::::c::::Traction control on/off button
224B0E;0:8:::12:cv::::Brake pressure, master cylinder;0:8:::13:v::::Master cylinder pressure
224B10;0:8::::c::::Brake lights on request
224B11;0:8::::c::::Brake pedal
224B14;0:8::::c::::Hazard lights LED
224B15;0:8::::c::::Brake lights request
224B17;0:8:::4:c::::Hydraulic unit temperature
224B1A;0:8::::c::::Vehicle status
224B24;0:16:::11:c::::Speedometer index
224B26;0:8::::c::::Gearbox type
224B27;0:8::::c::::Parking brake
224B2E;0:8::::c::::Trailer stability
224B31;0:8::::c::::Hill start assist
224B35;0:1::::c::::Electronic brake force distribution;1:1::::c::::Electronic brake force distribution, warning;2:1::::c::::Anti-lock brakes;3:1::::c::::ABS, warning;4:1::::c::::Traction control, deactivated;6:1::::c::::Traction control;7:1::::cv::::Traction control, warning;7:1:::7:v::::Traction control function;8:1::::c::::ESP, deactivated;10:1::::c::::Trajectory control;11:1::::c::::Trajectory control, warning;12:1::::c::::Engine torque control;13:1::::c::::Engine torque control, warning;14:1::::::::Emergency braking assistance function;15:1::::c::::Emergency braking assistance;16:1::::c::::Emergency braking assistance, warning;18:1::::::::Emergency braking anticipation function;19:1::::::::Emergency braking anticipation function;20:1::::c::::Emergency braking anticipation;21:1::::c::::Emergency braking anticipation, warning;22:1::::::::Anti - rollover control function;24:1::::c::::Anti-rollover control;25:1::::c::::Anti-rollover control, warning;27:1::::::::Brake dive limiter function;32:1::::c::::Brake dive limiter;33:1::::c::::Brake dive limiter, warning
224B36;0:8:::15:cv::::Steering wheel angle, offset;0:8:0.2:-25.4:15:cv::::Steering wheel angle programming offset
224B37;0:8:::18:cv::::Acceleration offset, lateral;0:8:0.01:-1.27:18:cv::::Transverse accel programming offset
224B38;0:8::::cv::::Acceleration offset, longitudinal;0:8:0.0981:-12.46::cv::::Longitudinal acceleration programming offset;0:8:0.0981:-12.4587::v::::Longitudinal acceleration programming offset
224B39;0:8:::12:cv::::Pressure sensor offset;0:8:0.2:-25.4:12:cv::::Pressure sensor programming offset;0:8:0.2:-25.4:13:v::::Pressure sensor programming offset
224B3C;0:8::::c::::Driving type
224B42;0:16:0.1:-3276.7:13:cv::::Steering wheel speed;0:16::-32768:13:cv::::Steering wheel speed;0:16:::13:cv::::Steering wheel speed
224B47;0:8::::c::::Improved grip
224B4A;0:8::::c::::Trailer present
224B4E;0:8:::12:cv::::Vacuum sensor pressure;0:8:50::13:v::::Vacuum sensor circuit
224BBB;0:8::::c::::Wheel speed sensor, signed
2106;0:8:0.08::3:::::Computer supply voltage;8:8::::::::Brake pedal
224B05;0:8::::::::Fault counter
224B08;0:8::::::::Fault cycles since disappeared
224B09;0:24:::6:::::Distance at first fault;4:28:0.01::6:::::Distance when fault first occurred
224B0A;0:24:::6:::::Mileage since last fault
224B0F;0:8::::::::Hill descent control switch
224B3D;0:16::::::::Supplier number
224B4F;0:8::::::::Vacuum sensor circuit
224B58;0:8::::::::Stability control ON/OFF BUTTON
224BBE;0:8::::::::Steering wheel angle sensor
224C23;0:16::::::::Front left-hand wheel calibration
224C24;0:16::::::::Front right-hand wheel calibration
224C25;0:16::::::::Rear left-hand wheel calibration
224C26;0:16::::::::Rear right-hand wheel calibration
224C28;8:8::::::::Tire pressure warning system
=742/762///*
2101;0:16:0.00390625::3:s::::Computer supply voltage;16:8:0.1::20:s::::Torque applied to steering wheel;24:16:0.1::15:s::::Steering wheel angle;40:8:::15:s::::Steering wheel angle offset compensation;48:16:0.1::13:s::::Column rotation speed;64:8:::2:s::::Current absorbed by the motor;72:8:::2:s::::Set, current absorbed by the motor;80:16:0.1::20:s::::Steering motor torque set point;96:8:0.1::20:s::::Pull compensation;112:8:::4:::::Direction motor temperature;120:8:::1:::::Level of assistance available;144:16:::16:s::::Vehicle speed recalculated by pas
2103;0:8::::::::Pulling correction program
2108;0:8::::::::Electrical damper AT stop
2180;144:8::::::::Computer calibration
220101;0:16:0.1:-3276.7:13:::::Steering wheel speed
220104;0:16:0.1:-3276.7:15:::::Steering wheel angle
=743/763///*
220104;7:1:::7:c::::Distance units
220105;6:2::::c::::Consumption measurement units
220106;6:2::::c::::Trip computer display type
220201;0:16:0.9999807::6:c::::Oil change interval in km
220202;0:16:::13:c::::Oil change frequency in days
220203;0:16:0.9999807::6:c::::Oil change range/current value in km
220204;0:16:::13:c::::Oil service interval in days
220207;0:24:::6:cv::::Odometer;0:24:::6:lcv::::Odometer;0:24::::cv::::Cluster 0207, raw
22020C;0:16:::13:c::::Maintenance autonomy interval in days
22020D;0:16:0.9999807::6:c::::Maintenance autonomy/current value in km
22020E;0:16:::13:c::::Maintenance autonomy/current value days
222201;0:16:0.01::14:c::::Current fuel level
222203;0:16:0.01::14:c::::Fuel level displayed
2110;0:1:::7:::::Parking brake;1:1:::7:::::Brake fluid level warning;20:1:::7:::::Seatbelt warning;27:1:::7:::::+ 12 v after ignition;32:1:::7:::::Driver's seat belt switch;34:1::::::::Oil pressure switch;56:16:::17:::::Engine speed;72:16:::16:::::Vehicle speed;120:8::-40:4:::::Water temperature
2111;128:8:1000::6:::::Oil change interval in km;136:8::::::::Oil change interval in months
2112;16:16:0.01::14:::::Fuel level;48:16:::33:::::Fuel gauge resistor;112:16:0.05::14:::::Fuel used since trip computer reset;128:8:::14:::::Fuel flow
2118;0:24:::6:::::Odometers
2119;0:16:::6:::::Oil change range/current value in km
211A;0:8::::::::Oil change range/current value in months
22020B;0:16:0.9999807::6:::::Maintenance autonomy interval in km
222006;0:16:0.1::3:::::Battery voltage
222008;6:2::::::::Oil pressure switch
=744/764///*
2104;0:8::::c::::Heating resistor type
210B;0:8::::c::::Toxicity sensor
2121;0:10:0.1:-40:4:::::Evaporator temperature;0:16:::4:c::::Evaporator temperature;10:10:0.1:-40:4:::::Internal temperature;16:16:::1:c::::Humidity;80:8:::1:c::::Pass. compartment fan PWM value;128:16:::4:c::::Temperature. cooling system traction battery;144:8:::1:cv::::Fan speed;144:8::::v::::FAN SPEED, raw count
2127;0:8:::1:c::::Foot distribution motor set point;1:7:::1:::::Foot distribution motor set point;24:8:::1:c::::Recirculation motor set point;25:7:::1:::::Recirculation motor set point;48:8:::1:c::::Foot well and vent distribution flap position;49:7:::1:::::Footwell - vent distrib flap position;72:8:::1:c::::Recycling flap position;73:7:::1:::::Recycling flap position
2143;72:5:100::30:::::Climate control power consumed;72:8:::30:c::::Climate control power consumed;88:16:::4:cv::::External temperature;88:16::::v::::EXTERNAL TEMPERATURE, raw count;112:16:::12:c::::Refrigerant pressure;118:9:0.1::12:::::Refrigerant pressure;160:16::::c::::Sunshine;167:5:50:::::::Sunshine
2144;40:16::::c::::Air conditioning mode;46:3::::::::Air conditioning mode
2167;8:16:::17:c::::Compressor speed reference;24:16:::4:c::::Refrigerant inlet temperature;26:10:0.5:-30:4:::::Refrigerant inlet temperature;36:10:0.5:-40:4:::::Refrigerant outlet temperature
2168;32:4::::::::Refrigerant circuit 2-way solenoid valve;32:8::::c::::Refrigerant circuit 2-way solenoid valve;36:4::::::::Refrigerant circuit 3-way solenoid valve
224009;0:16:0.1:-40:4:sc::::Cabin temperature
22400A;0:16:0.1:-40:4:c::::Evaporator temperature
224341;4:4::::c::::Electric heater request
224368;0:16:0.1:-40:4:c::::Evaporator temperature set point
224369;0:16:0.1::12:c::::A/C compressor pressure
2243A4;0:8::::c::::Heating temperature, raw;0:16:0.00390625:-40:4:::::Heating temperature
2243A5;0:16:0.001953125:-40:4:c::::Heating condenser temperature set point
2243D8;0:16:::17:c::::A/C compressor speed
224402;4:4::::c:::47:A/C compressor mode
224404;0:16:::17:c::::A/C compressor speed request
22440C;0:16:0.5:-30:4:c::::A/C compressor discharge temperature
22440D;0:16:0.5:-30:4:c::::A/C compressor suction temperature
224429;0:16:0.00390625:-40:4:c::::Heating condenser temperature
224436;0:16:0.25::30:c::::A/C compressor power
=745/765///*
224109;0:8::::c:::46:Front left tire pressure alert;0:16:::::::46:Front left tire pressure alert
22410A;0:8::::c:::46:Front right tire pressure alert;0:16:::::::46:Front right tire pressure alert
22410B;0:8::::c:::46:Rear left tire pressure alert;0:16:::::::46:Rear left tire pressure alert
22410C;0:8::::c:::46:Rear right tire pressure alert;0:16:::::::46:Rear right tire pressure alert
224186;0:1:::7:c::::Low beams on;0:16::::::::Low beams on;7:1:::7:c::::Low beams on
226026;0:1:::7:c::::Front left door open;0:16::::::::Front left door open;7:1:::7:c::::Front left door open
226027;0:1:::7:c::::Front right door open;0:16::::::::Front right door open;7:1:::7:c::::Front right door open
22609B;0:1:::7:c::::Tailgate open;0:16::::::::Tailgate open;7:1:::7:c::::Tailgate open
2260C6;0:1:::7:c::::Ignition relay on;0:16::::::::Ignition relay on;7:1:::7:c::::Ignition relay on
2261B2;0:1:::7:c::::Rear left door open;0:16::::::::Rear left door open;7:1:::7:c::::Rear left door open
2261B3;0:1:::7:c::::Rear right door open;0:16::::::::Rear right door open;7:1:::7:c::::Rear right door open
226300;0:16:0.75::9:c::767.25::Front left tire pressure;16:16:0.75::9:::767.25::Front right tire pressure;32:16:0.75::9:::767.25::Rear left tire pressure;48:16:0.75::9:::767.25::Rear right tire pressure
226301;0:8::::c::::Front right tire pressure record, raw;0:16:0.75::9:c::767.25::Front right tire pressure
226302;0:8::::c::::Rear left tire pressure record, raw;0:16:0.75::9:c::767.25::Rear left tire pressure
226303;0:8::::c::::Rear right tire pressure record, raw;0:16:0.75::9:c::767.25::Rear right tire pressure
226310;0:8::-30:4:c::97::Front left tire temperature;8:8::-30:4:::97::Front right tire temperature;16:8::-30:4:::97::Rear left tire temperature;24:8::-30:4:::97::Rear right tire temperature
226311;0:8::-30:4:c::97::Front right tire temperature
226312;0:8::-30:4:c::97::Rear left tire temperature
226313;0:8::-30:4:c::97::Rear right tire temperature
228004;0:1:::7:c::::Vehicle locked;0:16::::::::Vehicle locked;7:1:::7:c::::Vehicle locked
2110;0:1:::7:::::+ after ignition present;1:1:::7:::::Hazard warning lights button;2:1:::7:::::Right indicator request;3:1:::7:::::Left indicator request;6:1:::7:::::Driver's door;7:1:::7:::::Passenger's door;8:1:::7:::::Rear right door;9:1::::::::Left hand rear door;10:1:::7:::::Tailgate / boot lid;11:1:::7:::::Central door locking button;16:8::::::::Wiper stalk position;24:8::::::::Windscreen wiper intermittent setting;32:16:0.01::16:::::Vehicle speed;51:1:::7:::::Rear wiper request;53:1:::7:::::Rear screen wiper parked position;56:8::::::::Engine operating phase;75:1::::::::Automatic lighting button;77:1:::7:::::Front fog lights request;78:1::::::::Rear fog lights request;80:1:::7:::::Passenger compartment fan;81:1::::::::Air conditioning key;152:8:0.078::3:::::Battery voltage, 12 V;186:1::::::::Brake pedal position;240:8::::::::Headlight on request by brightness sensor
2113;32:8::::::::Brief press doors and boot close button;80:8::::::::Deadlocking;88:8::::::::Source of next-last door action;96:8::::::::Source of action before next-last action
21C0;0:8::::::::Air conditioning type
21C1;0:8::-40:4:::::External temperature;24:8::::::::Heating resistors authorized by injection;32:8::::::::Heating resistors authorized by alternator;40:8::::::::Heating resistors controlled;56:8::::::::Heated rear screen control;64:1:::7:::::Fast idle request for heating resistors;70:1::::::::Pass comp. heating relay 2 control;71:1:::7:::::Pass comp. heating relay 1 control
=748/768///*
223001;0:8:0.1::3:c::::Battery voltage, 12V
223005;0:8::::c::::2WD mode switch;8:8::::c::::Auto mode switch;16:8::::c::::4WD mode switch
223006;0:8:10::17:c::::FR wheel speed;8:8:10::17:c::::FL wheel speed;16:8:10::17:c::::RR wheel speed;24:8:10::17:c::::RL wheel speed
223008;0:8:::16:sc::::Vehicle speed
22300A;0:8::::c::::Accelerator pedal position
22300D;0:8::::c::::Motor status
223011;0:16:0.5:-400:20:sc::::Engine torque, reference;16:8::::c::::Torque set point programming;24:8::::c::::Coupler
223020;0:8:::4:c::::Clutch temperature
223022;0:8::::c::::Transmission mode button position
223023;0:8::::c::::Operating mode, selected
223024;0:8::::c::::4WD mode monitor;8:8::::c::::Warning light
223026;0:8::::c::::Operating mode
22302C;0:8:10::20:c::::Torque, applied
22302D;0:32::::c::::Internal fault code
223050;0:8::::c::::Gearbox type
223010;16:8::::::::Traction control;24:8::::::::Trajectory control;32:8::::::::Engine torque control
223025;0:16:::20:::::Torque, requested
223043;32:8::::::::Speedo index
=74D/76D///*
226079;0:16:0.1::2:c::::12V battery current
2102;16:8::::::::Engine type
2103;24:8:0.5:-20:4:::::Battery fault finding
2110;0:8:0.390625::1:::::Alternator charge information;8:8::::::::Manual gearbox gear lever position;64:8::::::::Front wiper information;72:1::::::::Air conditioning compressor;78:2::::::::Front wiper protection, EMM;80:8:0.0625::3:::::Battery voltage, 12 V;88:1::::::::Oil pressure sensor information;89:1::::::::Headlight washers;91:1:::7:::::+ 12 v after ignition relay control;128:8::::::::Request to injection or power switching unit, body control;320:8::::::::Engine fan high speed relay control
2196;64:8::::::::Alternator type
219C;40:8:0.0625::3:::::Battery voltage after rest
=752/772///*
2102;4:1:::7:::::Comp. locked;5:1:::7:::::Impact detected;8:8::::::::Side on which steering wheel fitted;23:1:::7:::::Locking supply diagnostic outside limits;24:8::::::::Passenger air bag locking type;48:8::::::::Number of memory zones erased;56:8::::::::Passenger air bag locking mode
2103;4:1:::7:::::Comp. locked;7:1:::7:::::Fault/s memorized;11:1:::7:::::Passenger's airbag, s locked;12:1:::7:::::Air bag fault warning light;13:1:::7:::::Passenger air bag status light;14:1:::7:::::Computer must be replaced;23:1:::7:::::Locking supply diagnostic outside limits;56:8::::::::Passenger air bag locking mode;128:8::::::::Passenger presence detected
2106;160:8:0.101::3:::::Computer supply voltage;168:8::::::::Driver's seat belt switch;176:8::::::::Passenger seat belt switch;184:8::::::::Passenger presence detected
2108;0:1:::7:::::Driver front air bag circuit 2;1:1:::7:::::Driver front air bag circuit 1;2:1:::7:::::Passenger front air bag circuit 2;3:1:::7:::::Passenger front air bag circuit 1;6:1:::7:::::Passenger's lap strap/seat airbag;7:1:::7:::::Driver's lap strap/seat airbag;10:1:::7:::::Rear thorax side air bag. passenger side;11:1:::7:::::Rear thorax side air bag. driver side;12:1:::7:::::Front thorax side air bag. passenger side;13:1:::7:::::Front thorax side air bag. driver side;14:1:::7:::::Curtain side air bag. passenger side;15:1:::7:::::Curtain side air bag. driver's side;17:1:::7:::::Rear inertia reels;24:8::::::::Front seat belt retractors
2109;8:1:::7:::::Passenger's lateral sensor;9:1::::::::Driver's lateral sensor;13:1:::7:::::Driver's seat position sensor;14:1:::7:::::Passenger side rear strap sensor;15:1:::7:::::Driver's side rear strap sensor;17:1:::7:::::Passenger presence detection sensor;18:1:::7:::::Passenger's seat buckle sensor;19:1:::7:::::Driver's seat buckle sensor
210B;0:1:::7:::::Driver front air bag circuit 2;1:1:::7:::::Driver front air bag circuit 1;2:1:::7:::::Passenger front air bag circuit 2;3:1:::7:::::Passenger front air bag circuit 1;6:1:::7:::::Passenger's lap strap/seat airbag;7:1:::7:::::Driver's lap strap/seat airbag;10:1:::7:::::Rear thorax side air bag. passenger side;11:1:::7:::::Rear thorax side air bag. driver side;12:1:::7:::::Front thorax side air bag. passenger side;13:1:::7:::::Front thorax side air bag. driver side;14:1:::7:::::Curtain side air bag. passenger side;15:1:::7:::::Curtain side air bag. driver's side;17:1:::7:::::Rear inertia reels;24:8::::::::Front seat belt retractors
2180;168:8::::::::Vehicle type
=792/7B2///*
222002;0:16:0.0625::3:::::Computer supply voltage
222004;0:8:::4:::::Computer internal temperature
225026;0:8:0.5::1:::::Pilot control cyclical ratio
225027;0:8:0.25:-15:3:::::Pilot controle voltage
22503A;0:16:0.0625:-200:2:::::Phase 2, current
22503B;0:16:0.0625:-200:2:::::Phase 3 or neutral, current
22503F;0:16:0.015625::3:::::Phases 1-2 voltage
225041;0:16:0.015625::3:::::Phases 2-3 voltage
22504A;0:16::-20000:30:::::Power consumed by charger
225054;0:8::-40:4:::::Bcb air temperature
225057;0:16:0.0625:-2048::::::Raw leakage direct, current, DC
225058;0:16:0.0625:-2048::::::Raw leakage very high frequency, current
225059;0:16:0.0625:-2048::::::Raw leakage high frequency, current
22505A;0:16:0.0625:-2048::::::Raw leakage low frequency, current
225062;0:16:::33:::::Earth resistance
225064;0:8::::::::Leakage, current
=79B/7BB///*
2104;16:8::-40:4:::::Battery module 1 temperature;40:8::-40:4:::::Battery module 2 temperature;64:8::-40:4:::::Battery module 3 temperature;88:8::-40:4:::::Battery module 4 temperature;112:8::-40:4:::::Battery module 5 temperature;136:8::-40:4:::::Battery module 6 temperature;160:8::-40:4:::::Battery module 7 temperature;184:8::-40:4:::::Battery module 8 temperature;208:8::-40:4:::::Battery module 9 temperature;232:8::-40:4:::::Battery module 10 temperature;256:8::-40:4:::::Battery module 11 temperature;280:8::-40:4:::::Battery module 12 temperature
2141;0:16:0.001::3:::::Cell 1 voltage;16:16:0.001::3:::::Cell 2 voltage;32:16:0.001::3:::::Cell 3 voltage;48:16:0.001::3:::::Cell 4 voltage;64:16:0.001::3:::::Cell 5 voltage;80:16:0.001::3:::::Cell 6 voltage;96:16:0.001::3:::::Cell 7 voltage;112:16:0.001::3:::::Cell 8 voltage;128:16:0.001::3:::::Cell 9 voltage;144:16:0.001::3:::::Cell 10 voltage;160:16:0.001::3:::::Cell 11 voltage;176:16:0.001::3:::::Cell 12 voltage;192:16:0.001::3:::::Cell 13 voltage;208:16:0.001::3:::::Cell 14 voltage;224:16:0.001::3:::::Cell 15 voltage;240:16:0.001::3:::::Cell 16 voltage;256:16:0.001::3:::::Cell 17 voltage;272:16:0.001::3:::::Cell 18 voltage;288:16:0.001::3:::::Cell 19 voltage;304:16:0.001::3:::::Cell 20 voltage;320:16:0.001::3:::::Cell 21 voltage;336:16:0.001::3:::::Cell 22 voltage;352:16:0.001::3:::::Cell 23 voltage;368:16:0.001::3:::::Cell 24 voltage;384:16:0.001::3:::::Cell 25 voltage;400:16:0.001::3:::::Cell 26 voltage;416:16:0.001::3:::::Cell 27 voltage;432:16:0.001::3:::::Cell 28 voltage;448:16:0.001::3:::::Cell 29 voltage;464:16:0.001::3:::::Cell 30 voltage;480:16:0.001::3:::::Cell 31 voltage;496:16:0.001::3:::::Cell 32 voltage;512:16:0.001::3:::::Cell 33 voltage;528:16:0.001::3:::::Cell 34 voltage;544:16:0.001::3:::::Cell 35 voltage;560:16:0.001::3:::::Cell 36 voltage;576:16:0.001::3:::::Cell 37 voltage;592:16:0.001::3:::::Cell 38 voltage;608:16:0.001::3:::::Cell 39 voltage;624:16:0.001::3:::::Cell 40 voltage;640:16:0.001::3:::::Cell 41 voltage;656:16:0.001::3:::::Cell 42 voltage;672:16:0.001::3:::::Cell 43 voltage;688:16:0.001::3:::::Cell 44 voltage;704:16:0.001::3:::::Cell 45 voltage;720:16:0.001::3:::::Cell 46 voltage;736:16:0.001::3:::::Cell 47 voltage;752:16:0.001::3:::::Cell 48 voltage;768:16:0.001::3:::::Cell 49 voltage;784:16:0.001::3:::::Cell 50 voltage;800:16:0.001::3:::::Cell 51 voltage;816:16:0.001::3:::::Cell 52 voltage;832:16:0.001::3:::::Cell 53 voltage;848:16:0.001::3:::::Cell 54 voltage;864:16:0.001::3:::::Cell 55 voltage;880:16:0.001::3:::::Cell 56 voltage;896:16:0.001::3:::::Cell 57 voltage;912:16:0.001::3:::::Cell 58 voltage;928:16:0.001::3:::::Cell 59 voltage;944:16:0.001::3:::::Cell 60 voltage;960:16:0.001::3:::::Cell 61 voltage;976:16:0.001::3:::::Cell 62 voltage
2142;0:16:0.001::3:::::Cell 63 voltage;16:16:0.001::3:::::Cell 64 voltage;32:16:0.001::3:::::Cell 65 voltage;48:16:0.001::3:::::Cell 66 voltage;64:16:0.001::3:::::Cell 67 voltage;80:16:0.001::3:::::Cell 68 voltage;96:16:0.001::3:::::Cell 69 voltage;112:16:0.001::3:::::Cell 70 voltage;128:16:0.001::3:::::Cell 71 voltage;144:16:0.001::3:::::Cell 72 voltage;160:16:0.001::3:::::Cell 73 voltage;176:16:0.001::3:::::Cell 74 voltage;192:16:0.001::3:::::Cell 75 voltage;208:16:0.001::3:::::Cell 76 voltage;224:16:0.001::3:::::Cell 77 voltage;240:16:0.001::3:::::Cell 78 voltage;256:16:0.001::3:::::Cell 79 voltage;272:16:0.001::3:::::Cell 80 voltage;288:16:0.001::3:::::Cell 81 voltage;304:16:0.001::3:::::Cell 82 voltage;320:16:0.001::3:::::Cell 83 voltage;336:16:0.001::3:::::Cell 84 voltage;352:16:0.001::3:::::Cell 85 voltage;368:16:0.001::3:::::Cell 86 voltage;384:16:0.001::3:::::Cell 87 voltage;400:16:0.001::3:::::Cell 88 voltage;416:16:0.001::3:::::Cell 89 voltage;432:16:0.001::3:::::Cell 90 voltage;448:16:0.001::3:::::Cell 91 voltage;464:16:0.001::3:::::Cell 92 voltage;480:16:0.001::3:::::Cell 93 voltage;496:16:0.001::3:::::Cell 94 voltage;512:16:0.001::3:::::Cell 95 voltage;528:16:0.001::3:::::Cell 96 voltage
=7E0/7E8///
2180;40:8::::c::::Fault finding version
222001;0:16:0.1:-273:4:c::::Coolant temperature
222003;0:16:0.01::16:c::::Vehicle speed
222004;0:16:0.03125:-400:20:c::::Engine torque
222005;0:16:0.01::3:c::::Supply voltage, ECU
222006;0:24:::6:c::::Engine control module odometer
222007;0:16:0.1:-273:4:c::::Engine oil temperature, estimated
222008;0:16:0.1:-273:4:c::::Fuel temperature
222009;0:16:::13:c::::Atmospheric pressure
22200B;0:16:0.001::3:cv::::Accelerator pedal potentiometer voltage, track 1;0:16:::0:cv::::Pedal potentiometer track 1 voltage
22200C;0:16:0.001::3:cv::::Accelerator pedal potentiometer voltage, track 2;0:16:::0:cv::::Pedal potentiometer track 2 voltage
22200D;0:16:0.01::3:c::::Refrigerant pressure sensor voltage
22200E;0:8::::c::::Post-ignition status;7:1::::c::::Computer + after ignition
22200F;0:8::::c::::Braking detected multiplex signal
222010;0:8::::c::::Motor status
222012;0:16:::0:c::::Atmospheric pressure sensor voltage
222014;0:8::::c::::Camshaft top dead center synchronization;7:1::::c::::Camshaft / TDC synchronisation
222016;0:8::::c::::Crankshaft synchronization
22201A;7:1::::c::::Preheating relay control
22201D;5:1::::c::::Thermoplunger no. 3 relay control;6:1::::c::::Thermoplunger no. 2 relay control;7:1::::c::::Thermoplunger no. 1 relay control
22201E;7:1:::7:c::::A/C compressor
222021;0:16:0.001::3:cv::::Sensor feed voltage 1;0:16:::0:cv::::Sensors no. 1 feed voltage
222022;0:16:0.001::3:cv::::Sensor feed voltage 2;0:16:::0:cv::::Sensors no. 2 feed voltage
222023;0:16:::0:c::::SENSOR SUPPLY no. 3 VOLTAGE
222024;0:16:0.25::17:c::::Idle speed reference
222025;0:8::::c::::Brake pedal;6:2::::::::Brake pedal
222026;0:8::::c::::Brake contact, wired
222027;0:8::::c::::Clutch start of travel switch
222028;0:8::::c::::Diagnostic light request
22202D;0:8::::c::::Engine immobiliser;7:1::::::::Engine immobilizer
22202E;0:16:0.00125::1:cv::::Accelerator pedal position;0:16:0.00125:::cv::::Accelerator pedal position
222030;0:16:0.02::15:cv::::Inlet camshaft dephaser set point;0:16:0.02:::cv::::Inlet camshaft dephaser set point
222031;0:16:0.02::15:cv::::Inlet camshaft dephasing;0:16:0.02:::cv::::Inlet camshaft dephasing
222033;0:16:0.01::1:c::::Inlet camshaft dephaser control OCR
222035;0:8:::16:c::::Cruise control, target
222036;0:8::::c::::Accelerator pedal detection blocked
222039;0:16:0.001::3:cv::::Rv/lv button voltage;0:16:::0:cv::::Rv/lv button voltage
22203A;0:8::::c::::Cruise control function;7:1::::c::::Cruise control function
22203B;0:8::::c::::CC/SL connection after cc button pressed;7:1::::c::::CC/SL connection after cc button pressed
22203D;0:8::::c::::Speed limiter function;7:1::::c::::Speed limiter function
22203E;0:8::::c::::CC/SL connection after sl button pressed;7:1::::c::::CC/SL connection after sl button pressed
22203F;0:8::::c::::Speed limiter;7:1::::c::::Speed limiter
222041;0:8::::c::::Cruise control/speed limiter buttons;7:1::::c::::Cruise control/speed limiter buttons
222042;7:1::::c::::Computer configuration with air conditioning
222043;7:1::::c::::Fluid pressure sensor configuration
222045;0:8::::c::::Clutch end of travel switch
222046;0:8::::c::::Synchronisation status
222047;0:8::::c::::First start;7:1::::c::::First start
222048;0:8::::c::::Starting
22204A;0:8::::c::::Fan high speed request
22204B;0:8::::c::::Cruise control/speed limiter buttons
22204C;0:8::::c::::Cruise control/speed limiter function
22204D;0:8::::c::::Cc operating reliably;7:1::::c::::Cc operating reliably
22204E;0:1::::c::::Automatic gearbox in defect mode;0:8::::c::::Actual vehicle speed info. absent;1:1::::c::::Vehicle speed consistency;2:1::::c::::Sl inhibited by injection;3:1::::c::::Change of vehicle speed unit;4:1::::c::::Displayed vehicle speed info. absent;5:1::::c::::Actual vehicle speed info. absent;6:1::::c::::Displayed vehicle speed unavailable;7:1::::cv::::Actual vehicle speed info. unavailable;7:1:::7:cv::::Actual vehicle speed info. unavailable
22204F;0:1::::c::::Cc inhibited by injection;0:8::::c::::Automatic gearbox in defect mode;1:1::::c::::Automatic gearbox in defect mode;2:1::::c::::Sharp decel. without brake depressed;3:1::::c::::Deceleration without brake depressed;4:1::::c::::Brake information absent;5:1::::c::::Brake information unavailable;6:1::::c::::Clutch information absent;7:1::::c::::Clutch information unavailable
222050;0:16:0.01::16:c::::Vehicle speed displayed
222051;0:8::::c::::Vehicle speed unit;7:1::::c::::Vehicle speed unit
222052;0:8:0.3921569::1:c::::Heater plug control
222055;0:8::::c::::Combustion mode setting
222056;0:8::::c::::Combustion mode
222057;0:16:10::30:c::::Alternator power
222059;7:1:::7:cv::::Clutch start-of-travel switch;7:1::::cv::::Clutch start of travel switch
22205A;0:8::::c::::Idle speed regulation
22205F;0:16:0.25::17:c::::Fast idle speed
222067;0:16:0.03125::20:c::::Gross engine torque
222069;0:16:0.03125::20:c::::Engine torque reference value
22206A;0:16:::10:c::::Brake contact duration 1
22206B;0:16:::10:c::::Brake contact duration 2
22206D;0:8::::c::::Clutch contact wire connection
22206E;0:8::::c::::Brake switch;7:1::::c::::Brake switch
222078;0:8::::c::::CC/SL deactivation by driver action
222079;0:8::::c::::Cruise control;3:1::::c::::Parking brake;4:1::::c::::Cruise control;5:1::::c::::Traction control/anti-yaw control;6:1::::c::::Engage reverse gear;7:1::::cv::::Starter button;7:1:::7:cv::::Starter button
22207A;0:8:::10:c::::Duration of resume button press
22207B;0:8:::10:c::::Duration of + button press
22207C;0:8:::10:c::::Duration of - button press
22207D;0:8:::10:c::::Duration of suspend button press
22207E;0:8::::cv::::Number of abnormal cc/sl transitions;0:8:::10:cv::::Number of abnormal cc/sl transitions
222081;7:1::::c::::Automatic transmission
222090;0:8::::c::::Impact detected
222092;0:8::::c::::Air conditioning authorization;7:1::::c::::Air conditioning authorization
222098;0:16:0.25::17:c::::Engine speed required by air con
222099;0:8:0.3921569::1:c::::Alternator load
22209A;0:16:0.03125::20:scv::::Idle adaptive correction;0:16:0.03125:-1024:20:scv:-1024:::Idle adaptive correction;0:16:0.03125:-1024:20:cv::::Idle adaptive correction
22209B;7:1::::c::::Fast idle speed function
2220AA;0:8:50::13:c::::Mastervac pressure
2220AC;6:2::::c::::Mastervac pressure sensor voltage
2220CD;7:1:::7:cv::::Richness regulation offset;7:1::::v::::Richness regulation programming offset
2220D0;0:16:0.000010172526:0.666667::c::::Richness regulation programming gain
2220D1;0:16:0.0000030518:-0.1:22:c::::Richness regulation programming offset
22210E;0:32:0.000001:::cv::::Engine rotation count;0:32::2147483648:13:scv::::Number of rotation of engine;0:32::2147483648::cv::::Number of rotation of engine
222147;0:8::::c::::Flywheel, target programming
222156;0:8::::c::::Torquemeter value, programmed
22215B;0:8::::c::::Flywheel target programming
22215D;0:16::-32768::c::::Torquemeter correction, adaptive
222161;0:8::::c::::Top dead center sensor signal;7:1::::c::::Crank signal
222162;0:16::::c::::Crankshaft sync loss counter
222166;7:1::::c::::Regeneration authorisation
222168;0:24::::c::::Number of starting 4
222169;0:24::::c::::Number of starting 3
22216A;0:24::::c::::Number of starting 2
22216B;0:24::::c::::Number of starting 1
222170;4:1::::c::::Change of vehicle speed unit;5:1::::c::::Auto emergency braking system request;7:1::::cv::::Stop warning light;7:1:::7:cv::::Stop warning light
222171;7:1::::c::::Water in diesel detector
222174;7:1::::c::::Confirmation for adaptive cruise control request, CAN
222175;0:8::::c::::Adaptive cruise control frame reception status;5:3::::::::Adaptive cruise control frame reception status
222177;0:8::::c::::Adaptive cruise control braking request
22217D;0:8:::10:c::::Duration of distance button press
222184;0:16:0.01::16:c::::Maximum permissible speed
22218D;0:8::::c::::Heating resistors active count
22219A;0:16:0.25::1:c::::Preheating mode
22219B;0:16:0.01::16:c::::Maximum vehicle speed
2221A3;0:8::::c::::Flywheel, target programming
2221BC;0:8::::c::::Last adaptive value programmed
222203;0:16::::c::::Fault appearance counter
222222;0:8::::c::::Clutch contact multiplex signal;7:1::::c::::Clutch contact multiplex signal
222225;0:8::::c::::Vehicle speed multiplexed information;7:1::::c::::Vehicle speed multiplexed information
222226;0:8::::c::::Vehicle speed displayed
222229;0:8::::c::::Air conditioning command;7:1::::c::::Air conditioning command
22222A;0:16:0.1::12:c::::Refrigerant pressure
22222B;0:8::::c::::Manual or assisted parking brake;7:1::::c::::Manual or assisted parking brake
22222C;0:8::::c::::Clutch start of travel wiring switch
22222D;0:8::::c::::Clutch pedal switch
22222E;0:8::::c::::Manual gearbox lever in neutral
22222F;7:1::::cv::::Cc/sl connection authorization;7:1:::7:cv::::CC/SL connection authorisation
222241;0:8::::c::::Inlet camshaft dephaser solenoid programming
222246;0:16:0.03125::20:scv::::Idle regulation integral correction;0:16:0.03125:-1024:20:scv:-1024:::Idle regulation integral correction;0:16:0.03125:-1024:20:cv::::Idle regulation integral correction
22224D;0:16:0.01::1:c::::Exhaust camshaft phaser solenoid valve duty cycle
22224E;0:16:0.02:::c::::Exhaust camshaft phaser set point
22224F;0:16:0.02:::c::::Exhaust camshaft phasing
222264;7:1::::cv::::Coolant flow valve control;7:1:::7:cv::::Water pump command
222281;0:32:0.0000000012:2.5:1:sc::4.99::Carbon material rate
222294;0:32:0.0000000047:10:1:sc::19.99::Engine oil dilution ratio
2222AA;0:24::::c::::Starter wear counter
2222AB;0:24::::c::::High pressure pump counter
222401;0:16:0.001::12:cv::::Boost pressure;0:16:::13:cv::::Boost pressure
222402;0:16:::13:c::::Boost pressure reference value
222403;0:16:0.01::1:c::::Turbocharging solenoid valve OCR
222404;0:16:0.0488::1:cv::::Air inlet flap relative position;0:16:0.05::1:v::::Throttle body opening
222405;0:16:0.0488:-1599.054:1:c::::Damper valve set point position
222406;0:16:0.01:-327.68:1:c::::Inlet flap control
222407;0:16:0.0488::1:c::::Exhaust gas recirculation POSITION
222408;0:16:0.01:-327.68:1:c::::Exhaust gas recirculation VALVE OPENING REFERENCE
222409;0:16:0.01:-327.68:1:c::::Exhaust gas recirculation valve duty
22240B;0:16:0.1::9:cv::::Manifold pressure;0:16:::13:cv::::Manifold pressure
22240D;0:16:0.1:-273:4:cv::::Inlet air temperature;0:16:0.1:6273:4:cv::::Inlet air temperature
222412;0:16:0.1::13:c::::Mass air flow
222413;0:16:0.1::13:c::::Air flow reference
222414;0:16:0.05::1:c::::Throttle position, reference
222415;0:16:0.05::1:c::::Throttle position, track 1
222416;0:16:0.05::1:c::::Throttle position, track 2
222417;0:16:::0:c::::Damper valve sensor voltage
222418;0:16:0.001::3:cv::::Throttle voltage, track 1;0:16:::0:cv::::Voltage measured throttle track 1
222419;0:16:0.001::3:cv::::Throttle voltage, track 2;0:16:::0:cv::::Voltage measured throttle track 2
22241E;0:8::::c::::Turbo regulation
222421;0:16:0.1::13:c::::Estimated air flow
222422;0:16:0.05::13:cv::::Air flow;0:16:0.05:::v::::Mass air flow
222424;0:16:::0:c::::Exhaust gas recirculation POTENTIOMETER VOLTAGE
222425;0:16:0.0488::1:c::::First offset damper valve open
222426;0:16:0.0488::1:c::::Last offset damper valve open
222427;0:16:0.0488::1:c::::First offset damper valve closed
222428;0:16:0.0488::1:c::::Last offset damper valve closed
222429;0:16:0.0488::1:c::::Last EGR valve offset
22242A;0:16:0.0488::1:c::::Exhaust gas recirculation VALVE FIRST OFFSET
22242C;0:16:0.01::18:c::::Soot in the particle filter
22242F;0:16:0.05::1:c::::Throttle position, measured
222434;0:8::::c::::Static regeneration, in workshop
222438;0:16:0.1:-273:4:c::::Turbine upstream temperature set point
222439;0:16:0.1:-273:4:c::::Temperature upstream of turbine
22243F;0:16:0.1:-273:4:c::::Inlet air temperature
222442;0:16:0.1:-273:4:cv::::Temperature. UPSTREAM OF PARTICLE FILTER;0:16:0.1:-40:4:v::::Temperature. upstream of particle filter
222447;0:16:0.1::13:c::::Flow of gas inside the particle filter
222448;0:16:::13:c::::Pressure upstream of turbine
222449;0:16:::0:c::::O2 sensor voltage, upstream
22244A;0:16:::0:c::::O2 sensor voltage, downstream
22244B;0:8:0.3921569::33:cv::::O2 sensor heating resistance, upstream;0:8:0.3333333::1:cv::::Upstream o2 sensor heating OCR
22244C;0:8:0.3921569::33:cv::::O2 sensor heating resistance, downstream;0:8:0.3333333::1:cv::::Downstream sensor heating OCR
22244D;0:16:0.1:-273:4:c::::Damper valve upstream temperature
222457;0:16:0.05::1:c::::Throttle low stop, programmed
22245D;0:8::::c::::Throttle limits programming
22245E;0:16:0.000061035156:::c::::Engine load
22246D;0:8::::c::::Regeneration command
222477;7:1::::c::::1st inlet valve opening programmed
222478;7:1::::c::::1st inlet valve closure programmed
222479;7:1::::c::::Exhaust gas recirculation FUNCTION PROGRAMMING
222485;0:8::::c::::Number of regeneration failure
222487;0:16:0.1::10:c::::Duration of last regeneration
222488;0:16:::10:c::::Time since last regeneration
222489;0:16:0.001526718::1:c::::Oil dilution information
222493;0:8::::c::::Test result 1
222494;0:8::::c::::Test result 2
2224A5;0:16:0.01::18:c::::Weight of soot after regeneration
2224A9;0:24:::6:c::::Km since last successful regeneration
2224BB;0:24:::6:c::::Km after replacing the particle filter
2224C1;0:16::::c::::Downstream heating sensor control setting
2224C2;0:16::-32768:13:c::::Particle filter pressure offset
2224C3;0:16:0.001525902:-49.99924:1:c::::Boost pressure wastegate control
2224C4;0:16::::c::::O2 sensor heating delay, upstream
2224C9;0:16:0.05::1:c::::Throttle safe mode value, programmed
2224CA;0:16:0.0488::1:c::::Air inlet flap absolute position
2224CF;0:16:0.05::1:c::::Potentiometer value EGR valve closed
2224D5;0:16:::0:c::::Exhaust gas recirculation SENSOR SUPPLY VOLTAGE
2224D6;0:16:::0:c::::Inlet flap sensor supply voltage
2224D7;0:16:::13:c::::Manifold pressure, linearised
2224E1;0:16:::13:c::::Manifold pressure
2224E2;0:16:0.00001::36:c::::Exhaust system flow
2224E5;0:8:0.3333333::1:c::::Boost pressure wastegate RCO
2224F2;0:16:0.1::36:cv::::Measured air flow;0:16:0.1::13:cv::::Measured air flow
2224F3;0:16:0.1:-273:4:c::::Exhaust gas temperature sensor
2224FB;0:16::-32768:13:c::::Particle filter diff. pressure correction
222506;0:8::::c::::Upstream o2 sensor heating
222507;0:8::::c::::Downstream oxygen sensor heating
222515;0:16:0.1:-273:4:c::::Internal temperature sensor circuit
22251D;0:16:0.1:-273:4:c::::Internal temperature sensor circuit
22251E;0:16:0.000030517578:::cv::::Proportional richness sensor;0:16:0.0000305176:::v::::Proportional richness sensor
222533;0:16:::13:::::Gross inlet manifold pressure;7:1:::7:c::::Estimated manifold pressure
222536;0:16:0.05::1:c::::Transmitted throttle position value
222542;0:16::-32768:13:c::::Pressure in particle filter
222561;0:16:0.0488::1:c::::Exhaust gas recirculation LOW PRESSURE POSITION
222562;0:16:0.0488::1:c::::Last offset of closed low pressure EGR
222563;0:16:0.0488::1:c::::Low pressure EGR valve first offset
222564;0:16:0.0488::1:c::::Exhaust gas recirculation LOW PRESSURE POSITION
222566;7:1::::c::::Low pressure EGR valve programming
222567;0:16:0.01:-327.68:1:c::::Exhaust gas recirculation LOW PRESSURE OCR
222569;0:16:0.01:-327.68:1:c::::Exhaust air flap OCR
22256A;0:16:0.0488:-1599.054:1:c::::Exhaust flap position set point
22256B;0:16:0.04879953::1:c::::Exhaust air flap position
22256C;0:16:0.05::1:c::::Exhaust air flap offset
22256D;0:16:0.05::1:c::::First offset of the closed exhaust flap
22256F;0:16:0.04879953::1:c::::Exhaust flap absolute position
222571;7:1::::c::::Exhaust flap low setting
222572;7:1::::c::::Exhaust flap high setting
222578;0:16:0.05::1:c::::First offset of the exhaust air flap open
22257B;0:16:::0:c::::Low pressure EGR valve supply voltage
22257C;0:16:0.01:-327.68:1:c::::Low pressure EGR position reference value
22257D;0:16:::0:c::::Supply voltage exhaust air flap sensor
222581;7:1::::c::::Swirl flap programming closed
222582;7:1::::c::::Swirl flap programming open
222589;0:16:0.04879953::1:c::::First offset of the closed swirl valve
22258B;0:16:0.04879953::1:c::::Last offset of the closed swirl valve
22258D;0:16:0.04879953::1:c::::First offset of the open swirl valve
222591;0:16:0.04879953::1:c::::Swirl flap position
222594;0:16:0.01:-327.68:1:c::::Swirl flap OCR
222595;0:16:::0:c::::Swirl flap voltage
22259C;0:16:0.0488:-1699.054:1:c::::Swirl flap position reference value
2225A5;0:16::::c::::Number of failed regenerations
2225C5;0:16:0.01:-327.68:1:c::::Turbo position set point
2225C6;0:16:0.0488::1:c::::Turbo wastegate valve position
2225CA;0:16:0.0488::1:c::::Last offset valve closed
2225D3;7:1:::7:c::::First offset valve closed
2225D6;7:1:::7:cv::::Cooling request by injection;7:1::::v::::Sensor diagnostic request
222801;0:16:::12:cv::::Rail pressure;0:16:6.894757::9:v::::Fuel rail pressure
222802;0:16:::12:c::::Rail pressure setting
222804;0:24:4::22:c::::Injection duration
222806;0:16:0.01::13:c::::Injection qty
222807;0:8:::15:cv::::Ignition timing advance;0:8:0.3333333:-23.625:15:cv::::Ignition advance
22280D;0:16:0.01::13:c::::Post injection flow
22280E;0:16:0.01::13:c::::Post injection flow 1
222813;0:16:0.02:-655.36:15:c::::Post injection phasing
22281B;0:8::::c::::Fuel level, low;7:1::::c::::Low fuel level information
22281C;0:8::::c::::Fuel pump control circuit
222822;0:16:0.001525902::1:cv::::Canister bleed solenoid valve RCO;0:16:0.001526718::1:cv::::Canister bleed solenoid valve RCO
222841;0:16::::c::::Cylinder 1 misfire counter
222842;0:16::::c::::Cylinder 2 misfire counter
222843;0:16::::c::::Cylinder 3 misfire counter
222844;0:16::::c::::Cylinder 4 misfire counter
222847;0:16::::c::::Cylinder 1 knock
222848;0:16::::c::::Cylinder 2 knock
222849;0:16::::c::::Cylinder 3 knock
22284A;0:16::::c::::Cylinder 4 knock
22284D;0:8::::c::::Knock signal, average
22284E;0:8::::c::::Richness correction
222850;0:16:::1:cv::::Richness correction, operating;0:16:0.000010172526:0.666656:1:cv::::Richness correction;0:16::::cv::::Richness correction, operating, raw
222851;0:8::::c::::Richness regulation gain
222852;0:8:0.001::22:c::::Richness regulation offset
222862;0:8::::c::::Fuel pump priming complete
222871;0:8:0.3921569::1:c::::Controlled coolant thermostat OCR
222872;0:16:0.001:::c::::Richness correction value
222873;0:16::::cv::::Richness, adaptive operating;0:16:0.000010172526:0.666656::cv::::Operating richness adaptive
222874;0:16::::c::::Misfire counter, total
22287B;0:16:0.001525902::1:c::::Alcohol fuel adaptive correction
22287C;0:8::::c::::Richness adaptive value
222881;0:16:0.001525902::1:c::::Fuel tank level, estimated
222882;7:1::::c::::Fuel pump relay
222885;7:1::::c::::Fuel pump priming complete
22288D;0:16::-32640::c::::Minimum adaptive richness value
22288E;0:16::-32640::c::::Maximum adaptive richness value
222890;7:1:::7:cv::::Mastervac pressure switch signal;7:1::::cv::::Mastervac pressure
222891;7:1:::7:c::::Brake booster pressure
222892;0:16:100:::cv::::Vacuum pump ageing counter;0:16:100::10:v::::Vacuum pump aging counter
2228AB;7:1:::7:c::::Transition from petrol mode to LPG mode
2228AD;7:1:::7:c::::Transition from LPG mode to petrol mode
2228AE;7:1:::7:c::::Gas mode
2228B1;0:16:0.1:-273:4:c::::Fuel temperature
2228C5;0:16:0.000030517578:::c::::Lambda value
2228C9;0:16:0.1:-273:4:c::::Low pressure EGR air temperature
2228D8;7:1::::c::::Clutch very start of travel switch
2228D9;7:1::::c::::Canister bleed OBD
2228DD;0:16:0.01::3:c::::Alternator set point voltage
2228E1;0:8:0.3921569::1:c::::Alternator load
222953;7:1::::c::::Stop and start function
222956;0:8::::c::::Clutch start of travel wiring switch
222958;0:8:0.5::1:c::::Battery charge
222C03;0:8::::c::::Gearbox ratio, target
222C04;0:8::::c::::Gearbox ratio;5:3::::c::::Gearbox ratio
22F40B;0:8:10::13:cv::::Rough turbocharging pressure;0:8:::13:cv::::Rough turbocharging pressure
22F40D;0:8:::16:c::::Vehicle speed sensor
22F423;0:16:0.1::12:c::::Liquefied petroleum gas pressure
22FD27;0:16:0.0002441:::cv::::Lambda value;0:16:0.0078125::15:sv::::Exhaust camshaft phaser
22FD28;0:8::::c::::Heated oxygen sensor signal;0:16:0.000030517578:::::::Calculated load value
22FD2A;0:16::::c::::Heated oxygen sensor temperature signal
22FD38;0:16:0.01::13:scv::::Fuel flow correction cylinder n1;0:16::::v::::Fuel flow correction cylinder number 1
22FD39;0:16:0.01::13:scv::::Fuel flow correction for cylinder no. 2;0:16:0.000030517578:::v::::Fuel flow correction for cylinder no. 2
22FD3A;0:16:0.01::13:scv::::Fuel flow correction for cylinder no. 3;0:16:0.000030517578:::v::::Fuel flow correction for cylinder no. 3
22FD3B;0:16:0.01::13:scv::::Fuel flow correction cylinder n4;0:16:0.000030517578:::v::::Fuel flow correction cylinder number 4
22FD81;0:16:0.0002441406::3:cv::::Manifold pressure sensor voltage;0:16:0.000152588::3:v::::Inlet pressure sensor voltage
22FD83;0:16:0.0002441406::3:c::::Air inlet temperature sensor voltage
22FD84;0:16:0.000152588::3:cv::::Air temperature sensor voltage;0:16:0.2::0:scv::::Air inlet temperature sensor voltage
22FD86;0:16:0.2::0:scv::::Turbine upstream pressure sensor voltage;0:16:0.001220703::3:v::::Cylinder 4 advance correction
22FD88;0:16:0.1::0:c::::PART.FILTER UPSTREAM temperature SENSOR VOLTAGE
22FD8A;0:16:0.2::0:sc::::Rail pressure sensor voltage
22FD8B;0:16:0.0002441406::3:cv::::Coolant temperature sensor voltage;0:16:0.0002::3:sv::::Coolant temperature sensor voltage
22FD9E;0:16::::cv::::Air regulation cut-off conditions;0:16:0.0625:-273.15:4:v::::Air regulation cut-off conditions
22FDA8;0:16:0.2::0:sc::::Exhaust air valve position sensor voltage
22FDBD;0:16:0.2::0:sc::::Exhaust gas recirculation LOW PRESSURE POTENTIOMETER
22FDE9;0:16:::23:sc::::Fuel flow solenoid valve, current
22FDEA;0:16:::23:sc::::Flow regulator, current reference value
2164;312:16:0.01220703::1:::::Exhaust gas recirculation VALVE FIRST OFFSET;328:16:0.01220703::1:::::Last EGR valve offset
216A;0:32:0.000001:::::::Number of rotation of engine;8:32:0.000001:::::::Number of rotation of engine;48:24:::6:::::Last service;72:24:::6:::::Oil oxidation information
2182;96:8::::::::Fault finding version
21A0;0:8:0.032:8:3:::::Battery voltage, 12 V;16:8:0.625:-40:4:::::Air temperature;24:16:0.00578125:10.3:9:::::Manifold pressure;40:8:-3.7:1047:13:::::Atmospheric pressure;48:16:::17:::::Engine speed;64:16:::17:v::::Idle regulation valve reference value;64:16:::17:sv::::Idle speed reference;80:8:16::17:::::Idle regulation integral correction;80:16:::17:s::::Engine speed;88:8:::16:::::Vehicle speed;96:16:0.01::16:s::::Vehicle speed;104:16:0.0578125:103:13:::::Boost pressure;120:8:0.375:-23.625:15:::::Ignition advance;128:8:0.375::15:::::Anti-knock correction;136:8:0.390625::1:::::Turbocharging solenoid valve duty cycle setting;144:8:::12:::::Refrigerant pressure;152:16:0.3125:-40:4:::::Water temperature;216:16:0.00001:::s::::Vehicle speed / engine speed ratio
21A1;0:16:0.004887586::3:s::::Coolant temperature sensor voltage;16:16:0.004887586::3:s::::Air temperature sensor voltage;48:16:0.004887586::3:s::::Fuel temperature sensor voltage;64:16:0.004887586::3:s::::Atmospheric pressure sensor voltage;96:16:0.004887586::3:s::::AC refrigerant pressure sensor voltage;104:16:0.0711::6:::::Odometer fault LED illuminated;128:16:0.004887586::3:s::::Air flow sensor voltage;144:16:0.004887586::3:s::::Exhaust gas recirculation VALVE POSITION SENSOR VOLTAGE;176:16:0.1:-273:4:s::::Water temperature;192:16:0.1:-273:4:s::::Inlet air temperature;208:16:0.1:-273:4:s::::Fuel temperature;240:16:::13:s::::Atmospheric pressure;256:16:0.001::12:s::::Boost pressure;272:16:0.1::12:s::::Rail pressure;288:16:0.1:-273:4:s::::External air temperature;304:16:0.01955034::3:s::::BATTERY VOLTAGE 12 v;320:16:0.1::12:s::::Rail pressure loop variation;376:16:0.01220703::1:s::::Pedal load;392:16:0.004887586::3:s::::Pedal potentiometer track 1 voltage;408:16:0.01220703::1:s::::Accelerator pedal position;424:16:0.004887586::3:s::::Pedal potentiometer track 2 voltage;456:16:0.004887586::3:s::::Boost pressure sensor voltage
21A2;0:8:0.3910068::1:::::Transmitted throttle position value;8:8:0.3910068::1:::::Throttle position measured track 1;16:8:0.3910068::1:::::Throttle position measured track 2;24:8:0.3910068::1:::::Mot. throttle low stop programmed value;32:8:0.3910068::1:::::Mot. throttle high stop programmed value;40:8:0.3910068::1:::::Motorized throttle in defect mode;48:8:0.01955034::3:::::Pedal potentiometer track 1 voltage;56:8:0.01955034::3:::::Pedal potentiometer track 2 voltage;72:8:0.390625::1:::::Accelerator pedal position;80:8:0.01955034::3:::::Pedal position track 1;88:8:0.01955034::3:::::Pedal position track 2;96:8:0.390625::1:::::Pedal no load programming;120:8:::13:::::Estimated air flow;136:8:0.01955034::3:::::Motorized throttle track 1 upper stop;144:8:::3:::::Motorized throttle track 2 upper stop;152:8:0.01955034::3:::::Motorized throttle track 1 lower stop;160:8:0.01955034::3:::::Motorized throttle track 2 lower stop;168:16:0.09775171::1:::::Throttle lower limit after offset application;240:16:0.001525902::1:::::Mot. throttle position corrected value;256:16:0.09765625::1:::::Mot. throttle corrected position setting;272:8:0.01955034::3:::::Motorized throttle in defect mode track 1;280:8:0.01955034::3:::::Motorized throttle in defect mode track 2
21A3;0:16:4::22:v::::Injection duration;0:16:0.01220703::1:sv::::Exhaust gas recirculation VALVE POSITION RECOPY;16:16:0.1::13:s::::Air flow difference;32:8:::1:::::Canister bleed solenoid valve duty cycle;32:16:0.01220703::1:s::::Exhaust gas recirculation VALVE POSITION RECOPY LOOP DIFFERENCE;48:16:0.1::13:s::::Air flow reference for EGR;56:16:0.001525902::1:s::::Idle regulation programming value;64:16:0.01220703::1:s::::Exhaust gas recirculation VALVE OPENING REFERENCE;88:16:0.001526::1:::::Theoretical idle regulation duty cycle;96:16:0.01::1:s::::Exhaust gas recirculation VALVE RCO;104:16:0.001526::1:::::Richness correction;120:8:0.375::15:::::Inlet camshaft phaser ref. position;128:16:0.09765625::1:::::Inlet camshaft dephaser control duty cycle;144:8:::15:::::Camshaft phaser measured position;168:16:0.001::12:s::::Filtered boost pressure;184:16:0.001::12:s::::Boost pressure reference value;296:16:0.1::13:s::::Engine air flow;312:16:0.1::13:s::::Air flow
21A4;0:8:9.76::0:::::Upstream oxygen sensor voltage;56:8:9.76::0:::::Downstream oxygen sensor voltage;56:16:0.002::12:s::::Refrigerant pressure;104:16:::17:s::::Engine speed required by air con;112:16::::::::Average knock signal;240:16:0.01220703::1:s::::Alternator load
21A5;0:8:2:-100:20:::::Engine torque;0:16:0.01::13:s::::Fuel flow;8:8:2:-100:20:::::Driver's wishes estimated engine torque;24:8:2::20:::::Torque used by automatic transmission converter;32:8:2:-100:20:::::Resistant engine torque transmitted on CAN;48:16:0.01::13:s::::Fuel flow reference;112:16:0.01::13:s::::Fuel flow correction cylinder n1;128:16:0.01::13:s::::Fuel flow correction for cylinder no. 2;144:16:0.01::13:s::::Fuel flow correction for cylinder no. 3;160:16:0.01::13:s::::Fuel flow correction cylinder n4
21A6;112:16:::6:::::Odometer fault warning light illuminated, OBD;240:16:0.004887586::3:s::::Rail pressure sensor voltage;272:16:0.1::12:s::::Rail pressure setting;288:16:::23:s::::Rail pressure regulator, current ref.value;304:16:::23:s::::Rail pressure regulator, current;320:16:0.01::1:s::::Fule regulation solenoid valve RCO
21A7;2:1:::7:::::Injection connection, LPG;5:1:::7:::::Traction control;7:1:::7:::::Air heater resistor management, AC;14:1:::7:::::Water pump relay;15:1:::7:::::Air pump;25:1:::7:::::Warning light management, OBD;29:1:::7:::::Upstream oxygen sensor;30:1:::7:::::Downstream oxygen sensor;31:1:::7:::::Controlled coolant thermostat;51:1:::7:::::Vehicle speed connection type;72:1::::::::Richness regulation;73:1:::7:::::Idle control;74:1::::::::Double richness loop;77:1:::7:::::Programming throttle limits;79:1::::::::Cylinder 1 recognition;80:1:::7:::::Flywheel signal
21A8;152:16:0.01220703::1:s::::Damper valve set point position;416:16:::23:s::::Fuel flow solenoid valve, current;448:16:0.01::1:s::::Position of inlet flap
21A9;0:16:0.01::14:::::Instantaneous fuel consumption;16:8:0.375:-23.625:15:::::Advance after anti-pinking correction;32:8:0.3921569::1:::::Richness regulation programming offset;40:8:0.3921569::1:::::Richness regulation programming gain;48:16:0.1::20:s::::Cylinder 1 torque failure recognition
21AF;1:1:::7:::::Engine immobilizer;2:1:::7:::::Immobilizer code programmed;32:8::::::::Impact detected
21C1;112:8:20::30:::::Power absorbed by the AC compressor
21C7;77:1:::7:::::Starting;84:2::::::::Motor, ECM
21D1;15:1:::7:::::Brake switch, number 1;71:1:::7:::::Brake switch, number 2;107:1:::7:::::Cruise control;108:1::::::::Speed limiter;136:8:::16:::::Cruise control setting
222002;0:16:0.25::17:::::Current engine speed
222088;7:1::::::::Anti-lock brakes and stability control
22208E;0:8::-5::::::Gear engaged
2220A1;0:8::::::::Park/neutral position
2220A3;0:8::::::::Main brake switch
2220C4;0:16:::13:::::Boost pressure
2220C6;0:16:::0:::::Boost pressure sensor voltage
2220C8;0:16:::13:::::Pressure, LPG
2220DC;7:1:::7:::::With swirl flap
2220DD;7:1::::v::::Oil vapor heater;7:1:::7:v::::Oil vapour heater
2220DE;0:16:0.1:-273:4:::::Air temperature
2220FA;0:8::::::::Thermoplunger heater heater heater management
2220FB;7:1::::::::Heater plug control
222110;0:24:::6:::::Distance before next oil change
22211F;0:32:0.0000000012:2.5:1:s::4.99::Carbon material rate
22216F;0:8::::::::Energy control unit
22217E;0:8::::::::Cc operating reliably
222190;0:8::::::::Image of engine torque
2221E5;0:32:::18:::::Sulphur oxide mass 1
2221F8;0:16::::::::Incoherence
222221;7:1::::::::Brake contact connection
222250;7:1::::::::Exhaust camshaft phaser solenoid valve programming
222255;0:16:0.02::1:::::Camshaft phaser measured position
2222B1;0:8::::::::Vehicle speed information circuit
2222B4;7:1::::v::::End of clutch switch travel circuit;7:1:::7:v::::End of clutch switch travel circuit
2222B5;7:1::::v::::End of clutch switch travel circuit;7:1:::7:v::::End of clutch switch travel circuit
2222B6;0:8::::::::Clutch switch information
2222B7;0:8::::::::Clutch end of travel wiring switch
2222B8;0:8::::::::Coupler
22241F;0:16:0.01:-327.68:1:::::Motorized throttle duty cycle
222432;0:16:0.1:-273:4:::::PARTICLE FILTER UPSTREAM temperature. REF VALUE
22243A;0:16:0.0001526::3:::::TURBINE UPSTREAM temperature. SENSOR VOLTAGE
22243B;0:16:0.1:-273:4:::::Exhaust gas temperature
222441;0:16:0.1:-40:4:::::Temperature. downstream of particle filter
222446;0:16:0.001::3:::::Particle filter pressure sensor voltage
22246E;0:16:0.01:-327.67:1:::::Exhaust gas recirculation SOLENOID VALVE CONTROL
22246F;0:24:0.01:-83886.08:0:::::Throttle valve control voltage
2224BF;7:1::::::::Turbo electric water pump command
2224E3;0:16::-32768:13:::::Rough particle filter relative pressure
2224EC;0:32:0.000001::1:::::Engine oil dilution ratio
22251A;7:1::::::::Upstream oxygen sensor circuit
22251C;0:16:0.01::13:::::Drain cut valve diagnosis
22251F;7:1::::::::First start
222532;7:1::::::::High pressure compressor bypass sol valve
222573;0:16:0.000010172526:-0.333333::::::Double loop adaptive
2225B9;0:16:0.001::12:::::Oil pressure
2225D4;0:8:0.3921569::1:::::Exhaust flap position set point
2225D8;7:1::::::::Bypass solenoid valve control valve
2225D9;0:8:0.3921569::1:::::Exhaust air flap position
222809;0:16:0.01::13:::::Main injection flow
222826;0:16:0.01::1:::::Particle filter injector RCO command
22285C;0:8:3::1:::::Fuel flow correction for cylinder no. 3
222887;0:16:0.01::1:::::Lpli pump PWM signal
22288A;0:8::::::::Low pressure pump fault type
222894;0:16:0.01::3:::::Brake booster pressure
222897;7:1::::::::Electric water pump
2228C6;0:16:0.08192::13:::::Fuel flow
2228C7;0:8:0.3921569::1:::::Front panel air inlet control flap duty cycle
2228DC;0:16:0.01::3:::::Alternator set point voltage
2228DF;0:8:0.05::2:::::Alternator load
2228EF;0:16:0.01::3:::::BATTERY VOLTAGE 12 v
2228FF;0:16:0.1:-273:4:::::Fuel tank temperature
222927;0:8:0.3921569::1:::::Motor-driven fan unit request
222933;0:16:0.1:-273:4:::::Injection pump fuel PWM
222A7A;0:8::::::::Active emergency braking
222A7F;0:16:0.01::3:::::Alternator set point voltage
222B0D;12:1::::::::Hill start;30:1::::::::Vehicle status;31:1::::::::State stop and start activation control
222B19;21:1::::::::Hands-free parking control;27:1::::::::Hill start;30:1::::::::Driver's seat belt switch
222C50;0:8::::::::Steering wheel commands sent to adaptive cruise control ECU
222C51;0:8::::::::Adaptive cruise control status reception by sl button
222C58;0:16:0.5:-16384:20:::::Clutch torque
222C59;0:8::::::::Clutch pedal
222C5B;0:8::::::::Current gear position
22301A;0:8::::::::Fuel pressure regulation
223078;2:1::::::::S&s inhibition, energy management;5:1::::::::S&s inhibition, master vac;15:1::::::::S&s inhibition, braking pressure
223079;0:1::::::::Stop and start inhibition, anti-lock brakes
223095;7:1::::::::Can-adas communication
2230B2;0:8:4:-40:4:::::Exhaust gas temperature sensor
2230B3;0:16:0.05::13:::::Exhaust gas flow
2230B5;0:16:0.1::29:::::Time engine run since successful regen
2230D9;0:16::::::::Number of starts since successful regen
2230DB;0:32:::34:s::::Km since last successful regeneration
2230DD;0:32:0.01::10:s::::Time engine run since regeneration
2230E6;0:32:::34:s::::Km since last successful regeneration
22312F;0:8::::::::Belt starter generator temperature
22F195;0:16::::::::Software version, f195
22F406;0:16:0.000010172526:0.000007::::::Richness regulation factor. bank 1
22F42F;0:8:0.3921569::1:::::Fuel level
22F432;0:16:0.25:::sv::::Tank pressure;0:16:0.0025::13:v::163::Evaporation system pressure
22F433;0:8:0.1::13:::::Atmospheric pressure
22F44C;0:8:0.3921569::1:::::Throttle position sensor
22F453;0:16:0.00005::12:::::Evaporation system pressure
22F454;0:16:0.01::13:s::::Evaporation system pressure
22FD18;0:8:0.0078125:::::::Maximum ethanol content
22FD20;0:16:0.1::43:::::Ethanol sensor signal frequency
22FD32;0:16::::::::Pilot injection flow 1
22FD33;0:16::::::::Pilot injection flow 2
22FD3D;7:1::::::::Oil pressure reference value
22FD41;0:32:::4:s::::Linearized fuel temperature
22FD42;7:1:::13:::::Evaporation system pressure
22FD6E;0:8:0.3921569::1:::::Measured throttle position
22FD70;0:16:0.0009765625:::::::Lambda value;7:1::::::::Water in diesel detector
22FD7A;0:16::::::::Cylinder 1 combustion misfire counter
22FD7B;0:16::::::::Cylinder 3 combustion misfire counter
22FD7C;0:16::::::::Cylinder 4 combustion misfire counter
22FD7D;0:16::::::::Cylinder 2 combustion misfire counter
22FD7E;0:16:0.001220703::3:::::Cylinder 2 knock value
22FD7F;0:16:0.001220703::3:::::Cylinder 1 knock value
22FD82;0:16:0.000000298::3:v::::Boost pressure sensor voltage;0:16:0.000152588::3:v::::Boost pressure sensor voltage
22FD85;0:16:0.001220703::3:::::Cylinder 3 advance correction
22FD89;0:16:0.0002::3:s::::Fuel temperature sensor voltage
22FD8E;0:8:0.01::33:::::Downstream O2 sensor heat resistance
22FD92;0:8::::::::Camshaft phaser no. 2
22FD93;0:8::::::::Camshaft phaser 1
22FD95;0:16:::21:::::Engine off information
22FD99;0:16:0.0078125::4:s::::Coolant temperature
22FDA5;0:16:0.0009765625::3:::::Sensor supply number 1 voltage
22FDA6;0:16:0.0009765625::3:::::Sensor supply voltage
22FDA7;0:16:0.0009765625::3:::::Sensor supply circuit
22FDAA;0:16:::3:::::Downstream oxygen sensor voltage
22FDAB;0:8:0.005::3:::::Oxygen sensor voltage
22FDAC;0:16:0.004882812::3:::::Upstream oxygen sensor voltage
22FDAF;0:16:::3:::::Gross pedal sensor track 2 voltage
22FDB0;0:16:::3:::::Air temperature sensor voltage
22FDB5;0:16:::17:s::::Engine speed information
22FDB7;0:16:0.0625::15:::::Inlet camshaft position
22FDB8;0:16:0.0625::15:::::Exhaust camshaft position
22FDC1;0:8:0.01953125::3:::::Average knock signal
22FDC2;0:8:0.01953125::3:::::Average knock signal
22FDC3;0:16:0.00152588::1:::::Lpli pump PWM signal
22FDC4;0:8::::::::Fuel pump duty cycle
22FDCC;0:16:0.000152588::3:::::Oil pressure sensor
22FDD4;0:16:0.000152588::3:s::::Throttle valve safe mode value programmed
22FDD5;0:16:0.000152588::3:s::::Measured throttle position
22FDD6;0:16:0.0009765625::3:::::Sensor supply voltage
22FDDA;0:8::-50:4:::::Computer temperature
22FDE5;0:8::::::::+ after ignition
22FDEC;0:16:0.007294:::s::::Throttle position measured track 1"""
    const val RENAULT_1 = """=7E0/7E8///
22FDED;0:16:0.007294:::s::::Throttle position measured track 2
22FDEE;0:16::::::::Motorized throttle in defect mode
22FDF2;0:16:0.000152588::3:s::::Motorized throttle track 2 lower stop
22FDF4;0:16:0.000152588::3:s::::Learning limp home 1 throttle position
22FDF5;0:16:0.000152588::3:s::::Learning limp home 2 throttle position
22FDFE;0:8::::::::Programming throttle limits
22FE14;0:16:::1:::::Exhaust system flow
22FE19;0:16:::22:::::Gas temperature
22FE1A;0:16:::22:::::Average temperature of sensors
22FE1D;0:8::::::::Boost pressure wastegate control
22FE25;0:8:0.0078125:::::::Ethanol percentage AT the injector
22FE68;0:8::::::::Upstream oxygen sensor reset
22FE69;0:8::::::::Downstream oxygen sensor reset
22FE72;0:16:0.00001:::s::::Oxygen rate
22FE73;0:16:0.00001:::s::::Downstream oxygen rate
=7E1/7E9///
2133;16:16:0.01::11:s::::Clutch 1 touch point
2142;104:16::::::::Launch control counter
2163;16:16:0.01::11:s::::Clutch 2 touch point
2169;0:16::::s::::Input shaft speed sensors;8:16::::s::::Input shaft speed sensors
2170;7:1:::7:::::Gear change paddles
2180;40:8::::::::Fault finding version
21A0;160:8:0.390625::1:::::Acceleration pedal position for change down;176:8:0.1::3:::::Computer supply voltage
21A1;32:16:0.125::1:::::Accelerator pedal position
21A2;32:8:0.05::12:::::Oil pressure;40:8:19.6::0:::::Gearbox oil pressure sensor voltage;48:8::-50:4:::::Gearbox oil temperature;56:8:19.6::0:::::Gearbox oil temperature sensor voltage;72:8:0.390625::1:::::Standard pedal position;88:8:0.390625::1:::::Rough pedal position;104:8:2:-100:20:::::Calculated engine torque
21A3;40:16:0.002::22:::::Modulating solenoid valve control time;56:16:0.002::22:::::Locking solenoid valve control time
21A4;112:8:0.1::12:::::Reference pressure
21A5;48:16:0.125::17:::::Turbine speed;64:8:32::17:::::Current turbine speed;168:8:2::17:::::Turbine speed/engine speed difference
21A6;64:8::::::::Brake pedal;248:8::-40:4:::::Gearbox oil temperature;288:16:0.015625::1:s::::Selection position
21A7;0:16:0.5::17:s::::Engine speed;32:16:0.5::17:s::::Gearbox input 2 speed;64:16:0.25::4:s::::Clutch 1 temperature;80:16:0.01::16:v::::Vehicle speed;80:16:0.25::4:sv::::Clutch 2 temperature;104:16:0.125::17:::::Engine speed;112:8:::3:::::BATTERY VOLTAGE 12 v;120:8::-50:4:v::::Water temperature;120:8::::v::::Clutch 1;128:8::::::::Clutch 2
220000;0:8::::::::Lever position sensor power supply voltage
220002;0:16:0.5::17:s::::Gearbox input 1 speed
220003;0:16:0.5::17:s::::Gearbox input 2 speed
220004;0:16:0.5::17:s::::Engine speed
220005;0:32:0.01::6:s::::Odometer, km
22000A;0:16:::1:s::::Input shaft speed sensor 1 supply
22000B;0:16::::s::::Input shaft speed sensor 2 supply
22000C;0:16::::s::::Engine speed information
22000D;0:16:0.125::20:s::::Clutch 1 torque, requested
22000E;0:16:0.125::20:s::::Clutch 2 torque, requested
22000F;0:16:0.125::20:s::::Theoretical engine torque
220010;0:8::::::::Clutch 1 torque
220011;0:8::::::::Clutch 2 torque
220014;0:16:0.125::20:s::::Clutch 1 torque, desired
220015;0:16:0.125::20:s::::Clutch 2 torque, desired
220016;0:16:0.25::4:s::::Clutch 1 temperature
220017;0:16:0.25::4:s::::Clutch 2 temperature
220018;0:16::::s::::Clutch 1 wear
220019;0:16::::s::::Clutch 2 wear
22001C;0:16::::::::Clutch temperature
22001D;0:16::::::::Clutch
220024;0:8::::::::Clutch motor 1 signal
220025;0:8::::::::Clutch motor 2 signal
220029;0:8::::::::Gear lever switch info. invalid
22002A;0:8::::::::Gear lever position
22002B;0:8::::::::Gearbox position
220030;0:16::::::::Gear change
220031;0:16::::::::Current gear position
220032;0:16:0.5::17:s::::Speed of front r/h wheel
220033;0:16:0.5::17:s::::Speed of front l/h wheel
22003B;0:16:0.25::4:s::::Air temperature
22003C;0:8::-40:4:::::Temperature signal
22003F;0:16:0.0078125::2:::::Clutch cooling motor power supply voltage
220040;0:16:0.0078125::2:::::Clutch motor
220042;0:16:0.1::1:s::::Clutch motor 1 signal
220043;0:16:0.1::1:s::::Clutch motor 2 signal
220044;0:8::::::::Clutch 1 open
220045;0:8::::::::Clutch 2 open
220048;0:8::::::::Engine status
220049;0:8::::::::Engine running.
22004A;0:8::::::::Engine status
22004B;0:8::::::::Engine speed
22004C;0:16:0.01562::16:s::::Vehicle speed
22004D;0:8::::s::::Accelerator pedal position
22004E;0:8::::::::Gear lever position
220050;0:16:0.125:::s::::Clutch 1 torque before reset
220051;0:16:0.125:::s::::Clutch 2 torque before reset
220052;0:16:0.125:::s::::Requested engine torque
220061;0:16:0.125::20:s::::Maximum engine torque allowed
220062;0:8::::::::Brake pedal position recognition
220063;0:8:::1:s::::Accelerator position
220064;0:16:0.0078125::2:::::Shift drum 1 position
220065;0:16:0.0078125::2:::::Shift drum 2 position
2200B4;0:32::::s::::Absolute time since first ignition
2200B5;16:16::::s::::Clutch 1 temperature
2200B6;16:16::::s::::Clutch 2 temperature
2200B7;16:16::::s::::Shift drum 1
2200B8;16:16::::s::::Shift drum 2
2200BA;0:8::::::::Shift lock function
22110B;0:8:::16:::::Vehicle speed
22110D;0:8:32::17:::::Turbine speed
22110F;0:8:64::17:::::Secondary pulley speed
221111;0:8:32::17:::::Engine speed
221113;0:8:0.04:::::::Gearbox ratio
221116;0:8:0.031::18:s::::Deceleration
221117;0:8:0.3137255::15:::::Accelerator pedal position
221118;0:8:0.3137255::15:::::Measured throttle potentiometer position
22111B;0:8:6.4::20:s::::Effective engine torque
221120;0:8:0.25::12:::::Secondary hydraulic pressure
221121;0:8::-40:4:::::Gearbox oil temperature
221127;0:8:0.25::12:::::Target line pressure
221128;0:8:0.25::12:::::Primary hydraulic pressure
221129;0:8:0.25::12:::::Target high clutch pressure
22112A;0:8:0.25::12:::::Target low brake pressure
22112B;0:8:2:-100:20:::::Rapid torque reference value
22112C;0:8:2:-100:20:::::Slow torque reference value
221131;0:8::::::::Gear lever position
221138;0:8:0.07843137::3:::::Computer supply voltage
221211;0:16:0.001::2:::::Converter lockup press. regulation sv, current
221212;0:16:0.001::2:::::Line pressure regulation of sol valve, current
221213;0:16:0.001::2:::::Primary oil press. regulation sv, current
221214;0:16:0.001::2:::::High clutch and reverse brake sv, current
221215;0:16:0.001::2:::::Low brake solenoid, current
221216;0:16:0.01::1:s::::Gearbox acceleration sensor
221305;0:8::::::::Brake switch information
22130E;0:8::::::::Manual mode
22130F;0:8::::::::Acceleration sensor
221336;0:8::::::::Automatic adaptations
221503;0:32::::s::::Oil wear counter
222001;0:16:0.0625::15:s::::Shift drum 1 position
222002;0:32::::::::Shift drum 1 relative position
222004;0:16:0.125::20:s::::Engine torque
222005;0:16:0.001::3:::::Supply voltage gear selector motor 1
22200F;0:8::::::::Brake pedal
222011;0:16:0.0625::15:s::::Shift drum 2 position
222012;0:32::::::::Shift drum 2 relative position
222015;0:16:0.001::3:::::Supply voltage gear selector motor 2
222023;0:16:0.001::3:::::Clutch motor 1 signal
222033;0:16:0.001::3:::::Clutch motor 2 signal
222037;0:16:0.125::20:s::::Effective engine torque
22203C;0:8::::::::Cruise control
222043;0:16:0.001::3:::::Clutch cooling motor power supply voltage
222044;0:8:::1:::::Acceleration pedal calculated position
222050;0:16:0.0625::16:::::Vehicle speed information
222051;0:16:::13:s::::Clutch 1 pressure
222052;0:16:0.001::3:::::Clutch 1 sensor power supply
222061;0:16:::13:s::::Clutch 2 pressure
222062;0:16:0.001::3:::::Clutch 2 sensor power supply
222071;0:16:0.5::17:s::::Gearbox input 1 speed
222072;0:16:0.001::3:::::Input shaft speed sensor 1 voltage
222081;0:16:0.5::17:s::::Gearbox input 2 speed
222082;0:16:0.001::3:::::Input shaft speed sensor 2 voltage
222094;0:16:0.001::3:::::Lever position sensor power supply voltage
2220A1;0:16:0.25::4:::::Temperature signal
2220B1;0:16:0.001953125::3:::127::Battery overvoltage
2220B2;0:16:0.001953125::3:s::::Battery undervoltage
2220C1;0:8::::::::Gear lever position
2220C3;0:8::::::::Display circuit
2220D3;0:8::::::::Brake pedal
2220F1;0:16:0.125::20:s::::Effective mean torque multiplexed information
2220F6;0:8::::::::Parking brake switch
2220FB;0:16:::1:::::Rough pedal position
2220FC;0:16:0.5::17:s::::Speed of front r/h wheel
2220FD;0:16:0.5::17:s::::Speed of front l/h wheel
2220FE;0:16:0.5::17:s::::Speed of rear r/h wheel
2220FF;0:16:0.5::17:s::::Speed of rear l/h wheel
222102;0:16:0.015625::16:s::::Vehicle speed, CAN
222135;0:8::::::::Target gear of gearbox input 1;8:8::::::::Target gear of gearbox input 2
22213C;0:32:::6:::::Launch control - occurrence 1;32:32:::6:::::Launch control - occurrence 2;64:32:::6:::::Launch control - occurrence 3;96:32:::6:::::Launch control - occurrence 4;128:32:::6:::::Launch control - occurrence 5;160:32:::6:::::Launch control - occurrence 6;192:32:::6:::::Launch control - occurrence 7;224:32:::6:::::Launch control - occurrence 8;256:32:::6:::::Launch control - occurrence 9;288:32:::6:::::Launch control - occurrence 10
222149;0:16::::s::::Speed sensor connection
222205;0:16:0.25::4:s::::Computer internal temperature
222211;0:8::::::::Current gear position
222223;0:16:0.0004882812::13:::::Clutch 1 touch point;16:16:0.0004882812::13:::::Clutch 2 touch point
222303;0:16:0.5::17:s::::Gearbox input 1 speed
222304;0:16:0.5::17:s::::Engine speed information
222305;0:32:::6:::::Odometer, km
222306;0:16:0.125::20:s::::Clutch 1 torque, desired
222307;0:16:0.125::20:s::::Clutch 2 torque, desired
222312;0:16:0.125::20:s::::Clutch 1 estimated torque
222313;0:16:0.125::20:s::::Clutch 2 estimated torque
222316;0:16:0.25::4:s::::Clutch 1 temperature
222317;0:16:0.25::4:s::::Clutch 2 temperature
22231B;0:16:0.001:::::::Lever position sensor power supply voltage
22231D;7:1::::::::Upshift paddle
22231E;7:1::::::::Downshift paddle
22231F;0:16:0.001:::::::Upshift paddle voltage
222322;0:16:0.001:::::::Downshift paddle voltage
22232A;0:16:0.125::17:s::::Gearbox output speed
22232B;0:8::::s::::Gear lever position
22232D;0:16:0.001953125::3:s::::Low power supply
222330;0:8::::s::::Engaged gear of gearbox input 1
222331;0:8::::s::::Engaged gear of gearbox input 2
22233B;0:16:0.25::4:s::::External air temperature
22233C;0:8::::s::::System status
22233D;0:16:0.001953125::12:s::::Clutch 1 pressure
222343;0:16:0.125::20:s::::Anticipated engine torque
222344;0:16:0.0001::3:::::Input shaft speed sensor 1 supply
222345;0:16:0.0001::3:::::Input shaft speed sensor 2 supply
222348;0:8::::s::::Temperature signal
222349;0:8::::s::::Engine status
22234F;7:1::::::::Anti-lock brake SIGNAL
222350;0:16:0.5::12:s::::Brake pedal pressed
22235E;0:16:0.001953125::12:::127::Clutch 2 pressure
222366;0:16:0.25:::s::::Computer temperature
22237D;0:16:0.0625::15:s::::Shift drum 2 position
222383;0:16:0.5::17:s::::Shaft speed 1 raw value
222384;0:16:0.5::17:s::::Shaft speed 2 raw value
222389;0:16:0.001:::::::Gearbox oil temperature sensor voltage
222391;0:8::::s::::Communication, CAN
2223B2;7:1::::::::Pulse lever up switch
2223B3;7:1::::::::Pulse lever down switch
2223B4;0:32::::::::Absolute time since first ignition
222C05;0:8::::::::Shift lever control
222C2C;0:8::::::::Kick down
222C46;0:8::::::::Current gear position
222D0A;0:16:0.015625:::s::::Selection position
222D0F;0:8::::::::Downshift paddle
222D11;0:8::::::::Handbrake position recognition;6:1::::::::Handbrake position recognition
222D1A;0:16::::::::Computer internal temperature, raw count
222D2F;0:16:0.0078125::2:s::::Odd shift fork, current
222D30;0:16:0.0078125::2:s::::Even shift fork, current
222D37;0:16:0.0078125::2:::::Clutch 1 solenoid valve control, current
222D38;0:16:0.0078125::2:::::Clutch 2 solenoid valve control, current
222D3F;0:8::::::::Engaged gear of gearbox input 2;8:8::::::::Engaged gear of gearbox input 1
222D43;0:16:0.04166667::17:s::::Front right wheel speed
222D44;0:16:0.04166667::17:s::::Front left wheel speed
222D45;0:16:0.04166667::17:s::::Rear right wheel speed
222D46;0:16:0.04166667::17:s::::Rear left wheel speed
222D49;0:8::::v::::Accelerator pedal pressed speed;0:8:::1:v::::Accelerator pedal pressed speed
222D4C;0:8::::::::Gear lever position
222D4D;0:8::::::::Pulse lever up switch
222D4E;0:8::::::::Pulse lever down switch
222DE1;0:32:0.01::6:s::::Launch control - occurrence 1;32:32:0.01::6:s::::Launch control - occurrence 2;64:32:0.01::6:s::::Launch control - occurrence 3;96:32:0.01::6:s::::Launch control - occurrence 4;128:32::::::::Launch control - occurrence 5, raw count;160:32:0.01::6:s::::Launch control - occurrence 6;192:32:0.01::6:s::::Launch control - occurrence 7;224:32:0.01::6:s::::Launch control - occurrence 8;256:32:0.01::6:s::::Launch control - occurrence 9;288:32:0.01::6:s::::Launch control - occurrence 10
222E30;0:32:0.01::6:s::::Total distance traveled in km;48:16:::4:s::::External air temperature
222E35;32:8::::::::Clutch 1 torque;40:16:0.125::20:s::::Clutch 1 estimated torque;72:16:0.125::20:s::::Clutch 1 torque, requested;88:16:0.125::20:s::::Clutch 1 torque, desired
222E36;48:8::::::::Engine running;80:8::::::::Engine status
222E37;48:16:0.001953125::3:s::::Battery overvoltage;64:16:0.001953125::3:s::::Battery undervoltage
222E45;80:16:0.125::20:s::::Theoretical engine torque
22F0D0;0:24:::6:::::Mileage since last appearance of fault
22F0D1;0:8::::::::Number of occurrences of fault
22F1A0;0:8::::::::Fault finding version
=7E4/7EC///
222001;0:8::::c::::Raw first byte of 7E4 22 2001
223203;0:16:0.5::3:c::::High voltage battery voltage, power electronics
223204;0:16:0.25:-8192:2:c::::High voltage battery current, power electronics
223206;0:8::::c::::Raw first byte of 7E4 22 3206
22339D;0:8::::c::::Raw first byte of 7E4 22 339D
2233F6;0:8::-40:4:c::::Inverter temperature, power electronics
223451;0:8::::c::::Raw first byte of 7E4 22 3451
222003;0:16:0.01::16:::::Vehicle speed
222005;0:16:0.01::3:::::BATTERY VOLTAGE 12 v
22200B;0:16:::0:::::Pedal potentiometer track 1 voltage
22200C;0:16:::0:::::Pedal potentiometer track 2 voltage
22202E;0:16:0.00125::1:::::Accelerator pedal position
222035;0:8:::16:::::Cruise control setting
222039;0:16:::0:::::Rv/lv button voltage
=DA15F1/18DAF115///
222006;0:24:::6:c::::Total vehicle distance
222009;0:16:::13:c::::Atmospheric pressure
22208E;0:8::-5::c::::Current gear engaged
2220C4;0:16:::13:c::::Raw boost pressure from sensor
2220DE;0:16:0.1:-273:4:c::::Ambient temperature
22224D;0:16:0.01::1:c::::Control applied to the driver of the exhaust VVTC solenoid valve, PWM
22224E;0:16:0.02:::c::::Angular position of the exhaust VVTC system
22224F;0:16:0.02:::c::::Angular position target of the exhaust VVTC system
222255;0:16:0.02:::c::::Filtered angular position of the exhaust VVTC system
222422;0:16:0.05::13:c::::Amount of air pumped into cylinder
222448;0:16:::13:c::::Pressure before turbine
22244D;0:16:0.1:-273:4:c::::Inlet throttle upstream temperature
22245E;0:16:0.0000610352:::c::::Engine air load
2224C3;0:16:0.001525902:-50:1:c::::Slow adaptative term of the wastegate control
22251E;0:16:0.0000305176:::c::::Raw UEGO air fuel ratio measurement
2225D4;0:8:0.3921569::1:c::::Air flap set point
22287B;0:16:0.001525902::1:c::::Final alcohol adaptive
22287F;0:8:::14:c::::Memorized variable of the fuel level
222887;0:16:0.01::1:c::::Of fuel pump actuator, PWM
2228DC;0:16:0.01::3:c::::Alternator voltage set-point
2228E1;0:8:0.3921569::1:c::::Alternator load
222958;0:8:0.5::1:c::::Battery state of charge
2230D8;0:32:0.0002777778::29:sc::::Total sum of the engine on time, h
2230DB;0:32:0.001::6:c::::Driven distance since the last successful regeneration
2230DC;0:32:0.001::14:sc::::Fuel consumption since the last regeneration
2230DD;0:32:0.000002777778::29:sc::::Engine on time since the last regeneration
2230DE;0:16:0.1::29:c::::Engine operation time since the last successful regeneration
22FD84;0:16:0.0001525879::3:c::::Intake air temperature sensor voltage
=DA2DF1/18DAF12D///
220100;0:16:0.1:-3276.7:15:::::Steering wheel angle
224B00;0:16:0.01::16:::::Front left wheel speed
224B01;0:16:0.01::16:::::Front right wheel speed
224B02;0:16:0.01::16:::::Rear left wheel speed
224B03;0:16:0.01::16:::::Rear right wheel speed
224B07;0:8:0.1:-12.7:26:::::Longitudinal acceleration, brake module
224B0B;0:8:0.02:-2.54:18:::::Lateral acceleration
224B0E;0:8:::12:s::::Brake pressure
224B11;0:8:::::::52:Brake pedal state, brake module
224B15;0:8:::::::53:Brake lights
224C00;0:8::::::::Tire monitoring value 1, front left
224C01;0:8::::::::Tire monitoring value 1, front right
224C02;0:8::::::::Tire monitoring value 1, rear left
224C03;0:8::::::::Tire monitoring value 1, rear right
224C04;0:8::::::::Tire monitoring value 2, front left
224C05;0:8::::::::Tire monitoring value 2, front right
224C06;0:8::::::::Tire monitoring value 2, rear left
224C07;0:8::::::::Tire monitoring value 2, rear right
224C21;0:16:::6:::::Distance since tire calibration
224D0B;0:16::::::::Parking brake force right, raw
224D0C;0:16::::::::Parking brake force left, raw
224D11;0:8:::::::54:Parking brake state, brake module
224D13;0:16::::::::Brake disc temperature 1, raw;16:16::::::::Brake disc temperature 2, raw
224D14;0:16:::4:::::Highest brake disc temperature
224D16;0:24::::::::Parking brake manual applications, count
224D28;0:8:::::::55:Parking brake malfunction display
=DA98F1/18DAF198///
223006;0:8::-40:4:::::Thermal circuit temperature 1
223008;0:8::-40:4:::::Thermal circuit temperature 2
223009;0:8::-40:4:::::Thermal circuit temperature 3
22300A;0:8::-40:4:::::Thermal circuit temperature 4
22301B;0:8::-40:4:::::Battery coolant temperature, thermal module
223026;0:8::-40:4:::::Thermal circuit temperature 5
=DADAF1/18DAF1DA///
222003;0:16:0.01::16:c::::Vehicle speed
222005;0:16:0.01::3:c::::12V battery voltage
222006;0:24:::6:c::::Odometer
2220FE;0:16:0.1::3:cv::::High voltage battery voltage, vehicle controller;0:16:-0.25:500:2:v::::Battery current, DC
2221CC;0:16:0.25:-500:2:cv::::High voltage battery current, vehicle controller;0:16:-0.25:500:2:v::::DC battery current
2221CF;4:4::::c:::48:Inverter state
222218;0:16:0.1:-273:4:c::::Ambient air temperature
222B6D;4:4::::c:::49:Charge state
222B7A;4:4::::c:::50:Charge type
222B85;4:4:::25:c::1::Charge plug present
222B8A;0:16:0.5::3:c::::AC mains voltage
22300B;4:4::::c:::51:AC mains phases
22300D;0:16:0.1::2:c::::AC mains current
22300F;0:16:0.025::32:c::::AC charging power available
223042;0:16:0.5:-16383.75:2:cv::::High voltage battery current;0:16::::cv::::High voltage battery current, raw
223064;0:16:::17:c::::Motor speed
220115;0:8::::::::Maintenance mode
22011B;2:30:2::10:::::Time ready to drive at standstill, total
22011D;2:30:2::10:::::Time ready to drive, total
220129;0:16:0.01::3:::::Low voltage network voltage
22012B;0:16:0.01::3:::::Low voltage converter voltage setpoint
22012C;0:8:::::::57:Vehicle wake state
220189;0:16::::::::Refrigerant pressure, raw
22019F;0:16:0.1:-1024:20:::::Drivetrain torque
2201BA;0:8:::25:::1::Ready to drive
2201DE;0:16:0.03125:-1024:20:::::Motor torque limit
2201E8;0:8:::7:::1::Ignition
2201F0;0:16:0.01::16:::::Vehicle speed
2201F3;0:8:::25:::1::Brake pedal pressed
2201F5;0:16:0.1::1:::::Accelerator pedal position
22020D;0:8:::::::58:Gear selector
22026C;0:16:0.1:-2000:20:::::Motor torque, second reading
220291;0:8:-0.1::26:s::::Longitudinal acceleration
220296;0:8:::7:::1::Parking brake
220299;0:8:::::::59:Powertrain response
2202A1;0:16:0.1:-2000:20:::::Torque requested by the accelerator
2202A2;0:16::::::::Braking demand, raw
2202A3;0:16:0.1::20:s::::Motor torque
2202BD;0:16:0.004043641:-60:4:::::Outside temperature, fine
2202C6;0:8:::7:::1::Speed limiter
2202C8;0:8::::::::Power reserve, raw
2202D2;0:8:::7:::1::Hazard lights
22031E;0:8:::::::60:Driver seat belt
220324;0:8:::31:::::Usable energy at 100 % user state of charge
220338;5:2::-2:25:::::Cruise control regulating
22034C;0:8:::25:::1::Driver door open
22038E;0:16:0.1::9:::::Atmospheric pressure
220394;0:16:0.01::16:::::Vehicle speed, displayed
220432;0:32::-2147483648:10:::::Time in traction
220433;0:32:0.01::16:::::Average speed
221069;0:16:0.02::3:::::Alternator set point voltage
221070;0:24:::6:::::Total distance traveled in km
221101;0:8::-50:4:::::Water temperature
221102;0:8:2::16:::::Vehicle speed
221103;0:8:0.08::3:::::Battery voltage 12 v
221106;0:8::-50:4:::::Inlet air temperature
221110;0:8:0.5::1:::::Purge volume control valve
221111;0:8::-50:4:::::Fuel temperature
221112;0:8:0.5:::::::Exhaust gas recirculation VALVE CONTROL
221115;0:8:0.02::3:::::Evaporation system pressure
221117;0:8:0.3921569::1:::::Calculated load value
22111A;0:8:0.01::3:::::Downstream oxygen sensor voltage
22111F;0:8::-50:4:::::Oil temperature
221123;0:8:::1:::::Short term fuel trim
221125;0:8:::1:::::Long term fuel trim
221129;0:8:4.453125:105.5664:13:::::Atmospheric pressure
22112A;0:8:0.02::3:::::Manifold pressure
22112D;0:8:::15:s::::Advance reference
22112E;0:8:12.5::17:::::Idle speed correction
221135;0:8:0.5:-64::::::Inlet camshaft position
221138;0:8:0.390625::1:::::Inlet camshaft shifter contr0l duty cycle
22114E;0:8:0.4::1:::::Upstream O2 sensor heating duty cycle
221159;0:8:0.02::3:::::Downstream oxygen sensor heating voltage
22116D;0:8:::13:::::Ignition advance
221178;0:8:::1:::::Fan unit
22117B;0:8:0.5::1:::::Alternator drive ratio
22117F;0:8:::1:::::Fuel pump duty cycle
221198;0:8::::::::Air inlet flap absolute position
2211A2;0:8::::::::Static regeneration, in workshop
2211A3;0:8::::::::Regeneration command
221201;0:16:12.5::17:::::Engine speed
221208;0:16:0.001953125::22:::127::Injection duration
221209;0:16:0.01::36:::::Measured air flow
22120D;0:16:0.005::3:::::Pedal potentiometer track 1 voltage
22120E;0:16:0.005::3:::::Pedal potentiometer track 2 voltage
22120F;0:16:0.005::3:::::Voltage measured throttle track 1
221210;0:16:0.005::3:::::Voltage measured throttle track 2
221225;0:16:0.005::3:::::Upstream oxygen sensor voltage
22122F;0:16:0.09765625::1:::::Exhaust camshaft shifter sv control duty cycle
22124B;0:16:0.005::3:::::Throttle position sensor
221278;0:16:0.005::3:::::Oil pressure
22129A;0:16:0.00125::3:::::Turbine upstream temperature. sensor voltage
22129C;0:16:0.001::3:::::Fuel pump control signal
2212A8;0:16:0.1::15:::::Controlled coolant thermostat duty cycle
2212A9;0:16:12.5::17:::::Cooling pump, target speed
2212C1;0:16:10::6:::::Oil change history 1
2212C2;0:16:10::6:::::Oil change history 2
2212C3;0:16:10::6:::::Oil change history 3
221302;2:1::::::::Load signal;3:1::::::::Air conditioning signal;4:1::::::::Power steering signal;5:1::::::::P/n position switch;6:1::::::::Starting;7:1::::::::Motorized throttle
221304;0:1::::::::Computer + after ignition;3:1::::::::Heater fan switch
221305;1:1::::::::Idle air volume learning;2:1::::::::Programming throttle limits
221308;4:1::::::::Fuel pump relay
22130B;6:1::::::::Downstream oxygen sensor heating
22140E;0:8:::13:::::Manifold pressure
22140F;0:8:0.35::15:::::Throttle opening
222002;0:16:0.02::1:::::State of charge, vehicle controller
222023;0:16:::0:::::Sensor supply voltage
222027;0:8::::::::Clutch start of travel switch
222035;0:32:::16:::::Cruise control setting
222039;0:16:::0:::::Rv/lv button voltage
22203A;7:1::::::::Cruise control function
22203D;7:1::::::::Speed limiter function
222045;7:1::::::::Clutch end of travel switch
22204B;0:8::::::::Cruise control/speed limiter buttons
22204C;0:8::::::::Cruise control/speed limiter function
22204E;0:1::::::::Automatic gearbox in defect mode;1:1::::::::Vehicle speed consistency;2:1::::::::Sl inhibited by evc;3:1::::::::Change of vehicle speed unit;4:1::::::::Displayed vehicle speed info. absent;5:1::::::::Actual vehicle speed info. absent;6:1::::::::Displayed vehicle speed unavailable;7:1::::::::Actual vehicle speed info. unavailable
22204F;0:1::::::::Cc inhibited by evc;1:1::::::::Automatic gearbox in defect mode;2:1::::::::Sharp decel. without brake depressed;3:1::::::::Deceleration without brake depressed;4:1::::::::Brake information absent;5:1::::::::Brake information unavailable
222079;3:1::::::::Cruise control/speed limiter deactivation;4:1::::::::Cruise control;5:1::::::::Traction control/anti-yaw control;6:1::::::::Engage reverse gear
22207A;0:16:0.05::10:::::Duration of resume button press
22207D;0:16:0.05::10:::::Duration of suspend button press
22207E;0:8::::::::Number of abnormal cc/sl transitions
2220B4;7:1::::::::Dcdc status
2220B5;0:16::-32767:2:::::Dcdc input, current
2220B6;0:16:0.1::3:::::Traction battery voltage by peb/inverter
2220BE;0:16:0.02::1:::::State of charge battery
2220DE;0:16:0.1:-273:4:::::Bcb air temperature
2220FD;0:16:0.1::3:::::Traction battery voltage measured by dcdc
222170;4:1::::::::Change of vehicle speed unit;5:1::::::::Auto emergency braking system request;7:1::::::::Stop warning light
222174;7:1::::::::Adaptive cruise control torque request
222175;0:8::::::::Adaptive cruise control frame reception status
222177;0:8::::::::Adaptative cruise control brake request
2221C9;7:1::::::::Traction battery relay
2221CD;0:16:::1:::::State of charge battery
2221D0;0:8::-40:4:::::#dcdc temperature
2221D7;0:8::-40:4:::::Traction battery max temperature
2221D8;0:8::-40:4:::::Traction battery min. temperature
2221DA;0:16:0.25::2:s::::Current measured by main inverter
2221DB;0:8::-40:4:::::Peb input water temperature
22220D;0:8::::::::Traction battery interlock
22221D;0:8::::::::Inverter state
22221F;0:16:0.05::32:::::Maximum power authorized in charge mode
222221;7:1::::::::Braking information defect mode
222222;7:1::::::::Clutch contact multiplex signal
222225;7:1::::::::Vehicle speed multiplexed information
22222B;0:8::::::::Manual or assisted parking brake
22222C;7:1::::::::Clutch start of travel wiring switch
22222E;7:1::::::::Manual gearbox lever in neutral
22226E;0:8::::::::#deconnection failure counter
2222AA;40:24::::::::Starter wear counter
222441;0:16:0.1:-40:4:::::Temperature. downstream of particle filter
222442;0:16:0.1:-40:4:::::Temperature. upstream of particle filter
22251F;7:1::::::::First start
222542;0:16:0.0001:-3.2768:12:s::::Particle filter pressure diff
222893;0:8:::12:::::Brake booster pressure
2228E1;0:8:3.225806::1:::::Alternator load
222930;0:8::::::::Stop and start function
222953;7:1::::::::Stop and start function
2229A9;0:8::::::::Park/neutral position
2229FA;0:8:0.3921569::1:::::Dcdc load
222A7A;0:8::::::::Active emergency braking
222A7C;0:16:0.01::3:::::Battery voltage 12 v
222A87;0:16:0.01::3:::::Dcdc set point voltage
222A92;0:8::::::::Cruise control/speed limiter buttons
222ABA;0:8::::::::Maintenance mode
222AC8;0:8::::::::Cruise control/speed limiter deactivation
222ADC;7:1::::::::High volatge locked out by clip
222AFF;7:1::::::::Automatic park function
222B3C;0:8:0.0001::34:s::::Low position of the left primary fork
222B3D;0:8:0.0001::34:s::::Low position of the right primary fork
222B3E;0:8:0.0001::34:s::::Low position of the left primary actuator
222B3F;0:8:0.0001::34:s::::Low position of the right primary actuator
222B41;0:8:0.0001::34:s::::Left position of the secondary fork
222B42;0:8:0.0001::34:s::::Right position of the secondary fork
222B43;0:8:0.0001::34:s::::Secondary actuator left position
222B44;0:8:0.0001::34:s::::Secondary actuator right position
222B45;0:8:0.0001::34:s::::Offset memorized on the selection
222B46;0:8:0.0001::34:s::::High selection threshold
222B5B;0:8::::::::Pump speed
222B70;0:8:0.1::11:s::::Primary claw position set point
222B71;0:8:0.1::11:s::::Secondary claw position set point
222B72;7:1::::::::Selector position set point
222B75;0:8::::::::Heater water pump
222B79;0:16:::30:::::Climate control power consumed
222C2C;7:1::::::::Kick down
222C50;0:8::::::::Steering wheel commands sent to adaptive cruise control ECU
222C51;0:8::::::::Adaptive cruise control status reception by sl button
223006;0:16:0.05::32:::::Charging station, maximum limited power
22300E;0:16:0.015625::32:::::Power consumed by charger
22301A;0:8::::::::Vehicle status recognition
22302A;0:8:0.0001::34:s::::Selector position
22302B;0:8:0.0001::34:s::::Primary claw lower position
22302C;0:8:0.0001::34:s::::Primary claw upper position
22302D;0:8:0.0001::34:s::::Secondary claw position
22303D;0:16:100::33:::::Insulation resistance value
223045;0:8::-40:4:::::Hvb coolant temperature
22304C;0:8::-40:4:::::Charge inlet temperature 1, AC
223050;0:8:::25:::1::Charging
223055;7:1::::::::Peb fusebox interlock
223056;0:8:::::::61:Charge state
223058;0:8:::25:::1::Charge flap open
22305A;0:8:::::::56:Charge plug;7:1::::::::Traction battery interlock
22305B;0:8::::::::Fast charge finished, raw
22305F;0:16:::31:::::Energy charged since last reset
223066;0:16:0.1::20:s::::Torque requested by the driver
22306C;0:8::-40:4:::::Inverter water temperature
223073;0:8::::::::Battery coolant heating, raw
223083;0:8:::25:::1::Charge plug inserted
223086;144:16:::21:::::Traction battery charging duration
223088;0:8:0.5::1:v::::Pilot control cyclical ratio;0:8:::25:v::1::Fast charging
223089;0:8:0.25::3:s::::Pilot controle voltage
22308C;7:1::::::::Circuit, current above threshold
22308D;0:8::::::::Oil pump return
223095;7:1::::::::Can-adas communication
22309B;0:8:::25:::1::Drive or reverse engaged
2230A2;0:8:::::::62:Charge progress
2230AF;0:32:::30:::::Traction power limit
2230B1;0:32:::30:s::::Motor mechanical power
2230B2;0:16:0.02::4:::::Exhaust temperature
2230B3;0:16::::::::Flow of gas inside the particle filter
2230B7;0:16:0.24::30:::::Thermal circuit power
2230BC;0:16:0.0001:::::::Gear lever position
2230CF;0:16::::::::Fast charges started, count
2230D0;0:16::::::::Fast charges completed, count
2230D3;0:16::::::::Charges longer than five minutes, count
2230DC;0:16:::17:s::::Motor speed
2230E2;0:32:0.0390625:83886080::s::::Particle filter pressure offset
22310D;7:1::::::::Charging test authorization
22314C;0:8::::::::Insulation resistance threshold
22314D;1:1::::::::Air-conditioning compressor interlock;2:1::::::::Heating resistor interlock;4:1::::::::Traction battery interlock->peb/inverter;5:1::::::::Traction battery access flap interlock;6:1::::::::Interlocks traction battery charge;7:1::::::::Auxiliary electric motor interlock;9:1::::::::Electric motor interlocks;10:1::::::::High voltage thermal accessory interlock;11:1::::::::Interlock safety lockout plug;13:1::::::::Charge circuit charger external interlock, DC;15:1::::::::Traction battery interlock
22314E;0:16::::::::Peb fusebox interlock
22314F;0:8:250::30:::::Heating resistor power consumed
223153;0:16::::::::Fault type
223186;0:8:::1:::100::Vehicle-to-load discharge limit
2231B3;0:16:10::30:::::Climate compressor power
2231CE;0:16::::::::Cabin heating power, raw
2231D5;0:32::::::::Cabin heating energy, raw
2231D8;0:16::::::::Ready-to-drive starts, count
223226;0:16:0.5::2:s::::Current measured by auxiliary inverter
22325D;0:8:0.0001::34:s::::Position 14 gearbox actuator;8:8:0.0001::34:s::::Position 13 gearbox actuator;16:8:0.0001::34:s::::Position 12 gearbox actuator;24:8:0.0001::34:s::::Position 11 gearbox actuator;32:8:0.0001::34:s::::Position 10 gearbox actuator;40:8:0.0001::34:s::::Position 9 gearbox actuator;48:8:0.0001::34:s::::Position 8 gearbox actuator;56:8:0.0001::34:s::::Position 7 gearbox actuator;64:8:0.0001::34:s::::Position 6 gearbox actuator;72:8:0.0001::34:s::::Position 5 gearbox actuator;80:8:0.0001::34:s::::Position 4 gearbox actuator;88:8:0.0001::34:s::::Position 3 gearbox actuator;96:8:0.0001::34:s::::Position 2 gearbox actuator;104:8:0.0001::34:s::::Position 1 gearbox actuator
225015;0:8::::::::Charge plug unlocked, raw
22501E;0:8::-40:4:::::Charge inlet temperature 2, AC
22501F;0:8::-40:4:::::Charge inlet temperature 3, AC
225023;0:16:0.1:-2000:2:::::Fast charge station current
225025;0:8::-40:4:::::Charge inlet temperature 1, DC
225026;0:8::-40:4:::::Charge inlet temperature 2, DC
225027;0:8::-40:4:::::Charge inlet temperature 3, DC
225028;0:16:::2:::::Fast charge current limit
225029;0:16:0.05::32:::::Fast charge power limit
22502C;0:16:0.05::32:::::Charging power supplied to the car
22502D;0:16:0.05::32:::::Power available for the charge
22502E;0:8:::1:::100::Charge limit
229002;0:16:0.01::1:::::State of charge
22E187;0:16:0.01::1:::::Charging pilot duty cycle
22F0D0;0:24:::6:::::Distance when fault first occurred
22F0D1;0:8::::::::No. of cycles since fault disappeared
22F1A0;0:8::::::::Fault finding version
22F40C;0:16:0.25::17:::::Engine speed
22F446;0:8::-40:4:::::Outside temperature
22F4A6;0:32:0.1::6:::::Odometer
=DADBF1/18DAF1DA///
229002;0:16:0.01::1:v::::Battery state of charge, DC;0:16:0.01::1:v::100::State of charge
229003;0:16:0.01::1:::::Battery state of health, DC
2291C8;0:24:0.001::31:::::Battery capacity, DC
=DADBF1/18DAF1DB///
229001;0:16:0.01:-3:1:cv::::Traction battery SOC;0:16:0.01::1:cv::::State of charge, battery controller
229002;0:16:0.01::1:cv::100::State of charge;0:16:0.01::1:cv::::Battery state of charge, DC
229003;0:16:0.01::1:c::::State of health
229005;0:16:0.1::3:cv::::High voltage battery voltage;0:16:0.01::3:v::::Open circuit voltage
229006;0:32:0.0009765625::3:cv::1000::Sum of cell voltages;0:32:0.000014361213::3:sv::::Average voltage of cells
229007;0:16:0.000976563::3:c::::Highest cell voltage level
229008;0:8::1::c::::Cell with the highest voltage
229009;0:16:0.000976563::3:c::::Lowest cell voltage level
22900A;0:8::1::c::::Cell with the lowest voltage
229011;0:16:0.000976563::3:c::::Computer power supply
229012;0:16:0.0625:-40:4:c::::High voltage battery average temperature
229013;0:16:0.0625:-40:4:c::::Traction battery min. temperature
229014;0:16:0.0625:-40:4:c::::Traction battery max temperature
229018;0:16:0.01::32:c::::Maximum charge power
229021;0:16:0.000976563::3:cv::::Battery cell voltage no. 1;0:16:0.0009765625::3:cv::::Cell 1 voltage
229022;0:16:0.000976563::3:cv::::Battery cell voltage no. 2;0:16:0.0009765625::3:cv::::Cell 2 voltage
229023;0:16:0.000976563::3:cv::::Battery cell voltage no. 3;0:16:0.0009765625::3:cv::::Cell 3 voltage
229024;0:16:0.000976563::3:cv::::Battery cell voltage no. 4;0:16:0.0009765625::3:cv::::Cell 4 voltage
229025;0:16:0.000976563::3:cv::::Battery cell voltage no. 5;0:16:0.0009765625::3:cv::::Cell 5 voltage
229026;0:16:0.000976563::3:cv::::Battery cell voltage no. 6;0:16:0.0009765625::3:cv::::Cell 6 voltage
229027;0:16:0.000976563::3:cv::::Battery cell voltage no. 7;0:16:0.0009765625::3:cv::::Cell 7 voltage
229028;0:16:0.000976563::3:cv::::Battery cell voltage no. 8;0:16:0.0009765625::3:cv::::Cell 8 voltage
229029;0:16:0.000976563::3:cv::::Battery cell voltage no. 9;0:16:0.0009765625::3:cv::::Cell 9 voltage
22902A;0:16:0.000976563::3:cv::::Battery cell voltage no. 10;0:16:0.0009765625::3:cv::::Cell 10 voltage
22902B;0:16:0.000976563::3:cv::::Battery cell voltage no. 11;0:16:0.0009765625::3:cv::::Cell 11 voltage
22902C;0:16:0.000976563::3:cv::::Battery cell voltage no. 12;0:16:0.0009765625::3:cv::::Cell 12 voltage
22902D;0:16:0.000976563::3:cv::::Battery cell voltage no. 13;0:16:0.0009765625::3:cv::::Cell 13 voltage
22902E;0:16:0.000976563::3:cv::::Battery cell voltage no. 14;0:16:0.0009765625::3:cv::::Cell 14 voltage
22902F;0:16:0.000976563::3:cv::::Battery cell voltage no. 15;0:16:0.0009765625::3:cv::::Cell 15 voltage
229030;0:16:0.000976563::3:cv::::Battery cell voltage no. 16;0:16:0.0009765625::3:cv::::Cell 16 voltage
229031;0:16:0.000976563::3:cv::::Battery cell voltage no. 17;0:16:0.0009765625::3:cv::::Cell 17 voltage
229032;0:16:0.000976563::3:cv::::Battery cell voltage no. 18;0:16:0.0009765625::3:cv::::Cell 18 voltage
229033;0:16:0.000976563::3:cv::::Battery cell voltage no. 19;0:16:0.0009765625::3:cv::::Cell 19 voltage
229034;0:16:0.000976563::3:cv::::Battery cell voltage no. 20;0:16:0.0009765625::3:cv::::Cell 20 voltage
229035;0:16:0.000976563::3:cv::::Battery cell voltage no. 21;0:16:0.0009765625::3:cv::::Cell 21 voltage
229036;0:16:0.000976563::3:cv::::Battery cell voltage no. 22;0:16:0.0009765625::3:cv::::Cell 22 voltage
229037;0:16:0.000976563::3:cv::::Battery cell voltage no. 23;0:16:0.0009765625::3:cv::::Cell 23 voltage
229038;0:16:0.000976563::3:cv::::Battery cell voltage no. 24;0:16:0.0009765625::3:cv::::Cell 24 voltage
229039;0:16:0.000976563::3:cv::::Battery cell voltage no. 25;0:16:0.0009765625::3:cv::::Cell 25 voltage
22903A;0:16:0.000976563::3:cv::::Battery cell voltage no. 26;0:16:0.0009765625::3:cv::::Cell 26 voltage
22903B;0:16:0.000976563::3:cv::::Battery cell voltage no. 27;0:16:0.0009765625::3:cv::::Cell 27 voltage
22903C;0:16:0.000976563::3:cv::::Battery cell voltage no. 28;0:16:0.0009765625::3:cv::::Cell 28 voltage
22903D;0:16:0.000976563::3:cv::::Battery cell voltage no. 29;0:16:0.0009765625::3:cv::::Cell 29 voltage
22903E;0:16:0.000976563::3:cv::::Battery cell voltage no. 30;0:16:0.0009765625::3:cv::::Cell 30 voltage
22903F;0:16:0.000976563::3:cv::::Battery cell voltage no. 31;0:16:0.0009765625::3:cv::::Cell 31 voltage
229041;0:16:0.000976563::3:cv::::Battery cell voltage no. 32;0:16:0.0009765625::3:cv::::Cell 32 voltage
229042;0:16:0.000976563::3:cv::::Battery cell voltage no. 33;0:16:0.0009765625::3:cv::::Cell 33 voltage
229043;0:16:0.000976563::3:cv::::Battery cell voltage no. 34;0:16:0.0009765625::3:cv::::Cell 34 voltage
229044;0:16:0.000976563::3:cv::::Battery cell voltage no. 35;0:16:0.0009765625::3:cv::::Cell 35 voltage
229045;0:16:0.000976563::3:cv::::Battery cell voltage no. 36;0:16:0.0009765625::3:cv::::Cell 36 voltage
229046;0:16:0.000976563::3:cv::::Battery cell voltage no. 37;0:16:0.0009765625::3:cv::::Cell 37 voltage
229047;0:16:0.000976563::3:cv::::Battery cell voltage no. 38;0:16:0.0009765625::3:cv::::Cell 38 voltage
229048;0:16:0.000976563::3:cv::::Battery cell voltage no. 39;0:16:0.0009765625::3:cv::::Cell 39 voltage
229049;0:16:0.000976563::3:cv::::Battery cell voltage no. 40;0:16:0.0009765625::3:cv::::Cell 40 voltage
22904A;0:16:0.000976563::3:cv::::Battery cell voltage no. 41;0:16:0.0009765625::3:cv::::Cell 41 voltage
22904B;0:16:0.000976563::3:cv::::Battery cell voltage no. 42;0:16:0.0009765625::3:cv::::Cell 42 voltage
22904C;0:16:0.000976563::3:cv::::Battery cell voltage no. 43;0:16:0.0009765625::3:cv::::Cell 43 voltage
22904D;0:16:0.000976563::3:cv::::Battery cell voltage no. 44;0:16:0.0009765625::3:cv::::Cell 44 voltage
22904E;0:16:0.000976563::3:cv::::Battery cell voltage no. 45;0:16:0.0009765625::3:cv::::Cell 45 voltage
22904F;0:16:0.000976563::3:cv::::Battery cell voltage no. 46;0:16:0.0009765625::3:cv::::Cell 46 voltage
229050;0:16:0.000976563::3:cv::::Battery cell voltage no. 47;0:16:0.0009765625::3:cv::::Cell 47 voltage
229051;0:16:0.000976563::3:cv::::Battery cell voltage no. 48;0:16:0.0009765625::3:cv::::Cell 48 voltage
229052;0:16:0.000976563::3:cv::::Battery cell voltage no. 49;0:16:0.0009765625::3:cv::::Cell 49 voltage
229053;0:16:0.000976563::3:cv::::Battery cell voltage no. 50;0:16:0.0009765625::3:cv::::Cell 50 voltage
229054;0:16:0.000976563::3:cv::::Battery cell voltage no. 51;0:16:0.0009765625::3:cv::::Cell 51 voltage
229055;0:16:0.000976563::3:cv::::Battery cell voltage no. 52;0:16:0.0009765625::3:cv::::Cell 52 voltage
229056;0:16:0.000976563::3:cv::::Battery cell voltage no. 53;0:16:0.0009765625::3:cv::::Cell 53 voltage
229057;0:16:0.000976563::3:cv::::Battery cell voltage no. 54;0:16:0.0009765625::3:cv::::Cell 54 voltage
229058;0:16:0.000976563::3:cv::::Battery cell voltage no. 55;0:16:0.0009765625::3:cv::::Cell 55 voltage
229059;0:16:0.000976563::3:cv::::Battery cell voltage no. 56;0:16:0.0009765625::3:cv::::Cell 56 voltage
22905A;0:16:0.000976563::3:cv::::Battery cell voltage no. 57;0:16:0.0009765625::3:cv::::Cell 57 voltage
22905B;0:16:0.000976563::3:cv::::Battery cell voltage no. 58;0:16:0.0009765625::3:cv::::Cell 58 voltage
22905C;0:16:0.000976563::3:cv::::Battery cell voltage no. 59;0:16:0.0009765625::3:cv::::Cell 59 voltage
22905D;0:16:0.000976563::3:cv::::Battery cell voltage no. 60;0:16:0.0009765625::3:cv::::Cell 60 voltage
22905E;0:16:0.000976563::3:cv::::Battery cell voltage no. 61;0:16:0.0009765625::3:cv::::Cell 61 voltage
22905F;0:16:0.000976563::3:cv::::Battery cell voltage no. 62;0:16:0.0009765625::3:cv::::Cell 62 voltage
229061;0:16:0.000976563::3:cv::::Battery cell voltage no. 63;0:16:0.0009765625::3:cv::::Cell 63 voltage
229062;0:16:0.000976563::3:cv::::Battery cell voltage no. 64;0:16:0.0009765625::3:cv::::Cell 64 voltage
229063;0:16:0.000976563::3:cv::::Battery cell voltage no. 65;0:16:0.0009765625::3:cv::::Cell 65 voltage
229064;0:16:0.000976563::3:cv::::Battery cell voltage no. 66;0:16:0.0009765625::3:cv::::Cell 66 voltage
229065;0:16:0.000976563::3:cv::::Battery cell voltage no. 67;0:16:0.0009765625::3:cv::::Cell 67 voltage
229066;0:16:0.000976563::3:cv::::Battery cell voltage no. 68;0:16:0.0009765625::3:cv::::Cell 68 voltage
229067;0:16:0.000976563::3:cv::::Battery cell voltage no. 69;0:16:0.0009765625::3:cv::::Cell 69 voltage
229068;0:16:0.000976563::3:cv::::Battery cell voltage no. 70;0:16:0.0009765625::3:cv::::Cell 70 voltage
229069;0:16:0.000976563::3:cv::::Battery cell voltage no. 71;0:16:0.0009765625::3:cv::::Cell 71 voltage
22906A;0:16:0.000976563::3:cv::::Battery cell voltage no. 72;0:16:0.0009765625::3:cv::::Cell 72 voltage
22906B;0:16:0.000976563::3:cv::::Battery cell voltage no. 73;0:16:0.0009765625::3:cv::::Cell 73 voltage
22906C;0:16:0.000976563::3:cv::::Battery cell voltage no. 74;0:16:0.0009765625::3:cv::::Cell 74 voltage
22906D;0:16:0.000976563::3:cv::::Battery cell voltage no. 75;0:16:0.0009765625::3:cv::::Cell 75 voltage
22906E;0:16:0.000976563::3:cv::::Battery cell voltage no. 76;0:16:0.0009765625::3:cv::::Cell 76 voltage
22906F;0:16:0.000976563::3:cv::::Battery cell voltage no. 77;0:16:0.0009765625::3:cv::::Cell 77 voltage
229070;0:16:0.000976563::3:cv::::Battery cell voltage no. 78;0:16:0.0009765625::3:cv::::Cell 78 voltage
229071;0:16:0.000976563::3:cv::::Battery cell voltage no. 79;0:16:0.0009765625::3:cv::::Cell 79 voltage
229072;0:16:0.000976563::3:cv::::Battery cell voltage no. 80;0:16:0.0009765625::3:cv::::Cell 80 voltage
229073;0:16:0.000976563::3:cv::::Battery cell voltage no. 81;0:16:0.0009765625::3:cv::::Cell 81 voltage
229074;0:16:0.000976563::3:cv::::Battery cell voltage no. 82;0:16:0.0009765625::3:cv::::Cell 82 voltage
229075;0:16:0.000976563::3:cv::::Battery cell voltage no. 83;0:16:0.0009765625::3:cv::::Cell 83 voltage
229076;0:16:0.000976563::3:cv::::Battery cell voltage no. 84;0:16:0.0009765625::3:cv::::Cell 84 voltage
229077;0:16:0.000976563::3:cv::::Battery cell voltage no. 85;0:16:0.0009765625::3:cv::::Cell 85 voltage
229078;0:16:0.000976563::3:cv::::Battery cell voltage no. 86;0:16:0.0009765625::3:cv::::Cell 86 voltage
229079;0:16:0.000976563::3:cv::::Battery cell voltage no. 87;0:16:0.0009765625::3:cv::::Cell 87 voltage
22907A;0:16:0.000976563::3:cv::::Battery cell voltage no. 88;0:16:0.0009765625::3:cv::::Cell 88 voltage
22907B;0:16:0.000976563::3:cv::::Battery cell voltage no. 89;0:16:0.0009765625::3:cv::::Cell 89 voltage
22907C;0:16:0.000976563::3:cv::::Battery cell voltage no. 90;0:16:0.0009765625::3:cv::::Cell 90 voltage
22907D;0:16:0.000976563::3:cv::::Battery cell voltage no. 91;0:16:0.0009765625::3:cv::::Cell 91 voltage
22907E;0:16:0.000976563::3:cv::::Battery cell voltage no. 92;0:16:0.0009765625::3:cv::::Cell 92 voltage
22907F;0:16:0.0009765625::3:cv::::Cell 93 voltage;0:16:0.000976563::3:v::::Battery cell voltage no. 93
229081;0:16:0.0009765625::3:cv::::Cell 94 voltage;0:16:0.000976563::3:v::::Battery cell voltage no. 94
229082;0:16:0.0009765625::3:cv::::Cell 95 voltage;0:16:0.000976563::3:v::::Battery cell voltage no. 95
229083;0:16:0.0009765625::3:cv::::Cell 96 voltage;0:16:0.000976563::3:v::::Battery cell voltage no. 96
229129;20:1::::c::::Secondary battery management system no. 12;21:1::::c::::Secondary battery management system no. 11;22:1::::c::::Secondary battery management system no. 10;23:1::::c::::Secondary battery management system no. 9;24:1::::c::::Secondary battery management system no. 8;25:1::::c::::Secondary battery management system no. 7;26:1::::c::::Secondary battery management system no. 6;27:1::::c::::Secondary battery management system no. 5;28:1::::c::::Secondary battery management system no. 4;29:1::::c::::Secondary battery management system no. 3;30:1::::c::::Secondary battery management system no. 2;31:1::::c::::Secondary battery management system no. 1
22912F;20:1::::c::::Temperature sensor module number 12;21:1::::c::::Temperature sensor module number 11;22:1::::c::::Temperature sensor module number 10;23:1::::c::::Temperature sensor module number 9;24:1::::c::::Temperature sensor module number 8;25:1::::c::::Temperature sensor module number 7;26:1::::c::::Temperature sensor module number 6;27:1::::c::::Temperature sensor module number 5;28:1::::c::::Temperature sensor module number 4;29:1::::c::::Temperature sensor module number 3;30:1::::c::::Temperature sensor module number 2;31:1::::c::::Temperature sensor module number 1
229131;0:16:0.0625:-40:4:c::::Module temperature number 1
229132;0:16:0.0625:-40:4:c::::Module temperature number 2
229133;0:16:0.0625:-40:4:c::::Module temperature number 3
229134;0:16:0.0625:-40:4:c::::Module temperature number 4
229135;0:16:0.0625:-40:4:c::::Module temperature number 5
229136;0:16:0.0625:-40:4:c::::Module temperature number 6
229137;0:16:0.0625:-40:4:c::::Module temperature number 7
229138;0:16:0.0625:-40:4:c::::Module temperature number 8
229139;0:16:0.0625:-40:4:c::::Module temperature number 9
22913A;0:16:0.0625:-40:4:c::::Module temperature number 10
22913B;0:16:0.0625:-40:4:c::::Module temperature number 11
22913C;0:16:0.0625:-40:4:c::::Module temperature number 12
2291C8;0:24:0.001::31:c::::High voltage battery available energy
2291CC;20:1::::c::::Bus bar no. 12;21:1::::c::::Bus bar no. 11;22:1::::c::::Bus bar no. 10;23:1::::c::::Bus bar no. 9;24:1::::c::::Bus bar no. 8;25:1::::c::::Bus bar no. 7;26:1::::c::::Bus bar no. 6;27:1::::c::::Bus bar no. 5;28:1::::c::::Bus bar no. 4;29:1::::c::::Bus bar no. 3;30:1::::c::::Bus bar no. 2;31:1::::c::::Bus bar no. 1
2291CD;0:16:0.0625:-40:4:c::::Traction battery input water temperature
2291CF;0:32:0.03125:67108864:6:sc::::Traction battery total mileage
2291F6;0:8::::c::::Traction battery service plug interlock
2291F7;0:8::::c::::Traction battery interlock
229210;0:16::::c::::Complete charge cycles
229216;0:1::::c::::Traction battery overheating;1:1::::c::::Cells overvoltage;2:1::::c::::Traction battery overcurrent;3:1::::c::::Cells undervoltage
229221;0:16:0.000976563::3:sc::::Bus bar voltage no. 1
229222;0:16:0.000976563::3:sc::::Bus bar voltage no. 2
229223;0:16:0.000976563::3:sc::::Bus bar voltage no. 3
229224;0:16:0.000976563::3:sc::::Bus bar voltage no. 4
229225;0:16:0.000976563::3:sc::::Bus bar voltage no. 5
229226;0:16:0.000976563::3:sc::::Bus bar voltage no. 6
229227;0:16:0.000976563::3:sc::::Bus bar voltage no. 7
229228;0:16:0.000976563::3:sc::::Bus bar voltage no. 8
229242;0:8::::c::::Module with, minimum temperature
229243;0:32:0.001::31:c::::Energy charged, total
229245;0:32:0.001::31:cv::::Energy discharged, total;0:32:0.001::31:sv::::Cumulative energy when discharging
229247;0:32:0.001::31:c::::Energy regenerated, total
229256;160:1::::c::::CELL, number 96;161:1::::c::::CELL, number 95;162:1::::c::::CELL, number 94;163:1::::c::::CELL, number 93;164:1::::c::::CELL, number 92;165:1::::c::::CELL, number 91;166:1::::c::::CELL, number 90;167:1::::c::::CELL, number 89;168:1::::c::::CELL, number 88;169:1::::c::::CELL, number 87;170:1::::c::::CELL, number 86;171:1::::c::::CELL, number 85;172:1::::c::::CELL, number 84;173:1::::c::::CELL, number 83;174:1::::c::::CELL, number 82;175:1::::c::::CELL, number 81;176:1::::c::::CELL, number 80;177:1::::c::::CELL, number 78;179:1::::c::::CELL, number 77;180:1::::c::::CELL, number 76;181:1::::c::::CELL, number 75;182:1::::c::::CELL, number 74;183:1::::c::::CELL, number 73;184:1::::c::::CELL, number 72;185:1::::c::::CELL, number 71;186:1::::c::::CELL, number 70;187:1::::c::::CELL, number 69;188:1::::c::::CELL, number 68;189:1::::c::::CELL, number 67;190:1::::c::::CELL, number 66;191:1::::c::::CELL, number 65;192:1::::c::::CELL, number 64;193:1::::c::::CELL, number 63;194:1::::c::::CELL, number 62;195:1::::c::::CELL, number 61;196:1::::c::::CELL, number 60;197:1::::c::::CELL, number 59;198:1::::c::::CELL, number 58;199:1::::c::::CELL, number 57;200:1::::c::::CELL, number 56;201:1::::c::::CELL, number 55;202:1::::c::::CELL, number 54;203:1::::c::::CELL, number 53;204:1::::c::::CELL, number 52;205:1::::c::::CELL, number 51;206:1::::c::::CELL, number 50;207:1::::c::::CELL, number 49;208:1::::c::::CELL, number 48;209:1::::c::::CELL, number 47;210:1::::c::::CELL, number 46;211:1::::c::::CELL, number 45;212:1::::c::::CELL, number 44;213:1::::c::::CELL, number 43;214:1::::c::::CELL, number 42;215:1::::c::::CELL, number 41;216:1::::c::::CELL, number 40;217:1::::c::::CELL, number 39;218:1::::c::::CELL, number 38;219:1::::c::::CELL, number 37;220:1::::c::::CELL, number 36;221:1::::c::::CELL, number 35;222:1::::c::::CELL, number 34;223:1::::c::::CELL, number 33;224:1::::c::::CELL, number 32;225:1::::c::::CELL, number 31;226:1::::c::::CELL, number 30;227:1::::c::::CELL, number 29;228:1::::c::::CELL, number 28;229:1::::c::::CELL, number 27;230:1::::c::::CELL, number 26;231:1::::c::::CELL, number 25;232:1::::c::::CELL, number 24;233:1::::c::::CELL, number 23;234:1::::c::::CELL, number 22;235:1::::c::::CELL, number 21;236:1::::c::::CELL, number 20;237:1::::c::::CELL, number 19;238:1::::c::::CELL, number 18;239:1::::c::::CELL, number 17;240:1::::c::::CELL, number 16;241:1::::c::::CELL, number 15;242:1::::c::::CELL, number 14;243:1::::c::::CELL, number 13;244:1::::c::::CELL, number 12;245:1::::c::::CELL, number 11;246:1::::c::::CELL, number 10;247:1::::c::::CELL, number 9;248:1::::c::::CELL, number 8;249:1::::c::::CELL, number 7;250:1::::c::::CELL, number 6;251:1::::c::::CELL, number 5;252:1::::c::::CELL, number 4;253:1::::c::::CELL, number 3;254:1::::c::::CELL, number 2;255:1::::c::::CELL, number 1
22925D;0:16:-0.03125:1020:2:c::::High voltage battery current
229261;0:24:::21:c::::Absolute time since first ignition
22927A;160:1::::c::::State of health cell 96;161:1::::c::::State of health cell 95;162:1::::c::::State of health cell 94;163:1::::c::::State of health cell 93;164:1::::c::::State of health cell 92;165:1::::c::::State of health cell 91;166:1::::c::::State of health cell 90;167:1::::c::::State of health cell 89;168:1::::c::::State of health cell 88;169:1::::c::::State of health cell 87;170:1::::c::::State of health cell 86;171:1::::c::::State of health cell 85;172:1::::c::::State of health cell 84;173:1::::c::::State of health cell 83;174:1::::c::::State of health cell 82;175:1::::c::::State of health cell 81;176:1::::c::::State of health cell 80;177:1::::c::::State of health cell 79;178:1::::c::::State of health cell 78;179:1::::c::::State of health cell 77;180:1::::c::::State of health cell 76;181:1::::c::::State of health cell 75;182:1::::c::::State of health cell 74;183:1::::c::::State of health cell 73;184:1::::c::::State of health cell 72;185:1::::c::::State of health cell 71;186:1::::c::::State of health cell 70;187:1::::c::::State of health cell 69;188:1::::c::::State of health cell 68;189:1::::c::::State of health cell 67;190:1::::c::::State of health cell 66;191:1::::c::::State of health cell 65;192:1::::c::::State of health cell 64;193:1::::c::::State of health cell 63;194:1::::c::::State of health cell 62;195:1::::c::::State of health cell 61;196:1::::c::::State of health cell 60;197:1::::c::::State of health cell 59;198:1::::c::::State of health cell 58;199:1::::c::::State of health cell 57;200:1::::c::::State of health cell 56;201:1::::c::::State of health cell 55;202:1::::c::::State of health cell 54;203:1::::c::::State of health cell 53;204:1::::c::::State of health cell 52;205:1::::c::::State of health cell 51;206:1::::c::::State of health cell 50;207:1::::c::::State of health cell 49;208:1::::c::::State of health cell 48;209:1::::c::::State of health cell 47;210:1::::c::::State of health cell 46;211:1::::c::::State of health cell 45;212:1::::c::::State of health cell 44;213:1::::c::::State of health cell 43;214:1::::c::::State of health cell 42;215:1::::c::::State of health cell 41;216:1::::c::::State of health cell 40;217:1::::c::::State of health cell 39;218:1::::c::::State of health cell 38;219:1::::c::::State of health cell 37;220:1::::c::::State of health cell 36;221:1::::c::::State of health cell 35;222:1::::c::::State of health cell 34;223:1::::c::::State of health cell 33;224:1::::c::::State of health cell 32;225:1::::c::::State of health cell 31;226:1::::c::::State of health cell 30;227:1::::c::::State of health cell 29;228:1::::c::::State of health cell 28;229:1::::c::::State of health cell 27;230:1::::c::::State of health cell 26;231:1::::c::::State of health cell 25;232:1::::c::::State of health cell 24;233:1::::c::::State of health cell 23;234:1::::c::::State of health cell 22;235:1::::c::::State of health cell 21;236:1::::c::::State of health cell 20;237:1::::c::::State of health cell 19;238:1::::c::::State of health cell 18;239:1::::c::::State of health cell 17;240:1::::c::::State of health cell 16;241:1::::c::::State of health cell 15;242:1::::c::::State of health cell 14;243:1::::c::::State of health cell 13;244:1::::c::::State of health cell 12;245:1::::c::::State of health cell 11;246:1::::c::::State of health cell 10;247:1::::c::::State of health cell 9;248:1::::c::::State of health cell 8;249:1::::c::::State of health cell 7;250:1::::c::::State of health cell 6;251:1::::c::::State of health cell 5;252:1::::c::::State of health cell 4;253:1::::c::::State of health cell 3;254:1::::c::::State of health cell 2;255:1::::c::::State of health cell 1
229284;0:32:-0.001::2:scv::::Traction battery, current;0:32:0.001::2:sv::::Traction battery, current
22F1A0;0:8::::c::::Fault finding version
22900E;0:16:0.01::32:::::Maximum regeneration power
22900F;0:16:0.01::32:::::Maximum discharge power
229019;7:1:::25:::::End of charge
22912E;0:8:32::17:::::Fan speed
2291B7;0:16:0.0625:-40:4:::::Battery controller board temperature
2291B9;0:16:0.01:-3:1:::::State of charge, battery controller, lower bound
2291BA;0:16:0.01:-3:1:::::State of charge, battery controller, upper bound
2291BC;0:16:0.1::1:::::State of health, available power
2291BD;0:16:0.1::1:::::State of health, regeneration power
2291C6;0:16:0.25::40:::::Internal resistance, charging
2291C7;0:16:0.25::40:::::Internal resistance, discharging
2291C9;0:8:0.5::1:::::Motor-driven fan unit request
2291EF;7:1:::7:::::Fan unit
2291F0;0:8::::::::Fan speed
229215;0:16::::::::Charge counter, battery controller
229241;0:8::::::::Module with maximum temperature
22924F;0:32:0.0009765625:-2097152:5:::::Balancing charge, total
229250;0:32:0.0009765625:-2097152:29:::::Balancing time, total
229257;0:16:0.03125:-1020:2:::::Traction battery, current
229259;0:8::::::::Battery controller mode
22925A;0:8:4::43:::::Fan unit feed
229268;0:16:0.01::1:::::State of health, resistance when charging
229269;0:16:0.01::1:::::State of health, resistance when discharging
229363;0:16:0.01::1:::::State of health, second reading
=DADCF1/18DAF1DC///
229015;0:16:200::33:::::High voltage isolation resistance
22920B;0:32:0.001::31:::::Nominal battery energy
=DADDF1/18DAF1DD///
223004;0:16:0.001::3:::::Low voltage converter output voltage
223005;0:16:0.05::2:::::Low voltage converter output current
223013;0:16:::30:::::Low voltage converter power
223022;0:16:0.1:-52:4:::::Power electronics temperature
225000;0:16:0.1::3:::::Mains voltage
225005;0:16:0.02:-655.36:2:::::Mains current
225009;0:16:0.01::2:::::On-board charger output current
225011;0:16::-30000:30:::::Mains power
225021;0:16:0.1:-52:4:::::On-board charger temperature 1
225022;0:16:0.1:-52:4:::::On-board charger temperature 2
225024;0:16:0.1::43:::::Mains frequency
225029;0:16:0.1:-204.6:2:::::Mains current limit
225032;0:16:0.1::2:::::Current offered by the wallbox
=DADFF1/18DAF1DF///
222004;0:16:0.03125::3:c::::Inverter high voltage
227003;0:16:0.0009765625::2:c::::Rotor current sensor 1
227004;0:16:0.0009765625::2:c::::Rotor current sensor 2
227007;0:16:0.03125:-500:2:c::::Stator current, phase U;0:32::::sc::::Stator current, phase U, raw
227008;0:16:0.03125:-500:2:c::::Stator current, phase V;0:32::::sc::::Stator current, phase V, raw
227009;0:16:0.03125:-500:2:c::::Stator current, phase W;0:32::::sc::::Stator current, phase W, raw
22700C;0:24:0.001953125:-40:4:c::::Inverter temperature;0:32::::sc::::Inverter temperature, raw
22700F;0:24:0.001953125:-40:4:c::::Stator temperature 1;0:32::::sc::::Stator temperature 1, raw
227010;0:8::-40:4:::::Inverter temperature 1;0:24:0.001953125:-40:4:c::::Stator temperature 2
227038;0:16:0.0078125:-40:4:c::::Rotor temperature, raw
227049;0:16:0.03125:-500:2:c::::Inverter high voltage current;0:32::::sc::::Inverter high voltage current, raw
227050;0:16:0.001953125::33:c::::Rotor reference resistance
227088;0:16:0.0078125:-40:4:c::::Rotor temperature, estimated
227079;0:8::-40:4:::::Inverter temperature 2
22707E;0:8::-40:4:::::Inverter temperature 3
227082;0:8::-40:4:::::Inverter temperature 4
227091;0:16:0.1::3:::::High voltage at the inverter
22F401;0:1:::7:::::Malfunction indicator lamp, inverter;1:7::::::::Stored trouble codes, inverter
22F431;0:16:::6:::::Distance since trouble codes cleared, inverter"""
    const val TOYOTA_0 = """=6F1/60D//0D/F1*
22D240;0:16:::16:::1000::Vehicle speed, instrument cluster
=6F1/612//12/F1*
224AB1;0:16:0.01::16:c::255::Vehicle speed
22586F;0:16:0.001::12:c::::Engine oil pressure
224201;0:16:0.00390625::9:::::Barometric pressure
224205;0:16:0.0078125::9:::::Boost pressure
224206;0:16:0.03125::27:::::Mass flow through throttle valve, bank 1
224300;0:16:0.1:-273.14:4:s::::Coolant temperature
224306;0:8:::17:::::Confirmed target speed, electric water pump
224307;0:8::::::::Status message electric water pump
224308;0:8:::17:::::Set speed of electric water pump
224310;0:16:0.01:::s::::Target coolant temperature
224402;0:16:0.75:-48:4:::::Oil temperature after filter
224403;0:32:0.0001220703:::::::Fuel consumption since the last oil change
224404;0:16:10::6:::::Kilometers of oil
224408;0:16:0.1:-273.15:4:::::Engine oil temperature
224409;0:16:0.004::11:s::::Unfiltered oil level
224411;0:16:10:::s::::Remaining distance derived from fuel consumption
224412;0:16::::::::Oil life
224421;0:16:0.000030518509:::s::::Oil pressure regulator, P component
224422;0:16:0.000030518509:::s::::Oil pressure regulator, I component
224423;0:16:0.000030518509:::s::::Oil pressure regulator, D component
224425;0:16:0.1::4:s::::Oil temperature in the sump
224426;0:8::::::::Actual operating mode, oil pressure control
22442C;0:8::::::::Oil level
22442F;0:8:0.01::14:::::Engine oil level above minimum
224436;0:16:0.1::9:::::Actual oil pressure, absolute
224501;0:16:0.001:::s::::Integrated offset of stroke adaptation
224505;0:16:0.0078125::15:s::::Target angle, intake camshaft timing
224506;0:16:0.02197266::15:s::::Angle of the inlet NW flanks relative to the crankshaft
224507;0:16:0.02197266::15:s::::Exhaust camshaft flank angle relative to the crankshaft
224516;0:8::::::::Status VVT stop learning, internal
224520;0:16:0.01525879:::::::Effective engine power
224521;0:16:0.1::27:::::Fuel mass flow
224522;0:16:0.02119141::24:::::Target homogeneous fuel mass, cylinder 1
224523;0:16:0.02119141::24:::::Target homogeneous fuel mass, cylinder 2
224524;0:16:0.02119141::24:::::Target homogeneous fuel mass, cylinder 3
224525;0:16:0.02119141::24:::::Target homogeneous fuel mass, cylinder 4
224526;0:16:0.02119141::24:::::Target homogeneous fuel mass, cylinder 5
224527;0:16:0.02119141::24:::::Target homogeneous fuel mass, cylinder 6
22452A;0:16:0.1::15:s::::Target exhaust spread, variable camshaft control
22452B;0:16:0.1::15:s::::Target intake spread, variable camshaft control
22452C;0:16:0.1::15:s::::Actual exhaust spread
22452E;0:16:0.1::15:s::::Actual intake spread
224530;0:8::::::::Injection mode, cylinder 1
224531;0:8::::::::Injection mode, cylinder 2
224532;0:8::::::::Injection mode, cylinder 3
224533;0:8::::::::Injection mode, cylinder 4
224534;0:8::::::::Injection mode, cylinder 5
224535;0:8::::::::Injection mode, cylinder 6
224536;0:16:0.0125::9:s::::Boost pressure control difference, bank 1
224537;0:16:0.0125::9:s::::Boost pressure control difference, bank 2
224600;0:16:0.0078125::1:s::::Throttle valve angle relative to the lower stop
224601;0:16:0.001525879::1:::::Target throttle valve angle relative to the, lower stop
224603;0:16:0.001::11:::::Intake valve lift target, filtered
224604;0:16:0.125::2:s::::Output current of the machine
224606;0:16:0.08:-200:2:::::Battery current
22460D;0:16:0.004:-100:1:::::Shutdown correction value
22460E;0:16:0.004:-100:1:::::Distance to starting ability
224611;0:8::::::::Electric fan duty cycle
224616;0:8:0.1::10:::::Input value for load response time, physical
224617;0:16:0.1::20:s::::Reduced torque of the electric machine
224650;0:8:0.75:-48:4:::::Transmission temperature
224653;0:16:0.001220703::3:::::Sensor voltage, electric wastegate position sensor
224654;0:16:0.0009765625::11:s::::Raw value, electric wastegate position sensor
224655;0:16:0.001220703::3:::::Sensor voltage, electric wastegate position sensor, bank 2
224656;0:16:0.0009765625::11:s::::Raw value, electric wastegate position sensor, bank 2
224659;0:16:0.0009765625::11:s::::Electric wastegate target position
22465A;0:16:0.0009765625::11:s::::Electric wastegate 2 target position
224683;0:16:0.1453247::17:::::Gearbox input speed
224702;0:16:0.0004882812::3:::::Offset-corrected lambda probe voltage before the catalyst
224703;0:16:0.0004882812::3:::::Offset-corrected lambda probe voltage before the catalyst, bank 2
224712;0:8::::::::Number of tight EVAP systems recognized by diagnosis
224807;0:16:0.5::17:s::::Engine speed
224808;0:16:0.5::17:s::::Target idle speed
22480B;0:16:0.01220703::1:s::::Accelerator pedal angle, normalized
22480C;0:16:0.0234375::1:::::Engine load, target
22480D;0:16:0.05:-64:15:::::Road slope
224810;0:16:0.05:-64:15:::::Road bank angle
224811;0:8:0.217::26:s::::Vehicle longitudinal acceleration
224812;0:16:0.0015625::26:s::::Vehicle lateral acceleration
2248D0;0:16:10::6:::::Estimated distance until the gasoline particulate filter is full of as
224A00;0:16:::6:::::Average distance between critical dual-mass flywheel faults
224A01;0:16:10::21:::::Average time between critical dual-mass flywheel faults
224A12;0:16:0.004882812::3:::::Heating voltage before the catalyst, wide-range lambda probe, bank 2, 
224A1D;0:16:0.004882812::3:::::Brake booster pressure sensor voltage
224A21;0:16:0.1:-273.14:4:s::::Coolant temperature, sensor value after low-pass filtering
224A2D;0:16:0.0078125::9:::::Intake manifold pressure
224A2E;0:16:::17:::::Rev limiter
224A30;0:16:0.0625:::s::::Uneven running, cylinder 1
224A31;0:16:0.0625:::s::::Uneven running, cylinder 2
224A32;0:16:0.0625:::s::::Uneven running, cylinder 3
224A33;0:16:0.0625:::s::::Uneven running, cylinder 4
224A34;0:16:0.0625:::s::::Uneven running, cylinder 5
224A35;0:16:0.0625:::s::::Uneven running, cylinder 6
224A37;0:32:0.0000007629:::::::Normalized knock control reference level, cylinder 1
224A38;0:32:0.0000007629:::::::Normalized knock control reference level, cylinder 2
224A39;0:32:0.0000007629:::::::Normalized knock control reference level, cylinder 3
224A3A;0:32:0.0000007629:::::::Normalized knock control reference level, cylinder 4
224A3B;0:32:0.0000007629:::::::Normalized knock control reference level, cylinder 5
224A3C;0:32:0.0000007629:::::::Normalized knock control reference level, cylinder 6
224A43;0:16:0.0625:::s::::Uneven running, cylinder 7
224A44;0:16:0.0625:::s::::Uneven running, cylinder 8
224A45;0:16:0.0625:::s::::Uneven running, cylinder 9
224A46;0:16:0.0625:::s::::Uneven running, cylinder 10
224A47;0:16:0.0625:::s::::Uneven running, cylinder 11
224A48;0:16:0.0625:::s::::Uneven running, cylinder 12
224A49;0:16:0.1::15:s::::Ignition timing, cylinder 1
224A4A;0:16:0.1::15:s::::Ignition timing, cylinder 2
224A4B;0:8:0.3921569::1:::::Engine load 2
224A4C;0:16:0.1::15:s::::Ignition timing, cylinder 3
224A4D;0:16:0.1::15:s::::Ignition timing, cylinder 4
224A4E;0:16:0.1::15:s::::Firing angle, cylinder 5
224A4F;0:16:0.1::15:s::::Firing angle, cylinder 6
224A51;0:16:0.0002441406:::::::Lambda actual value, sensor 1 bank 2
224A5B;0:8:0.01:::::::Normalized heater output of lambda probe 2 behind the catalyst, bank 2
224A6C;0:8:0.001::1:s::::Fuel quantity correction factor
224A77;0:16:0.001525879::1:::::Output duty cycle for tank vent valve
224A94;0:16:0.015625::15:s::::Saved exhaust camshaft target angle
224A9D;0:16:0.000030518509:::::::Multiplicative mixture correction of the mixture adaptation
224A9E;0:16:0.000030518509:::::::Multiplicative mixture correction of the mixture adaptation, bank 2
224AB0;0:16:0.00390625::9:::::Boost pressure, set point
224ABF;0:16:0.003891051::38:::::Consumption without regulator
224AC0;0:16:0.003891051::38:::::Consumption with regulator
224ACC;0:16::::::::Air damper target position, steps
224ACD;0:16::::::::Air damper actual position, steps
224ACE;0:8:0.5019608:::::::Air damper target position, degrees
224ACF;0:8:0.5019608:::::::Air damper actual position, degrees
224AD2;0:8::::::::Air flap - upper air flap status
224AD3;0:8::::::::Air flap - lower air flap status
224AD5;0:8:0.75:-48:4:::::Fuel temperature
224AEB;0:16:0.001525879::1:::::Engine temperature below 98 degrees
224AEC;0:16:0.001525879::1:::::Engine temperature between 98 and 112 degrees
224AED;0:16:0.001525879::1:::::Engine temperature between 113 and 120 degrees
224AEE;0:16:0.001525879::1:::::Engine temperature between 121 and 125 degrees
224AEF;0:16:0.001525879::1:::::Engine temperature above 125 degrees
224AF0;0:16:0.001525879::1:::::Temperature below 80 degrees
224AF4;0:16:0.001525879::1:::::Temperature above 150 degrees
224AF5;0:16:0.001525879::1:::::Gearbox temperature below 80 degrees
224AF6;0:16:0.001525879::1:::::Gearbox temperature between 80 and 109 degrees
224AF7;0:16:0.001525879::1:::::Gearbox temperature between 110 and 124 degrees
224AF8;0:16:0.001525879::1:::::Gearbox temperature between 125 and 129 degrees
224AF9;0:16:0.001525879::1:::::Gearbox temperature above 129 degrees
224AFA;0:16:0.001525879::1:::::Ambient temperature below 3 degrees
224AFB;0:16:0.001525879::1:::::Ambient temperature between 3 and 19 degrees
224AFC;0:16:0.001525879::1:::::Ambient temperature between 20 and 29 degrees
224AFD;0:16:0.001525879::1:::::Ambient temperature between 30 and 39 degrees
224AFE;0:16:0.001525879::1:::::Ambient temperature above 39 degrees
224B23;0:16::::::::Misfire detection counter, cylinder 1
224B24;0:16::::::::Misfire detection counter, cylinder 2
224B25;0:16::::::::Misfire detection counter, cylinder 3
224B30;0:16::::::::Misfire detection counter, cylinder 4
224B31;0:16::::::::Misfire detection counter, cylinder 5
224B32;0:16::::::::Misfire detection counter, cylinder 6
224B33;0:16::::::::Misfire detection counter, cylinder 7
224B34;0:16::::::::Misfire detection counter, cylinder 8
224B35;0:16::::::::Misfire detection counter, cylinder 9
224B40;0:16::::::::Misfire detection counter, cylinder 10
224B41;0:16::::::::Misfire detection counter, cylinder 11
224B42;0:16::::::::Misfire detection counter, cylinder 12
224B50;0:16:0.0625:::s::::Cylinder-specific angular acceleration, cylinder 1
224B51;0:16:0.0625:::s::::Cylinder-specific angular acceleration, cylinder 2
224B52;0:16:0.0625:::s::::Cylinder-specific angular acceleration, cylinder 3
224B53;0:16:0.0625:::s::::Cylinder-specific angular acceleration, cylinder 4
224B54;0:16:0.0625:::s::::Cylinder-specific angular acceleration, cylinder 5
224B55;0:16:0.0625:::s::::Cylinder-specific angular acceleration, cylinder 6
224B56;0:16:0.0625:::s::::Cylinder-specific angular acceleration, cylinder 7
224B57;0:16:0.0625:::s::::Cylinder-specific angular acceleration, cylinder 8
224B64;0:16:0.0625:::s::::Cylinder-specific angular acceleration, cylinder 9
224B65;0:16:0.0625:::s::::Cylinder-specific angular acceleration, cylinder 10
224B66;0:16:0.0625:::s::::Cylinder-specific angular acceleration, cylinder 11
224B67;0:16:0.0625:::s::::Cylinder-specific angular acceleration, cylinder 12
22541D;0:8::::::::External charge detected during sleep phase
22541E;0:8::::::::External charging active
225421;0:16:0.001::3:::::Voltage requirement, 12V basis
225422;0:8::::::::Reference point for the voltage requirement, 12V basis
225433;0:16:0.1:::::::Oxygen storage capacity of catalyst 1, bank 1
225434;0:16:0.1:::::::Oxygen storage capacity of catalyst 1, bank 2
225441;0:16:0.000030518509:::s::::Lambda offset, sensor 1, bank 2
225442;0:16:0.00390625:::::::Injection current, maximum fuel mass flow of injectors
225443;0:8::::::::Information about motoring out
225444;0:16:0.01:::s::::Soot mass in the gasoline particulate filter, bank 1
225445;0:16:0.01:::s::::Soot mass in the gasoline particulate filter, bank 2
225446;0:16:0.0078125:::s::::Adapted ash mass in the gasoline particulate filter, bank 1
225447;0:16:0.0078125:::s::::Adapted ash mass in the gasoline particulate filter, bank 2
225448;0:16:0.0078125:::s::::Adapted total loading of the gasoline particulate filter, bank 1
225449;0:16:0.0078125:::s::::Adapted total loading of the gasoline particulate filter, bank 2
225452;0:16:0.2929688::11:::::Oil level minimum detection, last level, flash-resistant
225457;0:8:0.1:-12.8:14:::::Key refill quantity
225458;0:8:0.1:::::::Refill quantity for the engine oil
225463;0:16:0.1::9:s::::Low fuel pressure sensor, raw fuel pressure value
225476;0:8::::::::48V on-board network status
225477;0:8::::::::48V on-board network status relay
22547A;0:8:0.5::1:::::48V battery state of charge
22547B;0:16:0.02::3:::::48V battery voltage
22547C;0:16:0.025:-819.15:2:::::48V battery current
22547E;0:8::::::::48V electrical system discharge protection
22547F;0:16:0.2::2:s::::48V on-board network generator current
225480;0:16:0.1::3:::::48V on-board network generator voltage
225481;0:16:::30:s::::48V on-board network discharge power, long drive
225482;0:16:::30:s::::48V on-board network discharge power, medium drive
225483;0:16:::30:s::::48V on-board network discharge power, short drive
225484;0:16:::30:s::::48V on-board network charging power, medium
225485;0:16:::30:s::::48V on-board network power, short drive
225486;0:16:0.0234375::15:::::Crankshaft position at the start command
225489;0:16:100::6:s::::Extrapolated remaining distance of the spark plug set
22548A;0:16::::::::Generator diagnosis status, extended
22549E;0:16:0.1::1:::::Water injection metering valve duty cycle
22549F;0:8::::::::Water injection engine shut-off valve
2254A0;0:16:0.1::1:::::Water injection vent valve
2254A1;0:16:0.03125::27:::::Water injection target water mass flow, both banks
2254A2;0:16:0.1::9:s::::Water injection relative water pressure
2254A3;0:16::::::::Water injection frost counter, water pressure sensor
2254A7;0:8:10::1:::::Water level of the water control device
2254A8;0:16:0.01::14:::::Available water in the water control device
2254B6;0:16:0.1:-273.14:4:s::::Simulated mean temperature of the gasoline particulate filter, bank 1
2254B7;0:16:0.1:-273.14:4:s::::Measured temperature before the gasoline particulate filter
2254B8;0:16:0.1:-273.14:4:s::::Measured temperature after the gasoline particulate filter
2254BF;0:16:0.00390625::9:::::Simulated pressure after the gasoline particulate filter, bank 1
2254C0;0:16::::::::Ventilation valve actuation counter
2254C2;0:16::::::::Engine shut-off valve actuation counter
2254C4;0:16::::::::Dosing valve 1 actuation counter
2254C6;0:16::::::::Dosing valve 2 actuation counter
22550B;0:16:0.00005:::::::Current fuel viscosity
22550D;0:8:0.3921569::1:::::Alcohol percentage in the fuel
22550E;0:32::::::::Injection counter current reading since the very beginning
22550F;0:32:::10:s::::Shutdown time, 32-bit
225511;0:16:0.1::27:s::::Air mass flow participating in combustion
225512;0:8:0.5:-40:4:::::Ambient temperature
225513;0:8:0.5:-40:4:::::Ambient temperature, unfiltered
225514;0:16:0.1:-273.14:4:s::::Ambient temperature, physical raw value
225515;0:16:0.1:-273.14:4:s::::Engine temperature at the first start of the driving cycle, linear
225516;0:16:0.1:-273.14:4:s::::Maximum engine temperature reached
225517;0:16:0.1:-273.14:4:s::::Minimum engine temperature reached
225518;0:16:0.1:-273.14:4:s::::Minimum raw value of the intake air temperature
225519;0:16:0.1:-273.14:4:s::::Maximum raw value of the intake air temperature
22551A;0:16:0.1:-273.14:4:s::::Model-calculated maximum intake air temperature
22552E;0:8::::::::Status of frictional connection in monitoring function
225531;0:16:::20:s::::Coordinated target torque at the wheel
225532;0:16:0.001::26:s::::Linear acceleration
225533;0:16:0.001::26:s::::Acceleration of the secondary axis
225534;0:32::::::::Status emergency running of the entire engine
225536;0:8::::::::Status clutch K0
225537;0:16:0.5:-5000::::::Electric motor speed
22553A;0:16:0.001::26:s::::Acceleration of the primary axis
22553B;0:16:::20:s::::Target wheel torque from accelerator pedal request
22553C;0:32::::::::Torque limitation status
225541;0:8::::::::Actual gear in the monitoring function from gear sensor
225549;0:16:0.001::3:::::Additional energy storage voltage
22554B;0:8::::::::Irregular combustion event counter
225559;0:16:0.001::9:s::::Crankcase ventilation pressure, measured
225562;0:16:0.1::15:s::::Target eccentric angle VVT
22556F;0:8:::1:::::Additional energy storage state of charge
225571;0:8::-127:4:::::Additional energy storage temperature
225572;0:16:0.05:-1638.35:2:::::Additional energy storage current
225578;0:16:0.000015259022:::::::Estimated soot loading factor
225582;0:16:0.001:::s::::Ash influence, bank 2
225583;0:16:0.001:::s::::Soot mass in the particulate filter, bank 2
225584;0:16:0.1::9:s::::Differential pressure after the particulate filter, bank 2
225585;0:16:0.2::0:s::::Raw ADC voltage, bank 2
22558B;0:16:0.001:::s::::Adapted ash mass in the particle filter
22558C;0:16:0.001:::s::::Adapted total loading of the particle filter
22558E;0:32:::6:::::Odometer, engine computer
22558F;0:32:0.5::29:::::Engine operating hours
225598;0:16:0.001:::s::::Adapted ash mass in the particulate filter, bank 2
225599;0:16:0.001:::s::::Adapted total loading of the particulate filter, bank 2
22559C;0:16:0.0009765625::11:s::::Raw position of lower mechanical stop, electric wastegate, closed, ban
22559D;0:16:0.0009765625::11:s::::Raw position of upper mechanical stop, electric wastegate, flap open, 
22559F;0:8::::::::Operating status of electrical wastegate bank 2
2255A4;0:16::::::::Counter of estimated burn-free spark plug soot processes
2255A5;0:16:0.1:-273.14:4:s::::Roughly estimated spark plug temperature
2255A7;0:8::::::::Status of wake-up terminal 15
2255A8;0:8::::::::Status terminal 15-3
2255A9;0:8::::::::Status of supply voltage load ignition
2255AA;0:8::::::::Status supply voltage load terminal 15, load 1
2255AB;0:8::::::::Status supply voltage load terminal 15, load 2
2255AC;0:8::::::::Status supply voltage load terminal 15, load 3
2255C8;0:16:0.1:-273.14:4:s::::Temperature sensor before the gasoline particulate filter, bank 1
2255C9;0:16:0.2::0:s::::Raw voltage of the temperature sensor before the gasoline particulate 
2255CB;0:16:0.1:-273.14:4:s::::Temperature sensor before the gasoline particulate filter, bank 2
2255CC;0:16:0.2::0:s::::Raw voltage of the temperature sensor before the gasoline particulate 
2255CE;0:16:0.1:-273.14:4:s::::Temperature sensor after the gasoline particulate filter, bank 1
2255CF;0:16:0.2::0:s::::Raw voltage of the temperature sensor after the gasoline particulate f
2255D1;0:16:0.1:-273.14:4:s::::Temperature sensor after the gasoline particulate filter, bank 2
2255D2;0:16:0.2::0:s::::Raw voltage of the temperature sensor after the gasoline particulate f
225607;0:8::::::::Actual speed
225608;0:16:0.1::3:s::::Supply voltage
225609;0:8:0.2::2:::::Power consumption
22560A;0:16::-50:4:s::::Temperature on the electronics
225615;0:8::::::::Status learning process misfire detection
225616;0:16:0.01:::s::::Temperature difference of the respective cooling demand
225617;0:16:0.01:::s::::Temperature difference of the respective cooling demand when switching
225618;0:16:0.01::1:s::::Filtered fuel flow
225621;0:16:0.006103516::12:::::Rail pressure corrected by the learned sensor offset
225624;0:8:0.75::15:s::::Current output ignition angles
225626;0:16:0.1::15:s::::Actual exhaust spread, bank 2
225627;0:16:0.1::15:s::::Actual intake spread, bank 2
225629;0:16:0.1::27:::::Air mass flow air mass meter, 16-bit, bank 2
22562A;0:8:0.75:-48:4:::::Intake air temperature, linear and converted, bank 2
22562C;0:16:0.001::3:::::Basic electrical system generator voltage
22562D;0:16:::2:s::::Basic electrical system generator power
22562E;0:8::::::::Basic electrical system producer status
22562F;0:16:::2:s::::Basic electrical system converter current
225634;0:16:20::0:s::::Engine computer supply voltage
22563B;0:16:0.0002441406:::::::Current ideal air-fuel ratio
225640;0:16:0.0002441406:::::::Actual lambda from probe
225642;0:16:0.5:-1023:20:::::Torque reserve
225643;0:16:0.1:::s::::Torque of torque adaptation
22564F;0:8::::::::Internal gear, including neutral and reverse
225652;0:8::::::::Status bit whether intelligent alternator control high active
225653;0:8::::::::Status bit whether intelligent alternator control medium is active
225655;0:16:0.1::3:::::Default generator target voltage, output value
225656;0:16:0.001192:::::::Fuel volume flow
225658;0:16:0.02::12:::::Filtered rail pressure actual value, absolute pressure
225665;0:16:0.01::1:s::::Output duty cycle for the controller
2256A5;0:16:0.001:1:3:::::Lithium-ion starter battery voltage cell 1
2256A6;0:16:0.001:1:3:::::Lithium-ion starter battery voltage cell 2
2256A7;0:16:0.001:1:3:::::Lithium-ion starter battery voltage cell 3
2256A8;0:16:0.001:1:3:::::Lithium-ion starter battery voltage cell 4
2256A9;0:8::::::::Lithium ion starter battery, cell balancing status
2256AA;0:8::::::::Lithium-ion starter battery, degree of cell imbalance
2256AB;0:8::::::::Lithium ion starter battery - deep discharge status, single cell
2256AC;0:16:::2:::::Lithium-ion starter battery, maximum permissible discharge current
2256AD;0:16:::2:::::Lithium-ion starter battery, maximum permissible charging current
2256AE;0:16:0.001::3:::::Lithium-ion starter battery, nominal voltage of the storage unit
2256AF;0:8:0.002::40:::::Lithium-ion starter battery, internal resistance quality value
2256B6;0:16:0.0125::9:::::Average of the pressure sensor values of all existing pressure sensors
2256B8;0:8::::::::Pressure sensor diagnosis status
2256C1;0:16:0.02::12:::::Target rail pressure control, 56C1
2256C2;0:16:0.02::12:::::Filtered rail pressure actual value from CAN, absolute pressure
2256D5;0:16:0.001::3:s::::Voltage behind the injection/ignition relay
2256D7;0:16:0.02::12:::::Fuel rail pressure
2256DA;0:16:0.001::9:s::::Pressure value of the crankcase differential pressure sensor
2256DB;0:16:0.2::0:s::::Crankcase differential pressure sensor voltage
2256DD;0:16:0.00390625::9:s::::Difference between pressure value sensor and model
2256E0;0:16:0.001::9:s::::Adapted crankcase ventilation pressure
2256E1;0:16:0.01:::s::::Output duty cycle for the controller, 56E1
2256ED;0:16:0.001::3:::::Pole voltage of the energy storage
2256EE;0:16:0.05::2:s::::Current of the energy storage
2256EF;0:8:::4:s::::Energy storage temperature
2256F0;0:8:::1:s::::State of charge of the energy storage
2256F1;0:8:::1:s::::State of charge quality value of the energy storage
2256F2;0:16:0.001::3:::::Cell voltage, cell 1
2256F3;0:16:0.001::3:::::Cell voltage, cell 2
2256F4;0:16:0.001::3:::::Cell voltage, cell 3
2256F5;0:16:0.001::3:::::Cell voltage, cell 4
2256F6;0:16:0.001::3:::::Cell voltage, cell 5
2256F7;0:16:0.001::3:::::Cell voltage, cell 6
2256FA;0:16:0.001::26:s::::Maximum permissible vehicle acceleration
225700;0:16:0.1::20:s::::Desired transmission input torque, main drive axle, without dynamic fi
225705;0:8::::::::Assembly mode currently active
225717;0:16:0.1::20:s::::Actual transmission input torque, combustion engine
225734;0:8::::::::Status of transmission interventions via CAN
225738;0:16:0.00390625::9:::::Intake manifold pressure difference
22573A;0:16:0.00390625::9:s::::Target intake manifold differential pressure
22573C;0:16:0.0078125::9:s::::Pressure difference before the throttle valve over the dynamic test
22575F;0:16:0.0001:::s::::Relative state of charge
225761;0:16:0.015625:::s::::Clutch temperature
225763;0:16:0.1:-273.14:4:s::::Actual physical value
225769;0:16:0.001::11:::::Target stroke adjustment
22576A;0:16:0.0009765625::11:s::::Raw position of upper mechanical stop, electric wastegate, flap open
22576B;0:16:0.0009765625::11:s::::Raw position of lower mechanical stop, electric wastegate, closed
225773;0:16:0.001:::s::::Ash influence
225774;0:16:0.001:::s::::Soot mass in the particle filter
225784;0:32:::10:s::::Operating time since the last successful regeneration
225788;0:8:0.390625::1:::::Electric fan target speed from heat management
22578C;0:16:0.1:-273.14:4:s::::Raw temperature of intake air temperature sensor 3
22579B;0:16:0.1:-273.14:4:s::::Temperature in the particulate filter, bank 1
22579E;0:16:0.1:-273.14:4:s::::Temperature in the particulate filter, bank 2
2257A0;0:16:0.001525879::1:::::Reference torque for misfire detection
2257A1;0:16:0.1::27:::::Target air mass flow
2257A3;0:32::::::::Total reflex starts at the last starter exchange
2257A4;0:32::::::::Total start counter
2257A9;0:16:0.1::9:s::::Raw pressure value, gasoline particulate filter pressure sensor
2257AD;0:16:0.03125::27:::::Air mass flow air mass meter, corrected and filtered, for flow control
2257AE;0:16:0.001525879::1:::::Target speed of electric fan, heat management default
2257B4;0:8:::17:::::Target speed of electric water pump for turbocharger bearing cooling
2257B5;0:16:::17:::::Generator speed
2257C1;0:16:0.0125::9:::::Boost pressure from the sensor, averaged
2257C3;0:16:0.1::15:s::::Intake spread
2257C9;0:16:0.2::0:s::::Raw voltage of the gasoline particulate filter pressure sensor, ADC
2257CA;0:16:0.00390625::9:::::Intake manifold pressure from the manifold pressure sensor
2257D0;0:16:0.00390625::9:s::::Filtered pressure difference, ambient minus intake manifold
2257D1;0:16:0.00390625::9:::::Pressure at the suction jet pump
2257D2;0:16:0.00390625::9:::::Ejector pump pressure, raw value
2257E1;0:16:0.046875::1:::::Relative fuel mass
2257E3;0:16:::21:::::Time since the last refueling
2257F0;0:8::::::::Operating status of the electrical wastegate
2257F5;0:16:0.000030518509:::::::Average of mass flow diagnosis measured values, air mass meter at idle
2257FB;0:16:0.003051758::1:s::::Intake camshaft adjuster duty cycle, bank 1
2257FE;0:16:0.001525879::1:::::Output duty cycle for the tank ventilation valve
225805;0:16:0.1:-273.14:4:s::::Engine temperature, linear and converted
225807;0:16:0.000030518509:::::::Lambda control adaptation factor, bank 1
225808;0:16:0.000030518509:::::::Lambda integrator, bank 2
225809;0:16:0.000030518509:::::::Total lambda adaptation, bank 2
22580A;0:16:0.09375:5:4:::::Sensor temperature
22580F;0:8:0.75:-48:4:::::Intake air temperature
225811;0:8:0.01::14:::::Relative engine oil level above minimum
225812;0:16:0.1::27:::::Air mass flow air mass meter, 16-bit
225813;0:8:0.75::1:::::Engine load
225816;0:16:0.0002441406:::::::Lambda target at the lambda sensor location
225817;0:8:0.75:-48:4:::::Ambient temperature
225818;0:8:4::27:::::Air mass flow
22581A;0:16:0.015625::15:s::::Intake valve opening angle relative to gas exchange top dead center
22581B;0:16:0.015625::15:s::::Target angle of intake camshaft opening
22581C;0:16:0.015625::15:s::::Exhaust valve closing angle relative to gas exchange top dead center
22581D;0:16:0.015625::15:s::::Target angle of exhaust camshaft closing
22581E;0:8:0.75:-48:4:::::Intake air temperature, linear and converted
225820;0:8::::::::Status of terminal 15
225821;0:8:0.75:-48:4:::::Control unit temperature
225822;0:8::-48:4:::::Engine oil temperature (engine computer)
225823;0:16:::10:::::Shutdown time
225825;0:16:0.01::3:s::::Voltage
225826;0:16:0.0078125::1:s::::Throttle valve angle from potentiometer 1
225827;0:16:0.003051758::1:::::Duty cycle for lambda probe heating
225828;0:16:0.003051758::1:::::Duty cycle for lambda probe heating, bank 2
225829;0:8:0.01:::::::Normalized heater output of the lambda probe behind the catalyst
22582A;0:8:0.01:::::::Normalized heater output of the lambda probe behind the catalyst, bank
22582B;0:16:0.001525879::1:::::Torque consumption of the converter via CAN
22582C;0:16:0.0002441406:::::::Lambda 2
22582D;0:16:0.0004882812::3:s::::Correction value of the wide-range lambda sensor voltage before the ca
22582F;0:16:0.1:-273.15:4:::::Catalyst temperature
225830;0:16:0.0002441406:::::::Dynamic value of the wide-range lambda sensor
225831;0:16:0.0002441406:::::::Dynamic value of the wide-range lambda sensor, bank 2
225834;0:16:0.00390625::9:::::Ambient pressure from sensor, raw value
225837;0:16:0.005::12:::::Target rail pressure control
22583A;0:8:0.75:-48:4:::::Intake air temperature at start
22583B;0:8:::14:::::Fuel tank level
22583C;0:8:0.0942::3:::::Battery voltage recorded by the analog-to-digital converter
22583D;0:16:6::21:::::Operating hours counter
22583F;0:8:0.3921569::1:::::Target throttle valve angle relative to the lower stop
225840;0:16:0.0078125::1:s::::Throttle angle of the emergency air position
225841;0:8:0.01953125::3:::::Temperature control unit value
225844;0:16:0.1::4:s::::Chip temperature of the machine
225845;0:16:0.004882812::3:::::Heating voltage before the catalyst, wide-range lambda probe, ADC
225849;0:16:0.004882812::3:::::Lambda probe voltage behind the catalytic converter
22584A;0:16::::::::Current status of the electric machine
22584B;0:16:0.004882812::3:::::Lambda probe voltage behind the catalyst, bank 2
22584C;0:16:0.001220703::3:::::Voltage of throttle valve potentiometer 2
22584D;0:16:0.000390625::27:::::Mass flow of tank ventilation into the intake manifold
22584E;0:16:0.001220703::3:::::Voltage of throttle valve potentiometer 1
22584F;0:8::::::::Environmental condition error
225850;0:16:0.2::0:::::Coolant temperature sensor signal voltage
225852;0:16:0.02:-200:2:::::Battery sensor battery power
225853;0:16:0.001::3:::::Battery sensor battery voltage
225854;0:8:0.75:-48:4:::::Battery sensor battery temperature
225862;0:16:0.1::9:::::Target oil pressure
225866;0:8::::::::Relative level of the engine oil
225867;0:16:10::6:::::Vehicle distance via CAN
225868;0:8::::::::Status stand consumer registered part 1
225869;0:8::::::::Status stand consumer registered part 2
22586A;0:16:20::0:s::::Current battery voltage
22586B;0:8:14.93333::21:::::Time with quiescent current of 0.08 to 0.2 amps
22586C;0:8:14.93333::21:::::Time with quiescent current of 0.2 to 1 amps
22586D;0:8:0.1::3:::::Maximum frozen supply voltage
22586E;0:8:14.93333::21:::::Time with quiescent current above 1 amp
225873;0:16:0.0002441406:::::::Lambda target at the lambda sensor location, bank 2
225876;0:16:0.005::12:::::Unfiltered high pressure raw value, relative pressure
225877;0:16:::15:::::Variable valve timing motor rotor angle
22587B;0:16:0.006103516::2:s::::Variable valve timing motor current to be set by the position controll
22587D;0:8::::::::Status zero gear detection
22587E;0:16:0.1:-273.14:4:s::::Engine temperature reference value from model
22587F;0:16:0.01220703::1:s::::Duty cycle electric fan
225881;0:8::::::::Actual gear
225882;0:16:0.1:-273.14:4:s::::Engine starting temperature
225883;0:32:0.0000007629:::::::Knock voltage, cylinder 1
225885;0:32:0.0000007629:::::::Knock voltage, cylinder 2
225886;0:32:0.0000007629:::::::Knock voltage, cylinder 3
225887;0:16:0.005:::::::Utilization of the machine
225888;0:32:0.0000007629:::::::Knock voltage, cylinder 4
225889;0:16:0.0002441444:::::::Lambda
22588A;0:16:0.0002441406:::::::Lambda actual value, bank 2
22588B;0:16:0.01::10:::::Time since the engine started
22588C;0:16:0.0234375:-273.15:4:::::Ceramic temperature of the wide-range lambda sensor
22588F;0:16:0.0234375:-273.15:4:::::Ceramic temperature of the wide-range lambda sensor, bank 2
225890;0:8:0.75:-48:4:::::Engine radiator outlet temperature, coolant
225891;0:16:0.5::20:s::::Clutch motor torque, actual value
225892;0:16:0.00390625::9:s::::Pressure difference between ambient and brake booster, raw value
225894;0:32:0.0000007629:::::::Knock voltage, cylinder 5
225895;0:32:0.0000007629:::::::Knock voltage, cylinder 6
225896;0:16:0.1:-273.14:4:s::::Exhaust gas temperature behind the main catalyst from model
225897;0:16:0.0234375:-273.15:4:::::Exhaust gas temperature behind the main catalyst from model, bank 2
225898;0:16:0.001::3:::::Machine target voltage, default
22589A;0:16:0.01::1:::::Duty cycle of the zero gear sensor
22589D;0:16::::::::Number of detected VVT position control errors
22589E;0:16:0.1::15:::::Target eccentric angle VVT
22589F;0:8:0.75:-48:4:::::Battery temperature
2258A0;0:16:0.01820401::5:::::Discharge during quiescent current violation
2258A2;0:16:0.1::15:::::Actual value of the VVT eccentric angle
2258A3;0:16:0.1::15:s::::Relative eccentric angle at the upper mechanical stop
2258A4;0:16::::::::Number of recognized irreversible VVT position control error warnings
2258A5;0:16::::::::Number of detected reversible VVT position control error warnings
2258A6;0:16:0.1::15:s::::Relative eccentric angle without reference to a stop
2258A7;0:16:::21:::::Shutdown time from relative minute counter until engine start
2258A8;0:16:0.1::15:s::::Relative eccentric angle at the lower mechanical stop
2258AA;0:16:0.1::15:::::Adjustment range of the eccentric angle
2258AC;0:16:0.01::3:::::Terminal voltage of the electric machine
2258AE;0:16:0.0001::22:::::Period duration for mass flow from air mass meter
2258B7;0:8:0.1::9:::::Current brake pressure
2258BA;0:16:0.1::20:::::Crank torque
2258BB;0:16:0.006103516::2:s::::Variable valve timing motor current
2258BD;0:8::::::::Status error overload VVT1
2258CB;0:16::::::::Total thermal load of the VVT
2258D1;0:16:0.1:-273.14:4:s::::Engine temperature when switched off
2258D2;0:16:0.5:::::::Damper target in degrees
2258D3;0:16:0.5:::::::Actual damper value in degrees
2258D4;0:8::::::::Start condition for frictional connection fulfilled
2258D9;0:16::::::::Throttle return spring test step counter
2258DA;0:16:0.001525879::1:::::Coordinated torque for filling
2258DC;0:16::::::::Emissions-related misfire interval counter, 0-1000 crank revs
2258DD;0:16:0.0078125::9:::::Boost pressure raw value
2258DE;0:16:0.004882812::3:::::Voltage of the pressure sensor before the throttle valve
2258E4;0:8::::::::Actual operating mode
2258E5;0:16:0.001::22:::::Filtered spark burning time, cylinder 1
2258E6;0:16:0.001::22:::::Filtered spark burning time, cylinder 2
2258E7;0:16:0.001::22:::::Filtered spark burning time, cylinder 3
2258E8;0:16:0.001::22:::::Filtered spark burning time, cylinder 4
2258E9;0:8:0.1::3:::::Supply voltage of electric water pump
2258EA;0:8:::17:::::Actual speed of electric water pump
2258EC;0:8::-50:4:::::Electronics temperature of electric water pump
2258ED;0:8:0.5::2:::::Current consumption of electric water pump
2258EF;0:16:0.005::12:::::Filtered rail pressure actual value, absolute pressure
2258F0;0:16:0.005::12:::::Unfiltered rail pressure actual value, abs.
2258F2;0:16:0.001525879::1:::::Duty cycle of the quantity control valve
2258F3;0:16:0.1::9:::::Unfiltered low pressure raw value
2258F4;0:16:0.004882812::3:::::Fuel low pressure sensor voltage in 1 ms grid
2258F6;0:16:0.00078125::3:s::::Target voltage of the VVT position controller
2258FB;0:16:0.000030518509:::s::::Delta probe offset, master control
225902;0:16:0.001::22:::::Filtered spark burning time, cylinder 5
225903;0:16:0.001::22:::::Filtered spark burning time, cylinder 6
225909;0:8:0.1::3:::::Minimum frozen supply voltage
22590F;0:8::::::::Status of fault memory entry without critical dual-mass flywheel fault
225910;0:8:::17:::::Set speed of electric water pump
225911;0:8:::17:::::Set speed of electric water pump for electric machine and motor electr
225916;0:8:0.5::1:::::Relative state of charge of the low-voltage battery
225917;0:8::::::::Voltage converter status
225918;0:8:0.5::1:::::Utilization of the voltage converter
225927;0:8:0.390625::1:::::Electric wastegate position, 0 closed, 100 open
225928;0:8:0.390625::1:::::Electric wastegate 2 position, 0 closed, 100 open
22592A;0:16:0.5::17:s::::Engine speed, high resolution
22592D;0:16:0.02197266::15:s::::Crankshaft angular offset at engine start
22592E;0:16:0.02197266::15:s::::Engine shut-off angle
225938;0:16:0.000030518509:::::::Ethanol content, raw value from the sensor
225939;0:16:0.000030518509:::::::Ethanol content at the injection valve
22593A;0:16:0.02133244:::::::Total mass of gasoline and alcohol in the oil
22593B;0:8::::::::Gear sensor error message
225940;0:8::::::::Actual gear from the gear sensor
225941;0:32:0.05::15:::::Gear sensor position, X, beta direction
225942;0:32:0.05::15:::::Gear sensor position, Y, beta direction
225945;0:8::::::::Number of VVT emergency runs until replacement
225946;0:8::::::::Number of VVT emergency runs
225948;0:16:0.000030518509:::::::Fuel mixture correction factor for injection time
225949;0:8:0.5::14:::::Fuel tank level, left half
22594A;0:8:0.5::14:::::Fuel tank level, right half
22594B;0:16:0.01::1:s::::Fuel pump control duty cycle
22594C;0:16:0.1:-273.14:4:s::::Fuel temperature, sensor, model or fixed substitute value
22594F;0:8:20::17:::::Actual speed
225950;0:8::-55:2:::::Actual power consumption
225951;0:8:0.25::3:::::Actual operating voltage
225952;0:8::-55:4:::::Actual temperature
225956;0:16:0.00390625::9:s::::Pressure difference, ejector pump to environment
225957;0:16:0.1:-273.14:4:s::::Engine room temperature
225958;0:16:0.1:-273.14:4:s::::Component temperature, raw value
225960;0:16:0.001::11:::::Actual value of the stroke adjustment
22597F;0:16:0.08:-200:2:::::Battery power
225981;0:8:::2:::::Voltage converter current
225982;0:8::::::::Control of stand consumers
225986;0:8::::::::Energy status for terminal control
22598A;0:16:0.125::2:s::::Output current of the electric machine
2259A2;0:16:10::6:::::Mileage at installation of the current battery
2259A3;0:16::::::::Day of the last battery change
2259A5;0:8:::5:::::Quality value of the actual capacity
2259A7;0:16:0.001::3:::::Terminal voltage
2259A8;0:8::-126:4:::::Current temperature of the energy storage
2259AB;0:8:::1:s::::Quality value of the state of health
2259AC;0:8::-126:1:::::Basic electrical system energy storage state of charge
2259AD;0:8::-126:1:::::Basic electrical system energy storage state of charge quality value
2259AE;0:16:0.002::40:::::Internal resistance of the energy storage
2259AF;0:8:0.002::40:::::Quality value of the internal resistance
2259B3;0:8::::::::Total discharge of the energy storage
2259B4;0:8::::::::Basic electrical system deep discharge battery sensor
2259B6;0:16::::::::Total duration of total discharges
2259BD;0:32:0.02197266::15:s::::Intake camshaft angular offset, fine adaptation
2259BE;0:32:0.02197266::15:s::::Exhaust camshaft angular offset, fine adaptation
2259BF;0:16:0.02197266::15:s::::Intake camshaft angular offset, reference adaptation
2259C0;0:16:0.02197266::15:s::::Exhaust camshaft angular offset, reference adaptation
2259C2;0:8::::::::Angle correction counter on VVT temperature overload
2259D1;0:16:::17:::::Maximum clutch speed
2259D2;0:16::::::::Stepper motor position
2259D4;0:16:0.0234375:-273.15:4:::::Intake air temperature before the throttle valve, measured
2259E8;0:16:0.0003051758::3:::::Medium voltage of the rail pressure sensor
2259EB;0:16:0.0078125::16:::::Vehicle speed at the axle or the center of gravity
2259F6;0:8:0.5::1:::::Minimum permitted absolute state of charge of the HV battery
2259FA;0:8:0.75::15:s::::Ignition angle
2259FC;0:8:0.75::15:s::::Ignition angle output
2259FD;0:8:0.75::15:s::::Target ignition angle from torque intervention
226318;0:16:0.01::1:s::::Actual value of the electric fan
22631C;0:16:::17:::::Control value of electric water pump for charge air cooler, bank 2
22631D;0:16:::17:::::Control value of electric water pump for 48V component cooling
226320;0:16:0.01220703::1:s::::Control value of the dual-clutch transmission shut-off valve
2264B5;0:16:0.01::1:s::::Output manipulated variable of the recirculating air valve
226518;0:16:0.01::1:s::::Electric fan target
=6F1/618//18/F1*
22DA1F;8:8::::c::100::Kickdown
22DA22;8:8::::c:::13:Torque converter lockup
22DA23;0:32:8::6:c::1000000::Odometer
22DA25;0:16::-48:4:sc:-49:250::Engine oil temperature
22DA28;8:8::::c::1::Brake switch
22DA2A;0:16:::17:sc::::Torque converter speed;16:16:::17:sc::::Transmission output shaft speed
22DA2E;0:8::::c::::Gear
22DA12;0:8::::::::Transmission fluid temperature
22DA37;0:8::::::::Time in d;8:8::::::::Time in s;16:8::::::::Time in m
=6F1/619//19/F1*
22DB32;0:16:0.25::20:s:-8000:8000::Front axle, actual torque;32:16:0.25::20:s:-8000:8000::Front axle, set point torque
22DFE7;0:16:0.015625::15:::1000::Variable geometry turbocharger calibration angle;304:32:::6:::1000000::Distance since last oil change
=6F1/629//29/F1*
22DBE4;0:16:0.01::16:sc::::Front left wheel speed;16:16:0.01::16:sc::::Front right wheel speed;32:16:0.01::16:sc::::Rear left wheel speed;48:16:0.01::16:sc::::Rear right wheel speed
22DC98;32:8::::::::Front left tire sensor position;40:16:0.001::12:sl::::Front left tire pressure;56:8:::4:s::::Front left tire temperature;64:16:0.001::12:sl::::Front left tire pressure, set point;120:16::::l::::Front left tire sensor battery life, months
22DC99;32:8::::::::Front right tire sensor position;40:16:0.001::12:sl::::Front right tire pressure;56:8:::4:s::::Front right tire temperature;64:16:0.001::12:sl::::Front right tire pressure, set point;120:16::::l::::Front right tire sensor battery life, months
22DC9A;32:8::::::::Rear left tire sensor position;40:16:0.001::12:sl::::Rear left tire pressure;56:8:::4:s::::Rear left tire temperature;64:16:0.001::12:sl::::Rear left tire pressure, set point;120:16::::l::::Rear left tire sensor battery life, months
22DC9B;32:8::::::::Rear right tire sensor position;40:16:0.001::12:sl::::Rear right tire pressure;56:8:::4:s::::Rear right tire temperature;64:16:0.001::12:sl::::Rear right tire pressure, set point;120:16::::l::::Rear right tire sensor battery life, months
=6F1/640//40/F1*
221700;0:32:::6:c::1000000::Odometer variant
=6F1/656//56/F1*
22DCDD;0:8::::::::Driver door open;8:8::::::::Passenger door open;16:8::::::::Rear driver door open;24:8::::::::Rear passenger door open;32:8::::::::Hood open;40:8::::::::Trunk open;48:8::::::::Rear window open;56:8::::::::Locked
=6F1/660//60/F1*
22D107;0:16:0.1::16:c::255::Vehicle speed
22D10D;0:32:::6:c::::Odometer #1;32:32:::6:c::::Odometer #2
22420C;0:16:::6:::::Estimated range remaining in economy mode;16:16:::6:::::Estimated range remaining in comfort mode;32:16:::6:::::Estimated range remaining
22D111;0:16:0.1::6:::::Current electric range;16:16:0.1::6:::::Maximum electric range;32:16:0.1::6:::::Current fuel range;48:16:0.1::6:::::Maximum fuel range;64:16:0.001::31:::65::Electric consumption / 100km;80:16:0.01::32:::::Auxiliary power consumption
22D112;0:8:0.5:-40:4:::::Ambient air temperature
=6F1/663//63/F1*
22D031;0:8::::::::Current gear
=700/708///
220103;0:8::::c:::63:Odometer unit;8:24::::cv::::Odometer, in the cluster's unit;8:24:::6:v::::Odometer
221002;0:16:0.0012207::3:cv::79::Battery voltage;0:16:0.0012207::3:cv::15::Battery voltage
221017;0:16:0.0003125::14:cv::20::Injection volume;0:16:0.0003125::14:cv::::Injection volume
221018;0:16:0.001::22:c::::Injector port
221019;0:8::::c:::64:Injection;0:16:0.001::22:c::::Direct injection duration;16:16:0.1:-3276.8:15:c::::Direct injection timing
22102A;0:8:0.3921569:-50:1:c::::A/F ratio learned idle, bank 1;8:8:0.3921569:-50:1:c::::A/F ratio learned low, bank 1;16:8:0.3921569:-50:1:c::::A/F ratio learned mid 1, bank 1;24:8:0.3921569:-50:1:c::::A/F ratio learned mid 2, bank 1;32:8:0.3921569:-50:1:c::::A/F ratio learned high, bank 1
221041;0:8:0.625:-40:4:c::::Engine coolant temperature, at ignition;8:8:0.625:-40:4:c::::Engine coolant temperature, initial
221043;0:8:25::17:c::::Electric water pump target speed;8:8:25::17:c::::Electric water pump RPM
221046;0:8:0.5::1:cv::::Cooling fan duty ratio;0:8:0.5::1:v::100::Cooling fan duty ratio
221059;0:8:0.7042254:-28.873:1:c::100::Accelerator pedal
22105C;0:16:0.03125:-1024::c::::Knock correction, learned value;16:16:0.03125:-1024::c::::Knock feedback value
22105E;0:8::-40:4:c::::Internal temperature
221062;0:16:0.006103609::1:c::::Exhaust VVT oil control valve control duty
22106A;0:16:0.06097561::9:c::::Fuel pump duty ratio
22106C;0:16:::6:c::::Distance since last battery cable disconnection
22106F;0:16:0.009764248::15:c::::Intake VVT target angle B1
221071;0:16:0.009764248::15:c::::Exhaust VVT target angle B1
221074;0:16:0.078125::9:cv::::Engine oil pressure;0:16:0.078125::9:cv::1000::Engine oil pressure
221075;0:16::::c::::Intercooler water pump speed, raw count
221078;0:8:0.0625::15:c::::Idle spark advance control, cylinder 1;8:8:0.0625::15:c::::Idle spark advance control, cylinder 2;16:8:0.0625::15:c::::Idle spark advance control, cylinder 3;24:8:0.0625::15:c::::Idle spark advance control, cylinder 4
22107B;184:8::-40:4:c::::Engine coolant temperature, ECM;192:8::-40:4:c::::Intake air temperature
221084;0:8:::15:c::::Rough idle, cylinder 1;8:8:::15:c::::Rough idle, cylinder 2;16:8:::15:c::::Rough idle, cylinder 3;24:8:::15:c::::Rough idle, cylinder 4;28:1:::7:c::::Rough idle cyl.4;29:1:::7:c::::Rough idle cyl.3;30:1:::7:c::::Rough idle cyl.2;31:1:::7:c::::Rough idle cyl.1
221087;0:16:0.009764248::15:c::::Intake VVT change angle, bank 1
221088;0:16:0.009764248::15:c::::Exhaust VVT change angle, bank 1
221089;0:16:0.006102083::1:cv::::Exhaust VVT hold learn value, bank 1;0:16:0.006102083::1:cv::100::Exhaust VVT hold learn value bank 1
22108A;0:15:0.01220703:-200:1:cv::::VVT-ie duty ratio bank 1;0:15:0.01220435:-200:1:cv::::VVT-ie duty ratio bank 1;0:15:0.006102083:-200:1:v::::VVT-ie duty ratio bank 1;0:16:0.006102083:-200:1:c::::Variable valve timing duty ratio, bank 1;15:1:::7:c::::VVT-ie motor direction forward bank 1
22108D;0:16:0.009765621::15:c::::Intake VVT most over-retarded learn value, bank 1
22108F;0:16:0.009765621::15:c::::Exhaust VVT timing most over-advanced learn value, bank 1
22109A;0:8::-40:4:c::::Fuel filter temperature
2210A2;0:8:0.3921569:-50:1:cv::::A/F ratio learn value idle, bank 1;0:8:0.3905882:-50:1:v::49::A/F ratio learn value idle, bank 1;8:8:0.3921569:-50:1:cv::::A/F ratio learn value low, bank 1;8:8:0.3905882:-50:1:v::49::A/F ratio learn value low, bank 1;16:8:0.3921569:-50:1:cv::::A/F ratio learn value mid.1, bank 1;16:8:0.3905882:-50:1:v::49::A/F ratio learn value mid.1, bank 1;24:8:0.3921569:-50:1:cv::::A/F ratio learn value mid.2, bank 1;24:8:0.3905882:-50:1:v::49::A/F ratio learn value mid.2, bank 1;32:8:0.3921569:-50:1:cv::::A/F ratio learn value high, bank 1;32:8:0.3905882:-50:1:v::49::A/F ratio learn value high, bank 1
2210A5;0:8::::c::::Misfire count, all cylinders
2210A7;0:8::::c::::Misfire count, cylinder 1;8:8::::c::::Misfire count, cylinder 2;16:8::::c::::Misfire count, cylinder 3;24:8::::c::::Misfire count, cylinder 4
2210AA;0:8:2::1:c::::Misfire load;24:8:25::17:c::::Misfire RPM;32:8::-128:17:c::::Misfire margin
2210CD;0:16:0.1:-3276.8:9:cv::::Low fuel pressure;0:16:0.1:-3276.75:9:cv::::Low fuel pressure sensor;0:16:0.1::9:scv::::Low fuel pressure sensor
221105;0:8:2::1:cv::15::PM accumulation ratio - bank 1;0:8:2::1:cv::::PM accumulation ratio - bank 1
22112B;0:8:0.15625:-20:13:c::15::Injection feedback value 1;8:8:0.15625:-20:13:c::15::Injection feedback value 2;16:8:0.15625:-20:13:c::15::Injection feedback value 3;24:8:0.15625:-20:13:c::15::Injection feedback value 4
22112C;0:16:0.019531::13:cv::15::Injection volume - target;0:16:0.019531::13:cv::::Injection volume - target
22112F;0:16:0.019531:-640:13:cv::15::Injection volume total;0:16:0.019531:-640:13:cv::::Injection volume total
221131;0:16:0.019531:-640:13:cv::15::Cylinder 1 injection volume;0:16:0.019531:-640:13:cv::::Cylinder 1 injection volume;16:16:0.019531:-640:13:cv::15::Cylinder 2 injection volume;16:16:0.019531:-640:13:cv::::Cylinder 2 injection volume;32:16:0.019531:-640:13:cv::15::Cylinder 3 injection volume;32:16:0.019531:-640:13:cv::::Cylinder 3 injection volume;48:16:0.019531:-640:13:cv::15::Cylinder 4 injection volume;48:16:0.019531:-640:13:cv::::Cylinder 4 injection volume
22113C;0:16:10::9:cv::50000::Fuel pressure 1;0:16:10::9:cv::::Fuel pressure 1;16:16:10::9:cv::50000::Fuel pressure 2;16:16:10::9:cv::::Fuel pressure 2;32:16:10::9:cv::50000::Fuel pressure 3;32:16:10::9:cv::::Fuel pressure 3;48:16:10::9:cv::50000::Fuel pressure 4;48:16:10::9:cv::::Fuel pressure 4
22113E;0:8::-40:4:c::::Fuel temperature 1;8:8::-40:4:c::::Fuel temperature 2;16:8::-40:4:c::::Fuel temperature 3;24:8::-40:4:c::::Fuel temperature 4
221141;0:8::-40:4:c::::Fuel return temperature
22118B;0:16:0.019531:-640:13:c:-40:300::Injection volume 1;16:16:0.019531:-640:13:c:-40:300::Injection volume 2;32:16:0.019531:-640:13:c:-40:300::Injection volume 3;48:16:0.019531:-640:13:c:-40:300::Injection volume 5;64:16:0.019531:-640:13:c:-40:300::Injection volume 6
22119B;0:8::::c::::Diesel particulate and nitrogen oxide reduction regeneration status
22119C;0:8::-40:4:c::::Intercooler coolant temperature
2211AF;0:16:0.01::9:c::300::2nd turbocharger outlet pressure
2211B8;0:8:0.1562353:-19.99812:13:c::::Injection feedback value 1;8:8:0.1562353:-19.99812:13:c::::Injection feedback value 2;16:8:0.1562353:-19.99812:13:c::::Injection feedback value 3;24:8:0.1562353:-19.99812:13:c::::Injection feedback value 4;32:8:0.1562353:-19.99812:13:c::::Injection feedback value 5;40:8:0.1562353:-19.99812:13:c::::Injection feedback value 6
2211C4;0:16:10::9:c::300::Fuel pressure 1;16:16:10::9:c::300::Fuel pressure 2;32:16:10::9:c::300::Fuel pressure 3;48:16:10::9:c::300::Fuel pressure 4;64:16:10::9:c::300::Fuel pressure 5;80:16:10::9:c::300::Fuel pressure 6
2211C5;0:8::-40:4:c::::Fuel temperature 1;8:8::-40:4:c::::Fuel temperature 2;16:8::-40:4:c::::Fuel temperature 3;24:8::-40:4:c::::Fuel temperature 4;32:8::-40:4:c::::Fuel temperature 5;40:8::-40:4:c::::Fuel temperature 6
2211CD;0:16:0.01::9:c::300::1st turbocharger outlet pressure, control valve;16:16:0.01::9:c::300::2nd turbocharger outlet pressure, control valve
2215E5;0:8:127.5::5:c::::Battery status of full charge
2215E7;0:16:::23:c::::Dark current of battery
2215E8;0:32:0.1::5:c::::Charging integrated current of aux. battery;32:32:0.1::5:c::::Discharging integrated current of aux. battery;64:8::-128:5:c::::Aux. battery capacity after IG ON;72:8::-128:5:c::::Aux. battery capacity after IG OFF;80:16:::29:c::::Integrated engine run time
2215EE;0:16:0.001220691::3:c::::Voltage of battery sensor
2215F0;0:8:::29:c::::Sleep time of battery sensor
2215F6;16:8:0.1::3:c::::Initial engine battery voltage lower limit
2215F7;0:16:0.00381323:-125:2:c::::Battery current
2215F8;0:16:0.1:-40:4:c::::Battery temperature
2215FA;0:16:0.006097561::1:c::::Alternator output duty cycle
221620;7:1:::7:c::::Lock up state
221621;0:8::::c::::Gear
221622;0:16:0.0002441291:::c::::Transmission shift state ratio
221627;0:16:0.00390625:-40:4:c::::Transmission fluid temperature, pan var.3
221628;0:16:0.00390625:-40:4:c::::Transmission fluid post-converter temperature, variant 3
221638;0:8::-40:4:c::::Transmission fluid temperature
221F2F;0:8:0.3921569::1:c::::Fuel level
221F3C;0:16:0.1:-40:4:c::::Catalyst temperature, bank 1 sensor 1
221F3D;0:16:0.1:-40:4:c::::Catalyst temperature bank 2 sensor 1
221F3E;0:16:0.1:-40:4:c::::Catalyst temperature, bank 1 sensor 2
221F3F;0:16:0.1:-40:4:c::::Catalyst temperature bank 2 sensor 2
221F46;0:8::-40:4:c::::Ambient temperature
221F5C;0:8::-40:4:c::::Engine oil temperature, variation 2
221F6D;8:16:10::9:c::::High fuel pressure, target;24:16:10::9:c::::High fuel pressure, actual;48:16:10::9:c::::Low fuel pressure, target;64:16:10::9:c::::Low fuel pressure
221F77;8:8::-40:4:c::::Intake air temperature, bank 1 sensor 1;16:8::-40:4:c::::Intake air temperature, bank 1 sensor 2
221F7A;8:16:0.01::9:sc::::Diesel particulate filter differential pressure
222820;0:16:0.006103609::1:c::300::Intercooler water pump
222827;0:8:40::17:c::::Electric water pump
222829;0:8:::1:cv::::Electric thermostat duty ratio;0:8:0.5::1:cv::100::Electric thermostat duty ratio
22282C;15:1:::25:c::::Coolant water route switching valve 1, closed?
222843;0:8:::1:c::::Variable valve timing opening angle bank 1
222847;15:1:::25:c::::Coolant water route switching valve 2, closed?
222848;0:16:0.0762939::23:cv::::Engine oil pressure control valve;0:16:0.076293::23:cv::::Engine oil pressure control valve
221FF8;0:16:0.1:-40:4:::::Battery temperature
22F19D;0:16:0.02::36:::::Engine fuel rate;16:16:0.02::36:::::Vehicle fuel rate
=701/709///
220103;0:8::::c:::63:Odometer unit;8:24::::cv::::Odometer, in the cluster's unit;8:24:::6:v::::Odometer
221614;0:16:::17:c::10000::NC1 speed
221616;0:16:::17:c::10000::Secondary speed
221618;0:16:::17:c::10000::NO speed
22161A;0:16:::17:c::10000::NT speed
221620;7:1:::7:c::::Lock up state
221622;0:16:0.0002441291:::c::::Transmission shift state ratio
221627;0:16:0.00390625:-40:4:cv::176.6667::Transmission fluid pan temperature;0:16:0.00390625:-40:4:cv::::Transmission fluid temperature, pan
221628;0:16:0.00390625:-40:4:c::176.6667::Transmission fluid post-converter temperature
22162A;0:16:0.0019531:-64:13:c::::Transmission belt clamping force sensor
22162B;0:16::::c::::Automatic transmission fluid thermal degradation estimate
221634;0:16:0.00390631::11:c::::Synchronize stroke sensor position
=720/728///
2261B1;0:8:::1:c::100::Fuel level
22DD01;0:24:::6:c::::Odometer, instrument cluster
222A05;0:8:0.01373::12:::::Tire pressure, wheel 1
222A06;0:8:0.01373::12:::::Tire pressure, wheel 2
222A07;0:8:0.01373::12:::::Tire pressure, wheel 3
222A08;0:8:0.01373::12:::::Tire pressure, wheel 4
=745/74D///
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
221739;0:8:::1:c::100::HV battery charge, displayed
=746/74E///
221032;0:8:5::15:s::::Steering wheel angle, v2
=747/74F///
220103;0:8::::c:::63:Odometer unit;8:24::::c::::Odometer, in the cluster's unit
22106E;0:8:0.0005:-12500:32:cv::-12500::Air conditioning power consumption;0:8:0.05::32:cv::::Air conditioning power consumption
221802;16:8:0.5::1:c::::Hybrid battery 1 fan
22180B;0:16:0.003882573:-50:4:c::::Hybrid battery intake air temperature 1;16:16:0.003882573:-50:4:c::::Hybrid battery intake air temperature 2
221814;0:16:0.0039062:-50:4:c::::Battery temperature 01;16:16:0.0039062:-50:4:c::::Battery temperature 02;32:16:0.0039062:-50:4:c::::Battery temperature 03;48:16:0.0039062:-50:4:c::::Battery temperature 04;64:16:0.0039062:-50:4:c::::Battery temperature 05;80:16:0.0039062:-50:4:c::::Battery temperature 06;96:16:0.0039062:-50:4:c::::Battery temperature 07;112:16:0.0039062:-50:4:c::::Battery temperature 08;128:16:0.0039062:-50:4:c::::Battery temperature 09;144:16:0.0039062:-50:4:c::::Battery temperature 10;160:16:0.0039062:-50:4:c::::Battery temperature 11;176:16:0.0039062:-50:4:c::::Battery temperature 12;192:16:0.0039062:-50:4:c::::Battery temperature 13;208:16:0.0039062:-50:4:c::::Battery temperature 14;224:16:0.0039062:-50:4:c::::Battery temperature 15;240:16:0.0039062:-50:4:c::::Battery temperature 16
221819;0:16:0.000042385525:-17.77778:4:cv::::Hybrid battery block 1 average voltage;0:16:0.000076293945::3:cv::::Hybrid battery block 1 average voltage;16:16:0.000042385525:-17.77778:4:cv::::Hybrid battery block 2 average voltage;16:16:0.000076293945::3:cv::::Hybrid battery block 2 average voltage;32:16:0.000042385525:-17.77778:4:cv::::Hybrid battery block 3 average voltage;32:16:0.000076293945::3:cv::::Hybrid battery block 3 average voltage;48:16:0.000042385525:-17.77778:4:cv::::Hybrid battery block 4 average voltage;48:16:0.000076293945::3:cv::::Hybrid battery block 4 average voltage;64:16:0.000042385525:-17.77778:4:cv::::Hybrid battery block 5 average voltage;64:16:0.000076293945::3:cv::::Hybrid battery block 5 average voltage
221824;0:8::-50:4:c::::Battery heater temperature
221825;0:8::-50:4:c::::Hybrid battery heater temperature 2"""
    const val TOYOTA_1 = """=747/74F///
22182E;0:16:0.000076295109::3:c::::HV battery cell #01 voltage;16:16:0.000076295109::3:c::::HV battery cell #02 voltage;32:16:0.000076295109::3:c::::HV battery cell #03 voltage;48:16:0.000076295109::3:c::::HV battery cell #04 voltage;64:16:0.000076295109::3:c::::HV battery cell #05 voltage;80:16:0.000076295109::3:c::::HV battery cell #06 voltage;96:16:0.000076295109::3:c::::HV battery cell #07 voltage;112:16:0.000076295109::3:c::::HV battery cell #08 voltage;128:16:0.000076295109::3:c::::HV battery cell #09 voltage;144:16:0.000076295109::3:c::::HV battery cell #10 voltage;160:16:0.000076295109::3:c::::HV battery cell #11 voltage;176:16:0.000076295109::3:c::::HV battery cell #12 voltage;192:16:0.000076295109::3:c::::HV battery cell #13 voltage;208:16:0.000076295109::3:c::::HV battery cell #14 voltage;224:16:0.000076295109::3:c::::HV battery cell #15 voltage;240:16:0.000076295109::3:c::::HV battery cell #16 voltage;256:16:0.000076295109::3:c::::HV battery cell #17 voltage;272:16:0.000076295109::3:c::::HV battery cell #18 voltage;288:16:0.000076295109::3:c::::HV battery cell #19 voltage;304:16:0.000076295109::3:c::::HV battery cell #20 voltage;320:16:0.000076295109::3:c::::HV battery cell #21 voltage;336:16:0.000076295109::3:c::::HV battery cell #22 voltage;352:16:0.000076295109::3:c::::HV battery cell #23 voltage;368:16:0.000076295109::3:c::::HV battery cell #24 voltage;384:16:0.000076295109::3:c::::HV battery cell #25 voltage;400:16:0.000076295109::3:c::::HV battery cell #26 voltage;416:16:0.000076295109::3:c::::HV battery cell #27 voltage;432:16:0.000076295109::3:c::::HV battery cell #28 voltage;448:16:0.000076295109::3:c::::HV battery cell #29 voltage;464:16:0.000076295109::3:c::::HV battery cell #30 voltage;480:16:0.000076295109::3:c::::HV battery cell #31 voltage;496:16:0.000076295109::3:c::::HV battery cell #32 voltage;512:16:0.000076295109::3:c::::HV battery cell #33 voltage;528:16:0.000076295109::3:c::::HV battery cell #34 voltage;544:16:0.000076295109::3:c::::HV battery cell #35 voltage;560:16:0.000076295109::3:c::::HV battery cell #36 voltage;576:16:0.000076295109::3:c::::HV battery cell #37 voltage;592:16:0.000076295109::3:c::::HV battery cell #38 voltage;608:16:0.000076295109::3:c::::HV battery cell #39 voltage;624:16:0.000076295109::3:c::::HV battery cell #40 voltage;640:16:0.000076295109::3:c::::HV battery cell #41 voltage;656:16:0.000076295109::3:c::::HV battery cell #42 voltage;672:16:0.000076295109::3:c::::HV battery cell #43 voltage;688:16:0.000076295109::3:c::::HV battery cell #44 voltage;704:16:0.000076295109::3:c::::HV battery cell #45 voltage;720:16:0.000076295109::3:c::::HV battery cell #46 voltage;736:16:0.000076295109::3:c::::HV battery cell #47 voltage;752:16:0.000076295109::3:c::::HV battery cell #48 voltage;768:16:0.000076295109::3:c::::HV battery cell #49 voltage;784:16:0.000076295109::3:c::::HV battery cell #50 voltage;800:16:0.000076295109::3:c::::HV battery cell #51 voltage;816:16:0.000076295109::3:c::::HV battery cell #52 voltage;832:16:0.000076295109::3:c::::HV battery cell #53 voltage;848:16:0.000076295109::3:c::::HV battery cell #54 voltage;864:16:0.000076295109::3:c::::HV battery cell #55 voltage;880:16:0.000076295109::3:c::::HV battery cell #56 voltage;896:16:0.000076295109::3:c::::HV battery cell #57 voltage;912:16:0.000076295109::3:c::::HV battery cell #58 voltage;928:16:0.000076295109::3:c::::HV battery cell #59 voltage;944:16:0.000076295109::3:c::::HV battery cell #60 voltage;960:16:0.000076295109::3:c::::HV battery cell #61 voltage;976:16:0.000076295109::3:c::::HV battery cell #62 voltage;992:16:0.000076295109::3:c::::HV battery cell #63 voltage;1008:16:0.000076295109::3:c::::HV battery cell #64 voltage;1024:16:0.000076295109::3:c::::HV battery cell #65 voltage;1040:16:0.000076295109::3:c::::HV battery cell #66 voltage;1056:16:0.000076295109::3:c::::HV battery cell #67 voltage;1072:16:0.000076295109::3:c::::HV battery cell #68 voltage;1088:16:0.000076295109::3:c::::HV battery cell #69 voltage;1104:16:0.000076295109::3:c::::HV battery cell #70 voltage;1120:16:0.000076295109::3:c::::HV battery cell #71 voltage;1136:16:0.000076295109::3:c::::HV battery cell #72 voltage;1152:16:0.000076295109::3:c::::HV battery cell #73 voltage;1168:16:0.000076295109::3:c::::HV battery cell #74 voltage;1184:16:0.000076295109::3:c::::HV battery cell #75 voltage;1200:16:0.000076295109::3:c::::HV battery cell #76 voltage;1216:16:0.000076295109::3:c::::HV battery cell #77 voltage;1232:16:0.000076295109::3:c::::HV battery cell #78 voltage;1248:16:0.000076295109::3:c::::HV battery cell #79 voltage;1264:16:0.000076295109::3:c::::HV battery cell #80 voltage;1280:16:0.000076295109::3:c::::HV battery cell #81 voltage;1296:16:0.000076295109::3:c::::HV battery cell #82 voltage;1312:16:0.000076295109::3:c::::HV battery cell #83 voltage;1328:16:0.000076295109::3:c::::HV battery cell #84 voltage;1344:16:0.000076295109::3:c::::HV battery cell #85 voltage;1360:16:0.000076295109::3:c::::HV battery cell #86 voltage;1376:16:0.000076295109::3:c::::HV battery cell #87 voltage;1392:16:0.000076295109::3:c::::HV battery cell #88 voltage;1408:16:0.000076295109::3:c::::HV battery cell #89 voltage;1424:16:0.000076295109::3:c::::HV battery cell #90 voltage;1440:16:0.000076295109::3:c::::HV battery cell #91 voltage;1456:16:0.000076295109::3:c::::HV battery cell #92 voltage;1472:16:0.000076295109::3:c::::HV battery cell #93 voltage;1488:16:0.000076295109::3:c::::HV battery cell #94 voltage;1504:16:0.000076295109::3:c::::HV battery cell #95 voltage;1520:16:0.000076295109::3:c::::HV battery cell #96 voltage
221D3E;0:16:0.01::5:c::::Full charge capacity 1;16:16:0.01::5:c::::Full charge capacity 2;32:16:0.01::5:c::::Full charge capacity 3;48:16:0.01::5:c::::Full charge capacity 4;64:16:0.01::5:c::::Full charge capacity 5;80:16:0.01::5:c::::Full charge capacity 6;96:16:0.01::5:c::::Full charge capacity 7;112:16:0.01::5:c::::Full charge capacity 8
221F5B;0:8:0.3921569::1:c::::State of charge, battery ECU
221F9A;32:16:0.1::2:cv::::Hybrid battery current;32:16:0.1::2:scv::::Hybrid battery current
225002;8:8:0.5::1:::100.5::Hybrid battery fan 1 duty
225018;0:16:0.00390625:-50:4:::::Hybrid battery temperature 1;16:16:0.00390625:-50:4:::::Hybrid battery temperature 2;32:16:0.00390625:-50:4:::::Hybrid battery temperature 3
225062;0:16:0.00390625:-50:4:::::Hybrid battery inlet air temperature 1;16:16:0.00390625:-50:4:::::Hybrid battery inlet air temperature 2
225070;0:16:0.000076293945::3:::::Hybrid battery block 1 average voltage;16:16:0.000076293945::3:::::Hybrid battery block 2 average voltage;32:16:0.000076293945::3:::::Hybrid battery block 3 average voltage;48:16:0.000076293945::3:::::Hybrid battery block 4 average voltage;64:16:0.000076293945::3:::::Hybrid battery block 5 average voltage
225088;0:8::-50:4:::::Battery heater temperature 1
2250A8;0:8::-50:4:::::Battery heater temperature 2
227A53;16:16:0.015625::3:::::Hybrid battery voltage;32:16:0.1::2:s::::Hybrid battery current
227A76;0:8:0.3921569::1:::::Hybrid battery state of charge
22F19A;16:8:4::3:::::Hybrid battery voltage
=750/758//2A/2A*
2115;0:8:0.01725:-0.5:12:cv::::Tire pressure 1, set 2;0:8:0.01724138:-0.5:13:v::::Front left tire pressure;0:8:0.01724138:-0.5:12:v::::Front left tire pressure, variant 2;8:8:0.01725:-0.5:12:cv::::Tire pressure 2, set 2;8:8:0.01724138:-0.5:13:v::::Front left tire pressure;8:8:0.01724138:-0.5:12:v::::Front right tire pressure, variant 2;16:8:0.01725:-0.5:12:cv::::Tire pressure 3, set 2;16:8:0.01724138:-0.5:13:v::::Front left tire pressure;16:8:0.01724138:-0.5:12:v::::Rear left tire pressure, variant 2;24:8:0.01725:-0.5:12:cv::::Tire pressure 4, set 2;24:8:0.01724138:-0.5:13:v::::Front left tire pressure;24:8:0.01724138:-0.5:12:v::::Rear right tire pressure, variant 2;32:8:0.01725:-0.5:12:cv::::Tire pressure 5, set 2;32:8:0.01724138:-0.5:13:v::::Front left tire pressure;32:8:0.01724138:-0.5:12:v::::Spare tire pressure, variant 2
2116;0:8::-40:4:cv::::Front left tire temperature;0:8::-40:4:cv::150::Front left tire temperature;0:8::-40:4:cv:-20:150::Front left tire temperature;8:8::-40:4:cv::::Front right tire temperature;8:8::-40:4:cv::150::Front right tire temperature;8:8::-40:4:cv:-20:150::Front right tire temperature;16:8::-40:4:cv::::Rear left tire temperature;16:8::-40:4:cv::150::Rear left tire temperature;16:8::-40:4:cv:-20:150::Rear left tire temperature;24:8::-40:4:cv::::Rear right tire temperature;24:8::-40:4:cv::150::Rear right tire temperature;24:8::-40:4:cv:-20:150::Rear right tire temperature;32:8::-40:4:cv::::Spare tire temperature;32:8::-40:4:cv::150::Spare tire temperature;32:8::-40:4:cv:-20:150::Spare tire temperature
2130;0:8:0.01724138:-0.5:12:cv:0:::Front left tire pressure;0:8:0.01724138:-0.5:12:cv::::Front left tire pressure;0:8:0.01724138:-0.5:13:v::::Front left tire pressure;8:8:0.01724138:-0.5:12:cv:0:::Front right tire pressure;8:8:0.01724138:-0.5:12:cv::::Front right tire pressure;8:8:0.01724138:-0.5:13:v::::Front left tire pressure;16:8:0.01724138:-0.5:12:cv:0:::Rear left tire pressure;16:8:0.01724138:-0.5:12:cv::::Rear left tire pressure;16:8:0.01724138:-0.5:13:v::::Front left tire pressure;24:8:0.01724138:-0.5:12:cv:0:::Rear right tire pressure;24:8:0.01724138:-0.5:12:cv::::Rear right tire pressure;24:8:0.01724138:-0.5:13:v::::Front left tire pressure;32:8:0.01724138:-0.5:12:cv:0:::Spare tire pressure;32:8:0.01724138:-0.5:12:cv::::Spare tire pressure;32:8:0.01724138:-0.5:13:v::::Front left tire pressure
221004;0:8::-40:4:cv:-30:100::Front right tire temperature;0:8::-40:4:cv::::Front left tire temperature;0:8::-40:4:cv:-30:::Front left tire temperature;8:8::-40:4:cv:-30:100::Rear right tire temperature;8:8::-40:4:cv::::Front right tire temperature;8:8::-40:4:cv:-30:::Front right tire temperature;16:8::-40:4:cv:-30:100::Front left tire temperature;16:8::-40:4:cv::::Rear left tire temperature;16:8::-40:4:cv:-30:::Rear left tire temperature;24:8::-40:4:cv:-30:100::Rear left tire temperature;24:8::-40:4:cv::::Rear right tire temperature;24:8::-40:4:cv:-30:::Rear right tire temperature;32:8::-40:4:cv:-30:100::Spare tire temperature;32:8::-40:4:cv::::Spare tire temperature;32:8::-40:4:cv:-30:::Spare tire temperature
221005;8:8:0.01671457:-0.3927924:12:cv:0:::Front right tire pressure;8:8:0.01724138:-0.5:12:cv:0:3.8::Front left tire pressure;8:8:0.01724138:-0.5:12:cv::::Tire sensor 1 pressure;24:8:0.01671457:-0.3927924:12:cv:0:::Rear right tire pressure;24:8:0.01724138:-0.5:12:cv:0:3.8::Front right tire pressure;24:8:0.01724138:-0.5:12:cv::::Tire sensor 2 pressure;40:8:0.01671457:-0.3927924:12:cv:0:::Front left tire pressure;40:8:0.01724138:-0.5:12:cv:0:3.8::Rear left tire pressure;40:8:0.01724138:-0.5:12:cv::::Tire sensor 3 pressure;56:8:0.01671457:-0.3927924:12:cv:0:::Rear left tire pressure;56:8:0.01724138:-0.5:12:cv:0:3.8::Rear right tire pressure;56:8:0.01724138:-0.5:12:cv::::Tire sensor 4 pressure;72:8:0.01671457:-0.3927924:12:cv:0:::Spare tire pressure;72:8:0.01724138:-0.5:12:cv:0:3.8::Spare tire pressure;72:8:0.01724138:-0.5:12:cv::::Spare tire pressure
222021;0:8::::c:::69:Tire 1 position;8:8::::c:::69:Tire 2 position;16:8::::c:::69:Tire 3 position;24:8::::c:::69:Tire 4 position
=753/75B///
221022;0:8:0.01378952::12:::::Rear left tire pressure;8:8:0.01378952::12:::::Rear right tire pressure;16:8:0.01378952::12:::::Front right tire pressure;24:8:0.01378952::12:::::Front left tire pressure
221028;0:24::::::::Tire 1 id;24:24::::::::Tire 2 id;48:24::::::::Tire 3 id;72:24::::::::Tire 4 id
=760/768///
222B00;0:1:::7:c::::Parking brake
222B06;0:8:::16:c::200::Front right wheel speed
222B07;0:8:::16:c::200::Front left wheel speed
222B08;0:8:::16:c::200::Rear right wheel speed
222B09;0:8:::16:c::200::Rear left wheel speed
222B0C;0:16::::sc::::Lateral angle, raw count
222B0D;0:16::::c::::Brake hydraulic pressure, raw count
222B11;0:16::::sc::::Lateral acceleration, raw count
22DD01;0:24:::6:c::::Odometer, stability control module
=780/788///
2104;24:8::::c::::Buckle switch, right side;32:8::::c::::Buckle switch, left side
=793/79B///
22D901;8:8:0.25::34:c::::Distance from bumper to target
=7A2/7AA///
2210A6;0:8:0.3921569::1:c::::Accelerator pedal position
2210AB;0:8:::1:c::200::Radiator fan control
2210AE;0:8:0.3921569::1:c::::Canister purge control valve duty cycle
2210B2;0:8:::1:c::::Alternator duty
2210B4;0:8::-50:15:c::::Intake VVT advance angle right
2210B5;0:8::-50:15:c::::Intake VVT advance angle left
2210B6;0:8:0.3921569::1:c::::Oil control valve duty right
2210B7;0:8:0.3921569::1:c::::Oil control valve duty left
2210BE;0:8:0.007803922:::c::::A/F sensor #1
2210DE;0:8:0.784:-100:1:c::::Throttle motor duty
2210E3;0:8:::16:c::::Cruise speed, set
2210E5;0:16:2::6:c::::Odometer
2210EE;0:8:0.3921569::1:c::::Exhaust OCV duty right
2210EF;0:8:0.3921569::1:c::::Exhaust OCV duty left
22110B;0:8::::c::::Roughness monitor #1
22110C;0:8::::c::::Roughness monitor #2
22110D;0:8::::c::::Roughness monitor #3
22110E;0:8::::c::::Roughness monitor #4
221121;0:16:0.25::17:c::::Target engine speed
2211D0;0:8:::15:c::::Knocking signal
22122F;0:8::::c::::Clutch switch
221231;0:8::::c::::Cruise control set/coast switch
221232;0:8::::c::::Cruise control resume/accelerate switch
221233;0:8::::c::::Brake switch
221234;0:8::::c::::Cruise control main toggle switch
22124A;0:8::::c::::Cruise control cancel switch
2212ED;0:16:0.01::36:c::::Mass air flow, average
221314;0:16:0.25::17:c::::Cylinder monitor #1
221315;0:16:0.25::17:c::::Cylinder monitor #2
221316;0:16:0.25::17:c::::Cylinder monitor #3
221317;0:16:0.25::17:c::::Cylinder monitor #4
221321;0:16:0.001::3:c::::Battery terminal voltage
221322;0:32:0.001:-2000:2:c::::Battery charge/discharge current
221323;0:16:0.5:-40:4:c::::Estimated battery temperature
221324;0:16:0.1::1:c::100::Remaining battery capacity
220005;0:8::-40:4:::::Coolant temperature
220023;0:16:10::9:::::Fuel rail pressure
2210A1;0:8:0.02::3:::::Mass airflow sensor voltage
2210A4;0:8:0.256::22:::::Fuel injector #2 pulse width
2210A5;0:16:2::6:::::Odometer
2210B1;0:8::::::::Exhaust gas recirculation steps
2210B3;0:8:0.3921569::1:::::Fuel pump duty
2210E6;0:16:0.01::13:::::Fuel tank air pressure
2210E8;0:8:0.3921569::1:::::Oil supply value, duty right
2210E9;0:8:0.3921569::1:::::Oil supply value, duty left
221118;0:8:::9:::50::Target intake manifold pressure
22111B;0:8::-50:15:::::Exhaust gas recirculation target valve opening angle
22111C;0:8::-50:15:::::Exhaust gas recirculation valve opening angle
22111F;0:8::-40:4:::::Inlet air temperature, after air filter
22112C;0:8::::::::Interior heater
221135;0:8::-128:23:::::12V battery current
221136;0:8::-40:4:::::12V battery temperature
22114B;0:8:5:-40:4:::::Estimated catalyst temperature
221155;0:8:100::6:::::Estimated distance to oil change
221230;0:8::::::::Stop light switch
22124C;0:8::::::::Oil level switch
221251;0:8::::::::Sub fuel pump relay switch
22129C;0:16:10::22:::::Engine starting time
22307A;0:8::-40:4::-34.44444:148.8889::Inlet air temperature
=7A3/7AB///
2210C8;0:8:0.5::1:::::Lock up duty ratio
2210CB;0:8:32::17:::::Turbine speed
2210D2;0:8::-50:4:::::Transmission fluid temperature
=7B0/7B8///
2103;0:8:1.28::16:c::::Front right wheel speed;8:8:1.28::16:c::::Front left wheel speed;16:8:1.28::16:c::::Rear right wheel speed;24:8:1.28::16:c::::Rear left wheel speed
2105;0:8:0.1425882:-18.18:26:c::::Deceleration;8:8:0.1425882:-18.18:26:c::::Deceleration 2
2106;0:8::-128::cv::::Yaw rate, sensor 1;0:8::-128:15:cv::::Yaw rate sensor;8:8::-128::cv::::Yaw rate, sensor 2;8:8::-128:15:cv::::Yaw rate sensor, alternate
2107;0:8:0.01960784::3:c::::Wheel cylinder pressure
211D;1:1:::7:c::::Reservoir warning;2:1:::7:c::::Main idle
211F;0:1:::7:c::::Stop light;1:1:::7:c::::Parking brake
2121;0:8:1.35::16:cv::323.85::Vehicle speed;0:8:1.28::16:cv::::Vehicle speed
213C;0:1:::7:c::::Stop light relay
213D;0:1:::7:c::::Anti-lock brake warning light;1:1:::7:c::::Brake warning light;2:1:::7:c::::Slip indicator light;3:1:::7:c::::Buzzer;6:1:::7:c::::Electronically controlled brake warning light
2142;0:8:1.56906::26:scv::::Front right wheel acceleration;0:8:::26:cv::::Front right wheel acceleration;8:8:1.56906::26:scv::::Front left wheel acceleration;8:8:::26:cv::::Front left wheel acceleration;16:8:1.56906::26:scv::::Rear right wheel acceleration;16:8:::26:cv::::Rear right wheel acceleration;24:8:1.56906::26:scv::::Rear left wheel acceleration;24:8:::26:cv::::Rear left wheel acceleration
2146;0:8:0.02::18:sc::::Zero point of deceleration;8:8:0.02::18:sc::::Zero point of deceleration 2;16:8::-128::cv::::Zero point of yaw rate, degrees/sec;16:8::-128:15:cv::::Zero point of yaw rate
2147;0:8:0.02::18:scv:-2.5:2.5::Lateral g;0:8:0.02::18:scv::::Lateral g;8:8:0.02::18:scv:-2.5:2.5::Longitudinal g;8:8:0.02::18:scv::::Forward and rearward g;16:8::-128:15:cv::::Yaw rate value, degrees/sec;16:8::-128::cv::::Yaw rate value;24:16:0.1:-3276.8:15:c::::Steering wheel angle
2148;0:16:::20:c::::Regenerative request;16:16:::20:c::::Regenerative operation
2158;0:1:::7:c::::Regenerative braking cooperation
215A;0:1:::7:c::::Traction control, status;1:1:::7:c::::Traction control, engine status;2:1:::7:c::::Traction control, brake status;8:1:::7:c::::Front right wheel vehicle stability control status;9:1:::7:c::::Front left wheel vehicle stability control status;10:1:::7:c::::Rear right wheel vehicle stability control status;11:1:::7:c::::Rear left wheel vehicle stability control status
215F;0:1:::7:c::::Front right wheel ABS status;1:1:::7:c::::Front left wheel ABS status;2:1:::7:c::::Rear right wheel ABS status;3:1:::7:c::::Rear left wheel ABS status;6:1:::7:c::::Rear right wheel EBS status;7:1:::7:c::::Rear left wheel EBS status;11:1:::7:c::::Brake assist status;12:1:::7:c::::Predictive brake assist status
21A1;0:8::-128::c::::Zero point of yaw rate
21A3;0:8:::23:c::::Main relay a, solenoid current;8:8:::23:c::::Main relay r solenoid current;16:8:::23:c::::Service contactor solenoid current;24:8:::23:c::::Charge contactor current;32:8:::23:c::::Main connector solenoid current;40:8:::23:c::::Relay control solenoid current
21A6;0:1:::7:c::::Inspection mode
21BC;2:1::::c:::44:Hazard switch history
21BE;0:1:::25:cv::::Front right wheel speed?;0:1:::7:cv::::Front right wheel speed open;1:1:::25:cv::::Front left wheel speed?;1:1:::7:cv::::Front left wheel speed open;2:1:::25:cv::::Rear right wheel speed?;2:1:::7:cv::::Rear right wheel speed open;3:1:::25:cv::::Rear left wheel speed?;3:1:::7:cv::::Rear left wheel speed open;5:1:::25:c::::Yaw rate, error?;6:1:::25:cv::::Deceleration open;6:1:::7:cv::::Deceleration open;8:1:::25:cv::::Master cylinder open;8:1:::7:cv::::Master cylinder open;10:1:::25:cv::::Stroke open;10:1:::7:cv::::Stroke open;12:1:::25:cv::::Front right wheel cylinder open;12:1:::7:cv::::Front right wheel cylinder open;16:1:::25:cv::::Accumulator open;16:1:::7:cv::::Accumulator open;17:1:::25:cv::::Hydraulic valve, communication open;17:1:::7:cv::::HV communication open
221006;0:8::-80:4:cv:-20:100::Master cylinder sensor temperature;0:8::-80:4:cv::::Master cylinder pressure sensor temperature
221024;0:16:0.05625::16:c::::Front right wheel speed
221025;0:16:0.05625::16:c::::Front left wheel speed
221026;0:16:0.05625::16:c::::Rear right wheel speed
221027;0:16:0.05625::16:c::::Rear left wheel speed
221029;0:16:::15:sc::::Steering wheel angle
221045;0:8::::cv:::45:Parking brake actuator status;0:8::::cv:::113:Parking brake actuator status
22104C;0:8:::11:c::::Brake pedal stroke
=7B1/7B9///
220103;0:32::::c::150::Total distance
221003;0:8:1.278431::16:c::150::Front right wheel speed;8:8:1.278431::16:c::150::Front left wheel speed;16:8:1.278431::16:c::150::Rear right wheel speed;24:8:1.278431::16:c::150::Rear left wheel speed
221009;32:16:0.03125::20:sc:-20:150::Real engine torque;48:16:0.1:-3276.8:15:c:-20:150::Steering angle
22100E;0:16:0.001::2:c::::Front axle coupling clutch current;16:16:0.001::2:c::::Rear axle coupling clutch current;32:16:0.001::2:c::::Left coupling clutch current;48:16:0.001::2:c::::Right coupling clutch current
22100F;8:1:::7:c::::Front axle coupling clutch position sensor status;9:1:::7:c::::Rear axle coupling clutch position sensor status
221026;0:16:0.0078125::4:c::100::Coupling temperature
=7B3/7BB///
221004;0:16:1.5::15:sc:-410:410::Steering angle
=7C0/7C8///
2112;2:1:::7:c::::Tail cancel SW;8:1:::7:c::::P-seatbelt buckle SW;15:1:::7:c::::Check engine SW;35:1:::7:c::::Oil pressure switch
2113;0:8:0.1::3:c::::Battery voltage
2121;0:8:::16:c::::Speed
2123;0:8:0.5::4:c::::Engine coolant temperature
2129;0:8:0.5000544::14:cv::79.49365::Fuel level, volume;0:8:0.5::14:cv::::Fuel level, volume;0:8:::14:cv::::Fuel input
2141;0:8:160.9344::6:c::::Distance since oil change
2168;0:8::::c::::Rheostat
21A1;0:8::::c::::Key remind sound
21A7;0:1:::7:c::::Seat belt beep, driver;0:8::::c::::Seat belt beeps;1:1:::7:c::::Seat belt beep, passenger;2:1:::7:c::::Seat belt beep, reminder
21AC;1:1:::35:c::::Reverse beep
221021;0:8:0.1::3:c::20::B+ battery voltage
221022;0:16:0.01::14:c::::Fuel level
21E0;0:8:0.5::14:::::Fuel remaining
221082;0:16:0.01::14:::::Fuel remaining
=7C4/7CC///
2121;0:8:0.25:-6.5:4:c::::Cabin temperature
2122;0:8:0.35:-23.3:4:c::::Ambient air temperature
2124;0:8::::c::::Solar sensor, driver side
2126;0:8:0.35:1.3:4:c::::Engine coolant temperature
2129;0:8:::4:c::::Set temperature, driver side
213C;0:8::::c::::Blower motor speed level
213D;0:8:0.32:-30.8:4:c::::Adjusted ambient temperature
2141;0:8::::c::::Air mix servo target pulse, driver;8:8::::c::::Air mix servo, actual pulse, d
2143;0:8::::c::::Air outlet servo pulse, driver;8:8::::c::::Air outlet servo actual pulse, driver
2144;0:8::::c::::Air inlet damper target pulse;8:8::::c::::Air inlet damper actual pulse
2149;0:16:::17:c::::Compressor speed
214A;0:16:::17:c::::Compressor, target speed
214B;0:8:0.35:-29.7:4:c::::Evaporator fin thermistor
214C;0:16:0.01:-327.68::c::::Evaporator target temperature
2153;0:8:14.71:-456.68:9:c::::Regulator pressure
21AF;0:16:0.01:-327.6667:4:c::::Glass temperature
21B1;0:16:0.001525902::1:c::::Glass humidity
221001;0:16:0.01::4:sc::::Cabin temperature
221002;0:16:0.01::4:sc::::Ambient temperature, climate
221036;0:8::::c::::Climate set point code
221086;0:16::::c::::Electric heater power count
222801;0:8::::c::7::Blower level
21A0;0:8:0.25:-6.5:4:::::Cabin temperature
21EB;0:16:0.01:-327.68:4:::::Glass temperature
=7D0/7D8///
2162;6:1:::7:c::::Parking brake
=7D0/7DA///*
2162;6:1:::7:c::::Parking brake
=7D2/7DA///
220102;0:16::::c::::Key cycle
220103;0:8::::c:::63:Odometer unit;8:24::::c::::Odometer, in the cluster's unit
221002;0:16:0.00122::3:c::::Aux battery voltage
221004;0:8::::c:::70:Drive mode;16:8::-40:4:::::Transaxle oil temperature
221039;16:16:0.001:-32.768::c::::Front/rear motor torque ratio
221040;16:8::-40:4:c::::Transaxle oil temperature
221060;0:8:0.5::1:c::100::Accelerator pedal position
221061;0:8::::c:::71:Shift position
221069;0:16:0.125:-4096:32:c::::Motor regenerative brake torque, requested;16:16:0.125:-4096:32:c::::Motor regenerative brake torque
22106A;0:16:0.125:-4096:32:c::::Rear motor regenerative brake torque, requested;16:16:0.125:-4096:32:c::::Rear motor regenerative brake torque
22106C;8:8:0.5::1:c::100::HV battery charge, maximum;16:8:0.5::1:c::100::HV battery charge, minimum
22106E;0:8:0.05::32:c::::Air conditioning power consumption
221075;0:16:0.01:-327.68:16:c::::Front right wheel speed;16:16:0.01:-327.68:16:c::::Front left wheel speed;32:16:0.01:-327.68:16:c::::Rear right wheel speed;48:16:0.01:-327.68:16:c::::Rear left wheel speed
221076;15:1:::25:c::::Ready to drive
22107E;0:8:0.00122:11.25:3:c::::12V battery voltage before system main relay
221087;8:8::::c:::72:All-wheel drive mode
2210A1;0:16::-32768:17:c::::Motor RPM;48:16:0.125:-4096:20:c::::Motor torque
2210A2;0:16::-32768:17:cv::::Rear motor speed;0:16::-32768:20:cv::::Rear motor torque, requested;48:16:0.125:-4096:20:c::::Rear motor torque
2210A4;0:8::-40:4:c::::Generator inverter temperature
2210A5;0:8::-40:4:c::::Motor inverter temperature;8:8::-40:4:c::::Motor inverter temperature after ignition on;16:8::-40:4:c::::Maximum motor inverter temperature
2210A6;0:8::-40:4:c::::Rear motor inverter, coolant temperature;16:8::-40:4:c::::Motor inverter, maximum temperature
2210A7;0:8::-40:4:c::::Boosting converter temperature, upper;8:8::-40:4:c::::Boosting converter temperature, lower
2210A8;0:8::-40:4:c::::Generator inverter temperature;8:8::-40:4:c::::Generator inverter temperature after ignition on;16:8::-40:4:c::::Maximum generator inverter temperature
2210B0;0:16:0.5::3:c::::Vl-voltage before boosting;16:16:0.5::3:c::::Vh-voltage after boosting
2210B2;0:8::-40:4:c::100::Inverter coolant temperature
221112;0:16:0.0030518::1:c::::Inverter water pump duty
22111C;0:8:0.78125::2:c::::DC-DC converter output current
22111D;0:8:0.07812::3:c::::DC-DC converter low side voltage
22111E;0:16:0.1220703::3:c::::DC-DC converter high side voltage
22111F;0:16:0.1220703::3:c::::DC-DC converter, target voltage before charging
2215E5;0:8:0.5::5:c::::12V battery full charge capacity
2215E8;0:32:0.1::5:c::::12V battery charge, total;32:32:0.1::5:c::::12V battery discharge, total;80:16:::29:c::::Ready-on time, total
2215EE;0:8:0.31448:0.0125:3:c::::12V battery voltage
2215F7;0:16:0.0038147:-125:2:c::::12V battery current
2215F8;0:16:0.1:-40:4:c::::12V battery temperature
221609;0:16:0.1::3:c::100::HV battery charge voltage
221802;0:8:0.1926452:-12500:2:c::::Auxiliary battery current;16:8:0.5::1:c::::Hybrid battery 1 fan
221814;0:16:0.003882573:-50:4:c::::Hybrid battery temperature 1;16:8::-50:4:c::::Hybrid battery temperature 2;32:16:0.003882573:-50:4:c::::Hybrid battery temperature 3
221829;0:8::-50:4:c::::HV battery maximum temperature
22182A;0:8::-50:4:c::::HV battery minimum temperature
221F05;0:8::-40:4:c::::Coolant temperature
221F0D;0:8:::16:c::::Vehicle speed
221F42;0:16:0.001::3:c::::12V battery voltage smoothed
221F46;0:8::-40:4:c::::Ambient temperature
221F49;0:8:0.3921569::1:c::::Accelerator pedal, position 1
221F4A;0:8:0.3921569::1:c::::Accelerator pedal, position 2
221F5B;0:8:0.3921569::1:c::::State of charge
221F9A;16:16:0.015625::3:c::::HV battery voltage;32:16:0.1::2:sc::::HV battery current
221FA6;0:32:0.1::6:c::::Odometer
221093;0:8::-40:4:::::Motor inverter coolant temperature
2210AB;0:8::-40:4:::::Boost converter temperature, upper;8:8::-40:4:::::Boost converter temperature, lower
2210C1;0:8::-40:4:::::Generator inverter temperature
2210CE;0:8::::::::Air conditioning power index
2210D2;16:8::-40:4:::::Generator temperature
2238BF;0:16:0.003814697:-125:2:::::Auxiliary battery current
2238D5;0:16:0.01:-40:4:::::Auxiliary battery temperature
225002;8:8:0.5::1:v::100.5::Hybrid battery fan 1 duty;8:8:0.5::1:v::::Hybrid battery fan 1 duty
225018;0:16:0.00390625:-50:4:::::Hybrid battery temperature 1;16:16:0.00390625:-50:4:::::Hybrid battery temperature 2;32:16:0.00390625:-50:4:::::Hybrid battery temperature 3
2250C2;0:16:0.00390625:-50:4:::::Hybrid battery temperature, minimum
2250E0;0:16:0.00390625:-50:4:::::Hybrid battery temperature, maximum
227A53;16:16:0.015625::3:::::Hybrid battery voltage;32:16:0.1::2:s::::Hybrid battery current
227A76;0:8:0.3921569::1:::::Hybrid battery state of charge
22F19A;16:8:4::3:::::Hybrid battery voltage
=7E0/7E8///
2101;0:1:::7:c::::MIL;0:8:0.3921569::1:c::::Calculated load;0:16::::::::Engine block 2101 word 0, raw;1:7::::c::::Number of emission DTCs;8:16:0.001525902::1:cv::::Vehicle load;8:16:0.3921569::1:cv::::Vehicle load;16:16::::::::Engine block 2101 word 1, raw;24:16:0.01::36:cv::::Mass air flow;24:16:::36:cv::655.35::Mass air flow;32:8:::9:c::::Manifold absolute pressure;32:16::::::::Engine block 2101 word 2, raw;40:8:::9:cv::::Manifold absolute pressure;40:8::-40:4:cv::::Intake air temperature;48:8::-40:4:cv::::Intake air;48:8:::9:cv::::Barometric pressure;48:16::::::::Engine block 2101 word 3, raw;56:8::-40:4:cv::::Ambient temperature;56:8:::9:cv::::Atmospheric pressure;64:8::-40:4:cv::::Coolant temperature;64:8:::9:cv::::Atmosphere pressure;64:16:0.25::17:cv::::Engine speed;64:16::::v::::Engine block 2101 word 4, raw;72:8:::4:cv::215::Coolant temp;72:8::-40:4:cv::::Coolant temp;72:16:0.25::17:c::::Engine speed;80:8:::16:c::::Vehicle speed;80:16:::17:cv::16383::Engine speed;80:16:0.25::17:cv::::Engine speed;80:16::::v::::Engine block 2101 word 5, raw;88:8:::16:c::::Vehicle speed;88:16:::10:c::::Engine run time;96:8:::16:c::::Vehicle speed;96:16:::10:cv::::Engine run time;96:16::::v::::Engine block 2101 word 6, raw;104:8:0.3921569::1:c::::Throttle sensor position;104:16:::10:c::::Engine run time;112:8:0.3921569::1:c::::Throttle sensor position;112:16::::::::Engine block 2101 word 7, raw;120:8:0.3921569::1:c::::Throttle sensor voltage, 1;128:8:0.3921569::1:c::::Throttle sensor voltage, 2;128:16::::::::Engine block 2101 word 8, raw;136:8:0.3921569::1:c::::Accelerator sensor voltage, 1;144:8:0.3921569::1:c::::Accelerator sensor voltage, 2;144:16::::::::Engine block 2101 word 9, raw;152:8:0.3921569::1:cv::::Throttle motor duty;152:8::::cv::::Warm-up cycles since DTCs cleared;160:8:0.3921569::1:cv::::Throttle motor DUTY;160:8::::cv::::Warm-up cycles since DTCs cleared;160:16::::::::Engine block 2101 word 10, raw;168:8::::c::::Warm-up cycles since DTCs cleared;168:16:::21:c::::Time since DTCs cleared;176:8::::c::::Warm-up cycle cleared DTC;176:16:::21:cv::::Time since DTCs cleared;176:16::::v::::Engine block 2101 word 11, raw;184:16:::21:cv::::Time since DTCs cleared;184:16:0.001::3:cv::::Battery voltage;192:16:::21:cv::::Time after DTC cleared;192:16:0.001::3:cv::::Battery voltage;192:16::::v::::Engine block 2101 word 12, raw;200:16:0.001::3:c::::Battery voltage;208:16:::3:cv::65.535::Battery voltage;208:16:0.001::3:cv::::Battery voltage;224:8::-40:4:c::::Engine oil temperature;304:8::-40:4:::::Engine oil temperature
2103;0:8::::c:::73:Fuel system 1 status;8:8::::c:::73:Fuel system 2 status;16:8:0.78125:-100:1:c::::Short FT B1S1;24:8:0.78125:-100:1:c::::Long FT B1S1;32:8:0.78125:-100:1:cv::::Short term fuel trim, bank 2;32:8:::15:cv::::Ignition advance;32:8:0.5:-64:15:cv::::Ignition timing advance;40:8:0.3921569::1:cv::::EVAP purge duty;40:8:0.78125:-100:1:cv::::Long term fuel trim, bank 2;48:8:0.5:-64:15:c::::Ignition timing advance
2104;0:8:0.3921569::1:c::::Calculated engine load;0:16:0.000030365454:::c::::Target air-fuel ratio;16:16:0.000030365454:::c::::Air-fuel equivalence ratio, bank 1 sensor 1;32:16:0.0001219196::3:c::::Air-fuel sensor voltage, bank 1 sensor 1;48:16:0.000030365454:::c::::Air-fuel ratio, bank 2 sensor 1;64:16:0.00390625:-128:23:cv::::Air fuel sensor current, bank 1 sensor 1;64:16:::23:cv::127.99::Air-fuel sensor current, bank 1 sensor 1;64:16:0.0001219196::3:cv::::Air-fuel sensor voltage, bank 2 sensor 1;80:8:0.005::3:c::::O2S, bank 1 sensor 2;96:16:0.00390625:-128:23:c::::Air-fuel sensor current, bank 1 sensor 1;128:16:0.00390625:-128:23:c::::Air-fuel sensor current, bank 2 sensor 1;144:8:0.005::3:c::::Oxygen sensor voltage, bank 1 sensor 2;160:8:0.005::3:c::::O2S, bank 2 sensor 2
2105;0:8::-40:4:c::::Engine coolant temperature;16:16:0.1:-40:4:c::::Catalyst temperature, bank 1 sensor 1;32:16:0.1:-40:4:c::::Catalyst temperature B1S2;48:16:0.1:-40:4:c::::Catalyst temperature, bank 1 sensor 2
2106;0:1:::7:c::::MIL;0:8:0.78125:-100:1:c::::Short term fuel trim, bank 1;1:7::::c::::Number of emission DTC;13:1:::25:cv::::Complete parts monitor available?;13:1:::7:cv::::Complete parts monitor_avail;14:1:::25:cv::::Fuel system monitor available?;14:1:::7:cv::::Fuel system monitor_avail;15:1:::25:cv::::Misfire monitor available?;15:1:::7:cv::::Misfire monitor_avail;16:1:::25:cv::::EGR/VVT monitor available?;16:1:::7:cv::::EGR/VVT monitor_avail;17:1:::25:cv::::O2S heater monitor available?;17:1:::7:cv::::O2S heater monitor_avail;18:1:::25:cv::::O2S monitor available?;18:1:::7:cv::::O2S monitor_avail;19:1:::25:cv::::A/C monitor available?;19:1:::7:cv::::A/C monitor_avail;20:1:::25:cv::::2nd air monitor available?;20:1:::7:cv::::2nd air monitor_avail;21:1:::25:cv::::EVAP monitor available?;21:1:::7:cv::::EVAP monitor_avail;22:1:::25:cv::::Heated catalyst monitor available?;22:1:::7:cv::::Heated catalyst monitor_avail;23:1:::25:cv::::Catalyst monitor available?;23:1:::7:cv::::Catalyst monitor_avail;24:1:::25:cv::::EGR/VVT monitor incomplete?;24:1:::7:cv::::EGR/VVT monitor_incmpl;25:1:::25:cv::::O2S heater monitor incomplete?;25:1:::7:cv::::O2S heater monitor_incmpl;26:1:::25:cv::::O2S monitor incomplete?;26:1:::7:cv::::O2S monitor_incmpl;27:1:::25:cv::::A/C monitor incomplete?;27:1:::7:cv::::A/C monitor_incmpl;28:1:::25:cv::::2nd air monitor incomplete?;28:1:::7:cv::::2nd air monitor_incmpl;29:1:::25:cv::::EVAP monitor_icmpl;29:1:::7:cv::::EVAP monitor_icmpl;30:1:::25:cv::::Heated catalyst monitor incomplete?;30:1:::7:cv::::Heated catalyst monitor_incmpl;31:1:::25:cv::::Catalyst monitor incomplete?;31:1:::7:cv::::Catalyst monitor_incmpl;48:16:::6:c::::MIL ON run distance;64:16:::21:c::::Running time from MIL ON
2107;0:8:0.7809804:-100:1:c::::Long-term fuel trim, bank 1
210D;0:8:::16:c::::Vehicle speed
210E;0:8:0.5:-64:15:c::::Ignition advance
210F;0:8::-40:4:c::::Intake air temperature
2110;0:16:0.01::36:c::::Mass air flow
2111;0:8:0.3921569::1:c::::Throttle position
2114;0:8:0.004996078::3:c::::Oxygen sensor voltage, bank 1 sensor 1
2121;0:8:::16:c::::Cruise control speed;0:16:::6:c::::Distance traveled with MIL on;8:8:::16:c::::Cruise control speed;16:8:0.4:-51.2::c::::Requested driving force;24:1:::7:c::::Cruise control, on;25:1:::25:c::::Cruise control, activated?;26:1:::7:c::::Cruise control indicator;28:1:::25:c::::Cruise control ready?;30:1:::7:c::::Cruise control, main switch;32:1:::7:c::::Cruise control stop light switch 1;33:1:::7:c::::Cruise control stop light switch 2;35:1:::7:c::::Resume/accelerate switch;36:1:::7:c::::Coast switch;37:1:::7:c::::Cancel switch
2124;0:16:0.000030517578:::c::::Oxygen sensor 1 equivalence ratio;2:1:::7:c::::Communication with HV;4:1:::7:c::::Communication with brake;5:1:::7:c::::Communication with air conditioner;6:1::::c::::Communication with valvematic;16:16:0.0001220703::3:c::::Oxygen sensor 1 voltage
2125;4:1::::c::::Power steering;5:1::::c::::Stop light;6:1::::c::::Cruise control live brake cancel;11:1::::c::::Starter signal;12:1::::c::::Starter control;16:1::::c::::Electrical load signal 1;17:1::::c::::Electrical load signal 2;24:1::::c::::Shift SW status, parking;25:1::::c::::Shift SW status, reverse;26:1::::c::::Shift SW status, neutral;27:1::::c::::Shift SW status, drive;32:1::::c::::Sports mode selection;33:1::::c::::Sports shift up;34:1::::c::::Sports shift down;42:1::::c::::Pattern switch;53:1::::c::::Neutral position;61:1::::c::::TC;64:1:::7:c::::A/C compressor
2128;0:24:::6:c::::Odometer;0:32::::c::::Engine computer block 28 raw value
212E;0:8:0.3921569::1:c::::Evaporative purge duty
2131;0:16:0.009765625::15:c::::Valvematic current angle
2137;0:8:0.6247059:-40::c::::Initial engine coolant temperature;8:8:0.625:-40:4:c::::Initial intake air temperature;16:16:0.03125:-1024:15:c::::Knock correct learn value;32:16:0.03125048:-1024:15:c::::Knock adjust;48:16:0.03125048:-1024:15:c::::Knock feedback;64:16:0.006103516::1:cv::::Evaporative purge flow;64:16::::cv::::Evaporative purge flow, raw count;80:16:10::21:c::::IG OFF elapsed time;96:16:::6:c::::Dist battery cable disconnect;120:1::::c::::Immobilizer communication on;121:1:::7:c::::Fuel cut;125:1::::c::::Closed throttle position switch on;127:1::::c::::Fuel cut TAU on
2139;3:1::::c::::Acoustic control induction system vacuum switching valve on;11:1::::c::::Evaporative purge vacuum switching valve on;14:1::::c::::Fuel pump/speed status on;22:1::::c::::Variable valve timing control status 1 on;30:1::::c::::Torque converter and TE1 on;34:1::::c::::Electric fan motor on;46:1::::c::::Accessory relay on;47:1::::c::::Starter relay on
213A;0:16:0.009765625::15:c::::Valvematic, target angle;16:16:0.006103516::1:cv::::Purge cut vacuum switching valve duty;16:16::::cv::::Purge cut vacuum switching valve duty, raw count;24:16:0.006103516::1:c::::Purge cut vacuum switching valve duty, 2013 and earlier;32:16:0.006103516::1:cv::::A/F heater duty bank 1 sensor 1;32:16::::cv::::A/F heater duty bank 1 sensor 1, raw count;40:16:0.006103516::1:c::::A/F heater duty bank 1 sensor 1, 2013 and earlier;48:16:0.000076295109::2:c::::O2 heater current val bank 1 sensor 2;56:16:0.000076295109::2:c::::O2 heater current val bank 1 sensor 2, 2013 and earlier;68:1::::c::::O2 heater b1s2_active;76:1::::c::::O2 heater b1s2_active, 2013 and earlier
213C;0:16:0.00000003125::14:cv::0.002::Injection volume per 10 injections, cylinder 1;0:16:0.00000003125::14:cv::::Injection volume per 10 injections, cylinder 1;0:16::::cv::2.047::Injection volume, cylinder 1;16:16:0.001::22:cv::::Injection duration for cylinder 1;16:16::::cv::::Injection duration for cylinder 1;32:8:0.390625:-50:1:cv::::Total fuel trim, bank 1;32:8::::cv::0.496::Total fuel trim 1
213E;0:16:0.1:-40:4:c::::Catalyst temperature, bank 1 sensor 2, variant 2
2141;0:8:0.01953125::3:c::::Throttle sensor open position 1;8:8:0.01953125::3:c::::Throttle sensor open position 2;16:8:0.4882812::15:c::::Accelerator fully close learn 1;24:8:0.4882812::15:c::::Accelerator fully close learn 2;32:8:0.01953125::3:c::::Throttle position command;40:16:0.006103516::1:c::::Accelerator position;56:16:0.001220703::3:c::::+BM voltage;72:8:0.01953125::3:c::::Accelerator sensor out, number 1;80:8:0.01953125::3:c::::Accelerator sensor out, number 2;88:8:0.01953125::3:c::::Throttle position, number 1;96:8:0.01953125::3:c::::Throttle position, number 2;104:8:0.01953125::3:c::::Throttle require position;112:8:0.01953125::3:c::::Throttle fully close learn;120:8:::1:c::::Throttle motor duty, open;128:8:::1:c::::Throttle motor duty, close;136:8:0.078125::2:c::::Throttle motor current;144:1::::c::::System guard on;145:1::::c::::Open side malfunction on;146:1::::c::::Actuator power supply on;148:1::::c::::Accelerator idle position on;149:1::::c::::Throttle idle position on
2142;0:16:0.003814755:-125:2:c::::Battery current;16:16:::4:c::6513.5::Battery temperature;32:16:0.001220703::3:c::::Alt voltage - non active test;48:16:0.001220703::3:c::::Alt voltage - active test;64:16:0.006103516::1:c::::Alternator output duty
2144;0:16:0.006102083::1:cv::::Variable valve timing aim angle 1;0:16::::cv::::Variable valve timing aim angle 1, raw count;16:16:0.006102083::1:c::::Variable valve timing oil control valve duty 1;32:16:0.009764248::15:c::::Variable valve timing change angle 1
2145;8:8:25::17:c::::Misfire RPM;16:8:0.015625:::c::::Misfire load;24:8::::c::::Cylinder #1 misfire count;32:8::::c::::Cylinder #2 misfire count;40:8::::c::::Cylinder #3 misfire count;48:8::::c::::Cylinder #4 misfire count;56:8::::c::::All cylinders misfire count;64:8::::c::::Cylinder #6 misfire count;64:16::::c::::Ignition trigger count;72:8::::c::::All cylinders misfire count;80:8::-128:1:c::::Misfire margin;80:16::::c::::Ignition trigger count;96:8::-128:1:c::::Misfire margin
2147;0:8::::c::::Exhaust gas recirculation step position
2149;0:16:0.25:::c::::Requested engine torque;16:8:25::17:c::::High voltage, target engine speed;24:16::-32768:20:c::::Actual engine torque;40:8:::10:c::::Engine run time, up to 255 sec. only;48:8:0.1::10:c::::Request engine run time;56:8:0.1::10:c::::Judge time engine ignition;64:8:0.1::10:c::::Judge time engine output;72:16:0.001220691:::c::::Idle speed control learning value, l/s;88:1:::7:c::::Engine independent control;89:1:::7:c::::Request warm-up;90:1:::7:c::::Racing operation;91:1:::7:c::::Engine independent;92:1:::7:c::::Fuel cut for engine stop request;93:1:::7:c::::Idle speed control learning
2151;0:16:10::22:c::::Engine starting time;16:16:0.78125::17:c::::Engine speed, starter off;32:1:::7:c::::Immobilizer fuel cut;33:7::::c::::Starter count;40:16:0.01::6:c::::Previous trip distance;56:8::-40:4:c::::Variable valve timing oil temperature;64:8::-40:4:c::::Intake air temperature, previous trip;72:8::-40:4:c::::Engine oil temperature;80:8::-40:4:c::::Engine oil temperature, previous trip;88:8::-40:4:c::::Ambient temperature for A/C;96:8::-40:4:c::::Ambient temperature, previous trip;104:16:0.007629395::15:c::::Throttle position;120:16:0.001220703:::c::::Idle speed control flow;136:16:0.007629395::15:c::::Idle speed control position;168:16:0.001220703:-40::c::::Idle speed control feedback;184:16:0.001220703:-40::c::::Idle speed control learning value;200:16:0.001220703:-40::c::::Electric load feedback;216:16:0.001220703:-40::c::::Air conditioner feedback;232:1:::7:c::::Neutral range status;233:1:::7:c::::Neutral control;234:1:::7:c::::Low revolution control;235:1:::7:c::::Variable valve timing advance fail;236:1:::7:c::::Low revolution for engine start;237:1:::7:c::::Engine start hesitation
2152;0:8:0.0625::15:c::::Idle spark advance control 1;8:8:0.0625::15:c::::Idle spark advance control 2;16:8:0.0625::15:c::::Idle spark advance control 3;24:8:0.0625::15:c::::Idle spark advance control 4;32:16:0.78125::17:c::::Minimum engine speed;48:16:0.001220703:-40::c::::Engine stall control FB flow;64:16:1.048828:::c::::Fuel cut time
2154;0:16:0.78125::17:c::::Engine speed of cylinder 1;16:16:0.78125::17:c::::Engine speed of cylinder 2;32:16:0.78125::17:c::::Engine speed of cylinder 3;48:16:0.78125::17:c::::Engine speed of cylinder 4;64:16:0.78125::17:c::::Average engine speed of all cylinders
2181;0:8:50::17:c::::Turbine speed;8:16:0.000076295109::3:c::::Turbine speed sensor voltage;24:8:50::17:c::::Input shaft speed;32:8:50::17:c::::Output shaft speed;40:16:0.000076295109::3:c::::Output speed sensor voltage
2182;0:16:0.00390625:-40:4:c::::Transmission temperature, pan;16:16:0.00390625:-40:4:c::::Transmission temperature, torque converter
2183;1:1::::c::::Transmission oil pressure calibration, complete;2:1::::c::::G sensor calibration, complete;8:16:0.001220703::3:c::::G sensor learning value
2185;0:8::::cv::20::Gear;0:8::::cv::::Gear, variant;8:1:::7:c::::Torque converter lock-up
21B2;0:16:0.03125048:-64:15:c::::Knock adjust;16:16:0.03125048:-64:15:c::::Knock feedback
21BD;0:8:50::17:c::::Transmission output shaft speed
21BE;0:8:40::9:c::::Continuously variable transmission oil pressure
21C1;104:8::::c::::Cylinder number;120:8::::c::::Destination;128:8::1900::c::::Model year
21CD;0:8:1.000051:-128.0066:20:c::::ICE, actual torque
21D3;8:8:::16:c::::Cruise control speed;25:1:::7:c::::Cruise control on
21D9;0:16:0.00390625:-40:4:c::::Transmission fluid temperature, variant 14;24:8::-40:4:c::::Transmission fluid temperature, variant 21;32:16:0.00390625:-40:4:c::::Transmission fluid temperature, variant 5;48:16:0.00390625:-40:4:c::::Transmission fluid temperature, variant 8
21DA;0:8::::c::::Current gear
21E1;0:8::::c::::Codes, include history
21E3;0:1::::c::::Check mode on;2:1::::c::::Vehicle speed sensor test result, incomplete;5:1::::c::::Misfire test result, incomplete;7:1:::7:c::::OXS1, A/FS2 test result, incomplete;15:1::::c::::A/F test results 1, incomplete
21E4;0:8:0.1278431::22:c::::Injector pulse width
21E6;1:1:::7:c::::Idle control;2:1:::7:c::::Air conditioning compressor;9:1:::7:c::::Fuel cut
21E7;0:8::::c::::Exhaust gas recirculation valve step
21F3;0:8:0.128::22:c::::Fuel injection timing;16:8:0.128::22:c::::Injector pulse width
220202;0:8::::c::::Number of DTCs
220301;0:16:0.0009765625::3:c::5::Manifold absolute pressure sensor voltage
220316;0:16:0.003051758::1:c::100::Intake camshaft solenoid duty cycle
220317;0:16:0.003051758::1:c::100::Exhaust camshaft solenoid duty cycle
220318;0:16:0.0625::15:sc:-50:60::Intake camshaft timing, actual
220319;0:16:0.0625::15:c::50::Exhaust camshaft timing, actual
220324;0:16:0.004887586::3:c::5::High pressure fuel rail sensor voltage
22032B;0:8:0.5::1:c::100::Accelerator pedal position
22035F;0:16:0.0009765625::3:c::1::Rear O2 voltage
220393;0:16:0.02000001::12:c::68.9476::A/C compressor pressure
2203BA;0:16:0.004887585::3:c::5::Ambient air temperature sensor voltage
2203BD;0:16:0.0001220703:::sc::3.9::Closed loop lambda correction
2203DC;0:16:0.1::12:c::241.3166::High pressure fuel pressure desired
2203E8;0:16:0.000061035156:::scv:-1:1::Octane adjust ratio;0:16:0.000061035156:::sv::1::Octane adjust ratio
2203EC;0:16:0.001953125::15:sc::::Ignition correction, cylinder 1
22057D;0:8:0.5:-40:4:c::::Ambient temperature, alternate
220700;0:8::::c::::Intake temperature fault
220914;0:16:0.001::3:c::::APP sensor 1 voltage
220915;0:16:0.001::3:c::::APP sensor 2 voltage
220917;0:16:0.001::3:c::::Throttle position 1 voltage
220918;0:16:0.001::3:c::::Throttle position 2 voltage
22091A;0:16:0.001953125::15:c::::Throttle control desired
22093C;0:16:0.001953125::15:c::::Throttle position actual
22099B;0:8:::7:c::1::A/C compressor, state
2210A3;0:8:0.256::22:c::::Fuel injection 1 pulse width
2210E5;0:16:2::6:c::::Odometer
2210E7;0:8::-40:4:c::::Engine oil temperature
2210EC;0:8::-50:15:c::::Exhaust VVT retard angle right
2210ED;0:8::-50:15:c::::Exhaust VVT retard angle left
221166;0:16:0.003051758::1:c::100::Evaporative purge
221279;0:8:0.02::3:::::Main accelerator sensor;0:16:0.004887586::3:c::5::Intake temperature sensor voltage
221310;0:16:0.01:-40:4:c::::Engine oil temperature
2216E8;0:16:0.003051804::1:c::::Generator field coil control duty
2216E9;0:16:0.125::3:c::::Generator output voltage
221E1F;0:8::::c::6::Gear, engaged
229800;0:16:0.0009765625::3:sc::5::A/C compressor pressure sensor voltage
22DD01;0:24:::6:c::::Odometer
22F404;0:8:0.3921569::1:c::::Engine load
22F406;0:8:0.78125:-100:1:c::::Fuel trim, short term
22F407;0:8:0.78125:-100:1:c::::Fuel trim, long term
22F40B;0:8:0.01000009::12:c::2.482114::Manifold pressure
22F40C;0:16:0.25::17:c::::Engine speed
22F40D;0:8:::16:c::::Vehicle speed
22F40F;0:8::-40:4:c::::Intake temperature, alternate
22F41F;0:16:::10:c::::Engine run time
22F421;0:16:::6:c::::Distance with MIL
22F42F;0:8:0.3921569::1:c::::Fuel level
22F430;0:8::::c::::Warm-ups since DTC clear
22F431;0:16:::6:c::::Distance since DTC clear
22F43C;0:16:0.1:-40:4:c::::Catalyst temperature
22F443;0:16:0.3921569::1:c::::Engine load, actual
2138;40:16:0.001:-32.768:9:::::Catalyst differential pressure;56:16:0.01:-327.68:9:::::Differential pressure correction;72:8:2::1:::100::Diesel particulate filter accumulation level;96:16:0.01:-327.68::::::Exhaust fuel addition feedback;112:8::::::::Regeneration state
213D;0:16:0.001::22:::::Pilot 1 injection duration;16:16:0.001::22:::::Pilot 2 injection duration;32:16:0.001::22:::::Main injection duration;48:16:0.001::22:::::After injection duration;64:16:0.0078125:-210:15:::::Pilot 1 injection timing, crank angle;80:16:0.0078125:-210:15:::::Pilot 2 injection timing, crank angle;96:16:0.0078125:-210:15:::::After injection timing, crank angle;120:8:0.078125:-10:13:::::Injection feedback, cylinder 1;128:8:0.078125:-10:13:::::Injection feedback, cylinder 2;136:8:0.078125:-10:13:::::Injection feedback, cylinder 3;144:8:0.078125:-10:13:::::Injection feedback, cylinder 4;152:16:0.01953125::13:::::Injection volume;272:16:0.001::22:::::Pre injection duration;288:16:0.0078125:-210:15:::::Pre injection timing, crank angle
21DD;7:1:::37:::::Continuously variable transmission learning complete
21ED;0:8:0.6235294::4:::::Exhaust gas recirculation temperature
220005;0:8::-40:4:::::Coolant temperature
22002F;0:8:0.3921569::1:::::Fuel level
220307;0:16:0.003051758::1:::100::Low pressure fuel pump commanded duty cycle
220415;0:16:::9:s::::Engine oil pressure
22101E;0:16::::::::Trip counter
221155;0:8:100::6:::::Estimated distance to oil change
2211BE;0:8::::::::Intake VVT cleaning self-recovery counter
2211BF;0:8::::::::Exhaust VVT cleaning self-recovery counter
22122F;0:8:0.3921569::1:::::Clutch pedal position
221233;0:8:0.3921569::1:::::Brake pedal position
221275;0:8:0.08::3:::::Throttle motor voltage
221276;0:8:0.02::3:::::Sub throttle sensor
221277;0:8:0.02::3:::::Main throttle sensor
221278;0:8:0.02::3:::::Sub accelerator sensor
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
221352;0:8:0.3921569::1:::::Split ratio of fuel injection 1
221353;0:8:0.3921569::1:::::Split ratio of fuel injection 2
221354;0:8:0.3921569::1:::::Split ratio of fuel injection 3
221355;0:8:0.3921569::1:::::Split ratio of fuel injection 4
221357;0:16:0.004::22:::::Direct fuel injection time 1
221358;0:16:0.004::22:::::Direct fuel injection time 2
221359;0:16:0.004::22:::::Direct fuel injection time 3
22135A;0:16:0.004::22:::::Direct fuel injection time 4
22F462;0:8::-125:1:::100::Actual engine percent torque
22F463;0:16:::20:::::Engine reference torque
22F4A6;0:32:0.1::6:::::Vehicle odometer
=7E1/7E9///
2182;0:16:0.00390625:-40:4:c::::Transmission fluid temperature, variant 10;16:16:0.00390625:-40:4:c::::Transmission fluid temperature, variant 11
21D9;0:16:0.00390625:-40:4:c::::Transmission fluid temperature, variant 14;24:8::-40:4:c::::Transmission fluid temperature, variant 21;32:16:0.00390625:-40:4:c::::Transmission fluid temperature, variant 9;48:16:0.00390625:-40:4:c::::Transmission fluid temperature, variant 12
21DA;0:8:12750::17:c::6::Torque converter turbine wheel speed
221E1C;0:16:0.0625::4:c::3871.111::Transmission temperature
221067;0:8:32::17:::::Turbine speed
2211CB;0:16:32::17:::::Turbine revolution speed
=7E2/7EA///
2101;0:8:0.3921569::1:c::::Calculated load_7e2;8:8:::9:c::::Manifold air pressure_7e2;16:8::-40:4:c::::Intake air temperature_7e2;24:8::-40:4:c::::Ambient temperature;32:8:::9:c::::Atmosphere pressure_7e2;40:8::-40:4:c::::Engine coolant temperature_7e2;48:16:0.25::17:c::::Engine speed_7e2;64:8:::16:c::::Vehicle speed_7e2;72:16:::10:c::::Engine run time;88:8:0.3921569::1:c::::Throttle position;96:8:0.3921569::1:c::::Accelerator pedal position 1;104:8:0.3921569::1:c::::Accelerator pedal position 2;112:8::::c::::DTC clear warm up;120:16:::6:c::::DTC clear run distance;136:16::::c::::DTC clear min, raw count;152:16:0.001::3:c::::+B;168:8:0.3921569::1:c::::State of charge, all bat
2121;0:8:::16:c::::Cruise control vehicle speed;8:8:::16:c::::Cruise control remembered vehicle speed;24:1:::7:c::::Cruise operation status;25:1:::7:c::::Cruise control;35:1:::7:c::::Cruise resume and accelerate switch;36:1:::7:c::::SET/COAST switch;37:1:::7:c::::Cancel switch
2141;0:8:0.01952941::3:c::::Shift sensor main;8:8:0.01952941::3:c::::Shift sensor sub;16:8:0.01952941::3:c::::Shift sensor select main;24:8:0.01952941::3:c::::Shift sensor select sub;32:8::-40::c::::Auxiliary battery temperature;40:16:0.25::17:c::::Engine rev, sensor;56:8:0.3137207::3:c::::Park position switch terminal voltage
2161;0:8::-40:4:c::::MG1 temperature;8:8::-40:4:c::::MG1 temperature at ignition on;16:8::-40:4:c::::MG1 temperature max;24:16::-32768:17:c::::MG1 revolution
2162;0:8::-40:4:c::::MG2 temperature;8:8::-40:4:c::::MG2 temperature at ignition on;16:8::-40:4:c::::MG2 temperature max;24:16::-32768:17:c::::MG2 revolution
2167;0:16:0.125:-4096:20:c::::MG1 torque;16:16:0.125:-4096:20:c::::MG1 torque execution value;32:8::::c::::MG1 control mode, pwm=0,variable pwm=1,rectangular wave=2
2168;0:16:0.125:-4096:20:c::::MG2 torque;16:16:0.125:-4096:20:c::::MG2 torque execution value;32:8::::c::::MG2 control mode, pwm=0,variable pwm=1,rectangular wave=2
2170;0:8::-40:4:c::::Inverter MG1 temperature;8:8::-40:4:c::::Inverter MG1 temperature at ignition on;16:8::-40:4:c::::Inverter MG1 temperature max;24:1:::7:c::::MG1 gate status
2171;0:8::-40:4:c::::Inverter MG2 temperature;8:8::-40:4:c::::Inverter MG2 temperature at ignition on;16:8::-40:4:c::::Inverter MG2 temperature max;24:1:::7:c::::MG2 gate status
2174;0:8::-40:4:c::::Boost converter temperature, upper;8:8::-40:4:c::::Boost converter temperature, lower;16:8::-40:4:c::::Boost converter temperature at ignition on;24:8::-40:4:c::::Boost converter temperature max;32:1:::7:c::::Converter gate status;33:1:::7:c::::Input over-voltage to converter;34:1:::7:c::::Input over-voltage to inverter;40:16:0.5::3:c::::Vl-voltage before boosting;56:16:0.5::3:c::::Vh-voltage after boosting
2175;1:1:::7:c::::Prohibit DC/DC converter signal;2:1:::7:c::::A/C gate status;3:1:::7:c::::Water pump running;8:16:::17:c::::Inverter water pump revolution;24:8::-40::cv::::Inverter coolant temperature;24:8::-40:4:cv::::Inverter coolant temperature
2178;0:1:::7:c::::MG1 inverter shutdown;1:1:::7:c::::MG1 inverter fail;8:1:::7:c::::MG2 inverter shutdown;9:1:::7:c::::MG2 inverter fail
2179;0:16:0.006102083::1:c::::DC/DC converter, target pulse duty;16:8:6.25::1:c::::Water pump run control duty;24:1:::7:c::::Converter shutdown;25:1:::7:c::::Converter fail
217C;0:8:50::43:c::::MG1 carrier frequency;8:8:50::43:c::::MG2 carrier frequency
217D;0:8:0.5::1:c::::Boost ratio;8:8::::c::::Converter carrier frequency, 9.55khz=0,9.13khz=1,8.71khz=2,8.29khz=3,7;16:8:50:::cv::::Air conditioning consumption power, w;16:8:50::30:cv::::A/C electric power
2181;0:16:0.001220569::3:c::::Battery block 1 voltage;16:16:0.001220569::3:c::::Battery block 2 voltage;32:16:0.001220569::3:c::::Battery block 3 voltage;48:16:0.001220569::3:c::::Battery block 4 voltage;64:16:0.001220569::3:c::::Battery block 5 voltage;80:16:0.001220569::3:c::::Battery block 6 voltage;96:16:0.001220569::3:c::::Battery block 7 voltage;112:16:0.001220569::3:c::::Battery block 8 voltage;128:16:0.001220569::3:c::::Battery block 9 voltage;144:16:0.001220569:::cv::::Battery block 10 voltage, raw count;144:16:0.001220569::3:cv::::HV battery block 10 voltage;160:16:0.001220569::3:c::::Battery block 11 voltage;176:16:0.001220569::3:c::::Battery block 12 voltage;192:16:0.001220569::3:c::::Battery block 13 voltage;208:16:0.001220569::3:c::::Battery block 14 voltage;224:16:0.001219196:-40:3:cv::::Auxiliary battery voltage;224:16:0.001220569::3:cv::::Battery block 15 voltage;240:16:0.1::3:cv::::Battery block 16 voltage;240:16:0.001220569::3:cv::::Battery block 16 voltage;256:16:0.001220569::3:c::::Battery block 17 voltage;272:16:0.001219196:-40:3:c::::Auxiliary battery voltage
2187;0:16:0.003904784:-50:4:c::::High voltage battery intake air temperature;16:16:0.003904784:-50:4:c::::Battery temperature TB1;32:16:0.003904784:-50:4:c::::Battery temperature TB2;48:16:0.003904784:-50:4:c::::Battery temperature TB3
218A;0:16:0.01:-327.68:2:cv::::Power resource current;0:16:10:-327.68:23:v::::Power resource IB
218E;0:8:0.5::1:c::::Cooling fan 0;8:1:::7:c::::Cooling fan relay status
2192;0:16:0.001220569::3:c::::Battery block, minimum voltage;16:8::1::cv::::Battery block number with, minimum voltage;16:8::::cv::::HV battery weakest block;24:16:0.001220569::3:c::::Battery block, maximum voltage;40:8::1::cv::::Battery block number with, maximum voltage;40:8::::cv::::HV battery strongest block;48:8::::c::::Number of battery blocks;56:16::::c::::Accumulated time of battery low;72:16::::c::::Accumulated time of DC inhibit;88:16::::c::::Accumulated time of battery too high;104:16::::c::::Accumulated time of hot temperature
2195;0:8:0.001::33:cv::::Internal resistance R01;0:8:::40:cv::::HV battery block 1 internal resistance;8:8:0.001::33:cv::::Internal resistance R02;8:8:::40:cv::::HV battery block 2 internal resistance;16:8:0.001::33:cv::::Internal resistance R03;16:8:::40:cv::::HV battery block 3 internal resistance;24:8:0.001::33:cv::::Internal resistance R04;24:8:::40:cv::::HV battery block 4 internal resistance;32:8:0.001::33:cv::::Internal resistance R05;32:8:::40:cv::::HV battery block 5 internal resistance;40:8:0.001::33:cv::::Internal resistance R06;40:8:::40:cv::::HV battery block 6 internal resistance;48:8:0.001::33:cv::::Internal resistance R07;48:8:::40:cv::::HV battery block 7 internal resistance;56:8:0.001::33:cv::::Internal resistance R08;56:8:::40:cv::::HV battery block 8 internal resistance;64:8:0.001::33:cv::::Internal resistance R09;64:8:::40:cv::::HV battery block 9 internal resistance;72:8:0.001::33:cv::::Internal resistance R10;72:8:::40:cv::::HV battery block 10 internal resistance;80:8:0.001::33:cv::::Internal resistance R11;80:8:::40:cv::::HV battery block 11 internal resistance;88:8:0.001::33:cv::::Internal resistance R12;88:8:::40:cv::::HV battery block 12 internal resistance;96:8:0.001::33:cv::::Internal resistance R13;96:8:::40:cv::::HV battery block 13 internal resistance;104:8:0.001::33:cv::::Internal resistance R14;104:8:::40:cv::::HV battery block 14 internal resistance;112:8:0.001::33:c::::Internal resistance R15;120:8:0.001::33:c::::Internal resistance R16;128:8:0.001::33:c::::Internal resistance R17
2198;0:16:10:-327680:23:cv::::Battery pack current;0:16:0.01:-327.68:2:cv::::HV battery current;16:8:0.5:-64::cv::::High voltage battery charge control, kw;16:8:0.5:-64:32:cv::::HV battery discharge power limit;24:8:0.5:-64::cv::::High voltage battery discharge control, kw;24:8:0.5:-64:32:cv::::HV battery charge power limit;32:8:0.5::1:c::::Delta SOC;40:8:0.5::1:cv::::SOC at ignition on;40:8:0.5::1:cv::100::HV battery charge at ignition on;48:8:0.5::1:cv::::SOC max;48:8:0.5::1:cv::100::HV battery charge, maximum;56:8:0.5::1:cv::::SOC min;56:8:0.5::1:cv::100::HV battery charge, minimum"""
    const val TOYOTA_2 = """=7E2/7EA///
219B;0:8::::c::::Engine control module control mode, driving control mode=1,current sen;8:8::::c::::Cooling fan mode 1;16:1:::7:c::::Standby blower request status;24:8:0.01952941::3:c::::Short circuit wave highest value
21C1;120:8::::c::::Destination code;102811536:8::::::::Model code_7e2, raw count;695928576:8::::::::Engine code, P410, raw count
21C3;0:16::-16383:17:cv::::Motor generator 2 speed;0:16:::17:cv::::MG2 rpm;16:16:0.125:-500:20:cv::::Motor generator 2 torque;16:16:::20:cv::::MG2 torque;32:8:4::20:c::::Regenerative brake torque;32:16:::17:c::::MG1 rpm;40:8:4::20:c::::Regenerative brake torque requested;48:16::-16383:17:cv::::Motor generator 1 speed;48:16:::20:cv::::MG1 torque;64:16:0.125:-500:20:cv::::Motor generator 1 torque;64:16:::32:cv::::Request power;80:16:10::30:c::::Power request;96:16:::17:c::::Target engine speed;112:8:0.392::1:c::::State of charge;112:16:::17:c::::Engine speed;136:8:4:-512:20:c::::Master cylinder torque;144:8:0.392::1:c::::HV battery charge, hybrid control;152:8:320::30:c::::HV battery discharge power limit;160:8::-50:4:c::::MG1 inverter temperature;168:8::-50:4:c::::MG2 inverter temperature;176:8::-50:4:c::::MG1 temperature;184:8::::cv::::Drive condition;184:8::-50:4:cv::::MG2 temperature;192:8::-50:4:c::::Motor generator 1 inverter temperature;192:24:::32:c::::Power resource KW;200:8::-50:4:c::::Motor generator 2 inverter temperature;208:8::-50:4:c::::Motor temperature 2;216:8::-50:4:c::::Motor temperature 1;224:8:2::3:c::::Power resource voltage;240:8:2:-256:2:cv::::Power resource current;240:8:4::20:cv::::Regenerative brake torque;248:8:0.01960784::3:c::::Shift sensor main voltage;256:8:0.01960784::3:c::::Shift sensor sub voltage;264:8:0.01960784::3:c::::Shift select sensor main voltage;272:8:0.01960784::3:c::::Shift select sensor sub voltage;280:8:0.01960784::3:c::::Shift position sensor voltage
21C4;0:1:::7:c::::Loading condition;5:1:::7:c::::Driving pattern 3;6:1:::7:c::::Driving pattern 2;7:1:::7:c::::Driving pattern 1;8:1:::7:c::::Check mode;9:1:::7:c::::Engine stop requested;10:1:::7:c::::Engine idle requested;11:1:::7:c::::Main battery charging requested;12:1:::7:c::::Climate control engine run requested;13:1:::7:c::::Engine stop inhibit requested;14:1:::7:c::::Air conditioning requested;15:1:::7:c::::Engine warm-up requested;16:8:0.392::1:c::::Accelerator pedal position;16:16:::17:::::MGR rpm;24:8:2::3:c::::Boost converter input voltage;32:8:2::3:c::::Boost converter output voltage;32:16:::20:::::MGR torque;40:8::-50:4:c::::Boost converter temperature;48:8:0.706::15:cv::::Crank position;48:8::-50:4:v::::MGR inverter temperature;56:8::-50:4:::::MGR temperature;61:1:::7:c::::System main relay 3;62:1:::7:c::::System main relay 2;63:1:::7:c::::System main relay 1;64:1:::7:c::::Motor generator 1 inverter gate;64:16:::1:::::Rear torque ratio;65:1:::7:c::::Motor generator 2 inverter gate;66:1:::7:c::::Boost converter gate;67:1:::7:c::::Air conditioning inverter gate;69:1:::7:c::::Smart key;71:1:::7:c::::Boost converter carrier frequency;72:8:4:-512:20:c::::Motor generator 2 torque executed;80:8:4:-512:20:c::::Motor generator 1 torque executed;88:8:0.01960784::3:cv::::Short circuit wave highest value;88:8:2::3:v::::Vl-vage before boosting;96:8:3::3:::::Vh-vage after boosting;104:8::-50:4:::::Converter temperature;112:8:0.392::1:c::::Boost converter pressure ratio;120:8:0.01960784::32:c::::Air conditioning power consumption;192:8:4::20:::::Rear regen brake torque
21D3;0:8:::16:c::::Cruise control set speed;8:8:0.3922::1:c::::Cruise control throttle opening;16:1:::7:c::::Shift in drive;17:1:::7:c::::Cruise control active;18:1:::7:c::::Cruise control indicator;21:1:::7:c::::Cruise control ready;23:1:::7:c::::Cruise control main switch;26:1:::7:c::::Cruise control cancel switch;27:1:::7:c::::Cruise control set switch;28:1:::7:c::::Cruise control resume switch;29:1:::7:c::::Stop light switch 1, main processor;30:1:::7:c::::Stop light switch 2, sub processor;31:1:::7:c::::Stop light switch 1, sub processor
21E1;0:8::::c::::Number of current code;8:8::::c::::Number of history code
2120;24:8::-40:4:::::Ambient temperature;168:8:0.3921569::1:::::Hybrid battery state of charge
214B;0:8:0.5::1:::::Cooling fan 1 duty cycle;8:8:0.5::1:::::Cooling fan 2 duty cycle
2151;0:16:0.01:-327.68:2:::::Hybrid battery current
2186;0:8::-40:4:::::Motor temperature 1;24:16::-32768:17:::::Motor generator 2 speed
2194;0:8::-40:4:::::Motor generator 1 temperature
2196;0:8::-40:4:::::Rear inverter temperature;16:8::-40:4:::::Rear inverter temperature, maximum
219C;24:8::-40:4:::::Converter temperature, maximum;56:16:0.5::3:::::Hybrid battery voltage
21A4;24:16::-32768:17:::::Motor generator 1 speed
21B4;0:8::-40:4:::::Motor generator 2 temperature
21BC;8:16:::17:::::Inverter water pump speed
21C2;154160:8::::::::Engine control module code, raw count
21CE;8:16::::::::Battery pack, current value;24:16:::3:::::Battery block 1 voltage;40:16:::3:::::Battery block 2 voltage;56:16:::3:::::Battery block 3 voltage;72:16:::3:::::Battery block 4 voltage;88:16:::3:::::Battery block 5 voltage;104:16:::3:::::Battery block 6 voltage;120:16:::3:::::Battery block 7 voltage;136:16:::3:::::Battery block 8 voltage;152:16:::3:::::Battery block 9 voltage;168:16:::3:::::Battery block 10 voltage;184:16:::3:::::Battery block 11 voltage;200:16:::3:::::Battery block 12 voltage;216:16:::3:::::Battery block 13 voltage;232:16:::3:::::Battery block 14 voltage;248:16:::3:::::Battery block 15 voltage
21CF;64:16:::4:::::Temperature of battery 1;80:16:::4:::::Temperature of battery 2;96:16:::4:::::Temperature of battery 3;112:16:::4:::::Temperature of battery 4;128:16:::4:::::Temperature of battery 5;144:16:::4:::::Temperature of battery 6;160:16:::4:::::Temperature of battery 7;176:16:::4:::::Temperature of battery 8
21D0;120:8:::44:::::Internal resistance 1;128:8:::44:::::Internal resistance 2;136:8:::44:::::Internal resistance 3;144:8:::44:::::Internal resistance 4;152:8:::44:::::Internal resistance 5;160:8:::44:::::Internal resistance 6;168:8:::44:::::Internal resistance 7;176:8:::44:::::Internal resistance 8;184:8:::44:::::Internal resistance 9;192:8:::44:::::Internal resistance 10;200:8:::44:::::Internal resistance 11;208:8:::44:::::Internal resistance 12;216:8:::44:::::Internal resistance 13;224:8:::44:::::Internal resistance 14;232:8:::44:::::Internal resistance 15
21E4;0:16:0.125:-4096:20:::::Rear motor torque
=7E3/7EB///
21CE;0:8:0.5::1:c::::HV battery charge;8:16:0.01:-327.68:2:c::::HV battery current;24:16:0.01:-327.68:3:c::::HV battery block 1 voltage;40:16:0.01:-327.68:3:c::::HV battery block 2 voltage;56:16:0.01:-327.68:3:c::::HV battery block 3 voltage;72:16:0.01:-327.68:3:c::::HV battery block 4 voltage;88:16:0.01:-327.68:3:c::::HV battery block 5 voltage;104:16:0.01:-327.68:3:c::::HV battery block 6 voltage;120:16:0.01:-327.68:3:c::::HV battery block 7 voltage;136:16:0.01:-327.68:3:c::::HV battery block 8 voltage;152:16:0.01:-327.68:3:c::::HV battery block 9 voltage;168:16:0.01:-327.68:3:c::::HV battery block 10 voltage;184:16:0.01:-327.68:3:c::::HV battery block 11 voltage;200:16:0.01:-327.68:3:c::::HV battery block 12 voltage;216:16:0.01:-327.68:3:c::::HV battery block 13 voltage;232:16:0.01:-327.68:3:c::::HV battery block 14 voltage
21CF;0:16:0.01:-327.68:4:c::::HV battery intake air temperature;16:8:0.2:-25.6:3:c::::HV battery fan motor voltage;24:8:0.2:-25.6:3:c::::Auxiliary battery voltage;32:8::-64:32:c::::HV battery charge power limit;40:8::-64:32:c::::HV battery discharge power limit;48:8:0.01::1:c::::HV battery charge spread;64:8::::c::::HV battery fan speed;80:16:0.01:-327.68:4:c::::HV battery temperature 1;96:16:0.01:-327.68:4:c::::HV battery temperature 2;112:16:0.01:-327.68:4:c::::HV battery temperature 3
21D0;0:8::::c::::HV battery block count;8:16:::10:c::::HV battery low charge time;24:16:::10:c::::HV battery DC inhibit time;40:16:::10:c::::HV battery high charge time;56:16:::10:c::::HV battery hot temperature time;72:16:0.01:-327.68:3:c::::HV battery block voltage, lowest;88:8::::c::::HV battery block with the lowest voltage;96:16:0.01:-327.68:3:c::::HV battery block voltage, highest;112:8::::c::::HV battery block with the highest voltage;120:8:::40:c::::HV battery block 1 internal resistance;128:8:::40:c::::HV battery block 2 internal resistance;136:8:::40:c::::HV battery block 3 internal resistance;144:8:::40:c::::HV battery block 4 internal resistance;152:8:::40:c::::HV battery block 5 internal resistance;160:8:::40:c::::HV battery block 6 internal resistance;168:8:::40:c::::HV battery block 7 internal resistance;176:8:::40:c::::HV battery block 8 internal resistance;184:8:::40:c::::HV battery block 9 internal resistance;192:8:::40:c::::HV battery block 10 internal resistance;200:8:::40:c::::HV battery block 11 internal resistance;208:8:::40:c::::HV battery block 12 internal resistance;216:8:::40:c::::HV battery block 13 internal resistance;224:8:::40:c::::HV battery block 14 internal resistance
211F;0:16:::10:::::Engine on time since power up"""
}
