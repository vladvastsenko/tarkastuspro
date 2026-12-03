package fi.vladi.valvontapoytakirja
import org.junit.Assert.*
import org.junit.Test
class ProEditorVisibilityTest{
    @Test fun savedLegacyFieldsAreNotHiddenByCurrentMethod(){
        val d=newMoisture("en")
        val p=moisturePoints(d).single().id
        val id=moistureReadings(d,p).single().id
        val saved=d.copy(values=d.values+mapOf(moistureId(id,"method") to "surface",moistureId(id,"unit") to "index",moistureId(id,"source") to "Historical source"))
        val fields=moistureEditorReadingFields(saved,id)
        assertTrue("photos" in fields)
        assertTrue("source" in fields)
        assertFalse("sampleMass" in fields)
        val added=addMoistureReading(saved,p,"en")
        assertEquals(fields,moistureEditorReadingFields(added,id))
        assertEquals("Historical source",moistureValue(added,id,"source"))
    }
}
