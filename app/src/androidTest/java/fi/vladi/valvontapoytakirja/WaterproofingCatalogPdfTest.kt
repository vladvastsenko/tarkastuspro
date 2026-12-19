package fi.vladi.valvontapoytakirja

import android.graphics.pdf.PdfRenderer
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.valvontapoytakirja.data.MaterialCatalog
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.model.MaterialEntry
import fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WaterproofingCatalogPdfTest {
    @Test fun englishPreviewAndExportTranslateCatalogueButKeepManualValues() {
        assumeTrue(Build.VERSION.SDK_INT >= 35)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val report = InspectionReport(
            pdfLanguage = "en",
            wallSubstrate = "betoni",
            floorHeating = "kyllä",
            materials = listOf(
                MaterialEntry(category = "Nurkkavahvike / vahvikenauha", manufacturer = "Kiilto",
                    productName = "Nurkkavahvikenauha", catalogProductSelected = true),
                MaterialEntry(category = "Läpivientivahvike", manufacturer = "Kiilto",
                    productName = "Läpivientivahvike"),
                MaterialEntry(category = "Kaivotyyppi", manufacturer = "Vieser",
                    productName = "d75 pystykaevo", catalogProductSelected = false)
            ),
            waterproofingSpecSource = MaterialCatalog.waterproofingSpec("Kiilto", "Kerafiber")!!.source
        )
        for (preview in listOf(true, false)) {
            val file = ReportPdfGenerator.generate(context, report, AppSettings(), preview = preview)
            try {
                PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)).use { renderer ->
                    val text = (0 until renderer.pageCount).joinToString(" ") { page ->
                        renderer.openPage(page).use { it.textContents.joinToString(" ") { fragment -> fragment.text } }
                    }.replace(Regex("""\s+"""), " ")
                    // Android's extractor may omit spaces between separately painted words.
                    // Check ordered glyphs here; the JVM test checks the exact localized text.
                    fun compact(value: String) = value.filterNot(Char::isWhitespace)
                    val glyphs = compact(text)
                    listOf("Kiilto", "Floor drain type", "Corner reinforcement tape", "Pipe penetration reinforcement",
                        "product information and application instructions", "Kerafiber", "kiilto.fi",
                        "betoni", "kyllä", "d75 pystykaevo").forEach { expected ->
                        assertTrue("Missing '$expected' in $text", glyphs.contains(compact(expected)))
                    }
                    listOf("Nurkkavahvikenauha", "Läpivientivahvike", "tuotetiedot ja käyttöohje").forEach { unexpected ->
                        assertFalse("Unexpected '$unexpected' in $text", glyphs.contains(compact(unexpected)))
                    }
                }
            } finally {
                file.delete()
                if (!preview) file.parentFile?.delete()
            }
        }
    }
}
