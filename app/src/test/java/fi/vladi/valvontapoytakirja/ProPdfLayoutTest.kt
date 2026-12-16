package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.tarkastuspoytakirja.model.PdfDetail
import fi.vladi.tarkastuspoytakirja.model.PdfLayout
import fi.vladi.tarkastuspoytakirja.model.PdfPages
import fi.vladi.tarkastuspoytakirja.model.PdfPlacement
import fi.vladi.tarkastuspoytakirja.model.PdfSide
import fi.vladi.tarkastuspoytakirja.model.resolvePdfLayout
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class ProPdfLayoutTest {
    @Test fun firstAndLastMatchSinglePage() {
        assertTrue(PdfPages.FIRST.applies(1, 1))
        assertTrue(PdfPages.LAST.applies(1, 1))
        assertFalse(PdfPages.LAST.applies(1, 2))
        assertFalse(PdfPages.LAST.applies(2, null))
        assertTrue(PdfPages.ALL.applies(2, 3))
    }

    @Test fun oldDataLoadsWithLegacyLayoutAndOverridesRoundTrip() {
        assertNull(Json.decodeFromString<AppSettings>("{}").pdfLayout)
        assertNull(Json.decodeFromString<InspectionReport>("{}").pdfLayout)
        assertNull(Json.decodeFromString<CustomDocument>("{}").pdfLayout)
        val default = PdfLayout(mapOf(PdfDetail.LOGO to PdfPlacement(visible = false), PdfDetail.HEADER to PdfPlacement(pages = PdfPages.ALL)))
        val override = PdfLayout(mapOf(PdfDetail.LOGO to PdfPlacement(side = PdfSide.RIGHT)))
        val result = resolvePdfLayout(default, override)!!
        assertFalse(default[PdfDetail.LOGO].visible)
        assertTrue(result[PdfDetail.LOGO].visible)
        assertEquals(PdfSide.RIGHT, result[PdfDetail.LOGO].side)
        assertEquals(PdfPages.ALL, result[PdfDetail.HEADER].pages)
        val settings = AppSettings(pdfLayout = default)
        val wet = InspectionReport(pdfLayout = override)
        val custom = CustomDocument(pdfLayout = override)
        assertEquals(default, Json.decodeFromString<AppSettings>(Json.encodeToString(AppSettings.serializer(), settings)).pdfLayout)
        assertEquals(override, Json.decodeFromString<InspectionReport>(Json.encodeToString(InspectionReport.serializer(), wet)).pdfLayout)
        assertEquals(override, Json.decodeFromString<CustomDocument>(Json.encodeToString(CustomDocument.serializer(), custom)).pdfLayout)
    }
}
