package ir.vadana.extractor.desktop

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowScope
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import ir.vadana.extractor.core.ExtractionCompletionReport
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

private val VazirmatnFamily = FontFamily(
    Font(resource = "fonts/vazirmatn_regular.ttf", weight = FontWeight.Normal),
    Font(resource = "fonts/vazirmatn_medium.ttf", weight = FontWeight.Medium),
    Font(resource = "fonts/vazirmatn_semibold.ttf", weight = FontWeight.SemiBold),
    Font(resource = "fonts/vazirmatn_bold.ttf", weight = FontWeight.Bold)
)

private val VadanaDesktopTypography = Typography(
    headlineSmall = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 32.sp),
    titleMedium = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, lineHeight = 20.sp),
    bodyMedium = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp)
)

private data class VadanaPalette(
    val sidebarBg: Color,
    val canvasBg: Color,
    val cardFill: Color,
    val cardMuted: Color,
    val inputFill: Color,
    val border: Color,
    val borderAccent: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryTint: Color,
    val cta: Color,
    val onCta: Color,
    val foreground: Color,
    val mutedForeground: Color,
    val tertiaryForeground: Color,
    val success: Color,
    val successBg: Color,
    val infoBg: Color,
    val warning: Color,
    val warningBg: Color,
    val destructive: Color,
    val destructiveBg: Color
)

private val LightPalette = VadanaPalette(
    sidebarBg = Color(0xFFE6F7F4),
    canvasBg = Color(0xFFF0FDFA),
    cardFill = Color(0xFFFFFFFF),
    cardMuted = Color(0xFFE8F1F4),
    inputFill = Color(0xFFFFFFFF),
    border = Color(0xFFCCFBF1),
    borderAccent = Color(0xFF0D9488),
    primary = Color(0xFF0D9488),
    onPrimary = Color(0xFFFFFFFF),
    primaryTint = Color(0x170D9488),
    cta = Color(0xFFEA580C),
    onCta = Color(0xFFFFFFFF),
    foreground = Color(0xFF134E4A),
    mutedForeground = Color(0xFF475569),
    tertiaryForeground = Color(0xFF64748B),
    success = Color(0xFF0F766E),
    successBg = Color(0xFFCCFBF1),
    infoBg = Color(0xFFE6F7F4),
    warning = Color(0xFFB45309),
    warningBg = Color(0xFFFEF3C7),
    destructive = Color(0xFFDC2626),
    destructiveBg = Color(0xFFFEE2E2)
)

private val DarkPalette = VadanaPalette(
    sidebarBg = Color(0xFF091214),
    canvasBg = Color(0xFF0F1C1F),
    cardFill = Color(0xFF15262A),
    cardMuted = Color(0xFF1C3238),
    inputFill = Color(0xFF101F23),
    border = Color(0xFF233D44),
    borderAccent = Color(0xFF2DD4BF),
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF042F2E),
    primaryTint = Color(0x1E2DD4BF),
    cta = Color(0xFFEA580C),
    onCta = Color(0xFFFFFFFF),
    foreground = Color(0xFFF0FDFA),
    mutedForeground = Color(0xFF99B8BD),
    tertiaryForeground = Color(0xFF72959B),
    success = Color(0xFF34D399),
    successBg = Color(0xFF12332C),
    infoBg = Color(0xFF122C31),
    warning = Color(0xFFFBBF24),
    warningBg = Color(0xFF362A14),
    destructive = Color(0xFFF87171),
    destructiveBg = Color(0xFF3C1C1E)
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
    val windowState = rememberWindowState(size = DpSize(1120.dp, 760.dp))

    Window(
        onCloseRequest = ::exitApplication,
        title = "Vadana Extractor",
        icon = painterResource("app_icon.png"),
        undecorated = true,
        state = windowState
    ) {
        val tokens = if (state.darkTheme) DarkPalette else LightPalette
        val m3Scheme = if (state.darkTheme) {
            darkColorScheme(
                primary = tokens.primary,
                onPrimary = tokens.onPrimary,
                background = tokens.canvasBg,
                surface = tokens.cardFill,
                onBackground = tokens.foreground,
                onSurface = tokens.foreground,
                onSurfaceVariant = tokens.mutedForeground,
                outline = tokens.border,
                error = tokens.destructive
            )
        } else {
            lightColorScheme(
                primary = tokens.primary,
                onPrimary = tokens.onPrimary,
                background = tokens.canvasBg,
                surface = tokens.cardFill,
                onBackground = tokens.foreground,
                onSurface = tokens.foreground,
                onSurfaceVariant = tokens.mutedForeground,
                outline = tokens.border,
                error = tokens.destructive
            )
        }

        MaterialTheme(colorScheme = m3Scheme, typography = VadanaDesktopTypography) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tokens.canvasBg)
                    .border(1.dp, tokens.border)
            ) {
                CustomDesktopTitleBar(
                    t = tokens,
                    isMaximized = windowState.placement == WindowPlacement.Maximized,
                    onMinimize = { windowState.isMinimized = true },
                    onToggleMaximize = {
                        windowState.placement = if (windowState.placement == WindowPlacement.Maximized) {
                            WindowPlacement.Floating
                        } else {
                            WindowPlacement.Maximized
                        }
                    },
                    onClose = ::exitApplication
                )
                HorizontalDivider(color = tokens.border)
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        VadanaDesktopShell(controller = controller, state = state, t = tokens)
                    }
                }
            }
        }
    }
}

