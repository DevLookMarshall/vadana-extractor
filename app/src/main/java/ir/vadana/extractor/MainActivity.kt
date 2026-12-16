package ir.vadana.extractor

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.vadana.extractor.core.RecordingParser
import ir.vadana.extractor.core.VideoQuality
import ir.vadana.extractor.ui.MainViewModel
import ir.vadana.extractor.ui.OutputMode
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val notifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            VadanaExpressiveTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    VadanaAppScreen()
                }
            }
        }
    }
}

@Composable
private fun VadanaExpressiveTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicDarkColorScheme(context)
    } else {
        darkColorScheme(
            primary = Color(0xFF8CD0FF),
            onPrimary = Color(0xFF00344E),
            primaryContainer = Color(0xFF004B6F),
            onPrimaryContainer = Color(0xFFC9E6FF),
            secondary = Color(0xFFB8C8DF),
            onSecondary = Color(0xFF223244),
            secondaryContainer = Color(0xFF39485B),
            onSecondaryContainer = Color(0xFFD4E4FB),
            tertiary = Color(0xFFD2BFFA),
            background = Color(0xFF0D1117),
            onBackground = Color(0xFFE6EDF5),
            surface = Color(0xFF0D1117),
            onSurface = Color(0xFFE6EDF5),
            surfaceVariant = Color(0xFF1A222E),
            onSurfaceVariant = Color(0xFFA7B4C7),
            surfaceContainerLowest = Color(0xFF090C11),
            surfaceContainerLow = Color(0xFF131922),
            surfaceContainer = Color(0xFF171E29),
            surfaceContainerHigh = Color(0xFF202938),
            surfaceContainerHighest = Color(0xFF2A3547),
            outlineVariant = Color(0xFF2F3B4E),
            error = Color(0xFFFFB4AB),
            errorContainer = Color(0xFF5C1515),
            onErrorContainer = Color(0xFFFFDAD6)
        )
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VadanaAppScreen(vm: MainViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    var logsExpanded by remember { mutableStateOf(false) }

    val cs = MaterialTheme.colorScheme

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
        containerColor = cs.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Expressive Hero Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = cs.primaryContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = cs.onPrimaryContainer,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Vadana Extractor",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = cs.onBackground,
                                letterSpacing = (-0.3).sp
                            )
                            Text(
                                text = "ویدیو، وایت‌بورد و جزوه‌های وادانا",
                                fontSize = 12.sp,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = cs.surfaceContainerHigh
                    ) {
                        Text(
                            text = "v1.4",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Expressive Link Input Container
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = cs.surfaceContainerLow,
                    tonalElevation = 2.dp,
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
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "لینک جلسه ضبط‌شده",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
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
                                    fontSize = 13.sp,
                                    color = cs.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            },
                            singleLine = true,
                            enabled = !state.isRunning,
                            shape = RoundedCornerShape(20.dp),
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
                                            contentDescription = "Clear",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
                                    if (!clip.isNullOrBlank()) {
                                        vm.onUrlChange(clip.trim(), autoOpenSheet = true)
                                    } else {
                                        Toast.makeText(context, "کلیپ‌بورد خالی است", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                enabled = !state.isRunning,
                                shape = CircleShape,
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("جای‌گذاری لینک", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }

                            if (!state.isRunning) {
                                Button(
                                    onClick = vm::openNameSheetIfValid,
                                    shape = CircleShape,
                                    modifier = Modifier.weight(1.25f).height(46.dp)
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("انتخاب نام و شروع", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Expressive 2x2 Output Mode Selector + Quality Pills
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = cs.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "نوع خروجی",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface
                        )

                        val modes = OutputMode.entries
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ModeExpressiveCard(
                                    mode = modes[0],
                                    icon = Icons.Rounded.Movie,
                                    selected = state.mode == modes[0],
                                    enabled = !state.isRunning,
                                    onClick = { vm.onModeChange(modes[0]) },
                                    modifier = Modifier.weight(1f)
                                )
                                ModeExpressiveCard(
                                    mode = modes[1],
                                    icon = Icons.Rounded.Draw,
                                    selected = state.mode == modes[1],
                                    enabled = !state.isRunning,
                                    onClick = { vm.onModeChange(modes[1]) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ModeExpressiveCard(
                                    mode = modes[2],
                                    icon = Icons.Rounded.Slideshow,
                                    selected = state.mode == modes[2],
                                    enabled = !state.isRunning,
                                    onClick = { vm.onModeChange(modes[2]) },
                                    modifier = Modifier.weight(1f)
                                )
                                ModeExpressiveCard(
                                    mode = modes[3],
                                    icon = Icons.Rounded.GraphicEq,
                                    selected = state.mode == modes[3],
                                    enabled = !state.isRunning,
                                    onClick = { vm.onModeChange(modes[3]) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = state.mode == OutputMode.VIDEO,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "کیفیت ویدیو",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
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
                                                    .clip(CircleShape)
                                                    .background(bg)
                                                    .clickable(enabled = !state.isRunning) { vm.onQualityChange(q) }
                                                    .padding(vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = when (q) {
                                                        VideoQuality.HD_720 -> "720p سریع"
                                                        VideoQuality.FHD_1080 -> "1080p"
                                                        VideoQuality.QHD_1440 -> "1440p"
                                                    },
                                                    fontSize = 12.sp,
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

            // Live Expressive Progress Card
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
                        shape = RoundedCornerShape(28.dp),
                        color = cs.surfaceContainerHigh,
                        tonalElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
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
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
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
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = cs.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                                strokeCap = StrokeCap.Round
                            )

                            Button(
                                onClick = vm::cancelExtraction,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = cs.errorContainer,
                                    contentColor = cs.onErrorContainer
                                ),
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("لغو عملیات", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Error Card
            if (state.error != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = cs.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = cs.onErrorContainer
                            )
                            Text(
                                text = state.error!!,
                                color = cs.onErrorContainer,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // Collapsible Expressive Live Debug Log
            if (state.logs.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = cs.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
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
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "لاگ فنی زنده (${state.logs.size})",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cs.onSurface
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FilledTonalIconButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("VadanaLog", state.logs.joinToString("\n")))
                                            Toast.makeText(context, "لاگ کپی شد", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = if (logsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = cs.onSurfaceVariant
                                    )
                                }
                            }

                            AnimatedVisibility(visible = logsExpanded) {
                                Column {
                                    Spacer(Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = cs.surfaceContainerLowest,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = state.logs.takeLast(30).joinToString("\n"),
                                                fontSize = 11.sp,
                                                lineHeight = 16.sp,
                                                color = cs.onSurfaceVariant,
                                                fontFamily = FontFamily.Monospace,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Output Files Section
            if (state.outputFiles.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "فایل‌های ذخیره‌شده (${state.outputFiles.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = cs.onBackground
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Downloads/VadanaExtractor",
                                    fontSize = 12.sp,
                                    color = cs.primary
                                )
                            }
                        }
                    }
                }

                items(state.outputFiles, key = { it.absolutePath }) { file ->
                    OutputFileExpressiveRow(
                        file = file,
                        context = context,
                        onDelete = { vm.deleteOutputFile(file) }
                    )
                }
            }

            item { Spacer(Modifier.navigationBarsPadding().height(12.dp)) }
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val parsedId = remember(url) {
        runCatching { RecordingParser.parseRecordingUrl(url).recId }.getOrDefault("vadana")
    }
    val ext = when (mode) {
        OutputMode.VIDEO -> ".mp4"
        OutputMode.WHITEBOARD_PDF -> ".pdf"
        OutputMode.AUDIO -> ".m4a"
        OutputMode.SLIDES -> " (پوشه)"
    }
    val previewFileName = if (customName.isNotBlank()) {
        "${sanitize(customName, parsedId)}$ext"
    } else {
        when (mode) {
            OutputMode.VIDEO -> "${parsedId}_${quality.name.lowercase()}.mp4"
            OutputMode.WHITEBOARD_PDF -> "${parsedId}_whiteboard.pdf"
            OutputMode.AUDIO -> "${parsedId}_audio.m4a"
            OutputMode.SLIDES -> "$parsedId (پوشه)"
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = cs.surfaceContainerHigh
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            text = "نام فایل خروجی را انتخاب کنید",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                        Text(
                            text = "اسم درس و شماره جلسه را بنویسید تا مرتب ذخیره شود",
                            fontSize = 12.sp,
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
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = cs.primary,
                        unfocusedBorderColor = cs.outlineVariant,
                        focusedContainerColor = cs.surfaceContainer,
                        unfocusedContainerColor = cs.surfaceContainer
                    ),
                    trailingIcon = {
                        if (customName.isNotEmpty()) {
                            IconButton(onClick = { onNameChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                )

                // Quick suffix suggestion chips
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
                            icon = {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            label = { Text(tag, fontSize = 12.sp) }
                        )
                    }
                }

                // Live Filename Preview Pill
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cs.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "نام نهایی در Downloads/VadanaExtractor:",
                                fontSize = 11.sp,
                                color = cs.onSurfaceVariant
                            )
                            Text(
                                text = previewFileName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onUseDefault,
                        shape = CircleShape,
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text("نام پیش‌فرض", fontWeight = FontWeight.Medium)
                    }
                    Button(
                        onClick = { onConfirm(customName) },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("شروع استخراج", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeExpressiveCard(
    mode: OutputMode,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (selected) cs.primaryContainer else cs.surfaceContainer,
        label = "modeBg"
    )
    val contentColor by animateColorAsState(
        if (selected) cs.onPrimaryContainer else cs.onSurface,
        label = "modeFg"
    )
    val borderColor by animateColorAsState(
        if (selected) cs.primary else Color.Transparent,
        label = "modeBorder"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = container,
        border = BorderStroke(if (selected) 1.5.dp else 0.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) cs.primary else cs.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = mode.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = mode.subtitle,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = if (selected) cs.onPrimaryContainer.copy(alpha = 0.8f) else cs.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OutputFileExpressiveRow(
    file: File,
    context: Context,
    onDelete: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sizeMb = String.format(Locale.US, "%.1f MB", file.length() / (1024.0 * 1024.0))
    val icon = when (file.extension.lowercase()) {
        "mp4" -> Icons.Rounded.VideoFile
        "m4a", "mp3" -> Icons.Rounded.AudioFile
        else -> Icons.Rounded.Description
    }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cs.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { openFile(context, file) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = cs.secondaryContainer,
                modifier = Modifier.size(42.dp)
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
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = cs.onSurface
                )
                Text(
                    text = sizeMb,
                    fontSize = 12.sp,
                    color = cs.onSurfaceVariant
                )
            }
            FilledTonalIconButton(
                onClick = { shareFile(context, file) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = "Share", modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(4.dp))
            IconButton(
                onClick = onDelete,
                colors = IconButtonDefaults.iconButtonColors(contentColor = cs.onSurfaceVariant),
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(18.dp))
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
