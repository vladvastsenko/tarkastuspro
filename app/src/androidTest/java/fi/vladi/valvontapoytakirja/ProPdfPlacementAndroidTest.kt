package fi.vladi.valvontapoytakirja

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.model.ReportTypes
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.valvontapoytakirja.data.ReportRepository
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.tarkastuspoytakirja.model.PdfDetail
import fi.vladi.tarkastuspoytakirja.model.PdfEdge
import fi.vladi.tarkastuspoytakirja.model.PdfLayout
import fi.vladi.tarkastuspoytakirja.model.PdfPages
import fi.vladi.tarkastuspoytakirja.model.PdfPlacement
import fi.vladi.tarkastuspoytakirja.model.PdfSide
import fi.vladi.valvontapoytakirja.model.ReportPhoto
import fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator
import java.io.File
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 35)
class ProPdfPlacementAndroidTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun watermarkFreeSignatureAndPagePlacementOnPhysicalPdf() {
        val signature = png { x, y ->
            if (x in 32..48 && y in 20..40) Color.BLACK else if (x < 15) Color.TRANSPARENT else Color.rgb(249,183,213)
        }
        val photo = png { _, _ -> Color.rgb(30, 180, 39) }
        val firstRightTop = PdfPlacement(side = PdfSide.RIGHT, edge = PdfEdge.TOP, pages = PdfPages.FIRST)
        val lastRightBottom = PdfPlacement(side = PdfSide.RIGHT, edge = PdfEdge.BOTTOM, pages = PdfPages.LAST)
        val defaults = PdfLayout(mapOf(
            PdfDetail.HEADER to firstRightTop,
            PdfDetail.PHONE to PdfPlacement(visible = false),
            PdfDetail.EMAIL to firstRightTop.copy(pages = PdfPages.ALL),
            PdfDetail.SIGNATURE to lastRightBottom
        ))
        val override = PdfLayout(mapOf(PdfDetail.FOOTER to lastRightBottom))
        val report = InspectionReport(
            siteAddress = "placement test", settingsSnapshotCreated = true,
            headerText = "HEADERFIRST", footerText = "FOOTERLAST", inspectorName = "LEGACYNAME",
            inspectorPhone = "HIDEPHONE", inspectorEmail = "ALLEMAIL",
            signatureImagePath = signature.path, pdfLanguage = "en", pdfLayout = override,
            photos = List(2) { ReportPhoto(filePath = photo.path, caption = "Evidence ${it + 1}") },
            photosPerPdfPage = 1
        )
        val settings = AppSettings(pdfLayout = defaults)
        val file = ReportPdfGenerator.generate(context, report, settings)
        try {
            read(file) { pdf ->
                assertTrue(pdf.pageCount >= 3)
                for (i in 0 until pdf.pageCount) pdf.openPage(i).use { page ->
                    val text = page.textContents.joinToString(" ") { it.text }.replace(Regex("\\s+"), "")
                    assertEquals(i == 0, "HEADERFIRST" in text)
                    assertTrue("ALLEMAIL" in text)
                    assertFalse("HIDEPHONE" in text)
                    assertEquals(i == pdf.pageCount - 1, "FOOTERLAST" in text)
                    for (token in listOf("HEADERFIRST", "ALLEMAIL", "FOOTERLAST")) {
                        val match = page.textContents.filter { token in it.text.replace(Regex("\\s+"), "") }
                        if (match.isNotEmpty()) assertTrue(match.flatMap { it.bounds }.any { it.right > 510 })
                    }
                    val rendered = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                    try {
                        rendered.eraseColor(Color.WHITE)
                        page.render(rendered, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        val colors = (750..779).flatMap { y -> (480..551).map { x -> rendered.getPixel(x, y) } }
                        val hasPink = colors.any { Color.red(it) > 160 && Color.red(it) - Color.green(it) > 30 && Color.blue(it) - Color.green(it) > 10 }
                        val hasInk = colors.any { Color.red(it) < 70 && Color.green(it) < 70 && Color.blue(it) < 70 }
                        assertFalse("Unexpected pink signature background", hasPink)
                        assertEquals("Signature must appear on the last page only", i == pdf.pageCount - 1, hasInk)
                    } finally { rendered.recycle() }
                }
            }
        } finally { file.delete(); file.parentFile?.delete(); signature.delete(); photo.delete() }
    }

