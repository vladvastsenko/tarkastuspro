package fi.vladi.valvontapoytakirja

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import fi.vladi.tarkastuspoytakirja.storage.SharedDocumentsArchive
import java.io.File

internal fun exportCustomPdf(context: Context, store: CustomStore, report: CustomDocument,
    filePrefix: String = "custom_", planPins: List<fi.vladi.tarkastuspoytakirja.plans.NumberedPlanPin> = emptyList(),
    includeSharedIdentity: Boolean = true, moistureCharts: List<Pair<String,MoistureTrend>> = emptyList()): android.net.Uri {
    require(filePrefix in setOf("custom_", "palokatkopoytakirja_", "kosteusraportti_"))
    val settings = fi.vladi.valvontapoytakirja.data.ReportRepository(context).loadSettings()
    val pdf = PdfDocument()
    try {
        renderCustomReportPages(context, store, report, pdf, settings, planPins, includeSharedIdentity, moistureCharts)
        val file = File.createTempFile(filePrefix, ".pdf", context.cacheDir)
        try {
            file.outputStream().use { pdf.writeTo(it) }
            val uri = checkNotNull(SharedDocumentsArchive.archiveFile(context,file,"Raportit/PDF",filePrefix+report.id+"_"+java.util.UUID.randomUUID()+".pdf","application/pdf", overwrite = false))
            if (file.isFile && file.length() > 0L) fi.vladi.tarkastuspoytakirja.pdf.PdfCreationCounter.recordSuccess(context)
            return uri
        } finally { file.delete() }
    } finally { pdf.close() }
}

