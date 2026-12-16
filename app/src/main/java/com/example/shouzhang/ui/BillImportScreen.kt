package com.example.shouzhang.ui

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
import androidx.compose.foundation.verticalScroll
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
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.ShouzhangSans
import com.example.shouzhang.ui.theme.ShouzhangNumeric
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Positive
import com.example.shouzhang.ui.theme.Sizes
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
    var decisions by remember {
        mutableStateOf<Map<String, DuplicateDecision>>(emptyMap())
    }
    val scope = rememberCoroutineScope()
    val zone = remember { ZoneId.systemDefault() }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        loading = true
        preview = null
        decisions = emptyMap()
        scope.launch {
            runCatching {
                viewModel.parse(uri, source, password)
            }.onSuccess {
                preview = it
                decisions = emptyMap()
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
                icon = UiIcons.ArrowLeft,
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
                val background = animateColorAsState(
                    targetValue = if (selected) Color.White.copy(alpha = 0.13f) else Color.Transparent,
                    animationSpec = tween(140),
                    label = "sourceBg"
                ).value
                val textColor = animateColorAsState(
                    targetValue = if (selected) Ink else Muted,
                    animationSpec = tween(140),
                    label = "sourceText"
                ).value
                Box(
                    Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(background)
                        .pressable(onClick = {
                            source = item
                            preview = null
                            decisions = emptyMap()
                        }),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        item.label,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = textColor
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
                textStyle = TextStyle(fontFamily = ShouzhangSans, fontSize = 14.sp, color = Ink),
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

        }

        if (loading) {
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Surface)
                    .border(1.dp, Line, RoundedCornerShape(18.dp))
                    .padding(vertical = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Blue,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("正在解析账单…", style = AppType.Caption, color = Muted)
                }
            }
        } else if (preview == null) {
            Spacer(Modifier.height(12.dp))
            EmptyStateCard(
                icon = UiIcons.FileImport,
                title = "还没有选择账单",
                caption = "先按上面的步骤导出账单，再选择文件预览；导入只补历史流水，不改变账户当前余额",
                actionLabel = "选择账单文件",
                onAction = { picker.launch(arrayOf("*/*")) }
            )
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
                        Text(formatMoney(data.expenseMinor), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, fontFamily = ShouzhangNumeric, color = Ink)
                    }
                    Column {
                        Text("收入", fontSize = 10.sp, color = Faint)
                        Text(formatMoney(data.incomeMinor), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, fontFamily = ShouzhangNumeric, color = Positive)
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

                val suspectedRows = data.rows.filter { it.manualDuplicates.isNotEmpty() }
                val unresolved = suspectedRows.count { it.importHash !in decisions }
                val importRows = data.rows.filter { row ->
                    row.manualDuplicates.isEmpty() ||
                        decisions[row.importHash] == DuplicateDecision.IMPORT
                }
                val skippedByChoice = suspectedRows.count {
                    decisions[it.importHash] == DuplicateDecision.SKIP
                }

                if (suspectedRows.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = LineSoft, thickness = 1.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "疑似与手工记录重复 ${suspectedRows.size} 条",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Amber
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "只提示，不会自动跳过或合并。请逐条选择“跳过导入”或“仍然导入”。",
                        fontSize = 10.5.sp,
                        color = Faint,
                        lineHeight = 16.sp
                    )
                    suspectedRows.forEach { row ->
                        DuplicateDecisionBlock(
                            row = row,
                            decision = decisions[row.importHash],
                            onDecision = { choice ->
                                decisions = decisions + (row.importHash to choice)
                            }
                        )
                    }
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
                                fontFamily = ShouzhangNumeric,
                                color = if (row.type == "EXPENSE") Ink else Positive
                            )
                        }
                    }
                    if (data.rows.size > 5) {
                        Text("还有 ${data.rows.size - 5} 条…", fontSize = 10.sp, color = Faint)
                    }
                }

                Spacer(Modifier.height(12.dp))
                val canCommit = data.rows.isNotEmpty() &&
                    unresolved == 0 &&
                    importRows.isNotEmpty()
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (canCommit) Color(0xFFE9E9EC)
                            else Color.White.copy(alpha = 0.06f)
                        )
                        .clickable(enabled = canCommit) {
                            scope.launch {
                                loading = true
                                runCatching { viewModel.commit(data, importRows) }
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
                        when {
                            data.rows.isEmpty() -> "没有可导入的新流水"
                            unresolved > 0 -> "请先处理 $unresolved 条疑似重复"
                            importRows.isEmpty() -> "疑似重复已全部选择跳过"
                            skippedByChoice > 0 ->
                                "确认导入 ${importRows.size} 条（跳过 $skippedByChoice 条）"
                            else -> "确认导入 ${importRows.size} 条"
                        },
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (canCommit) Color(0xFF151517) else Faint
                    )
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = Sizes.touchTarget)
                        .clip(RoundedCornerShape(12.dp))
                        .pressable(
                            enabled = !loading,
                            onClick = { picker.launch(arrayOf("*/*")) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("重新选择文件", style = AppType.Label, color = Blue)
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "导入只补历史流水，不会改变账户当前余额；重复导入会用指纹自动跳过。" +
                "疑似与手工记录重复的只提示，由你决定是否导入。",
            fontSize = 10.5.sp,
            color = Faint,
            lineHeight = 16.sp
        )
    }
}