@Composable
private fun WindowScope.CustomDesktopTitleBar(
    t: VadanaPalette,
    isMaximized: Boolean,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit
) {
    WindowDraggableArea(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .background(t.sidebarBg)
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: App icon + clean English title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource("app_icon.png"),
                    contentDescription = "Vadana Extractor",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(5.dp))
                )
                Text(
                    text = "Vadana Extractor",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = t.foreground
                )
            }

            // Right: Standard Windows Minimize / Maximize / Close controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 30.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(onClick = onMinimize),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Remove, "کوچک کردن", tint = t.mutedForeground, modifier = Modifier.size(16.dp))
                }
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 30.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(onClick = onToggleMaximize),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMaximized) Icons.Rounded.FilterNone else Icons.Rounded.CropSquare,
                        contentDescription = if (isMaximized) "بازگردانی اندازه" else "تمام‌صفحه",
                        tint = t.mutedForeground,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(width = 42.dp, height = 30.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, "بستن", tint = t.destructive, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@Composable
private fun VadanaDesktopShell(
    controller: DesktopController,
    state: DesktopUiState,
    t: VadanaPalette
) {
    var activePage by remember { mutableStateOf(NavPage.EXTRACTOR) }
    var showGuideDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun toast(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    Box(modifier = Modifier.fillMaxSize().background(t.canvasBg)) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Flat Design Navigation Sidebar (RTL Right)
            Column(
                modifier = Modifier
                    .width(236.dp)
                    .fillMaxHeight()
                    .background(t.sidebarBg)
                    .padding(horizontal = 14.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Brand Lockup
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .border(
                                    width = 1.4.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(t.primary, Color(0xFFF97316), t.cta)
                                    ),
                                    shape = RoundedCornerShape(11.dp)
                                )
                        ) {
                            Image(
                                painter = painterResource("app_icon.png"),
                                contentDescription = "لوگوی استخراج‌گر وادانا",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column {
                            Text(
                                text = "استخراج‌گر وادانا",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = t.foreground
                            )
                            Text(
                                text = "نسخه ۱.۹.۲ • دسکتاپ",
                                style = MaterialTheme.typography.labelSmall,
                                color = t.tertiaryForeground
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    NavPage.entries.forEach { page ->
                        val selected = activePage == page
                        val badge = when (page) {
                            NavPage.LIBRARY -> state.outputFiles.size.takeIf { it > 0 }?.toString()
                            NavPage.LOGS -> if (!state.ffmpegAvailable) "!" else null
                            NavPage.EXTRACTOR -> if (state.isRunning) "${state.progress}%" else null
                        }
                        SidebarNavItem(
                            title = page.title,
                            icon = page.icon,
                            selected = selected,
                            badge = badge,
                            badgeIsError = page == NavPage.LOGS && !state.ffmpegAvailable,
                            t = t,
                            onClick = { activePage = page }
                        )
                    }
                }

                // Footer controls
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = t.border)

                    // FFmpeg status indicator
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (state.ffmpegAvailable) t.primaryTint else t.destructiveBg)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (state.ffmpegAvailable) t.success else t.destructive)
                        )
                        Text(
                            text = if (state.ffmpegAvailable) "موتور FFmpeg آماده است" else "FFmpeg یافت نشد",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.ffmpegAvailable) t.foreground else t.destructive
                        )
                    }

                    SidebarFooterButton(
                        title = "باز کردن پوشه خروجی",
                        icon = Icons.Rounded.FolderOpen,
                        t = t,
                        onClick = { openInSystem(state.outputDir) }
                    )

                    SidebarFooterButton(
                        title = if (state.darkTheme) "تغییر به حالت روشن" else "تغییر به حالت تاریک",
                        icon = if (state.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        t = t,
                        onClick = { controller.toggleTheme() }
                    )
                }
            }

            // Crisp 1dp Flat Vertical Divider
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(t.border))

            // Main Content Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(t.canvasBg)
            ) {
                when (activePage) {
                    NavPage.EXTRACTOR -> ExtractorWorkspace(
                        controller = controller,
                        state = state,
                        t = t,
                        onToast = ::toast,
                        onOpenLibrary = { activePage = NavPage.LIBRARY },
                        onOpenGuide = { showGuideDialog = true }
                    )

                    NavPage.LIBRARY -> LibraryWorkspace(
                        controller = controller,
                        state = state,
                        t = t,
                        onGoExtract = { activePage = NavPage.EXTRACTOR }
                    )

                    NavPage.LOGS -> DiagnosticsWorkspace(
                        controller = controller,
                        state = state,
                        t = t,
                        onToast = ::toast
                    )
                }
            }
        }

        if (showGuideDialog) {
            DesktopGuideDialog(
                t = t,
                onDismiss = { showGuideDialog = false }
            )
        }

        state.completionReport?.let { report ->
            DesktopCompletionDialog(
                report = report,
                sessionDir = state.lastSessionDir,
                t = t,
                onDismiss = controller::dismissCompletionDialog,
                onOpenLibrary = {
                    controller.dismissCompletionDialog()
                    activePage = NavPage.LIBRARY
                }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
        )
    }
}

