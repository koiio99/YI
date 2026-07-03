# 「宜」Android Live Wallpaper 开发规格

给未来的 Android 开发者。此文档独立于 Web 端,任何 Kotlin 开发者可以按此实现。

---

## 一、目标

一个 Android App,提供 **Live Wallpaper 服务**,用户设为锁屏壁纸后:
- 锁屏显示当日签(干支 + flag + 宜/忌 + 时辰 + 落款印章)
- 每天 00:00 自动切换到新签
- 签有微微的绳子摆动(每 15 秒一个来回)
- 用户点亮屏幕时,签会有一个"垂下"入场动画(0.6 秒)

App 内还有:
- 抽签/看今日(同 Web 版今日页)
- 验签(同 Web 版)
- 签簿(同 Web 版)
- 设置(是否启用摆动、字号)

---

## 二、技术栈建议

- **Kotlin** + **Jetpack Compose**(主 App UI)
- **WallpaperService**(Live Wallpaper 核心)
- **Canvas API + Paint**(壁纸绘制)
- **WorkManager**(每天 00:00 触发更新)
- **DataStore**(本地存储验签记录)
- **Retrofit**(可选,调后端 API;不调也可以完全离线)

最低支持:Android 8.0(API 26)

---

## 三、核心模块

### 3.1 签生成算法

**必须与 Web 端完全一致**,同一天在 Web/Android 生成的签必须相同。

参考文件:
- `workers/src/date.ts`(干支 + 日种子 + mulberry32 伪随机)
- `workers/src/sign.ts`(签生成)
- `workers/src/lexicon.ts`(词库)

用 Kotlin 重写。关键点:
- `mulberry32` 伪随机必须用**无符号 32 位运算**(Kotlin `UInt` 或 bit tricks)
- 干支基准日:1900-01-31

### 3.2 Live Wallpaper Service

```kotlin
class YiWallpaperService : WallpaperService() {
    override fun onCreateEngine() = YiEngine()

    inner class YiEngine : Engine() {
        // 每 15 秒重绘一次(用于绳子摆动动画)
        // 每天 00:00 检查是否需要切换签
        // 用 Canvas 绘制签
    }
}
```

在 `AndroidManifest.xml` 声明:
```xml
<service
    android:name=".YiWallpaperService"
    android:label="宜 · 每日一签"
    android:permission="android.permission.BIND_WALLPAPER">
    <intent-filter>
        <action android:name="android.service.wallpaper.WallpaperService" />
    </intent-filter>
    <meta-data
        android:name="android.service.wallpaper"
        android:resource="@xml/yi_wallpaper" />
</service>
```

### 3.3 签的绘制(Canvas)

**布局**(以 1080×2400 为例):
- 顶部 480px 留空(给系统时间)
- 签本体:居中,宽 720px,高 1440px
- 底部 480px 留空

**签内布局**(参考 Web 版 `TalismanSlip.css`):
- 双层纸边(外深内浅)
- 顶部两个挂孔(黑色小圆)
- 右起 4 列:干支 / flag / 宜 / 忌
- 底部横条:吉时 | 凶时(带朱砂纵向分隔线)
- 落款印章:朱砂方章,微旋转 -4 度

**颜色**(与 Web 一致):
```kotlin
val Paper = Color(0xFFEDE1C7)
val PaperEdge = Color(0xFFB39A6C)
val PaperDeep = Color(0xFFE0D2B3)
val Ink = Color(0xFF1A1512)
val InkSoft = Color(0xFF45372E)
val InkFaint = Color(0xFF85705C)
val Vermilion = Color(0xFFA82920)
val VermilionInk = Color(0xFF8C2018)
val Rope = Color(0xFF6E5537)
```

**字体**(assets 里打包):
- 主宋体:`fonts/NotoSerifSC-Regular.otf` + `NotoSerifSC-Medium.otf`
- 手写楷体:`fonts/MaShanZheng-Regular.ttf`
- 印章字:`fonts/ZCOOLXiaoWei-Regular.ttf`

**中文竖排绘制**(Canvas 不直接支持,需要手动逐字):
```kotlin
fun drawVerticalText(
    canvas: Canvas,
    text: String,
    x: Float, // 列的水平位置
    y: Float, // 起始垂直位置
    paint: Paint,
    lineSpacing: Float
) {
    text.forEachIndexed { i, ch ->
        canvas.drawText(ch.toString(), x, y + i * lineSpacing, paint)
    }
}
```

