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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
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
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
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
            VadanaMaterialYouTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    VadanaAppScreen()
                }
            }
        }
    }
}

@Composable
private fun VadanaMaterialYouTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && darkTheme -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !darkTheme -> dynamicLightColorScheme(context)
        darkTheme -> darkColorScheme(
            primary = Color(0xFF8CD0FF),
            onPrimary = Color(0xFF00344E),
            primaryContainer = Color(0xFF004B6F),
            onPrimaryContainer = Color(0xFFC9E6FF),
            secondary = Color(0xFFB8C8DF),
            onSecondary = Color(0xFF223244),
            secondaryContainer = Color(0xFF39485B),
            onSecondaryContainer = Color(0xFFD4E4FB),
            tertiary = Color(0xFFD2BFFA),
            background = Color(0xFF0E1319),
            onBackground = Color(0xFFE3E9F0),
            surface = Color(0xFF0E1319),
            onSurface = Color(0xFFE3E9F0),
            surfaceVariant = Color(0xFF1C242F),
            onSurfaceVariant = Color(0xFFA9B6C8),
            surfaceContainerLowest = Color(0xFF0A0E13),
            surfaceContainerLow = Color(0xFF141B23),
            surfaceContainer = Color(0xFF19212B),
            surfaceContainerHigh = Color(0xFF222C39),
            surfaceContainerHighest = Color(0xFF2C3747),
            outlineVariant = Color(0xFF334052),
            error = Color(0xFFFFB4AB),
            errorContainer = Color(0xFF5C1515),
            onErrorContainer = Color(0xFFFFDAD6)
        )
        else -> lightColorScheme(
            primary = Color(0xFF006398),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFCDE5FF),
            onPrimaryContainer = Color(0xFF001D32),
            secondary = Color(0xFF51606F),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFD5E4F7),
            onSecondaryContainer = Color(0xFF0E1D2A),
            background = Color(0xFFF7F9FC),
            onBackground = Color(0xFF181C20),
            surface = Color(0xFFF7F9FC),
            onSurface = Color(0xFF181C20),
            surfaceVariant = Color(0xFFDFE3EB),
            onSurfaceVariant = Color(0xFF42474E),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF1F4F9),
            surfaceContainer = Color(0xFFEBEEF4),
            surfaceContainerHigh = Color(0xFFE5E8EE),
            surfaceContainerHighest = Color(0xFFDFE3E9),
            outlineVariant = Color(0xFFC2C7CF),
            error = Color(0xFFBA1A1A),
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002)
        )
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VadanaAppScreen(vm: MainViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var logsExpanded by remember { mutableStateOf(false) }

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

    Scaffold(
        containerColor = cs.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Clean Header (no decorative version badge)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Vadana Extractor",
                        style = ty.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.onBackground
                    )
                    Text(
                        text = "استخراج ویدیو، وایت‌بورد PDF و جزوه‌های وادانا",
                        style = ty.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            // Link Input Surface
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cs.surfaceContainerLow,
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
                            shape = RoundedCornerShape(16.dp),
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
                                shape = CircleShape,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("جای‌گذاری لینک", style = ty.labelLarge)
                            }

                            if (!state.isRunning) {
                                Button(
                                    onClick = vm::openNameSheetIfValid,
                                    shape = CircleShape,
                                    modifier = Modifier.weight(1.2f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("ادامه و شروع", style = ty.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // Output Mode Selector + Quality Segmented Pill
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cs.surfaceContainerLow,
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
                                    shape = RoundedCornerShape(16.dp),
                                    color = cs.secondaryContainer.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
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
                                            text = "دانلود هوشمند همه موارد موجود را یک‌جا می‌گیرد: فیلم کامل کلاس + PDF خام + PDF دست‌نویس + صوت کلاس. اگر موردی در کلاس نباشد، خودکار رد می‌شود و در پایان گزارش دقیق نمایش داده می‌شود.",
                                            style = ty.bodySmall,
                                            color = cs.onSecondaryContainer
                                        )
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
                            visible = state.smartSummary != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            state.smartSummary?.let { summary ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = cs.surfaceContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = summary.headline,
                                            style = ty.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = cs.onSurface
                                        )
                                        summary.items.forEach { item ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (item.state == SmartItemState.SAVED) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                                                    contentDescription = null,
                                                    tint = if (item.state == SmartItemState.SAVED) cs.primary else cs.onSurfaceVariant,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "${item.label}: ${item.detail}",
                                                    style = ty.bodySmall,
                                                    color = cs.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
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
                                    shape = CircleShape,
                                    color = cs.surfaceContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        VideoQuality.entries.forEach { q ->
                                            val isSelected = state.quality == q
                                            val bg by animateColorAsState(
                                                if (isSelected) cs.primaryContainer else Color.Transparent,
                                                label = "qBg"
                                            )
                                            val fg by animateColorAsState(
                                                if (isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                                label = "qFg"
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(44.dp)
                                                    .clip(CircleShape)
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

            item { Spacer(Modifier.navigationBarsPadding().height(8.dp)) }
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
        if (selected) cs.primaryContainer else cs.surfaceContainer,
        label = "modeBg"
    )
    val contentColor by animateColorAsState(
        if (selected) cs.onPrimaryContainer else cs.onSurface,
        label = "modeFg"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = container,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = mode.title,
                style = ty.titleSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = mode.subtitle,
                style = ty.bodySmall,
                color = if (selected) cs.onPrimaryContainer.copy(alpha = 0.8f) else cs.onSurfaceVariant,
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
