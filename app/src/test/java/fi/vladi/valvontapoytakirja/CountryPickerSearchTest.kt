package fi.vladi.valvontapoytakirja
import org.junit.Assert.*
import org.junit.Test
class CountryPickerSearchTest {
    @Test fun estoniaIsSelectableAndSearchableInAllReportDomains(){
        assertTrue("EE" in europeanCountries)
        for(term in listOf("EE","Eesti","Estonia","Эстония","Viro"))assertTrue(term,countryMatches("EE","ru",term))
        for(domain in listOf("waterproofing","fire","moisture")){
            val profile=newCountrySnapshot("EE",domain)
            assertEquals("EE",profile.countryCode)
            assertTrue(profile.references.isNotEmpty())
        }
    }
}
