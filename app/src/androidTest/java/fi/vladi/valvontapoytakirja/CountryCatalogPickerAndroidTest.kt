package fi.vladi.valvontapoytakirja

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CountryCatalogPickerAndroidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun pickerKeepsLegacyDefaultUntilExplicitSelectionAndSearchesOnlyCatalogCountries() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val previous = prefs.getString("ui_language", null)
        AppLanguage.save(context, "en")
        val selected = mutableStateOf("NL")
        try {
            compose.setContent {
                MaterialTheme { CountryPicker(selected.value, defaultSetting = true) { selected.value = it } }
            }
            val legacy = countryName("NL", "en") + " (NL)"
            val estonia = countryName("EE", "en") + " (EE)"
            compose.onNodeWithText("$legacy ▾").assertIsDisplayed().performClick()
            compose.onNodeWithText(countryWords("en")[1]).assertIsDisplayed()
            val search = compose.onNodeWithText(countryWords("en")[0] + " / ISO")
            search.performTextInput("NL")
            compose.onNodeWithText(legacy).assertDoesNotExist()
            compose.runOnIdle { assertEquals("NL", selected.value) }
            search.performTextReplacement("Viro")
            compose.onNodeWithText(estonia).assertIsDisplayed().performClick()
            compose.runOnIdle { assertEquals("EE", selected.value) }
            compose.onNodeWithText("$estonia ▾").performClick()
            compose.onNodeWithText(countryWords("en")[1]).performClick()
            compose.runOnIdle { assertEquals(MANUAL_COUNTRY, selected.value) }
        } finally {
            if (previous == null) prefs.edit().remove("ui_language").commit()
            else prefs.edit().putString("ui_language", previous).commit()
        }
    }
}
