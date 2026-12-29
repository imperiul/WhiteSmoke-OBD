package si.whitesmoke.obd.obd.raw

/**
 * Dodatni podatki instrumentne plošče in osrednjega zaslona (FS-VSE-07, zahteva lastnika 27. 12. 2026), ki jih v zbirki OBDb ni. Vir
 * dejstev: javna dokumentacija opisov krmilnikov BMW (ediabasx-docs-sgbd); zapis je enak v vseh generacijah, ki podatek poznajo
 * (KOMBI F01, F20/F30, G11; CIC, EntryNav, NBT, NBT EVO). Na pravem avtu ni potrjeno, zato je povsod oznaka »nepotrjeno«.
 *
 * NAMENOMA IZPUŠČENO (zasebnost): lega, zadnji cilji, seznanjeni telefoni, naslovi omrežij, serijske številke in VIN.
 *
 * FORD (FS-VSE-08): zapisi iz zbirke OBDb (CC BY-SA 4.0) za Mazdo, Volvo in Jaguar / Land Rover na istem naslovu. Dodani so le ukazi, ki v pravem
 * Fordu 2018 obstajajo in imajo odgovor enake dolžine (poročilo lastnika 29. 12. 2026). Pomen in preračun pri Fordu nista preverjena.
 *
 * Zapis kot v [RawTables], le da sta enota in seznam pomenov napisana kar tu.
 */
