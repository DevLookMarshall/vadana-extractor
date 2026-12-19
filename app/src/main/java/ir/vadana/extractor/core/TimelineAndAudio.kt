package ir.vadana.extractor.core

import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegKitConfig
import com.arthenica.ffmpegkit.FFprobeKit
import com.arthenica.ffmpegkit.ReturnCode
import java.io.File
import java.util.zip.ZipFile

object AndroidFfmpegRunner : FfmpegRunner {
    override fun run(args: List<String>, onTimeMs: ((Long) -> Unit)?): FfmpegResult {
        if (onTimeMs != null) {
            FFmpegKitConfig.enableStatisticsCallback { stats ->
                onTimeMs(stats.time.toLong())
            }
        }
        val session = try {
            FFmpegKit.executeWithArguments(args.toTypedArray())
        } finally {
            if (onTimeMs != null) {
                FFmpegKitConfig.enableStatisticsCallback(null)
            }
        }
        val ok = ReturnCode.isSuccess(session.returnCode)
        return FfmpegResult(
            success = ok,
            output = session.failStackTrace ?: session.output.orEmpty()
        )
    }

    override fun durationSeconds(file: File): Double {
        return try {
            val info = FFprobeKit.getMediaInformation(file.absolutePath).mediaInformation
            info?.duration?.toDoubleOrNull() ?: 0.0
        } catch (_: Exception) {
            0.0
        }
    }

    override fun cancelAll() {
        runCatching { FFmpegKit.cancel() }
    }
}

object TimelineAndAudio {
    fun parseStreams(indexstreamXml: String): List<StreamSegment> =
        TimelineCore.parseStreams(indexstreamXml)

    fun mainAudioSegments(zf: ZipFile, minBytes: Long = 100_000L): List<String> =
        TimelineCore.mainAudioSegments(zf, minBytes)

    fun xmlTotalSeconds(zf: ZipFile, flvNames: List<String>): Double =
        TimelineCore.xmlTotalSeconds(zf, flvNames)

    fun metaSeconds(zf: ZipFile, xmlName: String): Double =
        TimelineCore.metaSeconds(zf, xmlName)

    fun extractAudio(
        zf: ZipFile,
        workDir: File,
        outFile: File,
        format: String = "m4a",
        onProgress: ((Float) -> Unit)? = null
    ): File? = TimelineCore.extractAudio(AndroidFfmpegRunner, zf, workDir, outFile, format, onProgress)

    fun buildMasterAudio(
        zf: ZipFile,
        streams: List<StreamSegment>,
        workDir: File,
        outFile: File,
        minBytes: Long = 50_000L,
        onProgress: ((String, Int) -> Unit)? = null
    ): File? = TimelineCore.buildMasterAudio(AndroidFfmpegRunner, zf, streams, workDir, outFile, minBytes, onProgress)

    fun durationSeconds(file: File): Double = AndroidFfmpegRunner.durationSeconds(file)
}
