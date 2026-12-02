package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.plans.PlanPin
import fi.vladi.tarkastuspoytakirja.plans.NumberedPlanPin
import fi.vladi.tarkastuspoytakirja.plans.ReportPlanPage
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDateTime

internal const val MOISTURE_TEMPLATE = "tarkastuspro-moisture-v1"
internal val moisturePurposes = listOf("survey","measurement","covering","drying","damage")
internal val moistureMethods = listOf("surface","borehole","sample","pin","monitor")
internal val moistureProjectFields = listOf("purpose","customer","site","inspector","certificate","date","reason","structure","thickness","casting","dryDirection","scope","limitations","conclusion","action","signature")
internal val moisturePointFields = listOf("location","material","notes","photos")
internal val moistureReadingFields = listOf("date","material","method","unit","scale","value","depth","instrument","serial","calibration","airTemp","airRh","sampleTemp","prepared","stabilized","uncertainty","reference","limit","scope","source","conditions","series","notes","photos")
private val moistureJson = Json { ignoreUnknownKeys=true }
internal fun isMoistureReport(d:CustomDocument)=d.template.id==MOISTURE_TEMPLATE
internal fun moistureId(s:String,k:String)="$s/$k"
internal fun moistureKey(f:CustomField)=f.id.substringAfterLast('/')
internal fun moistureValue(d:CustomDocument,s:String,k:String)=d.values[moistureId(s,k)].orEmpty()
internal fun moisturePoints(d:CustomDocument)=d.template.sections.filter { it.id.startsWith("p-") }
internal fun moistureReadings(d:CustomDocument,p:String)=d.template.sections.filter { it.id.startsWith("r-") && moistureValue(d,it.id,"parent")==p }
internal fun moistureNumber(d:CustomDocument,p:String)=moistureValue(d,p,"number").toInt()
internal fun moistureUnits(method:String)=when(method){
    "surface"->listOf("index")
    "borehole","sample"->listOf("rh")
    "pin"->listOf("mass","wme","index")
    "monitor"->listOf("rh","mass","wme","index")
    else->emptyList()
}
private fun moistureSection(id:String,fields:List<String>,lang:String,title:String):CustomSection {
    val l=moistureLabels(lang)
    return CustomSection(id,l.getValue(title),fields.map { k -> CustomField(id=moistureId(id,k),label=l.getValue(k),
        kind=when(k){"photos"->CustomKind.PHOTOS;"signature"->CustomKind.SIGNATURE;else->CustomKind.TEXT}) })
}
internal fun newMoisture(lang:String):CustomDocument = addMoisturePoint(CustomDocument(
    template=CustomTemplate(MOISTURE_TEMPLATE,moistureLabels(lang).getValue("title"),listOf(moistureSection("project",moistureProjectFields,lang,"project"))),
    pdfLanguage=lang,values=mapOf("project/purpose" to "survey","project/date" to LocalDateTime.now().withNano(0).toString(),"project/next" to "1")),lang)
internal fun addMoisturePoint(d:CustomDocument,lang:String):CustomDocument {
    val id="p-"+customId()
    val n=moistureValue(d,"project","next").toInt()
    val next=d.copy(template=d.template.copy(sections=d.template.sections+moistureSection(id,moisturePointFields,lang,"point")),
        values=d.values+mapOf(moistureId(id,"number") to n.toString(),"project/next" to (n+1).toString()))
    return addMoistureReading(next,id,lang)
}
internal fun addMoistureReading(d:CustomDocument,p:String,lang:String):CustomDocument {
    require(moisturePoints(d).any { it.id==p })
    val id="r-"+customId()
    // New readings are empty; no actual values or dates from previous measurements are overwritten.
    return d.copy(template=d.template.copy(sections=d.template.sections+moistureSection(id,moistureReadingFields,lang,"reading")),
        values=d.values+mapOf(moistureId(id,"parent") to p,moistureId(id,"date") to LocalDateTime.now().withNano(0).toString(),
            moistureId(id,"method") to "surface",moistureId(id,"unit") to "index",moistureId(id,"scope") to "strict",
            moistureId(id,"material") to moistureValue(d,p,"material")) )
}
internal fun deleteMoisturePoint(d:CustomDocument,p:String):CustomDocument {
    val ids=(moistureReadings(d,p).map { it.id }+p).toSet()
    return d.copy(template=d.template.copy(sections=d.template.sections.filterNot { it.id in ids }),
        values=d.values.filterKeys { it.substringBefore('/') !in ids },attachments=d.attachments.filterKeys { it.substringBefore('/') !in ids })
}
internal fun moistureUpdate(d:CustomDocument,s:String,k:String,v:String):CustomDocument {
    if(moistureValue(d,s,k)==v)return d
    var next=d.copy(values=d.values+(moistureId(s,k) to v))
    if(s.startsWith("p-") && k=="material") {
        // Fill only empty material snapshots of as-yet unmeasured records.
        for (r in moistureReadings(d,s)) if (moistureValue(d,r.id,"material").isBlank() && moistureValue(d,r.id,"value").isBlank())
            next=next.copy(values=next.values+(moistureId(r.id,"material") to v))
    }
    if(k in listOf("method","unit","depth","instrument","serial","calibration","series","material","scale") && s.startsWith("r-")){
        val remove=(when(k){
            "method","unit"->listOf("value","limit","source","uncertainty","reference","series")
            "series"->emptyList()
            else->listOf("series")
        }).map { moistureId(s,it) }
        next=next.copy(values=next.values-remove.toSet())
        if(k=="method")next=next.copy(values=next.values+(moistureId(s,"unit") to moistureUnits(v).firstOrNull().orEmpty()))
    }
    return next
}
internal fun moistureRevise(before:CustomDocument,after:CustomDocument):CustomDocument =
    if(before.values!=after.values || before.template!=after.template || before.planPages!=after.planPages ||
       before.attachments-"project/signature"!=after.attachments-"project/signature" ||
       before.siteId!=after.siteId || before.customerId!=after.customerId || before.inspectorId!=after.inspectorId)
        after.copy(attachments=after.attachments-"project/signature") else after
