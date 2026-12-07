// Skupna koda za Android in iPhone (Kotlin Multiplatform): ELM327, katalog senzorjev, napake, meritve,
// opozorila, simulator. Brez odvisnosti od Androida ali Jave – platformni deli so v androidMain / iosMain.
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

kotlin {
    androidTarget { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }
    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    // Xcode 16: CoreLocation se sklicuje na _LocationEssentials v mapi SubFrameworks, ki je povezovalnik Kotlina ne
    // išče sam – potrebno le za preizkusni program v simulatorju (ogrodje Shared je statično, poveže ga Xcode).
    if (System.getProperty("os.name").startsWith("Mac")) {
        iosSimulatorArm64().binaries.all {
            val sdk = providers.exec { commandLine("xcrun", "--sdk", "iphonesimulator", "--show-sdk-path") }
                .standardOutput.asText.get().trim()
            linkerOpts("-F$sdk/System/Library/SubFrameworks")
        }
        iosArm64().binaries.all {
            val sdk = providers.exec { commandLine("xcrun", "--sdk", "iphoneos", "--show-sdk-path") }
                .standardOutput.asText.get().trim()
            linkerOpts("-F$sdk/System/Library/SubFrameworks")
        }
    }
    compilerOptions { freeCompilerArgs.add("-Xexpect-actual-classes") }

    sourceSets {
        commonMain.dependencies {
            api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
            // vmesnik (Compose Multiplatform, Apache-2.0) – isti zasloni na Androidu in iPhonu
            api(compose.runtime)
            api(compose.foundation)
            api(compose.material3)
            api(compose.ui)
            api("org.jetbrains.compose.material:material-icons-core:1.7.3")
            api("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
        }
        androidMain.dependencies {
            implementation("androidx.activity:activity-compose:1.11.0")
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        androidUnitTest.dependencies {
            implementation("junit:junit:4.13.2")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
        }
    }
}

android {
    namespace = "si.whitesmoke.obd.shared"
    compileSdk = 36
    defaultConfig { minSdk = 24 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions { unitTests.isReturnDefaultValues = true }
}

// ------------------------------------------------------------------------------------------------ besedila vmesnika
// Edini vir besedil ostanejo app/src/main/res/values*/strings.xml (8 jezikov, preizkus parnosti I18nParityTest).
// Iz njih se ob gradnji ustvari Kotlin (R.string.* + tabele po jezikih), da skupni vmesnik deluje tudi na iPhonu
// in da jezik aplikacije ni odvisen od jezika telefona. Pravila razčlenjevanja so enaka kot pri Androidu (aapt).
val i18nOut = layout.buildDirectory.dir("generated/i18n/commonMain/kotlin")
val generateStrings by tasks.registering {
    val resDir = rootProject.file("app/src/main/res")
    inputs.files(fileTree(resDir) { include("values*/strings.xml") })
    outputs.dir(i18nOut)
    doLast {
        val langs = linkedMapOf("SL" to "values", "EN" to "values-en", "DE" to "values-de", "FR" to "values-fr",
            "ES" to "values-es", "IT" to "values-it", "PT" to "values-pt", "PL" to "values-pl")
        fun androidText(raw: String): String {
            // kot aapt: neobkrožen presledek se strne, narekovaji se odstranijo, \n \t \' \" \ \uXXXX
            val sb = StringBuilder(); var quoted = false; var i = 0; var lastSpace = false
            while (i < raw.length) {
                val c = raw[i]
                when {
                    c == '\\' && i + 1 < raw.length -> {
                        val n = raw[i + 1]; i++
                        when (n) {
                            'n' -> sb.append('\n')
                            't' -> sb.append('\t')
                            'u' -> { sb.append(raw.substring(i + 1, i + 5).toInt(16).toChar()); i += 4 }
                            else -> sb.append(n)
                        }
                        lastSpace = false
                    }
                    c == '"' -> quoted = !quoted
                    c.isWhitespace() && !quoted -> { if (!lastSpace) sb.append(' '); lastSpace = true }
                    else -> { sb.append(c); lastSpace = false }
                }
                i++
            }
            return sb.toString().trim(' ')
        }
        fun load(dir: String): Pair<Map<String, String>, Map<String, List<String>>> {
            val doc = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(resDir.resolve("$dir/strings.xml"))
            val strings = linkedMapOf<String, String>(); val arrays = linkedMapOf<String, List<String>>()
            val ss = doc.getElementsByTagName("string")
            for (k in 0 until ss.length) { val e = ss.item(k) as org.w3c.dom.Element; strings[e.getAttribute("name")] = androidText(e.textContent) }
            val aa = doc.getElementsByTagName("string-array")
            for (k in 0 until aa.length) {
                val e = aa.item(k) as org.w3c.dom.Element; val items = e.getElementsByTagName("item")
                arrays[e.getAttribute("name")] = (0 until items.length).map { androidText(items.item(it).textContent) }
            }
            return strings to arrays
        }
        val all = langs.mapValues { load(it.value) }
        val keys = all.getValue("SL").first.keys.toList()
        val arrayKeys = all.getValue("SL").second.keys.toList()
        fun lit(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\t", "\\t").replace("$", "\\$") + "\""
        val out = i18nOut.get().asFile.resolve("si/whitesmoke/obd/i18n").apply { deleteRecursively(); mkdirs() }
        out.resolve("R.kt").writeText(buildString {
            appendLine("// SAMODEJNO USTVARJENO iz app/src/main/res/values*/strings.xml – ne urejaj ročno.")
            appendLine("package si.whitesmoke.obd.i18n\n")
            appendLine("@Suppress(\"ClassName\", \"ObjectPropertyName\")\nobject R {")
            appendLine("    object string {"); keys.forEachIndexed { i, k -> appendLine("        const val $k = $i") }; appendLine("    }")
            appendLine("    object array {"); arrayKeys.forEachIndexed { i, k -> appendLine("        const val $k = $i") }; appendLine("    }")
            appendLine("}")
        })
        all.forEach { (lang, data) ->
            val (strings, arrays) = data
            out.resolve("Strings$lang.kt").writeText(buildString {
                appendLine("// SAMODEJNO USTVARJENO – ne urejaj ročno.")
                appendLine("package si.whitesmoke.obd.i18n\n")
                appendLine("internal object Strings$lang {")
                appendLine("    val strings: Array<String> = arrayOf(")
                keys.forEach { k -> appendLine("        " + lit(strings[k] ?: all.getValue("EN").first.getValue(k)) + ",") }
                appendLine("    )")
                appendLine("    val arrays: Array<Array<String>> = arrayOf(")
                arrayKeys.forEach { k -> appendLine("        arrayOf(" + (arrays[k] ?: emptyList()).joinToString(", ") { lit(it) } + "),") }
                appendLine("    )")
                appendLine("}")
            })
        }
    }
}
kotlin.sourceSets.commonMain { kotlin.srcDir(generateStrings.map { i18nOut.get() }) }
