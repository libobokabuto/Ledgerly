package com.example.shouzhang.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.shouzhang.ui.theme.LineSoft

/** Debug-only mock entry; this file is not part of the release source set. */
@Composable
fun DebugUpdateSettingsSection(onDebugSimulateUpdate: (String, Boolean) -> Unit) {
    Spacer(Modifier.height(12.dp))
    SettingsCard {
        SettingsRow(
            icon = Icons.Outlined.Build,
            title = "调试：模拟发现 0.12",
            subtitle = "仅 debug 构建可见；不创建真实 GitHub Release",
            onClick = { onDebugSimulateUpdate("0.12", false) }
        )
        HorizontalDivider(color = LineSoft, thickness = 1.dp)
        SettingsRow(
            icon = Icons.Outlined.Build,
            title = "调试：模拟发现 0.13",
            subtitle = "跳过 0.12 后，更高版本会再提示",
            onClick = { onDebugSimulateUpdate("0.13", false) }
        )
        HorizontalDivider(color = LineSoft, thickness = 1.dp)
        SettingsRow(
            icon = Icons.Outlined.Build,
            title = "调试：模拟校验失败（0.12）",
            subtitle = "返回错误的 .sha256，验证拒绝调起安装器",
            onClick = { onDebugSimulateUpdate("0.12", true) }
        )
    }
}
