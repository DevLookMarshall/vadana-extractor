package ir.vadana.extractor.ui

import android.app.Application
import android.os.Environment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ir.vadana.extractor.core.ConnectClient
import ir.vadana.extractor.core.RecordingParser
import ir.vadana.extractor.core.SlidesExtractor
import ir.vadana.extractor.core.TimelineAndAudio
import ir.vadana.extractor.core.VideoEngine
import ir.vadana.extractor.core.VideoQuality
import ir.vadana.extractor.core.WhiteboardEngine
import ir.vadana.extractor.service.ExtractionService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.zip.ZipFile

enum class OutputMode(val title: String, val subtitle: String) {
    VIDEO("ویدیوی کامل (MP4)", "وایت‌بورد + اسکرین‌شیر + صدای سینک‌شده"),
    WHITEBOARD_PDF("وایت‌بورد (PDF)", "همه صفحات تخته و یادداشت‌های استاد"),
    SLIDES("اسلایدها و فایل‌ها", "فایل‌های PDF و جزوه‌های اشتراک‌گذاری‌شده"),
    AUDIO("فقط صدا (M4A)", "خروجی صوتی کلاس بدون تصویر")
}

data class UiState(
    val url: String = "",
    val mode: OutputMode = OutputMode.VIDEO,
    val quality: VideoQuality = VideoQuality.FHD_1080,
    val isRunning: Boolean = false,
    val statusText: String = "لینک ضبط‌شده وادانا را وارد کنید",
    val progress: Int = 0,
    val error: String? = null,
    val outputFiles: List<File> = emptyList()
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var currentJob: Job? = null

    private val outputRoot: File
        get() {
            val downloads = getApplication<Application>().getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: getApplication<Application>().filesDir
            return File(downloads, "VadanaExtractor").apply { mkdirs() }
        }

    init {
        refreshOutputFiles()
    }

    fun onUrlChange(newUrl: String) {
        _state.update { it.copy(url = newUrl, error = null) }
    }

    fun onModeChange(mode: OutputMode) {
        _state.update { it.copy(mode = mode) }
    }

    fun onQualityChange(quality: VideoQuality) {
        _state.update { it.copy(quality = quality) }
    }

    fun refreshOutputFiles() {
        val files = outputRoot.walkTopDown()
            .filter { it.isFile && it.extension.lowercase() in setOf("mp4", "pdf", "m4a", "mp3", "pptx", "docx") }
            .sortedByDescending { it.lastModified() }
            .toList()
        _state.update { it.copy(outputFiles = files) }
    }

    fun startExtraction() {
        val rawUrl = _state.value.url.trim()
        if (rawUrl.isEmpty()) {
            _state.update { it.copy(error = "لطفاً لینک کلاس را وارد کنید.") }
            return
        }
        val parsed = try {
            RecordingParser.parseRecordingUrl(rawUrl)
        } catch (e: Exception) {
            _state.update { it.copy(error = "فرمت لینک معتبر نیست.") }
            return
        }
        if (!RecordingParser.isValidRecording(parsed)) {
            _state.update { it.copy(error = "لینک وادانا یا Adobe Connect معتبر نیست.") }
            return
        }

        val ctx = getApplication<Application>()
        val mode = _state.value.mode
        val quality = _state.value.quality

        currentJob?.cancel()
        currentJob = viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isRunning = true, error = null, progress = 2, statusText = "بررسی لینک کلاس...") }
            ExtractionService.start(ctx, "شروع دانلود از وادانا...")

            val workDir = File(ctx.cacheDir, "work_${parsed.recId}_${System.currentTimeMillis()}").apply { mkdirs() }
            try {
                var rec = parsed
                val client = ConnectClient(rec.host, rec.token)

                val zipFile = File(workDir, "${rec.recId}.zip")
                updateProgress("در حال دانلود پکیج کلاس...", 5)
                try {
                    client.downloadPackage(rec.recId, zipFile) { got, total ->
                        val pct = if (total > 0) (5 + (got * 15 / total).toInt()).coerceIn(5, 20) else 10
                        val mb = got / (1024 * 1024)
                        updateProgress("در حال دانلود پکیج ($mb مگابایت)...", pct)
                    }
                } catch (e: Exception) {
                    val resolved = RecordingParser.resolveRoomRecording(rec)
                    if (resolved != null && resolved != rec.recId) {
                        rec = rec.copy(recId = resolved)
                        client.downloadPackage(rec.recId, zipFile) { got, total ->
                            val pct = if (total > 0) (5 + (got * 15 / total).toInt()).coerceIn(5, 20) else 10
                            val mb = got / (1024 * 1024)
                            updateProgress("در حال دانلود پکیج ($mb مگابایت)...", pct)
                        }
                    } else {
                        throw e
                    }
                }

                val sessionOutDir = File(outputRoot, rec.recId).apply { mkdirs() }

                ZipFile(zipFile).use { zf ->
                    when (mode) {
                        OutputMode.SLIDES -> {
                            updateProgress("در حال دانلود اسلایدها و فایل‌ها...", 35)
                            val saved = SlidesExtractor.downloadSlides(client, zf, sessionOutDir) { done, total ->
                                val pct = 35 + (60 * done / total.coerceAtLeast(1))
                                updateProgress("دانلود فایل $done از $total...", pct)
                            }
                            if (saved.isEmpty()) {
                                throw RuntimeException("هیچ فایل یا اسلاید اشتراک‌گذاری‌شده‌ای در این کلاس پیدا نشد.")
                            }
                            updateProgress("تعداد ${saved.size} فایل ذخیره شد!", 100)
                        }

                        OutputMode.WHITEBOARD_PDF -> {
                            updateProgress("دانلود اسلایدهای پس‌زمینه (در صورت وجود)...", 25)
                            val slidesDir = File(workDir, "slides")
                            val pdfs = try {
                                SlidesExtractor.downloadSlides(client, zf, slidesDir, exts = setOf(".pdf"))
                            } catch (_: Exception) {
                                emptyList()
                            }
                            updateProgress("در حال ساخت PDF وایت‌بورد...", 55)
                            val outPdf = File(sessionOutDir, "${rec.recId}_whiteboard.pdf")
                            val res = WhiteboardEngine.makePdf(zf, outPdf, pdfPaths = pdfs)
                                ?: throw RuntimeException("محتوای وایت‌بوردی در این کلاس یافت نشد.")
                            updateProgress("PDF وایت‌بورد آماده شد: ${res.name}", 100)
                        }

                        OutputMode.AUDIO -> {
                            updateProgress("در حال استخراج صدای کلاس...", 35)
                            val outAudio = File(sessionOutDir, "${rec.recId}_audio.m4a")
                            val res = TimelineAndAudio.extractAudio(zf, workDir, outAudio) { fr ->
                                updateProgress("استخراج صدا...", 35 + (fr * 60).toInt())
                            } ?: throw RuntimeException("فایل صوتی در این کلاس یافت نشد.")
                            updateProgress("فایل صوتی آماده شد: ${res.name}", 100)
                        }

                        OutputMode.VIDEO -> {
                            updateProgress("بررسی اسلایدهای پس‌زمینه...", 21)
                            val slidesDir = File(workDir, "slides")
                            val pdfs = try {
                                SlidesExtractor.downloadSlides(client, zf, slidesDir, exts = setOf(".pdf")) { done, total ->
                                    val pct = 21 + (4 * done / total.coerceAtLeast(1))
                                    updateProgress("دانلود اسلاید پس‌زمینه ($done/$total)...", pct)
                                }
                            } catch (_: Exception) {
                                emptyList()
                            }
                            val outMp4 = File(sessionOutDir, "${rec.recId}_${quality.name.lowercase()}.mp4")
                            val res = VideoEngine.makeFullVideo(
                                zf = zf,
                                workDir = workDir,
                                outFile = outMp4,
                                pdfPaths = pdfs,
                                quality = quality
                            ) { stage, pct ->
                                updateProgress(stage, pct)
                            }
                            if (res == null) {
                                updateProgress("ویدیو نداشت؛ در حال استخراج صدا...", 60)
                                val fallbackAudio = File(sessionOutDir, "${rec.recId}_audio.m4a")
                                TimelineAndAudio.extractAudio(zf, workDir, fallbackAudio)
                                    ?: throw RuntimeException("محتوای ویدیویی یا صوتی قابل استخراج در این کلاس یافت نشد.")
                                updateProgress("فقط صدا موجود بود و ذخیره شد!", 100)
                            } else {
                                updateProgress("ویدیو با موفقیت ساخته شد!", 100)
                            }
                        }
                    }
                }
                refreshOutputFiles()
                _state.update { it.copy(isRunning = false) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isRunning = false,
                        error = e.message ?: "خطای ناشناخته رخ داد.",
                        statusText = "عملیات متوقف شد"
                    )
                }
            } finally {
                ExtractionService.stop(ctx)
                workDir.deleteRecursively()
            }
        }
    }

    fun cancelExtraction() {
        com.arthenica.ffmpegkit.FFmpegKit.cancel()
        currentJob?.cancel()
        ExtractionService.stop(getApplication())
        _state.update { it.copy(isRunning = false, statusText = "لغو شد", progress = 0) }
    }

    private fun updateProgress(text: String, pct: Int) {
        _state.update { it.copy(statusText = text, progress = pct) }
        ExtractionService.update(getApplication(), text, pct)
    }
}
