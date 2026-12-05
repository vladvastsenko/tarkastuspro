package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.reportCollectionLabels
import org.junit.Assert.*
import org.junit.Test

class ProReportCollectionTest {
    @Test fun siteIdentityIsNotConfusedAcrossCustomers(){
        assertEquals(proCollectionKey("c","s","old","old","v:1"),proCollectionKey("c","s","new","new","m:1"))
        assertNotEquals(proCollectionKey("c","s","same","same","v:1"),proCollectionKey("d","s","same","same","m:1"))
        assertEquals(proCollectionKey("","","  Customer ","  Site ","v:1"),proCollectionKey("","","customer","site","m:1"))
        assertNotEquals(proCollectionKey("","","","site","v:1"),proCollectionKey("","","","site","m:1"))
        assertNotEquals(proCollectionKey("c","","customer","site","v:1"),proCollectionKey("c","","customer","site","m:1"))
    }
    @Test fun manualSiteIdentityUsesSameFormatAcrossEditors(){
        assertEquals("Building A · Street 1",proCollectionSiteLabel("Building A","Street 1"))
        assertEquals("Street 1",proCollectionSiteLabel("Street 1","Street 1"))
        val d=newFireDocument("en").let{it.copy(values=it.values+mapOf("project/site" to "Building A","project/address" to "Street 1","project/customer" to "Customer"),siteText="Building A\nStreet 1",customerText="Customer")}
        val custom=proCollectionSiteLabel(proPartyValue(d,"site"),proPartyValue(d,"address"))
        assertEquals(proCollectionKey("","","Customer",proCollectionSiteLabel("Building A","Street 1"),"v:1"),
            proCollectionKey("","",proPartyValue(d,"customer"),custom,"f:1"))
        assertNotEquals(proCollectionKey("","","Customer",custom,"v:1"),proCollectionKey("","","Customer",proCollectionSiteLabel("Building A","Street 2"),"f:1"))
    }
    @Test fun indexPagesAccountForAllReportPages(){
        assertEquals(listOf(3,5,8),proCollectionStartPages(listOf(2,3,1)))
        val starts=proCollectionStartPages(List(17){1})
        assertEquals(4,starts.first())
        assertEquals(20,starts.last())
    }
    @Test fun all25LanguagesHavePackageLabels(){
        val codes=AppLanguage.options.map{it.first}
        assertEquals(25,codes.size)
        for(code in codes)if(code!="en")assertNotEquals(code,reportCollectionLabels("en").bundle,reportCollectionLabels(code).bundle)
    }

    @Test fun allThreeReportTypesAtSameAddressAreGroupedEvenWithDifferentEntryMethods(){
        fun wet(id:String,customer:String,address:String,siteId:String="",customerId:String="")=
            ProCollectionItem("v:"+id,"Wet","",customer,address,ProCollectionKey("old",id),
                valvonta=fi.vladi.valvontapoytakirja.model.InspectionReport(customerName=customer,siteAddress=address,siteName="Building A",customerId=customerId,siteId=siteId))
        fun custom(id:String,fire:Boolean,customer:String,address:String)=ProCollectionItem((if(fire)"f:" else "m:")+id,"Custom","",customer,address,ProCollectionKey("old",id),
            custom=(if(fire)newFireDocument("en")else newMoisture("en")).let{it.copy(values=it.values+mapOf("project/customer" to customer,"project/address" to address,"project/site" to address))})
        val items=listOf(wet("1","Customer","Street 1","site","customer"),
            custom("2",true,"customer"," street  1 "),custom("3",false,"","Street 1"),custom("4",false,"Customer","Street 2"))
        val grouped=groupProCollectionItems(items).associateBy{it.id}
        assertEquals(grouped.getValue("v:1").key,grouped.getValue("f:2").key)
        assertEquals(grouped.getValue("v:1").key,grouped.getValue("m:3").key)
        assertNotEquals(grouped.getValue("v:1").key,grouped.getValue("m:4").key)
        val ambiguous=groupProCollectionItems(items+wet("5","Another customer","Street 1","another","another"))
        assertEquals(1,ambiguous.count{it.key==ambiguous.first{r->r.id=="m:3"}.key})
    }

