package fi.vladi.valvontapoytakirja
import org.junit.Assert.*
import org.junit.Test
class LocalTechnicalEvidenceTest{
    @Test fun moistureCatalogUsesOnlyCurrentLocalProductReference(){
        for(country in listOf("LV","LT","DK")){
            val p=newCountrySnapshot(country,"moisture")
            val ref=moistureReferencesFor(p).single()
            assertEquals(90,ref.rh)
            assertEquals("strict",ref.operator)
            assertTrue(moistureReferencesFor(p.copy(references=emptyList())).isEmpty())
        }
    }
    @Test fun swedishEtaNeverCopiesNominalDimensionsIntoMeasurements(){
        val d=newFireDocument("en").copy(countryProfile=newCountrySnapshot("SE","fire"))
        val id=d.template.sections.last().id
        val selected=updateFireField(updateFireField(d,id,"manufacturer","Sewatek"),id,"product","D2-60")
        val evidence=fireProductDimensions(selected.countryProfile,"Sewatek","D2-60")!!
        assertEquals("60–65 mm",evidence.opening)
        assertEquals("23–40 mm",evidence.serviceDiameter)
        val measured=selected.copy(values=selected.values+mapOf(fireFieldId(id,"opening") to "62",fireFieldId(id,"diameter") to "32",fireFieldId(id,"requiredEi") to "EI 60"))
        val applied=applyFireProductEta(measured,id,evidence)
        assertTrue(applied.values.getValue(fireFieldId(id,"eta")).contains("12/0045"))
        assertEquals("62",applied.values[fireFieldId(id,"opening")])
        assertEquals("32",applied.values[fireFieldId(id,"diameter")])
        assertEquals("EI 60",applied.values[fireFieldId(id,"requiredEi")])
        assertTrue(applied.values[fireFieldId(id,"documentedEi")].isNullOrBlank())
        assertNull(fireProductDimensions(selected.countryProfile?.copy(references=emptyList()),"Sewatek","D2-60"))
        assertEquals(measured,applyFireProductEta(measured,id,evidence.copy(product="D2-90")))
    }
}
