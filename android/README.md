# 宜 · Android

Live Wallpaper 主项目。用 Jetpack Compose + Kotlin。

## 项目结构

```
android/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/yi/app/
│   │   │   ├── MainActivity.kt              主 App 入口
│   │   │   ├── data/                        签算法+词库+验签存储
│   │   │   ├── ui/                          Compose 页面 & 组件
│   │   │   │   ├── theme/                   颜色/字体/Theme
│   │   │   │   ├── components/              TalismanSlip / SealMark / HangingRope
│   │   │   │   ├── today/                   今日页
│   │   │   │   ├── verify/                  验签页
│   │   │   │   ├── archive/                 签簿页
│   │   │   │   └── nav/                     底部导航
│   │   │   └── wallpaper/
│   │   │       ├── YiWallpaperService.kt    Live Wallpaper 服务
│   │   │       └── TalismanRenderer.kt      Canvas 绘制
│   │   ├── assets/fonts/                    字体(见 README)
│   │   └── res/                             图标/主题
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## 快速开始

请看 `../.specs/ANDROID_DEPLOY.md`(手把手 Android Studio 使用教程)。

## 三大原则

1. **签算法必须与 Web 版一致**(`workers/src/sign.ts` ⇔ `data/SignGenerator.kt`)
2. **视觉三色纪律**:老纸 `#EDE1C7` + 徽墨 `#1A1512` + 朱砂 `#A82920`
3. **Live Wallpaper 每天 00:00 自动切签**,不需要用户任何操作
