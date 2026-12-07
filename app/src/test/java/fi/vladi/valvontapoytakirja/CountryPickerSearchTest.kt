package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.model.MaterialEntry
import fi.vladi.valvontapoytakirja.model.AppSettings
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
class CountryPickerSearchTest {
    @Test fun estoniaIsSelectableAndSearchableInAllReportDomains(){
        assertTrue("EE" in catalogCountryChoices("ru"))
        for(term in listOf("EE","Eesti","Estonia","Эстония","Viro")) {
            assertTrue(term, "EE" in catalogCountryChoices("ru", term))
        }
        for(domain in listOf("waterproofing","fire","moisture")){
            val profile=newCountrySnapshot("EE",domain)
            assertEquals("EE",profile.countryCode)
            assertTrue(profile.references.isNotEmpty())
        }
    }

    @Test fun pickerOnlyOffersCountriesWithActualWaterproofingChoices() {
        val supported = setOf("FI", "DE", "DK", "EE", "FR", "GB", "LT", "LV", "NO", "PL", "SE")
        for (locale in listOf("en", "fi", "ru", "et")) {
            assertEquals(supported, catalogCountryChoices(locale).toSet())
            assertFalse("NL" in catalogCountryChoices(locale, "NL"))
            assertTrue("LV" in catalogCountryChoices(locale, "LV"))
        }
        for (code in supported - "FI") {
            val profile = newCountrySnapshot(code, "waterproofing")
            val membranes = listOf("Seinä", "Lattia").flatMap {
                localWetOptions(profile, emptyList(), MaterialEntry(category = "Vedeneriste", surface = it))
            }
            assertTrue("$code must have local waterproofing products", membranes.isNotEmpty())
        }
        assertTrue(permitsFinnishProductCatalog(newCountrySnapshot("FI", "waterproofing")))
        assertFalse(MANUAL_COUNTRY in catalogCountryChoices("en")) // Explicit separate row.
    }

    @Test fun hiddenCountriesRetainExistingSettingsAndSavedReportSnapshots() {
        for (code in listOf("NL", "ES", "IS")) {
            val saved = AppSettings(defaultCountryCode = code)
            assertEquals(code, Json.decodeFromString<AppSettings>(Json.encodeToString(saved)).defaultCountryCode)
            for (domain in listOf("waterproofing", "fire", "moisture")) {
                val snapshot = newCountrySnapshot(code, domain)
                assertEquals(code, snapshot.countryCode)
                assertEquals(snapshot, Json.decodeFromString<CountryProfileSnapshot>(Json.encodeToString(snapshot)))
            }
        }
        val manual = newCountrySnapshot(MANUAL_COUNTRY, "waterproofing")
        assertEquals(MANUAL_COUNTRY, manual.countryCode)
        assertFalse(permitsFinnishProductCatalog(manual))
        assertFalse(hasLocalWetCatalog(manual))
    }
}
