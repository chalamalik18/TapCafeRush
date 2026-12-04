package xyz.tapcaferush.jglsrc

import android.app.LocaleManager
import android.os.LocaleList
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import xyz.tapcaferush.jglsrc.data.PreferencesRepository
import xyz.tapcaferush.jglsrc.entry.LaunchPreferences

@RunWith(AndroidJUnit4::class)
class GameEntryTest {
    @get:Rule val screen = createAndroidComposeRule<MainActivity>()

    @Test fun localizedLabelsOpenSettingsStatisticsAndAPlayingLevel() {
        val activity = screen.activity
        val back = activity.getString(R.string.back)
        screen.onNodeWithContentDescription(activity.getString(R.string.settings)).performClick()
        screen.onNodeWithText(activity.getString(R.string.vibration)).assertIsDisplayed()
        screen.onNodeWithContentDescription(back).performClick()
        screen.onNodeWithText(activity.getString(R.string.per_level_statistics)).performScrollTo().performClick()
        screen.onNodeWithText(activity.getString(R.string.across_all_levels)).assertIsDisplayed()
        screen.onNodeWithContentDescription(back).performClick()
        screen.onNodeWithText(activity.getString(R.string.choose_level_play)).performScrollTo().performClick()
        screen.onNodeWithText(activity.getString(R.string.level_1_title)).assertIsDisplayed()
        screen.onAllNodesWithText(activity.getString(R.string.start_this_level)).onFirst().performScrollTo().performClick()
        screen.onNodeWithText(activity.getString(R.string.live_shift)).assertIsDisplayed()
        screen.onNodeWithText(activity.getString(R.string.coffee)).assertIsDisplayed()
    }

    @Test
    @SdkSuppress(minSdkVersion = 33)
    fun changingLanguageDuringPlayKeepsTheShiftOpen() {
        val activity = screen.activity
        val locales = activity.getSystemService(LocaleManager::class.java)
        val original = locales.applicationLocales
        screen.onNodeWithText(activity.getString(R.string.choose_level_play)).performScrollTo().performClick()
        screen.onAllNodesWithText(activity.getString(R.string.start_this_level)).onFirst().performScrollTo().performClick()
        screen.onNodeWithText(activity.getString(R.string.live_shift)).assertIsDisplayed()

        val game = PreferencesRepository(activity.applicationContext)
        val before = runBlocking { game.allLevelsStats.first() }
        val switchToPolish = activity.resources.configuration.locales[0].language == "ru"
        val target = if (switchToPolish) "pl-PL" else "ru-RU"
        val expected = if (switchToPolish) "Zmiana w toku" else "Смена идёт"
        try {
            locales.applicationLocales = LocaleList.forLanguageTags(target)
            screen.waitUntil(10_000) {
                screen.onAllNodesWithText(expected).fetchSemanticsNodes().isNotEmpty()
            }
            screen.onNodeWithText(expected).assertIsDisplayed()
            assertSame(activity, screen.activity)
            assertEquals(before, runBlocking { game.allLevelsStats.first() })
        } finally {
            locales.applicationLocales = original
        }
    }

    @Test fun gameProgressSurvivesChangingTheEntryDecisionAndReopeningGame() {
        val context = screen.activity.applicationContext
        val game = PreferencesRepository(context)
        val entry = LaunchPreferences(context)
        val progress = runBlocking {
            game.recordLevelSession(1, 40, 2, 2, 10, 2, 0, 0)
            game.allLevelsStats.first().also {
                entry.save("browser", "https://example.test")
                entry.save("", "")
            }
        }
        screen.activityRule.scenario.recreate()
        screen.onNodeWithText(context.getString(R.string.choose_level_play)).assertIsDisplayed()
        assertEquals(progress, runBlocking { PreferencesRepository(context).allLevelsStats.first() })
    }
}
