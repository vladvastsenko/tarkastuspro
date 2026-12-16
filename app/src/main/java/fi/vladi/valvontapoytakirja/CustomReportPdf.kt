package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.model.PdfDetail
import fi.vladi.tarkastuspoytakirja.model.resolvePdfLayout
import fi.vladi.tarkastuspoytakirja.pdf.PdfDetailsRenderer
import fi.vladi.valvontapoytakirja.pdf.PdfLabels

import android.content.Context
import fi.vladi.tarkastuspoytakirja.pdf.PdfPhotoQuality
import android.graphics.*
import android.graphics.pdf.PdfDocument
import fi.vladi.tarkastuspoytakirja.storage.SharedDocumentsArchive
import java.io.File

internal fun exportCustomPdf(context: Context, store: CustomStore, report: CustomDocument,
    filePrefix: String = "custom_", planPins: List<fi.vladi.tarkastuspoytakirja.plans.NumberedPlanPin> = emptyList(),
    includeSharedIdentity: Boolean = true, moistureCharts: List<Pair<String,MoistureTrend>> = emptyList()): android.net.Uri {
    require(filePrefix in setOf("custom_", "palokatkopoytakirja_", "kosteusraportti_"))
    val file=generateCustomPdfFile(context,store,report,filePrefix,planPins,includeSharedIdentity,moistureCharts)
    try { return archiveCustomPdf(context, report, file) } finally { file.delete() }
}

internal suspend fun exportCustomPdfConfirmed(context: Context, store: CustomStore, report: CustomDocument,
    filePrefix: String = "custom_", planPins: List<fi.vladi.tarkastuspoytakirja.plans.NumberedPlanPin> = emptyList(),
    includeSharedIdentity: Boolean = true, moistureCharts: List<Pair<String,MoistureTrend>> = emptyList(),
    shareFromCacheOnLegacy: Boolean = false,
    confirm: suspend (File) -> Boolean = { fi.vladi.tarkastuspoytakirja.pdf.confirmPdfOutput(context,it) }): android.net.Uri? {
    val file=generateCustomPdfFile(context,store,report,filePrefix,planPins,includeSharedIdentity,moistureCharts)
    try{
        if(!confirm(file))return null
        if(shareFromCacheOnLegacy && android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q)
            return fi.vladi.tarkastuspoytakirja.storage.privatePdfShareUri(context,file,customPdfName(report))
        return archiveCustomPdf(context,report,file)
    }finally{file.delete()}
}

internal suspend fun saveCustomPdfToDeviceConfirmed(context: Context, store: CustomStore, report: CustomDocument,
    filePrefix: String, planPins: List<fi.vladi.tarkastuspoytakirja.plans.NumberedPlanPin>,
    includeSharedIdentity: Boolean = true, moistureCharts: List<Pair<String,MoistureTrend>> = emptyList(),
    confirm: suspend (File) -> Boolean = { fi.vladi.tarkastuspoytakirja.pdf.confirmPdfOutput(context,it) }
): fi.vladi.tarkastuspoytakirja.storage.LocalPdfCopy.Saved? {
    val file=generateCustomPdfFile(context,store,report,filePrefix,planPins,includeSharedIdentity,moistureCharts)
    try {
        if (!confirm(file)) return null
        return fi.vladi.tarkastuspoytakirja.storage.saveApprovedPdfOnDevice(context,file,customPdfName(report))
    } finally { file.delete() }
}

internal fun customPdfName(report: CustomDocument): String =
    fi.vladi.tarkastuspoytakirja.pdf.PdfFileNames.site(
        proPartyValue(report,"site"),report.siteId,proPartyValue(report,"address"),report.template.title)

private fun archiveCustomPdf(context:Context,report:CustomDocument,file:File):android.net.Uri {
    val name=customPdfName(report)
    val uri=checkNotNull(SharedDocumentsArchive.archiveNewPdf(context,file,"Raportit/PDF",name))
    if(file.isFile && file.length()>0L)fi.vladi.tarkastuspoytakirja.pdf.PdfCreationCounter.recordSuccess(context)
    return uri
}

