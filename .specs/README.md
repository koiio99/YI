# 「宜」项目说明

一个"每日一签 · 竖版签条"的产品。核心形态是**手机锁屏**。

## 现状

- ✅ **Web 版本**(React + Vite):今日签、验签、签簿、锁屏预览 + 存为壁纸
- ✅ **PWA**:可"添加到主屏"当 App 用
- ✅ **后端 API**(Cloudflare Workers):`/today`、`/sign`
- 🔜 **Android Live Wallpaper**(见 `ANDROID.md`)

## 目录结构

```
├── src/                    # 前端 React 源码
│   ├── components/
│   │   ├── TalismanSlip.tsx   # 竖签核心组件
│   │   ├── SealMark.tsx       # 朱砂印章
│   │   ├── HangingRope.tsx    # 麻绳挂钩
│   │   └── BottomNav.tsx      # 底部导航
│   ├── pages/
│   │   ├── Today.tsx          # 今日签
│   │   ├── Verify.tsx         # 验签
│   │   ├── Archive.tsx        # 签簿
│   │   └── Wallpaper.tsx      # 锁屏预览 + 存为壁纸
│   ├── data/
│   │   └── lexicon.ts         # 词库(宜/忌/flag/时辰)
│   ├── utils/
│   │   ├── date.ts            # 干支 + 稳定伪随机
│   │   ├── sign.ts            # 签生成规则
│   │   └── storage.ts         # 本地验签存储
│   └── styles/
│       └── tokens.css         # 设计 tokens(颜色/字体)
├── public/                 # 静态资源(图标、manifest)
├── workers/                # 后端 API(Cloudflare Workers)
│   └── src/
│       ├── index.ts           # Worker 入口
│       ├── sign.ts            # 签生成(与前端算法一致)
│       ├── lexicon.ts         # 词库(与前端同步)
│       └── date.ts
├── vercel.json             # Vercel 部署配置
└── .specs/
    ├── DEPLOY.md              # 部署手把手教程(给非技术人员)
    ├── ANDROID.md             # Android Live Wallpaper 开发规格
    └── README.md              # 本文件
```

## 快速本地跑通

```bash
# 前端
npm install --legacy-peer-deps
npm run dev   # 打开 http://localhost:3000

# 后端(可选)
cd workers
npm install
npm run dev   # 本地起 Worker
```

## 部署上线

**看 `DEPLOY.md`**(手把手教程,不懂代码也能做)。

## 设计规范

- **三色纪律**:老纸 `#EDE1C7` + 徽墨 `#1A1512` + 朱砂 `#A82920`
- **字体**:思源宋体(正文)+ 马善政(手写)+ ZCOOL 小威(印章)
- **视觉母题**:竖版签条 + 麻绳挂钩 + 朱砂方章 + 底部横排时辰 + 落款印

## 关键决策记录

- **产品名**:「宜」——单字,极致克制
- **形态**:锁屏 > PWA > App;不做通知打扰
- **词库**:每条 ≤8 字(竖排一列不换列)
- **算法**:mulberry32 伪随机 + 日种子,同一天签稳定
- **无账号**:本地存储,极简隐私
- **无社交**:签簿只对自己看,分享靠截图
