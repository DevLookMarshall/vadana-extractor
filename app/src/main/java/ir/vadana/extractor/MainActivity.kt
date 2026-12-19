package ir.vadana.extractor

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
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
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.vadana.extractor.core.ExtractionCompletionReport
import ir.vadana.extractor.core.OutputMode
import ir.vadana.extractor.core.RecordingParser
import ir.vadana.extractor.core.SmartItemState
import ir.vadana.extractor.core.VideoQuality
import ir.vadana.extractor.ui.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val notifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkTheme by rememberSaveable { mutableStateOf(systemDark) }
            VadanaTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    VadanaAppScreen(
                        darkTheme = darkTheme,
                        onToggleTheme = { darkTheme = !darkTheme }
                    )
                }
            }
        }
    }
}

private val VazirmatnAndroidFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

private val VadanaAndroidTypography = Typography(
    headlineSmall = TextStyle(fontFamily = VazirmatnAndroidFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = VazirmatnAndroidFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = VazirmatnAndroidFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = VazirmatnAndroidFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = VazirmatnAndroidFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontFamily = VazirmatnAndroidFamily, fontWeight = FontWeight.Normal, fontSize = 13.5.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = VazirmatnAndroidFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontFamily = VazirmatnAndroidFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = VazirmatnAndroidFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = VazirmatnAndroidFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp)
)

