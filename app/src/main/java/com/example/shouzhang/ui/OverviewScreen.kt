package com.example.shouzhang.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.AmberSoft
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Positive
import com.example.shouzhang.ui.theme.Surface
import com.example.shouzhang.ui.theme.SurfaceHigh
import java.time.LocalDate

@Composable
fun OverviewScreen(
    onAdd: () -> Unit,
    onToast: (String) -> Unit
) {
    val today = remember { LocalDate.now() }
    val weekday = when (today.dayOfWeek.value) {
        1 -> "周一"
        2 -> "周二"
        3 -> "周三"
        4 -> "周四"
        5 -> "周五"
        6 -> "周六"
        else -> "周日"
    }
    val dateLabel = "${today.monthValue}月${today.dayOfMonth}日"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 138.dp)
    ) {
        OverviewHeader(
            weekday = weekday,
            dateLabel = dateLabel,
            onAdd = onAdd,
            onToast = onToast
        )

        Spacer(Modifier.height(16.dp))
        SummaryCard(onToast)

        Spacer(Modifier.height(12.dp))
        AlertCard(onToast)

        Spacer(Modifier.height(18.dp))
        SectionHeader(title = "随手记", hint = "点一下，记一笔")
        Spacer(Modifier.height(8.dp))
        QuickActions(onAdd)

        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("待扣账单", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(AmberSoft)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text("明天 1 笔", fontSize = 9.5.sp, color = Amber)
            }
        }
        Spacer(Modifier.height(8.dp))
        BillsCard(onToast)

        Spacer(Modifier.height(18.dp))
        SectionHeader(
            title = "最近记账",
            action = "全部",
            onAction = { onToast("全部流水：下一步接入") }
        )
        Spacer(Modifier.height(8.dp))
        RecentCard(onToast)
    }
}

@Composable
private fun OverviewHeader(
    weekday: String,
    dateLabel: String,
    onAdd: () -> Unit,
    onToast: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("$weekday · 今天", fontSize = 11.5.sp, color = Muted)
            Spacer(Modifier.height(2.dp))
            Text(
                text = dateLabel,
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
                onClick = { onToast("设置：下一步接入") }
            )
            RoundIconButton(
                icon = Icons.Outlined.Add,
                contentDescription = "记一笔",
                onClick = onAdd,
                emphasized = true
            )
        }
    }
}

@Composable
private fun SummaryCard(onToast: (String) -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(SurfaceHigh, Surface)))
            .border(1.dp, Line, shape)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("12月支出", fontSize = 12.sp, color = Muted)
            Spacer(Modifier.weight(1f))
            Text(
                text = "明细",
                fontSize = 12.sp,
                color = Blue,
                modifier = Modifier.clickable { onToast("支出明细：下一步接入") }
            )
        }

        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "¥6,280",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                letterSpacing = (-1f).sp
            )
            Text(
                text = ".52",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "49 笔",
                fontSize = 11.5.sp,
                color = Faint,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("收入", fontSize = 11.5.sp, color = Muted)
            Spacer(Modifier.size(4.dp))
            Text(
                "+¥18,600.00",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Positive
            )
            Spacer(Modifier.size(7.dp))
            Dot(Color.White.copy(alpha = 0.2f))
            Spacer(Modifier.size(7.dp))
            Text("结余", fontSize = 11.5.sp, color = Muted)
            Spacer(Modifier.size(4.dp))
            Text(
                "¥12,319.48",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("预算已用 52%", fontSize = 10.5.sp, color = Muted)
            Text("还剩 ¥5,719.48", fontSize = 10.5.sp, color = Muted)
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(0.52f)
                    .fillMaxHeight()
                    .background(Color(0xFFE8E8EB))
            )
        }
    }
}

