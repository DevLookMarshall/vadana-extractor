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
import android.text.Html
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipFile
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class PageKey(val fidx: Int, val page: Int) : Comparable<PageKey> {
    override fun compareTo(other: PageKey): Int {
        val c = fidx.compareTo(other.fidx)
        return if (c != 0) c else page.compareTo(other.page)
    }
}

data class Shape(
    val kind: String,
    val depth: Int,
    val t: Long,
    val pts: List<Pair<Float, Float>> = emptyList(),
    val color: Int = Color.BLACK,
    val width: Int = 2,
    val x: Float = 0f,
    val y: Float = 0f,
    val lines: List<String> = emptyList(),
    val size: Int = 21
)

data class WhiteboardEvent(
    val t: Long,
    val pageKey: PageKey,
    val sid: String,
    val shape: Shape?
)

data class NavEvent(
    val t: Long,
    val pageKey: PageKey
)

data class PointerEvent(
    val t: Long,
    val x: Float,
    val y: Float,
    val visible: Boolean
)

class Whiteboard(
    val finalPages: Map<PageKey, Map<String, Shape>>,
    val events: List<WhiteboardEvent>,
    var nav: List<NavEvent> = emptyList()
) {
    val pages: List<PageKey>
        get() = finalPages.entries.filter { it.value.isNotEmpty() }.map { it.key }.sorted()

    val durationMs: Long
        get() = events.maxOfOrNull { it.t } ?: 0L
}

object WhiteboardEngine {
    const val NATIVE_W = 800
    const val NATIVE_H = 600

