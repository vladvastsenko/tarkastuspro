package fi.vladi.valvontapoytakirja

internal fun premiumTerms(language: String): Pair<String, String> {
    val (billing, register) = premiumBillingTerms(language.substringBefore('-'))
    return (proPersonalToolsGuide(language) + "\n\n" + billing) to register
}

private fun premiumBillingTerms(language: String): Pair<String, String> = when(language) {
    "fi" -> "Tilaus uusiutuu kuukausittain, kunnes se perutaan. Maksu vahvistetaan erikseen Google Playssa." to "Jatka rekisteröitymiseen"
    "ru" -> "Подписка продлевается ежемесячно до отмены. Оплата подтверждается отдельно в Google Play." to "Продолжить регистрацию"
    "sv" -> "Prenumerationen förnyas varje månad tills den sägs upp. Betalning bekräftas separat i Google Play." to "Fortsätt till registrering"
    "nb" -> "Abonnementet fornyes månedlig til det sies opp. Betaling bekreftes separat i Google Play." to "Fortsett til registrering"
    "da" -> "Abonnementet fornyes månedligt, indtil det opsiges. Betaling bekræftes særskilt i Google Play." to "Fortsæt til registrering"
    "et" -> "Tellimus uueneb iga kuu kuni tühistamiseni. Makse kinnitatakse eraldi Google Plays." to "Jätka registreerimist"
    "lv" -> "Abonements tiek atjaunots katru mēnesi līdz atcelšanai. Maksājums jāapstiprina atsevišķi Google Play." to "Turpināt reģistrāciju"
    "lt" -> "Prenumerata atnaujinama kas mėnesį iki atšaukimo. Mokėjimas atskirai patvirtinamas Google Play." to "Tęsti registraciją"
    "fr" -> "L’abonnement est renouvelé chaque mois jusqu’à résiliation. Le paiement est confirmé séparément dans Google Play." to "Continuer l’inscription"
    "es" -> "La suscripción se renueva mensualmente hasta su cancelación. El pago se confirma por separado en Google Play." to "Continuar el registro"
    "it" -> "L’abbonamento si rinnova ogni mese fino alla disdetta. Il pagamento va confermato separatamente su Google Play." to "Continua la registrazione"
    "de" -> "Das Abo verlängert sich monatlich bis zur Kündigung. Die Zahlung wird separat in Google Play bestätigt." to "Weiter zur Registrierung"
    "pl" -> "Subskrypcja odnawia się co miesiąc do anulowania. Płatność potwierdza się osobno w Google Play." to "Kontynuuj rejestrację"
    "pt" -> "A subscrição renova-se mensalmente até ser cancelada. O pagamento exige confirmação separada no Google Play." to "Continuar para o registo"
    "cs" -> "Předplatné se obnovuje měsíčně až do zrušení. Platba vyžaduje samostatné potvrzení v Google Play." to "Pokračovat k registraci"
    "ro" -> "Abonamentul se reînnoiește lunar până la anulare. Plata necesită confirmare separată în Google Play." to "Continuați la înregistrare"
    "hu" -> "Az előfizetés havonta megújul a lemondásig. A fizetés külön megerősítést igényel a Google Playen." to "Tovább a regisztrációhoz"
    "el" -> "Η συνδρομή ανανεώνεται κάθε μήνα μέχρι την ακύρωση. Η πληρωμή απαιτεί ξεχωριστή επιβεβαίωση στο Google Play." to "Συνέχεια στην εγγραφή"
    "sk" -> "Predplatné sa obnovuje mesačne až do zrušenia. Platba vyžaduje samostatné potvrdenie v Google Play." to "Pokračovať k registrácii"
    "bg" -> "Абонаментът се подновява месечно до отмяна. Плащането изисква отделно потвърждение в Google Play." to "Продължаване към регистрация"
    "hr" -> "Pretplata se obnavlja mjesečno do otkazivanja. Plaćanje zahtijeva zasebnu potvrdu na Google Playu." to "Nastavi na registraciju"
    "sl" -> "Naročnina se obnavlja mesečno do preklica. Plačilo zahteva ločeno potrditev v Google Play." to "Nadaljuj na registracijo"
    "uk" -> "Підписка поновлюється щомісяця до скасування. Платіж потребує окремого підтвердження в Google Play." to "Продовжити реєстрацію"
    "is" -> "Áskrift endurnýjast mánaðarlega þar til henni er sagt upp. Greiðsla krefst sérstakrar staðfestingar í Google Play." to "Halda áfram í skráningu"
    else -> "Subscription renews monthly until cancelled. Payment requires separate confirmation in Google Play." to "Continue to registration"
}
