package com.example.shouzhang.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.BackupData
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Red
import com.example.shouzhang.ui.theme.Surface
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun DataScreen(
    onBack: () -> Unit,
    onReset: () -> Unit
) {
    var confirm by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<Pair<String, BackupData>?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val backupViewModel: BackupViewModel = viewModel()

    fun message(text: String) {
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val json = backupViewModel.exportJson()
                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(json.toByteArray(Charsets.UTF_8))
                } ?: error("无法写入文件")
            }.onSuccess {
                message("备份已导出")
            }.onFailure {
                message("导出失败：${it.message ?: "未知错误"}")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val text = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                    ?: error("无法读取文件")
                val preview = backupViewModel.preview(text)
                pendingImport = text to preview
            }.onFailure {
                message("导入失败：${it.message ?: "文件格式不正确"}")
            }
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "返回",
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text("数据", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("备份、恢复与重新开始", fontSize = 10.5.sp, color = Faint)
            }
        }

        Spacer(Modifier.height(16.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text("备份与恢复", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.height(6.dp))
            Text(
                "导出为 JSON 文件；更新软件或换手机后，选这个文件恢复。导入会覆盖当前所有数据。",
                fontSize = 11.5.sp,
                color = Muted,
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .border(1.dp, Line, RoundedCornerShape(13.dp))
                        .clickable {
                            exportLauncher.launch("shouzhang-backup-${LocalDate.now()}.json")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("导出备份", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                }
                Box(
                    Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .border(1.dp, Line, RoundedCornerShape(13.dp))
                        .clickable {
                            importLauncher.launch(
                                arrayOf("application/json", "text/plain", "application/octet-stream")
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("导入备份", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text("清空当前账本", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.height(6.dp))
            Text(
                "示例账本自带 6 个账户、7 笔流水、2 个订阅和 1 份预算。清空会删除所有流水、订阅和预算，并换成 4 个空白账户：现金、支付宝、微信、银行卡。7 个分类会保留，不影响你记账。",
                fontSize = 11.5.sp,
                color = Muted,
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Red.copy(alpha = 0.14f))
                    .clickable { confirm = true },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                Text(
                    "清空当前账本，重新开始",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Red
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "清空后无法恢复；如果想保留当前数据，先导出备份。",
            fontSize = 10.5.sp,
            color = Faint,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }

    pendingImport?.let { (text, data) ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("恢复这份备份？", color = Ink) },
            text = {
                Text(
                    "账户 ${data.accounts.size} 个、分类 ${data.categories.size} 个、" +
                        "流水 ${data.transactions.size} 条、订阅 ${data.subscriptions.size} 个。" +
                        "导入会覆盖当前全部数据。",
                    color = Muted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            runCatching { backupViewModel.restore(text) }
                                .onSuccess {
                                    pendingImport = null
                                    message("已恢复 ${it.transactions.size} 条流水")
                                }
                                .onFailure {
                                    message("恢复失败：${it.message ?: "未知错误"}")
                                }
                        }
                    }
                ) {
                    Text("覆盖并恢复", color = Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImport = null }) {
                    Text("取消", color = Muted)
                }
            },
            containerColor = Color(0xFF202023)
        )
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("清空当前账本？", color = Ink) },
            text = {
                Text(
                    "所有流水、订阅、预算都会被删除，账户会换成 4 个余额为 0 的账户。这个操作不能撤销。",
                    color = Muted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirm = false
                        onReset()
                    }
                ) {
                    Text("清空并开始", color = Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) {
                    Text("取消", color = Muted)
                }
            },
            containerColor = Color(0xFF202023)
        )
    }
}