@Composable
private fun SidebarNavItem(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    badge: String?,
    badgeIsError: Boolean,
    t: VadanaPalette,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) t.primaryTint else Color.Transparent,
        animationSpec = tween(160)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) t.primary.copy(alpha = 0.35f) else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(if (selected) 20.dp else 0.dp)
                .clip(CircleShape)
                .background(if (selected) t.primary else Color.Transparent)
        )
        Spacer(Modifier.width(10.dp))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) t.primary else t.mutedForeground,
            modifier = Modifier.size(19.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) t.foreground else t.mutedForeground,
            modifier = Modifier.weight(1f)
        )
        if (badge != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (badgeIsError) t.destructiveBg else t.primary)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (badgeIsError) t.destructive else t.onPrimary
                )
            }
        }
    }
}

@Composable
private fun SidebarFooterButton(
    title: String,
    icon: ImageVector,
    t: VadanaPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, null, tint = t.mutedForeground, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.labelMedium, color = t.mutedForeground)
    }
}

@Composable
private fun FlatCard(
    t: VadanaPalette,
    modifier: Modifier = Modifier,
    borderColor: Color = t.border,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = t.cardFill,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        content()
    }
}

@Composable
private fun FlatActionChip(
    text: String,
    icon: ImageVector?,
    enabled: Boolean,
    t: VadanaPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(t.cardMuted)
            .border(1.dp, t.border, RoundedCornerShape(7.dp))
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) t.primary else t.tertiaryForeground,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (enabled) t.foreground else t.tertiaryForeground
        )
    }
}