/** Render a private cache file. Preview never archives or increments the PDF counter. */
internal fun generateCustomPdfFile(context:Context,store:CustomStore,report:CustomDocument,
    filePrefix:String="custom_",planPins:List<fi.vladi.tarkastuspoytakirja.plans.NumberedPlanPin> = emptyList(),
    includeSharedIdentity:Boolean=true,moistureCharts:List<Pair<String,MoistureTrend>> = emptyList()):File{
    require(filePrefix in setOf("custom_","palokatkopoytakirja_","kosteusraportti_"))
    val settings=fi.vladi.valvontapoytakirja.data.ReportRepository(context).loadSettings()
    // Match Valvonta's first-page logo, last-page footer and page X/Y.
    val specialized=isFireDocument(report) || isMoistureReport(report)
    val total=if(specialized || (report.useSharedSettings && resolvePdfLayout(settings.pdfLayout, report.pdfLayout) != null))PdfDocument().let{counting->
        try{renderCustomReportPages(context,store,report,counting,settings,planPins,includeSharedIdentity,moistureCharts)}
        finally{counting.close()}
    }else null
    val pdf = PdfDocument()
    try {
        val pages=renderCustomReportPages(context, store, report, pdf, settings, planPins, includeSharedIdentity, moistureCharts,
            documentTotal=total,localReportTotal=total)
        check(total==null || pages==total){"PDF page count changed between passes"}
        val file = File.createTempFile(filePrefix, ".pdf", context.cacheDir)
        try {
            file.outputStream().use{pdf.writeTo(it)}
            check(file.length()>0L)
            return file
        }catch(failure:Throwable){file.delete();throw failure}
    } finally { pdf.close() }
}