internal object RawExtra {
    val data: Map<String, String> = mapOf("BMW" to """=6F1/660//60/F1*
22D113;0:8:::h:::23::Car clock, hour;8:8:::min:::59::Car clock, minute;16:8:::s:::59::Car clock, second;24:8::::::31::Car date, day;32:8::::::12::Car date, month;40:16:::::2000:2100::Car date, year;56:8:::::::0=24 h, day.month.year|1=12 h, day.month.year|16=24 h, month/day/year|17=12 h, month/day/year:Clock format
22D11F;0:16:0.0078125::l:::200::Fuel in the right tank chamber;16:16:0.0078125::l:::200::Fuel in the left tank chamber;32:16:0.0078125::l:::200::Fuel in the tank, measured;48:16:0.0078125::l:::200::Fuel in the tank, smoothed;64:8:::::::1=OK|2=a level sensor is faulty|3=a level sensor is faulty and no consumption signal:Fuel level sensors
22D125;0:16:0.01::l/100 km:::100::Average consumption since new;16:16:0.01::l/100 km:::100::Average consumption, last 10,000 km;32:16:0.01::l/100 km:::100::Average consumption, last 33 km
22D126;0:16:0.01::l/100 km:::100::On-board computer: average consumption;16:16:0.01::km/h:::400::On-board computer: average speed;32:16:0.01::l/100 km:::::On-board computer: current consumption;48:16:0.1::km:::::On-board computer: range
22D127;0:16:0.01::l/100 km:::100::Trip computer: average consumption;16:16:0.01::km/h:::400::Trip computer: average speed;32:8:::h:::23::Trip computer: departure, hour;40:8:::min:::59::Trip computer: departure, minute;48:8:::h:::::Trip computer: duration, hours;56:8:::min:::59::Trip computer: duration, minutes;64:16:::km:::::Trip computer: distance
22D128;0:16:0.1::kWh/100 km:::200::Average electric consumption since new;16:16:0.1::kWh/100 km:::200::Average electric consumption, last 10,000 km;32:16:0.1::kWh/100 km:::200::Average electric consumption, last 33 km
22D121;24:8:::h:::23::Climate timer 1, hour;32:8:::min:::59::Climate timer 1, minute;88:8:::h:::23::Climate timer 2, hour;96:8:::min:::59::Climate timer 2, minute
22D10A;0:8:1000::km:::200000::Yearly distance assumed for service
22D1D0;48:16:0.1::km:::::Extra range gained by efficient driving
224010;0:32:0.1::km:::100000::Trip distance shown
=6F1/663//63/F1*
22D00D;0:32:0.001::MHz::0.1:110::Radio frequency
22D00E;0:8:::::::0=off|1=on:Radio: traffic announcements;8:8:::::::0=off|1=on:Radio: alternative frequencies;16:8:::::::0=off|1=on:Radio: station names (RDS)
22D010;0:8::::::15::Radio reception quality (0-15);24:8:::dBµV:::60::Radio signal strength
22D011;0:8:::::::0=off|1=on:Navigation: traffic messages (TMC)
22D053;0:8:::::::0=no signal|1=signal OK:Digital radio (DAB)
22D026;0:8:::°C:s:-60:126::Infotainment: optical transceiver temperature;8:16:::°C:s:-60:200::Infotainment: amplifier temperature;24:8:::°C:s:-60:126::Infotainment: gyro sensor temperature;32:8:::°C:s:-60:126::Infotainment: processor temperature;40:8:::°C:s:-60:126::Infotainment: hard disk temperature;48:8:::°C:s:-60:126::Infotainment: disc drive temperature
22D032;0:8::::::50::Navigation: position accuracy (PDOP, lower is better);8:8::::::50::Navigation: horizontal accuracy (HDOP);16:8::::::50::Navigation: vertical accuracy (VDOP)
22D034;0:8::::::64::Navigation: satellites in view;8:8::::::64::Navigation: satellites received
22D038;0:8:::::::0=no GPS|1=communication error|2=receiver error|3=no almanac|4=searching|5=1 satellite|6=2 satellites|7=3 satellites|8=4 satellites|9=5 satellites|10=6 satellites|11=2D fix|12=3D fix:Navigation: GPS status
22D03A;0:8:::::::0=OK|1=faulty:Navigation: gyro sensor;8:16:::mV:::::Navigation: gyro sensor voltage
22D03D;0:8:::::::0=calibrated|1=not calibrated:Navigation: calibration
22D0A3;0:8:::::::0=off|1=on:Infotainment: Wi-Fi
22D0C1;0:32:::::::::Infotainment: music files stored
22D0D1;0:32:::::::::Infotainment: discs inserted so far;160:32:::::::::Infotainment: playback errors
22D007;0:8:::%:::100::Infotainment: free hard disk space;8:32:::MB:::::Infotainment: free hard disk space
22D00A;64:8:::%:::100::Infotainment: free storage;136:8:::%:::100::Infotainment: free working memory
22D092;0:8:::s:::254::Infotainment: time since start
22D5CB;0:16:::lx:s:0:::Display: ambient light sensor
22D5CC;0:8:::°C:s:-60:126::Display: backlight temperature
22D5CD;0:8:::%:s:0:100::Display: requested brightness
22D5CE;0:8:::%:s:0:100::Display: brightness
22D5D0;0:8:::::::0=OK|1=picture not activated|2=display not ready|3=no communication with the display|4=picture data invalid:Display: connection""",
        "FORD" to """=736/73E///
22B112;0:8:::?:::::Rear left distance
22B113;0:8:::?:::::Rear right distance
22B114;0:8:::?:::::Rear left inner distance
22B115;0:8:::?:::::Rear right inner distance
22B116;0:8:::?:::::Front left distance
22B117;0:8:::?:::::Front right distance
22B118;0:8:::?:::::Front left inner distance
22B119;0:8:::?:::::Front right inner distance
=7E0/7E8///
220202;0:8::::::::Number of DTCs
220396;0:16:::km:::::Distance to next maintenance
2203DB;0:16:0.0048828::V:::::Diesel particulate filter differential pressure sensor voltage
2203F2;0:8:0.1::l:::::Oil volume
2203F6;0:8:5::°C:::::Exhaust gas temperature sensor 3
22050F;0:8:0.3921569::%:::::Variable geometry turbocharger open
2205D0;0:8::::::::Diesel exhaust fluid pump command
220915;0:16:0.001::V:::::Accelerator pedal position sensor 2 voltage
220917;0:16:0.001::V:::::Throttle position 1 voltage
22096E;0:16:0.25::rpm:::::Idle speed
221E00;0:16:0.1::Nm:s::::Calculated engine torque""")

    fun parts(family: String): List<String> = listOfNotNull(data[family])
}
