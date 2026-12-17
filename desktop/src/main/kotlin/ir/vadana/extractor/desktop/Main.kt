package ir.vadana.extractor.desktop

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import ir.vadana.extractor.core.OutputMode
import ir.vadana.extractor.core.SmartDownloadSummary
import ir.vadana.extractor.core.SmartItemState
import ir.vadana.extractor.core.VideoQuality
import ir.vadana.extractor.desktop.ui.DesktopController
import ir.vadana.extractor.desktop.ui.DesktopUiState
import kotlinx.coroutines.launch
import java.awt.Desktop
import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection
import java.io.File
import java.util.Locale
import javax.swing.JFileChooser
import javax.swing.UIManager
import javax.swing.filechooser.FileNameExtensionFilter

// Windows 11 Fluent 2 Design Tokens
private data class FluentPalette(
    val micaBase: Color,
    val layerBg: Color,
    val cardFill: Color,
    val cardFillAlt: Color,
    val controlFill: Color,
    val strokeHairline: Color,
    val strokeStrong: Color,
    val accent: Color,
    val onAccent: Color,
    val accentTint: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val success: Color,
    val successBg: Color,
    val infoBg: Color,
    val warning: Color,
    val warningBg: Color,
    val error: Color,
    val errorBg: Color
)

private val DarkFluent = FluentPalette(
    micaBase = Color(0xFF1C1C1C),
    layerBg = Color(0xFF242424),
    cardFill = Color(0xFF2B2B2B),
    cardFillAlt = Color(0xFF323232),
    controlFill = Color(0xFF343434),
    strokeHairline = Color(0x18FFFFFF),
    strokeStrong = Color(0x2AFFFFFF),
    accent = Color(0xFF60CDFF),
    onAccent = Color(0xFF001E2E),
    accentTint = Color(0x1A60CDFF),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFC8C8C8),
    textTertiary = Color(0xFF969696),
    success = Color(0xFF6CCB5F),
    successBg = Color(0xFF1F331E),
    infoBg = Color(0xFF1B2B38),
    warning = Color(0xFFFCE100),
    warningBg = Color(0xFF3A341A),
    error = Color(0xFFFF99A4),
    errorBg = Color(0xFF422526)
)

private val LightFluent = FluentPalette(
    micaBase = Color(0xFFF3F3F3),
    layerBg = Color(0xFFF9F9F9),
    cardFill = Color(0xFFFFFFFF),
    cardFillAlt = Color(0xFFF6F6F6),
    controlFill = Color(0xFFFFFFFF),
    strokeHairline = Color(0x14000000),
    strokeStrong = Color(0x24000000),
    accent = Color(0xFF0067C0),
    onAccent = Color(0xFFFFFFFF),
    accentTint = Color(0x140067C0),
    textPrimary = Color(0xFF1A1A1A),
    textSecondary = Color(0xFF5D5D5D),
    textTertiary = Color(0xFF8A8A8A),
    success = Color(0xFF0F7B0F),
    successBg = Color(0xFFDFF6DD),
    infoBg = Color(0xFFEBF4FC),
    warning = Color(0xFF9D5D00),
    warningBg = Color(0xFFFFF4CE),
    error = Color(0xFFC42B1C),
    errorBg = Color(0xFFFDE7E9)
)

private enum class NavPage(val title: String, val icon: ImageVector) {
    EXTRACTOR("استخراج کلاس", Icons.Rounded.AutoAwesome),
    LIBRARY("فایل‌های من", Icons.Rounded.FolderCopy),
    LOGS("گزارش فنی", Icons.Rounded.Terminal)
}

fun main() = application {
    runCatching { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()) }
    val controller = remember { DesktopController() }
    val state by controller.state.collectAsState()
    val windowState = rememberWindowState(size = DpSize(1100.dp, 760.dp))

    Window(
        onCloseRequest = ::exitApplication,
        title = "استخراج‌گر وادانا — Vadana Extractor",
        state = windowState
    ) {
        val fluent = if (state.darkTheme) DarkFluent else LightFluent
        val m3Scheme = if (state.darkTheme) {
            darkColorScheme(
                primary = fluent.accent,
                onPrimary = fluent.onAccent,
                background = fluent.micaBase,
                surface = fluent.cardFill,
                onBackground = fluent.textPrimary,
                onSurface = fluent.textPrimary,
                onSurfaceVariant = fluent.textSecondary,
                outline = fluent.strokeStrong,
                outlineVariant = fluent.strokeHairline,
                error = fluent.error
            )
        } else {
            lightColorScheme(
                primary = fluent.accent,
                onPrimary = fluent.onAccent,
                background = fluent.micaBase,
                surface = fluent.cardFill,
                onBackground = fluent.textPrimary,
                onSurface = fluent.textPrimary,
                onSurfaceVariant = fluent.textSecondary,
                outline = fluent.strokeStrong,
                outlineVariant = fluent.strokeHairline,
                error = fluent.error
            )
        }

        MaterialTheme(colorScheme = m3Scheme) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                FluentDesktopShell(controller = controller, state = state, fluent = fluent)
            }
        }
    }
}

