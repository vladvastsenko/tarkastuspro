package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.model.AppSettings
import org.junit.Assert.*
import org.junit.Test

class ProSharedFieldsTest{
    @Test fun changingAddressDoesNotReplaceSiteName(){
        val d=newFireDocument("en").copy(customerId="customer",siteId="site",siteText="Building A\nOld address",values=newFireDocument("en").values+mapOf("project/site" to "Building A","project/address" to "Old address"))
        val next=proPartyEdit(d,"address","New address")
        assertEquals("Building A",proPartyValue(next,"site"))
        assertEquals("New address",proPartyValue(next,"address"))
        assertEquals("",next.siteId)
        assertEquals("customer",next.customerId)
    }
    @Test fun defaultInspectorOnlyFillsMissingIdentity(){
        val settings=AppSettings(inspectorName="Inspector",inspectorCertificateNumber="CERT-1",inspectorEmail="test@example.com")
        val d=newMoisture("en")
        val next=withProDefaultInspector(d,settings)
        assertTrue(proPartyValue(next,"inspector").contains("Inspector"))
        assertEquals("CERT-1",next.values["project/certificate"])
        assertEquals(next,withProDefaultInspector(next,settings.copy(inspectorName="Other")))
    }
    @Test fun changingCaptionIsEvidenceChange(){
        val field="point/photos"
        val d=CustomDocument(attachments=mapOf(field to listOf("photo.png")))
        val next=setProPhotoCaption(d,field,"photo.png","New caption")
        assertTrue(proPhotoEvidenceChanged(d,next,field))
        assertFalse(proPhotoEvidenceChanged(next,next,field))
        assertEquals("",proPhotoCaption(setProPhotos(next,field,emptyList()),field,"photo.png"))
    }
}
