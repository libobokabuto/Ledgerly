package com.example.shouzhang.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.local.SubscriptionEntity
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.data.local.CategoryEntity
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Red
import com.example.shouzhang.ui.theme.Surface
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    viewModel: SubscriptionViewModel = viewModel()
) {
    val subscriptions by viewModel.subscriptions.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<SubscriptionEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<SubscriptionEntity?>(null) }

    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 28.dp)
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
            Column(Modifier.weight(1f)) {
                Text("周期账单", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("订阅、房租、话费等固定扣款", fontSize = 10.5.sp, color = Faint)
            }
            RoundIconButton(
                icon = Icons.Outlined.Add,
                contentDescription = "新增周期账单",
                onClick = { showAdd = true },
                emphasized = true
            )
        }

        Spacer(Modifier.height(16.dp))
        if (subscriptions.isEmpty()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Surface)
                    .border(1.dp, Line, RoundedCornerShape(18.dp))
                    .padding(vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("还没有周期账单", fontSize = 13.sp, color = Ink)
                Spacer(Modifier.height(4.dp))
                Text("点右上角 + 添加", fontSize = 10.5.sp, color = Faint)
            }
        } else {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Surface)
                    .border(1.dp, Line, RoundedCornerShape(18.dp))
            ) {
                subscriptions.forEachIndexed { index, item ->
                    SubscriptionRow(
                        item = item,
                        accountName = accounts.firstOrNull { it.id == item.accountId }?.name,
                        categoryName = categories.firstOrNull { it.id == item.categoryId }?.name,
                        onClick = {
                            editing = item
                            showAdd = true
                        },
                        onDelete = { deleteTarget = item }
                    )
                    if (index < subscriptions.lastIndex) {
                        HorizontalDivider(color = LineSoft, thickness = 1.dp)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "新增后，待扣账单会按到期日显示在概览里。到期提醒在设置里开启通知权限后生效。",
            fontSize = 10.5.sp,
            color = Faint,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }

    if (showAdd) {
        AddSubscriptionSheet(
            editing = editing,
            accounts = accounts,
            categories = categories,
            onDismiss = {
                showAdd = false
                editing = null
            },
            onSave = { name, amountMinor, cycle, dueEpochDay, accountId, categoryId ->
                val current = editing
                if (current == null) {
                    viewModel.add(
                        name,
                        amountMinor,
                        cycle,
                        dueEpochDay,
                        accountId,
                        categoryId
                    )
                    onToast("已添加周期账单")
                } else {
                    viewModel.update(
                        current.copy(
                            name = name,
                            amountMinor = amountMinor,
                            cycle = cycle,
                            nextDueEpochDay = dueEpochDay,
                            accountId = accountId,
                            categoryId = categoryId
                        )
                    )
                    onToast("已保存周期账单")
                }
                showAdd = false
                editing = null
            }
        )
    }

    deleteTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("删除「${item.name}」？", color = Ink) },
            text = { Text("删除后不再出现在待扣账单里。", color = Muted) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.delete(item)
                        deleteTarget = null
                        onToast("已删除")
                    }
                ) {
                    Text("删除", color = Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("取消", color = Muted)
                }
            },
            containerColor = Color(0xFF202023)
        )
    }
}

