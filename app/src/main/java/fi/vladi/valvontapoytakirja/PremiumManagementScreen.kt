package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.SuiteButton as Button
import fi.vladi.tarkastuspoytakirja.SuiteOutlinedButton as OutlinedButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fi.vladi.tarkastuspoytakirja.AppLanguage

private fun labels(language: String): List<String> = when(language) {
    "fi" -> listOf("Tilaa", "Palauta tilaus", "Maksu ei ole käytettävissä", "Tarkistetaan…")
    "ru" -> listOf("Оформить подписку", "Восстановить подписку", "Оплата недоступна", "Проверка…")
    "sv" -> listOf("Prenumerera", "Återställ prenumeration", "Betalning inte tillgänglig", "Kontrollerar…")
    "nb" -> listOf("Abonner", "Gjenopprett abonnement", "Betaling utilgjengelig", "Kontrollerer…")
    "da" -> listOf("Abonner", "Gendan abonnement", "Betaling ikke tilgængelig", "Kontrollerer…")
    "et" -> listOf("Telli", "Taasta tellimus", "Makse pole saadaval", "Kontrollimine…")
    "lv" -> listOf("Abonēt", "Atjaunot abonementu", "Maksājums nav pieejams", "Pārbaude…")
    "lt" -> listOf("Prenumeruoti", "Atkurti prenumeratą", "Mokėjimas nepasiekiamas", "Tikrinama…")
    "fr" -> listOf("S’abonner", "Restaurer l’abonnement", "Paiement indisponible", "Vérification…")
    "es" -> listOf("Suscribirse", "Restaurar suscripción", "Pago no disponible", "Comprobando…")
    "it" -> listOf("Abbonati", "Ripristina abbonamento", "Pagamento non disponibile", "Verifica…")
    "de" -> listOf("Abonnieren", "Abo wiederherstellen", "Zahlung nicht verfügbar", "Wird geprüft…")
    "pl" -> listOf("Subskrybuj", "Przywróć subskrypcję", "Płatność niedostępna", "Sprawdzanie…")
    "pt" -> listOf("Subscrever", "Restaurar subscrição", "Pagamento indisponível", "A verificar…")
    "cs" -> listOf("Předplatit", "Obnovit předplatné", "Platba není dostupná", "Kontrola…")
    "ro" -> listOf("Abonați-vă", "Restaurați abonamentul", "Plata nu este disponibilă", "Se verifică…")
    "hu" -> listOf("Előfizetés", "Előfizetés visszaállítása", "Fizetés nem érhető el", "Ellenőrzés…")
    "el" -> listOf("Εγγραφή συνδρομής", "Επαναφορά συνδρομής", "Μη διαθέσιμη πληρωμή", "Έλεγχος…")
    "sk" -> listOf("Predplatiť", "Obnoviť predplatné", "Platba nie je dostupná", "Kontrola…")
    "bg" -> listOf("Абониране", "Възстановяване на абонамент", "Плащането не е достъпно", "Проверка…")
    "hr" -> listOf("Pretplati se", "Vrati pretplatu", "Plaćanje nije dostupno", "Provjera…")
    "sl" -> listOf("Naroči se", "Obnovi naročnino", "Plačilo ni na voljo", "Preverjanje…")
    "uk" -> listOf("Оформити підписку", "Відновити підписку", "Оплата недоступна", "Перевірка…")
    "is" -> listOf("Gerast áskrifandi", "Endurheimta áskrift", "Greiðsla ekki tiltæk", "Athuga…")
    else -> listOf("Subscribe", "Restore subscription", "Payment unavailable", "Checking…")
}
@Composable
internal fun PremiumManagementScreen(controller: PremiumController, onBack: () -> Unit,
    trial: PremiumTrial? = null, online: Boolean = true) {
    val context = LocalContext.current
    val lang = AppLanguage.selected(context)
    val l = labels(lang)
    val review = remember(context) { ProReviewAccessStore(context) }
    var startFailed by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Premium", Modifier.testTag("pro-premium-title"), style = MaterialTheme.typography.headlineMedium)
        Text(when {
            controller.active || controller.offlinePaid -> "Premium"
            else -> subscriptionLabel(lang, SubscriptionState.FREE)
        })
        Text(subscriptionLabel(lang, controller.subscriptionState))
        Text(premiumTerms(lang))
        Text(stringResource(R.string.work_offline_benefit))
        controller.offer?.pricingPhases?.pricingPhaseList?.lastOrNull()?.formattedPrice?.let { Text(it) }
        if (trial != null) {
            Text(stringResource(R.string.full_trial_description))
            when {
                trial.status.active -> {
                    Text(stringResource(R.string.full_trial_active_days, trial.status.daysRemaining))

                }
                trial.status.started -> Text(stringResource(R.string.trial_expired))
                else -> {
                    Button(onClick = { startFailed = !trial.start() }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.trial_start))
                    }
                    if (startFailed) Text(stringResource(R.string.trial_start_failed), color = MaterialTheme.colorScheme.error)
                }
            }
        }
        if (BuildConfig.DEBUG && BuildConfig.OFFLINE_PREVIEW) {
            Text("TEST · Free / Premium")
            SubscriptionState.values().forEach { state ->
                OutlinedButton(onClick = { controller.simulate(state) }, modifier = Modifier.fillMaxWidth()) {
                    Text(subscriptionLabel(lang, state) + if (controller.simulatedState == state) " ✓" else "")
                }
            }
        } else if (isDeveloperTestAccount()) {
            Text("DEVELOPER · TEST")
            OutlinedButton(onClick = { controller.setDeveloperFree(true) }, modifier = Modifier.fillMaxWidth()) { Text("Free" + if (!controller.active) " ✓" else "") }
            OutlinedButton(onClick = { controller.setDeveloperFree(false) }, modifier = Modifier.fillMaxWidth()) { Text("Premium" + if (controller.active) " ✓" else "") }
        } else {
            Button(onClick = { (context as? android.app.Activity)?.let(controller::buy) },
                enabled = online && BuildConfig.PREMIUM_CHECKOUT_ENABLED && controller.ready && controller.offer != null && !controller.active && controller.subscriptionState != SubscriptionState.PENDING && !controller.busy) { Text(l[0]) }
            OutlinedButton(onClick = controller::refresh, enabled = online && controller.ready && !controller.busy) { Text(l[1]) }
        }
        if (controller.busy) Text(l[3])
        if (controller.error) Text(l[2], color = MaterialTheme.colorScheme.error)
        if (!BuildConfig.PREMIUM_CHECKOUT_ENABLED || !controller.ready) Text(l[2])
        if (review.available) ProReviewAccessSection(review)
        OutlinedButton(onClick = onBack) { Text(stringResource(R.string.back)) }
    }
}
