package ir.vadana.extractor.desktop.ui

import ir.vadana.extractor.core.ConnectClient
import ir.vadana.extractor.core.ExtractionCompletionReport
import ir.vadana.extractor.core.FileSafety
import ir.vadana.extractor.core.OutputMode
import ir.vadana.extractor.core.RecordingParser
import ir.vadana.extractor.core.SlidesExtractor
import ir.vadana.extractor.core.SmartDownloadSummary
import ir.vadana.extractor.core.SmartItemState
import ir.vadana.extractor.core.TimelineCore
import ir.vadana.extractor.core.VideoQuality
import ir.vadana.extractor.core.WhiteboardParser
import ir.vadana.extractor.desktop.core.DesktopFfmpegRunner
import ir.vadana.extractor.desktop.core.DesktopVideoEngine
import ir.vadana.extractor.desktop.core.DesktopWhiteboardEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.ZipFile

data class DesktopUiState(
    val url: String = "",
    val localZipPath: String? = null,
    val customName: String = "",
    val mode: OutputMode = OutputMode.SMART_ALL,
    val smartIncludeSeparateAudio: Boolean = false,
    val quality: VideoQuality = VideoQuality.FHD_1080,
    val outputDir: File = defaultOutputDir(),
    val isRunning: Boolean = false,
    val statusText: String = "لینک ضبط‌شده وادانا را وارد کنید یا فایل ZIP انتخاب کنید",
    val progress: Int = 0,
    val error: String? = null,
    val smartSummary: SmartDownloadSummary? = null,
    val completionReport: ExtractionCompletionReport? = null,
    val lastSessionDir: File? = null,
    val logs: List<String> = emptyList(),
    val outputFiles: List<File> = emptyList(),
    val ffmpegAvailable: Boolean = true,
    val darkTheme: Boolean = true
) {
    companion object {
        fun defaultOutputDir(): File {
            val home = System.getProperty("user.home").orEmpty()
            val downloads = File(home, "Downloads")
            val base = if (downloads.isDirectory) downloads else File(home)
            return File(base, "VadanaExtractor").apply { mkdirs() }
        }
    }
}

