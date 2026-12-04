import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val launcherIdentityMode = providers.gradleProperty("launcherIdentityMode").get()
require(launcherIdentityMode in setOf("language", "region")) {
    "launcherIdentityMode must be language or region"
}

val localeConfigFile = layout.projectDirectory.file("app/main/res/xml/locales_config.xml")
val supportedLocales = DocumentBuilderFactory.newInstance().newDocumentBuilder()
    .parse(localeConfigFile.asFile).getElementsByTagName("locale").let { nodes ->
        (0 until nodes.length).map {
            Locale.forLanguageTag(nodes.item(it).attributes.getNamedItem("android:name").nodeValue)
        }
    }

val launcherCountries = mapOf(
    "SA" to "AR", "AD" to "CA", "CN" to "ZH", "TW" to "ZH", "HR" to "HR", "CZ" to "CS",
    "DK" to "DA", "NL" to "NL", "AU" to "EN", "CA" to "EN", "GB" to "EN", "US" to "EN",
    "FI" to "FI", "FR" to "FR", "DE" to "DE", "GR" to "EL", "IL" to "HE", "IN" to "HI",
    "HU" to "HU", "ID" to "ID", "IT" to "IT", "JP" to "JA", "KR" to "KO", "MY" to "MS",
    "NO" to "NO", "PL" to "PL", "BR" to "PT", "PT" to "PT", "RO" to "RO", "RU" to "RU",
    "SK" to "SK", "MX" to "ES", "ES" to "ES", "SE" to "SV", "TH" to "TH", "TR" to "TR",
    "UA" to "UK", "VN" to "VI"
)

fun androidLanguage(locale: Locale) = when (locale.language) {
    "he" -> "iw"
    "id" -> "in"
    else -> locale.language
}

val launcherLanguages = supportedLocales.map {
    listOf(androidLanguage(it), it.script).filter(String::isNotEmpty).joinToString("+")
}.distinct()

val neutralRegionQualifiers = listOf(
    "es+419", "pt+AO", "pt+CH", "pt+CV", "pt+GQ", "pt+GW", "pt+LU",
    "pt+MO", "pt+MZ", "pt+ST", "pt+TL"
)

abstract class GenerateRegionLauncherResources : DefaultTask() {
    @get:Input abstract val languages: ListProperty<String>
    @get:Input abstract val neutralQualifiers: ListProperty<String>
    @get:Input abstract val countries: MapProperty<String, String>
    @get:InputFile abstract val defaultAliases: RegularFileProperty
    @get:InputDirectory abstract val languageAliases: DirectoryProperty
    @get:OutputDirectory abstract val output: DirectoryProperty

    @TaskAction
    fun generate() {
        val directory = output.get().asFile
        directory.deleteRecursively()
        val base = defaultAliases.get().asFile.readText()
        val icons = listOf("RU", "PL").associateWith { country ->
            val qualifier = country.lowercase(Locale.ROOT)
            languageAliases.file("values-$qualifier/launcher.xml").get().asFile.readText()
        }
        fun write(qualifier: String, xml: String) {
            val file = directory.resolve("values-b+$qualifier/launcher.xml")
            file.parentFile.mkdirs()
            file.writeText(xml)
        }
        for (qualifier in neutralQualifiers.get()) write(qualifier, base)
        for (language in languages.get()) {
            write(language, base)
            for ((country, prefix) in countries.get()) {
                write("$language+$country", icons[country] ?: base.replace(">Tap Cafe Rush<", ">$prefix Tap Cafe Rush<"))
            }
        }
    }
}

android {
    namespace = "xyz.tapcaferush.jglsrc"
    compileSdk = 36

    if (launcherIdentityMode == "language") {
        sourceSets["main"].res.srcDir("src/launcherLanguage/res")
    }

    androidResources {
        localeFilters += supportedLocales.map { locale ->
            if (locale.script.isNotEmpty()) "b+${locale.toLanguageTag().replace('-', '+')}"
            else listOf(androidLanguage(locale), locale.country).filter(String::isNotEmpty).joinToString("-r")
        }
        localeFilters += supportedLocales.map(::androidLanguage).distinct()
        if (launcherIdentityMode == "region") {
            localeFilters += neutralRegionQualifiers.map { "b+$it" }
            for (language in launcherLanguages) {
                for (country in launcherCountries.keys) localeFilters += "b+$language+$country"
            }
        }
    }

    defaultConfig {
        buildConfigField("boolean", "REGION_LAUNCHER", (launcherIdentityMode == "region").toString())
        applicationId = "xyz.tapcaferush.jglsrc"
        minSdk = 30
        targetSdk = 36
        versionCode = 36
        versionName = "3.6"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
    bundle {
        language {
            enableSplit = false
        }
    }
}

if (launcherIdentityMode == "region") {
    androidComponents.onVariants { variant ->
        val name = "generate${variant.name.replaceFirstChar { it.uppercase() }}RegionLauncherResources"
        val resources = tasks.register<GenerateRegionLauncherResources>(name) {
            languages.set(launcherLanguages)
            countries.set(launcherCountries)
            neutralQualifiers.set(neutralRegionQualifiers)
            defaultAliases.set(layout.projectDirectory.file("src/main/res/values/launcher.xml"))
            languageAliases.set(layout.projectDirectory.dir("src/launcherLanguage/res"))
        }
        variant.sources.res?.addGeneratedSourceDirectory(resources, GenerateRegionLauncherResources::output)
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation(libs.datastore.preferences)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    debugImplementation(libs.compose.ui.tooling)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
