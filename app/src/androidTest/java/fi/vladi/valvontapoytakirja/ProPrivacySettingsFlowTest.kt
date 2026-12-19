package fi.vladi.valvontapoytakirja

import android.app.Activity
import android.app.Instrumentation
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasData
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import org.hamcrest.Matchers.allOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProPrivacySettingsFlowTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun settingsShowsSeparateRussianPrivacyButtonsAndOpensProPolicy() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val language = context.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val guide = context.getSharedPreferences("tarkastus_guide_reminder", Context.MODE_PRIVATE)
        val previousLanguage = language.getString("ui_language", null)
        val previousGuide = guide.all["dont_show_again"] as? Boolean
        val policy = allOf(
            hasAction(Intent.ACTION_VIEW),
            hasData(Uri.parse("https://vladi.fi/tarkastus-pro/privacy/")),
        )
        AppLanguage.save(context, "ru")
        check(guide.edit().putBoolean("dont_show_again", true).commit())
        Intents.init()
        try {
            Intents.intending(policy).respondWith(Instrumentation.ActivityResult(Activity.RESULT_OK, null))
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(20_000) {
                    compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithTag("suite-management").performClick()
                compose.onNodeWithText("Настройки конфиденциальности рекламы").performScrollTo().assertExists()
                compose.onNodeWithText("Политика конфиденциальности").performScrollTo().assertIsEnabled().performClick()
                Intents.intended(policy)
            }
        } finally {
            Intents.release()
            language.edit().putString("ui_language", previousLanguage).commit()
            if (previousGuide == null) guide.edit().remove("dont_show_again").commit()
            else guide.edit().putBoolean("dont_show_again", previousGuide).commit()
        }
    }
}
