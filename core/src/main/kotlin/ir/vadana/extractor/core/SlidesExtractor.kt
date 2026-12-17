package ir.vadana.extractor.core

import java.io.File
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.zip.ZipFile

data class SharedFileItem(
    val sourceBase: String,
    val filename: String
)

object SlidesExtractor {
    private val DOWNLOAD_RE = Regex("""<downloadUrl><!\[CDATA\[([^\]]+)\]\]></downloadUrl>""")
    private val UNSAFE_CHARS_RE = Regex("""[:*?"<>|]""")

    fun findSharedFiles(mainstreamXml: String): List<SharedFileItem> {
        val seen = mutableSetOf<String>()
        val out = mutableListOf<SharedFileItem>()
        for (m in DOWNLOAD_RE.findAll(mainstreamXml)) {
            val rel = m.groupValues[1]
            val query = try {
                URI("https://dummy$rel").rawQuery
            } catch (_: Exception) {
                rel.substringAfter('?', "")
            }
            val q = RecordingParser.parseQuery(query)
            val base = q["download-url"].orEmpty()
            val rawName = q["name"] ?: "file.pdf"
            val name = try { URLDecoder.decode(rawName, "UTF-8") } catch (_: Exception) { rawName }
            if (base.startsWith("/") && seen.add(name)) {
                out.add(SharedFileItem(base, name))
            }
        }
        return out
    }

    fun safeName(name: String): String {
        val leaf = name.replace("\\", "/").substringAfterLast('/')
        val cleaned = UNSAFE_CHARS_RE.replace(leaf, "_").trim().trimStart('.')
        return cleaned.ifEmpty { "file" }
    }

    fun downloadSlides(
        client: ConnectClient,
        zf: ZipFile,
        outDir: File,
        exts: Set<String>? = null,
        onProgress: ((Int, Int) -> Unit)? = null
    ): List<File> {
        val xml = zf.readTextOrNull("mainstream.xml") ?: run {
            val hasFlv = zf.entries().asSequence().any { it.name.endsWith(".flv", true) }
            if (hasFlv) return emptyList()
            throw RuntimeException("فایل mainstream.xml در پکیج یافت نشد.")
        }
        val items = findSharedFiles(xml)
        if (items.isEmpty()) return emptyList()

        outDir.mkdirs()
        val saved = mutableListOf<File>()
        val total = items.size
        items.forEachIndexed { idx, item ->
            val ext = "." + item.filename.substringAfterLast('.', "").lowercase()
            if (exts != null && ext !in exts) {
                onProgress?.invoke(idx + 1, total)
                return@forEachIndexed
            }
            val encodedName = URLEncoder.encode(item.filename, "UTF-8").replace("+", "%20")
            val dest = File(outDir, safeName(item.filename))
            val ok = client.downloadToFile("${item.sourceBase}$encodedName?download=true", dest)
            if (ok) {
                saved.add(dest)
            } else {
                dest.delete()
            }
            onProgress?.invoke(idx + 1, total)
        }
        return saved
    }
}
