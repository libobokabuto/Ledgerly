package com.example.shouzhang.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun categoryIcon(name: String?): ImageVector = when (name) {
    "咖啡" -> UiIcons.Coffee
    "餐饮" -> UiIcons.ToolsKitchen
    "交通" -> UiIcons.Bus
    "购物" -> UiIcons.ShoppingBag
    "居住" -> UiIcons.Home
    "工资" -> UiIcons.CashBanknote
    "奖金" -> UiIcons.Gift
    "退款" -> UiIcons.ReceiptRefund
    "理财" -> UiIcons.TrendingUp
    "其他收入" -> UiIcons.Dots
    else -> UiIcons.Receipt
}

/** Category icon when the category has a meaningful linear icon; null for generic/letter fallback. */
@Composable
fun categoryIconOrNull(name: String?): ImageVector? = when (name) {
    "咖啡" -> UiIcons.Coffee
    "餐饮" -> UiIcons.ToolsKitchen
    "交通" -> UiIcons.Bus
    "购物" -> UiIcons.ShoppingBag
    "居住" -> UiIcons.Home
    "工资" -> UiIcons.CashBanknote
    "奖金" -> UiIcons.Gift
    "退款" -> UiIcons.ReceiptRefund
    "理财" -> UiIcons.TrendingUp
    "其他收入" -> UiIcons.Dots
    else -> null
}

@Composable
fun accountIcon(type: String): ImageVector = when (type) {
    "SAVINGS" -> UiIcons.BuildingBank
    "ALIPAY", "WECHAT" -> UiIcons.Wallet
    "CREDIT" -> UiIcons.CreditCard
    "VIRTUAL" -> UiIcons.CreditCard
    else -> UiIcons.Wallet
}

fun accountTypeLabel(type: String): String = when (type) {
    "SAVINGS" -> "储蓄卡"
    "ALIPAY" -> "余额"
    "WECHAT" -> "零钱"
    "CREDIT" -> "信用卡"
    "VIRTUAL" -> "虚拟卡"
    else -> "账户"
}

fun colorFromHex(hex: String?): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex ?: "#A5A7AE"))
}.getOrElse {
    Color(0xFFA5A7AE)
}
