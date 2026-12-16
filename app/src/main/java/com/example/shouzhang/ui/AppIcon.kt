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
import androidx.compose.ui.res.painterResource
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
        text.contains("肯德基") || text.uppercase().contains("KFC") -> "com.kfc.cny"
        text.contains("滴滴") -> "com.sdu.didi.psnger"
        text.contains("京东") -> "com.jingdong.app.mall"
        text.contains("美团") -> "com.sankuai.meituan"
        text.contains("淘宝") -> "com.taobao.taobao"
        text.contains("支付宝") -> "com.eg.android.AlipayGphone"
        text.contains("微信") -> "com.tencent.mm"
        text.contains("海底捞") -> "com.haidilao.app"
        text.contains("爱奇艺") -> "com.qiyi.video"
        text.contains("腾讯视频") -> "com.tencent.qqlive"
        text.contains("哔哩哔哩") || text.contains("B站", ignoreCase = true) -> "tv.danmaku.bili"
        text.contains("抖音") -> "com.ss.android.ugc.aweme"
        text.contains("小红书") -> "com.xingin.xhs"
        text.contains("微博") -> "com.sina.weibo"
        text.contains("拼多多") -> "com.xunmeng.pinduoduo"
        text.contains("喜茶") -> "com.heytea.app"
        text.contains("蜜雪") -> "com.mxbc.app"
        else -> null
    }
}

fun accountPackage(name: String, type: String): String? = when {
    name.contains("支付宝") || name.contains("花呗") -> "com.eg.android.AlipayGphone"
    name.contains("微信") -> "com.tencent.mm"
    name.contains("招商") -> "cmb.pb"
    name.contains("工商") || name.contains("工行") -> "com.icbc"
    name.contains("建设") || name.contains("建行") -> "com.chinamworld.main"
    name.contains("农业") || name.contains("农行") -> "com.android.bankabc"
    name.contains("中国银行") || name.contains("中行") -> "com.chinamworld.bocmbci"
    name.contains("交通银行") || name.contains("交行") -> "com.bankcomm.Bankcomm"
    name.contains("邮储") || name.contains("邮政") -> "com.yitong.mbank.psbc"
    name.contains("云闪付") -> "com.unionpay"
    name.contains("京东") -> "com.jingdong.app.mall"
    name.contains("美团") -> "com.sankuai.meituan"
    name.contains("PayPal", ignoreCase = true) -> "com.paypal.android.p2pmobile"
    type == "ALIPAY" -> "com.eg.android.AlipayGphone"
    type == "WECHAT" -> "com.tencent.mm"
    else -> null
}

fun subscriptionPackage(name: String): String? = when {
    name.contains("Telegram", ignoreCase = true) -> "org.telegram.messenger"
    name.contains("NetEase", ignoreCase = true) || name.contains("网易云") -> "com.netease.cloudmusic"
    name.contains("Spotify", ignoreCase = true) -> "com.spotify.music"
    name.contains("YouTube", ignoreCase = true) -> "com.google.android.youtube"
    name.contains("Netflix", ignoreCase = true) -> "com.netflix.mediaclient"
    name.contains("ChatGPT", ignoreCase = true) || name.contains("OpenAI", ignoreCase = true) -> "com.openai.chatgpt"
    name.contains("Claude", ignoreCase = true) -> "com.anthropic.claude"
    name.contains("Bilibili", ignoreCase = true) || name.contains("哔哩哔哩") -> "tv.danmaku.bili"
    name.contains("爱奇艺", ignoreCase = true) || name.contains("iQiyi", ignoreCase = true) -> "com.qiyi.video"
    name.contains("腾讯视频") -> "com.tencent.qqlive"
    name.contains("微信读书") -> "com.tencent.weread"
    name.contains("Notion", ignoreCase = true) -> "notion.id"
    name.contains("GitHub", ignoreCase = true) -> "com.github.android"
    name.contains("Discord", ignoreCase = true) -> "com.discord"
    name.contains("Slack", ignoreCase = true) -> "com.Slack"
    name.contains("Steam", ignoreCase = true) -> "com.valvesoftware.android.steam.community"
    name.contains("Dropbox", ignoreCase = true) -> "com.dropbox.android"
    name.contains("Zoom", ignoreCase = true) -> "us.zoom.videomeetings"
    name.contains("Duolingo", ignoreCase = true) -> "com.duolingo"
    name.contains("Audible", ignoreCase = true) -> "com.audible.application"
    name.contains("Amazon", ignoreCase = true) || name.contains("Prime Video", ignoreCase = true) -> "com.amazon.mShop.android.shopping"
    else -> null
}

/**
 * Merchant icon with the unified priority:
 * 1. installed app icon (package lookup)
 * 2. bundled brand icon (keyword catalogue, no network)
 * 3. known category icon on a low-saturation category tint
 * 4. brand-coloured initial fallback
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

    val brand = remember(name, merchant, packageName) {
        BrandIcons.find(name, merchant)
    }
    if (brand != null) {
        BrandIconTile(
            iconRes = brand.iconRes,
            accent = brandAccent(brand.title, brand.hex),
            size = size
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
    val brand = remember(account.name, account.type) {
        BrandIcons.find(account.name)
    }
    if (brand != null) {
        BrandIconTile(
            iconRes = brand.iconRes,
            accent = brandAccent(brand.title, brand.hex),
            size = size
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

@Composable
private fun BrandIconTile(
    iconRes: Int,
    accent: Color,
    size: Dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.20f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}