@Composable
private fun SubscriptionRow(
    item: SubscriptionEntity,
    accountName: String?,
    categoryName: String?,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val icon = when {
        item.name.contains("Claude", ignoreCase = true) -> Icons.Outlined.AutoAwesome
        item.name.contains("Telegram", ignoreCase = true) -> Icons.Outlined.Send
        else -> Icons.AutoMirrored.Outlined.ReceiptLong
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 6.dp, top = 11.dp, bottom = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val appIcon = rememberPackageIcon(subscriptionPackage(item.name))
        if (appIcon != null) {
            Image(
                bitmap = appIcon,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
            )
        } else {
            AppTile(icon = icon, tint = Amber, background = Amber.copy(alpha = 0.14f))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(item.name, fontSize = 13.sp, color = Ink)
            Spacer(Modifier.height(2.dp))
            Text(
                "${cycleLabel(item.cycle)} · ${accountName ?: "默认账户"} · " +
                    "${categoryName ?: "其他"} · ${dueLabel(item.nextDueEpochDay)}",
                fontSize = 10.5.sp,
                color = Faint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            formatMoney(item.amountMinor),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Ink
        )
        IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = "删除",
                tint = Faint,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSubscriptionSheet(
    editing: SubscriptionEntity? = null,
    accounts: List<AccountEntity>,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        amountMinor: Long,
        cycle: String,
        dueEpochDay: Long,
        accountId: Long,
        categoryId: Long
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var amount by remember(editing) {
        mutableStateOf(
            editing?.let { String.format(Locale.CHINA, "%.2f", it.amountMinor / 100.0) } ?: ""
        )
    }
    var cycle by remember(editing) { mutableStateOf(editing?.cycle ?: "MONTHLY") }
    var dueDate by remember(editing) {
        mutableStateOf(
            editing?.let { LocalDate.ofEpochDay(it.nextDueEpochDay) }
                ?: LocalDate.now().plusDays(1)
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    val expenseCategories = remember(categories) {
        categories.filter { it.type == "EXPENSE" }
    }
    var accountId by remember(editing) {
        mutableStateOf(editing?.accountId?.takeIf { id -> accounts.any { it.id == id } })
    }
    var categoryId by remember(editing) {
        mutableStateOf(
            editing?.categoryId?.takeIf { id -> expenseCategories.any { it.id == id } }
        )
    }

    LaunchedEffect(accounts, editing) {
        if (accountId == null || accounts.none { it.id == accountId }) {
            accountId = accounts.maxByOrNull { it.balanceMinor }?.id
                ?: accounts.firstOrNull()?.id
        }
    }
    LaunchedEffect(expenseCategories, editing) {
        if (categoryId == null || expenseCategories.none { it.id == categoryId }) {
            categoryId = expenseCategories.firstOrNull { it.name == "其他" }?.id
                ?: expenseCategories.firstOrNull()?.id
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
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Text(
                if (editing == null) "新增周期账单" else "编辑周期账单",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            Spacer(Modifier.height(14.dp))

            Text("名称", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            BasicTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                textStyle = TextStyle(fontSize = 15.sp, color = Ink),
                cursorBrush = SolidColor(Ink),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                decorationBox = { inner ->
                    if (name.isEmpty()) {
                        Text("例如：房租、网易云音乐", fontSize = 13.sp, color = Faint)
                    }
                    inner()
                }
            )

            Spacer(Modifier.height(12.dp))
            Text("金额", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("¥", fontSize = 15.sp, color = Muted)
                Spacer(Modifier.width(6.dp))
                BasicTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = TextStyle(fontSize = 15.sp, color = Ink),
                    cursorBrush = SolidColor(Ink),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (amount.isEmpty()) {
                            Text("0.00", fontSize = 13.sp, color = Faint)
                        }
                        inner()
                    }
                )
            }

            Spacer(Modifier.height(12.dp))
            Text("周期", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CycleChip("每月", "MONTHLY", cycle) { cycle = it }
                CycleChip("每年", "YEARLY", cycle) { cycle = it }
                CycleChip("每周", "WEEKLY", cycle) { cycle = it }
            }

            Spacer(Modifier.height(12.dp))
            Text("扣款账户", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (accounts.isEmpty()) {
                    Text("账户加载中…", fontSize = 11.sp, color = Faint)
                } else {
                    accounts.forEach { account ->
                        PickerChip(
                            label = account.name,
                            selected = accountId == account.id,
                            onClick = { accountId = account.id }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("分类", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (expenseCategories.isEmpty()) {
                    Text("分类加载中…", fontSize = 11.sp, color = Faint)
                } else {
                    expenseCategories.forEach { category ->
                        PickerChip(
                            label = category.name,
                            selected = categoryId == category.id,
                            onClick = { categoryId = category.id }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("下次扣款", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .clickable { showDatePicker = true }
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "${dueDate.year}年${dueDate.monthValue}月${dueDate.dayOfMonth}日 " +
                        weekdayLabel(dueDate),
                    fontSize = 13.sp,
                    color = Ink
                )
            }

            Spacer(Modifier.height(18.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFE9E9EC))
                    .clickable {
                        val amountMinor = parseMoneyToMinor(amount) ?: 0L
                        val selectedAccountId = accountId
                        val selectedCategoryId = categoryId
                        when {
                            name.isBlank() -> Unit
                            amountMinor <= 0 -> Unit
                            selectedAccountId == null -> Unit
                            selectedCategoryId == null -> Unit
                            else -> onSave(
                                name,
                                amountMinor,
                                cycle,
                                dueDate.toEpochDay(),
                                selectedAccountId,
                                selectedCategoryId
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("保存", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF151517))
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dueDate.atStartOfDay(ZoneOffset.UTC)
                .toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            dueDate = Instant.ofEpochMilli(it)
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
private fun PickerChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) Color.White.copy(alpha = 0.14f)
                else Color.White.copy(alpha = 0.05f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            fontSize = 11.5.sp,
            color = if (selected) Ink else Muted,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun CycleChip(
    label: String,
    value: String,
    selected: String,
    onSelect: (String) -> Unit
) {
    val isSelected = selected == value
    Box(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f))
            .clickable { onSelect(value) }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            fontSize = 11.5.sp,
            color = if (isSelected) Ink else Muted,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

private fun cycleLabel(cycle: String): String = when (cycle) {
    "YEARLY" -> "每年"
    "WEEKLY" -> "每周"
    else -> "每月"
}
