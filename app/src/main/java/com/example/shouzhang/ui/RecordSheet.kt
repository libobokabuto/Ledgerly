package com.example.shouzhang.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.data.local.CategoryEntity
import com.example.shouzhang.data.local.TransactionWithDetails
import com.example.shouzhang.data.localDateOf
import com.example.shouzhang.data.occurredAtForSelection
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Positive
import com.example.shouzhang.ui.theme.ShouzhangNumeric
import com.example.shouzhang.ui.theme.ShouzhangSans
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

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
        containerColor = Color(0xFF1B1B1E),
        scrimColor = Color.Black.copy(alpha = 0.6f),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF3A3B40))
            )
        }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (editing != null) "编辑" else "记一笔",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
                Spacer(Modifier.weight(1f))
                RoundIconButton(
                    icon = Icons.Outlined.Close,
                    contentDescription = "关闭",
                    onClick = onDismiss
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SheetChip(
                    label = "支出",
                    selected = selectedType == "EXPENSE",
                    onClick = {
                        selectedType = "EXPENSE"
                        categoryId = null
                    }
                )
                SheetChip(
                    label = "收入",
                    selected = selectedType == "INCOME",
                    onClick = {
                        selectedType = "INCOME"
                        categoryId = null
                    }
                )
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    "¥",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = ShouzhangNumeric,
                    color = Muted,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Spacer(Modifier.size(4.dp))
                BasicTextField(
                    value = amount,
                    onValueChange = { text ->
                        amount = text.filter { it.isDigit() || it == '.' }.take(8)
                    },
                    textStyle = TextStyle(
                        fontFamily = ShouzhangNumeric,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                        letterSpacing = (-1f).sp
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    cursorBrush = SolidColor(Blue),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        if (amount.isEmpty()) {
                            Text(
                                "0.00",
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = ShouzhangNumeric,
                                color = Faint.copy(alpha = 0.6f)
                            )
                        }
                        innerTextField()
                    }
                )
                Text("CNY", fontSize = 10.5.sp, fontFamily = ShouzhangNumeric, color = Faint)
            }

            Spacer(Modifier.height(12.dp))
            Text("分类", fontSize = 11.sp, color = Muted)
            Spacer(Modifier.height(7.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (availableCategories.isEmpty()) {
                    Text("分类加载中…", fontSize = 11.sp, color = Faint)
                } else {
                    availableCategories.forEach { category ->
                        SheetChip(
                            label = category.name,
                            selected = categoryId == category.id
                        ) { categoryId = category.id }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                if (selectedType == "EXPENSE") "消费来源" else "收入来源",
                fontSize = 11.sp,
                color = Muted
            )
            Spacer(Modifier.height(7.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val sourceOptions = listOf("支付宝", "微信", "美团", "京东", "淘宝", "滴滴", "星巴克", "其他")
                SheetChip(
                    label = "不限",
                    selected = merchant.isBlank(),
                    onClick = { merchant = "" }
                )
                sourceOptions.forEach { source ->
                    SheetChip(
                        label = source,
                        selected = merchant == source,
                        onClick = {
                            merchant = if (merchant == source) "" else source
                        }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                if (selectedType == "EXPENSE") "付款账户" else "入账账户",
                fontSize = 11.sp,
                color = Muted
            )
            Spacer(Modifier.height(7.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (accounts.isEmpty()) {
                    Text("账户加载中…", fontSize = 11.sp, color = Faint)
                } else {
                    accounts.forEach { account ->
                        AccountChip(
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
                Spacer(Modifier.height(8.dp))
                Text(
                    "这个账户余额不足，保存后会变成负数",
                    fontSize = 10.5.sp,
                    color = Color(0xFFD99A5B)
                )
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = LineSoft, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("日期", fontSize = 11.5.sp, color = Muted)
                Spacer(Modifier.weight(1f))
                if (selectedDate != today) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = Muted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.size(5.dp))
                }
                Text(dateLabel, fontSize = 12.5.sp, color = Ink)
            }
            HorizontalDivider(color = LineSoft, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("备注", fontSize = 11.5.sp, color = Muted)
                Spacer(Modifier.weight(1f))
                BasicTextField(
                    value = note,
                    onValueChange = { note = it.take(30) },
                    textStyle = TextStyle(
                        fontFamily = ShouzhangSans,
                        fontSize = 12.sp,
                        color = Ink
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(Blue),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterEnd) {
                            if (note.isEmpty()) {
                                Text("添加备注（可选）", fontSize = 12.sp, color = Faint)
                            }
                            innerTextField()
                        }
                    }
                )
            }

            Spacer(Modifier.height(16.dp))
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
                    .height(50.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF2F2F4),
                    contentColor = Color(0xFF0B0B0D)
                )
            ) {
                Text(
                    if (editing != null) "保存修改" else "保存",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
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
private fun SheetChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) Color(0xFFF2F2F4) else Color.White.copy(alpha = 0.05f))
            .border(
                width = 1.dp,
                color = if (selected) Color(0xFFF2F2F4) else Color.White.copy(alpha = 0.09f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) Color(0xFF0B0B0D) else Color(0xFFC4C6CD)
        )

    }
}

@Composable
private fun AccountChip(
    label: String,
    balanceLabel: String,
    dotColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) Color(0xFFF2F2F4) else Color.White.copy(alpha = 0.05f))
            .border(
                width = 1.dp,
                color = if (selected) Color(0xFFF2F2F4) else Color.White.copy(alpha = 0.09f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(Modifier.size(5.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) Color(0xFF0B0B0D) else Color(0xFFC4C6CD)
        )
        Spacer(Modifier.size(4.dp))
        Text(
            text = balanceLabel,
            fontSize = 9.5.sp,
            fontFamily = ShouzhangNumeric,
            color = if (selected) Color(0xFF0B0B0D).copy(alpha = 0.55f) else Color(0xFF777A83)
        )
    }
}
