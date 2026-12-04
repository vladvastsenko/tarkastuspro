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

    @Test fun personalInspectorSignatureIsUsedWithoutReenteringIt(){
        val settings=AppSettings(inspectorName="Inspector",inspectorCertificateNumber="CERT-1",signatureImagePath="personal.png")
        val d=newFireDocument("en")
        val created=withProDefaultInspector(d,settings)
        assertEquals("personal.png",proReportInspector(created,settings,emptyList()).imagePath)
        assertEquals("personal.png",proReportInspector(newMoisture("en"),settings,emptyList()).imagePath)
        assertEquals("",proReportInspector(created,settings.copy(inspectorName="Different person"),emptyList()).imagePath)
        assertEquals("Inspector",proReportInspector(created,settings.copy(inspectorName="Different person"),emptyList()).details.substringBefore('\n'))
    }
    @Test fun singleSavedInspectorUsesOwnSignatureRatherThanGlobalSignature(){
        val settings=AppSettings(inspectorName="Global",signatureImagePath="global.png")
        val inspector=fi.vladi.valvontapoytakirja.model.InspectorProfile(name="Inspector",signatureImagePath="profile.png")
        val d=withProDefaultInspector(newMoisture("en"),settings,inspector)
        assertEquals(inspector.id,d.inspectorId)
        assertEquals("profile.png",proReportInspector(d,settings,listOf(inspector)).imagePath)
        assertEquals("",proReportInspector(d,settings,emptyList()).imagePath)
    }
    @Test fun aRecordedInspectorGetsHisSignatureFromAnUnambiguousProfile() {
        val first=fi.vladi.valvontapoytakirja.model.InspectorProfile(name="Inspector",certificateNumber="1",signatureImagePath="right.png")
        val second=first.copy(id="other",certificateNumber="2",signatureImagePath="wrong.png")
        val d=newFireDocument("en").let{it.copy(values=it.values+("project/inspector" to "inspector"))}
        assertEquals("",proReportInspector(d,AppSettings(),listOf(first,second)).imagePath)
        assertEquals("right.png",proReportInspector(d.copy(values=d.values+("project/certificate" to "1")),AppSettings(),listOf(first,second)).imagePath)
        assertEquals("",proReportInspector(d.copy(inspectorId="missing"),AppSettings(),listOf(first)).imagePath)
    }

    @Test fun countryChangeResetsApprovalButKeepsPersonalSettingsSignature(){
        val d=fi.vladi.valvontapoytakirja.model.InspectionReport(settingsSnapshotCreated=true,
            signatureImagePath="personal.png",inspectionResult="HYVÄKSYTTY",countryProfile=newCountrySnapshot("FI","waterproofing"))
        val next=changeValvontaCountry(d,newCountrySnapshot("EE","waterproofing"))
        assertEquals("personal.png",next.signatureImagePath)
        assertEquals("",next.inspectionResult)
    }
}
