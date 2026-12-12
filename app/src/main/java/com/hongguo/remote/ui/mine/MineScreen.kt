package com.hongguo.remote.ui.mine

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.navigation.NavHostController
import com.hongguo.remote.ui.navigation.Screen
import com.hongguo.remote.ui.viewmodel.MineViewModel
import com.hongguo.remote.ui.viewmodel.UpdateState

/**
 * "我的"页面：
 * - 右上角扫一扫添加遥控器
 * - 版本信息展示，点击版本号检查更新
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MineScreen(nav: NavHostController, viewModel: MineViewModel) {
    val updateState by viewModel.updateState.collectAsState()

    // 标题栏与「扫码添加」按钮由 MainActivity 的 Scaffold 统一提供，这里只画内容
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 关于：一张卡片里两行（版本 / 更新状态），和系统「设置」页的观感一致
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(vertical = 4.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text("当前版本", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(
                        viewModel.versionName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = updateState !is UpdateState.Checking) { viewModel.checkUpdate() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text("检查更新", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(
                        when (val s = updateState) {
                            is UpdateState.Checking -> "检查中…"
                            is UpdateState.Latest -> "已是最新"
                            is UpdateState.HasUpdate -> "有新版本 ${s.newVersion}"
                            is UpdateState.Error -> "检查失败"
                            is UpdateState.Idle -> "点一下检查"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = when (val s = updateState) {
                            is UpdateState.HasUpdate, is UpdateState.Error -> MaterialTheme.colorScheme.error
                            is UpdateState.Latest -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
        }
    }
