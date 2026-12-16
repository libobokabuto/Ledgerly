# 简账 · Android 记账 App

Kotlin + Jetpack Compose 的 Android 记账 App。概览、日历、报告、钱包四个 Tab 都已接 Room；记一笔会入库，并同步扣减账户余额。

当前公开版本：**0.12**（versionCode 6，GitHub Release tag `0.12`）。

- **Android App**：`app/`，Kotlin + Compose
- **HTML 设计原型**：`android/`，完整四屏视觉稿，见文末

## 项目文档

- [ROADMAP.md](ROADMAP.md)：版本计划、0.12 发布记录与后续计划
- [DECISIONS.md](DECISIONS.md)：产品、数据安全、导入、备份、发布的硬约束
- [CHANGELOG.md](CHANGELOG.md)：版本记录
- [MAIN_THREAD.md](MAIN_THREAD.md)：主线 / 执行对话协作方式和提示词
- [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)：内置字体、线性图标、品牌图标与开源许可
- [BRAND_ICONS.md](BRAND_ICONS.md)：内置品牌图标来源、许可与关键字映射

## 运行 App

1. 用 Android Studio 打开本目录
2. 连真机（开 USB 调试）或建一个模拟器
3. 构建：`./gradlew :app:assembleDebug`
4. 安装：`adb install -r app/build/outputs/apk/debug/app-debug.apk`
5. 本地存在 `keystore.properties` 时，debug 也使用 release 签名，便于直接覆盖真机且保留数据；密钥文件和 `keystore/` 不提交

## 下载 / 分享 APK

