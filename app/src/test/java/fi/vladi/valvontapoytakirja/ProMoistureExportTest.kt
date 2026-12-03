package fi.vladi.valvontapoytakirja
import org.junit.Assert.*
import org.junit.Test
class ProMoistureExportTest{
    @Test fun incompleteReportRemainsPrintableAndExplicitlyUnapproved(){
        val d=newMoisture("ru")
        assertTrue(moistureExportIssues(d,"ru").isNotEmpty())
        val projection=moistureProjection(d)
        assertTrue(projection.template.sections.any{it.id=="incomplete-moisture" && it.fields.any{f->f.label.contains("НЕЗАВЕРШЁННЫЙ")}})
        assertEquals(d.attachments,projection.attachments)
        assertTrue(d.template.sections.none{it.id=="incomplete-moisture"})
    }
    @Test fun addressAndSavedInspectorAreRecognized(){
        val d=newMoisture("en").copy(siteText="Building\nAddress",inspectorText="Inspector")
        val issues=moistureExportIssues(d,"en")
        assertFalse(issues.contains(moistureLabels("en").getValue("site")))
        assertFalse(issues.contains(moistureLabels("en").getValue("inspector")))
    }
}
