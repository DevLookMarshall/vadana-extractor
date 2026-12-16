package ir.vadana.extractor.core

import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFprobeKit
import com.arthenica.ffmpegkit.ReturnCode
import java.io.File
import java.util.zip.ZipFile

data class StreamSegment(
    val startMs: Long,
    val name: String,
    val publisherId: String,
    val type: String
)

object TimelineAndAudio {
    private val STREAM_RE = Regex(
        """<startTime><!\[CDATA\[(\d+)\]\]></startTime>\s*""" +
            """<streamId><!\[CDATA\[[^\]]*\]\]></streamId>\s*""" +
            """<streamName><!\[CDATA\[/([^\]]+)\]\]></streamName>\s*""" +
            """<streamPublisherID><!\[CDATA\[([^\]]*)\]\]></streamPublisherID>\s*""" +
            """<streamType><!\[CDATA\[([^\]]+)\]\]></streamType>""",
        RegexOption.DOT_MATCHES_ALL
    )
    private val NUM_RE = Regex("""\d+""")
    private val META_DUR_RE = Regex("""onMetaData.*?<Number><!\[CDATA\[([\d.]+)\]\]>""", RegexOption.DOT_MATCHES_ALL)

    fun parseStreams(indexstreamXml: String): List<StreamSegment> {
        val seen = mutableSetOf<String>()
        val out = mutableListOf<StreamSegment>()
        for (m in STREAM_RE.findAll(indexstreamXml)) {
            val name = m.groupValues[2]
            if (!seen.add(name)) continue
            out.add(
                StreamSegment(
                    startMs = m.groupValues[1].toLongOrNull() ?: 0L,
                    name = name,
                    publisherId = m.groupValues[3],
                    type = m.groupValues[4]
                )
            )
        }
        return out
    }

    fun mainAudioSegments(zf: ZipFile, minBytes: Long = 100_000L): List<String> {
        return zf.entries().asSequence()
            .filter {
                val lower = it.name.lowercase()
                lower.startsWith("cameravoip") && lower.endsWith(".flv") && it.size >= minBytes
            }
            .map { it.name }
            .sortedWith(compareBy { segKey(it) })
            .toList()
    }

    private fun segKey(name: String): String {
        return NUM_RE.findAll(name).joinToString("_") { it.value.padStart(10, '0') }
    }

    fun xmlTotalSeconds(zf: ZipFile, flvNames: List<String>): Double {
        var total = 0.0
        for (n in flvNames) {
            val xmlName = n.substringBeforeLast('.') + ".xml"
            val d = zf.readTextOrNull(xmlName) ?: continue
            val v = META_DUR_RE.find(d)?.groupValues?.get(1)?.toDoubleOrNull()
            if (v != null) total += v
        }
        return total
    }

    fun metaSeconds(zf: ZipFile, xmlName: String): Double {
        val d = zf.readTextOrNull(xmlName) ?: return 0.0
        return META_DUR_RE.find(d)?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
    }

    fun extractAudio(
        zf: ZipFile,
        workDir: File,
        outFile: File,
        format: String = "m4a",
        onProgress: ((Float) -> Unit)? = null
    ): File? {
        val segs = mainAudioSegments(zf)
        if (segs.isEmpty()) return null
        workDir.mkdirs()
        val local = mutableListOf<File>()
        for (s in segs) {
            val p = File(workDir, File(s).name)
            if (zf.extractEntryTo(s, p)) {
                local.add(p)
            }
        }
        if (local.isEmpty()) return null

        val totalSec = xmlTotalSeconds(zf, segs)
        val args = mutableListOf("-y", "-loglevel", "error")
        for (p in local) {
            args += listOf("-i", p.absolutePath)
        }
        val codecArgs = if (format.equals("mp3", true)) {
            listOf("-c:a", "libmp3lame", "-b:a", "128k")
        } else {
            listOf("-c:a", "aac", "-b:a", "96k")
        }

        if (local.size == 1) {
            args += "-vn"
            args += codecArgs
            args += outFile.absolutePath
        } else {
            val streams = local.indices.joinToString("") { "[$it:a]" }
            args += listOf("-filter_complex", "${streams}concat=n=${local.size}:v=0:a=1[a]", "-map", "[a]")
            args += codecArgs
            args += outFile.absolutePath
        }

        val session = FFmpegKit.executeWithArguments(args.toTypedArray())
        if (!ReturnCode.isSuccess(session.returnCode)) {
            throw RuntimeException("خطا در استخراج صدا (FFmpeg): ${session.failStackTrace ?: session.output}")
        }
        onProgress?.invoke(1f)
        return outFile
    }

    fun buildMasterAudio(
        zf: ZipFile,
        streams: List<StreamSegment>,
        workDir: File,
        outFile: File,
        minBytes: Long = 50_000L
    ): File? {
        workDir.mkdirs()
        val auds = mutableListOf<Pair<File, Long>>()
        for (s in streams) {
            if (s.type != "cameraVoip") continue
            val flvName = "${s.name}.flv"
            val entry = zf.getEntry(flvName) ?: continue
            if (entry.size < minBytes) continue
            val dest = File(workDir, File(flvName).name)
            if (zf.extractEntryTo(flvName, dest)) {
                auds.add(dest to s.startMs)
            }
        }
        if (auds.isEmpty()) return null

        val args = mutableListOf("-y", "-loglevel", "error")
        for ((p, _) in auds) {
            args += listOf("-i", p.absolutePath)
        }
        val parts = mutableListOf<String>()
        val labels = mutableListOf<String>()
        auds.forEachIndexed { i, (_, delay) ->
            parts.add("[$i:a]aresample=44100,adelay=$delay|$delay[a$i]")
            labels.add("[a$i]")
        }
        parts.add("${labels.joinToString("")}amix=inputs=${auds.size}:dropout_transition=0:normalize=0[a]")
        args += listOf(
            "-filter_complex", parts.joinToString(";"),
            "-map", "[a]",
            "-c:a", "aac", "-b:a", "96k",
            outFile.absolutePath
        )

        val session = FFmpegKit.executeWithArguments(args.toTypedArray())
        if (!ReturnCode.isSuccess(session.returnCode)) {
            throw RuntimeException("خطا در میکس صدای اصلی (FFmpeg): ${session.failStackTrace ?: session.output}")
        }
        return outFile
    }

    fun durationSeconds(file: File): Double {
        return try {
            val info = FFprobeKit.getMediaInformation(file.absolutePath).mediaInformation
            info?.duration?.toDoubleOrNull() ?: 0.0
        } catch (_: Exception) {
            0.0
        }
    }
}
