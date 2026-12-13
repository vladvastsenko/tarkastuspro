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
        val deleteWarnings = mutableSetOf<String>()
        val waterproofingTitles = mutableSetOf<String>()
        AppLanguage.supported.forEach { locale ->
            val cfg = Configuration(context.resources.configuration).apply {
                setLocale(java.util.Locale.forLanguageTag(locale))
            }
            val localized = context.createConfigurationContext(cfg)
            val waterproofingTitle = localized.getString(R.string.report_valvonta)
            assertTrue("Waterproofing title not localized in $locale", waterproofingTitles.add(waterproofingTitle))
            assertEquals(locale, waterproofingTitle, localized.getString(R.string.loc2_pdf_title_valvonta))
            if (locale == "ru") assertEquals("Контроль гидроизоляции", waterproofingTitle)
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
            val deleteWarning = localized.getString(fi.vladi.tarkastuspoytakirja.R.string.report_delete_confirmation)
            assertTrue(locale, deleteWarning.isNotBlank())
            assertTrue("Missing independent delete confirmation for $locale", deleteWarnings.add(deleteWarning))
        }
    }

    @Test
    @androidx.test.filters.SdkSuppress(minSdkVersion = 35)
    fun waterproofingPdfUsesTheDocumentLanguageNotTheInterfaceLanguage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val english = context.createConfigurationContext(Configuration(context.resources.configuration).apply {
            setLocale(java.util.Locale.ENGLISH)
        })
        val file = fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator.generate(english,
            fi.vladi.valvontapoytakirja.model.InspectionReport(pdfLanguage = "ru"),
            fi.vladi.valvontapoytakirja.model.AppSettings(), preview = true)
        try {
            val descriptor = android.os.ParcelFileDescriptor.open(file, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
            android.graphics.pdf.PdfRenderer(descriptor).use { renderer ->
                renderer.openPage(0).use { page ->
                    val text = page.textContents.joinToString(" ") { it.text }
                    assertTrue(text, text.contains("Контроль гидроизоляции"))
                    assertFalse(text, text.contains("Waterproofing inspection"))
                }
            }
        } finally {
            file.delete()
        }
    }

    @Test fun deletingStoredWaterproofingAndFreeformReportsRequiresExplicitConfirmation() {
        assumeTrue(BuildConfig.OFFLINE_PREVIEW)
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val language = context.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val guide = context.getSharedPreferences("tarkastus_guide_reminder", Context.MODE_PRIVATE)
        val previousLanguage = language.getString("ui_language", null)
        val previousOptOut = guide.all["dont_show_again"] as? Boolean
        val waterproofingRepository = fi.vladi.valvontapoytakirja.data.ReportRepository(context)
        val freeformRepository = fi.vladi.tarkastuspoytakirja.data.ReportRepository(context)
        val waterproofing = listOf(
            fi.vladi.valvontapoytakirja.model.InspectionReport(siteAddress = "Delete waterproofing fixture"),
            fi.vladi.valvontapoytakirja.model.InspectionReport(siteAddress = "Keep waterproofing fixture")
        )
        val freeform = listOf(
            fi.vladi.tarkastuspoytakirja.model.InspectionReport(reportType = "freeform", siteAddress = "Delete freeform fixture"),
            fi.vladi.tarkastuspoytakirja.model.InspectionReport(reportType = "freeform", siteAddress = "Keep freeform fixture")
        )
        val materials = listOf(
            java.io.File(context.filesDir, "reports/${waterproofing.first().id}/photo-fixture"),
            java.io.File(context.filesDir, "tarkastus_reports/${freeform.first().id}/photo-fixture")
        )
        try {
            AppLanguage.save(context, "en")
            check(guide.edit().putBoolean("dont_show_again", true).commit())
            waterproofing.forEach(waterproofingRepository::save)
            freeform.forEach(freeformRepository::save)
            materials.forEach { it.parentFile?.mkdirs(); it.writeText("test attachment") }

            fun exercise(
                screen: String,
                target: String,
                neighbor: String,
                attachment: java.io.File,
                ids: () -> List<String>
            ) {
                ActivityScenario.launch(MainActivity::class.java).use {
                    compose.waitUntil(20_000) {
                        compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty()
                    }
                    compose.onNodeWithText(screen).performScrollTo().assertHasClickAction().performClick()
                    val deleteTag = "report-delete-$target"
                    compose.waitUntil(15_000) {
                        compose.onAllNodesWithTag(deleteTag).fetchSemanticsNodes().isNotEmpty()
                    }
                    val delete = compose.onNodeWithTag(deleteTag)
                    val confirm = compose.onNodeWithTag("report-delete-confirm")
                    val cancel = compose.onNodeWithTag("report-delete-cancel")
                    fun assertTargetKept() {
                        assertTrue(target in ids())
                        assertTrue(neighbor in ids())
                        assertTrue(attachment.isFile)
                    }
                    delete.performScrollTo().assertIsDisplayed().performClick()
                    confirm.assertIsDisplayed()
                    assertTargetKept()
                    cancel.performClick()
                    confirm.assertDoesNotExist()
                    assertTargetKept()

                    delete.performScrollTo().performClick()
                    confirm.assertIsDisplayed()
                    ParcelFileDescriptor.AutoCloseInputStream(
                        instrumentation.uiAutomation.executeShellCommand("input keyevent KEYCODE_BACK")
                    ).use { it.readBytes() }
                    compose.waitUntil(5_000) {
                        compose.onAllNodesWithTag("report-delete-confirm").fetchSemanticsNodes().isEmpty()
                    }
                    assertTargetKept()

                    delete.performScrollTo().performClick()
                    confirm.performClick()
                    compose.waitUntil(10_000) {
                        target !in ids() && compose.onAllNodesWithTag(deleteTag).fetchSemanticsNodes().isEmpty()
                    }
                    assertTrue(neighbor in ids())
                    assertFalse(attachment.exists())
                }
            }

            val localized = context.createConfigurationContext(Configuration(context.resources.configuration).apply {
                setLocale(java.util.Locale.ENGLISH)
            })
            exercise(localized.getString(R.string.report_valvonta), waterproofing[0].id, waterproofing[1].id, materials[0]) {
                waterproofingRepository.listReports().map { it.id }
            }
            exercise(fi.vladi.tarkastuspoytakirja.model.ReportTypes.title("freeform", "en"), freeform[0].id, freeform[1].id, materials[1]) {
                freeformRepository.listReports().map { it.id }
            }
        } finally {
            waterproofing.forEach { waterproofingRepository.deleteReport(it.id) }
            freeform.forEach { freeformRepository.deleteReport(it.id) }
            language.edit().apply {
                if (previousLanguage == null) remove("ui_language") else putString("ui_language", previousLanguage)
            }.commit()
            guide.edit().apply {
                if (previousOptOut == null) remove("dont_show_again") else putBoolean("dont_show_again", previousOptOut)
            }.commit()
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
            if (name in setOf("home", "settings", "editor")) {
                val pixels = instrumentation.uiAutomation.executeShellCommand("cat $path")
                val image = requireNotNull(ParcelFileDescriptor.AutoCloseInputStream(pixels).use { BitmapFactory.decodeStream(it) })
                try {
                    var warm = 0
                    var white = 0
                    for (y in image.height / 8 until image.height * 7 / 8 step 8) {
                        for (x in image.width / 32 until image.width * 31 / 32 step 8) {
                            when (image.getPixel(x, y)) {
                                0xFFFFF6EC.toInt() -> warm++
                                android.graphics.Color.WHITE -> white++
                            }
                        }
                    }
                    assertTrue("The $name page must display the warm Pro canvas", warm >= 20)
                    if (name == "home") assertTrue("Home cards must remain white", white >= 20)
                } finally {
                    image.recycle()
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
                    compose.onNodeWithTag("suite-pro-brand").assertContentDescriptionEquals("Tarkastus Pro").assertIsDisplayed()
                    compose.onNodeWithText("Tarkastus Pro").assertDoesNotExist()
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
                compose.onNodeWithText(personalBackupTitle("ru"), substring = true).assertDoesNotExist()
                compose.onNodeWithText("Google Drive").performScrollTo().assertHasClickAction().performClick()
                compose.onNodeWithTag("pro-premium-title").assertTextEquals("Premium").assertIsDisplayed()
                compose.onNodeWithText(localBackupLabels("ru")[1]).assertDoesNotExist()
                compose.onNodeWithText(localBackupLabels("ru")[2]).assertDoesNotExist()
                compose.onNodeWithText("Google Drive").assertDoesNotExist()
                scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
                compose.onNodeWithText(settings).assertExists()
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
