@file:Suppress("AssignedValueIsNeverRead")

package com.example.toolbox.message

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import coil3.request.allowHardware
import coil3.request.bitmapConfig
import coil3.request.crossfade
import com.example.toolbox.ApiAddress
import com.example.toolbox.R
import com.example.toolbox.TokenManager
import com.example.toolbox.community.UserInfoActivity
import com.example.toolbox.data.*
import com.example.toolbox.ui.theme.ToolBoxTheme
import com.example.toolbox.utils.MultiImageViewer
import com.example.toolbox.webview.WebViewActivity
import com.hrm.markdown.renderer.Markdown
import com.hrm.markdown.renderer.MarkdownTheme
import dev.chrisbanes.haze.HazeState
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.animation.*
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.SnackbarDefaults.actionColor
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.example.toolbox.ui.theme.LocalLiquidGlassEnabled
import com.example.toolbox.ui.theme.LocalLiquidGlassBlur
import com.example.toolbox.ui.theme.liquidglass.glassControl

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun FloatingChatTopBar(
    hazeState: HazeState,
    liquidBackdrop: Backdrop?,   // 新增参数
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    title: @Composable () -> Unit,
    onMoreClick: () -> Unit,
    moreMenu: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    // 修复模拟器 RenderThread 栈溢出：聊天页同时存在多个 drawBackdrop 会让渲染节点链过深/成环。
    // 传 true 时本顶栏放弃 drawBackdrop，改走下面的实心回退分支，只保留输入栏一个玻璃面。
    forceSolid: Boolean = false
) {
    val liquidGlassEnabled = LocalLiquidGlassEnabled.current
    val liquidGlassBlur = LocalLiquidGlassBlur.current
    val topBarColor = MaterialTheme.colorScheme.surface
    val buttonShape = CircleShape
    val useGlassBar = !forceSolid && liquidGlassEnabled && liquidBackdrop != null

    @Composable
    fun Modifier.glassControl(shape: androidx.compose.ui.graphics.Shape): Modifier =
        if (useGlassBar) {
            this.drawBackdrop(
                backdrop = liquidBackdrop!!,
                shape = { shape },
                effects = {
                    vibrancy()
                    blur(1.dp.toPx() * liquidGlassBlur)
                    lens(16.dp.toPx(), 32.dp.toPx())
                },
                onDrawSurface = {
                    drawRect(topBarColor.copy(alpha = 0.6f))
                },
            )
        } else {
            this.shadow(2.dp, shape)
                .clip(shape)
                .background(topBarColor)
        }

    Box(modifier = modifier.fillMaxWidth()) {
        // 渐变背景遮罩（仅非选择模式）
        if (true) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                topBarColor.copy(alpha = 0.8f),
                                topBarColor.copy(alpha = 0.6f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // 返回按钮
            if (showBackButton) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .glassControl(buttonShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = onBackClick, modifier = Modifier.size(46.dp)) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // 标题区域
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .glassControl(RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.CenterStart
            ) {
                title()
            }

            // 更多按钮
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .glassControl(buttonShape),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = onMoreClick, modifier = Modifier.size(46.dp)) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "更多",
                        modifier = Modifier.size(24.dp)
                    )
                }
                moreMenu()
            }
        }
    }
}

