package ir.vadana.extractor.core

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipFile
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class PageBackground(
    val bitmap: Bitmap,
    val nativeW: Float,
    val nativeH: Float
)

object WhiteboardEngine {
    const val NATIVE_W = WhiteboardParser.NATIVE_W
    const val NATIVE_H = WhiteboardParser.NATIVE_H

    fun loadFromPackage(zf: ZipFile): Whiteboard = WhiteboardParser.loadFromPackage(zf)
    fun loadPdfContent(zf: ZipFile): List<Pair<Long, Int>> = WhiteboardParser.loadPdfContent(zf)
    fun loadPointer(zf: ZipFile): List<PointerEvent> = WhiteboardParser.loadPointer(zf)

    fun drawShape(canvas: Canvas, s: Shape, scaleX: Float, scaleY: Float, w: Int, h: Int) {
        val avgScale = (scaleX + scaleY) * 0.5f
        if (s.kind == "pencil" && s.pts.isNotEmpty()) {
            val pts = ArrayList<Pair<Float, Float>>(s.pts.size)
            for ((nx, ny) in s.pts) {
                if (!nx.isFinite() || !ny.isFinite()) continue
                val cx = (nx * scaleX).coerceIn(0f, w.toFloat())
                val cy = (ny * scaleY).coerceIn(0f, h.toFloat())
                if (pts.isEmpty() || pts.last().first != cx || pts.last().second != cy) {
                    pts.add(cx to cy)
                }
            }
            if (pts.isEmpty()) return
            val strokeW = max(2f, s.width * avgScale)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = s.color
                strokeWidth = strokeW
                style = if (pts.size == 1) Paint.Style.FILL else Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            if (pts.size == 1) {
                canvas.drawCircle(pts[0].first, pts[0].second, max(1f, strokeW / 2f), paint)
            } else {
                val smoothed = WhiteboardParser.smooth(pts)
                val path = Path().apply {
                    moveTo(smoothed[0].first, smoothed[0].second)
                    for (i in 1 until smoothed.size) {
                        lineTo(smoothed[i].first, smoothed[i].second)
                    }
                }
                canvas.drawPath(path, paint)
            }
        } else if (s.kind == "text") {
            if (!s.x.isFinite() || !s.y.isFinite()) return
            val x0 = (s.x * scaleX).coerceIn(0f, w.toFloat())
            var y = (s.y * scaleY).coerceIn(0f, h.toFloat())
            val textSizePx = max(8f, s.size * avgScale * 1.05f)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = s.color
                textSize = textSizePx
                typeface = Typeface.MONOSPACE
            }
            val lh = s.size * scaleY * 1.3f
            for (ln in s.lines) {
                canvas.drawText(ln, x0, y + textSizePx, paint)
                y += lh
            }
        }
    }

    fun renderPdfPageWithMetrics(pdfFile: File, pageIndex: Int, targetW: Int, targetH: Int): PageBackground? {
        return try {
            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (pageIndex < 0 || pageIndex >= renderer.pageCount) return null
                    renderer.openPage(pageIndex).use { page ->
                        val nativeW = page.width.toFloat().coerceAtLeast(1f)
                        val nativeH = page.height.toFloat().coerceAtLeast(1f)
                        val scale = min(targetW.toFloat() / nativeW, targetH.toFloat() / nativeH)
                        val bw = max(1, (nativeW * scale).roundToInt())
                        val bh = max(1, (nativeH * scale).roundToInt())
                        val bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        PageBackground(bitmap = bmp, nativeW = nativeW, nativeH = nativeH)
                    }
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun pdfPageCount(pdfFile: File): Int {
        return try {
            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { it.pageCount }
            }
        } catch (_: Exception) {
            0
        }
    }

    fun pdfBackgrounds(
        pdfPaths: List<File>,
        pageKeys: List<PageKey>,
        hasExplicitSwitching: Boolean,
        targetW: Int = 1600,
        targetH: Int = 1200
    ): Map<PageKey, PageBackground> {
        if (pdfPaths.isEmpty() || pageKeys.isEmpty()) return emptyMap()
        val eligibleKeys = if (hasExplicitSwitching) {
            pageKeys.filter { it.isPdfOverlay }
        } else {
            pageKeys
        }
        if (eligibleKeys.isEmpty()) return emptyMap()

        for (p in pdfPaths) {
            val n = pdfPageCount(p)
            if (n <= 0) continue
            val map = mutableMapOf<PageKey, PageBackground>()
            val zeroMatches = eligibleKeys.filter { it.page in 0 until n }
            if (zeroMatches.isNotEmpty()) {
                for (k in zeroMatches) {
                    renderPdfPageWithMetrics(p, k.page, targetW, targetH)?.let { map[k] = it }
                }
                if (map.isNotEmpty()) return map
            }
            val oneMatches = eligibleKeys.filter { (it.page - 1) in 0 until n }
            if (oneMatches.isNotEmpty()) {
                for (k in oneMatches) {
                    renderPdfPageWithMetrics(p, k.page - 1, targetW, targetH)?.let { map[k] = it }
                }
                if (map.isNotEmpty()) return map
            }
            if (n == eligibleKeys.size) {
                eligibleKeys.forEachIndexed { i, k ->
                    renderPdfPageWithMetrics(p, i, targetW, targetH)?.let { map[k] = it }
                }
                if (map.isNotEmpty()) return map
            }
        }
        return emptyMap()
    }

    fun renderPage(
        shapes: Collection<Shape>,
        scale: Float = 2f,
        label: String? = null,
        bg: PageBackground? = null
    ): Bitmap {
        val w: Int
        val h: Int
        val scaleX: Float
        val scaleY: Float
        if (bg != null) {
            w = bg.bitmap.width
            h = bg.bitmap.height
            scaleX = w.toFloat() / bg.nativeW
            scaleY = h.toFloat() / bg.nativeH
        } else {
            w = (NATIVE_W * scale).roundToInt()
            h = (NATIVE_H * scale).roundToInt()
            scaleX = scale
            scaleY = scale
        }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        if (bg != null) {
            canvas.drawBitmap(bg.bitmap, null, Rect(0, 0, w, h), Paint(Paint.FILTER_BITMAP_FLAG))
        }
        for (s in shapes.sortedBy { it.depth }) {
            drawShape(canvas, s, scaleX, scaleY, w, h)
        }
        if (label != null) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(180, 180, 180)
                textSize = 20f
            }
            canvas.drawText(label, 12f, 28f, p)
        }
        return bmp
    }

    fun makePdf(zf: ZipFile, outPdf: File, pdfPaths: List<File> = emptyList(), scale: Float = 2f): File? {
        val wb = loadFromPackage(zf)
        val allPages = (wb.pages + wb.nav.map { it.pageKey }).distinct().sorted()
        if (allPages.isEmpty()) return null
        val bgs = pdfBackgrounds(pdfPaths, allPages, wb.hasExplicitContentSwitching)
        val doc = PdfDocument()
        try {
            var pageNo = 1
            for (pk in allPages) {
                val shapes = wb.finalPages[pk]?.values ?: emptyList()
                val bg = bgs[pk]
                if (shapes.isEmpty() && bg == null) continue
                val bmp = renderPage(shapes, scale = scale, label = "page $pageNo", bg = bg)
                val pageInfo = PdfDocument.PageInfo.Builder(bmp.width, bmp.height, pageNo++).create()
                val page = doc.startPage(pageInfo)
                page.canvas.drawBitmap(bmp, 0f, 0f, null)
                doc.finishPage(page)
                bmp.recycle()
            }
            outPdf.parentFile?.mkdirs()
            FileOutputStream(outPdf).use { doc.writeTo(it) }
        } finally {
            doc.close()
            bgs.values.forEach { it.bitmap.recycle() }
        }
        return outPdf
    }
}
