package fi.vladi.valvontapoytakirja

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProLanguagePickerTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun changingSettingsLanguageUpdatesNativeAndTrialLabels() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val language = context.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val guide = context.getSharedPreferences("tarkastus_guide_reminder", Context.MODE_PRIVATE)
        val trial = context.getSharedPreferences("pro_installation_trial", Context.MODE_PRIVATE)
        val oldLanguage = language.getString("ui_language", null)
        val oldGuide = guide.all["dont_show_again"] as? Boolean
        val oldStart = trial.all["started"] as? Long
        val oldCheckpoint = trial.all["checkpoint"] as? Long
        val now = System.currentTimeMillis()
        check(language.edit().putString("ui_language", "ru").commit())
        check(guide.edit().putBoolean("dont_show_again", true).commit())
        check(trial.edit().putLong("started", now).putLong("checkpoint", now).commit())
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(20_000) {
                    compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithTag("suite-management").performClick()
                fun change(from: String, to: String, title: String, guideLabel: String, biometric: String, trialLabel: String) {
                    fun option(code: String) = hasText(AppLanguage.flaggedLabel(code), substring = true)
                    compose.onNode(option(from)).performScrollTo().performClick()
                    compose.onNode(option(to)).performClick()
                    compose.waitUntil(20_000) {
                        compose.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty()
                    }
                    compose.onNodeWithText(guideLabel).performScrollTo().assertExists()
                    compose.onNodeWithText(biometric).performScrollTo().assertExists()
                    compose.onNodeWithText(trialLabel).performScrollTo().assertExists()
                    compose.onNodeWithText(title).performScrollTo()
                }
                change("ru", "da", "Indstillinger og synkronisering", "Brugervejledning",
                    "Biometrisk lås", "Premium-prøveperiode: 7 dage tilbage")
                change("da", "en", "Settings and synchronization", "User guide",
                    "Biometric lock", "Premium trial: 7 days left")
                change("en", "ru", "Настройки и синхронизация", "Инструкция пользователя",
                    "Биометрическая защита", "Пробный Premium: осталось дней — 7")
            }
        } finally {
            check(language.edit().putString("ui_language", oldLanguage).commit())
            check(guide.edit().apply {
                if (oldGuide == null) remove("dont_show_again") else putBoolean("dont_show_again", oldGuide)
            }.commit())
            check(trial.edit().apply {
                if (oldStart == null) remove("started") else putLong("started", oldStart)
                if (oldCheckpoint == null) remove("checkpoint") else putLong("checkpoint", oldCheckpoint)
            }.commit())
        }
    }
}
