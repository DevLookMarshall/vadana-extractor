package ir.vadana.extractor.desktop.core

import ir.vadana.extractor.core.NavEvent
import ir.vadana.extractor.core.PageKey
import ir.vadana.extractor.core.Shape
import ir.vadana.extractor.core.TimelineCore
import ir.vadana.extractor.core.VideoQuality
import ir.vadana.extractor.core.Whiteboard
import ir.vadana.extractor.core.WhiteboardEvent
import ir.vadana.extractor.core.WhiteboardParser
import ir.vadana.extractor.core.extractEntryTo
import ir.vadana.extractor.core.readTextOrNull
import java.awt.Color
import java.awt.Graphics2D
import java.awt.image.BufferedImage
import java.io.File
import java.util.Locale
import java.util.zip.ZipFile
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import kotlin.math.max
import kotlin.math.roundToInt

object DesktopVideoEngine {
    private fun saveFrameJpeg(img: BufferedImage, dest: File, quality: Float = 0.85f) {
        dest.parentFile?.mkdirs()
        val writers = ImageIO.getImageWritersByFormatName("jpg")
        val writer = writers.next()
        try {
            ImageIO.createImageOutputStream(dest).use { ios ->
                writer.output = ios
                val param = writer.defaultWriteParam
                if (param.canWriteCompressed()) {
                    param.compressionMode = ImageWriteParam.MODE_EXPLICIT
                    param.compressionQuality = quality
                }
                writer.write(null, IIOImage(img, null, null), param)
            }
        } finally {
            writer.dispose()
        }
    }

    private fun fitOn16x9(src: BufferedImage, outW: Int, outH: Int): BufferedImage {
        val out = BufferedImage(outW, outH, BufferedImage.TYPE_INT_RGB)
        val g = out.createGraphics()
        try {
            DesktopWhiteboardEngine.configureGraphics(g)
            g.color = Color.WHITE
            g.fillRect(0, 0, outW, outH)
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
            g.drawImage(src, left, top, fw, fh, null)
        } finally {
            g.dispose()
        }
        return out
    }

    private data class PageCanvasState(
        var image: BufferedImage,
        var graphics: Graphics2D,
        val w: Int,
        val h: Int,
        val scaleX: Float,
        val scaleY: Float,
        val shapes: MutableMap<String, Shape> = mutableMapOf(),
        var dirty: Boolean = false
    )

