package fi.vladi.tarkastuspoytakirja.pdf

/** Public PDF names contain site information, not report IDs or internal site UUIDs. */
object PdfFileNames {
    private val forbidden = Regex("""[\\/:*?"<>|\p{Cntrl}]+""")
    private val whitespace = Regex("""\s+""")
    private val uuid = Regex("(?i)[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}")

    fun site(name: String, reference: String, address: String, fallback: String): String {
        val safeName = part(name).ifBlank {
            part(reference).takeUnless { uuid.matches(it) }.orEmpty()
        }
        val safeAddress = part(address)
        return listOf(safeName, safeAddress).filter { it.isNotBlank() }.distinct()
            .joinToString("_").ifBlank { part(fallback).ifBlank { "Report" } } + ".pdf"
    }

    /** Control title and the user-entered site detail, without a project name or ID. */
    fun report(title: String, siteDetail: String): String =
        listOf(part(title).ifBlank { "Report" }, part(siteDetail))
            .filter { it.isNotBlank() }.joinToString("_") + ".pdf"

    /** The first export keeps its plain name. Later copies get (2), (3), etc. */
    fun available(name: String, exists: (String) -> Boolean): String =
        generateSequence(1) { it + 1 }.map { revision ->
            if (revision == 1) name else "${name.removeSuffix(".pdf")} ($revision).pdf"
        }.first { !exists(it) }

    private fun part(value: String): String {
        val clean = value.replace(forbidden, "_").replace(whitespace, " ").trim('_', '.', ' ')
        // A filename component has a byte limit (including any suffix), not a character limit.
        var end = 0
        var bytes = 0
        while (end < clean.length) {
            val cp = clean.codePointAt(end)
            bytes += when { cp < 0x80 -> 1; cp < 0x800 -> 2; cp < 0x10000 -> 3; else -> 4 }
            if (bytes > 114) break
            end += Character.charCount(cp)
        }
        return clean.substring(0, end).trimEnd('_', '.', ' ')
    }
}
