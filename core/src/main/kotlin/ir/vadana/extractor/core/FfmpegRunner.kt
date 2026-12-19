package ir.vadana.extractor.core

import java.io.File
import java.util.zip.ZipFile

data class FfmpegResult(
    val success: Boolean,
    val output: String = ""
)

interface FfmpegRunner {
    fun run(args: List<String>, onTimeMs: ((Long) -> Unit)? = null): FfmpegResult
    fun durationSeconds(file: File): Double
    fun cancelAll()
}

object FileSafety {
    const val DEFAULT_MAX_ZIP_ENTRIES = 5_000
    const val DEFAULT_MAX_ZIP_UNCOMPRESSED_BYTES = 4L * 1024L * 1024L * 1024L // 4 GB
    const val DEFAULT_MIN_FREE_BYTES = 250L * 1024L * 1024L // 250 MB

    fun validateZip(
        zf: ZipFile,
        maxEntries: Int = DEFAULT_MAX_ZIP_ENTRIES,
        maxUncompressedBytes: Long = DEFAULT_MAX_ZIP_UNCOMPRESSED_BYTES
    ) {
        var count = 0
        var totalUncompressed = 0L
        val entries = zf.entries()
        while (entries.hasMoreElements()) {
            val e = entries.nextElement()
            count++
            if (count > maxEntries) {
                throw SecurityException("تعداد فایل‌های داخل ZIP بیش از حد مجاز است ($count > $maxEntries).")
            }
            val normalized = e.name.replace('\\', '/')
            if (normalized.startsWith("/") || normalized.split('/').any { it == ".." }) {
                throw SecurityException("مسیر ناامن در فایل ZIP شناسایی شد: ${e.name}")
            }
            if (e.size > 0L) {
                totalUncompressed += e.size
                if (totalUncompressed > maxUncompressedBytes) {
                    throw SecurityException("حجم بازشده فایل ZIP بیش از حد مجاز (4GB) است.")
                }
            }
        }
        if (count == 0) {
            throw IllegalArgumentException("فایل ZIP خالی است.")
        }
    }

    fun checkFreeSpaceBytes(
        usableBytes: Long,
        minBytes: Long = DEFAULT_MIN_FREE_BYTES,
        onWarning: ((String) -> Unit)? = null
    ) {
        if (usableBytes <= 0L) {
            onWarning?.invoke("امکان تشخیص دقیق فضای آزاد دیسک وجود نداشت (usableSpace=$usableBytes)؛ عملیات با احتیاط ادامه می‌یابد.")
            return
        }
        if (usableBytes < minBytes) {
            val mbFree = usableBytes / (1024L * 1024L)
            val mbNeed = minBytes / (1024L * 1024L)
            throw RuntimeException("فضای خالی دیسک کافی نیست (${mbFree}MB موجود، حداقل ${mbNeed}MB نیاز است).")
        }
    }

    fun ensureFreeSpace(
        dir: File,
        minBytes: Long = DEFAULT_MIN_FREE_BYTES,
        onWarning: ((String) -> Unit)? = null
    ) {
        val target = if (dir.exists()) dir else (dir.parentFile ?: dir)
        val usable = runCatching { target.usableSpace }.getOrDefault(0L)
        checkFreeSpaceBytes(usable, minBytes, onWarning)
    }

    fun uniqueFile(dir: File, fileName: String): File {
        dir.mkdirs()
        var candidate = File(dir, fileName)
        if (!candidate.exists()) return candidate
        val dot = fileName.lastIndexOf('.')
        val stem = if (dot > 0) fileName.substring(0, dot) else fileName
        val ext = if (dot > 0) fileName.substring(dot) else ""
        var idx = 2
        while (candidate.exists() && idx < 10_000) {
            candidate = File(dir, "${stem}_$idx$ext")
            idx++
        }
        return candidate
    }
}