    private fun buildFrames(
        wb: Whiteboard,
        framesDir: File,
        outW: Int,
        outH: Int,
        maxFps: Float = 1f,
        backgrounds: Map<PageKey, DesktopPageBackground> = emptyMap(),
        onProgress: ((Int, Int) -> Unit)? = null
    ): List<Pair<Double, File>> {
        framesDir.mkdirs()
        val wbScale = (outH.toFloat() / WhiteboardParser.NATIVE_H).coerceAtLeast(1.2f)
        val wbW = (WhiteboardParser.NATIVE_W * wbScale).roundToInt()
        val wbH = (WhiteboardParser.NATIVE_H * wbScale).roundToInt()
        val intervalMs = (1000.0 / maxFps).toLong()

        val states = mutableMapOf<PageKey, PageCanvasState>()

        fun createFreshState(pk: PageKey): PageCanvasState {
            val bg = backgrounds[pk]
            return if (bg != null) {
                val img = BufferedImage(bg.image.width, bg.image.height, BufferedImage.TYPE_INT_RGB)
                val g = img.createGraphics()
                DesktopWhiteboardEngine.configureGraphics(g)
                g.color = Color.WHITE
                g.fillRect(0, 0, img.width, img.height)
                g.drawImage(bg.image, 0, 0, img.width, img.height, null)
                PageCanvasState(
                    image = img,
                    graphics = g,
                    w = img.width,
                    h = img.height,
                    scaleX = img.width.toFloat() / bg.nativeW,
                    scaleY = img.height.toFloat() / bg.nativeH
                )
            } else {
                val img = BufferedImage(wbW, wbH, BufferedImage.TYPE_INT_RGB)
                val g = img.createGraphics()
                DesktopWhiteboardEngine.configureGraphics(g)
                g.color = Color.WHITE
                g.fillRect(0, 0, wbW, wbH)
                PageCanvasState(
                    image = img,
                    graphics = g,
                    w = wbW,
                    h = wbH,
                    scaleX = wbScale,
                    scaleY = wbScale
                )
            }
        }

        fun ensure(pk: PageKey): PageCanvasState = states.getOrPut(pk) { createFreshState(pk) }

        fun repaint(pk: PageKey): PageCanvasState {
            val old = states[pk] ?: return ensure(pk)
            val savedShapes = old.shapes
            old.graphics.dispose()
            val fresh = createFreshState(pk)
            fresh.shapes.putAll(savedShapes)
            for (s in fresh.shapes.values.sortedBy { it.depth }) {
                DesktopWhiteboardEngine.drawShape(fresh.graphics, s, fresh.scaleX, fresh.scaleY, fresh.w, fresh.h)
            }
            fresh.dirty = false
            states[pk] = fresh
            return fresh
        }

        fun applyEvent(ev: WhiteboardEvent) {
            val st = ensure(ev.pageKey)
            val shape = ev.shape
            if (shape == null) {
                if (st.shapes.remove(ev.sid) != null) {
                    st.dirty = true
                }
            } else {
                val existed = st.shapes.containsKey(ev.sid)
                st.shapes[ev.sid] = shape
                if (existed) {
                    st.dirty = true
                } else if (!st.dirty) {
                    DesktopWhiteboardEngine.drawShape(st.graphics, shape, st.scaleX, st.scaleY, st.w, st.h)
                }
            }
        }

        val frames = mutableListOf<Pair<Double, File>>()
        var idx = 0

        fun emit(tMs: Long, pk: PageKey) {
            var st = ensure(pk)
            if (st.dirty) {
                st = repaint(pk)
            }
            val path = File(framesDir, String.format(Locale.US, "f%06d.jpg", idx++))
            val fitted = fitOn16x9(st.image, outW, outH)
            saveFrameJpeg(fitted, path)
            frames.add((tMs / 1000.0) to path)
        }

        var lastEmit = -1_000_000_000L
        var pendingPage: PageKey? = null
        var pendingTime = 0L
        val nav = WhiteboardParser.cleanNav(wb.nav)

        fun flushPending() {
            val pp = pendingPage ?: return
            emit(pendingTime, pp)
            lastEmit = pendingTime
            pendingPage = null
        }

        try {
            if (nav.isNotEmpty()) {
                val stream = mutableListOf<Triple<Long, Int, Any>>()
                nav.forEach { stream.add(Triple(it.t, 0, it.pageKey)) }
                wb.events.forEach { stream.add(Triple(it.t, 1, it)) }
                stream.sortWith(compareBy<Triple<Long, Int, Any>> { it.first }.thenBy { it.second })

                var displayed: PageKey? = null
                val total = max(1, stream.size)
                stream.forEachIndexed { i, (t, kind, payload) ->
                    if (pendingPage != null && t - pendingTime >= intervalMs) {
                        flushPending()
                    }
                    if (kind == 0) {
                        val pk = payload as PageKey
                        ensure(pk)
                        if (pk != displayed) {
                            flushPending()
                            displayed = pk
                            emit(t, pk)
                            lastEmit = t
                        }
                    } else {
                        val ev = payload as WhiteboardEvent
                        applyEvent(ev)
                        if (ev.pageKey == displayed) {
                            if (t - lastEmit >= intervalMs) {
                                pendingPage = null
                                emit(t, ev.pageKey)
                                lastEmit = t
                            } else {
                                pendingPage = ev.pageKey
                                pendingTime = t
                            }
                        }
                    }
                    if (i % 15 == 0) onProgress?.invoke(i, total)
                }
                flushPending()
                if (displayed != null && (frames.isEmpty() || frames.last().first < wb.durationMs / 1000.0)) {
                    emit(wb.durationMs, displayed!!)
                }
            } else {
                var current: PageKey? = null
                val total = max(1, wb.events.size)
                wb.events.forEachIndexed { i, ev ->
                    if (pendingPage != null && (ev.pageKey != pendingPage || ev.t - pendingTime >= intervalMs)) {
                        flushPending()
                    }
                    applyEvent(ev)
                    current = ev.pageKey
                    if (ev.t - lastEmit >= intervalMs) {
                        pendingPage = null
                        emit(ev.t, ev.pageKey)
                        lastEmit = ev.t
                    } else {
                        pendingPage = ev.pageKey
                        pendingTime = ev.t
                    }
                    if (i % 15 == 0) onProgress?.invoke(i, total)
                }
                flushPending()
                if (current != null && (frames.isEmpty() || frames.last().first < wb.durationMs / 1000.0)) {
                    emit(wb.durationMs, current!!)
                }
            }
        } finally {
            states.values.forEach { it.graphics.dispose() }
        }
        return frames
    }

