package fi.vladi.valvontapoytakirja

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.valvontapoytakirja.data.ReportRepository
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.model.PdfDetail
import fi.vladi.valvontapoytakirja.model.PdfEdge
import fi.vladi.valvontapoytakirja.model.PdfLayout
import fi.vladi.valvontapoytakirja.model.PdfPages
import fi.vladi.valvontapoytakirja.model.PdfPlacement
import fi.vladi.valvontapoytakirja.model.PdfSide
import fi.vladi.valvontapoytakirja.model.ReportPhoto
import fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator
import java.io.File
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 35)
class ProPdfPlacementAndroidTest {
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
                        val colors = (720..779).flatMap { y -> (480..551).map { x -> rendered.getPixel(x, y) } }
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
        repository.saveSettings(original.copy(headerText = "FIRSTHEADER", footerText = "OVERIDDENFOOTER", pdfLayout = defaults))
        try {
            val report = CustomDocument(
                template = CustomTemplate(title = "SinglePage"), pdfLanguage = "en",
                pdfLayout = PdfLayout(mapOf(PdfDetail.FOOTER to PdfPlacement(side = PdfSide.RIGHT, pages = PdfPages.LAST)))
            )
            val file = generateCustomPdfFile(context, CustomStore(context), report)
            try {
                read(file) { renderer ->
                    assertEquals(1, renderer.pageCount)
                    renderer.openPage(0).use { page ->
                        assertTrue(page.textContents.any { "FIRSTHEADER" in it.text.replace(" ", "") && it.bounds.any { rect -> rect.left < 100 } })
                        assertTrue(page.textContents.any { "OVERIDDENFOOTER" in it.text.replace(" ", "") && it.bounds.any { rect -> rect.right > 510 } })
                    }
                }
                assertEquals(defaults, repository.loadSettings().pdfLayout)
            } finally { file.delete() }
        } finally { repository.saveSettings(original) }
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
