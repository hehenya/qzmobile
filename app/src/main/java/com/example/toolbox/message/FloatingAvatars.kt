/*
 * 浮动头像层：逻辑与 Murexide 参考项目
 * `com.juhao.murexide.ui.chat.FloatingAvatarsLayer` 保持一致。
 *
 * 每个可见的「同一发送者」分组在分组底部绘制一个头像，被列表边缘裁掉时
 * 会贴住可视区域；并额外把时间（日期）指示器的高度计算进去，
 * 避免连续两条消息都带日期指示器时头像位置错乱。
 */
package com.example.toolbox.message

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.toolbox.data.Message
import com.example.toolbox.data.displayAvatar
import com.example.toolbox.data.effectiveMsgId

internal data class AvatarPlacement(
    val message: Message,
    val isMine: Boolean,
    val yPx: Float
)

@Composable
internal fun FloatingAvatarsLayer(
    listState: LazyListState,
    messages: List<Message>,
    listHeightPx: Int,
    bottomInsetPx: Float,
    showMine: Boolean,
    dateIndicatorHeightPx: Float,
    onAvatarClick: (Message) -> Unit,
    onAvatarLongClick: (Message) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val avatarSize = 36.dp
    val avatarSizePx = with(density) { avatarSize.toPx() }

    val placements by remember(
        messages, listHeightPx, bottomInsetPx, showMine,
        avatarSizePx, dateIndicatorHeightPx
    ) {
        derivedStateOf {
            computeAvatarPlacements(
                layoutInfo = listState.layoutInfo,
                messages = messages,
                listHeightPx = listHeightPx,
                bottomInsetPx = bottomInsetPx,
                showMine = showMine,
                avatarSizePx = avatarSizePx,
                dateIndicatorHeightPx = dateIndicatorHeightPx
            )
        }
    }

    Box(modifier = modifier) {
        placements.forEach { placement ->
            key(placement.message.effectiveMsgId) {
                FloatingAvatarItem(
                    placement = placement,
                    avatarSize = avatarSize,
                    onAvatarClick = onAvatarClick,
                    onAvatarLongClick = onAvatarLongClick
                )
            }
        }
    }
}

@Composable
private fun BoxScope.FloatingAvatarItem(
    placement: AvatarPlacement,
    avatarSize: Dp,
    onAvatarClick: (Message) -> Unit,
    onAvatarLongClick: (Message) -> Unit
) {
    val message = placement.message
    val currentOnClick by rememberUpdatedState(onAvatarClick)
    val currentOnLongClick by rememberUpdatedState(onAvatarLongClick)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .align(if (placement.isMine) Alignment.TopEnd else Alignment.TopStart)
            .graphicsLayer {
                translationY = placement.yPx
            }
            .padding(horizontal = 8.dp)
            .combinedClickable(
                onClick = { currentOnClick(message) },
                onLongClick = { currentOnLongClick(message) },
                indication = null,
                interactionSource = interactionSource
            )
    ) {
        AsyncImage(
            model = message.displayAvatar,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
        )
    }
}

/**
 * 计算当前可见的每个发送者分组的头像位置。
 *
 * @param bottomInsetPx 列表底部不可用高度（输入栏/导航条）
 * @param dateIndicatorHeightPx 时间（日期）指示器占用的高度；带 `showDate` 的消息
 *        其气泡实际从 item 顶部再向下偏移这么多，头像不能盖住指示器。
 */
internal fun computeAvatarPlacements(
    layoutInfo: LazyListLayoutInfo,
    messages: List<Message>,
    listHeightPx: Int,
    bottomInsetPx: Float,
    showMine: Boolean,
    avatarSizePx: Float,
    dateIndicatorHeightPx: Float,
    bubbleInsetPx: Float = 0f
): List<AvatarPlacement> {
    val visible = layoutInfo.visibleItemsInfo
    if (visible.isEmpty() || messages.isEmpty() || listHeightPx <= 0) return emptyList()

    val maxY = listHeightPx - bottomInsetPx

    class Group(
        val senderId: Int?,
        val isMine: Boolean,
        val messages: MutableList<Message> = mutableListOf(),
        var minCellTop: Float = Float.MAX_VALUE,
        var maxCellBottom: Float = Float.MIN_VALUE,
    )

    val groups = ArrayList<Group>()
    var currentGroup: Group? = null

    for (info in visible) {
        val message = messages.getOrNull(info.index) ?: continue

        // 系统提示 / 已撤回消息不参与头像分组
        if (message.isSystem || message.isRecalled) {
            currentGroup = null
            continue
        }

        val index = info.index
        val newerMessage = messages.getOrNull(index - 1)
        val olderMessage = messages.getOrNull(index + 1)
        val isFirstFromSender = olderMessage == null ||
                olderMessage.isRecalled || olderMessage.isSystem ||
                olderMessage.senderId != message.senderId
        val isLastFromSender = newerMessage == null ||
                newerMessage.isRecalled || newerMessage.isSystem ||
                newerMessage.senderId != message.senderId

        val bottomInset = if (isFirstFromSender) bubbleInsetPx else 0f
        val topInset = if (isLastFromSender) bubbleInsetPx else 0f

        // 反序列表：offset 从列表底部算起
        val rawBottom = (listHeightPx - bottomInsetPx - info.offset).toFloat()
        val rawTop = rawBottom - info.size.toFloat()

        // 时间指示器渲染在 item 顶部，真实气泡区域要往下让出它的高度
        val dateExtra = if (message.showDate) dateIndicatorHeightPx else 0f

        val cellBottom = rawBottom - bottomInset
        val cellTop = rawTop + dateExtra + topInset

        val isMine = message.isMine
        val sameSender = currentGroup != null &&
                currentGroup.senderId == message.senderId &&
                currentGroup.isMine == isMine

        if (!sameSender) {
            currentGroup = Group(senderId = message.senderId, isMine = isMine)
            groups.add(currentGroup)
        }

        currentGroup.messages.add(message)
        if (cellTop < currentGroup.minCellTop) currentGroup.minCellTop = cellTop
        if (cellBottom > currentGroup.maxCellBottom) currentGroup.maxCellBottom = cellBottom
    }

    val drawGroups = groups
        .filter { it.messages.isNotEmpty() && !(it.isMine && !showMine) }
        .sortedByDescending { it.maxCellBottom }

    val result = ArrayList<AvatarPlacement>(drawGroups.size)
    var maxTopForNext = listHeightPx.toFloat()

    for (group in drawGroups) {
        val message = group.messages.first()

        var avatarTopPx = group.maxCellBottom - avatarSizePx

        if (avatarTopPx < group.minCellTop) {
            avatarTopPx = group.minCellTop
        }
        if (avatarTopPx + avatarSizePx > maxY) {
            avatarTopPx = maxY - avatarSizePx
        }
        if (avatarTopPx + avatarSizePx > listHeightPx) {
            avatarTopPx = listHeightPx - avatarSizePx
        }

        if (avatarTopPx + avatarSizePx > maxTopForNext) {
            avatarTopPx = maxTopForNext - avatarSizePx
        }

        if (avatarTopPx < group.minCellTop) {
            avatarTopPx = group.minCellTop
        }

        maxTopForNext = avatarTopPx

        if (avatarTopPx + avatarSizePx <= 0f) continue
        if (avatarTopPx >= listHeightPx) continue

        result.add(
            AvatarPlacement(
                message = message,
                isMine = group.isMine,
                yPx = avatarTopPx
            )
        )
    }

    return result
}