    private fun concatFile(frames: List<Pair<Double, File>>, listFile: File, tailSeconds: Double = 3.0) {
        fun safePath(f: File): String = f.absolutePath.replace('\\', '/').replace("'", "'\\''")
        val sb = StringBuilder()
        for (i in frames.indices) {
            val (start, file) = frames[i]
            val end = if (i + 1 < frames.size) frames[i + 1].first else start + tailSeconds
            val dur = max(0.04, end - start)
            sb.append("file '").append(safePath(file)).append("'\n")
            sb.append(String.format(Locale.US, "duration %.3f\n", dur))
        }
        sb.append("file '").append(safePath(frames.last().second)).append("'\n")
        listFile.writeText(sb.toString(), Charsets.UTF_8)
    }

    fun makeFullVideo(
        zf: ZipFile,
        workDir: File,
        outFile: File,
        pdfPaths: List<File> = emptyList(),
        quality: VideoQuality = VideoQuality.FHD_1080,
        maxFps: Float = 2f,
        onProgress: ((String, Int) -> Unit)? = null
    ): File? {
        workDir.mkdirs()
        onProgress?.invoke("تحلیل ساختار و تایم‌لاین کلاس...", 26)
        val idxXml = zf.readTextOrNull("indexstream.xml") ?: return null
        val streams = TimelineCore.parseStreams(idxXml)
        val shares = streams.filter { it.type == "screenshare" }
        val wb = WhiteboardParser.loadFromPackage(zf)
        val pdfNav = WhiteboardParser.loadPdfContent(zf)
        if (wb.pages.isEmpty() && wb.nav.isEmpty() && shares.isEmpty() && !(pdfNav.isNotEmpty() && pdfPaths.isNotEmpty())) {
            return null
        }

        val masterS = maxOf(
            TimelineCore.metaSeconds(zf, "mainstream.xml"),
            TimelineCore.metaSeconds(zf, "ftcontent1.xml"),
            wb.durationMs / 1000.0
        )

        onProgress?.invoke("میکس صدای اصلی کلاس...", 28)
        val audioFile = TimelineCore.buildMasterAudio(
            ffmpeg = DesktopFfmpegRunner,
            zf = zf,
            streams = streams,
            workDir = workDir,
            outFile = File(workDir, "master.m4a"),
            onProgress = onProgress
        )

        onProgress?.invoke("رندر فریم‌های وایت‌بورد و جزوه...", 39)
        var wbFrames = emptyList<Pair<Double, File>>()
        if (wb.pages.isNotEmpty() || wb.nav.isNotEmpty()) {
            if (!wb.hasExplicitContentSwitching && pdfNav.isNotEmpty() && pdfPaths.isNotEmpty()) {
                val fidx = wb.pages.firstOrNull()?.fidx ?: 0
                val bId = wb.pages.firstOrNull()?.boardId ?: "default"
                val nav = pdfNav.map { (t, p) -> NavEvent(t, PageKey(fidx, bId, p, isPdfOverlay = true)) }.toMutableList()
                if (nav.isNotEmpty() && nav.first().t > 0) {
                    nav.add(0, NavEvent(0L, nav.first().pageKey))
                }
                wb.nav = nav
            }
            val viewKeys = (wb.pages + wb.nav.map { it.pageKey }).distinct().sorted()
            val backgrounds = DesktopWhiteboardEngine.pdfBackgrounds(
                pdfPaths = pdfPaths,
                pageKeys = viewKeys,
                hasExplicitSwitching = wb.hasExplicitContentSwitching,
                targetW = quality.width,
                targetH = quality.height
            )
            wbFrames = buildFrames(
                wb = wb,
                framesDir = File(workDir, "frames"),
                outW = quality.width,
                outH = quality.height,
                maxFps = maxFps,
                backgrounds = backgrounds
            ) { done, total ->
                val pct = 39 + (23 * done / max(1, total))
                onProgress?.invoke("رندر فریم‌ها ($done/$total)...", pct)
            }
        }

        onProgress?.invoke("استخراج اشتراک صفحه (Screen Share)...", 63)
        val ssDir = File(workDir, "ss").apply { mkdirs() }
        val windows = mutableListOf<Pair<Double, Double>>()
        val ssFrames = mutableListOf<Pair<Double, File>>()
        val shareFps = 2

        shares.forEachIndexed { si, s ->
            val flvName = "${s.name}.flv"
            val flvFile = File(workDir, File(flvName).name)
            if (!zf.extractEntryTo(flvName, flvFile)) return@forEachIndexed
            val start = s.startMs / 1000.0
            val dur = TimelineCore.metaSeconds(zf, "${s.name}.xml").let { if (it > 0) it else 60.0 }
            val pat = File(ssDir, "${si}_%05d.jpg").absolutePath
            val vf = "fps=$shareFps,scale=${quality.width}:${quality.height}:force_original_aspect_ratio=decrease," +
                "pad=${quality.width}:${quality.height}:(ow-iw)/2:(oh-ih)/2:color=black"
            DesktopFfmpegRunner.run(
                listOf("-y", "-loglevel", "error", "-i", flvFile.absolutePath, "-vf", vf, pat)
            )
            var k = 0
            while (true) {
                val f = File(ssDir, String.format(Locale.US, "%d_%05d.jpg", si, k + 1))
                if (!f.exists()) break
                ssFrames.add((start + k / shareFps.toDouble()) to f)
                k++
            }
            if (k > 0) windows.add(start to (start + dur))
        }

        fun inShare(t: Double) = windows.any { (a, b) -> t >= a && t < b }

        val frames = mutableListOf<Pair<Double, File>>()
        frames.addAll(wbFrames.filter { !inShare(it.first) })
        frames.addAll(ssFrames)

        val blankFile = File(workDir, "blank0.jpg")
        val blankImg = BufferedImage(quality.width, quality.height, BufferedImage.TYPE_INT_RGB).apply {
            createGraphics().also { g ->
                g.color = Color.WHITE
                g.fillRect(0, 0, width, height)
                g.dispose()
            }
        }
        saveFrameJpeg(blankImg, blankFile)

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
            "-c:v", "libx264", "-preset", "veryfast", "-tune", "stillimage", "-crf", "22",
            "-g", "6", "-keyint_min", "2",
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
        val res = DesktopFfmpegRunner.run(args) { timeMs ->
            val now = System.currentTimeMillis()
            if (now - lastStatMs >= 800L && masterS > 0) {
                lastStatMs = now
                val curSec = timeMs / 1000.0
                val frac = (curSec / masterS).coerceIn(0.0, 1.0)
                val pct = (76 + (frac * 23).toInt()).coerceIn(76, 99)
                val curMin = (curSec / 60.0).roundToInt()
                onProgress?.invoke("انکد ویدیو ($curMin از $totalMin دقیقه)...", pct)
            }
        }
        if (!res.success) {
            throw RuntimeException("خطا در ساخت ویدیو (FFmpeg): ${res.output}")
        }
        onProgress?.invoke("تکمیل شد!", 100)
        return outFile
    }
}