/** Draw the existing vector report into a caller-owned document, without archiving or counting a PDF export. */
internal fun renderCustomReportPages(context: Context, store: CustomStore, report: CustomDocument,
    pdf: PdfDocument, settings: fi.vladi.valvontapoytakirja.model.AppSettings,
    planPins: List<fi.vladi.tarkastuspoytakirja.plans.NumberedPlanPin> = emptyList(),
    includeSharedIdentity: Boolean = true, moistureCharts: List<Pair<String,MoistureTrend>> = emptyList(),
    pageOffset: Int = 0, documentTotal: Int? = null): Int {
    val fireReport = isFireDocument(report)
    val moistureReport = isMoistureReport(report)
    val labels = customLabels(report.pdfLanguage.ifBlank { fi.vladi.tarkastuspoytakirja.AppLanguage.selected(context) })
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 12f }
    var pageNumber = 0
    var page = pdf.startPage(PdfDocument.PageInfo.Builder(595,842,pageOffset + ++pageNumber).create())
    var y = 44f
    fun finish() { paint.typeface = Typeface.DEFAULT; paint.textSize = 9f
        val footer = settings.footerText.replace("\n"," ")
        if (report.useSharedSettings && footer.isNotBlank()) page.canvas.drawText(footer.take(paint.breakText(footer,true,490f,null)),42f,815f,paint)
        paint.textSize = 10f
        val number = (pageOffset + pageNumber).toString() + (documentTotal?.let { "/$it" } ?: "")
        page.canvas.drawText(number, 553f-paint.measureText(number), 815f, paint); pdf.finishPage(page) }
    fun newPage() { finish(); page = pdf.startPage(PdfDocument.PageInfo.Builder(595,842,pageOffset + ++pageNumber).create()); y = 44f }
    fun space(height: Float) { if (y + height > 790.01f) newPage() }
    var afterDedicatedPhotos = false
    fun resumeText() { if (afterDedicatedPhotos) { newPage(); afterDedicatedPhotos = false } }
    fun line(text: String, bold: Boolean = false) {
        resumeText()
        paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        paint.textSize = if (bold) 15f else 12f
        for (paragraph in text.split("\n")) {
            var rest = paragraph
            do {
                paint.textSize = if (bold) 15f else 12f
                val n = if (rest.isEmpty()) 0 else paint.breakText(rest,true,510f,null).coerceAtLeast(1)
                val cut = if (n < rest.length) rest.take(n).lastIndexOf(' ').takeIf { it > 0 } ?: n else n
                space(22f); paint.textSize = if (bold) 15f else 12f
                paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                page.canvas.drawText(rest.take(cut),42f,y,paint); y += 20f
                rest = rest.drop(cut).trimStart()
            } while (rest.isNotEmpty())
        }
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
                    if (y+24 > 790f) { space(24f); heading() }
                    val count = minOf(total-offset,((790f-y-10f)/14f).toInt().coerceAtLeast(1))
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
        val legacyHeight = (716f-gap*(rows-1))/rows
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
                    page.canvas.drawBitmap(bitmap,null,RectF(x,top,x+w,top+h),paint)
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
            if(y>44f)newPage()
            names.chunked(cols*rows).forEachIndexed{index,batch->
                if(index>0)newPage()
                line(title,true)
                val height=(790f-y-gap*(rows-1))/rows
                check(height>0f){"Photo heading exceeds page"}
                batch.chunked(cols).forEach{drawRow(it,height)}
            }
            afterDedicatedPhotos=true
        }else{
            if(y+20f+legacyHeight>790.01f)newPage()
            line(title,true)
            for((index,row) in names.chunked(cols).withIndex()){
                if(y+legacyHeight>790.01f){newPage();line(title,true)}
                drawRow(row,legacyHeight)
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
        if (report.useSharedSettings && settings.logoPath.isNotBlank()) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(settings.logoPath,bounds)
            var sample = 1
            while (bounds.outWidth/sample > 1200 || bounds.outHeight/sample > 1200) sample *= 2
            BitmapFactory.decodeFile(settings.logoPath,BitmapFactory.Options().apply { inSampleSize = sample })?.let { bitmap ->
                try { val scale = minOf(180f/bitmap.width,65f/bitmap.height); val w = bitmap.width*scale; val h = bitmap.height*scale
                    page.canvas.drawBitmap(bitmap,null,RectF(42f,y,42f+w,y+h),paint); y += h+20f
                } finally { bitmap.recycle() }
            }
        }
        if (report.useSharedSettings && settings.headerText.isNotBlank()) line(settings.headerText)
        line(report.template.title,true)
        if(fireReport || moistureReport){
            val lang=report.pdfLanguage.ifBlank{fi.vladi.tarkastuspoytakirja.AppLanguage.selected(context)}
            val words=fireLabels(lang)
            val captions=fi.vladi.valvontapoytakirja.pdf.PdfLabels(lang)
            listOf(
                words.getValue("customer") to proPartyValue(report,"customer"),
                captions.text("Kohde") to report.values["project/site"].orEmpty().ifBlank{report.siteText},
                proAddressLabel(lang) to proPartyValue(report,"address"),
                words.getValue("installer") to proPartyValue(report,"installer"),
                words.getValue("inspector") to proPartyValue(report,"inspector")
            ).filter{it.second.isNotBlank()}.forEach{(label,value)->line(label,true);line(value)}
        }
        if(fireReport || moistureReport)report.countryProfile?.let{profile->
            val language=report.pdfLanguage.ifBlank{fi.vladi.tarkastuspoytakirja.AppLanguage.selected(context)}
            line(countryWords(language)[0],true)
            countrySummary(profile,language).forEach{line(it)}
        }
        if (report.useSharedSettings && includeSharedIdentity) {
            listOf(report.customerText, report.siteText, report.inspectorText.ifBlank { listOf(settings.inspectorName, settings.inspectorCertificateNumber, settings.inspectorPhone, settings.inspectorEmail).filter { it.isNotBlank() }.joinToString("\n") }).filter { it.isNotBlank() }.forEach { line(it) }
        }
        for (s in report.template.sections) {
            val fields = s.fields.filter { f ->
                val value = report.values[f.id] ?: f.defaultValue
                if((fireReport || moistureReport) && f.id.startsWith("project/") && f.id.substringAfter('/') in proSharedPartyKeys) false else when (f.kind) {
                    CustomKind.HEADING -> true
                    CustomKind.PHOTOS, CustomKind.SIGNATURE -> !report.attachments[f.id].isNullOrEmpty()
                    CustomKind.TABLE -> customRows(value,customColumns(f).size).any { row -> row.any { it.isNotBlank() } }
                    else -> value.isNotBlank()
                }
            }
            if (fields.isEmpty()) continue
            if (s.title.isNotBlank()) {
                if (fireReport || moistureReport) space(64f)
                line(s.title,true)
            }
            for (f in fields) {
                if (f.kind == CustomKind.PHOTOS) {
                    photoGrid(f,report.attachments[f.id].orEmpty())
                    continue
                }
                if (fireReport || moistureReport) space(44f)
                line(f.label.ifBlank { labels[25+f.kind.ordinal] },true)
                val value = report.values[f.id] ?: f.defaultValue
                if (f.kind == CustomKind.TABLE) table(f,value) else if (f.kind != CustomKind.HEADING && value.isNotBlank()) line(if (f.kind == CustomKind.CHECKBOX) (if (value == "true") "☑" else "☐") else value)
                for (name in report.attachments[f.id].orEmpty()) {
                    val file = store.image(name)
                    val bitmap = decodeCustomImage(file,1600) ?: error("Unreadable image")
                    try { val scale = minOf(510f/bitmap.width,300f/bitmap.height,1f); val w = bitmap.width*scale; val height = bitmap.height*scale; space(height+16); page.canvas.drawBitmap(bitmap,null,RectF(42f,y,42f+w,y+height),paint); y += height+16 } finally { bitmap.recycle() }
                }
            }
        }
        if (report.useSharedSettings && includeSharedIdentity) {
            val inspector = fi.vladi.valvontapoytakirja.data.ReportRepository(context).listInspectors().firstOrNull { it.id == report.inspectorId }
            val signaturePath = if (report.inspectorId.isBlank()) settings.signatureImagePath else inspector?.signatureImagePath.orEmpty()
            val strokes = if (report.inspectorId.isBlank()) settings.signatureStrokes else inspector?.signatureStrokes.orEmpty()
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
                val scale = minOf(510f / bitmap.width, (745f - y).coerceAtLeast(100f) / bitmap.height)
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
        throw failure
    }
}