@Composable
private fun FluentDesktopShell(
    controller: DesktopController,
    state: DesktopUiState,
    fluent: FluentPalette
) {
    var activePage by remember { mutableStateOf(NavPage.EXTRACTOR) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun toast(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fluent.micaBase)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // WinUI 3 NavigationView Pane (RTL Start = Right)
            Column(
                modifier = Modifier
                    .width(228.dp)
                    .fillMaxHeight()
                    .background(fluent.micaBase)
                    .padding(horizontal = 12.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Brand Identity
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(fluent.accentTint)
                                .border(1.dp, fluent.accent.copy(alpha = 0.35f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Movie,
                                contentDescription = null,
                                tint = fluent.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "استخراج‌گر وادانا",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = fluent.textPrimary
                            )
                            Text(
                                text = "نسخه ۱.۶.۰ • ویندوز",
                                fontSize = 11.sp,
                                color = fluent.textTertiary
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    NavPage.entries.forEach { page ->
                        val selected = activePage == page
                        val badge = when (page) {
                            NavPage.LIBRARY -> state.outputFiles.size.takeIf { it > 0 }?.toString()
                            NavPage.LOGS -> if (!state.ffmpegAvailable) "!" else null
                            NavPage.EXTRACTOR -> if (state.isRunning) "${state.progress}%" else null
                        }
                        FluentNavItem(
                            title = page.title,
                            icon = page.icon,
                            selected = selected,
                            badge = badge,
                            badgeIsError = page == NavPage.LOGS && !state.ffmpegAvailable,
                            fluent = fluent,
                            onClick = { activePage = page }
                        )
                    }
                }

                // Footer items
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HorizontalDivider(color = fluent.strokeHairline)
                    Spacer(Modifier.height(2.dp))

                    // FFmpeg status mini pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (state.ffmpegAvailable) fluent.success else fluent.error)
                        )
                        Text(
                            text = if (state.ffmpegAvailable) "موتور FFmpeg آماده است" else "FFmpeg یافت نشد",
                            fontSize = 11.5.sp,
                            color = fluent.textSecondary
                        )
                    }

                    FluentFooterAction(
                        title = "باز کردن پوشه خروجی",
                        icon = Icons.Rounded.FolderOpen,
                        fluent = fluent,
                        onClick = { openInSystem(state.outputDir) }
                    )

                    FluentFooterAction(
                        title = if (state.darkTheme) "تم روشن ویندوز" else "تم تاریک ویندوز",
                        icon = if (state.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        fluent = fluent,
                        onClick = { controller.toggleTheme() }
                    )
                }
            }

            // Main WinUI 3 Content Layer (elevated rounded canvas)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp))
                    .background(fluent.layerBg)
                    .border(
                        width = 1.dp,
                        color = fluent.strokeHairline,
                        shape = RoundedCornerShape(topStart = 12.dp)
                    )
            ) {
                when (activePage) {
                    NavPage.EXTRACTOR -> ExtractorPage(
                        controller = controller,
                        state = state,
                        fluent = fluent,
                        onToast = ::toast,
                        onOpenLibrary = { activePage = NavPage.LIBRARY }
                    )

                    NavPage.LIBRARY -> LibraryPage(
                        controller = controller,
                        state = state,
                        fluent = fluent,
                        onGoExtract = { activePage = NavPage.EXTRACTOR }
                    )

                    NavPage.LOGS -> DiagnosticsPage(
                        controller = controller,
                        state = state,
                        fluent = fluent,
                        onToast = ::toast
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
        )
    }
}

@Composable
private fun FluentNavItem(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    badge: String?,
    badgeIsError: Boolean,
    fluent: FluentPalette,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(if (selected) fluent.cardFill else Color.Transparent)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Authentic Windows 11 3dp vertical accent indicator pill
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(if (selected) 18.dp else 0.dp)
                .clip(CircleShape)
                .background(if (selected) fluent.accent else Color.Transparent)
        )
        Spacer(Modifier.width(10.dp))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) fluent.accent else fluent.textSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) fluent.textPrimary else fluent.textSecondary,
            modifier = Modifier.weight(1f)
        )
        if (badge != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (badgeIsError) fluent.errorBg else fluent.accentTint)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badge,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (badgeIsError) fluent.error else fluent.accent
                )
            }
        }
    }
}

