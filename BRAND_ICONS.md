# 内置品牌图标映射

> 规则：**已安装 App 图标**（PackageManager，沿用现有逻辑）优先；未安装或读取失败时使用下表的**内置品牌图标**（本地关键字匹配，不联网）；仍未命中时回退到**分类线性图标**，最后是**品牌色字母**。

- 品牌图标共 114 个：Simple Icons 104 个、官方公开素材 9 个、Tabler Icons 1 个（钉钉）。
- Simple Icons 图标来自 CC0 1.0 许可的 Simple Icons 数据集，经 `@iconify-json/simple-icons` 1.2.107 获取，再转成 Android VectorDrawable 或单色 PNG 蒙版。
- 线性 UI 图标来自 Tabler Icons（MIT），经 `@iconify-json/tabler` 1.2.52 获取。
- 官方公开素材只用于识别对应品牌，不表示品牌方认可或合作；商标权归各品牌方所有。图标未从任何竞品 APK 提取。
- 关键字匹配忽略大小写与标点；英文关键字按整词匹配（例如 `LINE` 不会匹配 `online`），多个命中时取最长关键字（例如“微信读书”优先于“微信”）。
- 本地映射代码：`app/src/main/java/com/example/shouzhang/ui/BrandIcons.kt`；图标文件：`app/src/main/res/drawable/ic_brand_*.xml` 与 `app/src/main/res/drawable-nodpi/ic_brand_*.png`。

## 映射表

