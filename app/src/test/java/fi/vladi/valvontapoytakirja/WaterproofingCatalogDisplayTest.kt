package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.valvontapoytakirja.data.MaterialCatalog
import fi.vladi.valvontapoytakirja.model.MaterialEntry
import fi.vladi.valvontapoytakirja.pdf.WaterproofingCatalogDisplay
import org.junit.Assert.*
import org.junit.Test

class WaterproofingCatalogDisplayTest {
    private val corner = MaterialEntry(category = "Nurkkavahvike / vahvikenauha",
        manufacturer = "Kiilto", productName = "Nurkkavahvikenauha")
    private val pipe = MaterialEntry(category = "Läpivientivahvike",
        manufacturer = "Kiilto", productName = "Läpivientivahvike")
    private val citation = MaterialCatalog.waterproofingSpec("Kiilto", "Kerafiber")!!.source

    @Test fun exactLegacyCatalogNamesAndGeneratedCitationRenderInAllSupportedLanguages() {
        assertEquals(25, AppLanguage.supported.size)
        for (locale in AppLanguage.supported) {
            val cornerLabel = WaterproofingCatalogDisplay.productName(corner, locale)
            val pipeLabel = WaterproofingCatalogDisplay.productName(pipe, locale)
            val source = WaterproofingCatalogDisplay.specSource(citation, locale)
            assertTrue(source.contains("Kiilto Kerafiber") && source.contains("(kiilto.fi)"))
            if (locale == "fi") {
                assertEquals(corner.productName, cornerLabel)
                assertEquals(pipe.productName, pipeLabel)
                assertEquals(citation, source)
            } else {
                assertNotEquals(locale, corner.productName, cornerLabel)
                assertNotEquals(locale, pipe.productName, pipeLabel)
                assertFalse(locale, source.contains("tuotetiedot ja käyttöohje"))
            }
        }
        assertEquals("Corner reinforcement tape", WaterproofingCatalogDisplay.productName(corner, "en"))
        assertEquals("Pipe penetration reinforcement", WaterproofingCatalogDisplay.productName(pipe, "en"))
        assertEquals("Kiilto Kerafiber – product information and application instructions (kiilto.fi)",
            WaterproofingCatalogDisplay.specSource(citation, "en"))
    }

    @Test fun preservesExplicitManualEntriesUnknownLegacyNamesModelCodesAndCustomSources() {
        assertEquals(corner.productName,
            WaterproofingCatalogDisplay.productName(corner.copy(catalogProductSelected = false), "en"))
        val handwritten = corner.copy(manufacturer = "Another maker", productName = "Special Nurkkavahvikenauha")
        assertEquals(handwritten.productName, WaterproofingCatalogDisplay.productName(handwritten, "en"))
        val code = pipe.copy(productName = "Kiilto Läpivientikappale 10–16 mm", catalogProductSelected = true)
        assertEquals("Kiilto Pipe penetration collar 10–16 mm", WaterproofingCatalogDisplay.productName(code, "en"))
        val source = "Oma työohje: tuotetiedot ja käyttöohje"
        assertEquals(source, WaterproofingCatalogDisplay.specSource(source, "en"))
        val safe = MaterialCatalog.waterproofingSpec("Kiilto", "KeraSafe+")!!.source
        assertTrue(WaterproofingCatalogDisplay.specSource(safe, "en")
            .endsWith("(kiilto.fi); sheet membrane, mass consumption not stated in kg/m²"))
    }
}