    @Test fun lastPageAndFirstPageBothMatchOnePageFreeformExport() {
        val repository = ReportRepository(context)
        val original = repository.loadSettings()
        val defaults = PdfLayout(mapOf(
            PdfDetail.HEADER to PdfPlacement(edge = PdfEdge.TOP, pages = PdfPages.FIRST),
            PdfDetail.FOOTER to PdfPlacement(pages = PdfPages.FIRST)
        ))
        repository.saveSettings(original.copy(headerText = "FIRSTHEADER", footerText = "OVERRIDEFOOTER", pdfLayout = defaults))
        try {
            val report = fi.vladi.tarkastuspoytakirja.model.InspectionReport(
                reportType = "freeform", documentTitle = "SinglePage", pdfLanguage = "en",
                pdfLayout = PdfLayout(mapOf(PdfDetail.FOOTER to PdfPlacement(side = PdfSide.RIGHT, pages = PdfPages.LAST)))
            )
            val freeSettings = fi.vladi.tarkastuspoytakirja.data.ReportRepository(context).loadSettings()
            val file = fi.vladi.tarkastuspoytakirja.pdf.ReportPdfGenerator.generate(context, report, freeSettings, preview = true)
            try {
                read(file) { renderer ->
                    assertEquals(1, renderer.pageCount)
                    renderer.openPage(0).use { page ->
                        assertTrue(page.textContents.any { "FIRSTHEADER" in it.text.replace(" ", "") && it.bounds.any { rect -> rect.left < 100 } })
                        assertTrue(page.textContents.any { "OVERRIDEFOOTER" in it.text.replace(" ", "") && it.bounds.any { rect -> rect.right > 510 } })
                    }
                }
                assertEquals(defaults, repository.loadSettings().pdfLayout)
            } finally { file.delete() }
        } finally { repository.saveSettings(original) }
    }

    @Test fun changingAFreeformReportDoesNotChangeTheGlobalPdfDefault() {
        assumeTrue(BuildConfig.OFFLINE_PREVIEW)
        val proRepository = ReportRepository(context)
        val freeRepository = fi.vladi.tarkastuspoytakirja.data.ReportRepository(context)
        val original = proRepository.loadSettings()
        val language = context.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val guide = context.getSharedPreferences("tarkastus_guide_reminder", Context.MODE_PRIVATE)
        val oldLanguage = language.getString("ui_language", null)
        val oldOptOut = guide.all["dont_show_again"] as? Boolean
        val report = fi.vladi.tarkastuspoytakirja.model.InspectionReport(reportType = "freeform", siteAddress = "PdfLayout UI fixture")
        fun home() = compose.waitUntil(20_000) {
            compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty()
        }
        fun layout() = compose.onNodeWithTag("pro-pdf-layout").performScrollTo().assertIsEnabled().performClick()
        try {
            AppLanguage.save(context, "en")
            check(guide.edit().putBoolean("dont_show_again", true).commit())
            proRepository.saveSettings(original.copy(pdfLayout = null))
            freeRepository.save(report)

            ActivityScenario.launch(MainActivity::class.java).use {
                home()
                compose.onNodeWithTag("suite-management").performClick()
                compose.onNodeWithText("Shared settings").performScrollTo().performClick()
                layout()
                compose.onNodeWithTag("pro-pdf-visibility").assertIsOn().performClick()
                compose.onNodeWithTag("pro-pdf-layout-save").performClick()
                assertFalse(proRepository.loadSettings().pdfLayout!![PdfDetail.INSPECTOR].visible)
            }

            ActivityScenario.launch(MainActivity::class.java).use {
                home()
                compose.onNodeWithText(ReportTypes.title("freeform", "en")).performScrollTo().performClick()
                compose.onNodeWithText(report.siteAddress).performScrollTo().performClick()
                layout()
                compose.onNodeWithTag("pro-pdf-visibility").assertIsOff().performClick()
                compose.onNodeWithTag("pro-pdf-layout-save").performClick()
                compose.waitUntil(10_000) {
                    freeRepository.listReports().firstOrNull { it.id == report.id }?.pdfLayout?.get(PdfDetail.INSPECTOR)?.visible == true
                }
                assertFalse(proRepository.loadSettings().pdfLayout!![PdfDetail.INSPECTOR].visible)
                layout()
                compose.onNodeWithTag("pro-pdf-visibility").assertIsOn()
                compose.onNodeWithTag("pro-pdf-inherit").performScrollTo().performClick()
                compose.waitUntil(10_000) { freeRepository.listReports().firstOrNull { it.id == report.id }?.pdfLayout == null }
                layout()
                compose.onNodeWithTag("pro-pdf-visibility").assertIsOff()
            }
        } finally {
            proRepository.saveSettings(original)
            freeRepository.deleteReport(report.id)
            language.edit().apply {
                if (oldLanguage == null) remove("ui_language") else putString("ui_language", oldLanguage)
            }.commit()
            guide.edit().apply {
                if (oldOptOut == null) remove("dont_show_again") else putBoolean("dont_show_again", oldOptOut)
            }.commit()
        }
    }

    private fun png(color: (Int, Int) -> Int): File = File.createTempFile("pro-pdf-", ".png", context.cacheDir).also { f ->
        val bitmap = Bitmap.createBitmap(80, 60, Bitmap.Config.ARGB_8888)
        try {
            for (y in 0..59) for (x in 0..79) bitmap.setPixel(x, y, color(x, y))
            f.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        } finally { bitmap.recycle() }
    }

    private fun read(file: File, block: (PdfRenderer) -> Unit) =
        PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)).use(block)
}
