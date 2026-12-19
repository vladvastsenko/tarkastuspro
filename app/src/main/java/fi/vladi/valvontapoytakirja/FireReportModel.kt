package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.plans.PlanPin
import fi.vladi.tarkastuspoytakirja.plans.NumberedPlanPin
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

// Reuse the atomic, per-record CustomStore and existing ZIP/Drive attachment validation.
internal const val FIRE_TEMPLATE_ID = "tarkastuspro-palokatko-v1"
private const val FIRE_SAVED_TEMPLATE_PREFIX = "palokatko-template-"
internal val fireManufacturers = linkedMapOf(
    "Sewatek" to listOf("S-sarja", "S-sarja metalli- ja komposiittiputkille", "S-sarja muoviputkille ja kaapeleille", "H-sarja", "H-sarja metalli- ja komposiittiputkille", "H-sarjan välipohjamoduulit", "H2-läpivienti", "LVP", "D2-läpivienti", "Multiläpivienti", "Multiläpivienti ja metallilaippa", "Wrap", "Palokatkomansetti", "Muunnosmansetti", "SWT-100", "SWT-105", "Vuodonilmaisin palokatkolla"),
    "Hilti" to listOf("CFS-C P", "CFS-C EL", "CFS-B", "CFS-W SG", "CFS-W EL", "CFS-W P", "CFS-CC", "CFS-M RG", "CFS-S ACR", "CFS-S SIL", "CFS-CT", "CFS-CT B", "CFS-BL", "CFS-FS", "CFS-D 25", "CFS-SL GA", "CFS-CID", "CFS-F FX"),
    "Soudal" to listOf("Firecryl FR", "Soudafoam FR 2K", "Fire Blanket", "Soudacompound FR", "FIREBOARD 1-S", "FIREBOARD 2-S", "Soudagraphite FR", "Soudawrap FR", "Soudawrap P FR", "Soudagum FR CP", "Acryrub FR PS", "Soudagum FR", "Fire Board Pro"),
    // No verified penetration-seal system from Bison: user may document a product and evidence manually.
    "Bison" to emptyList<String>()
)
internal val fireSources = mapOf(
    "Sewatek" to "https://sewatek.com/tuotekelpoisuus/",
    "Hilti" to "https://www.hilti.fi/c/CLS_FIRESTOP_PROTECTION_7131/CLS_FIRESTOP_COLLARS_WRAPS_BANDAGES_7131",
    "Soudal" to "https://www.soudal.co.uk/pro/applications/fireproof-cable-ducts-and-pipe-penetrations",
    "Bison" to "https://www.bison.net/en-en/"
)
internal val fireGeneralKeys = listOf("mode", "customer", "site", "contractor", "installer", "inspector", "date", "notes", "signature")
internal val fireEntryKeys = listOf("drawingId", "location", "date", "installer", "inspector", "detail", "construction", "thickness", "density", "service", "diameter", "pipeWall", "pipeEnds", "insulation", "insulationDetail", "opening", "gap", "spacing", "depth", "backing", "fixings", "manufacturer", "product", "additional", "batch", "eta", "etaDetail", "dop", "revision", "requiredEi", "documentedEi", "rating", "quantity", "airTemp", "substrateTemp", "humidity", "conditions", "marking", "concealed", "result", "correction", "notes", "next", "before", "after")
private val fireJson = Json { ignoreUnknownKeys = true }
internal fun isFireDocument(d: CustomDocument) = d.template.id == FIRE_TEMPLATE_ID
internal fun isFireEntry(section: CustomSection) = section.id != "project"
internal fun fireFieldId(section: String, field: String) = "$section/$field"
internal fun fireFieldKey(field: CustomField) = field.id.substringAfterLast('/')
internal fun fireSection(id: String, keys: List<String>, language: String, title: String): CustomSection {
    val words = fireLabels(language)
    return CustomSection(id, title, keys.map { key ->
        CustomField(id = fireFieldId(id,key), label = if (key == "signature") customLabels(language)[33] else words.getValue(key),
            kind = when (key) {
                "before", "after" -> CustomKind.PHOTOS
                "signature" -> CustomKind.SIGNATURE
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
internal fun fireNumber(d: CustomDocument, id: String): Int =
    d.values[fireFieldId(id,"number")]?.toIntOrNull()?.takeIf { it > 0 }
        ?: (d.template.sections.filter(::isFireEntry).indexOfFirst { it.id == id } + 1).coerceAtLeast(1)

// Existing reports retain their original numbers on first migration. Never reuse deleted numbers.
internal fun normalizeFireDocument(d: CustomDocument, language: String): CustomDocument {
    require(isFireDocument(d))
    val values = d.values.toMutableMap()
    var next = maxOf(values["project/nextNumber"]?.toIntOrNull() ?: 1,
        d.template.sections.filter(::isFireEntry).maxOfOrNull { fireNumber(d,it.id) + 1 } ?: 1)
    val used = mutableSetOf<Int>()
    val sections = d.template.sections.map { section ->
        if (isFireEntry(section)) {
            var number = fireNumber(d,section.id)
            if (!used.add(number)) { number = next++; used.add(number) }
            values[fireFieldId(section.id,"number")] = number.toString()
        }
        val fresh = fireSection(section.id,if (isFireEntry(section)) fireEntryKeys else fireGeneralKeys,language,section.title)
        val old = section.fields.associateBy { it.id }
        section.copy(fields = fresh.fields.map { old[it.id] ?: it } + section.fields.filter { f -> fresh.fields.none { it.id == f.id } })
    }
    values["project/nextNumber"] = next.toString()
    return d.copy(template=d.template.copy(sections=sections),values=values)
}
internal fun addFireEntry(d: CustomDocument, language: String): CustomDocument {
    val normalized = normalizeFireDocument(d,language)
    val number = normalized.values.getValue("project/nextNumber").toInt()
    val id = customId()
    val section = fireSection(id, fireEntryKeys, language, fireText(language,"entry"))
    return normalized.copy(template = normalized.template.copy(sections = normalized.template.sections + section),
        values = normalized.values + mapOf(fireFieldId(id,"result") to "pending",fireFieldId(id,"number") to number.toString(),"project/nextNumber" to (number+1).toString()))
}
internal fun deleteFireEntry(d: CustomDocument, id: String): CustomDocument {
    require(id != "project")
    return d.copy(template = d.template.copy(sections = d.template.sections.filterNot { it.id == id }),
        values = d.values.filterKeys { !it.startsWith("$id/") },
        attachments = d.attachments.filterKeys { !it.startsWith("$id/") })
}
internal fun firePin(d: CustomDocument, sectionId: String): PlanPin? =
    d.values[fireFieldId(sectionId,"pin")]?.let { runCatching { fireJson.decodeFromString<PlanPin>(it) }.getOrNull() }
        ?.takeIf { it.valid() }?.let { pin -> d.planPages.firstOrNull { it.valid() && it.snapshotName == pin.snapshotName }?.pin(pin.x,pin.y) }
internal fun withFirePin(d: CustomDocument, sectionId: String, pin: PlanPin?): CustomDocument {
    val id = fireFieldId(sectionId,"pin")
    require(pin == null || (pin.valid() && d.planPages.any { it.valid() && it.snapshotName == pin.snapshotName }))
    return d.copy(values = if (pin == null) d.values - id else d.values + (id to fireJson.encodeToString(pin)))
}
internal fun firePins(d: CustomDocument): List<NumberedPlanPin> =
    d.template.sections.filter(::isFireEntry).mapNotNull { section ->
        firePin(d,section.id)?.let { NumberedPlanPin(fireNumber(d,section.id),it,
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
// Check only a contradiction in explicitly entered EI times; this is not a classification engine.
private fun fireEiMinutes(text: String): Int? =
    Regex("^EI\\s*(\\d{1,3})(?:\\s*[-–]?\\s*[UC]/[UC])?$", RegexOption.IGNORE_CASE)
        .matchEntire(text.trim())?.groupValues?.get(1)?.toIntOrNull()

internal fun fireEvidenceIssues(d: CustomDocument, id: String): List<String> = buildList {
    fun value(key: String) = d.values[fireFieldId(id,key)].orEmpty()
    if (d.values["project/site"].isNullOrBlank()) add("site")
    if (d.values["project/inspector"].isNullOrBlank() && value("inspector").isBlank()) add("inspector")
    listOf("location","detail","construction","service","manufacturer","product","eta","etaDetail","requiredEi","documentedEi").filter { value(it).isBlank() }.forEach { add(it) }
    val required = fireEiMinutes(value("requiredEi"))
    val documented = fireEiMinutes(value("documentedEi"))
    if (required != null && documented != null && documented < required) add("eiBelow")
    // This particular ETA is for linear joints only, not a penetration assessment.
    val eta = value("eta").trim()
    val onlyEta = Regex("^(?:ETA[ -]*)?(\\d{2})\\s*[/ -]\\s*(\\d{4})$",RegexOption.IGNORE_CASE)
        .matchEntire(eta)?.let { it.groupValues[1]+"/"+it.groupValues[2] }
    if (onlyEta in setOf("13/0335","10/0389","24/0967")) add("linearEta")
}
internal fun missingFireEvidence(d: CustomDocument): Boolean =
    d.template.sections.filter(::isFireEntry).any { s ->
        d.values[fireFieldId(s.id,"result")] == "accepted" && fireEvidenceIssues(d,s.id).isNotEmpty()
    }

internal fun updateFireField(d: CustomDocument, sectionId: String, key: String, value: String): CustomDocument {
    val fieldId = fireFieldId(sectionId,key)
    if (d.values[fieldId].orEmpty() == value) return d
    var next = d.copy(values = d.values + (fieldId to value))
    if (sectionId != "project") {
        val resultId = fireFieldId(sectionId,"result")
        if (key == "manufacturer" || key == "product") {
            val obsolete = (if (key == "manufacturer") listOf("product") else emptyList()) +
                listOf("eta","etaDetail","dop","revision","documentedEi","rating","batch")
            next = next.copy(values=next.values - obsolete.map { fireFieldId(sectionId,it) }.toSet())
        }
        if (key != "result" && d.values[resultId] == "accepted") next = next.copy(values = next.values + (resultId to "pending"))
    } else when (key) {
        "customer" -> next = withFirePages(next.copy(customerId="",customerText=value,siteId="",siteText="",
            values=next.values+("project/site" to "")),next.planPages.filter { it.standalone })
        "site" -> next = withFirePages(next.copy(siteId="",siteText=value),next.planPages.filter { it.standalone })
        "inspector" -> next = next.copy(inspectorId="",inspectorText=value)
    }
    return next
}

internal fun isFireTemplate(t: CustomTemplate) = t.id.startsWith(FIRE_SAVED_TEMPLATE_PREFIX)
private val fireReusableKeys = setOf("mode","detail","construction","service","manufacturer","product","additional","eta","etaDetail","dop","revision","requiredEi")
/** Templates carry design/product hints, never observations, measurements, signatures, evidence photos or approvals. */
internal fun makeFireTemplate(d: CustomDocument, name: String): CustomTemplate {
    require(isFireDocument(d) && name.isNotBlank())
    return CustomTemplate(FIRE_SAVED_TEMPLATE_PREFIX + customId(), name.trim(),
        d.template.sections.map { section ->
            section.copy(fields=section.fields.map { f ->
                f.copy(defaultValue = if (fireFieldKey(f) in fireReusableKeys) d.values[f.id].orEmpty() else "")
            })
        })
}
internal fun newFireFromTemplate(t: CustomTemplate, language: String): CustomDocument {
    require(isFireTemplate(t))
    var d = newFireDocument(language)
    d = deleteFireEntry(d,d.template.sections.last().id).let { it.copy(values=it.values + ("project/nextNumber" to "1")) }
    for (old in t.sections) {
        val section = if (old.id == "project") d.template.sections.first() else {
            d = addFireEntry(d,language)
            d.template.sections.last()
        }
        val allowed = old.fields.filter { fireFieldKey(it) in fireReusableKeys && it.defaultValue.isNotBlank() }
        val values = allowed.associate { fireFieldId(section.id,fireFieldKey(it)) to it.defaultValue }
        d = d.copy(values=d.values+values)
    }
    if (d.template.sections.none(::isFireEntry)) d = addFireEntry(d,language)
    return d
}
internal fun firePdfProjection(d: CustomDocument): CustomDocument {
    val l = fireLabels(d.pdfLanguage)
    val values = d.values.toMutableMap()
    val sections = d.template.sections.map { section ->
        val title = if (isFireEntry(section)) l.getValue("entry")+" #"+fireNumber(d,section.id) else l.getValue("project")
        section.copy(title = title, fields = section.fields.map { f ->
            val key = fireFieldKey(f)
            val v = values[f.id]
            if ((key == "result" && v in listOf("accepted","rejected","pending")) ||
                (key == "mode" && v in listOf("installation","inspection"))) values[f.id] = l.getValue(requireNotNull(v))
            if (key == "product" && v != null) {
                val manufacturer = d.values[fireFieldId(section.id, "manufacturer")].orEmpty()
                values[f.id] = fireProductPdfText(manufacturer, v, d.pdfLanguage)
            }
            f.copy(label = if (key == "signature") customLabels(d.pdfLanguage)[33] else l[key] ?: f.label)
        })
    }
    val notice = CustomSection("notice", "", listOf(CustomField(id="notice/warning", label=l.getValue("warning"), kind=CustomKind.HEADING)))
    val signature = sections.firstOrNull { it.id == "project" }?.fields?.firstOrNull { fireFieldKey(it) == "signature" }
    val ordered = sections.map { section ->
        val title = section.title
        section.copy(fields=section.fields.filter { fireFieldKey(it) != "signature" }.map { field ->
            if (field.kind == CustomKind.PHOTOS && isFireEntry(section)) field.copy(label="$title · ${field.label}") else field
        })
    } + notice + listOfNotNull(signature?.let { CustomSection("final-signature","",listOf(it)) })
    return d.copy(template=d.template.copy(title=l.getValue("title"), sections=ordered), values=values)
}

// A signed observation snapshot must not silently survive changes to its content.
// Changing only the PDF language does not alter the underlying findings.
internal fun reviseFireDocument(before: CustomDocument, after: CustomDocument): CustomDocument {
    if (before == after) return before
    val signatureKey = "project/signature"
    val oldAttachments = before.attachments - signatureKey
    val newAttachments = after.attachments - signatureKey
    val materialChanged = before.countryProfile != after.countryProfile || before.values != after.values || before.template != after.template ||
        before.planPages != after.planPages || oldAttachments != newAttachments ||
        before.customerId != after.customerId || before.siteId != after.siteId || before.inspectorId != after.inspectorId
    if (!materialChanged) return after
    var next = after.copy(attachments=after.attachments - signatureKey)
    val projectChanged = before.countryProfile != after.countryProfile || before.values.filterKeys { it.startsWith("project/") && it != "project/nextNumber" } !=
        after.values.filterKeys { it.startsWith("project/") && it != "project/nextNumber" } ||
        before.customerId != after.customerId || before.siteId != after.siteId || before.inspectorId != after.inspectorId
    val changedPlans = before.planPages != after.planPages
    after.template.sections.filter(::isFireEntry).forEach { section ->
        val prefix = section.id + "/"
        val result = fireFieldId(section.id,"result")
        val evidenceChanged = before.values.filterKeys { it.startsWith(prefix) && it != result } !=
            after.values.filterKeys { it.startsWith(prefix) && it != result } ||
            oldAttachments.filterKeys { it.startsWith(prefix) } != newAttachments.filterKeys { it.startsWith(prefix) }
        if ((projectChanged || changedPlans || evidenceChanged) && before.values[result] == "accepted" && next.values[result] == "accepted")
            next = next.copy(values=next.values + (result to "pending"))
    }
    return next
}

// Validation at the existing custom-record sync boundary. Legacy documents without
// stored numbering remain readable; malformed references must not be published.
internal fun validateFireReferences(d: CustomDocument) {
    if (!isFireDocument(d)) return
    validateCountryProfile(d.countryProfile,"fire")
    require(d.template.sections.count { it.id == "project" } == 1)
    require(d.planPages.all { it.valid() && (it.annotatedSnapshotName.isBlank() || it.annotationName() != null) })
    require(d.template.sections.map { it.id }.distinct().size == d.template.sections.size)
    val ids = d.template.sections.flatMap { it.fields }.map { it.id }
    require(ids.distinct().size == ids.size)
    require(d.attachments.keys.all { key ->
        d.template.sections.any { section -> section.fields.any { it.id == key && it.kind in setOf(CustomKind.PHOTOS,CustomKind.SIGNATURE) } }
    })
    require(d.planPages.map { it.snapshotName }.distinct().size == d.planPages.size)
    val entries = d.template.sections.filter(::isFireEntry)
    val numbers = entries.mapNotNull { d.values[fireFieldId(it.id,"number")] }
    require(numbers.all { it.toIntOrNull()?.let { n -> n in 1 until Int.MAX_VALUE } == true })
    require(numbers.map { it.toInt() }.distinct().size == numbers.size)
    for (entry in entries) {
        val raw = d.values[fireFieldId(entry.id,"pin")]
        if (raw != null) require(firePin(d,entry.id) != null) { "Invalid firestop plan marker" }
        val result = d.values[fireFieldId(entry.id,"result")]
        require(result == null || result in setOf("accepted","rejected","pending"))
    }
}


/** Search by stable number, drawing ID or location; never mutate the original list. */
internal fun matchingFireEntries(d: CustomDocument, query: String, result: String = ""): List<CustomSection> {
    val term = query.trim()
    return d.template.sections.filter(::isFireEntry).filter { section ->
        val id = section.id
        val number = fireNumber(d,id).toString()
        val status = d.values[fireFieldId(id,"result")] ?: "pending"
        (result.isBlank() || status == result) &&
            (term.isBlank() || term.removePrefix("#") == number ||
             listOf("drawingId","location").any { d.values[fireFieldId(id,it)].orEmpty().contains(term,ignoreCase=true) })
    }
}

/** Duplicate only reusable design/product hints, with new ID and number, not evidence. */
internal fun duplicateFireEntry(d: CustomDocument, id: String, language: String): CustomDocument {
    require(d.template.sections.any { it.id == id && isFireEntry(it) })
    val next = addFireEntry(d,language)
    val newId = next.template.sections.last().id
    val reusable = fireReusableKeys.minus("mode").mapNotNull { key ->
        d.values[fireFieldId(id,key)]?.takeIf { it.isNotBlank() }?.let { fireFieldId(newId,key) to it }
    }.toMap()
    return next.copy(values=next.values+reusable)
}


/** Plain-text legend for printing: no reliance on marker color or tiny digits. */
internal fun firePlanLegend(report: CustomDocument, snapshot: String, language: String): List<String> {
    val labels = fireLabels(language)
    return report.template.sections.filter(::isFireEntry).mapNotNull { section ->
        val pin = firePin(report,section.id)
        if (pin?.snapshotName != snapshot) return@mapNotNull null
        val id = section.id
        val rawStatus = report.values[fireFieldId(id,"result")].orEmpty()
        val status = when {
            rawStatus in setOf("accepted","rejected","pending") -> labels.getValue(rawStatus)
            rawStatus in listOf(labels.getValue("accepted"),labels.getValue("rejected"),labels.getValue("pending")) -> rawStatus
            else -> labels.getValue("pending")
        }
        listOf("#"+fireNumber(report,id),report.values[fireFieldId(id,"drawingId")].orEmpty(),
            report.values[fireFieldId(id,"location")].orEmpty(),status)
            .filter { it.isNotBlank() }.joinToString(" · ")
    }
}
