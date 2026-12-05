package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.AppLanguage
import org.junit.Assert.*
import org.junit.Test

class EuropeanLanguageDraftsTest {
    @Test fun all25LocalesAreSelectableAfterResourceValidation(){
        val expected=setOf("pt","cs","ro","hu","el","sk","bg","hr","sl","uk","is")
        assertEquals(expected,pendingEuropeanLanguageNames.keys)
        assertEquals(expected,pendingEuropeanLanguageFlags.keys)
        val original=setOf("en","fi","sv","nb","da","et","lv","lt","ru","fr","es","it","de","pl")
        assertEquals(original+expected,AppLanguage.supported)
        assertEquals(25,AppLanguage.options.size)
        for(code in expected){
            assertEquals(pendingEuropeanLanguageNames.getValue(code),AppLanguage.label(code))
            assertEquals(pendingEuropeanLanguageFlags.getValue(code)+" "+pendingEuropeanLanguageNames.getValue(code),AppLanguage.flaggedLabel(code))
        }
    }

    @Test fun everyStagedDictionaryHasAllFields(){
        val expected=pendingEuropeanLanguageNames.keys
        val dictionaries=listOf(
            Triple(pendingCountryTranslations,countryWords("en").size,expected),
            Triple(pendingCustomTranslations,customLabels("en").size,expected+"nl"),
            Triple(pendingFireTranslations,fireLabelKeys.size,expected+"nl"),
            Triple(pendingMoistureTranslations,moistureKeys.size,expected+"nl")
        )
        for((dictionary,fieldCount,expectedLanguages) in dictionaries){
            assertEquals(expectedLanguages,dictionary.keys)
            for((locale,row) in dictionary){
                val fields=row.split("|")
                assertEquals(locale,fieldCount,fields.size)
                assertTrue(locale,fields.all{it.isNotBlank()})
            }
        }
        for(locale in expected+"nl"){
            val fire=fireLabelKeys.zip(pendingFireTranslations.getValue(locale).split("|")).toMap()
            val moisture=moistureKeys.zip(pendingMoistureTranslations.getValue(locale).split("|")).toMap()
            assertTrue(locale,fire.getValue("requiredEi").contains("EI"))
            assertTrue(locale,fire.getValue("documentedEi").contains("EI"))
            assertEquals("CM-%",moisture.getValue("cmPct"))
            assertTrue(locale,moisture.getValue("strict").contains("<"))
            assertTrue(locale,moisture.getValue("inclusive").contains("≤"))
            assertTrue(locale,moisture.getValue("rbkFinal").contains("RBK"))
            assertTrue(locale,moisture.getValue("rbkNotice").contains("RBK"))
            assertNotEquals(moisture.getValue("dryMassPct"),moisture.getValue("cmPct"))
        }
    }

    @Test fun supplementaryDraftsCoverStableKeysAndGuideFields(){
        val locales=pendingEuropeanLanguageNames.keys
        val withDutch = locales+"nl"
        assertEquals(withDutch,pendingGuideAndCatalogLabels.keys)
        assertEquals(locales,pendingInspectionDictionaries.keys)
        val expected=mapOf(
            "ReportTypes" to setOf("waterproofing","inspection","defects","handover","warranty","visit","supervision","freeform","custom"),
            "PhotoCategories" to setOf("category","","before","after"),
            "MeasurementLabels" to setOf("heading","parameter","value","unit","limit","add"),
            "ChecklistLabels" to setOf("heading","item","add","result","none","pass","fail","na"),
            "FollowUpLabels" to setOf("details","status","priority","responsible","due","recheck","open","progress","resolved","verified","low","normal","high","urgent","none","clear")
        )
        for(locale in withDutch){
            val labels=pendingGuideAndCatalogLabels.getValue(locale)
            val reminder=labels.reminder
            assertTrue(locale,listOf(reminder.title,reminder.message,reminder.open,reminder.dontShowAgain,
                reminder.proceed,reminder.linkError,labels.fullGuide,labels.quickGuide,labels.foilAdhesive,labels.materialReview).all{it.isNotBlank()})
        }
        for(locale in locales){
            val groups=pendingInspectionDictionaries.getValue(locale)
            assertEquals(expected.keys,groups.keys)
            for((name,keys) in expected){
                assertEquals(locale+" "+name,keys,groups.getValue(name).keys)
                assertTrue(groups.getValue(name).values.all{it.isNotBlank()})
            }
        }
        assertEquals(withDutch,pendingPdfCaptionsByLanguage.keys)
        assertEquals(withDutch,pendingUserGuidesByLanguage.keys)
        for(locale in withDutch){
            val captions=pendingPdfCaptionsByLanguage.getValue(locale)
            assertEquals(locale,pendingPortuguesePdfCaptions.keys,captions.keys)
            assertTrue(locale,captions.values.all{it.isNotBlank()})
            val sections=pendingUserGuidesByLanguage.getValue(locale).lines().filter{it.isNotBlank()}
            assertEquals(locale,21,sections.size)
            assertTrue(locale,sections.all{it.split("|").let{parts->parts.size==2 && parts.all{part->part.isNotBlank()}}})
        }
        assertEquals(89,pendingPortuguesePdfCaptions.size)
        assertTrue(pendingPortuguesePdfCaptions.values.all{it.isNotBlank()})
        assertTrue(pendingPortuguesePdfCaptions.getValue("Kuivakalvo").contains("seca"))
        assertEquals(21,pendingPortugueseUserGuide.lines().filter{it.isNotBlank()}.size)
        assertTrue(pendingPortugueseUserGuide.lines().filter{it.isNotBlank()}.all{it.split("|").size==2})
    }

