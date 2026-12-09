package com.example.shouzhang.ui

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Red
import com.example.shouzhang.ui.theme.Surface
import com.example.shouzhang.ui.theme.White10
import kotlin.math.abs

@Composable
fun WalletScreen(
    onAdd: () -> Unit,
    onToast: (String) -> Unit,
    onSettings: () -> Unit,
    viewModel: WalletViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 138.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("按人民币折算", fontSize = 11.5.sp, color = Muted)
                Spacer(Modifier.height(2.dp))
                Text(
                    "钱包",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    letterSpacing = (-0.6f).sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RoundIconButton(
                    icon = Icons.Outlined.Tune,
                    contentDescription = "设置",
                    onClick = onSettings
                )
                RoundIconButton(
                    icon = Icons.Outlined.Add,
                    contentDescription = "记一笔",
                    onClick = onAdd,
                    emphasized = true
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        NetCard(state)

        Spacer(Modifier.height(18.dp))
        SectionHeader(
            title = "资产",
            action = "管理",
            onAction = { onToast("账户管理：下一步接入") }
        )
        Spacer(Modifier.height(8.dp))
        AccountList(state.assets, isDebt = false, onToast = onToast)

        Spacer(Modifier.height(18.dp))
        SectionHeader(
            title = "信用与欠款",
            hint = "共 ${formatMoney(state.debtTotalMinor)}"
        )
        Spacer(Modifier.height(8.dp))
        AccountList(state.debts, isDebt = true, onToast = onToast)

        Spacer(Modifier.height(14.dp))
        Text(
            "余额会随着记账自动变化；信用卡和欠款显示为负数，不计入资产。",
            fontSize = 10.5.sp,
            color = Faint,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}

@Composable
private fun NetCard(state: WalletUiState) {
    val shape = RoundedCornerShape(18.dp)
    val net = state.netAssetsMinor

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("净资产", fontSize = 12.sp, color = Muted)
            Spacer(Modifier.weight(1f))
            Text("构成", fontSize = 12.sp, color = com.example.shouzhang.ui.theme.Blue)
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                (if (net < 0) "-" else "") + "¥${formatWhole(net)}",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                letterSpacing = (-1f).sp
            )
            Text(
                ".${formatCents(net)}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            buildString {
                append("${state.accounts.size} 个账户")
                if (state.negativeCount > 0) {
                    append(" · ${state.negativeCount} 个账户有欠款 · ")
                    append(formatMoney(state.debtTotalMinor))
                }
            },
            fontSize = 10.5.sp,
            color = if (state.negativeCount > 0) Muted else Faint
        )
    }
}

@Composable
private fun AccountList(
    accounts: List<AccountEntity>,
    isDebt: Boolean,
    onToast: (String) -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    if (accounts.isEmpty()) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Surface)
                .border(1.dp, Line, shape)
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (isDebt) "没有欠款" else "还没有账户",
                fontSize = 12.sp,
                color = Faint
            )
        }
        return
    }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape)
    ) {
        accounts.forEachIndexed { index, account ->
            AccountRow(account, isDebt) { onToast("账户详情：下一步接入") }
            if (index < accounts.lastIndex) {
                HorizontalDivider(color = LineSoft, thickness = 1.dp)
            }
        }
    }
}

@Composable
private fun AccountRow(
    account: AccountEntity,
    isDebt: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccountTile(account)
        Spacer(Modifier.size(10.dp))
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
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDebt || account.balanceMinor < 0) Red else Ink
        )
    }
}
@Composable
private fun AccountTile(account: AccountEntity) {
    val appIcon = rememberPackageIcon(accountPackage(account.name, account.type))
    if (appIcon != null) {
        Image(
            bitmap = appIcon,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
        )
        return
    }
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(colorFromHex(account.colorHex)),
        contentAlignment = Alignment.Center
    ) {
        when {
            account.name.contains("花呗") -> Text("花", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            account.type == "ALIPAY" -> Text("支", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            account.type == "WECHAT" -> Text("微", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            else -> Icon(
                imageVector = accountIcon(account.type),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}