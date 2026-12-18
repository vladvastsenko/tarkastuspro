package fi.vladi.valvontapoytakirja

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import org.junit.Assert.*
import org.junit.Assume.assumeFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProTrialDriveFlowTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun activeTrialOpensDriveSettingsAndExpiresWithoutCheckout() {
        assumeFalse(BuildConfig.OFFLINE_PREVIEW || BuildConfig.PREMIUM_CHECKOUT_ENABLED || BuildConfig.PRO_DEVELOPER_TEST)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("pro_installation_trial", Context.MODE_PRIVATE)
        val lang = context.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val guide = context.getSharedPreferences("tarkastus_guide_reminder", Context.MODE_PRIVATE)
        val previousLang = lang.getString("ui_language", null)
        val previousGuide = guide.all["dont_show_again"] as? Boolean
        check(prefs.edit().clear().commit())
        AppLanguage.save(context, "en")
        check(guide.edit().putBoolean("dont_show_again", true).commit())
        try {
            compose.waitUntil(20_000) { proValidatedInternet(context) }
            val start = System.currentTimeMillis()
            if (!BuildConfig.PRO_TRIAL_QA) assertTrue(PremiumTrial(context).start())
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(20_000) { compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty() }
                compose.onNodeWithTag("suite-management").performClick()
                if (BuildConfig.PRO_TRIAL_QA) {
                    assertEquals("fi.vladi.tarkastuspro.trialqa", context.packageName)
                    assertEquals("TarkastusPro_TrialQA", fi.vladi.tarkastuspoytakirja.storage.SharedDocumentsArchive.rootFolder(context))
                    assertFalse(PremiumAccess.canUseDrive())
                    compose.onNodeWithText("Premium").performScrollTo().performClick()
                    compose.onNodeWithText("Start 7 free days").performScrollTo().performClick()
                    compose.onNodeWithText("Premium trial: 7 days left").assertExists()
                    it.onActivity { activity -> activity.onBackPressedDispatcher.onBackPressed() }
                }
                val stored = prefs.getLong("started", 0)
                assertTrue(stored >= start)
                assertTrue(PremiumAccess.canUseDrive())
                compose.onNodeWithText("Google Drive").performScrollTo().performClick()
                compose.onNodeWithText(localBackupLabels("en")[0]).performScrollTo().assertIsEnabled()
                // The shared-folder picker is present only on the online Drive screen.
                compose.onNodeWithText("Choose Google Drive folder").performScrollTo().assertIsEnabled()
                assertEquals(stored, prefs.getLong("started", 0))
            }
            val past = System.currentTimeMillis() - TRIAL_DURATION_MS - 1
            check(prefs.edit().putLong("started", past).putLong("checkpoint", past).commit())
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(20_000) { compose.onAllNodesWithText("Your 7-day trial has ended").fetchSemanticsNodes().isNotEmpty() }
                assertFalse(PremiumAccess.canUseDrive())
                assertFalse(PremiumTrial(context).start())
                compose.onNodeWithText("Continue free with ads").performClick()
                compose.onNodeWithTag("suite-management").assertExists()
            }
        } finally {
            prefs.edit().clear().commit()
            if (previousLang == null) lang.edit().remove("ui_language").commit()
            else lang.edit().putString("ui_language", previousLang).commit()
            if (previousGuide == null) guide.edit().remove("dont_show_again").commit()
            else guide.edit().putBoolean("dont_show_again", previousGuide).commit()
        }
    }
}
