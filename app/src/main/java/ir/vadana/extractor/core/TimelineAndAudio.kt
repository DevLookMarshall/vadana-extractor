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

    private const val SAMPLE_RATE = 22050

    private data class DecodedSegment(
        val file: File,
        val startByte: Long,
        val endByte: Long
    )

    fun buildMasterAudio(
        zf: ZipFile,
        streams: List<StreamSegment>,
        workDir: File,
        outFile: File,
        minBytes: Long = 50_000L,
        onProgress: ((String, Int) -> Unit)? = null
    ): File? {
        workDir.mkdirs()
        val rawFlvs = mutableListOf<Pair<File, Long>>()
        for (s in streams) {
            if (s.type != "cameraVoip") continue
            val flvName = "${s.name}.flv"
            val entry = zf.getEntry(flvName) ?: continue
            if (entry.size < minBytes) continue
            val dest = File(workDir, File(flvName).name)
            if (zf.extractEntryTo(flvName, dest)) {
                rawFlvs.add(dest to s.startMs.coerceAtLeast(0L))
            }
        }
        if (rawFlvs.isEmpty()) return null

        // Fast path: single segment starting at t=0 -> direct mono AAC transcode
        if (rawFlvs.size == 1 && rawFlvs[0].second < 50L) {
            val flv = rawFlvs[0].first
            onProgress?.invoke("تبدیل صدای کلاس...", 32)
            val args = arrayOf(
                "-y", "-loglevel", "error",
                "-i", flv.absolutePath,
                "-vn", "-ac", "1", "-ar", SAMPLE_RATE.toString(),
                "-c:a", "aac", "-b:a", "64k",
                outFile.absolutePath
            )
            val session = FFmpegKit.executeWithArguments(args)
            flv.delete()
            if (!ReturnCode.isSuccess(session.returnCode)) {
                throw RuntimeException("خطا در تبدیل صدا (FFmpeg): ${session.failStackTrace ?: session.output}")
            }
            return outFile
        }

        // Step 1: Decode each cameraVoip FLV directly to raw mono 22050Hz s16le PCM (no silence generated)
        val decoded = mutableListOf<DecodedSegment>()
        try {
            rawFlvs.forEachIndexed { idx, (flv, startMs) ->
                val pct = 28 + (5 * idx / rawFlvs.size.coerceAtLeast(1))
                onProgress?.invoke("استخراج بخش صوتی (${idx + 1}/${rawFlvs.size})...", pct)
                val pcmFile = File(workDir, "seg_$idx.pcm")
                val decArgs = arrayOf(
                    "-y", "-loglevel", "error",
                    "-i", flv.absolutePath,
                    "-vn", "-ac", "1", "-ar", SAMPLE_RATE.toString(),
                    "-f", "s16le",
                    pcmFile.absolutePath
                )
                val session = FFmpegKit.executeWithArguments(decArgs)
                flv.delete()
                if (ReturnCode.isSuccess(session.returnCode) && pcmFile.exists() && pcmFile.length() >= 2L) {
                    val safeLen = pcmFile.length() and 1L.inv()
                    val startSample = (startMs * SAMPLE_RATE.toLong()) / 1000L
                    val startByte = startSample * 2L
                    decoded.add(DecodedSegment(pcmFile, startByte, startByte + safeLen))
                } else {
                    pcmFile.delete()
                }
            }

            if (decoded.isEmpty()) return null

            // Step 2: Stream-mix all PCM segments at exact millisecond offsets in Kotlin (~1 second total)
            onProgress?.invoke("ترکیب و سینک بخش‌های صوتی...", 34)
            val totalBytes = decoded.maxOf { it.endByte }
            val masterPcm = File(workDir, "master.pcm")
            val rafs = decoded.map { java.io.RandomAccessFile(it.file, "r") }
            try {
                val chunkSamples = 65536
                val chunkBytes = chunkSamples * 2
                val mixBuf = IntArray(chunkSamples)
                val readBuf = ByteArray(chunkBytes)
                val outBuf = ByteArray(chunkBytes)

                java.io.BufferedOutputStream(java.io.FileOutputStream(masterPcm), 262144).use { out ->
                    var pos = 0L
                    while (pos < totalBytes) {
                        val curBytes = minOf(chunkBytes.toLong(), totalBytes - pos).toInt()
                        val curSamples = curBytes / 2
                        java.util.Arrays.fill(mixBuf, 0, curSamples, 0)

                        val chunkEnd = pos + curBytes
                        for (i in decoded.indices) {
                            val seg = decoded[i]
                            if (seg.endByte <= pos || seg.startByte >= chunkEnd) continue
                            val ovStart = maxOf(pos, seg.startByte)
                            val ovEnd = minOf(chunkEnd, seg.endByte)
                            val ovLen = (ovEnd - ovStart).toInt()
                            if (ovLen <= 0) continue

                            val raf = rafs[i]
                            raf.seek(ovStart - seg.startByte)
                            var readTotal = 0
                            while (readTotal < ovLen) {
                                val r = raf.read(readBuf, readTotal, ovLen - readTotal)
                                if (r <= 0) break
                                readTotal += r
                            }
                            val dstSampleOffset = ((ovStart - pos) / 2L).toInt()
                            val sampleCount = readTotal / 2
                            var b = 0
                            for (s in 0 until sampleCount) {
                                val lo = readBuf[b].toInt() and 0xFF
                                val hi = readBuf[b + 1].toInt()
                                mixBuf[dstSampleOffset + s] += (hi shl 8) or lo
                                b += 2
                            }
                        }

                        var b = 0
                        for (s in 0 until curSamples) {
                            val v = mixBuf[s].coerceIn(-32768, 32767)
                            outBuf[b] = (v and 0xFF).toByte()
                            outBuf[b + 1] = ((v shr 8) and 0xFF).toByte()
                            b += 2
                        }
                        out.write(outBuf, 0, curBytes)
                        pos += curBytes
                    }
                }
            } finally {
                rafs.forEach { runCatching { it.close() } }
                decoded.forEach { it.file.delete() }
            }

            // Step 3: Encode single mono PCM stream to AAC with live progress (~5-10 seconds)
            val totalSec = totalBytes.toDouble() / (SAMPLE_RATE * 2.0)
            val totalMin = (totalSec / 60.0).toInt().coerceAtLeast(1)
            onProgress?.invoke("فشرده‌سازی صدا (0 از $totalMin دقیقه)...", 35)
            var lastStatMs = 0L
            com.arthenica.ffmpegkit.FFmpegKitConfig.enableStatisticsCallback { stats ->
                val now = System.currentTimeMillis()
                if (now - lastStatMs >= 800L && totalSec > 0) {
                    lastStatMs = now
                    val curSec = stats.time / 1000.0
                    val frac = (curSec / totalSec).coerceIn(0.0, 1.0)
                    val pct = (35 + (frac * 3).toInt()).coerceIn(35, 38)
                    val curMin = (curSec / 60.0).toInt()
                    onProgress?.invoke("فشرده‌سازی صدا ($curMin از $totalMin دقیقه)...", pct)
                }
            }
            val encSession = try {
                FFmpegKit.executeWithArguments(
                    arrayOf(
                        "-y", "-loglevel", "error",
                        "-f", "s16le", "-ar", SAMPLE_RATE.toString(), "-ac", "1",
                        "-i", masterPcm.absolutePath,
                        "-c:a", "aac", "-b:a", "64k",
                        outFile.absolutePath
                    )
                )
            } finally {
                com.arthenica.ffmpegkit.FFmpegKitConfig.enableStatisticsCallback(null)
                masterPcm.delete()
            }
            if (!ReturnCode.isSuccess(encSession.returnCode)) {
                throw RuntimeException("خطا در فشرده‌سازی صدا (FFmpeg): ${encSession.failStackTrace ?: encSession.output}")
            }
            return outFile
        } finally {
            decoded.forEach { if (it.file.exists()) it.file.delete() }
        }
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
