package fi.vladi.tarkastuspoytakirja.pdf

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import fi.vladi.tarkastuspoytakirja.model.PdfDetail
import fi.vladi.tarkastuspoytakirja.model.PdfEdge
import fi.vladi.tarkastuspoytakirja.model.PdfLayout
import fi.vladi.tarkastuspoytakirja.model.PdfPages
import fi.vladi.tarkastuspoytakirja.model.PdfSide
import android.graphics.PointF
import android.graphics.BitmapFactory

/** Decorations never participate in pagination. Reserve sufficient space for LAST in both passes. */
class PdfDetailsRenderer(
    private val layout: PdfLayout,
    private val details: Map<PdfDetail, String>,
    private val logoPath: String,
    private val signaturePath: String,
    private val strokes: List<List<PointF>>,
    private val legacyLogo: Boolean = false,
    private val legacyHeader: Boolean = false
) {
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.DKGRAY; textSize = 9f }
    private val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK; strokeWidth = 1.5f
        strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        style = Paint.Style.STROKE
    }
    private val available = PdfDetail.entries.filter { field ->
        field in layout.fields && layout[field].visible && when (field) {
            PdfDetail.LOGO -> logoPath.isNotBlank()
            PdfDetail.SIGNATURE -> signaturePath.isNotBlank() || strokes.any { it.isNotEmpty() }
            else -> !details[field].isNullOrBlank()
        }
    }

    private fun height(field: PdfDetail): Int = when (field) {
        PdfDetail.LOGO -> 45
        PdfDetail.SIGNATURE -> 40
        else -> lines(details[field].orEmpty()).size * 11 + 3
    }

    private fun fields(edge: PdfEdge, side: PdfSide, page: Int, total: Int?, reserve: Boolean) =
        available.filter { field ->
            val placement = layout[field]
            placement.edge == edge && placement.side == side &&
                (placement.pages.applies(page, total) || (reserve && placement.pages == PdfPages.LAST))
        }

    private fun reserve(edge: PdfEdge, page: Int) = PdfSide.entries.maxOf { side ->
        fields(edge, side, page, null, reserve = true).sumOf(::height)
    }

    private fun topStart(page: Int) = when {
        legacyLogo && page == 1 -> 92f
        legacyHeader -> 45f
        else -> TOP
    }

    fun top(page: Int): Float {
        val reserved = reserve(PdfEdge.TOP, page)
        return if (reserved == 0) 42f else maxOf(42f, topStart(page) + reserved + 10f)
    }
    fun bottom(page: Int): Float = minOf(790f, BOTTOM - reserve(PdfEdge.BOTTOM, page) - 8f)

    /** Bitmaps must remain available until PdfDocument.finishPage(). */
    fun draw(canvas: Canvas, page: Int, total: Int?, bitmaps: MutableList<Bitmap>) {
        if (total == null) return
        for (edge in PdfEdge.entries) for (side in PdfSide.entries) {
            val entries = fields(edge, side, page, total, reserve = false)
            var y = if (edge == PdfEdge.TOP) topStart(page) else BOTTOM - entries.sumOf(::height)
            val anchor = if (side == PdfSide.LEFT) 42f else 553f
            textPaint.textAlign = if (side == PdfSide.LEFT) Paint.Align.LEFT else Paint.Align.RIGHT
            for (field in entries) {
                val bitmap = when (field) {
                    PdfDetail.LOGO -> decodePdfDetailBitmap(logoPath, 1200)
                    PdfDetail.SIGNATURE -> signaturePath.takeIf(String::isNotBlank)?.let { SignatureImage.prepare(it, 2400) }
                    else -> null
                }
                if (bitmap != null) {
                    val scale = minOf(166f / bitmap.width, (height(field) - 4f) / bitmap.height)
                    val width = bitmap.width * scale
                    val left = if (side == PdfSide.LEFT) anchor else anchor - width
                    bitmaps += bitmap
                    canvas.drawBitmap(bitmap, null, RectF(left, y, left + width, y + bitmap.height * scale), imagePaint)
                } else if (field == PdfDetail.SIGNATURE) {
                    val left = if (side == PdfSide.LEFT) anchor else anchor - 160f
                    strokes.forEach { stroke ->
                        val path = Path()
                        stroke.forEachIndexed { index, point ->
                            val x = left + point.x.coerceIn(0f, 1f) * 160f
                            val py = y + 2f + point.y.coerceIn(0f, 1f) * 34f
                            if (index == 0) path.moveTo(x, py) else path.lineTo(x, py)
                            if (stroke.size == 1) canvas.drawCircle(x, py, 1f, ink)
                        }
                        if (stroke.size > 1) canvas.drawPath(path, ink)
                    }
                } else if (field != PdfDetail.LOGO) {
                    lines(details[field].orEmpty()).forEachIndexed { index, line ->
                        canvas.drawText(line, anchor, y + 9f + 11f * index, textPaint)
                    }
                }
                y += height(field)
            }
        }
    }

    private fun lines(text: String): List<String> {
        var rest = text.replace(Regex("\\s+"), " ").trim()
        return buildList {
            repeat(2) { index ->
                if (rest.isEmpty()) return@buildList
                val count = textPaint.breakText(rest, true, WIDTH, null)
                if (count >= rest.length) { add(rest); return@buildList }
                if (index == 1) {
                    val last = textPaint.breakText(rest, true, WIDTH - textPaint.measureText("…"), null)
                    add(rest.take(last) + "…")
                } else {
                    val end = rest.take(count).lastIndexOf(' ').takeIf { it > 0 } ?: count.coerceAtLeast(1)
                    add(rest.take(end))
                    rest = rest.drop(end).trimStart()
                }
            }
        }
    }

    private companion object {
        const val TOP = 18f
        const val BOTTOM = 802f
        const val WIDTH = 241f
    }
}

internal fun decodePdfDetailBitmap(path: String, maxSide: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > maxSide) sample *= 2
    return BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
}
