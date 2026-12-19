package ir.vadana.extractor.core

import java.io.File
import java.util.Locale
import java.util.zip.ZipFile
import kotlin.math.max

enum class VideoQuality(val label: String, val width: Int, val height: Int) {
    HD_720("720p (سریع)", 1280, 720),
    FHD_1080("1080p (پیشنهادی)", 1920, 1080),
    QHD_1440("1440p (کیفیت بالا)", 2560, 1440)
}

enum class OutputMode(val title: String, val subtitle: String) {
    SMART_ALL("دانلود هوشمند", "فیلم کامل + PDF خام + PDF دست‌نویس + صوت کلاس"),
    VIDEO("ویدیوی کامل (MP4)", "وایت‌بورد + اسکرین‌شیر + صدای سینک‌شده"),
    WHITEBOARD_PDF("وایت‌بورد (PDF)", "همه صفحات تخته و یادداشت‌های استاد"),
    SLIDES("اسلایدها و فایل‌ها", "فایل‌های PDF و جزوه‌های اشتراک‌گذاری‌شده"),
    AUDIO("فقط صدا (M4A)", "خروجی صوتی کلاس بدون تصویر")
}

enum class SmartItemState {
    SAVED,
    INCLUDED_IN_VIDEO,
    NOT_AVAILABLE,
    SKIPPED_OFFLINE,
    FAILED
}

data class SmartItemResult(
    val label: String,
    val state: SmartItemState,
    val detail: String,
    val files: List<File> = emptyList()
)

