package fi.vladi.valvontapoytakirja

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProPrivatePlayAndroidTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun privateTestSwitchWorksFromAppSettingsWithoutSignInOrPlayCheckout() {
        assumeTrue(BuildConfig.PRO_DEVELOPER_TEST)
        assertFalse(BuildConfig.PREMIUM_CHECKOUT_ENABLED)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val lang = context.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val guide = context.getSharedPreferences("tarkastus_guide_reminder", Context.MODE_PRIVATE)
        val priorLocale = lang.getString("ui_language", null)
        val priorGuide = guide.all["dont_show_again"] as? Boolean
        AppLanguage.save(context, "en")
        guide.edit().putBoolean("dont_show_again", true).commit()
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                compose.waitUntil(20_000L) { compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty() }
                compose.onNodeWithTag("suite-pro-brand").assertContentDescriptionEquals("Tarkastus Pro").assertIsDisplayed()
                compose.onNodeWithTag("suite-management").performClick()
                compose.onNodeWithTag("suite-pro-brand").assertContentDescriptionEquals("Tarkastus Pro").assertIsDisplayed()
                compose.onNodeWithText("Sign in / Register").assertDoesNotExist()
                compose.onNodeWithText("Premium").performScrollTo().performClick()
                compose.onNodeWithTag("pro-premium-title").assertTextEquals("Premium").assertIsDisplayed()
                compose.onNodeWithText("DEVELOPER · TEST").assertExists()
                compose.onNodeWithText("Free").performScrollTo().performClick()
                compose.onNodeWithText("Free ✓").assertExists()
                scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
                compose.onNodeWithText("Google Drive").performScrollTo().performClick()
                compose.onNodeWithTag("pro-premium-title").assertIsDisplayed()
                compose.onNode(hasText(personalBackupTitle("en"), substring = true) and hasClickAction()).assertDoesNotExist()
                compose.onNodeWithText("Settings → Google Drive → Personal backups", substring = true).assertExists()
                compose.onNodeWithText(localBackupLabels("en")[1]).assertDoesNotExist()
                compose.onNode(hasText("Premium", substring = false) and hasClickAction()).performScrollTo().performClick()
                compose.onNodeWithText("Premium ✓").assertExists()
                compose.onNodeWithText("Subscribe").assertDoesNotExist()
                scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
                compose.onNodeWithText(personalBackupTitle("en"), substring = true).assertDoesNotExist()
                val drive = compose.onNodeWithText("Google Drive")
                drive.performScrollTo().performClick()
                compose.onNodeWithText(personalBackupTitle("en")).assertExists()
                compose.onNodeWithText(localBackupLabels("en")[0]).performScrollTo().performClick()
                compose.onNodeWithText(localBackupLabels("en")[1]).assertIsDisplayed()
                compose.onNodeWithText(localBackupLabels("en")[2]).assertIsDisplayed()
                scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
                compose.onNodeWithText("Google Drive").assertExists()
            }
        } finally {
            PremiumAccess.setDeveloperFree(false)
            if (priorLocale == null) lang.edit().remove("ui_language").commit()
            else lang.edit().putString("ui_language", priorLocale).commit()
            if (priorGuide == null) guide.edit().remove("dont_show_again").commit()
            else guide.edit().putBoolean("dont_show_again", priorGuide).commit()
        }
    }
}