    @Test fun freeformSharesObjectWithSpecializedReports(){
        val v=fi.vladi.valvontapoytakirja.model.InspectionReport(customerId="customer",siteId="site",customerName="Customer",siteAddress="Street 1")
        val f=fi.vladi.tarkastuspoytakirja.model.InspectionReport(reportType="freeform",customerName="Customer",siteAddress="Street 1",countryCode="EE")
        val key=ProCollectionKey("old","old")
        val items=groupProCollectionItems(listOf(
            ProCollectionItem("v:1","Wet","","Customer","Street 1",key,valvonta=v),
            ProCollectionItem("free:2","Free","","Customer","Street 1",key,freeform=f),
            ProCollectionItem("free:3","Other","","Customer","Street 2",key,freeform=f.copy(siteAddress="Street 2"))))
        val byId=items.associateBy{it.id}
        assertEquals(byId.getValue("v:1").key,byId.getValue("free:2").key)
        assertNotEquals(byId.getValue("v:1").key,byId.getValue("free:3").key)
    }
    @Test fun sameStoredSiteAcrossFourEditorsIgnoresHistoricalCountryAndTitleButNotConflictingIds(){
        val tmp=ProCollectionKey("old","old")
        fun free(id:String,customerId:String,siteId:String,country:String)=ProCollectionItem(
            "free:"+id,"Same title","", "Customer","Street 1",tmp,
            freeform=fi.vladi.tarkastuspoytakirja.model.InspectionReport(
                reportType="freeform",customerName="Customer",siteName="Old label",siteAddress="Street 1",
                customerId=customerId,siteId=siteId,countryCode=country))
        val wet=ProCollectionItem("v:same","Same title","","Customer","Street 1",tmp,
            valvonta=fi.vladi.valvontapoytakirja.model.InspectionReport(customerId="customer",siteId="site",
                customerName="Customer",siteName="Old label",siteAddress="Street 1",countryProfile=newCountrySnapshot("FI","waterproofing")))
        val fire=ProCollectionItem("f:same","Same title","","Customer","Street 1",tmp,
            custom=newFireDocument("en").copy(customerId="customer",siteId="site",countryProfile=newCountrySnapshot("SE","fire")))
        val moisture=ProCollectionItem("m:same","Same title","","Customer","Street 1",tmp,
            custom=newMoisture("en").copy(customerId="customer",siteId="site",countryProfile=newCountrySnapshot("EE","moisture")))
        val unlinked=free("unlinked","","","SE")
        val selected=listOf(wet,fire,moisture,free("same","customer","site","EE"))
        val grouped=groupProCollectionItems(selected+listOf(
            free("siteOnly","","site","DE"),free("other","customer","other-site","FI"),
            free("wrongOwner","other-customer","site","FI"),unlinked)).associateBy{it.id}
        val key=grouped.getValue(wet.id).key
        selected.forEach{assertEquals(it.id,key,grouped.getValue(it.id).key)}
        assertNotEquals(key,grouped.getValue("free:other").key)
        assertNotEquals(key,grouped.getValue("free:wrongOwner").key)
        assertNotEquals(key,grouped.getValue(unlinked.id).key)
        // Without conflicting customer groups, the unique saved site ID on its own is enough.
        val knownSiteOnly=groupProCollectionItems(selected+free("siteOnly","","site","DE"))
        assertEquals(1,knownSiteOnly.map{it.key}.distinct().size)
    }
    @Test fun legacyFreeformJsonAndNewSettingsAreCompatible(){
        val json=kotlinx.serialization.json.Json{ignoreUnknownKeys=true}
        val old=json.decodeFromString<fi.vladi.tarkastuspoytakirja.model.InspectionReport>("""{"reportType":"freeform"}""")
        assertEquals("",old.countryCode)
        assertNull(old.photosPerPdfPage)
        val updated=old.copy(countryCode="EE",photosPerPdfPage=6,installer="Installer")
        assertEquals(updated,json.decodeFromString<fi.vladi.tarkastuspoytakirja.model.InspectionReport>(json.encodeToString(fi.vladi.tarkastuspoytakirja.model.InspectionReport.serializer(),updated)))
    }
}