internal fun moisturePin(d:CustomDocument,p:String):PlanPin? = runCatching { moistureJson.decodeFromString<PlanPin>(moistureValue(d,p,"pin")) }.getOrNull()
    ?.takeIf { it.valid() }?.let { pin -> d.planPages.firstOrNull { it.valid() && it.snapshotName==pin.snapshotName }?.pin(pin.x,pin.y) }
internal fun moistureWithPin(d:CustomDocument,p:String,pin:PlanPin?):CustomDocument {
    require(pin==null || pin.valid() && d.planPages.any { it.valid() && it.snapshotName==pin.snapshotName })
    return d.copy(values=if(pin==null)d.values-moistureId(p,"pin") else d.values+(moistureId(p,"pin") to moistureJson.encodeToString(pin)))
}
internal fun moistureWithPages(d:CustomDocument,pages:List<ReportPlanPage>):CustomDocument {
    var next=d.copy(planPages=pages.filter { it.valid() }.distinctBy { it.snapshotName })
    moisturePoints(d).forEach { if(moisturePin(next,it.id)==null)next=moistureWithPin(next,it.id,null) }
    return next
}
internal fun moisturePins(d:CustomDocument)=moisturePoints(d).mapNotNull { p->moisturePin(d,p.id)?.let {
    NumberedPlanPin(moistureNumber(d,p.id),it,"progress",moistureValue(d,p.id,"location")) } }
