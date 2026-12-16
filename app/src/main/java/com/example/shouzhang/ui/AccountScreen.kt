package com.example.shouzhang.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.ShouzhangSans
import com.example.shouzhang.ui.theme.ShouzhangNumeric
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Red
import com.example.shouzhang.ui.theme.Sizes
import com.example.shouzhang.ui.theme.Surface
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    viewModel: AccountViewModel = viewModel()
) {
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<AccountEntity?>(null) }
    var showSheet by remember { mutableStateOf(false) }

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
                icon = UiIcons.ArrowLeft,
                contentDescription = "返回",
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("账户管理", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("改余额、名称、类型和颜色", fontSize = 10.5.sp, color = Faint)
            }
            RoundIconButton(
                icon = UiIcons.Plus,
                contentDescription = "新增账户",
                onClick = {
                    editing = null
                    showSheet = true
                },
                emphasized = true
            )
        }

        Spacer(Modifier.height(16.dp))
        if (accounts.isEmpty()) {
            EmptyStateCard(
                icon = UiIcons.BuildingBank,
                title = "还没有账户",
                caption = "先添加现金、银行卡或支付宝账户，再开始记账",
                actionLabel = "添加账户",
                onAction = {
                    editing = null
                    showSheet = true
                }
            )
        } else {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Surface)
                    .border(1.dp, Line, RoundedCornerShape(18.dp))
            ) {
                accounts.forEachIndexed { index, account ->
                    AccountManageRow(account) {
                        editing = account
                        showSheet = true
                    }
                    if (index < accounts.lastIndex) {
                        HorizontalDivider(color = LineSoft, thickness = 1.dp)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "改余额只修改账户当前余额，不会生成收支流水；信用卡欠款填负数。",
            fontSize = 10.5.sp,
            color = Faint,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }

    if (showSheet) {
        AccountEditSheet(
            account = editing,
            canArchive = editing != null && accounts.size > 1,
            onDismiss = { showSheet = false },
            onSave = { name, type, balanceMinor, colorHex, archive ->
                val current = editing
                if (current == null) {
                    viewModel.add(name, type, balanceMinor, colorHex)
                    onToast("已新增账户")
                } else {
                    if (archive) {
                        viewModel.archive(current)
                        onToast("已归档账户")
                    } else {
                        viewModel.update(
                            current.copy(
                                name = name,
                                type = type,
                                balanceMinor = balanceMinor,
                                colorHex = colorHex
                            )
                        )
                        onToast("已保存账户")
                    }
                }
                showSheet = false
            }
        )
    }
}

@Composable
private fun AccountManageRow(account: AccountEntity, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccountAppIcon(account)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(account.name, fontSize = 13.sp, color = Ink)
            Spacer(Modifier.height(2.dp))
            Text(
                "${accountTypeLabel(account.type)} · ${account.currency}",
                fontSize = 10.5.sp,
                color = Faint
            )
        }
        Text(
            formatBalance(account.balanceMinor),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = ShouzhangNumeric,
            color = if (account.balanceMinor < 0) Red else Ink
        )
        Spacer(Modifier.width(4.dp))
        androidx.compose.material3.Icon(
            imageVector = UiIcons.ChevronRight,
            contentDescription = null,
            tint = Faint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountEditSheet(
    account: AccountEntity?,
    canArchive: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, type: String, balanceMinor: Long, colorHex: String, archive: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(account) { mutableStateOf(account?.name ?: "") }
    var balance by remember(account) {
        mutableStateOf(
            account?.let { String.format(Locale.CHINA, "%.2f", it.balanceMinor / 100.0) } ?: ""
        )
    }
    var type by remember(account) { mutableStateOf(account?.type ?: "SAVINGS") }
    var colorHex by remember(account) { mutableStateOf(account?.colorHex ?: "#5B8DEF") }
    var confirmArchive by remember { mutableStateOf(false) }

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
                if (account == null) "新增账户" else "编辑账户",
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
        textStyle = TextStyle(fontFamily = ShouzhangSans, fontSize = 15.sp, color = Ink),
                cursorBrush = SolidColor(Ink),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                decorationBox = { inner ->
                    if (name.isEmpty()) {
                        Text("例如：招商银行、现金", fontSize = 13.sp, color = Faint)
                    }
                    inner()
                }
            )

            Spacer(Modifier.height(12.dp))
            Text("当前余额", fontSize = 10.5.sp, color = Muted)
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
                    value = balance,
                    onValueChange = { text ->
                        balance = text.filter { it.isDigit() || it == '.' || it == '-' }.take(12)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = TextStyle(fontFamily = ShouzhangSans, fontSize = 15.sp, color = Ink),
                    cursorBrush = SolidColor(Ink),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (balance.isEmpty()) {
                            Text("0.00", fontSize = 13.sp, color = Faint)
                        }
                        inner()
                    }
                )
            }

            Spacer(Modifier.height(12.dp))
            Text("类型", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "SAVINGS" to "储蓄卡",
                    "ALIPAY" to "支付宝",
                    "WECHAT" to "微信",
                    "CREDIT" to "信用卡",
                    "VIRTUAL" to "虚拟卡"
                ).forEach { (value, label) ->
                    TypeChip(label, type == value) { type = value }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("颜色", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    "#5B8DEF",
                    "#E08060",
                    "#D99A5B",
                    "#8C8F98",
                    "#2E7CF6",
                    "#2FB56B",
                    "#A5A7AE"
                ).forEach { color ->
                    Box(
                        Modifier
                            .size(Sizes.touchTarget)
                            .clip(CircleShape)
                            .clickable { colorHex = color },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(colorFromHex(color))
                                .then(
                                    if (color == colorHex) {
                                        Modifier.border(2.dp, Color.White, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFE9E9EC))
                    .clickable {
                        val minor = parseMoneyToMinor(balance) ?: 0L
                        if (name.isNotBlank()) {
                            onSave(name, type, minor, colorHex, false)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (account == null) "添加" else "保存",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF151517)
                )
            }

            if (account != null && canArchive) {
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .clickable { confirmArchive = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text("归档这个账户", fontSize = 12.sp, color = Red)
                }
            }
        }
    }

    if (confirmArchive && account != null) {
        AlertDialog(
            onDismissRequest = { confirmArchive = false },
            title = { Text("归档「${account.name}」？", color = Ink) },
            text = { Text("归档后账户会从钱包隐藏，历史流水仍保留。", color = Muted) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmArchive = false
                        onSave(account.name, account.type, account.balanceMinor, account.colorHex, true)
                    }
                ) {
                    Text("归档", color = Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmArchive = false }) {
                    Text("取消", color = Muted)
                }
            },
            containerColor = Color(0xFF202023)
        )
    }
}

@Composable
private fun TypeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val background = animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f),
        animationSpec = tween(140),
        label = "accountTypeBg"
    ).value
    val textColor = animateColorAsState(
        targetValue = if (selected) Ink else Muted,
        animationSpec = tween(140),
        label = "accountTypeText"
    ).value
    Box(
        Modifier
            .heightIn(min = Sizes.touchTarget)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .pressable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            fontSize = 11.sp,
            color = textColor,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