| 图标 key | 品牌 | 来源 | 来源标识 | 许可 | 匹配关键词 | 排除词 |
|---|---|---|---|---|---|---|
| `luckin` | 瑞幸咖啡 | 官方站点公开 favicon | https://web.luckincdn.com/favicon.ico（页面 https://www.luckincoffee.com/） | 官方公开素材；仅作品牌识别，商标归权利人 | 瑞幸、瑞幸咖啡、Luckin、Luckin Coffee | — |
| `mcdonalds` | 麦当劳 | Simple Icons | mcdonalds | CC0 1.0 | 麦当劳、金拱门、McDonald、McDonalds | — |
| `starbucks` | 星巴克 | Simple Icons | starbucks | CC0 1.0 | 星巴克、Starbucks、星巴克咖啡 | — |
| `meituan` | 美团 | Simple Icons | meituan | CC0 1.0 | 美团、美团外卖、大众点评、Meituan | — |
| `didi` | 滴滴 | 官方站点公开图标 | https://website.didiglobal.com/DDlogo.ico（页面 https://www.didiglobal.com/） | 官方公开素材；仅作品牌识别，商标归权利人 | 滴滴、滴滴出行、滴滴打车、DiDi、Didi | — |
| `jd` | 京东 | 官方站点公开 favicon | https://storage.360buyimg.com/retail-mall/mall-common-component/favicon.ico（页面 https://www.jd.com/） | 官方公开素材；仅作品牌识别，商标归权利人 | 京东、京东商城、京东超市、京东健康、JD、JD.com、Jingdong | — |
| `taobao` | 淘宝 | Simple Icons | taobao | CC0 1.0 | 淘宝、淘宝网、淘宝商城、Taobao、天猫、Tmall | — |
| `alipay` | 支付宝 | Simple Icons | alipay | CC0 1.0 | 支付宝、支付宝钱包、Alipay、蚂蚁支付宝 | — |
| `wechat` | 微信 | Simple Icons | wechat | CC0 1.0 | 微信、微信支付、微信钱包、WeChat、Weixin | — |
| `kfc` | 肯德基 | Simple Icons | kfc | CC0 1.0 | 肯德基、KFC | — |
| `haidilao` | 海底捞 | 官方站点公开 favicon | https://www.haidilao.com/favicon.ico（页面 https://www.haidilao.com/） | 官方公开素材；仅作品牌识别，商标归权利人 | 海底捞、Haidilao | — |
| `samsclub` | 山姆会员商店 | Simple Icons | samsclub | CC0 1.0 | 山姆、山姆会员店、山姆会员商店、Sam's Club、SamsClub、Sam’s Club | — |
| `heytea` | 喜茶 | 官方站点公开 logo | https://www-cos-cdn.heytea.com/static/images/logo.webp（页面 https://www.heytea.com/） | 官方公开素材；仅作品牌识别，商标归权利人 | 喜茶、Heytea、HEYTEA | — |
| `mixue` | 蜜雪冰城 | 官方站点公开 favicon | https://www.mxbc.com/static/img/favicon.ico（页面 https://www.mxbc.com/） | 官方公开素材；仅作品牌识别，商标归权利人 | 蜜雪、蜜雪冰城、Mixue | — |
| `iqiyi` | 爱奇艺 | 官方站点公开 favicon | https://www.iqiyi.com/favicon.ico（页面 https://www.iqiyi.com/） | 官方公开素材；仅作品牌识别，商标归权利人 | 爱奇艺、iQiyi、IQIYI | — |
| `tencentvideo` | 腾讯视频 | 官方站点公开 favicon | https://v.qq.com/favicon.ico（页面 https://v.qq.com/） | 官方公开素材；仅作品牌识别，商标归权利人 | 腾讯视频、Tencent Video、WeTV、极光TV | — |
| `pinduoduo` | 拼多多 | 官方站点公开 favicon | https://www.pinduoduo.com/favicon.png（页面 https://www.pinduoduo.com/） | 官方公开素材；仅作品牌识别，商标归权利人 | 拼多多、Pinduoduo、PDD | — |
| `bilibili` | 哔哩哔哩 | Simple Icons | bilibili | CC0 1.0 | 哔哩哔哩、B站、bilibili、Bilibili | — |
| `xiaohongshu` | 小红书 | Simple Icons | xiaohongshu | CC0 1.0 | 小红书、小红书商城、Xiaohongshu、RedNote | — |
| `sinaweibo` | 微博 | Simple Icons | sinaweibo | CC0 1.0 | 微博、新浪微博、Weibo、Sina Weibo | — |
| `tiktok` | 抖音 | Simple Icons | tiktok | CC0 1.0 | 抖音、抖音短视频、TikTok、Douyin | — |
| `kuaishou` | 快手 | Simple Icons | kuaishou | CC0 1.0 | 快手、Kuaishou | — |
| `zhihu` | 知乎 | Simple Icons | zhihu | CC0 1.0 | 知乎、Zhihu | — |
| `douban` | 豆瓣 | Simple Icons | douban | CC0 1.0 | 豆瓣、Douban | — |
| `neteasecloudmusic` | 网易云音乐 | Simple Icons | neteasecloudmusic | CC0 1.0 | 网易云、网易云音乐、NetEase Cloud Music、NeteaseCloudMusic | — |
| `baidu` | 百度 | Simple Icons | baidu | CC0 1.0 | 百度、百度网盘、Baidu | — |
| `chinarailway` | 中国铁路 | Simple Icons | chinarailway | CC0 1.0 | 中国铁路、铁路12306、12306、China Railway | — |
| `tripdotcom` | 携程 | Simple Icons | tripdotcom | CC0 1.0 | 携程、携程旅行、Trip.com、TripDotCom | — |
| `huawei` | 华为 | Simple Icons | huawei | CC0 1.0 | 华为、Huawei | — |
| `xiaomi` | 小米 | Simple Icons | xiaomi | CC0 1.0 | 小米、Xiaomi、小米商城、米家 | — |
| `oppo` | OPPO | Simple Icons | oppo | CC0 1.0 | OPPO、欧珀 | — |
| `vivo` | vivo | Simple Icons | vivo | CC0 1.0 | vivo | — |
| `weread` | 微信读书 | Simple Icons | weread | CC0 1.0 | 微信读书、WeRead | — |
| `wegame` | 腾讯游戏 | Simple Icons | wegame | CC0 1.0 | WeGame、腾讯游戏、腾讯WeGame | — |
| `alibabacloud` | 阿里云 | Simple Icons | alibabacloud | CC0 1.0 | 阿里云、Alibaba Cloud、Aliyun | — |
| `aliexpress` | 速卖通 | Simple Icons | aliexpress | CC0 1.0 | 速卖通、AliExpress | — |
| `airchina` | 中国国航 | Simple Icons | airchina | CC0 1.0 | 中国国航、国航、Air China | — |
| `chinaeasternairlines` | 东方航空 | Simple Icons | chinaeasternairlines | CC0 1.0 | 东方航空、东航、China Eastern | — |
| `chinasouthernairlines` | 南方航空 | Simple Icons | chinasouthernairlines | CC0 1.0 | 南方航空、南航、China Southern | — |
| `qq` | 腾讯QQ | Simple Icons | qq | CC0 1.0 | 腾讯QQ、QQ、腾讯 | 音乐、邮箱、浏览器、空间、视频、阅读、飞车、炫舞、拼音 |
| `samsung` | 三星 | Simple Icons | samsung | CC0 1.0 | 三星、Samsung | — |
| `lenovo` | 联想 | Simple Icons | lenovo | CC0 1.0 | 联想、Lenovo | — |
| `dji` | 大疆 | Simple Icons | dji | CC0 1.0 | 大疆、DJI | — |
| `netflix` | Netflix | Simple Icons | netflix | CC0 1.0 | Netflix、奈飞 | — |
| `spotify` | Spotify | Simple Icons | spotify | CC0 1.0 | Spotify | — |
| `telegram` | Telegram | Simple Icons | telegram | CC0 1.0 | Telegram、电报、纸飞机 | — |
| `youtube` | YouTube | Simple Icons | youtube | CC0 1.0 | YouTube、油管 | — |
| `openai` | ChatGPT | Simple Icons | openai | CC0 1.0 | ChatGPT、OpenAI、GPT、Sora | — |
| `claude` | Claude | Simple Icons | claude | CC0 1.0 | Claude、Anthropic | — |
| `google` | Google | Simple Icons | google | CC0 1.0 | Google、谷歌 | — |
| `googlegemini` | Google Gemini | Simple Icons | googlegemini | CC0 1.0 | Google Gemini、Gemini、谷歌Gemini | — |
| `apple` | Apple | Simple Icons | apple | CC0 1.0 | Apple、苹果、iPhone、iPad、Mac、App Store | — |
| `icloud` | iCloud | Simple Icons | icloud | CC0 1.0 | iCloud、苹果云 | — |
| `adobe` | Adobe | Simple Icons | adobe | CC0 1.0 | Adobe、奥多比、Photoshop、Lightroom、Illustrator、Premiere、Acrobat | — |
| `notion` | Notion | Simple Icons | notion | CC0 1.0 | Notion | — |
| `appletv` | Apple TV | Simple Icons | appletv | CC0 1.0 | Apple TV、苹果TV | — |
| `applemusic` | Apple Music | Simple Icons | applemusic | CC0 1.0 | Apple Music、苹果音乐 | — |
| `youtubemusic` | YouTube Music | Simple Icons | youtubemusic | CC0 1.0 | YouTube Music、油管音乐 | — |
| `primevideo` | Prime Video | Simple Icons | primevideo | CC0 1.0 | Prime Video、Amazon Prime、亚马逊Prime | — |
| `hulu` | Hulu | Simple Icons | hulu | CC0 1.0 | Hulu | — |
| `xbox` | Xbox | Simple Icons | xbox | CC0 1.0 | Xbox | — |
| `nintendo` | 任天堂 | Simple Icons | nintendo | CC0 1.0 | 任天堂、Nintendo、Switch | — |
| `discord` | Discord | Simple Icons | discord | CC0 1.0 | Discord | — |
| `slack` | Slack | Simple Icons | slack | CC0 1.0 | Slack | — |
| `github` | GitHub | Simple Icons | github | CC0 1.0 | GitHub | — |
| `gitlab` | GitLab | Simple Icons | gitlab | CC0 1.0 | GitLab | — |
| `steam` | Steam | Simple Icons | steam | CC0 1.0 | Steam | — |
| `epicgames` | Epic Games | Simple Icons | epicgames | CC0 1.0 | Epic Games、Epic | — |
| `playstation` | PlayStation | Simple Icons | playstation | CC0 1.0 | PlayStation、PS5、PS4 | — |
| `microsoft` | Microsoft | Simple Icons | microsoft | CC0 1.0 | Microsoft、微软 | — |
| `microsoftoffice` | Microsoft Office | Simple Icons | microsoftoffice | CC0 1.0 | Microsoft Office、Microsoft 365、Office 365、Office、Word、Excel、PowerPoint | — |
| `microsoftonedrive` | OneDrive | Simple Icons | microsoftonedrive | CC0 1.0 | OneDrive、微软云盘 | — |
| `googledrive` | Google Drive | Simple Icons | googledrive | CC0 1.0 | Google Drive、谷歌云端硬盘 | — |
| `dropbox` | Dropbox | Simple Icons | dropbox | CC0 1.0 | Dropbox | — |
| `figma` | Figma | Simple Icons | figma | CC0 1.0 | Figma | — |
| `canva` | Canva | Simple Icons | canva | CC0 1.0 | Canva、可画 | — |
| `zoom` | Zoom | Simple Icons | zoom | CC0 1.0 | Zoom | — |
| `duolingo` | Duolingo | Simple Icons | duolingo | CC0 1.0 | Duolingo、多邻国 | — |
| `audible` | Audible | Simple Icons | audible | CC0 1.0 | Audible | — |
| `perplexity` | Perplexity | Simple Icons | perplexity | CC0 1.0 | Perplexity | — |
| `cursor` | Cursor | Simple Icons | cursor | CC0 1.0 | Cursor | — |
| `huggingface` | Hugging Face | Simple Icons | huggingface | CC0 1.0 | Hugging Face、HuggingFace | — |
| `qwen` | 通义千问 | Simple Icons | qwen | CC0 1.0 | 通义、通义千问、Qwen | — |
| `kimi` | Kimi | Simple Icons | kimi | CC0 1.0 | Kimi、月之暗面 | — |
| `deepseek` | DeepSeek | Simple Icons | deepseek | CC0 1.0 | DeepSeek、深度求索 | — |
| `amazon` | Amazon | Simple Icons | amazon | CC0 1.0 | Amazon、亚马逊 | — |
| `ebay` | eBay | Simple Icons | ebay | CC0 1.0 | eBay | — |
| `shopee` | Shopee | Simple Icons | shopee | CC0 1.0 | Shopee、虾皮 | — |
| `airbnb` | Airbnb | Simple Icons | airbnb | CC0 1.0 | Airbnb、爱彼迎 | — |
| `uber` | Uber | Simple Icons | uber | CC0 1.0 | Uber、优步 | — |
| `lyft` | Lyft | Simple Icons | lyft | CC0 1.0 | Lyft | — |
| `tesla` | Tesla | Simple Icons | tesla | CC0 1.0 | Tesla、特斯拉 | — |
| `toyota` | Toyota | Simple Icons | toyota | CC0 1.0 | Toyota、丰田 | — |
| `bmw` | BMW | Simple Icons | bmw | CC0 1.0 | BMW、宝马 | — |
| `mercedes` | Mercedes-Benz | Simple Icons | mercedes | CC0 1.0 | Mercedes、奔驰、Mercedes-Benz | — |
| `sony` | Sony | Simple Icons | sony | CC0 1.0 | Sony、索尼 | — |
| `dell` | Dell | Simple Icons | dell | CC0 1.0 | Dell、戴尔 | — |
| `hp` | HP | Simple Icons | hp | CC0 1.0 | HP、惠普 | — |
| `intel` | Intel | Simple Icons | intel | CC0 1.0 | Intel、英特尔 | — |
| `nvidia` | NVIDIA | Simple Icons | nvidia | CC0 1.0 | NVIDIA、英伟达 | — |
| `ikea` | IKEA | Simple Icons | ikea | CC0 1.0 | IKEA、宜家 | — |
| `walmart` | Walmart | Simple Icons | walmart | CC0 1.0 | Walmart、沃尔玛 | — |
| `carrefour` | Carrefour | Simple Icons | carrefour | CC0 1.0 | Carrefour、家乐福 | — |
| `whatsapp` | WhatsApp | Simple Icons | whatsapp | CC0 1.0 | WhatsApp | — |
| `instagram` | Instagram | Simple Icons | instagram | CC0 1.0 | Instagram、Ins | — |
| `facebook` | Facebook | Simple Icons | facebook | CC0 1.0 | Facebook、脸书 | — |
| `x` | X | Simple Icons | x | CC0 1.0 | Twitter、推特 | — |
| `paypal` | PayPal | Simple Icons | paypal | CC0 1.0 | PayPal、贝宝 | — |
| `visa` | Visa | Simple Icons | visa | CC0 1.0 | Visa、维萨 | — |
| `mastercard` | Mastercard | Simple Icons | mastercard | CC0 1.0 | Mastercard、万事达 | — |
| `applepay` | Apple Pay | Simple Icons | applepay | CC0 1.0 | Apple Pay | — |
| `googlepay` | Google Pay | Simple Icons | googlepay | CC0 1.0 | Google Pay | — |
| `samsungpay` | Samsung Pay | Simple Icons | samsungpay | CC0 1.0 | Samsung Pay | — |
| `dingtalk` | 钉钉 | Tabler Icons | brand-dingtalk | MIT | 钉钉、DingTalk | — |

