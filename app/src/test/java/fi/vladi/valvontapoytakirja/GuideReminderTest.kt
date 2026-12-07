package fi.vladi.valvontapoytakirja

import android.content.Context
import fi.vladi.tarkastuspoytakirja.AppLanguage
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class GuideReminderTest {
    @Test
    fun allSupportedLanguagesHaveCompleteGuideReminderLabels() {
        val complete=guideReminderTranslations+pendingGuideAndCatalogLabels.mapValues{it.value.reminder}
        assertEquals(AppLanguage.supported, complete.keys)
        assertEquals(25, complete.size)
        complete.values.forEach {
            assertTrue(listOf(it.title, it.message, it.open, it.dontShowAgain, it.proceed, it.linkError).all(String::isNotBlank))
        }
        assertEquals("https://vladi.fi/tarkastus/pro/manual/", USER_GUIDE_URL)
    }

    @Test
    fun onlyExplicitOptOutSuppressesReminderOnNextLaunch() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("tarkastus_guide_reminder", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        try {
            assertFalse(GuideReminderPreferences.isSuppressed(context))
            assertFalse(GuideReminderPreferences.alreadyIntroduced(context))
            GuideReminderPreferences.continueAfterReminder(context, false)
            assertFalse(GuideReminderPreferences.isSuppressed(context))
            assertFalse(GuideReminderPreferences.alreadyIntroduced(context))
            GuideReminderPreferences.continueAfterReminder(context, true)
            assertTrue(GuideReminderPreferences.isSuppressed(context))
            GuideReminderPreferences.continueAfterReminder(context, false)
            assertTrue(GuideReminderPreferences.isSuppressed(context))
            assertTrue(GuideReminderPreferences.alreadyIntroduced(context))

            prefs.edit().clear().putBoolean("startup_guide_acknowledged", true).commit()
            assertFalse(GuideReminderPreferences.isSuppressed(context))
            assertTrue(GuideReminderPreferences.alreadyIntroduced(context))
        } finally {
            prefs.edit().clear().commit()
        }
    }
}
