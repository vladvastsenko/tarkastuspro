package fi.vladi.valvontapoytakirja.pdf

import fi.vladi.valvontapoytakirja.data.MaterialCatalog
import fi.vladi.valvontapoytakirja.model.MaterialEntry

/** Presentation only: render known app-supplied descriptions in the selected document language. */
internal object WaterproofingCatalogDisplay {
    fun productName(material: MaterialEntry, language: String): String {
        val catalogProduct = material.catalogProductSelected ?: (
            material.localCatalogSource.isNotBlank() ||
                MaterialCatalog.productsFor(material.category, material.manufacturer).any {
                    it.manufacturer.equals(material.manufacturer, ignoreCase = true) &&
                        it.name.equals(material.productName, ignoreCase = true)
                }
        )
        return if (catalogProduct) ProductDisplay.name(material.productName, language) else material.productName
    }

    private val knownSources = listOf(
        "Kiilto" to "Kerafiber", "Kiilto" to "KeraPro", "Kiilto" to "Keramix",
        "Kiilto" to "KeraSafe+", "weber" to "WP+ Vedeneristysmassa",
        "Mapei" to "Mapegum WPS", "ARDEX" to "S 1-K PLUS"
    ).mapNotNull { (manufacturer, product) -> MaterialCatalog.waterproofingSpec(manufacturer, product)?.source }.toSet()

