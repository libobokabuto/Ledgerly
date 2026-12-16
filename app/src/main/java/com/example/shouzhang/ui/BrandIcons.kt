package com.example.shouzhang.ui

import com.example.shouzhang.R

/**
 * Built-in brand icon catalog. Icons are bundled locally (no network) and used only
 * after the installed-app icon lookup fails. Sources and licenses are recorded in
 * THIRD_PARTY_NOTICES.md and app/src/main/assets/licenses/.
 */
data class BrandIconEntry(
    val key: String,
    val title: String,
    val hex: String,
    val keywords: List<String>,
    val excludeKeywords: List<String>,
    val iconRes: Int
)

object BrandIcons {
    val entries: List<BrandIconEntry> = listOf(
        BrandIconEntry(
            key = "luckin",
            title = "瑞幸咖啡",
            hex = "#1D4F91",
            keywords = listOf("瑞幸", "瑞幸咖啡", "Luckin", "Luckin Coffee"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_luckin
        ),
        BrandIconEntry(
            key = "mcdonalds",
            title = "麦当劳",
            hex = "#FBC817",
            keywords = listOf("麦当劳", "金拱门", "McDonald", "McDonalds"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_mcdonalds
        ),
        BrandIconEntry(
            key = "starbucks",
            title = "星巴克",
            hex = "#006241",
            keywords = listOf("星巴克", "Starbucks", "星巴克咖啡"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_starbucks
        ),
        BrandIconEntry(
            key = "meituan",
            title = "美团",
            hex = "#FFD100",
            keywords = listOf("美团", "美团外卖", "大众点评", "Meituan"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_meituan
        ),
        BrandIconEntry(
            key = "didi",
            title = "滴滴",
            hex = "#FF7A00",
            keywords = listOf("滴滴", "滴滴出行", "滴滴打车", "DiDi", "Didi"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_didi
        ),
        BrandIconEntry(
            key = "jd",
            title = "京东",
            hex = "#E1251B",
            keywords = listOf("京东", "京东商城", "京东超市", "京东健康", "JD", "JD.com", "Jingdong"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_jd
        ),
        BrandIconEntry(
            key = "taobao",
            title = "淘宝",
            hex = "#E94F20",
            keywords = listOf("淘宝", "淘宝网", "淘宝商城", "Taobao", "天猫", "Tmall"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_taobao
        ),
        BrandIconEntry(
            key = "alipay",
            title = "支付宝",
            hex = "#1677FF",
            keywords = listOf("支付宝", "支付宝钱包", "Alipay", "蚂蚁支付宝"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_alipay
        ),
        BrandIconEntry(
            key = "wechat",
            title = "微信",
            hex = "#07C160",
            keywords = listOf("微信", "微信支付", "微信钱包", "WeChat", "Weixin"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_wechat
        ),
        BrandIconEntry(
            key = "kfc",
            title = "肯德基",
            hex = "#F40027",
            keywords = listOf("肯德基", "KFC"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_kfc
        ),
        BrandIconEntry(
            key = "haidilao",
            title = "海底捞",
            hex = "#D7261E",
            keywords = listOf("海底捞", "Haidilao"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_haidilao
        ),
        BrandIconEntry(
            key = "samsclub",
            title = "山姆会员商店",
            hex = "#0067A0",
            keywords = listOf("山姆", "山姆会员店", "山姆会员商店", "Sam's Club", "SamsClub", "Sam’s Club"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_samsclub
        ),
        BrandIconEntry(
            key = "heytea",
            title = "喜茶",
            hex = "#1A1A1A",
            keywords = listOf("喜茶", "Heytea", "HEYTEA"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_heytea
        ),
        BrandIconEntry(
            key = "mixue",
            title = "蜜雪冰城",
            hex = "#D6001C",
            keywords = listOf("蜜雪", "蜜雪冰城", "Mixue"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_mixue
        ),
        BrandIconEntry(
            key = "iqiyi",
            title = "爱奇艺",
            hex = "#00BE06",
            keywords = listOf("爱奇艺", "iQiyi", "IQIYI"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_iqiyi
        ),
        BrandIconEntry(
            key = "tencentvideo",
            title = "腾讯视频",
            hex = "#FF6A00",
            keywords = listOf("腾讯视频", "Tencent Video", "WeTV", "极光TV"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_tencentvideo
        ),
        BrandIconEntry(
            key = "pinduoduo",
            title = "拼多多",
            hex = "#E02E24",
            keywords = listOf("拼多多", "Pinduoduo", "PDD"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_pinduoduo
        ),
        BrandIconEntry(
            key = "bilibili",
            title = "哔哩哔哩",
            hex = "#00A1D6",
            keywords = listOf("哔哩哔哩", "B站", "bilibili", "Bilibili"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_bilibili
        ),
        BrandIconEntry(
            key = "xiaohongshu",
            title = "小红书",
            hex = "#FF2442",
            keywords = listOf("小红书", "小红书商城", "Xiaohongshu", "RedNote"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_xiaohongshu
        ),
        BrandIconEntry(
            key = "sinaweibo",
            title = "微博",
            hex = "#E6162D",
            keywords = listOf("微博", "新浪微博", "Weibo", "Sina Weibo"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_sinaweibo
        ),
        BrandIconEntry(
            key = "tiktok",
            title = "抖音",
            hex = "#000000",
            keywords = listOf("抖音", "抖音短视频", "TikTok", "Douyin"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_tiktok
        ),
        BrandIconEntry(
            key = "kuaishou",
            title = "快手",
            hex = "#FF4906",
            keywords = listOf("快手", "Kuaishou"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_kuaishou
        ),
        BrandIconEntry(
            key = "zhihu",
            title = "知乎",
            hex = "#0084FF",
            keywords = listOf("知乎", "Zhihu"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_zhihu
        ),
        BrandIconEntry(
            key = "douban",
            title = "豆瓣",
            hex = "#2D963D",
            keywords = listOf("豆瓣", "Douban"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_douban
        ),
        BrandIconEntry(
            key = "neteasecloudmusic",
            title = "网易云音乐",
            hex = "#D43C33",
            keywords = listOf("网易云", "网易云音乐", "NetEase Cloud Music", "NeteaseCloudMusic"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_neteasecloudmusic
        ),
        BrandIconEntry(
            key = "baidu",
            title = "百度",
            hex = "#2932E1",
            keywords = listOf("百度", "百度网盘", "Baidu"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_baidu
        ),
        BrandIconEntry(
            key = "chinarailway",
            title = "中国铁路",
            hex = "#FF2600",
            keywords = listOf("中国铁路", "铁路12306", "12306", "China Railway"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_chinarailway
        ),
        BrandIconEntry(
            key = "tripdotcom",
            title = "携程",
            hex = "#287DFA",
            keywords = listOf("携程", "携程旅行", "Trip.com", "TripDotCom"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_tripdotcom
        ),
        BrandIconEntry(
            key = "huawei",
            title = "华为",
            hex = "#FF0000",
            keywords = listOf("华为", "Huawei"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_huawei
        ),
        BrandIconEntry(
            key = "xiaomi",
            title = "小米",
            hex = "#FF6900",
            keywords = listOf("小米", "Xiaomi", "小米商城", "米家"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_xiaomi
        ),
        BrandIconEntry(
            key = "oppo",
            title = "OPPO",
            hex = "#2D683D",
            keywords = listOf("OPPO", "欧珀"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_oppo
        ),
        BrandIconEntry(
            key = "vivo",
            title = "vivo",
            hex = "#415FFF",
            keywords = listOf("vivo"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_vivo
        ),
        BrandIconEntry(
            key = "weread",
            title = "微信读书",
            hex = "#37A7FF",
            keywords = listOf("微信读书", "WeRead"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_weread
        ),
        BrandIconEntry(
            key = "wegame",
            title = "腾讯游戏",
            hex = "#FAAB00",
            keywords = listOf("WeGame", "腾讯游戏", "腾讯WeGame"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_wegame
        ),
        BrandIconEntry(
            key = "alibabacloud",
            title = "阿里云",
            hex = "#FF6A00",
            keywords = listOf("阿里云", "Alibaba Cloud", "Aliyun"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_alibabacloud
        ),
        BrandIconEntry(
            key = "aliexpress",
            title = "速卖通",
            hex = "#FF4747",
            keywords = listOf("速卖通", "AliExpress"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_aliexpress
        ),
        BrandIconEntry(
            key = "airchina",
            title = "中国国航",
            hex = "#E30E17",
            keywords = listOf("中国国航", "国航", "Air China"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_airchina
        ),
        BrandIconEntry(
            key = "chinaeasternairlines",
            title = "东方航空",
            hex = "#1A2477",
            keywords = listOf("东方航空", "东航", "China Eastern"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_chinaeasternairlines
        ),
        BrandIconEntry(
            key = "chinasouthernairlines",
            title = "南方航空",
            hex = "#008BCB",
            keywords = listOf("南方航空", "南航", "China Southern"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_chinasouthernairlines
        ),
        BrandIconEntry(
            key = "qq",
            title = "腾讯QQ",
            hex = "#1EBAFC",
            keywords = listOf("腾讯QQ", "QQ", "腾讯"),
            excludeKeywords = listOf("音乐", "邮箱", "浏览器", "空间", "视频", "阅读", "飞车", "炫舞", "拼音"),
            iconRes = R.drawable.ic_brand_qq
        ),
        BrandIconEntry(
            key = "samsung",
            title = "三星",
            hex = "#1428A0",
            keywords = listOf("三星", "Samsung"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_samsung
        ),
        BrandIconEntry(
            key = "lenovo",
            title = "联想",
            hex = "#E2231A",
            keywords = listOf("联想", "Lenovo"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_lenovo
        ),
        BrandIconEntry(
            key = "dji",
            title = "大疆",
            hex = "#000000",
            keywords = listOf("大疆", "DJI"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_dji
        ),
        BrandIconEntry(
            key = "netflix",
            title = "Netflix",
            hex = "#E50914",
            keywords = listOf("Netflix", "奈飞"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_netflix
        ),
        BrandIconEntry(
            key = "spotify",
            title = "Spotify",
            hex = "#1ED760",
            keywords = listOf("Spotify"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_spotify
        ),
        BrandIconEntry(
            key = "telegram",
            title = "Telegram",
            hex = "#26A5E4",
            keywords = listOf("Telegram", "电报", "纸飞机"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_telegram
        ),
        BrandIconEntry(
            key = "youtube",
            title = "YouTube",
            hex = "#FF0000",
            keywords = listOf("YouTube", "油管"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_youtube
        ),
        BrandIconEntry(
            key = "openai",
            title = "ChatGPT",
            hex = "#10A37F",
            keywords = listOf("ChatGPT", "OpenAI", "GPT", "Sora"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_openai
        ),
        BrandIconEntry(
            key = "claude",
            title = "Claude",
            hex = "#D97757",
            keywords = listOf("Claude", "Anthropic"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_claude
        ),
        BrandIconEntry(
            key = "google",
            title = "Google",
            hex = "#4285F4",
            keywords = listOf("Google", "谷歌"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_google
        ),
        BrandIconEntry(
            key = "googlegemini",
            title = "Google Gemini",
            hex = "#8E75B2",
            keywords = listOf("Google Gemini", "Gemini", "谷歌Gemini"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_googlegemini
        ),
        BrandIconEntry(
            key = "apple",
            title = "Apple",
            hex = "#000000",
            keywords = listOf("Apple", "苹果", "iPhone", "iPad", "Mac", "App Store"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_apple
        ),
        BrandIconEntry(
            key = "icloud",
            title = "iCloud",
            hex = "#3693F3",
            keywords = listOf("iCloud", "苹果云"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_icloud
        ),
        BrandIconEntry(
            key = "adobe",
            title = "Adobe",
            hex = "#FF0000",
            keywords = listOf("Adobe", "奥多比", "Photoshop", "Lightroom", "Illustrator", "Premiere", "Acrobat"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_adobe
        ),
        BrandIconEntry(
            key = "notion",
            title = "Notion",
            hex = "#000000",
            keywords = listOf("Notion"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_notion
        ),
        BrandIconEntry(
            key = "appletv",
            title = "Apple TV",
            hex = "#000000",
            keywords = listOf("Apple TV", "苹果TV"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_appletv
        ),
        BrandIconEntry(
            key = "applemusic",
            title = "Apple Music",
            hex = "#FA243C",
            keywords = listOf("Apple Music", "苹果音乐"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_applemusic
        ),
        BrandIconEntry(
            key = "youtubemusic",
            title = "YouTube Music",
            hex = "#FF0000",
            keywords = listOf("YouTube Music", "油管音乐"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_youtubemusic
        ),
        BrandIconEntry(
            key = "primevideo",
            title = "Prime Video",
            hex = "#00A8E1",
            keywords = listOf("Prime Video", "Amazon Prime", "亚马逊Prime"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_primevideo
        ),
        BrandIconEntry(
            key = "hulu",
            title = "Hulu",
            hex = "#1CE783",
            keywords = listOf("Hulu"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_hulu
        ),
        BrandIconEntry(
            key = "xbox",
            title = "Xbox",
            hex = "#107C10",
            keywords = listOf("Xbox"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_xbox
        ),
        BrandIconEntry(
            key = "nintendo",
            title = "任天堂",
            hex = "#E60012",
            keywords = listOf("任天堂", "Nintendo", "Switch"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_nintendo
        ),
        BrandIconEntry(
            key = "discord",
            title = "Discord",
            hex = "#5865F2",
            keywords = listOf("Discord"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_discord
        ),
        BrandIconEntry(
            key = "slack",
            title = "Slack",
            hex = "#4A154B",
            keywords = listOf("Slack"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_slack
        ),
        BrandIconEntry(
            key = "github",
            title = "GitHub",
            hex = "#181717",
            keywords = listOf("GitHub"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_github
        ),
        BrandIconEntry(
            key = "gitlab",
            title = "GitLab",
            hex = "#FC6D26",
            keywords = listOf("GitLab"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_gitlab
        ),
        BrandIconEntry(
            key = "steam",
            title = "Steam",
            hex = "#000000",
            keywords = listOf("Steam"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_steam
        ),
        BrandIconEntry(
            key = "epicgames",
            title = "Epic Games",
            hex = "#313131",
            keywords = listOf("Epic Games", "Epic"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_epicgames
        ),
        BrandIconEntry(
            key = "playstation",
            title = "PlayStation",
            hex = "#0070D1",
            keywords = listOf("PlayStation", "PS5", "PS4"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_playstation
        ),
        BrandIconEntry(
            key = "microsoft",
            title = "Microsoft",
            hex = "#00A4EF",
            keywords = listOf("Microsoft", "微软"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_microsoft
        ),
        BrandIconEntry(
            key = "microsoftoffice",
            title = "Microsoft Office",
            hex = "#D83B01",
            keywords = listOf("Microsoft Office", "Microsoft 365", "Office 365", "Office", "Word", "Excel", "PowerPoint"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_microsoftoffice
        ),
        BrandIconEntry(
            key = "microsoftonedrive",
            title = "OneDrive",
            hex = "#0078D4",
            keywords = listOf("OneDrive", "微软云盘"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_microsoftonedrive
        ),
        BrandIconEntry(
            key = "googledrive",
            title = "Google Drive",
            hex = "#4285F4",
            keywords = listOf("Google Drive", "谷歌云端硬盘"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_googledrive
        ),
        BrandIconEntry(
            key = "dropbox",
            title = "Dropbox",
            hex = "#0061FF",
            keywords = listOf("Dropbox"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_dropbox
        ),
        BrandIconEntry(
            key = "figma",
            title = "Figma",
            hex = "#F24E1E",
            keywords = listOf("Figma"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_figma
        ),
        BrandIconEntry(
            key = "canva",
            title = "Canva",
            hex = "#00C4CC",
            keywords = listOf("Canva", "可画"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_canva
        ),
        BrandIconEntry(
            key = "zoom",
            title = "Zoom",
            hex = "#0B5CFF",
            keywords = listOf("Zoom"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_zoom
        ),
        BrandIconEntry(
            key = "duolingo",
            title = "Duolingo",
            hex = "#58CC02",
            keywords = listOf("Duolingo", "多邻国"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_duolingo
        ),
        BrandIconEntry(
            key = "audible",
            title = "Audible",
            hex = "#F8991C",
            keywords = listOf("Audible"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_audible
        ),
        BrandIconEntry(
            key = "perplexity",
            title = "Perplexity",
            hex = "#1FB8CD",
            keywords = listOf("Perplexity"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_perplexity
        ),
        BrandIconEntry(
            key = "cursor",
            title = "Cursor",
            hex = "#000000",
            keywords = listOf("Cursor"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_cursor
        ),
        BrandIconEntry(
            key = "huggingface",
            title = "Hugging Face",
            hex = "#FFD21E",
            keywords = listOf("Hugging Face", "HuggingFace"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_huggingface
        ),
        BrandIconEntry(
            key = "qwen",
            title = "通义千问",
            hex = "#6950EF",
            keywords = listOf("通义", "通义千问", "Qwen"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_qwen
        ),
        BrandIconEntry(
            key = "kimi",
            title = "Kimi",
            hex = "#000000",
            keywords = listOf("Kimi", "月之暗面"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_kimi
        ),
        BrandIconEntry(
            key = "deepseek",
            title = "DeepSeek",
            hex = "#5786FE",
            keywords = listOf("DeepSeek", "深度求索"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_deepseek
        ),
        BrandIconEntry(
            key = "amazon",
            title = "Amazon",
            hex = "#FF9900",
            keywords = listOf("Amazon", "亚马逊"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_amazon
        ),
        BrandIconEntry(
            key = "ebay",
            title = "eBay",
            hex = "#E53238",
            keywords = listOf("eBay"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_ebay
        ),
        BrandIconEntry(
            key = "shopee",
            title = "Shopee",
            hex = "#EE4D2D",
            keywords = listOf("Shopee", "虾皮"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_shopee
        ),
        BrandIconEntry(
            key = "airbnb",
            title = "Airbnb",
            hex = "#FF5A5F",
            keywords = listOf("Airbnb", "爱彼迎"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_airbnb
        ),
        BrandIconEntry(
            key = "uber",
            title = "Uber",
            hex = "#000000",
            keywords = listOf("Uber", "优步"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_uber
        ),
        BrandIconEntry(
            key = "lyft",
            title = "Lyft",
            hex = "#FF00BF",
            keywords = listOf("Lyft"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_lyft
        ),
        BrandIconEntry(
            key = "tesla",
            title = "Tesla",
            hex = "#CC0000",
            keywords = listOf("Tesla", "特斯拉"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_tesla
        ),
        BrandIconEntry(
            key = "toyota",
            title = "Toyota",
            hex = "#EB0A1E",
            keywords = listOf("Toyota", "丰田"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_toyota
        ),
        BrandIconEntry(
            key = "bmw",
            title = "BMW",
            hex = "#0066B1",
            keywords = listOf("BMW", "宝马"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_bmw
        ),
        BrandIconEntry(
            key = "mercedes",
            title = "Mercedes-Benz",
            hex = "#767676",
            keywords = listOf("Mercedes", "奔驰", "Mercedes-Benz"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_mercedes
        ),
        BrandIconEntry(
            key = "sony",
            title = "Sony",
            hex = "#FFFFFF",
            keywords = listOf("Sony", "索尼"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_sony
        ),
        BrandIconEntry(
            key = "dell",
            title = "Dell",
            hex = "#007DB8",
            keywords = listOf("Dell", "戴尔"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_dell
        ),
        BrandIconEntry(
            key = "hp",
            title = "HP",
            hex = "#0096D6",
            keywords = listOf("HP", "惠普"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_hp
        ),
        BrandIconEntry(
            key = "intel",
            title = "Intel",
            hex = "#0071C5",
            keywords = listOf("Intel", "英特尔"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_intel
        ),
        BrandIconEntry(
            key = "nvidia",
            title = "NVIDIA",
            hex = "#76B900",
            keywords = listOf("NVIDIA", "英伟达"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_nvidia
        ),
        BrandIconEntry(
            key = "ikea",
            title = "IKEA",
            hex = "#0058A3",
            keywords = listOf("IKEA", "宜家"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_ikea
        ),
        BrandIconEntry(
            key = "walmart",
            title = "Walmart",
            hex = "#0071CE",
            keywords = listOf("Walmart", "沃尔玛"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_walmart
        ),
        BrandIconEntry(
            key = "carrefour",
            title = "Carrefour",
            hex = "#004E9F",
            keywords = listOf("Carrefour", "家乐福"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_carrefour
        ),
        BrandIconEntry(
            key = "whatsapp",
            title = "WhatsApp",
            hex = "#25D366",
            keywords = listOf("WhatsApp"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_whatsapp
        ),
        BrandIconEntry(
            key = "instagram",
            title = "Instagram",
            hex = "#FF0069",
            keywords = listOf("Instagram", "Ins"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_instagram
        ),
        BrandIconEntry(
            key = "facebook",
            title = "Facebook",
            hex = "#0866FF",
            keywords = listOf("Facebook", "脸书"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_facebook
        ),
        BrandIconEntry(
            key = "x",
            title = "X",
            hex = "#000000",
            keywords = listOf("Twitter", "推特"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_x
        ),
        BrandIconEntry(
            key = "paypal",
            title = "PayPal",
            hex = "#002991",
            keywords = listOf("PayPal", "贝宝"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_paypal
        ),
        BrandIconEntry(
            key = "visa",
            title = "Visa",
            hex = "#1A1F71",
            keywords = listOf("Visa", "维萨"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_visa
        ),
        BrandIconEntry(
            key = "mastercard",
            title = "Mastercard",
            hex = "#EB001B",
            keywords = listOf("Mastercard", "万事达"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_mastercard
        ),
        BrandIconEntry(
            key = "applepay",
            title = "Apple Pay",
            hex = "#000000",
            keywords = listOf("Apple Pay"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_applepay
        ),
        BrandIconEntry(
            key = "googlepay",
            title = "Google Pay",
            hex = "#4285F4",
            keywords = listOf("Google Pay"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_googlepay
        ),
        BrandIconEntry(
            key = "samsungpay",
            title = "Samsung Pay",
            hex = "#1428A0",
            keywords = listOf("Samsung Pay"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_samsungpay
        ),
        BrandIconEntry(
            key = "dingtalk",
            title = "钉钉",
            hex = "#0089FF",
            keywords = listOf("钉钉", "DingTalk"),
            excludeKeywords = listOf(),
            iconRes = R.drawable.ic_brand_dingtalk
        ),
    )

    private data class WeightedKeyword(
        val entry: BrandIconEntry,
        val keyword: String,
        val asciiOnly: Boolean,
        val length: Int
    )

    private val weightedKeywords: List<WeightedKeyword> = entries
        .flatMap { entry ->
            entry.keywords.map { keyword ->
                val normalized = normalize(keyword)
                WeightedKeyword(
                    entry = entry,
                    keyword = normalized,
                    asciiOnly = normalized.all { it.code < 128 },
                    length = normalized.length
                )
            }
        }
        .filter { it.keyword.isNotEmpty() }
        .sortedByDescending { it.length }

    /** Finds the best brand match across any of the input texts. */
    fun find(vararg texts: String?): BrandIconEntry? {
        val haystacks = texts
            .mapNotNull { it?.let(::normalize) }
            .filter { it.isNotEmpty() }
        if (haystacks.isEmpty()) return null
        for (candidate in weightedKeywords) {
            if (candidate.entry.excludeKeywords.any { exclude ->
                    haystacks.any { haystack -> haystack.contains(normalize(exclude)) }
                }
            ) continue
            val matched = haystacks.any { haystack ->
                if (candidate.asciiOnly) {
                    asciiWordContains(haystack, candidate.keyword)
                } else {
                    haystack.contains(candidate.keyword)
                }
            }
            if (matched) return candidate.entry
        }
        return null
    }

    /** Lowercase, turn punctuation / whitespace into single spaces, keep letters, digits and CJK. */
    private fun normalize(text: String): String {
        val builder = StringBuilder(text.length)
        var lastSpace = true
        for (ch in text.lowercase()) {
            if (ch.isLetterOrDigit()) {
                builder.append(ch)
                lastSpace = false
            } else if (!lastSpace) {
                builder.append(' ')
                lastSpace = true
            }
        }
        return builder.toString().trim()
    }

    /** ASCII keywords match whole words so "LINE" does not match "online". */
    private fun asciiWordContains(haystack: String, keyword: String): Boolean {
        if (keyword.isEmpty()) return false
        var start = haystack.indexOf(keyword)
        while (start >= 0) {
            val before = haystack.getOrNull(start - 1)
            val after = haystack.getOrNull(start + keyword.length)
            val beforeOk = before == null || before.code >= 128 || !before.isLetterOrDigit()
            val afterOk = after == null || after.code >= 128 || !after.isLetterOrDigit()
            if (beforeOk && afterOk) return true
            start = haystack.indexOf(keyword, start + 1)
        }
        return false
    }

}