data class SmartDownloadSummary(
    val headline: String,
    val items: List<SmartItemResult>
) {
    companion object {
        private fun fmtSize(bytes: Long): String = when {
            bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
            bytes >= 1024L -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
            else -> "$bytes B"
        }

        fun build(
            videoFile: File?,
            videoError: String? = null,
            rawSlideFiles: List<File>,
            rawSlidesSkippedOffline: Boolean = false,
            whiteboardPdfFile: File?,
            whiteboardError: String? = null,
            audioFile: File?,
            audioError: String? = null,
            audioIncludedInVideo: Boolean = false
        ): SmartDownloadSummary {
            val videoItem = when {
                videoFile != null && videoFile.exists() -> SmartItemResult(
                    label = "فیلم کامل کلاس (MP4)",
                    state = SmartItemState.SAVED,
                    detail = "${videoFile.name} (${fmtSize(videoFile.length())})",
                    files = listOf(videoFile)
                )
                videoError != null -> SmartItemResult(
                    label = "فیلم کامل کلاس (MP4)",
                    state = SmartItemState.FAILED,
                    detail = videoError
                )
                else -> SmartItemResult(
                    label = "فیلم کامل کلاس (MP4)",
                    state = SmartItemState.NOT_AVAILABLE,
                    detail = if (audioFile != null) "محتوای تصویری/تخته نداشت — فقط صوت موجود بود" else "محتوای تصویری برای ساخت فیلم یافت نشد"
                )
            }

            val slidesItem = when {
                rawSlidesSkippedOffline -> SmartItemResult(
                    label = "فایل PDF خام و اسلایدها",
                    state = SmartItemState.SKIPPED_OFFLINE,
                    detail = "در حالت فایل ZIP آفلاین، فایل‌های خام سرور در دسترس نیستند"
                )
                rawSlideFiles.isNotEmpty() -> SmartItemResult(
                    label = "فایل PDF خام و اسلایدها",
                    state = SmartItemState.SAVED,
                    detail = "${rawSlideFiles.size} فایل ذخیره شد (${fmtSize(rawSlideFiles.sumOf { it.length() })})",
                    files = rawSlideFiles
                )
                else -> SmartItemResult(
                    label = "فایل PDF خام و اسلایدها",
                    state = SmartItemState.NOT_AVAILABLE,
                    detail = "در این کلاس هیچ PDF خام یا اسلایدی اشتراک‌گذاری نشده بود"
                )
            }

            val wbItem = when {
                whiteboardPdfFile != null && whiteboardPdfFile.exists() -> SmartItemResult(
                    label = "PDF دست‌نویس وایت‌بورد",
                    state = SmartItemState.SAVED,
                    detail = "${whiteboardPdfFile.name} (${fmtSize(whiteboardPdfFile.length())})",
                    files = listOf(whiteboardPdfFile)
                )
                whiteboardError != null -> SmartItemResult(
                    label = "PDF دست‌نویس وایت‌بورد",
                    state = SmartItemState.FAILED,
                    detail = whiteboardError
                )
                else -> SmartItemResult(
                    label = "PDF دست‌نویس وایت‌بورد",
                    state = SmartItemState.NOT_AVAILABLE,
                    detail = "تخته یا یادداشت دست‌نویس در این کلاس ثبت نشده بود"
                )
            }

            val audioItem = when {
                audioFile != null && audioFile.exists() -> SmartItemResult(
                    label = "صوت مستقل کلاس (M4A)",
                    state = SmartItemState.SAVED,
                    detail = "${audioFile.name} (${fmtSize(audioFile.length())})",
                    files = listOf(audioFile)
                )
                audioIncludedInVideo -> SmartItemResult(
                    label = "صوت کلاس",
                    state = SmartItemState.INCLUDED_IN_VIDEO,
                    detail = "داخل فیلم کامل (MP4) موجود است (ذخیره جداگانه غیرفعال بود)"
                )
                audioError != null -> SmartItemResult(
                    label = "صوت مستقل کلاس (M4A)",
                    state = SmartItemState.FAILED,
                    detail = audioError
                )
                else -> SmartItemResult(
                    label = "صوت مستقل کلاس (M4A)",
                    state = SmartItemState.NOT_AVAILABLE,
                    detail = "جریان صوتی قابل استخراجی در این کلاس نبود"
                )
            }

            val items = listOf(videoItem, slidesItem, wbItem, audioItem)
            val savedCount = items.count { it.state == SmartItemState.SAVED }
            val hasVideo = videoItem.state == SmartItemState.SAVED
            val hasAudio = audioItem.state == SmartItemState.SAVED || audioItem.state == SmartItemState.INCLUDED_IN_VIDEO
            val hasSlides = slidesItem.state == SmartItemState.SAVED
            val hasWb = wbItem.state == SmartItemState.SAVED

            val headline = when {
                savedCount == 0 -> "هیچ محتوای قابل استخراجی در این کلاس پیدا نشد."
                hasVideo && hasSlides && hasWb && audioItem.state == SmartItemState.SAVED ->
                    "همه ۴ مورد (فیلم، PDF خام، PDF دست‌نویس و صوت جداگانه) استخراج شدند."
                hasVideo && hasSlides && hasWb ->
                    "فیلم کامل (همراه با صدا)، PDF خام و PDF دست‌نویس با موفقیت استخراج شدند."
                !hasVideo && audioItem.state == SmartItemState.SAVED && !hasSlides && !hasWb ->
                    "در این کلاس فقط صوت ضبط شده بود (فیلم و PDF نداشت)."
                hasVideo && !hasAudio ->
                    "فقط محتوای تصویری/تخته در این کلاس بود (صوت نداشت)."
                hasVideo && !hasSlides ->
                    "فیلم کامل (همراه با صدا) آماده شد؛ فایل PDF خام در این کلاس وجود نداشت."
                else -> "$savedCount مورد موجود در این کلاس با موفقیت استخراج شد."
            }

            return SmartDownloadSummary(headline = headline, items = items)
        }
    }
}

data class ExtractionCompletionReport(
    val mode: OutputMode,
    val headline: String,
    val savedFiles: List<File>,
    val saveLocationLabel: String,
    val saveLocationSubtext: String = "",
    val smartSummary: SmartDownloadSummary? = null
)

data class PageKey(
    val fidx: Int,
    val boardId: String,
    val page: Int,
    val isPdfOverlay: Boolean = false
) : Comparable<PageKey> {
    override fun compareTo(other: PageKey): Int {
        var c = fidx.compareTo(other.fidx)
        if (c != 0) return c
        c = boardId.compareTo(other.boardId)
        if (c != 0) return c
        return page.compareTo(other.page)
    }
}

data class Shape(
    val kind: String,
    val depth: Int,
    val t: Long,
    val pts: List<Pair<Float, Float>> = emptyList(),
    val color: Int = 0xFF000000.toInt(),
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
    var nav: List<NavEvent> = emptyList(),
    val hasExplicitContentSwitching: Boolean = false
) {
    val pages: List<PageKey>
        get() = finalPages.entries.filter { it.value.isNotEmpty() }.map { it.key }.sorted()

    val durationMs: Long
        get() = max(events.maxOfOrNull { it.t } ?: 0L, nav.maxOfOrNull { it.t } ?: 0L)
}

