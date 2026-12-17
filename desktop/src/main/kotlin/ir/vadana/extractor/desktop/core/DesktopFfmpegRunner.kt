package ir.vadana.extractor.desktop.core

import ir.vadana.extractor.core.FfmpegResult
import ir.vadana.extractor.core.FfmpegRunner
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

object DesktopFfmpegRunner : FfmpegRunner {
    private val isWindows = System.getProperty("os.name").orEmpty().lowercase().contains("win")

    private fun resolveBinary(baseName: String): String {
        val exeName = if (isWindows) "$baseName.exe" else baseName
        val candidates = mutableListOf<File>()

        val resDir = System.getProperty("compose.application.resources.dir")
        if (!resDir.isNullOrBlank()) {
            candidates += File(resDir, "ffmpeg/$exeName")
            candidates += File(resDir, exeName)
        }

        val appDir = File(System.getProperty("user.dir").orEmpty())
        candidates += File(appDir, "ffmpeg/$exeName")
        candidates += File(appDir, exeName)
        candidates += File(appDir, "resources/windows/ffmpeg/$exeName")
        candidates += File(appDir, "desktop/resources/windows/ffmpeg/$exeName")

        for (c in candidates) {
            if (c.isFile && c.length() > 0L) {
                return c.absolutePath
            }
        }
        return exeName
    }

    val ffmpegBinary: String get() = resolveBinary("ffmpeg")
    val ffprobeBinary: String get() = resolveBinary("ffprobe")

    fun isAvailable(): Boolean {
        return try {
            val proc = ProcessBuilder(ffmpegBinary, "-version")
                .redirectErrorStream(true)
                .start()
            val finished = proc.waitFor(5, TimeUnit.SECONDS)
            if (!finished) {
                proc.destroyForcibly()
                false
            } else {
                proc.exitValue() == 0
            }
        } catch (_: Exception) {
            false
        }
    }

    override fun run(args: List<String>, onTimeMs: ((Long) -> Unit)?): FfmpegResult {
        val cmd = mutableListOf(ffmpegBinary)
        if (onTimeMs != null) {
            cmd += listOf("-progress", "pipe:1", "-nostats")
        }
        cmd += args

        val pb = ProcessBuilder(cmd)
        val proc = try {
            pb.start()
        } catch (e: Exception) {
            return FfmpegResult(false, "فایل ffmpeg پیدا نشد یا قابل اجرا نیست: ${e.message}")
        }

        val stderrBuf = StringBuilder()
        val stderrThread = thread(start = true, isDaemon = true) {
            runCatching {
                BufferedReader(InputStreamReader(proc.errorStream, Charsets.UTF_8)).use { br ->
                    var line: String?
                    while (br.readLine().also { line = it } != null) {
                        if (stderrBuf.length < 8192) {
                            stderrBuf.append(line).append('\n')
                        }
                    }
                }
            }
        }

        val stdoutBuf = StringBuilder()
        runCatching {
            BufferedReader(InputStreamReader(proc.inputStream, Charsets.UTF_8)).use { br ->
                var line: String?
                while (br.readLine().also { line = it } != null) {
                    val ln = line ?: continue
                    if (onTimeMs != null) {
                        if (ln.startsWith("out_time_us=")) {
                            val us = ln.substringAfter('=').trim().toLongOrNull()
                            if (us != null && us >= 0L) {
                                onTimeMs(us / 1000L)
                            }
                        } else if (ln.startsWith("out_time_ms=")) {
                            val raw = ln.substringAfter('=').trim().toLongOrNull()
                            if (raw != null && raw >= 0L) {
                                // FFmpeg emits microseconds even under out_time_ms
                                onTimeMs(raw / 1000L)
                            }
                        }
                    } else if (stdoutBuf.length < 4096) {
                        stdoutBuf.append(ln).append('\n')
                    }
                }
            }
        }

        val exitCode = proc.waitFor()
        stderrThread.join(2000L)
        val combinedOut = (stderrBuf.toString() + stdoutBuf.toString()).trim()
        return FfmpegResult(success = exitCode == 0, output = combinedOut)
    }

    override fun durationSeconds(file: File): Double {
        return try {
            val proc = ProcessBuilder(
                ffprobeBinary,
                "-v", "error",
                "-show_entries", "format=duration",
                "-of", "default=noprint_wrappers=1:nokey=1",
                file.absolutePath
            ).redirectErrorStream(true).start()
            val out = proc.inputStream.bufferedReader(Charsets.UTF_8).readText().trim()
            proc.waitFor(10, TimeUnit.SECONDS)
            out.toDoubleOrNull() ?: 0.0
        } catch (_: Exception) {
            0.0
        }
    }
}