    // Same language order as ProductDisplay. Longer phrases precede their contained words.
    private val sourceDescriptions = listOf(
        listOf("tuotetiedot ja käyttöohje", "сведения о продукте и инструкция по применению", "product information and application instructions", "produktinformation och bruksanvisning", "tooteinfo ja kasutusjuhend", "gaminio informacija ir naudojimo instrukcija", "produkta informācija un lietošanas instrukcija", "produktinformasjon og bruksanvisning", "produktinformation og brugsanvisning", "Produktinformationen und Anwendungshinweise", "informations produit et instructions d’utilisation", "información del producto e instrucciones de uso", "informazioni sul prodotto e istruzioni per l’uso", "informacje o produkcie i instrukcja stosowania", "informações do produto e instruções de utilização", "informace o výrobku a návod k použití", "informații despre produs și instrucțiuni de utilizare", "termékinformáció és használati útmutató", "πληροφορίες προϊόντος και οδηγίες εφαρμογής", "informácie o výrobku a návod na použitie", "информация за продукта и указания за употреба", "informacije o proizvodu i upute za uporabu", "informacije o izdelku in navodila za uporabo", "інформація про продукт та інструкція із застосування", "vöruupplýsingar og notkunarleiðbeiningar"),
        listOf("tuotetiedot", "сведения о продукте", "product information", "produktinformation", "tooteinfo", "gaminio informacija", "produkta informācija", "produktinformasjon", "produktinformation", "Produktinformationen", "informations produit", "información del producto", "informazioni sul prodotto", "informacje o produkcie", "informações do produto", "informace o výrobku", "informații despre produs", "termékinformáció", "πληροφορίες προϊόντος", "informácie o výrobku", "информация за продукта", "informacije o proizvodu", "informacije o izdelku", "інформація про продукт", "vöruupplýsingar"),
        listOf("tuotekortti ja weberSafe-työohje", "карточка продукта и инструкция weberSafe", "product datasheet and weberSafe application instructions", "produktblad och monteringsanvisning för weberSafe", "tooteleht ja weberSafe’i paigaldusjuhend", "gaminio duomenų lapas ir weberSafe naudojimo instrukcija", "produkta datu lapa un weberSafe iestrādes instrukcija", "produktdatablad og monteringsanvisning for weberSafe", "produktdatablad og monteringsvejledning til weberSafe", "Produktdatenblatt und Anwendungshinweise für weberSafe", "fiche produit et instructions d’application weberSafe", "ficha técnica e instrucciones de aplicación de weberSafe", "scheda tecnica e istruzioni per l’applicazione di weberSafe", "karta produktu i instrukcja stosowania weberSafe", "ficha técnica e instruções de aplicação weberSafe", "technický list výrobku a návod k použití weberSafe", "fișa tehnică și instrucțiunile de aplicare weberSafe", "termékadatlap és weberSafe alkalmazási útmutató", "τεχνικό δελτίο προϊόντος και οδηγίες εφαρμογής weberSafe", "technický list výrobku a návod na použitie weberSafe", "технически лист и указания за полагане на weberSafe", "tehnički list i upute za primjenu sustava weberSafe", "tehnični list in navodila za uporabo sistema weberSafe", "технічний опис продукту та інструкція з нанесення weberSafe", "tækniblað vöru og notkunarleiðbeiningar fyrir weberSafe"),
        listOf("Suomen asennusohje", "инструкция по монтажу для Финляндии", "installation instructions for Finland", "monteringsanvisning för Finland", "paigaldusjuhend Soome jaoks", "montavimo instrukcija Suomijai", "montāžas instrukcija Somijai", "monteringsanvisning for Finland", "monteringsvejledning til Finland", "Montageanleitung für Finnland", "instructions de pose pour la Finlande", "instrucciones de instalación para Finlandia", "istruzioni di posa per la Finlandia", "instrukcja montażu dla Finlandii", "instruções de instalação para a Finlândia", "montážní návod pro Finsko", "instrucțiuni de instalare pentru Finlanda", "telepítési útmutató Finnországhoz", "οδηγίες εγκατάστασης για τη Φινλανδία", "montážny návod pre Fínsko", "указания за монтаж за Финландия", "upute za ugradnju za Finsku", "navodila za vgradnjo za Finsko", "інструкція з монтажу для Фінляндії", "uppsetningarleiðbeiningar fyrir Finnland"),
        listOf("tuotekortti ja sertifikaatti", "карточка продукта и сертификат", "product datasheet and certificate", "produktblad och certifikat", "tooteleht ja sertifikaat", "gaminio duomenų lapas ir sertifikatas", "produkta datu lapa un sertifikāts", "produktdatablad og sertifikat", "produktdatablad og certifikat", "Produktdatenblatt und Zertifikat", "fiche produit et certificat", "ficha técnica y certificado", "scheda tecnica e certificato", "karta produktu i certyfikat", "ficha técnica e certificado", "technický list výrobku a certifikát", "fișă tehnică și certificat", "termékadatlap és tanúsítvány", "τεχνικό δελτίο προϊόντος και πιστοποιητικό", "technický list výrobku a certifikát", "технически лист и сертификат", "tehnički list proizvoda i certifikat", "tehnični list izdelka in certifikat", "технічний опис продукту та сертифікат", "tækniblað vöru og vottorð"),
        listOf("kalvotuote, massamenekkiä ei ilmoiteta kg/m²", "листовая мембрана, расход массы в кг/м² не указан", "sheet membrane, mass consumption not stated in kg/m²", "tätskiktsfolie, massåtgång anges inte i kg/m²", "rullmembraan, massikulu ei ole esitatud kg/m²", "lakštinė membrana, masės sąnaudos kg/m² nenurodytos", "lokšņu membrāna, masas patēriņš kg/m² nav norādīts", "membranfolie, masseforbruk er ikke oppgitt i kg/m²", "membranfolie, masseforbrug er ikke angivet i kg/m²", "Dichtbahn, Materialverbrauch nicht in kg/m² angegeben", "membrane en feuille, consommation de masse non indiquée en kg/m²", "membrana en lámina, consumo de masa no indicado en kg/m²", "membrana in fogli, consumo di massa non indicato in kg/m²", "membrana arkuszowa, zużycia masy nie podano w kg/m²", "membrana em folha, consumo de massa não indicado em kg/m²", "pásová membrána, spotřeba hmoty není uvedena v kg/m²", "membrană în foi, consumul de masă nu este indicat în kg/m²", "lemezmembrán, a tömegfelhasználás nincs megadva kg/m²-ben", "μεμβράνη σε φύλλο, η κατανάλωση μάζας δεν αναφέρεται σε kg/m²", "pásová membrána, spotreba hmoty nie je uvedená v kg/m²", "листова мембрана, разходът на маса не е посочен в kg/m²", "membrana u listovima, utrošak mase nije naveden u kg/m²", "membrana v trakovih, poraba mase ni navedena v kg/m²", "листова мембрана, витрату маси не вказано в кг/м²", "þéttidúkur, efnismagn er ekki gefið upp í kg/m²")
    )

    fun specSource(source: String, language: String): String {
        val index = ProductDisplay.languageIndex(language)
        if (index == 0) return source
        return source.lineSequence().joinToString("\n") { line ->
            if (line !in knownSources) line else {
                // A citation can contain both a description and a separate note.
                val (citation, note) = line.split("; ", limit = 2).let { it[0] to it.getOrNull(1) }
                val descriptor = sourceDescriptions.firstOrNull { citation.contains(it[0]) }
                val translated = descriptor?.let { citation.replace(it[0], it[index]) } ?: citation
                if (note == null) translated else {
                    val localizedNote = sourceDescriptions.firstOrNull { it[0] == note }?.get(index) ?: note
                    "$translated; $localizedNote"
                }
            }
        }
    }
}
