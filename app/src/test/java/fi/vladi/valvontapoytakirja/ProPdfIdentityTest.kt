package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.pdf.PdfFileNames
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.pdf.withMatchingInspectorSignature
import org.junit.Assert.*
import org.junit.Test

class ProPdfIdentityTest {
    @Test fun namesUseObjectAndAddressAndNumberOnlyConflicts() {
        val base = PdfFileNames.site("Объект / 7", "internal", "Katu 12 A", "Raportti")
        assertEquals("Объект _ 7_Katu 12 A.pdf", base)
        assertEquals(base, PdfFileNames.available(base) { false })
        assertEquals("Объект _ 7_Katu 12 A (3).pdf",
            PdfFileNames.available(base) { it in setOf(base, "Объект _ 7_Katu 12 A (2).pdf") })
        assertEquals("ABC-7_Katu 12 A.pdf", PdfFileNames.site("", "ABC-7", "Katu 12 A", "Raportti"))
        assertEquals("Katu 12 A.pdf",
            PdfFileNames.site("", "275129aa-9bd4-4eef-bff8-bed41c1e332e", "Katu 12 A", "Raportti"))
        assertTrue(PdfFileNames.site("😀".repeat(90), "", "é".repeat(120), "").toByteArray().size < 245)
    }

    @Test fun controlTitleAndDetailAreUsedWithoutInventingAProjectIdentifier() {
        val name = PdfFileNames.report("Valvontapöytäkirja", "Hakaniemenranta 16 D 64")
        assertEquals("Valvontapöytäkirja_Hakaniemenranta 16 D 64.pdf", name)
        assertEquals("Контроль гидроизоляции_Katu 16_64.pdf",
            PdfFileNames.report("Контроль гидроизоляции", "Katu 16/64"))
        assertEquals("Valvontapöytäkirja.pdf", PdfFileNames.report("Valvontapöytäkirja", " "))
        assertEquals("Valvontapöytäkirja_Hakaniemenranta 16 D 64 (2).pdf",
            PdfFileNames.available(name) { it == name })
        assertTrue(PdfFileNames.report("😀".repeat(90), "é".repeat(120)).toByteArray().size < 245)
    }

    @Test fun valvontaFillsOnlyAnUnsignedMatchingInspector() {
        val unsigned = InspectionReport(settingsSnapshotCreated = true,
            inspectorName = "Inspector", inspectorCertificateNumber = "123")
        val settings = AppSettings(inspectorName = "Inspector", inspectorCertificateNumber = "123", signatureImagePath = "signed.png")
        assertEquals("signed.png", withMatchingInspectorSignature(unsigned, settings, emptyList()).signatureImagePath)
        assertEquals(unsigned, withMatchingInspectorSignature(unsigned, settings.copy(inspectorCertificateNumber = "456"), emptyList()))
        assertEquals(unsigned, withMatchingInspectorSignature(unsigned, settings.copy(inspectorName = "Other"), emptyList()))
        val historical = unsigned.copy(signatureImagePath = "historical.png")
        assertEquals(historical, withMatchingInspectorSignature(historical, settings, emptyList()))
    }
}
