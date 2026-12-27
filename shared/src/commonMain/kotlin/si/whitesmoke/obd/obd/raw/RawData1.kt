package si.whitesmoke.obd.obd.raw

// USTVARJENO samodejno – ne urejaj ročno.
// Vir: OBDb (https://github.com/OBDb), licenca CC BY-SA 4.0 (https://creativecommons.org/licenses/by-sa/4.0/). Podatki so združeni
// po skupinah znamk, pretvorjeni v metrične enote in zapisani v drugi obliki. TA DATOTEKA je zato pod licenco CC BY-SA 4.0,
// ne pod Apache 2.0 kot ostala koda (glej NOTICE).

internal object RawData1 {
    const val VAG_2 = """=7E1/7E9///
22380F;0:16:::17:scv::::Output shaft 2;0:16:::17:slcv::::Output shaft 2
223816;0:8::-2::cv::::Current gear;0:8::-1::cv::::Current gear;0:8::::v:::127:Current gear
22381A;0:8::::c::::Air conditioning compressor shutdown requirement
22381D;0:16:0.01::12:lc::::Oil pressure actual
22381E;0:16:0.1::23:lc::::Oil pressure actual current
223820;0:16:0.01::12:lc::::Transmission part 1 pressure commanded
223821;0:16:0.01::12:lc::::Transmission part 1 pressure actual
223823;0:16:0.01::12:lc::::Transmission part 2 pressure commanded
223824;0:16:0.01::12:lc::::Transmission part 2 pressure actual
223826;0:16:0.1::23:lc::::Transmission part 1 valve current commanded
223827;0:16:0.1::23:lc::::Transmission part 1 valve current actual
22382A;0:16:0.1::23:lc::::Transmission part 2 valve current commanded
22382B;0:16:0.1::23:lc::::Transmission part 2 valve current actual
22382E;0:16:0.05::20:slc::::Specified torque clutch 1
223832;0:16:0.01::1:lc::100::Actual position clutch 1 duty cycle factor 1
223833;0:16:0.01::1:cv::100::Actual position clutch 1 duty cycle factor 2;0:16:0.01::1:lcv::100::Actual position clutch 1 duty cycle factor 2
223834;0:16:0.1::23:slc::::Clutch 1 valve current specified
223835;0:16:0.1::23:slc::::Clutch 1 valve current actual
223838;0:16:0.05::20:slc::::Specified torque clutch 2
223839;0:16:0.05::20:slc::::Clutch 2 actual torque
22383B;0:16:0.01::1:cv::100::Actual position clutch 2 duty cycle factor 1;0:16:0.01::1:lcv::100::Actual position clutch 2 duty cycle factor 1
22383C;0:16:0.01::1:cv::100::Actual position clutch 2 duty cycle factor 2;0:16:0.01::1:lcv::100::Actual position clutch 2 duty cycle factor 2
22383D;0:16:0.1::23:slc::::Clutch 2 valve current specified
22383E;0:16:0.1::23:slc::::Clutch 2 valve current actual
223841;0:24:::6:::::Odometer, mileage 1;0:32:0.1::6:lcv::::Odometer;0:32:0.1::6:cv::::Odometer;0:32:::6:lv::::Odometer (TCM #1)
223852;0:16:0.01::11:slc::::Actual position of gear positioner a
22385A;0:16:0.01::11:slc::::Actual position of gear positioner b
223862;0:16:0.01::11:slc::::Actual position of gear positioner c
22386A;0:16:0.01::11:slc::::Actual position of gear positioner d
223871;0:16:::17:lc::7000::Specified idle RPM
22387F;0:16::::lc::::Clutch 1 temperature protection warning 1 quantity
223880;0:16::::lc::::Clutch 1 temperature protection warning 2 quantity
223881;0:16::::lc::::Clutch 1 temperature protection overheat protection 1 quantity
223883;0:16::::lc::::Clutch 2 temperature protection warning 1 quantity
223884;0:16::::lc::::Clutch 2 temperature protection warning 2 quantity
223885;0:16::::lc::::Clutch 2 temperature protection overheat protection 1 quantity
223887;0:32:0.1::6:lcv::::Odometer #2;0:32:0.1::6:cv::::Odometer, transmission module
223888;0:8:::1:c::100::Driving time ecological
223889;0:8:::1:c::100::Driving time sporty
22388A;0:8:::1:c::100::Driving time manual
22388B;0:16::::lc::::Drive cycles counter
22388C;0:16::::lc::::Ignition cycles
22388D;0:8:0.005::2:c::::Lower adapted coupling point clutch 1 from kiss point adaptation
22388E;0:8:0.005::2:c::::Lower adapted coupling point clutch 2 from kiss point adaptation
22388F;0:8:0.005::2:c::::Upper adapted coupling point clutch 1 from microslip adaptation
223890;0:8:0.005::2:c::::Upper adapted coupling point clutch 2 from microslip adaptation
2238AA;0:16:0.01::11:slc::::Clutch 2 adaptation clutch end position open
2238AB;0:16:0.01::11:slc::::Clutch 2 adaptation clutch end position closed
2238AE;0:16:0.01::11:slc::::Clutch 1 adaptation basic characteristics point 0 position
2238AF;0:16:0.01::11:slc::::Clutch 1 adaptation basic characteristics point 1 position
2238B2;0:8::::sc::::Centrifugal oil temperature
2238BF;0:16:::4:sc::::Transmission fluid temperature 2
2238C0;0:16::::c::::Launch control counter, clutch 1
2238EA;0:16:0.01::12:slc::::Clutch 2 actual pressure
2238EB;0:16:0.01::12:slc::::Clutch 1 actual pressure
2238EC;0:16:0.01::12:slc::::Clutch 1 commanded pressure
2238ED;0:16:0.01::12:slc::::Clutch 2 commanded pressure
2238F1;0:16::::c::::Launch control counter, variant 2
2238FA;0:16:0.01::11:slc::::Clutch 2 adaptation basic characteristics point 0 position
2238FB;0:16:0.01::11:slc::::Clutch 2 adaptation basic characteristics point 1 position
2238FC;0:16:0.01::11:slc::::Clutch 2 adaptation basic characteristics point 2 position
2238FD;0:16:0.01::11:slc::::Clutch 2 adaptation basic characteristics point 3 position
2238FE;0:16:0.01::11:slc::::Clutch 1 adaptation clutch end position open
2238FF;0:16:0.01::11:slc::::Clutch 1 adaptation clutch end position closed
224E76;0:8:0.2::2:c::::Aux. hydraulic pump, current
2251A6;0:8::-40:4:c::::Aux. hydraulic pump internal temperature
2251A7;0:8:0.1::3:c::::Aux. hydraulic pump voltage
227000;0:16:0.01::11:slc::::Clutch 1 adaptation basic characteristics point 2 position
227001;0:16:0.01::11:slc::::Clutch 1 adaptation basic characteristics point 3 position
22704E;0:8::-50:4:c::::Transmission fluid temperature, calculated
22704F;0:8::-50:4:c::::Automatic transmission fluid temperature, lifetime max
227050;0:8::-2:4:cv::::Selected gear;0:8::-2::cv::::Selected gear
227051;0:8::-55:4:c::::Transmission fluid temperature, modeled maximum reached
227053;0:8:::20:c::::Torque converter torque loss
227064;0:16:::20:c::::Engine torque
227078;0:8::::c::::Torque converter lockup clutch status
227084;0:8:10::13:sc::::Fill pressure, clutch a
227085;0:8::::c::::Adaptation counter, clutch a
227086;0:8:2::22:sc::::Fast fill time, clutch a
227087;0:8::::c::::Adaptation counter, fast fill time, clutch a
227088;0:8:10::13:sc::::Fill pressure, clutch b
227089;0:8::::c::::Adaptation counter, clutch b
22708A;0:8:2::22:sc::::Fast fill time, clutch b
22708B;0:8::::c::::Adaptation counter, fast fill time, clutch b
22708C;0:8:10::13:sc::::Fill pressure, clutch c
22708D;0:8::::c::::Adaptation counter, clutch c
22708E;0:8:2::22:sc::::Fast fill time, clutch c
22708F;0:8::::c::::Adaptation counter, fast fill time, clutch c
227090;0:8:10::13:sc::::Fill pressure, clutch d
227091;0:8::::c::::Adaptation counter, clutch d
227092;0:8:2::22:sc::::Fast fill time, clutch d
227093;0:8::::c::::Adaptation counter, fast fill time, clutch d
227094;0:8:10::13:sc::::Fill pressure, clutch e
227095;0:8::::c::::Adaptation counter, clutch e
227096;0:8:2::22:sc::::Fast fill time, clutch e
227097;0:8::::c::::Adaptation counter, fast fill time, clutch e
2270D1;0:8::::c::::Shift process, target gear;8:8::::c::::Shift process, selected gear
2270D6;0:8:32::17:c::::Aux. hydraulic pump RPM
2270E0;0:16::-1:17:scv::7000::Input shaft speed 1;0:16::-1:17:sv::::Input shaft speed 1
2270E1;0:16::-1:17:scv::7000::Input shaft speed 2;0:16::-1:17:sv::::Input shaft speed 2
22F40D;0:8:::16:c::::Vehicle speed
22F449;0:8:0.3921569::1:c::::Accelerator pedal position
223815;0:8:::::::126:Shift mode
22948C;0:16:::20:s::::Engine torque, transmission computer
22A002;0:16:0.25::17:::::Transmission input speed
22A008;0:8::-40:4:::::Transmission fluid temperature
22A022;0:16:0.25::17:::::Transmission output speed
22A06A;0:8::-2::::::Current gear code
=7E5/7ED///
22028C;0:8:0.3921569::1:cv::::HV battery charge;0:8:::1:v::100::HV battery state of charge
221801;0:16:0.1::3:c::::HV battery voltage
22180A;0:16:0.1::3:c::::HV battery voltage, measurement 2
22180B;0:16:0.1::3:c::::HV battery voltage, measurement 3
221818;0:16:0.1::3:c::::HV battery voltage, measurement 4
22181B;0:16:0.1::3:c::::HV battery voltage, measurement 5
221850;0:8::::c::::HV battery module 1 id;8:16:0.0001::3:c::6.5::HV battery module 1 cell 1 voltage;24:8:::1:c::100::HV battery module 1 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 1 cell 2 voltage;80:8:::1:c::100::HV battery module 1 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 1 cell 3 voltage;136:8:::1:c::100::HV battery module 1 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 1 cell 4 voltage;192:8:::1:c::100::HV battery module 1 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 1 cell 5 voltage;248:8:::1:c::100::HV battery module 1 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 1 cell 6 voltage;304:8:::1:c::100::HV battery module 1 cell 6 state of charge
221851;0:8::::c::::HV battery module 2 id;8:16:0.0001::3:c::6.5::HV battery module 2 cell 1 voltage;24:8:::1:c::100::HV battery module 2 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 2 cell 2 voltage;80:8:::1:c::100::HV battery module 2 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 2 cell 3 voltage;136:8:::1:c::100::HV battery module 2 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 2 cell 4 voltage;192:8:::1:c::100::HV battery module 2 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 2 cell 5 voltage;248:8:::1:c::100::HV battery module 2 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 2 cell 6 voltage;304:8:::1:c::100::HV battery module 2 cell 6 state of charge
221852;0:8::::c::::HV battery module 3 id;8:16:0.0001::3:c::6.5::HV battery module 3 cell 1 voltage;24:8:::1:c::100::HV battery module 3 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 3 cell 2 voltage;80:8:::1:c::100::HV battery module 3 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 3 cell 3 voltage;136:8:::1:c::100::HV battery module 3 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 3 cell 4 voltage;192:8:::1:c::100::HV battery module 3 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 3 cell 5 voltage;248:8:::1:c::100::HV battery module 3 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 3 cell 6 voltage;304:8:::1:c::100::HV battery module 3 cell 6 state of charge
221853;0:8::::c::::HV battery module 4 id;8:16:0.0001::3:c::6.5::HV battery module 4 cell 1 voltage;24:8:::1:c::100::HV battery module 4 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 4 cell 2 voltage;80:8:::1:c::100::HV battery module 4 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 4 cell 3 voltage;136:8:::1:c::100::HV battery module 4 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 4 cell 4 voltage;192:8:::1:c::100::HV battery module 4 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 4 cell 5 voltage;248:8:::1:c::100::HV battery module 4 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 4 cell 6 voltage;304:8:::1:c::100::HV battery module 4 cell 6 state of charge
221854;0:8::::c::::HV battery module 5 id;8:16:0.0001::3:c::6.5::HV battery module 5 cell 1 voltage;24:8:::1:c::100::HV battery module 5 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 5 cell 2 voltage;80:8:::1:c::100::HV battery module 5 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 5 cell 3 voltage;136:8:::1:c::100::HV battery module 5 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 5 cell 4 voltage;192:8:::1:c::100::HV battery module 5 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 5 cell 5 voltage;248:8:::1:c::100::HV battery module 5 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 5 cell 6 voltage;304:8:::1:c::100::HV battery module 5 cell 6 state of charge
221855;0:8::::c::::HV battery module 6 id;8:16:0.0001::3:c::6.5::HV battery module 6 cell 1 voltage;24:8:::1:c::100::HV battery module 6 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 6 cell 2 voltage;80:8:::1:c::100::HV battery module 6 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 6 cell 3 voltage;136:8:::1:c::100::HV battery module 6 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 6 cell 4 voltage;192:8:::1:c::100::HV battery module 6 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 6 cell 5 voltage;248:8:::1:c::100::HV battery module 6 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 6 cell 6 voltage;304:8:::1:c::100::HV battery module 6 cell 6 state of charge
221856;0:8::::c::::HV battery module 7 id;8:16:0.0001::3:c::6.5::HV battery module 7 cell 1 voltage;24:8:::1:c::100::HV battery module 7 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 7 cell 2 voltage;80:8:::1:c::100::HV battery module 7 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 7 cell 3 voltage;136:8:::1:c::100::HV battery module 7 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 7 cell 4 voltage;192:8:::1:c::100::HV battery module 7 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 7 cell 5 voltage;248:8:::1:c::100::HV battery module 7 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 7 cell 6 voltage;304:8:::1:c::100::HV battery module 7 cell 6 state of charge
221857;0:8::::c::::HV battery module 8 id;8:16:0.0001::3:c::6.5::HV battery module 8 cell 1 voltage;24:8:::1:c::100::HV battery module 8 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 8 cell 2 voltage;80:8:::1:c::100::HV battery module 8 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 8 cell 3 voltage;136:8:::1:c::100::HV battery module 8 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 8 cell 4 voltage;192:8:::1:c::100::HV battery module 8 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 8 cell 5 voltage;248:8:::1:c::100::HV battery module 8 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 8 cell 6 voltage;304:8:::1:c::100::HV battery module 8 cell 6 state of charge
221858;0:8::::c::::HV battery module 9 id;8:16:0.0001::3:c::6.5::HV battery module 9 cell 1 voltage;24:8:::1:c::100::HV battery module 9 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 9 cell 2 voltage;80:8:::1:c::100::HV battery module 9 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 9 cell 3 voltage;136:8:::1:c::100::HV battery module 9 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 9 cell 4 voltage;192:8:::1:c::100::HV battery module 9 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 9 cell 5 voltage;248:8:::1:c::100::HV battery module 9 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 9 cell 6 voltage;304:8:::1:c::100::HV battery module 9 cell 6 state of charge
221859;0:8::::c::::HV battery module 10 id;8:16:0.0001::3:c::6.5::HV battery module 10 cell 1 voltage;24:8:::1:c::100::HV battery module 10 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 10 cell 2 voltage;80:8:::1:c::100::HV battery module 10 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 10 cell 3 voltage;136:8:::1:c::100::HV battery module 10 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 10 cell 4 voltage;192:8:::1:c::100::HV battery module 10 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 10 cell 5 voltage;248:8:::1:c::100::HV battery module 10 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 10 cell 6 voltage;304:8:::1:c::100::HV battery module 10 cell 6 state of charge
22185A;0:8::::c::::HV battery module 11 id;8:16:0.0001::3:c::6.5::HV battery module 11 cell 1 voltage;24:8:::1:c::100::HV battery module 11 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 11 cell 2 voltage;80:8:::1:c::100::HV battery module 11 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 11 cell 3 voltage;136:8:::1:c::100::HV battery module 11 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 11 cell 4 voltage;192:8:::1:c::100::HV battery module 11 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 11 cell 5 voltage;248:8:::1:c::100::HV battery module 11 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 11 cell 6 voltage;304:8:::1:c::100::HV battery module 11 cell 6 state of charge
22185B;0:8::::c::::HV battery module 12 id;8:16:0.0001::3:c::6.5::HV battery module 12 cell 1 voltage;24:8:::1:c::100::HV battery module 12 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 12 cell 2 voltage;80:8:::1:c::100::HV battery module 12 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 12 cell 3 voltage;136:8:::1:c::100::HV battery module 12 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 12 cell 4 voltage;192:8:::1:c::100::HV battery module 12 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 12 cell 5 voltage;248:8:::1:c::100::HV battery module 12 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 12 cell 6 voltage;304:8:::1:c::100::HV battery module 12 cell 6 state of charge
22185C;0:8::::c::::HV battery module 13 id;8:16:0.0001::3:c::6.5::HV battery module 13 cell 1 voltage;24:8:::1:c::100::HV battery module 13 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 13 cell 2 voltage;80:8:::1:c::100::HV battery module 13 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 13 cell 3 voltage;136:8:::1:c::100::HV battery module 13 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 13 cell 4 voltage;192:8:::1:c::100::HV battery module 13 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 13 cell 5 voltage;248:8:::1:c::100::HV battery module 13 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 13 cell 6 voltage;304:8:::1:c::100::HV battery module 13 cell 6 state of charge
22185D;0:8::::c::::HV battery module 14 id;8:16:0.0001::3:c::6.5::HV battery module 14 cell 1 voltage;24:8:::1:c::100::HV battery module 14 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 14 cell 2 voltage;80:8:::1:c::100::HV battery module 14 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 14 cell 3 voltage;136:8:::1:c::100::HV battery module 14 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 14 cell 4 voltage;192:8:::1:c::100::HV battery module 14 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 14 cell 5 voltage;248:8:::1:c::100::HV battery module 14 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 14 cell 6 voltage;304:8:::1:c::100::HV battery module 14 cell 6 state of charge
22185E;0:8::::c::::HV battery module 15 id;8:16:0.0001::3:c::6.5::HV battery module 15 cell 1 voltage;24:8:::1:c::100::HV battery module 15 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 15 cell 2 voltage;80:8:::1:c::100::HV battery module 15 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 15 cell 3 voltage;136:8:::1:c::100::HV battery module 15 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 15 cell 4 voltage;192:8:::1:c::100::HV battery module 15 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 15 cell 5 voltage;248:8:::1:c::100::HV battery module 15 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 15 cell 6 voltage;304:8:::1:c::100::HV battery module 15 cell 6 state of charge
22185F;0:8::::c::::HV battery module 16 id;8:16:0.0001::3:c::6.5::HV battery module 16 cell 1 voltage;24:8:::1:c::100::HV battery module 16 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 16 cell 2 voltage;80:8:::1:c::100::HV battery module 16 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 16 cell 3 voltage;136:8:::1:c::100::HV battery module 16 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 16 cell 4 voltage;192:8:::1:c::100::HV battery module 16 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 16 cell 5 voltage;248:8:::1:c::100::HV battery module 16 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 16 cell 6 voltage;304:8:::1:c::100::HV battery module 16 cell 6 state of charge
221860;0:8::::c::::HV battery module 17 id;8:16:0.0001::3:c::6.5::HV battery module 17 cell 1 voltage;24:8:::1:c::100::HV battery module 17 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 17 cell 2 voltage;80:8:::1:c::100::HV battery module 17 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 17 cell 3 voltage;136:8:::1:c::100::HV battery module 17 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 17 cell 4 voltage;192:8:::1:c::100::HV battery module 17 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 17 cell 5 voltage;248:8:::1:c::100::HV battery module 17 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 17 cell 6 voltage;304:8:::1:c::100::HV battery module 17 cell 6 state of charge
221861;0:8::::c::::HV battery module 18 id;8:16:0.0001::3:c::6.5::HV battery module 18 cell 1 voltage;24:8:::1:c::100::HV battery module 18 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 18 cell 2 voltage;80:8:::1:c::100::HV battery module 18 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 18 cell 3 voltage;136:8:::1:c::100::HV battery module 18 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 18 cell 4 voltage;192:8:::1:c::100::HV battery module 18 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 18 cell 5 voltage;248:8:::1:c::100::HV battery module 18 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 18 cell 6 voltage;304:8:::1:c::100::HV battery module 18 cell 6 state of charge
221862;0:8::::c::::HV battery module 19 id;8:16:0.0001::3:c::6.5::HV battery module 19 cell 1 voltage;24:8:::1:c::100::HV battery module 19 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 19 cell 2 voltage;80:8:::1:c::100::HV battery module 19 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 19 cell 3 voltage;136:8:::1:c::100::HV battery module 19 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 19 cell 4 voltage;192:8:::1:c::100::HV battery module 19 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 19 cell 5 voltage;248:8:::1:c::100::HV battery module 19 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 19 cell 6 voltage;304:8:::1:c::100::HV battery module 19 cell 6 state of charge
221863;0:8::::c::::HV battery module 20 id;8:16:0.0001::3:c::6.5::HV battery module 20 cell 1 voltage;24:8:::1:c::100::HV battery module 20 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 20 cell 2 voltage;80:8:::1:c::100::HV battery module 20 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 20 cell 3 voltage;136:8:::1:c::100::HV battery module 20 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 20 cell 4 voltage;192:8:::1:c::100::HV battery module 20 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 20 cell 5 voltage;248:8:::1:c::100::HV battery module 20 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 20 cell 6 voltage;304:8:::1:c::100::HV battery module 20 cell 6 state of charge
221864;0:8::::c::::HV battery module 21 id;8:16:0.0001::3:c::6.5::HV battery module 21 cell 1 voltage;24:8:::1:c::100::HV battery module 21 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 21 cell 2 voltage;80:8:::1:c::100::HV battery module 21 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 21 cell 3 voltage;136:8:::1:c::100::HV battery module 21 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 21 cell 4 voltage;192:8:::1:c::100::HV battery module 21 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 21 cell 5 voltage;248:8:::1:c::100::HV battery module 21 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 21 cell 6 voltage;304:8:::1:c::100::HV battery module 21 cell 6 state of charge
221865;0:8::::c::::HV battery module 22 id;8:16:0.0001::3:c::6.5::HV battery module 22 cell 1 voltage;24:8:::1:c::100::HV battery module 22 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 22 cell 2 voltage;80:8:::1:c::100::HV battery module 22 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 22 cell 3 voltage;136:8:::1:c::100::HV battery module 22 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 22 cell 4 voltage;192:8:::1:c::100::HV battery module 22 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 22 cell 5 voltage;248:8:::1:c::100::HV battery module 22 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 22 cell 6 voltage;304:8:::1:c::100::HV battery module 22 cell 6 state of charge
221866;0:8::::c::::HV battery module 23 id;8:16:0.0001::3:c::6.5::HV battery module 23 cell 1 voltage;24:8:::1:c::100::HV battery module 23 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 23 cell 2 voltage;80:8:::1:c::100::HV battery module 23 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 23 cell 3 voltage;136:8:::1:c::100::HV battery module 23 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 23 cell 4 voltage;192:8:::1:c::100::HV battery module 23 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 23 cell 5 voltage;248:8:::1:c::100::HV battery module 23 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 23 cell 6 voltage;304:8:::1:c::100::HV battery module 23 cell 6 state of charge
221867;0:8::::c::::HV battery module 24 id;8:16:0.0001::3:c::6.5::HV battery module 24 cell 1 voltage;24:8:::1:c::100::HV battery module 24 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 24 cell 2 voltage;80:8:::1:c::100::HV battery module 24 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 24 cell 3 voltage;136:8:::1:c::100::HV battery module 24 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 24 cell 4 voltage;192:8:::1:c::100::HV battery module 24 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 24 cell 5 voltage;248:8:::1:c::100::HV battery module 24 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 24 cell 6 voltage;304:8:::1:c::100::HV battery module 24 cell 6 state of charge
221868;0:8::::c::::HV battery module 25 id;8:16:0.0001::3:c::6.5::HV battery module 25 cell 1 voltage;24:8:::1:c::100::HV battery module 25 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 25 cell 2 voltage;80:8:::1:c::100::HV battery module 25 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 25 cell 3 voltage;136:8:::1:c::100::HV battery module 25 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 25 cell 4 voltage;192:8:::1:c::100::HV battery module 25 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 25 cell 5 voltage;248:8:::1:c::100::HV battery module 25 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 25 cell 6 voltage;304:8:::1:c::100::HV battery module 25 cell 6 state of charge
221869;0:8::::c::::HV battery module 26 id;8:16:0.0001::3:c::6.5::HV battery module 26 cell 1 voltage;24:8:::1:c::100::HV battery module 26 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 26 cell 2 voltage;80:8:::1:c::100::HV battery module 26 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 26 cell 3 voltage;136:8:::1:c::100::HV battery module 26 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 26 cell 4 voltage;192:8:::1:c::100::HV battery module 26 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 26 cell 5 voltage;248:8:::1:c::100::HV battery module 26 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 26 cell 6 voltage;304:8:::1:c::100::HV battery module 26 cell 6 state of charge
22186A;0:8::::c::::HV battery module 27 id;8:16:0.0001::3:c::6.5::HV battery module 27 cell 1 voltage;24:8:::1:c::100::HV battery module 27 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 27 cell 2 voltage;80:8:::1:c::100::HV battery module 27 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 27 cell 3 voltage;136:8:::1:c::100::HV battery module 27 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 27 cell 4 voltage;192:8:::1:c::100::HV battery module 27 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 27 cell 5 voltage;248:8:::1:c::100::HV battery module 27 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 27 cell 6 voltage;304:8:::1:c::100::HV battery module 27 cell 6 state of charge
22186B;0:8::::c::::HV battery module 28 id;8:16:0.0001::3:c::6.5::HV battery module 28 cell 1 voltage;24:8:::1:c::100::HV battery module 28 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 28 cell 2 voltage;80:8:::1:c::100::HV battery module 28 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 28 cell 3 voltage;136:8:::1:c::100::HV battery module 28 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 28 cell 4 voltage;192:8:::1:c::100::HV battery module 28 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 28 cell 5 voltage;248:8:::1:c::100::HV battery module 28 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 28 cell 6 voltage;304:8:::1:c::100::HV battery module 28 cell 6 state of charge
22186C;0:8::::c::::HV battery module 29 id;8:16:0.0001::3:c::6.5::HV battery module 29 cell 1 voltage;24:8:::1:c::100::HV battery module 29 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 29 cell 2 voltage;80:8:::1:c::100::HV battery module 29 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 29 cell 3 voltage;136:8:::1:c::100::HV battery module 29 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 29 cell 4 voltage;192:8:::1:c::100::HV battery module 29 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 29 cell 5 voltage;248:8:::1:c::100::HV battery module 29 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 29 cell 6 voltage;304:8:::1:c::100::HV battery module 29 cell 6 state of charge
22186D;0:8::::c::::HV battery module 30 id;8:16:0.0001::3:c::6.5::HV battery module 30 cell 1 voltage;24:8:::1:c::100::HV battery module 30 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 30 cell 2 voltage;80:8:::1:c::100::HV battery module 30 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 30 cell 3 voltage;136:8:::1:c::100::HV battery module 30 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 30 cell 4 voltage;192:8:::1:c::100::HV battery module 30 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 30 cell 5 voltage;248:8:::1:c::100::HV battery module 30 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 30 cell 6 voltage;304:8:::1:c::100::HV battery module 30 cell 6 state of charge
22186E;0:8::::c::::HV battery module 31 id;8:16:0.0001::3:c::6.5::HV battery module 31 cell 1 voltage;24:8:::1:c::100::HV battery module 31 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 31 cell 2 voltage;80:8:::1:c::100::HV battery module 31 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 31 cell 3 voltage;136:8:::1:c::100::HV battery module 31 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 31 cell 4 voltage;192:8:::1:c::100::HV battery module 31 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 31 cell 5 voltage;248:8:::1:c::100::HV battery module 31 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 31 cell 6 voltage;304:8:::1:c::100::HV battery module 31 cell 6 state of charge
22186F;0:8::::c::::HV battery module 32 id;8:16:0.0001::3:c::6.5::HV battery module 32 cell 1 voltage;24:8:::1:c::100::HV battery module 32 cell 1 state of charge;64:16:0.0001::3:c::6.5::HV battery module 32 cell 2 voltage;80:8:::1:c::100::HV battery module 32 cell 2 state of charge;120:16:0.0001::3:c::6.5::HV battery module 32 cell 3 voltage;136:8:::1:c::100::HV battery module 32 cell 3 state of charge;176:16:0.0001::3:c::6.5::HV battery module 32 cell 4 voltage;192:8:::1:c::100::HV battery module 32 cell 4 state of charge;232:16:0.0001::3:c::6.5::HV battery module 32 cell 5 voltage;248:8:::1:c::100::HV battery module 32 cell 5 state of charge;288:16:0.0001::3:c::6.5::HV battery module 32 cell 6 voltage;304:8:::1:c::100::HV battery module 32 cell 6 state of charge
22189D;0:8::-100:4:c::::High voltage battery outlet temperature;8:8::-100:4:c::::High voltage battery inlet temperature
221E0E;0:8::-100:4:::::HV battery temperature, maximum;0:16:0.015625::4:c::::HV battery temperature, maximum;8:8::::::::HV battery temperature, maximum (cell #);24:8::::c::::HV battery hottest sensor
221E0F;0:8::-100:4:::::HV battery temperature, minimum;0:16:0.015625::4:v::::HV battery temperature, minimum;0:16:0.015625::4:sv::::HV battery temperature, minimum;8:8::::::::HV battery temperature, minimum, cell number;24:8::::c::::HV battery coldest sensor
221E17;0:16:10::19:c::::HV system isolation resistance, positive
221E18;0:16:10::19:c::::HV battery isolation resistance, positive
221E19;0:16:10::19:c::::HV system isolation resistance, negative
221E1A;0:16:10::19:c::::HV battery isolation resistance, negative
221E1B;0:8:::2:c::::HV battery charge current limit;0:16:::2:::::Maximum dynamic charge current limit
221E1C;0:8:::2:c::::HV battery discharge current limit;0:16:::2:::::Maximum dynamic discharge current limit
221E1D;0:8:::2:c::::HV battery charge current limit, predicted;0:16:::2:::::Maximum predicted charge current limit
221E1E;0:8:::2:c::::HV battery discharge current limit, predicted;0:16:::2:::::Maximum predicted discharge current limit
221E32;0:32:0.001820444::5:c::::HV battery total ampere hours of charge;32:32:0.001820444::5:scv::::HV battery total ampere hours of discharge;32:32:0.001820444::5:cv::::High voltage battery total discharge ah;64:32:0.0001165084::31:c::::HV battery total kilowatt hours of charge;96:32:0.0001165084::31:scv::::HV battery total kilowatt hours of discharge;96:32:0.0001165084::31:cv::::High voltage battery total discharge kwh
221E33;0:16:0.0002441406::3:cv::::HV battery cell voltage, maximum;0:16:0.001::3:v::::Cell voltage max, value;0:16:0.0001::3:v::::Cell voltage max, value;16:8::::::::Cell voltage max, index;16:16::::::::Cell voltage max, index;24:8::::c::::HV battery highest cell
221E34;0:16:0.0002441406::3:cv::::HV battery cell voltage, minimum;0:16:0.001::3:v::::Cell voltage min, value;0:16:0.0001::3:v::::Cell voltage min, value;16:8::::::::Cell voltage min, index;16:16::::::::Cell voltage min, index;24:8::::c::::HV battery lowest cell
221E35;0:16:0.03125::3:sc::::HV battery negative voltage before the contactors
221E36;0:16:0.03125::3:c::::HV battery positive voltage before the contactors
221E39;0:16:0.0625::3:sc::::HV battery positive voltage after the charging contactors
221E3B;0:16:0.25::3:cv::1000::HV battery voltage;0:16:0.1::3:v::::Cell voltage sum
221E3C;0:24:0.0002441406::3:cv::::HV battery cell voltage sum;0:24:0.001::3:cv::::HV battery cell voltage sum
221E3D;0:16:0.25:-511:2:cv:-200:200::HV battery current;0:16:-0.25:512:2:cv:-200:200::HV battery current;0:24:0.01:-1500:2:cv::1500::HV battery current;0:24::::cv::::HV battery current, raw;0:32::::c::::High-voltage battery current, raw count
221E40;0:16:0.0002441406::3:cv::::HV battery cell 1 voltage;0:16:0.001::3:cv::::HV battery cell 1 voltage
221E41;0:16:0.0002441406::3:cv::::HV battery cell 2 voltage;0:16:0.001::3:cv::::HV battery cell 2 voltage
221E42;0:16:0.0002441406::3:cv::::HV battery cell 3 voltage;0:16:0.001::3:cv::::HV battery cell 3 voltage
221E43;0:16:0.0002441406::3:cv::::HV battery cell 4 voltage;0:16:0.001::3:cv::::HV battery cell 4 voltage
221E44;0:16:0.0002441406::3:cv::::HV battery cell 5 voltage;0:16:0.001::3:cv::::HV battery cell 5 voltage
221E45;0:16:0.0002441406::3:cv::::HV battery cell 6 voltage;0:16:0.001::3:cv::::HV battery cell 6 voltage
221E46;0:16:0.0002441406::3:cv::::HV battery cell 7 voltage;0:16:0.001::3:cv::::HV battery cell 7 voltage
221E47;0:16:0.0002441406::3:cv::::HV battery cell 8 voltage;0:16:0.001::3:cv::::HV battery cell 8 voltage
221E48;0:16:0.0002441406::3:cv::::HV battery cell 9 voltage;0:16:0.001::3:cv::::HV battery cell 9 voltage
221E49;0:16:0.0002441406::3:cv::::HV battery cell 10 voltage;0:16:0.001::3:cv::::HV battery cell 10 voltage
221E4A;0:16:0.0002441406::3:cv::::HV battery cell 11 voltage;0:16:0.001::3:cv::::HV battery cell 11 voltage
221E4B;0:16:0.0002441406::3:cv::::HV battery cell 12 voltage;0:16:0.001::3:cv::::HV battery cell 12 voltage
221E4C;0:16:0.0002441406::3:cv::::HV battery cell 13 voltage;0:16:0.001::3:cv::::HV battery cell 13 voltage
221E4D;0:16:0.0002441406::3:c::::HV battery cell 14 voltage
221E4E;0:16:0.0002441406::3:c::::HV battery cell 15 voltage
221E4F;0:16:0.0002441406::3:c::::HV battery cell 16 voltage
221E50;0:16:0.0002441406::3:c::::HV battery cell 17 voltage
221E51;0:16:0.0002441406::3:c::::HV battery cell 18 voltage
221E52;0:16:0.0002441406::3:c::::HV battery cell 19 voltage
221E53;0:16:0.0002441406::3:c::::HV battery cell 20 voltage
221E54;0:16:0.0002441406::3:c::::HV battery cell 21 voltage
221E55;0:16:0.0002441406::3:c::::HV battery cell 22 voltage
221E56;0:16:0.0002441406::3:c::::HV battery cell 23 voltage
221E57;0:16:0.0002441406::3:c::::HV battery cell 24 voltage
221E58;0:16:0.0002441406::3:c::::HV battery cell 25 voltage
221E59;0:16:0.0002441406::3:c::::HV battery cell 26 voltage
221E5A;0:16:0.0002441406::3:c::::HV battery cell 27 voltage
221E5B;0:16:0.0002441406::3:c::::HV battery cell 28 voltage
221E5C;0:16:0.0002441406::3:c::::HV battery cell 29 voltage
221E5D;0:16:0.0002441406::3:c::::HV battery cell 30 voltage
221E5E;0:16:0.0002441406::3:c::::HV battery cell 31 voltage
221E5F;0:16:0.0002441406::3:c::::HV battery cell 32 voltage
221E60;0:16:0.0002441406::3:c::::HV battery cell 33 voltage
221E61;0:16:0.0002441406::3:c::::HV battery cell 34 voltage
221E62;0:16:0.0002441406::3:c::::HV battery cell 35 voltage
221E63;0:16:0.0002441406::3:c::::HV battery cell 36 voltage
221E64;0:16:0.0002441406::3:c::::HV battery cell 37 voltage
221E65;0:16:0.0002441406::3:c::::HV battery cell 38 voltage
221E66;0:16:0.0002441406::3:c::::HV battery cell 39 voltage
221E67;0:16:0.0002441406::3:c::::HV battery cell 40 voltage
221E68;0:16:0.0002441406::3:c::::HV battery cell 41 voltage
221E69;0:16:0.0002441406::3:c::::HV battery cell 42 voltage
221E6A;0:16:0.0002441406::3:c::::HV battery cell 43 voltage
221E6B;0:16:0.0002441406::3:c::::HV battery cell 44 voltage
221E6C;0:16:0.0002441406::3:c::::HV battery cell 45 voltage
221E6D;0:16:0.0002441406::3:c::::HV battery cell 46 voltage
221E6E;0:16:0.0002441406::3:c::::HV battery cell 47 voltage
221E6F;0:16:0.0002441406::3:c::::HV battery cell 48 voltage
221E70;0:16:0.0002441406::3:c::::HV battery cell 49 voltage
221E71;0:16:0.0002441406::3:c::::HV battery cell 50 voltage
221E72;0:16:0.0002441406::3:c::::HV battery cell 51 voltage
221E73;0:16:0.0002441406::3:c::::HV battery cell 52 voltage
221E74;0:16:0.0002441406::3:c::::HV battery cell 53 voltage
221E75;0:16:0.0002441406::3:c::::HV battery cell 54 voltage
221E76;0:16:0.0002441406::3:c::::HV battery cell 55 voltage
221E77;0:16:0.0002441406::3:c::::HV battery cell 56 voltage
221E78;0:16:0.0002441406::3:c::::HV battery cell 57 voltage
221E79;0:16:0.0002441406::3:c::::HV battery cell 58 voltage
221E7A;0:16:0.0002441406::3:c::::HV battery cell 59 voltage
221E7B;0:16:0.0002441406::3:c::::HV battery cell 60 voltage
221E7C;0:16:0.0002441406::3:c::::HV battery cell 61 voltage
221E7D;0:16:0.0002441406::3:c::::HV battery cell 62 voltage
221E7E;0:16:0.0002441406::3:c::::HV battery cell 63 voltage
221E7F;0:16:0.0002441406::3:c::::HV battery cell 64 voltage
221E80;0:16:0.0002441406::3:c::::HV battery cell 65 voltage
221E81;0:16:0.0002441406::3:c::::HV battery cell 66 voltage
221E82;0:16:0.0002441406::3:c::::HV battery cell 67 voltage
221E83;0:16:0.0002441406::3:c::::HV battery cell 68 voltage
221E84;0:16:0.0002441406::3:c::::HV battery cell 69 voltage
221E85;0:16:0.0002441406::3:c::::HV battery cell 70 voltage
221E86;0:16:0.0002441406::3:c::::HV battery cell 71 voltage
221E87;0:16:0.0002441406::3:c::::HV battery cell 72 voltage
221E88;0:16:0.0002441406::3:c::::HV battery cell 73 voltage
221E89;0:16:0.0002441406::3:c::::HV battery cell 74 voltage
221E8A;0:16:0.0002441406::3:c::::HV battery cell 75 voltage
221E8B;0:16:0.0002441406::3:c::::HV battery cell 76 voltage
221E8C;0:16:0.0002441406::3:c::::HV battery cell 77 voltage
221E8D;0:16:0.0002441406::3:c::::HV battery cell 78 voltage
221E8E;0:16:0.0002441406::3:c::::HV battery cell 79 voltage
221E8F;0:16:0.0002441406::3:c::::HV battery cell 80 voltage
221E90;0:16:0.0002441406::3:c::::HV battery cell 81 voltage
221E91;0:16:0.0002441406::3:c::::HV battery cell 82 voltage
221E92;0:16:0.0002441406::3:c::::HV battery cell 83 voltage
221E93;0:16:0.0002441406::3:c::::HV battery cell 84 voltage
221E94;0:16:0.0002441406::3:c::::HV battery cell 85 voltage
221E95;0:16:0.0002441406::3:c::::HV battery cell 86 voltage
221E96;0:16:0.0002441406::3:c::::HV battery cell 87 voltage
221E97;0:16:0.0002441406::3:c::::HV battery cell 88 voltage
221E98;0:16:0.0002441406::3:c::::HV battery cell 89 voltage
221E99;0:16:0.0002441406::3:c::::HV battery cell 90 voltage
221E9A;0:16:0.0002441406::3:c::::HV battery cell 91 voltage
221E9B;0:16:0.0002441406::3:c::::HV battery cell 92 voltage
221E9C;0:16:0.0002441406::3:c::::HV battery cell 93 voltage
221E9D;0:16:0.0002441406::3:c::::HV battery cell 94 voltage
221E9E;0:16:0.0002441406::3:c::::HV battery cell 95 voltage
221E9F;0:16:0.0002441406::3:c::::HV battery cell 96 voltage
221EA0;0:16:0.0002441406::3:c::::HV battery cell 97 voltage
221EA1;0:16:0.0002441406::3:c::::HV battery cell 98 voltage
221EA2;0:16:0.0002441406::3:c::::HV battery cell 99 voltage
221EA3;0:16:0.0002441406::3:c::::HV battery cell 100 voltage
221EA4;0:16:0.0002441406::3:c::::HV battery cell 101 voltage
221EA5;0:16:0.0002441406::3:c::::HV battery cell 102 voltage
221EAE;0:16:0.015625::4:cv::::HV battery temperature sensor 1;0:16:0.015625::4:sv::::Temperature sensor 1
221EAF;0:16:0.015625::4:cv::::HV battery temperature sensor 2;0:16:0.015625::4:sv::::Temperature sensor 2
221EB0;0:16:0.015625::4:cv::::HV battery temperature sensor 3;0:16:0.015625::4:sv::::Temperature sensor 3
221EB1;0:16:0.015625::4:cv::::HV battery temperature sensor 4;0:16:0.015625::4:sv::::Temperature sensor 4
221EB2;0:16:0.015625::4:cv::::HV battery temperature sensor 5;0:16:0.015625::4:sv::::Temperature sensor 5
221EB3;0:16:0.015625::4:cv::::HV battery temperature sensor 6;0:16:0.015625::4:sv::::Temperature sensor 6
221EB4;0:16:0.015625::4:cv::::HV battery temperature sensor 7;0:16:0.015625::4:sv::::Temperature sensor 7
221EB5;0:16:0.015625::4:cv::::HV battery temperature sensor 8;0:16:0.015625::4:sv::::Temperature sensor 8
221EB6;0:16:0.015625::4:cv::::HV battery temperature sensor 9;0:16:0.015625::4:sv::::Temperature sensor 9
221EB7;0:16:0.015625::4:cv::::HV battery temperature sensor 10;0:16:0.015625::4:sv::::Temperature sensor 10
221EB8;0:16:0.015625::4:cv::::HV battery temperature sensor 11;0:16:0.015625::4:sv::::Temperature sensor 11
221EB9;0:16:0.015625::4:cv::::HV battery temperature sensor 12;0:16:0.015625::4:sv::::Temperature sensor 12
221EBA;0:16:0.015625::4:cv::::HV battery temperature sensor 13;0:16:0.015625::4:sv::::Temperature sensor 13
221EBC;0:16:0.015625::4:cv::::HV battery temperature sensor 15;0:16:0.015625::4:sv::::Temperature sensor 15
221EBD;0:16:0.015625::4:cv::::HV battery temperature sensor 16;0:16:0.015625::4:sv::::Temperature sensor 16
222A0B;0:8::-100:4:c::::High voltage battery temperature;0:16:0.015625::4:c::::HV battery temperature
2251E0;0:16:0.127:-1798.574:1:cv::::HV battery health;0:16:0.1:-1369.5:1:cv:0:100::HV battery health;0:16:0.127:-1798.574:1:cv::100::HV battery health
225200;0:32::::c::1000000::Launch control count
227425;0:16:0.015625::4:cv::::HV battery temperature sensor 17;0:16:0.015625::4:sv::::Temperature sensor 17
227448;0:8::::c::::High voltage battery mode
2274B9;0:16:0.0003052503::3:c::::HV interlock detector voltage
2274BA;0:16:0.0003052503::3:c::::HV interlock source voltage
2274BC;0:16:0.0009765625::23:c::::HV interlock source current
221802;0:16:2.56:-1500:2:::::HV battery current;0:24:0.01:-1500:2:::::HV battery current
22180C;0:8::-50:4:::::BMC-E temperature, 1
22180D;0:8::-50:4:::::BMC-E temperature, 2
22180E;0:8::-50:4:::::BMC-E temperature, 3
22180F;0:8::-50:4:::::Shunt temperature
221810;0:8:0.5:-40:4:::::BMC-E temperature, 4
22181C;0:8::-50:4:::::Cooling inlet temperature
22181D;0:8::-50:4:::::Cooling outlet temperature
221821;0:8::-50:4:::::Module 1, temperature 1;8:8::-50:4:::::Module 1, temperature 2;16:8::-50:4:::::Module 1, temperature 3
221822;0:8::-50:4:::::Module 2, temperature 1;8:8::-50:4:::::Module 2, temperature 2;16:8::-50:4:::::Module 2, temperature 3
221823;0:8::-50:4:::::Module 3, temperature 1;8:8::-50:4:::::Module 3, temperature 2;16:8::-50:4:::::Module 3, temperature 3
221824;0:8::-50:4:::::Module 4, temperature 1;8:8::-50:4:::::Module 4, temperature 2;16:8::-50:4:::::Module 4, temperature 3
221825;0:8::-50:4:::::Module 5, temperature 1;8:8::-50:4:::::Module 5, temperature 2;16:8::-50:4:::::Module 5, temperature 3
221826;0:8::-50:4:::::Module 6, temperature 1;8:8::-50:4:::::Module 6, temperature 2;16:8::-50:4:::::Module 6, temperature 3
221827;0:8::-50:4:::::Module 7, temperature 1;8:8::-50:4:::::Module 7, temperature 2;16:8::-50:4:::::Module 7, temperature 3
221828;0:8::-50:4:::::Module 8, temperature 1;8:8::-50:4:::::Module 8, temperature 2;16:8::-50:4:::::Module 8, temperature 3
221829;0:8::-50:4:::::Module 9, temperature 1;8:8::-50:4:::::Module 9, temperature 2;16:8::-50:4:::::Module 9, temperature 3
22182A;0:8::-50:4:::::Module 10, temperature 1;8:8::-50:4:::::Module 10, temperature 2;16:8::-50:4:::::Module 10, temperature 3
22182B;0:8::-50:4:::::Module 11, temperature 1;8:8::-50:4:::::Module 11, temperature 2;16:8::-50:4:::::Module 11, temperature 3
22182C;0:8::-50:4:::::Module 12, temperature 1;8:8::-50:4:::::Module 12, temperature 2;16:8::-50:4:::::Module 12, temperature 3
22182D;0:8::-50:4:::::Module 13, temperature 1;8:8::-50:4:::::Module 13, temperature 2;16:8::-50:4:::::Module 13, temperature 3
22182E;0:8::-50:4:::::Module 14, temperature 1;8:8::-50:4:::::Module 14, temperature 2;16:8::-50:4:::::Module 14, temperature 3
22182F;0:8::-50:4:::::Module 15, temperature 1;8:8::-50:4:::::Module 15, temperature 2;16:8::-50:4:::::Module 15, temperature 3
221830;0:8::-50:4:::::Module 16, temperature 1;8:8::-50:4:::::Module 16, temperature 2;16:8::-50:4:::::Module 16, temperature 3
221831;0:8::-50:4:::::Module 17, temperature 1;8:8::-50:4:::::Module 17, temperature 2;16:8::-50:4:::::Module 17, temperature 3
221832;0:8::-50:4:::::Module 18, temperature 1;8:8::-50:4:::::Module 18, temperature 2;16:8::-50:4:::::Module 18, temperature 3
221833;0:8::-50:4:::::Module 19, temperature 1;8:8::-50:4:::::Module 19, temperature 2;16:8::-50:4:::::Module 19, temperature 3
221834;0:8::-50:4:::::Module 20, temperature 1;8:8::-50:4:::::Module 20, temperature 2;16:8::-50:4:::::Module 20, temperature 3
221835;0:8::-50:4:::::Module 21, temperature 1;8:8::-50:4:::::Module 21, temperature 2;16:8::-50:4:::::Module 21, temperature 3
221836;0:8::-50:4:::::Module 22, temperature 1;8:8::-50:4:::::Module 22, temperature 2;16:8::-50:4:::::Module 22, temperature 3
221837;0:8::-50:4:::::Module 23, temperature 1;8:8::-50:4:::::Module 23, temperature 2;16:8::-50:4:::::Module 23, temperature 3
221838;0:8::-50:4:::::Module 24, temperature 1;8:8::-50:4:::::Module 24, temperature 2;16:8::-50:4:::::Module 24, temperature 3
221839;0:8::-50:4:::::Module 25, temperature 1;8:8::-50:4:::::Module 25, temperature 2;16:8::-50:4:::::Module 25, temperature 3
22183A;0:8::-50:4:::::Module 26, temperature 1;8:8::-50:4:::::Module 26, temperature 2;16:8::-50:4:::::Module 26, temperature 3
22183B;0:8::-50:4:::::Module 27, temperature 1;8:8::-50:4:::::Module 27, temperature 2;16:8::-50:4:::::Module 27, temperature 3
22183C;0:8::-50:4:::::Module 28, temperature 1;8:8::-50:4:::::Module 28, temperature 2;16:8::-50:4:::::Module 28, temperature 3
22183D;0:8::-50:4:::::Module 29, temperature 1;8:8::-50:4:::::Module 29, temperature 2;16:8::-50:4:::::Module 29, temperature 3
22183E;0:8::-50:4:::::Module 30, temperature 1;8:8::-50:4:::::Module 30, temperature 2;16:8::-50:4:::::Module 30, temperature 3
22183F;0:8::-50:4:::::Module 31, temperature 1;8:8::-50:4:::::Module 31, temperature 2;16:8::-50:4:::::Module 31, temperature 3
221840;0:8::-50:4:::::Module 32, temperature 1;8:8::-50:4:::::Module 32, temperature 2;16:8::-50:4:::::Module 32, temperature 3
221841;0:8::-50:4:::::Module 33, temperature 1;8:8::-50:4:::::Module 33, temperature 2;16:8::-50:4:::::Module 33, temperature 3
221870;0:8::::::::HV battery module 31 id;8:16:0.0001::3:::6.5::HV battery module 33 cell 1 voltage;24:8:::1:::100::HV battery module 33 cell 1 state of charge;64:16:0.0001::3:::6.5::HV battery module 33 cell 2 voltage;80:8:::1:::100::HV battery module 33 cell 2 state of charge;120:16:0.0001::3:::6.5::HV battery module 33 cell 3 voltage;136:8:::1:::100::HV battery module 33 cell 3 state of charge;176:16:0.0001::3:::6.5::HV battery module 33 cell 4 voltage;192:8:::1:::100::HV battery module 33 cell 4 state of charge;232:16:0.0001::3:::6.5::HV battery module 33 cell 5 voltage;248:8:::1:::100::HV battery module 33 cell 5 state of charge;288:16:0.0001::3:::6.5::HV battery module 33 cell 6 voltage;304:8:::1:::100::HV battery module 33 cell 6 state of charge
22192B;0:8:0.5::1:::::Cooling puump power set point
221E0A;0:8::::::::Battery power reduction active
221E10;0:8::-100:4:::::HV battery temperature, average
221E2C;0:8:::1:::100::Cell state of charge max, value;8:8::::::::Cell state of charge max, index
221E2D;0:8:::1:::100::Cell state of charge min, value;8:8::::::::Cell state of charge min, index
221EBB;0:16:0.015625::4:s::::Temperature sensor 14
225170;0:16:0.1::3:::::Minimum discharge voltage
225171;0:16:0.1::3:::::Maximum charge voltage
225172;0:16:0.1::3:::::Minimum predicted charge voltage
225173;0:16:0.1::3:::::Minimum predicted discharge voltage
225174;0:16:0.1::3:::::Minimum dynamic charge voltage
225175;0:16:0.1::3:::::Minimum dynamic discharge voltage
2274BB;0:16:0.0009765625::23:::::HV interlock detector current
2280EC;16:8:::1:::::HV battery coolant pump control value
22F45B;0:8:0.3921569::1:::::HV battery state of charge, hd
=7E6/7EE///
220308;0:16:0.0625::20:sc::::Drive motor torque, calculated
223E72;0:16:0.03125::3:c::::DC to DC converter link voltage
223E93;0:16:0.03125::3:c::::Power electronics link voltage
223E94;0:16:0.015625::4:c::::Drive motor temperature
223E97;0:16:::17:scv::::Drive motor speed, actual;0:16:0.25::17:v::::Drive motor speed, actual
223EB5;0:16:0.015625::4:c::::DC to DC converter temperature
223EE9;0:16:0.0625::20:sc::::Drive motor torque, actual
223EEC;0:16:0.25::17:c::::Drive motor speed 2
223EED;0:16:0.03125::3:c::::Power electronics link voltage set point
223EF9;0:16:0.0625::2:sc::::Drive motor phase u current
223EFA;0:16:0.0625::2:sc::::Drive motor phase v current
223EFB;0:16:0.0625::2:sc::::Drive motor phase w current
22464E;0:16:0.015625::4:c::::DC to DC converter circuit board temperature
22464F;0:16:0.015625::4:c::::DC to DC converter power stage temperature
224650;0:16:0.001953125::2:sc::::DC to DC converter traction current
224656;0:16:0.015625::32:sc::::Drive motor power, actual
224658;0:16:0.015625::32:sc::::Drive motor power, calculated
224659;0:16:0.25::17:c::::Drive motor speed, measured
22465A;0:16:0.001953125::3:sc::::Power electronics transistor supply voltage
22465C;0:16:0.001953125::3:sc::::DC to DC converter regulated output voltage
22465D;0:16:0.001953125::3:sc::::Power electronics terminal 30 voltage
22465E;0:16:0.03125::3:c::::DC to DC converter traction voltage
22465F;0:16:0.0625::2:sc::::Traction current reported by the battery management system
224660;0:16::::c::::Rotor position sensor sine track
224661;0:16::::c::::Rotor position sensor cosine track
224662;0:16:0.015625::4:c::::Power electronics phase w transistor temperature
224663;0:16:0.015625::4:c::::Power electronics phase v transistor temperature
224664;0:16:0.015625::4:c::::Power electronics phase u transistor temperature
224665;0:16:0.0625::2:c::::Drive motor effective current
22466B;0:16:0.001953125::3:c::::Power electronics internal supply voltage 2
22466C;0:16:0.001953125::3:c::::Power electronics internal supply voltage 1
22466E;0:16:0.03125::3:c::::Traction voltage reported by the battery management system
22466F;0:16:0.0625::2:sc::::Drive motor phase w current, unlimited
224670;0:16:0.0625::2:sc::::Drive motor phase v current, unlimited
224671;0:16:0.0625::2:sc::::Drive motor phase u current, unlimited
224672;0:16:0.015625::4:c::::Drive motor stator temperature
224675;0:16:0.03125::3:c::::Power electronics traction voltage
224E90;0:16:0.001953125::3:c::::Rotor position sensor sine amplitude
224E91;0:16:0.001953125::3:c::::Rotor position sensor cosine amplitude
224E92;0:16:0.001953125::3:c::::Rotor position sensor sine voltage
224E93;0:16:0.001953125::3:c::::Rotor position sensor cosine offset
22F404;0:8:0.3921569::1:c::::HV battery charge, normalized
22F40C;0:16:0.25::17:c::::Drive motor speed, standard
22F449;0:8:0.3921569::1:c::::Accelerator pedal position
221010;0:16:0.0625::2:s::::Motor current, D axis
221011;0:16:0.0625::2:s::::Motor current, Q axis
221012;0:16:0.0625::2:s::::Motor target current, D axis
221013;0:16:0.0625::2:s::::Motor target current, Q axis
22465B;0:16:0.0625::2:::::DC to DC converter output current
=FC0076/17FE0076/17//*
220335;0:16:::20:sc::::Motor torque, front
22033B;0:16:::20:sc::::Motor torque, rear
220343;0:16:0.5::20:sc::::Motor torque difference, front to rear
220344;0:16:0.5::20:sc::::Motor torque rated, front;16:16:0.5::20:sc::::Motor torque rated, rear
220346;0:16:0.1::15:c::::Steering wheel angle
22035E;0:16:0.1::2:sc::::Battery current, motor controller
220360;0:16:0.01::2:sc::::HV auxiliary current total
220364;0:16:0.1::32:sc::::HV auxiliary power
222005;0:16:0.001::12:c::::Brake booster pressure
222055;0:16:0.01::1:c::100::Radiator fan duty
2220A1;0:16:0.1::4:sc::::Engine oil temperature
22276D;0:16:0.01::1:c::100::Coolant circulation pump duty
22295A;0:24:::6:cv::200000::Odometer;0:24:::6:cv::::Odometer
2229D4;0:16:0.1::20:c::::Motor torque requested
223DEF;0:16:0.01::1:sc::100::State of charge
223DF8;0:16:0.5::17:sc::::Motor speed
2243B8;0:16:0.1::4:sc::::DC-DC converter coolant temperature
224539;0:16:0.001::26:sc::::Acceleration
224675;0:16:0.1::3:sc::::Battery voltage, traction mode
22F817;40:32:0.1::6:::::Lifetime distance, on-board consumption record
=FC007B/17FE007B/17//*
22028C;0:8:0.4434783:-6.4:1:cv::100::State of charge, display;0:8:0.4::1:cv::100::State of charge;0:8:::1:cv::100::State of charge
2202BD;8:24:::6:c::::Odometer, battery management system
221620;0:8:0.25::2:c::::Battery heater current
221621;0:8:0.1::3:c::::Battery heater voltage
221622;0:8::-50:4:c::::Control module temperature
221623;0:8::-50:4:c::::Battery heater temperature, #1
221624;0:8::-50:4:c::::Battery heater temperature, #2
22189B;0:16:0.5:-1000:3:c::::HV battery after contacts voltage
22189D;0:8::-100:4:c::::Battery temperature, outlet;0:16:0.015625::4:sc::::Battery temperature, outlet;8:8::-100:4:c::::Battery temperature, inlet;16:16:0.015625::4:sc::::Battery temperature, inlet
221E0E;0:8::-100:4:c::::Battery temperature, max;0:16:0.015625::4:scv::::Battery temperature, max;0:16:0.00390625:-100:4:v::::Battery temperature, max
221E0F;0:8::-100:4:c::::Battery temperature, min;0:16:0.015625::4:sc::::Battery temperature, min
221E1B;0:16:0.2::2:c::2621.4::Battery current limit, charging
221E1C;0:16:0.2::2:c::2621.4::Battery current limit, discharging
221E2C;0:16:0.01::1:c::100::Battery cell soc, maximum;16:16::::c::::Battery cell soc max, ID
221E2D;0:16:0.01::1:c::100::Battery cell soc, minimum;16:16::::c::::Battery cell soc min, ID
221E33;0:16:0.0002441406::3:cv::::HV battery cell voltage, maximum;0:16:0.0001::3:cv::::HV battery cell voltage, maximum;0:16:0.2441::3:cv::15.997::HV battery cell voltage, maximum;16:8::::c::::HV battery cell voltage max, ID;16:16::::c::::HV battery cell voltage max, ID
221E34;0:16:0.0002441406::3:cv::::HV battery cell voltage, minimum;0:16:0.0001::3:cv::::HV battery cell voltage, minimum;0:16:0.2441::3:cv::15.997::HV battery cell voltage, minimum;16:8::::c::::HV battery cell voltage min, ID;16:16::::c::::HV battery cell voltage min, ID
221E36;0:16:0.03124998::3:c::::Battery voltage, before main switch
221E38;0:16:0.03124998::3:cv::::Battery voltage, after main switch;0:16:0.03124998::3:scv::::Battery voltage, after main switch
221E39;0:16:0.03124998::3:sc::::Battery voltage, charging
221E3B;0:16:0.25::3:cv::::DC battery voltage;0:16:0.25::3:cv::1023.5::DC battery voltage;0:16:0.0625::3:v::::HV battery voltage
221E3C;0:32:0.0002441406::3:scv::::Battery voltage, sum of all cells;0:32:0.2441406::3:scv:-524288:524288::Battery voltage, sum of all cells
221E3E;0:32:0.01:-1500:2:c::::Battery current, DC, alternate
221E40;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #1
221E41;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #2
221E42;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #3
221E43;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #4
221E44;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #5
221E45;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #6
221E46;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #7
221E47;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #8
221E48;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #9
221E49;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #10
221E4A;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #11
221E4B;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #12
221E4C;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #13
221E4D;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #14
221E4E;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #15
221E4F;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #16
221E50;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #17"""
    const val VAG_3 = """=FC007B/17FE007B/17//*
221E51;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #18
221E52;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #19
221E53;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #20
221E54;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #21
221E55;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #22
221E56;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #23
221E57;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #24
221E58;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #25
221E59;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #26
221E5A;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #27
221E5B;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #28
221E5C;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #29
221E5D;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #30
221E5E;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #31
221E5F;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #32
221E60;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #33
221E61;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #34
221E62;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #35
221E63;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #36
221E64;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #37
221E65;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #38
221E66;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #39
221E67;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #40
221E68;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #41
221E69;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #42
221E6A;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #43
221E6B;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #44
221E6C;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #45
221E6D;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #46
221E6E;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #47
221E6F;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #48
221E70;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #49
221E71;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #50
221E72;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #51
221E73;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #52
221E74;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #53
221E75;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #54
221E76;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #55
221E77;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #56
221E78;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #57
221E79;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #58
221E7A;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #59
221E7B;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #60
221E7C;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #61
221E7D;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #62
221E7E;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #63
221E7F;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #64
221E80;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #65
221E81;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #66
221E82;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #67
221E83;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #68
221E84;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #69
221E85;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #70
221E86;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #71
221E87;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #72
221E88;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #73
221E89;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #74
221E8A;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #75
221E8B;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #76
221E8C;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #77
221E8D;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #78
221E8E;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #79
221E8F;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #80
221E90;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #81
221E91;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #82
221E92;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #83
221E93;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #84
221E94;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #85
221E95;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #86
221E96;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #87
221E97;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #88
221E98;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #89
221E99;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #90
221E9A;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #91
221E9B;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #92
221E9C;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #93
221E9D;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #94
221E9E;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #95
221E9F;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #96
221EA0;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #97
221EA1;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #98
221EA2;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #99
221EA3;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #100
221EA4;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #101
221EA5;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #102
221EA6;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #103
221EA7;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #104
221EA8;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #105
221EA9;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #106
221EAA;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #107
221EAB;0:16:0.001:1:3:c:3:4.5::HV battery cell voltage, #108
221EAE;0:16:0.125:-40:4:c::::HV battery module temperature, #1
221EAF;0:16:0.125:-40:4:c::::HV battery module temperature, #2
221EB0;0:16:0.125:-40:4:c::::HV battery module temperature, #3
221EB1;0:16:0.125:-40:4:c::::HV battery module temperature, #4
221EB2;0:16:0.125:-40:4:c::::HV battery module temperature, #5
221EB3;0:16:0.125:-40:4:c::::HV battery module temperature, #6
221EB4;0:16:0.125:-40:4:c::::HV battery module temperature, #7
221EB5;0:16:0.125:-40:4:c::::HV battery module temperature, #8
221EB6;0:16:0.125:-40:4:c::::HV battery module temperature, #9
221EB7;0:16:0.125:-40:4:c::::HV battery module temperature, #10
221EB8;0:16:0.125:-40:4:c::::HV battery module temperature, #11
221EB9;0:16:0.125:-40:4:c::::HV battery module temperature, #12
221EBA;0:16:0.125:-40:4:c::::HV battery module temperature, #13
221EBB;0:16:0.125:-40:4:c::::HV battery module temperature, #14
221EBC;0:16:0.125:-40:4:c::::HV battery module temperature, #15
221EBD;0:16:0.125:-40:4:c::::HV battery module temperature, #16
222A0B;0:8:0.5:-40:4:c::::Temperature, battery
225170;0:16:::3:c::::Discharge voltage, min
225171;0:16:::3:c::::Charge voltage, max
225867;16:16:10::6:c::::Odometer, battery management system 2
227425;0:16:0.125:-40:4:c::::HV battery module temperature, #17
227426;0:16:0.125:-40:4:cv::::HV battery module temperature, #18;0:16:0.125:-40:4:cv::87.75::HV battery module temperature, #18;0:16:::4:cv::::HV battery module temperature, #18
227427;0:16:0.125:-40:4:cv::::HV battery module temperature, #19;0:16:0.125:-40:4:cv::87.75::HV battery module temperature, #19;0:16:::4:cv::::HV battery module temperature, #19
227428;0:16:0.125:-40:4:cv::::HV battery module temperature, #20;0:16:0.125:-40:4:cv::87.75::HV battery module temperature, #20;0:16:::4:cv::::HV battery module temperature, #20
227429;0:16:0.125:-40:4:cv::::HV battery module temperature, #21;0:16:0.125:-40:4:cv::87.75::HV battery module temperature, #21;0:16:::4:cv::::HV battery module temperature, #21
22742A;0:16:0.125:-40:4:cv::::HV battery module temperature, #22;0:16:0.125:-40:4:cv::87.75::HV battery module temperature, #22;0:16:::4:cv::::HV battery module temperature, #22
22742B;0:16:0.125:-40:4:cv::::HV battery module temperature, #23;0:16:0.125:-40:4:cv::87.75::HV battery module temperature, #23;0:16:::4:cv::::HV battery module temperature, #23
22742C;0:16:0.125:-40:4:cv::::HV battery module temperature, #24;0:16:0.125:-40:4:cv::87.75::HV battery module temperature, #24;0:16:::4:cv::::HV battery module temperature, #24
22743B;0:8:10::1:c::100::HV battery circulation pump flow
227448;4:1:::25:c::::Charging, rapid?;5:1:::25:c::::AC charging;7:1::::c:::7:Current gear
22F40C;0:16:0.25::17:c::::Motor RPM
22F40D;0:8:::16:c::::Vehicle speed
221E32;0:32:0.001820444::5:s::::Total accumulated charge, ah;32:32:0.001820444::5:s::::Total accumulated discharge, ah;64:32:0.0001165084::31:s::::Total accumulated charge, kwh;96:32:0.0001165084::31:s::::Total accumulated discharge, kwh
221E3D;0:32:-0.01:1500:2:::::DC battery current
=FC007C/17FE007B/17//*
220805;0:32:::4:c::1000::Electric drive ECU temperature 1
220806;0:32:::4:c::1000::Electric drive ECU temperature 2
220308;0:32:::20:::1000::Torque, calculated from measured currents
22086D;0:32:::6:::::Odometer, electric drive
221007;0:32:::3:::1000::Motor voltage, d-axis actual
221008;0:32:::3:::1000::Motor voltage, q-axis actual
221009;0:32:::3:::1000::Motor voltage, d-axis commanded
22100A;0:32:::3:::1000::Motor voltage, q-axis commanded
221040;0:32:::30:::1000::Inverter power loss phase u
221041;0:32:::30:::1000::Inverter power loss phase v
221042;0:32:::30:::1000::Inverter power loss phase w
222CCC;0:32:::4:::1000::Rotor temperature model
223E93;0:32:::3:::1000::DC link voltage
223E98;0:32:::2:::1000::DC link current
223EE7;0:32:::2:::1000::Motor maximum current
223EE8;0:32:::2:::1000::Motor minimum current
223EE9;0:32:::20:::1000::Actual mechanical torque calculated
223EEA;0:32:::20:::1000::Actual possible maximum torque
223EEB;0:32:::20:::1000::Actual possible minimum torque
223EED;0:32:::3:::1000::Desired link voltage
2240C8;0:32::::::1000::Electric drive motor angular speed
2243B9;0:32:::3:::1000::DC link voltage reserve
224657;0:32::::::1000::Motor electrical angular frequency
224672;0:32:::4:::1000::Temperature, motor
224FAE;0:32:::4:::1000::Temperature, electric drive inflow coolant
2258E1;0:32:::20:::1000::Actual mechanical torque commanded
=FC00B9/17FE00B9/17//*
22465B;0:16:0.0625::2:c::::DC-DC converter current, alternate
22465D;0:16:0.001953125::3:c::::DC-DC voltage
=FC00F1/17FE0076/17//*
221010;0:16:0.1::20:sc::::Engine torque
221017;0:16:2::13:sc::::A/C refrigerant pressure
22101A;0:16:0.1::20:sc::::A/C compressor torque
22105A;0:16:20::0:sc::::Battery voltage
22105C;0:16:0.01::13:sc::::Brake pressure
221097;0:16:9.4248::30:sc::::Generator performance
2210E0;0:32:::6:c::::Vehicle distance driven
221124;0:16:0.25::17:c::::Camshaft speed
221130;0:16:0.01::1:sc::100::Coolant fan 1, activation
221135;0:16:0.1:-273.1:4:sc::::Coolant temperature at radiator output, specified value
221160;0:32:0.001::6:c::::Engine control unit distance driven
221161;0:16:0.5::17:sc::::Engine RPM at idle required
2211BD;0:16:0.1:-273.1:4:sc::::Engine oil temperature
221291;0:16:0.1:-273.1:4:sc::::Coolant temperature at engine start
2212B0;0:16:0.001::26:sc::::Acceleration
2214B4;0:16:0.01::14:sc::::Fuel level
2214F9;0:16:0.000030518044:::c::::Main catalytic converter oxygen storage capacity age correction factor
2215CF;0:16:0.001::26:sc::::Longitudinal acceleration, raw
2215D1;0:16:0.01::18:sc::::Vehicle lateral acceleration, raw value
2224FC;0:16:0.1::14:c::::Fuel tank fill level
22291D;0:16::::c::::Misfires/1000 rpm, cylinder 1
22291E;0:16::::c::::Misfires/1000 rpm, cylinder 3
22291F;0:16::::c::::Misfires/1000 rpm, cylinder 4
222920;0:16::::c::::Misfires/1000 rpm, cylinder 2
222966;0:16::::c::::Misfires, cylinder 1
222967;0:16::::c::::Misfires, cylinder 3
222968;0:16::::c::::Misfires, cylinder 4
222969;0:16::::c::::Misfires, cylinder 2
224490;0:16:0.1:-273.1:4:sc::::Coolant temperature at engine outlet, calculated
22101B;0:16:0.1::20:s::::Generator torque request
22101C;0:16:0.01::1:s::100::Generator load signal
2210E2;0:16:0.75::15:s::::Ignition timing angle retard, cylinder 1
2210E3;0:16:0.75::15:s::::Ignition timing angle retard, cylinder 2
2210E4;0:16:0.75::15:s::::Ignition timing angle retard, cylinder 3
2210E5;0:16:0.75::15:s::::Ignition timing angle retard, cylinder 4
22120E;0:32:0.00000076294:::::::Knock sensor, cylinder 1
22120F;0:32:0.00000076294:::::::Knock sensor, cylinder 3
221210;0:32:0.00000076294:::::::Knock sensor, cylinder 4
221211;0:32:0.00000076294:::::::Knock sensor, cylinder 2
221272;0:16:0.1:-273.1:4:s::::Rear catalytic converter temperature, main catalytic converter model v
221290;0:16:0.023437:-273.15:4:::::Oxygen sensor 1 bank 1 ceramic temperature
22139C;0:16:0.1:-273.1:4:s::::Exhaust gas temperature at the probe before the front catalytic conver
2213A0;0:16:0.1:-273.1:4:s::::Coolant temperature modeled value
22149E;0:8:0.75:-48:4:::::Intake air temperature in intake manifold
221507;0:16:0.1::13:::::Cat. converter oxygen storage capacity measured
2215CA;0:16:0.01::1:s::100::Generator load normalized value
2216F3;0:16:0.5::17:::::Crankshaft speed
=FC00F1/17FE0077/17//*
22203F;0:16:::20:::::Torque limitation
222102;0:16:::17:s::::Input shaft speed
222103;0:16:::17:s::::Output shaft speed
222104;0:8::-40:4:::::Transmission fluid temperature
222131;0:16:::17:s::::Torque converter slip
22704E;0:8::-50:4:::::Transmission fluid temperature, calculated
22704F;0:8::-50:4:::::Transmission fluid temperature, maximum reached
227050;0:8::-2:4:::::Selected gear
227051;0:8::-55:4:::::Transmission fluid temperature, modeled max reached
227053;0:8:::20:::::Torque converter torque loss
227078;0:8::-55:4:::::Torque converter clutch status
=FC00F1/18FE007B///*
2202BD;8:24:::6:c::::Odometer, battery management system
225867;16:16:10::6:c::::Odometer, battery management system, second read"""
    const val BMW_0 = """=6F1/607//07/F1*
222540;0:24:::6:c::::Odometer
226335;24:8:::1:c::100::HV battery health
22DD68;0:16:0.01::3:c::::HV battery voltage
22DD69;0:32:0.01::2:scv:-10000:10000::HV battery current;0:32:0.01::2:v::10000::HV battery current
22DDBC;0:16:0.1::1:c::100::HV battery charge;16:16:0.1::1:c::100::HV battery charge, max;32:16:0.1::1:c::100::HV battery charge, min
22DDBF;0:16:0.001::3:c::::Lowest cell voltage;16:16:0.001::3:c::::Highest cell voltage
22DDC0;0:16:0.01::4:sc::::HV battery cell temperature, min;16:16:0.01::4:sc::::HV battery cell temperature, max;32:16:0.01::4:sc::::HV battery temperature
22DF71;0:16::::c::::Number of cells;16:8::::c::::Number of cells per module;24:8::::c::::Number of modules;32:8::::c::::Number of temperature sensors per module
22DFA0;0:16:0.01::5:c::::Cell capacity, min;16:16:0.01::5:c::::Cell capacity, max;32:16:0.01::5:c::::Cell capacity, average;48:16:0.0001::3:c::::Cell voltage, min;64:16:0.0001::3:c::::Cell voltage, max;80:16:0.0001::3:c::::Cell voltage, average;96:16:0.01::4:sc::::Cell temperature, min;112:16:0.01::4:sc::::Cell temperature, max;128:16:0.01::4:sc::::Cell temperature, average;144:16:0.0001:::c::::Cell resistance factor, min;160:16:0.0001:::c::::Cell resistance factor, max;176:16:0.0001:::c::::Cell resistance factor, average;192:16:0.01::1:c::::Cell state of charge, min;208:16:0.01::1:c::::Cell state of charge, max;224:16:0.01::1:c::::Cell state of charge, average;240:16:0.0001::3:c::::Cell OCV, min;256:16:0.0001::3:c::::Cell OCV, max;272:16:0.0001::3:c::::Cell OCV, average;288:16:0.0001:::c::::Aging factor
22E54A;0:16:0.01::3:c::::HV voltage, second reading
22E54B;0:16:0.01::3:c::::HV voltage, third reading
22E54D;0:16:0.01::3:c::::Battery voltage
22E553;0:16:0.001::3:c::::HV battery cell voltage, min;16:16:0.001::3:c::::HV battery cell voltage, max
22E554;0:16:0.001::3:c::32.767::HV battery cell 1 voltage;16:16:0.001::3:c::32.767::HV battery cell 2 voltage;32:16:0.001::3:c::32.767::HV battery cell 3 voltage;48:16:0.001::3:c::32.767::HV battery cell 4 voltage;64:16:0.001::3:c::32.767::HV battery cell 5 voltage;80:16:0.001::3:c::32.767::HV battery cell 6 voltage;96:16:0.001::3:c::32.767::HV battery cell 7 voltage;112:16:0.001::3:c::32.767::HV battery cell 8 voltage;128:16:0.001::3:c::32.767::HV battery cell 9 voltage;144:16:0.001::3:c::32.767::HV battery cell 10 voltage;160:16:0.001::3:c::32.767::HV battery cell 11 voltage;176:16:0.001::3:c::32.767::HV battery cell 12 voltage;192:16:0.001::3:c::32.767::HV battery cell 13 voltage;208:16:0.001::3:c::32.767::HV battery cell 14 voltage;224:16:0.001::3:c::32.767::HV battery cell 15 voltage;240:16:0.001::3:c::32.767::HV battery cell 16 voltage;256:16:0.001::3:c::32.767::HV battery cell 17 voltage;272:16:0.001::3:c::32.767::HV battery cell 18 voltage;288:16:0.001::3:c::32.767::HV battery cell 19 voltage;304:16:0.001::3:c::32.767::HV battery cell 20 voltage;320:16:0.001::3:c::32.767::HV battery cell 21 voltage;336:16:0.001::3:c::32.767::HV battery cell 22 voltage;352:16:0.001::3:c::32.767::HV battery cell 23 voltage;368:16:0.001::3:c::32.767::HV battery cell 24 voltage;384:16:0.001::3:c::32.767::HV battery cell 25 voltage;400:16:0.001::3:c::32.767::HV battery cell 26 voltage;416:16:0.001::3:c::32.767::HV battery cell 27 voltage;432:16:0.001::3:c::32.767::HV battery cell 28 voltage;448:16:0.001::3:c::32.767::HV battery cell 29 voltage;464:16:0.001::3:c::32.767::HV battery cell 30 voltage;480:16:0.001::3:c::32.767::HV battery cell 31 voltage;496:16:0.001::3:c::32.767::HV battery cell 32 voltage;512:16:0.001::3:c::32.767::HV battery cell 33 voltage;528:16:0.001::3:c::32.767::HV battery cell 34 voltage;544:16:0.001::3:c::32.767::HV battery cell 35 voltage;560:16:0.001::3:c::32.767::HV battery cell 36 voltage;576:16:0.001::3:c::32.767::HV battery cell 37 voltage;592:16:0.001::3:c::32.767::HV battery cell 38 voltage;608:16:0.001::3:c::32.767::HV battery cell 39 voltage;624:16:0.001::3:c::32.767::HV battery cell 40 voltage;640:16:0.001::3:c::32.767::HV battery cell 41 voltage;656:16:0.001::3:c::32.767::HV battery cell 42 voltage;672:16:0.001::3:c::32.767::HV battery cell 43 voltage;688:16:0.001::3:c::32.767::HV battery cell 44 voltage;704:16:0.001::3:c::32.767::HV battery cell 45 voltage;720:16:0.001::3:c::32.767::HV battery cell 46 voltage;736:16:0.001::3:c::32.767::HV battery cell 47 voltage;752:16:0.001::3:c::32.767::HV battery cell 48 voltage;768:16:0.001::3:c::32.767::HV battery cell 49 voltage;784:16:0.001::3:c::32.767::HV battery cell 50 voltage;800:16:0.001::3:c::32.767::HV battery cell 51 voltage;816:16:0.001::3:c::32.767::HV battery cell 52 voltage;832:16:0.001::3:c::32.767::HV battery cell 53 voltage;848:16:0.001::3:c::32.767::HV battery cell 54 voltage;864:16:0.001::3:c::32.767::HV battery cell 55 voltage;880:16:0.001::3:c::32.767::HV battery cell 56 voltage;896:16:0.001::3:c::32.767::HV battery cell 57 voltage;912:16:0.001::3:c::32.767::HV battery cell 58 voltage;928:16:0.001::3:c::32.767::HV battery cell 59 voltage;944:16:0.001::3:c::32.767::HV battery cell 60 voltage;960:16:0.001::3:c::32.767::HV battery cell 61 voltage;976:16:0.001::3:c::32.767::HV battery cell 62 voltage;992:16:0.001::3:c::32.767::HV battery cell 63 voltage;1008:16:0.001::3:c::32.767::HV battery cell 64 voltage;1024:16:0.001::3:c::32.767::HV battery cell 65 voltage;1040:16:0.001::3:c::32.767::HV battery cell 66 voltage;1056:16:0.001::3:c::32.767::HV battery cell 67 voltage;1072:16:0.001::3:c::32.767::HV battery cell 68 voltage;1088:16:0.001::3:c::32.767::HV battery cell 69 voltage;1104:16:0.001::3:c::32.767::HV battery cell 70 voltage;1120:16:0.001::3:c::32.767::HV battery cell 71 voltage;1136:16:0.001::3:c::32.767::HV battery cell 72 voltage;1152:16:0.001::3:c::32.767::HV battery cell 73 voltage;1168:16:0.001::3:c::32.767::HV battery cell 74 voltage;1184:16:0.001::3:c::32.767::HV battery cell 75 voltage;1200:16:0.001::3:c::32.767::HV battery cell 76 voltage;1216:16:0.001::3:c::32.767::HV battery cell 77 voltage;1232:16:0.001::3:c::32.767::HV battery cell 78 voltage
22E561;0:32:-0.01::2:sc:-1000:1000::High voltage battery current;16:16:-0.01::2:sc::::High voltage battery current
22E5C7;0:16:0.01:-50:31:c::::HV battery energy stored;16:16:0.01:-50:31:c::::HV battery energy capacity;24:8:::1:c::100::HV battery health
22E5CE;0:16:0.01::1:c::100::HV battery charge;16:16:0.01::1:c::100::Lowest cell state of charge;32:16:0.01::1:c::100::Highest cell state of charge
=6F1/60D//0D/F1*
22D240;0:16:::16:c::1000::Vehicle speed, instrument cluster
=6F1/612//12/F1*
224002;0:1:::25:c::::Air conditioning ready;3:1:::7:c::::Brake switch 2;4:1:::7:c::::Brake switch 1;5:1:::7:c::::Clutch switch;6:1:::25:c::::Engine running;7:1:::7:c::::Ignition on
22400B;40:8:0.01:::c::2::Lambda 1, excess air ratio
224015;8:8:::4:c::150::Intake air temperature
22402B;0:16:0.1::4:sc::::12V battery temperature;16:16:0.00025:6:3:c::::12V battery voltage;32:16:0.08:-200:2:c::::12V battery current
2240A9;0:8:::5:c::::Battery capacity;16:8:::5:c::::Original battery capacity
2240AD;0:8:::1:c::::Battery state of charge current;16:8:::1:c::::Battery state of charge last-1;32:8:::1:c::::Battery state of charge last-2;48:8:::1:c::::Battery state of charge last-3;64:8:::1:c::::Battery state of charge last-4;80:8:::1:c::::Battery state of charge last-5;96:16:::1:c::::Battery time in state of charge 0-40%;112:16:::1:c::::Battery time in state of charge 40-60%;128:16:::1:c::::Battery time in state of charge 60-70%;144:16:::1:c::::Battery time in state of charge 70-80%;160:16:::1:cv::::Battery time in state of charge 80-90%;160:16::::cv::::Battery time in state of charge 80-90%;176:16:::1:cv::::Battery time in state of charge 90-100%;176:16::::cv::::Battery time in state of charge 90-100%;192:16:::1:c::::Battery time in invalid state of charge
2240CB;104:8:0.5::1:c::100::Ethanol content, CAN broadcast, live
22411E;0:32::::c::::Running counter, raw, first four bytes;16:8:::4:c::200::Coolant temperature
224200;0:8:0.75:-48:4:c::::Intake air temperature, second reading
224201;0:16:0.00390625::9:c::::Barometric pressure
224202;0:16:0.00390625::9:c::::Manifold pressure, first reading
224203;0:16:0.1::27:c::::Air mass flow from the hot film sensor
224204;0:16:0.1:-273.15:4:c::::Engine temperature near coolant
224205;0:16:0.0078125::9:c::::Boost pressure
224206;0:16:0.03125::27:c::::Mass flow through throttle valve, bank 1
224300;0:8:0.75:-48:4:cv::::Engine temperature;0:8:0.7444444:-47.77778:4:cv::::Engine temperature;0:16:0.1:-273.15:4:c::::Engine temperature
224306;0:8:::17:c::::Confirmed target speed electric water pump
224307;0:8::::c::::Status message electric water pump
224308;0:8:::17:c::::Electric water pump volume flow target, total
224310;0:16:0.01:::scv::::Target coolant temperature;0:16:0.01::4:scv::::Target coolant temperature
224402;0:8::-60:4:c::::Engine oil temperature;0:16:0.75:-48:4:c::::Oil temperature after filter;8:8:0.5::4:c::::Engine oil temperature
224403;0:32:0.0001220703:::c::::Fuel consumption since the last oil change
224404;0:16:10::6:c::::Kilometers of oil
224405;0:16::::c::::Sensor raw value oil level
224406;0:16::::c::::Raw sensor value permittivity
224407;0:16::::c::::Sensor raw value oil temperature
224408;0:16:0.1:-273.15:4:cv::::Engine oil temperature;0:16:0.1::4:cv::::Engine oil temperature;0:16:0.1::4:scv::::Oil temperature unfiltered
224409;0:8:0.2929688:::c::::Unfiltered oil level;0:16:0.004::11:sc::::Unfiltered oil level
22440A;0:16:0.000091552734:::c::::Oil permittivity index
22440B;0:8:0.01:::c::::Oil country factor 1
22440C;0:8:0.01:::c::::Oil country factor 2
224411;0:16:10:::sc::::Remaining distance derived from fuel consumption
224412;0:16::::c::::Oil life
224418;0:16::::c::::Oil condition sensor status
224420;0:16:0.1::4:sc::::Inlet temperature oil pressure regulator
224421;0:16:0.000030518509:::scv::::Oil pressure regulator P component;0:16:0.00003052:::sv::::Oil pressure regulator P component
224422;0:16:0.000030518509:::scv::::Oil pressure regulator I component;0:16:0.00003052:::sv::::Oil pressure regulator I component
224423;0:16:0.000030518509:::scv::::Oil pressure regulator D component;0:16:0.00003052:::sv::::Oil pressure regulator D component
224425;0:16:0.1::4:sc::::Oil sump temperature
224426;0:8::::c::::Actual operating mode, oil pressure control
224427;0:8::::c::::Status request for oil level measurement
22442A;0:8::::c::::Oil temperature valid
22442C;0:8::::cv::::Oil level;0:8:::11:cv::::Raw value oil level
22442F;0:8:0.01::14:c::::Engine oil level above minimum
224436;0:16:0.1::9:cv::::Absolute oil pressure;0:16::::v::::Absolute oil pressure
224500;0:8::::c::::Engine rotation detected
224501;0:16:0.001:::scv::::Integrated offset of stroke adaptation;0:16:0.001::11:scv::::Integrated offset stroke adaptation
224502;0:8::::c::::Cylinder count
224503;0:8::::c::::Injector adaptation mask
224505;0:16:0.0078125::15:sc::::Intake camshaft timing target angle
224506;0:8:::4:c::200::Engine oil temperature;0:16:0.1:-273.15:4:cv::::Engine oil temperature;0:16::::cv::::Engine oil temperature sensor, raw;0:16:0.1::15:cv::::Inlet camshaft position
224507;0:16:0.1::15:cv::::Exhaust camshaft position;0:16:0.02197266::15:scv::::Exhaust camshaft edge angle
224508;0:8::::c::::Fuel cut learning by RPM
224509;0:8::::c::::Fuel cut learning for catalyst heating
22450C;0:8::::c::::Crankshaft adaptation intake takes place
22450D;0:8::::c::::Crankshaft adaptation exhaust takes place
22450E;0:16:0.02197266::15:sc::::Cam timing offset
224510;0:8::::c::::Variable valve lift position error
224511;0:8::::c::::Variable valve timing position control, vibration detected
224512;0:8::::c::::Variable valve timing overloaded
224513;0:8::::c::::Variable valve timing overload, stuck actuator
224514;0:8::::c::::Variable valve lift learning enabled
224515;0:8::::c::::Variable valve lift stop learning request
224516;0:8::::c::::Variable valve timing stop learning status
224517;0:16:0.02197266::15:sc::::Exhaust camshaft reference 0
224518;0:16:0.02197266::15:sc::::Exhaust camshaft reference 1
224519;0:16:0.02197266::15:sc::::Exhaust camshaft reference 2
22451A;0:16:0.02197266::15:sc::::Exhaust camshaft reference 3
22451B;0:16:0.02197266::15:sc::::Exhaust camshaft reference 4
22451C;0:16:0.02197266::15:sc::::Exhaust camshaft reference 5
224520;0:16:0.01525879:::c::::Effective engine power
224521;0:16:0.1::27:c::::Fuel mass flow
224522;0:16:0.02119141::24:cv::::Homogeneous fuel mass target 0;0:16:0.02119478::24:v::::Homogeneous fuel mass target 0
224523;0:16:0.02119141::24:cv::::Homogeneous fuel mass target 1;0:16:0.02119478::24:v::::Homogeneous fuel mass target 1
224524;0:16:0.02119141::24:cv::::Homogeneous fuel mass target 2;0:16:0.02119478::24:v::::Homogeneous fuel mass target 2
224525;0:16:0.02119141::24:cv::::Homogeneous fuel mass target 3;0:16:0.02119478::24:v::::Homogeneous fuel mass target 3
224526;0:16:0.02119141::24:cv::::Homogeneous fuel mass target 4;0:16:0.02119478::24:v::::Homogeneous fuel mass target 4
224527;0:16:0.02119141::24:cv::::Homogeneous fuel mass target 5;0:16:0.02119478::24:v::::Homogeneous fuel mass target 5
22452A;0:16:0.1::15:sc::::Target exhaust spread, variable camshaft control
22452B;0:16:0.1::15:sc::::Target intake spread, variable camshaft control
22452C;0:16:0.1::15:sc::::Actual exhaust spread
22452E;0:16:0.1::15:sc::::Actual intake spread
224530;0:8::::c::::Injection mode 0
224531;0:8::::c::::Injection mode 1
224532;0:8::::c::::Injection mode 2
224533;0:8::::c::::Injection mode 3
224534;0:8::::c::::Injection mode 4
224535;0:8::::c::::Injection mode 5
224536;0:16:0.0125::9:sc::::Boost pressure control difference, bank 1
224537;0:16:0.0125::9:sc::::Boost pressure control difference, bank 2
224600;0:16:0.02441406::1:scv::::Throttle valve angle related to the lower stop;0:16:0.0078125::1:scv::::Relative throttle position
224601;0:16:0.001525879::1:c::::Throttle valve angle target, lower stop
224602;0:16:0.001::11:c::::Predicted intake valve lift
224603;0:16:0.001::11:c::::Intake valve lift target, filtered
224604;0:16:0.125::2:sc::::Generator current
224606;0:16:0.08:-200:2:c::::Battery current
224609;0:16:0.02::3:c::::Battery voltage at the engine computer
22460A;0:16:0.015::3:c::::Current battery voltage
22460B;0:16:0.00025:6:3:c::::Battery sensor voltage
22460C;0:16:0.02348363::3:cv::::Battery voltage recorded by the analog-to-digital converter;0:16:0.023481::3:v::::Battery voltage value recorded by the AD converter
22460D;0:16:0.004:-100:1:c::::Shutdown correction value
22460E;0:16:0.004:-100:1:c::::Distance to starting ability
224611;0:8::::c::::Electric fan duty cycle
224612;0:8::::c::::Cooling fan test enabled
224616;0:8:0.1::10:c::::Input value for load response time, physical
224617;0:16:0.1::20:sc::::Accepted generator torque
22461A;0:8:0.1:10.6:3:c::::Nominal voltage regulator generator 1
224650;0:8:0.75:-48:4:c::::Transmission temperature
224651;0:16:0.001525879::1:c::::Wastegate control duty cycle
224653;0:16:0.001220703::3:c::::Sensor voltage, electric wastegate position sensor
224654;0:16:0.0009765625::11:sc::::Raw value, electric wastegate position sensor
224655;0:16:0.001220703::3:c::::Sensor voltage, electric wastegate position sensor, bank 2
224656;0:16:0.0009765625::11:sc::::Raw value, electric wastegate position sensor, bank 2
224659;0:16:0.0009765625::11:sc::::Electric wastegate target position
224680;0:8::::c::::Idle speed learned
224683;0:16:0.1453247::17:c::::Gearbox input speed
224700;0:8::::c::::Upstream oxygen sensor ready
224702;0:16:0.0004882812::3:c::::Offset corrected probe voltage before catalyst, wide-range lambda prob
224703;0:16:0.0004882812::3:c::::Offset corrected probe voltage before catalyst, wide-range lambda prob
224704;0:16:0.0002441406:::c::::Lambda target limit 1
224705;0:16:0.0002441406:::c::::Lambda target limit bank 2
224712;0:8::::c::::Number of dense EVAP systems recognized by diagnosis
224800;0:8::::c::::Clutch pedal code
224801;0:8::::c::::Clutch switch code
224802;0:8::::c::::Pedal map change status
224804;0:8::::c::::Hood signal valid
224806;0:8:0.75:-48:4:c::::Controller temperature
224807;0:16:0.5::17:scv::8000::Engine speed;0:16:0.25::17:v::::Engine speed
224808;0:16:0.25::17:cv::::Target idle speed;0:16:0.5::17:scv::::Target idle speed
224809;0:8::::c::::Idle control status
22480A;0:32:::6:c::::Odometer, engine computer, second reading
22480B;0:16:0.01220703::1:scv::100::Accelerator pedal position;0:16:0.001525879::1:v::::Normalized accelerator pedal angle;0:16:0.01220703::1:sv::::Accelerator pedal angle, normalized
22480C;0:16:0.0234375::1:cv::::Engine load, target;0:16:0.015625::1:cv::::Engine load, target
22480D;0:16:0.05:-64:15:c::::Road longitudinal slope, estimated
22480E;0:8::::c::::Quality longitudinal slope
22480F;0:8::::c::::Quality road slope
224810;0:16:0.05:-64:15:c::::Road cross slope, estimated
224811;0:8:0.217::26:sc::::Vehicle longitudinal acceleration
224812;0:16:0.0015625::26:sc::::Vehicle lateral acceleration
224880;0:8:0.78125::1:c::::Minimum ignition reserve at idle
224881;0:8:0.78125::1:c::::Minimum ignition reserve off idle
2248D0;0:16:10::6:c::::Estimated distance until the gasoline particulate filter is full of as
224A00;0:16:::6:c::::Average distance between critical dual-mass flywheel faults
224A01;0:16:10::21:c::::Average time between critical dual-mass flywheel faults
224A13;0:16:0.004882812:-1:3:c::::Lambda probe voltage after the catalytic converter
224A1B;0:8::::c::::Electric fuel pump
224A1D;0:16:0.004882812::3:c::::Brake vacuum voltage
224A21;0:8:0.75:-48:4:::::Coolant temperature, sensor value, low-pass filtered;0:16:0.1:-273.15:4:scv:-40:200::Coolant temperature, filtered;0:16:0.1:-273.14:4:sv::::Coolant temperature, sensor value after low-pass filtering
224A2D;0:16:0.0078125::9:c::::Intake manifold pressure
224A2E;0:16:::17:c::::Rev limiter
224A30;0:16:0.007104492:::scv::::Uneven running, cylinder 1;0:16:0.006317139:::scv::::Uneven running cylinder 1;0:16:0.0625:::scv::::Uneven running, cylinder 1
224A31;0:16:0.006317139:::scv::::Uneven running cylinder 2;0:16:0.007104492:::scv::::Uneven running, cylinder 2;0:16:0.0625:::scv::::Uneven running, cylinder 2
224A32;0:16:0.007104492:::scv::::Uneven running, cylinder 3;0:16:0.006317139:::scv::::Uneven running cylinder 3;0:16:0.0625:::scv::::Uneven running, cylinder 3
224A33;0:16:0.006317139:::scv::::Uneven running cylinder 4;0:16:0.007104492:::scv::::Uneven running, cylinder 4;0:16:0.0625:::scv::::Uneven running, cylinder 4
224A34;0:16:0.006317139:::scv::::Uneven running cylinder 5;0:16:0.0625:::scv::::Uneven running, cylinder 5;0:16:0.007104492:::sv::::Uneven running cylinder logical 2, physical 5
224A35;0:16:0.006317139:::scv::::Uneven running cylinder 6;0:16:0.0625:::scv::::Uneven running, cylinder 6;0:16:0.007104492:::sv::::Uneven running cylinder logical 4, physical 8
224A37;0:16:0.004882812::3:c::::Normalized reference level knock control cylinder 1;0:32:0.000000762939:::cv::::Knock reference, cylinder 1;0:32:0.0000007629:::cv::::Normalized knock control reference level, cylinder 1
224A38;0:16:0.004882812::3:c::::Normalized reference level knock control cylinder 2;0:32:0.0000007629:::cv::::Normalized knock control reference level, cylinder 2;0:32:0.000000762939:::cv::::Knock reference, cylinder 2
224A39;0:16:0.004882812::3:c::::Normalized reference level knock control cylinder 3;0:32:0.000000762939:::cv::::Knock reference, cylinder 3;0:32:0.0000007629:::cv::::Normalized knock control reference level, cylinder 3
224A3A;0:16:0.004882812::3:c::::Normalized reference level knock control cylinder 4;0:32:0.0000007629:::cv::::Normalized knock control reference level, cylinder 4;0:32:0.000000762939:::cv::::Knock reference, cylinder 4
224A3B;0:16:0.004882812::3:c::::Normalized reference level knock control cylinder 5;0:32:0.0000007629:::c::::Normalized knock control reference level, cylinder 5
224A3C;0:16:0.004882812::3:c::::Normalized reference level knock control cylinder 6;0:32:0.0000007629:::c::::Normalized knock control reference level, cylinder 6
224A43;0:16:0.0625:::scv::::Uneven running, cylinder 7;0:16:0.007104492:::sv::::Uneven running cylinder logical 5, physical 6
224A44;0:16:0.0625:::scv::::Uneven running, cylinder 8;0:16:0.007104492:::sv::::Uneven running cylinder logical 6, physical 3
224A45;0:16:0.0625:::scv::::Uneven running, cylinder 9;0:16:0.007104492:::sv::::Uneven running cylinder logical 7, physical 7
224A47;0:16:0.0625:::sc::::Uneven running, cylinder 11
224A48;0:16:0.0625:::sc::::Uneven running, cylinder 12
224A49;0:16:0.1::15:sc::::Ignition timing, cylinder 1
224A4A;0:16:0.1::15:sc::::Ignition timing, cylinder 2
224A4B;0:8:0.3921569::1:c::::Engine load 2
224A4C;0:16:0.1::15:sc::::Ignition timing, cylinder 3
224A4D;0:16:0.1::15:sc::::Ignition timing, cylinder 4
224A4E;0:16:0.1::15:sc::::Output ignition angle 4
224A4F;0:16:0.1::15:sc::::Output ignition angle 5
224A5B;0:8:0.01:::c::::Normalized heater output of lambda probe 2 behind the catalyst, bank 2
224A6C;0:8:0.001::1:sc::::Correction factor for the amount of fuel
224A77;0:16:0.001525879::1:c::::Output duty cycle for the tank ventilation valve
224A86;0:16:0.000030518509:::cv::::Multiplicative mixture correction of mixture adaptation, bank 2;0:16:0.00003052:::v::::Multiplicative mixture correction of the mixture adaptation
224A94;0:16:0.0078125::15:scv::::Saved camshaft target angle, exhaust;0:16:0.015625::15:scv::::Saved exhaust camshaft target angle
224A9D;0:16:0.000030518509:::c::::Multiplicative mixture correction of mixture adaptation
224AB0;0:16:0.00390625::9:c::::Boost pressure, set point
224AB1;0:16:0.01::16:cv::255::Vehicle speed;0:16:0.0078125::16:cv::::Vehicle speed
224AB4;0:32:0.1::10:c::::Operating hours counter accurate to the second
224ABF;0:16:0.003891051::38:c::::Consumption without regulator
224AC0;0:16:0.003891051::38:c::::Consumption with regulator
224ACC;0:16::::c::::Air damper target position in steps
224ACD;0:16::::c::::Air damper actual position in steps
224ACE;0:8:0.5019608:::c::::Air damper target position, degrees
224ACF;0:8:0.5019608:::c::::Air damper actual position, degrees
224AD2;0:8::::c::::Air flap - upper air flap status
224AD3;0:8::::c::::Air flap - lower air flap status
224AD5;0:8:0.75:-48:4:c::::Fuel temperature
224AEB;0:16:0.001525879::1:c::::Engine temperature below 98 degrees
224AEC;0:16:0.001525879::1:c::::Engine temperature between 98 and 112 degrees
224AED;0:16:0.001525879::1:c::::Engine temperature between 113 and 120 degrees
224AEE;0:16:0.001525879::1:c::::Engine temperature between 121 and 125 degrees
224AEF;0:16:0.001525879::1:c::::Engine temperature above 125 degrees
224AF0;0:16:0.001525879::1:c::::Temperature below 80 degrees
224AF1;0:16:0.001525879::1:c::::Engine oil temperature between 80 degrees and 110 degrees
224AF2;0:16:0.001525879::1:c::::Engine oil temperature between 110 degrees and 135 degrees
224AF3;0:16:0.001525879::1:c::::Engine oil temperature between 135 degrees and 150 degrees
224AF4;0:16:0.001525879::1:c::::Engine oil temperature greater than 150 degrees
224AF5;0:16:0.001525879::1:c::::Transmission oil temperature less than 80 degrees
224AF6;0:16:0.001525879::1:c::::Transmission oil temperature between 80 degrees and 109 degrees
224AF7;0:16:0.001525879::1:c::::Transmission oil temperature between 110 degrees and 124 degrees
224AF8;0:16:0.001525879::1:c::::Transmission oil temperature between 125 degrees and 129 degrees
224AF9;0:16:0.001525879::1:c::::Transmission oil temperature greater than 129 degrees
224AFA;0:16:0.001525879::1:c::::Ambient temperature less than 3 degrees
224AFB;0:16:0.001525879::1:c::::Ambient temperature between 3 degrees and 19 degrees
224AFC;0:16:0.001525879::1:c::::Ambient temperature between 20 degrees and 29 degrees
224AFD;0:16:0.001525879::1:c::::Ambient temperature between 30 degrees and 39 degrees
224AFE;0:16:0.001525879::1:c::::Ambient temperature greater than 39 degrees
224B10;0:16::::c::::Super knock
224B23;0:16::::c::::Misfire count, cylinder 1
224B24;0:16::::c::::Misfire counter 2
224B25;0:16::::c::::Misfire counter 3
224B30;0:16::::c::::Misfire counter 4
224B31;0:16::::c::::Misfire counter 5
224B32;0:16::::c::::Misfire counter 6
224B33;0:16::::c::::Misfire detection counter, cylinder 7
224B34;0:16::::c::::Misfire detection counter, cylinder 8
224B35;0:16::::c::::Misfire detection counter, cylinder 9
224B40;0:16::::c::::Misfire detection counter, cylinder 10
224B41;0:16::::c::::Misfire detection counter, cylinder 11
224B42;0:16::::c::::Misfire detection counter, cylinder 12
224B50;0:16:0.0625:::sc::::Cylinder-specific angular acceleration, cylinder 1
224B51;0:16:0.0625:::sc::::Cylinder-specific angular acceleration, cylinder 2
224B52;0:16:0.0625:::sc::::Cylinder-specific angular acceleration, cylinder 3
224B53;0:16:0.0625:::sc::::Cylinder-specific angular acceleration, cylinder 4
224B54;0:16:0.0625:::sc::::Cylinder-specific angular acceleration, cylinder 5
224B55;0:16:0.0625:::sc::::Cylinder-specific angular acceleration, cylinder 6
224B56;0:16:0.0625:::sc::::Cylinder-specific angular acceleration, cylinder 7
224B57;0:16:0.0625:::sc::::Cylinder-specific angular acceleration, cylinder 8
224B64;0:16:0.0625:::sc::::Cylinder-specific angular acceleration, cylinder 9
224B65;0:16:0.0625:::sc::::Cylinder-specific angular acceleration, cylinder 10
224B66;0:16:0.0625:::sc::::Cylinder-specific angular acceleration, cylinder 11
224B67;0:16:0.0625:::sc::::Cylinder-specific angular acceleration, cylinder 12
224C5B;16:16:0.1::4:c::1200::Exhaust gas calculated temperature
22541D;0:8::::c::::External charge detected during sleep phase
22541E;0:8::::c::::External charging active
225421;0:16:0.001::3:c::::Voltage requirement, 12V basis
225422;0:8::::c::::Reference point for the voltage requirement, 12V basis
225433;0:16:0.1:::c::::Oxygen storage capacity of catalyst 1, bank 1
225442;0:16:0.00390625:::c::::Injection current, maximum fuel mass flow of injectors
225443;0:8::::c::::Information about motoring out
225444;0:16:0.01:::sc::::Soot mass in the gasoline particulate filter, bank 1
225446;0:16:0.0078125:::sc::::Adapted ash mass in the gasoline particulate filter, bank 1
225447;0:16:0.0078125:::sc::::Adapted ash mass in the gasoline particulate filter, bank 2
225448;0:16:0.0078125:::sc::::Adapted total loading of the gasoline particulate filter, bank 1
225449;0:16:0.0078125:::sc::::Adapted total loading of the gasoline particulate filter, bank 2
225452;0:16:0.2929688::11:c::::Oil level minimum detection, last level, flash-resistant
225457;0:8:0.1:-12.8:14:c::::Key refill quantity
225458;0:8:0.1:::c::::Refill quantity for the engine oil
225463;0:16:0.1::9:sc::::Low fuel pressure sensor, raw fuel pressure value
225476;0:8::::c::::48V on-board network status
225477;0:8::::c::::48V on-board network status relay
22547A;0:8:0.5::1:c::::48V battery state of charge
22547B;0:16:0.02::3:c::::48V battery voltage
22547C;0:16:0.025:-819.15:2:c::::48V battery current
22547E;0:8::::c::::48V electrical system discharge protection
22547F;0:16:0.2::2:sc::::48V on-board network generator current
225480;0:16:0.1::3:c::::48V on-board network generator voltage
225481;0:16:::30:sc::::48V on-board network discharge power, long drive
225482;0:16:::30:sc::::48V on-board network discharge power, medium drive
225483;0:16:::30:sc::::48V on-board network discharge power, short drive
225484;0:16:::30:sc::::48V on-board network charging power, medium
225485;0:16:::30:sc::::48V on-board network power, short drive
225486;0:16:0.0234375::15:c::::Crankshaft position at the start command
225489;0:16:100::6:sc::::Extrapolated remaining distance of the spark plug set
22548A;0:16::::c::::Generator diagnosis status, extended
22549E;0:16:0.1::1:c::::Water injection metering valve duty cycle
22549F;0:8::::c::::Water injection engine shut-off valve
2254A0;0:16:0.1::1:c::::Water injection vent valve
2254A1;0:16:0.03125::27:c::::Water injection target water mass flow, both banks
2254A2;0:16:0.1::9:sc::::Water injection relative water pressure
2254A3;0:16::::c::::Water injection frost counter, water pressure sensor
2254A7;0:8:10::1:c::::Water level of the water control device
2254A8;0:16:0.01::14:c::::Available water in the water control device
2254B6;0:16:0.1:-273.14:4:sc::::Simulated mean temperature of the gasoline particulate filter, bank 1
2254B7;0:16:0.1:-273.14:4:sc::::Measured temperature before the gasoline particulate filter
2254B8;0:16:0.1:-273.14:4:sc::::Measured temperature after the gasoline particulate filter
2254BF;0:16:0.00390625::9:c::::Simulated pressure after the gasoline particulate filter, bank 1
2254C0;0:16::::c::::Ventilation valve actuation counter
2254C2;0:16::::c::::Engine shut-off valve actuation counter
2254C6;0:16::::c::::Dosing valve 2 actuation counter
22550B;0:16:0.00005:::c::::Current fuel viscosity
22550D;0:8:0.3921569::1:c::::Alcohol percentage in the fuel
22550E;0:32::::c::::Injection counter current reading since the very beginning
22550F;0:32:::10:sc::::Shutdown time, 32-bit
225511;0:16:0.1::27:sc::::Air mass flow participating in combustion
225512;0:8:0.5:-40:4:c::::Ambient temperature
225513;0:8:0.5:-40:4:c::::Ambient temperature, unfiltered
225514;0:16:0.1:-273.14:4:sc::::Ambient temperature, physical raw value
225515;0:16:0.1:-273.14:4:sc::::Engine temperature at the first start of the driving cycle, linear
225516;0:16:0.1:-273.14:4:sc::::Maximum engine temperature reached
225517;0:16:0.1:-273.14:4:sc::::Minimum engine temperature reached
225518;0:16:0.1:-273.14:4:sc::::Minimum raw value of the intake air temperature
225519;0:16:0.1:-273.14:4:sc::::Maximum raw value of the intake air temperature
22551A;0:16:0.1:-273.14:4:sc::::Model-calculated maximum intake air temperature
22552E;0:8::::c::::Status of frictional connection in monitoring function
225531;0:16:::20:sc::::Coordinated target torque at the wheel
225532;0:16:0.001::26:sc::::Linear acceleration
225533;0:16:0.001::26:sc::::Acceleration of the secondary axis
225534;0:32::::c::::Status emergency running of the entire engine
225536;0:8::::c::::Status clutch K0
225537;0:16:0.5:-5000::c::::Electric motor speed
22553A;0:16:0.001::26:sc::::Acceleration of the primary axis
22553B;0:16:::20:sc::::Target wheel torque from accelerator pedal request
22553C;0:32::::c::::Torque limitation status
225541;0:8::::c::::Actual gear in the monitoring function from gear sensor
225549;0:16:0.001::3:c::::Additional energy storage voltage
22554B;0:8::::c::::Irregular combustion event counter
225559;0:16:0.001::9:sc::::Crankcase ventilation pressure, measured
225562;0:16:0.1::15:sc::::Target eccentric angle VVT
22556F;0:8:::1:c::::Additional energy storage state of charge
225571;0:8::-127:4:c::::Additional energy storage temperature
225572;0:16:0.05:-1638.35:2:c::::Additional energy storage current
225578;0:16:0.000015259022:::c::::Estimated soot loading factor
22558B;0:16:0.001:::sc::::Adapted ash mass in the particle filter
22558C;0:16:0.001:::sc::::Adapted total loading of the particle filter
22558E;0:32:::6:cv::::Odometer, engine computer;0:32:::6:scv::::Mileage of fuel delivery module
22558F;0:32:0.5::29:c::::Engine operating hours
225598;0:16:0.001:::sc::::Adapted ash mass in the particulate filter, bank 2
225599;0:16:0.001:::sc::::Adapted total loading of the particulate filter, bank 2
22559C;0:16:0.0009765625::11:sc::::Raw position of lower mechanical stop, electric wastegate, closed, ban
22559D;0:16:0.0009765625::11:sc::::Raw position of upper mechanical stop, electric wastegate, flap open, 
2255A4;0:16::::c::::Counter of estimated burn-free spark plug soot processes
2255A5;0:16:0.1:-273.14:4:sc::::Roughly estimated spark plug temperature
2255A7;0:8::::c::::Status of wake-up terminal 15
2255A8;0:8::::c::::Status terminal 15-3
2255A9;0:8::::c::::Status of supply voltage load ignition
2255C8;0:16:0.1:-273.14:4:sc::::Temperature sensor before the gasoline particulate filter, bank 1
2255C9;0:16:0.2::0:sc::::Raw voltage of the temperature sensor before the gasoline particulate 
2255CB;0:16:0.1:-273.14:4:sc::::Temperature sensor before the gasoline particulate filter, bank 2
2255CC;0:16:0.2::0:sc::::Raw voltage of the temperature sensor before the gasoline particulate 
2255CE;0:16:0.1:-273.14:4:sc::::Temperature sensor after the gasoline particulate filter, bank 1
2255CF;0:16:0.2::0:sc::::Raw voltage of the temperature sensor after the gasoline particulate f
2255D1;0:16:0.1:-273.14:4:sc::::Temperature sensor after the gasoline particulate filter, bank 2
2255D2;0:16:0.2::0:sc::::Raw voltage of the temperature sensor after the gasoline particulate f
225607;0:8::::c::::Actual speed
225608;0:16:0.1::3:sc::::Supply voltage
225609;0:8:0.2::2:c::::Power consumption
22560A;0:16::-50:4:sc::::Temperature on the electronics
225615;0:8::::c::::Status learning process misfire detection
225616;0:16:0.01:::sc::::Temperature difference of the respective cooling demand
225617;0:16:0.01:::sc::::Temperature difference of the respective cooling demand when switching
225618;0:16:0.01::1:sc::::Filtered fuel flow
225621;0:16:0.006103516::12:c::::Rail pressure corrected by the learned sensor offset
225624;0:8:0.75::15:sc::::Current output ignition angles
225626;0:16:0.1::15:sc::::Actual exhaust spread, bank 2
225627;0:16:0.1::15:sc::::Actual intake spread, bank 2
225629;0:16:0.1::27:c::::Air mass flow air mass meter, 16-bit, bank 2
22562A;0:8:0.75:-48:4:c::::Intake air temperature, linear and converted, bank 2
22562C;0:16:0.001::3:c::::Basic electrical system generator voltage
22562D;0:16:::2:sc::::Basic electrical system generator power
22562E;0:8::::c::::Basic electrical system producer status
22562F;0:16:::2:sc::::Basic electrical system converter current
225634;0:16:20::0:sc::::Engine computer supply voltage
22563B;0:16:0.0002441406:::c::::Current ideal air-fuel ratio
225640;0:16:0.0002441406:::cv::2::Actual lambda from probe;0:16:0.0002441406:::v::::Actual lambda from probe
225642;0:16:0.5:-1023:20:c::::Torque reserve
225643;0:16:0.1:::sc::::Torque of torque adaptation
22564F;0:8::::c::::Internal gear, including neutral and reverse
225652;0:8::::c::::Status bit whether intelligent alternator control high active
225653;0:8::::c::::Status bit whether intelligent alternator control medium is active
225655;0:16:0.1::3:c::::Default generator target voltage, output value
225656;0:16:0.001192:::c::::Fuel volume flow
225658;0:16:0.02::12:c::::Filtered rail pressure actual value, absolute pressure
225665;0:16:0.01::1:sc::::Output duty cycle for the controller
2256A5;0:16:0.001:1:3:c::::Lithium-ion starter battery voltage cell 1
2256A6;0:16:0.001:1:3:c::::Lithium-ion starter battery voltage cell 2
2256A7;0:16:0.001:1:3:c::::Lithium-ion starter battery voltage cell 3
2256A8;0:16:0.001:1:3:c::::Lithium-ion starter battery voltage cell 4
2256A9;0:8::::c::::Lithium ion starter battery, cell balancing status
2256AA;0:8::::c::::Lithium-ion starter battery, degree of cell imbalance
2256AB;0:8::::c::::Lithium ion starter battery - deep discharge status, single cell
2256AC;0:16:::2:c::::Lithium-ion starter battery, maximum permissible discharge current
2256AD;0:16:::2:c::::Lithium-ion starter battery, maximum permissible charging current
2256AE;0:16:0.001::3:c::::Lithium-ion starter battery, nominal voltage of the storage unit
2256AF;0:8:0.002::40:c::::Lithium-ion starter battery, internal resistance quality value
2256B6;0:16:0.0125::9:c::::Average of the pressure sensor values of all existing pressure sensors
2256B8;0:8::::c::::Pressure sensor diagnosis status
2256C1;0:16:0.02::12:c::::Target rail pressure control, 56C1
2256C2;0:16:0.02::12:c::::Filtered rail pressure actual value from CAN, absolute pressure
2256D5;0:16:0.001::3:sc::::Voltage behind the injection/ignition relay
2256D7;0:16:0.02::12:c::::Fuel rail pressure
2256DA;0:16:0.001::9:sc::::Pressure value of the crankcase differential pressure sensor
2256DB;0:16:0.2::0:sc::::Crankcase differential pressure sensor voltage
2256DD;0:16:0.00390625::9:sc::::Difference between pressure value sensor and model
2256E0;0:16:0.001::9:sc::::Adapted crankcase ventilation pressure
2256E1;0:16:0.01:::sc::::Output duty cycle for the controller, 56E1
2256ED;0:16:0.001::3:c::::Pole voltage of the energy storage
2256EE;0:16:0.05::2:sc::::Current of the energy storage
2256EF;0:8:::4:sc::::Energy storage temperature
2256F0;0:8:::1:sc::::State of charge of the energy storage
2256F1;0:8:::1:sc::::State of charge quality value of the energy storage
2256F2;0:16:0.001::3:c::::Cell voltage, cell 1
2256F3;0:16:0.001::3:c::::Cell voltage, cell 2
2256F4;0:16:0.001::3:c::::Cell voltage, cell 3
2256F5;0:16:0.001::3:c::::Cell voltage, cell 4
2256F6;0:16:0.001::3:c::::Cell voltage, cell 5
2256F7;0:16:0.001::3:c::::Cell voltage, cell 6
2256FA;0:16:0.001::26:sc::::Maximum permissible vehicle acceleration
225700;0:16:0.1::20:sc::::Desired transmission input torque, main drive axle, without dynamic fi
225705;0:8::::c::::Assembly mode currently active
225717;0:16:0.1::20:sc::::Actual transmission input torque, combustion engine
225734;0:8::::c::::Status of transmission interventions via CAN
225738;0:16:0.00390625::9:c::::Low-pass filtered intake manifold pressure
22573A;0:16:0.00390625::9:sc::::Intake manifold target differential pressure
22573C;0:16:0.0078125::9:sc::::Differential pressure before throttle, start to end of dynamic test
22575F;0:16:0.0001:::sc::::Relative state of charge
225761;0:16:0.015625:::sc::::Clutch temperature
225763;0:16:0.1:-273.14:4:sc::::Actual physical value
225769;0:16:0.001::11:c::::Target stroke adjustment
22576A;0:16:0.0009765625::11:sc::::Raw position of upper mechanical stop, electric wastegate, flap open
22576B;0:16:0.0009765625::11:sc::::Raw position of lower mechanical stop, electric wastegate, closed
225773;0:16:0.001:::sc::::Ash influence
225774;0:16:0.001:::sc::::Soot mass in the particle filter
225775;0:16:0.1::15:c::::Altitude correction factor
225781;0:16:0.000030518509:::c::::Voltage of rear cat sensor lambda
225784;0:32:::10:sc::::Operating time since the last successful regeneration
225788;0:8:0.390625::1:c::::Electric fan target speed from heat management
22578C;0:16:0.1:-273.14:4:sc::::Raw temperature of intake air temperature sensor 3
22578D;0:16:0.125::2:sc::::Machine output current
22579B;0:16:0.1:-273.14:4:scv::::Temperature in the particulate filter, bank 1;0:16:0.1:-273.14::sv::::Particulate filter temperature, bank 1;0:16:0.1:-273.14:4:sv:-273.14:::Temperature in the particulate filter, bank 1
22579E;0:16:0.1:-273.14:4:scv::::Temperature in the particulate filter, bank 2;0:16:0.1:-273.14::sv::::Particulate filter temperature, bank 2
2257A0;0:16:0.001525879::1:c::::Reference torque for misfire detection
2257A1;0:16:0.1::27:c::::Target air mass flow
2257A3;0:32::::c::::Total reflex starts at the last starter exchange
2257A4;0:32::::c::::Total number of starts at the last starter exchange
2257A9;0:16:0.1::9:sc::::Raw pressure value, gasoline particulate filter pressure sensor
2257AD;0:16:0.03125::27:cv::::Air mass flow air mass meter, corrected and filtered, for flow control;0:16:0.1::27:cv::::Filtered air mass flow
2257AE;0:16:0.001525879::1:c::::Target speed electric fan heat management default
2257B4;0:8:::17:c::::Target speed of electric water pump for turbocharger bearing housing c
2257B5;0:16:::17:c::::Generator speed
2257C1;0:16:0.0125::9:cv::::Boost pressure from the sensor, average;0:16:0.0078125::9:cv::::Pressure before throttle
2257C3;0:16:0.1::4:cv::200::Engine oil temperature, alternate;0:16:0.1::15:scv::::Intake camshaft spread;0:16:0.1::15:v::::Intake camshaft timing spread
2257C9;0:16:0.2::0:sc::::Raw voltage of the gasoline particulate filter pressure sensor, ADC
2257CA;0:16:0.00390625::9:c::::Intake manifold pressure from the manifold pressure sensor
2257D0;0:16:0.00390625::9:sc::::Filtered pressure difference, ambient minus intake manifold
2257D1;0:16:0.00390625::9:c::::Pressure at the suction jet pump
2257D2;0:16:0.00390625::9:c::::Ejector pump pressure, raw value
2257DB;0:16:0.0125::9:c::::Target intake manifold pressure
2257E1;0:16:0.046875::1:c::::Relative fuel mass
2257E3;0:16:::21:cv::::Time since the last refueling;0:16::::cv::::Time since the last refueling
2257F0;0:8::::c::::Operating status of the electrical wastegate
2257F5;0:16:0.000030518509:::c::::Average of measured air mass meter values for mass flow diagnosis at i
2257FB;0:16:0.003051758::1:sc::::Intake camshaft adjuster duty cycle, bank 1
2257FE;0:16:0.001525879::1:c::::Output duty cycle for the tank ventilation valve
225800;0:16:0.1::10:c::::Time counter from end of start
225801;0:16:0.00390625::9:c::::Barometric pressure, second reading
225802;0:8::::c::::Lambda control flags
225803;0:8::::c::::Lambda control code 2
225804;0:8:0.390625::1:c::::Relative air charge
225805;0:8:0.75:-48:4:c::::Engine temperature, linear and converted;0:16:0.1:-273.15:4:c::::Engine coolant temperature
225806;0:16:0.003051758:-100:1:c::::Lambda correction
225807;0:16:0.000030518509:::cv::::Factor from lambda control adaptation for bank 1;0:16:0.00003052:::v::::Factor from lambda control adaptation for bank 1
225809;0:16:0.000030518509:::cv::::Total lambda adaptation, bank 2;0:16:0.00003052:::v::::Lambda adaptation total, bank 2
22580A;0:16:0.09375:5:4:c::::Sensor temperature
22580B;0:16:0.00390625::9:c::::Intake manifold absolute pressure
22580C;0:8:40::17:c::::Engine speed in 40 rpm steps
22580E;0:8:0.75::15:sc::::Firing angle cylinder 1
22580F;0:8:0.75:-48:4:c::::Intake air temperature
225811;0:8::::cv::::Engine oil level;0:8:0.01::14:cv::::Relative engine oil level above minimum
225812;0:16:0.1::27:c::::Air mass meter flow, air mass meter
225813;0:8:0.75::1:cv::::Engine load;0:8:0.3921569::1:cv::::Engine load
225814;0:16:0.01220703::1:sc::::Accelerator pedal demand
225815;0:8:0.0942::3:c::::Battery voltage;0:16:0.02::3:c::::Battery voltage at the engine computer, second reading
225816;0:16:0.0002441406:::cv::2::Lambda target;0:16:0.0002441406:::v::::Lambda target at the lambda sensor location
225817;0:8:0.75:-48:4:c::::Ambient temperature;0:16:0.1:-273.14:4:sc:-273.14:::Ambient temperature
225818;0:8:4::27:c::::Air mass flow
225819;0:16:0.5::17:sc::::Engine speed per firing interval
22581A;0:16:0.0078125::15:scv::::Inlet valve opening angle relative to gas exchange top dead center;0:16:0.015625::15:scv::::Intake valve opening angle relative to gas exchange top dead center
22581B;0:16:0.0078125::15:scv::::Target camshaft inlet opening angle;0:16:0.015625::15:scv::::Target angle of intake camshaft opening
22581C;0:16:0.0078125::15:scv::::Exhaust valve closing angle relative to gas exchange top dead center;0:16:0.015625::15:scv::::Exhaust valve closing angle relative to gas exchange top dead center
22581D;0:16:0.0078125::15:scv::::Target camshaft exhaust closing angle;0:16:0.015625::15:scv::::Target angle of exhaust camshaft closing
22581E;0:8:0.75:-48:4:c::::Intake air temperature, linear and converted
22581F;0:16:10::6:c::::Odometer at minimum oil level
225820;0:8::::c::::Status of terminal 15
225821;0:8:0.75:-48:4:c::::Control unit temperature
225822;0:8::-60:4:cv:-40:::Engine oil temperature, variant 2;0:8::-60:4:cv::::Oil temperature;0:8::-48:4:v::::Engine oil temperature (engine computer)
225823;0:16:::10:c::::Shutdown time
225824;0:16::::c::::Electric motor error code
225825;0:16:0.01::3:sc::::Voltage
225826;0:8:0.3921569::1:c::::Throttle valve angle from potentiometer 1;0:16:0.0078125::1:sc::::Throttle valve angle from potentiometer 1
225827;0:16:0.003051758::1:c::::Duty cycle for lambda probe heating
225829;0:8:0.01:::c::::Normalized heating output of the lambda probe behind catalyst
22582A;0:8:0.01:::c::::Normalized heating output of lambda probe 2 behind catalyst
22582B;0:16:0.001525879::1:c::::Torque consumption of the converter via CAN
22582C;0:16:0.0002441406:::c::::Lambda 2
22582D;0:16:0.0004882812::3:sc::::Correction value of the wide-range lambda sensor voltage before cataly
22582E;0:16:0.01::4:sc::::Modeled transmission oil temperature at the converter outlet, 8HP
22582F;0:8:5:-50:4:c::::Exhaust gas temperature according to catalyst from model;0:16:0.1:-273.15:4:cv::::Catalyst temperature;0:16:0.1:-273.15:4:scv:-40:1200::Exhaust gas temperature after catalytic converter
225830;0:16:0.0002441406:::c::::Dynamic value of the wide-range lambda sensor
225832;0:8::::c::::Engine state code
225833;0:8::::c::::Status of relative engine oil level above minimum
225834;0:16:0.00390625::9:c::::Ambient pressure from sensor
225836;0:16:0.5:::sc::::Engine speed change per second
225837;0:16:0.005::12:c::::Target rail pressure control
225838;0:8:0.390625::1:c::::Relative torque for misfire detection
225839;0:8::::c::::Throttle safety fuel cut
22583A;0:8:0.75:-48:4:c::::Intake air temperature at start
22583B;0:8::::cv::::Fuel tank level #2;0:8:::14:cv::100::Fuel tank level;0:8:::14:cv::::Reported fuel level
22583C;0:8:0.0942::3:c::::Battery voltage recorded by the analog-to-digital converter
22583D;0:16:6::21:c::::Operating hours counter
22583E;0:16:0.001525879::1:cv::::Throttle valve angle target, relative to bottom stop;0:16:0.0078125::1:scv::::Emergency throttle target
22583F;0:8:0.3921569::1:c::::Throttle valve angle target value, based on lower stop
225840;0:16:0.001525879::1:cv::::Throttle angle at emergency air position;0:16:0.0078125::1:scv::::Throttle angle of the emergency air position
225841;0:8:0.01953125::3:c::::Temperature control unit voltage;0:16:0.1::4:sc::::Engine computer temperature
225843;0:8::::c::::Engine start request
225844;0:16:0.1::4:sc::::Generator 1 chip temperature
225845;0:16:0.004882812::3:c::::Probe voltage before catalyst, wide-range lambda probe, ADC value
225846;0:16:0.0002::3:sc:0:::Accelerator pedal sensor 1 voltage
225847;0:16:0.0002::3:sc:0:::Accelerator pedal sensor 2 voltage
225849;0:16:0.004882812:-1:3:cv::::Lambda probe voltage behind the catalytic converter;0:16:0.004882812::3:cv::::Lambda probe voltage behind the catalytic converter
22584A;0:16::::c::::Current status of the electric machine
22584C;0:16:0.001220703::3:c::::Voltage throttle valve potentiometer 2
22584D;0:16:0.000390625::27:cv::::Mass flow of tank ventilation into the intake manifold;0:16:0.00039063::27:v::::Tank ventilation mass flow into the intake manifold
22584E;0:16:0.001220703::3:c::::Voltage throttle valve potentiometer 1
22584F;0:8::::c::::Environmental condition error
225850;0:16:0.004882812::3:cv::::Signal voltage of the coolant temperature sensor;0:16:0.2::0:cv::::Coolant temperature sensor signal voltage
225851;0:16:0.2::0:c::::Intake air temperature sensor 2 voltage
225852;0:16:0.02:-200:2:c::::Battery power from the battery sensor
225853;0:16:0.001::3:c::::Battery voltage (battery sensor)
225854;0:8:0.75:-48:4:c::::Battery temperature from battery sensor
225855;0:16:0.000030517578:::cv::::Fast lambda correction factor;0:16:0.000030518509:::v::::Fast mean value of the lambda control factor
225858;0:16:0.0078125::1:sc::::Throttle position relative to lower stop
225862;0:16:0.1::9:c::::Target oil pressure
225866;0:8::::c::::Relative level of the engine oil
225867;0:16:10::6:c::::Vehicle distance via CAN
225868;0:8::::c::::Status stand consumer registered part 1
225869;0:8::::c::::Status stand consumer registered part 2
22586A;0:16:0.02::3:scv::30::Battery voltage;0:16:0.00025:6:3:v::::Current battery voltage, alternate;0:16:20::0:sv::::Current battery voltage
22586B;0:8:14.93333::21:c::::Time at quiescent current 0.08 to 0.2 amps
22586C;0:8:14.93333::21:c::::Time at quiescent current 0.2 to 1 amps
22586D;0:8:0.1::3:c::::Maximum frozen supply voltage
22586E;0:8:14.93333::21:c::::Time at quiescent current above 1 amp
22586F;0:8::::::::Engine oil pressure;0:16:0.001::12:cv::::Engine oil pressure;0:16:0.1::9:scv::::Oil pressure
225871;0:16::::c::::Valve lift test counter
225875;0:16::::sc::::Engine drag control request
225876;0:16:0.005::12:c::::Unfiltered high pressure raw value, relative pressure
225877;0:16:::15:c::::Variable valve timing motor rotor position
225878;0:16:0.000030517578:::sc::::Lambda integral correction
22587B;0:16:0.006103516::2:sc::::Variable valve timing motor current target
22587C;0:16:0.0001::22:c::::Period of the zero sensor signal
22587D;0:8::::c::::Status zeroing sensor
22587E;0:8:0.75:-48:4:c::::Engine temperature reference value from model;0:16:0.1:-273.14:4:scv::::Engine temperature reference value from model;0:16:0.1:-273.14:4:scv:-273.14:::Modeled engine temperature
22587F;0:8:0.390625::1:c::::Duty cycle electric fan;0:16:0.01220703::1:sc::::Duty cycle electric fan
225881;0:8::::c::::Actual gear
225882;0:8:0.75:-48:4:c::::Engine starting temperature;0:16:0.1:-273.14:4:scv::::Engine starting temperature;0:16:0.1:-273.14:4:scv:-273.14:::Engine start temperature
225883;0:16:0.000076295109::3:cv::::Reference level knock control;0:16:0.00007629::3:v::::Knock control reference level;0:32:0.000000762939:::cv::::Knock level, cylinder 1;0:32:0.0000007629:::cv::::Knock voltage, cylinder 1
225885;0:16:0.000076295109::3:c::::Knock voltage, cylinder 2;0:32:0.000000762939:::cv::::Knock level, cylinder 2;0:32:0.0000007629:::v::::Knock voltage, cylinder 2
225886;0:16:0.000076295109::3:c::::Knock voltage, cylinder 3;0:32:0.0000007629:::cv::::Knock voltage, cylinder 3;0:32:0.000000762939:::cv::::Knock level, cylinder 3
225887;0:16:0.005:::c::::Degree of utilization generator 1
225888;0:16:0.000076295109::3:c::::Knock voltage, cylinder 4;0:32:0.000000762939:::cv::::Knock level, cylinder 4;0:32:0.0000007629:::v::::Knock voltage, cylinder 4
225889;0:16:0.0002441444:::cv::::Lambda;0:16:0.0002441406:::cv::::Lambda actual value;0:16:0.0002441406:::cv::2::Lambda actual value
22588B;0:16:0.01::10:c::::Time after the start
22588C;0:16:0.0234375:-273.15:4:c::::Ceramic temperature of the wide-range lambda sensor
225890;0:8:0.75:-48:4:cv:-40:::Engine radiator outlet coolant temperature;0:8:0.75:-48:4:v::::Engine radiator outlet temperature, coolant
225891;0:16:0.5::20:sc::::Clutch motor torque actual value
225892;0:16:0.00390625::9:sc::::Ambient minus brake booster pressure difference, sensor raw value
225894;0:16:0.000076295109::3:cv::::Voltage knock value cylinder 2;0:16:0.00007629::3:v::::Knock voltage cylinder 2;0:32:0.0000007629:::c::::Knock voltage, cylinder 5
225895;0:16:0.000076295109::3:cv::::Voltage knock value cylinder 5;0:16:0.00007629::3:v::::Knock voltage cylinder 5;0:32:0.0000007629:::c::::Knock voltage, cylinder 6
225896;0:16:0.1:-273.15:4:scv:-40:1200::Exhaust gas temperature behind main catalyst;0:16:0.0234375:-273.15:4:v::::Exhaust gas temperature behind main catalyst, modeled
225898;0:16:0.001::3:c::::Machine target voltage, default
22589A;0:16:0.01::1:c::::Duty cycle zero gear sensor
22589B;0:8::::c::::Variable valve lift motor current too high
22589C;0:8::::c::::Variable valve lift motor drive enabled
22589D;0:16::::c::::Number of detected VVT position control errors
22589E;0:16:0.1::15:c::::Target eccentric angle VVT
22589F;0:8:0.75:-48:4:c::::Battery temperature
2258A0;0:16:0.01820401::5:cv::::Discharge during quiescent current violation;0:16:0.01820445::5:v::::Discharge during quiescent current violation
2258A2;0:16:0.1::15:c::::Actual value of the eccentric angle VVT
2258A3;0:16:0.1::15:sc::::Relative eccentric angle at the upper mechanical stop
2258A4;0:16::::c::::Number of recognized VVT position control error warnings, irreversible
2258A5;0:16::::c::::Number of detected VVT position control error warnings, reversible
2258A6;0:16:0.1::15:sc::::Relative eccentric angle
2258A7;0:16:::21:c::::Shutdown time from relative minute counter until engine start
2258A8;0:16:0.1::15:sc::::Relative eccentric angle at the lower mechanical stop
2258A9;0:16:0.1::15:c::::Learned variable valve lift travel
2258AA;0:16:0.1::15:c::::Adjustment range of the eccentric angle
2258AB;0:16:0.0078125::1:sc::::Throttle control output
2258AC;0:16:0.01::3:c::::Terminal voltage of the electric machine
2258AD;0:16:0.1:::c::::Oxygen storage capacity of the catalyst
2258AE;0:16:0.0001::22:c::::Period duration for air mass meter mass flow
2258AF;0:8::::c::::Fuel pump request index
2258B0;0:16::::c::::Adaptation step counter
2258B1;0:32:0.001::22:c::::Spark duration, cylinder 1
2258B2;0:32:0.001::22:c::::Spark duration, cylinder 2
2258B3;0:32:0.001::22:c::::Spark duration, cylinder 3
2258B4;0:32:0.001::22:c::::Spark duration, cylinder 4
2258B7;0:8:0.1::9:c::::Current brake pressure
2258B9;0:16:0.004882812::3:c::::Validated accelerator pedal voltage
2258BA;0:16:0.1::20:c::::Crank torque
2258BB;0:16:0.006103516::2:sc::::Variable valve timing motor current
2258BD;0:8::::c::::Status error overload VVT1
2258BF;0:8::::c::::Memory power failure status
2258C0;0:16:0.75:-48:4:c::::Estimated variable valve lift drive temperature
2258C1;0:32:0.05:::c::::Cylinder segment time in microseconds
2258C5;0:8::::c::::Brake torque sender status
2258C7;0:8::::c::::Stability control status
2258C8;0:16:0.003051758::1:sc::::Idle integral torque correction
2258C9;0:8::::c::::Variable valve lift motor mode
2258CA;0:16:0.003051758::1:sc::::Idle ignition torque correction
2258CB;0:16::::c::::Total thermal load of the VVT
2258CC;0:16:0.003051758::1:sc::::Torque loss monitoring
2258CD;0:8:0.1::3:c::::Voltage behind VVT motor relay
2258CE;0:16::::c::::Switch status word
2258D1;0:8:0.75:-48:4:c::::Engine temperature when switched off;0:16:0.1:-273.14:4:scv::::Engine temperature when switched off;0:16:0.1:-273.14:4:scv:-273.14:::Engine shutdown temperature
2258D2;0:8:0.5019608:::c::::Air damper target position in degrees;0:16:0.5:::c::::Damper target in degrees
2258D3;0:8:0.5019608:::c::::Air damper actual position in degrees;0:16:0.5:::c::::Actual damper value in degrees
2258D4;0:8::::c::::Start condition for frictional connection fulfilled
2258D5;0:16:0.1:-273.14:4:sc::::Intake air temperature, sensor 1
2258D6;0:16:0.01::10:c::::Oxygen sensor 2 lean-to-rich time
2258D8;0:16:0.02441406::1:scv::::Throttle valve angle difference, target minus actual value;0:16:0.0078125::1:scv::::Throttle position error
2258D9;0:8::::c::::Pedometer throttle return spring test;0:16::::c::::Throttle return spring test step counter
2258DA;0:16:0.001525879::1:c::::Coordinated torque for filling
2258DB;0:16::::c::::Emission-relevant misfires, all cylinders
2258DC;0:16::::c::::Interval counter for emissions-related misfires
2258DD;0:16:0.0078125::9:c::::Boost pressure raw value
2258DE;0:16:0.004882812::3:c::::Voltage pressure sensor before throttle valve
2258DF;0:16:0.01::10:c::::Oxygen sensor 2 rich-to-lean time
2258E4;0:8::::c::::Actual operating mode
2258E5;0:16:0.001::22:c::::Filtered spark burning time cylinder 1
2258E6;0:16:0.001::22:c::::Filtered spark burning time cylinder 2
2258E7;0:16:0.001::22:c::::Filtered spark burning time cylinder 3
2258E8;0:16:0.001::22:c::::Filtered spark burning time cylinder 4
2258E9;0:8:0.1::3:c::::Supply voltage electric water pump
2258EA;0:8:::17:c::::Actual speed electric water pump
2258EC;0:8::-50:4:c::::Electronics temperature electric water pump
2258ED;0:8:0.5::2:c::::Current consumption electric water pump
2258EE;0:16:0.1:-273.14:4:sc::::Modeled ambient temperature
2258EF;0:16:0.005::12:c::::Filtered rail pressure actual value, absolute
2258F0;0:16:0.005::12:c::::Unfiltered rail pressure actual value, absolute
2258F2;0:16:0.001525879::1:c::::Duty cycle quantity control valve
2258F3;0:16:0.001::12:cv::::Low side fuel pressure;0:16:0.1::9:cv::::Unfiltered low pressure raw value
2258F4;0:16:0.004882812::3:c::::Voltage fuel low pressure sensor in 1 ms grid
2258F5;0:8:0.01289062::3:c::::Variable valve lift diagnostic voltage
2258F6;0:16:0.00078125::3:sc::::Target voltage of the VVT position controller
2258F7;0:8::::c::::Variable valve timing current
2258F8;0:16::::c::::Electric motor thermal limit counter
2258F9;0:8::::c::::Alternator interface code
2258FA;0:8:0.5:::sc::::Purge adaptation factor
2258FB;0:16:0.000030518509:::sc::::Delta probe offset master control
2258FF;0:8::::c::::Unknown environmental condition
225902;0:16:0.001::22:c::::Filtered spark burning time cylinder 5
225903;0:16:0.001::22:c::::Filtered spark burning time cylinder 6
225906;0:8:::17:c::::Target speed water pump
225909;0:8:0.1::3:c::::Minimum frozen supply voltage
22590F;0:8::::c::::Status of fault memory entry without critical dual-mass flywheel fault
225910;0:8:::17:c::::Set speed of electric water pump
225916;0:8:0.5::1:c::::Relative state of charge of the low-voltage battery
225917;0:8::::c::::Voltage converter status
225918;0:8:0.5::1:c::::Utilization of the voltage converter
225927;0:8:0.390625::1:c::::Electric wastegate position
225928;0:8:0.390625::1:c::::Electric wastegate 2 position, 0 closed, 100 open
22592A;0:16:0.5::17:sc::::Engine speed, high resolution
22592D;0:16:0.02197266::15:sc::::Crankshaft angular offset when starting the engine
22592E;0:16:0.02197266::15:sc::::Engine stop position
225938;0:16:0.000030518509:::c::::Ethanol content, raw value from the sensor
225939;0:16:0.000030518509:::c::::Ethanol content at the injection valve
22593A;0:16:0.02133244:::cv::::Total mass of gasoline and alcohol in the oil;0:16:0.021333:::v::::Total mass of gasoline and alcohol in the oil
22593B;0:8::::c::::Gear sensor error message
225940;0:8::::c::::Actual gear from the gear sensor
225941;0:32:0.05::15:c::::Gear sensor position, X, beta direction
225942;0:32:0.05::15:c::::Gear sensor position, Y, beta direction
225945;0:8::::c::::Number of VVT emergency runs until replacement
225946;0:8::::c::::Number of VVT emergency runs
225948;0:16:0.000030518509:::c::::Fuel mixture correction factor for injection time
225949;0:8:0.5::14:c::::Fuel tank level, left half
22594A;0:8:0.5::14:c::::Fuel tank level, right half
22594B;0:16:0.01::1:sc::::Fuel pump control duty cycle
22594C;0:8:0.75:-48:4:c::::Fuel temperature, sensor, model or fixed substitute value;0:16:0.1:-273.14:4:scv::::Fuel temperature, sensor, model or fixed substitute value;0:16:0.1:-273.14:4:scv:-48:::Reported fuel temperature"""
    const val BMW_1 = """=6F1/612//12/F1*
22594F;0:8:20::17:c::::Actual speed
225950;0:8::-55:2:c::::Actual power consumption
225951;0:8:0.25::3:c::::Actual operating voltage
225952;0:8::-55:4:c::::Actual temperature
225956;0:16:0.00390625::9:sc::::Pressure difference, ejector pump to environment
225957;0:16:0.1:-273.14:4:sc::::Engine room temperature
225958;0:16:0.1:-273.14:4:sc::::Component temperature, raw value
225960;0:16:0.001::11:c::::Actual value of the stroke adjustment
22597F;0:16:0.08:-200:2:c::::Battery power
225981;0:8:::2:c::::Voltage converter current
225982;0:8::::c::::Control of stand consumers
225986;0:8::::c::::Energy status for terminal control
22598A;0:16:0.125::2:sc::::Output current of the electric machine
2259A2;0:16:10::6:c::::Mileage at installation of the current battery
2259A3;0:16::::c::::Day of the last battery change
2259A5;0:8:::5:c::::Quality value of the actual capacity
2259A7;0:16:0.001::3:c::::Terminal voltage
2259A8;0:8::-126:4:c::::Current temperature of the energy storage
2259AB;0:8:::1:sc::::Quality value of the state of health
2259AC;0:8::-126:1:c::::Basic electrical system energy storage state of charge
2259AD;0:8::-126:1:c::::Basic electrical system energy storage state of charge quality value
2259AE;0:16:0.002::40:c::::Internal resistance of the energy storage
2259AF;0:8:0.002::40:c::::Quality value of the internal resistance
2259B3;0:8::::c::::Total discharge of the energy storage
2259B4;0:8::::c::::Basic electrical system deep discharge battery sensor
2259B6;0:16::::c::::Total duration of total discharges
2259BD;0:32:0.02197266::15:sc::::Average camshaft rotation angle
2259BE;0:32:0.02197266::15:sc::::Exhaust camshaft angular offset, fine adaptation
2259BF;0:16:0.02197266::15:sc::::Intake camshaft angular offset, reference adaptation
2259C0;0:16:0.02197266::15:sc::::Exhaust camshaft angular offset, reference adaptation
2259C2;0:8::::c::::Angle correction counter on VVT temperature overload
2259D1;0:16::::cv::::Maximum clutch speed;0:16:::17:cv::::Maximum clutch speed
2259D4;0:16:0.0234375:-273:4:scv:-40:200::Intake air temperature before throttle valve;0:16:0.0234375:-273.15:4:scv:-40:200::Intake air temperature before throttle valve;0:16:0.0234375:-273.15:4:v::::Intake air temperature before throttle valve, measured
2259DD;0:16:0.1::10:c::::Engine run time counter since end of start, whole control unit cycle
2259E3;0:16:0.03125::27:c::::Throttle air mass flow from measured lambda and mean target fuel mass
2259E8;0:16:0.0003051758::3:c::::Rail pressure sensor voltage, mean
2259EB;0:16:0.0078125::16:c::::Vehicle speed at front or rear axle or at center of gravity
2259F1;0:16:0.1::15:sc::::Actual value of the exhaust spread
2259F3;0:16:0.1::15:sc::::Actual inlet spread
2259F5;0:16:0.1::15:sc::::Target exhaust spread, variable camshaft control
2259F6;0:8:0.5::1:c::::Minimum permitted absolute state of charge of the HV battery
2259F7;0:16:0.1::15:sc::::Target inlet spread, variable camshaft control
2259FA;0:8:0.75::15:sc::::Ignition angle
2259FC;0:8:0.75::15:sc::::Ignition angle output
2259FD;0:8:0.75::15:sc::::Target ignition angle from torque intervention
225AC3;0:16:2.6::12:c::::Fuel pressure
226318;0:16:0.01::1:sc::::Actual value of the electric fan
226320;0:16:0.01220703::1:sc::::Control value of the dual-clutch transmission shut-off valve
2264B5;0:16:0.01::1:sc::::Output manipulated variable of the recirculating air valve
226518;0:16:0.01::1:sc::::Electric fan target
22DE9C;32:16:0.0625::1:c::::Accelerator pedal position
22F150;0:24::::c::::Engine diagnostic index
224540;0:8:0.00390625:::::::Relative time of stroke adaptation
22465A;0:16:0.0009765625::11:s::::Electric wastegate 2 target position
224682;0:16:0.5::17:s::::Gearbox speed sensor speed
224701;0:8::::::::Lambda probe status ready in front of catalyst bank 2
224720;0:8:5:-50:4:::::Exhaust gas temperature after catalyst, model, bank 2
224721;0:16:0.0002441406:::::::Lambda probe actual value bank 2
22472A;0:16:0.000030518509:::sv::::I-component trim control;0:16:0.00003052:::sv::::Trim control I component
22472B;0:16:0.000030518509:::sv::::I-component trim control bank 2;0:16:0.00003052:::sv::::Trim control I component, bank 2
224820;0:8::::::::Motor switch
224A12;0:16:0.004882812::3:::::Heating voltage before the catalyst, wide-range lambda probe, bank 2, 
224A46;0:16:0.007104492:::sv::::Uneven running cylinder logical 8, physical 2;0:16:0.0625:::sv::::Uneven running, cylinder 10
224A51;0:16:0.0002441406:::::::Lambda actual value, sensor 1 bank 2
224A9E;0:16:0.000030518509:::v::::Multiplicative mixture correction of the mixture adaptation, bank 2;0:16:0.00003052:::v::::Multiplicative mixture correction of mixture adaptation, bank 2
224AAC;0:16:0.001525879::1:::::Boost pressure actuator duty cycle, bank 2
225434;0:16:0.1:::::::Oxygen storage capacity of catalyst 1, bank 2
225441;0:16:0.000030518509:::s::::Lambda offset, sensor 1, bank 2
225445;0:16:0.01:::s::::Soot mass in the gasoline particulate filter, bank 2
2254C4;0:16::::::::Dosing valve 1 actuation counter
225582;0:16:0.001:::s::::Ash influence, bank 2
225583;0:16:0.001:::s::::Soot mass in the particulate filter, bank 2
225584;0:16:0.1::9:s::::Differential pressure after the particulate filter, bank 2
225585;0:16:0.2::0:s::::Raw ADC voltage, bank 2
225586;0:16:0.1::9:s::::Filtered differential pressure at the gasoline particulate filter, ban
225588;0:16:0.1::9:s::::Adjusted raw differential pressure value, particulate filter bank 2
22559F;0:8::::::::Operating status of electrical wastegate bank 2
2255AA;0:8::::::::Status supply voltage load terminal 15, load 1
2255AB;0:8::::::::Status supply voltage load terminal 15, load 2
2255AC;0:8::::::::Status supply voltage load terminal 15, load 3
225808;0:16:0.000030518509:::v::::Lambda controller output, bank 2;0:16:0.00003052:::v::::Lambda integrator, bank 2
225828;0:16:0.003051758::1:::::Duty cycle for lambda probe heating, bank 2
225831;0:16:0.0002441406:::::::Dynamic value of the wide-range lambda sensor, bank 2
225848;0:16:0.004882812::3:::::Probe voltage before catalyst, wide-range lambda probe, bank 2, ADC va
22584B;0:16:0.004882812:-1:3:v::::ADC voltage of lambda probe behind catalyst, bank 2;0:16:0.004882812::3:v::::Lambda probe voltage behind the catalyst, bank 2
225856;0:16:0.000030518509:::v::::Fast average of the lambda control factor bank 2;0:16:0.00003052:::v::::Fast mean value of the lambda control factor, bank 2
225870;0:16:0.004882812::3:::::Ambient pressure sensor voltage
225873;0:16:0.0002441406:::::::Lambda target at the lambda sensor location, bank 2
22588A;0:16:0.0002441406:::::::Lambda actual value bank 2
22588F;0:16:0.0234375:-273.15:4:::::Ceramic temperature of the wide-range lambda sensor, bank 2
225897;0:16:0.0234375:-273.15:4:::::Exhaust gas temperature behind main catalyst, model, bank 2
225911;0:8:::17:::::Set speed of electric water pump for electric machine and motor electr
225912;0:8:::17:::::Electric pump target, charge air cooling
225913;0:8::::::::Status of electric pump turbocharger
225915;0:8::::::::Status electric pump charge air cooling
225955;0:8:0.1::3:::::Voltage behind ignition / injection relay
22595E;0:16:0.1::27:s::::Air mass meter mass flow, bank 2
22595F;0:16:0.0001::22:::::Period duration for mass flow from air mass meter, bank 2
225967;0:8:0.01:::::::Normalized heating output of the lambda probe behind catalyst
225968;0:8:0.01:::::::Normalized heating output of lambda probe behind catalyst, bank 2
225969;0:16:0.0002441406:::::::Oxygen storage capacity of the catalyst
22596A;0:16:0.0002441406:::::::Oxygen storage capacity of the catalyst, bank 2
225973;0:16:0.01::10:::::Delta probe offset master control
22597C;0:16:0.000030518509:::sv::::Delta probe offset master control, bank 2;0:16:0.00003052:::sv::::Delta probe offset master control, bank 2
22597D;0:16:0.1::27:::::Exhaust mass flow
22598B;0:16:0.001525879::1:s::::Total fuel adaptation, filling + mixture, bank 1
22598C;0:16:0.001525879::1:s::::Total fuel adaptation, filling + mixture, bank 2
22598F;0:16:0.1::27:s::::Mass flow from air mass meter 1
2259CB;0:16:0.0009765625:::::::Total gear ratio
2259D2;0:16::::::::Stepper motor position
22631C;0:16:::17:::::Control value of electric water pump for charge air cooler, bank 2
22631D;0:16:::17:::::Control value of electric water pump for 48V component cooling
=6F1/614//14/F1*
22DEF1;0:16:::37:c::1::Charge flap closed
22DEF2;0:8:::37:c::1::Charging interface ready
22DEF3;0:8::::c::::Charge port light state
22DEF5;0:8::::c::::Charging plug state;8:8:::2:c::::Charging cable current rating
22DEF6;0:8:::7:c::1::Charging pilot signal active;8:8:::1:c::::Charging pilot duty cycle;16:8:::2:c::::Charging current the pilot signal allows;24:8:::7:c::1::Ready to charge
22DEF8;0:8::::c::::DC charge contactor state
22DEF7;0:8:::7:::1::DC charge control 1;8:8:::7:::1::DC charge control 2;16:8:::37:::1::DC charge permission;24:8:::37:::1::DC charge plug connected
22DEFA;0:8:::7:::1::DC charging pin cover open
=6F1/615//15/F1*
22DE84;0:8:0.25::43:c::::Charger grid frequency, phase 1;32:8:::1:c::::Charger power reduction
22DE85;0:8:::1:c::::Charge cycle efficiency;8:8:::1:c::::Charger DC efficiency;16:16:::30:c::::Charger HV output power
22DE86;0:16:::3:c::::Charger AC voltage, phase 1;32:16:0.1::3:c::::Charger HV DC voltage;48:8:0.1::3:c::::Charger 12V supply voltage;64:16:::3:c::::Charger AC voltage, phase 2;80:16:::3:c::::Charger AC voltage, phase 3
22DE87;0:16:0.1::2:c::::Charger AC current, phase 1;32:16:0.1:-204.7:2:c::::Charger HV DC current;80:16:0.1::2:c::::Charger AC current, phase 2;96:16:0.1::2:c::::Charger AC current, phase 3
=6F1/618//18/F1*
2105;0:16:::17:c::::AT turbine speed
2107;0:8:2::16:c::::Average wheel speed
210A;0:8::-55:4:c::::Automatic transmission fluid temperature
210B;0:8:::16:c::::Clutch lock-up speed
22442F;0:16:::20:c::::Engine torque
22DA12;0:8::::::::ATF temperature;0:16::-48:4:cv::::Automatic transmission fluid temperature;0:16::-48:4:scv:-48:250::Automatic transmission fluid temperature
22DA1F;8:8::::c::100::Kickdown
22DA22;0:8::::c::::Torque converter lockup state;8:8::::c:::13:Torque converter lockup
22DA23;0:32:8::6:cv::1000000::Odometer, low resolution;0:32:8::6:cv::::Odometer, low resolution
22DA25;0:8::::::::Engine oil temperature;0:16::-48:4:scv:-500:500::Engine oil temperature;0:16::-48:4:cv::::Engine oil temperature;0:16::-48:4:scv:-49:250::Engine oil temperature
22DA28;8:8::::c::1::Brake switch
22DA2A;0:16:::17:sc::::Torque converter speed;16:16:::17:sc::::Transmission output shaft speed
22DA2E;0:8::::cv:::14:Shift gear;0:8::::v::::Gear;0:8::::v:::116:Shift gear;8:8::::c:::15:Drive mode
22DA37;0:8::::::::Time in d;0:32::::c::::Time in drive;8:8::::::::Time in s;16:8::::::::Time in m;32:32::::c::::Time in sport;64:32::::c::::Time in manual
2108;0:16:::20:s::::AT engine torque
=6F1/619//19/F1*
22DB32;0:16:0.25::20:scv:-8000:8000::Front axle, actual torque;0:16:0.25::20:sv::::Front axle, actual torque;32:16:0.25::20:scv:-8000:8000::Front axle, set point torque;32:16:0.25::20:sv::::Front axle target torque
22DFE7;0:16:0.015625::15:cv::1000::Variable geometry turbocharger calibration angle;0:16:0.015625::15:v::::Current calibration angle;304:32:::6:cv::1000000::Distance since last oil change;304:32:::6:v::::Distance since last oil change
=6F1/61A//1A/F1*
22DE00;0:16:0.1::1:c::100::State of charge, power module;16:8:0.5::1:c::100::Minimum state of charge;24:8:::25:c::1::Is charger connected;32:8:::25:c::1::Is charging;40:8:::25:c::1::Ready to drive
22DE8C;0:16:0.0156::4:sc::::Drive inverter phase u temperature;16:16:0.0156::4:sc::::Drive inverter phase v temperature;32:16:0.0156::4:sc::::Drive inverter phase w temperature;48:16:0.0156::4:sc::::Drive inverter gate driver temperature;64:16:0.0156::4:sc::::DC/DC converter board temperature;176:16:0.0156::4:sc::::On-board charger board temperature;208:16:0.0156::4:sc::::Drive electronics processor 0 temperature;224:16:0.0156::4:sc::::Drive electronics processor 2 temperature
22DEA6;0:16:0.0156::4:sc::::Drive motor temperature 1;16:16:0.0156::4:sc::::Drive motor temperature 2
22DEA7;0:16:0.5:-5000:17:c::::Drive motor speed;16:16:0.5::20:sc::::Drive motor torque, actual;32:16:0.5::20:sc::::Drive motor torque, requested
22DE8A;0:16:0.0625::2:s::::Drive motor phase w current;16:16:0.0625::2:s::::Drive motor phase v current;32:16:0.0625::2:s::::Drive motor phase u current;48:16:0.0625::2:s::::Drive motor excitation current;64:16:0.1::2:s::::Drive inverter HV DC current
=6F1/629//29/F1*
2101;0:8:::16:c::::Front left wheel speed, service 21;8:8:::16:c::::Front right wheel speed, service 21;16:8:::16:c::::Rear left wheel speed, service 21;24:8:::16:c::::Rear right wheel speed, service 21
2104;0:16:0.125::15:sc::::Steering wheel angle;16:16:0.004::26:sc::::Longitudinal acceleration;32:16:0.004::26:sc::::Lateral acceleration;48:16:0.004::26:sc::::Yaw rate
22DBE4;0:16:0.01::16:sc::::Front left wheel speed;16:16:0.01::16:sc::::Front right wheel speed;32:16:0.01::16:sc::::Rear left wheel speed;48:16:0.01::16:sc::::Rear right wheel speed
22DBE5;0:16:0.1::12:sc::::Brake pressure
22DC98;32:8::::c::::Front left tire sensor position;40:16:0.001::12:slcv::6.3::Front left tire pressure;40:16:0.001::12:cv::6.3::Front left tire pressure;40:16:0.001::12:slcv::::Front left tire pressure;56:8:::4:scv::::Front left tire temperature;56:8:0.5555556:-17.77778:4:cv::::Front left tire temperature;56:8::-50:4:cv::::Front left tire temperature;64:16:0.001::12:slcv::::Front left tire pressure, set point;64:16:0.001::12:cv::6.3::Front left tire pressure, set point;96:8:::1:cv::::Tire sensor reception, front left;96:8::::cv::::Tire sensor reception code, raw, front left;120:16::::lcv::::Front left tire sensor battery life, months;120:16::::cv::::Front left tire sensor battery life, months
22DC99;32:8::::c::::Front right tire sensor position;40:16:0.001::12:slcv::6.3::Front right tire pressure;40:16:0.001::12:cv::6.3::Front right tire pressure;40:16:0.001::12:slcv::::Front right tire pressure;56:8:::4:scv::::Front right tire temperature;56:8:0.5555556:-17.77778:4:cv::::Front right tire temperature;56:8::-50:4:cv::::Front right tire temperature;64:16:0.001::12:slcv::::Front right tire pressure, set point;64:16:0.001::12:cv::6.3::Front right tire pressure, set point;96:8:::1:cv::::Tire sensor reception, front right;96:8::::cv::::Tire sensor reception code, raw, front right;120:16::::lcv::::Front right tire sensor battery life, months;120:16::::cv::::Front right tire sensor battery life, months
22DC9A;32:8::::c::::Rear left tire sensor position;40:16:0.001::12:slcv::6.3::Rear left tire pressure;40:16:0.001::12:cv::6.3::Rear left tire pressure;40:16:0.001::12:slcv::::Rear left tire pressure;56:8:::4:scv::::Rear left tire temperature;56:8:0.5555556:-17.77778:4:cv::::Rear left tire temperature;56:8::-50:4:cv::::Rear left tire temperature;64:16:0.001::12:slcv::::Rear left tire pressure, set point;64:16:0.001::12:cv::6.3::Rear left tire pressure, set point;96:8:::1:cv::::Tire sensor reception, rear left;96:8::::cv::::Tire sensor reception code, raw, rear left;120:16::::lcv::::Rear left tire sensor battery life, months;120:16::::cv::::Rear left tire sensor battery life, months
22DC9B;32:8::::c::::Rear right tire sensor position;40:16:0.001::12:slcv::6.3::Rear right tire pressure;40:16:0.001::12:cv::6.3::Rear right tire pressure;40:16:0.001::12:slcv::::Rear right tire pressure;56:8:::4:scv::::Rear right tire temperature;56:8:0.5555556:-17.77778:4:cv::::Rear right tire temperature;56:8::-50:4:cv::::Rear right tire temperature;64:16:0.001::12:slcv::::Rear right tire pressure, set point;64:16:0.001::12:cv::6.3::Rear right tire pressure, set point;96:8:::1:cv::::Tire sensor reception, rear right;96:8::::cv::::Tire sensor reception code, raw, rear right;120:16::::lcv::::Rear right tire sensor battery life, months;120:16::::cv::::Rear right tire sensor battery life, months
=6F1/62A//2A/F1*
22A9FB;0:16:0.001::3:c::::12 V supply voltage
=6F1/630//30/F1*
22DB57;32:1:::7:c::::B mode, strong regeneration
22DB99;0:16:0.0078125::20:sc::::Steering torque
=6F1/63A//3A/F1*
22E5B0;0:8::::c:::16:Shift gear
=6F1/640//40/F1*
221700;0:32:::6:c::1000000::Odometer variant
22D130;0:8:::7:c::1::Parking brake applied
22D906;8:8::::c::::Air conditioning compressor status;16:8:::1:c::::Air conditioning compressor PWM
22DAD6;0:16:0.1::3:sc::::Terminal 30L voltage
=6F1/656//56/F1*
22DCDD;0:8::::c::::Driver door open;8:8::::c::::Passenger door open;16:8::::c::::Rear driver door open;24:8::::c::::Rear passenger door open;32:8::::c::::Hood open;40:8::::c::::Trunk open;48:8::::c::::Rear window open;56:8::::c::::Locked
=6F1/660//60/F1*
22420C;0:16:::6:c::::Estimated range remaining in economy mode;16:16:::6:c::::Estimated range remaining in comfort mode;32:16:::6:c::::Estimated range remaining
22D107;0:16:0.1::16:c::255::Vehicle speed
22D10D;0:32:::6:c::::Odometer;32:32:::6:c::::Odometer, alternative
22D111;0:16:0.1::6:c::::Current electric range;16:16:0.1::6:c::::Maximum electric range;32:16:0.1::6:c::::Current fuel range;48:16:0.1::6:c::::Maximum fuel range;64:16:0.001::31:c::65::Electric consumption / 100km;80:16:0.01::32:c::::Auxiliary power consumption
22D112;0:8:0.5:-40:4:c::::Ambient air temperature
22D129;0:16:0.1::42:c::::Trip computer average consumption;16:16:0.01::16:c::::Trip computer average speed;48:16:0.1::6:c::::Trip computer range
22D12A;0:16:0.1:::cv::::Consumption, kwh/100km;0:16:0.1::42:cv::::Trip average consumption since reset;16:16:0.01::16:c::::Trip average speed since reset;64:16:::6:c::::Trip distance since reset
=6F1/663//63/F1*
22D030;0:16:::16:sc::::Wheel sensor speed 1;16:16:::16:sc::::Wheel sensor speed 2;32:16:::16:sc::::Wheel sensor speed 3;48:16:::16:sc::::Wheel sensor speed 4;64:16:1.852::16:sc::::Speed, knots word;80:16:::16:scv::::Speed from satellite positioning;80:16::::cv::::Sixth word, raw
22D031;0:8::::c::::Current gear
22D107;0:16:0.1::16:c::255::Vehicle speed
22D112;0:8:0.5:-40:4:c::::Ambient air temperature
=6F1/678//78/F1*
22D85C;0:8:::4:sc::::Cabin temperature
22D8C5;0:8::::c::::A/C compressor operating state
22D91A;0:8::::c::::Front air distribution, left;8:8::::c::::Front air distribution, right
22D92C;0:8:::7:c::1::Climate control off
22D930;0:8:::7:c::1::Automatic air recirculation
22D931;0:8:::7:c::1::Recirculation
22D96B;0:16:0.5:-40:4:sc::::Outside temperature, climate control"""
    const val BYD_0 = """=743/74B///
22001F;0:8::-40:4:::::Engine coolant temperature
220025;0:16:0.1::16:l::::Vehicle speed
220026;0:24:0.1::6:l::::Odometer
220101;0:8:::1:::::Throttle depth
220102;0:8:::1:::::Brake depth
220104;0:16:0.1:-500:20:sl::::Front drive, target torque
220105;0:16:0.1:-500:20:sl::::Rear drive, target torque
=762/76A///
22000C;0:8:0.1::3:c::::12V battery voltage
22000D;0:8:0.1::3:c::::12V battery cell 1
220013;0:8::-40:4:c::::12V battery negative contact temperature
220014;0:8::-40:4:c::::12V battery MOS temperature
=781/789///
22019C;0:8::1::::::Pack 7 lowest voltage cell number
22019D;0:16:0.001::3:l::::Pack 7 lowest voltage cell value
22019E;0:8::1::::::Pack 7 highest voltage cell number
22019F;0:16:0.001::3:l::::Pack 7 highest voltage cell value
2201A0;0:8::1::::::Pack 7 lowest temperature cell number
2201A1;0:8::-40:4:::::Pack 7 lowest temperature cell value
2201A2;0:8::1::::::Pack 7 highest temperature cell number
2201A3;0:8::-40:4:::::Pack 7 highest temperature cell value
2201A4;0:8::1::::::Pack 8 lowest voltage cell number
2201A5;0:16:0.001::3:l::::Pack 8 lowest voltage cell value
2201A6;0:8::1::::::Pack 8 highest voltage cell number
2201A7;0:16:0.001::3:l::::Pack 8 highest voltage cell value
2201A8;0:8::1::::::Pack 8 lowest temperature cell number
2201A9;0:8::-40:4:::::Pack 8 lowest temperature cell value
2201AA;0:8::1::::::Pack 8 highest temperature cell number
2201AB;0:8::-40:4:::::Pack 8 highest temperature cell value
2201AC;0:8::1::::::Pack 9 lowest voltage cell number
2201AD;0:16:0.001::3:l::::Pack 9 lowest voltage cell value
2201AE;0:8::1::::::Pack 9 highest voltage cell number
2201AF;0:16:0.001::3:l::::Pack 9 highest voltage cell value
2201B0;0:8::1::::::Pack 9 lowest temperature cell number
2201B1;0:8::-40:4:::::Pack 9 lowest temperature cell value
2201B2;0:8::1::::::Pack 9 highest temperature cell number
2201B3;0:8::-40:4:::::Pack 9 highest temperature cell value
2201B4;0:8::1::::::Pack 10 lowest voltage cell number
2201B5;0:16:0.001::3:l::::Pack 10 lowest voltage cell value
2201B6;0:8::1::::::Pack 10 highest voltage cell number
2201B7;0:16:0.001::3:l::::Pack 10 highest voltage cell value
2201B8;0:8::1::::::Pack 10 lowest temperature cell number
2201B9;0:8::-40:4:::::Pack 10 lowest temperature cell value
2201BA;0:8::1::::::Pack 10 highest temperature cell number
2201BB;0:8::-40:4:::::Pack 10 highest temperature cell value
2201BC;0:8::1::::::Pack 11 lowest voltage cell number
2201BD;0:16:0.001::3:l::::Pack 11 lowest voltage cell value
2201BE;0:8::1::::::Pack 11 highest voltage cell number
2201BF;0:16:0.001::3:l::::Pack 11 highest voltage cell value
2201C0;0:8::1::::::Pack 11 lowest temperature cell number
2201C1;0:8::-40:4:::::Pack 11 lowest temperature cell value
2201C2;0:8::1::::::Pack 11 highest temperature cell number
2201C3;0:8::-40:4:::::Pack 11 highest temperature cell value
2201C4;0:8::1::::::Pack 12 lowest voltage cell number
2201C5;0:16:0.001::3:l::::Pack 12 lowest voltage cell value
2201C6;0:8::1::::::Pack 12 highest voltage cell number
2201C7;0:16:0.001::3:l::::Pack 12 highest voltage cell value
2201C8;0:8::1::::::Pack 12 lowest temperature cell number
2201C9;0:8::-40:4:::::Pack 12 lowest temperature cell value
2201CA;0:8::1::::::Pack 12 highest temperature cell number
2201CB;0:8::-40:4:::::Pack 12 highest temperature cell value
2201CC;0:8::1::::::Pack 13 lowest voltage cell number
2201CD;0:16:0.001::3:l::::Pack 13 lowest voltage cell value
2201CE;0:8::1::::::Pack 13 highest voltage cell number
2201CF;0:16:0.001::3:l::::Pack 13 highest voltage cell value
2201D0;0:8::1::::::Pack 13 lowest temperature cell number
2201D1;0:8::-40:4:::::Pack 13 lowest temperature cell value
2201D2;0:8::1::::::Pack 13 highest temperature cell number
2201D3;0:8::-40:4:::::Pack 13 highest temperature cell value
221FFD;0:16:0.01::1:l::::State of charge, actual
=782/78A///
222001;0:16:0.068725::16:c::::Front left wheel speed;16:16:0.068725::16:c::::Front right wheel speed;32:16:0.068725::16:c::::Rear left wheel speed;48:16:0.068725::16:c::::Rear right wheel speed
22FD00;0:16:0.0687::16:::::Vehicle speed
22FD03;0:16:1.53::9:::::Master cylinder pressure;16:16:0.1::15:s::::Steering wheel angle
=783/78B///
220003;0:16:0.1::15:sc::::Steering wheel angle
22FD07;0:16:0.6875::16:c::::Vehicle speed
=797/79F///
220007;0:8:0.2::2:::::AC side current
220019;0:8:::1:::::Cooling fan duty cycle
=7E0/7E8///
220103;0:8:0.75:-48:4:::::Engine outlet water temperature
220106;0:16:0.1::14:::::Fuel level input
220107;0:16:0.00000234375:-273.15:4::-273:-273::Cylinder head oil temperature, modeled
22010F;0:16:0.078125::13:::::Boost pressure, actual
220111;0:16:0.000000596::13:::::Fuel flow
220112;0:16:0.078125::13:::::Boost pressure, target
22017C;0:8:0.75:-48:4:::::Engine water temperature at start
220180;0:16:0.078125::13:::::Misfires, cylinder 1
220181;0:16:0.078125::13:::::Misfires, cylinder 4
220182;0:16:0.078125::13:::::Misfires, cylinder 3
220183;0:16:0.078125::13:::::Misfires, cylinder 2
22210A;0:32:::6:::::Engine total mileage
22211F;0:8:0.75:-48:4:::::Radiator outlet water temperature
222129;0:8:0.75:-48:4:::::Boost temperature
222143;0:32:::6:::::Instrument panel total mileage
=7E2/7EA///
220006;0:8::::c::::Vehicle operation mode
22000B;0:8:::1:c::::Throttle control
22000F;0:16:0.1::16:lc::::Vehicle speed
220204;0:8::-40:4:c::::DC charging port temperature 1
220205;0:8::-40:4:c::::DC charging port temperature 2
22021B;0:16:0.1::3:lc::::Low side power voltage
=7E3/7EB///
22000A;0:16::-18000:17:lc::::Main drive motor RPM
22000B;0:16:0.1:-500:20:lc::::Main drive motor torque
22000F;0:8::-40:4:c::::Main drive motor temperature
=7E7/7EF///
220004;0:16::::lc::::Times off full power, second-rate
220005;0:8:::1:c::::High voltage battery state of charge
220008;0:16:::3:lc::::Battery total voltage
220009;0:16:0.1:-500:2:lc::::Battery total current
22000A;0:16:0.1::32:lc::::Maximum allowed charge power
22000B;0:16::::lc::::Charge times
22000E;0:16:0.1::32:lc::::Maximum allowed discharge power
22000F;0:24:::5:lc::::Accumulated charge power, ah
220010;0:24:::5:lc::::Accumulated discharge power, ah
220011;0:16:::31:lc::::Accumulated charge energy
220012;0:16:::31:lc::::Accumulated discharge energy
22002A;0:8::1::c::::Lowest voltage cell #
22002B;0:16:0.001::3:lc::::Lowest voltage cell value
22002C;0:8::1::c::::Highest voltage cell #
22002D;0:16:0.001::3:lc::::Highest voltage cell value
22002E;0:8::1::c::::Lowest temperature cell #
22002F;0:8::-40:4:c::::Lowest temperature cell value
220030;0:8::1::c::::Highest temperature cell #
220031;0:8::-40:4:c::::Highest temperature cell value
220032;0:8::-40:4:c::::Battery pack average temperature
22016C;0:8::1::c::::Pack 1 lowest voltage cell number
22016D;0:16:0.001::3:lc::::Pack 1 lowest voltage cell value
22016E;0:8::1::c::::Pack 1 highest voltage cell number
22016F;0:16:0.001::3:lc::::Pack 1 highest voltage cell value
220170;0:8::1::c::::Pack 1 lowest temperature cell number
220172;0:8::1::c::::Pack 1 highest temperature cell number
220174;0:8::1::c::::Pack 2 lowest voltage cell number
220175;0:16:0.001::3:lc::::Pack 2 lowest voltage cell value
220176;0:8::1::c::::Pack 2 highest voltage cell number
220177;0:16:0.001::3:lc::::Pack 2 highest voltage cell value
220178;0:8::1::c::::Pack 2 lowest temperature cell number
22017A;0:8::1::c::::Pack 2 highest temperature cell number
22017C;0:8::1::c::::Pack 3 lowest voltage cell number
22017D;0:16:0.001::3:lc::::Pack 3 lowest voltage cell value
22017E;0:8::1::c::::Pack 3 highest voltage cell number
22017F;0:16:0.001::3:lc::::Pack 3 highest voltage cell value
220180;0:8::1::c::::Pack 3 lowest temperature cell number
220182;0:8::1::c::::Pack 3 highest temperature cell number
220184;0:8::1::c::::Pack 4 lowest voltage cell number
220185;0:16:0.001::3:lc::::Pack 4 lowest voltage cell value
220186;0:8::1::c::::Pack 4 highest voltage cell number
220187;0:16:0.001::3:lc::::Pack 4 highest voltage cell value
220188;0:8::1::c::::Pack 4 lowest temperature cell number
22018A;0:8::1::c::::Pack 4 highest temperature cell number
22018C;0:8::1::c::::Pack 5 lowest voltage cell number
22018D;0:16:0.001::3:lc::::Pack 5 lowest voltage cell value
22018E;0:8::1::c::::Pack 5 highest voltage cell number
22018F;0:16:0.001::3:lc::::Pack 5 highest voltage cell value
220190;0:8::1::c::::Pack 5 lowest temperature cell number
220192;0:8::1::c::::Pack 5 highest temperature cell number
220194;0:8::1::c::::Pack 6 lowest voltage cell number
220195;0:16:0.001::3:lc::::Pack 6 lowest voltage cell value
220196;0:8::1::c::::Pack 6 highest voltage cell number
220197;0:16:0.001::3:lc::::Pack 6 highest voltage cell value
220198;0:8::1::c::::Pack 6 lowest temperature cell number
22019A;0:8::1::c::::Pack 6 highest temperature cell number
22019C;0:8::1::c::::Pack 7 lowest voltage cell number
22019D;0:16:0.001::3:lc::::Pack 7 lowest voltage cell value
22019E;0:8::1::c::::Pack 7 highest voltage cell number
22019F;0:16:0.001::3:lc::::Pack 7 highest voltage cell value
2201A0;0:8::1::c::::Pack 7 lowest temperature cell number
2201A1;0:8::-40:4:c::::Pack 7 lowest temperature cell value
2201A2;0:8::1::c::::Pack 7 highest temperature cell number
2201A3;0:8::-40:4:c::::Pack 7 highest temperature cell value
2201A4;0:8::1::c::::Pack 8 lowest voltage cell number
2201A5;0:16:0.001::3:lc::::Pack 8 lowest voltage cell value
2201A6;0:8::1::c::::Pack 8 highest voltage cell number
2201A7;0:16:0.001::3:lc::::Pack 8 highest voltage cell value
2201A8;0:8::1::c::::Pack 8 lowest temperature cell number
2201A9;0:8::-40:4:c::::Pack 8 lowest temperature cell value
2201AA;0:8::1::c::::Pack 8 highest temperature cell number
2201AB;0:8::-40:4:c::::Pack 8 highest temperature cell value
2201AC;0:8::1::c::::Pack 9 lowest voltage cell number
2201AD;0:16:0.001::3:lc::::Pack 9 lowest voltage cell value
2201AE;0:8::1::c::::Pack 9 highest voltage cell number
2201AF;0:16:0.001::3:lc::::Pack 9 highest voltage cell value
2201B0;0:8::1::c::::Pack 9 lowest temperature cell number
2201B1;0:8::-40:4:c::::Pack 9 lowest temperature cell value
2201B2;0:8::1::c::::Pack 9 highest temperature cell number
2201B3;0:8::-40:4:c::::Pack 9 highest temperature cell value
2201B4;0:8::1::c::::Pack 10 lowest voltage cell number
2201B5;0:16:0.001::3:lc::::Pack 10 lowest voltage cell value
2201B6;0:8::1::c::::Pack 10 highest voltage cell number
2201B7;0:16:0.001::3:lc::::Pack 10 highest voltage cell value
2201B8;0:8::1::c::::Pack 10 lowest temperature cell number
2201B9;0:8::-40:4:c::::Pack 10 lowest temperature cell value
2201BA;0:8::1::c::::Pack 10 highest temperature cell number
2201BB;0:8::-40:4:c::::Pack 10 highest temperature cell value
221FFC;0:16:0.01::1:lc::::High voltage battery pack nominal state of charge;16:16:0.01::5:lc::::High voltage battery pack factory capacity
221FFE;0:16:0.01::1:lc::::High voltage battery pack factory state of charge;16:16:0.01::5:lc::::High voltage battery pack factory capacity
222000;0:8::-40:4:c::::Bottom state of charge max temperature;8:8::-40:4:c::::Bottom state of charge min temperature;16:16:0.001::3:lc::::Bottom state of charge max voltage;32:16:0.001::3:lc::::Bottom state of charge min voltage
220160;0:8::1::::::Pack 1 lowest voltage cell number
220161;0:16:0.001::3:l::::Pack 1 lowest voltage cell value
220162;0:8::1::::::Pack 1 highest voltage cell number
220163;0:16:0.001::3:l::::Pack 1 highest voltage cell value
220164;0:8::1::::::Pack 2 lowest voltage cell number
220165;0:16:0.001::3:l::::Pack 2 lowest voltage cell value
220166;0:8::1::::::Pack 2 highest voltage cell number
220167;0:16:0.001::3:l::::Pack 2 highest voltage cell value
220168;0:8::1::::::Pack 3 lowest voltage cell number
220169;0:16:0.001::3:l::::Pack 3 lowest voltage cell value
22016A;0:8::1::::::Pack 3 highest voltage cell number
22016B;0:16:0.001::3:l::::Pack 3 highest voltage cell value
220171;0:16:0.001::3:l::::Pack 5 lowest voltage cell value
220173;0:16:0.001::3:l::::Pack 5 highest voltage cell value
220179;0:16:0.001::3:l::::Pack 7 lowest voltage cell value
22017B;0:16:0.001::3:l::::Pack 7 highest voltage cell value
220181;0:16:0.001::3:l::::Pack 9 lowest voltage cell value
220183;0:16:0.001::3:l::::Pack 9 highest voltage cell value
220189;0:16:0.001::3:l::::Pack 11 lowest voltage cell value
22018B;0:16:0.001::3:l::::Pack 11 highest voltage cell value
220191;0:16:0.001::3:l::::Pack 13 lowest voltage cell value
220193;0:16:0.001::3:l::::Pack 13 highest voltage cell value
220199;0:16:0.001::3:l::::Pack 15 lowest voltage cell value
22019B;0:16:0.001::3:l::::Pack 15 highest voltage cell value
2201BC;0:8::1::::::Pack 11 lowest voltage cell number
2201BD;0:16:0.001::3:l::::Pack 11 lowest voltage cell value
2201BE;0:8::1::::::Pack 11 highest voltage cell number
2201BF;0:16:0.001::3:l::::Pack 11 highest voltage cell value
2201C0;0:8::1::::::Pack 11 lowest temperature cell number
2201C1;0:8::-40:4:::::Pack 11 lowest temperature cell value
2201C2;0:8::1::::::Pack 11 highest temperature cell number
2201C3;0:8::-40:4:::::Pack 11 highest temperature cell value
2201C4;0:8::1::::::Pack 12 lowest voltage cell number
2201C5;0:16:0.001::3:l::::Pack 12 lowest voltage cell value
2201C6;0:8::1::::::Pack 12 highest voltage cell number
2201C7;0:16:0.001::3:l::::Pack 12 highest voltage cell value
2201C8;0:8::1::::::Pack 12 lowest temperature cell number
2201C9;0:8::-40:4:::::Pack 12 lowest temperature cell value
2201CA;0:8::1::::::Pack 12 highest temperature cell number
2201CB;0:8::-40:4:::::Pack 12 highest temperature cell value
2201CC;0:8::1::::::Pack 13 lowest voltage cell number
2201CD;0:16:0.001::3:l::::Pack 13 lowest voltage cell value
2201CE;0:8::1::::::Pack 13 highest voltage cell number
2201CF;0:16:0.001::3:l::::Pack 13 highest voltage cell value
2201D0;0:8::1::::::Pack 13 lowest temperature cell number
2201D1;0:8::-40:4:::::Pack 13 lowest temperature cell value
2201D2;0:8::1::::::Pack 13 highest temperature cell number
2201D3;0:8::-40:4:::::Pack 13 highest temperature cell value"""
    const val GM_0 = """=241/641///*
225005;0:16:0.0625::9:c::::Front left tire pressure
225006;0:16:0.0625::9:c::::Front right tire pressure
225007;0:16:0.0625::9:c::::Rear right tire pressure
225008;0:16:0.0625::9:c::::Rear left tire pressure
=257/657///*
2228CB;0:8::-40:4:c::::Motor-generator A temperature
=258/658///*
22368F;0:8::-40:4:::::Motor-generator B temperature
=760/768///
224051;0:8:::16:c::::Front left wheel speed
224052;0:8:::16:c::::Front right wheel speed
224053;0:8:::16:c::::Rear right wheel speed
224054;0:8:::16:c::::Rear left wheel speed
=7E0/7E8///
22000D;0:8:::16:c::::Vehicle speed
220010;0:16:0.01::36:c::::Mass airflow sensor
22002F;0:8:0.3921569::1:c::::Fuel remaining
220042;0:16:0.001::3:c::::Control module voltage
220052;0:8:0.3921569::1:c::::Ethanol content of fuel
22005C;0:8::-40:4:c::::Engine oil temperature
22005E;0:16:0.05::14:c::::Fuel consumption rate
22009D;0:16:0.02::36:c::::Total fuel consumption rate
221124;0:8::::c::::Brake pedal position circuit signal
221141;0:8:0.1::3:c::::Ignition 1 voltage
221144;0:8:0.02::3:c::::Cabin A/C high side sensor voltage
221145;0:8:::0:c::::Heated oxygen sensor
22114B;0:8:0.01960784::3:c::::Exhaust gas recirculation voltage
221154;0:8::-40:4:c::::Calculated engine oil temperature
22115C;0:8:0.04136856:-1.489268:12:c::::Engine oil pressure 2
221171;0:8:0.3921569::1:c::::Exhaust gas recirculation duty cycle
2211A1;0:16:::10:c::::Time since engine start
2211A6;0:8:0.22::15:c::::Knock retard
2211EA;0:8::::c::::Misfires, current, cylinder 5
2211EB;0:8::::c::::Misfires, current, cylinder 6
2211EC;0:8::::c::::Misfire current, cylinder 7
2211ED;0:8::::c::::Misfire current, cylinder 8
2211F8;0:16::::c::::Misfire history, cylinder 5
2211F9;0:16::::c::::Misfire history, cylinder 6
2211FA;0:16::::c::::Misfire history, cylinder 7
2211FB;0:16::::c::::Misfire history, cylinder 8
221200;0:8::::c::::Total misfire
221201;0:16::::c::::Misfire history, cylinder 1
221202;0:16::::c::::Misfire history, cylinder 2
221203;0:16::::c::::Misfire history, cylinder 3
221204;0:16::::c::::Misfire history, cylinder 4
221205;0:8::::c::::Misfires, current, cylinder 2
221206;0:8::::c::::Misfires, current, cylinder 1
221207;0:8::::c::::Misfires, current, cylinder 3
221208;0:8::::c::::Misfires, current, cylinder 4
2212C3;0:16:0.015::22:c::::Injector duty cycle bank 1
2212C4;0:16:0.015::22:c::::Injector duty cycle bank 2
2212D9;0:8:0.45::15:c::::Total knock retard
22135F;0:8::::c::::MIL cause
2213AF;0:8:0.3921569::1:c::::Cooling fan motor command
221470;0:8:4::9:c::::Engine oil pressure
22153E;0:8::-40:4:c::::Engine oil temperature
221564;0:8:0.1392742::12:cv::::Air conditioning high side pressure;0:8:::9:cv::::Cabin A/C high side sensor pressure
22162F;0:16:0.015625:-512::c::::Balance rate, cylinder 1
221630;0:16:0.015625:-512::c::::Balance rate, cylinder 2
221631;0:16:0.015625:-512::c::::Balance rate, cylinder 3
221632;0:16:0.015625:-512::c::::Balance rate, cylinder 4
221633;0:16:0.015625:-512::c::::Balance rate, cylinder 5
221634;0:16:0.015625:-512::c::::Balance rate, cylinder 6
221635;0:16:0.015625:-512::c::::Balance rate, cylinder 7
221636;0:16:0.015625:-512::c::::Balance rate, cylinder 8
221940;0:8::-40:4:c::::Transmission fluid temperature, variant 1
221991;0:16:0.125::17:sc::::Torque converter clutch slip speed
221992;0:8:0.025::10:c::::Last shift time
221993;0:8:0.025::10:c::::1-2 shift time
221994;0:8:0.025::10:c::::2-3 shift time
221995;0:8:0.025::10:c::::3-4 shift time
22199A;0:8::::c::::Current gear
221C1B;0:8:4::9:c::::Calculated engine oil pressure
221C38;0:8:0.3921569::1:c::::14V power module set point
221C39;0:8:0.0078125:::c::::14V auxiliary power module enable command
221C43;0:8::-40:4:c::::Power electronics coolant temperature
221C47;0:8:0.1::3:c::::14V power module set point voltage
222020;0:8::::c::::MIL status
222067;0:8::::c::::Cruise control status
22207E;0:8::::c::::Ignition power mode
2220AC;0:16:0.001::22:c::::Fuel injection, cylinder 1
2220B3;0:16:0.001::22:c::::Fuel injection, cylinder 8
2220D0;0:8::::c::::Ignition input on/off/start
2220E3;0:16:0.01::9:c::::Boost pressure actual
22232C;0:8::-40:4:c::::Ambient air temperature 2
222344;0:8:4::9:c::::Engine oil absolute pressure
222345;0:8:4::9:c::::Engine oil pressure
222364;0:8:0.3921569::1:c::::Active grille shutter position command
222366;0:8:0.3921569::1:c::::Active grille shutter position
22239B;0:8::::c::::Active grille cold temperature mode
222434;0:16::-22534:20:c::::Axle torque driver requested
22247A;0:8:0.01960784::3:c::::Hood switch
22248E;0:8:0.0689476::12:c::::Left front tire pressure
22248F;0:8:0.0689476::12:c::::Right front tire pressure
222490;0:8:0.0689476::12:c::::Right rear tire pressure
222491;0:8:0.0689476::12:c::::Left rear tire pressure
2224AC;0:16:2::10:c::::Battery thermal conditioning inactive time
222810;0:8:0.3921569::1:c::::Throttle position calculated
2230AD;0:8::-40:4:c::::Charge air cooler temperature sensor 1
2230AE;0:8::-40:4:c::::Charge air cooler temperature sensor 2
223201;0:8::::c::::Current gear, variant 3
223218;0:8:0.5::4:c::::Fuel temperature
22328A;0:16:0.01::9:c::::Boost pressure desired
223318;0:1:::7:c::::Engine oil pressure control solenoid valve command
223372;0:16:0.1::4:c::::Particulate matter sensor temperature
223635;0:16:0.01::1:sc::100::Particulate matter sensor soot accumulation
2236A7;0:8:::1:c::100::Air filter life remaining
223812;0:8:0.3921569::1:c::::Cooling fan command
22905C;0:8::::c::::Hood position
221161;0:8::-40:4:::::Outside air temperature
221170;0:8:0.3921569::1:::::Evaporative emissions purge
221172;0:8::::::::Idle air control position
221192;0:8:12.5::17:::::Desired idle speed
221193;0:16:0.01525902::22:::::Injector pulse width, cylinder 1
221194;0:16:0.01525902::22:::::Fuel injection, cylinder 2
221195;0:16:0.01525902::22:::::Fuel injection, cylinder 3
221196;0:16:0.01525902::22:::::Fuel injection, cylinder 4
221197;0:16:0.01525902::22:::::Fuel injection, cylinder 5
221198;0:16:0.01525902::22:::::Fuel injection, cylinder 6
221199;0:16:0.01525902::22:::::Injector pulse width, cylinder 7
22119D;0:8:::9:::::Barometric pressure, V8
22119E;0:8:0.1:::::::Air/fuel ratio, commanded
22119F;0:8:::1:::::Remaining oil life
221251;0:8:::9:::::Barometric pressure, V6
22125D;0:8:::15:::::Knock retard, alternate
22125E;0:8::::::::Knock sensor active counter
22129A;0:16:0.01525902::22:::::Injector pulse width, cylinder 8
221538;0:8::-40:4:::::Intake air temperature 2
221997;0:8:0.025::10:::::1-2 shift error
221998;0:8:0.025::10:::::2-3 shift error
221999;0:8:0.025::10:::::3-4 shift error
22199E;0:8:::23:::::Pressure control solenoid current, actual
22199F;0:8:::23:::::Pressure control solenoid current, reference
2219DE;0:16:::20:::::Engine torque
22203F;0:16:0.25::20:::::Engine torque
224DC0;0:8:0.3921569::1:::::Engine oil life remaining
22F432;0:16:0.000002068428::12:::::Fuel tank pressure
=7E1/7E9///
221124;0:8::::c::::Brake pedal position circuit signal
221141;0:8:0.1::3:c::::Ignition voltage
221940;0:8::-40:4:c::::Transmission fluid temperature, variant 3
221942;0:16:0.25::17:scv::::AT output shaft speed;0:16:0.125::17:cv::::Transmission RPM
221C24;0:16:0.01::3:c::::MG voltage 2
221C26;0:8::-40:4:c::::Motor inverter temperature sensor 1
221C28;0:8::-40:4:c::::Motor inverter temperature sensor 2
221C2A;0:8::-40:4:c::::Motor inverter temperature sensor 3
22207E;0:8::::c::::Ignition power mode
2220D0;0:8::::c::::Ignition input on/off/start
222411;0:8:0.3921569:::cv::::State of charge raw 2;0:8:0.3921569::1:cv::::Battery pack state of charge raw LD 2
222414;0:16:0.05::2:sc::::High voltage current
222416;0:8::-40:4:c::::Battery temperature 2416
222417;0:8::-40:4:c::::Battery temperature 2417
222426;0:8::::c::::Regen braking axle torque request
222429;0:16:0.015625::3:sc::::High voltage volts
22242B;0:8::::c::::Regen braking axle torque predicted
22242C;0:16:0.25::20:scv::::Brake torque;0:16:0.5::20:cv::::Brake torque
222434;0:16::-22534:20:c::::Axle torque driver requested
222487;0:16:0.01::6:sc::::EV trip this drive cycle
22248C;0:8::::c::::Contactor open reason history 1
22248D;0:8::::c::::Contactor open reason history 2
22248E;0:8::::c::::Contactor open reason history 3
22248F;0:8::::c::::Contactor open reason history 4
222490;0:8::::c::::Contactor open reason history 5
222491;0:8::::c::::Contactor open reason history 6
222492;0:8::::c::::Contactor open reason history 7
222493;0:8::::c::::Contactor open reason history 8
222810;0:8:0.3921569::1:c::::Throttle position calculated
222862;0:16::::sc::::Transmission pressure
222881;0:8::::c::::Motor inverter active
222883;0:16:0.1::2:sc::::Motor-generator A current
222884;0:16:0.1::2:sc::::Motor-generator B current
222885;0:16:0.01::3:c::::Motor-generator A voltage
222886;0:16:0.01::3:c::::Motor-generator B voltage
222889;0:8::::c::::Gear, AT position
22288A;0:16::-22534:20:c::::Transmission torque requested
2228CB;0:8::-40:4:c::::Motor temperature
2228CD;0:8::::c::::Motor position sensor offset learn status
2228CF;0:16:0.01::3:c::::Motor controller positive isolation voltage
2228D0;0:16:0.01::3:c::::Motor controller negative isolation voltage
2228DE;0:16:0.04::2:sc::::Motor phase U current
2228E1;0:16:0.04::2:sc::::Motor phase V current
2228E4;0:16:0.04::2:sc::::Motor phase W current
222C05;0:8:0.3921569::1:c::::Transmission fluid pump, auxiliary
2233C3;0:8::::c::::Internal mode switch 1
2233C4;0:8::::c::::Internal mode switch 2
2233C5;0:8::::c::::Internal mode switch 3
2233C6;0:8::::c::::Internal mode switch 4
2233C7;0:8::::c::::Internal mode switch 5
2233C8;0:8::::c::::Internal mode switch 6
2233C9;0:8::::c::::Internal mode switch 7
2233CA;0:8::::c::::Internal mode switch 8
2233CB;0:8::::c::::Internal mode switch 9
2233CC;0:8::::c::::Internal mode switch 10
2233CD;0:8::::c::::Internal mode switch 11
2236EE;0:8::::c::::One pedal disengage history 1
2236EF;0:8::::c::::One pedal disengage history 2
2236F0;0:8::::c::::One pedal disengage history 3
2236F1;0:8::::c::::One pedal disengage history 4
2236F2;0:8::::c::::One pedal disengage history 5
2236F3;0:8::::c::::One pedal disengage history 6
2236F4;0:8::::c::::One pedal disengage history 7
2236F5;0:8::::c::::One pedal disengage history 8
2236F6;0:8::::c::::One pedal driving inhibit history 1
2236F7;0:8::::c::::One pedal driving inhibit history 2
2236F8;0:8::::c::::One pedal driving inhibit history 3
2236F9;0:8::::c::::One pedal driving inhibit history 4
2236FA;0:8::::c::::One pedal driving inhibit history 5
2236FB;0:8::::c::::One pedal driving inhibit history 6
2236FC;0:8::::c::::One pedal driving inhibit history 7
2236FD;0:8::::c::::One pedal driving inhibit history 8
22280D;0:8::-40:4:::::Transmission fluid temperature, variant 8
=7E2/7EA///
221124;0:8::::c::::Brake pedal position circuit signal
221141;0:8:0.1::3:c::::Ignition voltage
221940;0:8::-40:4:c::::Transmission fluid temperature
221941;0:16:0.25::17:sc::::Transmission input shaft speed, 2
221942;0:8:0.25::17:c::::Output shaft speed
221991;0:16:0.125::17:sc::::Torque converter clutch slip speed
22199A;0:8::::c::::Current gear, variant 2
2219A1;0:8::::c::::Gear ratio
2219D4;0:16:0.25::17:sc::::Clutch slip, AT C3, ring
221B30;0:8::-3::c::::Current gear
22242C;0:16:0.25::20:sc::::Brake torque
222434;0:16::-22534:20:c::::Axle torque driver requested
22280D;0:8::-40:4:c::::Transmission fluid temperature, variant 6
222851;0:16:0.25::17:sc::::Clutch slip, AT C1, ring
222862;0:16::::sc::::Transmission pressure
22295A;0:8::-40:4:c::::Transmission fluid temperature, filtered
=7E3/7EB///
221B1A;0:8::-146::c::::Shifter position indicator
221B1B;0:8::::c::::Shifter X position sensor 1 duty cycle
221B1C;0:8::::c::::Shifter Y position sensor 1 duty cycle
221B1D;0:8::::c::::Shifter X position sensor 2 duty cycle
221B1E;0:8::::c::::Shifter Y position sensor 2 duty cycle
221B1F;0:8::::c::::Shifter X position sensor 1 frequency
221B20;0:8::::c::::Shifter Y position sensor 1 frequency
221B21;0:8::::c::::Shifter X position sensor 2 frequency
221B22;0:8::::c::::Shifter Y position sensor 2 frequency
221B23;0:8::::c::::Transmission park position switch 1
221B24;0:8::::c::::Transmission park position switch 2
221B25;0:8::::c::::Transmission shift interlock switch 1
221B26;0:8::::c::::Transmission shift interlock switch 2
22280D;0:8::-40:4:::::Transmission fluid temperature, variant 7
=7E4/7EC///
2213AF;0:8:0.3921569::1:c::::Cooling fan, radiator motor, commanded
221940;0:8::-40:4:c::::Transmission fluid temperature, variant 5
221941;0:8:::17:c::::Transmission input shaft speed
221942;0:8:0.25::17:c::::Output shaft speed
221C43;0:8::-40:4:c::::Power electronics coolant temperature
22247A;0:8:0.01960784::3:c::::Hood switch
2224AB;0:16:2::10:c::::Charger system inactive time
2224AC;0:16:2::10:c::::Battery thermal conditioning inactive time
2240E9;0:16:0.5::33:c::::Battery pack resistance
2241A3;0:16:0.1::5:c::::HV battery capacity
2241A4;0:8::-40:4:c::::Battery coolant temperature
2241A6;0:16:0.015625::6:c::::Electric range remaining
2241AF;0:16:::30:c::::Charger total power output available
2241B0;0:16:0.0625::30:c::::14V power available
2241B1;0:16:::30:c::::Cabin A/C power, commanded
2241B2;0:16:::17:scv::::Battery coolant pump speed;0:16:::30:cv::::Cabin A/C power, measured
2241B3;0:16:::30:sc::::Cabin heater power, commanded
2241B4;0:16:::30:sc::::Heater - cabin
2241B5;0:16:::30:c::::Battery heater power, commanded
2241B6;0:16:::30:c::::Battery heater power
2241B7;0:16:::30:sc::::Charging limit ?
2241C4;0:16:0.025::3:c::::High voltage inverter voltage HD
2241DA;0:16:0.52::3:c::::High voltage inverter voltage LD
2241EC;0:16:::33:c::::High voltage actively tested vehicle isolation resistance
22430E;0:8::::c::::Contactor commands
224310;0:8::::c::::High voltage system interlock circuit
224311;0:8::::c::::High voltage system interlock circuit status
224329;0:16:0.05921119::3:cv::::MG voltage 6;0:16:0.0006::3:cv::::Battery cell minimum voltage
22432A;0:8::::c::::Lowest voltage cell number
22432B;0:16:0.0006::3:c::::Battery cell maximum voltage
22432C;0:8::::c::::Highest voltage cell number
22432D;0:16:0.52::3:c::::HV battery voltage
22432F;0:8:0.3921569::1:c::::Battery pack state of charge raw LD 3
22433B;0:16:0.52::3:c::::Battery pack minimum voltage
22433C;0:16:0.52::3:c::::Battery pack maximum voltage
22433F;0:8:0.3921569::1:c::::Battery pack minimum state of charge limit
224349;0:8::-40:4:c::::Battery pack maximum temperature
22434A;0:8::-40:4:c::::Battery pack minimum temperature
22434B;0:8::::c::::Battery pack hottest module
22434C;0:8::::c::::Battery pack coolest module
22434F;0:8::-40:4:c::::HV battery temperature
224356;0:16:-0.150015::2:scv::::High voltage current HD;0:16:-0.1498127::2:scv::::High voltage current
224357;0:8:0.3921569::1:c::::Electronics coolant pump, commanded
224358;0:8:25::17:c::::Electronics coolant pump speed
224359;0:8:0.3921569::1:c::::Battery coolant pump, commanded
22435A;0:8:25::17:c::::Battery coolant pump speed
22435F;0:8:0.3921569::1:c::::Battery pack state of charge variation
224368;0:8:2::3:c::::Charger AC voltage
224369;0:8:0.2::2:c::::Charger AC current
22436B;0:16:0.5::3:c::::Charger HV voltage
22436C;0:16:0.05::2:sc::::Charger HV current
224372;8:8::::c::::Charger port door status
224373;15:1::::c:::17:Charging mode
224375;0:16:::30:c::::Charger power output available
224376;0:16:::30:c::::Charger power input available
22437D;0:16:0.01::31:cv::::Charger last charge AC energy;0:16:0.01::31:v:655.35:::AC energy from the wall, last or current charge
22437F;0:16:0.01::31:c::::Charger last charge HV energy output
224389;0:32::::c::::Lifetime charge energy
22439E;0:8:0.3921569::1:c::::Battery heater duty
2243A5;0:16::::c::::HV battery charge count
2243A6;0:8:25::19:c::::High voltage isolation test resistance
2243AF;0:16:0.001525902::1:c::::HV battery charge, raw
2243B0;0:8:0.3921569::1:c::::Cabin heater coolant control solenoid valve command
2243BB;0:8:0.01960784::3:c::::Charger proximity detection circuit voltage
224416;0:8::::c::::Clock day of week
224419;0:16:0.13::3:c::::Motor control module positive supply isolation voltage
22441A;0:16:0.13::3:c::::Motor control module negative supply isolation voltage
224423;0:8:2::3:c::::Charger DC port positive isolation;8:8:2::3:c::::Charger DC port negative isolation
224424;0:16:0.0078125:-256:2:c::::Charger DC port current
224425;0:8::-40:4:c::::Charger DC port temperature
22442C;0:8:0.01960784::3:c::::Battery pack coolant level switch
224445;0:16:0.0078125:-256:2:c::::Charger DC port current requested
22445D;0:16:0.000076295109::3:c::::Charger port lock actuator position signal
22451E;0:8:0.3921569::1:c::::Cabin blower motor speed request
22451F;0:8::-1::c::::Cabin A/C compressor command
22452D;0:8:0.3921569::1:c::::Charger AC input status duty cycle
22452E;0:8:0.3921569::1:c::::Charger DC output status duty cycle
224531;0:8::::c:::18:Charging level
224533;0:8:0.3::2:c::::Charger AC current requested
224545;0:8:0.05::3:c::::Charger AC control pilot voltage
224546;0:8:0.3921569::1:c::::Charger AC control pilot
224558;0:8::::c::::Charger system HV interlock circuit
224559;0:8::::c::::Charger system HV interlock circuit status
224564;0:8::::c::::Charger system efficiency, active test status
224565;0:8:0.78125::1:c::::Charger system efficiency, active test
224566;0:8:0.7843137::1:c::::Charger system efficiency, passive test
2245F9;0:16:0.01::5:c::::Battery pack capacity, raw
22801E;0:8:0.5:-40:4:c::::Air temperature 1
22801F;0:8:0.5:-40:4:c::::Air temperature 2
2282B2;0:8:0.125:-10:4:cv::::Vent temperature;0:8:2.7294::9:cv::::Cabin A/C low side sensor pressure
2282B3;0:8:0.02::3:c::::Cabin A/C low side sensor voltage
2282B4;0:16:::17:c::::Cabin A/C compressor speed commanded
2282B5;0:16:::17:c::::Cabin A/C compressor speed
2282B7;0:16:::30:c::::Cabin A/C compressor power consumption
228334;0:8:0.3921569::1:c::::HV battery charge
22905C;0:8::::c::::Hood position
221563;0:8:::9:::::A/C low side pressure
2219A1;0:8::::::::Gear ratio
2245FF;0:16:0.01::5:::::HV battery capacity, 2019
=7E6/7EE///
224501;0:16:0.01::11:sc::::Brake pedal position 1
224502;0:16:0.01::11:sc::::Brake pedal position 2
224509;0:8:::4:sc::::Brake motor driver temperature 1
22450A;0:8:::4:sc::::Brake motor driver temperature 2
=7E7/7EF///
2240D3;0:16:0.000076293945:5:3:scv::::Battery controller 5V reference voltage;0:16:0.000076295109:5:3:scv::::Battery 5V reference voltage
2240D4;0:16:-0.05::2:scv::::HV battery current;0:16:0.05::2:scv::::Battery pack current HD
2240D7;0:8::-40:4:c::::Battery section 1 temperature
2240D9;0:8::-40:4:c::::Battery section 2 temperature
2240DB;0:8::-40:4:c::::Battery section 3 temperature
2240DD;0:8::-40:4:c::::Battery section 4 temperature
2240DF;0:8::-40:4:c::::Battery section 5 temperature
2240E1;0:8::-40:4:c::::Battery section 6 temperature
224181;0:16:0.000076295109::3:c::::HV battery module 01 voltage
224182;0:16:0.000076295109::3:c::::HV battery module 02 voltage
224183;0:16:0.000076295109::3:c::::HV battery module 03 voltage
224184;0:16:0.000076295109::3:c::::HV battery module 04 voltage
224185;0:16:0.000076295109::3:c::::HV battery module 05 voltage
224186;0:16:0.000076295109::3:c::::HV battery module 06 voltage
224187;0:16:0.000076295109::3:c::::HV battery module 07 voltage
224188;0:16:0.000076295109::3:c::::HV battery module 08 voltage
224189;0:16:0.000076295109::3:c::::HV battery module 09 voltage
22418A;0:16:0.000076295109::3:c::::HV battery module 10 voltage
22418B;0:16:0.000076295109::3:c::::HV battery module 11 voltage
22418C;0:16:0.000076295109::3:c::::HV battery module 12 voltage
22418D;0:16:0.000076295109::3:c::::HV battery module 13 voltage
22418E;0:16:0.000076295109::3:c::::HV battery module 14 voltage
22418F;0:16:0.000076295109::3:c::::HV battery module 15 voltage
224190;0:16:0.000076295109::3:c::::HV battery module 16 voltage
224191;0:16:0.000076295109::3:c::::HV battery module 17 voltage
224192;0:16:0.000076295109::3:c::::HV battery module 18 voltage
224193;0:16:0.000076295109::3:c::::HV battery module 19 voltage
224194;0:16:0.000076295109::3:c::::HV battery module 20 voltage
224195;0:16:0.000076295109::3:c::::HV battery module 21 voltage
224196;0:16:0.000076295109::3:c::::HV battery module 22 voltage
224197;0:16:0.000076295109::3:c::::HV battery module 23 voltage
224198;0:16:0.000076295109::3:c::::HV battery module 24 voltage
224199;0:16:0.000076295109::3:c::::HV battery module 25 voltage
22419A;0:16:0.000076295109::3:c::::HV battery module 26 voltage
22419B;0:16:0.000076295109::3:c::::HV battery module 27 voltage
22419C;0:16:0.000076295109::3:c::::HV battery module 28 voltage
22419D;0:16:0.000076295109::3:c::::HV battery module 29 voltage
22419E;0:16:0.000076295109::3:c::::HV battery module 30 voltage
22419F;0:16:0.000076295109::3:c::::HV battery module 31 voltage
2241A4;0:8::-40:4:c::::Battery coolant temperature
224200;0:16:0.000076295109::3:c::::HV battery module 32 voltage
224201;0:16:0.000076295109::3:c::::HV battery module 33 voltage
224202;0:16:0.000076295109::3:c::::HV battery module 34 voltage
224203;0:16:0.000076295109::3:c::::HV battery module 35 voltage
224204;0:16:0.000076295109::3:c::::HV battery module 36 voltage
224205;0:16:0.000076295109::3:c::::HV battery module 37 voltage
224206;0:16:0.000076295109::3:c::::HV battery module 38 voltage
224207;0:16:0.000076295109::3:c::::HV battery module 39 voltage
224208;0:16:0.000076295109::3:c::::HV battery module 40 voltage
224209;0:16:0.000076295109::3:c::::HV battery module 41 voltage
22420A;0:16:0.000076295109::3:c::::HV battery module 42 voltage
22420B;0:16:0.000076295109::3:c::::HV battery module 43 voltage
22420C;0:16:0.000076295109::3:c::::HV battery module 44 voltage
22420D;0:16:0.000076295109::3:c::::HV battery module 45 voltage
22420E;0:16:0.000076295109::3:c::::HV battery module 46 voltage
22420F;0:16:0.000076295109::3:c::::HV battery module 47 voltage
224210;0:16:0.000076295109::3:c::::HV battery module 48 voltage
224211;0:16:0.000076295109::3:c::::HV battery module 49 voltage
224212;0:16:0.000076295109::3:c::::HV battery module 50 voltage
224213;0:16:0.000076295109::3:c::::HV battery module 51 voltage
224214;0:16:0.000076295109::3:c::::HV battery module 52 voltage
224215;0:16:0.000076295109::3:c::::HV battery module 53 voltage
224216;0:16:0.000076295109::3:c::::HV battery module 54 voltage
224217;0:16:0.000076295109::3:c::::HV battery module 55 voltage
224218;0:16:0.000076295109::3:c::::HV battery module 56 voltage
224219;0:16:0.000076295109::3:c::::HV battery module 57 voltage
22421A;0:16:0.000076295109::3:c::::HV battery module 58 voltage
22421B;0:16:0.000076295109::3:c::::HV battery module 59 voltage
22421C;0:16:0.000076295109::3:c::::HV battery module 60 voltage
22421D;0:16:0.000076295109::3:c::::HV battery module 61 voltage
22421E;0:16:0.000076295109::3:c::::HV battery module 62 voltage
22421F;0:16:0.000076295109::3:c::::HV battery module 63 voltage
224220;0:16:0.000076295109::3:c::::HV battery module 64 voltage
224221;0:16:0.000076295109::3:c::::HV battery module 65 voltage
224222;0:16:0.000076295109::3:c::::HV battery module 66 voltage
224223;0:16:0.000076295109::3:c::::HV battery module 67 voltage
224224;0:16:0.000076295109::3:c::::HV battery module 68 voltage
224225;0:16:0.000076295109::3:c::::HV battery module 69 voltage
224226;0:16:0.000076295109::3:c::::HV battery module 70 voltage
224227;0:16:0.000076295109::3:c::::HV battery module 71 voltage
224228;0:16:0.000076295109::3:c::::HV battery module 72 voltage
224229;0:16:0.000076295109::3:c::::HV battery module 73 voltage
22422A;0:16:0.000076295109::3:c::::HV battery module 74 voltage
22422B;0:16:0.000076295109::3:c::::HV battery module 75 voltage
22422C;0:16:0.000076295109::3:c::::HV battery module 76 voltage
22422D;0:16:0.000076295109::3:c::::HV battery module 77 voltage
22422E;0:16:0.000076295109::3:c::::HV battery module 78 voltage
22422F;0:16:0.000076295109::3:c::::HV battery module 79 voltage
224230;0:16:0.000076295109::3:c::::HV battery module 80 voltage
224231;0:16:0.000076295109::3:c::::HV battery module 81 voltage
224232;0:16:0.000076295109::3:c::::HV battery module 82 voltage
224233;0:16:0.000076295109::3:c::::HV battery module 83 voltage
224234;0:16:0.000076295109::3:c::::HV battery module 84 voltage
224235;0:16:0.000076295109::3:c::::HV battery module 85 voltage
224236;0:16:0.000076295109::3:c::::HV battery module 86 voltage
224237;0:16:0.000076295109::3:c::::HV battery module 87 voltage
224238;0:16:0.000076295109::3:c::::HV battery module 88 voltage
224239;0:16:0.000076295109::3:c::::HV battery module 89 voltage
22423A;0:16:0.000076295109::3:c::::HV battery module 90 voltage
22423B;0:16:0.000076295109::3:c::::HV battery module 91 voltage
22423C;0:16:0.000076295109::3:c::::HV battery module 92 voltage
22423D;0:16:0.000076295109::3:c::::HV battery module 93 voltage
22423E;0:16:0.000076295109::3:c::::HV battery module 94 voltage
22423F;0:16:0.000076295109::3:c::::HV battery module 95 voltage
224240;0:16:0.000076295109::3:c::::HV battery module 96 voltage
2244B9;0:16:0.000125::3:c::::Battery cell average voltage 2
228002;0:8::::c::::Ignition power mode, battery energy control module
2282A3;0:8:2::3:c::::Battery pack terminal voltage LD
22C218;0:16:0.000076295109::3:cv::::Battery cell average voltage;0:16:0.000076293945::3:v::::Battery average cell voltage
=DA11F1/142AF111/14//*
22000D;0:8:::16:c::::Vehicle speed
220010;0:16:0.01::36:c::::Mass airflow sensor
22002F;0:8:0.3921569::1:cv::::Fuel remaining;0:8:0.1::3:cv::::Battery voltage
220042;0:16:0.001::3:c::::Control module voltage
22005C;0:8::-40:4:c::::Engine oil temperature
22005E;0:16:0.05::14:c::::Fuel consumption rate
220078;56:16:0.1:-40:4:c::::Diesel particulate filter, exhaust gas temperature 4
22009D;0:16:0.02::36:c::::Total fuel consumption rate
221141;0:8:0.1::3:c::::Ignition 1 voltage
221145;0:8:::0:c::::Heated oxygen sensor
22114B;0:8:0.01960784::3:c::::Exhaust gas recirculation voltage
221154;0:8::-40:4:c::::Calculated engine oil temperature
22115C;0:8:0.04136856:-1.489268:12:c::::Engine oil pressure 2
2211A1;0:16:::10:c::::Time since engine start
2211A6;0:8:0.22::15:c::::Knock retard
2211EA;0:8:0.3921569::1:c::::Misfires, current, cylinder 5
2211EB;0:8:0.3921569::1:c::::Misfires, current, cylinder 6
2211EC;0:8:0.3921569::1:c::::Misfires, current, cylinder 7
2211ED;0:8:0.3921569::1:c::::Misfires, current, cylinder 8
2211F8;0:16::::c::::Misfire history, cylinder 5
2211F9;0:16::::c::::Misfire history, cylinder 6
2211FA;0:16::::c::::Misfire history, cylinder 7
2211FB;0:16::::c::::Misfire history, cylinder 8
221200;0:8::::c::::Total misfire
221201;0:16::::c::::Misfire history, cylinder 1
221202;0:16::::c::::Misfire history, cylinder 2
221203;0:16::::c::::Misfire history, cylinder 3
221204;0:16::::c::::Misfire history, cylinder 4
221205;0:8:0.3921569::1:c::::Misfires, current, cylinder 2
221206;0:8:0.3921569::1:c::::Misfires, current, cylinder 1
221207;0:8:0.3921569::1:c::::Misfires, current, cylinder 3
221208;0:8:0.3921569::1:c::::Misfires, current, cylinder 4
2212C3;0:16:0.015::22:c::::Injector duty cycle bank 1
2212C4;0:16:0.015::22:c::::Injector duty cycle bank 2
2212D9;0:8:0.45::15:c::::Total knock retard
2213AF;0:8:0.3921569::1:c::::Cooling fan motor command
221470;0:8:4::9:c::::Engine oil pressure
22153E;0:8::-40:4:c::::Engine oil temperature
221564;0:8:0.1392742::12:c::::Air conditioning high side pressure
22162F;0:16:0.015625:-512::c::::Balance rate, cylinder 1
221630;0:16:0.015625:-512::c::::Balance rate, cylinder 2
221631;0:16:0.015625:-512::c::::Balance rate, cylinder 3
221632;0:16:0.015625:-512::c::::Balance rate, cylinder 4
221633;0:16:0.015625:-512::c::::Balance rate, cylinder 5
221634;0:16:0.015625:-512::c::::Balance rate, cylinder 6
221635;0:16:0.015625:-512::c::::Balance rate, cylinder 7
221636;0:16:0.015625:-512::c::::Balance rate, cylinder 8
221940;0:8::-40:4:c::::Transmission fluid temperature, variant 1
221C1B;0:8:4::9:c::::Calculated engine oil pressure
2220AC;0:16:0.001::22:cv::::Fuel injection, cylinder 1;0:16:0.0001::22:cv::::Fuel injection, cylinder 1
2220AD;0:16:0.0001::22:c::::Fuel injection, cylinder 2
2220AE;0:16:0.0001::22:c::::Fuel injection, cylinder 3
2220AF;0:16:0.0001::22:c::::Fuel injection, cylinder 4
2220B0;0:16:0.0001::22:c::::Fuel injection, cylinder 5
2220B1;0:16:0.0001::22:c::::Fuel injection, cylinder 6
2220B3;0:16:0.001::22:c::::Fuel injection, cylinder 8
2220E3;0:16:0.01::9:c::::Boost pressure, actual
2220F3;0:16:0.1333333::21:c::::Diesel particulate filter, engine run time since last regeneration
2220F5;0:8:0.01:::c::::Diesel particulate filter, calculated flow resistance [kpa/(l/s)]
2220F7;0:16:::6:c::::Diesel particulate filter, average distance between regeneration event
2220F8;0:16:0.1:-40:10:cv::::Diesel particulate filter, average filter inlet temperature during reg;0:16:0.1:-40:4:cv::::Diesel particulate filter, average filter inlet temperature during reg
222344;0:8:4::9:c::::Engine oil absolute pressure sensor
222345;0:8:4::9:c::::Engine oil pressure actual
223039;0:16:::6:c::::Diesel particulate filter, distance since last regeneration
22303A;0:16:0.1:-40:4:c::::Diesel particulate filter, exhaust gas temperature 1
22303B;0:16:0.1:-40:4:c::::Diesel particulate filter, exhaust gas temperature 2
22303E;0:8::::c::::Diesel particulate filter, regeneration reason
22304B;0:16::::c::::Diesel particulate filter, number of completed regeneration events
2230A9;0:16:0.1:-40:4:c::::Diesel particulate filter, exhaust gas temperature 3
2230AB;0:16:0.1:-40:4:c::::Diesel particulate filter, exhaust gas temperature 5
2230AD;0:8::-40:4:c::::Charge air cooler temperature sensor 1
2230AE;0:8::-40:4:c::::Charge air cooler temperature sensor 2
223201;0:8::::c::::Current gear, variant 3
223218;0:8:0.5::4:c::::Fuel temperature
22328A;0:16:0.01::9:c::::Boost pressure desired
223372;0:16:0.1::4:c::::Particulate matter sensor temperature
223375;0:8::::c::::Diesel particulate filter, regeneration status
2234D8;0:16:0.01::9:scv::::Diesel particulate filter, pressure;0:16:0.01::9:v::::Particulate filter pressure
2234D9;0:16:0.01::9:sc::::Diesel particulate filter, corrected pressure
223635;0:16:0.01::1:sc::100::Particulate matter sensor soot accumulation
2236A7;0:8:::1:cv::100::Air filter life remaining;0:8:::1:cv::::Air filter life remaining
2237A7;0:8:4::9:c::::Engine oil pressure, desired
223812;0:8:0.3921569::1:c::::Cooling fan command
224DC0;0:8:0.3921569::1:c::::Engine oil life remaining
220052;0:8:0.3921569::1:::::Ethanol content of fuel
221161;0:8::-40:4:::::Outside air temperature
221170;0:8:0.3921569::1:::::Evaporative emissions purge
221171;0:8:0.3921569::1:::::Exhaust gas recirculation duty cycle
221172;0:8::::::::Idle air control position
221192;0:8:12.5::17:::::Desired idle speed
221193;0:16:0.01525902::22:::::Injector pulse width, cylinder 1
221194;0:16:0.01525902::22:::::Fuel injection, cylinder 2
221195;0:16:0.01525902::22:::::Fuel injection, cylinder 3
221196;0:16:0.01525902::22:::::Fuel injection, cylinder 4
221197;0:16:0.01525902::22:::::Fuel injection, cylinder 5
221198;0:16:0.01525902::22:::::Fuel injection, cylinder 6
221199;0:16:0.01525902::22:::::Fuel injection, cylinder 7
22119D;0:8:::9:::::Barometric pressure
22119E;0:8:0.1:::::::Air/fuel ratio, commanded
22119F;0:8:::1:::::Remaining oil life
221251;0:8:::9:::::Barometric pressure, alternate
22125D;0:8:::15:::::Knock retard, alternate
22125E;0:8::::::::Knock sensor active counter
22129A;0:16:0.01525902::22:::::Injector pulse width, cylinder 8
221538;0:8::-40:4:::::Intake air temperature 2
221991;0:16:0.125::17:s::::Torque converter clutch slip speed
221992;0:8:0.025::10:::::Last shift time
221993;0:8:0.025::10:::::1-2 shift time
221994;0:8:0.025::10:::::2-3 shift time
221995;0:8:0.025::10:::::3-4 shift time
221997;0:8:0.025::10:::::1-2 shift error
221998;0:8:0.025::10:::::2-3 shift error
221999;0:8:0.025::10:::::3-4 shift error
22199A;0:8::::::::Current gear
22199E;0:8:::23:::::Pressure control solenoid current, actual
22199F;0:8:::23:::::Pressure control solenoid current, reference
2219DE;0:16:::20:::::Engine torque
22203F;0:16:0.25::20:::::Engine torque
2220F9;0:16:0.0311284::10:::::Diesel particulate filter, average regeneration duration
22248E;0:8:0.0689476::12:::::Left front tire pressure
22248F;0:8:0.0689476::12:::::Right front tire pressure
222490;0:8:0.0689476::12:::::Right rear tire pressure
222491;0:8:0.0689476::12:::::Left rear tire pressure
223035;0:16:0.001525902::1:::::Diesel particulate filter, pressure sensor
223318;0:1:::7:::::Engine oil pressure control solenoid valve command
22F432;0:16:0.000002068428::12:::::Fuel tank pressure
=DA11F1/14DAF111/14//*
220010;0:16:0.01::36:c::::Mass airflow sensor
22002F;0:8:0.3921569::1:cv::::Fuel remaining;0:8:0.1::3:v::::Battery voltage
22005E;0:16:0.05::14:c::::Fuel consumption rate
2211EA;0:8:0.3921569::1:c::::Misfires, current, cylinder 5
2211EB;0:8:0.3921569::1:c::::Misfires, current, cylinder 6
221205;0:8:0.3921569::1:c::::Misfires, current, cylinder 2
221206;0:8:0.3921569::1:c::::Misfires, current, cylinder 1
221207;0:8:0.3921569::1:c::::Misfires, current, cylinder 3
221208;0:8:0.3921569::1:c::::Misfires, current, cylinder 4
22153E;0:8::-40:4:c::::Engine oil temperature
2220E3;0:16:0.01::9:c::::Boost pressure actual
222344;0:8:4::9:c::::Engine oil absolute pressure sensor
222345;0:8:4::9:c::::Engine oil pressure
2234D8;0:16:0.01::9:cv::::Particulate filter pressure;0:16:0.01::9:scv::::Diesel particulate filter, pressure
2236A7;0:8:::1:cv::100::Air filter life remaining;0:8:::1:cv::::Air filter life remaining
224DC0;0:8:0.3921569::1:c::::Engine oil life remaining
=DA17F1/18DAF117///
222414;0:16:0.05::2:sc:-1000:1000::Traction battery current
222429;0:16:0.015625::3:c::::Traction battery nominal voltage
=DA18F1/142AF118/14//*
221940;0:8::-40:4:c::::Transmission fluid temperature
221942;0:16:0.25::17:sc::::AT output shaft speed
221991;0:16:0.125::17:sc::::Torque converter clutch slip speed
221B30;0:8::-3::cv::::Current gear;0:8::::cv:::20:Shift gear;0:8::::v:::19:Shift gear
222862;0:16::::sc::::Transmission pressure
222889;0:8::::c::::Gear, AT position
22295A;0:8::-40:4:c::::Transmission fluid temperature, filtered
22280D;0:8::-40:4:::::Transmission fluid temperature, variant 6
=DA18F1/14DAF118/14//*
221940;0:8::-40:4:c::::Transmission fluid temperature
221B30;0:8::-3::cv::::Current gear;0:8::::cv:::19:Shift gear;0:8::::cv:::20:Shift gear
=DA1AF1/142AF11A/14//*
22448F;0:32:0.015625::6:cv::1000000::Odometer;0:32:0.015625::6:cv::::Odometer
=DA1AF1/14DAF11A/14//*
22448F;0:32:0.015625::6:c::1000000::Odometer
=DA1DF1/18DAF11D///
2233E5;0:8:0.1::3:c::::12V battery voltage
=DA28F1/142AF128/14//*
224A7A;0:8:::16:c::::Front left wheel speed;8:8:::16:c::::Front right wheel speed;16:8:::16:c::::Rear left wheel speed;24:8:::16:c::::Rear right wheel speed
224A7C;0:8:100::9:scv::::Brake pressure, raw scale;0:8:100:-1000:9:scv::::Brake pressure
224C2D;0:16:0.022::15:sc::::Steering wheel angle
224C2F;0:16:0.001592797::18:sc::::Lateral acceleration
224C30;0:16:0.001592797::18:sc::::Longitudinal acceleration
=DA28F1/14DAF128/14//*
224A7A;0:8:::16:c::::Front left wheel speed;8:8:::16:c::::Front right wheel speed;16:8:::16:c::::Rear left wheel speed;24:8:::16:c::::Rear right wheel speed
224A7C;0:8:100:-1000:9:scv::::Brake pressure;0:8:100::9:sv::::Brake pressure, raw scale
224C2D;0:16:0.022::15:sc::::Steering wheel angle
224C2F;0:16:0.001592797::18:sc::::Lateral acceleration
224C30;0:16:0.001592797::18:sc::::Longitudinal acceleration
=DA40F1/18DAF140///
2240E5;0:16:0.03125::4:c::::Traction battery coolant temperature 1
2240E6;0:16:0.03125::4:c::::Traction battery coolant temperature 2
224124;0:16:0.03125::4:c::::Traction battery temperature sensor B
224127;0:16:0.03125::4:c::::Traction battery temperature sensor A
224149;0:16:0.1::2:c::100::Charge station pilot current
22416C;0:16:0.01::3:c::65::Traction battery group 1 voltage
22416D;0:16:0.01::3:c::65::Traction battery group 2 voltage
22416E;0:16:0.01::3:c::65::Traction battery group 3 voltage
22434F;0:8::-40:4:c::::Traction battery temperature
22448F;0:32:0.015625::6:c::671088::Odometer
225006;0:16:0.0625::9:c::::Front right tire pressure
225007;0:16:0.0625::9:c::::Rear right tire pressure
225005;0:16:0.0625::9:::::Front left tire pressure
225008;0:16:0.0625::9:::::Rear left tire pressure
=DACBF1/18DAF1CB///
2227C6;0:16:0.001525902::1:c::::State of charge, high resolution
222AF5;0:16:0.0001::3:c::::Cell voltage, average;16:16:0.0001::3:c::::Cell voltage, minimum;32:16:0.0001::3:c::::Cell voltage, maximum
222B43;0:8:0.3921569::1:c::::State of charge"""
}
