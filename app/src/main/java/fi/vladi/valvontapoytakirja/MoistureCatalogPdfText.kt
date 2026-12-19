package fi.vladi.valvontapoytakirja

private data class EnglishMoistureReference(val title: String, val conditions: String = "")

private val fiWithListedAdhesive = "Concrete or levelling compound; M1000 Eco / Floor Plus; +15–25 °C."
private val fiWithOtherAdhesive = "Concrete or levelling compound; other adhesive approved by the manufacturer; +15–25 °C."
private val fiArdexConditions = "Indoors; residual moisture; no continuous moisture exposure."
private val fiSchonoxNew = "09/2022, p. 21; assessment depth A; check the system and current instructions."
private val fiSchonoxDamage = "09/2022, p. 21; assessment depth A; existing concrete pour with moisture damage; check the renovation plan and current instructions."
private val fiTarkettHistoric = "23.03.2015; assessment depth A; check current requirements; also surface depth 1–3 cm."
private val seFoilPrimed = "Concrete; foil adhesive selected according to the system instructions (2026-05, pp. 13–15); prime the substrate; K2 only on absorbent substrates."

/** Only catalogue text is translated. Site findings, reference URLs/dates, limit and comparison rules are not changed. */
private val englishReferenceText = mapOf(
    "Kiilto KeraSafe+ · M1000 Eco / Floor Plus · concrete" to EnglishMoistureReference("Kiilto KeraSafe+ · M1000 Eco / Floor Plus · concrete", fiWithListedAdhesive),
    "Kiilto KeraSafe+ · muut ohjeen mukaiset kiinnitysaineet" to EnglishMoistureReference("Kiilto KeraSafe+ · other adhesives permitted by the instructions", fiWithOtherAdhesive),
    "Kiilto Pro KeraSafe Project · M1000 Eco / Floor Plus" to EnglishMoistureReference("Kiilto Pro KeraSafe Project · M1000 Eco / Floor Plus", fiWithListedAdhesive),
    "Kiilto Pro KeraSafe Project · muut ohjeen mukaiset kiinnitysaineet" to EnglishMoistureReference("Kiilto Pro KeraSafe Project · other adhesives permitted by the instructions", fiWithOtherAdhesive),
    "weber 2-K PRO Epoxy primer · betoni / tasoite" to EnglishMoistureReference("weber 2-K PRO Epoxy primer · concrete / levelling compound", "Product data sheet 04.02.2026: absorbent, non-saturated substrate; no standing water or groundwater pressure; verify drying; compressive strength at least 25 N/mm² and tensile strength greater than 1.5 N/mm²; substrate at least +10 °C and 3 °C above dew point; treat a damp substrate twice."),
    "ARDEX P 40 MS · ei lattialämmitystä" to EnglishMoistureReference("ARDEX P 40 MS · without underfloor heating", fiArdexConditions),
    "ARDEX P 40 MS · lattialämmitys" to EnglishMoistureReference("ARDEX P 40 MS · with underfloor heating", fiArdexConditions),
    "SCHÖNOX HA / Casco AquaStop · uusi betonivalu" to EnglishMoistureReference("SCHÖNOX HA / Casco AquaStop · new concrete pour", fiSchonoxNew),
    "SCHÖNOX HA / Casco AquaStop · kosteusvauriokohde" to EnglishMoistureReference("SCHÖNOX HA / Casco AquaStop · moisture-damaged site", fiSchonoxDamage),
    "SCHÖNOX 2K-DS Rapid · uusi betonivalu" to EnglishMoistureReference("SCHÖNOX 2K-DS Rapid · new concrete pour", fiSchonoxNew),
    "SCHÖNOX 2K-DS Rapid · kosteusvauriokohde" to EnglishMoistureReference("SCHÖNOX 2K-DS Rapid · moisture-damaged site", fiSchonoxDamage),
    "SCHÖNOX iFIX + WetStop · uusi betonivalu" to EnglishMoistureReference("SCHÖNOX iFIX + WetStop · new concrete pour", fiSchonoxNew),
    "SCHÖNOX iFIX + WetStop · kosteusvauriokohde" to EnglishMoistureReference("SCHÖNOX iFIX + WetStop · moisture-damaged site", fiSchonoxDamage),
    "Tarkett iQ / Schönox M1 · A" to EnglishMoistureReference("Tarkett iQ / Schönox M1 · A", fiTarkettHistoric),
    "Tarkett iQ / Schönox M1 · 1–3 cm" to EnglishMoistureReference("Tarkett iQ / Schönox M1 · 1–3 cm", fiTarkettHistoric),
    "Kiilto KeraSafe+ · M1000 ECO · betong" to EnglishMoistureReference("Kiilto KeraSafe+ · M1000 ECO · concrete", "Concrete; Kiilto M1000 ECO; absorbent, unprimed substrate. Check the installation instructions (2026-05, pp. 13–14)."),
    "Kiilto KeraSafe+ · Foil Attach / Speed A+X / K2 · betong" to EnglishMoistureReference("Kiilto KeraSafe+ · Foil Attach / Speed A+X / K2 · concrete", seFoilPrimed),
    "Kiilto Pro KeraSafe Project · M1000 ECO · betong" to EnglishMoistureReference("Kiilto Pro KeraSafe Project · M1000 ECO · concrete", "Concrete; Kiilto M1000 ECO; absorbent substrate. Check the installation instructions (2026-05, pp. 13–14)."),
    "Kiilto Pro KeraSafe Project · Foil Attach / Speed A+X / K2 · betong" to EnglishMoistureReference("Kiilto Pro KeraSafe Project · Foil Attach / Speed A+X / K2 · concrete", seFoilPrimed),
    "Kiilto Fibergum · betoon" to EnglishMoistureReference("Kiilto Fibergum · concrete", "Concrete; +15…25 °C; check substrate suitability and the product instructions."),
    "Kiilto Fibergum · betons" to EnglishMoistureReference("Kiilto Fibergum · concrete", "Concrete; +15–25 °C; check the substrate and product instructions."),
    "Kiilto Fibergum · betonas" to EnglishMoistureReference("Kiilto Fibergum · concrete", "Concrete; +15–25 °C; check the substrate and product instructions."),
    "Kiilto Kerafiber · beton" to EnglishMoistureReference("Kiilto Kerafiber · concrete", "Concrete substrate; check the product instructions and current system approval.")
)

internal fun localizedMoistureCatalogSource(d: CustomDocument, id: String, language: String, source: String): String {
    if (language.substringBefore('-') != "en") return source
    val url = moistureValue(d, id, "sourceReferenceUrl")
    if (url.isBlank()) return source
    // A selected reference records the URL separately. Require a matching original
    // catalogue snapshot; report edits and imported handwritten text aren't rewritten.
    val ref = moistureReferencesFor(d.countryProfile).firstOrNull {
        it.url == url && moistureCatalogSource(it) == source
    } ?: return source
    val english = englishReferenceText[ref.name] ?: return source
    val prefix = listOf(ref.name, ref.conditions).filter(String::isNotBlank)
    return (listOf(english.title, english.conditions).filter(String::isNotBlank) +
        source.lines().drop(prefix.size)).joinToString("\n")
}
