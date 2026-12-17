package ir.vadana.extractor.core

import java.io.File

data class FfmpegResult(
    val success: Boolean,
    val output: String = ""
)

interface FfmpegRunner {
    fun run(args: List<String>, onTimeMs: ((Long) -> Unit)? = null): FfmpegResult
    fun durationSeconds(file: File): Double
}
