package fi.vladi.valvontapoytakirja

/** English display descriptions for exact Sewatek catalogue items; never rewrite edited product text.
 * The catalogue key, brand, series, model and evidence references remain unchanged in the record. */
private val englishSewatekProductDescriptions = mapOf(
    "S-sarja" to "S series",
    "S-sarja metalli- ja komposiittiputkille" to "S series for metal and composite pipes",
    "S-sarja muoviputkille ja kaapeleille" to "S series for plastic pipes and cables",
    "H-sarja" to "H series",
    "H-sarja metalli- ja komposiittiputkille" to "H series for metal and composite pipes",
    "H-sarjan välipohjamoduulit" to "H series floor penetration modules",
    "H2-läpivienti" to "H2 penetration seal",
    "D2-läpivienti" to "D2 penetration seal",
    "Multiläpivienti" to "Multi penetration seal",
    "Multiläpivienti ja metallilaippa" to "Multi penetration seal and metal flange",
    "Palokatkomansetti" to "Firestop collar",
    "Muunnosmansetti" to "Transition collar",
    "Vuodonilmaisin palokatkolla" to "Leak detector with firestop"
)

internal fun fireProductPdfText(manufacturer: String, product: String, language: String): String =
    if (language.substringBefore('-') == "en" && manufacturer == "Sewatek") {
        englishSewatekProductDescriptions[product] ?: product
    } else product
