package com.hongguo.remote.ui.remote

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.hongguo.remote.data.RemoteControl
import com.hongguo.remote.ui.navigation.Screen
import com.hongguo.remote.ui.viewmodel.RemoteViewModel
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * 多遥控器列表：点击进入对应遥控界面；卡片右滑露出删除滑块，删除需二次确认。
 */
@Composable
fun RemoteListScreen(
    nav: NavHostController,
    remotes: List<RemoteControl>,
    viewModel: RemoteViewModel
) {
    var pendingDelete by remember { mutableStateOf<RemoteControl?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "已添加 ${remotes.size} 台设备",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
            )
        }
        items(remotes, key = { it.id }) { remote ->
            SwipeDismissRemoteItem(
                remote = remote,
                onClick = { nav.navigate(Screen.Control.create(remote.id)) },
                onRequestDelete = { pendingDelete = remote }
            )
        }
    }

    // 删除二次确认
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("删除遥控器") },
            text = { Text("确定要删除「${pendingDelete!!.name}」吗？删除后需重新扫码导入。") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(pendingDelete!!)
                    pendingDelete = null
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("取消") }
            }
        )
    }
}

/**
 * 单项：卡片向右拖动露出左侧删除滑块，滑过一半松手保持展开，点击删除触发二次确认。
 * 未展开时点击整行进入遥控界面；已展开时点击整行收起。
 */
@Composable
private fun SwipeDismissRemoteItem(
    remote: RemoteControl,
    onClick: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val maxSwipePx = with(density) { 120.dp.toPx() }
    var open by remember { mutableStateOf(false) }
    var offsetX by remember { mutableFloatStateOf(0f) }

    // 从当前位置平滑收到目标位置（0 或 maxSwipePx）
    fun settle(target: Float) {
        scope.launch {
            androidx.compose.animation.core.animate(
                initialValue = offsetX,
                targetValue = target,
                animationSpec = tween(200)
            ) { value, _ -> offsetX = value }
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        // 底层：删除滑块（卡片右滑后从左侧露出），与卡片同圆角
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.errorContainer),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "删除",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            // 整个滑块区域都可点，别只让文字那一小块能点
            Box(
                Modifier
                    .matchParentSize()
                    .clickable {
                        open = false
                        scope.launch { settle(0f) }
                        onRequestDelete()
                    }
            )
        }

        // 上层：卡片内容，可向右拖动
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        offsetX = (offsetX + delta).coerceIn(0f, maxSwipePx)
                    },
                    onDragStopped = {
                        val target =
                            if (offsetX > maxSwipePx / 2) maxSwipePx else 0f
                        open = target != 0f
                        settle(target)
                    }
                )
                .clickable {
                    if (open) {
                        open = false
                        scope.launch { settle(0f) }
                    } else {
                        onClick()
                    }
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 片头图标做成圆角胶囊，和系统「列表项」的观感一致
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Tv,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        remote.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        // 只显示 host:port：baseUrl 里带着会话 token，一长串甩在列表里既难认也不该露出
                        "${remote.host}:${remote.port}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    Icons.Filled.KeyboardArrowRight,
                    contentDescription = "进入",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