@Composable
private fun VadanaTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFF2DD4BF),
            onPrimary = Color(0xFF042F2E),
            primaryContainer = Color(0xFF123638),
            onPrimaryContainer = Color(0xFF99F6E4),
            secondary = Color(0xFF14B8A6),
            onSecondary = Color(0xFF042F2E),
            secondaryContainer = Color(0xFF183034),
            onSecondaryContainer = Color(0xFFCCFBF1),
            tertiary = Color(0xFFEA580C),
            onTertiary = Color(0xFFFFFFFF),
            background = Color(0xFF0B1315),
            onBackground = Color(0xFFF0FDFA),
            surface = Color(0xFF0B1315),
            onSurface = Color(0xFFF0FDFA),
            surfaceVariant = Color(0xFF15262A),
            onSurfaceVariant = Color(0xFF99B8BD),
            surfaceContainerLowest = Color(0xFF081012),
            surfaceContainerLow = Color(0xFF122125),
            surfaceContainer = Color(0xFF17292E),
            surfaceContainerHigh = Color(0xFF1D3238),
            surfaceContainerHighest = Color(0xFF233B42),
            outlineVariant = Color(0xFF233D44),
            error = Color(0xFFF87171),
            errorContainer = Color(0xFF3C1C1E),
            onErrorContainer = Color(0xFFFEE2E2)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF0D9488),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFCCFBF1),
            onPrimaryContainer = Color(0xFF134E4A),
            secondary = Color(0xFF14B8A6),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFE6F7F4),
            onSecondaryContainer = Color(0xFF134E4A),
            tertiary = Color(0xFFEA580C),
            onTertiary = Color(0xFFFFFFFF),
            background = Color(0xFFF0FDFA),
            onBackground = Color(0xFF134E4A),
            surface = Color(0xFFF0FDFA),
            onSurface = Color(0xFF134E4A),
            surfaceVariant = Color(0xFFE8F1F4),
            onSurfaceVariant = Color(0xFF475569),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFFFFF),
            surfaceContainer = Color(0xFFE8F1F4),
            surfaceContainerHigh = Color(0xFFE2EFF2),
            surfaceContainerHighest = Color(0xFFD5E8EC),
            outlineVariant = Color(0xFF99F6E4),
            error = Color(0xFFDC2626),
            errorContainer = Color(0xFFFEE2E2),
            onErrorContainer = Color(0xFF7F1D1D)
        )
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = VadanaAndroidTypography,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VadanaAppScreen(
    darkTheme: Boolean = isSystemInDarkTheme(),
    onToggleTheme: () -> Unit = {},
    vm: MainViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var logsExpanded by rememberSaveable { mutableStateOf(false) }
    var showGuideDialog by rememberSaveable { mutableStateOf(false) }

    val cs = MaterialTheme.colorScheme
    val ty = MaterialTheme.typography

    if (state.showNameSheet) {
        FileNameBottomSheet(
            url = state.url,
            mode = state.mode,
            quality = state.quality,
            customName = state.customName,
            onNameChange = vm::onCustomNameChange,
            onDismiss = vm::dismissNameSheet,
            onConfirm = { name -> vm.startExtraction(name) },
            onUseDefault = { vm.startExtraction("") },
            sanitize = vm::sanitizeFileName
        )
    }

    if (showGuideDialog) {
        VadanaGuideDialog(onDismiss = { showGuideDialog = false })
    }

    state.completionReport?.let { report ->
        ExtractionCompletionDialog(
            report = report,
            onDismiss = vm::dismissCompletionDialog,
            onOpenFile = { file -> openFile(context, file) },
            onShareFile = { file -> shareFile(context, file) }
        )
    }

    val listState = rememberLazyListState()
    val canScrollDown by remember { derivedStateOf { listState.canScrollForward } }

    Scaffold(
        containerColor = cs.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            // Header with Brand Logo + Orange Guide Pill + Theme Toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .border(
                                    width = 1.4.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(cs.primary, Color(0xFFF97316), cs.tertiary)
                                    ),
                                    shape = RoundedCornerShape(13.dp)
                                )
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.brand_logo),
                                contentDescription = "لوگوی استخراج‌گر وادانا",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "استخراج‌گر وادانا",
                                style = ty.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "ویدیو، PDF، اسلاید و صوت",
                                style = ty.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { showGuideDialog = true },
                            shape = RoundedCornerShape(13.dp),
                            color = cs.tertiary.copy(alpha = 0.16f),
                            border = BorderStroke(1.4.dp, cs.tertiary),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GuideSvgIcon(
                                    orange = cs.tertiary,
                                    orangeLight = Color(0xFFF97316),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "راهنما",
                                    style = ty.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = cs.tertiary,
                                    maxLines = 1
                                )
                            }
                        }

                        FilledTonalIconButton(
                            onClick = onToggleTheme,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = cs.surfaceContainer,
                                contentColor = cs.primary
                            ),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Icon(
                                imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "تغییر تم روشن و تاریک",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Link Input Surface (Flat Design + 1dp Crisp Border)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cs.surfaceContainerLow,
                    border = BorderStroke(1.dp, cs.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "لینک جلسه ضبط‌شده",
                                style = ty.titleSmall,
                                color = cs.onSurface
                            )
                        }

                        OutlinedTextField(
                            value = state.url,
                            onValueChange = { vm.onUrlChange(it, autoOpenSheet = false) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    "https://vadavc13.ec.iau.ir/...",
                                    style = ty.bodyMedium,
                                    color = cs.onSurfaceVariant.copy(alpha = 0.65f)
                                )
                            },
                            singleLine = true,
                            enabled = !state.isRunning,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = cs.primary,
                                unfocusedBorderColor = cs.outlineVariant,
                                focusedContainerColor = cs.surfaceContainer,
                                unfocusedContainerColor = cs.surfaceContainer
                            ),
                            trailingIcon = {
                                if (state.url.isNotEmpty() && !state.isRunning) {
                                    IconButton(onClick = { vm.onUrlChange("") }) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "پاک کردن لینک"
                                        )
                                    }
                                }
                            }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
                                    if (!clip.isNullOrBlank()) {
                                        vm.onUrlChange(clip.trim(), autoOpenSheet = true)
                                    } else {
                                        scope.launch { snackbarHostState.showSnackbar("کلیپ‌بورد خالی است") }
                                    }
                                },
                                enabled = !state.isRunning,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("جای‌گذاری", style = ty.labelLarge, maxLines = 1)
                            }

                            if (!state.isRunning) {
                                Button(
                                    onClick = vm::openNameSheetIfValid,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = cs.tertiary,
                                        contentColor = cs.onTertiary
                                    ),
                                    modifier = Modifier.weight(1.2f).height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (state.mode == OutputMode.SMART_ALL) Icons.Rounded.AutoAwesome else Icons.Rounded.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (state.mode == OutputMode.SMART_ALL) "شروع هوشمند" else "ادامه و شروع",
                                        style = ty.labelLarge,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Output Mode Selector + Quality Segmented Pill
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cs.surfaceContainerLow,
                    border = BorderStroke(1.dp, cs.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "نوع خروجی",
                            style = ty.titleSmall,
                            color = cs.onSurface
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ModeTonalCard(
                                mode = OutputMode.SMART_ALL,
                                icon = Icons.Rounded.AutoAwesome,
                                selected = state.mode == OutputMode.SMART_ALL,
                                enabled = !state.isRunning,
                                onClick = { vm.onModeChange(OutputMode.SMART_ALL) },
                                modifier = Modifier.fillMaxWidth()
                            )

                            AnimatedVisibility(
                                visible = state.mode == OutputMode.SMART_ALL,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = cs.secondaryContainer.copy(alpha = 0.7f),
                                    border = BorderStroke(1.dp, cs.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Info,
                                                contentDescription = null,
                                                tint = cs.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "همه موارد موجود را یک‌جا می‌گیرد: فیلم کامل کلاس (همراه با صدا) + PDF خام + PDF دست‌نویس. اگر کلاس فقط صوت بود، خودکار M4A استخراج می‌شود و در پایان گزارش دقیق نمایش داده می‌شود.",
                                                style = ty.bodySmall,
                                                color = cs.onSecondaryContainer
                                            )
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable(enabled = !state.isRunning) {
                                                    vm.onSmartSeparateAudioChange(!state.smartIncludeSeparateAudio)
                                                }
                                                .padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = state.smartIncludeSeparateAudio,
                                                onCheckedChange = if (!state.isRunning) vm::onSmartSeparateAudioChange else null,
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = cs.tertiary,
                                                    checkmarkColor = cs.onTertiary
                                                )
                                            )
                                            Text(
                                                text = "ذخیره فایل صوتی جداگانه (M4A) حتی در صورت وجود فیلم",
                                                style = ty.bodySmall,
                                                color = cs.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ModeTonalCard(
                                    mode = OutputMode.VIDEO,
                                    icon = Icons.Rounded.Movie,
                                    selected = state.mode == OutputMode.VIDEO,
                                    enabled = !state.isRunning,
                                    onClick = { vm.onModeChange(OutputMode.VIDEO) },
                                    modifier = Modifier.weight(1f)
                                )
                                ModeTonalCard(
                                    mode = OutputMode.WHITEBOARD_PDF,
                                    icon = Icons.Rounded.Draw,
                                    selected = state.mode == OutputMode.WHITEBOARD_PDF,
                                    enabled = !state.isRunning,
                                    onClick = { vm.onModeChange(OutputMode.WHITEBOARD_PDF) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ModeTonalCard(
                                    mode = OutputMode.SLIDES,
                                    icon = Icons.Rounded.Slideshow,
                                    selected = state.mode == OutputMode.SLIDES,
                                    enabled = !state.isRunning,
                                    onClick = { vm.onModeChange(OutputMode.SLIDES) },
                                    modifier = Modifier.weight(1f)
                                )
                                ModeTonalCard(
                                    mode = OutputMode.AUDIO,
                                    icon = Icons.Rounded.GraphicEq,
                                    selected = state.mode == OutputMode.AUDIO,
                                    enabled = !state.isRunning,
                                    onClick = { vm.onModeChange(OutputMode.AUDIO) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = state.mode == OutputMode.SMART_ALL || state.mode == OutputMode.VIDEO,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "کیفیت ویدیو",
                                    style = ty.labelMedium,
                                    color = cs.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = cs.surfaceContainer,
                                    border = BorderStroke(1.dp, cs.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        VideoQuality.entries.forEach { q ->
                                            val isSelected = state.quality == q
                                            val bg by animateColorAsState(
                                                if (isSelected) cs.tertiary else Color.Transparent,
                                                label = "qBg"
                                            )
                                            val fg by animateColorAsState(
                                                if (isSelected) cs.onTertiary else cs.onSurfaceVariant,
                                                label = "qFg"
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(44.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(bg)
                                                    .clickable(enabled = !state.isRunning) { vm.onQualityChange(q) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = when (q) {
                                                        VideoQuality.HD_720 -> "720p سریع"
                                                        VideoQuality.FHD_1080 -> "1080p"
                                                        VideoQuality.QHD_1440 -> "1440p"
                                                    },
                                                    style = ty.labelMedium,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = fg
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live Progress Surface
            item {
                AnimatedVisibility(
                    visible = state.isRunning,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    var elapsedSec by remember { mutableIntStateOf(0) }
                    LaunchedEffect(state.isRunning) {
                        elapsedSec = 0
                        while (true) {
                            delay(1000L)
                            elapsedSec++
                        }
                    }
                    val animatedProgress by animateFloatAsState(
                        targetValue = state.progress / 100f,
                        label = "progressAnim"
                    )
                    val timerText = String.format(Locale.US, "%02d:%02d", elapsedSec / 60, elapsedSec % 60)

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = cs.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.5.dp,
                                        color = cs.primary
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = state.statusText,
                                        style = ty.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = cs.onSurface
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = cs.primaryContainer
                                ) {
                                    Text(
                                        text = "${state.progress}%  $timerText",
                                        style = ty.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = cs.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                strokeCap = StrokeCap.Round
                            )

                            Button(
                                onClick = vm::cancelExtraction,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = cs.errorContainer,
                                    contentColor = cs.onErrorContainer
                                ),
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("لغو عملیات", style = ty.labelLarge)
                            }
                        }
                    }
                }
            }

            // Error Surface
            if (state.error != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = cs.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = cs.onErrorContainer
                            )
                            Text(
                                text = state.error!!,
                                style = ty.bodyMedium,
                                color = cs.onErrorContainer
                            )
                        }
                    }
                }
            }

            // Collapsible Live Debug Log (with full 48dp touch targets)
            if (state.logs.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = cs.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clickable { logsExpanded = !logsExpanded },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Terminal,
                                        contentDescription = null,
                                        tint = cs.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "لاگ فنی زنده (${state.logs.size})",
                                        style = ty.titleSmall,
                                        color = cs.onSurface
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FilledTonalIconButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("VadanaLog", state.logs.joinToString("\n")))
                                            scope.launch { snackbarHostState.showSnackbar("لاگ در کلیپ‌بورد کپی شد") }
                                        }
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "کپی لاگ", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { logsExpanded = !logsExpanded }) {
                                        Icon(
                                            imageVector = if (logsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = if (logsExpanded) "بستن لاگ" else "باز کردن لاگ",
                                            tint = cs.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = logsExpanded) {
                                Column {
                                    Spacer(Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = cs.surfaceContainerLowest,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = state.logs.takeLast(30).joinToString("\n"),
                                                style = ty.bodySmall,
                                                color = cs.onSurfaceVariant,
                                                fontFamily = FontFamily.Monospace,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Output Files Section
            if (state.outputFiles.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "فایل‌های ذخیره‌شده (${state.outputFiles.size})",
                            style = ty.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Downloads/VadanaExtractor",
                                style = ty.labelMedium,
                                color = cs.primary
                            )
                        }
                    }
                }

                items(state.outputFiles, key = { it.absolutePath }) { file ->
                    OutputFileRow(
                        file = file,
                        context = context,
                        onDelete = {
                            vm.deleteOutputFile(file)
                            scope.launch { snackbarHostState.showSnackbar("فایل حذف شد") }
                        }
                    )
                }
            }

            item { Spacer(Modifier.navigationBarsPadding().height(48.dp)) }
        }

            // Sleek vertical scroll progress indicator on edge
            val totalItems = listState.layoutInfo.totalItemsCount
            val visibleItems = listState.layoutInfo.visibleItemsInfo
            if (totalItems > 0 && visibleItems.size < totalItems) {
                val firstIdx = listState.firstVisibleItemIndex.toFloat()
                val fraction = (firstIdx / (totalItems - visibleItems.size).coerceAtLeast(1)).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 3.dp, top = 24.dp, bottom = 24.dp)
                        .width(3.5.dp)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(cs.outlineVariant.copy(alpha = 0.35f))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val thumbH = (size.height * (visibleItems.size.toFloat() / totalItems.toFloat()))
                            .coerceIn(36.dp.toPx(), size.height * 0.5f)
                        val topY = (size.height - thumbH) * fraction
                        drawRoundRect(
                            color = cs.primary.copy(alpha = 0.75f),
                            topLeft = Offset(0f, topY),
                            size = androidx.compose.ui.geometry.Size(size.width, thumbH),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.width / 2f)
                        )
                    }
                }
            }

            // Floating "ادامه صفحه ↓" indicator pill when more content exists below
            AnimatedVisibility(
                visible = canScrollDown,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            ) {
                Surface(
                    onClick = {
                        scope.launch {
                            val last = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
                            listState.animateScrollToItem(last)
                        }
                    },
                    shape = CircleShape,
                    color = cs.surfaceContainerHigh.copy(alpha = 0.94f),
                    border = BorderStroke(1.2.dp, cs.tertiary.copy(alpha = 0.8f)),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = cs.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (state.outputFiles.isNotEmpty()) "ادامه صفحه و فایل‌ها" else "ادامه صفحه",
                            style = ty.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FileNameBottomSheet(
    url: String,
    mode: OutputMode,
    quality: VideoQuality,
    customName: String,
    onNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    onUseDefault: () -> Unit,
    sanitize: (String, String) -> String
) {
    val cs = MaterialTheme.colorScheme
    val ty = MaterialTheme.typography
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val parsedId = remember(url) {
        runCatching { RecordingParser.parseRecordingUrl(url).recId }.getOrDefault("vadana")
    }
    val ext = when (mode) {
        OutputMode.SMART_ALL -> " (پکیج هوشمند)"
        OutputMode.VIDEO -> ".mp4"
        OutputMode.WHITEBOARD_PDF -> ".pdf"
        OutputMode.AUDIO -> ".m4a"
        OutputMode.SLIDES -> " (پوشه)"
    }
    val previewFileName = if (customName.isNotBlank()) {
        "${sanitize(customName, parsedId)}$ext"
    } else {
        when (mode) {
            OutputMode.SMART_ALL -> "$parsedId (فیلم + PDF + صوت)"
            OutputMode.VIDEO -> "${parsedId}_${quality.name.lowercase()}.mp4"
            OutputMode.WHITEBOARD_PDF -> "${parsedId}_whiteboard.pdf"
            OutputMode.AUDIO -> "${parsedId}_audio.m4a"
            OutputMode.SLIDES -> "$parsedId (پوشه)"
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = cs.surfaceContainerHigh
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cs.primaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.DriveFileRenameOutline,
                                contentDescription = null,
                                tint = cs.onPrimaryContainer
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "نام فایل خروجی",
                            style = ty.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                        Text(
                            text = "اسم درس و جلسه را بنویسید تا مرتب ذخیره شود",
                            style = ty.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = customName,
                    onValueChange = onNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("نام ویدیو / فایل") },
                    placeholder = { Text("مثلاً: نظریه زبان‌ها - جلسه ۴") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = cs.primary,
                        unfocusedBorderColor = cs.outlineVariant,
                        focusedContainerColor = cs.surfaceContainer,
                        unfocusedContainerColor = cs.surfaceContainer
                    ),
                    trailingIcon = {
                        if (customName.isNotEmpty()) {
                            IconButton(onClick = { onNameChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "پاک کردن نام")
                            }
                        }
                    }
                )

                val suggestions = listOf("جلسه ۱", "جلسه ۲", "جلسه ۳", "مرور امتحان", "حل تمرین")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { tag ->
                        SuggestionChip(
                            onClick = {
                                val next = if (customName.isBlank()) tag else "${customName.trim()} - $tag"
                                onNameChange(next)
                            },
                            shape = CircleShape,
                            label = { Text(tag, style = ty.labelMedium) }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cs.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مسیر نهایی در Downloads/VadanaExtractor:",
                                style = ty.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                            Text(
                                text = previewFileName,
                                style = ty.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onUseDefault,
                        shape = CircleShape,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("نام پیش‌فرض", style = ty.labelLarge)
                    }
                    Button(
                        onClick = { onConfirm(customName) },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("شروع استخراج", style = ty.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeTonalCard(
    mode: OutputMode,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val ty = MaterialTheme.typography
    val container by animateColorAsState(
        if (selected) cs.tertiary.copy(alpha = 0.16f) else cs.surfaceContainer,
        label = "modeBg"
    )
    val borderColor by animateColorAsState(
        if (selected) cs.tertiary else cs.outlineVariant,
        label = "modeBorder"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = container,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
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
                    tint = if (selected) cs.tertiary else cs.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
                Icon(
                    imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (selected) "انتخاب شده" else "انتخاب نشده",
                    tint = if (selected) cs.tertiary else cs.onSurfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = mode.title,
                style = ty.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) cs.tertiary else cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = mode.subtitle,
                style = ty.bodySmall,
                color = if (selected) cs.onSurface.copy(alpha = 0.85f) else cs.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OutputFileRow(
    file: File,
    context: Context,
    onDelete: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val ty = MaterialTheme.typography
    val sizeMb = String.format(Locale.US, "%.1f MB", file.length() / (1024.0 * 1024.0))
    val icon = when (file.extension.lowercase()) {
        "mp4" -> Icons.Rounded.VideoFile
        "m4a", "mp3" -> Icons.Rounded.AudioFile
        else -> Icons.Rounded.Description
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cs.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { openFile(context, file) }
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = cs.secondaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = cs.onSecondaryContainer, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = ty.titleSmall,
                    color = cs.onSurface
                )
                Text(
                    text = sizeMb,
                    style = ty.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
            FilledTonalIconButton(onClick = { shareFile(context, file) }) {
                Icon(Icons.Rounded.Share, contentDescription = "اشتراک‌گذاری فایل", modifier = Modifier.size(20.dp))
            }
            IconButton(
                onClick = onDelete,
                colors = IconButtonDefaults.iconButtonColors(contentColor = cs.onSurfaceVariant)
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف فایل", modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun CompletionSuccessSvgBadge(
    orange: Color,
    orangeLight: Color,
    teal: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(78.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f

        // Soft outer glow halo (Action Orange)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orange.copy(alpha = 0.30f), orange.copy(alpha = 0.0f)),
                center = Offset(cx, cy),
                radius = r
            ),
            radius = r,
            center = Offset(cx, cy)
        )

        // Outer crisp vector ring blending Action Orange -> Teal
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

        // Core filled badge circle (Action Orange gradient)
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(orangeLight, orange),
                start = Offset(cx - r * 0.5f, cy - r * 0.5f),
                end = Offset(cx + r * 0.5f, cy + r * 0.5f)
            ),
            radius = r * 0.62f,
            center = Offset(cx, cy)
        )

        // Crisp SVG-style rounded checkmark path
        val checkPath = Path().apply {
            moveTo(cx - r * 0.25f, cy + r * 0.02f)
            lineTo(cx - r * 0.06f, cy + r * 0.20f)
            lineTo(cx + r * 0.27f, cy - r * 0.17f)
        }
        drawPath(
            path = checkPath,
            color = Color.White,
            style = Stroke(
                width = 4.2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Helper for 4-point geometric sparkle star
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

        // Geometric accent sparkles (Teal + Action Orange)
        drawSparkle(cx + r * 0.72f, cy - r * 0.62f, r * 0.16f, teal)
        drawSparkle(cx - r * 0.74f, cy - r * 0.52f, r * 0.12f, orangeLight)
        drawSparkle(cx + r * 0.78f, cy + r * 0.45f, r * 0.10f, orangeLight)
        drawCircle(color = teal, radius = 2.4.dp.toPx(), center = Offset(cx - r * 0.68f, cy + r * 0.54f))
    }
}

private fun formatFileSizeLabel(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
    else -> "$bytes B"
}

@Composable
private fun ExtractionCompletionDialog(
    report: ExtractionCompletionReport,
    onDismiss: () -> Unit,
    onOpenFile: (File) -> Unit,
    onShareFile: (File) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val ty = MaterialTheme.typography
    val orange = cs.tertiary
    val orangeLight = Color(0xFFF97316)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = cs.surfaceContainerLow,
                border = BorderStroke(1.5.dp, orange.copy(alpha = 0.85f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 24.dp)
                    .widthIn(max = 440.dp)
                    .heightIn(max = 680.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Top Action Orange -> Teal flat accent bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(orange, orangeLight, cs.primary)
                                )
                            )
                    )

                    // Scrollable content body
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Top bar with prominent Close (×) button & Vector Celebration Emblem
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                onClick = onDismiss,
                                shape = CircleShape,
                                color = orange.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, orange.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "بستن پنجره",
                                        tint = orange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CompletionSuccessSvgBadge(
                                    orange = orange,
                                    orangeLight = orangeLight,
                                    teal = cs.primary
                                )

                                // Action Orange success pill badge
                                Surface(
                                    shape = CircleShape,
                                    color = orange.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, orange.copy(alpha = 0.55f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = orange,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "دانلود با موفقیت انجام شد",
                                            style = ty.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = orange
                                        )
                                    }
                                }

                                Text(
                                    text = report.headline,
                                    style = ty.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = cs.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }

                        // Saved Files List (Name + Size + Type + Quick Open/Share)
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
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(orange)
                                        )
                                        Text(
                                            text = "فایل‌های آماده‌شده",
                                            style = ty.titleSmall,
                                            color = cs.onSurface
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = cs.primaryContainer
                                    ) {
                                        Text(
                                            text = "${report.savedFiles.size} فایل",
                                            style = ty.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = cs.onPrimaryContainer,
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
                                    val extTag = file.extension.uppercase(Locale.US).ifBlank { "FILE" }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = cs.surfaceContainer,
                                        border = BorderStroke(1.dp, cs.outlineVariant),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { onOpenFile(file) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(orange.copy(alpha = 0.15f))
                                                    .border(1.dp, orange.copy(alpha = 0.35f), RoundedCornerShape(11.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = fileIcon,
                                                    contentDescription = null,
                                                    tint = orange,
                                                    modifier = Modifier.size(21.dp)
                                                )
                                            }
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    text = file.name,
                                                    style = ty.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = cs.onSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = extTag,
                                                        style = ty.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = orange
                                                    )
                                                    Text(
                                                        text = "• ${formatFileSizeLabel(file.length())}",
                                                        style = ty.bodySmall,
                                                        color = cs.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = { onShareFile(file) },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Share,
                                                    contentDescription = "اشتراک‌گذاری",
                                                    tint = cs.primary,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                            FilledTonalIconButton(
                                                onClick = { onOpenFile(file) },
                                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                                    containerColor = orange.copy(alpha = 0.18f),
                                                    contentColor = orange
                                                ),
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayArrow,
                                                    contentDescription = "باز کردن فایل",
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Storage Path Banner (Orange + Teal flat accent)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = orange.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, orange.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(orange.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FolderOpen,
                                        contentDescription = null,
                                        tint = orange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "محل ذخیره فایل‌ها",
                                        style = ty.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = orange
                                    )
                                    Text(
                                        text = report.saveLocationLabel,
                                        style = ty.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = cs.onSurface
                                    )
                                    if (report.saveLocationSubtext.isNotBlank()) {
                                        Text(
                                            text = report.saveLocationSubtext,
                                            style = ty.bodySmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Full Smart Download 4-item breakdown
                        report.smartSummary?.let { summary ->
                            HorizontalDivider(color = cs.outlineVariant)
                            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(
                                    text = "جزئیات کامل محتوای این کلاس",
                                    style = ty.titleSmall,
                                    color = cs.onSurface
                                )
                                summary.items.forEach { item ->
                                    val isPositive = item.state == SmartItemState.SAVED ||
                                        item.state == SmartItemState.INCLUDED_IN_VIDEO
                                    val rowBg = if (isPositive) {
                                        cs.primaryContainer.copy(alpha = 0.35f)
                                    } else {
                                        cs.surfaceContainer
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(rowBg)
                                            .border(
                                                width = 1.dp,
                                                color = if (isPositive) cs.primary.copy(alpha = 0.35f) else cs.outlineVariant,
                                                shape = RoundedCornerShape(11.dp)
                                            )
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isPositive) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                                            contentDescription = null,
                                            tint = if (isPositive) cs.primary else cs.onSurfaceVariant,
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(17.dp)
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = item.label,
                                                style = ty.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = cs.onSurface
                                            )
                                            Text(
                                                text = item.detail,
                                                style = ty.bodySmall,
                                                color = cs.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Sticky Footer Action Bar
                    HorizontalDivider(color = cs.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (report.savedFiles.size == 1) {
                            OutlinedButton(
                                onClick = {
                                    val f = report.savedFiles.first()
                                    onDismiss()
                                    onOpenFile(f)
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, cs.primary),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("باز کردن فایل", style = ty.labelLarge, color = cs.primary, maxLines = 1)
                            }
                        }
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = orange,
                                contentColor = cs.onTertiary
                            ),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Text(
                                text = "متوجه شدم و بستن",
                                style = ty.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideSvgIcon(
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

        // Crisp circular gradient ring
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

        // Geometric question mark arc + stem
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

        // Question dot
        drawCircle(
            color = orangeLight,
            radius = size.minDimension * 0.065f,
            center = Offset(cx, cy + r * 0.49f)
        )
    }
}

private data class GuideStepInfo(
    val number: String,
    val title: String,
    val description: String,
    val drawableRes: Int,
    val warningNote: String? = null
)

@Composable
private fun VadanaGuideDialog(
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val ty = MaterialTheme.typography
    val orange = cs.tertiary
    val orangeLight = Color(0xFFF97316)

    val steps = remember {
        listOf(
            GuideStepInfo(
                number = "۱",
                title = "انتخاب درس در سامانه وادانا",
                description = "فیلترشکن (VPN) را خاموش کنید، وارد پنل وادانا شوید و از لیست دروس، روی نام درس موردنظر بزنید.",
                drawableRes = R.drawable.guide_step_1
            ),
            GuideStepInfo(
                number = "۲",
                title = "ورود به بخش «مشاهده آرشیو جلسات»",
                description = "در صفحه درس، زیر کادر ورود به کلاس آنلاین، روی لینک آبی «مشاهده آرشیو جلسات» بزنید.",
                drawableRes = R.drawable.guide_step_2
            ),
            GuideStepInfo(
                number = "۳",
                title = "انتخاب تب «آرشیو جلسات» و کلیک روی «مشاهده»",
                description = "مطمئن شوید تب آبی «آرشیو جلسات» فعال است؛ سپس روبه‌روی جلسه دلخواه روی گزینه «مشاهده» بزنید.",
                drawableRes = R.drawable.guide_step_3
            ),
            GuideStepInfo(
                number = "۴",
                title = "صبر برای باز شدن Adobe Connect و کپی لینک نهایی",
                description = "بعد از زدن «مشاهده»، چند ثانیه صبر کنید تا صفحه Adobe Connect لود شود و نوار آدرس بالای مرورگر به لینک آدوبی (مثل vadavc13.ec.iau.ir/...) تغییر کند؛ سپس همین لینک را کپی کرده و در برنامه جای‌گذاری کنید.",
                drawableRes = R.drawable.guide_step_4,
                warningNote = "نکته بسیار مهم: در ثانیه‌های اول آدرس بالای مرورگر هنوز لینک وادانا (vadana.../view_recording.php) است! عجله نکنید — چند ثانیه صبر کنید تا به صفحه Adobe Connect (دارای vadavc مثل vadavc13) منتقل شود و دقیقاً همان لینک آدوبی را کپی کنید."
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = cs.surfaceContainerLow,
                border = BorderStroke(1.5.dp, orange.copy(alpha = 0.85f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .widthIn(max = 460.dp)
                    .heightIn(max = 720.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Action Orange -> Teal top bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(orange, orangeLight, cs.primary)
                                )
                            )
                    )

                    // Sticky Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(orange.copy(alpha = 0.16f))
                                    .border(1.dp, orange.copy(alpha = 0.5f), RoundedCornerShape(11.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                GuideSvgIcon(
                                    orange = orange,
                                    orangeLight = orangeLight,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "راهنمای دریافت لینک کلاس",
                                    style = ty.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = cs.onSurface
                                )
                                Text(
                                    text = "در ۴ مرحله ساده لینک Adobe Connect را بگیرید",
                                    style = ty.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = orange.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, orange.copy(alpha = 0.55f)),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "بستن راهنما",
                                    tint = orange,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = cs.outlineVariant)

                    var currentStepIdx by rememberSaveable { mutableIntStateOf(0) }
                    val step = steps[currentStepIdx]

                    // Interactive Step Bar (1..4)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        steps.forEachIndexed { idx, item ->
                            val isCurrent = idx == currentStepIdx
                            val isDone = idx < currentStepIdx
                            Surface(
                                onClick = { currentStepIdx = idx },
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    isCurrent -> orange
                                    isDone -> cs.primaryContainer
                                    else -> cs.surfaceContainer
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = when {
                                        isCurrent -> orange
                                        isDone -> cs.primary.copy(alpha = 0.5f)
                                        else -> cs.outlineVariant
                                    }
                                ),
                                modifier = Modifier.weight(1f).height(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "مرحله ${item.number}",
                                        style = ty.labelSmall,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            isCurrent -> cs.onTertiary
                                            isDone -> cs.onPrimaryContainer
                                            else -> cs.onSurfaceVariant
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
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = cs.surfaceContainer,
                            border = BorderStroke(
                                width = if (step.warningNote != null) 1.5.dp else 1.dp,
                                color = if (step.warningNote != null) orange.copy(alpha = 0.7f) else cs.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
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
                                            style = ty.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = cs.onTertiary
                                        )
                                    }
                                    Text(
                                        text = step.title,
                                        style = ty.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = cs.onSurface
                                    )
                                }

                                Text(
                                    text = step.description,
                                    style = ty.bodySmall,
                                    color = cs.onSurfaceVariant
                                )

                                if (step.warningNote != null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = orange.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, orange.copy(alpha = 0.65f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.WarningAmber,
                                                contentDescription = null,
                                                tint = orange,
                                                modifier = Modifier
                                                    .padding(top = 2.dp)
                                                    .size(18.dp)
                                            )
                                            Text(
                                                text = step.warningNote,
                                                style = ty.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                color = cs.onSurface
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(12.dp))
                                ) {
                                    Image(
                                        painter = painterResource(id = step.drawableRes),
                                        contentDescription = step.title,
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    // Sticky Wizard Navigation Footer
                    HorizontalDivider(color = cs.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (currentStepIdx > 0) {
                            OutlinedButton(
                                onClick = { currentStepIdx-- },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, cs.outlineVariant),
                                modifier = Modifier.height(46.dp)
                            ) {
                                Icon(Icons.Rounded.ChevronRight, null, tint = cs.onSurface, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("قبلی", style = ty.labelLarge, color = cs.onSurface)
                            }
                        }

                        if (currentStepIdx < steps.lastIndex) {
                            Button(
                                onClick = { currentStepIdx++ },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = orange,
                                    contentColor = cs.onTertiary
                                ),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Text(
                                    text = "مرحله بعد (${currentStepIdx + 2}/${steps.size})",
                                    style = ty.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Rounded.ChevronLeft, null, modifier = Modifier.size(18.dp))
                            }
                        } else {
                            Button(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = orange,
                                    contentColor = cs.onTertiary
                                ),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Text(
                                    text = "متوجه شدم و بستن",
                                    style = ty.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun mimeTypeOf(file: File): String = when (file.extension.lowercase()) {
    "mp4" -> "video/mp4"
    "pdf" -> "application/pdf"
    "m4a" -> "audio/mp4"
    "mp3" -> "audio/mpeg"
    else -> "*/*"
}

private fun openFile(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeTypeOf(file))
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "باز کردن فایل"))
}

private fun shareFile(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeTypeOf(file)
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری فایل"))
}
