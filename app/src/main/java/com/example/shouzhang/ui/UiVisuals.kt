package com.example.shouzhang.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

fun categoryIcon(name: String?): ImageVector = when (name) {
    "咖啡" -> Icons.Outlined.LocalCafe
    "餐饮" -> Icons.Outlined.Restaurant
    "交通" -> Icons.Outlined.DirectionsBus
    "购物" -> Icons.Outlined.ShoppingBag
    "居住" -> Icons.Outlined.Home
    "工资", "奖金" -> Icons.Outlined.Payments
    "退款" -> Icons.Outlined.Replay
    "理财" -> Icons.Outlined.TrendingUp
    "其他收入" -> Icons.Outlined.MoreHoriz
    else -> Icons.AutoMirrored.Outlined.ReceiptLong
}

/** Category icon when the category has a meaningful linear icon; null for generic/letter fallback. */
fun categoryIconOrNull(name: String?): ImageVector? = when (name) {
    "咖啡" -> Icons.Outlined.LocalCafe
    "餐饮" -> Icons.Outlined.Restaurant
    "交通" -> Icons.Outlined.DirectionsBus
    "购物" -> Icons.Outlined.ShoppingBag
    "居住" -> Icons.Outlined.Home
    "工资", "奖金" -> Icons.Outlined.Payments
    "退款" -> Icons.Outlined.Replay
    "理财" -> Icons.Outlined.TrendingUp
    "其他收入" -> Icons.Outlined.MoreHoriz
    else -> null
}

fun accountIcon(type: String): ImageVector = when (type) {
    "SAVINGS" -> Icons.Outlined.AccountBalance
    "ALIPAY", "WECHAT" -> Icons.Outlined.AccountBalanceWallet
    "CREDIT" -> Icons.Outlined.CreditCard
    "VIRTUAL" -> Icons.Outlined.CreditCard
    else -> Icons.Outlined.Wallet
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
