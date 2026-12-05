package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.model.EuropeanReportText
import org.junit.Assert.*
import org.junit.Test

class ProDutchFreeformPdfTest {
    @Test fun DutchFreeformLabelsAreCompleteAndDoNotActivateTheLanguage() {
        val captions = customLabels("nl")
        assertEquals(36, captions.size)
        assertTrue(captions.all { it.isNotBlank() })
        assertEquals(captions, customLabels("nl-NL"))
        assertEquals("Rapportbouwer", captions[0])
        assertEquals("Exporteren als PDF", captions[15])
        assertEquals("Handtekening", captions[33])
        assertFalse("nl" in AppLanguage.supported)
    }

    @Test fun DutchPdfCaptionsCoverExistingCatalogAndPreserveIcelandic() {
        val dutch = EuropeanReportText.pdfCaptions.getValue("nl")
        val icelandic = EuropeanReportText.pdfCaptions.getValue("is")
        assertTrue(icelandic.keys.isNotEmpty())
        assertEquals(icelandic.keys, dutch.keys)
        assertTrue(dutch.values.all { it.isNotBlank() })
        assertNotEquals(icelandic, dutch)
        assertEquals("INSPECTIERAPPORT WATERDICHTING", EuropeanReportText.caption("nl-NL", "VALVONTAPÖYTÄKIRJA"))
        assertEquals("Handtekening", EuropeanReportText.caption("nl", "Allekirjoitus"))
        assertEquals("Undirskrift", EuropeanReportText.caption("is", "Allekirjoitus"))
        assertEquals("Texti", customLabels("is")[25])
        assertTrue("is" in AppLanguage.supported)
    }
}
