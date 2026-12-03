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
}
