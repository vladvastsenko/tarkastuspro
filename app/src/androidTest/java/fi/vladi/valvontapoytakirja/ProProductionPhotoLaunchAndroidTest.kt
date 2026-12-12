package fi.vladi.valvontapoytakirja

import android.content.Context
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.valvontapoytakirja.data.ReportRepository
import java.util.Locale
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Runs on the production FragmentActivity, not the ComponentActivity test host. The old
 * FragmentActivity intercepted modern ActivityResultRegistry codes before any picker opened.
 */
@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 33)
class ProProductionPhotoLaunchAndroidTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun galleryAndCameraOpenFromBlankReportInRealMainActivity() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val automation = instrumentation.uiAutomation
        val language = context.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val guide = context.getSharedPreferences("tarkastus_guide_reminder", Context.MODE_PRIVATE)
        val bio = context.getSharedPreferences("tarkastus_biometric", Context.MODE_PRIVATE)
        val oldLanguage = language.getString("ui_language", null)
        val oldGuide = guide.all["dont_show_again"] as? Boolean
        val oldBio = bio.all["device-local_enabled"] as? Boolean
        val repository = ReportRepository(context)
        val originalIds = repository.listReports().map { it.id }.toSet()

        fun waitForPackage(condition: (String) -> Boolean): Pair<String?, Set<String>> {
            val until = SystemClock.elapsedRealtime() + 15_000
            val visited = linkedSetOf<String>()
            while (SystemClock.elapsedRealtime() < until) {
                val name = automation.rootInActiveWindow?.packageName?.toString()
                if (name != null) {
                    visited += name
                    if (condition(name)) return name to visited
                }
                SystemClock.sleep(120)
            }
            return null to visited
        }

        fun cancelExternalActivity() {
            ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand("input keyevent KEYCODE_BACK")).use { it.readBytes() }
            val (resumed, visited) = waitForPackage { it == context.packageName }
            assertNotNull("Pro did not return after cancel: $visited", resumed)
        }

        AppLanguage.save(context, "en")
        guide.edit().putBoolean("dont_show_again", true).commit()
        bio.edit().putBoolean("device-local_enabled", false).commit()
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val labels = mutableListOf<String>()
                scenario.onActivity { activity ->
                    labels.add(activity.getString(R.string.report_valvonta))
                    labels.add(activity.getString(R.string.ui_new_report))
                    labels.add(activity.getString(R.string.ui_gallery))
                    labels.add(activity.getString(R.string.ui_camera))
                }
                val (report, create, gallery, camera) = labels
                compose.waitUntil(20_000) {
                    compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithText(report).performScrollTo().assertIsEnabled().performClick()
                compose.onNodeWithText(create).performScrollTo().assertIsEnabled().performClick()
                compose.onNodeWithText(gallery).performScrollTo().assertIsEnabled().performClick()
                val (picker, seenGallery) = waitForPackage {
                    it.contains("providers.media") || it.contains("photopicker") ||
                        it.endsWith(".documentsui") || it.endsWith(".photos")
                }
                assertNotNull("Real gallery did not open: $seenGallery", picker)
                cancelExternalActivity()
                compose.onNodeWithText(camera).performScrollTo().assertIsEnabled().performClick()
                val (cameraPackage, seenCamera) = waitForPackage {
                    it.lowercase(Locale.ROOT).contains("camera") || it.endsWith(".permissioncontroller")
                }
                assertNotNull("Real camera did not open: $seenCamera", cameraPackage)
                cancelExternalActivity()
                compose.onNodeWithText(gallery).assertExists()
                val fresh = repository.listReports().single { it.id !in originalIds }
                assertTrue(fresh.siteAddress.isBlank() && fresh.photos.isEmpty())
            }
        } finally {
            repository.listReports().filterNot { it.id in originalIds }.forEach { repository.deleteReport(it.id) }
            language.edit().apply {
                if (oldLanguage == null) remove("ui_language") else putString("ui_language", oldLanguage)
            }.commit()
            guide.edit().apply {
                if (oldGuide == null) remove("dont_show_again") else putBoolean("dont_show_again", oldGuide)
            }.commit()
            bio.edit().apply {
                if (oldBio == null) remove("device-local_enabled") else putBoolean("device-local_enabled", oldBio)
            }.commit()
        }
    }
}