    @Test fun activeEuropeanLocaleLookupUsesRealTranslations(){
        for(locale in pendingEuropeanLanguageNames.keys){
            assertEquals(locale,pendingCountryTranslations.getValue(locale).split("|"),countryWords(locale))
            assertEquals(locale,pendingCustomTranslations.getValue(locale).split("|"),customLabels(locale))
            assertEquals(locale,fireLabelKeys.zip(pendingFireTranslations.getValue(locale).split("|")).toMap(),fireLabels(locale))
            assertEquals(locale,moistureKeys.zip(pendingMoistureTranslations.getValue(locale).split("|")).toMap(),moistureLabels(locale))
            val groups=pendingInspectionDictionaries.getValue(locale)
            assertEquals(groups.getValue("ReportTypes").getValue("inspection"),fi.vladi.tarkastuspoytakirja.model.ReportTypes.title("inspection",locale))
            assertEquals(groups.getValue("PhotoCategories").getValue(""),fi.vladi.tarkastuspoytakirja.model.PhotoCategories.text("",locale))
            assertEquals(groups.getValue("MeasurementLabels").getValue("unit"),fi.vladi.tarkastuspoytakirja.model.MeasurementLabels.text("unit",locale))
            assertEquals(groups.getValue("ChecklistLabels").getValue("pass"),fi.vladi.tarkastuspoytakirja.model.ChecklistLabels.text("pass",locale))
            assertEquals(groups.getValue("FollowUpLabels").getValue("verified"),fi.vladi.tarkastuspoytakirja.model.FollowUpLabels.text("verified",locale))
            val captions=pendingPdfCaptionsByLanguage.getValue(locale)
            for((key,value) in captions)assertEquals(locale+" "+key,value,fi.vladi.valvontapoytakirja.pdf.PdfLabels(locale).text(key))
            assertEquals("Custom product 123",fi.vladi.valvontapoytakirja.pdf.ProductDisplay.name("Custom product 123",locale))
            val translated=fi.vladi.valvontapoytakirja.pdf.ProductDisplay.name("Kiilto TEST Saniteettisilikoni",locale)
            assertTrue(locale,translated.startsWith("Kiilto TEST "))
            assertFalse(locale,translated.endsWith("Saniteettisilikoni"))
            assertTrue(locale,localBackupLabels(locale).all{it.isNotBlank()})
            val plan=fi.vladi.tarkastuspoytakirja.plans.planLabels(locale)
            assertTrue(locale,plan.error.contains("50 MB"))
            assertNotEquals("Add plan",plan.add)
            assertEquals(pendingGuideAndCatalogLabels.getValue(locale).materialReview,localWetReviewNotice(locale))
        }
    }

    @Test fun newSnapshotsRetainAll25NoteTranslations(){
        val languages=AppLanguage.supported+pendingEuropeanLanguageNames.keys
        assertEquals(25,languages.size)
        assertEquals(countryReferenceNotes.keys,pendingCountryReferenceNotes.keys)
        for((key,notes) in pendingCountryReferenceNotes){
            assertEquals(key,pendingEuropeanLanguageNames.keys,notes.keys)
            assertTrue(key,notes.values.all{it.isNotBlank()})
        }
        val snapshot=newCountrySnapshot("DE","waterproofing")
        for(ref in snapshot.references.filter{it.notes.isNotEmpty()}){
            assertEquals(languages,ref.notes.keys)
        }
        for(locale in pendingEuropeanLanguageNames.keys){
            val lines=countrySummary(snapshot,locale)
            assertTrue(locale,lines.contains(pendingCountryReferenceNotes.getValue("deDispersionWall").getValue(locale)))
            assertTrue(locale,lines.contains(pendingCountryReferenceNotes.getValue("deArdexS1").getValue(locale)))
        }
    }
}
