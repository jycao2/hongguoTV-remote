package com.hongguo.remote.ui.mine

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.hongguo.remote.ui.common.Hg
import com.hongguo.remote.ui.common.HgDialog
import com.hongguo.remote.ui.viewmodel.MineViewModel
import com.hongguo.remote.ui.viewmodel.UpdateState

/**
 * "我的"：与 H5 同一套卡片样式（深色渐变卡 + 细描边 + 两行设置项）。
 * 检查更新若发现新版本，弹窗也用同一套 HgDialog，而不是 Material 默认弹窗。
 */
@Composable
fun MineScreen(nav: NavHostController, viewModel: MineViewModel) {
    val updateState by viewModel.updateState.collectAsState()
    val context = LocalContext.current
    var showUpdate by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(Hg.Card, androidx.compose.ui.graphics.Color(0xFF121824))))
                .border(1.dp, Hg.Line, RoundedCornerShape(16.dp))
                .padding(vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("当前版本", color = Hg.Text, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Text(viewModel.versionName, color = Hg.Muted, fontSize = 14.sp)
            }
            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(Hg.Line))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    // 整行可点：之前把点击挂在右侧那行灰字上，文字自身 clickable(enabled=false) 会吞掉手势，
                    // 结果点「点一下检查」完全没反应（2026-12-13 反馈）
                    .clickable(enabled = updateState !is UpdateState.Checking) {
                        if (updateState is UpdateState.HasUpdate) showUpdate = true
                        else viewModel.checkUpdate()
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("检查更新", color = Hg.Text, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Text(
                    when (val s = updateState) {
                        is UpdateState.Checking -> "检查中…"
                        is UpdateState.Latest -> "已是最新"
                        is UpdateState.HasUpdate -> "有新版本 ${s.newVersion}"
                        is UpdateState.Error -> "检查失败，点此重试"
                        is UpdateState.Idle -> "点一下检查"
                    },
                    fontSize = 14.sp,
                    color = when (val s = updateState) {
                        is UpdateState.HasUpdate -> Hg.Red2
                        is UpdateState.Error -> Hg.Red2
                        is UpdateState.Latest -> Hg.Green
                        // 待点状态用强调色：灰色字看着像禁用，用户以为点不动
                        is UpdateState.Idle -> Hg.Red2
                        else -> Hg.Muted
                    }
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "红果遥控 · 与电视端红果TV配套使用",
            color = Hg.Muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp)
        )
    }

    val hasUpdate = updateState as? UpdateState.HasUpdate
    if (showUpdate && hasUpdate != null) {
        HgDialog(
            title = "发现新版本 ${hasUpdate.newVersion}",
            message = "建议更新到最新版本，修复问题并改进体验。",
            cancelText = "稍后",
            confirmText = "去下载",
            onCancel = { showUpdate = false },
            onConfirm = {
                showUpdate = false
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(hasUpdate.url)))
                }
            }
        )
    }
}
