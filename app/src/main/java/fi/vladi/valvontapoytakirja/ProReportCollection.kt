package fi.vladi.valvontapoytakirja

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.reportCollectionLabels
import fi.vladi.valvontapoytakirja.data.ReportRepository
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator
import fi.vladi.valvontapoytakirja.pdf.AtomicPdfOutput
import java.io.File
import java.util.Locale

internal data class ProCollectionKey(val customer:String,val site:String)
internal fun proCollectionKey(customerId:String,siteId:String,customer:String,site:String,recordId:String):ProCollectionKey {
    fun normalized(s:String)=s.trim().lowercase(Locale.ROOT).replace(Regex("\\s+")," ")
    // Never combine unidentified or partially identified work sites automatically.
    if(customerId.isNotBlank() && siteId.isNotBlank())return ProCollectionKey("id:"+customerId,"id:"+siteId)
    if(customerId.isBlank() && siteId.isBlank() && customer.isNotBlank() && site.isNotBlank())
        return ProCollectionKey("manual:"+normalized(customer),"manual:"+normalized(site))
    return ProCollectionKey("isolated",recordId)
}
internal fun proCollectionSiteLabel(name:String,address:String):String =
    listOf(name,address).map{it.trim()}.filter{it.isNotBlank()}.distinct().joinToString(" · ")

internal data class ProCollectionItem(val id:String,val title:String,val date:String,val customer:String,val site:String,
    val key:ProCollectionKey,val valvonta:InspectionReport?=null,val custom:CustomDocument?=null,
    val freeform:fi.vladi.tarkastuspoytakirja.model.InspectionReport?=null) {
    val siteLabel:String get()=listOf(customer,site).filter{it.isNotBlank()}.distinct().joinToString(" · ").ifBlank{title+" · "+date}
}
internal fun ProCollectionItem.clientObjectRow(): fi.vladi.tarkastuspoytakirja.ClientObjectRow =
    fi.vladi.tarkastuspoytakirja.ClientObjectRow(id,
        valvonta?.customerId ?: freeform?.customerId ?: custom?.customerId.orEmpty(),
        valvonta?.siteId ?: freeform?.siteId ?: custom?.siteId.orEmpty(),
        customer.substringBefore('\n'), site)

internal fun customClientObjectRow(report: CustomDocument): fi.vladi.tarkastuspoytakirja.ClientObjectRow =
    fi.vladi.tarkastuspoytakirja.ClientObjectRow(report.id, report.customerId, report.siteId,
        proPartyValue(report, "customer").substringBefore('\n'),
        proCollectionSiteLabel(proPartyValue(report, "site"), proPartyValue(report, "address")))

internal fun proCollectionFileName(items: List<ProCollectionItem>, fallback: String): String {
    val first = items.first()
    val wet = first.valvonta
    val free = first.freeform
    val specialized = first.custom
    return fi.vladi.tarkastuspoytakirja.pdf.PdfFileNames.site(
        wet?.siteName ?: free?.siteName ?: specialized?.let { proPartyValue(it,"site") }.orEmpty(),
        wet?.siteId ?: free?.siteId ?: specialized?.siteId.orEmpty(),
        wet?.siteAddress ?: free?.siteAddress ?: specialized?.let { proPartyValue(it,"address") }.orEmpty(),
        fallback
    )
}

