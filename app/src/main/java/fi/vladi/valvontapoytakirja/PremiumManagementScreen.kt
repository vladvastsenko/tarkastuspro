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
internal fun PremiumManagementScreen(controller: PremiumController, onBack: () -> Unit, onSignIn: () -> Unit, registrationCheckout: Boolean = false, trial: PremiumTrial? = null, onGuestPurchase: () -> Unit = {},
    onGuestTrial: ((Long) -> Unit)? = null, accountTrial: AccountTrialController? = null,
    mayConnectTrial: Boolean = false, localTrial: PremiumTrial? = null, online: Boolean = true) {
    val context = LocalContext.current
    val lang = AppLanguage.selected(context)
    val l = labels(lang)
    var startFailed by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Tarkastus Pro Premium", style = MaterialTheme.typography.headlineMedium)
        Text(when {
            controller.active || controller.offlinePaid -> "Premium"
            accountTrial?.active == true -> stringResource(R.string.full_trial_active_days, accountTrial.daysRemaining)
            else -> subscriptionLabel(lang, SubscriptionState.FREE)
        })
        if (accountTrial?.active != true || controller.active) Text(subscriptionLabel(lang, controller.subscriptionState))
        Text(premiumTerms(lang).first)
        Text(stringResource(R.string.work_offline_benefit))
        controller.offer?.pricingPhases?.pricingPhaseList?.lastOrNull()?.formattedPrice?.let { Text(it) }
        if (trial != null) {
            Text(stringResource(R.string.full_trial_description))
            when {
                trial.status.active -> {
                    Text(stringResource(R.string.full_trial_active_days, trial.status.daysRemaining))
                    if (onGuestTrial != null) OutlinedButton(
                        onClick = { trial.remainingNow().takeIf { it > 0L }?.let(onGuestTrial) },
                        enabled = mayConnectTrial,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.full_trial_connect)) }
                }
                trial.status.started -> Text(stringResource(R.string.trial_expired))
                else -> {
                    Button(onClick = { startFailed = !trial.start() }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.trial_start))
                    }
                    if (startFailed) Text(stringResource(R.string.trial_start_failed), color = MaterialTheme.colorScheme.error)
                }
            }
            if (BuildConfig.PREMIUM_CHECKOUT_ENABLED) {
                OutlinedButton(onClick = onGuestPurchase, enabled = online, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.trial_buy))
                }
            }
        }
        if (BuildConfig.PREMIUM_TRIAL_SERVER_ENABLED && accountTrial?.uid != null &&
            !controller.active && !controller.offlinePaid) {
            when {
                accountTrial.active -> Text(stringResource(R.string.full_trial_description))
                accountTrial.started -> Text(stringResource(R.string.trial_expired))
                localTrial?.status?.started != true || localTrial.status.active -> {
                    Text(stringResource(R.string.full_trial_description))
                    OutlinedButton(
                        onClick = {
                            val remaining = if (localTrial?.status?.started == true) localTrial.remainingNow() else TRIAL_DURATION_MS
                            if (remaining > 0L) accountTrial.refresh(startForMs = remaining)
                        },
                        enabled = mayConnectTrial && !accountTrial.busy,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.trial_start)) }
                }
            }
            if (accountTrial.error) Text(stringResource(R.string.full_trial_connect_error), color = MaterialTheme.colorScheme.error)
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
        } else if (controller.uid == null && !BuildConfig.OFFLINE_PREVIEW) {
            Button(onClick = onSignIn, enabled = online) { Text(stringResource(R.string.guest_sign_in)) }
        } else {
            Button(onClick = { (context as? android.app.Activity)?.let(controller::buy) },
                enabled = online && BuildConfig.PREMIUM_CHECKOUT_ENABLED && controller.ready && controller.offer != null && !controller.active && !controller.busy) { Text(l[0]) }
            OutlinedButton(onClick = controller::refresh, enabled = online && controller.ready && !controller.busy) { Text(l[1]) }
        }
        if (controller.busy) Text(l[3])
        if (controller.error) Text(l[2], color = MaterialTheme.colorScheme.error)
        if (!BuildConfig.PREMIUM_CHECKOUT_ENABLED || !controller.ready) Text(l[2])
        if (registrationCheckout && !controller.active) {
            Button(onClick = onBack, enabled = !controller.busy, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFFC8E6C9), contentColor = androidx.compose.ui.graphics.Color(0xFF173D20))) {
                Text(stringResource(R.string.guest_continue))
            }
        } else OutlinedButton(onClick = onBack) { Text(stringResource(R.string.back)) }
    }
}
