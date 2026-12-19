package fi.vladi.valvontapoytakirja

import android.content.Context
import android.content.res.Configuration
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import java.util.Locale
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProGroupRestoreLanguageTest {
    @Test fun groupRestoreConfirmationResolvesInAllPickerLocalesOnFinnishDevice() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val language = app.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val oldLanguage = language.getString("ui_language", null)
        val device = app.createConfigurationContext(Configuration(app.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("fi-FI"))
        })
        try {
            // MainActivity uses this same AppLanguage.wrap context for both backup confirmations.
            val rendered = AppLanguage.options.associate { (code, _) ->
                check(language.edit().putString("ui_language", code).commit())
                code to AppLanguage.wrap(device).getString(R.string.pro_group_restore_explanation)
            }
            assertEquals(25, rendered.size)
            assertEquals("No app locale should fall back to another locale's backup warning", 25, rendered.values.toSet().size)
            assertEquals("A group copy adds reports without replacing existing data. The import stops if any local record conflicts.", rendered["en"])
            assertTrue(rendered.getValue("da").startsWith("Når gruppens sikkerhedskopi gendannes"))
            assertTrue(rendered.getValue("de").contains("vorhandene Daten zu überschreiben"))
            assertTrue(rendered.getValue("fi").startsWith("Ryhmän kopion palauttaminen"))
        } finally {
            check(language.edit().putString("ui_language", oldLanguage).commit())
        }
    }
}
