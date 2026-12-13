package com.hongguo.remote.ui.remote

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.hongguo.remote.ui.common.HgDialog
import com.hongguo.remote.ui.common.HgTextField

/**
 * 扫码成功后命名遥控器：弹窗样式与 H5 的 #nameDialog 一致（深色卡片、输入框、取消/完成）。
 */
@Composable
fun NameRemoteDialog(
    suggested: String?,
    defaultName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(suggested ?: defaultName) }

    HgDialog(
        title = "命名遥控器",
        message = "为该红果TV设备起一个名字，便于识别。",
        cancelText = "取消",
        confirmText = "完成",
        onCancel = onDismiss,
        onConfirm = { onConfirm(name.ifBlank { defaultName }) }
    ) {
        HgTextField(
            value = name,
            placeholder = "例如：客厅电视",
            onValueChange = { if (it.length <= 20) name = it }
        )
    }
}
