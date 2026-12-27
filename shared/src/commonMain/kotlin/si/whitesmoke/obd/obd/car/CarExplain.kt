package si.whitesmoke.obd.obd.car

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.pid.PidKeys

/**
 * Poljudna razlaga podatkov krmilnikov (FS-KRM-09): kaj podatek pomeni in čemu služi. Brez mej – te so za vsak avto
 * drugačne in jih proizvajalci ne objavijo; kjer obstaja enak podatek po standardu OBD, velja njegova razlaga ([twin]).
 */
object CarExplain {
    /** isti podatek v standardnem delu OBD */
    fun twin(i: CarItem): Int? = when (i) {
        CarItem.OIL_T, CarItem.OIL_SUMP -> 0x5C
        CarItem.OUT_T -> 0x46
        CarItem.IGN -> 0x0E
        CarItem.STFT -> 0x06
        CarItem.LTFT -> 0x07
        CarItem.MAFQ -> 0x10
        CarItem.INMAN_T -> 0x0F
        CarItem.FUEL_RATE -> 0x5E
        CarItem.AUX_V, CarItem.CMV -> PidKeys.ADAPTER_VOLTAGE
        else -> null
    }

    fun of(i: CarItem): L = when {
        i.odometer -> L("Prevoženi kilometri, kot jih ima shranjene ta krmilnik. Če se krmilniki med seboj močno razlikujejo, je bil kateri zamenjan ali spremenjen.",
            "Distance stored in this control unit. If units differ a lot, one of them was replaced or altered.")
        i in CarItem.PRESSURES || i == CarItem.TP_SPARE -> L("Tlak v pnevmatiki, izmerjen s tipalom v kolesu. Primerjajte ga s predpisanim na nalepki v vratih; prenizek pomeni slabše zaviranje, večjo obrabo in porabo.",
            "Tyre pressure measured by the sensor in the wheel. Compare it with the figure on the door sticker; too low means worse braking, more wear and higher consumption.")
        i in CarItem.TYRE_TEMPS -> L("Temperatura zraka v pnevmatiki. Ena občutno toplejša od ostalih lahko pomeni prenizek tlak ali zavoro, ki drsa.",
            "Air temperature inside the tyre. One that is clearly warmer than the others can mean low pressure or a dragging brake.")
        i.name.startsWith("TPS_") -> L("Tlak, ki ga avto pričakuje v tem kolesu.", "The pressure the car expects in this wheel.")
        i.name.startsWith("MIS_") -> L("Kolikokrat se mešanica v valju ni vžgala. Če število raste samo pri enem valju, je vzrok navadno njegova svečka, tuljava ali šoba.",
            "How often the mixture did not ignite. If only one cylinder counts up, its spark plug, coil or injector is the usual cause.")
        i.name.startsWith("INJ_") && i != CarItem.INJ_MS || i.name.startsWith("INF_") -> L("Koliko krmilnik popravlja količino goriva tega valja, da motor teče enakomerno. Pomembna je primerjava med valji: šoba, ki izstopa, je sumljiva.",
            "How much the control unit corrects this cylinder’s fuel so the engine runs evenly. Compare the cylinders: an injector that stands out is suspicious.")
        i.name.startsWith("CMP_") -> L("Vrtljaji zaganjača ob stiskanju tega valja. Valj, pri katerem se motor vrti hitreje kot pri ostalih, ima lahko slabšo kompresijo.",
            "Cranking speed while this cylinder compresses. A cylinder that turns faster than the others may have lower compression.")
        i.name.startsWith("KNK_") || i.name.startsWith("KNOCK") || i.name.startsWith("IGC_") || i == CarItem.OCTANE -> L("Krmilnik premakne vžig, ko zazna klenkanje (nepravilno zgorevanje). Vzrok so lahko gorivo z nižjim oktanskim številom, vročina ali obloge.",
            "The control unit shifts the ignition when it hears knocking (uneven combustion). Lower-octane fuel, heat or deposits can cause it.")
        i.name.startsWith("TRIM_") -> L("Koliko goriva krmilnik dodaja (+) ali odvzema (−) pri tej obremenitvi. Velik popravek lahko pomeni vdor zraka, umazan merilnik zraka ali težavo z gorivom.",
            "How much fuel the control unit adds (+) or removes (−) at this load. A large correction can mean an air leak, a dirty air-flow meter or a fuel problem.")
        i.name.startsWith("VVT_") || i.name.startsWith("CAM_") -> L("Lega odmične gredi, ki odpira ventile. Dejanska mora slediti zahtevani; če zaostaja, so vzrok lahko olje, ventil za nastavljanje ali veriga.",
            "Position of the camshaft that opens the valves. The actual value should follow the target; if it lags, oil, the control valve or the chain may be the cause.")
        i == CarItem.DPF_SOOT || i == CarItem.DPF_G -> L("Koliko saj je v filtru. Avto ga med daljšo vožnjo sam očisti; če številka po njej ne pade, čiščenje ne uspe.",
            "How much soot is in the filter. The car cleans it on longer drives; if the figure does not drop afterwards, cleaning fails.")
        i == CarItem.DPF_ASH -> L("Pepel, ki ostane za vedno: čiščenje med vožnjo ga ne odstrani. Ko ga je preveč, je potrebno čiščenje na servisu ali nov filter.",
            "Ash that stays for good: cleaning while driving does not remove it. When there is too much, the filter needs workshop cleaning or replacement.")
        i == CarItem.OIL_LIFE -> L("Koliko dobe olja je po izračunu avta še ostalo. Upošteva način vožnje, ne kakovosti olja.",
            "How much oil life is left as calculated by the car. It considers how you drive, not the oil’s quality.")
        i == CarItem.GEAR -> L("Prestava, v kateri je menjalnik po podatku njegovega krmilnika.", "The gear the gearbox is in, as reported by its control unit.")
        i == CarItem.SLIP -> L("Razlika med vrtljaji motorja in menjalnika. Pri enakomerni vožnji je majhna; če ostaja velika, lahko drsi sklopka pretvornika.",
            "Difference between engine and gearbox speed. It is small when cruising; if it stays large, the converter clutch may be slipping.")
        i in CarItem.WHEELS -> L("Hitrost posameznega kolesa za ABS in ESP. Pri vožnji naravnost morajo biti vsa štiri skoraj enaka.",
            "Speed of this wheel for ABS and stability control. Driving straight, all four should be almost equal.")
        else -> of(i.group)
    }

