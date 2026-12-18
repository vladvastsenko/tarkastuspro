package fi.vladi.valvontapoytakirja

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import fi.vladi.tarkastuspoytakirja.AppLanguage

internal val adPrivacyUnavailable = mapOf(
    "en" to "Privacy options are not currently available from Google. Try again later if needed.",
    "fi" to "Google ei tällä hetkellä tarjoa tietosuoja-asetuksia. Yritä tarvittaessa myöhemmin uudelleen.",
    "sv" to "Googles integritetsalternativ är inte tillgängliga just nu. Försök igen senare vid behov.",
    "nb" to "Googles personverninnstillinger er ikke tilgjengelige akkurat nå. Prøv igjen senere ved behov.",
    "da" to "Googles privatlivsindstillinger er ikke tilgængelige lige nu. Prøv igen senere ved behov.",
    "et" to "Google’i privaatsusvalikud pole praegu saadaval. Vajadusel proovi hiljem uuesti.",
    "lv" to "Google privātuma opcijas pašlaik nav pieejamas. Ja nepieciešams, mēģiniet vēlāk.",
    "lt" to "„Google“ privatumo parinktys šiuo metu nepasiekiamos. Jei reikia, bandykite vėliau.",
    "ru" to "Сейчас Google не предоставляет доступ к настройкам конфиденциальности. При необходимости попробуйте позднее.",
    "fr" to "Les options de confidentialité de Google ne sont pas disponibles actuellement. Réessayez plus tard si nécessaire.",
    "es" to "Las opciones de privacidad de Google no están disponibles en este momento. Inténtelo más tarde si es necesario.",
    "it" to "Le opzioni di privacy di Google non sono disponibili al momento. Riprova più tardi se necessario.",
    "de" to "Die Datenschutzoptionen von Google sind derzeit nicht verfügbar. Versuchen Sie es bei Bedarf später erneut.",
    "pt" to "As opções de privacidade da Google estão indisponíveis de momento. Tente novamente mais tarde se necessário.",
    "cs" to "Možnosti ochrany soukromí Google momentálně nejsou dostupné. V případě potřeby zkuste později.",
    "ro" to "Opțiunile de confidențialitate Google nu sunt disponibile momentan. Încercați mai târziu dacă este necesar.",
    "hu" to "A Google adatvédelmi lehetőségei jelenleg nem érhetők el. Szükség esetén próbálja újra később.",
    "el" to "Οι επιλογές απορρήτου της Google δεν είναι διαθέσιμες προς το παρόν. Δοκιμάστε αργότερα αν χρειάζεται.",
    "sk" to "Možnosti ochrany súkromia Google momentálne nie sú dostupné. V prípade potreby skúste neskôr.",
    "bg" to "Опциите за поверителност на Google в момента не са достъпни. При необходимост опитайте по-късно.",
    "hr" to "Googleove mogućnosti privatnosti trenutačno nisu dostupne. Pokušajte kasnije ako je potrebno.",
    "sl" to "Googlove možnosti zasebnosti trenutno niso na voljo. Po potrebi poskusite pozneje.",
    "uk" to "Параметри конфіденційності Google наразі недоступні. За потреби спробуйте пізніше.",
    "is" to "Persónuverndarvalkostir Google eru ekki tiltækir eins og er. Reyndu aftur síðar ef þörf krefur.",
    "nl" to "De privacyopties van Google zijn momenteel niet beschikbaar. Probeer het zo nodig later opnieuw.",
    "pl" to "Opcje prywatności Google są obecnie niedostępne. W razie potrzeby spróbuj ponownie później."
)

/** UMP controls the actual choice; never reset or fabricate a consent decision. */
@Composable
internal fun AdPrivacySettingsButton(consent: AdConsentManager?) {
    if (consent == null) return
    var unavailable by rememberSaveable { mutableStateOf(false) }
    val language = AppLanguage.selected(LocalContext.current)
    OutlinedButton(
        onClick = { consent.openPrivacyOptions { unavailable = true } },
        enabled = !consent.requestInProgress,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(stringResource(R.string.ad_privacy_options))
    }
    if (BuildConfig.DEBUG) {
        // Diagnostic only: this text never changes or grants consent.
        androidx.compose.foundation.text.selection.SelectionContainer{
            Text(consent.statusText(),style=androidx.compose.material3.MaterialTheme.typography.bodySmall)
        }
    }
    if (unavailable) {
        AlertDialog(
            onDismissRequest = { unavailable = false },
            title = { Text(stringResource(R.string.ad_privacy_options)) },
            text = { Text(adPrivacyUnavailable[language] ?: adPrivacyUnavailable.getValue("en")) },
            confirmButton = {
                TextButton(onClick = { unavailable = false }) { Text(stringResource(R.string.back)) }
            }
        )
    }
}
