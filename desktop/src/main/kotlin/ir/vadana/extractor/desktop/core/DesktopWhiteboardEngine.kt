package ir.vadana.extractor.desktop.core

import ir.vadana.extractor.core.PageKey
import ir.vadana.extractor.core.Shape
import ir.vadana.extractor.core.Whiteboard
import ir.vadana.extractor.core.WhiteboardParser
import org.apache.pdfbox.Loader
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.geom.Ellipse2D
import java.awt.geom.Path2D
import java.awt.image.BufferedImage
import java.io.File
import java.util.zip.ZipFile
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class DesktopPageBackground(
    val image: BufferedImage,
    val nativeW: Float,
    val nativeH: Float
)

object DesktopWhiteboardEngine {
    const val NATIVE_W = WhiteboardParser.NATIVE_W
    const val NATIVE_H = WhiteboardParser.NATIVE_H

    fun loadFromPackage(zf: ZipFile): Whiteboard = WhiteboardParser.loadFromPackage(zf)

    fun configureGraphics(g: Graphics2D) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)
    }

    fun drawShape(g: Graphics2D, s: Shape, scaleX: Float, scaleY: Float, w: Int, h: Int) {
        val avgScale = (scaleX + scaleY) * 0.5f
        val awtColor = Color(s.color, true)
        g.color = awtColor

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
            if (pts.size == 1) {
                val r = max(1f, strokeW / 2f)
                g.fill(Ellipse2D.Float(pts[0].first - r, pts[0].second - r, r * 2f, r * 2f))
            } else {
                val smoothed = WhiteboardParser.smooth(pts)
                val path = Path2D.Float()
                path.moveTo(smoothed[0].first, smoothed[0].second)
                for (i in 1 until smoothed.size) {
                    path.lineTo(smoothed[i].first, smoothed[i].second)
                }
                g.stroke = BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
                g.draw(path)
            }
        } else if (s.kind == "text") {
            if (!s.x.isFinite() || !s.y.isFinite()) return
            val x0 = (s.x * scaleX).coerceIn(0f, w.toFloat())
            var y = (s.y * scaleY).coerceIn(0f, h.toFloat())
            val textSizePx = max(8f, s.size * avgScale * 1.05f)
            g.font = Font(Font.MONOSPACED, Font.PLAIN, textSizePx.roundToInt())
            val lh = s.size * scaleY * 1.3f
            for (ln in s.lines) {
                g.drawString(ln, x0, y + textSizePx)
                y += lh
            }
        }
    }

    fun pdfBackgrounds(
        pdfPaths: List<File>,
        pageKeys: List<PageKey>,
        hasExplicitSwitching: Boolean,
        targetW: Int = 1600,
        targetH: Int = 1200
    ): Map<PageKey, DesktopPageBackground> {
        if (pdfPaths.isEmpty() || pageKeys.isEmpty()) return emptyMap()
        val eligibleKeys = if (hasExplicitSwitching) {
            pageKeys.filter { it.isPdfOverlay }
        } else {
            pageKeys
        }
        if (eligibleKeys.isEmpty()) return emptyMap()

        for (p in pdfPaths) {
            try {
                Loader.loadPDF(p).use { doc ->
                    val n = doc.numberOfPages
                    if (n <= 0) return@use
                    val renderer = PDFRenderer(doc)

                    fun renderIndex(pageIndex: Int): DesktopPageBackground? {
                        if (pageIndex < 0 || pageIndex >= n) return null
                        val box = doc.getPage(pageIndex).cropBox
                        val nativeW = box.width.coerceAtLeast(1f)
                        val nativeH = box.height.coerceAtLeast(1f)
                        val scale = min(targetW.toFloat() / nativeW, targetH.toFloat() / nativeH)
                        val rendered = renderer.renderImage(pageIndex, scale, ImageType.RGB)
                        return DesktopPageBackground(
                            image = rendered,
                            nativeW = nativeW,
                            nativeH = nativeH
                        )
                    }

                    val map = mutableMapOf<PageKey, DesktopPageBackground>()
                    val zeroMatches = eligibleKeys.filter { it.page in 0 until n }
                    if (zeroMatches.isNotEmpty()) {
                        for (k in zeroMatches) {
                            renderIndex(k.page)?.let { map[k] = it }
                        }
                        if (map.isNotEmpty()) return map
                    }
                    val oneMatches = eligibleKeys.filter { (it.page - 1) in 0 until n }
                    if (oneMatches.isNotEmpty()) {
                        for (k in oneMatches) {
                            renderIndex(k.page - 1)?.let { map[k] = it }
                        }
                        if (map.isNotEmpty()) return map
                    }
                    if (n == eligibleKeys.size) {
                        eligibleKeys.forEachIndexed { i, k ->
                            renderIndex(i)?.let { map[k] = it }
                        }
                        if (map.isNotEmpty()) return map
                    }
                }
            } catch (_: Exception) {
                continue
            }
        }
        return emptyMap()
    }

    fun renderPage(
        shapes: Collection<Shape>,
        scale: Float = 2f,
        label: String? = null,
        bg: DesktopPageBackground? = null
    ): BufferedImage {
        val w: Int
        val h: Int
        val scaleX: Float
        val scaleY: Float
        if (bg != null) {
            w = bg.image.width
            h = bg.image.height
            scaleX = w.toFloat() / bg.nativeW
            scaleY = h.toFloat() / bg.nativeH
        } else {
            w = (NATIVE_W * scale).roundToInt()
            h = (NATIVE_H * scale).roundToInt()
            scaleX = scale
            scaleY = scale
        }
        val img = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        try {
            configureGraphics(g)
            g.color = Color.WHITE
            g.fillRect(0, 0, w, h)
            if (bg != null) {
                g.drawImage(bg.image, 0, 0, w, h, null)
            }
            for (s in shapes.sortedBy { it.depth }) {
                drawShape(g, s, scaleX, scaleY, w, h)
            }
            if (label != null) {
                g.color = Color(180, 180, 180)
                g.font = Font(Font.SANS_SERIF, Font.PLAIN, 20)
                g.drawString(label, 12f, 28f)
            }
        } finally {
            g.dispose()
        }
        return img
    }

    fun makePdf(zf: ZipFile, outPdf: File, pdfPaths: List<File> = emptyList(), scale: Float = 2f): File? {
        val wb = loadFromPackage(zf)
        val allPages = (wb.pages + wb.nav.map { it.pageKey }).distinct().sorted()
        if (allPages.isEmpty()) return null
        val bgs = pdfBackgrounds(pdfPaths, allPages, wb.hasExplicitContentSwitching)
        PDDocument().use { doc ->
            var pageNo = 1
            for (pk in allPages) {
                val shapes = wb.finalPages[pk]?.values ?: emptyList()
                val bg = bgs[pk]
                if (shapes.isEmpty() && bg == null) continue
                val img = renderPage(shapes, scale = scale, label = "page ${pageNo++}", bg = bg)
                val pdPage = PDPage(PDRectangle(img.width.toFloat(), img.height.toFloat()))
                doc.addPage(pdPage)
                val pdImg = JPEGFactory.createFromImage(doc, img, 0.90f)
                PDPageContentStream(doc, pdPage).use { cs ->
                    cs.drawImage(pdImg, 0f, 0f, img.width.toFloat(), img.height.toFloat())
                }
            }
            outPdf.parentFile?.mkdirs()
            doc.save(outPdf)
        }
        return outPdf
    }
}
