package com.example.shouzhang.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.AutoBackupFrequency
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.ShouzhangSans
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Red
import com.example.shouzhang.ui.theme.Sizes
import com.example.shouzhang.ui.theme.Surface
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class PasswordDialogMode { SET, CHANGE }

@Composable
fun AutoBackupScreen(
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    viewModel: AutoBackupViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var running by remember { mutableStateOf(false) }
    var pendingEnableAfterFolder by remember { mutableStateOf(false) }
    var showPasswordStatus by remember { mutableStateOf(false) }
    var showPasswordInput by remember { mutableStateOf(false) }
    var passwordMode by remember { mutableStateOf(PasswordDialogMode.SET) }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var confirmClearPassword by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) { viewModel.syncSchedule() }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refresh()
    }

    fun askNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val folderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            val persisted = runCatching {
                context.contentResolver.takePersistableUriPermission(uri, flags)
            }.isSuccess
            if (persisted) {
                viewModel.setFolder(uri.toString())
                onToast("已选择备份文件夹")
                if (pendingEnableAfterFolder) {
                    if (viewModel.setEnabled(true)) askNotificationPermissionIfNeeded()
                }
            } else {
                onToast("这个文件夹不支持持久授权，请换一个位置")
            }
        }
        pendingEnableAfterFolder = false
    }

    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 30.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(
                icon = UiIcons.ArrowLeft,
                contentDescription = "返回",
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text("自动备份", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("本地文件夹 · 每天或每周 · 可选密码加密", fontSize = 10.5.sp, color = Faint)
            }
        }

        Spacer(Modifier.height(16.dp))
        BackupCard {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("自动备份", fontSize = 13.sp, color = Ink)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (state.enabled) {
                            "已开启 · 每${if (state.frequency == AutoBackupFrequency.DAILY) "天" else "周"}备份"
                        } else {
                            "关闭 · 仍可手动立即备份"
                        },
                        fontSize = 10.5.sp,
                        color = Faint
                    )
                }
                Switch(
                    checked = state.enabled,
                    onCheckedChange = { checked ->
                        if (checked && state.folderUri == null) {
                            pendingEnableAfterFolder = true
                            folderPicker.launch(null)
                        } else {
                            if (viewModel.setEnabled(checked)) {
                                if (checked) {
                                    onToast("自动备份已开启")
                                    askNotificationPermissionIfNeeded()
                                } else {
                                    onToast("自动备份已关闭")
                                }
                            } else {
                                onToast("先选择备份文件夹")
                            }
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF0B0B0D),
                        checkedTrackColor = Blue,
                        uncheckedThumbColor = Muted,
                        uncheckedTrackColor = Color.White.copy(alpha = 0.08f),
                        uncheckedBorderColor = Color.White.copy(alpha = 0.12f)
                    )
                )
            }
            LineDivider()
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { folderPicker.launch(null) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = UiIcons.Folder,
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("备份文件夹", fontSize = 13.sp, color = Ink)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        state.folderName ?: "未选择 · 点这里选择本地文件夹",
                        fontSize = 10.5.sp,
                        color = if (state.folderName == null) Amber else Faint
                    )
                }
                Text("选择", fontSize = 11.5.sp, color = Blue)
            }
            LineDivider()
            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = UiIcons.Calendar,
                        contentDescription = null,
                        tint = Muted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("备份频率", fontSize = 13.sp, color = Ink)
                }
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AutoBackupFrequency.entries.forEach { frequency ->
                        BackupChip(
                            label = if (frequency == AutoBackupFrequency.DAILY) "每天" else "每周",
                            selected = state.frequency == frequency,
                            onClick = { viewModel.setFrequency(frequency) }
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("保留最近份数", fontSize = 12.sp, color = Muted)
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 7, 14, 30).forEach { count ->
                        BackupChip(
                            label = "$count 份",
                            selected = state.keepCount == count,
                            onClick = { viewModel.setKeepCount(count) }
                        )
                    }
                }
            }
            LineDivider()
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { showPasswordStatus = true }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = UiIcons.Lock,
                    contentDescription = null,
                    tint = if (state.encrypted) Blue else Muted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("备份密码", fontSize = 13.sp, color = Ink)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (state.encrypted) {
                            "已开启 · AES-GCM 加密，导入时需要输入密码"
                        } else {
                            "未开启 · 自动备份为明文 JSON"
                        },
                        fontSize = 10.5.sp,
                        color = if (state.encrypted) Faint else Amber,
                        lineHeight = 15.sp
                    )
                }
                Text(
                    if (state.encrypted) "修改" else "设置",
                    fontSize = 11.5.sp,
                    color = Blue
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        val canRun = state.folderUri != null && !running
        Box(
            Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(
                    if (canRun) Color(0xFFE9E9EC) else Color.White.copy(alpha = 0.06f)
                )
                .clickable(enabled = canRun) {
                    scope.launch {
                        running = true
                        viewModel.runNow()
                            .onSuccess {
                                onToast(
                                    "已生成 ${it.fileName}" +
                                        if (it.encrypted) "（已加密）" else "（未加密）"
                                )
                            }
                            .onFailure {
                                onToast("备份失败：${it.message ?: "未知错误"}")
                            }
                        running = false
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (running) "正在备份…" else "立即备份",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (canRun) Color(0xFF151517) else Faint
            )
        }

        state.lastError?.let { error ->
            Spacer(Modifier.height(12.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Amber.copy(alpha = 0.12f))
                    .border(1.dp, Amber.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = UiIcons.AlertTriangle,
                        contentDescription = null,
                        tint = Amber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "上次备份失败",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Amber
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(error, fontSize = 11.sp, color = Ink, lineHeight = 16.sp)
                state.lastErrorAt?.let {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        backupTimeLabel(it),
                        fontSize = 9.5.sp,
                        color = Faint
                    )
                }
            }
        }

        state.lastSuccessAt?.let { successAt ->
            Spacer(Modifier.height(10.dp))
            Text(
                "上次备份成功：${backupTimeLabel(successAt)}" +
                    (state.lastSuccessFile?.let { " · $it" } ?: ""),
                fontSize = 10.5.sp,
                color = Faint,
                lineHeight = 16.sp
            )
        }

        if (!state.notificationsEnabled) {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = UiIcons.BellRinging,
                    contentDescription = null,
                    tint = Amber,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "系统通知未开启：后台备份失败不会弹出通知，只会在本页显示。" +
                        "可在设置里开启通知权限。",
                    fontSize = 10.5.sp,
                    color = Muted,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "自动备份只写入你选择的本地文件夹，不上传云端。每次生成完整备份，按设置只保留最近 N 份。" +
                "备份密码仅用于自动加密，并由系统 Keystore 加密保存，不写入明文偏好设置；" +
                "忘记密码后，旧的加密备份无法恢复。旧的明文 JSON 备份仍可导入。",
            fontSize = 10.5.sp,
            color = Faint,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }

    if (showPasswordStatus) {
        AlertDialog(
            onDismissRequest = { showPasswordStatus = false },
            title = { Text("备份密码", color = Ink) },
            text = {
                Column {
                    Text(
                        if (state.encrypted) {
                            "已开启密码加密。自动备份会用当前密码加密整份 JSON，导入时需要输入这个密码。"
                        } else {
                            "未开启密码加密。自动备份会生成可直接导入的明文 JSON。"
                        },
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "修改密码后，新生成的备份使用新密码，旧备份仍需旧密码。",
                        color = Faint,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPasswordStatus = false
                        passwordMode = if (state.encrypted) {
                            PasswordDialogMode.CHANGE
                        } else {
                            PasswordDialogMode.SET
                        }
                        newPassword = ""
                        confirmPassword = ""
                        showPasswordInput = true
                    }
                ) {
                    Text(if (state.encrypted) "修改密码" else "设置密码", color = Blue)
                }
            },
            dismissButton = {
                Row {
                    if (state.encrypted) {
                        TextButton(
                            onClick = {
                                showPasswordStatus = false
                                confirmClearPassword = true
                            }
                        ) {
                            Text("关闭加密", color = Red)
                        }
                    }
                    TextButton(onClick = { showPasswordStatus = false }) {
                        Text("取消", color = Muted)
                    }
                }
            },
            containerColor = Color(0xFF202023)
        )
    }

    if (showPasswordInput) {
        AlertDialog(
            onDismissRequest = {
                showPasswordInput = false
                newPassword = ""
                confirmPassword = ""
            },
            title = {
                Text(
                    if (passwordMode == PasswordDialogMode.CHANGE) "修改备份密码" else "设置备份密码",
                    color = Ink
                )
            },
            text = {
                Column {
                    Text(
                        "输入至少 4 位密码。自动备份会用这个密码加密，导入时必须输入。",
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    PasswordField(
                        value = newPassword,
                        placeholder = "新密码",
                        onValueChange = { newPassword = it.take(64) }
                    )
                    Spacer(Modifier.height(8.dp))
                    PasswordField(
                        value = confirmPassword,
                        placeholder = "再输入一次",
                        onValueChange = { confirmPassword = it.take(64) }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "密码只保存在本机；忘记后，旧的加密备份无法恢复。",
                        color = Faint,
                        fontSize = 10.5.sp,
                        lineHeight = 15.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when {
                            newPassword.length < 4 -> onToast("密码至少 4 位")
                            newPassword != confirmPassword -> onToast("两次输入的密码不一致")
                            else -> {
                                viewModel.setPassword(newPassword)
                                    .onSuccess {
                                        newPassword = ""
                                        confirmPassword = ""
                                        showPasswordInput = false
                                        onToast("备份密码已保存")
                                    }
                                    .onFailure {
                                        onToast("保存失败：${it.message ?: "未知错误"}")
                                    }
                            }
                        }
                    }
                ) {
                    Text("保存", color = Blue)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPasswordInput = false
                        newPassword = ""
                        confirmPassword = ""
                    }
                ) {
                    Text("取消", color = Muted)
                }
            },
            containerColor = Color(0xFF202023)
        )
    }

    if (confirmClearPassword) {
        AlertDialog(
            onDismissRequest = { confirmClearPassword = false },
            title = { Text("关闭密码加密？", color = Ink) },
            text = {
                Text(
                    "关闭后，后续自动备份会以明文 JSON 保存。已经生成的加密备份仍然需要原密码才能导入。",
                    color = Muted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClearPassword = false
                        viewModel.clearPassword()
                            .onSuccess { onToast("已关闭密码加密") }
                            .onFailure { onToast("操作失败：${it.message ?: "未知错误"}") }
                    }
                ) {
                    Text("关闭加密", color = Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearPassword = false }) {
                    Text("取消", color = Muted)
                }
            },
            containerColor = Color(0xFF202023)
        )
    }
}

@Composable
private fun PasswordField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
                textStyle = TextStyle(fontFamily = ShouzhangSans, fontSize = 14.sp, color = Ink),
        cursorBrush = SolidColor(Ink),
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(horizontal = 12.dp, vertical = 11.dp),
        decorationBox = { inner ->
            if (value.isEmpty()) {
                Text(placeholder, fontSize = 12.sp, color = Faint)
            }
            inner()
        }
    )
}

@Composable
private fun BackupCard(content: @Composable () -> Unit) {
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
private fun LineDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(1.dp)
            .background(LineSoft)
    )
}

@Composable
private fun BackupChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val background = animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f),
        animationSpec = tween(140),
        label = "backupChipBg"
    ).value
    val textColor = animateColorAsState(
        targetValue = if (selected) Ink else Muted,
        animationSpec = tween(140),
        label = "backupChipText"
    ).value
    Box(
        Modifier
            .heightIn(min = Sizes.touchTarget)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .pressable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            fontSize = 11.5.sp,
            color = textColor,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

private fun backupTimeLabel(epochMillis: Long): String {
    val formatter = DateTimeFormatter.ofPattern("M月d日 HH:mm", Locale.CHINA)
    return Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .format(formatter)
}
