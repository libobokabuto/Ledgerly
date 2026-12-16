# 第三方字体、图标与品牌素材许可

简账从 0.12 起随 App 打包字体和线性 / 品牌图标，不依赖系统字体，也不从网络加载图标。
图标与字体均可从仓库内的来源与许可文件追溯。

## 字体

| 字体 | 用途 | 来源 | 许可证 |
|---|---|---|---|
| Noto Sans SC（子集） | 中文 / UI 文本 | https://github.com/google/fonts/tree/main/ofl/notosanssc | `app/src/main/assets/licenses/NotoSansSC-OFL.txt` |
| Nunito | 数字 / 拉丁文本（金额显示） | https://github.com/google/fonts/tree/main/ofl/nunito | `app/src/main/assets/licenses/Nunito-OFL.txt` |

Noto Sans SC 为适配 APK 体积做了字符子集裁剪（GB2312 + App 界面实际用到的字符 + 常用拉丁 / 标点范围，约 8400 个码点，文件约 4.2 MB；完整可变字体约 17.8 MB），保留可变字重轴；常用中文完整覆盖，子集外的生僻字回退到系统字体。来源与许可证仍为 Noto Sans SC / SIL OFL 1.1，详见 `app/src/main/assets/licenses/FONTS.md`。

## 线性图标

| 图标集 | 用途 | 来源 | 许可证 |
|---|---|---|---|
| Tabler Icons | 底部导航、顶栏圆钮、设置分区、分类 / 账户图标及空状态图标 | https://github.com/tabler/tabler-icons（经 `@iconify-json/tabler` 1.2.52） | `app/src/main/assets/licenses/Tabler-MIT.txt`（MIT） |

Tabler 图标被转换为 Android VectorDrawable，未改动画形语义。

## 品牌图标

| 来源 | 数量 | 用途 | 许可证 / 说明 |
|---|---|---|---|
| Simple Icons | 104 | 常见商户 / 订阅 / 账户品牌图标 | CC0 1.0；经 `@iconify-json/simple-icons` 1.2.107 获取；商标归各品牌方所有，见 `SimpleIcons-DISCLAIMER.md` |
| 品牌官方网站公开素材 | 9 | 瑞幸、滴滴、京东、海底捞、喜茶、蜜雪冰城、爱奇艺、拼多多、腾讯视频 | 官方站点公开 favicon / logo；仅用于品牌识别，商标归权利人所有；来源见 `OfficialBrandAssets.md` |
| Tabler Icons | 1 | 钉钉（`brand-dingtalk`） | MIT |

共 114 个内置品牌图标。图标来源、许可和每个品牌的映射关键词见仓库根目录 [BRAND_ICONS.md](BRAND_ICONS.md)，并随 APK 打包在 `app/src/main/assets/licenses/BRAND_ICONS.md`。

品牌图标规则：已安装 App 图标优先；未安装时使用内置品牌图标（本地关键字匹配，不联网）；仍未命中时回退到分类线性图标，最后是品牌色字母。**没有从竞品 APK、竞品截图或来源不明的素材中提取或复制任何图标、字体、图片、文案或代码。**

对应的字体、图标、许可证和来源说明随 APK 打包在 `res/font/`、`res/drawable*` 与 `assets/licenses/` 中。