@Composable
private fun FluentFooterAction(
    title: String,
    icon: ImageVector,
    fluent: FluentPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, null, tint = fluent.textSecondary, modifier = Modifier.size(17.dp))
        Text(title, fontSize = 12.5.sp, color = fluent.textSecondary)
    }
}

@Composable
private fun FluentCard(
    fluent: FluentPalette,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = fluent.cardFill,
        border = BorderStroke(1.dp, fluent.strokeHairline),
        modifier = modifier
    ) {
        content()
    }
}

@Composable
private fun ExtractorPage(
    controller: DesktopController,
    state: DesktopUiState,
    fluent: FluentPalette,
    onToast: (String) -> Unit,
    onOpenLibrary: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 22.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Page Header
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "استخراج کلاس ضبط‌شده",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = fluent.textPrimary
                )
                Text(
                    text = "لینک وادانا یا فایل ZIP ضبط‌شده را وارد کنید تا ویدیو، جزوه‌ها و صدای کلاس به‌صورت خودکار آماده شود.",
                    fontSize = 13.sp,
                    color = fluent.textSecondary
                )
            }

            // Source Input Card
            FluentCard(fluent = fluent, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "منبع کلاس (لینک وادانا یا فایل ZIP)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = fluent.textPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FluentSubtleButton(
                                text = "جای‌گذاری لینک",
                                icon = Icons.Rounded.ContentPaste,
                                enabled = !state.isRunning,
                                fluent = fluent,
                                onClick = {
                                    val clip = readClipboard()
                                    if (!clip.isNullOrBlank()) {
                                        controller.onUrlChange(clip.trim())
                                        onToast("لینک از کلیپ‌بورد جای‌گذاری شد")
                                    }
                                }
                            )
                            FluentSubtleButton(
                                text = "انتخاب فایل ZIP",
                                icon = Icons.Rounded.FolderZip,
                                enabled = !state.isRunning,
                                fluent = fluent,
                                onClick = {
                                    pickZipFile()?.let { controller.onLocalZipSelected(it) }
                                }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = state.url,
                        onValueChange = { controller.onUrlChange(it) },
                        enabled = !state.isRunning,
                        singleLine = true,
                        placeholder = {
                            Text(
                                "https://vadanaXX.iauec.ac.ir/p.../...",
                                fontSize = 13.sp,
                                color = fluent.textTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.localZipPath != null) Icons.Rounded.FolderZip else Icons.Rounded.Link,
                                contentDescription = null,
                                tint = fluent.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (state.url.isNotEmpty() && !state.isRunning) {
                                IconButton(onClick = { controller.onUrlChange("") }) {
                                    Icon(Icons.Rounded.Close, "پاک کردن", Modifier.size(16.dp))
                                }
                            }
                        },
                        shape = RoundedCornerShape(6.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = fluent.controlFill,
                            unfocusedContainerColor = fluent.controlFill,
                            focusedBorderColor = fluent.accent,
                            unfocusedBorderColor = fluent.strokeStrong,
                            focusedTextColor = fluent.textPrimary,
                            unfocusedTextColor = fluent.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.customName,
                            onValueChange = { controller.onCustomNameChange(it) },
                            enabled = !state.isRunning,
                            singleLine = true,
                            placeholder = {
                                Text(
                                    "نام دلخواه پوشه و فایل (مثلاً: ساختمان داده - جلسه ۴)",
                                    fontSize = 12.5.sp,
                                    color = fluent.textTertiary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.DriveFileRenameOutline,
                                    null,
                                    tint = fluent.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            shape = RoundedCornerShape(6.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = fluent.controlFill,
                                unfocusedContainerColor = fluent.controlFill,
                                focusedBorderColor = fluent.accent,
                                unfocusedBorderColor = fluent.strokeHairline,
                                focusedTextColor = fluent.textPrimary,
                                unfocusedTextColor = fluent.textPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("جلسه ۱", "جلسه ۲", "فصل ۱", "حل تمرین", "مرور امتحان").forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(fluent.cardFillAlt)
                                    .border(1.dp, fluent.strokeHairline, RoundedCornerShape(4.dp))
                                    .clickable(enabled = !state.isRunning) {
                                        val cur = state.customName.trim()
                                        controller.onCustomNameChange(if (cur.isEmpty()) tag else "$cur - $tag")
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(tag, fontSize = 11.5.sp, color = fluent.textSecondary)
                            }
                        }
                    }

                    HorizontalDivider(color = fluent.strokeHairline)

                    // Save Folder inline bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.FolderOpen, null, tint = fluent.textSecondary, modifier = Modifier.size(17.dp))
                        Text(
                            text = "مسیر ذخیره:",
                            fontSize = 12.sp,
                            color = fluent.textSecondary
                        )
                        Text(
                            text = state.outputDir.absolutePath,
                            fontSize = 12.sp,
                            color = fluent.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        FluentSubtleButton(
                            text = "تغییر مسیر",
                            icon = null,
                            enabled = !state.isRunning,
                            fluent = fluent,
                            onClick = {
                                pickOutputDirectory(state.outputDir)?.let { controller.onOutputDirChange(it) }
                            }
                        )
                    }
                }
            }

            // Output Mode Selection Card
            FluentCard(fluent = fluent, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "حالت استخراج",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = fluent.textPrimary
                    )

                    // Hero Smart Download Option
                    val smartSelected = state.mode == OutputMode.SMART_ALL
                    val smartBg by animateColorAsState(if (smartSelected) fluent.accentTint else fluent.cardFillAlt)
                    val smartBorder = if (smartSelected) fluent.accent else fluent.strokeHairline

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(smartBg)
                            .border(if (smartSelected) 1.5.dp else 1.dp, smartBorder, RoundedCornerShape(8.dp))
                            .clickable(enabled = !state.isRunning) { controller.onModeChange(OutputMode.SMART_ALL) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (smartSelected) fluent.accent else fluent.controlFill),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (smartSelected) fluent.onAccent else fluent.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = OutputMode.SMART_ALL.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = fluent.textPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(fluent.accent.copy(alpha = 0.18f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "پیشنهادی • خودکار",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = fluent.accent
                                    )
                                }
                            }
                            Text(
                                text = OutputMode.SMART_ALL.subtitle,
                                fontSize = 12.sp,
                                color = fluent.textSecondary
                            )
                        }
                    }

                    // Smart Download InfoBar (WinUI 3 InfoBar pattern)
                    AnimatedVisibility(
                        visible = smartSelected,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(fluent.infoBg)
                                .border(1.dp, fluent.accent.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = fluent.accent,
                                modifier = Modifier.size(18.dp).padding(top = 2.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "توضیحات دانلود هوشمند",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = fluent.textPrimary
                                )
                                Text(
                                    text = "این حالت به‌طور خودکار تمام موارد موجود در کلاس را یک‌جا استخراج می‌کند: «فیلم کامل کلاس (MP4) + فایل PDF خام + PDF دست‌نویس وایت‌بورد + صوت مستقل کلاس (M4A)». اگر هر موردی در ضبط کلاس وجود نداشته باشد (مثلاً جزوه PDF نداشته باشد یا فقط صوت باشد)، بدون خطا رد می‌شود و در پایان گزارش دقیق نمایش داده می‌شود.",
                                    fontSize = 12.sp,
                                    lineHeight = 19.sp,
                                    color = fluent.textSecondary
                                )
                            }
                        }
                    }

                    // Individual Mode Grid (4 compact Fluent tiles)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FluentModeTile(
                            mode = OutputMode.VIDEO,
                            icon = Icons.Rounded.Movie,
                            selected = state.mode == OutputMode.VIDEO,
                            enabled = !state.isRunning,
                            fluent = fluent,
                            onClick = { controller.onModeChange(OutputMode.VIDEO) },
                            modifier = Modifier.weight(1f)
                        )
                        FluentModeTile(
                            mode = OutputMode.WHITEBOARD_PDF,
                            icon = Icons.Rounded.Draw,
                            selected = state.mode == OutputMode.WHITEBOARD_PDF,
                            enabled = !state.isRunning,
                            fluent = fluent,
                            onClick = { controller.onModeChange(OutputMode.WHITEBOARD_PDF) },
                            modifier = Modifier.weight(1f)
                        )
                        FluentModeTile(
                            mode = OutputMode.SLIDES,
                            icon = Icons.Rounded.Slideshow,
                            selected = state.mode == OutputMode.SLIDES,
                            enabled = !state.isRunning,
                            fluent = fluent,
                            onClick = { controller.onModeChange(OutputMode.SLIDES) },
                            modifier = Modifier.weight(1f)
                        )
                        FluentModeTile(
                            mode = OutputMode.AUDIO,
                            icon = Icons.Rounded.GraphicEq,
                            selected = state.mode == OutputMode.AUDIO,
                            enabled = !state.isRunning,
                            fluent = fluent,
                            onClick = { controller.onModeChange(OutputMode.AUDIO) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Quality Segmented Control (for Smart & Video)
                    AnimatedVisibility(visible = state.mode == OutputMode.SMART_ALL || state.mode == OutputMode.VIDEO) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "کیفیت ویدیو:",
                                fontSize = 12.5.sp,
                                color = fluent.textSecondary
                            )
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(fluent.cardFillAlt)
                                    .border(1.dp, fluent.strokeHairline, RoundedCornerShape(6.dp))
                                    .padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                VideoQuality.entries.forEach { q ->
                                    val sel = state.quality == q
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (sel) fluent.cardFill else Color.Transparent)
                                            .border(
                                                width = if (sel) 1.dp else 0.dp,
                                                color = if (sel) fluent.strokeStrong else Color.Transparent,
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .clickable(enabled = !state.isRunning) { controller.onQualityChange(q) }
                                            .padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = q.label,
                                            fontSize = 12.sp,
                                            fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (sel) fluent.accent else fluent.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Action + Live Progress Card
            FluentCard(fluent = fluent, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                if (state.isRunning) controller.cancelExtraction()
                                else controller.startExtraction()
                            },
                            shape = RoundedCornerShape(6.dp),
                            colors = if (state.isRunning) {
                                ButtonDefaults.buttonColors(
                                    containerColor = fluent.error,
                                    contentColor = Color.White
                                )
                            } else {
                                ButtonDefaults.buttonColors(
                                    containerColor = fluent.accent,
                                    contentColor = fluent.onAccent
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isRunning) Icons.Rounded.Stop else if (state.mode == OutputMode.SMART_ALL) Icons.Rounded.AutoAwesome else Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    state.isRunning -> "توقف عملیات"
                                    state.mode == OutputMode.SMART_ALL -> "شروع دانلود هوشمند"
                                    else -> "شروع استخراج"
                                },
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (state.isRunning) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(15.dp),
                                            strokeWidth = 2.dp,
                                            color = fluent.accent
                                        )
                                    }
                                    Text(
                                        text = state.statusText,
                                        fontSize = 12.5.sp,
                                        color = fluent.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (state.progress > 0) {
                                    Text(
                                        text = "${state.progress}%",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = fluent.accent
                                    )
                                }
                            }
                            val animProgress by animateFloatAsState(state.progress / 100f)
                            LinearProgressIndicator(
                                progress = { animProgress },
                                color = fluent.accent,
                                trackColor = fluent.cardFillAlt,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape)
                            )
                        }
                    }

                    // Error InfoBar
                    AnimatedVisibility(
                        visible = state.error != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(fluent.errorBg)
                                .border(1.dp, fluent.error.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, null, tint = fluent.error, modifier = Modifier.size(18.dp))
                            Text(
                                text = state.error.orEmpty(),
                                fontSize = 12.5.sp,
                                color = fluent.textPrimary
                            )
                        }
                    }
                }
            }

            // Smart Download Summary Report Card (shown at the end of Smart Download)
            AnimatedVisibility(
                visible = state.smartSummary != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                state.smartSummary?.let { summary ->
                    SmartSummaryCard(
                        summary = summary,
                        sessionDir = state.lastSessionDir,
                        fluent = fluent,
                        onOpenLibrary = onOpenLibrary
                    )
                }
            }
        }
    }
}

