package com.example.shouzhang.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BrandIconsTest {
    private fun key(vararg text: String?): String? = BrandIcons.find(*text)?.key

    @Test
    fun catalogueHasReasonableSize() {
        assertTrue(BrandIcons.entries.size in 60..120)
        assertEquals(BrandIcons.entries.size, BrandIcons.entries.map { it.key }.toSet().size)
    }

    @Test
    fun requiredMerchantsAndSubscriptionsAreMapped() {
        val cases = mapOf(
            "瑞幸咖啡" to "luckin",
            "麦当劳" to "mcdonalds",
            "星巴克" to "starbucks",
            "美团外卖" to "meituan",
            "滴滴出行" to "didi",
            "京东商城" to "jd",
            "淘宝" to "taobao",
            "支付宝" to "alipay",
            "微信" to "wechat",
            "肯德基" to "kfc",
            "海底捞火锅" to "haidilao",
            "山姆会员商店" to "samsclub",
            "喜茶" to "heytea",
            "蜜雪冰城" to "mixue",
            "Netflix 会员" to "netflix",
            "Spotify" to "spotify",
            "Telegram" to "telegram",
            "YouTube" to "youtube",
            "OpenAI ChatGPT" to "openai",
            "Claude Pro" to "claude",
            "Google Gemini" to "googlegemini",
            "Apple Music" to "applemusic",
            "iCloud 50GB" to "icloud",
            "Adobe Creative Cloud" to "adobe",
            "Notion" to "notion",
            "哔哩哔哩大会员" to "bilibili",
            "爱奇艺" to "iqiyi",
            "腾讯视频VIP" to "tencentvideo"
        )
        cases.forEach { (text, expected) ->
            assertEquals(text, expected, key(text))
        }
    }

    @Test
    fun longestAndMoreSpecificMatchWins() {
        assertEquals("weread", key("微信读书"))
        assertEquals("wechat", key("微信支付"))
        assertEquals("applemusic", key("Apple Music"))
        assertEquals("applepay", key("Apple Pay"))
        assertEquals("googlegemini", key("Google Gemini"))
        assertEquals("googledrive", key("Google Drive"))
        assertEquals("microsoftoffice", key("Microsoft 365"))
        assertEquals("tencentvideo", key("腾讯视频"))
        assertEquals("wegame", key("腾讯游戏"))
    }

    @Test
    fun searchingNameAndMerchantTogetherWorks() {
        assertEquals("luckin", key("拿铁", "瑞幸"))
        assertEquals("jd", key("JD.com"))
    }

    @Test
    fun ambiguousOrUnknownTextDoesNotMatch() {
        assertNull(key("未知小卖部"))
        assertNull(key("招商银行"))
        assertNull(key("QQ音乐"))
        assertNull(key("online shopping"))
        assertNull(key(""))
        assertNull(BrandIcons.find(null, null))
    }
}
