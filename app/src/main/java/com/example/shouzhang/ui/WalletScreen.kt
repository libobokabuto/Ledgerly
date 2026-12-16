package com.example.shouzhang.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Radius
import com.example.shouzhang.ui.theme.Red
import com.example.shouzhang.ui.theme.Spacing
import com.example.shouzhang.ui.theme.Stroke
import com.example.shouzhang.ui.theme.Surface
import com.example.shouzhang.ui.theme.SurfaceHigh

@Composable
fun WalletScreen(
    onAdd: () -> Unit,
    onToast: (String) -> Unit,
    onSettings: () -> Unit,
    onManageAccounts: () -> Unit,
    onAccountClick: (Long) -> Unit,
    viewModel: WalletViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = Spacing.sm, bottom = 138.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("按人民币折算", style = AppType.Caption, color = Muted)
                Spacer(Modifier.height(2.dp))
                Text("钱包", style = AppType.ScreenTitleLarge, color = Ink)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                RoundIconButton(
                    icon = UiIcons.Adjustments,
                    contentDescription = "设置",
                    onClick = onSettings
                )
                RoundIconButton(
                    icon = UiIcons.Plus,
                    contentDescription = "记一笔",
                    onClick = onAdd,
                    emphasized = true
                )
            }
        }

        Spacer(Modifier.height(Spacing.lg))
        NetCard(state)

        Spacer(Modifier.height(Spacing.xl))
        SectionHeader(
            title = "资产",
            action = "管理",
            onAction = onManageAccounts
        )
        Spacer(Modifier.height(Spacing.sm))
        AccountCardStack(
            accounts = state.assets,
            isDebt = false,
            onAccountClick = onAccountClick,
            onManageAccounts = onManageAccounts
        )

        Spacer(Modifier.height(Spacing.xl))
        SectionHeader(
            title = "信用与欠款",
            hint = "共 ${formatMoney(state.debtTotalMinor)}"
        )
        Spacer(Modifier.height(Spacing.sm))
        AccountCardStack(
            accounts = state.debts,
            isDebt = true,
            onAccountClick = onAccountClick,
            onManageAccounts = onManageAccounts
        )

        Spacer(Modifier.height(Spacing.lg))
        Text(
            "余额会随着记账自动变化；信用卡和欠款显示为负数，不计入资产。",
            style = AppType.Caption,
            color = Muted,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}

@Composable
private fun NetCard(state: WalletUiState) {
    val shape = RoundedCornerShape(Radius.lg)
    val net = state.netAssetsMinor

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(SurfaceHigh, Surface)))
            .border(Stroke.hairline, Line, shape)
            .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("净资产", style = AppType.Label, color = Muted)
            Spacer(Modifier.weight(1f))
            Text("${state.accounts.size} 个账户", style = AppType.Caption, color = Muted)
        }
        Spacer(Modifier.height(Spacing.xs))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                (if (net < 0) "-" else "") + "¥${formatWhole(net)}",
                style = AppType.AmountHero,
                color = Ink
            )
            Text(
                ".${formatCents(net)}",
                style = AppType.AmountHeroFraction,
                color = Ink,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        if (state.negativeCount > 0) {
            Spacer(Modifier.height(Spacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${state.negativeCount} 个账户有欠款",
                    style = AppType.Caption,
                    color = Muted
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "共 ${formatMoney(state.debtTotalMinor)}",
                    style = AppType.AmountTiny,
                    color = Red
                )
            }
        }
    }
}

@Composable
private fun AccountCardStack(
    accounts: List<AccountEntity>,
    isDebt: Boolean,
    onAccountClick: (Long) -> Unit,
    onManageAccounts: () -> Unit
) {
    if (accounts.isEmpty()) {
        EmptyStateCard(
            icon = if (isDebt) UiIcons.CreditCard else UiIcons.BuildingBank,
            title = if (isDebt) "没有欠款" else "还没有资产账户",
            caption = if (isDebt) {
                "信用卡、花呗等欠款账户会显示在这里"
            } else {
                "添加现金、银行卡或支付宝账户，余额会随记账自动更新"
            },
            actionLabel = if (isDebt) null else "管理账户",
            onAction = if (isDebt) null else onManageAccounts
        )
        return
    }

    // Negative spacing slightly overlaps each card with the next one, like a stack
    // of bank cards. Each card keeps its whole top area (at least 100dp) tappable.
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(-WalletCardOverlap)
    ) {
        accounts.forEach { account ->
            WalletAccountCard(
                account = account,
                onClick = { onAccountClick(account.id) }
            )
        }
    }
}
