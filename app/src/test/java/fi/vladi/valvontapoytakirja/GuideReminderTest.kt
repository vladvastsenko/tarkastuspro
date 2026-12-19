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
    fun webGuideOpensInTheSelectedSupportedLanguage() {
        AppLanguage.supported.forEach { language ->
            assertEquals("$USER_GUIDE_URL?lang=$language", userGuideUrl(language))
        }
        assertEquals("$USER_GUIDE_URL?lang=en", userGuideUrl("invalid&lang=fi"))
    }

    @Test
    fun localizedOfflineGuidesDoNotReuseFinnishReportTitles() {
        val guides = UserGuideTexts.content + pendingUserGuidesByLanguage
        assertEquals(AppLanguage.supported, guides.keys)
        val finnishTitles = Regex(
            "valvontap(?:öy|oy)t[aä]kirja|palokatkop(?:öy|oy)t[aä]kirja|kosteusraportti",
            RegexOption.IGNORE_CASE
        )
        guides.filterKeys { it != "fi" }.forEach { (language, guide) ->
            assertFalse(language, finnishTitles.containsMatchIn(guide))
        }
        UserGuideTexts.content.forEach { (language, guide) ->
            val headings = guide.lineSequence().map { it.substringBefore('|') }.toList()
            assertTrue(language, fireText(language, "title") in headings)
            assertTrue(language, moistureLabels(language).getValue("title") in headings)
        }
        assertFalse(proPersonalToolsGuide("ru").contains("В Free"))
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
