# 「宜」部署手把手指南

给完全不懂代码的产品所有者。跟着做,90 分钟内可以让**全世界访问的正式版**上线。

---

## 一、你要准备的东西

1. **一台电脑**(Mac / Windows / Linux 都行)
2. **一个手机号 + 一个邮箱**(建议 Gmail,后续注册海外服务用得到)
3. **一张能付美元的信用卡**(可选:后期买域名或升级付费才用得到,前期完全免费)
4. **90 分钟时间**

---

## 二、要注册的 3 个免费账号

按顺序注册。全部免费。你注册时把用户名/密码记在自己的密码本里(推荐 1Password 或系统自带的钥匙串)。

### 账号 1 · GitHub(代码托管)

- **网址**:https://github.com
- **作用**:代码的"仓库",Vercel 从这里拉代码自动部署
- **注册**:邮箱 + 密码 + 用户名(建议用你的英文名)
- **免费额度**:私有仓库无限,永久免费

### 账号 2 · Vercel(前端部署)

- **网址**:https://vercel.com
- **作用**:把 Web 版部署到全世界能访问的 URL
- **注册**:点"Sign up with GitHub" → 直接用 GitHub 账号登录(推荐)
- **免费额度**:每月 100GB 流量,每月 6000 次部署。**大概可以支撑几万用户**

### 账号 3 · Cloudflare(后端 API + CDN)

- **网址**:https://cloudflare.com
- **作用**:后端 API 的运行环境(Workers),免费额度极其大方
- **注册**:邮箱 + 密码
- **免费额度**:每天 10 万次 API 请求。**大概可以支撑 3000 日活用户**

---

## 三、上传代码到 GitHub

### 3.1 创建仓库
1. 登录 GitHub
2. 右上角"+" → New repository
3. Repository name:`yi`
4. **勾选 Private**(不公开源码)
5. 点 Create repository

### 3.2 上传代码(两种方式,选一种)

**方式 A · 命令行(推荐,一次配置永久简单)**

在电脑打开终端(Mac:command+空格搜"终端";Windows:PowerShell),进入项目根目录后执行:

```bash
git init
git add .
git commit -m "首次提交"
git branch -M main
git remote add origin https://github.com/你的用户名/yi.git
git push -u origin main
```

第一次会让你输入 GitHub 账号密码(密码用 Personal Access Token,GitHub 设置页面生成)。

**方式 B · GitHub Desktop(纯图形界面,更适合新手)**

1. 下载 GitHub Desktop:https://desktop.github.com
2. 登录你的 GitHub 账号
3. File → Add local repository → 选中项目文件夹
4. 提交信息填"首次提交" → Commit to main
5. 点右上角"Publish repository"

---

## 四、部署前端到 Vercel

### 4.1 导入项目
1. 登录 Vercel
2. 首页点"Add New" → Project
3. 找到你刚上传的 `yi` 仓库,点 Import
4. Framework Preset:自动识别为 **Vite**
5. Root Directory:保持默认(项目根目录)
6. Build Command / Output Directory:保持默认
7. 点 **Deploy**

### 4.2 等待部署
- 首次约 2-3 分钟
- 部署成功后,你会得到一个 URL,类似:`https://yi-xxxx.vercel.app`

### 4.3 手机测试
- 用手机浏览器打开这个 URL
- 应该能看到今日签
- **iPhone**:Safari 分享按钮 → "添加到主屏幕" → 图标是朱砂"宜"字
- **Android**:Chrome 菜单 → "添加到主屏幕" 或 "安装应用"

从此,你手机主屏上就有一个"宜" App 了。

### 4.4 (可选)绑定自己的域名
- 在阿里云/腾讯云买个域名,10-50 元/年
- Vercel 项目 → Settings → Domains → 添加域名
- 按提示改 DNS 解析
- 从此可以用 `yi.yourdomain.com` 访问

---

## 五、部署后端 API 到 Cloudflare Workers

### 5.1 安装 Wrangler(Cloudflare 的部署工具)

在电脑终端里(需要先装 Node.js,https://nodejs.org 一键装):

```bash
npm install -g wrangler
```

### 5.2 登录 Cloudflare

```bash
cd 项目根目录/workers
wrangler login
```

浏览器会弹出授权页,点"Allow"。

### 5.3 部署

```bash
wrangler deploy
```

部署完成后,你会得到一个 URL,类似:`https://yi-api.你的用户名.workers.dev`

### 5.4 测试

打开浏览器访问:`https://yi-api.xxx.workers.dev/today`
应该返回 JSON,内容是今日签的数据。

### 5.5 让前端调用后端 API(可选)

目前前端是自己生成签(离线也能用)。如果想改成调后端 API:
- 让开发者(或者我)改一下 `src/utils/sign.ts`,加个 fetch 逻辑
- 现阶段其实不改也没关系,前后端算法完全一致,签一样

---

## 六、日常维护

### 6.1 更新词库(添加新的"宜""忌")
1. 编辑 `src/data/lexicon.ts` 和 `workers/src/lexicon.ts`(两处保持同步)
2. 前端:上传到 GitHub,Vercel 自动重新部署
3. 后端:在 `workers/` 目录跑 `wrangler deploy`

### 6.2 查看用户量
- Vercel:项目 → Analytics(免费版有基础流量数据)
- Cloudflare:Workers → 你的 worker → 查看请求数

### 6.3 域名和账单
- 每个月月初你会收到 Vercel 和 Cloudflare 的邮件(免费用户也发,告诉你用量)
- **只要不主动升级,永远不会自动扣款**

---

## 七、常见问题

### Q: 我一点都不懂代码,能自己做吗?
可以。这份文档的每一步都是"点鼠标",不需要写任何代码。有困难的部分只在"命令行"环节。如果你连命令行都不想碰:
- 方式 B(GitHub Desktop)可以完全避开命令行部署前端
- 后端 Wrangler 部分建议花 200 元找一个开发者帮你一次搞定,以后不用管

### Q: 我买多少域名合适?
- `yi.今日签.com` 之类的域名 20-60 元/年
- 强烈推荐买 `.com` 或 `.cn`
- 不推荐 `.io`/`.ai` 这些(贵且不稳定)

### Q: 用户满了怎么办?
- Vercel 免费额度覆盖大约几万 DAU
- 超过后升级 Pro 计划,$20/月
- Cloudflare Workers 免费 10 万请求/天,超了升级付费,基本用不到

### Q: 我想加订阅付费/微信登录/推送通知怎么办?
- 这些是"功能"层面的开发,需要开发者写代码
- 现有代码结构已经支持扩展
- 找我或者外包开发者,一般每个功能 1-2 周,¥3-8k

---

## 完成之后你会有什么

- ✅ 一个真实的 URL(可以给朋友、投资人、种子用户)
- ✅ 用户可以"添加到主屏"当 App 用
- ✅ 用户可以点"存为壁纸"下载今日签的高清 PNG
- ✅ 后端 API 已就绪,以后原生 App 开发直接对接
- ✅ 零成本运营(每月账单 0 元,前提是流量在免费额度内)

下一步(可选)投入原生 Android App(Live Wallpaper),就可以做到"真正的动态锁屏"。
