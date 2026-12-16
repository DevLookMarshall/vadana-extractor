package ir.vadana.extractor.core

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.zip.ZipFile
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class VideoQuality(val label: String, val width: Int, val height: Int) {
    HD_720("720p (سریع)", 1280, 720),
    FHD_1080("1080p (پیشنهادی)", 1920, 1080),
    QHD_1440("1440p (کیفیت بالا)", 2560, 1440)
}

object VideoEngine {
    private const val DENOISE_AF = "highpass=f=85,afftdn=nr=12:nf=-25,dynaudnorm=f=200:g=6"

    private fun savePng(bmp: Bitmap, dest: File) {
        dest.parentFile?.mkdirs()
        FileOutputStream(dest).use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
    }

    private fun fitOn16x9(src: Bitmap, outW: Int, outH: Int): Bitmap {
        val out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)
        val aspect = src.width.toFloat() / max(1, src.height)
        val outAspect = outW.toFloat() / outH
        val fw: Int
        val fh: Int
        if (aspect >= outAspect) {
            fw = outW
            fh = max(1, (outW / aspect).roundToInt())
        } else {
            fh = outH
            fw = max(1, (outH * aspect).roundToInt())
        }
        val left = (outW - fw) / 2
        val top = (outH - fh) / 2
        canvas.drawBitmap(src, null, Rect(left, top, left + fw, top + fh), Paint(Paint.FILTER_BITMAP_FLAG))
        return out
    }

    private fun cleanNav(nav: List<NavEvent>, minShowMs: Long = 500L): List<NavEvent> {
        val sorted = nav.distinct().sortedBy { it.t }
        if (sorted.isEmpty()) return emptyList()
        val out = mutableListOf<NavEvent>()
        for (i in sorted.indices) {
            val nxt = if (i + 1 < sorted.size) sorted[i + 1].t else Long.MAX_VALUE
            if (nxt - sorted[i].t >= minShowMs) out.add(sorted[i])
        }
        return out.ifEmpty { listOf(sorted.last()) }
    }

    private fun buildFrames(
        wb: Whiteboard,
        framesDir: File,
        outW: Int,
        outH: Int,
        maxFps: Float = 2f,
        backgrounds: Map<PageKey, Bitmap> = emptyMap(),
        onProgress: ((Int, Int) -> Unit)? = null
    ): List<Pair<Double, File>> {
        framesDir.mkdirs()
        val scale = (outH.toFloat() / WhiteboardEngine.NATIVE_H).coerceAtLeast(1.5f)
        val w = (WhiteboardEngine.NATIVE_W * scale).roundToInt()
        val h = (WhiteboardEngine.NATIVE_H * scale).roundToInt()
        val intervalMs = (1000.0 / maxFps).toLong()

        val pageBitmaps = mutableMapOf<PageKey, Bitmap>()
        val pageCanvases = mutableMapOf<PageKey, Canvas>()
        val pageShapes = mutableMapOf<PageKey, MutableMap<String, Shape>>()

        fun fresh(pk: PageKey): Bitmap {
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            c.drawColor(Color.WHITE)
            backgrounds[pk]?.let { bg ->
                c.drawBitmap(bg, null, Rect(0, 0, w, h), Paint(Paint.FILTER_BITMAP_FLAG))
            }
            return bmp
        }

        fun ensure(pk: PageKey) {
            if (pk !in pageBitmaps) {
                val bmp = fresh(pk)
                pageBitmaps[pk] = bmp
                pageCanvases[pk] = Canvas(bmp)
                pageShapes[pk] = mutableMapOf()
            }
        }

        fun repaint(pk: PageKey) {
            pageBitmaps[pk]?.recycle()
            val bmp = fresh(pk)
            val c = Canvas(bmp)
            pageBitmaps[pk] = bmp
            pageCanvases[pk] = c
            for (s in pageShapes[pk]!!.values.sortedBy { it.depth }) {
                WhiteboardEngine.drawShape(c, s, scale, w, h)
            }
        }

        val frames = mutableListOf<Pair<Double, File>>()
        var idx = 0

        fun emit(tMs: Long, pk: PageKey) {
            val path = File(framesDir, String.format(Locale.US, "f%06d.png", idx++))
            val fitted = fitOn16x9(pageBitmaps[pk]!!, outW, outH)
            savePng(fitted, path)
            fitted.recycle()
            frames.add((tMs / 1000.0) to path)
        }

        var lastEmit = -1_000_000_000L
        val nav = cleanNav(wb.nav)

        try {
            if (nav.isNotEmpty()) {
                val stream = mutableListOf<Triple<Long, Int, Any>>()
                nav.forEach { stream.add(Triple(it.t, 0, it.pageKey)) }
                wb.events.forEach { stream.add(Triple(it.t, 1, it)) }
                stream.sortWith(compareBy<Triple<Long, Int, Any>> { it.first }.thenBy { it.second })

                var displayed: PageKey? = null
                val total = max(1, stream.size)
                stream.forEachIndexed { i, (t, kind, payload) ->
                    if (kind == 0) {
                        val pk = payload as PageKey
                        ensure(pk)
                        if (pk != displayed) {
                            displayed = pk
                            emit(t, pk)
                            lastEmit = t
                        }
                    } else {
                        val ev = payload as WhiteboardEvent
                        ensure(ev.pageKey)
                        if (ev.shape == null) {
                            pageShapes[ev.pageKey]!!.remove(ev.sid)
                            repaint(ev.pageKey)
                        } else {
                            pageShapes[ev.pageKey]!![ev.sid] = ev.shape
                            WhiteboardEngine.drawShape(pageCanvases[ev.pageKey]!!, ev.shape, scale, w, h)
                        }
                        if (ev.pageKey == displayed && t - lastEmit >= intervalMs) {
                            emit(t, ev.pageKey)
                            lastEmit = t
                        }
                    }
                    if (i % 15 == 0) onProgress?.invoke(i, total)
                }
                if (displayed != null && (frames.isEmpty() || frames.last().first < wb.durationMs / 1000.0)) {
                    emit(wb.durationMs, displayed!!)
                }
            } else {
                var current: PageKey? = null
                val total = max(1, wb.events.size)
                wb.events.forEachIndexed { i, ev ->
                    ensure(ev.pageKey)
                    if (ev.shape == null) {
                        pageShapes[ev.pageKey]!!.remove(ev.sid)
                        repaint(ev.pageKey)
                    } else {
                        pageShapes[ev.pageKey]!![ev.sid] = ev.shape
                        WhiteboardEngine.drawShape(pageCanvases[ev.pageKey]!!, ev.shape, scale, w, h)
                    }
                    current = ev.pageKey
                    if (ev.t - lastEmit >= intervalMs) {
                        emit(ev.t, ev.pageKey)
                        lastEmit = ev.t
                    }
                    if (i % 15 == 0) onProgress?.invoke(i, total)
                }
                if (current != null && (frames.isEmpty() || frames.last().first < wb.durationMs / 1000.0)) {
                    emit(wb.durationMs, current!!)
                }
            }
        } finally {
            pageBitmaps.values.forEach { it.recycle() }
        }
        return frames
    }

    private fun concatFile(frames: List<Pair<Double, File>>, listFile: File, tailSeconds: Double = 3.0) {
        val sb = StringBuilder()
        for (i in frames.indices) {
            val (start, file) = frames[i]
            val end = if (i + 1 < frames.size) frames[i + 1].first else start + tailSeconds
            val dur = max(0.04, end - start)
            sb.append("file '").append(file.absolutePath.replace("'", "'\\''")).append("'\n")
            sb.append(String.format(Locale.US, "duration %.3f\n", dur))
        }
        sb.append("file '").append(frames.last().second.absolutePath.replace("'", "'\\''")).append("'\n")
        listFile.writeText(sb.toString(), Charsets.UTF_8)
    }

    fun makeFullVideo(
        zf: ZipFile,
        workDir: File,
        outFile: File,
        pdfPaths: List<File> = emptyList(),
        quality: VideoQuality = VideoQuality.HD_720,
        maxFps: Float = 1f,
        onProgress: ((String, Int) -> Unit)? = null
    ): File? {
        workDir.mkdirs()
        onProgress?.invoke("تحلیل ساختار و تایم‌لاین کلاس...", 26)
        val idxXml = zf.readTextOrNull("indexstream.xml") ?: return null
        val streams = TimelineAndAudio.parseStreams(idxXml)
        val shares = streams.filter { it.type == "screenshare" }
        val wb = WhiteboardEngine.loadFromPackage(zf)
        val pdfNav = WhiteboardEngine.loadPdfContent(zf)
        if (wb.pages.isEmpty() && shares.isEmpty() && !(pdfNav.isNotEmpty() && pdfPaths.isNotEmpty())) {
            return null
        }

        val masterS = maxOf(
            TimelineAndAudio.metaSeconds(zf, "mainstream.xml"),
            TimelineAndAudio.metaSeconds(zf, "ftcontent1.xml"),
            wb.durationMs / 1000.0
        )

        onProgress?.invoke("میکس صدای اصلی کلاس...", 28)
        val audioFile = TimelineAndAudio.buildMasterAudio(
            zf = zf,
            streams = streams,
            workDir = workDir,
            outFile = File(workDir, "master.m4a"),
            onProgress = onProgress
        )

        onProgress?.invoke("رندر فریم‌های وایت‌بورد...", 39)
        var wbFrames = emptyList<Pair<Double, File>>()
        if (wb.pages.isNotEmpty()) {
            if (pdfNav.isNotEmpty() && pdfPaths.isNotEmpty()) {
                val fidx = wb.pages.first().fidx
                val nav = pdfNav.map { (t, p) -> NavEvent(t, PageKey(fidx, p)) }.toMutableList()
                if (nav.isNotEmpty() && nav.first().t > 0) {
                    nav.add(0, NavEvent(0L, nav.first().pageKey))
                }
                wb.nav = nav
            }
            val viewKeys = (wb.pages + wb.nav.map { it.pageKey }).distinct().sorted()
            val backgrounds = WhiteboardEngine.pdfBackgrounds(pdfPaths, viewKeys, quality.width, quality.height)
            try {
                wbFrames = buildFrames(
                    wb = wb,
                    framesDir = File(workDir, "frames"),
                    outW = quality.width,
                    outH = quality.height,
                    maxFps = maxFps,
                    backgrounds = backgrounds
                ) { done, total ->
                    val pct = 25 + (35 * done / max(1, total))
                    onProgress?.invoke("رندر فریم‌های وایت‌بورد ($done/$total)...", pct)
                }
            } finally {
                backgrounds.values.forEach { it.recycle() }
            }
        }

        onProgress?.invoke("استخراج اشتراک صفحه (Screen Share)...", 62)
        val ssDir = File(workDir, "ss").apply { mkdirs() }
        val windows = mutableListOf<Pair<Double, Double>>()
        val ssFrames = mutableListOf<Pair<Double, File>>()

        shares.forEachIndexed { si, s ->
            val flvName = "${s.name}.flv"
            val flvFile = File(workDir, File(flvName).name)
            if (!zf.extractEntryTo(flvName, flvFile)) return@forEachIndexed
            val start = s.startMs / 1000.0
            val dur = TimelineAndAudio.metaSeconds(zf, "${s.name}.xml").let { if (it > 0) it else 60.0 }
            val pat = File(ssDir, "${si}_%05d.png").absolutePath
            val vf = "fps=1,scale=${quality.width}:${quality.height}:force_original_aspect_ratio=decrease," +
                "pad=${quality.width}:${quality.height}:(ow-iw)/2:(oh-ih)/2:color=black"
            FFmpegKit.executeWithArguments(
                arrayOf("-y", "-loglevel", "error", "-i", flvFile.absolutePath, "-vf", vf, pat)
            )
            var k = 0
            while (true) {
                val f = File(ssDir, String.format(Locale.US, "%d_%05d.png", si, k + 1))
                if (!f.exists()) break
                ssFrames.add((start + k) to f)
                k++
            }
            if (k > 0) windows.add(start to (start + dur))
        }

        fun inShare(t: Double) = windows.any { (a, b) -> t >= a && t < b }

        val frames = mutableListOf<Pair<Double, File>>()
        frames.addAll(wbFrames.filter { !inShare(it.first) })
        frames.addAll(ssFrames)

        val blankFile = File(workDir, "blank0.png")
        val blankBmp = Bitmap.createBitmap(quality.width, quality.height, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.WHITE)
        }
        savePng(blankBmp, blankFile)
        blankBmp.recycle()

        if (frames.isEmpty() || frames.minOf { it.first } > 0.3) {
            frames.add(0.0 to blankFile)
        }
        frames.sortBy { it.first }

        if (audioFile == null && shares.isEmpty() && (frames.last().first - frames.first().first) < 2.0) {
            return null
        }

        onProgress?.invoke("انکد ویدیوی نهایی (MP4)...", 76)
        val listFile = File(workDir, "frames.txt")
        concatFile(frames, listFile, tailSeconds = max(1.0, masterS - frames.last().first))

        val args = mutableListOf(
            "-y", "-loglevel", "error",
            "-f", "concat", "-safe", "0", "-i", listFile.absolutePath
        )
        if (audioFile != null) {
            args += listOf("-i", audioFile.absolutePath)
        }
        args += listOf(
            "-c:v", "libx264", "-preset", "ultrafast", "-tune", "stillimage", "-crf", "26",
            "-pix_fmt", "yuv420p",
            "-vf", "scale=trunc(iw/2)*2:trunc(ih/2)*2",
            "-r", "2",
            "-movflags", "+faststart",
            "-t", String.format(Locale.US, "%.3f", masterS)
        )
        if (audioFile != null) {
            args += listOf("-c:a", "copy")
        }
        args += outFile.absolutePath

        val totalMin = (masterS / 60.0).roundToInt().coerceAtLeast(1)
        var lastStatMs = 0L
        com.arthenica.ffmpegkit.FFmpegKitConfig.enableStatisticsCallback { stats ->
            val now = System.currentTimeMillis()
            if (now - lastStatMs >= 1000L && masterS > 0) {
                lastStatMs = now
                val curSec = stats.time / 1000.0
                val frac = (curSec / masterS).coerceIn(0.0, 1.0)
                val pct = (76 + (frac * 23).toInt()).coerceIn(76, 99)
                val curMin = (curSec / 60.0).roundToInt()
                onProgress?.invoke("انکد ویدیو ($curMin از $totalMin دقیقه)...", pct)
            }
        }
        val session = try {
            FFmpegKit.executeWithArguments(args.toTypedArray())
        } finally {
            com.arthenica.ffmpegkit.FFmpegKitConfig.enableStatisticsCallback(null)
        }
        if (!ReturnCode.isSuccess(session.returnCode)) {
            throw RuntimeException("خطا در ساخت ویدیو (FFmpeg): ${session.failStackTrace ?: session.output}")
        }
        onProgress?.invoke("تکمیل شد!", 100)
        return outFile
    }
}
