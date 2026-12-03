package fi.vladi.valvontapoytakirja
import fi.vladi.tarkastuspoytakirja.AppLanguage
import org.junit.Assert.*
import org.junit.Test
class ProReportSearchTest {
    @Test fun matchesAllTokensAcrossSavedFields(){
        assertTrue(matchesProReport("  Helsinki  ASUNTO ", "Asunto", "Helsinki"))
        assertFalse(matchesProReport("Helsinki missing", "Asunto", "Helsinki"))
        assertTrue(matchesProReport("", ""))
        assertTrue(matchesCustomProReport(CustomDocument(siteText="Espoo",values=mapOf("project/date" to "2026-12-03")),"espoo 2026"))
    }
    @Test fun all25LanguagesHaveSearchLabels(){
        val codes=AppLanguage.options.map{it.first}
        assertEquals(25,codes.size)
        for(code in codes)if(code!="en")assertNotEquals(code,proSearchLabels("en").first,proSearchLabels(code).first)
    }
}