object WhiteboardParser {
    const val NATIVE_W = 800
    const val NATIVE_H = 600
    const val COLOR_BLACK = 0xFF000000.toInt()

    private val CHANGE_RE = Regex(
        """<code><!\[CDATA\[([a-z]+)\]\]></code>\s*<name><!\[CDATA\[(\d+)\]\]></name>\s*<newValue>(.*?)</newValue>""",
        RegexOption.DOT_MATCHES_ALL
    )
    private val PAGE_RE = Regex("""<String><!\[CDATA\[set_WB_So_(\d+)\]\]>""")
    private val PT_RE = Regex("""<x><!\[CDATA\[([^\]]*)\]\]></x>\s*<y><!\[CDATA\[([^\]]*)\]\]></y>""")
    private val CURPAGE_RE = Regex("""<name><!\[CDATA\[currentPage\]\]></name>\s*<newValue><!\[CDATA\[(\d+)\]\]></newValue>""")
    private val CTID_RE = Regex("""<name><!\[CDATA\[ctID\]\]></name>\s*<newValue><!\[CDATA\[([^\]]*)\]\]></newValue>""")
    private val SO_EV_RE = Regex("""<soEventName><!\[CDATA\[([^\]]+)\]\]></soEventName>""")
    private val SO_NAME_RE = Regex("""<soName><!\[CDATA\[([^\]]+)\]\]></soName>""")
    private val WB_REG_PAGE_RE = Regex("""set_WB_So_(\d+)""")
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
    private val NUM_ENTITY_RE = Regex("""&#(\d+);""")
    private val HEX_ENTITY_RE = Regex("""&#[xX]([0-9A-Fa-f]+);""")

    fun sanitizeFileName(raw: String, fallback: String): String {
        val cleaned = raw.trim()
            .replace(Regex("""[/\\:*?"<>|]"""), "_")
            .replace(Regex("""\s+"""), " ")
            .trim('.')
            .trim()
            .take(80)
        return cleaned.ifEmpty { fallback }
    }

    private fun unescapeHtml(input: String): String {
        var s = input
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
        s = NUM_ENTITY_RE.replace(s) { m ->
            m.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: m.value
        }
        s = HEX_ENTITY_RE.replace(s) { m ->
            m.groupValues[1].toIntOrNull(16)?.toChar()?.toString() ?: m.value
        }
        return s
    }

    private fun num(text: String, tag: String, default: Float = 0f): Float {
        val m = Regex("""<$tag><!\[CDATA\[([^\]]*)\]\]></$tag>""").find(text)
        return m?.groupValues?.get(1)?.toFloatOrNull() ?: default
    }

    private fun rgb(r: Int, g: Int, b: Int): Int {
        return (0xFF shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)
    }

    private fun parseColor(dec: String?): Int {
        val c = dec?.toDoubleOrNull()?.toInt() ?: return COLOR_BLACK
        return rgb((c shr 16) and 255, (c shr 8) and 255, c and 255)
    }

    private fun parseHexColor(hex: String): Int {
        val v = hex.toIntOrNull(16) ?: return COLOR_BLACK
        return (0xFF shl 24) or (v and 0x00FFFFFF)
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
            else unescapeHtml(stripped).trimEnd()
        }
        val hex = COLOR_HEX_RE.find(raw)?.groupValues?.get(1)
        val col = if (hex != null) parseHexColor(hex) else COLOR_BLACK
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
        var hasContentSwitching = false

