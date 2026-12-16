package com.example.shouzhang.ui

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.data.local.CategoryEntity
import com.example.shouzhang.data.local.TransactionWithDetails
import com.example.shouzhang.data.localDateOf
import com.example.shouzhang.data.occurredAtForSelection
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Radius
import com.example.shouzhang.ui.theme.ShouzhangNumeric
import com.example.shouzhang.ui.theme.Sizes
import com.example.shouzhang.ui.theme.Spacing
import com.example.shouzhang.ui.theme.Stroke
import com.example.shouzhang.ui.theme.SurfaceHigh
import com.example.shouzhang.ui.theme.White10
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

private val OnLight = Color(0xFF0B0B0D)
private val ChipText = Color(0xFFD6D8DE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordSheet(
    categories: List<CategoryEntity>,
    accounts: List<AccountEntity>,
    editing: TransactionWithDetails? = null,
    onDismiss: () -> Unit,
    onSave: (
        type: String,
        amountMinor: Long,
        categoryId: Long,
        accountId: Long,
        note: String,
        merchant: String,
        occurredAt: Long
    ) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val editingTx = editing?.transaction
    var selectedType by remember(editing) {
        mutableStateOf(editingTx?.type ?: "EXPENSE")
    }
    val availableCategories = remember(categories, selectedType) {
        categories.filter { it.type == selectedType }
    }

    var amount by remember(editing) {
        mutableStateOf(
            editingTx?.let { String.format(Locale.CHINA, "%.2f", it.amountMinor / 100.0) } ?: ""
        )
    }
    var categoryId by remember(editing) { mutableStateOf(editingTx?.categoryId) }
    var accountId by remember(editing) { mutableStateOf(editingTx?.accountId) }
    var note by remember(editing) { mutableStateOf(editingTx?.note ?: "") }
    var merchant by remember(editing) { mutableStateOf(editingTx?.merchant ?: "") }

    LaunchedEffect(availableCategories, selectedType) {
        if (categoryId == null || availableCategories.none { it.id == categoryId }) {
            categoryId = if (selectedType == "EXPENSE") {
                availableCategories.firstOrNull { it.name == "咖啡" }?.id
                    ?: availableCategories.firstOrNull()?.id
            } else {
                availableCategories.firstOrNull { it.name == "工资" }?.id
                    ?: availableCategories.firstOrNull()?.id
            }
        }
    }
    LaunchedEffect(accounts) {
        if (accountId == null) {
            accountId = accounts.maxByOrNull { it.balanceMinor }?.id
                ?: accounts.firstOrNull()?.id
        }
    }

    val today = remember { LocalDate.now() }
    var selectedDate by remember(editing) {
        mutableStateOf(editingTx?.let { localDateOf(it.occurredAt) } ?: today)
    }
    var showDatePicker by remember { mutableStateOf(false) }
    val dateLabel = when (selectedDate) {
        today -> "今天 · ${today.monthValue}月${today.dayOfMonth}日"
        today.minusDays(1) -> "昨天 · ${selectedDate.monthValue}月${selectedDate.dayOfMonth}日"
        today.minusDays(2) -> "前天 · ${selectedDate.monthValue}月${selectedDate.dayOfMonth}日"
        else -> if (selectedDate.year == today.year) {
            "${selectedDate.monthValue}月${selectedDate.dayOfMonth}日 · ${weekdayLabel(selectedDate)}"
        } else {
            "${selectedDate.year}年${selectedDate.monthValue}月${selectedDate.dayOfMonth}日"
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceHigh,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(White10)
            )
        }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 2.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (editing != null) "编辑" else "记一笔",
                    style = AppType.DialogTitle.copy(fontSize = 20.sp, lineHeight = 26.sp),
                    color = Ink
                )
                Spacer(Modifier.weight(1f))
                RoundIconButton(
                    icon = UiIcons.Close,
                    contentDescription = "关闭",
                    onClick = onDismiss
                )
            }

            Spacer(Modifier.height(Spacing.md))
            RecordTypeToggle(
                selectedType = selectedType,
                onSelect = { type ->
                    selectedType = type
                    categoryId = null
                }
            )

            Spacer(Modifier.height(Spacing.md))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.lg))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(Stroke.hairline, Line, RoundedCornerShape(Radius.lg))
                    .padding(horizontal = Spacing.lg, vertical = Spacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (selectedType == "EXPENSE") "支出金额" else "收入金额",
                        style = AppType.Label,
                        color = Muted
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "CNY",
                        style = AppType.Micro.copy(fontFamily = ShouzhangNumeric),
                        color = Muted
                    )
                }
                Spacer(Modifier.height(Spacing.xs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        "¥",
                        style = AppType.AmountLarge,
                        color = Muted,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Spacer(Modifier.size(Spacing.xs))
                    BasicTextField(
                        value = amount,
                        onValueChange = { text ->
                            amount = text.filter { it.isDigit() || it == '.' }.take(8)
                        },
                        textStyle = AppType.RecordAmount.copy(color = Ink),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        cursorBrush = SolidColor(Blue),
                        modifier = Modifier.weight(1f),
                        decorationBox = { innerTextField ->
                            Box {
                                if (amount.isEmpty()) {
                                    Text(
                                        "0.00",
                                        style = AppType.RecordAmount,
                                        color = Faint.copy(alpha = 0.6f)
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(Spacing.md))
            RecordFieldLabel("分类")
            Spacer(Modifier.height(Spacing.sm))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                if (availableCategories.isEmpty()) {
                    Text("分类加载中…", style = AppType.Caption, color = Muted)
                } else {
                    availableCategories.forEach { category ->
                        ChoiceChip(
                            label = category.name,
                            selected = categoryId == category.id
                        ) { categoryId = category.id }
                    }
                }
            }

            Spacer(Modifier.height(Spacing.md))
            RecordFieldLabel(if (selectedType == "EXPENSE") "消费来源" else "收入来源")
            Spacer(Modifier.height(Spacing.sm))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                val sourceOptions = listOf("支付宝", "微信", "美团", "京东", "淘宝", "滴滴", "星巴克", "其他")
                ChoiceChip(
                    label = "不限",
                    selected = merchant.isBlank(),
                    onClick = { merchant = "" }
                )
                sourceOptions.forEach { source ->
                    ChoiceChip(
                        label = source,
                        selected = merchant == source,
                        onClick = {
                            merchant = if (merchant == source) "" else source
                        }
                    )
                }
            }

            Spacer(Modifier.height(Spacing.md))
            RecordFieldLabel(if (selectedType == "EXPENSE") "付款账户" else "入账账户")
            Spacer(Modifier.height(Spacing.sm))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                if (accounts.isEmpty()) {
                    Text("账户加载中…", style = AppType.Caption, color = Muted)
                } else {
                    accounts.forEach { account ->
                        AccountChoiceChip(
                            label = account.name,
                            balanceLabel = formatBalance(account.balanceMinor),
                            dotColor = colorFromHex(account.colorHex),
                            selected = accountId == account.id
                        ) { accountId = account.id }
                    }
                }
            }

            val chosenAccount = accounts.firstOrNull { it.id == accountId }
            val enteredMinor = parseMoneyToMinor(amount)
            if (selectedType == "EXPENSE" && chosenAccount != null &&
                enteredMinor != null && enteredMinor > chosenAccount.balanceMinor
            ) {
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    "这个账户余额不足，保存后会变成负数",
                    style = AppType.Caption,
                    color = Amber,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }

            Spacer(Modifier.height(Spacing.md))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.lg))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(Stroke.hairline, Line, RoundedCornerShape(Radius.lg))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("日期", style = AppType.Label, color = Muted)
                    Spacer(Modifier.weight(1f))
                    if (selectedDate != today) {
                        Icon(
                            imageVector = UiIcons.Calendar,
                            contentDescription = null,
                            tint = Muted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                    }
                    Text(dateLabel, style = AppType.Body, color = Ink)
                }
                HorizontalDivider(color = LineSoft, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("备注", style = AppType.Label, color = Muted)
                    Spacer(Modifier.weight(1f))
                    BasicTextField(
                        value = note,
                        onValueChange = { note = it.take(30) },
                        textStyle = AppType.Body.copy(color = Ink),
                        singleLine = true,
                        cursorBrush = SolidColor(Blue),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                if (note.isEmpty()) {
                                    Text("添加备注（可选）", style = AppType.Body, color = Muted)
                                }
                                innerTextField()
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(Spacing.sm))
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = Spacing.sm, bottom = Spacing.lg)
            ) {
                Button(
                    onClick = {
                        val minor = parseMoneyToMinor(amount)
                        val catId = categoryId
                        val accId = accountId
                        when {
                            minor == null || minor <= 0 -> {
                                Toast.makeText(context, "先输入金额", Toast.LENGTH_SHORT).show()
                            }

                            catId == null -> {
                                Toast.makeText(context, "先选分类", Toast.LENGTH_SHORT).show()
                            }

                            accId == null -> {
                                Toast.makeText(context, "先选账户", Toast.LENGTH_SHORT).show()
                            }

                            else -> {
                                onSave(
                                    selectedType,
                                    minor,
                                    catId,
                                    accId,
                                    note,
                                    merchant.trim(),
                                    occurredAtForSelection(selectedDate, editingTx?.occurredAt)
                                )
                                onDismiss()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(Radius.md),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Ink,
                        contentColor = OnLight
                    )
                ) {
                    Text(
                        if (editing != null) "保存修改" else "保存",
                        style = AppType.BodyStrong
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneOffset.UTC)
                .toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            selectedDate = Instant.ofEpochMilli(it)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("确定", color = Blue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("取消", color = Muted)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun RecordTypeToggle(
    selectedType: String,
    onSelect: (String) -> Unit
) {
    val shape = RoundedCornerShape(Radius.md)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(Sizes.touchTarget)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.05f))
            .border(Stroke.hairline, Line, shape),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        listOf("EXPENSE" to "支出", "INCOME" to "收入").forEach { (value, label) ->
            val selected = selectedType == value
            val background = animateColorAsState(
                targetValue = if (selected) Ink else Color.Transparent,
                animationSpec = tween(140),
                label = "recordTypeBg"
            ).value
            val textColor = animateColorAsState(
                targetValue = if (selected) OnLight else ChipText,
                animationSpec = tween(140),
                label = "recordTypeText"
            ).value
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(Radius.sm))
                    .background(background)
                    .pressable(onClick = { onSelect(value) }, role = Role.Button),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = AppType.BodyStrong,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun RecordFieldLabel(text: String) {
    Text(
        text = text,
        style = AppType.Label,
        color = Muted,
        modifier = Modifier.padding(horizontal = 2.dp)
    )
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Radius.sm)
    val background = animateColorAsState(
        targetValue = if (selected) Ink else Color.White.copy(alpha = 0.05f),
        animationSpec = tween(140),
        label = "choiceBg"
    ).value
    val borderColor = animateColorAsState(
        targetValue = if (selected) Ink else Line,
        animationSpec = tween(140),
        label = "choiceBorder"
    ).value
    val textColor = animateColorAsState(
        targetValue = if (selected) OnLight else ChipText,
        animationSpec = tween(140),
        label = "choiceText"
    ).value
    Box(
        modifier = Modifier
            .heightIn(min = Sizes.touchTarget)
            .clip(shape)
            .background(background)
            .border(
                width = Stroke.hairline,
                color = borderColor,
                shape = shape
            )
            .pressable(onClick = onClick, role = Role.Button)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = if (selected) {
                AppType.Label.copy(fontWeight = FontWeight.SemiBold)
            } else {
                AppType.Label
            },
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun AccountChoiceChip(
    label: String,
    balanceLabel: String,
    dotColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(Radius.sm)
    val background = animateColorAsState(
        targetValue = if (selected) Ink else Color.White.copy(alpha = 0.05f),
        animationSpec = tween(140),
        label = "accountChoiceBg"
    ).value
    val borderColor = animateColorAsState(
        targetValue = if (selected) Ink else Line,
        animationSpec = tween(140),
        label = "accountChoiceBorder"
    ).value
    val textColor = animateColorAsState(
        targetValue = if (selected) OnLight else ChipText,
        animationSpec = tween(140),
        label = "accountChoiceText"
    ).value
    val balanceColor = animateColorAsState(
        targetValue = if (selected) OnLight.copy(alpha = 0.68f) else Muted,
        animationSpec = tween(140),
        label = "accountChoiceBalance"
    ).value
    Row(
        modifier = Modifier
            .heightIn(min = Sizes.touchTarget)
            .clip(shape)
            .background(background)
            .border(
                width = Stroke.hairline,
                color = borderColor,
                shape = shape
            )
            .pressable(onClick = onClick, role = Role.Button)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(Modifier.size(6.dp))
        Text(
            text = label,
            style = if (selected) {
                AppType.Label.copy(fontWeight = FontWeight.SemiBold)
            } else {
                AppType.Label
            },
            color = textColor,
            maxLines = 1
        )
        Spacer(Modifier.size(4.dp))
        Text(
            text = balanceLabel,
            style = AppType.Micro.copy(fontFamily = ShouzhangNumeric),
            color = balanceColor,
            maxLines = 1
        )
    }
}
