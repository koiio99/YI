# 「宜」Android · 从零到 Google Play 全流程

给完全不懂 Android 开发的产品所有者。跟着做，一天内可以有一个能装到手机上的 APK。

---

## 一、准备（30 分钟）

### 1.1 装 JDK
Android Studio 自带,不用单独装。

### 1.2 装 Android Studio
- 网址:https://developer.android.com/studio
- Mac / Windows / Linux 都有
- 下载文件约 1GB
- 安装过程一路"下一步",默认设置就行
- 首次启动会下载 Android SDK,约 3-5GB,慢慢等
- 出现"欢迎屏"就算装完

### 1.3(可选)装 Android 手机模拟器
在 Android Studio 里:
- Tools → Device Manager
- 点"Create Device"
- 选 Pixel 7 → API 34 → 下载 → 完成
- 之后可以在电脑上模拟一台安卓手机

**如果你有真机**,更好:
- 手机打开"开发者选项"(设置 → 关于手机 → 版本号连点 7 下)
- 打开"USB 调试"
- 数据线连电脑

---

## 二、打开项目(5 分钟)

1. 启动 Android Studio
2. 点"Open"
3. 选择 **`session28bcbb28388a4907aa/android`** 文件夹(不是根目录!)
4. Android Studio 会自动开始"同步 Gradle"
5. 第一次同步需要下载依赖,约 5-15 分钟(慢的话喝杯咖啡)
6. 底部状态栏出现绿色小勾就是同步完成

**如果同步失败**:
- 常见原因:网络访问不到 Google Maven
- 解决:在 `gradle.properties` 里加代理或用国内镜像(参考文末"疑难杂症")

---

## 三、真机 / 模拟器上运行(5 分钟)

1. 顶部工具栏中间,选择你的设备(下拉菜单)
2. 点绿色三角形 ▶(或按 Shift+F10)
3. 首次编译需要 2-3 分钟
4. 成功后手机上出现"宜"App,自动打开

现在你可以:
- **今日签**:看今天的签
- **验签**:选最准 + 最扯
- **签簿**:看近 21 天
- 点"设为锁屏壁纸" → 弹出系统选择器 → 确认

---

## 四、打包正式 APK / AAB(15 分钟)

### 4.1 生成签名密钥(只做一次)

1. Android Studio 顶部菜单:Build → Generate Signed App Bundle / APK
2. 选"Android App Bundle"(**上架 Google Play 必须用 AAB**)
3. 点"Create new..."生成新密钥
4. 填写:
   - Key store path:选一个安全的地方(**要备份!丢了就没法更新 App**)
   - Password:设一个密码,记下来
   - Alias:随便填(如 yi-key)
   - Validity(years):25
   - Certificate 里 First and Last Name:你的名字或公司名
   - 其他可留空
5. 点 OK

### 4.2 打包

1. 选 release
2. 点 Finish
3. 等 3-5 分钟
4. 完成后右下角弹出通知,点"locate"能找到 .aab 文件

**如果只是想装到手机试试(不上架)**:
- 上面第 2 步选"APK" 而不是"AAB"
- .apk 文件直接发给朋友,他们可以点开安装(需允许"未知来源安装")

---

## 五、上架 Google Play(2-3 小时首次+审核 1-3 天)

### 5.1 注册开发者账号
- 网址:https://play.google.com/console
- $25 一次性(信用卡)
- 验证身份:护照/身份证 + 地址证明
- 审核 24-48 小时

### 5.2 创建应用
1. 进入 Play Console → 创建应用
2. 应用名:宜
3. 语言:简体中文
4. 应用/游戏:应用
5. 免费或付费:免费(先)
6. 声明:全部打勾

### 5.3 准备素材(最耗时)
- **应用图标**:512×512 PNG(从 `res/mipmap-xxxhdpi` 导出,或让设计师做)
- **横幅图**:1024×500 PNG(店铺封面)
- **截图**:至少 2 张手机截图(在模拟器里截图最方便,今日/验签/签簿各一张)
- **应用描述**:80 字短描述 + 4000 字详情
- **隐私政策 URL**:必需(可以在 GitHub 免费发一个 markdown)

参考文案:
> **短描述(80 字)**
> 每天一张竖签,悬于锁屏。宜什么,忌什么,一签一验,慢半拍生活。
>
> **详细描述**
> 不打扰,不推送,只在你解锁那一瞬出现。
> 每天早上,一张竖版签条悬挂在你的锁屏上——干支、宜、忌、时辰,一签一日。
>
> 「宜」的三个原则:
> · 一天一签,不多
> · 不追踪、不广告、无账号
> · 完全离线,数据只在你手机
>
> 睡前打开验签,选一条最准、一条最扯,给这一天一个结语。

### 5.4 上传 AAB
1. Play Console → 生产 → 创建新版
2. 上传第四步生成的 .aab
3. 填版本更新说明
4. 保存 → 提交审核

### 5.5 审核
- 通常 1-3 天
- 首次审核较严,可能会要求补充材料
- 通过后自动上架,全球用户可搜索到

---

## 六、常见疑难

### Q1:Gradle 同步失败,提示网络错误
在 `android/gradle.properties` 加入:
```properties
systemProp.https.proxyHost=你的代理主机
systemProp.https.proxyPort=你的代理端口
```
或者换用国内镜像(阿里云):在 `settings.gradle.kts` 的 `repositories { }` 里加:
```kotlin
maven { url = uri("https://maven.aliyun.com/repository/google") }
maven { url = uri("https://maven.aliyun.com/repository/central") }
```

### Q2:霞鹜文楷字体没生效
MVP 版用系统 Serif。想要霞鹜文楷:
1. 下载 https://github.com/lxgw/LxgwWenKai/releases
2. 把 `LXGWWenKai-Regular.ttf` 放到 `app/src/main/assets/fonts/`
3. 重新编译

### Q3:装到手机后 "设为壁纸" 点了没反应
- 检查设置里的"默认壁纸应用"权限
- 部分 ROM(小米/华为)对第三方 Live Wallpaper 有限制,需要手动到"个性化"里选择

### Q4:锁屏没每天自动换
- 检查手机是否"允许后台运行"你的 App
- 部分 ROM 会杀后台,建议在"电池优化"里把「宜」加入白名单

### Q5:上架被拒
最常见原因:
- 缺隐私政策 URL
- 应用截图不够
- 目标 API 版本太低(本项目已用 34,没问题)
按提示补充即可,重新提交。

---

## 七、后续维护

### 更新词库
1. 修改 `app/src/main/java/com/yi/app/data/Lexicon.kt`
2. 版本号在 `app/build.gradle.kts` 里 versionCode + 1
3. 打包新 AAB
4. Play Console → 上传 → 提交审核

### 修 bug 上线
同上流程。每次修改 versionCode 必须递增。

---

## 完成后你会有什么

- ✅ 一个真正的 Android App 在 Google Play 上架
- ✅ 用户可以搜"宜"下载
- ✅ 装完设为锁屏壁纸,每天早上一张新签
- ✅ 支持验签/签簿功能
- ✅ 完全离线,不依赖服务器(除非将来做同步)

**祝上架顺利。**
