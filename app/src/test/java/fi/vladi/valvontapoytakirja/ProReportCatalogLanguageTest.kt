package fi.vladi.valvontapoytakirja

import org.junit.Assert.*
import org.junit.Test

class ProReportCatalogLanguageTest {
    @Test fun englishFireProjectionUsesExactCatalogNamesOnly() {
        val translated = "H-sarjan välipohjamoduulit"
        val manual = "$translated (custom note)"
        assertEquals("H series floor penetration modules", fireProductPdfText("Sewatek", translated, "en-GB"))
        assertEquals(translated, fireProductPdfText("Sewatek", translated, "fi"))
        assertEquals(translated, fireProductPdfText("Other brand", translated, "en"))
        assertEquals(manual, fireProductPdfText("Sewatek", manual, "en"))
        assertEquals("SWT-100", fireProductPdfText("Sewatek", "SWT-100", "en"))
    }

    @Test fun englishMoistureProjectionTranslatesSnapshotButPreservesEvidenceAndUserEdits() {
        var report = newMoisture("fi").copy(countryProfile = newCountrySnapshot("FI", "moisture"))
        val reading = moistureReadings(report, moisturePoints(report).single().id).single().id
        report = moistureUpdate(report, reading, "method", "borehole")
        val ref = moistureLimitReferences.first { it.name == "ARDEX P 40 MS · lattialämmitys" }
        val original = moistureApplyReference(report, reading, ref)
        val english = moistureProjection(original.copy(pdfLanguage = "en"))
        val text = moistureValue(english, reading, "source")
        assertTrue(text.contains("ARDEX P 40 MS · with underfloor heating"))
        assertTrue(text.contains("Indoors; residual moisture; no continuous moisture exposure."))
        assertTrue(text.contains(ref.url))
        assertTrue(text.contains("2026-12-03"))
        assertEquals("85", moistureValue(english, reading, "limit"))
        assertTrue(moistureValue(original, reading, "source").contains("Sisätilat;"))
        val manual = moistureUpdate(original, reading, "source", "Oma lähde, ARDEX P 40 MS")
        assertEquals("Oma lähde, ARDEX P 40 MS", moistureValue(moistureProjection(manual.copy(pdfLanguage = "en")), reading, "source"))
    }
}