/** Draw the existing vector report into a caller-owned document, without archiving or counting a PDF export. */
internal fun renderCustomReportPages(context: Context, store: CustomStore, report: CustomDocument,
    pdf: PdfDocument, settings: fi.vladi.valvontapoytakirja.model.AppSettings,
    planPins: List<fi.vladi.tarkastuspoytakirja.plans.NumberedPlanPin> = emptyList(),
    includeSharedIdentity: Boolean = true, moistureCharts: List<Pair<String,MoistureTrend>> = emptyList(),
    pageOffset: Int = 0, documentTotal: Int? = null, localReportTotal: Int? = null): Int {
    val lang = report.pdfLanguage.ifBlank { fi.vladi.tarkastuspoytakirja.AppLanguage.selected(context) }
    val layout = resolvePdfLayout(settings.pdfLayout, report.pdfLayout).takeIf { report.useSharedSettings }
    fun legacy(field: PdfDetail) = field !in layout?.fields.orEmpty()
    val legacyLogo = report.useSharedSettings && legacy(PdfDetail.LOGO) && settings.logoPath.isNotBlank()
    val legacyHeader = report.useSharedSettings && legacy(PdfDetail.HEADER) && settings.headerText.isNotBlank()
    val legacyFooter = report.useSharedSettings && legacy(PdfDetail.FOOTER) && settings.footerText.isNotBlank()
    val identity by lazy {
        val inspectors = fi.vladi.valvontapoytakirja.data.ReportRepository(context).listInspectors()
        proReportInspector(report, settings, inspectors)
    }
    val inspectorFields by lazy {
        mapOf(PdfDetail.INSPECTOR to identity.name,
            PdfDetail.CERTIFICATE to identity.certificate, PdfDetail.PHONE to identity.phone,
            PdfDetail.EMAIL to identity.email)
    }
    fun legacyInspector() = if (inspectorFields.keys.all(::legacy)) identity.details
        else inspectorFields.filterKeys(::legacy).values.filter(String::isNotBlank).joinToString("\n")
    val placement = layout?.let {
        val captions = PdfLabels(lang)
        fun detail(label: String, value: String) = if (value.isBlank()) "" else "${captions.text(label)}: $value"
        val incomplete = isMoistureReport(report) && report.template.sections.any { section -> section.id == "incomplete-moisture" }
        val legacy = report.attachments["project/signature"].orEmpty().firstOrNull()?.let { name -> store.image(name).absolutePath }
        PdfDetailsRenderer(it, mapOf(
            PdfDetail.INSPECTOR to detail("Nimi", inspectorFields.getValue(PdfDetail.INSPECTOR)),
            PdfDetail.CERTIFICATE to detail("Sertifikaattinumero", identity.certificate),
            PdfDetail.PHONE to detail("Puhelin", identity.phone),
            PdfDetail.EMAIL to detail("Sähköposti", identity.email),
            PdfDetail.HEADER to settings.headerText, PdfDetail.FOOTER to settings.footerText
        ), settings.logoPath, if (incomplete) "" else legacy ?: identity.imagePath,
            if (incomplete || legacy != null) emptyList() else identity.strokes.map { stroke -> stroke.points.map { point -> PointF(point.x, point.y) } },
            (isFireDocument(report) || isMoistureReport(report)) && legacyLogo,
            (isFireDocument(report) || isMoistureReport(report)) && legacyHeader)
    }
    val photoQuality = PdfPhotoQuality.selected(context)
    val scaledPagePhotos = mutableListOf<Bitmap>()
    val fireReport = isFireDocument(report)
    val moistureReport = isMoistureReport(report)
    val specialized=fireReport || moistureReport
    val labels = customLabels(report.pdfLanguage.ifBlank { fi.vladi.tarkastuspoytakirja.AppLanguage.selected(context) })
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 12f; isFilterBitmap=true }
    val bodyColor=if(specialized)Color.rgb(40,45,50) else Color.BLACK
    val sectionColor=if(specialized)Color.rgb(35,75,95) else Color.BLACK
    var pageNumber = 0
    var y = 44f
    fun bottom() = placement?.bottom(pageNumber) ?: 790f
    fun top() = placement?.top(pageNumber) ?: if (specialized) 42f else 44f
    fun startPage():PdfDocument.Page{
        val next=pdf.startPage(PdfDocument.PageInfo.Builder(595,842,pageOffset + ++pageNumber).create())
        y=top()
        if(specialized && legacyHeader){
            val header=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=Color.DKGRAY;textSize=8.5f}
            val right=pageNumber==1 && legacyLogo
            val text=settings.headerText.replace("\n"," ")
            val shown=text.take(header.breakText(text,true,if(right)255f else 511f,null))
            next.canvas.drawText(shown,if(right)553f-header.measureText(shown) else 42f,27f,header)
            y=maxOf(y,48f)
        }
        return next
    }
    var page=startPage()
    fun finish() {
        val footerPaint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=Color.DKGRAY;textSize=if(specialized)8.5f else 9f}
        val footer=settings.footerText.replace("\n"," ")
        if(specialized){
            page.canvas.drawLine(42f,808f,553f,808f,Paint().apply{color=Color.LTGRAY;strokeWidth=0.6f})
        }
        if(legacyFooter && (!specialized || pageNumber==localReportTotal)){
            val max=if(specialized)440f else 490f
            var rest=footer
            repeat(if(specialized)2 else 1){index->
                if(rest.isNotBlank()){
                    val n=footerPaint.breakText(rest,true,max,null).coerceAtLeast(1)
                    val cut=if(n<rest.length)rest.take(n).lastIndexOf(' ').takeIf{it>0}?:n else n
                    page.canvas.drawText(rest.take(cut),42f,818f+index*10f,footerPaint)
                    rest=rest.drop(cut).trimStart()
                }
            }
        }
        val number=(pageOffset+pageNumber).toString()+(documentTotal?.let{"/$it"}?:"")
        page.canvas.drawText(number,553f-footerPaint.measureText(number),if(specialized)824f else 815f,footerPaint)
        try {
            placement?.draw(page.canvas, pageNumber, localReportTotal, scaledPagePhotos)
        } finally { try { pdf.finishPage(page) } finally {
            scaledPagePhotos.forEach(Bitmap::recycle)
            scaledPagePhotos.clear()
        } }
    }
    fun newPage() { finish(); page=startPage() }
    fun space(height: Float) { if (y + height > bottom() + .01f) newPage() }
    var afterDedicatedPhotos = false
    fun resumeText() { if (afterDedicatedPhotos) { newPage(); afterDedicatedPhotos = false } }
    fun line(text: String, bold: Boolean = false) {
        resumeText()
        val size=if(specialized){if(bold)13f else 10.5f}else if(bold)15f else 12f
        val height=if(specialized){if(bold)19f else 14f}else 20f
        paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        paint.textSize = size
        paint.color=if(bold)sectionColor else bodyColor
        for (paragraph in text.split("\n")) {
            var rest = paragraph
            do {
                val n = if (rest.isEmpty()) 0 else paint.breakText(rest,true,510f,null).coerceAtLeast(1)
                val cut = if (n < rest.length) rest.take(n).lastIndexOf(' ').takeIf { it > 0 } ?: n else n
                space(height+2f)
                page.canvas.drawText(rest.take(cut),42f,y+if(specialized)size else 0f,paint); y += height
                rest = rest.drop(cut).trimStart()
            } while (rest.isNotEmpty())
        }
        paint.color=bodyColor
    }
    fun title(text:String){
        if(!specialized){line(text,true);return}
        resumeText()
        space(48f)
        val titlePaint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=Color.rgb(20,35,48);textSize=20f;typeface=Typeface.DEFAULT_BOLD}
        var rest=text
        while(rest.isNotEmpty()){
            val n=titlePaint.breakText(rest,true,511f,null).coerceAtLeast(1)
            val cut=if(n<rest.length)rest.take(n).lastIndexOf(' ').takeIf{it>0}?:n else n
            space(26f);page.canvas.drawText(rest.take(cut),42f,y+19f,titlePaint);y+=26f;rest=rest.drop(cut).trimStart()
        }
        y+=6f
        page.canvas.drawLine(42f,y,553f,y,Paint().apply{color=Color.rgb(170,185,195);strokeWidth=1f})
        y+=13f
    }
    fun section(text:String){
        resumeText()
        if(specialized){space(48f);y+=12f}
        line(text,true)
    }
    fun field(label:String,value:String){
        if(value.isBlank())return
        if(specialized)line("$label: $value") else {line(label,true);line(value)}
    }
    fun table(f: CustomField, value: String) {
        val columns = customColumns(f)
        val rows = customRows(value,columns.size).filter { row -> row.any { it.isNotBlank() } }
        if (rows.isEmpty()) return
        // Split wide tables into readable groups of at most four columns.
        for (start in columns.indices step 4) {
            val end = minOf(start+4,columns.size)
            val width = 510f/(end-start)
            fun wrapCell(text: String): List<String> {
                paint.textSize = 10f
                return text.split("\n").flatMap { paragraph ->
                    val lines = mutableListOf<String>(); var rest = paragraph
                    do { val n = if (rest.isEmpty()) 0 else paint.breakText(rest,true,width-12f,null).coerceAtLeast(1); lines.add(rest.take(n)); rest = rest.drop(n) } while (rest.isNotEmpty())
                    lines
                }
            }
            fun drawRow(cells: List<List<String>>, offset: Int, count: Int) {
                val height = count*14f+10f
                cells.forEachIndexed { i,lines ->
                    val x = 42f+i*width
                    paint.style = Paint.Style.STROKE; paint.strokeWidth = 0.6f
                    page.canvas.drawRect(x,y,x+width,y+height,paint)
                    paint.style = Paint.Style.FILL; paint.textSize = 10f
                    lines.drop(offset).take(count).forEachIndexed { j,t -> page.canvas.drawText(t,x+6,y+14+j*14,paint) }
                }
                y += height
            }
            val header = columns.subList(start,end).map { wrapCell(it) }
            val headerCount = minOf(header.maxOf { it.size }, 8)
            fun heading() { space(headerCount*14f+10f); drawRow(header,0,headerCount) }
            heading()
            for (row in rows) {
                val cells = row.subList(start,end).map { wrapCell(it) }
                val total = cells.maxOf { it.size }
                var offset = 0
                while (offset < total) {
                    if (y+24 > bottom()) { space(24f); heading() }
                    val count = minOf(total-offset,((bottom()-y-10f)/14f).toInt().coerceAtLeast(1))
                    drawRow(cells,offset,count); offset += count
                }
            }
            y += 12f
        }
    }
    fun photoGrid(f: CustomField, names: List<String>) {
        if (names.isEmpty()) return
        val overrideLayout = report.photosPerPdfPage?.takeIf {
            (fireReport || moistureReport) && it in fi.vladi.tarkastuspoytakirja.model.PdfPhotoLayout.choices
        }?.let { fi.vladi.tarkastuspoytakirja.model.PdfPhotoLayout.forCount(it) }
        val cols = overrideLayout?.columns ?: f.gridColumns()
        val rows = overrideLayout?.rows ?: f.gridRows()
        val dedicated = overrideLayout != null || f.separatePhotoPages
        val gap = 6f
        val margin = 24f
        val width = (595f-2*margin-gap*(cols-1))/cols
        fun legacyHeight() = ((if (placement == null) 716f else bottom() - top() - 42f) - gap*(rows-1))/rows
        val title = f.label.ifBlank { labels[25+f.kind.ordinal] }
        val hasCaptions=names.any{proPhotoCaption(report,f.id,it).isNotBlank()}
        fun drawRow(row:List<String>, height:Float) {
            row.forEachIndexed { index,name ->
                val file = store.image(name)
                val bitmap = decodeCustomImage(file,1600) ?: error("Unreadable image")
                try {
                    val imageHeight=(height-if(hasCaptions)16f else 0f).coerceAtLeast(1f)
                    val scale = minOf(width/bitmap.width,imageHeight/bitmap.height)
                    val w = bitmap.width*scale
                    val h = bitmap.height*scale
                    val x = margin+index*(width+gap)+(width-w)/2
                    val top = y+(imageHeight-h)/2
                    photoQuality.drawPhoto(page.canvas,bitmap,RectF(x,top,x+w,top+h),paint,file.path,scaledPagePhotos)
                    if(hasCaptions){
                        paint.textSize=9f;paint.typeface=Typeface.DEFAULT
                        page.canvas.drawText("#"+(names.indexOf(name)+1),margin+index*(width+gap),y+height-3f,paint)
                    }
                } finally { bitmap.recycle() }
            }
            y += height+gap
        }
        resumeText()
        if(dedicated){
            if(y>maxOf(44f,top()))newPage()
            names.chunked(cols*rows).forEachIndexed{index,batch->
                if(index>0)newPage()
                line(title,true)
                val height=(bottom()-y-gap*(rows-1))/rows
                check(height>0f){"Photo heading exceeds page"}
                batch.chunked(cols).forEach{drawRow(it,height)}
            }
            afterDedicatedPhotos=true
        }else{
            if(y+20f+legacyHeight()>bottom()+.01f)newPage()
            line(title,true)
            for((index,row) in names.chunked(cols).withIndex()){
                if(y+legacyHeight()>bottom()+.01f){newPage();line(title,true)}
                drawRow(row,legacyHeight())
            }
        }
        if(hasCaptions){
            resumeText()
            line(title,true)
            names.forEachIndexed{index,name->
                proPhotoCaption(report,f.id,name).takeIf{it.isNotBlank()}?.let{line("#"+(index+1)+" · "+it)}
            }
        }
    }
    try {
        if (legacyLogo) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(settings.logoPath,bounds)
            var sample = 1
            while (bounds.outWidth/sample > 1200 || bounds.outHeight/sample > 1200) sample *= 2
            BitmapFactory.decodeFile(settings.logoPath,BitmapFactory.Options().apply { inSampleSize = sample })?.let { bitmap ->
                try {
                    val scale=minOf((if(specialized)170f else 180f)/bitmap.width,(if(specialized)58f else 65f)/bitmap.height)
                    val w=bitmap.width*scale;val h=bitmap.height*scale
                    val top=if(specialized)22f else y
                    page.canvas.drawBitmap(bitmap,null,RectF(42f,top,42f+w,top+h),paint)
                    y=if(specialized)maxOf(y,92f)else y+h+20f
                } finally { bitmap.recycle() }
            }
        }
        if (!specialized && legacyHeader) line(settings.headerText)
        title(report.template.title)
        if(fireReport || moistureReport){
            val lang=report.pdfLanguage.ifBlank{fi.vladi.tarkastuspoytakirja.AppLanguage.selected(context)}
            val words=fireLabels(lang)
            val captions=fi.vladi.valvontapoytakirja.pdf.PdfLabels(lang)
            listOf(
                words.getValue("customer") to proCustomerPdfValue(report),
                captions.text("Kohde") to report.values["project/site"].orEmpty().ifBlank{report.siteText},
                proAddressLabel(lang) to proPartyValue(report,"address"),
                words.getValue("installer") to proPartyValue(report,"installer")
            ).forEach{(label,value)->field(label,value)}
        }
        if (!specialized && report.useSharedSettings && includeSharedIdentity) {
            listOf(report.customerText, report.siteText, if (layout != null) legacyInspector() else report.inspectorText.ifBlank { listOf(settings.inspectorName, settings.inspectorCertificateNumber, settings.inspectorPhone, settings.inspectorEmail).filter { it.isNotBlank() }.joinToString("\n") }).filter { it.isNotBlank() }.forEach { line(it) }
        }
        for (s in report.template.sections) {
            val fields = s.fields.filter { f ->
                val value = report.values[f.id] ?: f.defaultValue
                if(specialized && (f.kind==CustomKind.SIGNATURE || s.id=="notice" ||
                    (f.id.startsWith("project/") && f.id.substringAfter('/') in proSharedPartyKeys+"certificate"))) false else when (f.kind) {
                    CustomKind.HEADING -> true
                    CustomKind.PHOTOS, CustomKind.SIGNATURE -> !report.attachments[f.id].isNullOrEmpty()
                    CustomKind.TABLE -> customRows(value,customColumns(f).size).any { row -> row.any { it.isNotBlank() } }
                    else -> value.isNotBlank()
                }
            }
            if (fields.isEmpty()) continue
            if (s.title.isNotBlank()) section(s.title)
            for (f in fields) {
                if (f.kind == CustomKind.PHOTOS) {
                    photoGrid(f,report.attachments[f.id].orEmpty())
                    continue
                }
                val label=f.label.ifBlank { labels[25+f.kind.ordinal] }
                val value=report.values[f.id]?:f.defaultValue
                if(specialized && f.kind !in setOf(CustomKind.TABLE,CustomKind.HEADING,CustomKind.SIGNATURE)){
                    field(label,if(f.kind==CustomKind.CHECKBOX)(if(value=="true")"☑" else "☐")else value)
                }else{
                    line(label,true)
                    if(f.kind==CustomKind.TABLE)table(f,value)
                    else if(f.kind!=CustomKind.HEADING && value.isNotBlank())line(if(f.kind==CustomKind.CHECKBOX)(if(value=="true")"☑" else "☐")else value)
                }
                for (name in report.attachments[f.id].orEmpty()) {
                    val file = store.image(name)
                    val bitmap = decodeCustomImage(file,1600) ?: error("Unreadable image")
                    try { val scale = minOf(510f/bitmap.width,300f/bitmap.height,1f); val w = bitmap.width*scale; val height = bitmap.height*scale; space(height+16); page.canvas.drawBitmap(bitmap,null,RectF(42f,y,42f+w,y+height),paint); y += height+16 } finally { bitmap.recycle() }
                }
            }
        }
        if (legacy(PdfDetail.SIGNATURE) && !specialized && report.useSharedSettings && includeSharedIdentity) {
            val signaturePath = identity.imagePath
            val strokes = identity.strokes
            if (signaturePath.isNotBlank()) {
                decodeCustomImage(File(signaturePath), 1200)?.let { bitmap ->
                    try {
                        resumeText()
                        val scale = minOf(200f / bitmap.width, 90f / bitmap.height)
                        val w = bitmap.width * scale
                        val h = bitmap.height * scale
                        space(h + 16f)
                        page.canvas.drawBitmap(bitmap, null, RectF(42f,y,42f+w,y+h),paint)
                        y += h + 16f
                    } finally { bitmap.recycle() }
                }
            } else if (strokes.any { it.points.isNotEmpty() }) {
                resumeText()
                space(100f)
                val points = strokes.flatMap { it.points }
                val minX = points.minOf { it.x }; val minY = points.minOf { it.y }
                val scale = minOf(200f / (points.maxOf { it.x } - minX).coerceAtLeast(1f), 80f / (points.maxOf { it.y } - minY).coerceAtLeast(1f))
                paint.strokeWidth = 1.5f
                strokes.forEach { stroke -> stroke.points.zipWithNext().forEach { (a,b) ->
                    page.canvas.drawLine(42f+(a.x-minX)*scale,y+(a.y-minY)*scale,42f+(b.x-minX)*scale,y+(b.y-minY)*scale,paint)
                } }
                y += 100f
            }
        }
        // One inspector and one signature, using the existing report signature if present.
        // Never attach the current person's signature to a historical report of another inspector.
        if(specialized){
            val details = if (layout == null) identity.details else legacyInspector()
            val legacyName=report.attachments["project/signature"].orEmpty().firstOrNull()
            val legacyPath=legacyName?.let{store.image(it).absolutePath}
            val incomplete=moistureReport && report.template.sections.any{it.id=="incomplete-moisture"}
            val signaturePath=if(incomplete || !legacy(PdfDetail.SIGNATURE))"" else legacyPath?:identity.imagePath
            val strokes=if(incomplete || legacyPath!=null || !legacy(PdfDetail.SIGNATURE))emptyList()else identity.strokes
            val date=report.values["project/date"].orEmpty()
            if(details.isNotBlank() || date.isNotBlank() || signaturePath.isNotBlank() || strokes.isNotEmpty()){
                val captions=fi.vladi.valvontapoytakirja.pdf.PdfLabels(lang)
                section(captions.text("TARKASTAJA"))
                field(captions.text("Nimi"),details)
                field(captions.text("Tarkastuspäivä"),date)
                val image=signaturePath.takeIf{it.isNotBlank()}?.let{fi.vladi.valvontapoytakirja.pdf.SignatureImage.prepare(it)}
                if(image!=null){
                    try{
                        resumeText();space(125f);line(captions.text("Allekirjoitus"),true)
                        val scale=minOf(320f/image.width,95f/image.height)
                        page.canvas.drawBitmap(image,null,RectF(42f,y,42f+image.width*scale,y+image.height*scale),paint)
                        y+=image.height*scale+12f
                    }finally{image.recycle()}
                }else if(strokes.any{it.points.isNotEmpty()}){
                    resumeText();space(110f);line(captions.text("Allekirjoitus"),true)
                    val ink=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=Color.BLACK;strokeWidth=1.5f;strokeCap=Paint.Cap.ROUND;strokeJoin=Paint.Join.ROUND;style=Paint.Style.STROKE}
                    strokes.forEach{stroke->
                        val path=Path()
                        stroke.points.forEachIndexed{i,point->
                            val x=42f+point.x.coerceIn(0f,1f)*230f
                            val py=y+point.y.coerceIn(0f,1f)*69f
                            if(i==0)path.moveTo(x,py)else path.lineTo(x,py)
                        }
                        if(stroke.points.size==1){
                            val point=stroke.points.first()
                            page.canvas.drawCircle(42f+point.x.coerceIn(0f,1f)*230f,y+point.y.coerceIn(0f,1f)*69f,1f,ink)
                        }else page.canvas.drawPath(path,ink)
                    }
                    y+=80f
                }
            }
        }
        if (moistureReport) {
            val words=moistureLabels(report.pdfLanguage)
            for ((title,trend) in moistureCharts) {
                val (low,high)=moistureChartBounds(trend)
                val range=high-low
                if(trend.values.size<2)continue
                newPage()
                afterDedicatedPhotos=false
                line(words.getValue("chart")+" · "+title,true)
                line(trend.label+" · "+words.getValue(trend.unit)+" · $low – $high")
                space(200f)
                val left=55f;val top=y+10f;val width=485f;val height=165f
                val chartPaint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=Color.GRAY;strokeWidth=1f}
                page.canvas.drawLine(left,top,left,top+height,chartPaint)
                page.canvas.drawLine(left,top+height,left+width,top+height,chartPaint)
                val fractions=moistureTimeFractions(trend)
                val pts=trend.values.mapIndexed{i,v->PointF(left+width*fractions[i],top+height*(1-(v-low)/range).toFloat())}
                chartPaint.color=Color.rgb(34,91,153);chartPaint.strokeWidth=2f
                pts.zipWithNext().forEach{(a,b)->page.canvas.drawLine(a.x,a.y,b.x,b.y,chartPaint)}
                pts.forEach{page.canvas.drawCircle(it.x,it.y,3f,chartPaint)}
                y+=200f
                trend.dates.zip(trend.values).forEach{(date,v)->line("$date · $v "+words.getValue(trend.unit))}
            }
        }
        val planLanguage = report.pdfLanguage.ifBlank { fi.vladi.tarkastuspoytakirja.AppLanguage.selected(context) }
        report.planPages.filter { it.valid() }.distinctBy { it.snapshotName }.forEach { attachment ->
            newPage()
            afterDedicatedPhotos = false
            val planLabels = fi.vladi.tarkastuspoytakirja.plans.planLabels(planLanguage)
            line(planLabels.plans, true)
            line(attachment.title + " · " + (attachment.page + 1))
            if (fireReport || moistureReport) {
                val annotation = attachment.annotationName()
                check(attachment.annotatedSnapshotName.isBlank() || annotation != null) { if (moistureReport) moistureLabels(planLanguage).getValue("invalid") else fireText(planLanguage,"missingAttachment") }
                for (name in listOfNotNull(attachment.snapshotName,annotation)) {
                    val source = fi.vladi.tarkastuspoytakirja.plans.PlanPinStore.file(context,report.id,name,root="custom_reports")
                    val verified = source?.let { decodeCustomImage(it,1200) }
                    check(verified != null) { if (moistureReport) moistureLabels(planLanguage).getValue("invalid") else fireText(planLanguage,"missingAttachment") }
                    verified.recycle()
                }
            }
            val bitmap = fi.vladi.tarkastuspoytakirja.plans.PlanPinStore.loadDisplay(
                context, report.id, attachment, root = "custom_reports")
            if (bitmap == null) {
                if (fireReport || moistureReport) error(if (moistureReport) moistureLabels(planLanguage).getValue("invalid") else fireText(planLanguage,"missingAttachment"))
                line(planLabels.error)
            }
            else try {
                val scale = minOf(510f / bitmap.width, ((placement?.bottom(pageNumber)?.minus(45f) ?: 745f) - y).coerceAtLeast(100f) / bitmap.height)
                val width = bitmap.width * scale
                val height = bitmap.height * scale
                val left = (595f - width) / 2f
                page.canvas.drawBitmap(bitmap, null, RectF(left, y, left + width, y + height), paint)
                val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; textSize = 10f; typeface = Typeface.DEFAULT_BOLD }
                planPins.filter { it.pin.valid() && it.pin.snapshotName == attachment.snapshotName }.forEach { marker ->
                    val x = left + marker.pin.x * width
                    val cy = y + marker.pin.y * height
                    val markerText = marker.number.toString()
                    val radius = if (fireReport || moistureReport) maxOf(7.5f,markerPaint.measureText(markerText)/2f+3f) else 7.5f
                    markerPaint.color = Color.WHITE
                    page.canvas.drawCircle(x,cy,radius+1.5f,markerPaint)
                    markerPaint.color = fi.vladi.tarkastuspoytakirja.plans.PlanPinStore.color(marker.status)
                    page.canvas.drawCircle(x,cy,radius,markerPaint)
                    markerPaint.color = Color.WHITE
                    page.canvas.drawText(markerText,x,cy-(markerPaint.ascent()+markerPaint.descent())/2,markerPaint)
                }
                y += height + 18f
            } finally { bitmap.recycle() }
            if (attachment.comment.isNotBlank()) {
                line(fi.vladi.tarkastuspoytakirja.plans.planCardLabels(planLanguage).comment + ": " + attachment.comment)
            }
            if (fireReport || moistureReport) {
                val legend = if(moistureReport) moisturePlanLegend(report,planPins,attachment.snapshotName,planLanguage) else firePlanLegend(report,attachment.snapshotName,planLanguage)
                if (legend.isNotEmpty()) {
                    space(44f)
                    line(attachment.title + " · " + (attachment.page + 1),true)
                    legend.forEach { line(it) }
                }
            }
        }
        finish()
        return pageNumber
    } catch (failure: Throwable) {
        runCatching { pdf.finishPage(page) }
        scaledPagePhotos.forEach(Bitmap::recycle)
        scaledPagePhotos.clear()
        throw failure
    }
}
