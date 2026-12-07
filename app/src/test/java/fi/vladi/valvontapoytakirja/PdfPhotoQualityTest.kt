package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.pdf.PdfPhotoQuality
import fi.vladi.tarkastuspoytakirja.pdf.pdfOutputLabels
import org.junit.Assert.*
import org.junit.Test

class PdfPhotoQualityTest {
    @Test fun ordinaryMatchesActualSlotAndNeverUpscales(){
        assertEquals(1200 to 600,PdfPhotoQuality.ORDINARY.rasterSize(2400,1200,200f,100f))
        assertEquals(600 to 1200,PdfPhotoQuality.ORDINARY.rasterSize(1200,2400,100f,200f))
        assertEquals(2400 to 1200,PdfPhotoQuality.ORDINARY.rasterSize(2400,1200,480f,240f))
        assertEquals(48 to 24,PdfPhotoQuality.ORDINARY.rasterSize(48,24,200f,100f))
        assertEquals(2400 to 1200,PdfPhotoQuality.ORDINARY.rasterSize(2400,1200,Float.NaN,100f))
    }

    @Test fun highUsesPreviousRasterDimensions(){
        assertEquals(2400 to 1200,PdfPhotoQuality.HIGH.rasterSize(2400,1200,123f,62f))
    }

    @Test fun everyActiveLocaleHasQualityLabels(){
        for(lang in "en fi ru et sv nb da de fr es it pl lt lv nl pt cs sk hu ro bg hr sl el uk is".split(" ")){
            val labels=pdfOutputLabels(lang)
            assertTrue(labels.title.isNotBlank())
            assertNotEquals(labels.ordinary,labels.high)
            if(lang!="en")assertNotEquals(pdfOutputLabels("en"),labels)
        }
    }
}
