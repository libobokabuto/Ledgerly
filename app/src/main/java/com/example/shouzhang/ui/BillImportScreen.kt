package com.example.shouzhang.ui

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.BillSource
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Positive
import com.example.shouzhang.ui.theme.Surface
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

@Composable
fun BillImportScreen(
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    viewModel: BillImportViewModel = viewModel()
) {
    var source by remember { mutableStateOf(BillSource.ALIPAY) }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<ImportPreview?>(null) }
    val scope = rememberCoroutineScope()
    val zone = remember { ZoneId.systemDefault() }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        loading = true
        preview = null
        scope.launch {
            runCatching {
                viewModel.parse(uri, source, password)
            }.onSuccess {
                preview = it
            }.onFailure {
                onToast(it.message ?: "解析失败，请确认文件格式")
            }
            loading = false
        }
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
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "返回",
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text("导入账单", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("支付宝 / 微信，先预览再入账", fontSize = 10.5.sp, color = Faint)
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .padding(3.dp)
        ) {
            BillSource.entries.forEach { item ->
                val selected = item == source
                Box(
                    Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) Color.White.copy(alpha = 0.13f) else Color.Transparent)
                        .clickable {
                            source = item
                            preview = null
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        item.label,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) Ink else Muted
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text("怎么导出", fontSize = 12.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            Text(
                if (source == BillSource.ALIPAY) {
                    "支付宝 → 我的 → 账单 → 右上角“…” → 开具交易流水证明 / 账单导出。下载 ZIP、CSV 或 XLSX 后选进来。"
                } else {
                    "微信 → 我 → 服务 → 钱包 → 账单 → 常见问题 → 下载账单。压缩包密码在邮件或短信里；CSV / ZIP / XLSX 都行。"
                },
                fontSize = 11.5.sp,
                color = Ink,
                lineHeight = 18.sp
            )

            if (source == BillSource.WECHAT) {
                Spacer(Modifier.height(12.dp))
                Text("ZIP 密码（没有密码可留空）", fontSize = 10.5.sp, color = Muted)
                Spacer(Modifier.height(6.dp))
                BasicTextField(
                    value = password,
                    onValueChange = { password = it },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 14.sp, color = Ink),
                    cursorBrush = SolidColor(Ink),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    decorationBox = { inner ->
                        if (password.isEmpty()) {
                            Text("微信账单压缩包密码", fontSize = 12.sp, color = Faint)
                        }
                        inner()
                    }
                )
            }

            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFE9E9EC))
                    .clickable(enabled = !loading) {
                        picker.launch(arrayOf("*/*"))
                    },
                contentAlignment = Alignment.Center
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color(0xFF151517),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        "选择账单文件",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF151517)
                    )
                }
            }
        }

        preview?.let { data ->
            Spacer(Modifier.height(14.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Surface)
                    .border(1.dp, Line, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${data.source.label}账单", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                    Spacer(Modifier.weight(1f))
                    Text(data.accountName, fontSize = 10.5.sp, color = Muted)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "共 ${data.totalRows} 条 · 去重 ${data.duplicateCount} 条 · 跳过 ${data.skippedRows} 条",
                    fontSize = 10.5.sp,
                    color = Faint
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Column {
                        Text("支出", fontSize = 10.sp, color = Faint)
                        Text(formatMoney(data.expenseMinor), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                    }
                    Column {
                        Text("收入", fontSize = 10.sp, color = Faint)
                        Text(formatMoney(data.incomeMinor), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Positive)
                    }
                }
                if (data.firstOccurredAt != null && data.lastOccurredAt != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${dateLabel(data.firstOccurredAt, zone)} — ${dateLabel(data.lastOccurredAt, zone)}",
                        fontSize = 10.5.sp,
                        color = Faint
                    )
                }

                if (data.rows.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = LineSoft, thickness = 1.dp)
                    data.rows.take(5).forEach { row ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                row.note,
                                fontSize = 11.5.sp,
                                color = Ink,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                row.categoryName,
                                fontSize = 9.5.sp,
                                color = Faint
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                formatSignedMoney(row.amountMinor, row.type == "EXPENSE"),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (row.type == "EXPENSE") Ink else Positive
                            )
                        }
                    }
                    if (data.rows.size > 5) {
                        Text("还有 ${data.rows.size - 5} 条…", fontSize = 10.sp, color = Faint)
                    }
                }

                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (data.rows.isEmpty()) Color.White.copy(alpha = 0.06f) else Color(0xFFE9E9EC))
                        .clickable(enabled = data.rows.isNotEmpty()) {
                            scope.launch {
                                loading = true
                                runCatching { viewModel.commit(data) }
                                    .onSuccess {
                                        onToast("已导入 $it 条流水")
                                        onBack()
                                    }
                                    .onFailure {
                                        onToast("导入失败：${it.message ?: "未知错误"}")
                                    }
                                loading = false
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (data.rows.isEmpty()) "没有可导入的新流水" else "确认导入 ${data.rows.size} 条",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (data.rows.isEmpty()) Faint else Color(0xFF151517)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "导入只补历史流水，不会改变账户当前余额；重复导入会用指纹自动跳过。",
            fontSize = 10.5.sp,
            color = Faint,
            lineHeight = 16.sp
        )
    }
}

private fun dateLabel(epochMillis: Long, zone: ZoneId): String {
    val date = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
    return "${date.year}年${date.monthValue}月${date.dayOfMonth}日"
}