@Composable
fun ScheduledMessageItem(
    msg: ScheduledMessage,
    onCancel: () -> Unit,
    onCopy: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.End   // 靠右，模仿自己的消息
    ) {
        // 左侧占位：头像宽度36dp + 间距8dp = 44dp
        Spacer(modifier = Modifier.width(44.dp))

        // 气泡容器
        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = 260.dp)   // 最大宽度
        ) {
            Surface(
                modifier = Modifier
                    .combinedClickable(
                        onClick = { showMenu = true },
                        onLongClick = { showMenu = true }
                    ),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 4.dp
                ),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        msg.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(4.dp))
                    val timeText = remember(msg.scheduledAt) {
                        try {
                            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                            val date = sdf.parse(msg.scheduledAt)
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(date!!)
                        } catch (_: Exception) { "" }
                    }
                    Text(
                        timeText,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("复制") },
                    onClick = { onCopy(); showMenu = false },
                    leadingIcon = { Icon(Icons.Default.ContentCopy, null, Modifier.size(18.dp)) }
                )
                DropdownMenuItem(
                    text = { Text("取消定时") },
                    onClick = { onCancel(); showMenu = false },
                    leadingIcon = { Icon(Icons.Default.Delete, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error) }
                )
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleTimePickerBottomSheet(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currentCalendar = Calendar.getInstance()

    var selectedYear by remember { mutableIntStateOf(currentCalendar.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableIntStateOf(currentCalendar.get(Calendar.MONTH) + 1) }
    var selectedDay by remember { mutableIntStateOf(currentCalendar.get(Calendar.DAY_OF_MONTH)) }
    var selectedHour by remember { mutableIntStateOf(currentCalendar.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableIntStateOf(currentCalendar.get(Calendar.MINUTE)) }

    val yearRange = (currentCalendar.get(Calendar.YEAR) - 5)..(currentCalendar.get(Calendar.YEAR) + 5)

    val maxDay = remember(selectedYear, selectedMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "定时发送",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(20.dp))

            Text("选择日期", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WheelPicker(yearRange.toList(), selectedYear, { selectedYear = it }, Modifier.weight(1f))
                Text("年", modifier = Modifier.padding(horizontal = 4.dp))
                WheelPicker((1..12).toList(), selectedMonth, { selectedMonth = it }, Modifier.weight(1f))
                Text("月", modifier = Modifier.padding(horizontal = 4.dp))
                WheelPicker((1..maxDay).toList(), selectedDay.coerceIn(1, maxDay), { selectedDay = it }, Modifier.weight(1f))
                Text("日", modifier = Modifier.padding(horizontal = 4.dp))
            }

            Spacer(Modifier.height(20.dp))

            Text("选择时间", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WheelPicker((0..23).toList(), selectedHour, { selectedHour = it }, Modifier.weight(1f))
                Text("时", modifier = Modifier.padding(horizontal = 4.dp))
                WheelPicker((0..59).toList(), selectedMinute, { selectedMinute = it }, Modifier.weight(1f))
                Text("分", modifier = Modifier.padding(horizontal = 4.dp))
            }

            Spacer(Modifier.weight(1f))   // 将按钮推至底部

            Button(
                onClick = {
                    val calendar = Calendar.getInstance().apply {
                        set(Calendar.YEAR, selectedYear)
                        set(Calendar.MONTH, selectedMonth - 1)
                        set(Calendar.DAY_OF_MONTH, selectedDay)
                        set(Calendar.HOUR_OF_DAY, selectedHour)
                        set(Calendar.MINUTE, selectedMinute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    onConfirm(formatter.format(calendar.time))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("定时", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

/**
 * 通用滚轮选择器组件
 * @param items 数据列表
 * @param selected 当前选中项
 * @param onItemSelected 选中回调
 */
@Composable
fun WheelPicker(
    items: List<Int>,
    selected: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemHeight = 40.dp
    val visibleItems = 3

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // 初始化位置到选中项
    LaunchedEffect(items, selected) {
        val index = items.indexOf(selected)
        if (index >= 0) {
            listState.scrollToItem(index)
        }
    }

    Box(modifier = modifier.height(itemHeight * visibleItems)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 顶部占位，使首尾项能滚到中间
            item { Spacer(Modifier.height(itemHeight)) }
            items(items.size) { index ->
                val isSelected = items[index] == selected
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clickable {
                            onItemSelected(items[index])
                            coroutineScope.launch {
                                listState.animateScrollToItem(index)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = items[index].toString(),
                        fontSize = if (isSelected) 18.sp else 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            // 底部占位
            item { Spacer(Modifier.height(itemHeight)) }
        }

        // 中间选中指示条
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .align(Alignment.Center)
                .background(
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                    RoundedCornerShape(8.dp)
                )
        )
    }
}

// 需要导入
//
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledMessageListOverlay(
    messages: List<ScheduledMessage>,
    backgroundUrl: String?,
    onDismiss: () -> Unit,
    onCancel: (Int) -> Unit,
    onCopy: (String) -> Unit,
    viewModel: MessageDetailViewModel
) {
    var showTimePicker by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf("") }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.5f))) {
        if (backgroundUrl != null && backgroundUrl.isNotEmpty()) {
            AsyncImage(
                model = backgroundUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("定时消息") },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                    )
                )
            },
            bottomBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                            BasicTextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                                    .defaultMinSize(minHeight = 40.dp),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 20.sp
                                ),
                                minLines = 1,
                                maxLines = 4,
                                decorationBox = { innerTextField ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (inputText.isEmpty()) {
                                            Text(
                                                text = "输入定时消息",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        IconButton(
                            onClick = { if (inputText.isNotBlank()) showTimePicker = true },
                            enabled = inputText.isNotBlank()
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "定时发送",
                                tint = if (inputText.isNotBlank()) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            val groupedMessages = remember(messages) {
                messages.groupBy { it.scheduledAt.take(10) }
                    .toSortedMap(Comparator<String> { a, b -> a.compareTo(b) })   // 升序：旧的日期在上
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (groupedMessages.isEmpty()) {
                    item {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("暂无定时消息", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    groupedMessages.forEach { (dateKey, msgs) ->
                        item(key = "header_$dateKey") {
                            val displayDate = remember(dateKey) {
                                try {
                                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                    val date = sdf.parse(dateKey) ?: Date()
                                    val cal = Calendar.getInstance().apply { time = date }
                                    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                                    if (cal.get(Calendar.YEAR) == currentYear) {
                                        SimpleDateFormat("M月d日", Locale.getDefault()).format(date)
                                    } else {
                                        SimpleDateFormat("yyyy年M月d日", Locale.getDefault()).format(date)
                                    }
                                } catch (_: Exception) { dateKey }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ) {
                                    Text(
                                        text = "消息将于${displayDate}发送",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        items(msgs.sortedBy { it.scheduledAt }, key = { it.id }) { msg ->
                            ScheduledMessageItem(
                                msg = msg,
                                onCancel = { onCancel(msg.id) },
                                onCopy = { onCopy(msg.content) }
                            )
                        }
                    }
                }
            }
        }

        if (showTimePicker) {
            ScheduleTimePickerBottomSheet(
                onDismiss = { showTimePicker = false },
                onConfirm = { timeStr ->
                    viewModel.scheduleMessage(timeStr, inputText, emptyList())
                    inputText = ""
                    showTimePicker = false
                }
            )
        }
    }
}

// ---- Activity ----
class MessageDetailActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val chatType = intent.getIntExtra("chat_type", 1)
        val chatId = intent.getIntExtra("chat_id", 0)
        val finalChatId = if (chatId == 0) intent.getIntExtra("user_id", 0) else chatId
        val context = this
        setContent {
            ToolBoxTheme {
                val prefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
                var glassEnabled by remember {
                    mutableStateOf(prefs.getBoolean("liquid_glass_enabled", true))
                }
                var glassBlur by remember {
                    mutableFloatStateOf(prefs.getFloat("liquid_glass_blur", 3f))
                }

                DisposableEffect(prefs) {
                    val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                        when (key) {
                            "liquid_glass_enabled" -> {
                                glassEnabled = prefs.getBoolean("liquid_glass_enabled", true)
                            }
                            "liquid_glass_blur" -> {
                                glassBlur = prefs.getFloat("liquid_glass_blur", 3f)
                            }
                        }
                    }
                    prefs.registerOnSharedPreferenceChangeListener(listener)
                    onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
                }

                CompositionLocalProvider(
                    LocalLiquidGlassEnabled provides glassEnabled,
                    LocalLiquidGlassBlur provides glassBlur,
                ) {
                    val token = TokenManager.get(this)
                    val viewModel: MessageDetailViewModel = viewModel(
                        factory = token?.let { MessageDetailViewModelFactory(it, chatType, finalChatId) }
                    )

                    val hazeState = remember { HazeState() }
                    var showShareSheet by remember { mutableStateOf(false) }
                    var shareSheetMessages by remember { mutableStateOf<List<Message>>(emptyList()) }

                    val uiState by viewModel.uiState.collectAsState()
                    val announcementMessage = uiState.latestAnnouncement
                    var showScreenshotSheet by remember { mutableStateOf(false) }
                    // 顶部悬浮叠层的实测高度，用于让"第一条消息"停在顶栏下方（其余消息可滚入顶栏被玻璃模糊）
                    var topBarHeightPx by remember { mutableIntStateOf(0) }

                    val rememberedLiquidBackdrop = rememberLayerBackdrop()
                    val liquidBackdrop = if (glassEnabled) rememberedLiquidBackdrop else null

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        contentWindowInsets = WindowInsets(0.dp),
                    ) { innerPadding ->
                        // 修复 RenderThread 栈溢出：layerBackdrop 已下移到 MessageDetailScreen 内部，
                        // 只捕获"背景+列表"内容（见 MessageDetailScreen 根布局注释）；
                        // 玻璃采样面（输入栏）在层外，避免 RenderNode 成环。此处只保留 hazeSource，
                        // 供输入栏/选区的 haze 回退分支使用。
                        Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .hazeSource(hazeState)
                        ) {
                        MessageDetailScreen(
                            innerPadding = innerPadding,
                            viewModel = viewModel,
                            liquidBackdrop = liquidBackdrop,
                            topBarHeight = with(LocalDensity.current) { topBarHeightPx.toDp() }
                        )
                        if (showShareSheet && shareSheetMessages.isNotEmpty()) {
                            val shareChatName = when {
                                chatType == 2 && uiState.groupInfo != null -> uiState.groupInfo!!.name
                                uiState.otherUser != null -> uiState.otherUser!!.username
                                else -> "会话"
                            }
                            val shareChatAvatar = when {
                                chatType == 2 && uiState.groupInfo != null -> uiState.groupInfo!!.avatarUrl
                                uiState.otherUser != null -> uiState.otherUser!!.avatar
                                else -> ""
                            }
                            MessageShareBottomSheet(
                                messages = shareSheetMessages,
                                chatName = shareChatName,
                                chatAvatar = shareChatAvatar,
                                chatType = chatType,
                                onDismiss = {
                                    showShareSheet = false
                                    shareSheetMessages = emptyList()
                                },
                                onSaveImage = { bitmap ->
                                    kotlinx.coroutines.MainScope().launch { saveBitmapToGallery(this@MessageDetailActivity, bitmap) }
                                },
                                onShareImage = { bitmap -> shareBitmap(this@MessageDetailActivity, bitmap) }
                            )
                        } // 关闭 if (showShareSheet...)
                        } // 关闭 content Box（hazeSource）
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .zIndex(100f)
                                .onSizeChanged { topBarHeightPx = it.height }
                                .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {}
                        ) {
                            AnimatedContent(
                                targetState = uiState.selectionMode,
                                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                                label = "topbar"
                            ) { isSelecting ->
                                if (isSelecting) {
                                    val selectedIds = uiState.selectedMessages.toSet()
                                    val selectedMsgs = uiState.messages.filter { it.effectiveMsgId in selectedIds }
                                    var showSelectionMenu by remember { mutableStateOf(false) }

                                    FloatingChatTopBar(
                                        hazeState = hazeState,
                                        showBackButton = true,
                                        onBackClick = { viewModel.exitSelectionMode() },
                                        title = {
                                            Row(
                                                modifier = Modifier.padding(start = 12.dp).height(46.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text("已选中", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text("${selectedMsgs.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text("条", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            }
                                        },
                                        onMoreClick = { showSelectionMenu = true },
                                        liquidBackdrop = liquidBackdrop,
                                        moreMenu = {
                                            DropdownMenu(
                                                expanded = showSelectionMenu,
                                                onDismissRequest = { showSelectionMenu = false },
                                                modifier = Modifier.background(
                                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    RoundedCornerShape(24.dp)
                                                )
                                            ) {
                                                if (selectedMsgs.isNotEmpty() && selectedMsgs.all { it.isMine }) {
                                                    DropdownMenuItem(
                                                        text = { Text("撤回") },
                                                        onClick = {
                                                            showSelectionMenu = false
                                                            viewModel.recallSelectedMessages()
                                                        },
                                                        leadingIcon = {
                                                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        }
                                                    )
                                                }
                                                if (selectedMsgs.size == 1 && selectedMsgs.first().content.isNotBlank()) {
                                                    DropdownMenuItem(
                                                        text = { Text("复制") },
                                                        onClick = {
                                                            showSelectionMenu = false
                                                            val clipboard = context.getSystemService(ClipboardManager::class.java)
                                                            clipboard?.setPrimaryClip(ClipData.newPlainText("text", selectedMsgs.first().content))
                                                            Toast.makeText(context, "已复制", Toast.LENGTH_SHORT).show()
                                                            viewModel.exitSelectionMode()
                                                        },
                                                        leadingIcon = {
                                                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        }
                                                    )
                                                }
                                                if (selectedMsgs.size == 1 && selectedMsgs.first().isMine && selectedMsgs.first().content.isNotBlank()) {
                                                    DropdownMenuItem(
                                                        text = { Text("编辑") },
                                                        onClick = {
                                                            showSelectionMenu = false
                                                            viewModel.startEditMessage(selectedMsgs.first())
                                                            viewModel.exitSelectionMode()
                                                        },
                                                        leadingIcon = {
                                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        }
                                                    )
                                                }
                                                DropdownMenuItem(
                                                    text = { Text("截图") },
                                                    onClick = {
                                                        showSelectionMenu = false
                                                        showScreenshotSheet = true
                                                    },
                                                    leadingIcon = {
                                                        Icon(Icons.Default.Crop, contentDescription = null, modifier = Modifier.size(18.dp))
                                                    }
                                                )
                                            }
                                        }
                                    )

                            } else {
                                Column {
                                    var showMoreMenu by remember { mutableStateOf(false) }

                                    FloatingChatTopBar(
                                        hazeState = hazeState,
                                        showBackButton = true,
                                        onBackClick = { finish() },
                                        liquidBackdrop = liquidBackdrop,
                                        title = {
                                            if (chatType == 2 && uiState.groupInfo != null) {
                                                val group = uiState.groupInfo!!
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clickable {
                                                            val intent = Intent(
                                                                this@MessageDetailActivity,
                                                                GroupInfoActivity::class.java
                                                            ).apply {
                                                                putExtra("group_id", chatId)
                                                                putExtra("is_joined", true)
                                                                putExtra("group_name", group.name)
                                                                putExtra("group_avatar", group.avatarUrl)
                                                                putExtra("group_description", group.description)
                                                                putExtra("group_members_count", group.membersCount)
                                                                putExtra("group_created_at", group.createdAt)
                                                                putExtra("group_is_private", group.isPrivate)
                                                            }
                                                            startActivity(intent)
                                                        }
                                                ) {
                                                    AsyncImage(
                                                        model = if (group.avatarUrl.startsWith("http")) group.avatarUrl else "${ApiAddress}uploads/${group.avatarUrl}",
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .size(36.dp)
                                                            .clip(CircleShape)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Column {
                                                        Text(group.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                                        val typingText by viewModel.typingText.collectAsState()
                                                        Text(
                                                            typingText ?: "${group.membersCount} 名成员",
                                                            fontSize = 12.sp,
                                                            color = if (typingText != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            } else if (uiState.otherUser != null) {
                                                val otherUser = uiState.otherUser!!
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clickable {
                                                            startActivity(
                                                                Intent(
                                                                    this@MessageDetailActivity,
                                                                    UserInfoActivity::class.java
                                                                ).apply {
                                                                    putExtra("userId", otherUser.id)
                                                                }
                                                            )
                                                        }
                                                ) {
                                                    AsyncImage(model = otherUser.avatar, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape))
                                                    Spacer(Modifier.width(8.dp))
                                                    val typingText by viewModel.typingText.collectAsState()
                                                    Column {
                                                        Text(
                                                            if (typingText != null) "正在输入中..." else otherUser.username,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 16.sp
                                                        )
                                                    }
                                                }
                                            } else {
                                                Text("聊天详情")
                                            }
                                        },
                                        onMoreClick = { showMoreMenu = true },
                                        moreMenu = {
                                            DropdownMenu(
                                                expanded = showMoreMenu,
                                                onDismissRequest = { showMoreMenu = false },
                                                containerColor = MaterialTheme.colorScheme.surface,

                                                shape = RoundedCornerShape(24.dp)
                                            ) {
                                                DropdownMenuItem(
                                                    text = { Text("刷新") },
                                                    onClick = {
                                                        showMoreMenu = false
                                                        viewModel.refresh()
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            Icons.Default.Refresh,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(22.dp),
                                                            tint = actionColor
                                                        )
                                                    }
                                                )
                                                // 可在此添加更多菜单项
                                            }
                                        }
                                    )

                                    if (announcementMessage != null && uiState.chatType == 2) {
                                        AnnouncementBanner(
                                            message = announcementMessage!!,
                                            onClick = {
                                                val intent = Intent(this@MessageDetailActivity, AnnouncementDetailActivity::class.java).apply {
                                                    putExtra("group_id", uiState.chatId)
                                                    putExtra("is_admin", uiState.isAdmin)
                                                }
                                                startActivity(intent)
                                            },
                                            hazeState = hazeState,
                                            liquidBackdrop = liquidBackdrop
                                        )
                                    }
                                }
                            }
                        }
                        }
                        } // 关闭 外层 Box（内容 + 顶栏叠加）
                    }
                }
            }
        }
    }
}
@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
fun MessageDetailScreen(
    innerPadding: PaddingValues,
    viewModel: MessageDetailViewModel,
    liquidBackdrop: LayerBackdrop? = null,
    topBarHeight: Dp = 0.dp
) {

    val context = LocalContext.current

    var showScreenshotSheet by remember { mutableStateOf(false) }
    val uiState by viewModel.uiState.collectAsState()
    val settingsStorage = remember { com.example.toolbox.settings.SettingsStorage(context) }
    val bubbleCornerRadius by settingsStorage.bubbleCornerRadiusFlow.collectAsState(initial = 16f)
    val bubbleOpacity by settingsStorage.bubbleOpacityFlow.collectAsState(initial = 0.9f)
    val backgroundUrl by viewModel.backgroundUrl.collectAsState()
    var showScheduleMenu by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showScheduledList by remember { mutableStateOf(false) }
    val hazeState = remember { HazeState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current
    var firstMessageId by remember { mutableStateOf<String?>(null) }
    val density = LocalDensity.current

    val isUploading by viewModel.isUploading.collectAsState()
    val uploadProgress by viewModel.uploadProgress.collectAsState()

    LaunchedEffect(
        uiState.messages.size,
        uiState.groupInfo,
        uiState.otherUser,
        uiState.isLoading
    ) {
        // 初始化加载效果
    }

    LaunchedEffect(viewModel) {
        viewModel.toastMessage.collect {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        viewModel.handleImageSelected(uri, context, scope)
    }

    val recallDialog by viewModel.recallDialog.collectAsState()
    val listState = rememberLazyListState()
    // 消息列表区域高度（浮动头像定位要用）
    var messageListHeightPx by remember { mutableIntStateOf(0) }
    var showScrollToBottom by remember { mutableStateOf(false) }
    var unreadCount by remember { mutableIntStateOf(0) }
    var showImageViewer by remember { mutableStateOf(false) }
    var imageViewerUrls by remember { mutableStateOf<List<String>>(emptyList()) }
    var imageViewerInitialPage by remember { mutableIntStateOf(0) }
    val replyTo by viewModel.replyTo.collectAsState()
    val bottomPaddingForList = when {
        uiState.editingMessage != null || replyTo != null -> 140.dp
        uiState.selectedImages.isNotEmpty() -> 100.dp
        else -> 80.dp
    }
    // 输入区实际高度（随编辑/回复/上传条变化），消息列表底部据此预留，避免最后一条消息被输入框挡住
    var inputAreaHeightPx by remember { mutableIntStateOf(0) }
    val listBottomPadding = if (inputAreaHeightPx > 0) {
        with(LocalDensity.current) { inputAreaHeightPx.toDp() } + 8.dp
    } else {
        bottomPaddingForList
    }
    // 顶栏为悬浮叠加层：第一条消息应停留在顶栏下方（不被玻璃模糊），其余消息可滚入顶栏被模糊
    val listTopPadding = if (topBarHeight > 0.dp) topBarHeight + 8.dp else 96.dp
    val selectionMode = uiState.selectionMode
    val selectedMessages = uiState.selectedMessages
    var showMenuMsgId by remember { mutableStateOf<String?>(null) }

    val floatingAvatarState by remember {
        derivedStateOf {
            if (uiState.chatType != 2) return@derivedStateOf Triple(false, "", false)

            val visibleItems = listState.layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty() || uiState.messages.isEmpty()) {
                Triple(false, "", false)
            } else {
                val topVisibleItem = visibleItems.minByOrNull { it.index }
                if (topVisibleItem == null) {
                    Triple(false, "", false)
                } else {
                    val firstVisibleIndex = topVisibleItem.index
                    val message = uiState.messages.getOrNull(firstVisibleIndex)

                    if (message == null || message.isRecalled || message.isMine || message.isSystem) {
                        Triple(false, "", false)
                    } else {
                        val itemHeightDp = with(density) { topVisibleItem.size.toDp() }.value
                        val visibleHeightDp = with(density) {
                            (topVisibleItem.size + topVisibleItem.offset.coerceAtMost(0)).toDp()
                        }.value
                        val hasEnoughSpace = visibleHeightDp >= 44 && itemHeightDp >= 44
                        val isFirstLoad = firstMessageId == null && visibleHeightDp >= 44

                        val currentIndex = uiState.messages.indexOfFirst {
                            it.effectiveMsgId == message.effectiveMsgId
                        }
                        val newerMessage = if (currentIndex > 0) {
                            uiState.messages[currentIndex - 1]
                        } else {
                            null
                        }
                        val olderMessage = if (currentIndex < uiState.messages.size - 1) {
                            uiState.messages[currentIndex + 1]
                        } else {
                            null
                        }
                        val isLastFromSender = newerMessage == null || newerMessage.isRecalled || newerMessage.isSystem || newerMessage.senderId != message.senderId
                        val hasOtherSameSender = (newerMessage != null &&
                                !newerMessage.isRecalled &&
                                !newerMessage.isSystem &&
                                newerMessage.senderId == message.senderId &&
                                !isLastFromSender) ||
                                (olderMessage != null &&
                                        !olderMessage.isRecalled &&
                                        !olderMessage.isSystem &&
                                        olderMessage.senderId == message.senderId)

                        if (hasEnoughSpace || isFirstLoad) {
                            Triple(true, message.displayAvatar, message.isMine)
                        } else if (hasOtherSameSender && message.displayAvatar.isNotEmpty()) {
                            Triple(true, message.displayAvatar, message.isMine)
                        } else {
                            Triple(false, "", false)
                        }
                    }
                }
            }
        }
    }

    val showFloatingAvatar = floatingAvatarState.first
    val floatingAvatarUrl = floatingAvatarState.second
    val floatingAvatarIsMine = floatingAvatarState.third

    val firstVisibleIndex = remember {
        derivedStateOf { listState.layoutInfo.visibleItemsInfo.firstOrNull()?.index }
    }

    val shouldHideFloating = remember(density) {
        derivedStateOf {
            val topMsg = uiState.messages.getOrNull(firstVisibleIndex.value ?: -1)
            topMsg != null && !topMsg.isRecalled && !topMsg.isSystem && !topMsg.isMine &&
                    listState.layoutInfo.visibleItemsInfo.firstOrNull()?.let { itemInfo ->
                        with(density) {
                            itemInfo.offset > 0 && itemInfo.size > 44.dp.toPx()
                        }
                    } ?: false
        }
    }

    val topVisibleMessage by remember {
        derivedStateOf {
            val visibleItems = listState.layoutInfo.visibleItemsInfo
            if (visibleItems.isNotEmpty()) {
                val topIndex = visibleItems.minByOrNull { it.index }?.index
                topIndex?.let { uiState.messages.getOrNull(it) }
            } else {
                null
            }
        }
    }

    val topVisibleMessageId = topVisibleMessage?.msgId

    LaunchedEffect(listState) {
        snapshotFlow {
            val vi = listState.layoutInfo.visibleItemsInfo
            if (vi.isNotEmpty()) {
                vi.last().index >= listState.layoutInfo.totalItemsCount - 5 &&
                        uiState.hasMore &&
                        !uiState.isLoadingMore &&
                        !uiState.isRefreshing
            } else {
                false
            }
        }
            .distinctUntilChanged()
            .filter { it }
            .collect {
                viewModel.loadMore()
            }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            val vi = listState.layoutInfo.visibleItemsInfo
            if (vi.isNotEmpty()) vi.first().index == 0 else true
        }
            .distinctUntilChanged()
            .collect { atBottom ->
                showScrollToBottom = !atBottom
                if (atBottom) {
                    unreadCount = 0
                    if (uiState.messages.isNotEmpty()) {
                        firstMessageId = uiState.messages.first().effectiveMsgId
                    }
                }
            }
    }

    LaunchedEffect(uiState.messages) {
        if (uiState.messages.isEmpty()) return@LaunchedEffect
        val cur = uiState.messages.first().effectiveMsgId
        if (firstMessageId != null && cur != firstMessageId) {
            if (showScrollToBottom) {
                unreadCount += 1
            } else {
                listState.scrollToItem(0)
                unreadCount = 0
            }
        }
        firstMessageId = cur
    }

    val scrollToBottom: () -> Unit = {
        scope.launch {
            listState.animateScrollToItem(0)
            unreadCount = 0
            if (uiState.messages.isNotEmpty()) {
                firstMessageId = uiState.messages.first().effectiveMsgId
            }
        }
    }

    if (showImageViewer) {
        MultiImageViewer(
            images = imageViewerUrls,
            initialPage = imageViewerInitialPage,
            isVisible = showImageViewer,
            onDismiss = { showImageViewer = false }
        )
    }

    BackHandler(enabled = selectionMode) {
        viewModel.exitSelectionMode()
    }
    BackHandler(enabled = showScheduledList) {
        showScheduledList = false
    }

    // ==============================
    // 👇 悬浮布局核心结构 👇
    // ==============================
    Box(modifier = Modifier.fillMaxSize()) {
        // 修复 RenderThread 栈溢出：layerBackdrop 只捕获"玻璃后面的内容"（背景 + 列表）。
        // 玻璃采样面（输入栏 glassControl / drawBackdrop）必须以兄弟节点放在本层之外
        // （与主屏 LiquidBottomTabs、murexide 的 Scaffold bottomBar 结构一致）；
        // 否则采样面位于自己采样的层内部，RenderNode 成环，prepareTreeImpl 无限递归 → 栈溢出。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (liquidBackdrop != null) Modifier.layerBackdrop(liquidBackdrop!!)
                    else Modifier
                )
        ) {
        // 玻璃层底衬：保证 layerBackdrop 捕获的层里始终有不透明内容（背景色），
        // 玻璃面（blur/lens）才有东西可采样，否则无壁纸时层内是透明的，
        // 玻璃看起来会退化成普通圆角面板。有壁纸时背景图盖在它上面。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        )
        // 1. 统一的背景层
        val backgroundUrl by viewModel.backgroundUrl.collectAsState()
        backgroundUrl?.takeIf { it.isNotEmpty() }?.let { bgUrl ->
            AsyncImage(
                model = bgUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 2. 主要内容区（好友提示 + 消息列表）
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            if (uiState.chatType == 1 && uiState.relationship != "friend") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = listTopPadding), // 未加好友提示避开悬浮顶栏
                    color = MaterialTheme.colorScheme.errorContainer,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "你们不是好友，此对话具有时限性",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    val token = TokenManager.get(context) ?: return@launch
                                    val friendId = uiState.otherUser?.id ?: return@launch
                                    if (sendFriendRequest(token, friendId)) {
                                        Toast.makeText(
                                            context,
                                            "好友请求已发送",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(context, "发送失败", Toast.LENGTH_SHORT)
                                            .show()
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.PersonAdd, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("添加好友")
                        }
                    }
                }
            }

            // 消息列表层
            Box(
                modifier = Modifier
                    .weight(1f)
                    .onSizeChanged { messageListHeightPx = it.height }
            ) {
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = { viewModel.refresh() },
                    modifier = Modifier.fillMaxSize()
                ) {


                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        reverseLayout = true,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(
                            top = listTopPadding, // 第一条消息停在悬浮顶栏下方
                            bottom = innerPadding.calculateBottomPadding() + listBottomPadding // 与输入栏高度联动，避免最后一条被遮挡
                        )
                    ) {
                        items(
                            items = uiState.messages,
                            key = { it.effectiveMsgId }
                        ) { message ->
                            val index = uiState.messages.indexOf(message)

                            val newerMessage = uiState.messages.getOrNull(index - 1)
                            val olderMessage = uiState.messages.getOrNull(index + 1)

                            val isFirstFromSender =
                                olderMessage == null || olderMessage.isRecalled || olderMessage.isSystem || olderMessage.senderId != message.senderId
                            val isLastFromSender =
                                newerMessage == null || newerMessage.isRecalled || newerMessage.isSystem || newerMessage.senderId != message.senderId
                            val isOlderSameSender =
                                olderMessage != null && !olderMessage.isRecalled && !olderMessage.isSystem && olderMessage.senderId == message.senderId
                            val isNewerSameSender =
                                newerMessage != null && !newerMessage.isRecalled && !newerMessage.isSystem && newerMessage.senderId == message.senderId

                            val isTopVisibleItem = message.msgId == topVisibleMessageId
                            val shouldShowItemAvatar = if (isTopVisibleItem) {
                                !showFloatingAvatar && (isLastFromSender || isFirstFromSender)
                            } else {
                                isLastFromSender
                            }

                            val avatarAlignment =
                                if (isTopVisibleItem && shouldShowItemAvatar) {
                                    if (isLastFromSender) Alignment.Top else Alignment.Bottom
                                } else {
                                    Alignment.Bottom
                                }

                            val targetMessageId by viewModel.targetMessageId.collectAsState()
                            val isLoadingAtPage by viewModel.isLoadingAtPage.collectAsState()

                            val isHighlighted = message.effectiveMsgId == targetMessageId

                            val isMenuOpen = showMenuMsgId != null
                            val isCurrentMsg = message.effectiveMsgId == showMenuMsgId
                            val itemAlpha = if (isMenuOpen && !isCurrentMsg) 0.4f else 1f

                            LaunchedEffect(targetMessageId) {
                                if (targetMessageId != null) {
                                    withTimeoutOrNull(2000) {
                                        snapshotFlow {
                                            uiState.messages.firstOrNull { it.effectiveMsgId == targetMessageId }
                                        }.first { it != null }
                                    }
                                    val targetIndex =
                                        uiState.messages.indexOfFirst { it.effectiveMsgId == targetMessageId }
                                    if (targetIndex != -1) {
                                        listState.animateScrollToItem(targetIndex)
                                        Toast.makeText(
                                            context,
                                            "已滚动到索引 $targetIndex",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        delay(3000)
                                        viewModel.clearTargetMessageId()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "未找到目标消息，无法滚动",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }

                            Box(modifier = Modifier.graphicsLayer(alpha = itemAlpha)) {
                                MessageBubble(
                                    context = context,
                                    clipboard = clipboard,
                                    message = message,
                                    onRecall = { viewModel.showRecallDialog(message.effectiveMsgId) },
                                    onEdit = { viewModel.startEditMessage(message) },
                                    onImageClick = { urls, idx ->
                                        imageViewerUrls = urls
                                        imageViewerInitialPage = idx
                                        showImageViewer = true
                                    },
                                    onReply = { viewModel.setReplyTo(message) },
                                    isAdmin = uiState.isAdmin,
                                    // 头像统一交给 FloatingAvatarsLayer 绘制（与参考项目一致）
                                    showAvatar = false,
                                    isOlderSameSender = isOlderSameSender,
                                    isNewerSameSender = isNewerSameSender,
                                    isLastFromSender = isLastFromSender, 
                                    avatarAlignment = avatarAlignment,
                                    chatType = uiState.chatType,
                                    showDate = message.showDate,
                                    dateString = message.dateIndicator,
                                    isSelectionMode = selectionMode,
                                    isSelected = message.effectiveMsgId in selectedMessages,
                                    onLongPress = { viewModel.enterSelectionMode(message) },
                                    isFirstFromSender = isFirstFromSender,
                                    onClickInSelectionMode = {
                                        viewModel.toggleMessageSelection(
                                            message
                                        )
                                    },
                                    showMenu = showMenuMsgId == message.effectiveMsgId && !selectionMode,
                                    onShowMenuChanged = { msgId ->
                                        if (!selectionMode) {
                                            showMenuMsgId =
                                                if (showMenuMsgId == msgId) null else msgId
                                        }
                                    },
                                    onTimeClick = {
                                        val intent =
                                            Intent(context, HeatmapActivity::class.java).apply {
                                                putExtra("chat_type", uiState.chatType)
                                                putExtra("chat_id", uiState.chatId)
                                            }
                                        context.startActivity(intent)
                                    },
                                    onDateClick = { dateString ->
                                        val intent =
                                            Intent(context, HeatmapActivity::class.java).apply {
                                                putExtra("chat_type", uiState.chatType)
                                                putExtra("chat_id", uiState.chatId)
                                                putExtra("date_string", dateString)
                                            }
                                        context.startActivity(intent)
                                    },
                                    onCollectSticker = { viewModel.collectSticker(it) },
                                    onDeleteSticker = { viewModel.deleteSticker(it) },
                                    onCollectImageAsSticker = { viewModel.collectImageAsSticker(it) },
                                    onDeleteMessage = { viewModel.deleteMessage(it) },
                                    onShareClick = { msg ->
                                        // 分享消息的实现（如果需要）
                                    },
                                    onToggleAnnouncement = { msg ->
                                        viewModel.toggleAnnouncement(msg.effectiveMsgId) { success ->
                                            if (success) {
                                                Toast.makeText(
                                                    context,
                                                    if (msg.isAnnouncement == true) "已取消公告" else "已设置公告",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                viewModel.refresh()
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    "操作失败，请重试",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    },
                                    bubbleOpacity = bubbleOpacity,
                                    bubbleCornerRadius = bubbleCornerRadius,
                                    isHighlighted = isHighlighted,
                                    onAtUser = { userId, username ->
                                        val newText = if (uiState.inputText.endsWith(" ")) {
                                            "${uiState.inputText}@$username "
                                        } else {
                                            "${uiState.inputText} @$username "
                                        }
                                        viewModel.updateInputText(newText)
                                        viewModel.addMentionUser(userId, username)
                                    }
                                )
                            }
                        }

                        if (uiState.isLoadingMore) {
                            item {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ContainedLoadingIndicator()
                                }
                            }
                        }
                    }
                }

                if (uiState.error != null && uiState.messages.isEmpty()) {
                    Text(
                        "错误: ${uiState.error}",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // ===== 浮动头像层（与参考项目一致：每个发送者分组底部一个头像）=====
                if (uiState.chatType == 2) {
                    // 时间（日期）指示器高度：连续消息都带日期时同样要参与头像定位，防止错乱
                    val dateIndicatorHeightPx = with(density) { 40.dp.toPx() }
                    FloatingAvatarsLayer(
                        listState = listState,
                        messages = uiState.messages,
                        listHeightPx = messageListHeightPx,
                        bottomInsetPx = with(density) { listBottomPadding.toPx() },
                        showMine = false,
                        dateIndicatorHeightPx = dateIndicatorHeightPx,
                        onAvatarClick = { message ->
                            message.senderId?.let { senderId ->
                                val intent = Intent(context, UserInfoActivity::class.java).apply {
                                    putExtra("userId", senderId)
                                }
                                context.startActivity(intent)
                            }
                        },
                        onAvatarLongClick = { message ->
                            message.senderId?.let { senderId ->
                                val name = message.displayName
                                if (name.isNotBlank()) {
                                    val newText = if (uiState.inputText.endsWith(" ")) {
                                        "${uiState.inputText}@$name "
                                    } else {
                                        "${uiState.inputText} @$name "
                                    }
                                    viewModel.updateInputText(newText)
                                    viewModel.addMentionUser(senderId, name)
                                }
                            }
                        },
                        modifier = Modifier.matchParentSize()
                    )
                }

                // ===== 滚动时列表顶部的「月/日」指示器 =====
                // 只在滑动时出现，位于列表顶部（顶栏/群公告之外），半透明 + 大圆角
                val isListScrolling by remember {
                    derivedStateOf { listState.isScrollInProgress }
                }
                val scrollingDateText by remember {
                    derivedStateOf {
                        val visibleItems = listState.layoutInfo.visibleItemsInfo
                        // 反序列表：屏幕最上方的是索引最大的可见项
                        val topIndex = visibleItems.maxByOrNull { it.index }?.index
                        val topMessage = topIndex?.let { uiState.messages.getOrNull(it) }
                        val time = topMessage?.sendTime?.takeIf { it > 0 }
                        time?.let {
                            SimpleDateFormat("M月d日", Locale.getDefault()).format(Date(it))
                        }
                    }
                }
                // 用透明度动画代替 AnimatedVisibility，避免与外层 ColumnScope 的重载冲突
                val dateChipAlpha by animateFloatAsState(
                    targetValue = if (isListScrolling && scrollingDateText != null && !selectionMode) 1f else 0f,
                    animationSpec = tween(200),
                    label = "scroll_date_chip_alpha"
                )
                if (dateChipAlpha > 0.01f) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            // 位于悬浮顶栏/群公告下方，不进入它们
                            .padding(top = listTopPadding)
                            .graphicsLayer { alpha = dateChipAlpha }
                    ) {
                        Text(
                            text = scrollingDateText.orEmpty(),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                if (uiState.chatType == 2 && uiState.hasAtMessage) {
                    AnimatedAtMessageButton(
                        unreadCount = uiState.atMessages.size,
                        onClick = {
                            val firstAtMessage = uiState.atMessages.firstOrNull()
                            if (firstAtMessage != null) {
                                // 调试 Toast：显示即将跳转的消息 ID
                                Toast.makeText(
                                    context,
                                    "点击跳转: ${firstAtMessage.effectiveMsgId}",
                                    Toast.LENGTH_SHORT
                                ).show()
                                viewModel.jumpToAtMessage(firstAtMessage.effectiveMsgId)
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 80.dp, end = 16.dp)
                    )
                }


                val shouldShowBottomButton = showScrollToBottom || unreadCount > 0
                AnimatedScrollToBottomButton(
                    visible = shouldShowBottomButton,
                    unreadCount = unreadCount,
                    onClick = scrollToBottom,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 80.dp, end = 16.dp)
                        .zIndex(100f)
                )
            }
        }
        } // 关闭内容层（layerBackdrop 只捕获背景+列表，输入栏在其外）
        // ==============================
        // 👇 3. 悬浮在底部的操作栏 (无任何省略) 👇
        // ==============================
        if (selectionMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .hazeEffect(state = hazeState, style = HazeMaterials.thin())
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = { viewModel.recallSelectedMessages() }) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("撤回")
                }

                Button(onClick = { /* 转发选中 */ }) {
                    Icon(Icons.Filled.Share, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("转发")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    // 键盘弹起时输入栏随之整体上移（参考项目的 imePadding），
                    // 并悬浮在系统导航条之上，不贴底边
                    .imePadding()
                    .navigationBarsPadding()
                    .onSizeChanged { inputAreaHeightPx = it.height }
            ) {
<<<<<<< HEAD
=======
                replyTo?.let { repliedMessage ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .width(3.dp)
                                    .height(32.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary,
                                        RoundedCornerShape(2.dp)
                                    )
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    repliedMessage.displayName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    if (repliedMessage.contentType == 7 || repliedMessage.isSticker) "表情消息"
                                    else if (repliedMessage.content.isEmpty() && repliedMessage.images.isNotEmpty()) "[图片]"
                                    else if (repliedMessage.content.isEmpty()) "消息"
                                    else repliedMessage.content,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { viewModel.clearReplyTo() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, "取消引用", Modifier.size(16.dp))
                            }
                        }
                    }
                }

>>>>>>> 98534a590a330b1b40c9d6626d305658e5f0f1b2
                val emojiPanelVisible by viewModel.emojiPanelVisible.collectAsState()
                val emojis by viewModel.emojis.collectAsState()
                val isLoadingEmojis by viewModel.isLoadingEmojis.collectAsState()
                // 表情面板切回键盘时用于重新聚焦输入框
                val inputFocusRequester = remember { FocusRequester() }
                val focusManager = LocalFocusManager.current
                val keyboardController = LocalSoftwareKeyboardController.current
                val liquidGlassEnabled = LocalLiquidGlassEnabled.current
                // 输入栏圆角调大（28dp），更接近参考项目的圆润观感
                val bottomBarShape = RoundedCornerShape(28.dp)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp)
                        .then(
                            if (liquidGlassEnabled && liquidBackdrop != null) {
                                Modifier.glassControl(
                                    shape = bottomBarShape,
                                    liquidBackdrop = liquidBackdrop,
                                    hazeState = hazeState,
                                    useGlassBar = true,
                                    isInteractive = false
                                )
                            } else {
                                // 关闭液态玻璃时与顶栏一致：实心圆角面板（避免 haze 回退导致透明）
                                Modifier
                                    .shadow(2.dp, bottomBarShape)
                                    .clip(bottomBarShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainer)
                            }
                        )
                ) {
                    Column {
<<<<<<< HEAD
                    // 引用/编辑提示行都放进输入栏的玻璃胶囊内部，做成参考项目那种小胶囊条
                    AnimatedVisibility(
                        visible = replyTo != null,
                        enter = fadeIn(animationSpec = tween(150)) + expandVertically(animationSpec = tween(150)),
                        exit = fadeOut(animationSpec = tween(150)) + shrinkVertically(animationSpec = tween(150))
                    ) {
                        replyTo?.let { repliedMessage ->
                            ComposerContextChip(
                                title = repliedMessage.displayName,
                                subtitle = if (repliedMessage.contentType == 7 || repliedMessage.isSticker) "表情消息"
                                else if (repliedMessage.content.isEmpty() && repliedMessage.images.isNotEmpty()) "[图片]"
                                else if (repliedMessage.content.isEmpty()) "消息"
                                else repliedMessage.content,
                                onClose = { viewModel.clearReplyTo() }
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = uiState.editingMessage != null,
                        enter = fadeIn(animationSpec = tween(150)) + expandVertically(animationSpec = tween(150)),
                        exit = fadeOut(animationSpec = tween(150)) + shrinkVertically(animationSpec = tween(150))
                    ) {
                        Column {
                            uiState.editingMessage?.let { editingMsg ->
                                ComposerContextChip(
                                    title = "编辑消息",
                                    subtitle = editingMsg.content.take(30).ifEmpty { "图片消息" },
                                    onClose = { viewModel.cancelEditMessage() }
                                )
                            }
                            if (uiState.editingImages.isNotEmpty()) {
                                LazyRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(uiState.editingImages.size) { index ->
                                        Box(Modifier
                                            .size(60.dp)
                                            .clip(RoundedCornerShape(4.dp))) {
                                            AsyncImage(
                                                model = uiState.editingImages[index],
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            IconButton(
                                                onClick = { viewModel.removeEditingImage(index) },
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(18.dp)
                                                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                            ) {
                                                Icon(Icons.Default.Close, "移除", Modifier.size(10.dp), tint = Color.White)
                                            }
=======
                    // 编辑消息提示与输入框共用一个玻璃胶囊（参考项目：编辑行在输入栏容器内），纵向排列不重叠
                    uiState.editingMessage?.let { editingMsg ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "编辑消息",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    editingMsg.content.take(30).ifEmpty { "图片消息" },
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { viewModel.cancelEditMessage() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, "取消编辑", Modifier.size(16.dp))
                            }
                        }
                        if (uiState.editingImages.isNotEmpty()) {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(uiState.editingImages.size) { index ->
                                    Box(Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(4.dp))) {
                                        AsyncImage(
                                            model = uiState.editingImages[index],
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        IconButton(
                                            onClick = { viewModel.removeEditingImage(index) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(18.dp)
                                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Close, "移除", Modifier.size(10.dp), tint = Color.White)
>>>>>>> 98534a590a330b1b40c9d6626d305658e5f0f1b2
                                        }
                                    }
                                }
                            }
                        }
                    }
                    MessageInput(
                        inputText = if (uiState.editingMessage != null) uiState.editingContent else uiState.inputText,
                        selectedImages = uiState.selectedImages,
                        isMarkdown = uiState.isMarkdown,
                        onTextChange = {
                            if (uiState.editingMessage != null) {
                                viewModel.updateEditingContent(it)
                            } else {
                                viewModel.onInputTextChanged(it)
                            }
                        },
                        onSendClick = {
                            if (uiState.editingMessage != null) {
                                viewModel.submitEditMessage()
                            } else {
                                viewModel.sendMessage()
                            }
                        },
                        onAddImageClick = { imagePicker.launch("image/*") },
                        onRemoveImage = { viewModel.removeImage(it) },
                        onToggleMarkdown = {
                            if (uiState.editingMessage != null) {
                                viewModel.toggleEditingMarkdown()
                            } else {
                                viewModel.toggleMarkdown()
                            }
                        },
                        innerPadding = innerPadding,
                        isUploading = isUploading,
                        uploadProgress = uploadProgress,
                        onCancelUpload = { viewModel.cancelUpload() },
                        onEmojiClick = {
                            if (emojiPanelVisible) {
                                // 表情面板展开时点击图标：收起面板并切回键盘
                                viewModel.hideEmojiPanel()
                                inputFocusRequester.requestFocus()
                                keyboardController?.show()
                            } else {
                                // 展开表情面板：收起键盘
                                viewModel.toggleEmojiPanel()
                                focusManager.clearFocus(force = true)
                                keyboardController?.hide()
                            }
                        },
                        hasScheduled = uiState.hasScheduled,
                        onScheduledListClick = { showScheduledList = true },
                        showScheduleMenu = showScheduleMenu,
                        onShowScheduleMenuChange = { showScheduleMenu = it },
                        onScheduleMenuConfirm = { showTimePicker = true },
                        hazeState = hazeState,
                        isEmojiPanelVisible = emojiPanelVisible,
                        focusRequester = inputFocusRequester
                    )
                    // 表情面板渲染在输入框（玻璃胶囊）内部，与参考项目一致
                    AnimatedVisibility(
                        visible = emojiPanelVisible,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        EmojiPanel(
                            emojis = emojis,
                            isLoading = isLoadingEmojis,
                            onEmojiClick = { viewModel.sendEmoji(it) },
                            onEmojiLongPress = { viewModel.deleteEmoji(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                        )
                    }
                    } // 关闭 胶囊内 Column（编辑提示 + 输入框 + 表情面板）
                }
            }
        }
    }

    if (recallDialog.isOpen) {
        AlertDialog(
            onDismissRequest = { viewModel.hideRecallDialog() },
            title = { Text("撤回消息") },
            text = { Text("确定要撤回这条消息吗？") },
            confirmButton = {
                TextButton(onClick = { viewModel.recallMessage() }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideRecallDialog() }) {
                    Text("取消")
                }
            }
        )
    }

    if (showScheduledList) {
        ScheduledMessageListOverlay(
            messages = uiState.scheduledMessages,
            backgroundUrl = backgroundUrl,
            onDismiss = { showScheduledList = false },
            onCancel = { id -> viewModel.cancelScheduledMessage(id) },
            onCopy = { text ->
                val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboardManager.setPrimaryClip(ClipData.newPlainText("text", text))
                Toast.makeText(context, "已复制", Toast.LENGTH_SHORT).show()
            },
            viewModel = viewModel
        )
    }

    if (showTimePicker) {
        ScheduleTimePickerBottomSheet(
            onDismiss = { showTimePicker = false },
            onConfirm = { timeStr ->
                val text = uiState.inputText
                val images = uiState.selectedImages
                if (text.isNotBlank() || images.isNotEmpty()) {
                    viewModel.scheduleMessage(timeStr, text, images)
                } else {
                    Toast.makeText(context, "请先输入消息内容", Toast.LENGTH_SHORT).show()
                }
                showTimePicker = false
            }
        )
    }
}



@Composable
fun AnimatedScrollToBottomButton(visible: Boolean, unreadCount: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val animatedAlpha by animateFloatAsState(targetValue = if (visible) 1f else 0f, animationSpec = tween(300, easing = FastOutSlowInEasing), label = "alpha")
    val animatedScale by animateFloatAsState(targetValue = if (visible) 1f else 0.5f, animationSpec = tween(300, easing = FastOutSlowInEasing), label = "scale")
    Box(modifier = modifier
        .wrapContentSize()
        .graphicsLayer { alpha = animatedAlpha; scaleX = animatedScale; scaleY = animatedScale }) {
        BadgedBox(badge = { if (unreadCount > 0) Badge(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError) { Text(if (unreadCount > 99) "99+" else unreadCount.toString(), fontSize = 10.sp) } }) {
            FloatingActionButton(onClick = onClick, shape = CircleShape, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, elevation = FloatingActionButtonDefaults.elevation(2.dp), modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.KeyboardArrowDown, "滚动到底部", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun MessageBubble(
    context: Context,
    clipboard: Clipboard,
    message: Message,
    onRecall: () -> Unit,
    onEdit: () -> Unit,
    onImageClick: (List<String>, Int) -> Unit,
    onReply: () -> Unit,
    isAdmin: Boolean = false,
    isOlderSameSender: Boolean = false,
    isNewerSameSender: Boolean = false,
    showAvatar: Boolean = true,
    chatType: Int = 1,
    showDate: Boolean = false,
    dateString: String? = null,
    isSelectionMode: Boolean = false,
    isLastFromSender: Boolean = true,
    isSelected: Boolean = false,
    onLongPress: (() -> Unit)? = null,
    onClickInSelectionMode: (() -> Unit)? = null,
    showMenu: Boolean = false,
    onShowMenuChanged: ((String?) -> Unit)? = null,
    avatarAlignment: Alignment.Vertical = Alignment.Bottom,
    onTimeClick: (() -> Unit)? = null,
    onDateClick: ((String) -> Unit)? = null,
    isFirstFromSender: Boolean = true,
    onCollectSticker: ((Message) -> Unit)? = null,
    onDeleteSticker: ((Message) -> Unit)? = null,
    onCollectImageAsSticker: ((Message) -> Unit)? = null,
    onDeleteMessage: ((Message) -> Unit)? = null,
    onShareClick: ((Message) -> Unit)? = null,
    bubbleOpacity: Float = 0.9f,
    bubbleCornerRadius: Float = 16f,
    showSenderInfo: Boolean = true,
    previewDisplayName: String? = null,
    previewDisplayTag: String? = null,
    previewAvatar: String? = null,
    forceIsMine: Boolean? = null,
    hideMyInfo: Boolean = false,
    hideSenderInfo: Boolean = false,
    onToggleAnnouncement: ((Message) -> Unit)? = null,
    imageLoader: coil3.ImageLoader = coil3.ImageLoader(context),
    onAtUser: ((Int, String) -> Unit)? = null,
    isHighlighted: Boolean = false,
) {
    val effectiveIsMine = forceIsMine ?: (message.isMine || message.direction == "right")
    val isMine = effectiveIsMine && !hideMyInfo
    val isRecalledMessage = message.msgDeleteTime != null
    val isSystemMessage = message.isSystem

    val timestampDisplay = message.timestampDisplay ?: message.sendTimeDisplay ?: remember(message.sendTime) {
        try { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.sendTime)) } catch (_: Exception) { "" }
    }
    if (isRecalledMessage) {
        Box(Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), modifier = Modifier.widthIn(max = 250.dp)) {
                Text(message.recallHint ?: "消息已撤回", fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
            }
        }
    } else if (isSystemMessage) {
        Box(Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), modifier = Modifier.widthIn(max = 300.dp)) {
                Text(message.content, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
            }
        }
    } else if (message.isSticker || message.contentType == 7) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 8.dp,
                    end = 8.dp,
                    top = if (isOlderSameSender) 0.dp else 4.dp,
                    bottom = if (isNewerSameSender) 0.dp else 4.dp
                )
                .combinedClickable(
                    onClick = {
                        if (isSelectionMode) onClickInSelectionMode?.invoke()
                        else onShowMenuChanged?.invoke(message.effectiveMsgId)
                    },
                    onLongClick = {
                        if (!isSelectionMode) onLongPress?.invoke()
                    }
                )
                .then(
                    if (isSelected) Modifier.background(
                        MaterialTheme.colorScheme.primary.copy(
                            alpha = 0.1f
                        ), RoundedCornerShape(8.dp)
                    ) else Modifier
                ),
            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom
        ) {
            if (!isMine && chatType == 2) {
                if (showAvatar) {
                    AsyncImage(
                        model = message.displayAvatar,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        imageLoader = imageLoader,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.width(8.dp))
                } else {
                    Spacer(Modifier.width(44.dp))
                }
            }
            Box(Modifier.heightIn(min = 80.dp)) {
                AsyncImage(
                    model = message.content.ifEmpty { message.images.firstOrNull() ?: "" },
                    contentDescription = null,
                    imageLoader = imageLoader,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(120.dp)          // 固定高度，可按需调整
                        .widthIn(max = 200.dp)   // 限制最大宽度，保持比例
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onImageClick(listOf(message.content), 0) }
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.EmojiEmotions, null, tint = Color.White, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(2.dp))
                    Text(timestampDisplay, color = Color.White, fontSize = 11.sp)
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { onShowMenuChanged?.invoke(null) }
                ) {
                    DropdownMenuItem(
                        text = { Text("引用") },
                        onClick = { onReply(); onShowMenuChanged?.invoke(null) },
                        leadingIcon = { Icon(Icons.Default.FormatQuote, null, Modifier.size(18.dp)) }
                    )
                    DropdownMenuItem(
                        text = { Text("转发") },
                        onClick = {
                            onShowMenuChanged?.invoke(null)
                            val intent = Intent(context, ForwardActivity::class.java).apply {
                                putExtra("message_id", message.effectiveMsgId)
                            }
                            context.startActivity(intent)
                        },
                        leadingIcon = { Icon(Icons.Filled.Share, null, Modifier.size(18.dp)) }
                    )
                    if (isMine || isAdmin) {
                        DropdownMenuItem(
                            text = { Text("撤回") },
                            onClick = { onRecall(); onShowMenuChanged?.invoke(null) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.Undo, null, Modifier.size(18.dp)) }
                        )
                    }

                    DropdownMenuItem(
                        text = { Text("收藏") },
                        onClick = { onCollectSticker?.invoke(message); onShowMenuChanged?.invoke(null) },
                        leadingIcon = { Icon(Icons.Filled.FavoriteBorder, null, Modifier.size(18.dp)) }
                    )
                    if (message.isMine) {
                        DropdownMenuItem(
                            text = { Text("删除") },
                            onClick = { onDeleteSticker?.invoke(message); onShowMenuChanged?.invoke(null) },
                            leadingIcon = { Icon(Icons.Filled.Delete, null, Modifier.size(18.dp)) }
                        )
                    }
                }
            }
            // 表情消息的引用：气泡外并排（参考项目 hideCard && hasQuote）
            if (message.quoteMsgInfo != null) {
                Spacer(Modifier.width(8.dp))
                BubbleQuotePreview(message = message, isMine = isMine, imageLoader = imageLoader)
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showDate && dateString != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.clickable { onDateClick?.invoke(dateString) }
                    ) {
                        Text(
                            dateString,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = {
                            if (isSelectionMode) {
                                onClickInSelectionMode?.invoke()
                            } else {
                                onShowMenuChanged?.invoke(message.effectiveMsgId)
                            }
                        },
                        onLongClick = {
                            if (!isSelectionMode) {
                                onLongPress?.invoke()
                            }
                        }
                    )
                    .padding(
                        start = 8.dp,
                        end = 8.dp,
                        top = if (isOlderSameSender) 0.dp else 4.dp,
                        bottom = if (isNewerSameSender) 0.dp else 4.dp
                    )
                    .then(
                        if (isSelected) Modifier.background(
                            MaterialTheme.colorScheme.primary.copy(
                                alpha = 0.1f
                            ), RoundedCornerShape(8.dp)
                        ) else Modifier
                    ),
                verticalAlignment = avatarAlignment,
                horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
            ) {
                // 在 MessageBubble 中
                if (!isMine && chatType == 2) {
                    if (showAvatar) {
                        AsyncImage(
                            model = previewAvatar ?: message.displayAvatar,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            imageLoader = imageLoader,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .combinedClickable(
                                    onClick = {
                                        message.senderId?.let { senderId ->
                                            val intent = Intent(
                                                context,
                                                UserInfoActivity::class.java
                                            ).apply {
                                                putExtra("userId", senderId)
                                            }
                                            context.startActivity(intent)
                                        }
                                    },
                                    onLongClick = {
                                        if (message.senderId != null && message.displayName.isNotBlank()) {
                                            onAtUser?.invoke(message.senderId, message.displayName)
                                        }
                                    }
                                )
                        )
                        Spacer(Modifier.width(8.dp))
                    } else {
                        Spacer(Modifier.width(44.dp))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .then(
                            if (isMine) Modifier.padding(start = 44.dp)  // 自己的消息：左侧留空
                            else Modifier.padding(end = 44.dp)            // 别人的消息：右侧留空
                        )
                ) {
                    Column(horizontalAlignment = if (isMine) Alignment.End else Alignment.Start) {
                        // 对方气泡颜色（参考项目）：浅色主题固定 #EEEEF0，深色主题 surfaceContainerHigh，
                        // 其他主题 surfaceColorAtElevation(8.dp)（项目暂无"白"主题开关，暂以亮/暗划分）
                        val incomingBubbleColor = if (!isSystemInDarkTheme()) {
                            Color(0xFFEEEEF0)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = bubbleOpacity)
                        }
                        val bubbleColor = when {
                            message.images.isNotEmpty() && message.content.isBlank() -> Color.Transparent
                            isMine -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = bubbleOpacity)
                            else -> incomingBubbleColor
                        }
                        // —— 与参考项目完全一致：自己消息整体 RTL 翻转，尾巴画在行首（自己=右侧、对方=左侧）——
    val defaultLayoutDirection = LocalLayoutDirection.current
    val bubbleLayoutDirection = if (isMine) defaultLayoutDirection.opposite() else defaultLayoutDirection
    CompositionLocalProvider(LocalLayoutDirection provides bubbleLayoutDirection) {
    Row(verticalAlignment = Alignment.Bottom) {
    // 组内最后一条消息（isLastFromSender）在最外沿画四分之一圆尾巴；纯媒体消息（hideCard）不画气泡也不画尾巴
    val hideCard = message.images.isNotEmpty() && message.content.isBlank() && !isRecalledMessage
    if (isLastFromSender && !hideCard) {
        Spacer(Modifier.size(4.dp))
        QuarterCircleCorner(color = bubbleColor, isMine = isMine, defaultLayoutDirection = defaultLayoutDirection)
    } else {
        Spacer(Modifier.size(12.dp))
    }

    Card(
        shape = RoundedCornerShape(
            topStart = if (!isLastFromSender) (bubbleCornerRadius / 4).dp else bubbleCornerRadius.dp,
            topEnd = bubbleCornerRadius.dp,
            bottomStart = when {
                isLastFromSender && !hideCard -> 0.dp   // 尾巴角（自己=右下、对方=左下，RTL 自动镜像）
                hideCard -> bubbleCornerRadius.dp       // 纯媒体消息恢复完整圆角
                else -> (bubbleCornerRadius / 4).dp     // 组内相邻收窄
            },
            bottomEnd = bubbleCornerRadius.dp
        ),
        colors = CardDefaults.cardColors(containerColor = bubbleColor),
        modifier = Modifier.weight(1f, fill = false)
                            ) {
                                // 卡片内容复位为 LTR，避免自己消息的 RTL 翻转影响内部排版（与参考项目一致）
                                CompositionLocalProvider(LocalLayoutDirection provides defaultLayoutDirection) {
                                Box {
                                Column(modifier = Modifier.padding(8.dp)) {
                                // 正文为 footer 预留右侧空间（预估宽度，近似参考项目的 textReserveWidthPx）
                                val footerReserveDp = remember(timestampDisplay, message.editTime) {
                                    ((timestampDisplay.length + (if (message.editTime != null) 4 else 0)) * 5.5f).dp + 8.dp
                                }
                                if (message.forwardInfo != null) {
                                    val fi = message.forwardInfo!!
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .padding(bottom = 4.dp)
                                            .clickable {
                                                val intent = Intent(
                                                    context,
                                                    UserInfoActivity::class.java
                                                ).apply {
                                                    putExtra("userId", fi.userId)
                                                }
                                                context.startActivity(intent)
                                            }
                                    ) {
                                        Text("转发自 ", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                                        AsyncImage(model = fi.avatarUrl, imageLoader = imageLoader, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape))
                                        Spacer(Modifier.width(4.dp))
                                        Text(fi.username, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                                    }
                                }
                                if (!isMine && isFirstFromSender && chatType == 2 && message.content.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 2.dp)) {
                                        Text(
                                            previewDisplayName ?: message.displayName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        val tag = previewDisplayTag ?: message.displayTag
                                        if (tag.isNotBlank()) {
                                            Spacer(Modifier.width(4.dp))
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                            ) {
                                                Text(tag, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                            }
                                        }
                                    }
                                }
                                if (message.quoteMsgInfo != null) {
                                    val ref = message.quoteMsgInfo
                                    val quoteBarColor = if (isMine) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary
                                    val quoteTextColor = if (isMine) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    val quoteNameColor = if (isMine) Color.White else MaterialTheme.colorScheme.primary
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 2.dp)) {
                                        Box(Modifier
                                            .width(3.dp)
                                            .height(32.dp)
                                            .background(quoteBarColor, RoundedCornerShape(2.dp)))
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(ref.senderUsername, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = quoteNameColor)
                                            if (ref.contentType == 7) {
                                                Text("表情消息", fontSize = 12.sp, color = quoteTextColor)
                                            } else {
                                                if (ref.content.isNotBlank()) Text(ref.content, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = quoteTextColor)
                                                if (ref.images.isNotEmpty()) AsyncImage(model = ref.images.first(), imageLoader = imageLoader, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(100.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .padding(top = 4.dp))
                                            }
                                        }
                                    }
                                }
                                if (message.isMarkdown) {
                                    Markdown(
                                        markdown = message.content,
                                        enableScroll = false,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .fillMaxWidth(),
                                        theme = MarkdownTheme.material3(),
                                        onLinkClick = { url: String ->
                                            val intent = Intent(context, WebViewActivity::class.java).apply {
                                                putExtra(WebViewActivity.EXTRA_URL, url)
                                            }
                                            context.startActivity(intent)
                                        }
                                    )
                                } else {
                                    Text(
                                        message.content,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(end = footerReserveDp)
                                    )
                                }
                                if (message.images.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp)); val hasText = message.content.isNotBlank(); val imgCount = message.images.size
                                    if (imgCount == 1) {
                                        Box(modifier = Modifier
                                            .widthIn(max = 200.dp)
                                            .heightIn(min = 120.dp)
                                            .aspectRatio(1f)   // 无尺寸信息时默认 1:1（参考项目 imageAspectRatio 缺省值）
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onImageClick(message.images, 0) }) {
                                            BubbleImage(model = message.images[0], imageLoader = imageLoader, modifier = Modifier.fillMaxSize())
                                            if (!hasText) {
                                                Text(
                                                    timestampDisplay,
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier
                                                        .align(Alignment.BottomEnd)
                                                        .padding(6.dp)
                                                        .background(
                                                            Color.Black.copy(alpha = 0.5f),
                                                            RoundedCornerShape(8.dp)
                                                        )
                                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    } else if (imgCount == 2) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier
                                            .height(180.dp)
                                            .widthIn(max = 280.dp)) {
                                            message.images.forEachIndexed { index, url -> AsyncImage(model = url, imageLoader = imageLoader, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onImageClick(message.images, index) }) }
                                        }
                                        if (!hasText) { Spacer(Modifier.height(2.dp)); Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomEnd) { Text(timestampDisplay, color = Color.White, fontSize = 11.sp, modifier = Modifier
                                            .background(
                                                Color.Black.copy(alpha = 0.5f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 5.dp, vertical = 2.dp)) } }
                                    } else if (imgCount == 3) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier
                                            .height(200.dp)
                                            .widthIn(max = 280.dp)) {
                                            AsyncImage(model = message.images[0], imageLoader = imageLoader, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onImageClick(message.images, 0) })
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()) {
                                                AsyncImage(model = message.images[1], imageLoader = imageLoader, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { onImageClick(message.images, 1) })
                                                AsyncImage(model = message.images[2], imageLoader = imageLoader, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { onImageClick(message.images, 2) })
                                            }
                                        }
                                        if (!hasText) { Spacer(Modifier.height(2.dp)); Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomEnd) { Text(timestampDisplay, color = Color.White, fontSize = 11.sp, modifier = Modifier
                                            .background(
                                                Color.Black.copy(alpha = 0.5f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 5.dp, vertical = 2.dp)) } }
                                    } else {
                                        val rows = (imgCount + 1) / 2
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.widthIn(max = 280.dp)) {
                                            for (row in 0 until rows) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.height(120.dp)) {
                                                    for (col in 0..1) { val idx = row * 2 + col; if (idx < imgCount) AsyncImage(model = message.images[idx], imageLoader = imageLoader, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable {
                                                            onImageClick(
                                                                message.images,
                                                                idx
                                                            )
                                                        }) else Spacer(Modifier.weight(1f)) }
                                                }
                                            }
                                        }
                                        if (!hasText) { Spacer(Modifier.height(2.dp)); Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomEnd) { Text(timestampDisplay, color = Color.White, fontSize = 11.sp, modifier = Modifier
                                            .background(
                                                Color.Black.copy(alpha = 0.5f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 5.dp, vertical = 2.dp)) } }
                                    }
                                }
                                if (message.linkInfo != null && message.linkInfo.isNotEmpty()) {
                                    Spacer(Modifier.height(6.dp))
                                    message.linkInfo.forEach { info ->
                                        LinkPreviewCard(url = info.url, title = info.title.ifEmpty { info.domain }, onClick = {
                                            val intent = Intent(context, WebViewActivity::class.java).apply { putExtra("url", info.url) }
                                            context.startActivity(intent)
                                        })
                                    }
                                }
                                }
                                // footer 用 align(BottomEnd) 叠加在气泡右下角（参考项目）；纯媒体消息时间已叠图上，避免重复
                                if (!hideCard) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(4.dp)
                                            .clickable { onTimeClick?.invoke() }  // 添加点击事件
                                    ) {
                                        Text(timestampDisplay, fontSize = 10.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                                        if (message.editTime != null) Text("已编辑", fontSize = 10.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), modifier = Modifier.padding(start = 4.dp))
                                    }
                                }
                                } // 关闭 Box（内容 + footer 叠加层）
                                } // 关闭 Card 内 LTR 复位 provider
                            } // 关闭 Card
                                // 纯媒体消息（hideCard）的引用并排显示在气泡外（参考项目 hideCard && hasQuote）
                                if (hideCard && message.quoteMsgInfo != null) {
                                    Spacer(Modifier.width(8.dp))
                                    BubbleQuotePreview(message = message, isMine = isMine, imageLoader = imageLoader)
                                }
                        } // 关闭 Row（尾巴行）
                        } // 关闭 bubbleLayoutDirection provider
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { onShowMenuChanged?.invoke(null) },
                        modifier = Modifier.align(if (isMine) Alignment.TopStart else Alignment.TopEnd)
                    ) {
                        if (message.content.isNotBlank()) {
                            DropdownMenuItem(
                                text = { Text("复制") },
                                onClick = {
                                    clipboard.nativeClipboard.setPrimaryClip(ClipData.newPlainText("text", message.content))
                                    onShowMenuChanged?.invoke(null)
                                    Toast.makeText(context, "复制成功", Toast.LENGTH_SHORT).show()
                                },
                                leadingIcon = { Icon(Icons.Default.ContentCopy, null, Modifier.size(18.dp)) }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("引用") },
                            onClick = {
                                onShowMenuChanged?.invoke(null)
                                onReply()
                            },
                            leadingIcon = { Icon(Icons.Default.FormatQuote, null, Modifier.size(18.dp)) }
                        )
                        DropdownMenuItem(
                            text = { Text("删除") },
                            onClick = { onDeleteMessage?.invoke(message); onShowMenuChanged?.invoke(null) },
                            leadingIcon = { Icon(Icons.Filled.Delete, null, Modifier.size(18.dp)) }
                        )
                        if (isMine || isAdmin) {
                            DropdownMenuItem(
                                text = { Text("撤回") },
                                onClick = {
                                    onShowMenuChanged?.invoke(null)
                                    onRecall()
                                },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Undo, null, Modifier.size(18.dp)) }
                            )
                            if (chatType == 2 && isAdmin && !message.isRecalled && !message.isSystem) {
                                DropdownMenuItem(
                                    text = { Text(if (message.isAnnouncement == true) "取消置顶" else "置顶消息") },
                                    onClick = {
                                        onShowMenuChanged?.invoke(null)
                                        onToggleAnnouncement?.invoke(message)
                                    },
                                    leadingIcon = { Icon(Icons.Default.Campaign, null, Modifier.size(18.dp)) }
                                )
                            }

                        }
                        DropdownMenuItem(
                            text = { Text("转发") },
                            onClick = {
                                onShowMenuChanged?.invoke(null)
                                val intent = Intent(context, ForwardActivity::class.java).apply {
                                    putExtra("message_id", message.effectiveMsgId)
                                }
                                context.startActivity(intent)
                            },
                            leadingIcon = { Icon(Icons.Filled.Share, null, Modifier.size(18.dp)) }
                        )
                        if (isMine && message.content.isNotBlank()) {
                            DropdownMenuItem(
                                text = { Text("编辑") },
                                onClick = {
                                    onShowMenuChanged?.invoke(null)
                                    onEdit()
                                },
                                leadingIcon = { Icon(Icons.Default.Edit, null, Modifier.size(18.dp)) }
                            )

                        }
                        if (message.isSticker || message.contentType == 7) {
                            DropdownMenuItem(
                                text = { Text("删除消息") },
                                onClick = { onDeleteMessage?.invoke(message); onShowMenuChanged?.invoke(null) },
                                leadingIcon = { Icon(Icons.Filled.Delete, null, Modifier.size(18.dp)) }
                            )
                            DropdownMenuItem(
                                text = { Text("收藏") },
                                onClick = { onShowMenuChanged?.invoke(null); onCollectSticker?.invoke(message) },
                                leadingIcon = { Icon(Icons.Filled.FavoriteBorder, null, Modifier.size(18.dp)) }
                            )

                            if (message.isMine) {
                                DropdownMenuItem(
                                    text = { Text("删除表情") },
                                    onClick = { onShowMenuChanged?.invoke(null); onDeleteSticker?.invoke(message) },
                                    leadingIcon = { Icon(Icons.Filled.Delete, null, Modifier.size(18.dp)) }
                                )

                            }
                        }
                        if (message.images.isNotEmpty()) {
                            DropdownMenuItem(
                                text = { Text("收藏为表情") },
                                onClick = {
                                    onShowMenuChanged?.invoke(null)
                                    onCollectImageAsSticker?.invoke(message)
                                },
                                leadingIcon = { Icon(Icons.Filled.FavoriteBorder, null, Modifier.size(18.dp)) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// 图片消息：加入默认宽高比、加载动画与失败重试（参考项目 MediaContent）
@Composable
private fun BubbleImage(model: Any?, imageLoader: coil3.ImageLoader, modifier: Modifier = Modifier) {
    var retry by remember(model) { mutableIntStateOf(0) }
    var loadState by remember(model, retry) { mutableIntStateOf(0) } // 0=加载中 1=成功 2=失败
    Box(modifier = modifier) {
        AsyncImage(
            model = model,
            imageLoader = imageLoader,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            onLoading = { loadState = 0 },
            onSuccess = { loadState = 1 },
            onError = { loadState = 2 }
        )
        if (loadState == 0) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            }
        } else if (loadState == 2) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = { retry++ }) {
                    Icon(Icons.Default.Refresh, contentDescription = "重试", modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

// 引用卡片（气泡外并排样式，参考项目 QuoteCard）：左侧竖条 + 发送者 + 内容
@Composable
private fun BubbleQuotePreview(message: Message, isMine: Boolean, imageLoader: coil3.ImageLoader) {
    val ref = message.quoteMsgInfo ?: return
    val name = ref.senderUsername ?: ""
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        modifier = Modifier.widthIn(max = 180.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(IntrinsicSize.Max)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary)
            )
            Column(modifier = Modifier.padding(8.dp)) {
                if (name.isNotBlank()) {
                    Text(
                        name,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                when {
                    ref.contentType == 7 -> Text("表情消息", fontSize = 12.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
                    ref.content.isNotBlank() -> Text(ref.content, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
                    ref.images.isNotEmpty() -> Text("[图片]", fontSize = 12.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

private fun LayoutDirection.opposite(): LayoutDirection = when (this) {
    LayoutDirection.Ltr -> LayoutDirection.Rtl
    LayoutDirection.Rtl -> LayoutDirection.Ltr
}

@Composable
private fun QuarterCircleCorner(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primaryContainer,
    size: Dp = 16.dp,
    isMine: Boolean,
    defaultLayoutDirection: LayoutDirection = LayoutDirection.Ltr
) {
    val halfWidth = size / 2
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(modifier = modifier.size(width = halfWidth, height = size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = if (isMine) w else 0f
            val cy = 0f
            val left = cx - w
            val top = cy - h
            val right = cx + w
            val bottom = cy + h

            val rectPath = Path().apply { addRect(Rect(left, top, right, bottom)) }
            val ovalPath = Path().apply { addOval(Rect(left, top, right, bottom)) }
            val diffPath = Path().apply { op(rectPath, ovalPath, PathOperation.Difference) }

            clipRect(left = 0f, top = 0f, right = w, bottom = h) {
                drawPath(path = diffPath, color = color)
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MessageShareBottomSheet(
    messages: List<Message>,
    chatName: String,
    chatAvatar: String,
    chatType: Int,
    onDismiss: () -> Unit,
    onSaveImage: (android.graphics.Bitmap) -> Unit,
    onShareImage: (android.graphics.Bitmap) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity ?: return
    val scope = rememberCoroutineScope()
    var screenshotView by remember { mutableStateOf<android.view.View?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val settingsStorage = remember { com.example.toolbox.settings.SettingsStorage(context) }
    val hideSenderInfo by settingsStorage.screenshotHideSenderInfoFlow.collectAsState(initial = false)
    val hideMyInfo by settingsStorage.screenshotHideMyInfoFlow.collectAsState(initial = false)
    val hideSessionInfo by settingsStorage.screenshotHideSessionInfoFlow.collectAsState(initial = false)
    val hideImages by settingsStorage.screenshotHideImagesFlow.collectAsState(initial = false)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("分享消息", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("点击图片、用户、会话区域可切换是否隐藏", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))

            // FilterChips
            var localHideSenderInfo by remember(hideSenderInfo) { mutableStateOf(hideSenderInfo) }
            var localHideMyInfo by remember(hideMyInfo) { mutableStateOf(hideMyInfo) }
            var localHideSessionInfo by remember(hideSessionInfo) { mutableStateOf(hideSessionInfo) }
            var localHideImages by remember(hideImages) { mutableStateOf(hideImages) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = localHideSenderInfo, onClick = { localHideSenderInfo = !localHideSenderInfo }, label = { Text("隐藏用户") })
                FilterChip(selected = localHideMyInfo, onClick = { localHideMyInfo = !localHideMyInfo }, label = { Text("匿名我方") })
                FilterChip(selected = localHideSessionInfo, onClick = { localHideSessionInfo = !localHideSessionInfo }, label = { Text("隐藏会话") })
                FilterChip(selected = localHideImages, onClick = { localHideImages = !localHideImages }, label = { Text("隐藏图片") })
            }

            Spacer(Modifier.height(12.dp))

            // AndroidView 截图
            AndroidView(
                factory = {
                    ComposeView(activity).apply {
                        setContent {
                            ToolBoxTheme {
                                MessageSharePreviewCard(
                                    messages = messages,
                                    chatName = chatName,
                                    chatAvatar = chatAvatar,
                                    chatType = chatType,
                                    hideSenderInfo = localHideSenderInfo,
                                    hideMyInfo = localHideMyInfo,
                                    hideSessionInfo = localHideSessionInfo,
                                    hideImages = localHideImages,
                                    onToggleSender = { localHideSenderInfo = !localHideSenderInfo },
                                    onToggleMyInfo = { localHideMyInfo = !localHideMyInfo },
                                    onToggleSession = { localHideSessionInfo = !localHideSessionInfo },
                                    onToggleImages = { localHideImages = !localHideImages }
                                )
                            }
                        }
                        screenshotView = this
                    }
                },
                modifier = Modifier.wrapContentSize()
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 保存
                Column(
                    modifier = Modifier.clickable {
                        scope.launch {
                            val view = screenshotView ?: return@launch
                            view.post {
                                val bitmap = android.graphics.Bitmap.createBitmap(view.width, view.height, android.graphics.Bitmap.Config.ARGB_8888)
                                val canvas = android.graphics.Canvas(bitmap)
                                view.draw(canvas)
                                onSaveImage(bitmap)
                                onDismiss()
                            }
                        }
                    },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.SaveAlt, null, Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("保存图片", fontSize = 12.sp)
                }

                Spacer(Modifier.width(32.dp))

                // 分享
                Column(
                    modifier = Modifier.clickable {
                        scope.launch {
                            val view = screenshotView ?: return@launch
                            view.post {
                                val bitmap = android.graphics.Bitmap.createBitmap(view.width, view.height, android.graphics.Bitmap.Config.ARGB_8888)
                                val canvas = android.graphics.Canvas(bitmap)
                                view.draw(canvas)
                                onShareImage(bitmap)
                                onDismiss()
                            }
                        }
                    },

                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Share, null, Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("分享", fontSize = 12.sp)
                }

                Spacer(Modifier.width(32.dp))

                // 取消
                Column(
                    modifier = Modifier.clickable { onDismiss() },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Close, null, Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("取消", fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MessageSharePreviewCard(
    messages: List<Message>,
    chatName: String,
    chatAvatar: String,
    chatType: Int,
    hideSenderInfo: Boolean,
    hideMyInfo: Boolean,
    hideSessionInfo: Boolean,
    hideImages: Boolean,
    onToggleSender: () -> Unit,
    onToggleMyInfo: () -> Unit,
    onToggleSession: () -> Unit,
    onToggleImages: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val softwareImageLoader = remember { AppImageLoaders.getCoil3Loader(context) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleSession() }
            ) {
                if (hideSessionInfo) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                } else if (chatAvatar.isNotBlank()) {
                    AsyncImage(
                        model = chatAvatar,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(chatName.firstOrNull()?.toString()?.uppercase() ?: "会", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (hideSessionInfo) "已隐藏会话" else chatName.ifBlank { "会话" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "共 ${messages.size} 条消息",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .clickable { onToggleImages() },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val orderedMessages = messages.sortedBy {
                        it.sendTime.takeIf { time -> time > 0 } ?: it.timestamp?.toLongOrNull() ?: 0L
                    }
                    val placeholderNamesBySender = linkedMapOf<String, String>()
                    var placeholderIndex = 0
                    orderedMessages.forEachIndexed { index, message ->
                        val isMineMessage = message.isMine || message.direction == "right"
                        val shouldHideContent = hideImages && (message.images.isNotEmpty() || message.isSticker || message.contentType == 7)
                        val senderKey = message.senderId?.toString()
                            ?: message.displayName.ifBlank { message.effectiveMsgId.ifBlank { "sender_$index" } }
                        val assignedPlaceholderName = if (hideSenderInfo && !isMineMessage) {
                            placeholderNamesBySender.getOrPut(senderKey) {
                                val placeholderName = when (placeholderIndex) {
                                    0 -> "匿名用户"
                                    1 -> "匿名用户2"
                                    2 -> "匿名用户3"
                                    else -> "匿名用户${placeholderIndex + 1}"
                                }
                                placeholderIndex += 1
                                placeholderName
                            }
                        } else null
                        val previewName = when {
                            hideMyInfo && isMineMessage -> message.displayName.ifBlank { "我" }
                            hideSenderInfo -> assignedPlaceholderName
                            else -> null
                        }
                        val previewAvatar = when {
                            hideMyInfo && isMineMessage -> message.displayAvatar
                            hideSenderInfo -> "https://www.helloimg.com/i/2025/03/30/67e8e4d5ec8b9.png"
                            else -> null
                        }
                        val previewTag = when {
                            hideMyInfo && isMineMessage -> message.displayTag.ifBlank { "" }
                            hideSenderInfo -> ""
                            else -> null
                        }
                        val previewShowSenderInfo = !(hideSenderInfo && !isMineMessage)
                        val previewForceIsMine = if (hideMyInfo && isMineMessage) false else null
                        if (shouldHideContent) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = if (message.isMine || message.direction == "right") Alignment.CenterEnd else Alignment.CenterStart
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.widthIn(max = 260.dp)
                                ) {
                                    Text(
                                        text = "图片/表情已隐藏",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            MessageBubble(
                                context = context,
                                clipboard = clipboard,
                                message = message,
                                onRecall = {},
                                onEdit = {},
                                onImageClick = { _, _ -> },
                                onReply = {},
                                isAdmin = false,
                                isOlderSameSender = index > 0 && orderedMessages[index - 1].senderId == message.senderId,
                                isNewerSameSender = index < orderedMessages.lastIndex && orderedMessages[index + 1].senderId == message.senderId,
                                showAvatar = (!isMineMessage && !message.isSystem && chatType == 2) || (hideMyInfo && isMineMessage && chatType == 2),
                                chatType = chatType,
                                showDate = false,
                                isSelectionMode = false,
                                isSelected = false,
                                showMenu = false,
                                onShowMenuChanged = null,
                                avatarAlignment = Alignment.Bottom,
                                bubbleOpacity = 0.95f,
                                bubbleCornerRadius = 16f,
                                showSenderInfo = previewShowSenderInfo,
                                previewDisplayName = previewName,
                                previewDisplayTag = previewTag,
                                previewAvatar = previewAvatar,
                                forceIsMine = previewForceIsMine,
                                hideMyInfo = hideMyInfo,
                                hideSenderInfo = hideSenderInfo,
                                imageLoader = softwareImageLoader
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "由轻昼ce生成",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

private fun createShareBitmap(view: View): Bitmap {
    val bitmap = Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    view.draw(canvas)
    return bitmap
}

private fun shareBitmap(context: Context, bitmap: Bitmap) {
    kotlinx.coroutines.MainScope().launch {
        val filename = "message_share_${System.currentTimeMillis()}.png"
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
            }
        }

        val uri = withContext(Dispatchers.IO) {
            context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        }

        if (uri != null) {
            withContext(Dispatchers.IO) {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    out.flush()
                }
            }
            withContext(Dispatchers.Main) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, "分享多条消息")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "分享消息截图"))
            }
        } else {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "生成分享图片失败", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

private suspend fun saveBitmapToGallery(context: Context, bitmap: Bitmap) = withContext(Dispatchers.IO) {
    val filename = "message_share_${System.currentTimeMillis()}.png"
    val contentValues = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
        }
    }

    val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
    uri?.let {
        context.contentResolver.openOutputStream(it)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.flush()
        }
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "截图已保存到相册", Toast.LENGTH_SHORT).show()
        }
    } ?: withContext(Dispatchers.Main) {
        Toast.makeText(context, "保存失败", Toast.LENGTH_SHORT).show()
    }
}

<<<<<<< HEAD
/**
 * 输入栏内的引用/编辑提示条。
 *
 * 与输入框共用外层玻璃胶囊，内部再做成一条独立的小胶囊：
 * 左侧主色竖条 + 标题（发送者/编辑消息）+ 一行内容预览 + 关闭按钮。
 */
@Composable
private fun ComposerContextChip(
    title: String,
    subtitle: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 2.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(accent.copy(alpha = 0.10f))
            .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accent)
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Default.Close,
                contentDescription = "取消",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

=======
>>>>>>> 98534a590a330b1b40c9d6626d305658e5f0f1b2
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun MessageInput(
    inputText: String, selectedImages: List<String>, isMarkdown: Boolean,
    onTextChange: (String) -> Unit, onSendClick: () -> Unit, onAddImageClick: () -> Unit,
    onRemoveImage: (Int) -> Unit, onToggleMarkdown: () -> Unit, innerPadding: PaddingValues,
    isUploading: Boolean = false, uploadProgress: Float = 0f, onCancelUpload: () -> Unit = {},
    onEmojiClick: () -> Unit = {}, hasScheduled: Boolean,
    onScheduledListClick: () -> Unit,
    showScheduleMenu: Boolean,
    onShowScheduleMenuChange: (Boolean) -> Unit,
    onScheduleMenuConfirm: () -> Unit,
    hazeState: HazeState,
    isEmojiPanelVisible: Boolean = false,
    focusRequester: FocusRequester? = null
) {
    var showAttachmentMenu by remember { mutableStateOf(false) }
    val iconTint = MaterialTheme.colorScheme.onSurfaceVariant
    val sendEnabled = inputText.isNotBlank() || selectedImages.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        if (isUploading) {
            UploadProgressBar(progress = uploadProgress, onCancel = onCancelUpload)
        } else if (selectedImages.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(selectedImages.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        AsyncImage(
                            model = selectedImages[index],
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        IconButton(
                            onClick = { onRemoveImage(index) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(20.dp)
                                .background(Color.Black.copy(alpha = 0.7f), CircleShape)
                        ) {
                            Icon(Icons.Default.Close, "移除", tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onEmojiClick, modifier = Modifier.size(36.dp)) {
                // 表情面板展开时显示键盘图标，点击可切回键盘（与参考项目一致）
                Icon(
                    imageVector = if (isEmojiPanelVisible) Icons.Default.Keyboard else Icons.Default.Mood,
                    contentDescription = if (isEmojiPanelVisible) "切换到键盘" else "表情",
                    tint = iconTint
                )
            }

            BasicTextField(
                value = inputText,
                onValueChange = onTextChange,
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    lineHeight = 20.sp
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
                    .fillMaxWidth()
                    .heightIn(max = 144.dp)
                    .defaultMinSize(minHeight = 40.dp)
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
                minLines = 1,
                maxLines = 5,
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = "输入消息",
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                fontSize = 16.sp
                            )
                        }
                        innerTextField()
                    }
                }
            )

            Box {
                IconButton(onClick = { showAttachmentMenu = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.AttachFile, contentDescription = "附件", tint = iconTint)
                }
                DropdownMenu(
                    expanded = showAttachmentMenu,
                    onDismissRequest = { showAttachmentMenu = false },
                    shape = MenuDefaults.standaloneGroupShape
                ) {
                    DropdownMenuItem(
                        text = { Text("发送图片") },
                        onClick = { showAttachmentMenu = false; onAddImageClick() },
                        leadingIcon = { Icon(Icons.Default.Image, null) }
                    )
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Markdown 模式")
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isMarkdown) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outline
                                        )
                                )
                            }
                        },
                        onClick = { showAttachmentMenu = false; onToggleMarkdown() },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.markdown),
                                contentDescription = null,
                                tint = if (isMarkdown) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    )
                }
            }

            if (hasScheduled) {
                IconButton(onClick = onScheduledListClick, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Event, contentDescription = "定时消息", tint = iconTint)
                }
            }

            Box(
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (sendEnabled) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                    .combinedClickable(
                        onClick = { if (sendEnabled && !showScheduleMenu) onSendClick() },
                        onLongClick = { if (sendEnabled) onShowScheduleMenuChange(true) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = "发送",
                    tint = if (sendEnabled) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                DropdownMenu(
                    expanded = showScheduleMenu,
                    onDismissRequest = { onShowScheduleMenuChange(false) },
                    shape = MenuDefaults.standaloneGroupShape
                ) {
                    DropdownMenuItem(
                        text = { Text("定时消息", fontWeight = FontWeight.Medium) },
                        leadingIcon = { Icon(Icons.Default.Event, null, Modifier.size(18.dp)) },
                        onClick = {
                            onShowScheduleMenuChange(false)
                            onScheduleMenuConfirm()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun UploadProgressBar(progress: Float, onCancel: () -> Unit, modifier: Modifier = Modifier) {
    val percent = ((progress.coerceIn(0f, 1f)) * 100f).toInt()
    Row(modifier = modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp, horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxSize(), strokeWidth = 3.dp, color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant)
            IconButton(onClick = onCancel, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Close, contentDescription = "取消上传", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp)) }
        }
        Spacer(Modifier.width(12.dp))
        Text("正在上传图片${if (percent > 0) " · $percent%" else ""}...", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun LinkPreviewCard(url: String, title: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = 2.dp,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = url,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "链接预览",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun EditMessageDialog(state: EditDialogState, onDismiss: () -> Unit, onContentChange: (String) -> Unit, onSave: () -> Unit, onToggleMarkdown: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text("编辑消息") }, text = {
        Column {
            OutlinedTextField(value = state.newContent, onValueChange = onContentChange, modifier = Modifier.fillMaxWidth(), label = { Text("新内容") }, minLines = 3)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Markdown")
                Switch(checked = state.isMarkdown, onCheckedChange = { onToggleMarkdown() }, thumbContent = { Icon(imageVector = if (state.isMarkdown) Icons.Default.Check else Icons.Default.Close, contentDescription = null, modifier = Modifier.size(SwitchDefaults.IconSize), tint = if (state.isMarkdown) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest) })
            }
        }
    }, confirmButton = { Button(onClick = onSave) { Text("保存") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } })
}

private fun shareMessageAsBitmap(context: Context, message: Message) {
    kotlinx.coroutines.MainScope().launch {
        val bitmap = withContext(Dispatchers.Default) { buildMessageShareBitmap(message) }
        val filename = "message_share_${System.currentTimeMillis()}.png"
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
            }
        }

        val uri = withContext(Dispatchers.IO) {
            context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        }

        if (uri != null) {
            withContext(Dispatchers.IO) {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    out.flush()
                }
            }
            withContext(Dispatchers.Main) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, "分享多条消息")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "分享消息截图"))
            }
        } else {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "生成分享图片失败", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

private fun buildMessageShareBitmap(message: Message): Bitmap {
    val width = 720
    val height = 1080
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1F2937.toInt()
        textSize = 30f
        isFakeBoldText = true
    }
    val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF111827.toInt()
        textSize = 24f
    }
    val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF6B7280.toInt()
        textSize = 18f
    }
    val bubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF3F4F6.toInt()
    }

    canvas.drawRoundRect(36f, 72f, width - 36f, height - 72f, 28f, 28f, bubblePaint)
    canvas.drawText("消息截图", 72f, 140f, titlePaint)

    val senderText = message.displayName.ifBlank { "未知用户" }
    val timeText = message.sendTimeDisplay ?: message.timestampDisplay ?: ""
    canvas.drawText(senderText, 72f, 200f, subPaint)
    if (timeText.isNotBlank()) {
        canvas.drawText(timeText, width - 72f, 200f, subPaint)
    }

    val contentText = message.content.ifBlank {
        when {
            message.images.isNotEmpty() -> "[图片消息]"
            message.isSticker || message.contentType == 7 -> "[表情消息]"
            else -> "[消息]"
        }
    }

    val textWidth = width - 144
    val contentLayout = StaticLayout.Builder.obtain(
        contentText,
        0,
        contentText.length,
        bodyPaint,
        textWidth
    ).setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setLineSpacing(0f, 1.1f)
        .setIncludePad(false)
        .build()

    canvas.save()
    canvas.translate(72f, 240f)
    contentLayout.draw(canvas)
    canvas.restore()

    return bitmap
}
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun AnnouncementBanner(
    message: Message,
    onClick: () -> Unit,
    hazeState: HazeState,
    liquidBackdrop: Backdrop? = null,   // 新增参数
    // 修复模拟器 RenderThread 栈溢出：聊天页只保留输入栏一个玻璃面，公告栏走 haze 回退分支
    forceSolid: Boolean = false
) {
    val liquidGlassEnabled = LocalLiquidGlassEnabled.current
    val liquidGlassBlur = LocalLiquidGlassBlur.current
    val controlShape = RoundedCornerShape(12.dp)
    val containerColor = MaterialTheme.colorScheme.surface
    val useGlass = !forceSolid && liquidGlassEnabled && liquidBackdrop != null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .then(
                if (useGlass) {
                    Modifier.drawBackdrop(
                        backdrop = liquidBackdrop!!,
                        shape = { controlShape },
                        effects = {
                            vibrancy()
                            blur(1.dp.toPx() * liquidGlassBlur)
                            lens(16.dp.toPx(), 24.dp.toPx())
                        },
                        onDrawSurface = {
                            drawRect(containerColor.copy(alpha = 0.5f))
                        },
                    )
                } else {
                    Modifier
                        .shadow(2.dp, controlShape)
                        .clip(controlShape)
                        .hazeEffect(
                            state = hazeState,
                            style = HazeMaterials.thin(containerColor = containerColor).copy(
                                blurRadius = 32.dp,
                                noiseFactor = 0f
                            ),
                            block = null
                        )
                }
            )
            .clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = controlShape,
            color = Color.Transparent
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.PushPin,
                    contentDescription = "公告",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "已置顶消息",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        message.content.take(50),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
@Composable
fun AnimatedAtMessageButton(
    unreadCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "alpha"
    )
    val animatedScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "scale"
    )

    Box(
        modifier = modifier
            .wrapContentSize()
            .graphicsLayer {
                alpha = animatedAlpha
                scaleX = animatedScale
                scaleY = animatedScale
            }
    ) {
        BadgedBox(
            badge = {
                if (unreadCount > 0) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ) {
                        Text(
                            if (unreadCount > 99) "99+" else unreadCount.toString(),
                            fontSize = 10.sp
                        )
                    }
                }
            }
        ) {
            FloatingActionButton(
                onClick = onClick,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                elevation = FloatingActionButtonDefaults.elevation(2.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    Icons.Default.Notifications,
                    "跳转到 @ 消息",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}


// ---- 好友请求 ----
private suspend fun sendFriendRequest(token: String, friendId: Int): Boolean {
    val client = OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS).readTimeout(10, TimeUnit.SECONDS).build()
    val jsonBody = JSONObject().put("friend_id", friendId).toString()
    val requestBody = jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType())
    val request = Request.Builder().url("${ApiAddress}friends/send_request").post(requestBody).addHeader("x-access-token", token).build()
    return withContext(Dispatchers.IO) {
        try {
            client.newCall(request).execute().use { r ->
                if (!r.isSuccessful) false
                else {
                    val b = r.body.string()
                    if (b.isBlank()) false
                    else {
                        try {
                            JSONObject(b).optBoolean("success", false)
                        } catch (_: Exception) {
                            false
                        }
                    }
                }
            }
        }
        catch (e: Exception) { android.util.Log.e("NetworkError", "请求失败", e); false }
    }
}

object AppImageLoaders {
    private var _coil3Loader: coil3.ImageLoader? = null

    fun getCoil3Loader(context: Context): coil3.ImageLoader {
        return _coil3Loader ?: synchronized(this) {
            _coil3Loader ?: coil3.ImageLoader.Builder(context)
                .bitmapConfig(Bitmap.Config.ARGB_8888)
                .crossfade(true)
                .allowHardware(false)
                .build().also { _coil3Loader = it }
        }
    }
}
@Composable
private fun MarkdownBadge(
    isMarkdown: Boolean,
    sendBtnBg: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 6.dp, end = 4.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        AnimatedVisibility(
            visible = isMarkdown,
            enter = fadeIn(animationSpec = tween(200)),
            exit = fadeOut(animationSpec = tween(200))
        ) {
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = sendBtnBg.copy(alpha = 0.15f),
            ) {
                Text(
                    text = "MD",
                    color = sendBtnBg,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> 98534a590a330b1b40c9d6626d305658e5f0f1b2
