package fi.vladi.valvontapoytakirja

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator
import java.io.File
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 35)
class ProPdfPresentationAndroidTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val detail = "Testikatu 16 D 64"
    private val project = "Site QX82"

    @Test fun waterproofingPdfUsesTheDocumentLanguageAndOnlyTheSiteDetailInTheName() {
        for ((language, expectedTitle) in listOf("fi" to "Valvontapöytäkirja", "ru" to "Контроль гидроизоляции")) {
            val report = InspectionReport(
                siteName = project, siteId = "ABC-123", siteAddress = detail, pdfLanguage = language,
                countryProfile = countrySnapshot("FI", "waterproofing"))
            val exported = ReportPdfGenerator.generate(context, report, AppSettings())
            try {
                assertEquals("${expectedTitle}_${detail}.pdf", exported.name)
                val pdf = text(exported)
                assertTrue(pdf, containsPdfText(pdf, expectedTitle))
                assertTrue(pdf, containsPdfText(pdf, detail))
                assertTrue(pdf, containsPdfText(pdf, project))
                assertNoCountry(pdf, language)
            } finally { exported.delete(); exported.parentFile?.delete() }

            val preview = ReportPdfGenerator.generate(context, report, AppSettings(), preview = true)
            try {
                val pdf = text(preview)
                assertTrue(pdf, containsPdfText(pdf, expectedTitle))
                assertNoCountry(pdf, language)
            } finally { preview.delete() }
        }
    }

    @Test fun countryIsNotPrintedInFireMoistureFreeformOrTheFinalReport() {
        val store = CustomStore(context)
        val fire = newFireDocument("fi").let {
            firePdfProjection(it.copy(countryProfile = countrySnapshot("FI", "fire"), siteText = project))
        }
        val moisture = newMoisture("fi").let {
            moistureProjection(it.copy(countryProfile = countrySnapshot("FI", "moisture"), siteText = project))
        }
        val free = fi.vladi.tarkastuspoytakirja.model.InspectionReport(
            reportType = "freeform", pdfLanguage = "fi", countryCode = "FI", siteName = project)
        val waterproofing = InspectionReport(
            pdfLanguage = "fi", countryProfile = countrySnapshot("FI", "waterproofing"), siteName = project)
        val key = proCollectionKey("", "", "Test customer", project, "wet")
        val documents = listOf(
            generateCustomPdfFile(context, store, fire, "palokatkopoytakirja_"),
            generateCustomPdfFile(context, store, moisture, "kosteusraportti_"),
            fi.vladi.tarkastuspoytakirja.pdf.ReportPdfGenerator.generate(context, free, preview = true),
            buildProCollectionPdf(context, listOf(
                ProCollectionItem("wet", "Valvontapöytäkirja", "", "Test customer", project, key, valvonta = waterproofing),
                ProCollectionItem("free", "Vapaa raportti", "", "Test customer", project, key, freeform = free)
            ), "fi")
        )
        try {
            for (file in documents) {
                val pdf = text(file)
                assertTrue("Empty text in ${file.name}", pdf.any { it.isLetter() })
                assertNoCountry(pdf, "fi")
            }
        } finally { documents.forEach { it.delete() } }
    }

    private fun assertNoCountry(pdf: String, language: String) {
        assertFalse(pdf, containsPdfText(pdf, countryWords(language)[0]))
        assertFalse(pdf, containsPdfText(pdf, "${countryName("FI", language)} (FI)"))
    }

    // PDFium may merge adjacent words or split them into individual text objects.
    private fun containsPdfText(pdf: String, expected: String): Boolean =
        expected.filterNot { it.isWhitespace() } in pdf.filterNot { it.isWhitespace() }

    private fun text(file: File): String =
        PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)).use { renderer ->
            (0 until renderer.pageCount).joinToString("\n") { index ->
                renderer.openPage(index).use { page -> page.textContents.joinToString(" ") { it.text } }
            }.replace(Regex("\\s+"), " ")
        }
}
