package fi.vladi.valvontapoytakirja

import android.content.Context
import android.content.res.Resources
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProLanguagePickerTest {
    @get:Rule val compose = createEmptyComposeRule()


    // Pinned review fixtures, independent of Android's runtime resource lookup.
    // These visible settings strings distinguish locales even when individual words are shared.
    private data class Labels(val title: String, val guide: String, val biometric: String, val language: String)

    private val expected = linkedMapOf(
        "en" to Labels("Settings and synchronization", "User guide", "Biometric lock", "Language"),
        "fi" to Labels("Asetukset ja synkronointi", "Käyttöohje", "Biometrinen lukitus", "Kieli"),
        "sv" to Labels("Inställningar och synkronisering", "Användarhandbok", "Biometriskt lås", "Språk"),
        "nb" to Labels("Innstillinger og synkronisering", "Brukerveiledning", "Biometrisk lås", "Språk"),
        "da" to Labels("Indstillinger og synkronisering", "Brugervejledning", "Biometrisk lås", "Sprog"),
        "et" to Labels("Seaded ja sünkroonimine", "Kasutusjuhend", "Biomeetriline lukustus", "Keel"),
        "lv" to Labels("Iestatījumi un sinhronizācija", "Lietotāja rokasgrāmata", "Biometriskā bloķēšana", "Valoda"),
        "lt" to Labels("Nustatymai ir sinchronizavimas", "Naudotojo vadovas", "Biometrinis užraktas", "Kalba"),
        "ru" to Labels("Настройки и синхронизация", "Инструкция пользователя", "Биометрическая защита", "Язык"),
        "fr" to Labels("Paramètres et synchronisation", "Guide utilisateur", "Verrouillage biométrique", "Langue"),
        "es" to Labels("Ajustes y sincronización", "Guía del usuario", "Bloqueo biométrico", "Idioma"),
        "it" to Labels("Impostazioni e sincronizzazione", "Guida utente", "Blocco biometrico", "Lingua"),
        "de" to Labels("Einstellungen und Synchronisierung", "Benutzerhandbuch", "Biometrische Sperre", "Sprache"),
        "pl" to Labels("Ustawienia i synchronizacja", "Instrukcja obsługi", "Blokada biometryczna", "Język"),
        "pt" to Labels("Definições e sincronização", "Manual do utilizador", "Bloqueio biométrico", "Idioma"),
        "cs" to Labels("Nastavení a synchronizace", "Uživatelská příručka", "Biometrický zámek", "Jazyk"),
        "ro" to Labels("Setări și sincronizare", "Ghidul utilizatorului", "Blocare biometrică", "Limbă"),
        "hu" to Labels("Beállítások és szinkronizálás", "Használati útmutató", "Biometrikus zárolás", "Nyelv"),
        "el" to Labels("Ρυθμίσεις και συγχρονισμός", "Οδηγός χρήσης", "Βιομετρικό κλείδωμα", "Γλώσσα"),
        "sk" to Labels("Nastavenia a synchronizácia", "Používateľská príručka", "Biometrický zámok", "Jazyk"),
        "bg" to Labels("Настройки и синхронизиране", "Ръководство за потребителя", "Биометрично заключване", "Език"),
        "hr" to Labels("Postavke i sinkronizacija", "Korisnički priručnik", "Biometrijsko zaključavanje", "Jezik"),
        "sl" to Labels("Nastavitve in sinhronizacija", "Uporabniški priročnik", "Biometrično zaklepanje", "Jezik"),
        "uk" to Labels("Налаштування й синхронізація", "Посібник користувача", "Біометричне блокування", "Мова"),
        "is" to Labels("Stillingar og samstilling", "Notendahandbók", "Líffræðileg læsing", "Tungumál")
    )

    @Test fun firstLaunchSuggestionsUseSupportedLanguagesAndBokmalAlias() {
        check(AppLanguage.suggestedForFirstLaunch(Locale.forLanguageTag("fi-FI")) == "fi")
        check(AppLanguage.suggestedForFirstLaunch(Locale.forLanguageTag("ru-RU")) == "ru")
        check(AppLanguage.suggestedForFirstLaunch(Locale.forLanguageTag("nb-NO")) == "nb")
        check(AppLanguage.suggestedForFirstLaunch(Locale.forLanguageTag("no-NO")) == "nb")
        check(AppLanguage.suggestedForFirstLaunch(Locale.forLanguageTag("ja-JP")) == "en")
    }

    @Test fun firstLaunchSuggestsPhoneLanguageButKeepsManualChoiceAfterRestart() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val language = context.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val guide = context.getSharedPreferences("tarkastus_guide_reminder", Context.MODE_PRIVATE)
        val oldLanguage = language.getString("ui_language", null)
        val oldGuide = guide.all["dont_show_again"] as? Boolean
        val systemLanguage = Resources.getSystem().configuration.locales[0].language
        val suggestion = when (systemLanguage) {
            "no" -> "nb"
            in expected.keys -> systemLanguage
            else -> "en"
        }
        val manual = if (suggestion == "fi") "en" else "fi"
        check(language.edit().remove("ui_language").commit())
        check(guide.edit().putBoolean("dont_show_again", true).commit())
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                val picker = compose.onNodeWithText(AppLanguage.flaggedLabel(suggestion) + " ▾")
                picker.assertExists()
                check(!AppLanguage.hasSelection(context)) { "Suggestion was saved before confirmation" }
                picker.performClick()
                compose.onNodeWithText(AppLanguage.flaggedLabel(manual)).performScrollTo().performClick()
                compose.onNodeWithText(AppLanguage.flaggedLabel(manual) + " ▾").assertExists()
                compose.onNodeWithText(if (manual == "fi") "Jatka" else "Continue").performClick()
                compose.waitUntil(20_000) { AppLanguage.hasSelection(context) }
                check(AppLanguage.selected(context) == manual)
            }
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(20_000) {
                    compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty()
                }
                check(AppLanguage.selected(context) == manual)
                compose.onNodeWithText(AppLanguage.flaggedLabel(suggestion) + " ▾").assertDoesNotExist()
            }
        } finally {
            check(language.edit().putString("ui_language", oldLanguage).commit())
            check(guide.edit().apply {
                if (oldGuide == null) remove("dont_show_again") else putBoolean("dont_show_again", oldGuide)
            }.commit())
        }
    }

    @Test fun everyPickerLanguageUpdatesVisibleNativeLabels() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val language = context.getSharedPreferences("tarkastus_cloud_language", Context.MODE_PRIVATE)
        val guide = context.getSharedPreferences("tarkastus_guide_reminder", Context.MODE_PRIVATE)
        val trial = context.getSharedPreferences("pro_installation_trial", Context.MODE_PRIVATE)
        val oldLanguage = language.getString("ui_language", null)
        val oldGuide = guide.all["dont_show_again"] as? Boolean
        // Isolate from the trial tests installed earlier in the same CI job.
        check(language.edit().putString("ui_language", "ru").commit())
        check(guide.edit().putBoolean("dont_show_again", true).commit())
        check(trial.edit().clear().commit())
        try {
            check(PremiumTrial(context).start()) { "Could not start test trial" }
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(20_000) {
                    compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithTag("suite-management").performClick()
                check(expected.keys == AppLanguage.supported) { "Picker language coverage changed" }
                val trialLabels = mapOf(
                    "da" to "Premium-prøveperiode: 7 dage tilbage",
                    "en" to "Premium trial: 7 days left",
                    "ru" to "Пробный Premium: осталось дней — 7"
                )
                var current = "ru"
                // The initial locale is checked after switching away and back.
                for (next in expected.keys.filter { it != current } + current) {
                    val labels = expected.getValue(next)
                    fun option(code: String) = hasText(AppLanguage.flaggedLabel(code), substring = true)
                    compose.onNode(option(current)).performScrollTo().performClick()
                    compose.onNode(option(next)).performScrollTo().performClick()
                    compose.waitUntil(20_000) {
                        compose.onAllNodesWithText(labels.title).fetchSemanticsNodes().isNotEmpty()
                    }
                    compose.onNodeWithText(labels.language).assertExists()
                    compose.onNodeWithText(labels.guide).performScrollTo().assertExists()
                    compose.onNodeWithText(labels.biometric).performScrollTo().assertExists()
                    trialLabels[next]?.let { compose.onNodeWithText(it).performScrollTo().assertExists() }
                    check(AppLanguage.selected(context) == next) { "Language not saved: $next" }
                    current = next
                }
            }
        } finally {
            check(language.edit().putString("ui_language", oldLanguage).commit())
            check(guide.edit().apply {
                if (oldGuide == null) remove("dont_show_again") else putBoolean("dont_show_again", oldGuide)
            }.commit())
            check(trial.edit().clear().commit())
        }
    }
}
