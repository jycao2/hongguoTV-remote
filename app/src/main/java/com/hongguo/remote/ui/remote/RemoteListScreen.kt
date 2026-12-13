package com.hongguo.remote.ui.remote

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.hongguo.remote.data.RemoteControl
import com.hongguo.remote.ui.common.Hg
import com.hongguo.remote.ui.common.HgDialog
import com.hongguo.remote.ui.common.HgIconBlock
import com.hongguo.remote.ui.navigation.Screen
import com.hongguo.remote.ui.viewmodel.RemoteViewModel

/**
 * 遥控器列表：交互与 H5 对齐——点整卡进入、点右侧「进入 ›」进入、点右侧「✕」删除（弹窗确认）。
 *
 * 原来是自己写的「右滑露出删除」，H5 里没有这个手势，改成显式按钮两边才一致（2026-12-13）。
 */
@Composable
fun RemoteListScreen(
    nav: NavHostController,
    remotes: List<RemoteControl>,
    viewModel: RemoteViewModel
) {
    var pendingDelete by remember { mutableStateOf<RemoteControl?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Text("已添加 ${remotes.size} 台设备", color = Hg.Muted, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(remotes, key = { it.id }) { remote ->
                RemoteCard(
                    remote = remote,
                    onOpen = { nav.navigate(Screen.Control.create(remote.id)) },
                    onDelete = { pendingDelete = remote }
                )
            }
        }
    }

    pendingDelete?.let { target ->
        HgDialog(
            title = "删除遥控器",
            message = "确定要删除「${target.name}」吗？删除后需重新扫码导入。",
            cancelText = "取消",
            confirmText = "删除",
            onCancel = { pendingDelete = null },
            onConfirm = {
                viewModel.delete(target)
                pendingDelete = null
            }
        )
    }
}

/** 单张卡片：照 H5 的 .remote —— 渐变底、红色图标块、进入胶囊、删除 ✕ */
@Composable
private fun RemoteCard(
    remote: RemoteControl,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Hg.Card, Color(0xFF121824))))
            .border(1.dp, Hg.Line, RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HgIconBlock(Icons.Filled.Tv, size = 46)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                remote.name,
                color = Hg.Text,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                "${remote.host}:${remote.port}",
                color = Hg.Muted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(10.dp))
        // 「进入 ›」：H5 里是可点的红色胶囊
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(9.dp))
                .background(Hg.Red.copy(alpha = 0.12f))
                .border(1.dp, Hg.Red.copy(alpha = 0.28f), RoundedCornerShape(9.dp))
                .clickable(onClick = onOpen)
                .padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("进入 ›", color = Hg.Red2, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.width(4.dp))
        // 删除：H5 里的 ✕，静默样式，点击弹确认
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            Text("✕", color = Hg.Muted, fontSize = 17.sp)
        }
    }
}
