package fi.vladi.valvontapoytakirja

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProBrandingAndroidTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun launcherResolvesAdaptivelyAndFirstStartCanStillChooseLanguage() {
        assumeTrue(BuildConfig.OFFLINE_PREVIEW)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertTrue(context.packageManager.getApplicationIcon(context.applicationInfo) is AdaptiveIconDrawable)
        assertTrue(context.getDrawable(R.mipmap.ic_launcher_round) is AdaptiveIconDrawable)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, R.drawable.pro_welcome_artwork, bounds)
        assertEquals(941, bounds.outWidth)
        assertEquals(1672, bounds.outHeight)

        val prefs = context.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val previous = prefs.getString("ui_language", null)
        prefs.edit().remove("ui_language").commit()
        val defaultLabel = AppLanguage.flaggedLabel("en") + " ▾"
        val continueLabel = guideReminderTranslations.getValue("en").proceed
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(15_000) {
                    compose.onAllNodesWithText(defaultLabel).fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithText(defaultLabel).assertIsDisplayed()
                compose.onNodeWithText(continueLabel).assertIsDisplayed().performClick()
                compose.onNodeWithText(defaultLabel).assertDoesNotExist()
                assertEquals("en", AppLanguage.selected(context))
            }
        } finally {
            prefs.edit().apply {
                if (previous == null) remove("ui_language") else putString("ui_language", previous)
            }.commit()
        }
    }
}