internal fun loadProCollectionItems(context:Context,language:String):List<ProCollectionItem> {
    val repository=ReportRepository(context)
    val valvonta=repository.listReports().map{r->
        val customer=r.customerName.ifBlank{r.clientOrRepresentative}
        val site=proCollectionSiteLabel(r.siteName,r.siteAddress)
        val id="v:"+r.id
        ProCollectionItem(id,context.getString(R.string.report_valvonta),r.inspectionDate,customer,site,
            proCollectionKey(r.customerId,r.siteId,customer,site,id),valvonta=r)
    }
    val custom=CustomStore(context).load().documents.filter{isFireDocument(it)||isMoistureReport(it)}.map{raw->
        val fire=isFireDocument(raw)
        val pdfLang=raw.pdfLanguage.ifBlank{language}
        val r=if(fire)normalizeFireDocument(raw.copy(pdfLanguage=pdfLang),pdfLang) else normalizeMoisture(raw.copy(pdfLanguage=pdfLang),pdfLang)
        val customer=proPartyValue(r,"customer")
        val site=proCollectionSiteLabel(proPartyValue(r,"site"),proPartyValue(r,"address"))
        val id=(if(fire)"f:" else "m:")+r.id
        ProCollectionItem(id,if(fire)fireText(language,"title")else moistureLabels(language).getValue("title"),
            r.values["project/date"].orEmpty(),customer,site,proCollectionKey(r.customerId,r.siteId,customer,site,id),custom=r)
    }
    val free=fi.vladi.tarkastuspoytakirja.data.ReportRepository(context).listReports().filter{it.reportType=="freeform"}.map{r->
        val customer=r.customerName.ifBlank{r.clientOrRepresentative}
        val site=proCollectionSiteLabel(r.siteName,r.siteAddress)
        val id="free:"+r.id
        ProCollectionItem(id,fi.vladi.tarkastuspoytakirja.model.ReportTypes.title(r,language),r.inspectionDate,customer,site,
            proCollectionKey(r.customerId,r.siteId,customer,site,id),freeform=r)
    }
    return groupProCollectionItems(valvonta+custom+free,sameClientRequired=true).sortedWith(compareByDescending<ProCollectionItem>{it.date}.thenBy{it.id})
}

/** Resolve matching addresses across editors, even when a report was entered manually.
 * Conflicting saved IDs never merge. For unlinked reports the country and text must also agree.
 * An ambiguous record remains separate rather than being attached to the wrong site. */
internal fun groupProCollectionItems(items:List<ProCollectionItem>, sameClientRequired:Boolean=false):List<ProCollectionItem>{
    fun norm(value:String)=value.trim().lowercase(Locale.ROOT).replace(Regex("\\s+")," ")
    data class Identity(val customerId:String,val siteId:String,val customer:String,val name:String,val address:String,val country:String)
    fun identity(item:ProCollectionItem):Identity{
        val v=item.valvonta
        val d=item.custom
        val f=item.freeform
        val rawName=norm(v?.siteName?:f?.siteName?:d?.let{proPartyValue(it,"site")}.orEmpty())
        val address=norm(v?.siteAddress?:f?.siteAddress?:d?.let{proPartyValue(it,"address")}.orEmpty())
        return Identity(v?.customerId?:f?.customerId?:d?.customerId.orEmpty(),v?.siteId?:f?.siteId?:d?.siteId.orEmpty(),
            norm(item.customer.substringBefore('\n')),rawName.takeUnless{it==address}.orEmpty(),address,
            v?.countryProfile?.countryCode?:f?.countryCode?:d?.countryProfile?.countryCode.orEmpty())
    }
    fun conflict(a:String,b:String)=a.isNotBlank()&&b.isNotBlank()&&a!=b
    fun matches(a:Identity,b:Identity):Boolean{
        if(conflict(a.customerId,b.customerId)||conflict(a.siteId,b.siteId))return false
        // The saved site UUID is shared by the four editors. Country is a historical
        // report snapshot; reselecting a country or renaming an object must not split it.
        if(a.siteId.isNotBlank()&&a.siteId==b.siteId)return true
        if(conflict(a.country,b.country))return false
        val sameCustomerId=a.customerId.isNotBlank()&&a.customerId==b.customerId
        if(!sameCustomerId&&conflict(a.customer,b.customer))return false
        if(sameClientRequired && !sameCustomerId && (a.customer.isBlank() || a.customer!=b.customer))return false
        if(conflict(a.address,b.address)||conflict(a.name,b.name))return false
        if(a.address.isNotBlank()&&a.address==b.address)return true
        val sameCustomer=sameCustomerId||(a.customer.isNotBlank()&&a.customer==b.customer)
        return sameCustomer&&a.name.isNotBlank()&&a.name==b.name
    }
    val identities=items.associate{it.id to identity(it)}
    // Strongly identified reports establish candidate groups before records with missing customer data.
    fun rank(id:Identity)=when{
        id.customerId.isNotBlank()&&id.siteId.isNotBlank()->5
        id.siteId.isNotBlank()->4
        id.customer.isNotBlank()&&id.address.isNotBlank()->3
        id.customer.isNotBlank()&&id.name.isNotBlank()->2
        id.address.isNotBlank()->1
        else->0
    }
    val groups=mutableListOf<MutableList<ProCollectionItem>>()
    for(item in items.sortedWith(compareByDescending<ProCollectionItem>{rank(identities.getValue(it.id))}.thenBy{it.id})){
        val matching=groups.filter{group->group.all{other->matches(identities.getValue(item.id),identities.getValue(other.id))}}
        if(matching.size==1)matching.single().add(item) else groups.add(mutableListOf(item))
    }
    return groups.flatMap{group->
        val key=ProCollectionKey("resolved-site",group.first().id)
        group.map{it.copy(key=key)}
    }
}
internal const val PRO_CONTENTS_ROWS=16
internal fun proCollectionStartPages(counts:List<Int>):List<Int>{
    require(counts.isNotEmpty()&&counts.all{it>0})
    var next=2+(counts.size+PRO_CONTENTS_ROWS-1)/PRO_CONTENTS_ROWS
    return counts.map{count->next.also{next+=count}}
}