private enum class DuplicateDecision { SKIP, IMPORT }

@Composable
private fun DuplicateDecisionBlock(
    row: ImportRow,
    decision: DuplicateDecision?,
    onDecision: (DuplicateDecision) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Color.White.copy(alpha = 0.045f))
            .padding(11.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "导入：${row.note}",
                fontSize = 11.5.sp,
                color = Ink,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Text(
                formatSignedMoney(row.amountMinor, row.type == "EXPENSE"),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = ShouzhangNumeric,
                color = if (row.type == "EXPENSE") Ink else Positive
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            "${dateTimeLabel(row.occurredAt)} · ${row.categoryName}",
            fontSize = 10.sp,
            color = Faint
        )
        row.manualDuplicates.forEach { detail ->
            val tx = detail.transaction
            Spacer(Modifier.height(7.dp))
            Text(
                "候选手工流水：${tx.note.ifBlank { "未填备注" }} · " +
                    "${detail.categoryName ?: "未分类"}" +
                    (detail.accountName?.let { " · $it" } ?: ""),
                fontSize = 10.5.sp,
                color = Muted,
                lineHeight = 15.sp
            )
            Text(
                "${transactionTimeLabel(tx.occurredAt)} · " +
                    formatSignedMoney(tx.amountMinor, tx.type == "EXPENSE") +
                    (tx.merchant?.takeIf { it.isNotBlank() }?.let { " · 来源 $it" } ?: ""),
                fontSize = 10.sp,
                color = Faint,
                lineHeight = 15.sp
            )
        }
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DecisionChip(
                label = "跳过导入",
                selected = decision == DuplicateDecision.SKIP,
                selectedColor = Amber,
                onClick = { onDecision(DuplicateDecision.SKIP) }
            )
            DecisionChip(
                label = "仍然导入",
                selected = decision == DuplicateDecision.IMPORT,
                selectedColor = Blue,
                onClick = { onDecision(DuplicateDecision.IMPORT) }
            )
        }
    }
}

@Composable
private fun DecisionChip(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    val background = animateColorAsState(
        targetValue = if (selected) selectedColor.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f),
        animationSpec = tween(140),
        label = "decisionBg"
    ).value
    val borderColor = animateColorAsState(
        targetValue = if (selected) selectedColor.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f),
        animationSpec = tween(140),
        label = "decisionBorder"
    ).value
    val textColor = animateColorAsState(
        targetValue = if (selected) Ink else Muted,
        animationSpec = tween(140),
        label = "decisionText"
    ).value
    Box(
        Modifier
            .heightIn(min = Sizes.touchTarget)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .border(
                1.dp,
                borderColor,
                RoundedCornerShape(10.dp)
            )
            .pressable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp)
    ) {
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor
        )
    }
}

private fun dateLabel(epochMillis: Long, zone: ZoneId): String {
    val date = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
    return "${date.year}年${date.monthValue}月${date.dayOfMonth}日"
}