@Composable
private fun SmartSummaryCard(
    summary: SmartDownloadSummary,
    sessionDir: File?,
    fluent: FluentPalette,
    onOpenLibrary: () -> Unit
) {
    FluentCard(fluent = fluent, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = fluent.success,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "گزارش نهایی دانلود هوشمند",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = fluent.textPrimary
                        )
                        Text(
                            text = summary.headline,
                            fontSize = 12.sp,
                            color = fluent.textSecondary
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (sessionDir != null && sessionDir.exists()) {
                        FluentSubtleButton(
                            text = "باز کردن پوشه کلاس",
                            icon = Icons.Rounded.FolderOpen,
                            enabled = true,
                            fluent = fluent,
                            onClick = { openInSystem(sessionDir) }
                        )
                    }
                    FluentSubtleButton(
                        text = "فایل‌های من",
                        icon = Icons.Rounded.FolderCopy,
                        enabled = true,
                        fluent = fluent,
                        onClick = onOpenLibrary
                    )
                }
            }

            HorizontalDivider(color = fluent.strokeHairline)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                summary.items.forEach { item ->
                    val (icon, tint, bg) = when (item.state) {
                        SmartItemState.SAVED -> Triple(Icons.Rounded.CheckCircle, fluent.success, fluent.successBg)
                        SmartItemState.NOT_AVAILABLE -> Triple(Icons.Rounded.Info, fluent.textSecondary, fluent.cardFillAlt)
                        SmartItemState.SKIPPED_OFFLINE -> Triple(Icons.Rounded.WarningAmber, fluent.warning, fluent.warningBg)
                        SmartItemState.FAILED -> Triple(Icons.Rounded.ErrorOutline, fluent.error, fluent.errorBg)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(bg)
                            .border(1.dp, fluent.strokeHairline, RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(icon, null, tint = tint, modifier = Modifier.size(17.dp))
                        Text(
                            text = item.label,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = fluent.textPrimary,
                            modifier = Modifier.width(175.dp)
                        )
                        Text(
                            text = item.detail,
                            fontSize = 12.sp,
                            color = fluent.textSecondary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.files.size == 1 && item.files.first().exists()) {
                            FluentSubtleButton(
                                text = "باز کردن",
                                icon = Icons.Rounded.PlayArrow,
                                enabled = true,
                                fluent = fluent,
                                onClick = { openInSystem(item.files.first()) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FluentModeTile(
    mode: OutputMode,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    fluent: FluentPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(if (selected) fluent.accentTint else fluent.cardFillAlt)
    val border = if (selected) fluent.accent else fluent.strokeHairline
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(if (selected) 1.5.dp else 1.dp, border, RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) fluent.accent else fluent.textSecondary,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = mode.title,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fluent.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FluentSubtleButton(
    text: String,
    icon: ImageVector?,
    enabled: Boolean,
    fluent: FluentPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(fluent.controlFill)
            .border(1.dp, fluent.strokeHairline, RoundedCornerShape(5.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) fluent.textPrimary else fluent.textTertiary,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = text,
            fontSize = 12.sp,
            color = if (enabled) fluent.textPrimary else fluent.textTertiary
        )
    }
}

@Composable
private fun LibraryPage(
    controller: DesktopController,
    state: DesktopUiState,
    fluent: FluentPalette,
    onGoExtract: () -> Unit
) {
    var filter by remember { mutableStateOf("ALL") }
    val filtered = remember(state.outputFiles, filter) {
        when (filter) {
            "VIDEO" -> state.outputFiles.filter { it.extension.equals("mp4", true) }
            "PDF" -> state.outputFiles.filter { it.extension.equals("pdf", true) }
            "AUDIO" -> state.outputFiles.filter { it.extension.lowercase() in setOf("m4a", "mp3") }
            else -> state.outputFiles
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "فایل‌های من (${filtered.size})",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = fluent.textPrimary
                )
                Text(
                    text = state.outputDir.absolutePath,
                    fontSize = 12.sp,
                    color = fluent.textSecondary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FluentSubtleButton("بروزرسانی", Icons.Rounded.Refresh, true, fluent) {
                    controller.refreshOutputFiles()
                }
                FluentSubtleButton("باز کردن در Explorer", Icons.Rounded.FolderOpen, true, fluent) {
                    openInSystem(state.outputDir)
                }
            }
        }

        // Filter bar
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("ALL" to "همه فایل‌ها", "VIDEO" to "ویدیوها", "PDF" to "فایل‌های PDF", "AUDIO" to "فایل‌های صوتی").forEach { (key, label) ->
                val sel = filter == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (sel) fluent.accentTint else fluent.cardFill)
                        .border(1.dp, if (sel) fluent.accent else fluent.strokeHairline, RoundedCornerShape(6.dp))
                        .clickable { filter = key }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (sel) fluent.accent else fluent.textSecondary
                    )
                }
            }
        }

        FluentCard(fluent = fluent, modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.FolderCopy, null, tint = fluent.textTertiary, modifier = Modifier.size(36.dp))
                        Text("هنوز فایلی در این بخش وجود ندارد.", fontSize = 13.5.sp, color = fluent.textSecondary)
                        FluentSubtleButton("رفتن به صفحه استخراج", Icons.Rounded.AutoAwesome, true, fluent, onGoExtract)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.absolutePath }) { file ->
                        val ext = file.extension.lowercase()
                        val icon = when (ext) {
                            "mp4" -> Icons.Rounded.VideoFile
                            "m4a", "mp3" -> Icons.Rounded.AudioFile
                            else -> Icons.Rounded.Description
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(fluent.cardFillAlt)
                                .border(1.dp, fluent.strokeHairline, RoundedCornerShape(6.dp))
                                .clickable { openInSystem(file) }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(icon, null, tint = fluent.accent, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = file.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = fluent.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${formatFileSize(file.length())}  •  ${file.parentFile?.name.orEmpty()}",
                                    fontSize = 11.5.sp,
                                    color = fluent.textSecondary
                                )
                            }
                            IconButton(onClick = { openInSystem(file) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.PlayArrow, "باز کردن", tint = fluent.textPrimary, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { openInSystem(file.parentFile ?: file) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.FolderOpen, "نمایش در پوشه", tint = fluent.textSecondary, modifier = Modifier.size(17.dp))
                            }
                            IconButton(onClick = { controller.deleteOutputFile(file) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, "حذف", tint = fluent.error, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticsPage(
    controller: DesktopController,
    state: DesktopUiState,
    fluent: FluentPalette,
    onToast: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "گزارش فنی و لاگ‌ها",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = fluent.textPrimary
                )
                Text(
                    text = "جزئیات لحظه‌ای دانلود، رندر فریم‌ها و خروجی FFmpeg",
                    fontSize = 12.5.sp,
                    color = fluent.textSecondary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FluentSubtleButton("کپی گزارش", Icons.Rounded.ContentCopy, state.logs.isNotEmpty(), fluent) {
                    writeClipboard(state.logs.joinToString("\n"))
                    onToast("گزارش فنی در کلیپ‌بورد کپی شد")
                }
                FluentSubtleButton("پاک کردن", Icons.Rounded.DeleteOutline, state.logs.isNotEmpty(), fluent) {
                    controller.clearLogs()
                }
            }
        }

        FluentCard(fluent = fluent, modifier = Modifier.weight(1f).fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(fluent.micaBase)
                    .padding(14.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = if (state.logs.isEmpty()) "No logs recorded yet." else state.logs.joinToString("\n"),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = fluent.textSecondary,
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    )
                }
            }
        }
    }
}

private fun formatFileSize(bytes: Long): String {
    return when {
        bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        bytes >= 1024L -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
        else -> "$bytes B"
    }
}

private fun readClipboard(): String? {
    return runCatching {
        val cb = Toolkit.getDefaultToolkit().systemClipboard
        cb.getData(DataFlavor.stringFlavor) as? String
    }.getOrNull()
}

private fun writeClipboard(text: String) {
    runCatching {
        Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
    }
}

private fun openInSystem(file: File) {
    runCatching {
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(file)
        }
    }
}

private fun pickOutputDirectory(current: File): File? {
    val chooser = JFileChooser(current).apply {
        dialogTitle = "انتخاب پوشه ذخیره فایل‌ها"
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        isAcceptAllFileFilterUsed = false
    }
    return if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
        chooser.selectedFile
    } else null
}

private fun pickZipFile(): File? {
    val chooser = JFileChooser().apply {
        dialogTitle = "انتخاب فایل ZIP ضبط‌شده وادانا"
        fileFilter = FileNameExtensionFilter("Vadana Recording ZIP (*.zip)", "zip")
    }
    return if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
        chooser.selectedFile
    } else null
}
