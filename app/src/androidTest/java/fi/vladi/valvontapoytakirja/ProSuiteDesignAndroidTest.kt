package fi.vladi.valvontapoytakirja

import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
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
class ProSuiteDesignAndroidTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun everyExistingLocaleKeepsTitlesForTheHomeMenu() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals(25, AppLanguage.supported.size)
        AppLanguage.supported.forEach { locale ->
            val cfg = Configuration(context.resources.configuration).apply {
                setLocale(java.util.Locale.forLanguageTag(locale))
            }
            val localized = context.createConfigurationContext(cfg)
            val titles = listOf(
                localized.getString(R.string.report_valvonta),
                fireText(locale, "title"),
                moistureLabels(locale).getValue("title"),
                fi.vladi.tarkastuspoytakirja.model.ReportTypes.title("freeform", locale),
                fi.vladi.tarkastuspoytakirja.reportCollectionLabels(locale).bundle,
                localized.getString(R.string.settings_sync),
            )
            assertTrue(locale, titles.all { it.isNotBlank() })
            assertEquals(locale, titles.size, titles.toSet().size)
        }
    }

    @Test fun homeSettingsAndWaterproofingKeepTheirRealNavigation() {
        assumeTrue(BuildConfig.OFFLINE_PREVIEW)
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val language = context.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val guide = context.getSharedPreferences("tarkastus_guide_reminder", Context.MODE_PRIVATE)
        val previousLanguage = language.getString("ui_language", null)
        val previousOptOut = guide.all["dont_show_again"] as? Boolean
        AppLanguage.save(context, "ru")
        check(guide.edit().putBoolean("dont_show_again", true).commit())
        fun screenshot(name: String, gestureBottomInset: Int = 0) {
            compose.waitForIdle()
            val path = "/data/local/tmp/suite-pro-$name.png"
            fun capture() {
                // AGP uninstalls the target package after tests; the shell file survives cleanup.
                val result = instrumentation.uiAutomation.executeShellCommand("screencap -p $path")
                ParcelFileDescriptor.AutoCloseInputStream(result).use { it.readBytes() }
            }
            if (gestureBottomInset == 0) {
                capture()
            } else {
                // Android's gesture-handle luma sampling updates asynchronously after the greeting.
                // Validate the actual captured frame, not just the requested window appearance.
                compose.waitUntil(5_000) {
                    capture()
                    val pixels = instrumentation.uiAutomation.executeShellCommand("cat $path")
                    val image = ParcelFileDescriptor.AutoCloseInputStream(pixels).use { BitmapFactory.decodeStream(it) }
                    if (image == null) false else try {
                        ((image.height - gestureBottomInset).coerceAtLeast(0) until image.height).any { row ->
                            val handle = image.getPixel(image.width / 2, row)
                            val backdrop = image.getPixel(image.width / 4, row)
                            ColorUtils.calculateLuminance(handle) < ColorUtils.calculateLuminance(backdrop) &&
                                ColorUtils.calculateContrast(handle, backdrop) >= 3.0
                        }
                    } finally {
                        image.recycle()
                    }
                }
            }
        }
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                var report = ""
                var settings = ""
                var newReport = ""
                var gestureBottomInset = 0
                fun home() = compose.waitUntil(20_000) {
                    compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty()
                }
                fun assertBrand() {
                    compose.onNodeWithTag("suite-pro-brand").assertTextEquals("Tarkastus Pro").assertIsDisplayed()
                    compose.onAllNodesWithText("Tarkastus Pro").assertCountEquals(1)
                }
                home()
                assertBrand()
                scenario.onActivity { activity ->
                    report = activity.getString(R.string.report_valvonta)
                    settings = activity.getString(R.string.settings_sync)
                    newReport = activity.getString(R.string.ui_new_report)
                    val insets = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                    assertTrue("Light Pro surfaces need dark status icons", insets.isAppearanceLightStatusBars)
                    assertTrue("Light Pro surfaces need dark navigation icons", insets.isAppearanceLightNavigationBars)
                    ViewCompat.getRootWindowInsets(activity.window.decorView)?.let { rootInsets ->
                        // On three-button navigation the tappable element occupies the bottom inset.
                        if (rootInsets.getInsets(WindowInsetsCompat.Type.tappableElement()).bottom == 0) {
                            gestureBottomInset = rootInsets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
                        }
                    }
                }
                compose.onNodeWithTag("suite-management").assertHasClickAction().assertIsDisplayed()
                val menu = compose.onNodeWithText(report).assertHasClickAction().performScrollTo().assertIsDisplayed()
                screenshot("home", gestureBottomInset)
                compose.onNodeWithTag("suite-management").performClick()
                compose.onNodeWithText(settings).assertIsDisplayed()
                assertBrand()
                compose.onNodeWithTag("suite-management").assertDoesNotExist()
                screenshot("settings")
                scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
                home()
                menu.performClick()
                compose.onNodeWithText(newReport).performScrollTo().assertHasClickAction().assertIsDisplayed().performClick()
                compose.onNodeWithText(newReport).assertDoesNotExist()
                assertBrand()
                screenshot("editor")
                scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
                compose.waitUntil(20_000) {
                    compose.onAllNodesWithText(newReport).fetchSemanticsNodes().isNotEmpty()
                }
                scenario.onActivity { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
                var landscape = false
                repeat(30) {
                    if (!landscape) {
                        scenario.onActivity { landscape = it.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE }
                        if (!landscape) Thread.sleep(100)
                    }
                }
                // The selected route may be reconstructed on rotation. Verify that the report is still reachable.
                if (compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty()) {
                    compose.onNodeWithText(report).performScrollTo().performClick()
                }
                compose.onNodeWithText(newReport).performScrollTo().assertIsDisplayed()
                if (landscape) screenshot("landscape")
            }
        } finally {
            language.edit().apply {
                if (previousLanguage == null) remove("ui_language") else putString("ui_language", previousLanguage)
            }.commit()
            guide.edit().apply {
                if (previousOptOut == null) remove("dont_show_again") else putBoolean("dont_show_again", previousOptOut)
            }.commit()
        }
    }
}
