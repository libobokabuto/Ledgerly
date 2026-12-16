package com.example.shouzhang.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.ShouzhangNumeric
import com.example.shouzhang.ui.theme.ShouzhangSans
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Sizes
import com.example.shouzhang.ui.theme.Surface
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TransferScreen(
    onBack: () -> Unit,
    onManageAccounts: () -> Unit = {},
    onToast: (String) -> Unit,
    viewModel: TransferViewModel = viewModel()
) {
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val transfers by viewModel.transfers.collectAsStateWithLifecycle()
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var fromId by remember { mutableStateOf<Long?>(null) }
    var toId by remember { mutableStateOf<Long?>(null) }
    val zone = remember { ZoneId.systemDefault() }
    val amountFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val from = accounts.firstOrNull { it.id == fromId } ?: accounts.firstOrNull()
    val to = accounts.firstOrNull { it.id == toId }
        ?: accounts.firstOrNull { it.id != from?.id }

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
                Text("转账", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("账户之间移动余额，不计收支", fontSize = 10.5.sp, color = Faint)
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
            Text("金额", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("¥", fontSize = 22.sp, color = Muted)
                Spacer(Modifier.width(4.dp))
                BasicTextField(
                    value = amount,
                    onValueChange = { text ->
                        amount = text.filter { it.isDigit() || it == '.' }.take(10)
                    },
                    singleLine = true,
                textStyle = TextStyle(
                    fontFamily = ShouzhangNumeric,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    cursorBrush = SolidColor(Ink),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(amountFocusRequester),
                    decorationBox = { inner ->
                        if (amount.isEmpty()) {
                Text(
                    "0.00",
                    fontSize = 34.sp,
                    fontFamily = ShouzhangNumeric,
                    color = Faint.copy(alpha = 0.6f)
                )
                        }
                        inner()
                    }
                )
            }

            Spacer(Modifier.height(14.dp))
            Text("从", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            AccountChipRow(accounts, from?.id) { fromId = it }
            Spacer(Modifier.height(12.dp))
            Text("到", fontSize = 10.5.sp, color = Muted)
            Spacer(Modifier.height(6.dp))
            AccountChipRow(accounts, to?.id) { toId = it }
            Spacer(Modifier.height(12.dp))
            BasicTextField(
                value = note,
                onValueChange = { note = it },
                singleLine = true,
                textStyle = TextStyle(fontFamily = ShouzhangSans, fontSize = 13.sp, color = Ink),
                cursorBrush = SolidColor(Ink),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                decorationBox = { inner ->
                    if (note.isEmpty()) {
                        Text("备注（可选）", fontSize = 12.sp, color = Faint)
                    }
                    inner()
                }
            )

            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFE9E9EC))
                    .pressable(role = Role.Button, onClick = {
                        val minor = parseMoneyToMinor(amount) ?: 0L
                        val source = from
                        val target = to
                        when {
                            source == null || target == null -> Unit
                            source.id == target.id -> onToast("转出和转入不能是同一个账户")
                            minor <= 0 -> Unit
                            else -> {
                                viewModel.add(source.id, target.id, minor, note)
                                amount = ""
                                note = ""
                                onToast("已转账")
                            }
                        }
                    }),
                contentAlignment = Alignment.Center
            ) {
                Text("保存转账", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF151517))
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("最近转账", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Muted)
        Spacer(Modifier.height(8.dp))
        if (transfers.isEmpty()) {
            if (accounts.size < 2) {
                EmptyStateCard(
                    icon = UiIcons.Wallet,
                    title = "还没有转账",
                    caption = "至少需要两个账户才能转账，先去钱包添加或管理账户",
                    actionLabel = "管理账户",
                    onAction = onManageAccounts
                )
            } else {
                EmptyStateCard(
                    icon = UiIcons.ArrowsExchange,
                    title = "还没有转账记录",
                    caption = "填写上方金额并选择「从」「到」账户，保存后会显示在这里；转账不计收支",
                    actionLabel = "开始第一笔转账",
                    onAction = {
                        amountFocusRequester.requestFocus()
                        keyboardController?.show()
                    }
                )
            }
        } else {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Surface)
                    .border(1.dp, Line, RoundedCornerShape(18.dp))
            ) {
                transfers.take(5).forEachIndexed { index, transfer ->
                    val fromAccount = accounts.firstOrNull { it.id == transfer.fromAccountId }
                    val toAccount = accounts.firstOrNull { it.id == transfer.toAccountId }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${fromAccount?.name ?: "账户"} → ${toAccount?.name ?: "账户"}",
                                fontSize = 12.5.sp,
                                color = Ink
                            )
                            Text(
                                Instant.ofEpochMilli(transfer.occurredAt)
                                    .atZone(zone)
                                    .toLocalDate()
                                    .let { "${it.monthValue}月${it.dayOfMonth}日" },
                                fontSize = 10.sp,
                                color = Faint
                            )
                        }
                        Text(
                            formatMoney(transfer.amountMinor),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = ShouzhangNumeric,
                            color = Ink
                        )
                        IconButton(
                            onClick = { viewModel.delete(transfer) },
                        ) {
                            Icon(
                                imageVector = UiIcons.Trash,
                                contentDescription = "删除转账",
                                tint = Faint,
                                modifier = Modifier.width(16.dp)
                            )
                        }
                    }
                    if (index < transfers.take(5).lastIndex) {
                        HorizontalDivider(color = LineSoft, thickness = 1.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountChipRow(
    accounts: List<AccountEntity>,
    selectedId: Long?,
    onSelect: (Long) -> Unit
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        accounts.forEach { account ->
            val selected = account.id == selectedId
            Row(
                Modifier
                    .heightIn(min = Sizes.touchTarget)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        if (selected) Color.White.copy(alpha = 0.13f)
                        else Color.White.copy(alpha = 0.05f)
                    )
                    .pressable(onClick = { onSelect(account.id) })
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .width(6.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(colorFromHex(account.colorHex))
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    account.name,
                    fontSize = 11.sp,
                    color = if (selected) Ink else Muted
                )
            }
        }
    }
}