class DesktopController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow(DesktopUiState())
    val state: StateFlow<DesktopUiState> = _state.asStateFlow()

    private var currentJob: Job? = null
    @Volatile
    private var activeClient: ConnectClient? = null
    private val cancelRequested = AtomicBoolean(false)
    private val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US)

    init {
        refreshOutputFiles()
        scope.launch {
            val ok = DesktopFfmpegRunner.isAvailable()
            _state.update { it.copy(ffmpegAvailable = ok) }
            if (!ok) {
                log("WARNING: ffmpeg not found in bundled resources or PATH (${DesktopFfmpegRunner.ffmpegBinary})")
            } else {
                log("FFmpeg ready: ${DesktopFfmpegRunner.ffmpegBinary}")
            }
        }
    }

    fun log(msg: String) {
        val ts = timeFmt.format(Date())
        val line = "[$ts] $msg"
        _state.update { s -> s.copy(logs = (s.logs + line).takeLast(300)) }
    }

    fun clearLogs() = _state.update { it.copy(logs = emptyList()) }
    fun dismissCompletionDialog() = _state.update { it.copy(completionReport = null) }
    fun toggleTheme() = _state.update { it.copy(darkTheme = !it.darkTheme) }
    fun onUrlChange(url: String) = _state.update { it.copy(url = url, localZipPath = null, error = null) }
    fun onCustomNameChange(name: String) = _state.update { it.copy(customName = name) }
    fun onModeChange(mode: OutputMode) = _state.update { it.copy(mode = mode) }
    fun onSmartSeparateAudioChange(enabled: Boolean) = _state.update { it.copy(smartIncludeSeparateAudio = enabled) }
    fun onQualityChange(quality: VideoQuality) = _state.update { it.copy(quality = quality) }

    fun onLocalZipSelected(file: File) {
        _state.update {
            it.copy(
                localZipPath = file.absolutePath,
                url = file.name,
                customName = it.customName.ifBlank { file.nameWithoutExtension },
                error = null
            )
        }
        log("Local ZIP selected: ${file.absolutePath}")
    }

    fun onOutputDirChange(dir: File) {
        dir.mkdirs()
        _state.update { it.copy(outputDir = dir) }
        refreshOutputFiles()
    }

    fun deleteOutputFile(file: File) {
        runCatching { file.delete() }
        refreshOutputFiles()
    }

    fun refreshOutputFiles() {
        val root = _state.value.outputDir
        val files = if (root.isDirectory) {
            root.walkTopDown()
                .filter { it.isFile && it.extension.lowercase() in setOf("mp4", "pdf", "m4a", "mp3", "pptx", "docx") }
                .sortedByDescending { it.lastModified() }
                .toList()
        } else {
            emptyList()
        }
        _state.update { it.copy(outputFiles = files) }
    }

    fun cancelExtraction() {
        cancelRequested.set(true)
        activeClient?.cancel()
        DesktopFfmpegRunner.cancelAll()
        currentJob?.cancel()
        currentJob = null
        _state.update {
            it.copy(
                isRunning = false,
                statusText = "عملیات توسط کاربر متوقف شد.",
                progress = 0
            )
        }
        log("CANCELLED by user (HTTP + FFmpeg terminated)")
    }

    private fun checkCancelled() {
        if (cancelRequested.get() || Thread.currentThread().isInterrupted) {
            throw CancellationException("Cancelled by user")
        }
    }

    fun startExtraction() {
        if (_state.value.isRunning) return
        val st = _state.value
        val localZip = st.localZipPath?.let { File(it) }?.takeIf { it.isFile }

        val parsed = if (localZip == null) {
            val rawUrl = st.url.trim()
            if (rawUrl.isEmpty()) {
                _state.update { it.copy(error = "لطفاً لینک کلاس را وارد کنید یا یک فایل ZIP انتخاب کنید.") }
                return
            }
            val rec = try {
                RecordingParser.parseRecordingUrl(rawUrl)
            } catch (_: Exception) {
                _state.update { it.copy(error = "فرمت لینک معتبر نیست.") }
                return
            }
            if (!RecordingParser.isValidRecording(rec)) {
                _state.update { it.copy(error = "لینک وادانا یا Adobe Connect معتبر نیست.") }
                return
            }
            rec
        } else null

        if ((st.mode == OutputMode.SMART_ALL || st.mode == OutputMode.VIDEO || st.mode == OutputMode.AUDIO) && !DesktopFfmpegRunner.isAvailable()) {
            _state.update {
                it.copy(
                    ffmpegAvailable = false,
                    error = "فایل ffmpeg پیدا نشد. لطفاً نسخه کامل (با FFmpeg) را اجرا کنید یا ffmpeg را به PATH اضافه کنید."
                )
            }
            return
        }

        val mode = st.mode
        val quality = st.quality
        val chosenName = st.customName
        val includeSepAudio = st.smartIncludeSeparateAudio
        val outputRoot = st.outputDir.apply { mkdirs() }

        cancelRequested.set(false)
        DesktopFfmpegRunner.resetCancellation()

        currentJob = scope.launch {
            _state.update {
                it.copy(
                    isRunning = true,
                    error = null,
                    smartSummary = null,
                    completionReport = null,
                    lastSessionDir = null,
                    logs = emptyList(),
                    progress = 2,
                    statusText = "آماده‌سازی عملیات..."
                )
            }
            log("START mode=${mode.name} quality=${quality.name} strictTls=true")
            val workDir = File(System.getProperty("java.io.tmpdir"), "vadana_work_${System.currentTimeMillis()}").apply { mkdirs() }
            val inProgressOutputs = mutableListOf<File>()

            try {
                FileSafety.ensureFreeSpace(outputRoot) { log("WARNING: $it") }
                FileSafety.ensureFreeSpace(workDir) { log("WARNING: $it") }

                var client: ConnectClient? = null
                val zipFile: File
                val fallbackName: String

                if (localZip != null) {
                    zipFile = localZip
                    fallbackName = localZip.nameWithoutExtension
                    updateProgress("بررسی فایل ZIP محلی...", 20)
                    log("Using local ZIP: ${localZip.absolutePath}")
                } else {
                    var rec = parsed!!
                    log("URL host=${rec.host} recId=${rec.recId} hasToken=${rec.token.isNotEmpty()}")
                    val c = ConnectClient(rec.host, rec.token)
                    client = c
                    activeClient = c
                    val dlZip = File(workDir, "${rec.recId}.zip")
                    updateProgress("در حال دانلود پکیج کلاس...", 5)
                    var dlStartMs = System.currentTimeMillis()
                    var lastLogMs = 0L
                    val dlProgress: (Long, Long) -> Unit = { got, total ->
                        val now = System.currentTimeMillis()
                        val elapsedSec = ((now - dlStartMs).coerceAtLeast(1L)) / 1000.0
                        val speedKbs = (got / 1024.0) / elapsedSec
                        val speedStr = if (speedKbs >= 1024) String.format(Locale.US, "%.1f MB/s", speedKbs / 1024.0)
                        else String.format(Locale.US, "%.0f KB/s", speedKbs)
                        val mbGot = String.format(Locale.US, "%.1f", got / (1024.0 * 1024.0))
                        val mbTotal = if (total > 0) String.format(Locale.US, "/%.1f MB", total / (1024.0 * 1024.0)) else " MB"
                        val pct = if (total > 0) (5 + (got * 15 / total).toInt()).coerceIn(5, 20) else 10
                        updateProgress("دانلود پکیج: $mbGot$mbTotal ($speedStr)", pct)
                        if (now - lastLogMs >= 2500L) {
                            lastLogMs = now
                            log("DL ZIP: $mbGot$mbTotal @ $speedStr")
                        }
                    }
                    try {
                        c.downloadPackage(rec.recId, dlZip, onProgress = dlProgress)
                    } catch (e: Exception) {
                        checkCancelled()
                        if (e.message?.contains("SSL") == true) throw e
                        log("Direct ZIP failed: ${e.message}. Trying room resolve...")
                        val resolved = RecordingParser.resolveRoomRecording(rec)
                        if (resolved != null && resolved != rec.recId) {
                            log("Resolved room -> recId=$resolved")
                            rec = rec.copy(recId = resolved)
                            dlStartMs = System.currentTimeMillis()
                            c.downloadPackage(rec.recId, dlZip, onProgress = dlProgress)
                        } else {
                            throw e
                        }
                    }
                    log("ZIP downloaded: ${String.format(Locale.US, "%.2f", dlZip.length() / (1024.0 * 1024.0))} MB")
                    zipFile = dlZip
                    fallbackName = rec.recId
                }

                checkCancelled()
                val baseName = WhiteboardParser.sanitizeFileName(chosenName, fallbackName)
                val sessionOutDir = File(outputRoot, baseName).apply { mkdirs() }

                ZipFile(zipFile).use { zf ->
                    FileSafety.validateZip(zf)
                    val entryNames = zf.entries().asSequence().map { it.name }.toList()
                    val flvCount = entryNames.count { it.endsWith(".flv", true) }
                    val ftCount = entryNames.count { it.startsWith("ftcontent", true) && it.endsWith(".xml", true) }
                    log("ZIP validated: entries=${entryNames.size}, flv=$flvCount, ftcontent=$ftCount, hasIdx=${"indexstream.xml" in entryNames}")

                    when (mode) {
                        OutputMode.SMART_ALL -> {
                            var rawSlides = emptyList<File>()
                            val slidesSkippedOffline = client == null
                            if (client != null) {
                                checkCancelled()
                                updateProgress("دانلود هوشمند (۱/۳): بررسی فایل‌های PDF خام و اسلایدها...", 22)
                                rawSlides = runCatching {
                                    SlidesExtractor.downloadSlides(client, zf, sessionOutDir) { d, tot ->
                                        log("Smart Raw Slide $d/$tot")
                                        updateProgress("دانلود هوشمند (۱/۳): دریافت فایل خام $d از $tot...", 23 + (5 * d / tot.coerceAtLeast(1)))
                                    }
                                }.onFailure { log("Smart Raw Slides note: ${it.message}") }.getOrDefault(emptyList())
                            }
                            val pdfPaths = rawSlides.filter { it.extension.equals("pdf", true) }
                            log("Smart: rawSlides=${rawSlides.size}, bgPdfs=${pdfPaths.size}")

                            checkCancelled()
                            updateProgress("دانلود هوشمند (۲/۳): ساخت PDF دست‌نویس وایت‌بورد...", 30)
                            var wbErr: String? = null
                            val wbTarget = FileSafety.uniqueFile(sessionOutDir, "${baseName}_whiteboard.pdf")
                            inProgressOutputs += wbTarget
                            val wbFile = try {
                                DesktopWhiteboardEngine.makePdf(zf = zf, outPdf = wbTarget, pdfPaths = pdfPaths)?.also {
                                    inProgressOutputs.remove(wbTarget)
                                }
                            } catch (e: Exception) {
                                wbTarget.delete()
                                checkCancelled()
                                wbErr = e.message
                                log("Smart Whiteboard error: ${e.message}")
                                null
                            }
                            log("Smart: whiteboardPdf=${wbFile?.name ?: "none"}")

                            checkCancelled()
                            updateProgress("دانلود هوشمند (۳/۳): ساخت فیلم کامل کلاس...", 38)
                            var videoErr: String? = null
                            var lastLoggedPct = -1
                            val mp4Target = FileSafety.uniqueFile(sessionOutDir, "${baseName}_video.mp4")
                            inProgressOutputs += mp4Target
                            val videoFile = try {
                                DesktopVideoEngine.makeFullVideo(
                                    zf = zf,
                                    workDir = File(workDir, "smart_video"),
                                    outFile = mp4Target,
                                    pdfPaths = pdfPaths,
                                    quality = quality,
                                    maxFps = 2f
                                ) { msg, rawPct ->
                                    val mapped = (38 + ((rawPct - 25).coerceAtLeast(0) * 56 / 75)).coerceIn(38, 94)
                                    if (mapped != lastLoggedPct) {
                                        lastLoggedPct = mapped
                                        log("[$mapped%] $msg")
                                    }
                                    updateProgress("دانلود هوشمند (۳/۳): $msg", mapped)
                                }?.also { inProgressOutputs.remove(mp4Target) }
                            } catch (e: Exception) {
                                mp4Target.delete()
                                checkCancelled()
                                videoErr = e.message
                                log("Smart Video error: ${e.message}")
                                null
                            }
                            log("Smart: video=${videoFile?.name ?: "none"}")

                            checkCancelled()
                            var audioErr: String? = null
                            var audioFile: File? = null
                            val hasAudioStream = TimelineCore.mainAudioSegments(zf, minBytes = 50_000L).isNotEmpty()
                            val audioIncludedInVideo = (videoFile != null && !includeSepAudio && hasAudioStream)

                            if (videoFile == null || includeSepAudio) {
                                updateProgress("استخراج فایل صوتی مستقل (M4A)...", 95)
                                val audioTarget = FileSafety.uniqueFile(sessionOutDir, "${baseName}_audio.m4a")
                                inProgressOutputs += audioTarget
                                audioFile = try {
                                    TimelineCore.extractAudio(
                                        DesktopFfmpegRunner,
                                        zf,
                                        File(workDir, "smart_audio"),
                                        audioTarget
                                    )?.also { inProgressOutputs.remove(audioTarget) }
                                } catch (e: Exception) {
                                    audioTarget.delete()
                                    checkCancelled()
                                    audioErr = e.message
                                    log("Smart Audio error: ${e.message}")
                                    null
                                }
                            }
                            log("Smart: audio=${audioFile?.name ?: if (audioIncludedInVideo) "included_in_video" else "none"}")

                            val summary = SmartDownloadSummary.build(
                                videoFile = videoFile,
                                videoError = videoErr,
                                rawSlideFiles = rawSlides,
                                rawSlidesSkippedOffline = slidesSkippedOffline,
                                whiteboardPdfFile = wbFile,
                                whiteboardError = wbErr,
                                audioFile = audioFile,
                                audioError = audioErr,
                                audioIncludedInVideo = audioIncludedInVideo
                            )
                            if (summary.items.none { it.state == SmartItemState.SAVED }) {
                                _state.update { it.copy(smartSummary = summary, lastSessionDir = sessionOutDir) }
                                throw RuntimeException(summary.headline)
                            }
                            val savedList = buildList {
                                videoFile?.let { add(it) }
                                wbFile?.let { add(it) }
                                addAll(rawSlides)
                                audioFile?.let { add(it) }
                            }
                            val report = ExtractionCompletionReport(
                                mode = OutputMode.SMART_ALL,
                                headline = summary.headline,
                                savedFiles = savedList,
                                saveLocationLabel = sessionOutDir.absolutePath,
                                saveLocationSubtext = "فایل‌ها با نام یکتا در پوشه خروجی ویندوز ذخیره شدند.",
                                smartSummary = summary
                            )
                            _state.update { it.copy(smartSummary = summary, completionReport = report, lastSessionDir = sessionOutDir) }
                            updateProgress(summary.headline, 100)
                        }

                        OutputMode.SLIDES -> {
                            val c = client ?: throw RuntimeException("برای دانلود اسلایدها باید لینک کلاس وارد شود (فایل‌های اسلاید روی سرور هستند).")
                            updateProgress("در حال دانلود اسلایدها و فایل‌ها...", 35)
                            val saved = SlidesExtractor.downloadSlides(c, zf, sessionOutDir) { done, total ->
                                val pct = 35 + (60 * done / total.coerceAtLeast(1))
                                log("Slide $done/$total done")
                                updateProgress("دانلود فایل $done از $total...", pct)
                            }
                            if (saved.isEmpty()) {
                                throw RuntimeException("هیچ فایل یا اسلاید اشتراک‌گذاری‌شده‌ای در این کلاس پیدا نشد.")
                            }
                            val report = ExtractionCompletionReport(
                                mode = OutputMode.SLIDES,
                                headline = "${saved.size} فایل اسلاید و جزوه با موفقیت دانلود شد.",
                                savedFiles = saved,
                                saveLocationLabel = sessionOutDir.absolutePath,
                                saveLocationSubtext = "اسلایدها در پوشه کلاس ذخیره شدند."
                            )
                            _state.update { it.copy(completionReport = report, lastSessionDir = sessionOutDir) }
                            updateProgress("${saved.size} فایل با موفقیت ذخیره شد!", 100)
                        }

                        OutputMode.AUDIO -> {
                            updateProgress("در حال استخراج و ترکیب صدای کلاس...", 40)
                            val outFile = FileSafety.uniqueFile(sessionOutDir, "${baseName}_audio.m4a")
                            inProgressOutputs += outFile
                            val result = TimelineCore.extractAudio(DesktopFfmpegRunner, zf, File(workDir, "audio"), outFile)
                                ?: throw RuntimeException("هیچ فایل صوتی قابل استخراجی در این کلاس پیدا نشد.")
                            inProgressOutputs.remove(outFile)
                            log("Audio saved: ${result.absolutePath}")
                            val report = ExtractionCompletionReport(
                                mode = OutputMode.AUDIO,
                                headline = "فایل صوتی کامل کلاس با موفقیت استخراج شد.",
                                savedFiles = listOf(result),
                                saveLocationLabel = sessionOutDir.absolutePath,
                                saveLocationSubtext = "فایل صوتی در پوشه کلاس ذخیره شد."
                            )
                            _state.update { it.copy(completionReport = report, lastSessionDir = sessionOutDir) }
                            updateProgress("فایل صوتی آماده شد!", 100)
                        }

                        OutputMode.WHITEBOARD_PDF -> {
                            val pdfs = if (client != null) {
                                updateProgress("در حال دانلود فایل‌های پس‌زمینه (PDF)...", 22)
                                runCatching {
                                    SlidesExtractor.downloadSlides(client, zf, File(workDir, "pdfs"), exts = setOf(".pdf")) { d, tot ->
                                        log("BG PDF $d/$tot")
                                    }
                                }.getOrDefault(emptyList())
                            } else emptyList()
                            checkCancelled()
                            updateProgress("در حال ساخت PDF وایت‌بورد...", 55)
                            val outFile = FileSafety.uniqueFile(sessionOutDir, "${baseName}_whiteboard.pdf")
                            inProgressOutputs += outFile
                            val result = DesktopWhiteboardEngine.makePdf(zf, outFile, pdfPaths = pdfs)
                                ?: throw RuntimeException("هیچ صفحه وایت‌بوردی در این کلاس پیدا نشد.")
                            inProgressOutputs.remove(outFile)
                            log("Whiteboard PDF saved: ${result.absolutePath}")
                            val report = ExtractionCompletionReport(
                                mode = OutputMode.WHITEBOARD_PDF,
                                headline = "PDF دست‌نویس وایت‌بورد کلاس با موفقیت ساخته شد.",
                                savedFiles = listOf(result),
                                saveLocationLabel = sessionOutDir.absolutePath,
                                saveLocationSubtext = "فایل PDF دست‌نویس در پوشه کلاس ذخیره شد."
                            )
                            _state.update { it.copy(completionReport = report, lastSessionDir = sessionOutDir) }
                            updateProgress("PDF وایت‌بورد آماده شد!", 100)
                        }

                        OutputMode.VIDEO -> {
                            val pdfs = if (client != null) {
                                updateProgress("بررسی و دانلود جزوه پس‌زمینه...", 22)
                                runCatching {
                                    SlidesExtractor.downloadSlides(client, zf, File(workDir, "pdfs"), exts = setOf(".pdf")) { d, tot ->
                                        log("BG PDF $d/$tot")
                                        updateProgress("دانلود پس‌زمینه ($d/$tot)...", 23)
                                    }
                                }.getOrDefault(emptyList())
                            } else emptyList()
                            checkCancelled()
                            log("Background PDFs: ${pdfs.size}")
                            val outFile = FileSafety.uniqueFile(sessionOutDir, "${baseName}_video.mp4")
                            inProgressOutputs += outFile
                            var lastLoggedPct = -1
                            val result = DesktopVideoEngine.makeFullVideo(
                                zf = zf,
                                workDir = File(workDir, "video"),
                                outFile = outFile,
                                pdfPaths = pdfs,
                                quality = quality,
                                maxFps = 2f
                            ) { msg, pct ->
                                if (pct != lastLoggedPct) {
                                    lastLoggedPct = pct
                                    log("[$pct%] $msg")
                                }
                                updateProgress(msg, pct)
                            } ?: throw RuntimeException("محتوای تصویری یا صوتی برای ساخت ویدیو در این کلاس پیدا نشد.")
                            inProgressOutputs.remove(outFile)
                            log("Video saved: ${result.absolutePath} (${String.format(Locale.US, "%.1f", result.length() / (1024.0 * 1024.0))} MB)")
                            val report = ExtractionCompletionReport(
                                mode = OutputMode.VIDEO,
                                headline = "ویدیوی کامل کلاس همراه با صدای سینک‌شده ساخته شد.",
                                savedFiles = listOf(result),
                                saveLocationLabel = sessionOutDir.absolutePath,
                                saveLocationSubtext = "فایل ویدیو در پوشه کلاس ذخیره شد."
                            )
                            _state.update { it.copy(completionReport = report, lastSessionDir = sessionOutDir) }
                            updateProgress("ویدیوی کلاس با موفقیت ساخته شد!", 100)
                        }
                    }
                }

                refreshOutputFiles()
                _state.update { it.copy(isRunning = false) }
            } catch (e: CancellationException) {
                inProgressOutputs.forEach { if (it.exists()) it.delete() }
                refreshOutputFiles()
                _state.update {
                    it.copy(
                        isRunning = false,
                        progress = 0,
                        statusText = "عملیات توسط کاربر متوقف شد."
                    )
                }
            } catch (e: Exception) {
                inProgressOutputs.forEach { if (it.exists()) it.delete() }
                if (cancelRequested.get()) {
                    refreshOutputFiles()
                    _state.update {
                        it.copy(
                            isRunning = false,
                            progress = 0,
                            statusText = "عملیات توسط کاربر متوقف شد."
                        )
                    }
                    return@launch
                }
                log("ERROR: ${e.javaClass.simpleName}: ${e.message}")
                val rawMsg = e.message ?: "خطای نامشخص در استخراج کلاس"
                val friendlyMsg = when {
                    rawMsg.contains("Unable to resolve host", true) ||
                        rawMsg.contains("UnknownHostException", true) ||
                        rawMsg.contains("failed to connect", true) ||
                        rawMsg.contains("timeout", true) ||
                        rawMsg.contains("SocketTimeout", true) ->
                        "$rawMsg\n(نکته: سرورهای وادانا فقط با IP ایران در دسترس هستند — فیلترشکن را خاموش کنید)"
                    else -> rawMsg
                }
                _state.update {
                    it.copy(
                        isRunning = false,
                        error = friendlyMsg,
                        statusText = "عملیات با خطا متوقف شد."
                    )
                }
                refreshOutputFiles()
            } finally {
                activeClient = null
                workDir.deleteRecursively()
                System.gc()
            }
        }
    }

    private fun updateProgress(msg: String, pct: Int) {
        _state.update { it.copy(statusText = msg, progress = pct.coerceIn(0, 100)) }
    }
}