@Composable
private fun ExtractorWorkspace(
    controller: DesktopController,
    state: DesktopUiState,
    t: VadanaPalette,
    onToast: (String) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenGuide: () -> Unit
) {
    val scrollState = rememberScrollState()
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 28.dp, vertical = 18.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
            // Header + Orange Guide Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = "استخراج کلاس ضبط‌شده",
                        style = MaterialTheme.typography.headlineSmall,
                        color = t.foreground
                    )
                    Text(
                        text = "لینک وادانا را جای‌گذاری کنید یا فایل ZIP محلی انتخاب کنید تا ویدیو، PDF و صوت کلاس آماده شود.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = t.mutedForeground
                    )
                }

                Spacer(Modifier.width(12.dp))

                Surface(
                    onClick = onOpenGuide,
                    shape = RoundedCornerShape(10.dp),
                    color = t.cta.copy(alpha = 0.15f),
                    border = BorderStroke(1.4.dp, t.cta),
                    modifier = Modifier.pointerHoverIcon(PointerIcon.Hand).height(40.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        DesktopGuideSvgIcon(
                            orange = t.cta,
                            orangeLight = Color(0xFFF97316),
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = "راهنما",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = t.cta
                        )
                    }
                }
            }

            // 1. Source & Output Path Card
            FlatCard(t = t, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "منبع کلاس",
                            style = MaterialTheme.typography.titleSmall,
                            color = t.foreground
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FlatActionChip(
                                text = "جای‌گذاری لینک",
                                icon = Icons.Rounded.ContentPaste,
                                enabled = !state.isRunning,
                                t = t,
                                onClick = {
                                    val clip = readClipboard()
                                    if (!clip.isNullOrBlank()) {
                                        controller.onUrlChange(clip.trim())
                                        onToast("لینک از کلیپ‌بورد جای‌گذاری شد")
                                    }
                                }
                            )
                            FlatActionChip(
                                text = "انتخاب فایل ZIP",
                                icon = Icons.Rounded.FolderZip,
                                enabled = !state.isRunning,
                                t = t,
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
                                style = MaterialTheme.typography.bodyMedium,
                                color = t.tertiaryForeground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.localZipPath != null) Icons.Rounded.FolderZip else Icons.Rounded.Link,
                                contentDescription = null,
                                tint = t.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        trailingIcon = {
                            if (state.url.isNotEmpty() && !state.isRunning) {
                                IconButton(
                                    onClick = { controller.onUrlChange("") },
                                    modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                                ) {
                                    Icon(Icons.Rounded.Close, "پاک کردن", Modifier.size(17.dp))
                                }
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = t.inputFill,
                            unfocusedContainerColor = t.inputFill,
                            focusedBorderColor = t.primary,
                            unfocusedBorderColor = t.border,
                            focusedTextColor = t.foreground,
                            unfocusedTextColor = t.foreground
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = state.customName,
                        onValueChange = { controller.onCustomNameChange(it) },
                        enabled = !state.isRunning,
                        singleLine = true,
                        placeholder = {
                            Text(
                                "نام دلخواه پوشه و فایل (مثلاً: هوش مصنوعی - جلسه ۳)",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.tertiaryForeground
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.DriveFileRenameOutline,
                                null,
                                tint = t.mutedForeground,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = t.inputFill,
                            unfocusedContainerColor = t.inputFill,
                            focusedBorderColor = t.primary,
                            unfocusedBorderColor = t.border,
                            focusedTextColor = t.foreground,
                            unfocusedTextColor = t.foreground
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("جلسه ۱", "جلسه ۲", "فصل ۱", "حل تمرین", "مرور امتحان").forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(t.cardMuted)
                                    .border(1.dp, t.border, RoundedCornerShape(6.dp))
                                    .pointerHoverIcon(if (!state.isRunning) PointerIcon.Hand else PointerIcon.Default)
                                    .clickable(enabled = !state.isRunning) {
                                        val cur = state.customName.trim()
                                        controller.onCustomNameChange(if (cur.isEmpty()) tag else "$cur - $tag")
                                    }
                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                            ) {
                                Text(tag, style = MaterialTheme.typography.labelSmall, color = t.mutedForeground)
                            }
                        }
                    }

                    HorizontalDivider(color = t.border)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.FolderOpen, null, tint = t.primary, modifier = Modifier.size(18.dp))
                        Text("مسیر ذخیره:", style = MaterialTheme.typography.labelMedium, color = t.mutedForeground)
                        Text(
                            text = state.outputDir.absolutePath,
                            style = MaterialTheme.typography.bodySmall,
                            color = t.foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        FlatActionChip(
                            text = "تغییر مسیر",
                            icon = null,
                            enabled = !state.isRunning,
                            t = t,
                            onClick = { pickOutputDirectory(state.outputDir)?.let { controller.onOutputDirChange(it) } }
                        )
                    }
                }
            }

            // 2. Extraction Mode Card
            FlatCard(t = t, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "حالت استخراج",
                        style = MaterialTheme.typography.titleSmall,
                        color = t.foreground
                    )

                    // Smart Download Hero Option
                    val smartSelected = state.mode == OutputMode.SMART_ALL
                    val smartBg by animateColorAsState(if (smartSelected) t.cta.copy(alpha = 0.14f) else t.cardMuted, tween(160))
                    val smartBorder = if (smartSelected) t.cta else t.border

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(9.dp))
                            .background(smartBg)
                            .border(if (smartSelected) 2.dp else 1.dp, smartBorder, RoundedCornerShape(9.dp))
                            .pointerHoverIcon(if (!state.isRunning) PointerIcon.Hand else PointerIcon.Default)
                            .clickable(enabled = !state.isRunning) { controller.onModeChange(OutputMode.SMART_ALL) }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (smartSelected) t.cta else t.cardFill)
                                .border(1.dp, if (smartSelected) t.cta else t.border, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (smartSelected) t.onCta else t.primary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = OutputMode.SMART_ALL.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (smartSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (smartSelected) t.cta else t.foreground
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (smartSelected) t.cta else t.primaryTint)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "پیشنهادی • هوشمند",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (smartSelected) t.onCta else t.primary
                                    )
                                }
                            }
                            Text(
                                text = OutputMode.SMART_ALL.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = t.mutedForeground
                            )
                        }
                        Icon(
                            imageVector = if (smartSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (smartSelected) "انتخاب شده" else "انتخاب نشده",
                            tint = if (smartSelected) t.cta else t.tertiaryForeground,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Smart Download Explanation InfoBar + Separate Audio Checkbox
                    AnimatedVisibility(
                        visible = smartSelected,
                        enter = fadeIn(tween(180)) + expandVertically(tween(180)),
                        exit = fadeOut(tween(150)) + shrinkVertically(tween(150))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(t.infoBg)
                                .border(1.dp, t.primary.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = t.primary,
                                    modifier = Modifier.size(18.dp).padding(top = 2.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "چطور کار می‌کند؟",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = t.foreground
                                    )
                                    Text(
                                        text = "تمامی موارد موجود در کلاس به‌صورت یک‌جا استخراج می‌شوند: «فیلم کامل کلاس (همراه با صدا) + فایل PDF خام + PDF دست‌نویس وایت‌بورد». اگر کلاس فقط صوت بود، خودکار فایل صوتی M4A استخراج می‌شود و در پایان گزارش کامل نمایش داده می‌شود.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = t.mutedForeground
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .pointerHoverIcon(if (!state.isRunning) PointerIcon.Hand else PointerIcon.Default)
                                    .clickable(enabled = !state.isRunning) {
                                        controller.onSmartSeparateAudioChange(!state.smartIncludeSeparateAudio)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = state.smartIncludeSeparateAudio,
                                    onCheckedChange = if (!state.isRunning) controller::onSmartSeparateAudioChange else null,
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = t.cta,
                                        checkmarkColor = t.onCta
                                    )
                                )
                                Text(
                                    text = "ذخیره فایل صوتی جداگانه (M4A) حتی در صورت وجود فیلم",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = t.foreground
                                )
                            }
                        }
                    }

                    // 4 Single-Mode Flat Tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ModeFlatTile(OutputMode.VIDEO, Icons.Rounded.Movie, state.mode == OutputMode.VIDEO, !state.isRunning, t, { controller.onModeChange(OutputMode.VIDEO) }, Modifier.weight(1f))
                        ModeFlatTile(OutputMode.WHITEBOARD_PDF, Icons.Rounded.Draw, state.mode == OutputMode.WHITEBOARD_PDF, !state.isRunning, t, { controller.onModeChange(OutputMode.WHITEBOARD_PDF) }, Modifier.weight(1f))
                        ModeFlatTile(OutputMode.SLIDES, Icons.Rounded.Slideshow, state.mode == OutputMode.SLIDES, !state.isRunning, t, { controller.onModeChange(OutputMode.SLIDES) }, Modifier.weight(1f))
                        ModeFlatTile(OutputMode.AUDIO, Icons.Rounded.GraphicEq, state.mode == OutputMode.AUDIO, !state.isRunning, t, { controller.onModeChange(OutputMode.AUDIO) }, Modifier.weight(1f))
                    }

                    // Video Quality Segmented Selector
                    AnimatedVisibility(visible = state.mode == OutputMode.SMART_ALL || state.mode == OutputMode.VIDEO) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("کیفیت ویدیو:", style = MaterialTheme.typography.labelMedium, color = t.mutedForeground)
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(t.cardMuted)
                                    .border(1.dp, t.border, RoundedCornerShape(8.dp))
                                    .padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                VideoQuality.entries.forEach { q ->
                                    val sel = state.quality == q
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (sel) t.cta else Color.Transparent)
                                            .pointerHoverIcon(if (!state.isRunning) PointerIcon.Hand else PointerIcon.Default)
                                            .clickable(enabled = !state.isRunning) { controller.onQualityChange(q) }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = q.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                            color = if (sel) t.onCta else t.mutedForeground
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Action Orange CTA + Live Progress Bar Card
            FlatCard(t = t, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = {
                                if (state.isRunning) controller.cancelExtraction()
                                else controller.startExtraction()
                            },
                            shape = RoundedCornerShape(8.dp),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                            colors = if (state.isRunning) {
                                ButtonDefaults.buttonColors(containerColor = t.destructive, contentColor = Color.White)
                            } else {
                                ButtonDefaults.buttonColors(containerColor = t.cta, contentColor = t.onCta)
                            },
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                        ) {
                            Icon(
                                imageVector = if (state.isRunning) Icons.Rounded.Stop else if (state.mode == OutputMode.SMART_ALL) Icons.Rounded.AutoAwesome else Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    state.isRunning -> "توقف عملیات"
                                    state.mode == OutputMode.SMART_ALL -> "شروع دانلود هوشمند"
                                    else -> "شروع استخراج"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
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
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = t.primary
                                        )
                                    }
                                    Text(
                                        text = state.statusText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = t.foreground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (state.progress > 0) {
                                    Text(
                                        text = "${state.progress}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = t.primary
                                    )
                                }
                            }
                            val animProgress by animateFloatAsState(state.progress / 100f)
                            LinearProgressIndicator(
                                progress = { animProgress },
                                color = t.primary,
                                trackColor = t.cardMuted,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = state.error != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(t.destructiveBg)
                                .border(1.dp, t.destructive.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, null, tint = t.destructive, modifier = Modifier.size(18.dp))
                            Text(state.error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = t.foreground)
                        }
                    }
                }
            }

            // Compact footer link when user has saved files from last session
            if (!state.isRunning && state.lastSessionDir != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlatActionChip("باز کردن پوشه آخرین دانلود", Icons.Rounded.FolderOpen, true, t) {
                        state.lastSessionDir?.let { openInSystem(it) }
                    }
                    Spacer(Modifier.width(8.dp))
                    FlatActionChip("فایل‌های من", Icons.Rounded.FolderCopy, true, t, onOpenLibrary)
                }
            }
        }
        }

        VerticalScrollbar(
            adapter = rememberScrollbarAdapter(scrollState),
            style = ScrollbarStyle(
                minimalHeight = 40.dp,
                thickness = 8.dp,
                shape = RoundedCornerShape(4.dp),
                hoverDurationMillis = 250,
                unhoverColor = t.primary.copy(alpha = 0.45f),
                hoverColor = t.cta
            ),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .padding(vertical = 8.dp, horizontal = 4.dp)
        )
    }
}

