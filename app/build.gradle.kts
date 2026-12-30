import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Različica na enem mestu: ../version.properties (GR-ARH-08)
val ver = Properties().apply { rootProject.file("version.properties").inputStream().use { load(it) } }

// Podpis izdaje: podpis/keystore.properties (ni v gitu). Brez nje se zgradi samo razhroščevalni (debug) APK.
val podpis = Properties().apply {
    val f = rootProject.file("podpis/keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "si.whitesmoke.obd"
    compileSdk = 36

    defaultConfig {
        applicationId = "si.whitesmoke.obd" // se nikoli ne spremeni (GR-PWA-05)
        minSdk = 24
        targetSdk = 36
        versionCode = ver.getProperty("VERSION_CODE").toInt()
        versionName = ver.getProperty("VERSION_NAME")
        // demo vozilo: le razvojna gradnja ali merjenje porabe (-Pmerjenje); objavljena različica ga nima
        buildConfigField("boolean", "DEMO", (project.hasProperty("merjenje")).toString())
    }

    signingConfigs {
        if (podpis.getProperty("storeFile") != null) {
            create("izdaja") {
                storeFile = rootProject.file(podpis.getProperty("storeFile"))
                storePassword = podpis.getProperty("storePassword")
                keyAlias = podpis.getProperty("keyAlias")
                keyPassword = podpis.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfigs.findByName("izdaja")?.let { signingConfig = it }
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            buildConfigField("boolean", "DEMO", "true")
        }
        // Objavljena različica na GitHubu: enako ime paketa in podpis kot debug (posodobitve delujejo), a brez možnosti
        // razhroščevanja, demo načina in razvojnih orodij (MASVS-RESILIENCE, VARNOST §7).
        create("objava") {
            initWith(getByName("debug"))
            isDebuggable = false
            // brez neuporabljene kode knjižnic in virov: manjši prenos, hitrejši zagon, manj pomnilnika (CS §7)
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("boolean", "DEMO", project.hasProperty("merjenje").toString())
            matchingFallbacks += "release"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions { unitTests.isReturnDefaultValues = true }
    packaging { resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "DebugProbesKt.bin", "kotlin-tooling-metadata.json", "META-INF/*.version") }
    // knjižnice prinesejo prevode v ~80 jezikih, aplikacija jih ima 8
    androidResources { localeFilters += listOf("en", "de", "fr", "es", "it", "pt", "pl", "sl") }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.10.01")
    implementation(project(":shared"))
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
    // prava izvedba org.json za preizkuse razčlenjevanja (v Androidu je vgrajena; licenca: javna last)
    testImplementation("org.json:json:20250517")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
}
