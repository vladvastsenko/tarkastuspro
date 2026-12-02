package fi.vladi.valvontapoytakirja

import android.content.res.Configuration
import java.util.Locale
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import fi.vladi.tarkastuspoytakirja.R as SharedR

@RunWith(RobolectricTestRunner::class)
class EuropeanResourcesTest {
    @Test fun allPreparedLocaleResourcesResolveInAndroid(){
        val context=RuntimeEnvironment.getApplication()
        fun localized(code:String)=context.createConfigurationContext(Configuration(context.resources.configuration).apply{
            setLocale(Locale.forLanguageTag(code))
        })
        val en=localized("en")
        val ids=listOf(R.string.back,R.string.language,R.string.cloud_date_missing,SharedR.string.ui_back_plain,SharedR.string.loc_site_parties)
        for(code in pendingEuropeanLanguageNames.keys){
            val resources=localized(code)
            assertEquals(code,resources.resources.configuration.locales[0].language)
            for(id in ids)assertTrue(code+" "+id,resources.getString(id).isNotBlank())
            assertNotEquals(code,en.getString(R.string.back),resources.getString(R.string.back))
            assertNotEquals(code,en.getString(SharedR.string.ui_back_plain),resources.getString(SharedR.string.ui_back_plain))
        }
    }

    @Test fun activeLanguageCanBeSavedAndRestoredIndependentlyOfReportCountry(){
        val context=RuntimeEnvironment.getApplication()
        val prefs=context.getSharedPreferences("tarkastus_cloud_language",android.content.Context.MODE_PRIVATE)
        val old=prefs.getString("ui_language",null)
        val profile=newCountrySnapshot("FI","moisture")
        try {
            for(code in fi.vladi.tarkastuspoytakirja.AppLanguage.supported){
                fi.vladi.tarkastuspoytakirja.AppLanguage.save(context,code)
                assertEquals(code,fi.vladi.tarkastuspoytakirja.AppLanguage.selected(context))
                assertEquals(code,fi.vladi.tarkastuspoytakirja.AppLanguage.wrap(context).resources.configuration.locales[0].language)
                assertEquals("FI",profile.countryCode)
            }
        }finally{
            prefs.edit().apply{if(old==null)remove("ui_language")else putString("ui_language",old)}.commit()
        }
    }

    @Test fun additionalUserFacingTextHasNoEnglishFallback(){
        val expected=pendingEuropeanLanguageNames.keys
        assertTrue(adPrivacyUnavailable.keys.containsAll(expected))
        for(code in expected){
            assertEquals(6,recoveryLabels(code).size)
            assertNotEquals(recoveryLabels("en"),recoveryLabels(code))
            for(state in SubscriptionState.entries)
                assertNotEquals(code+" "+state,subscriptionLabel("en",state),subscriptionLabel(code,state))
            assertNotEquals(premiumTerms("en"),premiumTerms(code))
        }
    }
}
