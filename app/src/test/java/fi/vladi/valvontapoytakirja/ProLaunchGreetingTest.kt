package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.AppLanguage
import org.junit.Assert.*
import org.junit.Test

class ProLaunchGreetingTest {
    @Test fun siteTimeBoundariesAndName() {
        assertEquals(2500L, ProLaunchGreeting.DURATION_MS)
        assertEquals("Good evening", ProLaunchGreeting.message("en", 4, ""))
        assertEquals("Доброе утро, Влад", ProLaunchGreeting.message("ru", 5, "  Влад Вастсенко  "))
        assertEquals("Hyvää huomenta", ProLaunchGreeting.message("fi", 11, ""))
        assertEquals("Good afternoon", ProLaunchGreeting.message("en", 12, ""))
        assertEquals("Good afternoon", ProLaunchGreeting.message("en", 17, ""))
        assertEquals("Good evening", ProLaunchGreeting.message("en", 18, ""))
        assertEquals("Good evening", ProLaunchGreeting.message("en", 23, "A\nB"))
    }

    @Test fun allCurrentAndPendingDutchLocalesHaveGreetings() {
        assertEquals(AppLanguage.supported + setOf("nl", "is"), ProLaunchGreeting.languages)
        for (locale in AppLanguage.supported) {
            for (hour in listOf(7, 14, 19)) {
                val text = ProLaunchGreeting.message(locale, hour, "")
                assertTrue(text.isNotBlank())
                if (locale != "en") assertNotEquals(ProLaunchGreeting.message("en", hour, ""), text)
            }
        }
        assertEquals("Goedenavond", ProLaunchGreeting.message("nl", 18, ""))
    }

    @Test fun freshInstallAndRecreationDoNotStartNewTimer() {
        val now = 5_000L
        assertFalse(ProLaunchGreeting.shouldShow(false, false, 0, now))
        assertTrue(ProLaunchGreeting.shouldShow(true, false, 0, now))
        assertFalse(ProLaunchGreeting.shouldShow(true, true, 0, now))
        assertTrue(ProLaunchGreeting.shouldShow(true, true, 6_000, now))
        assertFalse(ProLaunchGreeting.shouldShow(true, true, 5_000, now))
        assertFalse(ProLaunchGreeting.shouldShow(true, true, 90_000, now))
    }
}
