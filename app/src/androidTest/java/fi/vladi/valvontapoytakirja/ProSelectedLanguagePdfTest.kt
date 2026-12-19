package fi.vladi.valvontapoytakirja

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.model.InspectionReport as FreeformReport
import fi.vladi.tarkastuspoytakirja.pdf.ReportPdfGenerator as FreeformPdf
import fi.vladi.tarkastuspoytakirja.reportCollectionLabels
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 35)
class ProSelectedLanguagePdfTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val store = CustomStore(context)

    @Test fun englishPreviewAndCollectionLocalizeBuiltInsWithoutRewritingReportData() {
        var fire = newFireDocument("fi").copy(pdfLanguage = "en")
        val entry = fire.template.sections.last().id
        fire = updateFireField(fire, entry, "manufacturer", "Sewatek")
        fire = updateFireField(fire, entry, "product", "H2-läpivienti")
        fire = updateFireField(fire, entry, "notes", "Oma muistiinpano")

        var moisture = newMoisture("fi").copy(pdfLanguage = "en", countryProfile = newCountrySnapshot("FI", "moisture"))
        val reading = moistureReadings(moisture, moisturePoints(moisture).single().id).single().id
        moisture = moistureUpdate(moisture, reading, "method", "borehole")
        val source = moistureLimitReferences.first { it.name == "ARDEX P 40 MS · ei lattialämmitystä" }
        moisture = moistureApplyReference(moisture, reading, source)
        val free = FreeformReport(reportType = "freeform", pdfLanguage = "en", useSharedSettings = true, installer = "Test Oy")

        val firePdf = pdfText(generateCustomPdfFile(context, store, firePdfProjection(fire), "palokatkopoytakirja_", includeSharedIdentity = false))
        val moisturePdf = pdfText(generateCustomPdfFile(context, store, moistureProjection(moisture), "kosteusraportti_", includeSharedIdentity = false))
        val freePdf = pdfText(FreeformPdf.generate(context, free, preview = true))
        val key = ProCollectionKey("manual:client", "manual:site")
        val finalPdf = pdfText(buildProCollectionPdf(context, listOf(
            ProCollectionItem("f:${fire.id}", fireLabels("en").getValue("title"), "", "Client", "Site", key, custom = fire),
            ProCollectionItem("m:${moisture.id}", moistureLabels("en").getValue("title"), "", "Client", "Site", key, custom = moisture),
            ProCollectionItem("free:${free.id}", "Free-form document", "", "Client", "Site", key, freeform = free)
        ), "en"))

        for (pdf in listOf(firePdf, finalPdf)) {
            assertContains(pdf, "H2 penetration seal")
            assertContains(pdf, "Oma muistiinpano")
            assertFalse(pdf.contains("H2-läpivienti"))
        }
        for (pdf in listOf(moisturePdf, finalPdf)) {
            assertContains(pdf, "without underfloor heating")
            assertContains(pdf, "no continuous moisture exposure")
            assertFalse(pdf.contains("ei lattialämmitystä"))
        }
        for (pdf in listOf(freePdf, finalPdf)) {
            assertContains(pdf, "Contractor: Test Oy")
            assertFalse(pdf.contains("Urakoitsija"))
        }
        assertContains(finalPdf, reportCollectionLabels("en").contents)
        assertEquals("H2-läpivienti", fire.values[fireFieldId(entry, "product")])
        assertTrue(moistureValue(moisture, reading, "source").contains("ei lattialämmitystä"))
        assertEquals("95", moistureValue(moisture, reading, "limit"))
    }

    private fun assertContains(actual: String, expected: String) {
        // The platform extractor can omit word gaps from separately positioned glyph runs.
        assertTrue("Missing '$expected' in extracted PDF text: $actual", compact(actual).contains(compact(expected)))
    }

    private fun compact(text: String): String = text.filterNot { it.isWhitespace() || it == '\u00A0' }

    private fun pdfText(file: File): String = try {
        PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)).use { renderer ->
            (0 until renderer.pageCount).joinToString(" ") { page ->
                renderer.openPage(page).use { it.textContents.joinToString(" ") { part -> part.text } }
            }.replace(Regex("[\\s\\u00A0]+"), " ")
        }
    } finally { file.delete() }
}
