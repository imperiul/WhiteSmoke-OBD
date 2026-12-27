package si.whitesmoke.obd.obd.raw

// USTVARJENO samodejno – ne urejaj ročno.
// Vir: OBDb (https://github.com/OBDb), licenca CC BY-SA 4.0 (https://creativecommons.org/licenses/by-sa/4.0/). Podatki so združeni
// po skupinah znamk, pretvorjeni v metrične enote in zapisani v drugi obliki. TA DATOTEKA je zato pod licenco CC BY-SA 4.0,
// ne pod Apache 2.0 kot ostala koda (glej NOTICE).

internal object RawData6 {
    const val MAPS_0 = """0=Park|1=Drive, first gear|2=Drive, second gear|3=Drive, third gear|4=Drive, fourth gear|5=Drive, fifth gear|6=Drive, sixth gear|7=Drive, seventh gear|8=Drive, eighth gear|9=Drive, ninth gear|14=Neutral|15=Reverse
0=Park|1=Drive 1|2=Drive 2|3=Drive 3|4=Drive 4|5=Drive 5|6=Drive 6|7=Drive 7|8=Drive 8|9=Drive 9|14=Neutral|15=Reverse
0=Off|1=On|2=Held
0=Off|1=Spray|2=Auto|4=On
0=Neutral|1=First gear|2=Second gear|3=Third gear|4=Fourth gear|5=Fifth gear|6=Sixth gear|7=Seventh gear|8=Eighth gear|9=Ninth gear|10=Tenth gear|11=Rear|13=Park
0=Neutral|221=Park|238=Reverse
1=Reverse|3=First gear|4=Second gear|5=Third gear|6=Fourth gear|7=Fifth gear|8=Sixth gear|9=Seventh gear|10=Eighth gear
0=Standby|1=Driving
1=CRITICAL|2=NORMAL
0=Kilometers|1=Miles
0=Front left|1=Front right|2=Rear left|3=Rear right
0=Not charging|1=Charging|2=Charging|3=Charging
1=Reverse|2=Park|3=Drive
0=Open|1=Controlled low|2=Controlled high|3=Closed low|4=Closed high|8=Transition to open
0=Park|1=Reverse|2=Neutral|3=Drive|4=Drive|5=Drive|6=Drive|7=Drive|8=Drive|9=Drive|16=Drive
3=Drive|5=Sport
5=Drive|6=Neutral|7=Reverse|8=Park
0=Not charging|1=Charging
0=Not charging|1=A/C Level 1|2=A/C Level 2|3=DC
1=Neutral|2=Park|3=Reverse|4=Drive, first gear|5=Drive, second gear|6=Drive, third gear|7=Drive, fourth gear|8=Drive, fifth gear|9=Drive, sixth gear|10=Drive, seventh gear|11=Drive, eighth gear|12=Drive, ninth gear|13=Drive, tenth gear
1=Neutral|2=Park|3=Reverse|4=Drive, first gear|5=Drive, second gear|6=Drive, third gear|7=Drive, fourth gear|8=Drive, fifth gear|9=Drive, sixth gear|10=Drive, seventh gear|11=Drive, eighth gear
1=Neutral|2=Park|3=Reverse|4=Drive, gear 1|5=Drive, gear 2|6=Drive, gear 3|7=Drive, gear 4|8=Drive, gear 5|9=Drive, gear 6|10=Drive, gear 7|11=Drive, gear 8|12=Drive, gear 9|13=Drive, gear 10
0=Idle|1=Charging|2=Complete|3=Stopped
0=Neutral|1=First gear|2=Second gear|3=Third gear|4=Fourth gear|5=Fifth gear|6=Sixth gear|7=Seventh gear|8=Eighth gear|9=Ninth gear|10=Tenth gear|11=Reverse|13=Park
1=Active|4=Inactive
1=Off|3=Running|4=Stopped
4=Engine stopped
0=Centre|1=Forward, first notch|2=Forward, second notch|3=Back, first notch|4=Back, second notch
0=Locked|1=Unlocked
1=Locked|3=Unlocked
0=Unlocked|1=Locked
0=Waiting|3=Inhibited
0=Paused|1=Active, setpoint not exceeded
0=None|2=Speed limiter|3=Adaptive cruise control
4=Activated|5=Inhibited
1=Unbuckled|2=Buckled
0=Normal|1=Sport|7=Electric|9=Hybrid
0=Normal|1=Sport
1=Front only|2=Front and rear
0=Off|2=On
1=Auto|2=Position lights|3=Dipped beam
0=Unavailable|3=Holding speed|7=Automatic start prevented
0=P|1=R|2=N|3=D
2=Inactive
0=Incomplete|1=Complete
0=Applied
0=None|1=Alert|2=Warning|3=Alert|4=Warning|5=Alert|6=Warning|7=Alert
1=A/C|2=De-ice|4=Heat pump|6=Demisting|7=Idle
1=Off|2=On|3=Discharging|4=Alternator mode|5=Ready to sleep
0=Stopped|1=Waiting for timer|2=Done|3=Battery|4=Interrupted|5=Waiting for power|6=Charge flap open|8=Preparing
0=Undefined|1=Type 2|2=Type 2|3=CHAdeMO|4=CCS
0=One phase|1=Two phase|2=Three phase|3=Not detected
0=Released|1=Pressed|255=Unavailable
0=Off|1=On
2=Applied|3=Released
0=None|1=Minor|2=Major|3=Unavailable
0=No plug|1=AC plug|2=DC plug
0=Asleep|1=Awake|3=Ready to drive
2=Reverse|3=Neutral|4=Drive
0=Normal|1=Eco|2=Sport
0=Fastened|1=Unfastened|2=Unfastened, door open
0=No session|5=Charging|8=Plugged in, not charging|9=Plugged in, not charging
0=No session|1=Waiting for the timer|2=Finished|3=Charging|6=Flap open, no plug seen
1=Kilometers|2=Miles
1=Direct|2=Both
0=None|1=Driving|3=Charging
0=Standby|1=Ready|2=Stopped|3=Stopped by request
0=None|1=100V series|2=200V series
0=Stopped|1=Starting up|2=Running|3=Finishing
1=Front left|2=Front right|3=Rear left|4=Rear right
0=Normal|1=Power|2=Sport|3=Sport S|4=Sport S+|5=Comfort|6=Eco|9=Range|11=Chauffeur
0=Park|2=Reverse|4=Neutral|6=Drive
0=Normal|2=Snow/dirt|3=Deep snow/mud|4=Snow/dirt, paused|5=Deep snow/mud, paused
1=Open loop, engine cold|2=Closed loop|4=Open loop, load or decel fuel cut|8=Open loop, system fault|16=Closed loop with a feedback fault
162=Heater is on
0=Not charging|1=L1 charging (100-120V)|2=L2 charging (200-240V)|3=L3 quick charging
1=Park|2=Reverse|3=Neutral|4=Drive|7=Eco
0=Not plugged in|1=Partially plugged in|2=Plugged in
0=ECO is off|16=ECO is on|17=ECO is on
0=E-pedal mode is off|4=E-pedal mode is on
0=0|216=1
0=Unlocked|2=Locked
1=First gear|2=Second gear|3=Third gear|4=Fourth gear|5=Fifth gear|6=Sixth gear|7=Seventh gear|8=Eighth gear|9=Ninth gear|10=Tenth gear
10=Manual|20=Low|40=Drive|46=Drive|50=Neutral|60=Reverse|70=Park|100=Park|101=Reverse|102=Neutral|103=Drive
0=Not ready|1=Ready|2=Fault|3=Wait Check|4=Pre-condition|5=Charging|6=Done|7=External Charger|8=Initializing
0=Unknown|20=Low|40=Drive|50=Neutral|60=Reverse|70=Park|255=Fault
10=Manual|46=Drive|50=Neutral|60=Reverse|70=Park
1=First gear|2=Second gear|3=Third gear|4=Fourth gear|5=Fifth gear|6=Sixth gear|7=Seventh gear|8=Eighth gear|9=Ninth gear|10=Tenth gear|70=Park
1=First gear|2=Second gear|3=Third gear|4=Fourth gear|5=Fifth gear|6=Sixth gear|7=Seventh gear|8=Eighth gear|9=Ninth gear|10=Tenth gear|50=Neutral|60=Reverse|70=Park
20=Low|43=Drive|50=Neutral|60=Reverse|70=Park
0=None|1=Level 1|2=Level 2|3=DC|4=Basic|5=High Level|6=Basic AC|7=High Level AC|8=High Level DC|10=No communication|11=Fault|12=Handshake end
0=Off|1=On S3|2=On|3=10 A|4=13 A|5=16 A|6=20 A|7=Fault|8=32 A|9=63 A|16=DC|17=Open|18=Short|19=Short to power|20=Out of range|21=Open circuit
0=Not ready|1=Initialize|2=Ready|3=Wait check|4=Pre-condition|5=Charging|6=Done|8=Wait|9=Not capable|10=Fault|11=Charger check
0=None|1=DC E-|2=DC -P|3=DC EP|4=AC E-|5=AC -P|6=AC EP|7=Reset|8=Off|9=Establish|10=Fault
0=Not ready|1=Wait|2=Ready|3=Charging|4=Done|5=Fault
0=Off|1=On|2=Degraded|3=Shutdown|4=Short|5=No response|6=Unknown|7=Stop
0=Off|1=Equalize|2=Coolant flow|3=Coolant fan|4=Coolant moderate|5=Coolant maximum|15=Heat
0=Lights Off|216=Lights On
20=Low|21=Low|22=Low|23=Low|40=Drive|41=Drive|42=Drive|43=Drive|44=Drive|45=Drive|46=Drive|50=Neutral|60=Reverse|70=Park
0=None|1=Level 1|2=Level 2|3=DC Fast|4=Basic|5=High Level|11=Fault
0=Not Ready|1=Wait|2=Ready|3=Charging|4=Done|5=Fault
50=Neutral|60=Reverse|70=Park
1=Neutral|2=Reverse|3=Park|4=Manual
0=Park|5=Drive|6=Neutral|7=Reverse|8=Drive|9=Neutral|10=Reverse|11=Park|12=Manual
1=First gear|2=Second gear|3=Third gear|4=Fourth gear|5=Fifth gear|6=Sixth gear|7=Seventh gear|8=Eighth gear
0=>3 V|1=2.7 - 3 V|2=2.4 - 2.7 V|3=< 2.4
1=Park|2=Reverse|4=Neutral|8=Drive
0=Park|5=Drive|6=Neutral|7=Reverse
29=DC fast charging|48=AC charging
0=Not charging|6=Charging|9=Initializing|10=Waiting
0=Park|1=Reverse|2=Neutral|3=Drive|7=Sport
256=Normal|1024=Off-Road|2048=Access
1=Normal|2=Off-Road|4=Access|13=In Transit
0=Applied|2=Released
0=Unknown|20=L|40=D|50=N|60=R|70=P|255=Fault
1=Unlocked|2=Locked
0=Park|1=Reverse|2=Neutral|3=Drive
0=NOT_REPORTED|1=OPEN_LOOP|2=CLOSED_LOOP|4=OPEN_LOOP_DRIVING_CONDITIONS|8=OPEN_LOOP_FAULT|16=CLOSED_LOOP_FAULT
0=OFF|1=ON
0=OFF|1=LOW|3=HIGH
0=OPEN|1=CLOSED
0=ENGAGED|1=DISENGAGED
0=RELEASED|1=PRESSED
0=INACTIVE|1=ACTIVE
0=NOT_CLOSED|1=CLOSED
0=NOT_REPORTED|1=CLOSED|2=OPEN|3=NOT_REPORTED
0=Park|1=Reverse|2=Neutral|3=Drive|4=Sport|5=Manual
0=No gear engaged|2=First gear|3=Second gear|4=Third gear|5=Fourth gear|6=Fifth gear|7=Sixth gear|8=Seventh gear|9=Eighth gear|12=Reverse"""
}
