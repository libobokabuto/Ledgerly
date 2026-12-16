package com.example.shouzhang.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.BlueSoft
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.SurfaceHigh

@Composable
fun UpdateDialog(
    tag: String,
    currentVersion: String,
    downloading: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    onDownload: () -> Unit,
    onLater: () -> Unit,
    onSkip: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Dialog(
        onDismissRequest = { if (!downloading) onLater() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(SurfaceHigh)
                    .border(1.dp, Line, shape)
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BlueSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SystemUpdate,
                            contentDescription = null,
                            tint = Blue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("发现 $tag", style = AppType.DialogTitle, color = Ink)
                        Spacer(Modifier.size(2.dp))
                        Text(
                            "当前版本 $currentVersion",
                            style = AppType.Caption,
                            color = Muted
                        )
                    }
                }

                Spacer(Modifier.size(14.dp))
                Text(
                    "覆盖安装保留账本数据，仍需系统确认。",
                    style = AppType.Body,
                    color = Ink
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    "下载只访问该 GitHub Release 的 APK 和 .sha256；校验通过后打开系统安装器，" +
                        "由你在系统界面确认。不会自动安装、卸载或清空账本。",
                    style = AppType.Caption,
                    color = Muted
                )
                Spacer(Modifier.size(4.dp))
                Text(
                    "跳过此版本后，同一版本不再主动提示；出现更高版本时会再提示。",
                    style = AppType.Caption,
                    color = Faint
                )

                if (downloading || !statusMessage.isNullOrBlank() || !errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.size(12.dp))
                    if (downloading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = Blue,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "正在下载并校验安装包…",
                                style = AppType.Caption,
                                color = Muted
                            )
                        }
                        Spacer(Modifier.size(4.dp))
                    }
                    if (!statusMessage.isNullOrBlank()) {
                        Text(statusMessage, style = AppType.Caption, color = Muted)
                    }
                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.size(2.dp))
                        Text(errorMessage, style = AppType.Caption, color = Amber)
                    }
                }

                Spacer(Modifier.size(16.dp))
                Button(
                    onClick = onDownload,
                    enabled = !downloading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Blue,
                        contentColor = Color(0xFF0B0B0D),
                        disabledContainerColor = Blue.copy(alpha = 0.35f),
                        disabledContentColor = Color(0xFF0B0B0D).copy(alpha = 0.6f)
                    )
                ) {
                    Text(
                        text = if (!errorMessage.isNullOrBlank()) "重试下载并安装" else "下载并安装",
                        style = AppType.BodyStrong
                    )
                }
                Spacer(Modifier.size(2.dp))
                TextButton(
                    onClick = onLater,
                    enabled = !downloading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("稍后", style = AppType.Label, color = Muted)
                }
                TextButton(
                    onClick = onSkip,
                    enabled = !downloading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("跳过此版本", style = AppType.Label, color = Faint)
                }
            }
        }
    }
}
