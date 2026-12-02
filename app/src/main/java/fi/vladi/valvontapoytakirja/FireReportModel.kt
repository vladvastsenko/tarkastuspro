package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.plans.PlanPin
import fi.vladi.tarkastuspoytakirja.plans.NumberedPlanPin
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

// Reuse the atomic, per-record CustomStore and existing ZIP/Drive attachment validation.
internal const val FIRE_TEMPLATE_ID = "tarkastuspro-palokatko-v1"
internal val fireManufacturers = linkedMapOf(
    "Sewatek" to listOf("S-sarja", "H-sarja", "LVP", "D2-läpivienti", "Multiläpivienti", "Wrap", "Palokatkomansetti", "SWT-100"),
    "Hilti" to listOf("CFS-C P", "CFS-C EL", "CFS-B", "CFS-W SG", "CFS-W EL", "CFS-CC", "CFS-M RG"),
    "Soudal" to listOf("Firecryl FR", "Soudafoam FR 2K", "Fire Blanket", "Soudaseal FR"),
    // No verified penetration-seal system from Bison: user may document a product and evidence manually.
    "Bison" to emptyList<String>()
)
internal val fireSources = mapOf(
    "Sewatek" to "https://sewatek.com/tuotekelpoisuus/",
    "Hilti" to "https://www.hilti.fi/c/CLS_FIRESTOP_PROTECTION_7131/CLS_FIRESTOP_COLLARS_WRAPS_BANDAGES_7131",
    "Soudal" to "https://www.soudal.co.uk/pro/applications/fireproof-cable-ducts-and-pipe-penetrations",
    "Bison" to "https://www.bison.net/en-en/"
)
internal val fireGeneralKeys = listOf("mode", "customer", "site", "contractor", "installer", "inspector", "date", "notes")
internal val fireEntryKeys = listOf("location", "detail", "construction", "thickness", "service", "diameter", "opening", "depth", "manufacturer", "product", "additional", "batch", "eta", "dop", "rating", "conditions", "marking", "concealed", "result", "correction", "notes", "next", "before", "after")
private val fireJson = Json { ignoreUnknownKeys = true }
internal fun isFireDocument(d: CustomDocument) = d.template.id == FIRE_TEMPLATE_ID
internal fun isFireEntry(section: CustomSection) = section.id != "project"
internal fun fireFieldId(section: String, field: String) = "$section/$field"
internal fun fireFieldKey(field: CustomField) = field.id.substringAfterLast('/')
internal fun fireSection(id: String, keys: List<String>, language: String, title: String): CustomSection {
    val words = fireLabels(language)
    return CustomSection(id, title, keys.map { key ->
        CustomField(id = fireFieldId(id,key), label = words.getValue(key),
            kind = when (key) {
                "before", "after" -> CustomKind.PHOTOS
                "date", "next" -> CustomKind.DATE_TIME
                else -> CustomKind.TEXT
            }, photoColumns = 2, photoRows = 2)
    })
}
internal fun newFireDocument(language: String): CustomDocument {
    val section = fireSection("project", fireGeneralKeys, language, fireText(language,"project"))
    return addFireEntry(CustomDocument(template = CustomTemplate(FIRE_TEMPLATE_ID, fireText(language,"title"), listOf(section)),
        pdfLanguage = language, values = mapOf("project/date" to LocalDate.now().toString(), "project/mode" to "installation")), language)
}
internal fun addFireEntry(d: CustomDocument, language: String): CustomDocument {
    val id = customId()
    val section = fireSection(id, fireEntryKeys, language, fireText(language,"entry"))
    return d.copy(template = d.template.copy(sections = d.template.sections + section),
        values = d.values + (fireFieldId(id,"result") to "pending"))
}
internal fun deleteFireEntry(d: CustomDocument, id: String): CustomDocument {
    require(id != "project")
    return d.copy(template = d.template.copy(sections = d.template.sections.filterNot { it.id == id }),
        values = d.values.filterKeys { !it.startsWith("$id/") },
        attachments = d.attachments.filterKeys { !it.startsWith("$id/") })
}
internal fun firePin(d: CustomDocument, sectionId: String): PlanPin? =
    d.values[fireFieldId(sectionId,"pin")]?.let { runCatching { fireJson.decodeFromString<PlanPin>(it) }.getOrNull() }
        ?.takeIf { pin -> pin.valid() && d.planPages.any { it.valid() && it.snapshotName == pin.snapshotName } }
internal fun withFirePin(d: CustomDocument, sectionId: String, pin: PlanPin?): CustomDocument {
    val id = fireFieldId(sectionId,"pin")
    return d.copy(values = if (pin == null) d.values - id else d.values + (id to fireJson.encodeToString(pin)))
}
internal fun firePins(d: CustomDocument): List<NumberedPlanPin> =
    d.template.sections.filter(::isFireEntry).mapIndexedNotNull { i, section ->
        firePin(d,section.id)?.let { NumberedPlanPin(i+1,it,
            if (d.values[fireFieldId(section.id,"result")] == "accepted") "verified" else "",
            d.values[fireFieldId(section.id,"location")].orEmpty()) }
    }
internal fun withFirePages(d: CustomDocument, pages: List<fi.vladi.tarkastuspoytakirja.plans.ReportPlanPage>): CustomDocument {
    var updated = d.copy(planPages = pages.filter { it.valid() }.distinctBy { it.snapshotName })
    d.template.sections.filter(::isFireEntry).forEach { s ->
        if (firePin(updated,s.id) == null) updated = withFirePin(updated,s.id,null)
    }
    return updated
}
// Acceptance is a human finding, not an automatically calculated rating or product approval.
internal fun missingFireEvidence(d: CustomDocument): Boolean =
    d.template.sections.filter(::isFireEntry).any { s ->
        d.values[fireFieldId(s.id,"result")] == "accepted" &&
            listOf("location","detail","construction","service","manufacturer","product","eta","rating").any { d.values[fireFieldId(s.id,it)].isNullOrBlank() }
    }
internal fun firePdfProjection(d: CustomDocument): CustomDocument {
    val l = fireLabels(d.pdfLanguage)
    var index = 0
    val values = d.values.toMutableMap()
    val sections = d.template.sections.map { section ->
        val title = if (isFireEntry(section)) l.getValue("entry")+" #"+(++index) else l.getValue("project")
        section.copy(title = title, fields = section.fields.map { f ->
            val key = fireFieldKey(f)
            val v = values[f.id]
            if ((key == "result" && v in listOf("accepted","rejected","pending")) ||
                (key == "mode" && v in listOf("installation","inspection"))) values[f.id] = l.getValue(requireNotNull(v))
            f.copy(label = l[key] ?: f.label)
        })
    }
    val notice = CustomSection("notice", "", listOf(CustomField(id="notice/warning", label=l.getValue("warning"), kind=CustomKind.HEADING)))
    return d.copy(template=d.template.copy(title=l.getValue("title"), sections=sections+notice), values=values)
}
