package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.plans.PlanPin
import fi.vladi.tarkastuspoytakirja.plans.NumberedPlanPin
import fi.vladi.tarkastuspoytakirja.plans.ReportPlanPage
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDateTime

internal const val MOISTURE_TEMPLATE = "tarkastuspro-moisture-v1"
internal val moisturePurposes = listOf("survey","measurement","covering","drying","damage")
internal val rbkMethods = setOf("rbkConcrete","rbkScreed")
internal val moistureMethods = listOf("surface","borehole","sample","pin","monitor","carbide","hood","gravimetric")+rbkMethods
internal val moistureProjectFields = listOf("purpose","customer","site","inspector","certificate","date","reason","structure","thickness","casting","dryDirection","scope","limitations","conclusion","action","signature")
internal val moisturePointFields = listOf("location","material","notes","photos")
internal val moistureReadingFields = listOf("date","material","method","unit","instrument","serial","calibration","scale","depth","assessmentDepth","screedThickness","sampleRange","sampleMass","pressure","wetMass","dryMass","ovenTemp","heating","coveringType","testMinutes","protocol","dryEnd","prepared","probeTime","seal","requiredWait","stabilized","airTemp","airRh","sampleTemp","rbkRaw","rbkCalibrated","rbkTempCorrection","rbkCapacityCorrection","uncertainty","value","reference","limit","scope","source","conditions","rbkEvidence","reviewed","series","notes","photos")
private val moistureJson = Json { ignoreUnknownKeys=true }
internal fun isMoistureReport(d:CustomDocument)=d.template.id==MOISTURE_TEMPLATE
internal fun moistureId(s:String,k:String)="$s/$k"
internal fun moistureKey(f:CustomField)=f.id.substringAfterLast('/')
internal fun moistureValue(d:CustomDocument,s:String,k:String)=d.values[moistureId(s,k)].orEmpty()
internal fun moisturePoints(d:CustomDocument)=d.template.sections.filter { it.id.startsWith("p-") }
internal fun moistureReadings(d:CustomDocument,p:String)=d.template.sections.filter { it.id.startsWith("r-") && moistureValue(d,it.id,"parent")==p }
internal fun moistureNumber(d:CustomDocument,p:String)=moistureValue(d,p,"number").toInt()
internal fun moistureUnits(method:String)=when(method){
    "surface"->listOf("index","deviceMass")
    "borehole","sample","hood"->listOf("rh")
    "carbide"->listOf("cmPct")
    "gravimetric"->listOf("dryMassPct")
    "rbkConcrete","rbkScreed"->listOf("rbkFinal")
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
    if(moistureValue(d,s,k)==v && !(k=="source" && moistureValue(d,s,"sourceReferenceUrl").isNotBlank()))return d
    var next=d.copy(values=d.values+(moistureId(s,k) to v))
    if(s.startsWith("p-") && k=="material") {
        // Fill only empty material snapshots of as-yet unmeasured records.
        for (r in moistureReadings(d,s)) if (moistureValue(d,r.id,"value").isBlank() && moistureValue(d,r.id,"material") in listOf("",moistureValue(d,s,"material")))
            next=next.copy(values=next.values+(moistureId(r.id,"material") to v))
    }
    if(k in listOf("method","unit","depth","instrument","serial","calibration","series","material","scale") && s.startsWith("r-")){
        val remove=(when(k){
            "method"->listOf("value","limit","source","uncertainty","reference","series","assessmentDepth","scale","prepared","probeTime","stabilized","conditions","depth","instrument","serial","calibration","sampleMass","pressure","sampleRange","heating","coveringType","testMinutes","requiredWait","protocol","seal","screedThickness","wetMass","dryMass","ovenTemp","dryEnd","rbkRaw","rbkCalibrated","rbkTempCorrection","rbkCapacityCorrection","rbkEvidence")
            "unit"->listOf("value","limit","source","uncertainty","reference","series","assessmentDepth","scale","conditions")
            "instrument"->listOf("series","serial","calibration","uncertainty","conditions")
            "serial"->listOf("series","calibration","uncertainty","conditions")
            "series"->emptyList()
            "material","depth"->listOf("series","source","limit","assessmentDepth")
            else->listOf("series")
        }).map { moistureId(s,it) }
        next=next.copy(values=next.values-remove.toSet())
        if(k=="method" || k=="instrument"){
            val allowed=moistureDeviceUnits(moistureValue(next,s,"method"),moistureValue(next,s,"instrument"))
            if(moistureValue(next,s,"unit") !in allowed) {
                val cleared=listOf("value","limit","source","uncertainty","reference","series","assessmentDepth","scale").map{moistureId(s,it)}.toSet()
                next=next.copy(values=(next.values-cleared)+(moistureId(s,"unit") to allowed.firstOrNull().orEmpty()))
            }
        }
    }
    if(s.startsWith("r-") && k in listOf("sampleRange","heating","coveringType","protocol","screedThickness","sampleMass","requiredWait","seal","testMinutes","ovenTemp","dryEnd"))next=next.copy(values=next.values-moistureId(s,"series"))
    if(s.startsWith("r-") && moistureValue(next,s,"method")=="gravimetric" && k in listOf("wetMass","dryMass","ovenTemp","testMinutes","protocol","sampleRange","instrument","serial","calibration","material","depth"))next=next.copy(values=next.values-moistureId(s,"dryEnd"))
    if(s.startsWith("r-") && moistureValue(next,s,"method")=="gravimetric" && k in listOf("wetMass","dryMass","value")) {
        val calculated=gravimetricReading(moistureValue(next,s,"wetMass"),moistureValue(next,s,"dryMass"))
        next=next.copy(values=if(calculated==null)next.values-moistureId(s,"value") else next.values+(moistureId(s,"value") to calculated))
    }
    if(s.startsWith("r-") && moistureValue(next,s,"method") in rbkMethods) {
        if(moistureValue(next,s,"method")=="rbkScreed" && k in listOf("method","sampleTemp","rbkTempCorrection")){
            val correction=rbkScreedTemperatureCorrection(moistureValue(next,s,"sampleTemp"))
            next=next.copy(values=if(correction==null)next.values-moistureId(s,"rbkTempCorrection")
                else next.values+(moistureId(s,"rbkTempCorrection") to correction))
        }
        if(k!="rbkEvidence"){
            val calculated=rbkFinalReading(next,s)
            next=next.copy(values=if(calculated==null)next.values-moistureId(s,"value") else next.values+(moistureId(s,"value") to calculated))
        }
        // External signed protocol refers to a particular set of measured data.
        if(k !in listOf("rbkEvidence","notes","series","reviewed","photos"))next=next.copy(values=next.values-moistureId(s,"rbkEvidence"))
    }
    if(s.startsWith("r-") && k !in listOf("reviewed","series","notes")) next=next.copy(values=next.values-moistureId(s,"reviewed"))
    if (k == "source" || moistureValue(next, s, "source").isEmpty()) {
        next = next.copy(values = next.values - moistureId(s, "sourceReferenceUrl"))
    }
    return next
}
internal fun moistureRevise(before:CustomDocument,after:CustomDocument):CustomDocument {
    val contextChanged=before.countryProfile!=after.countryProfile || before.siteId!=after.siteId || before.customerId!=after.customerId ||
        before.inspectorId!=after.inspectorId ||
        listOf("site","address","customer","installer","inspector","certificate","structure","thickness","dryDirection","purpose").any { moistureValue(before,"project",it)!=moistureValue(after,"project",it) }
    val affected=moisturePoints(after).filter{p->contextChanged || before.planPages!=after.planPages ||
        moistureValue(before,p.id,"pin")!=moistureValue(after,p.id,"pin") || listOf("location","material").any{
        moistureValue(before,p.id,it)!=moistureValue(after,p.id,it)}}.flatMap{p->moistureReadings(after,p.id)}.map{moistureId(it.id,"reviewed")}.toSet()
    val changedEvidence=moisturePoints(after).flatMap{p->moistureReadings(after,p.id).filter{r->
        proPhotoEvidenceChanged(before,after,moistureId(r.id,"photos")) ||
        proPhotoEvidenceChanged(before,after,moistureId(p.id,"photos"))
    }}.map{moistureId(it.id,"reviewed")}.toSet()
    val affectedRbk=(affected+changedEvidence).map{it.substringBefore('/')}.filter{
        moistureValue(after,it,"method") in rbkMethods
    }.map{moistureId(it,"rbkEvidence")}.toSet()
    val next=after.copy(values=after.values-affected-changedEvidence-affectedRbk)
    return if(before.countryProfile!=next.countryProfile || before.values!=next.values || before.template!=next.template || before.planPages!=next.planPages ||
       before.attachments-"project/signature"!=next.attachments-"project/signature" ||
       before.siteId!=next.siteId || before.customerId!=next.customerId || before.inspectorId!=next.inspectorId)
        next.copy(attachments=next.attachments-"project/signature") else next
}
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
    NumberedPlanPin(moistureNumber(d,p.id),it,"moisture-"+moisturePointStatus(d,p.id),moistureValue(d,p.id,"location")) } }
