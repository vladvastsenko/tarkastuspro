package fi.vladi.valvontapoytakirja
import fi.vladi.valvontapoytakirja.model.MaterialEntry
import org.junit.Assert.*
import org.junit.Test
class LocalWetEvidenceTest {
    private fun membrane(name:String,maker:String,surface:String="Seinä")=MaterialEntry(category="Vedeneriste",manufacturer=maker,productName=name,surface=surface)
    @Test fun estonianMembranesExposeTheirOwnTechnicalData(){
        val ee=newCountrySnapshot("EE","waterproofing")
        val fiber=membrane(ESTONIAN_FIBERGUM_NAME,"Kiilto")
        val keramix=membrane(ESTONIAN_KERAMIX_NAME,"Kiilto")
        val refs=localWetMembraneEvidence(ee,listOf(fiber),fiber)
        assertTrue(refs.any{it.url==ESTONIAN_FIBERGUM && it.notes.getValue("ru").contains("0,4") || it.url==ESTONIAN_FIBERGUM && it.notes.getValue("en").contains("0.4")})
        assertFalse(refs.any{it.url==ESTONIAN_KERAMIX})
        assertTrue(localWetMembraneEvidence(ee,listOf(keramix),keramix).any{it.url==ESTONIAN_KERAMIX})
        assertTrue(localWetMembraneEvidence(ee,listOf(fiber.copy(manufacturer="Other")),fiber.copy(manufacturer="Other")).isEmpty())
        assertTrue(localWetMembraneEvidence(ee.copy(references=emptyList()),listOf(fiber),fiber).isEmpty())
    }
    @Test fun germanArdexSystemsDoNotBorrowThicknessFromAnotherProduct(){
        val de=newCountrySnapshot("DE","waterproofing")
        val s1=membrane("ARDEX S 1-K PLUS","ARDEX")
        val s7=membrane(GERMAN_S7_NAME,"ARDEX","Lattia")
        assertTrue(localWetMembraneEvidence(de,listOf(s1),s1).any{it.url==GERMAN_ARDEX_S1})
        assertFalse(localWetMembraneEvidence(de,listOf(s1),s1).any{it.url==GERMAN_ARDEX_S7})
        assertTrue(localWetMembraneEvidence(de,listOf(s7),s7).any{it.url==GERMAN_ARDEX_S7})
        assertTrue(localWetMembraneEvidence(de,listOf(s1.copy(surface="Lattia")),s1.copy(surface="Lattia")).isEmpty())
    }

    @Test fun explicitLocalValuesAreSurfaceSpecificAndPreserveMeasurements(){
        val ee=newCountrySnapshot("EE","waterproofing")
        val wall=membrane(ESTONIAN_FIBERGUM_NAME,"Kiilto")
        val floor=membrane(ESTONIAN_FIBERGUM_NAME,"Kiilto","Lattia")
        val original=fi.vladi.valvontapoytakirja.model.InspectionReport(countryProfile=ee,materials=listOf(wall,floor),
            floorDryFilmThicknessMm="0.62",wallDryFilmThicknessMm="0.43",floorRequiredMinimumThicknessMm="manual")
        val w=requireNotNull(localWetReferenceValues(original,wall))
        assertEquals("0.4",w.minimumMm)
        assertEquals("0.8 kg/m²",w.consumption)
        val changed=applyLocalWetReferenceValues(original,w)
        assertEquals("0.4",changed.wallRequiredMinimumThicknessMm)
        assertEquals("manual",changed.floorRequiredMinimumThicknessMm)
        val f=requireNotNull(localWetReferenceValues(changed,floor))
        val next=applyLocalWetReferenceValues(changed,f)
        assertEquals("0.5",next.floorRequiredMinimumThicknessMm)
        assertEquals("1.0 kg/m²",next.floorRequiredWaterproofingConsumptionPerM2)
        assertEquals("0.62",next.floorDryFilmThicknessMm)
        assertEquals("0.43",next.wallDryFilmThicknessMm)
        assertTrue(next.waterproofingSpecSource.contains(ESTONIAN_FIBERGUM))
        assertEquals(original,applyLocalWetReferenceValues(original,w.copy(minimumMm="0.1")))
        assertNull(localWetReferenceValues(original.copy(materials=listOf(wall,wall.copy(id="other"),floor)),wall))
        val historical=ee.copy(references=ee.references.map{it.copy(notes=emptyMap())})
        assertNull(localWetReferenceValues(original.copy(countryProfile=historical),wall))
    }
}
