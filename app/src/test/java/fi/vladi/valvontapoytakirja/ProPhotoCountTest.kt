package fi.vladi.valvontapoytakirja
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.valvontapoytakirja.model.InspectionReport
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import org.junit.Assert.*
import org.junit.Test
class ProPhotoCountTest {
    @Test fun oldReportsRetainNinePhotosAndNewCountSurvivesSerialization(){
        val json=Json{ignoreUnknownKeys=true}
        val legacy=json.decodeFromString<InspectionReport>("{}")
        assertEquals(9,legacy.photosPerPdfPage)
        assertEquals(6,json.decodeFromString<InspectionReport>(json.encodeToString(legacy.copy(photosPerPdfPage=6))).photosPerPdfPage)
    }
    @Test fun labelIsAvailableInAll25Languages(){
        val codes=AppLanguage.options.map{it.first}
        assertEquals(25,codes.size)
        for(code in codes)if(code!="en")assertNotEquals(code,proPhotoCountLabel("en"),proPhotoCountLabel(code))
    }
}
