package fi.vladi.valvontapoytakirja

/** Same time-of-day boundaries as the Site startup screen. */
internal object ProLaunchGreeting {
    const val DURATION_MS = 2_500L

    private val words = mapOf(
        "en" to listOf("Good morning", "Good afternoon", "Good evening"),
        "fi" to listOf("Hyvää huomenta", "Hyvää päivää", "Hyvää iltaa"),
        "sv" to listOf("God morgon", "God dag", "God kväll"),
        "nb" to listOf("God morgen", "God dag", "God kveld"),
        "da" to listOf("Godmorgen", "Goddag", "Godaften"),
        "et" to listOf("Tere hommikust", "Tere päevast", "Tere õhtust"),
        "lv" to listOf("Labrīt", "Labdien", "Labvakar"),
        "lt" to listOf("Labas rytas", "Laba diena", "Labas vakaras"),
        "ru" to listOf("Доброе утро", "Добрый день", "Добрый вечер"),
        "fr" to listOf("Bonjour", "Bon après-midi", "Bonsoir"),
        "es" to listOf("Buenos días", "Buenas tardes", "Buenas noches"),
        "it" to listOf("Buongiorno", "Buon pomeriggio", "Buonasera"),
        "de" to listOf("Guten Morgen", "Guten Tag", "Guten Abend"),
        "pl" to listOf("Dzień dobry", "Dzień dobry", "Dobry wieczór"),
        "pt" to listOf("Bom dia", "Boa tarde", "Boa noite"),
        "cs" to listOf("Dobré ráno", "Dobrý den", "Dobrý večer"),
        "ro" to listOf("Bună dimineața", "Bună ziua", "Bună seara"),
        "hu" to listOf("Jó reggelt", "Jó napot", "Jó estét"),
        "el" to listOf("Καλημέρα", "Καλό απόγευμα", "Καλησπέρα"),
        "sk" to listOf("Dobré ráno", "Dobrý deň", "Dobrý večer"),
        "bg" to listOf("Добро утро", "Добър ден", "Добър вечер"),
        "hr" to listOf("Dobro jutro", "Dobar dan", "Dobra večer"),
        "sl" to listOf("Dobro jutro", "Dober dan", "Dober večer"),
        "uk" to listOf("Доброго ранку", "Добрий день", "Добрий вечір"),
        "is" to listOf("Góðan morgun", "Góðan dag", "Gott kvöld"),
        "nl" to listOf("Goedemorgen", "Goedemiddag", "Goedenavond")
    )
    val languages: Set<String> get() = words.keys

    fun shouldShow(languageChosen: Boolean, restoring: Boolean, deadline: Long, now: Long): Boolean =
        languageChosen && (!restoring || deadline > now && deadline - now <= DURATION_MS)

    fun message(language: String, hour: Int, name: String): String {
        require(hour in 0..23)
        val period = when (hour) {
            in 5..11 -> 0
            in 12..17 -> 1
            else -> 2
        }
        val text = (words[language] ?: words.getValue("en"))[period]
        val displayName = name.trim().takeIf { it.length <= 100 && it.none(Char::isISOControl) }
            ?.takeWhile { !it.isWhitespace() }.orEmpty()
        return if (displayName.isEmpty()) text else "$text, $displayName"
    }
}
