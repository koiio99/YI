# 用 GitHub Actions 云端打包 APK · 零门槛版

**你的电脑不需要装任何 Android 相关的东西**。
GitHub 服务器帮你编译,你只下载最终的 APK 文件装到手机。

---

## 前置准备(30 分钟一次性)

### 1. 注册 GitHub 账号(免费)
- 打开 https://github.com
- 右上角 "Sign up"
- 填邮箱 + 密码 + 用户名(建议英文,如 `koiio`)
- 邮箱验证一下就完成

### 2. 装 GitHub Desktop(纯图形界面,不需要命令行)
- 打开 https://desktop.github.com
- 下载 Windows 版
- 一路"下一步"安装
- 装完打开,用刚注册的 GitHub 账号登录

---

## 上传代码到 GitHub(5 分钟)

### 步骤 A · 在 GitHub 网页创建仓库
1. 登录 GitHub → 右上角"+"→ **New repository**
2. Repository name:`yi` (随便,别用中文)
3. **选 Private**(私有,不公开你的代码)
4. **不要勾**"Add a README file"(会造成冲突)
5. 点 Create repository

### 步骤 B · 用 GitHub Desktop 上传项目

1. 打开 GitHub Desktop
2. 顶部菜单 File → **Add local repository**
3. 选择 `C:\Users\koiio\Downloads\source-code (11)\` 或者你项目所在的**根目录**
   - **注意:选包含 `android/` `.github/` `src/` 这些顶层文件夹的父目录**
   - **不要**选到 `android` 里面去
4. 会提示"This directory does not appear to be a Git repository", 点 **"create a repository"**
5. 弹窗里 Name 填 `yi`, 点 **Create Repository**
6. 顶部按 **Publish repository** 按钮
7. 弹窗里:
   - Name: `yi`
   - **勾选 "Keep this code private"**
   - 点 **Publish Repository**

上传完成。你去 GitHub 网页刷新,能看到你的 `yi` 仓库里所有代码。

---

## 触发云端打包(1 分钟)

### 步骤 C · 手动跑一次 Actions

1. 打开你的 GitHub 仓库网页(应该是 `https://github.com/你的用户名/yi`)
2. 点顶部 **Actions** 标签
3. 左侧应该能看到 **Build Android APK** 这个 workflow
4. 点它 → 右侧点 **Run workflow** 按钮(灰色下拉,选 main 分支)→ 绿色 Run workflow

**等 8-15 分钟**(第一次比较慢,要下载所有 Android 依赖)。

Actions 面板会显示进度:
- 🟡 黄色转圈 = 正在跑
- ✅ 绿色勾 = 成功
- ❌ 红色叉 = 失败(点进去看日志)

---

## 下载 APK(1 分钟)

1. 打开刚才跑成功的那次运行(Actions 里点最上面那条)
2. 页面**最下方** Artifacts 区域,有个 **yi-debug-apk**
3. 点它 → 会下载一个 zip
4. 解压 zip,里面是 `app-debug.apk`
5. **传到手机**:
   - 微信"文件传输助手"发给自己
   - 或者 QQ 邮箱附件
   - 或者用数据线拷贝
6. 手机上点 apk 文件 → 授权"未知来源安装"→ 装上

打开 App,就是「宜」了。

---

## 以后修改代码

### 场景 A · 我(Claude)改了代码
1. 我告诉你哪些文件变了
2. 你在 GitHub Desktop 里会看到红色/绿色的变化
3. 底部 Summary 填一句话(比如"修 bug")
4. 点 **Commit to main**
5. 点顶部 **Push origin**
6. 等 8-15 分钟,Actions 自动跑,产出新 APK

### 场景 B · 你自己改词库
1. 用记事本打开 `android/app/src/main/java/com/yi/app/data/Lexicon.kt`
2. 改里面的宜/忌字符串
3. 保存
4. GitHub Desktop 里 Commit + Push
5. 等 15 分钟拿新 APK

---

## 打包 Release 版(给别人装或上架 Google Play)

Debug 版每次都会重签名,不能升级只能覆盖装。想给朋友装或上架 Google Play 需要 Release 版:

1. GitHub 仓库 → Actions → **Build Release APK** workflow
2. 点 Run workflow
3. 拿到 `yi-release-unsigned-apk`

**但是未签名的 APK 不能直接装**。需要签名:
- 简单方案:让 GitHub Actions 帮你签(用 secrets 存 keystore,较复杂)
- 或者:找一个 Android 开发者花 100 块帮你签一下

**上架 Google Play** 需要正式签名的 AAB,那时候再说。

---

## 常见问题

### Q: GitHub 打不开
中国大陆访问 GitHub 有时慢。解决:
- 用 VPN
- 或者换 Gitee(gitee.com,国内 GitHub 替代,也有 Gitee Go 自动构建)

### Q: Actions 里跑失败
点进去看日志,红字给我截图。常见失败原因:
- `gradle-wrapper.jar` 缺失 → workflow 里已经自动补,不用管
- 依赖下载超时 → 重跑一次(Actions → Re-run all jobs)

### Q: 每月免费额度够用吗?
GitHub Actions 免费用户每月 2000 分钟。每次打包 8-15 分钟,可以打 130+ 次。**普通使用绝对够**。

### Q: APK 安装后打开闪退
- 手机版本太老(需要 Android 8.0 及以上)
- 或者 APK 打包出问题 → 把 Actions 日志给我

---

## 我推荐的日常节奏

1. 你把 GitHub 仓库地址给我(private repo 需要给我 collaborator 权限, 或者直接 public)
2. 我以后改代码,直接 push,你收邮件通知
3. Actions 自动跑,10 分钟后你去下 APK
4. 装到手机看效果

**完全绕开 Android Studio 和阿里内网。**