    private val MSG_RE = Regex("""<Message time="(\d+)"[^>]*>(.*?)</Message>""", RegexOption.DOT_MATCHES_ALL)
    private val CHANGE_RE = Regex(
        """<code><!\[CDATA\[([a-z]+)\]\]></code>\s*<name><!\[CDATA\[(\d+)\]\]></name>\s*<newValue>(.*?)</newValue>""",
        RegexOption.DOT_MATCHES_ALL
    )
    private val PAGE_RE = Regex("""<String><!\[CDATA\[set_WB_So_(\d+)\]\]>""")
    private val PT_RE = Regex("""<x><!\[CDATA\[([^\]]*)\]\]></x>\s*<y><!\[CDATA\[([^\]]*)\]\]></y>""")
    private val CURPAGE_RE = Regex("""<name><!\[CDATA\[currentPage\]\]></name>\s*<newValue><!\[CDATA\[(\d+)\]\]></newValue>""")
    private val TPGNUM_RE = Regex("""tPgNum-(\d+)""")
    private val PTR_CHANGE_RE = Regex("""<name><!\[CDATA\[([^\]]+)\]\]></name>\s*<newValue><!\[CDATA\[([^\]]*)\]\]></newValue>""")
    private val FTCONTENT_RE = Regex("""ftcontent\d+\.xml""")
    private val PTS_BLOCK_RE = Regex("""<pts>(.*?)</pts>""", RegexOption.DOT_MATCHES_ALL)
    private val TYPE_RE = Regex("""<type><!\[CDATA\[([^\]]*)\]\]>""")
    private val STROKE_COL_RE = Regex("""<strokeCol><!\[CDATA\[([^\]]*)\]\]>""")
    private val HTML_TEXT_RE = Regex("""<htmlText><!\[CDATA\[(.*?)\]\]></htmlText>""", RegexOption.DOT_MATCHES_ALL)
    private val TEXT_RE = Regex("""<text><!\[CDATA\[(.*?)\]\]></text>""", RegexOption.DOT_MATCHES_ALL)
    private val TAG_RE = Regex("""<[^>]+>""")
    private val LINE_SPLIT_RE = Regex("""</TEXTFORMAT>|</P>""")
    private val COLOR_HEX_RE = Regex("""COLOR="#([0-9A-Fa-f]{6})"""")
    private val SIZE_RE = Regex("""SIZE="(\d+)"""")

    private fun num(text: String, tag: String, default: Float = 0f): Float {
        val m = Regex("""<$tag><!\[CDATA\[([^\]]*)\]\]></$tag>""").find(text)
        return m?.groupValues?.get(1)?.toFloatOrNull() ?: default
    }

    private fun parseColor(dec: String?): Int {
        val c = dec?.toDoubleOrNull()?.toInt() ?: return Color.BLACK
        return Color.rgb((c shr 16) and 255, (c shr 8) and 255, c and 255)
    }

    private fun parseShape(nv: String, t: Long): Shape? {
        val kind = TYPE_RE.find(nv)?.groupValues?.get(1) ?: return null
        val noPts = PTS_BLOCK_RE.replace(nv, "")
        val bx = num(noPts, "x")
        val by = num(noPts, "y")
        val bw = num(noPts, "width")
        val bh = num(noPts, "height")
        val depth = num(nv, "depth").toInt()

        if (kind == "pencil") {
            val block = PTS_BLOCK_RE.find(nv)?.groupValues?.get(1).orEmpty()
            val pts = PT_RE.findAll(block).mapNotNull { m ->
                val rx = m.groupValues[1].toFloatOrNull() ?: return@mapNotNull null
                val ry = m.groupValues[2].toFloatOrNull() ?: return@mapNotNull null
                (bx + rx * bw) to (by + ry * bh)
            }.toList()
            val col = parseColor(STROKE_COL_RE.find(nv)?.groupValues?.get(1))
            val w = num(nv, "strokeWeight", 2f).toInt().coerceIn(1, 30)
            return Shape(kind = "pencil", depth = depth, t = t, pts = pts, color = col, width = w)
        }

        val raw = HTML_TEXT_RE.find(nv)?.groupValues?.get(1)
            ?: TEXT_RE.find(nv)?.groupValues?.get(1)
            ?: ""
        val lines = LINE_SPLIT_RE.split(raw).mapNotNull { ln ->
            val stripped = TAG_RE.replace(ln, "")
            if (stripped.isBlank()) null
            else Html.fromHtml(stripped, Html.FROM_HTML_MODE_LEGACY).toString().trimEnd()
        }
        val hex = COLOR_HEX_RE.find(raw)?.groupValues?.get(1)
        val col = if (hex != null) Color.parseColor("#$hex") else Color.BLACK
        val sz = SIZE_RE.find(raw)?.groupValues?.get(1)?.toIntOrNull() ?: 21
        return Shape(kind = "text", depth = depth, t = t, x = bx, y = by, lines = lines, color = col, size = sz)
    }

    private inline fun forEachMessage(xml: String, block: (Long, String) -> Unit) {
        var pos = 0
        val len = xml.length
        while (pos < len) {
            val start = xml.indexOf("<Message ", pos)
            if (start == -1) break
            val tagEnd = xml.indexOf('>', start)
            if (tagEnd == -1) break
            val end = xml.indexOf("</Message>", tagEnd)
            if (end == -1) break
            val header = xml.substring(start, tagEnd)
            val tIdx = header.indexOf("time=\"")
            if (tIdx != -1) {
                val tStart = tIdx + 6
                val tEnd = header.indexOf('"', tStart)
                if (tEnd != -1) {
                    val t = header.substring(tStart, tEnd).toLongOrNull()
                    if (t != null) {
                        val body = xml.substring(tagEnd + 1, end)
                        block(t, body)
                    }
                }
            }
            pos = end + 10
        }
    }

    fun loadFromPackage(zf: ZipFile): Whiteboard {
        val fts = zf.entries().asSequence()
            .map { it.name }
            .filter { FTCONTENT_RE.matches(it) }
            .sorted()
            .toList()

        val mergedFinal = mutableMapOf<PageKey, MutableMap<String, Shape>>()
        val mergedEvents = mutableListOf<WhiteboardEvent>()
        val mergedNav = mutableListOf<NavEvent>()

        fts.forEachIndexed { fidx, name ->
            val xml = zf.readTextOrNull(name) ?: return@forEachIndexed
            if ("set_WB_So" !in xml) return@forEachIndexed
            forEachMessage(xml) { t, body ->
                if ("currentPage" in body) {
                    CURPAGE_RE.find(body)?.let { cp ->
                        cp.groupValues[1].toIntOrNull()?.let { p ->
                            mergedNav.add(NavEvent(t, PageKey(fidx, p)))
                        }
                    }
                }
                if ("set_WB_So_" !in body) return@forEachMessage
                val pg = PAGE_RE.find(body)?.groupValues?.get(1)?.toIntOrNull() ?: return@forEachMessage
                val pk = PageKey(fidx, pg)
                val pageMap = mergedFinal.getOrPut(pk) { mutableMapOf() }
                for (cm in CHANGE_RE.findAll(body)) {
                    val code = cm.groupValues[1]
                    val sid = cm.groupValues[2]
                    val nv = cm.groupValues[3]
                    if (code == "delete") {
                        pageMap.remove(sid)
                        mergedEvents.add(WhiteboardEvent(t, pk, sid, null))
                        continue
                    }
                    if ("<type>" !in nv) continue
                    val shape = parseShape(nv, t) ?: continue
                    pageMap[sid] = shape
                    mergedEvents.add(WhiteboardEvent(t, pk, sid, shape))
                }
            }
        }

        mergedEvents.sortBy { it.t }
        mergedNav.sortBy { it.t }
        return Whiteboard(
            finalPages = mergedFinal.filterValues { it.isNotEmpty() },
            events = mergedEvents,
            nav = mergedNav
        )
    }

    fun loadPdfContent(zf: ZipFile): List<Pair<Long, Int>> {
        val nav = mutableListOf<Pair<Long, Int>>()
        val fts = zf.entries().asSequence().map { it.name }.filter { FTCONTENT_RE.matches(it) }.sorted().toList()
        for (name in fts) {
            val xml = zf.readTextOrNull(name) ?: continue
            if ("pdfContent" !in xml) continue
            forEachMessage(xml) { t, body ->
                if ("tPgNum-" !in body) return@forEachMessage
                val pg = TPGNUM_RE.find(body)?.groupValues?.get(1)?.toIntOrNull() ?: return@forEachMessage
                nav.add(t to pg)
            }
        }
        nav.sortBy { it.first }
        return nav
    }

    fun loadPointer(zf: ZipFile): List<PointerEvent> {
        val out = mutableListOf<PointerEvent>()
        var x = 50f
        var y = 50f
        var vis = false
        val fts = zf.entries().asSequence().map { it.name }.filter { FTCONTENT_RE.matches(it) }.sorted().toList()
        for (name in fts) {
            val xml = zf.readTextOrNull(name) ?: continue
            if ("setPointerSo" !in xml) continue
            forEachMessage(xml) { t, body ->
                if ("setPointerSo" !in body) return@forEachMessage
                var touched = false
                for (pm in PTR_CHANGE_RE.findAll(body)) {
                    val nm = pm.groupValues[1]
                    val nv = pm.groupValues[2]
                    when (nm) {
                        "x" -> nv.toFloatOrNull()?.let { x = it; touched = true }
                        "y" -> nv.toFloatOrNull()?.let { y = it; touched = true }
                        "visible" -> { vis = (nv == "true"); touched = true }
                    }
                }
                if (touched) out.add(PointerEvent(t, x, y, vis))
            }
        }
        out.sortBy { it.t }
        return out
    }

    private fun smooth(pts: List<Pair<Float, Float>>, steps: Int = 5): List<Pair<Float, Float>> {
        if (pts.size < 3) return pts
        val out = ArrayList<Pair<Float, Float>>(pts.size * steps)
        out.add(pts[0])
        for (i in 0 until pts.size - 1) {
            val p0 = if (i > 0) pts[i - 1] else pts[0]
            val p1 = pts[i]
            val p2 = pts[i + 1]
            val p3 = if (i + 2 < pts.size) pts[i + 2] else pts.last()
            for (j in 1..steps) {
                val t = j.toFloat() / steps
                val t2 = t * t
                val t3 = t2 * t
                val x = 0.5f * (2f * p1.first + (p2.first - p0.first) * t +
                    (2f * p0.first - 5f * p1.first + 4f * p2.first - p3.first) * t2 +
                    (3f * p1.first - p0.first - 3f * p2.first + p3.first) * t3)
                val y = 0.5f * (2f * p1.second + (p2.second - p0.second) * t +
                    (2f * p0.second - 5f * p1.second + 4f * p2.second - p3.second) * t2 +
                    (3f * p1.second - p0.second - 3f * p2.second + p3.second) * t3)
                out.add(x to y)
            }
        }
        return out
    }

    fun drawShape(canvas: Canvas, s: Shape, scale: Float, w: Int, h: Int) {
        if (s.kind == "pencil" && s.pts.isNotEmpty()) {
            val pts = ArrayList<Pair<Float, Float>>(s.pts.size)
            for ((nx, ny) in s.pts) {
                if (!nx.isFinite() || !ny.isFinite()) continue
                val cx = (nx * scale).coerceIn(0f, w.toFloat())
                val cy = (ny * scale).coerceIn(0f, h.toFloat())
                if (pts.isEmpty() || pts.last().first != cx || pts.last().second != cy) {
                    pts.add(cx to cy)
                }
            }
            if (pts.isEmpty()) return
            val strokeW = max(2f, s.width * scale)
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
                val smoothed = smooth(pts)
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
            val x0 = (s.x * scale).coerceIn(0f, w.toFloat())
            var y = (s.y * scale).coerceIn(0f, h.toFloat())
            val textSizePx = max(8f, s.size * scale * 1.05f)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = s.color
                textSize = textSizePx
                typeface = Typeface.MONOSPACE
            }
            val lh = s.size * scale * 1.3f
            for (ln in s.lines) {
                canvas.drawText(ln, x0, y + textSizePx, paint)
                y += lh
            }
        }
    }

    fun renderPdfPage(pdfFile: File, pageIndex: Int, targetW: Int, targetH: Int): Bitmap? {
        return try {
            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (pageIndex < 0 || pageIndex >= renderer.pageCount) return null
                    renderer.openPage(pageIndex).use { page ->
                        val scale = min(targetW.toFloat() / page.width, targetH.toFloat() / page.height)
                        val bw = max(1, (page.width * scale).roundToInt())
                        val bh = max(1, (page.height * scale).roundToInt())
                        val bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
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

    fun pdfBackgrounds(pdfPaths: List<File>, pageKeys: List<PageKey>, targetW: Int = 1600, targetH: Int = 1200): Map<PageKey, Bitmap> {
        if (pdfPaths.isEmpty() || pageKeys.isEmpty()) return emptyMap()
        val nums = pageKeys.map { it.page }
        for (p in pdfPaths) {
            val n = pdfPageCount(p)
            if (n <= 0) continue
            val map = mutableMapOf<PageKey, Bitmap>()
            // 1. Direct 0-based match (map every page that fits inside PDF page count)
            val zeroMatches = pageKeys.filter { it.page in 0 until n }
            if (zeroMatches.isNotEmpty()) {
                for (k in zeroMatches) {
                    renderPdfPage(p, k.page, targetW, targetH)?.let { map[k] = it }
                }
                if (map.isNotEmpty()) return map
            }
            // 2. Fallback 1-based match (e.g. whiteboard pages 1..n)
            val oneMatches = pageKeys.filter { (it.page - 1) in 0 until n }
            if (oneMatches.isNotEmpty()) {
                for (k in oneMatches) {
                    renderPdfPage(p, k.page - 1, targetW, targetH)?.let { map[k] = it }
                }
                if (map.isNotEmpty()) return map
            }
            // 3. Fallback 1:1 by order when page counts match
            if (n == pageKeys.size) {
                pageKeys.forEachIndexed { i, k ->
                    renderPdfPage(p, i, targetW, targetH)?.let { map[k] = it }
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
        bg: Bitmap? = null
    ): Bitmap {
        val w = (NATIVE_W * scale).roundToInt()
        val h = (NATIVE_H * scale).roundToInt()
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        if (bg != null) {
            canvas.drawBitmap(bg, null, Rect(0, 0, w, h), Paint(Paint.FILTER_BITMAP_FLAG))
        }
        for (s in shapes.sortedBy { it.depth }) {
            drawShape(canvas, s, scale, w, h)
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
        if (wb.pages.isEmpty()) return null
        val bgs = pdfBackgrounds(pdfPaths, wb.pages)
        val doc = PdfDocument()
        try {
            wb.pages.forEachIndexed { idx, pk ->
                val shapes = wb.finalPages[pk]?.values ?: emptyList()
                val bmp = renderPage(shapes, scale = scale, label = "page ${idx + 1}", bg = bgs[pk])
                val pageInfo = PdfDocument.PageInfo.Builder(bmp.width, bmp.height, idx + 1).create()
                val page = doc.startPage(pageInfo)
                page.canvas.drawBitmap(bmp, 0f, 0f, null)
                doc.finishPage(page)
                bmp.recycle()
            }
            outPdf.parentFile?.mkdirs()
            FileOutputStream(outPdf).use { doc.writeTo(it) }
        } finally {
            doc.close()
            bgs.values.forEach { it.recycle() }
        }
        return outPdf
    }
}
