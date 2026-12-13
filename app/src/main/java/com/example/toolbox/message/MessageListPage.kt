package com.example.toolbox.message

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import com.example.toolbox.message.SearchActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.toolbox.DraftManager
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.rememberAsyncImagePainter
import com.example.toolbox.MainViewModel
import com.example.toolbox.TokenManager
import com.example.toolbox.data.Friend
import com.example.toolbox.mine.notice.FriendRequestActivity
import com.example.toolbox.mine.notice.snapshotFlow
import com.example.toolbox.ui.theme.LocalLiquidGlassEnabled
import com.example.toolbox.ui.theme.liquidglass.glassControl
import com.example.toolbox.utils.UserAvatar
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.filled.Warning
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material.icons.filled.Delete
import kotlin.math.roundToInt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageScreen(
    onMenuClick: () -> Unit = {},
    mainViewModel: MainViewModel? = null
) {
    val token = TokenManager.get(LocalContext.current) ?: "null"
    val viewModel: MessageViewModel = viewModel(
        factory = MessageViewModelFactory(token)
    )
    val groupViewModel: GroupViewModel = viewModel(
        factory = GroupViewModelFactory(token)
    )
    
    val wsManager = remember { ChatSocketManager.getInstance() }
    val isAuth by wsManager.authState.collectAsState()

    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val groupUiState by groupViewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
var refreshKey by remember { mutableLongStateOf(0L) }

DisposableEffect(lifecycle) {
    val observer = LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_RESUME) {
            refreshKey = System.currentTimeMillis()
        }
    }
    lifecycle.addObserver(observer)
    onDispose { lifecycle.removeObserver(observer) }
}
    // 图片选择器
    var selectedAvatarPath by remember { mutableStateOf<String?>(null) }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                    if (inputStream != null) {
                        val tempFile = java.io.File(context.cacheDir, "group_avatar_${System.currentTimeMillis()}.jpg")
                        java.io.FileOutputStream(tempFile).use { output ->
                            inputStream.copyTo(output)
                        }
                        selectedAvatarPath = tempFile.absolutePath
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "图片读取失败: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.connectWebSocket()
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisibleIndex ->
                if (lastVisibleIndex != null && lastVisibleIndex >= uiState.friends.size - 1) {
                    viewModel.loadMore()
                }
            }
    }

    // Toast 消息
    LaunchedEffect(groupViewModel) {
        groupViewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    // 导航到群聊信息页
    LaunchedEffect(groupViewModel) {
        groupViewModel.navigateToGroupInfo.collect { group ->
            val intent = Intent(context, GroupInfoActivity::class.java)
            intent.putExtra("group_id", group.id)
            intent.putExtra("is_joined", false)
            context.startActivity(intent)
            groupViewModel.hideJoinDialog()
        }
    }

    // ===== 液态玻璃顶栏（与参考项目 StyledScaffold 的顶栏一致）=====
    val hazeState = remember { HazeState() }
    val liquidGlassEnabled = LocalLiquidGlassEnabled.current
    val contentBackdrop = if (liquidGlassEnabled) rememberLayerBackdrop() else null
    var topBarHeightPx by remember { mutableIntStateOf(0) }
    val topBarHeight = with(LocalDensity.current) { topBarHeightPx.toDp() }
    // 顶栏按钮整体包一个玻璃胶囊（参考项目 actions 的做法）
    val glassPill: Modifier = if (liquidGlassEnabled) {
        Modifier
            .shadow(2.dp, CircleShape)
            .glassControl(
                shape = CircleShape,
                liquidBackdrop = contentBackdrop,
                hazeState = hazeState,
                useGlassBar = true
            )
    } else {
        Modifier
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    }
    // 搜索/添加胶囊单独构建，避免与菜单按钮共用同一份交互状态
    val glassActionsPill: Modifier = if (liquidGlassEnabled) {
        Modifier
            .shadow(2.dp, CircleShape)
            .glassControl(
                shape = CircleShape,
                liquidBackdrop = contentBackdrop,
                hazeState = hazeState,
                useGlassBar = true
            )
    } else {
        Modifier
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    }

    val isOffline by viewModel.isOffline.collectAsState()
    // 顶栏图标颜色：浅色模式黑色、深色模式白色
    val topBarIconTint = if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
        Color.Black
    } else {
        Color.White
    }
    // 同一时间只允许一个会话行处于滑动展开状态
    var openSwipeKey by remember { mutableStateOf<String?>(null) }
    // 列表滚动后（搜索入口滚出屏幕）才在顶栏显示搜索图标，和参考项目一致
    val showSearchInTopBar by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // ===== 内容层：顶栏是它的兄弟节点，玻璃从这里采样（避免渲染环）=====
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (contentBackdrop != null) {
                        Modifier.layerBackdrop(contentBackdrop)
                    } else {
                        Modifier
                    }
                )
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = { viewModel.refresh() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = topBarHeight + 8.dp)
                    ) {
                        item(key = "searchHeader") {
                            ConversationSearchHeader(
                                onSearchClick = {
                                    context.startActivity(
                                        Intent(context, SearchActivity::class.java)
                                    )
                                }
                            )
                        }

                        if (isOffline) {
                            item(key = "offlineBanner") {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFFE53935)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            "没有网络连接！请检查网络配置",
                                            fontSize = 14.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                        items(uiState.friends, key = { "${it.id}_${refreshKey}" }) { friend ->
                            val swipeKey = "${friend.type}_${friend.id}"
                            SwipeableRow(
                                itemKey = swipeKey,
                                openItemKey = openSwipeKey,
                                onOpenChange = { openSwipeKey = it },
                                onDelete = {
                                    openSwipeKey = null
                                    val chatType = if (friend.type == "group") 2 else 1
                                    viewModel.deleteChat(chatType, friend.id)
                                }
                            ) {
                                FriendItem(friend = friend, viewModel = viewModel, refreshKey = refreshKey)
                            }
                        }
                        if (uiState.isLoadingMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                        item {
                            Spacer(
                                modifier = Modifier.height(
                                    WindowInsets.navigationBars.asPaddingValues()
                                        .calculateBottomPadding()
                                )
                            )
                        }
                    }
                }

                if (uiState.error != null && uiState.friends.isEmpty()) {
                    Text(
                        text = "错误: ${uiState.error}",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                if (!uiState.isLoading && !uiState.isRefreshing && uiState.friends.isEmpty() && uiState.error == null) {
                    Text(
                        text = "暂无私信",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }

        // ===== 液态玻璃顶栏 =====
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .zIndex(1f)
                .onSizeChanged { topBarHeightPx = it.height }
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                            Color.Transparent
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 菜单按钮（玻璃圆）
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .then(glassPill),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = { onMenuClick() }) {
                        Icon(
                            Icons.Default.Menu,
                            contentDescription = "菜单",
                            tint = topBarIconTint
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = if (isAuth) "会话" else "连接中...",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                )

                if (token != "null") {
                    // 搜索 + 添加：整体一个玻璃胶囊（参考项目 actions 布局）
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .then(glassActionsPill),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        AnimatedVisibility(
                            visible = showSearchInTopBar,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            IconButton(onClick = {
                                context.startActivity(Intent(context, SearchActivity::class.java))
                            }) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "搜索",
                                    tint = topBarIconTint
                                )
                            }
                        }
                        Box {
                            IconButton(onClick = { groupViewModel.showDropdownMenu() }) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "添加",
                                    tint = topBarIconTint
                                )
                            }
                            DropdownMenu(
                                expanded = groupUiState.showDropdownMenu,
                                onDismissRequest = { groupViewModel.hideDropdownMenu() }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("请求列表") },
                                    leadingIcon = {
                                        Icon(Icons.Default.PersonAdd, contentDescription = null)
                                    },
                                    onClick = {
                                        groupViewModel.hideDropdownMenu()
                                        val intent = Intent(context, FriendRequestActivity::class.java)
                                        context.startActivity(intent)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("创建群聊") },
                                    leadingIcon = {
                                        Icon(Icons.Default.GroupAdd, contentDescription = null)
                                    },
                                    onClick = {
                                        groupViewModel.showCreateDialog()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("加入会话") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Group, contentDescription = null)
                                    },
                                    onClick = {
                                        groupViewModel.hideDropdownMenu()
                                        context.startActivity(Intent(context, JoinConversationActivity::class.java))
                                    }
                                )
                            }
                        }
                    }
                }

                if (mainViewModel != null) {
                    val userInfo by mainViewModel.userInfo.collectAsState()
                    UserAvatar(
                        avatarUrl = userInfo.avatar,
                        userId = userInfo.id
                    )
                }
            }
        }
    }

    // 加入群弹窗
    if (groupUiState.showJoinDialog) {
        JoinGroupDialog(
            groupId = groupUiState.searchGroupId,
            isSearching = groupUiState.isSearching,
            onGroupIdChange = { groupViewModel.updateSearchGroupId(it) },
            onSearch = { groupViewModel.searchGroup() },
            onDismiss = { groupViewModel.hideJoinDialog() }
        )
    }

    // 创建群聊弹窗
    if (groupUiState.showCreateDialog) {
        CreateGroupDialog(
            name = groupUiState.createGroupName,
            description = groupUiState.createGroupDescription,
            isPrivate = groupUiState.createGroupIsPrivate,
            avatarPath = selectedAvatarPath,
            isCreating = groupUiState.isCreating,
            onNameChange = { groupViewModel.updateCreateGroupName(it) },
            onDescriptionChange = { groupViewModel.updateCreateGroupDescription(it) },
            onPrivateChange = { groupViewModel.updateCreateGroupIsPrivate(it) },
            onSelectAvatar = { imagePickerLauncher.launch("image/*") },
            onCreate = {
                groupViewModel.createGroup(selectedAvatarPath)
                selectedAvatarPath = null
            },
            onDismiss = {
                groupViewModel.hideCreateDialog()
                selectedAvatarPath = null
            }
        )
    }
}

