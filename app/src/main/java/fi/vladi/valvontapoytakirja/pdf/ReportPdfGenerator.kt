package fi.vladi.valvontapoytakirja.pdf

import fi.vladi.tarkastuspoytakirja.pdf.PdfPhotoQuality
import fi.vladi.tarkastuspoytakirja.pdf.PdfDetailsRenderer
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.model.ReportPhoto
import fi.vladi.tarkastuspoytakirja.model.PdfDetail
import fi.vladi.tarkastuspoytakirja.model.resolvePdfLayout
import fi.vladi.valvontapoytakirja.model.SignatureStroke
import java.io.File
import java.util.Locale
import fi.vladi.valvontapoytakirja.R

object ReportPdfGenerator {
    private fun forPdf(context: Context, report: InspectionReport, settings: AppSettings): InspectionReport =
        withMatchingInspectorSignature(report, settings, fi.vladi.valvontapoytakirja.data.ReportRepository(context).listInspectors())

    private fun title(context: Context, language: String): String =
        context.createConfigurationContext(Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag(language))
        }).getString(R.string.report_valvonta)

    fun generate(context: Context, report: InspectionReport, settings: AppSettings, preview: Boolean = false): File {
        val selectedLanguage = report.pdfLanguage.ifBlank { fi.vladi.tarkastuspoytakirja.AppLanguage.selected(context) }
        val snapshot = reportSettings(report, settings)
        val firstPass = render(context, report, snapshot, totalPages = null, language = selectedLanguage)
        val totalPages = firstPass.second
        firstPass.first.close()

        val finalPass = render(context, report, snapshot, totalPages, language = selectedLanguage)
        val document = finalPass.first
        val output = if (preview) File.createTempFile("pro-preview-", ".pdf", context.cacheDir)
        else {
            val exportDirectory = File(context.cacheDir, "exports").apply { mkdirs() }
            val session = java.nio.file.Files.createTempDirectory(exportDirectory.toPath(), "pdf-").toFile()
            File(session, fi.vladi.tarkastuspoytakirja.pdf.PdfFileNames.report(
                title(context, selectedLanguage), report.siteAddress))
        }
        try {
            AtomicPdfOutput.write(output) { document.writeTo(it) }
        } catch(failure:Throwable){
            if(preview)output.delete()
            throw failure
        } finally {
            document.close()
        }
        return output
    }

    private fun reportSettings(report: InspectionReport, settings: AppSettings): AppSettings =
        if (report.settingsSnapshotCreated) settings.copy(logoPath = report.logoPath, headerText = report.headerText, footerText = report.footerText, signatureImagePath = report.signatureImagePath, signatureStrokes = report.signatureStrokes, inspectorName = report.inspectorName, inspectorCertificateNumber = report.inspectorCertificateNumber, inspectorPhone = report.inspectorPhone, inspectorEmail = report.inspectorEmail) else settings

    internal fun collectionPageCount(context: Context, report: InspectionReport, settings: AppSettings): Int {
        val document = PdfDocument()
        try {
            val language = report.pdfLanguage.ifBlank { fi.vladi.tarkastuspoytakirja.AppLanguage.selected(context) }
            return render(context, report, reportSettings(report, settings), null, language, document).second
        } finally { document.close() }
    }

    internal fun appendCollectionPages(context: Context, report: InspectionReport, settings: AppSettings,
        document: PdfDocument, pageOffset: Int, reportPages: Int, documentTotal: Int): Int {
        val language = report.pdfLanguage.ifBlank { fi.vladi.tarkastuspoytakirja.AppLanguage.selected(context) }
        return render(context, report, reportSettings(report, settings), reportPages, language, document, pageOffset, documentTotal).second
    }

    private fun render(
        context: Context,
        sourceReport: InspectionReport,
        settings: AppSettings,
        totalPages: Int?,
        language: String,
        document: PdfDocument = PdfDocument(),
        pageOffset: Int = 0,
        documentTotal: Int? = null
    ): Pair<PdfDocument, Int> {
        val report = forPdf(context, sourceReport, fi.vladi.valvontapoytakirja.data.ReportRepository(context).loadSettings())
        // New reports carry the chosen inspector's own snapshot. Legacy reports
        // without a snapshot continue to use the original settings fallback.
        val inspectorName = if (report.settingsSnapshotCreated) report.inspectorName else report.inspectorName.ifBlank { settings.inspectorName }
        val inspectorCertificate = if (report.settingsSnapshotCreated) report.inspectorCertificateNumber else report.inspectorCertificateNumber.ifBlank { settings.inspectorCertificateNumber }
        val inspectorPhone = if (report.settingsSnapshotCreated) report.inspectorPhone else report.inspectorPhone.ifBlank { settings.inspectorPhone }
        val inspectorEmail = if (report.settingsSnapshotCreated) report.inspectorEmail else report.inspectorEmail.ifBlank { settings.inspectorEmail }
        val inspectorStrokes = if (report.settingsSnapshotCreated) report.signatureStrokes else report.signatureStrokes.ifEmpty { settings.signatureStrokes }
        val inspectorImage = if (report.settingsSnapshotCreated) report.signatureImagePath else report.signatureImagePath.ifBlank { settings.signatureImagePath }
        val layout = resolvePdfLayout(settings.pdfLayout, report.pdfLayout)
        fun legacy(field: PdfDetail) = field !in layout?.fields.orEmpty()
        val legacyLogo = settings.logoPath.takeIf { legacy(PdfDetail.LOGO) }.orEmpty()
        val legacyHeader = settings.headerText.takeIf { legacy(PdfDetail.HEADER) }.orEmpty()
        val legacyFooter = settings.footerText.takeIf { legacy(PdfDetail.FOOTER) }.orEmpty()
        val pdfLabels = PdfLabels(language)
        fun detail(label: String, value: String) = if (value.isBlank()) "" else "${pdfLabels.text(label)}: $value"
        val placement = layout?.let {
            // A name in a legacy report must never inherit someone else's current signature.
            val safeFallback = (report.inspectorName.isBlank() && report.inspectorCertificateNumber.isBlank()) ||
                fi.vladi.tarkastuspoytakirja.pdf.sameInspector(report.inspectorName, report.inspectorCertificateNumber,
                    settings.inspectorName, settings.inspectorCertificateNumber)
            PdfDetailsRenderer(it, mapOf(
                PdfDetail.INSPECTOR to detail("Nimi", inspectorName),
                PdfDetail.CERTIFICATE to detail("Sertifikaattinumero", inspectorCertificate),
                PdfDetail.PHONE to detail("Puhelin", inspectorPhone),
                PdfDetail.EMAIL to detail("Sähköposti", inspectorEmail),
                PdfDetail.HEADER to settings.headerText, PdfDetail.FOOTER to settings.footerText
            ), settings.logoPath, report.signatureImagePath.ifBlank { if (safeFallback) inspectorImage else "" },
                report.signatureStrokes.ifEmpty { if (safeFallback) inspectorStrokes else emptyList() }.map { stroke ->
                    stroke.points.map { android.graphics.PointF(it.x, it.y) }
                }, legacyLogo.isNotBlank(), legacyHeader.isNotBlank())
        }
        val writer = PdfWriter(document, legacyLogo, legacyHeader, legacyFooter,
            totalPages, language, pageOffset, documentTotal, PdfPhotoQuality.selected(context), placement)

        try {
            writer.title(title(context, language))
            if (report.folderPath.isNotBlank()) {
                writer.field("Kansio / alikansio", report.folderPath)
            }
            writer.field("Tilaaja", report.customerName)
            writer.field("Y-tunnus", report.customerBusinessId)
            writer.field("Tilaajan osoite", listOf(report.customerAddress, report.customerPostalCode, report.customerCity).filter { it.isNotBlank() }.joinToString(", "))
            writer.field("Kohde", listOf(report.siteName, report.siteAddress).filter { it.isNotBlank() }.joinToString(" – "))
            report.siteFieldValues.filter { it.label.isNotBlank() && it.value.isNotBlank() }.forEach { writer.field(it.label, it.value, translateLabel = false) }
            writer.field("Tilaaja / kohteen edustaja", report.clientOrRepresentative)
            writer.field("Tilaajan puhelinnumero", report.clientPhone)
            writer.field("Tilaajan sähköposti", report.clientEmail)
            writer.field("Vedeneristäjän nimi", report.installerName)
            writer.field("Sertifikaattinumero", report.installerCertificateNumber)
            writer.field("Puhelin", report.installerPhone)
            writer.field("Sähköposti", report.installerEmail)
            writer.field(
                "Asennustyön ajankohta",
                listOf(report.workStartDate, report.workEndDate)
                    .filter { it.isNotBlank() }
                    .joinToString(" – ")
            )
    
            writer.section("ALUSTAT JA TYÖOLOSUHTEET")
            writer.field("Seinien alusta", report.wallSubstrate)
            writer.field("Lattian alusta", report.floorSubstrate)
            writer.field("Työohjeet annettu ja luettu", PdfLabels(language).text(if (report.workInstructionsProvidedAndRead) "Kyllä" else "Ei"))
            writer.field("Lämpötila (°C)", report.roomTemperatureC)
            writer.field("Suhteellinen kosteus (%)", report.relativeHumidityPercent)
            writer.field("Alustan kosteus (%)", report.substrateMoisturePercent)
    
            writer.section("KÄYTETYT MATERIAALIT")
            if(fi.vladi.valvontapoytakirja.localWetReviewNeeded(report))writer.field(fi.vladi.valvontapoytakirja.countryWords(language)[3],fi.vladi.valvontapoytakirja.localWetReviewNotice(language),translateLabel=false)
            val waterproofing = fi.vladi.valvontapoytakirja.WaterproofingSurfaces(report)
            waterproofing.visible.forEach { material ->
                val product = listOf(material.manufacturer, WaterproofingCatalogDisplay.productName(material, language))
                    .filter { it.isNotBlank() }
                    .joinToString(" – ")
                val localizer = PdfLabels(language)
                val categoryLabel=if(material.category==fi.vladi.valvontapoytakirja.LOCAL_FOIL_ADHESIVE)fi.vladi.valvontapoytakirja.localFoilLabel(language) else localizer.text(material.category)
                val label = when {
                    waterproofing.isSharedWall(material) -> "$categoryLabel – ${localizer.text("Seinät")} / ${localizer.text("Lattia")}"
                    material.surface.isNotBlank() -> "$categoryLabel – ${localizer.text(material.surface)}"
                    else -> categoryLabel
                }
                val specs = listOf(
                    material.consumptionPerM2.takeIf { it.isNotBlank() }?.let { "${localizer.text("Menekki")}: $it" },
                    material.dryFilmThicknessMm.takeIf { it.isNotBlank() }?.let { "${localizer.text("Kuivakalvo")}: $it mm" }
                ).filterNotNull()
                writer.field(label, (listOf(product, material.notes, material.localCatalogSource) + specs).filter { it.isNotBlank() }.joinToString(" | "),wrapLongTokens=material.localCatalogSource.isNotBlank())
            }
    
            writer.section("RAKENTEET JA MITAT")
            writer.field("Lattialämmitys", report.floorHeating)
            writer.field("Kynnys / viemärin nosto (mm)", report.thresholdOrDrainLiftMm)
            writer.field(
                "Lattian kaadot",
                listOf(
                    report.floorSlopeRatios.joinToString(", "),
                    report.floorSlopes
                ).filter { it.isNotBlank() }.joinToString(" – ")
            )
    
            writer.section("PINTA-ALAT JA VEDENERISTEEN MENEKKI")
            writer.field("Seinien pinta-ala (m²)", report.wallAreaM2)
            writer.field("Seinät – valmistajan vaatima menekki (kg/m² tai l/m²)", report.wallRequiredWaterproofingConsumptionPerM2)
            writer.field("Seinät – käytetty kokonaismäärä (kg tai l)", report.wallWaterproofingConsumptionLitres)
            writer.field("Lattian pinta-ala (m²)", report.floorAreaM2)
            writer.field("Lattia – valmistajan vaatima menekki (kg/m² tai l/m²)", report.floorRequiredWaterproofingConsumptionPerM2)
            writer.field("Lattia – käytetty kokonaismäärä (kg tai l)", report.floorWaterproofingConsumptionLitres)
            if (report.waterproofingSpecSource.isNotBlank()) {
                writer.field("Valmistajan tuotetietojen lähde", WaterproofingCatalogDisplay.specSource(report.waterproofingSpecSource, language),wrapLongTokens=true)
            }
    
            writer.section("KUIVAKALVON PAKSUUS")
            writer.field("Seinät – mitattu kuivakalvon paksuus (mm)", report.wallDryFilmThicknessMm)
            writer.field("Seinät – valmistajan vaatima kuivakalvon vähimmäispaksuus (mm)", report.wallRequiredMinimumThicknessMm)
            writer.field("Lattia – mitattu kuivakalvon paksuus (mm)", report.floorDryFilmThicknessMm)
            writer.field("Lattia – valmistajan vaatima kuivakalvon vähimmäispaksuus (mm)", report.floorRequiredMinimumThicknessMm)
    
            writer.section("TARKASTUKSEN TULOS")
            writer.field("Tulos", PdfLabels(language).text(report.inspectionResult))
            writer.field("Lisähuomiot", report.additionalNotes)
    
            val hasInspectorDetails = report.inspectionDate.isNotBlank() ||
                (legacy(PdfDetail.INSPECTOR) && inspectorName.isNotBlank()) ||
                (legacy(PdfDetail.CERTIFICATE) && inspectorCertificate.isNotBlank()) ||
                (legacy(PdfDetail.PHONE) && inspectorPhone.isNotBlank()) ||
                (legacy(PdfDetail.EMAIL) && inspectorEmail.isNotBlank()) ||
                (legacy(PdfDetail.SIGNATURE) && (inspectorStrokes.isNotEmpty() || inspectorImage.isNotBlank()))
            if (hasInspectorDetails) {
                writer.spacer(28f)
                writer.section("TARKASTAJA")
                if (legacy(PdfDetail.INSPECTOR) && inspectorName.isNotBlank()) writer.field("Nimi", inspectorName)
                if (legacy(PdfDetail.CERTIFICATE) && inspectorCertificate.isNotBlank()) writer.field("Sertifikaattinumero", inspectorCertificate)
                if (legacy(PdfDetail.PHONE) && inspectorPhone.isNotBlank()) writer.field("Puhelin", inspectorPhone)
                if (legacy(PdfDetail.EMAIL) && inspectorEmail.isNotBlank()) writer.field("Sähköposti", inspectorEmail)
                if (report.inspectionDate.isNotBlank()) writer.field("Tarkastuspäivä", report.inspectionDate)
                if (legacy(PdfDetail.SIGNATURE)) writer.signature(inspectorStrokes, inspectorImage)
            }
    
            if (report.photos.isNotEmpty()) {
                writer.photos(report.photos, report.photosPerPdfPage)
            }
    
            report.planPages.filter { it.valid() }.distinctBy { it.snapshotName }.forEach { attachment ->
                val bitmap = fi.vladi.tarkastuspoytakirja.plans.PlanPinStore.loadDisplay(context, report.id, attachment, root = "reports")
                try { writer.planPage(attachment.title, attachment.page, bitmap, language, attachment.comment) }
                finally { bitmap?.recycle() }
            }
            writer.finish()
            return document to writer.pageCount
        } catch (failure: Throwable) {
            runCatching { writer.finish() }
            throw failure
        }
    }

    private class PdfWriter(
        private val document: PdfDocument,
        private val logoPath: String,
        private val headerText: String,
        private val footerText: String,
        private val totalPages: Int?,
        language: String,
        private val pageOffset: Int = 0,
        private val documentTotal: Int? = null,
        private val photoQuality: PdfPhotoQuality,
        private val placement: PdfDetailsRenderer?
    ) {
        private val labels = PdfLabels(language)
        val pageCount: Int get() = pageNumber
        private val pageWidth = 595
        private val pageHeight = 842
        private val margin = 42f
        private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(40, 45, 50)
            textSize = 10.5f
        }
        private val boldPaint = Paint(bodyPaint).apply {
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
        private val titlePaint = Paint(boldPaint).apply {
            textSize = 20f
            color = Color.rgb(20, 35, 48)
        }
        private val sectionPaint = Paint(boldPaint).apply {
            textSize = 13f
            color = Color.rgb(35, 75, 95)
        }
        private val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true }
        private val scaledPagePhotos = mutableListOf<Bitmap>()
        private var pageNumber = 0
        private var page: PdfDocument.Page
        private var y = 0f

        init {
            page = startPage()
            drawFirstPageLogo()
        }

        private fun startPage(): PdfDocument.Page {
            pageNumber++
            val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageOffset + pageNumber).create()
            val newPage = document.startPage(info)
            y = placement?.top(pageNumber) ?: 42f
            if (headerText.isNotBlank()) {
                val headerPaint = Paint(bodyPaint).apply { textSize = 8.5f; color = Color.DKGRAY }
                val headerWidth = if (logoPath.isNotBlank() && pageNumber == 1) pageWidth / 2f - margin else pageWidth - margin * 2
                val lines = wrapCaption(headerText, headerPaint, headerWidth).take(1)
                lines.forEach { line ->
                    val x = if (logoPath.isNotBlank() && pageNumber == 1) pageWidth - margin - headerPaint.measureText(line) else margin
                    newPage.canvas.drawText(line, x, 27f, headerPaint)
                }
                y = maxOf(y, 48f)
            }
            return newPage
        }

        private fun drawFirstPageLogo() {
            if (logoPath.isBlank()) return
            val bitmap = PdfBitmap.decode(logoPath) ?: return
            val maxWidth = 170f
            val maxHeight = 58f
            val scale = minOf(maxWidth / bitmap.width, maxHeight / bitmap.height)
            val width = bitmap.width * scale
            val height = bitmap.height * scale
            val destination = RectF(
                margin,
                22f,
                margin + width,
                22f + height
            )
            page.canvas.drawBitmap(bitmap, null, destination, imagePaint)
            y = maxOf(y, 92f)
            bitmap.recycle()
        }

        private fun finishCurrentPage() {
            val footerPaint = Paint(bodyPaint).apply {
                textSize = 8.5f
                color = Color.DKGRAY
            }
            page.canvas.drawLine(
                margin,
                pageHeight - 34f,
                pageWidth - margin,
                pageHeight - 34f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.LTGRAY
                    strokeWidth = 0.6f
                }
            )
            if (footerText.isNotBlank() && totalPages == pageNumber) {
                val lines = wrapCaption(footerText, footerPaint, pageWidth - margin * 2 - 70f).take(2)
                lines.forEachIndexed { index, line ->
                    page.canvas.drawText(line, margin, pageHeight - 24f + index * 10f, footerPaint)
                }
            }
            val pageLabel = "${pageOffset + pageNumber}/${documentTotal ?: totalPages ?: pageNumber}"
            page.canvas.drawText(
                pageLabel,
                pageWidth - margin - footerPaint.measureText(pageLabel),
                pageHeight - 18f,
                footerPaint
            )
            try {
                placement?.draw(page.canvas, pageNumber, totalPages, scaledPagePhotos)
            } finally { try { document.finishPage(page) } finally {
                scaledPagePhotos.forEach(Bitmap::recycle)
                scaledPagePhotos.clear()
            } }
        }

        private fun nextPage() {
            finishCurrentPage()
            page = startPage()
        }

        private fun ensureSpace(height: Float) {
            if (y + height > (placement?.bottom(pageNumber) ?: (pageHeight - 45f))) nextPage()
        }

        fun title(value: String) {
            ensureSpace(38f)
            page.canvas.drawText(value, margin, y + 17f, titlePaint)
            y += 32f
            page.canvas.drawLine(margin, y, pageWidth - margin, y, Paint().apply {
                color = Color.rgb(170, 185, 195)
                strokeWidth = 1f
            })
            y += 13f
        }

        fun spacer(height: Float) {
            ensureSpace(height)
            y += height
        }

        fun section(value: String) {
            // Reserve the heading and the first content line together.
            // Add vertical breathing room only within the current page.
            ensureSpace(48f)
            y += 18f
            page.canvas.drawText(labels.text(value), margin, y + 12f, sectionPaint)
            y += 22f
        }

        fun field(label: String, value: String, translateLabel: Boolean = true, wrapLongTokens:Boolean=false) {
            if (label.isBlank() || value.isBlank()) return
            drawWrapped("${if (translateLabel) labels.text(label) else label}: $value", bodyPaint, 14f,wrapLongTokens)
        }

        private fun drawWrapped(value: String, paint: Paint, lineHeight: Float,wrapLongTokens:Boolean=false) {
            val maxWidth = pageWidth - margin * 2
            val rawWords = value.replace("\n", " ").split(Regex("\\s+"))
            val words = if(!wrapLongTokens)rawWords else rawWords.flatMap{word->
                val chunks=mutableListOf<String>(); var rest=word
                while(rest.isNotEmpty()) { val n=paint.breakText(rest,true,maxWidth.toFloat(),null).coerceAtLeast(1); chunks+=rest.take(n);rest=rest.drop(n) }
                chunks
            }
            val lines = mutableListOf<String>()
            var line = ""
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                    lines += line
                    line = word
                } else {
                    line = candidate
                }
            }
            if (line.isNotEmpty()) lines += line
            lines.forEach { lineText ->
                ensureSpace(lineHeight + 2f)
                page.canvas.drawText(lineText, margin, y + lineHeight, paint)
                y += lineHeight
            }
        }

        fun signature(strokes: List<SignatureStroke>, imagePath: String = "") {
            if (strokes.isEmpty() && imagePath.isBlank()) return
            ensureSpace(125f)

            page.canvas.drawText(labels.text("Allekirjoitus"), margin, y + 12f, boldPaint)
            val bitmap = Bitmap.createBitmap(1800, 540, Bitmap.Config.ARGB_8888)
            val signatureCanvas = Canvas(bitmap)
            val signaturePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                style = Paint.Style.STROKE
                strokeWidth = 15f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }

            if (imagePath.isNotBlank()) {
                val imported = SignatureImage.prepare(imagePath)
                if (imported != null) {
                    val target = RectF(margin, y + 20f, margin + 320f, y + 115f)
                    val scale = minOf(target.width() / imported.width, target.height() / imported.height)
                    val width = imported.width * scale
                    val height = imported.height * scale
                    val destination = RectF(target.left, target.top, target.left + width, target.top + height)
                    page.canvas.drawBitmap(imported, null, destination, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                    imported.recycle()
                    y += 120f
                    return
                }
            }
            strokes.forEach { stroke ->
                if (stroke.points.isNotEmpty()) {
                    val path = Path()
                    stroke.points.forEachIndexed { index, point ->
                        val px = point.x.coerceIn(0f, 1f) * bitmap.width
                        val py = point.y.coerceIn(0f, 1f) * bitmap.height
                        if (index == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    if (stroke.points.size == 1) {
                        val point = stroke.points.first()
                        signatureCanvas.drawCircle(
                            point.x.coerceIn(0f, 1f) * bitmap.width,
                            point.y.coerceIn(0f, 1f) * bitmap.height,
                            8f,
                            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
                        )
                    } else {
                        signatureCanvas.drawPath(path, signaturePaint)
                    }
                }
            }

            // The bitmap stays transparent: no grey or coloured signature background.
            page.canvas.drawBitmap(
                bitmap,
                null,
                RectF(margin, y + 18f, margin + 230f, y + 87f),
                imagePaint
            )
            y += 96f
            bitmap.recycle()
        }

        fun photos(photos: List<ReportPhoto>, count: Int) {
            val layout = fi.vladi.tarkastuspoytakirja.model.PdfPhotoLayout.forCount(
                count.takeIf { it in fi.vladi.tarkastuspoytakirja.model.PdfPhotoLayout.choices } ?: 9)
            val gap = fi.vladi.tarkastuspoytakirja.model.PdfPhotoLayout.GAP
            val photoMargin = fi.vladi.tarkastuspoytakirja.model.PdfPhotoLayout.PHOTO_MARGIN
            photos.chunked(layout.capacity).forEach { pagePhotos ->
                nextPage()
                val topStart = maxOf(placement?.top(pageNumber) ?: 0f, if (headerText.isNotBlank()) 36f else 24f)
                val bottom = placement?.bottom(pageNumber) ?: (pageHeight - 42f)
                val cellWidth = (pageWidth - photoMargin * 2 - gap * (layout.columns - 1)) / layout.columns
                val cellHeight = (bottom - topStart - gap * (layout.rows - 1)) / layout.rows
                pagePhotos.forEachIndexed { index, photo ->
                    drawPhotoCell(photo, photoMargin + index % layout.columns * (cellWidth + gap),
                        topStart + index / layout.columns * (cellHeight + gap), cellWidth, cellHeight)
                }
            }
        }

        private fun drawPhotoCell(
            photo: ReportPhoto,
            left: Float,
            top: Float,
            cellWidth: Float,
            cellHeight: Float
        ) {
            val canvas = page.canvas
            // Reserve identical caption space for every cell so image areas stay equal-sized.
            val captionSpace = if (photo.caption.isBlank()) 0f else 25f
            val imageRect = RectF(left, top, left + cellWidth, top + cellHeight - captionSpace)
            val bitmap = PdfBitmap.decode(photo.filePath)
            if (bitmap != null) {
                val ratio = minOf(imageRect.width() / bitmap.width, imageRect.height() / bitmap.height)
                val drawWidth = bitmap.width * ratio
                val drawHeight = bitmap.height * ratio
                val destination = RectF(
                    imageRect.centerX() - drawWidth / 2f,
                    imageRect.centerY() - drawHeight / 2f,
                    imageRect.centerX() + drawWidth / 2f,
                    imageRect.centerY() + drawHeight / 2f
                )
                photoQuality.drawPhoto(canvas, bitmap, destination, imagePaint, photo.filePath, scaledPagePhotos)
                bitmap.recycle()
            }

            if (photo.caption.isNotBlank()) {
                val captionPaint = Paint(bodyPaint).apply { textSize = 9.5f }
                val lines = wrapCaption(photo.caption, captionPaint, cellWidth).take(2)
                lines.forEachIndexed { lineIndex, line ->
                    canvas.drawText(line, left, top + cellHeight - 15f + lineIndex * 10f, captionPaint)
                }
            }
        }

        private fun wrapCaption(value: String, paint: Paint, maxWidth: Float): List<String> {
            val lines = mutableListOf<String>()
            var line = ""
            value.replace("\n", " ").split(Regex("\\s+")).forEach { word ->
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                    lines += line
                    line = word
                } else {
                    line = candidate
                }
            }
            if (line.isNotEmpty()) lines += line
            return lines
        }

        fun planPage(name: String, index: Int, bitmap: Bitmap?, language: String, comment: String) {
            nextPage()
            val planLabels = fi.vladi.tarkastuspoytakirja.plans.planLabels(language)
            title(planLabels.plans)
            drawWrapped("$name · ${index + 1}", boldPaint, 14f)
            y += 14f
            if (bitmap == null) {
                drawWrapped(planLabels.error, bodyPaint, 14f)
                if (comment.isNotBlank()) drawWrapped(fi.vladi.tarkastuspoytakirja.plans.planCardLabels(language).comment + ": " + comment, bodyPaint, 14f)
                return
            }
            val scale = minOf((pageWidth - 2 * margin) / bitmap.width,
                ((placement?.bottom(pageNumber)?.minus(30f) ?: (pageHeight - 80f)) - y).coerceAtLeast(100f) / bitmap.height)
            val width = bitmap.width * scale
            val height = bitmap.height * scale
            val left = (pageWidth - width) / 2f
            page.canvas.drawBitmap(bitmap, null, RectF(left, y, left + width, y + height), imagePaint)
            y += height + 12f
            if (comment.isNotBlank()) drawWrapped(fi.vladi.tarkastuspoytakirja.plans.planCardLabels(language).comment + ": " + comment, bodyPaint, 14f)
        }

        fun finish() {
            finishCurrentPage()
        }
    }
}
