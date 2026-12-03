package fi.vladi.valvontapoytakirja
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.pdfProgressText
import org.junit.Assert.*
import org.junit.Test
class PdfProgressTextTest {
    @Test fun all25LanguagesHaveLocalizedProgress(){
        val languages=AppLanguage.options.map{it.first}
        assertEquals(25,languages.size)
        for(lang in languages){
            val text=pdfProgressText(lang)
            assertTrue(lang,text.title.isNotBlank() && text.detail.isNotBlank() && text.error.isNotBlank())
            if(lang!="en") assertNotEquals(lang,pdfProgressText("en").title,text.title)
        }
    }
}