@Composable
private fun AlertCard(onToast: (String) -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AmberSoft)
            .border(1.dp, Amber.copy(alpha = 0.2f), shape)
            .clickable { onToast("去钱包：下一步接入") }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Amber.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = Amber,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "2 张卡余额不足",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFEBC08F)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "缺口 ¥1,861.63 · 去钱包看看",
                fontSize = 10.5.sp,
                color = Color(0xFFB88E63)
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = Color(0xFFA87E55),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun QuickActions(onAdd: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        QuickAction(
            label = "咖啡",
            amount = "¥15.90",
            icon = Icons.Outlined.LocalCafe,
            tint = Amber,
            background = AmberSoft,
            modifier = Modifier.weight(1f),
            onClick = onAdd
        )
        QuickAction(
            label = "餐饮",
            amount = "¥27.20",
            icon = Icons.Outlined.Restaurant,
            tint = Color(0xFFE08060),
            background = Color(0x24E08060),
            modifier = Modifier.weight(1f),
            onClick = onAdd
        )
        QuickAction(
            label = "交通",
            amount = "¥6.00",
            icon = Icons.Outlined.DirectionsBus,
            tint = Color(0xFF7FA0E6),
            background = Color(0x247FA0E6),
            modifier = Modifier.weight(1f),
            onClick = onAdd
        )
        QuickAction(
            label = "购物",
            amount = "自定义",
            icon = Icons.Outlined.ShoppingBag,
            tint = Color(0xFFA5A7AE),
            background = Color(0x1AFFFFFF),
            modifier = Modifier.weight(1f),
            onClick = onAdd
        )
    }
}

@Composable
private fun QuickAction(
    label: String,
    amount: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(background),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.5.sp, color = Ink)
        Spacer(Modifier.height(1.dp))
        Text(amount, fontSize = 9.5.sp, color = Faint)
    }
}

@Composable
private fun BillsCard(onToast: (String) -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape)
    ) {
        BillRow(
            name = "Claude Max",
            subtitle = "12月10日 · 明天",
            amount = "¥834.31",
            original = "$124.99",
            icon = Icons.Outlined.AutoAwesome,
            tint = Color(0xFFE08060),
            background = Color(0x24E08060)
        )
        HorizontalDivider(color = LineSoft, thickness = 1.dp)
        BillRow(
            name = "Telegram Premium",
            subtitle = "12月12日 · 周六",
            amount = "¥33.31",
            original = "$4.99",
            icon = Icons.Outlined.Send,
            tint = Color(0xFF69AEE0),
            background = Color(0x2469AEE0)
        )
        HorizontalDivider(color = LineSoft, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToast("18 个周期账单：下一步接入") }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("本月还要扣 ", fontSize = 11.sp, color = Muted)
            Text("¥1,489.44", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFB4B8C0),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun BillRow(
    name: String,
    subtitle: String,
    amount: String,
    original: String,
    icon: ImageVector,
    tint: Color,
    background: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppTile(icon = icon, tint = tint, background = background)
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, fontSize = 10.5.sp, color = Faint)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(amount, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.height(1.dp))
            Text(original, fontSize = 10.sp, color = Faint)
        }
    }
}

@Composable
private fun RecentCard(onToast: (String) -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape)
    ) {
        TransactionRow(
            name = "瑞幸咖啡",
            subtitle = "今天 14:39 · 微信",
            amount = "-¥12.90",
            icon = Icons.Outlined.LocalCafe,
            tint = Color(0xFF7FA0E6),
            background = Color(0x247FA0E6)
        )
        HorizontalDivider(color = LineSoft, thickness = 1.dp)
        TransactionRow(
            name = "麦当劳",
            subtitle = "今天 12:31 · 支付宝",
            amount = "-¥27.20",
            icon = Icons.Outlined.Restaurant,
            tint = Color(0xFFE08060),
            background = Color(0x24E08060)
        )
        HorizontalDivider(color = LineSoft, thickness = 1.dp)
        TransactionRow(
            name = "便利店早餐",
            subtitle = "今天 07:45 · 微信",
            amount = "-¥10.00",
            icon = Icons.Outlined.ShoppingBag,
            tint = Color(0xFFB9BCC4),
            background = Color(0x14FFFFFF),
            onClick = { onToast("流水详情：下一步接入") }
        )
    }
}

@Composable
private fun TransactionRow(
    name: String,
    subtitle: String,
    amount: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppTile(icon = icon, tint = tint, background = background)
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(name, fontSize = 13.sp, color = Ink)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, fontSize = 10.5.sp, color = Faint)
        }
        Text(amount, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Ink)
    }
}