### 3.4 每日更新调度

```kotlin
// 在 App 启动时注册,设备重启后由 BOOT_COMPLETED 广播重新注册
val updateRequest = PeriodicWorkRequestBuilder<UpdateWallpaperWorker>(1, TimeUnit.DAYS)
    .setInitialDelay(computeDelayToNextMidnight(), TimeUnit.MILLISECONDS)
    .build()

WorkManager.getInstance(context).enqueueUniquePeriodicWork(
    "yi_daily_update",
    ExistingPeriodicWorkPolicy.UPDATE,
    updateRequest
)
```

Worker 实现:
```kotlin
class UpdateWallpaperWorker(...) : CoroutineWorker(...) {
    override suspend fun doWork(): Result {
        // 通知 WallpaperService 刷新
        // 或者直接由 WallpaperService 内部的时间判断触发
        return Result.success()
    }
}
```

### 3.5 微动效(可选,加分项)

- **绳子摆动**:每 15 秒左右轻微摇摆 ±0.5 度(SinCurve 插值)
- **点亮唤醒动画**:onSurfaceChanged 时播 0.6s 的 slipDown 入场
- **朱砂渐深**:深夜(22:00 后)印章饱和度略高,营造"夜色浓"感

---

## 四、后端对接(可选)

**如果完全离线**:算法内置,不依赖网络,永远能出签。

**如果对接后端**:
- API 基础:`https://yi-api.xxx.workers.dev`
- 获取今日签:`GET /today` → JSON
- 用途:后续加"个性化词库"、"用户群组签"等功能

---

## 五、验签数据存储

用 **DataStore**(推荐)或 Room:

```kotlin
// 键:验签的日期 key(YYYY-MM-DD)
// 值:JSON 序列化的 VerifyRecord
{
  "dateKey": "2026-07-03",
  "score": 72,
  "note": "打开购物车果然翻车",
  "verifiedAt": 1719985234567
}
```

跨设备同步:
- 一期:不做,本地存储
- 二期:Google Drive 备份或 Firebase Sync
- 三期:自建账号系统(需要后端扩展)

---

## 六、上架 Google Play

### 6.1 准备
- **Google Play Developer 账号**:$25 一次性,用你的信用卡在 https://play.google.com/console 注册
- **应用截图**:至少 2 张,建议 4-8 张(手机 + 平板尺寸)
- **应用描述**:80 字短描述 + 4000 字详细描述(中英文)
- **图标**:512x512 PNG(可用 `public/icon-512.svg` 转)
- **隐私政策 URL**:必需,可以放在你的官网

### 6.2 提交
- Play Console → 创建应用
- 上传 AAB(Android App Bundle,由 Android Studio 打包生成)
- 填写商店信息
- 提交审核(通常 1-3 天)

---

## 七、时间估算

**独立开发者(有 Android 经验)**:
- Live Wallpaper 核心:2 周
- 主 App(今日/验签/签簿/设置):2 周
- 打磨 + 上架:1 周
- **合计:5 周**

**报价参考**(找外包)**:
- 完整交付上架:¥15,000 - ¥30,000
- 后续每月维护:¥1,500(响应 bug + 版本升级)

---

## 八、和 Web 端的一致性保证

必须保证:
1. **同一天生成的签在 Web/Android 完全一致**(用相同的种子和算法)
2. **视觉设计与 Web 版一致**(颜色/字体/布局)
3. **验签打分逻辑一致**(≥90 神算 / ≥75 甚准 / ≥60 尚可 / ≥40 半中 / ≥20 略偏 / else 走眼)

---

## 附:交付给开发者的核心文件

- `/src/data/lexicon.ts` — 词库源(直接翻译成 Kotlin 常量)
- `/src/utils/date.ts` — 干支 + 种子算法
- `/src/utils/sign.ts` — 签生成
- `/src/components/TalismanSlip.css` — 视觉规范(颜色/尺寸/字距)
- `/src/styles/tokens.css` — 设计 tokens
- `/public/icon-*.svg` — 图标

打包后交给开发者(建议 GitHub 私有仓库共享)。
