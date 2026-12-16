package com.example.shouzhang.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Surface
import com.example.shouzhang.ui.theme.ThemeState
import com.example.shouzhang.update.UpdateUiState
import com.example.shouzhang.update.appVersionName

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenBookkeeping: () -> Unit,
    onOpenData: () -> Unit,
    onToast: (String) -> Unit,
    updateState: UpdateUiState = UpdateUiState(),
    onCheckUpdate: () -> Unit = {},
    onDebugSimulateUpdate: (String, Boolean) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val versionName = remember { appVersionName(context) }
    val updateSubtitle = when {
        updateState.checking -> "正在检查 GitHub Release…"
        !updateState.manualMessage.isNullOrBlank() -> updateState.manualMessage ?: ""
        updateState.lastCheckAt > 0L -> "上次检查：${dateTimeLabel(updateState.lastCheckAt)}"
        else -> "从 GitHub Release 检查新版本"
    }
    var notificationsEnabled by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsEnabled =
                    NotificationManagerCompat.from(context).areNotificationsEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = granted
        if (!granted) {
            openNotificationSettings(context, onToast)
        }
    }

    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 30.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "返回",
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Text("设置", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
        }

        Spacer(Modifier.height(16.dp))
        SettingsCard {
            SettingsRow(
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                title = "记账",
                subtitle = "周期账单与固定扣款",
                onClick = onOpenBookkeeping
            )
            HorizontalDivider(color = LineSoft, thickness = 1.dp)
            SettingsRow(
                icon = Icons.Outlined.NotificationsActive,
                title = "账单提醒",
                subtitle = if (notificationsEnabled) "通知已开启 · 每天 09:00" else "系统未允许通知",
                subtitleColor = if (notificationsEnabled) Faint else Amber,
                trailing = "09:00",
                iconTint = if (notificationsEnabled) Muted else Amber,
                onClick = {
                    val canAsk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    if (canAsk) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        openNotificationSettings(context, onToast)
                    }
                }
            )
        }

        Spacer(Modifier.height(12.dp))
        SettingsCard {
            SettingsRow(
                icon = Icons.Outlined.Payments,
                title = "汇率",
                subtitle = "当前仅支持人民币",
                trailing = "人民币"
            )
            HorizontalDivider(color = LineSoft, thickness = 1.dp)
            SettingsRow(
                icon = Icons.Outlined.Storage,
                title = "数据",
                subtitle = "备份、恢复、自动备份、清空",
                onClick = onOpenData
            )
        }

        Spacer(Modifier.height(12.dp))
        SettingsCard {
            SettingsRow(
                icon = Icons.Outlined.DarkMode,
                title = "外观",
                subtitle = "深色模式、藏起金额",
                trailing = "固定深色"
            )
            HorizontalDivider(color = LineSoft, thickness = 1.dp)
            SettingsRow(
                icon = Icons.Outlined.DarkMode,
                title = "纯黑背景",
                subtitle = "OLED 纯黑，省电也更安静",
                trailing = if (ThemeState.oledBlack) "开" else "关",
                onClick = { ThemeState.setOledBlack(context, !ThemeState.oledBlack) }
            )
            HorizontalDivider(color = LineSoft, thickness = 1.dp)
            SettingsRow(
                icon = Icons.Outlined.VisibilityOff,
                title = "隐藏金额",
                subtitle = "所有金额显示为 ••••",
                trailing = if (Privacy.hidden) "开" else "关",
                onClick = { Privacy.setHidden(context, !Privacy.hidden) }
            )
            HorizontalDivider(color = LineSoft, thickness = 1.dp)
            SettingsRow(
                icon = Icons.Outlined.Vibration,
                title = "体验",
                subtitle = "震动反馈",
                trailing = "已开启"
            )
        }

        Spacer(Modifier.height(12.dp))
        SettingsCard {
            SettingsRow(
                icon = Icons.Outlined.SystemUpdate,
                title = "检查更新",
                subtitle = updateSubtitle,
                subtitleColor = if (updateState.manualError) Amber else Faint,
                trailing = if (updateState.checking) "…" else "检查",
                onClick = if (updateState.checking) null else onCheckUpdate
            )
            HorizontalDivider(color = LineSoft, thickness = 1.dp)
            SettingsRow(
                icon = Icons.Outlined.Info,
                title = "关于",
                subtitle = "简账 · $versionName",
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://github.com/libobokabuto/Ledgerly")
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(intent) }
                }
            )
        }

        DebugUpdateSettingsSection(onDebugSimulateUpdate = onDebugSimulateUpdate)

        Spacer(Modifier.height(14.dp))
        Text(
            "账单提醒需要系统通知权限；授予后每天 09:00 检查一次即将到期的周期账单。",
            fontSize = 10.5.sp,
            color = Faint,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "检查更新只访问 GitHub API 和 Release 资产，不上传账本或设备数据，也不在 App 内保存 GitHub token。",
            fontSize = 10.5.sp,
            color = Faint,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}

@Composable
internal fun SettingsCard(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Surface)
            .border(1.dp, Line, RoundedCornerShape(18.dp))
    ) {
        content()
    }
}

@Composable
internal fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailing: String? = null,
    subtitleColor: Color = Faint,
    iconTint: Color = Muted,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.055f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, color = Ink)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, fontSize = 10.5.sp, color = subtitleColor, lineHeight = 14.sp)
        }
        if (trailing != null) {
            Text(trailing, fontSize = 11.5.sp, color = Muted)
            Spacer(Modifier.width(4.dp))
        }
        if (onClick != null) {
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = Faint,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
private fun openNotificationSettings(context: Context, onToast: (String) -> Unit) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
        .onFailure { onToast("请到系统设置里允许通知") }
}