@Composable
private fun DesktopCompletionSvgBadge(
    orange: Color,
    orangeLight: Color,
    teal: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(76.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orange.copy(alpha = 0.28f), orange.copy(alpha = 0f)),
                center = Offset(cx, cy),
                radius = r
            ),
            radius = r,
            center = Offset(cx, cy)
        )

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(orangeLight, orange, teal),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            ),
            radius = r * 0.78f,
            center = Offset(cx, cy),
            style = Stroke(width = 2.6.dp.toPx())
        )

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(orangeLight, orange),
                start = Offset(cx - r * 0.5f, cy - r * 0.5f),
                end = Offset(cx + r * 0.5f, cy + r * 0.5f)
            ),
            radius = r * 0.62f,
            center = Offset(cx, cy)
        )

        val checkPath = Path().apply {
            moveTo(cx - r * 0.25f, cy + r * 0.02f)
            lineTo(cx - r * 0.06f, cy + r * 0.20f)
            lineTo(cx + r * 0.27f, cy - r * 0.17f)
        }
        drawPath(
            path = checkPath,
            color = Color.White,
            style = Stroke(
                width = 4.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        fun drawSparkle(sx: Float, sy: Float, sr: Float, color: Color) {
            val star = Path().apply {
                moveTo(sx, sy - sr)
                quadraticTo(sx, sy, sx + sr, sy)
                quadraticTo(sx, sy, sx, sy + sr)
                quadraticTo(sx, sy, sx - sr, sy)
                quadraticTo(sx, sy, sx, sy - sr)
                close()
            }
            drawPath(star, color = color)
        }

        drawSparkle(cx + r * 0.72f, cy - r * 0.62f, r * 0.16f, teal)
        drawSparkle(cx - r * 0.74f, cy - r * 0.52f, r * 0.12f, orangeLight)
        drawSparkle(cx + r * 0.78f, cy + r * 0.45f, r * 0.10f, orangeLight)
        drawCircle(color = teal, radius = 2.4.dp.toPx(), center = Offset(cx - r * 0.68f, cy + r * 0.54f))
    }
}

private fun formatDesktopSize(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
    else -> "$bytes B"
}

