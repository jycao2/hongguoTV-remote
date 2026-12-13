package com.hongguo.remote.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

/**
 * H5（hongguo-remote-h5）那套设计语言的 Compose 版本。
 *
 * 卡片、按钮、弹窗全部照 H5 的 CSS 变量来：深底 #0B0E13 / 卡片 #161C26 / 次层 #1F2735 /
 * 描边 #263042 / 强调 #E0453A、#FF6B5E。App 原先用 Material 默认组件，和 H5 是两种观感
 * （2026-12-13 用户要求「页面保持和 H5 一致，包括交互方式」）。
 */
object Hg {
    val Bg = Color(0xFF0B0E13)
    val Card = Color(0xFF161C26)
    val Card2 = Color(0xFF1F2735)
    val Line = Color(0xFF263042)
    val Text = Color(0xFFEEF2F8)
    val Muted = Color(0xFF8A94A6)
    val Red = Color(0xFFE0453A)
    val Red2 = Color(0xFFFF6B5E)
    val Green = Color(0xFF2FBF71)
}

/** 顶部品牌栏：左边 logo 方块 + 「红果遥控」，右边「扫一扫」胶囊 */
@Composable
fun HgHeader(
    titleLead: String = "红果",
    titleAccent: String = "遥控",
    showLogo: Boolean = true,
    scanText: String? = null,
    onScan: (() -> Unit)? = null
) {
    // 自定义顶栏不会自动吃 insets，必须自己让出状态栏高度，否则时间/信号压在标题上
    Column(
        Modifier
            .fillMaxWidth()
            .background(Hg.Bg.copy(alpha = 0.92f))
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showLogo) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Brush.linearGradient(listOf(Hg.Red2, Hg.Red))),
                    contentAlignment = Alignment.Center
                ) {
                    // 电视端图标（白电视），和 H5 左上角保持一致
                    Icon(
                        Icons.Filled.Tv,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(Modifier.width(9.dp))
            }
            Text(
                buildString { append(titleLead); if (titleAccent.isNotBlank()) append(' '); append(titleAccent) },
                style = TextStyle(color = Hg.Text, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            )
            Spacer(Modifier.weight(1f))
            if (onScan != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Hg.Card)
                        .border(1.dp, Hg.Line, RoundedCornerShape(12.dp))
                        .clickable(onClick = onScan)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        scanText ?: "扫一扫",
                        color = Hg.Text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Hg.Line))
    }
}

/** 弹窗：照 H5 的 dialog——深色圆角卡片、标题、内容、底部两个按钮 */
@Composable
fun HgDialog(
    title: String,
    message: String? = null,
    cancelText: String? = null,
    confirmText: String,
    onCancel: (() -> Unit)? = null,
    onConfirm: () -> Unit,
    content: (@Composable () -> Unit)? = null
) {
    Dialog(onDismissRequest = { onCancel?.invoke() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Hg.Card)
                .border(1.dp, Hg.Line, RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            Text(title, color = Hg.Text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            if (message != null) {
                Spacer(Modifier.height(12.dp))
                Text(message, color = Hg.Muted, fontSize = 14.sp, lineHeight = 20.sp)
            }
            if (content != null) {
                Spacer(Modifier.height(14.dp))
                content()
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (cancelText != null) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Hg.Card2)
                            .clickable { onCancel?.invoke() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(cancelText, color = Hg.Text, fontSize = 15.sp) }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Brush.linearGradient(listOf(Hg.Red2, Hg.Red)))
                        .clickable(onClick = onConfirm)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) { Text(confirmText, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

/** 深色输入框：弹窗里命名用 */
@Composable
fun HgTextField(value: String, placeholder: String, onValueChange: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(Hg.Bg)
            .border(1.dp, Hg.Line, RoundedCornerShape(11.dp))
            .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
        if (value.isEmpty()) {
            Text(placeholder, color = Hg.Muted, fontSize = 15.sp)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(color = Hg.Text, fontSize = 15.sp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** 空态里那种带描边的圆形/圆角图标块 */
@Composable
fun HgIconBlock(icon: ImageVector, size: Int = 46, tint: Color = Hg.Red, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size / 3.6f).dp))
            .background(Brush.linearGradient(listOf(Hg.Card2, Color(0xFF242E40))))
            .border(1.dp, Hg.Red.copy(alpha = 0.22f), RoundedCornerShape((size / 3.6f).dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size((size * 0.52f).dp))
    }
}

/** 全屏深色底，避免每次写一遍 */
@Composable
fun HgBackground(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Hg.Red.copy(alpha = 0.16f), Color.Transparent),
                    radius = 900f
                )
            )
            .background(Hg.Bg)
    ) { content() }
}

@Composable
fun HgCenteredHint(text: String) {
    Text(
        text,
        color = Hg.Muted,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}
