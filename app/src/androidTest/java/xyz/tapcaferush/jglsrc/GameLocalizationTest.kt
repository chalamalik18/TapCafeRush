package xyz.tapcaferush.jglsrc

import android.app.LocaleConfig
import android.content.res.Configuration
import android.os.LocaleList
import androidx.test.filters.SdkSuppress
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameLocalizationTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun localizedContext(tags: String) = context.createConfigurationContext(
        Configuration(context.resources.configuration).apply {
            setLocales(LocaleList.forLanguageTags(tags))
        }
    )

    @Test
    fun menuAndLevelsFollowThePreferredLanguageAcrossRegions() {
        for ((tags, expected) in mapOf(
            "ru-KZ,pl-PL,en-US" to ("Выбрать уровень и играть" to "Утренняя разминка"),
            "pl-GB,en-US,ru-RU" to ("Wybierz poziom i zagraj" to "Poranna rozgrzewka"),
            "en-PL,ru-RU,pl-PL" to ("Choose level & play" to "Morning warm-up")
        )) {
            val localized = localizedContext(tags)
            assertEquals(tags, expected.first, localized.getString(R.string.choose_level_play))
            assertEquals(tags, expected.second, localized.getString(R.string.level_1_title))
        }
    }

    private val supported = "ar ca zh-Hans zh-Hant hr cs da nl en-AU en-CA en-GB en-US fi fr-FR fr-CA de el he hi hu id it ja ko ms nb pl pt-BR pt-PT ro ru sk es-MX es-ES sv th tr uk vi".split(" ")
    private val gameStrings = R.string::class.java.fields
        .filter { it.type == Int::class.javaPrimitiveType && it.name != "app_name" }
        .associate { it.getInt(null) to it.name }

    @Test
    @SdkSuppress(minSdkVersion = 33)
    fun systemPickerOffersExactlyTheSupportedLocales() {
        val locales = requireNotNull(LocaleConfig(context).supportedLocales)
        assertEquals(39, locales.size())
        assertEquals(supported.toSet(), locales.toLanguageTags().split(",").toSet())
    }

    @Test
    fun unsupportedLanguageFallsBackToEnglishOrTheNextSupportedLanguage() {
        val english = localizedContext("en-US")
        val fallback = localizedContext("zu-ZA")
        assertTrue(gameStrings.keys.containsAll(listOf(R.string.play, R.string.stake, R.string.rewards)))
        for ((id, key) in gameStrings) assertEquals(key, english.getString(id), fallback.getString(id))
        assertEquals("Выбрать уровень и играть", localizedContext("zu-ZA,ru-RU").getString(R.string.choose_level_play))
    }

    @Test
    fun launcherFollowsTheConfiguredMode() {
        val cases = if (BuildConfig.REGION_LAUNCHER) {
            mapOf("en-DE" to "DE", "en-CA" to "EN", "en-ES" to "ES", "en-MX" to "ES",
                "en-RU" to "RU", "en-PL" to "PL", "fr-CA" to "EN", "ca-ES" to "ES",
                "ru-KZ" to "", "en-NZ" to "", "en-ZA" to "", "ka-DE" to "", "ka-RU" to "",
                "pt-AO" to "", "pt-MZ" to "", "es-AR" to "", "es-CL" to "")
        } else {
            supported.associateWith { tag ->
                when (val language = tag.substringBefore("-")) {
                    "nb" -> "NO"
                    else -> language.uppercase(java.util.Locale.ROOT)
                }
            } + mapOf("ka-DE" to "", "ka-RU" to "")
        }
        for ((tag, prefix) in cases) {
            val label = listOf(prefix, "Tap Cafe Rush").filter(String::isNotEmpty).joinToString(" ")
            assertEquals(tag, label, localizedContext(tag).getString(R.string.app_name))
        }
    }

    @Test
    fun regionalVariantsShareTheFullGameTranslation() {
        val families = listOf(
            listOf("en-US", "en-AU", "en-CA", "en-GB"),
            listOf("es-ES", "es-MX"),
            listOf("fr-FR", "fr-CA"),
            listOf("pt-BR", "pt-PT")
        )
        for (family in families) {
            val base = localizedContext(family.first())
            for (tag in family.drop(1)) {
                val regional = localizedContext(tag)
                for ((id, key) in gameStrings) assertEquals("$tag/$key", base.getString(id), regional.getString(id))
            }
        }
    }

    @Test
    fun chineseUsesTheRequestedWritingSystem() {
        assertEquals("早午餐热潮", localizedContext("zh-Hans").getString(R.string.level_2_title))
        assertEquals("早午餐熱潮", localizedContext("zh-Hant").getString(R.string.level_2_title))
    }

    @Test
    fun translatedLabelsKeepTheirDynamicValuesInEveryPackagedLocale() {
        val english = localizedContext("en-US")
        val placeholder = Regex("%([0-9]+)\\$([ds])")
        for (tag in supported) {
            val localized = localizedContext(tag)
            for ((id, key) in gameStrings) {
                val expected = placeholder.findAll(english.getString(id)).map { it.value }.sorted().toList()
                val template = localized.getString(id)
                assertEquals("$tag/$key", expected, placeholder.findAll(template).map { it.value }.sorted().toList())
                val args = expected.distinct().map { if (it.endsWith("d")) 7 else "☕" }.toTypedArray()
                assertTrue("$tag/$key", localized.getString(id, *args).isNotBlank())
            }
        }
    }
}
