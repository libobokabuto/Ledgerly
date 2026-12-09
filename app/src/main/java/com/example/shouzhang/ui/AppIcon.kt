package com.example.shouzhang.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap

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

@Composable
fun TransactionIcon(
    note: String,
    categoryName: String?,
    colorHex: String?,
    size: Dp = 36.dp
) {
    val packageName = remember(note) { merchantPackage(note) }
    val appIcon = rememberPackageIcon(packageName)
    if (appIcon != null) {
        Image(
            bitmap = appIcon,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(11.dp))
        )
    } else {
        val tint = colorFromHex(colorHex)
        AppTile(
            icon = categoryIcon(categoryName),
            tint = tint,
            background = tint.copy(alpha = 0.14f),
            size = size
        )
    }
}
fun subscriptionPackage(name: String): String? = when {
    name.contains("Telegram", ignoreCase = true) -> "org.telegram.messenger"
    name.contains("NetEase", ignoreCase = true) || name.contains("网易云") -> "com.netease.cloudmusic"
    name.contains("Spotify", ignoreCase = true) -> "com.spotify.music"
    name.contains("YouTube", ignoreCase = true) -> "com.google.android.youtube"
    else -> null
}