@Composable
private fun DesktopCompletionDialog(
    report: ExtractionCompletionReport,
    sessionDir: File?,
    t: VadanaPalette,
    onDismiss: () -> Unit,
    onOpenLibrary: () -> Unit
) {
    val orange = t.cta
    val orangeLight = Color(0xFFF97316)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = t.cardFill,
            border = BorderStroke(1.5.dp, orange.copy(alpha = 0.85f)),
            modifier = Modifier
                .padding(28.dp)
                .widthIn(min = 480.dp, max = 580.dp)
                .heightIn(max = 660.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Action Orange -> Teal flat top accent bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(orange, orangeLight, t.primary)
                            )
                        )
                )

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header with obvious circular orange Close (×) button & SVG emblem
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = orange.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, orange.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(36.dp)
                                .pointerHoverIcon(PointerIcon.Hand)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "بستن پنجره",
                                    tint = orange,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DesktopCompletionSvgBadge(
                                orange = orange,
                                orangeLight = orangeLight,
                                teal = t.primary
                            )

                            Surface(
                                shape = CircleShape,
                                color = orange.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, orange.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, null, tint = orange, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = "دانلود با موفقیت انجام شد",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = orange
                                    )
                                }
                            }

                            Text(
                                text = report.headline,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = t.foreground,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Saved Files List
                    if (report.savedFiles.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(orange))
                                    Text(
                                        text = "فایل‌های آماده‌شده",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = t.foreground
                                    )
                                }
                                Surface(shape = RoundedCornerShape(6.dp), color = t.primaryTint) {
                                    Text(
                                        text = "${report.savedFiles.size} فایل",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = t.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            report.savedFiles.forEach { file ->
                                val fileIcon = when (file.extension.lowercase()) {
                                    "mp4" -> Icons.Rounded.VideoFile
                                    "m4a", "mp3" -> Icons.Rounded.AudioFile
                                    else -> Icons.Rounded.Description
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(t.cardMuted)
                                        .border(1.dp, t.border, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(orange.copy(alpha = 0.15f))
                                            .border(1.dp, orange.copy(alpha = 0.35f), RoundedCornerShape(9.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(fileIcon, null, tint = orange, modifier = Modifier.size(20.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = file.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = t.foreground,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${file.extension.uppercase(Locale.US)} • ${formatDesktopSize(file.length())}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = t.mutedForeground
                                        )
                                    }
                                    if (file.exists()) {
                                        FlatActionChip("باز کردن", Icons.Rounded.PlayArrow, true, t) {
                                            openInSystem(file)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Storage Path Banner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(orange.copy(alpha = 0.10f))
                            .border(1.dp, orange.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(orange.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.FolderOpen, null, tint = orange, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "محل ذخیره فایل‌ها",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = orange
                            )
                            Text(
                                text = report.saveLocationLabel,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = t.foreground
                            )
                        }
                    }

                    // Smart Download 4-item breakdown
                    report.smartSummary?.let { summary ->
                        HorizontalDivider(color = t.border)
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(
                                text = "جزئیات کامل محتوای این کلاس",
                                style = MaterialTheme.typography.titleSmall,
                                color = t.foreground
                            )
                            summary.items.forEach { item ->
                                val (icon, tint, bg) = when (item.state) {
                                    SmartItemState.SAVED -> Triple(Icons.Rounded.CheckCircle, t.success, t.successBg)
                                    SmartItemState.INCLUDED_IN_VIDEO -> Triple(Icons.Rounded.CheckCircle, t.primary, t.infoBg)
                                    SmartItemState.NOT_AVAILABLE -> Triple(Icons.Rounded.Info, t.mutedForeground, t.cardMuted)
                                    SmartItemState.SKIPPED_OFFLINE -> Triple(Icons.Rounded.WarningAmber, t.warning, t.warningBg)
                                    SmartItemState.FAILED -> Triple(Icons.Rounded.ErrorOutline, t.destructive, t.destructiveBg)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bg)
                                        .border(1.dp, t.border, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(icon, null, tint = tint, modifier = Modifier.size(17.dp))
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = t.foreground,
                                        modifier = Modifier.width(165.dp)
                                    )
                                    Text(
                                        text = item.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = t.mutedForeground,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Sticky Footer Actions
                HorizontalDivider(color = t.border)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (sessionDir != null && sessionDir.exists()) {
                        OutlinedButton(
                            onClick = { openInSystem(sessionDir) },
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, t.primary),
                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand).height(42.dp)
                        ) {
                            Icon(Icons.Rounded.FolderOpen, null, tint = t.primary, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("باز کردن پوشه", style = MaterialTheme.typography.labelLarge, color = t.primary)
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenLibrary,
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, t.border),
                        modifier = Modifier.pointerHoverIcon(PointerIcon.Hand).height(42.dp)
                    ) {
                        Text("فایل‌های من", style = MaterialTheme.typography.labelLarge, color = t.foreground)
                    }
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(9.dp),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = orange, contentColor = t.onCta),
                        modifier = Modifier.pointerHoverIcon(PointerIcon.Hand).height(42.dp)
                    ) {
                        Text("متوجه شدم و بستن", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopGuideSvgIcon(
    orange: Color,
    orangeLight: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = size.minDimension * 0.44f

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(orangeLight, orange),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = size.minDimension * 0.11f)
        )

        val qPath = Path().apply {
            moveTo(cx - r * 0.30f, cy - r * 0.18f)
            cubicTo(
                cx - r * 0.30f, cy - r * 0.56f,
                cx + r * 0.34f, cy - r * 0.56f,
                cx + r * 0.32f, cy - r * 0.16f
            )
            cubicTo(
                cx + r * 0.30f, cy + r * 0.06f,
                cx, cy + r * 0.06f,
                cx, cy + r * 0.24f
            )
        }
        drawPath(
            path = qPath,
            color = orange,
            style = Stroke(
                width = size.minDimension * 0.11f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        drawCircle(
            color = orangeLight,
            radius = size.minDimension * 0.065f,
            center = Offset(cx, cy + r * 0.49f)
        )
    }
}

private data class DesktopGuideStep(
    val number: String,
    val title: String,
    val description: String,
    val resourcePath: String,
    val warningNote: String? = null
)

@Composable
private fun DesktopGuideDialog(
    t: VadanaPalette,
    onDismiss: () -> Unit
) {
    val orange = t.cta
    val orangeLight = Color(0xFFF97316)

    val steps = remember {
        listOf(
            DesktopGuideStep(
                number = "۱",
                title = "انتخاب درس در سامانه وادانا",
                description = "فیلترشکن (VPN) را خاموش کنید، وارد پنل وادانا شوید و از لیست دروس، روی نام درس موردنظر کلیک کنید.",
                resourcePath = "guide/guide_step_1.jpg"
            ),
            DesktopGuideStep(
                number = "۲",
                title = "ورود به بخش «مشاهده آرشیو جلسات»",
                description = "در صفحه درس، زیر کادر ورود به کلاس آنلاین، روی لینک آبی «مشاهده آرشیو جلسات» کلیک کنید.",
                resourcePath = "guide/guide_step_2.jpg"
            ),
            DesktopGuideStep(
                number = "۳",
                title = "انتخاب تب «آرشیو جلسات» و کلیک روی «مشاهده»",
                description = "مطمئن شوید تب آبی «آرشیو جلسات» فعال است؛ سپس روبه‌روی جلسه دلخواه روی گزینه «مشاهده» کلیک کنید.",
                resourcePath = "guide/guide_step_3.jpg"
            ),
            DesktopGuideStep(
                number = "۴",
                title = "صبر برای باز شدن Adobe Connect و کپی لینک نهایی",
                description = "بعد از زدن «مشاهده»، چند ثانیه صبر کنید تا صفحه Adobe Connect لود شود و نوار آدرس بالای مرورگر به لینک آدوبی (مثل vadavc13.ec.iau.ir/...) تغییر کند؛ سپس همین لینک را کپی کرده و در برنامه جای‌گذاری کنید.",
                resourcePath = "guide/guide_step_4.jpg",
                warningNote = "نکته بسیار مهم: در ثانیه‌های اول آدرس بالای مرورگر هنوز لینک وادانا (vadana.../view_recording.php) است! عجله نکنید — چند ثانیه صبر کنید تا به صفحه Adobe Connect (دارای vadavc مثل vadavc13) منتقل شود و دقیقاً همان لینک آدوبی را کپی کنید."
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = t.cardFill,
            border = BorderStroke(1.5.dp, orange.copy(alpha = 0.85f)),
            modifier = Modifier
                .padding(24.dp)
                .widthIn(min = 520.dp, max = 640.dp)
                .heightIn(max = 700.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(orange, orangeLight, t.primary)
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(orange.copy(alpha = 0.16f))
                                .border(1.dp, orange.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            DesktopGuideSvgIcon(orange = orange, orangeLight = orangeLight, modifier = Modifier.size(21.dp))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "راهنمای دریافت لینک کلاس",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = t.foreground
                            )
                            Text(
                                text = "در ۴ مرحله ساده لینک Adobe Connect را کپی کنید",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.mutedForeground
                            )
                        }
                    }

                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = orange.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, orange.copy(alpha = 0.55f)),
                        modifier = Modifier.size(36.dp).pointerHoverIcon(PointerIcon.Hand)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, "بستن راهنما", tint = orange, modifier = Modifier.size(19.dp))
                        }
                    }
                }

                HorizontalDivider(color = t.border)

                var currentStepIdx by remember { mutableIntStateOf(0) }
                val step = steps[currentStepIdx]

                // Step Indicator Bar (1..4)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    steps.forEachIndexed { idx, item ->
                        val isCurrent = idx == currentStepIdx
                        val isDone = idx < currentStepIdx
                        Surface(
                            onClick = { currentStepIdx = idx },
                            shape = RoundedCornerShape(9.dp),
                            color = when {
                                isCurrent -> orange
                                isDone -> t.primaryTint
                                else -> t.cardMuted
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = when {
                                    isCurrent -> orange
                                    isDone -> t.primary.copy(alpha = 0.5f)
                                    else -> t.border
                                }
                            ),
                            modifier = Modifier.weight(1f).height(34.dp).pointerHoverIcon(PointerIcon.Hand)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "مرحله ${item.number}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    color = when {
                                        isCurrent -> t.onCta
                                        isDone -> t.primary
                                        else -> t.mutedForeground
                                    }
                                )
                            }
                        }
                    }
                }

                // Active Step Content
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = t.cardMuted,
                        border = BorderStroke(
                            width = if (step.warningNote != null) 1.5.dp else 1.dp,
                            color = if (step.warningNote != null) orange.copy(alpha = 0.7f) else t.border
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(orange),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = step.number,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = t.onCta
                                    )
                                }
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = t.foreground
                                )
                            }

                            Text(
                                text = step.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = t.mutedForeground
                            )

                            if (step.warningNote != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(orange.copy(alpha = 0.14f))
                                        .border(1.dp, orange.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = orange,
                                        modifier = Modifier.padding(top = 2.dp).size(18.dp)
                                    )
                                    Text(
                                        text = step.warningNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = t.foreground
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, t.border, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(step.resourcePath),
                                    contentDescription = step.title,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = t.border)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStepIdx > 0) {
                        OutlinedButton(
                            onClick = { currentStepIdx-- },
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, t.border),
                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand).height(42.dp)
                        ) {
                            Icon(Icons.Rounded.ChevronRight, null, tint = t.foreground, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("مرحله قبل", style = MaterialTheme.typography.labelLarge, color = t.foreground)
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }

                    if (currentStepIdx < steps.lastIndex) {
                        Button(
                            onClick = { currentStepIdx++ },
                            shape = RoundedCornerShape(9.dp),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = orange, contentColor = t.onCta),
                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand).height(42.dp)
                        ) {
                            Text("مرحله بعد (${currentStepIdx + 2}/${steps.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.ChevronLeft, null, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(9.dp),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = orange, contentColor = t.onCta),
                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand).height(42.dp)
                        ) {
                            Text("متوجه شدم و بستن", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeFlatTile(
    mode: OutputMode,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    t: VadanaPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(if (selected) t.cta.copy(alpha = 0.14f) else t.cardMuted, tween(160))
    val border = if (selected) t.cta else t.border
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(if (selected) 2.dp else 1.dp, border, RoundedCornerShape(8.dp))
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) t.cta else t.mutedForeground,
                modifier = Modifier.size(20.dp)
            )
            Icon(
                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (selected) "انتخاب شده" else "انتخاب نشده",
                tint = if (selected) t.cta else t.tertiaryForeground,
                modifier = Modifier.size(17.dp)
            )
        }
        Text(
            text = mode.title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) t.cta else t.foreground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LibraryWorkspace(
    controller: DesktopController,
    state: DesktopUiState,
    t: VadanaPalette,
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
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("فایل‌های من (${filtered.size})", style = MaterialTheme.typography.headlineSmall, color = t.foreground)
                Text(state.outputDir.absolutePath, style = MaterialTheme.typography.bodySmall, color = t.mutedForeground)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FlatActionChip("بروزرسانی", Icons.Rounded.Refresh, true, t) { controller.refreshOutputFiles() }
                FlatActionChip("باز کردن پوشه", Icons.Rounded.FolderOpen, true, t) { openInSystem(state.outputDir) }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("ALL" to "همه فایل‌ها", "VIDEO" to "ویدیوها", "PDF" to "فایل‌های PDF", "AUDIO" to "فایل‌های صوتی").forEach { (key, label) ->
                val sel = filter == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (sel) t.primary else t.cardFill)
                        .border(1.dp, if (sel) t.primary else t.border, RoundedCornerShape(7.dp))
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable { filter = key }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                        color = if (sel) t.onPrimary else t.mutedForeground
                    )
                }
            }
        }

        FlatCard(t = t, modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.FolderCopy, null, tint = t.tertiaryForeground, modifier = Modifier.size(40.dp))
                        Text("هنوز فایلی در این بخش وجود ندارد.", style = MaterialTheme.typography.bodyMedium, color = t.mutedForeground)
                        FlatActionChip("شروع استخراج جدید", Icons.Rounded.AutoAwesome, true, t, onGoExtract)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                .clip(RoundedCornerShape(8.dp))
                                .background(t.cardMuted)
                                .border(1.dp, t.border, RoundedCornerShape(8.dp))
                                .pointerHoverIcon(PointerIcon.Hand)
                                .clickable { openInSystem(file) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(icon, null, tint = t.primary, modifier = Modifier.size(22.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, style = MaterialTheme.typography.labelLarge, color = t.foreground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${formatFileSize(file.length())}  •  ${file.parentFile?.name.orEmpty()}", style = MaterialTheme.typography.labelSmall, color = t.mutedForeground)
                            }
                            IconButton(onClick = { openInSystem(file) }, modifier = Modifier.size(34.dp).pointerHoverIcon(PointerIcon.Hand)) {
                                Icon(Icons.Rounded.PlayArrow, "باز کردن", tint = t.primary, modifier = Modifier.size(19.dp))
                            }
                            IconButton(onClick = { openInSystem(file.parentFile ?: file) }, modifier = Modifier.size(34.dp).pointerHoverIcon(PointerIcon.Hand)) {
                                Icon(Icons.Rounded.FolderOpen, "نمایش در پوشه", tint = t.mutedForeground, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { controller.deleteOutputFile(file) }, modifier = Modifier.size(34.dp).pointerHoverIcon(PointerIcon.Hand)) {
                                Icon(Icons.Rounded.DeleteOutline, "حذف", tint = t.destructive, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticsWorkspace(
    controller: DesktopController,
    state: DesktopUiState,
    t: VadanaPalette,
    onToast: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("گزارش فنی و لاگ‌ها", style = MaterialTheme.typography.headlineSmall, color = t.foreground)
                Text("جزئیات لحظه‌ای دانلود، رندر فریم‌ها و خروجی FFmpeg", style = MaterialTheme.typography.bodySmall, color = t.mutedForeground)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FlatActionChip("کپی گزارش", Icons.Rounded.ContentCopy, state.logs.isNotEmpty(), t) {
                    writeClipboard(state.logs.joinToString("\n"))
                    onToast("گزارش فنی در کلیپ‌بورد کپی شد")
                }
                FlatActionChip("پاک کردن", Icons.Rounded.DeleteOutline, state.logs.isNotEmpty(), t) {
                    controller.clearLogs()
                }
            }
        }

        FlatCard(t = t, modifier = Modifier.weight(1f).fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(t.sidebarBg)
                    .padding(16.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = if (state.logs.isEmpty()) "No logs recorded yet." else state.logs.joinToString("\n"),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = t.mutedForeground,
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