        fts.forEachIndexed { fidx, name ->
            val xml = zf.readTextOrNull(name) ?: return@forEachIndexed
            if ("set_WB_So" !in xml && "setPdfContentSo" !in xml) return@forEachIndexed

            // Pass 1: discover which ctIDs are PDF documents (have setPdfContentSo)
            val pdfCtIds = mutableSetOf<String>()
            val allPositiveCtIds = mutableSetOf<String>()
            var scanCt = ""
            forEachMessage(xml) { _, body ->
                if ("setContentSo" in body && "ctID" in body) {
                    val ct = CTID_RE.find(body)?.groupValues?.get(1).orEmpty()
                    scanCt = ct
                    val ctNum = ct.toIntOrNull()
                    if (ctNum != null && ctNum > 0) allPositiveCtIds.add(ct)
                }
                if ("setPdfContentSo" in body && scanCt.isNotEmpty()) {
                    val ctNum = scanCt.toIntOrNull()
                    if (ctNum != null && ctNum > 0) pdfCtIds.add(scanCt)
                }
            }
            val useContentIds = allPositiveCtIds.isNotEmpty()
            if (useContentIds) hasContentSwitching = true

            // Pass 2: parse all navigation and drawing events separated by (ctID / boardId)
            var activeCt = ""
            var activeBoard = "default"
            var activeIsPdf = false
            val lastPageForBoard = mutableMapOf<String, Int>()

            fun currentKey(page: Int): PageKey {
                return if (useContentIds && activeCt.isNotEmpty()) {
                    val bId = if (activeIsPdf) "pdf:$activeCt" else "wb:$activeCt"
                    PageKey(fidx, bId, page, isPdfOverlay = activeIsPdf)
                } else {
                    PageKey(fidx, activeBoard, page, isPdfOverlay = activeIsPdf)
                }
            }

            forEachMessage(xml) { t, body ->
                if ("setContentSo" in body && "ctID" in body) {
                    val ct = CTID_RE.find(body)?.groupValues?.get(1).orEmpty()
                    val ctNum = ct.toIntOrNull()
                    if (ctNum != null && ctNum > 0) {
                        activeCt = ct
                        activeIsPdf = ct in pdfCtIds
                        val bId = if (activeIsPdf) "pdf:$ct" else "wb:$ct"
                        activeBoard = bId
                        val pg = lastPageForBoard[bId] ?: 0
                        mergedNav.add(NavEvent(t, PageKey(fidx, bId, pg, isPdfOverlay = activeIsPdf)))
                    }
                    return@forEachMessage
                }

                if ("__registerSo__" in body) {
                    val ev = SO_EV_RE.find(body)?.groupValues?.get(1).orEmpty()
                    val nm = SO_NAME_RE.find(body)?.groupValues?.get(1).orEmpty()
                    if (ev == "setWBSo" && nm.isNotEmpty() && !useContentIds) {
                        activeBoard = nm
                    } else if (ev.startsWith("set_WB_So_")) {
                        val pg = WB_REG_PAGE_RE.find(ev)?.groupValues?.get(1)?.toIntOrNull()
                        if (pg != null) {
                            val pk = currentKey(pg)
                            lastPageForBoard[pk.boardId] = pg
                            mergedNav.add(NavEvent(t, pk))
                        }
                    }
                    return@forEachMessage
                }

                if ("setPdfContentSo" in body && "tPgNum-" in body) {
                    val pg = TPGNUM_RE.find(body)?.groupValues?.get(1)?.toIntOrNull()
                    if (pg != null) {
                        if (!useContentIds) activeIsPdf = true
                        val pk = currentKey(pg)
                        lastPageForBoard[pk.boardId] = pg
                        mergedNav.add(NavEvent(t, pk))
                    }
                    return@forEachMessage
                }

                if ("setWBSo" in body && "currentPage" in body) {
                    val pg = CURPAGE_RE.find(body)?.groupValues?.get(1)?.toIntOrNull()
                    if (pg != null) {
                        val pk = currentKey(pg)
                        lastPageForBoard[pk.boardId] = pg
                        mergedNav.add(NavEvent(t, pk))
                    }
                }

                if ("set_WB_So_" !in body) return@forEachMessage
                val pg = PAGE_RE.find(body)?.groupValues?.get(1)?.toIntOrNull() ?: return@forEachMessage
                val pk = currentKey(pg)
                lastPageForBoard[pk.boardId] = pg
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
            nav = mergedNav,
            hasExplicitContentSwitching = hasContentSwitching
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

    fun smooth(pts: List<Pair<Float, Float>>, steps: Int = 5): List<Pair<Float, Float>> {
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

    fun cleanNav(nav: List<NavEvent>, minShowMs: Long = 350L): List<NavEvent> {
        val sorted = nav.sortedBy { it.t }
        if (sorted.isEmpty()) return emptyList()
        val collapsed = mutableListOf<NavEvent>()
        for (ev in sorted) {
            if (collapsed.isEmpty() || collapsed.last().pageKey != ev.pageKey) {
                collapsed.add(ev)
            }
        }
        val out = mutableListOf<NavEvent>()
        for (i in collapsed.indices) {
            val nxt = if (i + 1 < collapsed.size) collapsed[i + 1].t else Long.MAX_VALUE
            if (nxt - collapsed[i].t >= minShowMs) out.add(collapsed[i])
        }
        return out.ifEmpty { listOf(collapsed.last()) }
    }
}