@Composable
fun JoinGroupDialog(
    groupId: String,
    isSearching: Boolean,
    onGroupIdChange: (String) -> Unit,
    onSearch: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("加入群") },
        text = {
            Column {
                OutlinedTextField(
                    value = groupId,
                    onValueChange = onGroupIdChange,
                    label = { Text("群号") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSearch,
                enabled = !isSearching
            ) {
                if (isSearching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("搜索")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
fun CreateGroupDialog(
    name: String,
    description: String,
    isPrivate: Boolean,
    avatarPath: String?,
    isCreating: Boolean,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onPrivateChange: (Boolean) -> Unit,
    onSelectAvatar: () -> Unit,
    onCreate: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("创建群聊") },
        text = {
            Column {
                // 群名称输入框（带加号按钮）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (avatarPath != null) {
                        Image(
                            painter = rememberAsyncImagePainter(avatarPath),
                            contentDescription = "群头像预览",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        IconButton(onClick = onSelectAvatar) {
                            Icon(Icons.Default.Add, contentDescription = "选择头像")
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = { Text("群聊名称") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // 描述输入框
                OutlinedTextField(
                    value = description,
                    onValueChange = onDescriptionChange,
                    label = { Text("群描述") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // 是否私有开关
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("私有群")
                    Switch(
                        checked = isPrivate,
                        onCheckedChange = onPrivateChange,
                        thumbContent = {
                            Icon(
                                imageVector = if (isPrivate) Icons.Default.Check else Icons.Default.Close,
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                                tint = if (isPrivate) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                }
                            )
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onCreate,
                enabled = !isCreating && name.isNotBlank()
            ) {
                if (isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("创建")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
fun FriendItem(friend: Friend, viewModel: MessageViewModel, refreshKey: Long) {
    val context = LocalContext.current
    val chatType = if (friend.type == "group") 2 else 1
    val chatId = friend.id
    val draft = remember(refreshKey) { DraftManager.getDraft(chatType, chatId) }
    val draftTime = remember(refreshKey) { DraftManager.getDraftTime(chatType, chatId) }
    
    val lastMsgText = if (!draft.isNullOrBlank()) "[草稿] $draft" else (friend.lastMessage ?: "暂无消息")
    val lastMsgColor = if (!draft.isNullOrBlank()) Color.Red 
        else if (friend.unreadCount > 0) MaterialTheme.colorScheme.primary 
        else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                viewModel.markAsRead(friend.id, chatType)
                val intent = Intent(context, MessageDetailActivity::class.java)
                if (friend.type == "group") {
                    intent.putExtra("chat_type", 2)
                    intent.putExtra("chat_id", friend.id)
                } else {
                    intent.putExtra("chat_type", 1)
                    intent.putExtra("user_id", friend.id)
                }
                context.startActivity(intent)
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 头像（不再显示未读数字）
        Image(
            painter = rememberAsyncImagePainter(friend.avatar),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (friend.type == "group") friend.name else friend.username,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                if (friend.title.isNotBlank()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        modifier = Modifier.size(14.dp),
                        contentDescription = null,
                        imageVector = Icons.Default.CheckCircle,
                        tint = when (friend.titleStatus) {
                            1 -> MaterialTheme.colorScheme.error
                            2 -> MaterialTheme.colorScheme.tertiary
                            4 -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                if (friend.type == "group") {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = "群聊",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 消息摘要 + @/未读角标 + 时间
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = lastMsgText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = lastMsgColor,
                    modifier = Modifier.weight(1f)
                )

                // @ 提示（仅群聊，红色 @ 图标）
                if (friend.type == "group" && friend.mentionCount > 0) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ) {
                        Text("@", style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                // 未读数字角标
                if (friend.unreadCount > 0) {
                    Badge {
                        Text("${friend.unreadCount}", fontSize = 10.sp)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }


                if (!draft.isNullOrBlank()) {
                    val displayTime = if (!draftTime.isNullOrBlank()) {
                        formatRelativeTime(draftTime)
                    } else {
                        ""  // 无时间则不显示
                    }
                    if (displayTime.isNotBlank()) {
                        Text(
                            text = displayTime,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else if (friend.lastMessageTime != null) {
                    Text(
                        text = formatRelativeTime(friend.lastMessageTime),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
/**
 * 会话列表顶部的搜索入口（样式与参考项目 ConversationSearchHeader 一致）
 */
@Composable
private fun ConversationSearchHeader(
    onSearchClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 2.dp,
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onSearchClick)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "搜索&发现",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SwipeableRow(
    itemKey: String,
    openItemKey: String?,
    onOpenChange: (String?) -> Unit,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val deleteWidth = 80.dp
    val deleteWidthPx = with(density) { deleteWidth.toPx() }
    // 用 Animatable 承载偏移，松手时弹簧回弹/吸附（参考项目手感）
    val offsetX = remember { Animatable(0f) }

    // 只允许一行展开：别的行成为当前展开项时，自己收回（参考项目 openItemKey 逻辑）
    LaunchedEffect(openItemKey) {
        if (openItemKey != itemKey && offsetX.value != 0f) {
            offsetX.animateTo(0f, spring())
        }
    }

    fun settle() {
        val target = if (offsetX.value < -deleteWidthPx / 2f) -deleteWidthPx else 0f
        scope.launch { offsetX.animateTo(target, spring(stiffness = 900f)) }
        onOpenChange(
            when {
                target != 0f -> itemKey
                openItemKey == itemKey -> null
                else -> openItemKey
            }
        )
    }

    // 删除确认弹窗
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirm = false
                onOpenChange(null)
                scope.launch { offsetX.animateTo(0f) }
            },
            title = { Text("删除会话") },
            text = { Text("确定要删除这个会话吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onOpenChange(null)
                    scope.launch { offsetX.animateTo(0f) }
                    onDelete()
                }) {
                    Text("确定", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onOpenChange(null)
                    scope.launch { offsetX.animateTo(0f) }
                }) {
                    Text("取消")
                }
            }
        )
    }

    val cardShape = RoundedCornerShape(16.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .height(IntrinsicSize.Min)
    ) {
        // 右侧删除按钮（参考项目样式：圆角容器 + 图标 + 文字，errorContainer 配色）
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .width(deleteWidth)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .clickable {
                        onOpenChange(itemKey)
                        scope.launch { offsetX.animateTo(-deleteWidthPx) }
                        showDeleteConfirm = true
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = "删除",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        // 前景内容（圆角卡片，阴影跟随圆角）
        Surface(
            shape = cardShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(deleteWidthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            // 开始滑动这一行时，让其它已展开的行收回
                            onOpenChange(itemKey)
                        },
                        onDragEnd = { settle() },
                        onDragCancel = { scope.launch { offsetX.animateTo(0f, spring()) } },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo(
                                    (offsetX.value + dragAmount)
                                        .coerceIn(-deleteWidthPx * 1.6f, 0f)
                                )
                            }
                        }
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    // 点击内容区域：已滑开则收起
                    if (offsetX.value < 0f) {
                        onOpenChange(null)
                        scope.launch { offsetX.animateTo(0f) }
                    }
                }
        ) {
            content()
        }
    }
}
fun formatRelativeTime(timeStr: String): String {
    if (timeStr.isBlank()) return ""
    
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val date = sdf.parse(timeStr)
        if (date != null) {
            val now = Date()
            val diff = now.time - date.time
            when {
                diff < 60 * 1000 -> "刚刚"
                diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)}分钟前"
                diff < 24 * 60 * 60 * 1000 -> SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
                else -> SimpleDateFormat("MM-dd", Locale.getDefault()).format(date)
            }
        } else {
            if (timeStr.length >= 16) timeStr.substring(11, 16)
            else if (timeStr.length >= 5) timeStr.substring(0, 5)
            else timeStr
        }
    } catch (_: Exception) {
        if (timeStr.length >= 16) timeStr.substring(11, 16)
        else if (timeStr.length >= 5) timeStr.substring(0, 5)
        else timeStr
    }
}