- 下载：[shouzhang-0.12.apk](https://github.com/libobokabuto/Ledgerly/releases/download/0.12/shouzhang-0.12.apk)（约 10.7 MB；本地产物在 `dist/`，APK 不提交到仓库）
- 校验：[shouzhang-0.12.apk.sha256](dist/shouzhang-0.12.apk.sha256)
- 直接把 APK 发微信 / QQ / 数据线传到手机，允许“安装未知应用”即可
- 同签名的覆盖安装会保留数据；卸载会清空数据，先导出备份
- 本地 debug 与 release 使用同一把签名 key，可互相覆盖；正式分发仍请使用 release APK
- GitHub Release：https://github.com/libobokabuto/Ledgerly/releases/tag/0.12
- 0.11 用户首次升级到 0.12 需手动下载安装一次 APK；0.12 起支持应用内更新检查
- 签名密钥在本地 `keystore/shouzhang-release.jks`（不提交），丢失后无法覆盖更新

## 当前进度

- [x] 新建 Compose 工程，真机跑通
- [x] 概览页：月度收支、预算、账户欠款、随手记、待扣账单、最近记账
- [x] 记一笔弹层：金额、分类、来源 App、付款 / 入账账户、日期、备注
- [x] 收入：支出 / 收入切换，收入增加账户余额
- [x] 账户管理：新增、改名、改类型、改余额、颜色、归档
- [x] 深色主题 + 玻璃导览 + 独立搜索圆
- [x] Room 数据层：账户 / 分类 / 流水 / 订阅 / 预算
- [x] 记一笔真正入库，月合计和最近记账实时更新
- [x] 流水详情、编辑、删除；删除或改金额会回退账户余额
- [x] 全部流水 + 搜索：概览“明细 / 全部”和右下搜索圆都进真实列表
- [x] 清空当前账本，用 4 个空白账户重新开始
- [x] 自定义 App 图标：自适应图标 + 单色图标 + 通知图标
- [x] 数据备份：JSON 导出 / 导入，导入前预览并确认覆盖
- [x] 日历：按月聚合每天支出、选日看流水、订阅到期圆点
- [x] 报告：月 / 年切换、分类环图、6 / 12 个月趋势、商户排行
- [x] 钱包：净资产、资产 / 欠款分组、余额随记账联动
- [x] 设置页：通知权限、周期账单、汇率、数据、外观、体验、关于
- [x] 每月预算设置，概览 / 报告实时更新
- [x] 分类管理：支出 / 收入分类增删改，内置奖金 / 退款 / 理财 / 其他收入
- [x] 周期账单：新增、编辑、删除、日期选择
- [x] 周期账单到期自动记一笔支出并顺延下次扣款
- [x] 转账：账户之间移动余额，不计收支
- [x] 账户详情：点账户看余额和流水 / 转账
- [x] 真实 App 图标：已安装的支付宝、微信、麦当劳、Telegram 等直接读取
- [x] Haze 真实背景模糊（底部导览）
- [x] 隐藏金额（全部显示为 ••••）和 OLED 纯黑背景
- [x] 桌面“记一笔”小组件，点一下直接打开记一笔
- [x] 正式签名 Release APK
- [x] 支付宝 / 微信账单导入：CSV、ZIP、XLSX、微信 ZIP 密码、预览、去重、自动分类
- [x] 记账 / 编辑流水可选择交易日期，报表、日历和预算按交易日期统计
- [x] 删除流水后 Snackbar“撤销”，恢复流水并按 `affectsBalance` 恢复账户余额
- [x] 周期账单可选扣款账户和分类，自动入账使用订阅自身引用，旧数据迁移自动修正失效引用
- [x] 导入预览显示“疑似与手工记录重复 N 条”，列出候选手工流水，逐条选择跳过或仍然导入
- [x] 本地自动备份：SAF 文件夹、每天 / 每周、保留最近 N 份、可选密码加密、失败提示
- [x] 0.12 视觉地基：内置 Noto Sans SC / Nunito 字体、统一字号层级与设计 token、票根卡片（横 / 纵）、MerchantIcon 兜底、低饱和分类色、顶部环境渐变（OLED 纯黑关闭）
- [x] 0.12 钱包、账户详情与记一笔视觉升级：银行卡式渐变账户卡与叠卡、转账票根、记一笔弹层重排
- [x] 0.12 概览升级：下一笔待扣票根主视觉与 7 天刻度、已花 / 预算还剩分段条、本周柱图、净资产 / 待扣信息卡、本地洞察
- [x] 0.12 报告升级：月 / 年摘要与同期对比、预算与每日可花、6 / 12 个月柱图与预计斜纹、多色分类环图、商户排行、本地洞察
- [x] 0.12 应用内更新检查：启动时检查 GitHub Release，提示“发现 0.12”，下载 APK 并校验 SHA-256，调起系统安装器由用户确认覆盖安装
- [x] 0.12 图标、品牌与收尾：统一 Tabler 线性图标、114 个内置品牌图标（已安装 App 优先、本地关键字匹配、分类 / 字母兜底）、统一空状态与下一步按钮、轻量动效与 48dp 点击区域、Noto Sans SC 子集裁剪（约 4.2 MB）、记一笔保存按钮固定在底部
- [x] 0.12 正式发布：versionName 0.12 / versionCode 6，tag `0.12`，Release 资产可未登录下载
- [ ] 通知实时自动记账
- [ ] 浅色主题

> 以下 0.12 截图为 0.12 发布版本（versionName 0.12 / versionCode 6）。

![概览](screenshots/0.12-ui-05-final/overview-top.png)

![日历](screenshots/phone-final3-calendar.png)

![报告](screenshots/0.12-ui-05-final/report-month-top.png)

![钱包](screenshots/0.12-ui-05-final/wallet-top.png)

![记一笔](screenshots/0.12-ui-05-final/record-sheet.png)

![来源与付款账户](screenshots/phone-record-source.png)

![来源详情](screenshots/phone-source-detail.png)

![流水详情](screenshots/phone-transaction-detail.png)

![全部流水](screenshots/0.12-ui-05-final/transactions-top.png)

![收入](screenshots/phone-record-income2.png)

![账户管理](screenshots/phone-account-management.png)

![记账设置](screenshots/phone-bookkeeping.png)

![预算](screenshots/phone-budget.png)

![分类管理](screenshots/phone-categories.png)

![转账](screenshots/phone-transfer.png)

![账户详情](screenshots/phone-account-detail.png)

![设置](screenshots/phone-settings.png)

![隐藏金额](screenshots/phone-hidden-amounts.png)

![快捷记账](screenshots/phone-widget-quick.png)

![数据 / 重新开始](screenshots/phone-data.png)

![账单导入](screenshots/phone-import-preview.png)

![微信账单导入](screenshots/phone-import-wechat-preview.png)

![空白账本](screenshots/phone-empty-ledger.png)

![App 图标](screenshots/app-icon.png)

![周期账单](screenshots/0.12-ui-05-final/subscriptions-top.png)

![真实商户图标](screenshots/phone-merchant-icons.png)

## 数据层

- Room + KSP，数据库 `ledger.db`，版本 6（新增 `5→6` 迁移：订阅失效 / 归档引用回退到可用默认值；旧有效订阅不改动）
- 金额用 `Long` 存分；`currency / fxRate / amountBaseMinor` 字段已留，界面先只做人民币
- 首次启动不写示例数据：只有 4 个零余额账户（现金 / 支付宝 / 微信 / 银行卡）和默认分类，没有流水、订阅、预算
- 新增支出会同步扣减账户余额，收入会增加余额；删除或编辑会按差额回退
- 账户余额可直接编辑（不生成流水），信用卡欠款填负数；账户可归档
- `transactions.affectsBalance` 区分余额型流水和导入 / 种子历史记录：手工与周期账单入账为 true，导入与旧种子为 false；删除和撤销都只对 true 的流水回退 / 恢复余额
- WorkManager 每日 09:00 检查订阅：今天到期的自动记支出并顺延，明天到期的只提醒
- 转账单独存 `transfers` 表，只移动余额，不计入收支和报告
- 清空账本会删除流水/订阅/预算，保留分类，换成现金/支付宝/微信/银行卡 4 个零余额账户
- 全部流水页支持按商户、分类、账户搜索
- JSON 备份包含账户、分类、流水、订阅、预算、转账；导入前显示数量，确认后覆盖
- 自动备份写入用户通过 SAF 选择的本地文件夹，保留最近 N 份；可设置密码，整份 JSON 用 PBKDF2-HMAC-SHA256 + AES-256-GCM 加密
- 自动备份密码只以 Android Keystore AES-GCM 密文保存，不写入明文偏好设置；导入加密备份时必须输入密码，旧明文 JSON 仍可导入
- 账单导入支持支付宝 / 微信 CSV、ZIP、XLSX；微信 ZIP 可输入密码\n- 新版默认选中余额最高的账户，账户 chip 直接显示余额，避免“扣错账户”
- 导入先预览：总条数、去重、跳过、收支合计、分类和账户
- 导入用 SHA-256 指纹去重，重复文件再导入会自动跳过
- 导入流水 `affectsBalance = false`：只补历史，不改账户当前余额\n- 手工记账可单独选“消费来源 / 收入来源”和“付款 / 入账账户”；来源写进 `merchant`，详情可看
- 自动分类按商户关键词：瑞幸→咖啡、美团→餐饮、滴滴→交通、京东→购物、房租→居住
- 账户和流水图标优先通过 PackageManager 读取已安装 App；未安装时使用内置品牌图标（本地关键字匹配，不联网），仍未命中时回退分类图标 / 品牌色字母
- 内置 114 个品牌图标（Simple Icons CC0、9 个官方公开素材、1 个 Tabler 图标）与 46 个 Tabler 线性 UI 图标；来源、许可与映射见 `THIRD_PARTY_NOTICES.md`、`BRAND_ICONS.md` 与 `app/src/main/assets/licenses/`
- Noto Sans SC 已裁剪为 GB2312 + App 界面字符子集（约 8.4k 码点，约 4.2 MB；完整可变字体约 17.8 MB），保留可变字重轴；子集外的生僻字回退系统字体
- `app/schemas/` 已导出，后续加字段时按 Room 迁移写
- 自动化测试：`./gradlew :app:testDebugUnitTest` 覆盖金额、日期、余额规则、重复检测、加密和备份编解码；`androidTest` 覆盖 Room `5→6` 迁移、仓库余额 / 撤销 / 自动入账、导入不改余额、疑似去重和完整备份恢复
- AGP 9 + KSP 需要在 `gradle.properties` 打开 `android.disallowKotlinSourceSets=false`

---

# 设计原型（HTML）

一个面向 Android 的记账 App 视觉与交互原型。目标不是复刻参考图的花哨质感，而是保留它的信息密度和重点，同时把界面做“安静”：深色底、单一主色、少阴影，毛玻璃只用在底部导航和弹层上。

- 画布：412 × 915（Pixel 7 逻辑尺寸）
- 技术：纯 HTML + CSS + JS，无构建、无依赖
- 交互：底部四个 Tab + 右侧独立搜索圆、右上角「＋」、随手记、记一笔弹层、保存 Toast

## 先看效果

![四屏预览](screenshots/android-preview.png)

![记一笔](screenshots/android-record.png)

## 怎么打开

直接用 Chrome / Edge 打开：

```
android/index.html
```

> 注意：聊天里发的是静态截图，点它不会切屏；能交互的是 `android/index.html` 这个文件。
> 如果打开后只有概览能点，按 `Ctrl + F5` 强制刷新一次（旧缓存），这个问题已经修了。
>
> 只想拷一个文件、或者发给别人看：用 `android/prototype-standalone.html`。CSS 和 JS 全部内联，单文件双击就能用。

双击即可，不需要装 Node、不需要起服务器。点底部 Tab 切屏，点右上角「＋」或「随手记」里的图标，会弹出记账面板。

想改颜色，打开 `android/styles.css`，最上面的 `:root` 就是整套色板；想改文案/结构，改 `android/index.html`。

## 这一版做了什么

### 1. 概览
- 本月支出 / 收入 / 结余 / 笔数
- 预算进度与剩余
- 余额不足提醒（可点，跳到钱包）
- 随手记：咖啡、餐饮、交通、购物，点一下带入金额
- 待扣账单：明天要扣的订阅、本月还要扣多少
- 最近记账

### 2. 日历
- 月历 + 每天的小额数字
- 今天高亮
- 小圆点 = 当天有周期账单
- 选中日期的流水
- 明天的待扣账单

### 3. 报告
- 月 / 年切换
- 支出、收入、结余、日均
- 预算使用情况
- 分类占比环图
- 近 6 个月支出/收入柱状图
- 商户排行

### 4. 钱包
- 净资产
- 资产账户（银行卡、支付宝、微信、虚拟卡）
- 信用与欠款（信用卡、花呗）
- 多币种折算提示

### 5. 记一笔
- 金额、分类、账户、日期、备注
- 保存后 Toast 反馈（原型不落库）

## 设计上的取舍

参考图（你发的两批）信息很全，但视觉层叠很多：票根缺口、纸纹、扇形卡堆、印章、斜纹、满屏渐变。这些在 iOS 设计稿里很好看，落到 Android 上会有三个问题：

1. 实现成本高：每个特殊形状都要自定义绘制，Compose 里能用 Canvas 做，但维护成本高。
2. 小屏幕上更花：多层半透明 + 大量圆角，阅读负担重。
3. 和 Android 的习惯不一致：Material 的导航、弹层、触控反馈更直接。

所以这版只保留四样东西：

- **大数字**：金额是主角，层级靠字号而不是靠装饰。
- **一个主色**：克制的中蓝 `#5B8DEF`，只用在当前 Tab、文字链接和正向数字；警示用琥珀色，欠款用珊瑚红。
- **深色卡片**：背景 `#0A0E0C`，卡片 `#141917`，1px 很淡的白边 + 18px 圆角，靠留白分组。
- **玻璃导览**：底部是黑色玻璃胶囊 + 右侧独立搜索圆，四个入口；当前项是蓝色图标 + 一圈很淡的玻璃底，没有彩色大按钮。`backdrop-filter: blur(30px)`，内容从它下面滚过去。

> 这是浏览器里的实现。Android 也能做毛玻璃，只是原生没有 CSS 的 `backdrop-filter` 这一行：可以用 `RenderEffect`（Android 12+）、[BlurView](https://github.com/Dimezis/BlurView) 或 Compose 的 [Haze](https://github.com/chrisbanes/haze) 对背后的内容做模糊；WebView/PWA 则直接支持 `backdrop-filter`。只给 66px 高的导航用，性能可控；全屏用会掉帧。

设计 token 都在 `android/styles.css` 的 `:root` 和 `html[data-theme="dark"]` 里，改一处就能整体换色。

## 做成真的 Android App，需要什么技术

推荐路线：**Kotlin + Jetpack Compose + Room**。

| 层 | 选型 | 作用 |
| --- | --- | --- |
| 语言 | Kotlin | Android 官方语言 |
| UI | Jetpack Compose + Material 3 | 声明式 UI，和这个原型的卡片结构很接近 |
| 导航 | Navigation Compose | 四个 Tab + 详情页 |
| 本地数据库 | Room（SQLite） | 流水、账户、分类、订阅、预算 |
| 偏好设置 | DataStore | 主题、默认账户、提醒时间 |
| 后台任务 | WorkManager + AlarmManager | 周期账单提醒、每日汇总 |
| 图表 | Vico，或 Compose Canvas 自己画 | 柱状图、环图 |
| 依赖注入 | Hilt（前期可以不用） | 项目变大后再加 |
| 安全 | BiometricPrompt + SQLCipher | 应用锁、数据库加密 |
| 日期 | kotlinx-datetime / java.time | 周期计算、时区、月末 |

数据模型先想清楚这 6 个：

```
Account        账户（现金/储蓄卡/信用卡/支付宝/微信/虚拟卡）
Category       分类（餐饮/交通/居住/购物/娱乐…）
Transaction    流水（金额、币种、账户、分类、时间、备注、来源）
Subscription   周期账单（金额、币种、周期规则、锚点日期、下次扣款）
Budget         预算（按月/按分类）
FxRate         汇率快照（记录交易日汇率，不要用今天汇率算历史）
```

两个关键点：

1. **金额用整数存最小单位**（分），不要用浮点数。多币种要同时存原币金额、币种、折算金额、汇率快照。
2. **周期账单不要只存“下次扣款日”**。存“锚点日期 + 周期规则”，每次实时算下一次；否则遇到月末、闰年、时区、试用转正就会错。

## 电脑上装什么软件

### 现在看这个原型
- **VS Code**（免费）：改 HTML/CSS/JS。
- **Chrome 或 Edge**：直接打开 `index.html` 预览。
- 可选：VS Code 装 `Live Server` 插件，保存后自动刷新。

### 做真正的 Android App
- **Android Studio**（免费，必装）
  - 自带 Android SDK、模拟器、Compose Preview、Logcat、布局检查器。
  - Windows 10/11 64 位；建议 16GB 内存（最低 8GB）；至少 10GB 空闲硬盘；需要在 BIOS 打开虚拟化（WHPX/Hyper-V），模拟器才跑得动。
  - JDK 已自带，不用单独装 Java。
- **一台 Android 手机**（强烈建议）
  - 设置 → 关于手机 → 连点版本号 7 次，打开开发者选项；
  - 打开 USB 调试，用数据线连电脑，Android Studio 直接 Run。
  - 模拟器卡的话，真机是最省时间的。
- 可选：**Git**（版本管理）、**Figma**（画细节）、**scrcpy**（电脑投屏控制手机）。

如果以后想同时上 iOS，可以换 **Flutter**（Dart）。但“自动读取支付”这件事本身是 Android 独有的系统能力，Flutter 最后也要写 Kotlin 原生插件，所以只做 Android 的话，原生更直接。

## 能不能自动读取我每天的开销并记账？

结论先说：**能做到“半自动”，做不到可靠的全自动。**

Android 上每款 App 的数据是隔离的，系统没有开放“读取所有支付流水”的接口。常见方案和真实限制：

| 方案 | 能拿到什么 | 限制 |
| --- | --- | --- |
| 通知监听 `NotificationListenerService` | 微信/支付宝/银行 App 的支付通知，解析金额、商户、时间 | 需要用户手动授予“通知使用权”；通知文案会变；关掉通知就抓不到；可能重复 |
| 短信解析 `READ_SMS` | 银行扣款短信 | Google Play 对短信权限限制极严；国内商店要说明用途；Android 高版本收窄 |
| 无障碍服务 `AccessibilityService` | 读取屏幕上的支付页面 | 能力最强，但风险最高，应用商店基本不欢迎，不建议 |
| 账单导入 | 支付宝/微信导出的 CSV、邮箱账单、银行流水 | 最稳、最合规，但不是实时 |
| 银行/支付开放 API | 官方流水 | 个人开发者基本申请不到，需要企业资质 |
| 手动快捷记账 | 桌面小组件、通知栏、分享菜单、快捷设置磁贴 | 最可靠，但需要用户动手 |

实际产品里比较靠谱的做法是：

1. 用**通知监听**抓支付通知；
2. 用规则库解析（哪个 App、什么文案、金额正则、商户名）；
3. 解析结果先进入**“待确认”列表**，不要直接入账；
4. 用户确认后写入流水；
5. 抓不到的，用**桌面小组件/快捷方式**手动补。

这样准确率和体验都能接受，也不会因为一条误识别把账做乱。

另外三点要提前想：

- **隐私**：财务数据敏感。默认本地存储，数据库加密，不上传；上架要有隐私政策，明确说明通知/短信权限的用途。
- **商店审核**：Google Play 对短信、无障碍权限非常严格；国内商店也要报备权限。只想自己用/侧载，通知监听方案是可行的。
- **iOS**：系统不允许读其他 App 的通知，自动记账基本只能靠导入或手动。所以这个功能天生是 Android 优势。

## 建议的下一步

不要一上来做自动记账。顺序反过来：

1. 手动记账 + 账户 + 分类 + 流水列表（先把数据模型跑通）
2. 月度概览 + 预算 + 日历
3. 周期账单 + 提醒
4. 报告 + 导出/备份
5. 最后再试通知监听，做成“待确认”而不是直接入账

这个原型就是第 1～4 步的界面底稿。确认视觉方向后，下一步可以在 Android Studio 里建 Kotlin + Compose 工程，先做“流水列表 + 记一笔 + Room 落库”这一条最小闭环。

## 目录

```
android/
  index.html      原型结构
  styles.css      设计 token + 全部样式
  app.js          切屏、日历、记账弹层
  prototype-standalone.html   单文件版（CSS/JS 内联，方便转发）
screenshots/
  android-preview.png   四屏预览
  android-record.png    记一笔
  android-*.png         单屏
prototype/        更早的一版 iOS 风草稿（可忽略）
reference/        你给的参考图
```