/** Build directly into a native Android PDF document: no rasterization of report text, no intermediate exports. */
internal fun buildProCollectionPdf(context:Context,items:List<ProCollectionItem>,language:String):File {
    require(items.isNotEmpty()&&items.map{it.id}.distinct().size==items.size&&items.map{it.key}.distinct().size==1)
    val settings=ReportRepository(context).loadSettings()
    val store=CustomStore(context)
    val l=reportCollectionLabels(language)
    data class Prepared(val item:ProCollectionItem,val draw:(PdfDocument,Int,Int?,Int?)->Int)
    val prepared=items.map{item->
        val v=item.valvonta
        val f=item.freeform
        if(f!=null){
            require(f.reportType=="freeform" && v==null && item.custom==null)
            val freeSettings=fi.vladi.tarkastuspoytakirja.data.ReportRepository(context).loadSettings()
            Prepared(item){doc,offset,local,total->
                if(local==null)fi.vladi.tarkastuspoytakirja.pdf.ReportPdfGenerator.collectionPageCount(context,f,freeSettings)
                else fi.vladi.tarkastuspoytakirja.pdf.ReportPdfGenerator.appendCollectionPages(context,f,freeSettings,doc,offset,local,requireNotNull(total))
            }
        }else if(v!=null){
            require(item.custom==null)
            validateCountryProfile(v.countryProfile,"waterproofing")
            Prepared(item){doc,offset,local,total->
                if(local==null)ReportPdfGenerator.collectionPageCount(context,v,settings)
                else ReportPdfGenerator.appendCollectionPages(context,v,settings,doc,offset,local,requireNotNull(total))
            }
        }else{
            val d=requireNotNull(item.custom)
            val fire=isFireDocument(d)
            require(fire||isMoistureReport(d))
            if(fire){
                validateFireReferences(d)
                require(!missingFireEvidence(d)&&d.template.sections.any(::isFireEntry)){item.title+" · "+customLabels(language)[22]}
            }else{
                validateMoistureReferences(d)
                // Incomplete moisture records are printable with the explicit unsigned status
                // added by moistureProjection; never silently exclude them from a site package.
            }
            val projection=if(fire)firePdfProjection(d)else moistureProjection(d)
            val pins=if(fire)firePins(d)else moisturePins(d)
            val charts=if(fire)emptyList()else moisturePoints(d).flatMap{point->
                moistureTrends(d,point.id).map{trend->"#"+moistureNumber(d,point.id)+" · "+moistureValue(d,point.id,"location") to trend}
            }
            Prepared(item){doc,offset,local,total->renderCustomReportPages(context,store,projection,doc,settings,
                pins,includeSharedIdentity=false,moistureCharts=charts,pageOffset=offset,documentTotal=total,localReportTotal=local)}
        }
    }
    val counts=prepared.map{part->
        PdfDocument().let{doc->try{part.draw(doc,0,null,null)}finally{doc.close()}}
    }
    val starts=proCollectionStartPages(counts)
    val total=starts.last()+counts.last()-1
    val output=File.createTempFile("pro-site-package-", ".pdf", context.cacheDir)
    val pdf=PdfDocument()
    try {
        val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=Color.BLACK;textSize=12f}
        fun page(number:Int,draw:(android.graphics.Canvas)->Unit){
            val p=pdf.startPage(PdfDocument.PageInfo.Builder(595,842,number).create())
            try{
                draw(p.canvas)
                paint.typeface=Typeface.DEFAULT;paint.textSize=10f
                val label="$number/$total"
                p.canvas.drawText(label,553f-paint.measureText(label),815f,paint)
            }finally{pdf.finishPage(p)}
        }
        fun wrapped(canvas:android.graphics.Canvas,text:String,x:Float,startY:Float,width:Float,maxLines:Int):Float{
            var y=startY;var remaining=text.replace("\n"," ").trim()
            for(i in 0 until maxLines){
                if(remaining.isEmpty())break
                val n=paint.breakText(remaining,true,width,null).coerceAtLeast(1)
                val cut=if(n<remaining.length)remaining.take(n).lastIndexOf(' ').takeIf{it>0}?:n else n
                var line=remaining.take(cut)
                if(i==maxLines-1&&cut<remaining.length){
                    while(line.isNotEmpty()&&paint.measureText(line+"…")>width)line=line.dropLast(1)
                    line+="…"
                }
                canvas.drawText(line,x,y,paint);y+=paint.textSize+7f
                remaining=remaining.drop(cut).trimStart()
            }
            return y
        }
        page(1){canvas->
            paint.typeface=Typeface.DEFAULT_BOLD;paint.textSize=24f
            var y=wrapped(canvas,l.bundle,42f,100f,511f,4)+30f
            paint.typeface=Typeface.DEFAULT;paint.textSize=15f
            y=wrapped(canvas,l.customer+": "+items.first().customer,42f,y,511f,8)+15f
            y=wrapped(canvas,l.site+": "+items.first().site,42f,y,511f,8)+15f
            paint.textSize=12f
            wrapped(canvas,l.date+": "+java.time.LocalDate.now(),42f,y,511f,2)
        }
        items.indices.chunked(PRO_CONTENTS_ROWS).forEachIndexed{index,rows->
            page(index+2){canvas->
                paint.typeface=Typeface.DEFAULT_BOLD;paint.textSize=20f
                wrapped(canvas,l.contents,42f,65f,511f,2)
                paint.textSize=11f;paint.typeface=Typeface.DEFAULT
                rows.forEachIndexed{row,i->
                    val y=112f+row*40f
                    val range=if(counts[i]==1)starts[i].toString()else starts[i].toString()+"–"+(starts[i]+counts[i]-1)
                    wrapped(canvas,(i+1).toString()+". "+items[i].title,42f,y,435f,2)
                    canvas.drawText(range,553f-paint.measureText(range),y,paint)
                    if(items[i].date.isNotBlank())canvas.drawText(items[i].date,60f,y+27f,paint)
                }
            }
        }
        prepared.forEachIndexed{i,part->
            val actual=part.draw(pdf,starts[i]-1,counts[i],total)
            check(actual==counts[i]){"Report changed during PDF rendering"}
        }
        AtomicPdfOutput.write(output){pdf.writeTo(it)}
        check(output.length()>0L)
        return output
    }catch(error:Throwable){output.delete();throw error}
    finally{pdf.close()}
}
