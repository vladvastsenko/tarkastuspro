package fi.vladi.valvontapoytakirja

internal fun premiumTerms(language: String): String =
    proPersonalToolsGuide(language) + "\n\n" + premiumBillingTerms(language.substringBefore('-'))

private fun premiumBillingTerms(language: String): String = when(language) {
    "fi" -> "Tilaus uusiutuu kuukausittain, kunnes se perutaan. Maksu vahvistetaan erikseen Google Playssa."
    "ru" -> "Подписка продлевается ежемесячно до отмены. Оплата подтверждается отдельно в Google Play."
    "sv" -> "Prenumerationen förnyas varje månad tills den sägs upp. Betalning bekräftas separat i Google Play."
    "nb" -> "Abonnementet fornyes månedlig til det sies opp. Betaling bekreftes separat i Google Play."
    "da" -> "Abonnementet fornyes månedligt, indtil det opsiges. Betaling bekræftes særskilt i Google Play."
    "et" -> "Tellimus uueneb iga kuu kuni tühistamiseni. Makse kinnitatakse eraldi Google Plays."
    "lv" -> "Abonements tiek atjaunots katru mēnesi līdz atcelšanai. Maksājums jāapstiprina atsevišķi Google Play."
    "lt" -> "Prenumerata atnaujinama kas mėnesį iki atšaukimo. Mokėjimas atskirai patvirtinamas Google Play."
    "fr" -> "L’abonnement est renouvelé chaque mois jusqu’à résiliation. Le paiement est confirmé séparément dans Google Play."
    "es" -> "La suscripción se renueva mensualmente hasta su cancelación. El pago se confirma por separado en Google Play."
    "it" -> "L’abbonamento si rinnova ogni mese fino alla disdetta. Il pagamento va confermato separatamente su Google Play."
    "de" -> "Das Abo verlängert sich monatlich bis zur Kündigung. Die Zahlung wird separat in Google Play bestätigt."
    "pl" -> "Subskrypcja odnawia się co miesiąc do anulowania. Płatność potwierdza się osobno w Google Play."
    "pt" -> "A subscrição renova-se mensalmente até ser cancelada. O pagamento exige confirmação separada no Google Play."
    "cs" -> "Předplatné se obnovuje měsíčně až do zrušení. Platba vyžaduje samostatné potvrzení v Google Play."
    "ro" -> "Abonamentul se reînnoiește lunar până la anulare. Plata necesită confirmare separată în Google Play."
    "hu" -> "Az előfizetés havonta megújul a lemondásig. A fizetés külön megerősítést igényel a Google Playen."
    "el" -> "Η συνδρομή ανανεώνεται κάθε μήνα μέχρι την ακύρωση. Η πληρωμή απαιτεί ξεχωριστή επιβεβαίωση στο Google Play."
    "sk" -> "Predplatné sa obnovuje mesačne až do zrušenia. Platba vyžaduje samostatné potvrdenie v Google Play."
    "bg" -> "Абонаментът се подновява месечно до отмяна. Плащането изисква отделно потвърждение в Google Play."
    "hr" -> "Pretplata se obnavlja mjesečno do otkazivanja. Plaćanje zahtijeva zasebnu potvrdu na Google Playu."
    "sl" -> "Naročnina se obnavlja mesečno do preklica. Plačilo zahteva ločeno potrditev v Google Play."
    "uk" -> "Підписка поновлюється щомісяця до скасування. Платіж потребує окремого підтвердження в Google Play."
    "is" -> "Áskrift endurnýjast mánaðarlega þar til henni er sagt upp. Greiðsla krefst sérstakrar staðfestingar í Google Play."
    else -> "Subscription renews monthly until cancelled. Payment requires separate confirmation in Google Play."
}