internal fun moistureDecimal(s:String)=s.trim().replace(',','.').toDoubleOrNull()?.takeIf { it.isFinite() }
internal fun moistureReadingValid(d:CustomDocument,id:String):Boolean {
    val unit=moistureValue(d,id,"unit")
    val v=moistureDecimal(moistureValue(d,id,"value"))?:return false
    return unit in moistureUnits(moistureValue(d,id,"method")) && v>=0 && (unit!="rh" || v<=100) &&
        moistureValue(d,id,"material").isNotBlank() && moistureValue(d,id,"instrument").isNotBlank() &&
        (unit !in listOf("index","wme") || moistureValue(d,id,"scale").isNotBlank()) &&
        runCatching { LocalDateTime.parse(moistureValue(d,id,"date")) }.isSuccess
}
internal fun moistureComparison(d:CustomDocument,id:String):String {
    if(!moistureReadingValid(d,id)||moistureValue(d,id,"unit")!="rh")return "unknown"
    if(moistureValue(d,id,"method") !in listOf("borehole","sample","monitor") ||
        moistureValue(d,id,"source").isBlank() || moistureValue(d,id,"conditions").isBlank() ||
        moistureDecimal(moistureValue(d,id,"depth"))?.let { it>=0 }!=true ||
        moistureValue(d,id,"serial").isBlank() || moistureValue(d,id,"calibration").isBlank() ||
        moistureDecimal(moistureValue(d,id,"sampleTemp"))==null)return "unknown"
    val v=moistureDecimal(moistureValue(d,id,"value"))?:return "unknown"
    val u=moistureDecimal(moistureValue(d,id,"uncertainty"))?.takeIf { it>=0 && it<=100 }?:return "unknown"
    val limit=moistureDecimal(moistureValue(d,id,"limit"))?.takeIf { it in 0.0..100.0 }?:return "unknown"
    val inclusive=when(moistureValue(d,id,"scope")){"inclusive"->true;"strict"->false;else->return "unknown"}
    return if(if(inclusive)v+u<=limit else v+u<limit)"below"
        else if(if(inclusive)v-u>limit else v-u>=limit)"above" else "borderline"
}
internal data class MoistureTrend(val unit:String,val label:String,val dates:List<String>,val values:List<Double>)
internal fun moistureTrends(d:CustomDocument,p:String):List<MoistureTrend> {
    // Explicit user-confirmed series plus exact method, unit, depth, instrument and material.
    return moistureReadings(d,p).filter { moistureReadingValid(d,it.id) && listOf("series","instrument","serial","depth","material").all { k->moistureValue(d,it.id,k).isNotBlank() } }
        .groupBy { r->listOf("series","method","unit","depth","instrument","serial","material","scale").map { moistureValue(d,r.id,it) } }
        .filterValues { it.size>=2 }.map { (key,rows)->
            val sorted=rows.sortedBy { LocalDateTime.parse(moistureValue(d,it.id,"date")) }
            MoistureTrend(key[2],key[0],sorted.map { moistureValue(d,it.id,"date") },sorted.map { moistureDecimal(moistureValue(d,it.id,"value"))!! })
        }
}
internal fun validateMoistureReferences(d:CustomDocument) {
    if(!isMoistureReport(d))return
    val points=moisturePoints(d);val ids=points.map { it.id }.toSet()
    require(d.template.sections.count { it.id=="project" }==1)
    require(d.template.sections.map { it.id }.distinct().size==d.template.sections.size)
    require(d.template.sections.all { it.id=="project" || it.id.startsWith("p-") || it.id.startsWith("r-") && moistureValue(d,it.id,"parent") in ids })
    require(points.all { moistureReadings(d,it.id).isNotEmpty() })
    require(points.map { moistureNumber(d,it.id) }.let { it.all { n->n>0 } && it.distinct().size==it.size })
    require(moistureValue(d,"project","next").toInt()>(points.maxOfOrNull { moistureNumber(d,it.id) }?:0))
    require(d.planPages.all { it.valid() && (it.annotatedSnapshotName.isBlank() || it.annotationName()!=null) })
    require(d.planPages.map { it.snapshotName }.distinct().size==d.planPages.size)
    require(points.all { moistureValue(d,it.id,"pin").isBlank() || moisturePin(d,it.id)!=null })
    val fields=d.template.sections.flatMap { it.fields }
    require(fields.map { it.id }.distinct().size==fields.size)
    require(d.attachments.keys.all { key->fields.any { it.id==key && it.kind in setOf(CustomKind.PHOTOS,CustomKind.SIGNATURE) } })
}
internal fun moistureProjection(d:CustomDocument):CustomDocument {
    val l=moistureLabels(d.pdfLanguage)
    val values=d.values.toMutableMap()
    val sections=mutableListOf<CustomSection>()
    fun project(s:CustomSection,title:String):CustomSection=s.copy(title=title,fields=s.fields.map { f->
        val k=moistureKey(f);val v=values[f.id]
        if(k in listOf("purpose","method","unit","scope") && v in moisturePurposes+moistureMethods+listOf("index","rh","mass","wme","strict","inclusive"))values[f.id]=l[v]?:v.orEmpty()
        f.copy(label=when { f.kind==CustomKind.PHOTOS -> "$title · "+l.getValue(k); k=="scope" && s.id.startsWith("r-") -> l.getValue("limit"); else -> l.getValue(k) })
    })
    val main=d.template.sections.single { it.id=="project" }
    sections+=project(main.copy(fields=main.fields.filter { moistureKey(it)!="signature" }),l.getValue("project"))
    for(p in moisturePoints(d)){
        val title=l.getValue("point")+" #"+moistureNumber(d,p.id)
        sections+=project(p,title)
        moistureReadings(d,p.id).forEachIndexed { index,r->
            val comparison=moistureComparison(d,r.id)
            val projected=project(r,title+" · "+l.getValue("reading")+" "+(index+1))
            sections+=projected.copy(fields=projected.fields+CustomField(id=moistureId(r.id,"comparison"),label=l.getValue("comparison"),defaultValue=l.getValue(comparison)))
        }
    }
    sections+=CustomSection("notice","",listOf(CustomField(id="notice/warning",kind=CustomKind.HEADING,label=l.getValue("warning"))))
    sections+=project(main.copy(id="final-signature",fields=main.fields.filter { moistureKey(it)=="signature" }),"")
    return d.copy(template=d.template.copy(title=l.getValue("title"),sections=sections),values=values)
}

/** Time coordinate, not equally spaced observation index. */
internal fun moistureTimeFractions(trend:MoistureTrend):List<Float>{
    val times=trend.dates.map { LocalDateTime.parse(it).toEpochSecond(java.time.ZoneOffset.UTC) }
    val start=times.first()
    val span=(times.last()-start).coerceAtLeast(1)
    return times.map { ((it-start).toDouble()/span).toFloat() }
}

internal fun deleteMoistureReading(d:CustomDocument,id:String):CustomDocument {
    val p=moistureValue(d,id,"parent")
    require(moistureReadings(d,p).size>1 && moistureReadings(d,p).any{it.id==id})
    return d.copy(template=d.template.copy(sections=d.template.sections.filterNot{it.id==id}),
        values=d.values.filterKeys{!it.startsWith("$id/")},attachments=d.attachments.filterKeys{!it.startsWith("$id/")})
}