private fun moistureExactDecimal(s:String):java.math.BigDecimal? {
    val raw=s.trim().replace(',','.')
    if(raw.length>32 || !Regex("^[+-]?(?:[0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)$").matches(raw))return null
    return raw.toBigDecimalOrNull()
}
internal fun moistureDecimal(s:String)=moistureExactDecimal(s)?.toDouble()?.takeIf { it.isFinite() }
/** Dry-mass basis. No conversion to CM, RH or electrical moisture scales. */
internal fun gravimetricReading(wet:String,dry:String):String? {
    val w=moistureExactDecimal(wet)?:return null
    val d=moistureExactDecimal(dry)?.takeIf{it.signum()>0}?:return null
    if(w<d)return null
    return (w-d).multiply(java.math.BigDecimal("100")).divide(d,3,java.math.RoundingMode.HALF_UP)
        .stripTrailingZeros().toPlainString().takeIf{it.length<=32}
}
/** Flik 28 §28.1.1.2: screed temperature correction, on the 20 °C basis.
 * Does not determine concrete correction factors or calibration/uncertainty.
 */
internal fun rbkScreedTemperatureCorrection(temperature:String):String? {
    val t=moistureExactDecimal(temperature)?.takeIf{it>=java.math.BigDecimal("15") && it<=java.math.BigDecimal("25")}?:return null
    return (java.math.BigDecimal("20")-t).multiply(java.math.BigDecimal("0.2"))
        .setScale(1,java.math.RoundingMode.HALF_UP).toPlainString()
}
/** Flik 28, fig. 28.2; only exact known catalog sensors, not unrelated Testo instruments. */
internal fun rbkKnownCapacityCorrection(device:String):String? = when(device.trim().lowercase(java.util.Locale.ROOT)){
    "vaisala hmp40s (rbk)", "testo 605-h1 (rbk)" -> "0.5"
    else -> null
}
/** Sums documented RBK components. Does not determine calibration or uncertainty. */
internal fun rbkFinalReading(d:CustomDocument,id:String):String? {
    val method=moistureValue(d,id,"method")
    if(method !in rbkMethods)return null
    fun amount(k:String)=moistureExactDecimal(moistureValue(d,id,k))?.takeIf{it.stripTrailingZeros().scale()<=1}
    val zero=java.math.BigDecimal.ZERO;val hundred=java.math.BigDecimal("100")
    val calibrated=amount("rbkCalibrated")?.takeIf{it>=zero && it<=hundred}?:return null
    val temp=amount("rbkTempCorrection")?:return null
    if(method=="rbkScreed"){
        val expected=rbkScreedTemperatureCorrection(moistureValue(d,id,"sampleTemp"))?:return null
        if(temp.compareTo(java.math.BigDecimal(expected))!=0)return null
    }
    val capacity=amount("rbkCapacityCorrection")?.takeIf{it>=zero && it<=hundred}?:return null
    val knownCapacity=rbkKnownCapacityCorrection(moistureValue(d,id,"instrument"))
    if(knownCapacity!=null && capacity.compareTo(java.math.BigDecimal(knownCapacity))!=0)return null
    val uncertainty=amount("uncertainty")?.takeIf{it>=zero && it<=hundred}?:return null
    val corrected=calibrated+temp+capacity
    if(corrected<zero || corrected>hundred)return null
    return (corrected+uncertainty).setScale(if(method=="rbkConcrete")1 else 0,java.math.RoundingMode.HALF_UP).toPlainString()
}
internal fun moistureReadingValid(d:CustomDocument,id:String):Boolean {
    val unit=moistureValue(d,id,"unit")
    val v=moistureDecimal(moistureValue(d,id,"value"))?:return false
    val method=moistureValue(d,id,"method")
    val device=moistureValue(d,id,"instrument")
    fun optionalNumber(key:String,valid:(Double)->Boolean):Boolean {
        val raw=moistureValue(d,id,key)
        return raw.isBlank() || moistureDecimal(raw)?.let(valid)==true
    }
    return unit in moistureDeviceUnits(method,device) && v>=0 && (unit !in listOf("rh","cmPct") || v<=100) &&
        (!(unit=="deviceMass" && device.equals("Tramex CME5",true)) || v<=6.0) &&
        (!(unit=="deviceMass" && device.equals("Tramex CMEX5",true)) || v<=6.9) &&
        optionalNumber("depth"){it>=0} && optionalNumber("airRh"){it in 0.0..100.0} &&
        optionalNumber("airTemp"){it>=-273.15} && optionalNumber("sampleTemp"){it>=-273.15} &&
        optionalNumber("uncertainty"){it>=0} && optionalNumber("assessmentDepth"){it>0} &&
        optionalNumber("limit"){it in 0.0..100.0} &&
        moistureValue(d,id,"material").isNotBlank() && moistureValue(d,id,"instrument").isNotBlank() &&
        (unit in listOf("rh","cmPct","dryMassPct","rbkFinal") || moistureValue(d,id,"scale").isNotBlank()) &&
        moistureExtraEvidenceValid(d,id) &&
        runCatching { LocalDateTime.parse(moistureValue(d,id,"date")) }.isSuccess
}
internal fun moistureComparison(d:CustomDocument,id:String):String {
    val unit=moistureValue(d,id,"unit")
    val method=moistureValue(d,id,"method")
    if(!moistureReadingValid(d,id)||unit !in listOf("rh","cmPct") || moistureValue(d,id,"reviewed")!="yes" || moistureTimingIssue(d,id))return "unknown"
    if(method !in listOf("borehole","sample","monitor","carbide","hood") ||
        moistureValue(d,id,"source").isBlank() || moistureValue(d,id,"conditions").isBlank() ||
        moistureValue(d,id,"serial").isBlank() || moistureValue(d,id,"calibration").isBlank() ||
        moistureDecimal(moistureValue(d,id,"sampleTemp"))==null)return "unknown"
    if(method in listOf("borehole","sample","monitor")){
        val actual=moistureDecimal(moistureValue(d,id,"depth"))?.takeIf{it>=0}?:return "unknown"
        val target=moistureDecimal(moistureValue(d,id,"assessmentDepth"))?.takeIf{it>0}?:return "unknown"
        if(kotlin.math.abs(actual-target)>0.001)return "unknown"
    }
    val v=moistureExactDecimal(moistureValue(d,id,"value"))?:return "unknown"
    val u=moistureExactDecimal(moistureValue(d,id,"uncertainty"))?.takeIf { it.signum()>=0 && it<=java.math.BigDecimal("100") }?:return "unknown"
    val limit=moistureExactDecimal(moistureValue(d,id,"limit"))?.takeIf { it.signum()>=0 && it<=java.math.BigDecimal("100") }?:return "unknown"
    val inclusive=when(moistureValue(d,id,"scope")){"inclusive"->true;"strict"->false;else->return "unknown"}
    return if(if(inclusive)v+u<=limit else v+u<limit)"below"
        else if(if(inclusive)v-u>limit else v-u>=limit)"above" else "borderline"
}
internal data class MoistureTrend(val unit:String,val label:String,val dates:List<String>,val values:List<Double>)
internal fun moistureTrends(d:CustomDocument,p:String):List<MoistureTrend> {
    // Explicit user-confirmed series plus exact method, unit, depth, instrument and material.
    return moistureReadings(d,p).filter { moistureReadingValid(d,it.id) && moistureValue(d,it.id,"method") !in rbkMethods && (listOf("series","instrument","serial","material")+if(moistureValue(d,it.id,"method") in listOf("carbide","hood")) emptyList() else listOf("depth")).all { k->moistureValue(d,it.id,k).isNotBlank() } }
        .groupBy { r->listOf("series","method","unit","depth","instrument","serial","material","scale","calibration","sampleRange","heating","coveringType","sampleMass","protocol","screedThickness","requiredWait","testMinutes","ovenTemp").map { moistureValue(d,r.id,it) } }
        .filterValues { rows->val dates=rows.map{LocalDateTime.parse(moistureValue(d,it.id,"date"))}; dates.size>=2 && dates.distinct().size==dates.size }.map { (key,rows)->
            val sorted=rows.sortedBy { LocalDateTime.parse(moistureValue(d,it.id,"date")) }
            MoistureTrend(key[2],key[0],sorted.map { moistureValue(d,it.id,"date") },sorted.map { moistureDecimal(moistureValue(d,it.id,"value"))!! })
        }
}
internal fun validateMoistureReferences(d:CustomDocument) {
    if(!isMoistureReport(d))return
    validateCountryProfile(d.countryProfile,"moisture")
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
    for(section in d.template.sections) {
        val expected=when { section.id=="project"->moistureProjectFields;section.id.startsWith("p-")->moisturePointFields;else->moistureReadingFields }
        require(section.fields.all { f->f.id.startsWith(section.id+"/") && moistureKey(f) in expected &&
            f.kind==when(moistureKey(f)){"photos"->CustomKind.PHOTOS;"signature"->CustomKind.SIGNATURE;else->CustomKind.TEXT} })
    }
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
        if (k == "source" && !v.isNullOrBlank()) values[f.id] = moistureSourceText(d, s.id, d.pdfLanguage)
        if(k in listOf("purpose","method","unit","scope","reviewed","seal","dryEnd") && v in moisturePurposes+moistureMethods+listOf("index","rh","mass","wme","deviceMass","cmPct","dryMassPct","rbkFinal","strict","inclusive","yes","no"))values[f.id]=l[v]?:v.orEmpty()
        f.copy(label=when { f.kind==CustomKind.PHOTOS -> "$title · "+l.getValue(k); k=="scope" && s.id.startsWith("r-") -> l.getValue("limit"); k=="uncertainty" && s.id.startsWith("r-") && moistureValue(d,s.id,"method") in rbkMethods -> l.getValue(k)+" (% RH)"; k=="value" && s.id.startsWith("r-") && moistureValue(d,s.id,"method") in rbkMethods -> l.getValue("rbkFinal"); k in listOf("value","limit","uncertainty") && s.id.startsWith("r-") && moistureValue(d,s.id,"method") in listOf("carbide","hood","gravimetric") -> l.getValue(k)+" ("+(l[moistureValue(d,s.id,"unit")]?:moistureValue(d,s.id,"unit"))+")"; else -> l.getValue(k) })
    })
    val main=d.template.sections.single { it.id=="project" }
    val issues=moistureExportIssues(d,d.pdfLanguage)
    if(issues.isNotEmpty()){
        sections+=CustomSection("incomplete-moisture","",listOf(CustomField(id="incomplete-moisture/status",kind=CustomKind.HEADING,
            label=proIncompleteMoistureText(d.pdfLanguage)+"\n"+issues.joinToString("\n"))))
    }
    sections+=project(main.copy(fields=main.fields.filter { moistureKey(it)!="signature" }),l.getValue("project"))
    for(p in moisturePoints(d)){
        val title=l.getValue("point")+" #"+moistureNumber(d,p.id)
        sections+=project(p,title)
        moistureReadings(d,p.id).forEachIndexed { index,r->
            val comparison=if(issues.isNotEmpty())"unknown" else moistureComparison(d,r.id)
            val method=moistureValue(d,r.id,"method")
            val unit=moistureValue(d,r.id,"unit")
            // Legacy methods retain their original export fields; only new methods use the new method-specific form.
            val relevant=if(method in listOf("carbide","hood","gravimetric") || method in rbkMethods)r.copy(fields=r.fields.filter{moistureFieldVisible(moistureKey(it),method,unit)})else r
            val projected=project(relevant,title+" · "+l.getValue("reading")+" "+(index+1))
            sections+=projected.copy(fields=projected.fields+CustomField(id=moistureId(r.id,"comparison"),label=l.getValue("comparison"),defaultValue=l.getValue(comparison))+
                (if(method in rbkMethods)listOf(CustomField(id=moistureId(r.id,"rbkNotice"),kind=CustomKind.HEADING,label=l.getValue("rbkNotice")))else emptyList()))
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

internal fun normalizeMoisture(d:CustomDocument,lang:String):CustomDocument {
    val sections=d.template.sections.map { section ->
        val keys=when { section.id=="project"->moistureProjectFields;section.id.startsWith("p-")->moisturePointFields;else->moistureReadingFields }
        val fresh=moistureSection(section.id,keys,lang,when {section.id=="project"->"project";section.id.startsWith("p-")->"point";else->"reading"})
        val old=section.fields.associateBy{it.id}
        section.copy(fields=fresh.fields.map{old[it.id]?:it}+section.fields.filter{f->fresh.fields.none{it.id==f.id}})
    }
    return d.copy(template=d.template.copy(sections=sections))
}
internal fun simpleSlabDepth(thickness:Double,sides:Int):Double? =
    thickness.takeIf{it.isFinite()&&it>0&&sides in 1..2}?.let{it*(if(sides==1)0.4 else 0.2)}
// For SHM40 the manufacturer manual specifies a 72 h hole interval and
// 30 min after insertion of a probe; do not generalize to other devices.
internal fun moistureTimingIssue(d:CustomDocument,id:String):Boolean {
    fun time(k:String)=runCatching{LocalDateTime.parse(moistureValue(d,id,k))}.getOrNull()
    val method=moistureValue(d,id,"method")
    if(method=="hood")return !moistureExtraEvidenceValid(d,id)
    if(method !in listOf("borehole","sample","monitor"))return false
    val read=time("date")?:return true
    val prepared=time("prepared")?:return true
    val settled=time("stabilized")?:return true
    if(prepared>settled||settled>read)return true
    if(method=="borehole"){
        val inserted=time("probeTime")?:return true
        if(inserted<prepared||inserted>settled)return true
        val instrument=moistureValue(d,id,"instrument")
        if(instrument.contains("SHM40",true)||instrument.contains("HMP40S",true)){
            if(java.time.Duration.between(prepared,read).toMinutes()<4320 ||
                java.time.Duration.between(inserted,settled).toMinutes()<30)return true
        }
    }
    return false
}
internal fun moisturePointStatus(d:CustomDocument,p:String):String {
    val latest=moistureLatestReading(d,p)?:return "unknown"
    return moistureComparison(d,latest.id)
}
internal fun moisturePlanLegend(d:CustomDocument,pins:List<NumberedPlanPin>,snapshot:String,lang:String):List<String>{
    val l=moistureLabels(lang)
    return pins.filter{it.pin.snapshotName==snapshot}.map{pin->
        val p=moisturePoints(d).firstOrNull{moistureNumber(d,it.id)==pin.number}
        val latest=p?.let{moistureLatestReading(d,it.id)}
        val unit=latest?.let{moistureValue(d,it.id,"unit")}.orEmpty()
        val value=latest?.let{moistureValue(d,it.id,"value")}.orEmpty()
        listOf("#"+pin.number,pin.description,latest?.let{moistureValue(d,it.id,"date")}.orEmpty(),
            if(value.isBlank())"" else value+" "+(l[unit]?:unit),l[pin.status.removePrefix("moisture-")]?:l.getValue("unknown")).filter{it.isNotBlank()}.joinToString(" · ")
    }
}

/** Invalid timestamps or conflicting latest timestamps cannot imply a safe result. */
internal fun moistureLatestReading(d:CustomDocument,p:String):CustomSection? {
    val rows=moistureReadings(d,p)
    val timed=rows.map{row->row to (runCatching{LocalDateTime.parse(moistureValue(d,row.id,"date"))}.getOrNull()?:return null)}
    val latest=timed.maxOfOrNull{it.second}?:return null
    return timed.filter{it.second==latest}.singleOrNull()?.first
}
internal fun moistureChartBounds(t:MoistureTrend):Pair<Double,Double>{
    if(t.unit=="rh")return 0.0 to 100.0
    if(t.unit=="rbkFinal")return 0.0 to (t.values.maxOrNull()?:100.0).coerceAtLeast(100.0)
    val high=t.values.maxOrNull()?:0.0
    return 0.0 to high.coerceAtLeast(1.0)
}
internal fun moistureExportIssues(d:CustomDocument,lang:String):List<String>{
    val l=moistureLabels(lang)
    val issues=mutableListOf<String>()
    if(proPartyValue(d,"site").isBlank() && proPartyValue(d,"address").isBlank())issues+=l.getValue("site")
    if(proPartyValue(d,"inspector").isBlank())issues+=l.getValue("inspector")
    if(moistureValue(d,"project","purpose") !in moisturePurposes)issues+=l.getValue("purpose")
    if(runCatching{LocalDateTime.parse(moistureValue(d,"project","date"))}.isFailure)issues+=l.getValue("date")
    val thickness=moistureValue(d,"project","thickness")
    if(thickness.isNotBlank() && moistureDecimal(thickness)?.let{it>0}!=true)issues+=l.getValue("thickness")
    if(moisturePoints(d).isEmpty())issues+=l.getValue("point")
    for(p in moisturePoints(d)){
        val label="#"+moistureNumber(d,p.id)
        for(k in listOf("location","material"))if(moistureValue(d,p.id,k).isBlank())issues+="$label · "+l.getValue(k)
        moistureReadings(d,p.id).forEachIndexed{i,r->if(!moistureReadingValid(d,r.id))issues+="$label · "+l.getValue("reading")+" "+(i+1)+" · "+l.getValue("invalid")}
    }
    return issues
}

/** Explicit repeat action copies setup, never measured evidence or review. */
internal fun repeatMoistureSetup(d:CustomDocument,p:String,id:String,lang:String):CustomDocument {
    require(moistureReadings(d,p).any{it.id==id})
    val next=addMoistureReading(d,p,lang)
    val fresh=moistureReadings(next,p).last().id
    val keys=listOf("material","method","unit","instrument","serial","scale","depth")
    val copied=keys.associate{moistureId(fresh,it) to moistureValue(d,id,it)}
    return next.copy(values=next.values+copied)
}
internal fun matchingMoisturePoints(d:CustomDocument,query:String):List<CustomSection>{
    val term=query.trim()
    return moisturePoints(d).filter{term.isBlank() || term.removePrefix("#")==moistureNumber(d,it.id).toString() ||
        moistureValue(d,it.id,"location").contains(term,ignoreCase=true)}
}

/** Record instrument output, never calculate CM from pressure or convert CM into RH. */
internal fun moistureExtraEvidenceValid(d:CustomDocument,id:String):Boolean {
    fun v(k:String)=moistureValue(d,id,k)
    fun positive(k:String)=moistureDecimal(v(k))?.let{it>0}==true
    return when(v("method")){
        "carbide" -> positive("sampleMass") && moistureDecimal(v("pressure"))?.let{it>=0}==true &&
            positive("testMinutes") && positive("screedThickness") &&
            listOf("sampleRange","heating","coveringType","protocol").all{v(it).isNotBlank()}
        "rbkConcrete","rbkScreed" -> {
            val calculated=rbkFinalReading(d,id)
            val read=runCatching{LocalDateTime.parse(v("date"))}.getOrNull()?:return false
            val prep=runCatching{LocalDateTime.parse(v("prepared"))}.getOrNull()?:return false
            val stable=runCatching{LocalDateTime.parse(v("stabilized"))}.getOrNull()?:return false
            val t=moistureDecimal(v("sampleTemp"))?:return false
            if(calculated==null || moistureExactDecimal(v("value"))?.compareTo(java.math.BigDecimal(calculated))!=0 ||
                moistureDecimal(v("rbkRaw"))?.let{it in 0.0..100.0}!=true ||
                t !in 15.0..25.0 || prep>stable || stable>read ||
                listOf("serial","calibration","protocol","rbkEvidence","conditions").any{v(it).isBlank()})return false
            if(v("method")=="rbkConcrete"){
                val inserted=runCatching{LocalDateTime.parse(v("probeTime"))}.getOrNull()?:return false
                if(!positive("depth") || inserted<prep || inserted>stable)return false
                val hmp=v("instrument").contains("HMP40S",true)
                val testo=v("instrument").equals("Testo 605-H1 (RBK)",true)
                if(hmp || testo){
                    // Flik 11 p. 4 / Flik 10 p. 2: distinct instrument depth ranges.
                    val maxDepth=if(testo)90.0 else 170.0
                    if(moistureDecimal(v("depth"))?.let{it in 35.0..maxDepth}!=true)return false
                    val install=java.time.Duration.between(prep,inserted)
                    if(install<java.time.Duration.ofDays(3) || install>java.time.Duration.ofDays(5) ||
                        java.time.Duration.between(inserted,read)<java.time.Duration.ofDays(3) ||
                        java.time.Duration.between(prep,read)>java.time.Duration.ofDays(10))return false
                }
            }else if(!positive("screedThickness") || v("sampleRange").isBlank())return false
            true
        }
        "gravimetric" -> {
            val calculated=gravimetricReading(v("wetMass"),v("dryMass"))
            calculated!=null && moistureExactDecimal(v("value"))?.compareTo(java.math.BigDecimal(calculated))==0 &&
                positive("ovenTemp") && positive("testMinutes") && v("dryEnd")=="yes" &&
                v("sampleRange").isNotBlank() && v("protocol").isNotBlank()
        }
        "hood" -> {
            val installed=runCatching{LocalDateTime.parse(v("prepared"))}.getOrNull()?:return false
            val stable=runCatching{LocalDateTime.parse(v("stabilized"))}.getOrNull()?:return false
            val measured=runCatching{LocalDateTime.parse(v("date"))}.getOrNull()?:return false
            val required=moistureDecimal(v("requiredWait"))?.takeIf{it>0}?:return false
            v("seal")=="yes" && v("protocol").isNotBlank() && installed<=stable && stable<=measured &&
                java.time.Duration.between(installed,stable).seconds/60.0>=required
        }
        else -> true
    }
}
internal fun moistureFieldVisible(key:String,method:String,unit:String):Boolean = when(key){
    "sampleMass","pressure","heating","coveringType"->method=="carbide"
    "screedThickness"->method in listOf("carbide","rbkScreed")
    "sampleRange"->method in listOf("carbide","gravimetric","rbkScreed")
    "testMinutes"->method in listOf("carbide","gravimetric")
    "rbkRaw","rbkCalibrated","rbkTempCorrection","rbkCapacityCorrection","rbkEvidence"->method in rbkMethods
    "wetMass","dryMass","ovenTemp","dryEnd"->method=="gravimetric"
    "requiredWait","seal"->method=="hood"
    "protocol"->method in listOf("carbide","hood","gravimetric") || method in rbkMethods
    "prepared","stabilized"->method in listOf("borehole","sample","monitor","hood") || method in rbkMethods
    "probeTime"->method in listOf("borehole","rbkConcrete")
    "depth"->method !in listOf("hood","rbkScreed")
    "assessmentDepth"->unit=="rh" && method in listOf("borehole","sample","monitor")
    "limit","scope","source","reviewed"->unit in listOf("rh","cmPct")
    "series","reference"->method !in rbkMethods
    "scale"->unit !in listOf("rh","cmPct","dryMassPct","rbkFinal")
    else->true
}

/** A printable incomplete record is not a signed or evaluated measurement report. */
internal fun proIncompleteMoistureText(language:String):String=when(language.substringBefore('-')){
    "fi"->"KESKENERÄINEN – ei allekirjoitusta eikä hyväksyntää. Täydennä puuttuvat tiedot."
    "ru"->"НЕЗАВЕРШЁННЫЙ ОТЧЁТ — без подписи и подтверждения. Дополните недостающие данные."
    "et"->"LÕPETAMATA ARUANNE – allkirja ja kinnitust ei ole. Täienda puuduvaid andmeid."
    "sv"->"OFULLSTÄNDIG RAPPORT – utan underskrift och godkännande. Komplettera uppgifterna."
    "nb"->"UFULLSTENDIG RAPPORT – uten signatur og godkjenning. Fyll ut manglende opplysninger."
    "da"->"UFULDSTÆNDIG RAPPORT – uden underskrift og godkendelse. Udfyld manglende oplysninger."
    "lv"->"NEPABEIGTS PĀRSKATS – bez paraksta un apstiprinājuma. Papildiniet datus."
    "lt"->"NEBAIGTA ATASKAITA – be parašo ir patvirtinimo. Papildykite duomenis."
    "fr"->"RAPPORT INCOMPLET – sans signature ni validation. Complétez les données."
    "es"->"INFORME INCOMPLETO – sin firma ni aprobación. Complete los datos."
    "it"->"RAPPORTO INCOMPLETO – senza firma né approvazione. Completare i dati."
    "de"->"UNVOLLSTÄNDIGER BERICHT – ohne Unterschrift und Freigabe. Daten ergänzen."
    "pl"->"NIEKOMPLETNY RAPORT – bez podpisu i zatwierdzenia. Uzupełnij dane."
    "pt"->"RELATÓRIO INCOMPLETO – sem assinatura nem aprovação. Complete os dados."
    "cs"->"NEÚPLNÝ PROTOKOL – bez podpisu a schválení. Doplňte údaje."
    "ro"->"RAPORT INCOMPLET – fără semnătură și aprobare. Completați datele."
    "hu"->"HIÁNYOS JELENTÉS – aláírás és jóváhagyás nélkül. Pótolja az adatokat."
    "el"->"ΕΛΛΙΠΗΣ ΕΚΘΕΣΗ – χωρίς υπογραφή και έγκριση. Συμπληρώστε τα στοιχεία."
    "sk"->"NEÚPLNÝ PROTOKOL – bez podpisu a schválenia. Doplňte údaje."
    "bg"->"НЕПЪЛЕН ДОКЛАД – без подпис и одобрение. Допълнете данните."
    "hr"->"NEPOTPUNO IZVJEŠĆE – bez potpisa i odobrenja. Dopunite podatke."
    "sl"->"NEPOPOLNO POROČILO – brez podpisa in odobritve. Dopolnite podatke."
    "uk"->"НЕЗАВЕРШЕНИЙ ЗВІТ – без підпису й підтвердження. Доповніть дані."
    "is"->"ÓFULLGERÐ SKÝRSLA – án undirskriftar og samþykkis. Bættu við upplýsingum."
    else->"INCOMPLETE REPORT – unsigned and not approved. Complete the missing data."
}

/** A recorded field must remain inspectable even when a legacy document used a
 * different set of method-specific fields. Empty irrelevant fields stay hidden. */
internal fun moistureEditorReadingFields(d:CustomDocument,id:String):List<String>{
    val method=moistureValue(d,id,"method")
    val unit=moistureValue(d,id,"unit")
    return moistureReadingFields.filter{key->
        moistureFieldVisible(key,method,unit) || moistureValue(d,id,key).isNotBlank() ||
            d.attachments[moistureId(id,key)].orEmpty().isNotEmpty()
    }
}
