package com.example.shouzhang.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.ShouzhangNumeric
import com.example.shouzhang.ui.theme.ShouzhangSans
import com.example.shouzhang.ui.theme.brandAccent
import com.example.shouzhang.ui.theme.categoryAccent

@Composable
fun rememberPackageIcon(packageName: String?): ImageBitmap? {
    val context = LocalContext.current
    return remember(packageName) {
        packageName?.let { pkg ->
            runCatching {
                context.packageManager
                    .getApplicationIcon(pkg)
                    .toBitmap(width = 96, height = 96)
                    .asImageBitmap()
            }.getOrNull()
        }
    }
}

fun merchantPackage(note: String): String? {
    val text = note.trim()
    return when {
        text.contains("瑞幸") -> "com.lucky.luckyclient"
        text.contains("麦当劳") -> "com.mcdonalds.gma.cn"
        text.contains("星巴克") -> "com.starbucks.cn"
        text.contains("京东") -> "com.jingdong.app.mall"
        text.contains("美团") -> "com.sankuai.meituan"
        text.contains("淘宝") -> "com.taobao.taobao"
        text.contains("支付宝") -> "com.eg.android.AlipayGphone"
        text.contains("微信") -> "com.tencent.mm"
        else -> null
    }
}

fun accountPackage(name: String, type: String): String? = when {
    name.contains("支付宝") || name.contains("花呗") -> "com.eg.android.AlipayGphone"
    name.contains("微信") -> "com.tencent.mm"
    name.contains("招商") -> "cmb.pb"
    name.contains("工商") || name.contains("工行") -> "com.icbc"
    type == "ALIPAY" -> "com.eg.android.AlipayGphone"
    type == "WECHAT" -> "com.tencent.mm"
    else -> null
}

fun subscriptionPackage(name: String): String? = when {
    name.contains("Telegram", ignoreCase = true) -> "org.telegram.messenger"
    name.contains("NetEase", ignoreCase = true) || name.contains("网易云") -> "com.netease.cloudmusic"
    name.contains("Spotify", ignoreCase = true) -> "com.spotify.music"
    name.contains("YouTube", ignoreCase = true) -> "com.google.android.youtube"
    else -> null
}

/**
 * Merchant icon with the existing priority:
 * 1. installed app icon (package lookup)
 * 2. known category icon on a low-saturation category tint
 * 3. brand-coloured initial fallback
 */
@Composable
fun MerchantIcon(
    name: String,
    categoryName: String? = null,
    colorHex: String? = null,
    merchant: String? = null,
    packageName: String? = null,
    size: Dp = 40.dp,
    preferBrandLetter: Boolean = false
) {
    val resolvedPackage = remember(name, merchant, packageName) {
        packageName ?: merchantPackage(name) ?: merchant?.let { merchantPackage(it) }
    }
    val appIcon = rememberPackageIcon(resolvedPackage)
    if (appIcon != null) {
        Image(
            bitmap = appIcon,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(12.dp))
        )
        return
    }

    val categoryVector = if (preferBrandLetter) null else categoryIconOrNull(categoryName)
    if (categoryVector != null) {
        val accent = categoryAccent(colorHex, categoryName)
        AppTile(
            icon = categoryVector,
            tint = accent,
            background = accent.copy(alpha = 0.20f),
            size = size
        )
        return
    }

    val source = merchant?.takeIf { it.isNotBlank() }
        ?: name.takeIf { it.isNotBlank() }
        ?: categoryName
        ?: "账"
    val raw = source.trim().firstOrNull() ?: '账'
    val letter = if (raw.code < 128) raw.uppercaseChar().toString() else raw.toString()
    val accent = brandAccent(source, colorHex)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            style = if (raw.code < 128) {
                AppType.AmountMedium.copy(
                    fontSize = (size.value * 0.40f).sp,
                    lineHeight = (size.value * 0.46f).sp,
                    fontFamily = ShouzhangNumeric
                )
            } else {
                AppType.CardTitle.copy(
                    fontSize = (size.value * 0.38f).sp,
                    lineHeight = (size.value * 0.44f).sp,
                    fontFamily = ShouzhangSans,
                    fontWeight = FontWeight.SemiBold
                )
            },
            color = accent
        )
    }
}

@Composable
fun TransactionIcon(
    note: String,
    categoryName: String?,
    colorHex: String?,
    size: Dp = 40.dp,
    merchant: String? = null
) {
    MerchantIcon(
        name = note,
        categoryName = categoryName,
        colorHex = colorHex,
        merchant = merchant,
        size = size
    )
}

@Composable
fun AccountAppIcon(account: AccountEntity, size: Dp = 36.dp) {
    val appIcon = rememberPackageIcon(accountPackage(account.name, account.type))
    if (appIcon != null) {
        Image(
            bitmap = appIcon,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(11.dp))
        )
        return
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(11.dp))
            .background(colorFromHex(account.colorHex)),
        contentAlignment = Alignment.Center
    ) {
        when {
            account.name.contains("花呗") -> Text(
                "花",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = ShouzhangSans,
                color = Color.White
            )
            account.type == "ALIPAY" -> Text(
                "支",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = ShouzhangSans,
                color = Color.White
            )
            account.type == "WECHAT" -> Text(
                "微",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = ShouzhangSans,
                color = Color.White
            )
            else -> Icon(
                imageVector = accountIcon(account.type),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.53f)
            )
        }
    }
}