    fun of(g: CarGroup): L = when (g) {
        CarGroup.MILEAGE -> L("Števci, ki jih vodi avto: razdalje, čas in dogodki od določenega trenutka.", "Counters kept by the car: distances, time and events since a certain moment.")
        CarGroup.TYRES -> L("Podatek sistema za nadzor tlaka v pnevmatikah.", "Data from the tyre pressure monitoring system.")
        CarGroup.AUX -> L("Podatek o akumulatorju 12 V ali alternatorju. Pomaga ugotoviti, ali se akumulator dobro polni in kako se stara.", "Data about the 12 V battery or alternator. It helps you see how well the battery charges and how it ages.")
        CarGroup.OIL -> L("Podatek o motornem olju ali servisu, kot ga vodi avto.", "Data about engine oil or service as kept by the car.")
        CarGroup.DPF -> L("Podatek o filtru, ki lovi saje dizelskega ali bencinskega motorja. Pokaže, ali se filter redno čisti.", "Data about the filter that catches soot. It shows whether the filter is being cleaned regularly.")
        CarGroup.ENGINE -> L("Podrobnost o delovanju motorja, ki je standardni OBD ne vsebuje. Kjer je ob vrednosti tudi »zahtevano«, ju primerjajte: velika razlika kaže na težavo.", "An engine detail that standard OBD does not include. Where there is also a “target”, compare the two: a large difference points to a problem.")
        CarGroup.INTAKE -> L("Pove, koliko zraka in s kakšnim tlakom pride v motor. Dejanska vrednost mora slediti zahtevani.", "Tells how much air reaches the engine and at what pressure. The actual value should follow the target.")
        CarGroup.EXHAUST -> L("Podatek iz izpuha: temperature in čiščenje izpušnih plinov.", "Data from the exhaust: temperatures and exhaust gas cleaning.")
        CarGroup.GEARBOX -> L("Podatek menjalnika ali sklopke. Previsoka temperatura in nenavadni skoki so znak, da je vredno preveriti olje v menjalniku.", "Gearbox or clutch data. High temperature or odd jumps are a sign to have the gearbox oil checked.")
        CarGroup.HYBRID -> L("Podatek pogonske baterije ali elektromotorja.", "Data about the drive battery or electric motor.")
        CarGroup.CHASSIS -> L("Podatek, ki ga uporabljata ABS in ESP: volan, zavore in gibanje avta.", "Data used by ABS and stability control: steering, brakes and the car’s motion.")
        CarGroup.CLIMATE -> L("Podatek klimatske naprave ali tipala temperature.", "Data from the climate control or a temperature sensor.")
        CarGroup.WHEELS -> L("Hitrost kolesa.", "Wheel speed.")
    }
}
